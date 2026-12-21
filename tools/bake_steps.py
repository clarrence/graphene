#!/usr/bin/env python3
"""Bake Laurie's own Lottie "Kids_01_Steps_v4" for Dillian's empty shelf (19 Dec 2026: "this can play on Dillians empty screen for now").

No Lottie player goes into gra-phene (CLAUDE.md amendment 2). This evaluates the Lottie here on the Mac, once, and writes
res/raw/steps.bin, which Steps.java draws with plain Canvas paths. PRIVATE: TTGI-derived, for the stick only (amendment 45).

What the file holds (big-endian):
  short width, height, frames, fps, shapes
  per shape: byte colour slot (0 person colour, 1 navy, 2 pale ground), byte verts, byte animated path (0/1)
  per shape, per channel, per frame: the change from the frame before (the first frame from 0), zigzag, 7 bits a byte:
    5 placement channels (turn in 1/64 degree, x scale and y scale x 4096, x and y x 8), then verts x 6 path channels
    (x y, in x y, out x y, x 8; in and out are offsets, as in Lottie). A still path keeps one frame only.
Holds give long runs of zero bytes; the APK's zip squeezes them.
Run: python3 tools/bake_steps.py
"""
import json, math, os, struct, sys

SRC = "/Volumes/WorkDrive-2TB/Dropbox/WORK/WaterMelon_Laurie/26051_Carina_TTGI_Laurie/RENDERS/Kids_01_Steps_v4.json"
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "res", "raw", "steps.bin")

d = json.load(open(SRC))
FR, OP, W, H = d["fr"], d["op"], d["w"], d["h"]
layers = {L["ind"]: L for L in d["layers"]}

def bez(x1, y1, x2, y2, x):
    """Lottie easing: y on the cubic (0,0)(x1,y1)(x2,y2)(1,1) where its x is x."""
    lo, hi = 0.0, 1.0
    for _ in range(40):
        t = (lo + hi) / 2
        bx = 3 * (1 - t) ** 2 * t * x1 + 3 * (1 - t) * t * t * x2 + t ** 3
        if bx < x: lo = t
        else: hi = t
    t = (lo + hi) / 2
    return 3 * (1 - t) ** 2 * t * y1 + 3 * (1 - t) * t * t * y2 + t ** 3

def pick(v, j):
    return v[j] if isinstance(v, list) and j < len(v) else (v[0] if isinstance(v, list) else v)

def lerp_shape(a, b, u):
    return {k: [[pa[0] + (pb[0] - pa[0]) * u, pa[1] + (pb[1] - pa[1]) * u] for pa, pb in zip(a[k], b[k])] for k in ("v", "i", "o")}

def value(prop, f):
    """A Lottie property at frame f: numbers, lists, or a shape {v,i,o}."""
    if not prop.get("a"):
        return prop["k"]
    ks = prop["k"]
    if f <= ks[0]["t"]:
        return ks[0]["s"][0] if isinstance(ks[0]["s"][0], dict) else ks[0]["s"]
    for n in range(len(ks) - 1):
        k0, k1 = ks[n], ks[n + 1]
        if k0["t"] <= f < k1["t"]:
            s0 = k0["s"]; s1 = k1.get("s", k0.get("e"))
            if k0.get("h"):
                return s0[0] if isinstance(s0[0], dict) else s0
            x = (f - k0["t"]) / (k1["t"] - k0["t"])
            if isinstance(s0[0], dict):
                u = bez(pick(k0["o"]["x"], 0), pick(k0["o"]["y"], 0), pick(k0["i"]["x"], 0), pick(k0["i"]["y"], 0), x)
                return lerp_shape(s0[0], s1[0], u)
            out = []
            spatial = "to" in k0 and any(abs(c) > 1e-9 for c in k0["to"] + k0["ti"])
            if spatial:      # a curved move: one easing, along the bezier from s0 to s1 (by t, close enough at 24 fps)
                u = bez(pick(k0["o"]["x"], 0), pick(k0["o"]["y"], 0), pick(k0["i"]["x"], 0), pick(k0["i"]["y"], 0), x)
                p0, p3 = s0, s1
                p1 = [p0[j] + k0["to"][j] for j in range(len(p0))]
                p2 = [p3[j] + k0["ti"][j] for j in range(len(p0))]
                return [(1 - u) ** 3 * p0[j] + 3 * (1 - u) ** 2 * u * p1[j] + 3 * (1 - u) * u * u * p2[j] + u ** 3 * p3[j] for j in range(len(p0))]
            for j in range(len(s0)):
                u = bez(pick(k0["o"]["x"], j), pick(k0["o"]["y"], j), pick(k0["i"]["x"], j), pick(k0["i"]["y"], j), x)
                out.append(s0[j] + (s1[j] - s0[j]) * u)
            return out
    last = ks[-1].get("s", ks[-2].get("e"))
    return last[0] if isinstance(last[0], dict) else last

