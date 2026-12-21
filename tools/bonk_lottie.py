#!/usr/bin/env python3
"""The bonk (spec 054) as a Lottie skeleton, for Laurie to animate over (17 Dec 2026: "await lotties for the rest.. can you export as that?").

24 fps like her Lotties, 1920 x 1080. One layer per beat, named; comp markers at each beat; timings are the build's (Bonk.java).
What the launcher draws in code (the rush, the toad flood) comes as labelled stand-ins. The cracks are the real layout, whole screen.
Run: python3 tools/bonk_lottie.py  ->  design/motion-sheets/bonk-skeleton-2026-12-17.json
"""
import json, math, random, os

FR = 24
def f(ms): return round(ms * FR / 1000)
# Bonk.java times, ms
IN, CRASH, CRACKED, FLOOD_END, POP, GAP, WIND, HIT, DOORS, OPEN, APP = 600, 1500, 1650, 3100, 3400, 300, 4300, 4600, 5200, 700, 5650
OP = f(DOORS + OPEN) + 12
E1 = ({"x": [0.7], "y": [0]}, {"x": [0.3], "y": [1]})          # eyes and looks (her curve)
E3 = ({"x": [0.1], "y": [0]}, {"x": [0], "y": [1]})            # land
IN_ = ({"x": [0.55], "y": [0]}, {"x": [0.9], "y": [1]})        # doors: ease in

def st(v): return {"a": 0, "k": v}
def keys(pairs, ease=E1, hold=False):
    out = []
    for i, (t, v) in enumerate(pairs):
        k = {"t": t, "s": v if isinstance(v, list) else [v]}
        if i < len(pairs) - 1:
            if hold: k["h"] = 1
            else: k["o"], k["i"] = ease
        out.append(k)
    return {"a": 1, "k": out}
def tr(p=(0, 0), a=(0, 0), s=100, r=0, o=100):
    return {"o": o if isinstance(o, dict) else st(o), "r": r if isinstance(r, dict) else st(r),
            "p": p if isinstance(p, dict) else st([p[0], p[1], 0]), "a": st([a[0], a[1], 0]),
            "s": s if isinstance(s, dict) else st([s, s, 100])}
def rgb(h, a=1): return [((h >> 16) & 255) / 255, ((h >> 8) & 255) / 255, (h & 255) / 255, a]
def fill(h, o=100): return {"ty": "fl", "c": st(rgb(h)), "o": st(o), "r": 1, "nm": "fill"}
def stroke(h, w, o=100): return {"ty": "st", "c": h if isinstance(h, dict) else st(rgb(h)), "o": keys([(0, 0), (f(100), 0), (f(400), 100), (f(CRACKED), 100), (f(CRACKED + 500), 0)]) if o is None else st(o), "w": st(w), "lc": 2, "lj": 2, "nm": "stroke"}
def rect(w, h, p=(0, 0), r=0): return {"ty": "rc", "d": 1, "s": st([w, h]), "p": st(list(p)), "r": st(r), "nm": "rect"}
def ell(w, h, p=(0, 0)): return {"ty": "el", "d": 1, "s": st([w, h]), "p": st(list(p)), "nm": "ellipse"}
def path(pts, closed=False):
    z = [[0, 0]] * len(pts)
    return {"ty": "sh", "ks": st({"i": z, "o": z, "v": [list(p) for p in pts], "c": closed}), "nm": "path"}
def trim(end): return {"ty": "tm", "s": st(0), "e": end, "o": st(0), "m": 1, "nm": "trim"}
def group(nm, items): return {"ty": "gr", "nm": nm, "it": items + [{"ty": "tr", "p": st([0, 0]), "a": st([0, 0]), "s": st([100, 100]), "r": st(0), "o": st(100), "sk": st(0), "sa": st(0)}]}

layers = []
def layer(nm, shapes, ks=None, parent=None, ty=4, ddd=0, **kw):
    L = {"ddd": ddd, "ind": len(layers) + 1, "ty": ty, "nm": nm, "sr": 1, "ks": ks or tr(), "ao": 0, "ip": 0, "op": OP, "st": 0, "bm": 0}
    if ty == 4: L["shapes"] = shapes
    if parent: L["parent"] = parent
    L.update(kw); layers.append(L); return L["ind"]

# ---- the tile's camera: from its place on the shelf to hanging in front (E1 over IN). Everything on the tile is its child. ----
SHELF = (560, 175); BIG = 900 / 320 * 100
cam = layer("TILE CAMERA (null): shelf to front, E1, 600 ms", [], ty=3,
            ks=tr(p=keys([(0, [SHELF[0], SHELF[1], 0]), (f(IN), [960, 540, 0])]), s=keys([(0, [100, 100, 100]), (f(IN), [BIG, BIG, 100])])))

