#!/usr/bin/python3
"""cloud_layer_preview.py: the look of CloudLayer.java, worked out on the Mac first (22 Dec 2026).

A weather map's drifting cloud seen from below: flat soft bands and patches, no marbling, no photograph.
Up to three layers picked by the real cover at low, middle and high levels. Nothing when cover is low; one even sheet above 85 %.
The numbers and the random numbers here are the same as in app/src/tv/graphene/CloudLayer.java: change both or neither.

  /usr/bin/python3 tools/cloud_layer_preview.py BACKDROP_FOLDER OUT.jpg
BACKDROP_FOLDER holds pictures of the home screen with no cloud layer: bg-day-clear.png, bg-day-broken.png, bg-day-overcast.png,
bg-dusk-broken.png, bg-night-broken.png (1920 x 1080). Needs numpy and Pillow (Beefer: /usr/bin/python3).
"""
import sys, numpy as np
from PIL import Image, ImageDraw, ImageFont

W, H, SCALE = 480, 101, 4                 # one small picture a layer; the screen shows it four times the size, which is the softness
NONE, SHEET = 0.12, 0.85                  # under NONE a layer is not drawn; total cover above SHEET is one even sheet
# for each layer: middle row, spread of rows, blob half-width from..to, half-height from..to, strongest alpha, edge width, shade by day, height km
LAYERS = {"high": (15, 9, 40, 84, 3.6, 6.0, 0.24, 0.9, 1.00, 9.0),
          "mid":  (47, 12, 22, 46, 6.0, 10.5, 0.30, 1.0, 0.92, 4.0),
          "low":  (78, 10, 28, 60, 8.0, 14.0, 0.38, 1.1, 0.82, 1.5)}
# The clock and date sit in a box, screen 745..1175 by 110..325. No cloud inside an oval round it (small pixels: middle, half-width,
# half-height); outside, the cloud comes in softly and is whole at 1.7 times the oval.
OVAL = (240, 54, 85, 38); OVAL_FULL = 1.7

class Rnd:                                # the same little generator as the Java
    def __init__(self, s): self.s = s
    def __call__(self):
        self.s = (self.s * 1103515245 + 12345) & 0x7FFFFFFF
        return self.s / 2147483648.0

def soft(x):
    x = np.clip(x, 0.0, 1.0); return x * x * (3.0 - 2.0 * x)

def layer(name, cover, seed):
    """One layer's alpha, H x W, 0..1. None when there is too little cloud at that level to draw."""
    if cover < NONE: return None
    yc, ys, rx0, rx1, ry0, ry1, amax, edge, _, _ = LAYERS[name]
    r = Rnd(seed); f = np.zeros((H, W)); yy, xx = np.mgrid[0:H, 0:W]
    for _c in range(7):                                  # seven loose groups of five: bands and patches, not dots
        cx = r() * W; cy = yc + (r() + r() - 1.0) * ys
        for _b in range(5):
            rx = rx0 + (rx1 - rx0) * r(); ry = ry0 + (ry1 - ry0) * r()
            x = cx + (r() - 0.5) * 2.2 * rx; y = cy + (r() - 0.5) * 1.2 * ry; w = 0.6 + 0.4 * r()
            dx = np.abs(xx - x) % W; dx = np.minimum(dx, W - dx)            # joins round the ring
            q = 1.0 - (dx / rx) ** 2 - ((yy - y) / ry) ** 2
            f += w * np.where(q > 0, q * q, 0.0)
    f += max(0.0, cover - 0.4) * 2.0 * soft(1.0 - np.abs(yy - yc) / (2.2 * ys))      # above 40 % the gaps fill in
    band = f[max(0, int(yc - 2 * ys)):min(H, int(yc + 2 * ys) + 1)]
    count = np.bincount(np.minimum(511, (band.ravel() * 100).astype(int)), minlength=512)      # as the Java does it: a count, no sorting
    want = int(min(cover * 1.3, 0.95) * band.size); k = 511; total = 0
    while k > 0:
        total += count[k]
        if total >= want: break
        k -= 1
    t = k / 100.0                                        # the cut-off that leaves this share of the band as cloud
    a = soft((f - max(0.03, t)) / edge)                   # from nothing at the rim, slowly up
    n = 1 if name == "high" else 2                       # smoothed twice over its neighbours, so stacked patches never make a cut-out rim
    for _p in range(2):
        a = sum(np.roll(a, d, axis=1) for d in range(-n, n + 1)) / (2 * n + 1)
        pad = np.pad(a, ((n, n), (0, 0))); a = sum(pad[n + d:n + d + H] for d in range(-n, n + 1)) / (2 * n + 1)
    return amax * a * soft((H - 1 - yy) / 6.0)           # nothing on the horizon line itself

