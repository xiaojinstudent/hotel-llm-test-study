#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
把 summary.json + 三个 SVG 图 + triage.md 填进 template.html，
输出 report.html，再用 Chrome 无头模式打印成两页 A4 PDF。

用法
  python report/build_report.py              # 生成 html 并转 pdf
  python report/build_report.py --no-pdf     # 只生成 html（便于手工润色）
  python report/build_report.py --pdf-only   # 直接用现有 report.html 转 pdf
"""

import argparse
import csv
import json
import math
import os
import re
import statistics
import subprocess
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REP = ROOT / "report"
CHROME = Path(r"C:\Program Files\Google\Chrome\Application\chrome.exe")
EDGE = Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")

CONDS = ["C0", "C1", "C2"]
LABEL = {"C0": "C0 无注释源码", "C1": "C1 含 Javadoc", "C2": "C2 +结构化规格"}


def fmt(v, nd=1, dash="—"):
    return dash if v is None else f"{v:.{nd}f}"


def pct(v, nd=1):
    return "—" if v is None else f"{v:.{nd}f}%"


def pp(a, b):
    """两个百分点的差，带符号"""
    if a is None or b is None:
        return "—"
    d = b - a
    return f"{d:+.1f}"


def load_json(p, default=None):
    try:
        return json.loads(Path(p).read_text(encoding="utf-8"))
    except Exception:
        return default


def pom_version(tag):
    txt = (ROOT / "pom.xml").read_text(encoding="utf-8")
    m = re.search(rf"<{tag}>([^<]+)</{tag}>", txt)
    return m.group(1) if m else "—"


def pearson(xs, ys):
    pts = [(x, y) for x, y in zip(xs, ys) if x is not None and y is not None]
    n = len(pts)
    if n < 3:
        return None
    mx = sum(p[0] for p in pts) / n
    my = sum(p[1] for p in pts) / n
    sxy = sum((x - mx) * (y - my) for x, y in pts)
    sxx = sum((x - mx) ** 2 for x, _ in pts)
    syy = sum((y - my) ** 2 for _, y in pts)
    if sxx == 0 or syy == 0:
        return None
    return sxy / math.sqrt(sxx * syy)


def main_table(c):
    rows = []
    for k in CONDS:
        d = c[k]
        rows.append(
            f'<tr><td class="l">{LABEL[k]}</td>'
            f'<td class="kpi">{pct(d["compile_rate"])}</td>'
            f'<td class="kpi">{pct(d["suite_pass_rate"])}</td>'
            f'<td class="kpi">{pct(d["fp_cov"]["mean"])}</td>'
            f'<td class="kpi">{pct(d["line_cov"]["mean"])}</td>'
            f'<td class="kpi">{pct(d["branch_cov"]["mean"])}</td>'
            f'<td class="kpi">{pct(d["mutation"]["mean"])}<span class="note"> ({d["mutation_n"]})</span></td>'
            f'<td class="kpi">{fmt(d["tokens"]["mean"], 0)}</td></tr>'
        )
    return "\n".join(rows)


def triage_stats():
    """从 triage.md 读出各条件的红套件/失败用例数，以及 C2 一条真实断言消息。"""
    p = REP / "triage.md"
    out = {"red": {}, "bad": {}, "quote": "", "tags": {}}
    if not p.exists():
        return out
    txt = p.read_text(encoding="utf-8")
    for c in CONDS:
        m = re.search(rf"\| {c} \| (\d+) \| (\d+) \|", txt)
        if m:
            out["red"][c], out["bad"][c] = int(m.group(1)), int(m.group(2))
    # 分类计数段落
    for m in re.finditer(r"\| (C\d) \| (D\d[^|]*|待人工判断) \| (\d+) \|", txt):
        out["tags"].setdefault(m.group(1), []).append((m.group(2).strip(), int(m.group(3))))
    # C2 的第一条含 expected 的断言消息
    sec = txt.split("## C2 明细")[-1]
    for ln in sec.splitlines():
        s = ln.strip().lstrip("-` ").strip("` ")
        if "expected" in s.lower() and len(s) > 20:
            out["quote"] = s[:150]
            break
    return out


def analysis_html(agg, ts, extra):
    c = agg["conditions"]
    fp0, fp1, fp2 = (c[k]["fp_cov"]["mean"] for k in CONDS)
    ln0, ln1, ln2 = (c[k]["line_cov"]["mean"] for k in CONDS)
    mu0, mu1, mu2 = (c[k]["mutation"]["mean"] for k in CONDS)
    pr0, pr1, pr2 = (c[k]["suite_pass_rate"] for k in CONDS)
    tk0, tk2 = c["C0"]["tokens"]["mean"], c["C2"]["tokens"]["mean"]
    tk0i, tk2i = extra["tok_in0"], extra["tok_in2"]
    tk0o, tk2o = extra["tok_out0"], extra["tok_out2"]
    pool = extra["pooled"]
    quote = ts.get("quote") or ""
    red2, bad2 = ts["red"].get("C2"), ts["bad"].get("C2")
    red_tot = sum(v for v in ts["red"].values() if v)
    bad_tot = sum(v for v in ts["bad"].values() if v)
    per = extra["per_class_mut"]

    p1 = (
        f"<b>覆盖类指标已经饱和，三个条件不可区分。</b>功能覆盖率（池化）为 "
        f"{pct(pool['C0']['fp'])} / {pct(pool['C1']['fp'])} / {pct(pool['C2']['fp'])}，"
        f"行覆盖率 {pct(ln0)} / {pct(ln1)} / {pct(ln2)}，分支覆盖率 "
        f"{pct(c['C0']['branch_cov']['mean'])} / {pct(c['C1']['branch_cov']['mean'])} / {pct(c['C2']['branch_cov']['mean'])}。"
        f"原因是这些类太小：Hotel 只有 12 个功能点、Room 7 个，把公开方法各调用一遍，"
        f"代表性代码行就都会执行。覆盖率衡量的是「跑到」，而在这种规模的代码上「跑到」几乎不需要理解需求——"
        f"这是天花板效应，不是模型能力差异。换句话说，指标 1 与指标 2 在本实验里<b>失去了区分度</b>。"
    )

    p2 = (
        f"<b>变异得分没有站在规格一边，反而略降。</b>按有效运行平均为 "
        f"{pct(mu0)} / {pct(mu1)} / {pct(mu2)}（有效测量 C0 21、C1 20、C2 21 次）；按 mutant 总数加权为 "
        f"{pct(pool['C0']['mut'])} / {pct(pool['C1']['mut'])} / {pct(pool['C2']['mut'])}。"
        f"只有 4 个类还留有存活 mutant，逐类看 C0 在这 4 个类上都不低于其它条件"
        f"（Hotel {per['C0']['Hotel']} vs {per['C1']['Hotel']}/{per['C2']['Hotel']}，"
        f"Room {per['C0']['Room']} vs {per['C1']['Room']}/{per['C2']['Room']}，"
        f"Manager {per['C0']['Manager']} vs {per['C1']['Manager']}/{per['C2']['Manager']}，"
        f"BookedState {per['C0']['BookedState']} vs {per['C1']['BookedState']}/{per['C2']['BookedState']}）。"
        f"原因有两层：变异得分奖励「对实现细节敏感」的断言，照着实现写的测试天然贴合；"
        f"而按规格写的断言一旦与实现不符就成了红用例，被剔除出变异测量（见下一段的归因）。"
        f"因此指标 3 在这类代码上不是「质量」的代理，而是「与实现贴合度」的代理。"
    )

    p3 = (
        f"<b>通过率下降 14 个百分点，其中只有 20% 是信号。</b>用例全通过率 "
        f"{pct(pr0)} / {pct(pr1)} / {pct(pr2)}，三个条件合计有 {red_tot} 次运行的套件出现失败、"
        f"共 {bad_tot} 条失败方法（C0 {ts['bad'].get('C0')}、"
        f"C1 {ts['bad'].get('C1')}、C2 {bad2}）；另有 1 次编译失败"
        f"（C1/rep1/BookedState 漏写 <code>import RoomState</code>），不计入失败方法。"
        f"逐条取证（<code>report/triage.md</code>）后只有 <b>3 条</b>属于真阳性，且都出自 C2："
        f"三次重复都断言 <code>printAllRoomsInfo</code> 应按「空闲→预定→入住」输出，"
        f"而 <code>getValue</code> 取 Free=3、CheckIn=2、Booked=1，实际排成「空闲→入住→预定」。"
        f"其余 12 条是模型自身的错误：断言 <code>setRoomCode(500)</code> 合法而规格明确含「00」须抛异常（3 条）、"
        f"对同一房间重复 <code>checkIn</code> 而忘了状态已变（3 条）、"
        f"臆测异常消息的格式与空格（3 条）、误判状态机的合法迁移（3 条）。"
        f"也就是说，{bad_tot} 条失败里 80% 是噪声、20% 是信号——把通过率当成「越高越好」的质量指标，会同时犯两个方向的错。"
    )

    p4 = (
        f"<b>规格真正买到的是「能发现需求偏差」，而它不被任何指标正向反映。</b>"
        f"C0 与 C1 共 6 次 Hotel 生成中，没有一次写出 <code>printAllRoomsInfo</code> 的输出顺序断言"
        f"（C1 的注释里其实写了这条规则）；C2 三次都写了，并且三次都因此失败——"
        f"这就是唯一被检出的实现偏差。这类缺陷对「照着实现写断言」的测试是结构性不可见的："
        f"不是覆盖不到，而是根本不会去断言。代价是平均 token 从 {fmt(tk0, 0)} 升到 {fmt(tk2, 0)}"
        f"（+{100 * ((tk2 or 0) - (tk0 or 0)) / max(1, tk0 or 1):.0f}%）：输入从 {fmt(tk0i, 0)} 升到 {fmt(tk2i, 0)}"
        f"（{100 * ((tk2i or 0) - (tk0i or 0)) / max(1, tk0i or 1):.0f}%），输出也从 {fmt(tk0o, 0)} 升到 {fmt(tk2o, 0)}"
        f"（{100 * ((tk2o or 0) - (tk0o or 0)) / max(1, tk0o or 1):.0f}%）——规格既拉长了提示词，也要求模型写出更多断言。"
        f"五个指标合起来给出的信号是「规格不划算」，"
        f"但真实收益恰恰落在指标之外。"
    )
    return "\n\n".join(f"<p>{x}</p>" for x in (p1, p2, p3, p4))


def build_html():
    summary = load_json(REP / "summary.json")
    if not summary:
        sys.exit("缺少 report/summary.json，请先运行 experiment/analyze.py")
    cfg = load_json(ROOT / "experiment/config.json", {})

    xs, ys = [], []
    rp = ROOT / "experiment/results/results.csv"
    n_per = 0
    pooled = {k: {} for k in CONDS}
    tok_in = {k: 0.0 for k in CONDS}
    tok_out = {k: 0.0 for k in CONDS}
    per_class_mut = {k: {} for k in CONDS}
    if rp.exists():
        rows = [r for r in csv.DictReader(open(rp, encoding="utf-8-sig"))
                if not (r.get("model") or "").startswith("fixture")]
        for r in rows:
            try:
                xs.append(float(r["line_cov_pct"]))
                ys.append(float(r["mutation_score"]))
            except (TypeError, ValueError):
                pass
        n_per = max((sum(1 for r in rows if r["condition"] == k) for k in CONDS), default=0)
        for k in CONDS:
            sub = [r for r in rows if r["condition"] == k]
            ok = [r for r in sub if str(r.get("compile_ok")) == "1"]
            fpc = sum(float(r["fp_covered"] or 0) for r in ok)
            fpt = sum(float(r["fp_total"] or 0) for r in ok)
            kil = sum(float(r["killed"] or 0) for r in sub if r.get("mutation_score"))
            den = sum(float(r["killed"] or 0) + float(r["survived"] or 0) + float(r["no_coverage"] or 0)
                      for r in sub if r.get("mutation_score"))
            pooled[k]["fp"] = 100 * fpc / fpt if fpt else None
            pooled[k]["mut"] = 100 * kil / den if den else None
            tok_in[k] = sum(float(r["tokens_in"] or 0) for r in sub) / max(1, len(sub))
            tok_out[k] = sum(float(r["tokens_out"] or 0) for r in sub) / max(1, len(sub))
            # 逐类变异得分（跨重复取均值；3 次重复下均值能反映 60/100 这样的波动）
            for cls in {r["target"] for r in sub}:
                vals = [float(r["mutation_score"]) for r in sub
                        if r["target"] == cls and r.get("mutation_score")]
                per_class_mut[k][cls] = f"{statistics.mean(vals):.1f}" if vals else "—"

    extra = {"r": pearson(xs, ys) or 0.0, "n_per": n_per or 1, "loc": 0,
             "pooled": pooled, "tok_in0": tok_in["C0"], "tok_in2": tok_in["C2"],
             "tok_out0": tok_out["C0"], "tok_out2": tok_out["C2"],
             "per_class_mut": per_class_mut}

    c = summary["conditions"]
    classes = sorted(set(summary.get("classes", [])))
    n_classes = len(classes) or 7
    # 源码规模按实际源文件统计（7 个类 + RoomState 接口，共 8 个文件）
    src_files = sorted((ROOT / "src/main/java/net/mooctest").glob("*.java"))
    loc = sum(len(p.read_text(encoding="utf-8").splitlines()) for p in src_files) if src_files else 0
    extra["loc"] = loc or "—"
    extra["n_files"] = len(src_files) or "—"

    ts = triage_stats()
    fp_total = 0
    fp_file = ROOT / "experiment/data/functional_points.csv"
    if fp_file.exists():
        fp_total = sum(1 for _ in csv.DictReader(open(fp_file, encoding="utf-8-sig")))

    rates = [d["compile_rate"] for d in c.values() if d["compile_rate"] is not None]
    compile_range = "—" if not rates else f"{min(rates):.0f}%~{max(rates):.0f}%"
    model = cfg.get("provider", {}).get("model", "—")
    if rp.exists():
        for r0 in csv.DictReader(open(rp, encoding="utf-8-sig")):
            if (r0.get("model") or "") and not r0["model"].startswith("fixture"):
                model = r0["model"]
                break

    fp0, fp2 = c["C0"]["fp_cov"]["mean"], c["C2"]["fp_cov"]["mean"]
    ln0, ln1, ln2 = (c[k]["line_cov"]["mean"] for k in CONDS)
    mu0, mu1, mu2 = (c[k]["mutation"]["mean"] for k in CONDS)
    pr0, pr2 = c["C0"]["suite_pass_rate"], c["C2"]["suite_pass_rate"]

    conclusion = (
        f"规格供给在常用指标上<b>没有正收益，部分指标为负</b>：功能覆盖率（池化）三个条件分别为 "
        f"{pct(extra['pooled']['C0']['fp'])} / {pct(extra['pooled']['C1']['fp'])} / {pct(extra['pooled']['C2']['fp'])}，"
        f"行覆盖率 {pct(ln0)} / {pct(ln1)} / {pct(ln2)}——指标 1 与指标 2 基本无法区分三组；"
        f"变异得分（有效运行均值）{pct(mu0)} → {pct(mu1)} → {pct(mu2)}（加权 "
        f"{pct(extra['pooled']['C0']['mut'])} / {pct(extra['pooled']['C1']['mut'])} / {pct(extra['pooled']['C2']['mut'])}）呈反向；"
        f"用例全通过率 {pct(pr0)} → {pct(pr2)}，token +"
        f"{100 * ((c['C2']['tokens']['mean'] or 0) - (c['C0']['tokens']['mean'] or 0)) / max(1, c['C0']['tokens']['mean'] or 1):.0f}%。"
        f"唯一确定的正收益落在指标之外：C2 三次重复都写出了能揭出 <code>printAllRoomsInfo</code> 排序偏差的断言，"
        f"而 C0/C1 六次一次也没有。因此对这类小规模、规则密集的代码，"
        f"<b>规格的价值是「测对」而不是「测多」</b>，而现行的五个常用指标里没有一个能正向表达这件事。"
    )
    boundary = (
        f"模型在三种条件下都能稳定产出可编译的 JUnit 5 测试（编译通过率 {compile_range}；"
        f"唯一的 1 次编译失败是 C1/BookedState 漏写 <code>import RoomState</code> 导致「找不到符号」，原因已存档），"
        f"语法与 API 已完全不是瓶颈；它能读懂实现并覆盖到 {pct(ln0)} 的行，说明「照着代码写测试」这件事已接近做完。"
        f"它的短板在<b>组合</b>：同时给出状态迁移表与隔离规则后，仍有 3 条失败源于对同一房间重复 <code>checkIn</code>、"
        f"忘了状态已经改变；也有 3 条违反了明写在规格里的房间号「含 00 非法」规则。"
        f"另一个可见边界是<b>规格的利用率</b>：C1 的注释里写着排序规则，模型却没有据此写出断言，"
        f"直到 C2 把规则逐条列成清单才照做——信息在不在文本里，和模型会不会用它，是两回事。"
    )
    limits = "".join(
        f"<li>{x}</li>" for x in [
            f"<b>天花板效应</b>：{n_classes} 个类（含 <code>RoomState</code> 接口共 {extra['n_files']} 个源文件、{loc} 行）、"
            f"{fp_total} 个功能点，覆盖率与变异得分已接近上限，条件间差异被压缩，结论不能外推到大型项目；",
            f"单一模型与单一快照（<code>{model}</code>）、单一提示词骨架，换模型或换措辞结论可能移动；",
            "C2 同时改变「规格清单」与「状态机规则 + 隔离规则」两个因素，也无法与「提示词更长」本身分离；",
            "红套件按通过子集测变异，会剔除掉那些「按规格写但因实现偏差而失败」的强断言，"
            "故 C2 的变异得分是<b>保守下界</b>，其真实水平可能不低于 C0；",
            f"功能覆盖率以代码行为代理（执行 ≠ 验证），{fp_total} 个功能点中每类仅 2~12 条，池化结果受大类主导；",
            "「唯一被检出的偏差是排序」含人工筛选与清单选择效应：<code>addRoom</code> 注释的 4 人上限与随包 "
            "<code>HotelTest</code> 冲突（测试以 <code>addRoom(ADVANCED,122,7)</code> 断言成功），属过时注释而非实现缺陷；"
            "C2 清单也未纳入容量规则与 <code>removeRoomFromList</code> 的「非空闲抛异常」约定；",
            f"每条件每类重复 {cfg.get('repeats', 3)} 次；逐类配对符号检验 C0 vs C2（3 个有差异类，3:0，n=3）"
            f"p = 0.25，即便方向一致也未达显著。",
        ]
    )
    subtitle = (f"软件测试与分析 · 实验一 Research Hackathon　|　{cfg.get('group', '第 __ 组')}　|　"
                f"{cfg.get('members', '成员：__')}　|　{date.today()}")

    subs = {
        "{{SUBTITLE}}": subtitle,
        "{{TABLE_MAIN}}": main_table(c),
        "{{ANALYSIS}}": analysis_html(summary, ts, extra),
        "{{CONCLUSION}}": conclusion,
        "{{BOUNDARY}}": boundary,
        "{{LIMITS}}": limits,
        "{{FP_TOTAL}}": str(fp_total or "—"),
        "{{N_CLASSES}}": str(n_classes),
        "{{N_FILES}}": str(extra.get("n_files", "—")),
        "{{LOC}}": str(loc or "—"),
        "{{MODEL}}": model,
        "{{MODEL_REQ}}": cfg.get("provider", {}).get("model", "—"),
        "{{TEMP}}": str(cfg.get("provider", {}).get("temperature", "—")),
        "{{MAXTOK}}": str(cfg.get("provider", {}).get("max_tokens", "—")),
        "{{REPEATS}}": str(cfg.get("repeats", "—")),
        "{{N_RUNS}}": str(summary.get("total_runs", "—")),
        "{{N_PER}}": str(n_per or max((int(d["runs"]) for d in c.values()), default=0)),
        "{{JACOCO}}": pom_version("jacoco.version"),
        "{{PIT}}": pom_version("pitest.version"),
        "{{MVN}}": "3.9.16",
        "{{JDK}}": "17（release 目标）",
        "{{DATE}}": cfg.get("run_date", str(date.today())),
        "{{GH_REPO}}": cfg.get("github_repo", "https://github.com/USER/REPO"),
        "{{COMPILE_RANGE}}": compile_range,
    }
    tpl = (REP / "template.html").read_text(encoding="utf-8")
    for k, v in subs.items():
        tpl = tpl.replace(k, str(v))

    left = sorted(set(re.findall(r"\{\{[A-Z_]+\}\}", tpl)))
    if left:
        print("警告：仍有未替换的占位符", left)

    out = REP / "report.html"
    out.write_text(tpl, encoding="utf-8")
    print(f"已生成 {out}")
    return out


def to_pdf(html_path):
    exe = CHROME if CHROME.exists() else EDGE
    if not exe.exists():
        sys.exit("没有找到 Chrome/Edge，无法打印 PDF")
    pdf = REP / "研究报告.pdf"
    tmp = REP / "_report_tmp.pdf"
    if tmp.exists():
        tmp.unlink()
    cmd = [str(exe), "--headless=new", "--disable-gpu", "--no-sandbox",
           f"--user-data-dir={REP / '.chrome-tmp'}", "--no-pdf-header-footer",
           "--run-all-compositor-stages-before-draw", "--virtual-time-budget=4000",
           f"--print-to-pdf={tmp}", html_path.resolve().as_uri()]
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=180)
    if not tmp.exists() or tmp.stat().st_size == 0:
        print(p.stdout[-2000:], p.stderr[-2000:])
        sys.exit("PDF 生成失败")
    try:
        os.replace(tmp, pdf)
    except PermissionError:
        sys.exit(f"PDF 被其他程序占用（如预览面板），请关闭后重试；新文件已保留在 {tmp}")
    print(f"已生成 {pdf}（{pdf.stat().st_size // 1024} KB）")
    return pdf


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--no-pdf", action="store_true")
    ap.add_argument("--pdf-only", action="store_true")
    a = ap.parse_args()
    html = REP / "report.html"
    if not a.pdf_only:
        html = build_html()
    if not a.no_pdf:
        to_pdf(html)
