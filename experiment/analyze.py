#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
把 experiment/results/results.csv 汇总成：
  report/summary.json      各条件的指标均值/中位数/标准差、配对检验、逐类对比
  report/fig1_metrics.svg  指标 1/2/3 的分组柱状图（均值 ± 标准差）
  report/fig2_scatter.svg  行覆盖率 vs 变异得分散点图
  report/fig3_cost.svg     每条件的 token 成本与"每提升 1pt 变异得分"的成本
  report/tables.md         可直接粘进报告的表格

不依赖 matplotlib：图表用纯 SVG 生成，便于直接嵌进 HTML 再打印成 PDF。
"""

import csv
import json
import math
import statistics
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "experiment/results/results.csv"
OUT = ROOT / "report"
CONDS = ["C0", "C1", "C2"]
LABEL = {"C0": "C0 无注释源码", "C1": "C1 含 Javadoc", "C2": "C2 +规格清单与隔离"}
COLOR = {"C0": "#8a8f98", "C1": "#3b7dd8", "C2": "#d1495b"}

INK = "#1f2328"
MUTED = "#6b7280"
GRID = "#e5e7eb"


def rows():
    if not DATA.exists():
        raise SystemExit(f"没有找到 {DATA}")
    rows_ = list(csv.DictReader(open(DATA, encoding="utf-8-sig")))
    # 过滤掉用样例文件验证链路时写进去的行（model=fixture），它们不是实验数据
    return [r for r in rows_ if not (r.get("model") or "").startswith("fixture")]


def fnum(x):
    try:
        if x is None or x == "":
            return None
        return float(x)
    except (TypeError, ValueError):
        return None


def stats(vals):
    vals = [v for v in vals if v is not None]
    if not vals:
        return {"n": 0, "mean": None, "median": None, "sd": None}
    n = len(vals)
    mean = sum(vals) / n
    sd = math.sqrt(sum((v - mean) ** 2 for v in vals) / (n - 1)) if n > 1 else 0.0
    # 必须用 statistics.median：偶数个值时上中位会把 [60, 100] 算成 100，掩盖低分
    return {"n": n, "mean": round(mean, 1), "median": round(float(statistics.median(vals)), 1),
            "sd": round(sd, 1)}


def sign_test(a, b):
    """配对符号检验（双侧），返回 (胜场, 负场, p)。用于 n 较小的逐类配对比较。"""
    pairs = [(x, y) for x, y in zip(a, b) if x is not None and y is not None and x != y]
    n = len(pairs)
    if n == 0:
        return 0, 0, None
    wins = sum(1 for x, y in pairs if x > y)
    losses = n - wins
    k = min(wins, losses)
    tail = sum(math.comb(n, i) for i in range(0, k + 1)) / (2 ** n)
    return wins, losses, round(min(1.0, 2 * tail), 4)


def aggregate(rs):
    out = {}
    by_cond = defaultdict(list)
    for r in rs:
        by_cond[r["condition"]].append(r)

    for c in CONDS:
        sub = by_cond.get(c, [])
        valid = [r for r in sub if fnum(r["mutation_score"]) is not None]
        out[c] = {
            "runs": len(sub),
            "compile_rate": round(100.0 * sum(int(r["compile_ok"] or 0) for r in sub) / len(sub), 1) if sub else None,
            "suite_pass_rate": round(100.0 * sum(int(r["suite_pass"] or 0) for r in sub) / len(sub), 1) if sub else None,
            "line_cov": stats([fnum(r["line_cov_pct"]) for r in sub]),
            "branch_cov": stats([fnum(r["branch_cov_pct"]) for r in sub]),
            "fp_cov": stats([fnum(r["fp_cov_pct"]) for r in sub]),
            "mutation": stats([fnum(r["mutation_score"]) for r in valid]),
            "mutation_n": len(valid),
            "tokens": stats([fnum(r["tokens_total"]) for r in sub]),
            "mutants": stats([fnum(r["mutants"]) for r in valid]),
            "note_counts": {
                "pruned": sum(1 for r in sub if (r["note"] or "").startswith("red_suite_pruned")),
                "unprunable": sum(1 for r in sub if (r["note"] or "") == "red_suite_unprunable"),
                "compile_error": sum(1 for r in sub if (r["note"] or "") == "compile_error"),
                "clean": sum(1 for r in sub if not (r["note"] or "")),
            },
        }

    # 逐类（跨重复取均值）配对比较。用均值而非中位数：3 次重复下中位数会丢掉变异幅度
    per_class = {}
    for c in CONDS:
        d = defaultdict(lambda: defaultdict(list))
        for r in by_cond.get(c, []):
            d[r["target"]]["fp"].append(fnum(r["fp_cov_pct"]))
            d[r["target"]]["line"].append(fnum(r["line_cov_pct"]))
            d[r["target"]]["mut"].append(fnum(r["mutation_score"]))
        per_class[c] = {}
        for k, vv in d.items():
            per_class[c][k] = {}
            for m, vs in vv.items():
                ok = [v for v in vs if v is not None]
                per_class[c][k][m] = round(sum(ok) / len(ok), 1) if ok else None

    tests = {}
    classes = sorted(set(r["target"] for r in rs))
    for metric in ("fp", "line", "mut"):
        for a, b in (("C0", "C2"), ("C0", "C1"), ("C1", "C2")):
            xs = [per_class[a].get(k, {}).get(metric) for k in classes]
            ys = [per_class[b].get(k, {}).get(metric) for k in classes]
            w, l, p = sign_test(xs, ys)
            tests[f"{metric}:{a}>{b}"] = {"wins": w, "losses": l, "p": p, "n": w + l}

    return {"conditions": out, "per_class": per_class, "sign_tests": tests,
            "classes": classes, "total_runs": len(rs)}


# ---------------------------------------------------------------- SVG 图

def svg_header(w, h):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="100%" '
            f'font-family="-apple-system,Segoe UI,Noto Sans CJK SC,sans-serif">')


def grouped_bars(series, title, ymax=100, ylab="%"):
    """series: [(label, [(cond, mean, sd), ...]), ...]"""
    W, H = 520, 148
    left, right, top, bottom = 44, 12, 26, 36
    pw, ph = W - left - right, H - top - bottom
    s = [svg_header(W, H)]
    s.append(f'<text x="{left}" y="15" font-size="12" fill="{INK}" font-weight="600">{title}</text>')
    # 纵轴留 12% 余量，避免 100% 柱子的误差棒被顶部裁掉
    smax = ymax * 1.12
    steps = 4
    for i in range(steps + 1):
        v = ymax * i / steps
        y = top + ph - ph * v / smax
        s.append(f'<line x1="{left}" y1="{y:.1f}" x2="{W-right}" y2="{y:.1f}" stroke="{GRID}" stroke-width="1"/>')
        s.append(f'<text x="{left-6}" y="{y+3.5:.1f}" font-size="9" fill="{MUTED}" text-anchor="end">{v:.0f}</text>')
    ngroups = len(series)
    gw = pw / ngroups
    bw = 18
    gap = 4
    for gi, (glabel, bars) in enumerate(series):
        gx = left + gi * gw
        cx = gx + gw / 2
        total = len(bars) * bw + (len(bars) - 1) * gap
        for bi, (cond, mean, sd) in enumerate(bars):
            if mean is None:
                continue
            x = cx - total / 2 + bi * (bw + gap)
            h = ph * mean / smax
            y = top + ph - h
            s.append(f'<rect x="{x:.1f}" y="{y:.1f}" width="{bw}" height="{h:.1f}" fill="{COLOR[cond]}" rx="1.5"/>')
            if sd:
                shy = ph * sd / smax
                s.append(f'<line x1="{x+bw/2:.1f}" y1="{y-shy:.1f}" x2="{x+bw/2:.1f}" y2="{y+shy:.1f}" '
                         f'stroke="{INK}" stroke-width="1"/>')
                s.append(f'<line x1="{x+bw/2-3:.1f}" y1="{y-shy:.1f}" x2="{x+bw/2+3:.1f}" y2="{y-shy:.1f}" stroke="{INK}" stroke-width="1"/>')
                s.append(f'<line x1="{x+bw/2-3:.1f}" y1="{y+shy:.1f}" x2="{x+bw/2+3:.1f}" y2="{y+shy:.1f}" stroke="{INK}" stroke-width="1"/>')
            s.append(f'<text x="{x+bw/2:.1f}" y="{y-4:.1f}" font-size="8.5" fill="{INK}" text-anchor="middle">{mean:.0f}</text>')
        s.append(f'<text x="{cx:.1f}" y="{top+ph+15:.1f}" font-size="10" fill="{INK}" text-anchor="middle">{glabel}</text>')
    # 图例
    lx = left
    for c in CONDS:
        s.append(f'<rect x="{lx}" y="{H-20}" width="9" height="9" fill="{COLOR[c]}" rx="1"/>')
        s.append(f'<text x="{lx+13}" y="{H-12}" font-size="9.5" fill="{MUTED}">{LABEL[c]}</text>')
        lx += 155
    s.append("</svg>")
    return "".join(s)


def scatter(points, title="行覆盖率与变异得分的关系"):
    """points: [(line_cov, mut_score, cond)]"""
    W, H = 520, 236
    left, right, top, bottom = 46, 12, 24, 46
    pw, ph = W - left - right, H - top - bottom
    s = [svg_header(W, H)]
    s.append(f'<text x="{left}" y="15" font-size="12" fill="{INK}" font-weight="600">{title}</text>')
    for i in range(5):
        v = 100 * i / 4
        y = top + ph - ph * i / 4
        s.append(f'<line x1="{left}" y1="{y:.1f}" x2="{W-right}" y2="{y:.1f}" stroke="{GRID}" stroke-width="1"/>')
        s.append(f'<text x="{left-6}" y="{y+3.5:.1f}" font-size="9" fill="{MUTED}" text-anchor="end">{v:.0f}</text>')
        x = left + pw * i / 4
        s.append(f'<text x="{x:.1f}" y="{top+ph+14:.1f}" font-size="9" fill="{MUTED}" text-anchor="middle">{v:.0f}</text>')
    for lc, ms, c in points:
        if lc is None or ms is None:
            continue
        x = left + pw * lc / 100
        y = top + ph - ph * ms / 100
        s.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="3.2" fill="{COLOR[c]}" fill-opacity="0.75" stroke="#fff" stroke-width="0.8"/>')
    s.append(f'<text x="{left+pw/2:.1f}" y="{top+ph+30:.1f}" font-size="9.5" fill="{MUTED}" text-anchor="middle">JaCoCo 行覆盖率 (%)</text>')
    s.append(f'<text x="12" y="{top+ph/2:.1f}" font-size="9.5" fill="{MUTED}" text-anchor="middle" '
             f'transform="rotate(-90 12 {top+ph/2:.1f})">PIT 变异得分 (%)</text>')
    lx = left
    for c in CONDS:
        s.append(f'<circle cx="{lx+4}" cy="{H-10}" r="3.5" fill="{COLOR[c]}"/>')
        s.append(f'<text x="{lx+12}" y="{H-7}" font-size="9.5" fill="{MUTED}">{LABEL[c]}</text>')
        lx += 155
    s.append("</svg>")
    return "".join(s)


def cost_bars(items, title="生成成本与单位收益成本"):
    """items: [(cond, tokens_mean, cost_per_point)]"""
    W, H = 520, 232
    left, right, top, bottom = 52, 16, 26, 58
    pw, ph = W - left - right, H - top - bottom
    s = [svg_header(W, H)]
    s.append(f'<text x="{left}" y="15" font-size="12" fill="{INK}" font-weight="600">{title}</text>')
    vmax = max([abs(i[1] or 0) for i in items] + [1]) * 1.25
    unit = (lambda v: f"{v/1000:.1f}k") if vmax >= 1000 else (lambda v: f"{v:.0f}")
    for i in range(5):
        v = vmax * i / 4
        y = top + ph - ph * i / 4
        s.append(f'<line x1="{left}" y1="{y:.1f}" x2="{W-right}" y2="{y:.1f}" stroke="{GRID}" stroke-width="1"/>')
        s.append(f'<text x="{left-6}" y="{y+3.5:.1f}" font-size="8.5" fill="{MUTED}" text-anchor="end">{unit(v)}</text>')
    bw = 46
    n = len(items)
    for i, (c, tk, cpp) in enumerate(items):
        tk = tk or 0
        cx = left + pw * (i + 0.5) / n
        h = ph * tk / vmax
        y = top + ph - h
        s.append(f'<rect x="{cx-bw/2:.1f}" y="{y:.1f}" width="{bw}" height="{h:.1f}" fill="{COLOR[c]}" rx="2"/>')
        s.append(f'<text x="{cx:.1f}" y="{y-4:.1f}" font-size="9" fill="{INK}" text-anchor="middle">{unit(tk)}</text>')
        s.append(f'<text x="{cx:.1f}" y="{top+ph+14:.1f}" font-size="9.5" fill="{INK}" text-anchor="middle">{c}</text>')
        if cpp is not None:
            s.append(f'<text x="{cx:.1f}" y="{top+ph+27:.1f}" font-size="8.5" fill="{MUTED}" text-anchor="middle">每提升1pt: {cpp:.0f} tok</text>')
    s.append(f'<text x="{left}" y="{H-6}" font-size="8.5" fill="{MUTED}">柱高＝平均 token；小字＝相对 C0 每提升 1pt 变异得分的额外 token</text>')
    s.append("</svg>")
    return "".join(s)


def main():
    rs = rows()
    agg = aggregate(rs)
    OUT.mkdir(parents=True, exist_ok=True)

    c = agg["conditions"]
    fig1 = grouped_bars([
        ("指标1 功能覆盖率", [(k, c[k]["fp_cov"]["mean"], c[k]["fp_cov"]["sd"]) for k in CONDS]),
        ("指标2 行覆盖率", [(k, c[k]["line_cov"]["mean"], c[k]["line_cov"]["sd"]) for k in CONDS]),
        ("指标3 变异得分", [(k, c[k]["mutation"]["mean"], c[k]["mutation"]["sd"]) for k in CONDS]),
    ], "三个条件在指标 1/2/3 上的表现（均值 ± 标准差）")
    (OUT / "fig1_metrics.svg").write_text(fig1, encoding="utf-8")

    pts = [(fnum(r["line_cov_pct"]), fnum(r["mutation_score"]), r["condition"]) for r in rs]
    (OUT / "fig2_scatter.svg").write_text(scatter(pts), encoding="utf-8")

    base_mut = c["C0"]["mutation"]["mean"]
    base_tok = c["C0"]["tokens"]["mean"] or 0
    items = []
    for k in CONDS:
        mut, tok = c[k]["mutation"]["mean"], c[k]["tokens"]["mean"]
        cpp = (tok - base_tok) / (mut - base_mut) if (mut is not None and base_mut is not None
                                                     and mut > base_mut and k != "C0") else None
        items.append((k, tok, cpp))
    (OUT / "fig3_cost.svg").write_text(cost_bars(items), encoding="utf-8")

    agg["cost_per_point"] = {k: v for k, _, v in items}
    (OUT / "summary.json").write_text(json.dumps(agg, ensure_ascii=False, indent=2), encoding="utf-8")

    # 供报告直接抄的表格
    L = ["| 条件 | 生成次数 | 编译通过率 | 用例全通过率 | 功能覆盖率 | 行覆盖率 | 分支覆盖率 | 变异得分 | 平均 token |",
         "|---|---|---|---|---|---|---|---|---|"]
    for k in CONDS:
        d = c[k]
        def P(x):
            return "—" if x is None else f"{x:.1f}%"
        L.append(f"| {LABEL[k]} | {d['runs']} | {P(d['compile_rate'])} | {P(d['suite_pass_rate'])} | "
                 f"{P(d['fp_cov']['mean'])} | {P(d['line_cov']['mean'])} | {P(d['branch_cov']['mean'])} | "
                 f"{P(d['mutation']['mean'])} (n={d['mutation_n']}) | "
                 f"{'—' if d['tokens']['mean'] is None else str(round(d['tokens']['mean']))} |")
    L.append("")
    L.append("| 类 | C0 功能 | C1 功能 | C2 功能 | C0 变异 | C1 变异 | C2 变异 |")
    L.append("|---|---|---|---|---|---|---|")
    for k in agg["classes"]:
        row = [k]
        for m in ("fp", "fp", "fp", "mut", "mut", "mut"):
            pass
        vals = []
        for cond in CONDS:
            vals.append(agg["per_class"][cond].get(k, {}).get("fp"))
        for cond in CONDS:
            vals.append(agg["per_class"][cond].get(k, {}).get("mut"))
        L.append("| " + k + " | " + " | ".join("—" if v is None else f"{v:.1f}" for v in vals) + " |")
    L.append("")
    L.append("配对符号检验（逐类均值，n=7）：")
    for k, v in agg["sign_tests"].items():
        L.append(f"- {k}: 胜 {v['wins']} / 负 {v['losses']}, p={v['p']}")
    (OUT / "tables.md").write_text("\n".join(L), encoding="utf-8")

    print("\n".join(L[:8]))
    print(f"\n已写入 {OUT}/summary.json, fig1~3.svg, tables.md")


if __name__ == "__main__":
    main()