def sheet():
    # Even from side to side. A hole round the clock shows as an eye in an even sheet, so the clock's rows are left clear the whole
    # width of the screen: the sheet lies above the clock (down to row 26) and over the horizon (from row 82, under the date).
    yy = np.mgrid[0:H, 0:W][0]
    return 0.30 * np.maximum(soft((26.0 - yy) / 26.0), soft((yy - 82.0) / 12.0)) * soft((H - 1 - yy) / 6.0)

def mask():
    yy, xx = np.mgrid[0:H, 0:W]
    d = np.hypot((xx - OVAL[0]) / OVAL[2], (yy - OVAL[1]) / OVAL[3])
    return soft((d - 1.0) / (OVAL_FULL - 1.0))

def light(h, moon_h, moon_lit):
    """The cloud's colour and strength from the sky's own light: (r, g, b), 0..1. Strength 0 on a moonless night."""
    sun = float(soft((h + 8.0) / 10.0)); warm = sun * (1.0 - float(soft((h - 3.0) / 12.0)))
    moon = float(soft((moon_h + 3.0) / 8.0)) * moon_lit
    day = np.array([226, 232, 240.0]) * (1 - warm) + np.array([255, 204, 168.0]) * warm
    col = day * sun + np.array([150, 166, 204.0]) * (1 - sun)
    return col, max(sun, 0.45 * moon)

def compose(bg, low, mid, high, h, moon_h=-10.0, moon_lit=0.0, slide=0.0, seed=7):
    """Lay the cloud on a picture of the home screen. Returns the picture and what was drawn."""
    total = 1.0 - (1.0 - low) * (1.0 - mid) * (1.0 - high)
    col, k = light(h, moon_h, moon_lit)
    out = np.asarray(bg.convert("RGB"), dtype=float).copy(); drawn = []
    if k <= 0.01: return Image.fromarray(out.astype(np.uint8)), ["no light: nothing drawn"]
    m = np.ones((H, W)) if total > SHEET else mask(); acc_a = np.zeros((H, W)); acc_c = np.zeros((H, W, 3))
    def over(a, shade, shift):
        nonlocal acc_a, acc_c
        a = np.roll(a, int(round(-shift / SCALE)), axis=1) * k         # plus is east, and east is on the left
        acc_c = acc_c * (1 - a[..., None]) + (col * shade) * a[..., None]; acc_a = acc_a * (1 - a) + a
    if total > SHEET:
        over(sheet(), 0.86, 0); drawn.append("one sheet")
    else:
        for i, (name, cover) in enumerate((("high", high), ("mid", mid), ("low", low))):     # the low cloud is in front
            a = layer(name, cover, seed + 31 * i)
            if a is None: continue
            over(a, LAYERS[name][8], slide * 1.5 / LAYERS[name][9]); drawn.append(f"{name} {round(cover * 100)}%")
    acc_a *= m
    big_a = np.asarray(Image.fromarray((acc_a * 255).astype(np.uint8)).resize((W * SCALE, H * SCALE), Image.BILINEAR), dtype=float) / 255
    big_c = np.asarray(Image.fromarray(np.clip(acc_c / np.maximum(acc_a / np.maximum(m, 1e-6), 1e-6)[..., None], 0, 255).astype(np.uint8)).resize((W * SCALE, H * SCALE), Image.BILINEAR), dtype=float)
    top = out[:H * SCALE]; top[:] = top * (1 - big_a[..., None]) + big_c * big_a[..., None]
    return Image.fromarray(out.astype(np.uint8)), drawn or ["cover under the threshold: nothing drawn"]

if __name__ == "__main__":
    src, dst = sys.argv[1], sys.argv[2]
    scenes = [("clear day", "bg-day-clear", dict(low=0.05, mid=0.0, high=0.08, h=14)),
              ("broken day", "bg-day-broken", dict(low=0.40, mid=0.20, high=0.30, h=14)),
              ("overcast day", "bg-day-overcast", dict(low=0.90, mid=0.60, high=0.20, h=14)),
              ("broken, low sun", "bg-dusk-broken", dict(low=0.40, mid=0.20, high=0.30, h=2)),
              ("broken night, moon up", "bg-night-broken", dict(low=0.40, mid=0.20, high=0.30, h=-40, moon_h=25, moon_lit=0.95)),
              ("broken night, no moon", "bg-night-broken", dict(low=0.40, mid=0.20, high=0.30, h=-40))]
    sh = Image.new("RGB", (1920, 3 * 500), (8, 10, 14)); d = ImageDraw.Draw(sh)
    try: font = ImageFont.truetype("/System/Library/Fonts/Helvetica.ttc", 22)
    except Exception: font = ImageFont.load_default()
    for i, (title, bg, kw) in enumerate(scenes):
        pic, drawn = compose(Image.open(f"{src}/{bg}.png"), **kw)
        x, y = (i % 2) * 960, (i // 2) * 500
        sh.paste(pic.crop((0, 0, 1920, 920)).resize((960, 460)), (x, y))
        d.text((x + 14, y + 464), f"{title}: {', '.join(drawn)}", fill=(220, 224, 230), font=font)
    sh.save(dst, quality=90); print("wrote", dst)
