#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
把每次运行里失败测试方法的源码片段与断言消息汇总成一份可判读的清单，
用于报告第 3 节的人工归因（区分「规格-实现冲突」与「测试自身写错」）。

输出 report/failures_detail.md

用法  python experiment/inspect_failures.py
"""

import csv
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "experiment/results"
OUT = ROOT / "report/failures_detail.md"

LINE = re.compile(r"^\[ERROR\]\s+([\w.$]+)\.([\w$]+)\s+--\s+Time elapsed.*?<<<\s+(FAILURE|ERROR)!")


def rows():
    f = RES / "results.csv"
    return [r for r in csv.DictReader(open(f, encoding="utf-8-sig"))
            if not (r.get("model") or "").startswith("fixture")]


def failed_methods(log_path):
    if not log_path.exists():
        return []
    lines = log_path.read_text(encoding="utf-8", errors="replace").splitlines()
    out, cur = [], None
    for ln in lines:
        m = LINE.search(ln)
        if m:
            cur = [m.group(2), ""]
            out.append(cur)
            continue
        if cur and not cur[1]:
            s = ln.strip()
            if s and not s.startswith("at ") and not s.startswith("[ERROR] net.mooctest"):
                cur[1] = s[:240]
    return [(n, m) for n, m in out]


def method_source(java, name):
    i = java.find("void " + name + "(")
    if i < 0:
        i = java.find(name + "(")
        if i < 0:
            return "(未找到方法体)"
    start = java.rfind("\n", 0, i)
    # 向上带两行（注解/注释）
    for _ in range(2):
        j = java.rfind("\n", 0, start)
        if j > 0:
            start = j
    ob = java.find("{", i)
    depth, k = 0, ob
    while k < len(java):
        if java[k] == "{":
            depth += 1
        elif java[k] == "}":
            depth -= 1
            if depth == 0:
                break
        k += 1
    return java[start:k + 1]


def main():
    L = ["# 失败用例取证清单", "",
         "每条包含：条件/重复/被测类、失败方法、断言消息、方法源码。用于人工判定失败性质。", ""]
    n = 0
    for r in rows():
        if r["compile_ok"] != "1" or r["suite_pass"] == "1":
            continue
        d = RES / r["condition"] / f"rep{r['repeat']}" / r["target"]
        jf = d / "test.java"
        java = jf.read_text(encoding="utf-8") if jf.exists() else ""
        for name, msg in failed_methods(d / "mvn_test.log"):
            n += 1
            L += [f"## {n}. {r['condition']} / rep{r['repeat']} / {r['target']} :: `{name}`", "",
                  f"- 断言消息：`{msg or '（无）'}`", "", "```java",
                  method_source(java, name).strip(), "```", ""]
    L.append(f"共 {n} 条失败方法。")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(L), encoding="utf-8")
    print(f"共 {n} 条失败方法，已写入 {OUT}")


if __name__ == "__main__":
    main()