# ---- cracks: the telly's glass, whole screen, from where the wand lands (code: Bonk.newCracks) ----
random.seed(95)
hitx, hity = 960 + 0.22 * 160 * BIG / 100, 540 - 0.28 * 90 * BIG / 100
rays, items = [], []
for i in range(14):
    a = i * 2 * math.pi / 14 + (random.random() - 0.5) * 0.35
    n = 7 + random.randrange(4); reach = 1500 + random.random() * 900
    x = y = 0; pts = []
    for k in range(n):
        pts.append((round(hitx + x, 1), round(hity + y, 1)))
        a += (random.random() - 0.5) * 0.5
        step = reach / n * (0.6 + 0.8 * random.random()); x += math.cos(a) * step; y += math.sin(a) * step
    rays.append(pts); items.append(path(pts))
for ring in (1, 2, 3):
    for i in range(14):
        j = (i + 1) % 14
        if random.random() < 0.3 or len(rays[i]) <= ring or len(rays[j]) <= ring: continue
        (x0, y0), (x1, y1) = rays[i][ring], rays[j][ring]
        m = 0.85 + 0.2 * random.random()
        items.append(path([(x0, y0), (hitx + ((x0 + x1) / 2 - hitx) * m, hity + ((y0 + y1) / 2 - hity) * m), (x1, y1)]))
grow = trim(keys([(f(CRASH), 0), (f(CRASH + 180), 100)], E3))
layer("CRACKS: whole screen, out in 180 ms at the crash, gone after the bonk",
      [group("light", items + [stroke(0xF4F7FF, 2, 92), grow]), group("shadow", items + [stroke(0x000000, 5, 43), grow])],
      ks=tr(o=keys([(f(HIT + 60), 100), (f(HIT + 360), 0)])))

# ---- silver: speak, friend, and enter (on the tile) ----
hw, hh = 160, 90
ar, base, top = 0.36 * hw, 0.82 * hh, -0.05 * hh
arch = [(-ar, base), (-ar, top)] + [(round(math.cos(math.pi + math.pi * t / 12) * ar, 2), round(top + math.sin(math.pi + math.pi * t / 12) * ar, 2)) for t in range(13)] + [(ar, base)]
layer("SILVER: the doors' edge from the bottom middle, then the arch and its star", [
    group("edge", [path([(0, hh), (-hw, hh), (-hw, -hh), (0, -hh)]), path([(0, hh), (hw, hh), (hw, -hh), (0, -hh)]), stroke(0xDCE6F8, 1.8), trim(keys([(f(HIT + 20), 0), (f(HIT + 440), 100)]))]),
    group("arch", [path(arch), stroke(0xDCE6F8, 1.8), trim(keys([(f(HIT + 220), 0), (f(HIT + 640), 100)]))]),
    group("star", [ell(8, 8, (0, top - ar - 0.1 * hh)), fill(0xF2F6FF)])], parent=cam,
    ks=tr(o=keys([(f(HIT), 0), (f(HIT) + 1, 100)], hold=True)))

# ---- the family pop up inside the tile, at 8 frames a second (hold keys every 3 frames), and drop away after the bonk ----
TW, TH = 96, 66
def toad(nm, x, k, body, eye):
    t0 = f(POP + k * GAP); rest = hh - TH * 1.02 + TH / 2
    ys = [(0, rest + TH), (t0, rest + TH * 0.45), (t0 + 3, rest - TH * 0.12), (t0 + 6, rest + TH * 0.03), (t0 + 9, rest)]
    d0 = f(HIT + 150 + (2 - k) * 125)
    ys += [(d0, rest + TH * 0.5), (d0 + 3, rest + TH * 1.1)]
    return layer(nm, [group("eyes", [ell(12, 12, (-30, -TH / 2)), ell(12, 12, (30, -TH / 2)), fill(eye)]),
                      group("body", [rect(TW, TH, (0, 0), 6), fill(body)])], parent=cam,
                 ks=tr(p=keys([(t, [x, y, 0]) for t, y in ys], hold=True), o=keys([(0, 0), (t0, 100), (d0 + 3, 0)], hold=True)))
toad("GRANNY (stand-in for her toad room sprite): pops at 3400 ms", -0.6 * hw, 0, 0x788E56, 0xECCE48)
toad("MUMMY: pops at 3700 ms", -0.02 * hw, 1, 0x5AA44A, 0xF2D83C)
gd = toad("GRANDAD: pops at 4000 ms, wand up", 0.58 * hw, 2, 0x808248, 0xE8C052)
wx, wy = 0.22 * hw - 0.58 * hw, -0.28 * hh - (hh - TH * 1.02 + TH / 2) + 10
aim = math.degrees(math.atan2(wy, wx)); L = math.hypot(wx, wy)
layer("WAND: raised, back for the swing at 4300, down onto the crack at 4600 (the bonk)", [
    group("star", [ell(14, 14, (L, 0)), fill(0xFFE27A)]), group("stick", [path([(0, 0), (L, 0)]), stroke(0x6B4A2B, 4)])], parent=gd,
    ks=tr(p=(-TW * 0.38, -TH * 0.1), o=keys([(0, 0), (f(POP + 2 * GAP), 100), (f(HIT + 150), 0)], hold=True), r=keys([(0, aim + 86), (f(WIND), aim + 120), (f(HIT - 125), aim + 52), (f(HIT), aim)], hold=True)))
