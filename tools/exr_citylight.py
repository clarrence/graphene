# City light in Laurie's night panoramas (16 Dec 2026: "I wonder if in the EXR files we can extrapolate any of the city
# lights that we see on one of our horizon points"). For each of 36 directions round the circle, the light just above the
# horizon (1 to 7 degrees up), against the sky higher up (20 to 40 degrees) in the same direction: a town shows as a band
# that is brighter AND warmer (more red than blue) near the ground. Prints one row per panorama and a 36-letter strength
# line (0-9) the launcher can hold. Angles are from the picture's left edge: north is unknown.
#   python3 -I tools/exr_citylight.py 1e863749 bfccebc3
import sys, os, struct, numpy as np
S = "/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies"

def read(path):
    f = open(path, 'rb'); f.read(8); attrs = {}
    while True:
        k = b''
        while (c := f.read(1)) != b'\0': k += c
        if not k: break
        t = b''
        while (c := f.read(1)) != b'\0': t += c
        size = struct.unpack('<i', f.read(4))[0]; attrs[k.decode()] = (t.decode(), f.read(size))
    x0, y0, x1, y1 = struct.unpack('<4i', attrs['dataWindow'][1]); w, h = x1 - x0 + 1, y1 - y0 + 1
    offs = np.frombuffer(f.read(8 * h), '<u8')
    def rows(a, b, step=3):      # degrees above the horizon, a < b: the rows between, as an (n, 3, w) array
        ys = range(int(h / 2 - b / 180 * h), int(h / 2 - a / 180 * h), step)
        out = []
        for y in ys:
            f.seek(int(offs[y]) + 8); out.append(np.frombuffer(f.read(12 * w), '<f4').reshape(3, w))
        return np.array(out)
    return w, rows

for key in sys.argv[1:]:
    path = key if os.path.exists(key) else os.path.join(S, next(n for n in os.listdir(S) if n.startswith(key)))     # a whole path, or how a name in exr-skies begins
    w, rows = read(path)
    low, high = rows(1, 7).mean(axis=0), rows(20, 40).mean(axis=0)       # (3, w)
    bins = np.array_split(np.arange(w), 36)
    lum = lambda c: 0.079 * c[0] + 0.692 * c[1] + 0.229 * c[2]
    lift, warm, col = [], [], []
    for b in bins:
        lo, hi = low[:, b].mean(axis=1), high[:, b].mean(axis=1)
        lift.append(lum(lo) / max(1e-9, lum(hi)))                        # how much brighter by the ground than up high
        warm.append((lo[0] / max(1e-9, lo[2])) / max(1e-9, hi[0] / max(1e-9, hi[2])))   # how much redder by the ground
        col.append(lo)
    lift, warm = np.array(lift), np.array(warm)
    glow = np.clip((lift - np.median(lift)) * np.clip(warm - 1, 0, None), 0, None)
    strength = np.round(9 * glow / max(1e-9, glow.max())).astype(int)
    peak = int(np.argmax(glow))
    c = col[peak] / max(1e-9, col[peak].max())
    print("%s  lift %.2f to %.2f (median %.2f)  warmth %.2f to %.2f  peak at across %d deg, colour #%02X%02X%02X" % (
        key, lift.min(), lift.max(), np.median(lift), warm.min(), warm.max(), peak * 10 + 5,
        *(int(255 * min(1, v)) for v in c)))
    print("  strength: " + "".join(map(str, strength)))
