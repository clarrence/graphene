# The town's lights, out of Laurie's night panorama, as a few numbers the launcher can hold (16 Dec 2026: "yes, please build
# in the town's lights into the new horizon"). For each degree round the circle: the glow of the air just over the skyline.
# And the single lights: every small bright spot near the horizon, with its place, strength and colour.
#   python3 -I tools/exr_town.py "exr-skies/Top Field 19-55 16-12.exr" out_prefix
# The left edge of that picture is about bearing 50 (worked out from the moon in it; good to about 20 degrees).
import sys, struct, numpy as np
f = open(sys.argv[1], 'rb'); f.read(8); at = {}
while True:
    k = b''
    while (c := f.read(1)) != b'\0': k += c
    if not k: break
    t = b''
    while (c := f.read(1)) != b'\0': t += c
    at[k.decode()] = (t, f.read(struct.unpack('<i', f.read(4))[0]))
x0, y0, x1, y1 = struct.unpack('<4i', at['dataWindow'][1]); w, h = x1 - x0 + 1, y1 - y0 + 1
offs = np.frombuffer(f.read(8 * h), '<u8')
def rows(a, b):
    out = []
    for y in range(int(h / 2 - b / 180 * h), int(h / 2 - a / 180 * h)):
        f.seek(int(offs[y]) + 8); out.append(np.frombuffer(f.read(12 * w), '<f4').reshape(3, w)[::-1].T)
    return np.array(out)                                      # top row first; R, G, B
band = rows(-6, 16); H = band.shape[0]; pd = w / 360.0         # pixels a degree
lum = band @ np.array([.229, .692, .079], np.float32)
el = 16 - (np.arange(H) + .5) / pd
roll = int(336 * pd); order = (np.arange(int(150 * pd)) + roll) % w          # from 24 degrees before the right edge, 150 on
L, C = lum[:, order], band[:, order]
print("size", w, h, "median", float(np.median(lum)))
deg = L.shape[1] // 150
glow = []
for d in range(150):
    s = slice(int(d * pd), int((d + 1) * pd))
    prof = np.median(L[:, s], axis=1)
    g = np.median(L[(el > 4) & (el < 8)][:, s]); hi = np.median(L[(el > 12)][:, s])
    col = np.median(C[(el > 4) & (el < 8)][:, s].reshape(-1, 3), axis=0)
    glow.append((g, hi, *col))
glow = np.array(glow); print("glow 4-8 deg, every 10:", np.round(glow[::10, 0] * 1000, 2), "\n high:", np.round(glow[::10, 1] * 1000, 2))
print("colour r/g/b rel:", np.round(glow[::10, 2:] / glow[::10, 2:].max(axis=1, keepdims=True), 2).tolist())
# single lights: local maxima well over their surroundings, below 3 degrees up
from itertools import product
r = 3; spots = []
P = np.pad(L, r, mode='edge'); M = np.max([np.roll(np.roll(P, i, 0), j, 1) for i, j in product(range(-r, r + 1), repeat=2)], axis=0)[r:-r, r:-r]
bg = np.array([np.convolve(row, np.ones(41) / 41, 'same') for row in L])
ys, xs = np.where((L == M) & (L > bg * 1.6) & (L > 0.006) & (el[:, None] < 4) & (el[:, None] > -5))
for y, x in zip(ys, xs): spots.append((L[y, x], x / pd, el[y], *(C[max(0, y - 1):y + 2, max(0, x - 1):x + 2].reshape(-1, 3).mean(0))))
spots.sort(reverse=True); print("lights:", len(spots))
for s in spots[:12]: print("  %.4f at %.1f deg, %.1f up, rgb %s" % (s[0], s[1], s[2], np.round(np.array(s[3:]) / max(s[3:]), 2)))
np.save(sys.argv[2] + "_spots.npy", np.array(spots)); np.save(sys.argv[2] + "_glow.npy", glow)
v = np.clip(C / 0.03, 0, 1) ** (1 / 2.2) * 255
open(sys.argv[2] + ".ppm", "wb").write(b"P6 %d %d 255\n" % (C.shape[1], H) + v.astype(np.uint8).tobytes())
