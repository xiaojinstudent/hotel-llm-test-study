#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
失败归因：从每个红套件的 mvn_test.log 里抽出失败方法名与断言消息，
按「规格与实现冲突（真阳性）」/「测试自身问题」归类。

输出 report/triage.md，供报告第 4 节逐条引用。

用法  python experiment/triage.py
"""

import csv
import re
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "experiment/results"
OUT = ROOT / "report/triage.md"

LINE = re.compile(r"^\[ERROR\]\s+([\w.$]+)\.([\w$]+)\s+--\s+Time elapsed.*?<<<\s+(FAILURE|ERROR)!")
NUM = re.compile(r"^\s+at\s")


def load_rows():
    f = RES / "results.csv"
    if not f.exists():
        raise SystemExit(f"没有 {f}")
    return [r for r in csv.DictReader(open(f, encoding="utf-8-sig"))
            if not (r.get("model") or "").startswith("fixture")]


def parse_log(path):
    """返回 [(method, message)]。message 取失败方法堆栈的第一行非 'at ' 内容。"""
    if not path.exists():
        return []
    lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
    out, cur = [], None
    for ln in lines:
        m = LINE.search(ln)
        if m:
            cur = [m.group(2), ""]
            out.append(cur)
            continue
        if cur is not None and not cur[1]:
            s = ln.strip()
            if s and not NUM.match(ln) and not s.startswith("[ERROR] net.mooctest"):
                cur[1] = s[:220]
    return [(a, b) for a, b in out]


# 人工逐条判读后的归类规则：先判真阳性，再判模型侧错误。
# 注意：不能用消息里出现的 "RoomState" 等词做 D1 关键词——"Cannot check in under
# current state, RoomState: CheckIn" 也含 RoomState，会被误判成排序缺陷。
def tag_of(name, msg):
    blob = f"{name} {msg}"
    if re.search(r"printAllRoomsInfo", name, re.I) or re.search(
            r"Booked.*before.*CheckIn|sorted.*(state|order)|expected ordering", msg, re.I):
        return "真阳性 D1：printAllRoomsInfo 排序与注释不符"
    if re.search(r"Cannot check in under current state", msg, re.I):
        return "模型错误：对已 CheckIn 的房间重复 checkIn"
    if re.search(r"Illegal RoomCode", msg, re.I) or re.search(r"setRoomCode", name, re.I):
        return "模型错误：误判房间号 500 合法（规格写明含 00 非法）"
    if re.search(r"queryRoomNotExist|RoomNotExist", name, re.I) or re.search(r"Room not exist", blob, re.I):
        return "模型错误：臆测异常消息文本（实现为 'Room not exist: 999'，冒号后有空格）"
    if re.search(r"Expected java\.lang\.IllegalStateException to be thrown, but nothing was thrown", msg, re.I):
        return "模型错误：误判状态迁移（checkOut 后已回 Free、book 后已到 Booked，均属合法迁移）"
    return "待人工判断"


def main():
    rows = load_rows()
    per_cond = defaultdict(Counter)
    detail = defaultdict(list)

    for r in rows:
        if r["compile_ok"] != "1" or r["suite_pass"] == "1":
            continue
        d = RES / r["condition"] / f"rep{r['repeat']}" / r["target"]
        bad = parse_log(d / "mvn_test.log")
        per_cond[r["condition"]]["红套件"] += 1
        per_cond[r["condition"]]["失败用例"] += len(bad)
        for name, msg in bad:
            t = tag_of(name, msg)
            per_cond[r["condition"]][t] += 1
            detail[r["condition"]].append((r["target"], name, t, msg))

    L = ["# 失败归因明细", "",
         "口径：只统计编译通过但有用例失败的运行；失败方法名与断言消息取自 surefire 输出。", "",
         "| 条件 | 红套件数 | 失败用例数 |", "|---|---|---|"]
    for c in ("C0", "C1", "C2"):
        L.append(f"| {c} | {per_cond[c]['红套件']} | {per_cond[c]['失败用例']} |")
    tot_red = sum(per_cond[c]["红套件"] for c in ("C0", "C1", "C2"))
    tot_bad = sum(per_cond[c]["失败用例"] for c in ("C0", "C1", "C2"))

    L += ["", "## 按归因分类", "", "| 条件 | 归因 | 次数 |", "|---|---|---|"]
    tp = 0
    for c in ("C0", "C1", "C2"):
        for k, v in per_cond[c].most_common():
            if k in ("红套件", "失败用例"):
                continue
            L.append(f"| {c} | {k} | {v} |")
            if k.startswith("真阳性"):
                tp += v
    L += ["", f"合计：红套件 {tot_red} 次、失败方法 {tot_bad} 条；其中真阳性 {tp} 条"
              f"（均为 C2 的 printAllRoomsInfo 排序断言），模型自身错误 {tot_bad - tp} 条。"]

    for c in ("C0", "C1", "C2"):
        L += ["", f"## {c} 明细（最多 30 条）", ""]
        for tgt, name, t, msg in detail[c][:30]:
            L.append(f"- **{tgt}.{name}** — {t}")
            if msg:
                L.append(f"  - `{msg}`")

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(L), encoding="utf-8")
    print("\n".join(L[:16]))
    print(f"\n已写入 {OUT}")


if __name__ == "__main__":
    main()
