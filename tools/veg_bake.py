#!/usr/bin/env python3
"""Bake Laurie's line icons (design/veg-icons/source) into tiny strings for Season.java.
Each icon becomes straight-edged outlines on an 86 x 86 grid, two characters a corner. The Mac does the work;
the stick only joins the dots. Run: python3 tools/veg_bake.py [tolerance]   (prints Java, and writes a preview)"""
import os, re, sys, zlib
from fontTools.svgLib.path import parse_path
from fontTools.pens.recordingPen import RecordingPen
HERE = os.path.join(os.path.dirname(__file__), "..", "design", "veg-icons")
TOL = float(sys.argv[1]) if len(sys.argv) > 1 else 0.4
GRID = 85
ICONS = ["leek", "carrot", "broccoli", "strawberry", "eggplant", "corn", "mango", "food", "avocados", "paprika", "lettuce"]

def cubic(p0, p1, p2, p3, n=10):
    for i in range(1, n + 1):
        t = i / n; u = 1 - t
        yield (u*u*u*p0[0] + 3*u*u*t*p1[0] + 3*u*t*t*p2[0] + t*t*t*p3[0], u*u*u*p0[1] + 3*u*u*t*p1[1] + 3*u*t*t*p2[1] + t*t*t*p3[1])

def flatten(d):
    pen = RecordingPen(); parse_path(d, pen)
    subs, cur = [], []
    for op, a in pen.value:
        if op == "moveTo":
            if cur: subs.append(cur)
            cur = [a[0]]
        elif op == "lineTo": cur.append(a[0])
        elif op == "curveTo": cur.extend(cubic(cur[-1], *a))
        elif op == "qCurveTo":
            p0 = cur[-1]; c, p = a[0], a[-1]
            cur.extend(cubic(p0, (p0[0] + 2/3*(c[0]-p0[0]), p0[1] + 2/3*(c[1]-p0[1])), (p[0] + 2/3*(c[0]-p[0]), p[1] + 2/3*(c[1]-p[1])), p))
    if cur: subs.append(cur)
    return subs

def rdp(pts, tol):
    if len(pts) < 3: return pts
    (x1, y1), (x2, y2) = pts[0], pts[-1]
    dx, dy = x2 - x1, y2 - y1; L = (dx*dx + dy*dy) ** 0.5 or 1e-9
    best, at = 0, 0
    for i in range(1, len(pts) - 1):
        d = abs(dy*(pts[i][0]-x1) - dx*(pts[i][1]-y1)) / L if L > 1e-6 else ((pts[i][0]-x1)**2 + (pts[i][1]-y1)**2) ** 0.5
        if d > best: best, at = d, i
    if best <= tol: return [pts[0], pts[-1]]
    return rdp(pts[:at+1], tol)[:-1] + rdp(pts[at:], tol)

def ch(v):
    v = max(0, min(GRID, int(round(v))))
    return chr(40 + v + (1 if v >= 52 else 0))      # 40..126, skipping the backslash

def bake(slug):
    f = [p for p in os.listdir(os.path.join(HERE, "source")) if p.endswith("-" + slug + ".svg")][0]
    svg = open(os.path.join(HERE, "source", f)).read()
    tx = sum(float(m.group(1)) for m in re.finditer(r'transform="translate\(([-\d.]+),([-\d.]+)\)"', svg))
    ty = sum(float(m.group(2)) for m in re.finditer(r'transform="translate\(([-\d.]+),([-\d.]+)\)"', svg))
    vb = float(re.search(r'viewBox="0 0 ([\d.]+)', svg).group(1))
    parts = {"line": [], "accent": []}
    for m in re.finditer(r'<path[^>]*?>', svg, re.S):
        tag = m.group(0)
        d = re.search(r'\sd="([^"]*)"', tag).group(1)
        which = "line" if "fill:#333333" in tag else "accent"
        for sub in flatten(d):
            pts = [((x + tx) * GRID / vb, (y + ty) * GRID / vb) for x, y in sub]
            if pts[0] == pts[-1]: pts = pts[:-1]
            mid = len(pts) // 2                       # a closed ring: simplify it as two halves
            pts = rdp(pts[:mid+1], TOL)[:-1] + rdp(pts[mid:] + [pts[0]], TOL)[:-1]
            out, last = "", None
            for x, y in pts:
                c = ch(x) + ch(y)
                if c != last: out += c
                last = c
            if len(out) >= 6: parts[which].append(out)
    return " ".join(parts["line"]) + "!" + " ".join(parts["accent"])

def decode(s):
    val = lambda c: ord(c) - 40 - (1 if ord(c) > 92 else 0)
    return [[[(val(r[i]), val(r[i+1])) for i in range(0, len(r), 2)] for r in half.split(" ") if r] for half in s.split("!")]

if __name__ == "__main__":
    baked = [bake(s) for s in ICONS]
    total = sum(len(b) for b in baked)
    print("// baked by tools/veg_bake.py, tolerance %.2f: %d characters, about %d bytes once packed" % (TOL, total, len(zlib.compress("".join(baked).encode(), 9))))
    for s, b in zip(ICONS, baked): print('        "%s",   // %s %d' % (b.replace('"', '\\"'), s, len(b)))
    # A preview, drawn exactly as the stick will draw it: straight edges, even-odd fill, 96 px.
    cells = []
    for i, b in enumerate(baked):
        line, accent = decode(b)
        g = '<g transform="translate(%d,12) scale(%f)">' % (16 + i * 120, 96 / GRID)
        for rings, col in ((accent, "#AAEA49"), (line, "#EEF1F6")):
            g += '<path fill-rule="evenodd" fill="%s" d="%s"/>' % (col, " ".join("M" + " L".join("%d,%d" % p for p in r) + "Z" for r in rings))
        cells.append(g + "</g>")
    open(os.path.join(HERE, "baked-preview.svg"), "w").write('<svg xmlns="http://www.w3.org/2000/svg" width="%d" height="120"><rect width="100%%" height="100%%" fill="#1C2433"/>%s</svg>' % (16 + 120 * len(baked), "".join(cells)))
