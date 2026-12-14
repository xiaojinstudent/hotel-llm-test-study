#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
离线重算功能覆盖率（指标 1）。

背景：功能点的「证据代码行」里含方法签名行、右花括号，这些行 JaCoCo 记为 ci=0
（无可执行指令），若要求它们「已覆盖」会把该功能点永久判为未覆盖。
本脚本按「只判定有指令的行」的口径，用每次运行已保存的 jacoco.xml 重算
fp_covered / fp_total / fp_cov_pct，并原地更新 results.csv，不必重跑模型。

用法  python experiment/recompute_fp.py
"""

import csv
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "experiment/results"
CSV = RES / "results.csv"


def parse_ranges(spec):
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


def load_fps():
    rows = list(csv.DictReader(open(ROOT / "experiment/data/functional_points.csv", encoding="utf-8-sig")))
    by_class = {}
    for r in rows:
        r["lines"] = parse_ranges(r["evidence_lines"])
        by_class.setdefault(r["class"], []).append(r)
    return by_class


def lines_of(xml_path, simple):
    """返回 (已覆盖行集合, 可执行行集合)"""
    root = ET.parse(xml_path).getroot()
    cov, exe = set(), set()
    for sf in root.iter("sourcefile"):
        if sf.get("name") != simple + ".java":
            continue
        for ln in sf.findall("line"):
            nr = int(ln.get("nr"))
            mi, ci = int(ln.get("mi", 0)), int(ln.get("ci", 0))
            if mi + ci > 0:
                exe.add(nr)
            if ci > 0:
                cov.add(nr)
    return cov, exe


def main():
    fps = load_fps()
    rows = list(csv.DictReader(open(CSV, encoding="utf-8-sig")))
    fields = list(rows[0].keys())
    changed = 0
    for r in rows:
        cls = r["target"]
        xml = RES / r["condition"] / f"rep{r['repeat']}" / cls / "jacoco.xml"
        if not xml.exists():
            continue
        cov, exe = lines_of(xml, cls)
        n = 0
        for fp in fps.get(cls, []):
            need = [l for l in fp["lines"] if l in exe]
            if need and all(l in cov for l in need):
                n += 1
        total = len(fps.get(cls, []))
        r["fp_covered"] = n
        r["fp_total"] = total
        r["fp_cov_pct"] = round(100.0 * n / total, 1) if total else ""
        changed += 1
    with open(CSV, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.DictWriter(f, fieldnames=fields)
        w.writeheader()
        w.writerows(rows)
    print(f"已用新口径重算 {changed} 次运行的功能覆盖率，写回 {CSV}")


if __name__ == "__main__":
    main()