layer("SPARK at the bonk", [group("spark", [ell(30, 30), fill(0xFFFFFF)])],
      ks=tr(p=(hitx, hity), s=keys([(f(HIT), [40, 40, 100]), (f(HIT + 420), [220, 220, 100])], E3), o=keys([(f(HIT) - 1, 0), (f(HIT), 100), (f(HIT + 420), 0)])))

def door_ks(side):
    k = tr(p=(side * hw, 0)); del k["r"]
    k.update(rx=st(0), rz=st(0), ry=keys([(f(DOORS), 0), (f(DOORS + OPEN), -side * 105)], IN_), **{"or": st([0, 0, 0])})
    return k

# ---- the tile, as two doors (one tile until DOORS), each swinging in on its outer edge ----
for side, nm in ((-1, "DOOR LEFT"), (1, "DOOR RIGHT")):
    layer(nm + " (the tile's half): opens 5200 to 5900 ms, ease in; the app is asked for at 5650", [
        group("megastar edge (code: turning rainbow, flashing, sparkles; hangs at the crash)", [rect(hw, 2 * hh, (-side * hw / 2, 0)),
              stroke(keys([(t, rgb(int.from_bytes(bytes([int(255 * c) for c in __import__('colorsys').hsv_to_rgb((t * 0.11) % 1, 0.8, 1)]), 'big'))) for t in range(0, f(CRASH) + 1, 2)], hold=True), 5, o=None),
              trim(st(100))] ),
        group("face", [rect(hw, 2 * hh, (-side * hw / 2, 0)), fill(0x6E392C)])], parent=cam, ddd=1,
        ks=door_ks(side))

# ---- stand-ins for what the code draws ----
random.seed(7)
flood = []
for i in range(16):
    x, y, s = random.uniform(80, 1840), random.uniform(80, 1000), random.choice([0.5, 0.8, 1.3, 2])
    flood.append(group("toad %d" % i, [rect(TW * s, TH * s, (x, y), 4), fill(random.choice([0x788E56, 0x5AA44A, 0x808248]), 70)]))
layer("TOAD CODE FLOOD (code: 44 toads, 4 depths, 8 fps, frozen 2250-2500 and 2760-2900 ms, glitch tears)", flood,
      ks=tr(o=keys([(0, 0), (f(CRACKED), 100), (f(FLOOD_END), 100), (f(FLOOD_END + 350), 0)], hold=True)))
radial = []
for j in range(36):
    a = j * 2 * math.pi / 36; c = __import__('colorsys').hsv_to_rgb(j / 36, 0.75, 1)
    radial.append(group("streak %d" % j, [path([(960 + math.cos(a) * 300, 540 + math.sin(a) * 225), (960 + math.cos(a) * 1300, 540 + math.sin(a) * 975)]),
                                         {"ty": "st", "c": st(list(c) + [1]), "o": st(80), "w": st(4), "lc": 2, "lj": 2, "nm": "stroke"}]))
layer("RUSH (code: rainbow road + star streaks, faster and faster, hangs at the crash)", radial,
      ks=tr(o=keys([(0, 0), (f(150), 0), (f(650), 100), (f(CRACKED), 100), (f(CRACKED + 900), 0)])))
layer("NIGHT behind (360 ms in)", [], ty=1, sc="#060a18", sw=1920, sh=1080, ks=tr(p=(960, 540), a=(960, 540), o=keys([(0, 0), (f(360), 100)])))

marks = [(0, "rush"), (CRASH, "crash: crack + silence"), (CRACKED, "toad code"), (FLOOD_END, "clear"), (POP, "granny"), (POP + GAP, "mummy"),
         (POP + 2 * GAP, "grandad"), (WIND, "wind up"), (HIT, "BONK"), (HIT + 20, "speak, friend"), (DOORS, "doors"), (APP, "app asked for")]
doc = {"v": "5.7.0", "fr": FR, "ip": 0, "op": OP, "w": 1920, "h": 1080, "nm": "the bonk (spec 054) skeleton", "ddd": 1, "assets": [],
       "layers": layers, "markers": [{"tm": f(ms), "cm": c, "dr": 0} for ms, c in marks]}
out = os.path.join(os.path.dirname(__file__), "..", "design", "motion-sheets", "bonk-skeleton-2026-12-17.json")
json.dump(doc, open(out, "w"), separators=(",", ":"))
print(os.path.normpath(out), os.path.getsize(out), "bytes,", len(layers), "layers,", OP, "frames")