def num(v): return v[0] if isinstance(v, list) else v

def mul(m, n):
    a, b, c, dd, e, f = m; A, B, C, D, E, F = n
    return (a * A + c * B, b * A + dd * B, a * C + c * D, b * C + dd * D, a * E + c * F + e, b * E + dd * F + f)

def local(ks, f):
    """translate(p) rotate(r) scale(s) translate(-a), as a 2-D affine (a b c d e f) in Lottie's y-down space."""
    p = value(ks["p"], f); a = value(ks["a"], f); s = value(ks["s"], f); r = math.radians(num(value(ks["r"], f)))
    sx, sy = s[0] / 100, s[1] / 100
    cs, sn = math.cos(r), math.sin(r)
    m = (cs * sx, sn * sx, -sn * sy, cs * sy, 0, 0)
    m = (m[0], m[1], m[2], m[3], p[0] - (m[0] * a[0] + m[2] * a[1]), p[1] - (m[1] * a[0] + m[3] * a[1]))
    return m

def world(L, f):
    m = local(L["ks"], f)
    while L.get("parent"):
        L = layers[L["parent"]]
        m = mul(local(L["ks"], f), m)
    return m

def slot(c):
    if c[0] > 0.9 and c[2] < 0.2: return 0          # the yellow triangle: Dillian's own colour in gra-phene
    if c[0] < 0.3: return 1                         # the eyes: gra-phene's navy
    return 2                                        # shadow and steps: the pale ground

shapes = []
for L in sorted(d["layers"], key=lambda L: -L["ind"]):          # Lottie draws the last layer first
    if L["ty"] != 4: continue
    for g in L["shapes"]:
        items = {s["ty"]: s for s in g["it"]}
        gt = items["tr"]
        gm = local({"p": gt["p"], "a": gt["a"], "s": gt["s"], "r": gt["r"]}, 0)
        col = slot(items["fl"]["c"]["k"])
        if "sh" in items:
            prop = items["sh"]["ks"]
            path = lambda f, prop=prop: value(prop, f)
            anim = bool(prop.get("a"))
        else:                                                   # a rectangle, as four corners
            rc = items["rc"]
            def path(f, rc=rc):
                w, h = value(rc["s"], f); p = value(rc["p"], f)
                v = [[p[0] + w / 2, p[1] - h / 2], [p[0] + w / 2, p[1] + h / 2], [p[0] - w / 2, p[1] + h / 2], [p[0] - w / 2, p[1] - h / 2]]
                return {"v": v, "i": [[0, 0]] * 4, "o": [[0, 0]] * 4}
            anim = bool(rc["s"].get("a") or rc["p"].get("a"))
        shapes.append((L, gm, col, path, anim))

out = bytearray(struct.pack(">5h", W, H, OP, FR, len(shapes)))
for L, gm, col, path, anim in shapes:
    out += struct.pack(">3b", col, len(path(0)["v"]), 1 if anim else 0)

def q(x, s):
    v = int(round(x * s))
    assert -32768 <= v < 32768, (x, s)
    return v

def channel(vals):
    """Each value as its change from the one before, zigzagged and written 7 bits a byte: a still channel is one byte a frame."""
    b, last = bytearray(), 0
    for v in vals:
        dv = v - last; last = v
        z = (dv << 1) ^ (dv >> 31)
        while z >= 0x80:
            b.append((z & 0x7F) | 0x80); z >>= 7
        b.append(z)
    return b

for L, gm, col, path, anim in shapes:
    ms = [mul(world(L, f), gm) for f in range(OP)]
    parts = []
    for a, b, c, dd, e, f in ms:                       # a turn, two scales and a move: no shape here is ever skewed
        sx = math.hypot(a, b)
        if sx < 1e-9: r = math.atan2(-c, dd); sy = math.hypot(c, dd); sx = 0.0      # squashed flat (a step before it rises)
        else: r = math.atan2(b, a); sy = (a * dd - b * c) / sx
        assert abs(c + math.sin(r) * sy) < 1e-3 and abs(dd - math.cos(r) * sy) < 1e-3, "skew"
        parts.append((math.degrees(r), sx, sy, e, f))
    for j, sc in enumerate((64, 4096, 4096, 8, 8)):
        out += channel([q(m[j], sc) for m in parts])
    ps = [path(f) for f in range(OP if anim else 1)]
    for n in range(len(ps[0]["v"])):
        for key in ("v", "i", "o"):
            for xy in (0, 1):
                out += channel([q(p[key][n][xy], 8) for p in ps])

os.makedirs(os.path.dirname(OUT), exist_ok=True)
open(OUT, "wb").write(out)
import zlib
print(f"{len(shapes)} shapes, {OP} frames at {FR} fps: {len(out)} bytes raw, about {len(zlib.compress(bytes(out), 9))} squeezed -> {os.path.normpath(OUT)}")
