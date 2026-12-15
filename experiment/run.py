#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
RQ 数据采集：三种提示条件（C0 仅源码 / C1 加功能规格 / C2 再加状态迁移与隔离）下，
LLM 生成测试的 5 个指标采集。

指标映射
  指标1 功能覆盖率  = 被覆盖的功能点数 ÷ 功能点总数（功能点见 data/functional_points.csv，
                      覆盖判定 = 该功能点的代表性代码行全部被执行，属上界估计）
  指标2 JaCoCo       = 被测类的行覆盖率、分支覆盖率
  指标3 PIT 变异得分 = killed ÷ (killed + survived + no_coverage)
  指标4 编译通过率   = 编译通过且全部用例通过才算通过
  指标5 Token        = 输入/输出分开记录

用法
  python run.py --dry-run                       # 只拼提示词，不调 API
  python run.py --provider fixture --cond C0    # 用本地样例文件验证测量链路
  python run.py --cond C0 --rep 1               # 真实调用某个条件第 1 次重复
  python run.py                                 # 全量（3 条件 × 3 重复 × 7 类）
"""

import argparse
import csv
import json
import os
import re
import shutil
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

try:
    import requests
except ImportError:
    requests = None

ROOT = Path(__file__).resolve().parent.parent
# Windows 上 subprocess 必须用 mvn.cmd，直接写 "mvn" 会报 WinError 2
MVN = shutil.which("mvn.cmd") or shutil.which("mvn") or "mvn"
COND_APPEND = {"C0": "C0_append.txt", "C1": "C1_append.txt", "C2": "C2_append.txt"}

FIELDS = [
    "run_id", "condition", "repeat", "target", "model", "temperature",
    "compile_ok", "tests", "failures", "suite_pass", "green_tests", "dropped_tests",
    "line_cov_pct", "branch_cov_pct",
    "fp_covered", "fp_total", "fp_cov_pct",
    "mutants", "killed", "survived", "no_coverage", "timed_out", "mutation_score",
    "tokens_in", "tokens_out", "tokens_total", "elapsed_s", "timestamp", "note",
]


def log(msg):
    print(f"[{datetime.now().strftime('%H:%M:%S')}] {msg}", flush=True)


def sh(cmd, cwd, timeout):
    t0 = time.time()
    try:
        p = subprocess.run(cmd, cwd=str(cwd), capture_output=True, text=True,
                           errors="replace", timeout=timeout)
        return p.returncode, (p.stdout or "") + "\n" + (p.stderr or ""), time.time() - t0
    except subprocess.TimeoutExpired as e:
        out = (e.stdout or "") + (e.stderr or "")
        if isinstance(out, bytes):
            out = out.decode("utf-8", "replace")
        return 124, out, time.time() - t0


# ------------------------------------------------------------------ 提示词

def read(p):
    return Path(p).read_text(encoding="utf-8")


def parse_ranges(spec):
    """'61-62' / '45' / '104-107' -> [61,62]"""
    out = []
    for part in str(spec).split(","):
        part = part.strip()
        if not part:
            continue
        if "-" in part:
            a, b = part.split("-", 1)
            out.extend(range(int(a), int(b) + 1))
        else:
            out.append(int(part))
    return out


def strip_comments(src):
    """去掉 // 与 /* */ 注释，但不动字符串/字符字面量里的内容。

    C0 用它拿到「只有实现、没有规格」的源码视图，这是该条件唯一的信息删减。
    """
    out, i, n, state = [], 0, len(src), "code"
    while i < n:
        c = src[i]
        if state == "code":
            if c == '"':
                out.append(c); state = "str"; i += 1
            elif c == "'":
                out.append(c); state = "chr"; i += 1
            elif src.startswith("//", i):
                j = src.find("\n", i)
                i = n if j < 0 else j
            elif src.startswith("/*", i):
                j = src.find("*/", i + 2)
                i = n if j < 0 else j + 2
            else:
                out.append(c); i += 1
        elif state == "str":
            out.append(c)
            if c == "\\" and i + 1 < n:
                out.append(src[i + 1]); i += 2; continue
            if c == '"':
                state = "code"
            i += 1
        else:  # chr
            out.append(c)
            if c == "\\" and i + 1 < n:
                out.append(src[i + 1]); i += 2; continue
            if c == "'":
                state = "code"
            i += 1
    # 收缩被注释挖空产生的连续空行，保持可读
    text = re.sub(r"\n{3,}", "\n\n", "".join(out))
    return text.strip() + "\n"


def build_context(cfg, cond):
    """全项目源码视图。三个条件的文件名与顺序完全一致，只有注释保留与否不同。"""
    ctx = cfg.get("context") or {}
    files = sorted((ROOT).glob(ctx.get("source_glob", "src/main/java/net/mooctest/*.java")))
    strip = (ctx.get("strip_comments") or {}).get(cond, False)
    parts = []
    for f in files:
        src = read(f)
        if strip:
            src = strip_comments(src)
        parts.append(f"// ===== {f.name} =====\n{src}")
    return "\n".join(parts)


def load_fps(cfg):
    rows = list(csv.DictReader(open(ROOT / "experiment/data/functional_points.csv", encoding="utf-8-sig")))
    by_class = {}
    for r in rows:
        r["lines"] = parse_ranges(r["evidence_lines"])
        by_class.setdefault(r["class"], []).append(r)
    return by_class, rows


def spec_block(cfg, cond, fps, all_fps):
    """C0/C1 无结构化规格；C2 追加功能规格清单 + 状态迁移规格 + 隔离规则。"""
    if cond != "C2":
        return ""
    lines = ["", "【功能规格清单（来自项目文档，已人工核对）】"]
    for fp in fps:
        lines.append(f"- [{fp['fp_id']}] {fp['feature']}")
    block = "\n".join(lines) + "\n"
    block += "\n" + read(ROOT / cfg["state_spec_file"]) + "\n"
    return block


def test_class(cfg, cond, target):
    return f"{cfg['test_class_prefix']}_{cond}_{target['class']}Test"


def build_prompts(cfg, cond, target, fps):
    base = read(ROOT / "experiment/prompts/base_system.txt")
    append = read(ROOT / "experiment/prompts" / COND_APPEND[cond])
    system = base + "\n" + append
    user = read(ROOT / "experiment/prompts/task_user.txt")
    code_ctx = build_context(cfg, cond)
    mapping = {
        "TEST_CLASS": test_class(cfg, cond, target),
        "FQCN": target["fqcn"],
        "CODE": code_ctx,
        "N_FILES": len(list((ROOT).glob((cfg.get("context") or {}).get("source_glob", "src/main/java/net/mooctest/*.java")))),
        "SPEC_BLOCK": spec_block(cfg, cond, fps, None),
        "MIN_TESTS": cfg["limits"]["min_tests"],
        "MAX_TESTS": cfg["limits"]["max_tests"],
    }
    for k, v in mapping.items():
        user = user.replace("${" + k + "}", str(v))
    # system 里的两个占位（数量上下限）也要替换
    for k in ("MIN_TESTS", "MAX_TESTS"):
        system = system.replace("${" + k + "}", str(mapping[k]))
    return system, user


# ------------------------------------------------------------------ 模型

def call_model(cfg, system, user, out_dir):
    prov = cfg["provider"]
    if requests is None:
        raise RuntimeError("缺少 requests，请先 pip install requests")
    key = os.environ.get(prov["api_key_env"], "").strip()
    key_file = ROOT / ".key"
    if not key and key_file.exists():
        key = key_file.read_text(encoding="utf-8").strip()
    if not key:
        raise RuntimeError(f"没有 key：请设置环境变量 {prov['api_key_env']}，或把 key 写到 {key_file}（该文件已在 .gitignore 中）")
    body = {
        "model": prov["model"],
        "messages": [{"role": "system", "content": system}, {"role": "user", "content": user}],
        "temperature": prov.get("temperature", 0.0),
        "top_p": prov.get("top_p", 1.0),
        "max_tokens": prov.get("max_tokens", 8192),
        "stream": False,
    }
    url = prov["base_url"].rstrip("/") + "/chat/completions"
    last = None
    for attempt in range(1, prov.get("max_retries", 3) + 1):
        try:
            r = requests.post(url, headers={"Authorization": f"Bearer {key}",
                                            "Content-Type": "application/json"},
                              json=body, timeout=prov.get("timeout", 900))
            if r.status_code >= 400:
                last = f"HTTP {r.status_code}: {r.text[:300]}"
                time.sleep(2 * attempt)
                continue
            data = r.json()
            text = data["choices"][0]["message"]["content"]
            usage = data.get("usage") or {}
            meta = {"model_returned": data.get("model", ""),
                    "finish_reason": data["choices"][0].get("finish_reason", ""),
                    "tokens_in": usage.get("prompt_tokens", 0),
                    "tokens_out": usage.get("completion_tokens", 0)}
            return text, meta
        except Exception as e:  # 网络类异常重试
            last = repr(e)
            time.sleep(2 * attempt)
    raise RuntimeError(f"调用失败：{last}")


def extract_java(text):
    blocks = re.findall(r"```(?:java)?[ \t]*\r?\n(.*?)```", text, flags=re.S)
    code = max(blocks, key=len) if blocks else text
    code = code.strip()
    if "package " not in code:
        code = "package net.mooctest.generated;\n\n" + code
    return code + "\n"


# ------------------------------------------------------------------ 测量

def jacoco_of(xml_path, class_simple):
    out = {"line_cov_pct": None, "branch_cov_pct": None, "covered": None, "executable": None}
    p = Path(xml_path)
    if not p.exists():
        return out
    try:
        root = ET.parse(p).getroot()
    except ET.ParseError:
        return out

    line_c = line_m = br_c = br_m = None
    for cls in root.iter("class"):
        if (cls.get("name") or "").split("/")[-1] == class_simple:
            for c in cls.findall("counter"):
                t = c.get("type")
                if t == "LINE":
                    line_m, line_c = int(c.get("missed", 0)), int(c.get("covered", 0))
                elif t == "BRANCH":
                    br_m, br_c = int(c.get("missed", 0)), int(c.get("covered", 0))
            break
    if line_c is not None:
        out["line_cov_pct"] = round(100.0 * line_c / (line_c + line_m), 1) if line_c + line_m else 0.0
    if br_c is not None:
        out["branch_cov_pct"] = round(100.0 * br_c / (br_c + br_m), 1) if br_c + br_m else 0.0

    covered = set()
    execu = set()
    for sf in root.iter("sourcefile"):
        if sf.get("name") != class_simple + ".java":
            continue
        for ln in sf.findall("line"):
            nr = int(ln.get("nr"))
            mi, ci = int(ln.get("mi", 0)), int(ln.get("ci", 0))
            if mi + ci > 0:          # 该行有可执行指令，才能用于覆盖判定
                execu.add(nr)
            if ci > 0:
                covered.add(nr)
    out["covered"] = covered
    out["executable"] = execu
    return out


def surefire_counts(project, test_fqcn):
    f = Path(project) / "target/surefire-reports" / f"TEST-{test_fqcn}.xml"
    if not f.exists():
        return None
    try:
        root = ET.parse(f).getroot()
    except ET.ParseError:
        return None
    return (int(root.get("tests") or 0),
            int(root.get("failures") or 0),
            int(root.get("errors") or 0),
            int(root.get("skipped") or 0))


def surefire_failing(project, test_fqcn):
    """返回失败的测试方法名列表（failure 或 error 都算）。"""
    f = Path(project) / "target/surefire-reports" / f"TEST-{test_fqcn}.xml"
    if not f.exists():
        return []
    try:
        root = ET.parse(f).getroot()
    except ET.ParseError:
        return []
    bad = []
    for tc in root.findall("testcase"):
        if tc.find("failure") is not None or tc.find("error") is not None:
            bad.append(tc.get("name") or "")
    return [b for b in bad if b]


def drop_methods(code, names):
    """从测试源码里删掉指定方法（连同其 @Test 注解与 Javadoc）。

    用途：某条件下失败用例可能是「规格与实现冲突」的真阳性，它们不能参与
    变异测量（PIT 要求基线全绿，否则每个 mutant 都会被这个红用例误杀）。
    因此对通过用例子集测变异得分，并把删除数量单独记录。
    """
    for name in names:
        m = re.search(r"(?m)^[ \t]*(?:public|protected|private)?[ \t]*(?:static[ \t]+)?"
                      r"(?:final[ \t]+)?void[ \t]+" + re.escape(name) + r"\s*\(", code)
        if not m:
            continue
        start = code.rfind("\n", 0, m.start()) + 1
        # 向上吞并紧邻的注解/注释行
        while start > 0:
            prev_end = start - 1
            prev_start = code.rfind("\n", 0, prev_end) + 1
            prev = code[prev_start:prev_end].strip()
            if prev.startswith("@") or prev.startswith("//") or prev.startswith("*") or prev.startswith("/*"):
                start = prev_start
            else:
                break
        ob = code.find("{", m.end())
        if ob < 0:
            continue
        depth, i = 0, ob
        while i < len(code):
            if code[i] == "{":
                depth += 1
            elif code[i] == "}":
                depth -= 1
                if depth == 0:
                    break
            i += 1
        code = code[:start] + code[i + 1:]
    return code


def pit_parse(xml_path):
    out = {"mutants": 0, "killed": 0, "survived": 0, "no_coverage": 0,
           "timed_out": 0, "mutation_score": None}
    p = Path(xml_path)
    if not p.exists():
        return out
    try:
        root = ET.parse(p).getroot()
    except ET.ParseError:
        return out
    for m in root.findall("mutation"):
        out["mutants"] += 1
        st = m.get("status")
        if st == "KILLED":
            out["killed"] += 1
        elif st == "SURVIVED":
            out["survived"] += 1
        elif st == "NO_COVERAGE":
            out["no_coverage"] += 1
        elif st == "TIMED_OUT":
            out["timed_out"] += 1
    denom = out["killed"] + out["survived"] + out["no_coverage"]
    if denom:
        out["mutation_score"] = round(100.0 * out["killed"] / denom, 1)
    return out


def run_mvn_test(cfg, cond, target, project, test_cls):
    fqcn = f"{cfg['test_package']}.{test_cls}"
    rep = Path(project) / "target/surefire-reports" / f"TEST-{fqcn}.xml"
    # 用修改时间判断报告是不是本次生成的，避免删除文件（也避免读到上一次的陈旧报告）
    before = rep.stat().st_mtime_ns if rep.exists() else 0
    jxml = Path(project) / "target/site/jacoco/jacoco.xml"
    jbefore = jxml.stat().st_mtime_ns if jxml.exists() else 0
    # -Dmaven.test.failure.ignore=true：用例失败不中断构建，保证 jacoco:report 一定执行；
    # 是否通过由 surefire 报告判定，而不是靠 Maven 的退出码。
    cmd = [MVN, "-B", "-q", "test", "jacoco:report", f"-Dtest={test_cls}",
           "-DfailIfNoTests=false", "-Dmaven.test.failure.ignore=true"]
    rc, out, secs = sh(cmd, project, 900)
    after = rep.stat().st_mtime_ns if rep.exists() else 0
    jafter = jxml.stat().st_mtime_ns if jxml.exists() else 0
    counts = surefire_counts(project, fqcn) if (after and after != before) else None
    row = {"compile_ok": int(counts is not None), "tests": 0, "failures": 0, "suite_pass": 0,
           "elapsed_test": secs, "log": out,
           # 本次是否真的重新生成了覆盖率报告；否则不能沿用上一次的旧值
           "jacoco_fresh": bool(jafter and jafter != jbefore)}
    if counts:
        t, f, e, s = counts
        row.update({"tests": t, "failures": f + e,
                    "suite_pass": int(t > 0 and f + e == 0)})
    return row


def run_pit(cfg, target, project, test_cls):
    xml = Path(project) / "target/pit-reports/mutations.xml"
    before = xml.stat().st_mtime_ns if xml.exists() else 0
    cmd = [MVN, "-B", "-q", "org.pitest:pitest-maven:mutationCoverage",
           f"-DtargetClasses={target['fqcn']}",
           f"-DtargetTests={cfg['test_package']}.{test_cls}",
           f"-Dmutators={cfg['pit']['mutators']}",
           f"-DtimeoutConst={cfg['pit']['timeout_const']}",
           "-DoutputFormats=XML", "-DtimestampedReports=false", "-DwithHistory=false",
           "-Dverbose=false"]
    rc, out, secs = sh(cmd, project, cfg["pit"]["timeout"])
    after = xml.stat().st_mtime_ns if xml.exists() else 0
    if after and after != before:
        res = pit_parse(xml)
    else:
        res = {"mutants": 0, "killed": 0, "survived": 0, "no_coverage": 0,
               "timed_out": 0, "mutation_score": None}
    res["elapsed_pit"] = secs
    res["log"] = out
    return res


# ------------------------------------------------------------------ 主流程

def one_run(cfg, cond, target, fps_by_class, rep, provider, dry_run=False):
    cls = target["class"]
    tcls = test_class(cfg, cond, target)
    project = ROOT / cfg["project_dir"] if not Path(cfg["project_dir"]).is_absolute() else Path(cfg["project_dir"])
    art = ROOT / "experiment/results" / cond / f"rep{rep}" / cls
    art.mkdir(parents=True, exist_ok=True)

    system, user = build_prompts(cfg, cond, target, fps_by_class.get(cls, []))
    (art / "prompt_system.txt").write_text(system, encoding="utf-8")
    (art / "prompt_user.txt").write_text(user, encoding="utf-8")

    if dry_run:
        log(f"[dry-run] {cond}/rep{rep}/{cls} 提示词 {len(system)}+{len(user)} 字符")
        return None

    if provider == "fixture":
        fx = ROOT / "experiment/fixtures" / cond / f"{tcls}.java"
        if not fx.exists():
            log(f"  跳过 {cond}/{cls}：没有样例文件 {fx}")
            return None
        text, meta = read(fx), {"tokens_in": 0, "tokens_out": 0, "model_returned": "fixture",
                                "finish_reason": "fixture"}
    else:
        log(f"{cond}/rep{rep}/{cls} 调用模型 …")
        text, meta = call_model(cfg, system, user, art)
    (art / "response.txt").write_text(text, encoding="utf-8")

    code = extract_java(text)
    test_dir = project / "src/test/java" / cfg["test_package"].replace(".", "/")
    test_dir.mkdir(parents=True, exist_ok=True)
    # 关键：Maven 会编译该目录下所有 .java。若保留其他条件的测试文件，
    # 只要其中任一个编译不过，本次运行就会被连带判为编译失败，污染数据。
    # 因此只保留当前这一个测试类；其余文件「移动」到 target/test-stash 留档，
    # 不用删除——既避免误删，也不会把上一轮的测试混进本次产物目录。
    stash = project / "target/test-stash"
    stash.mkdir(parents=True, exist_ok=True)
    for old in test_dir.glob("*.java"):
        if old.name != f"{tcls}.java":
            os.replace(old, stash / old.name)
    tpath = test_dir / f"{tcls}.java"
    tpath.write_text(code, encoding="utf-8")
    (art / "test.java").write_text(code, encoding="utf-8")
    (art / f"{tcls}.java").write_text(code, encoding="utf-8")

    t = run_mvn_test(cfg, cond, target, project, tcls)
    (art / "mvn_test.log").write_text(t["log"], encoding="utf-8")
    sf = project / "target/surefire-reports" / f"TEST-{cfg['test_package']}.{tcls}.xml"
    if sf.exists():
        shutil.copy(sf, art / "surefire.xml")
    # 只有本次真的重新生成了报告才读，否则返回空值（编译失败时不能沿用旧覆盖率）
    if t.get("jacoco_fresh"):
        jac = jacoco_of(project / "target/site/jacoco/jacoco.xml", cls)
        shutil.copy(project / "target/site/jacoco/jacoco.xml", art / "jacoco.xml")
    else:
        jac = {"line_cov_pct": None, "branch_cov_pct": None, "covered": None, "executable": None}

    fps = fps_by_class.get(cls, [])
    covered_n = 0
    if jac["covered"] is not None:
        for fp in fps:
            # 只看该功能点里「有可执行指令」的行；签名行、右括号行 JaCoCo 记为
            # ci=0，若一并要求会把功能点永久判为未覆盖，压低所有条件的指标
            need = [l for l in fp["lines"] if l in (jac["executable"] or set())]
            if need and all(l in jac["covered"] for l in need):
                covered_n += 1

    pit = {"mutants": 0, "killed": 0, "survived": 0, "no_coverage": 0,
           "timed_out": 0, "mutation_score": None, "elapsed_pit": 0}
    note = ""
    green_n, dropped = t["tests"], 0
    if t["compile_ok"] and t["suite_pass"]:
        pit = run_pit(cfg, target, project, tcls)
        (art / "pit.log").write_text(pit.get("log", ""), encoding="utf-8")
        if pit.get("mutants"):
            shutil.copy(project / "target/pit-reports/mutations.xml", art / "mutations.xml")
    elif t["compile_ok"]:
        # 基线不全绿：失败用例可能是真阳性（规格与实现冲突），不能参与变异测量。
        # 剔除失败方法后重跑，只对通过用例子集测变异得分，并记录剔除数。
        bad = surefire_failing(project, f"{cfg['test_package']}.{tcls}")
        pruned = drop_methods(code, bad)
        dropped = len(bad)
        (art / "test_green_subset.java").write_text(pruned, encoding="utf-8")
        tpath.write_text(pruned, encoding="utf-8")
        t2 = run_mvn_test(cfg, cond, target, project, tcls)
        (art / "mvn_test_green.log").write_text(t2["log"], encoding="utf-8")
        if t2["compile_ok"] and t2["suite_pass"] and t2["tests"] > 0:
            green_n = t2["tests"]
            pit = run_pit(cfg, target, project, tcls)
            (art / "pit.log").write_text(pit.get("log", ""), encoding="utf-8")
            if (project / "target/pit-reports/mutations.xml").exists():
                shutil.copy(project / "target/pit-reports/mutations.xml", art / "mutations.xml")
            note = f"red_suite_pruned({dropped})"
        else:
            note = "red_suite_unprunable"
    else:
        note = "compile_error"

    row = {
        "run_id": f"{cond}_rep{rep}_{cls}",
        "condition": cond, "repeat": rep, "target": cls,
        "model": meta.get("model_returned") or cfg["provider"]["model"],
        "temperature": cfg["provider"]["temperature"],
        "compile_ok": t["compile_ok"], "tests": t["tests"], "failures": t["failures"],
        "suite_pass": t["suite_pass"],
        "green_tests": green_n, "dropped_tests": dropped,
        "line_cov_pct": jac["line_cov_pct"], "branch_cov_pct": jac["branch_cov_pct"],
        # 编译失败时没有 jacoco.xml，功能覆盖率与行覆盖率同样记空值，避免被当成 0% 计入均值
        "fp_covered": covered_n if jac["covered"] is not None else None,
        "fp_total": len(fps) if jac["covered"] is not None else None,
        "fp_cov_pct": round(100.0 * covered_n / len(fps), 1) if (fps and jac["covered"] is not None) else None,
        "mutants": pit["mutants"], "killed": pit["killed"], "survived": pit["survived"],
        "no_coverage": pit["no_coverage"], "timed_out": pit["timed_out"],
        "mutation_score": pit["mutation_score"],
        "tokens_in": meta.get("tokens_in", 0), "tokens_out": meta.get("tokens_out", 0),
        "tokens_total": meta.get("tokens_in", 0) + meta.get("tokens_out", 0),
        "elapsed_s": round(t["elapsed_test"] + pit.get("elapsed_pit", 0), 1),
        "timestamp": datetime.now().isoformat(timespec="seconds"),
        "note": note,
    }
    append_row(row)
    log(f"  → 编译{t['compile_ok']} 用例{t['tests']}(失败{t['failures']}) "
        f"行覆盖{jac['line_cov_pct']} 功能{jac['line_cov_pct'] and row['fp_cov_pct']} "
        f"变异{pit['mutation_score']} token{row['tokens_total']}")
    return row


def append_row(row):
    path = ROOT / "experiment/results/results.csv"
    path.parent.mkdir(parents=True, exist_ok=True)
    # 空文件（如被截断）也要补表头，否则整张表无法按列名读取
    new = (not path.exists()) or path.stat().st_size == 0
    with open(path, "a", newline="", encoding="utf-8-sig") as f:
        w = csv.DictWriter(f, fieldnames=FIELDS, extrasaction="ignore")
        if new:
            w.writeheader()
        w.writerow(row)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--config", default=str(ROOT / "experiment/config.json"))
    ap.add_argument("--cond", default="")
    ap.add_argument("--rep", type=int, default=0)
    ap.add_argument("--only", default="")
    ap.add_argument("--provider", default="api", choices=["api", "fixture"])
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    cfg = json.loads(Path(args.config).read_text(encoding="utf-8"))
    fps_by_class, _ = load_fps(cfg)
    conds = [args.cond] if args.cond else cfg["conditions"]
    reps = [args.rep] if args.rep else list(range(1, cfg["repeats"] + 1))

    for cond in conds:
        for rep in reps:
            for target in cfg["targets"]:
                if args.only and args.only != target["class"]:
                    continue
                try:
                    one_run(cfg, cond, target, fps_by_class, rep, args.provider, args.dry_run)
                except Exception as e:
                    log(f"!! {cond}/rep{rep}/{target['class']} 失败：{e}")
                    append_row({"run_id": f"{cond}_rep{rep}_{target['class']}", "condition": cond,
                                "repeat": rep, "target": target["class"], "note": "error:" + str(e)[:120],
                                "timestamp": datetime.now().isoformat(timespec="seconds")})


if __name__ == "__main__":
    main()
