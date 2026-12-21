# From each stored panorama: the colour of the sky overhead, the middle sky, the horizon band and the ground,
# each as the screen colour a viewer would see once the picture is exposed for its middle. (specs/038)
import sys, glob, os, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
S = "/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies"
import importlib.util
def read(path, step=16):
    import struct
    f = open(path, 'rb'); f.read(8); attrs = {}
    while True:
        name = b''
        while (c := f.read(1)) != b'\0': name += c
        if not name: break
        while f.read(1) != b'\0': pass
        size = struct.unpack('<i', f.read(4))[0]; attrs[name.decode()] = f.read(size)
    x0, y0, x1, y1 = struct.unpack('<4i', attrs['dataWindow']); w, h = x1 - x0 + 1, y1 - y0 + 1
    offs = np.frombuffer(f.read(8 * h), '<u8'); rows = range(0, h, step)
    out = np.zeros((len(rows), (w + step - 1) // step, 3), np.float32)
    for i, y in enumerate(rows):
        f.seek(int(offs[y]) + 8); out[i] = np.frombuffer(f.read(12 * w), '<f4').reshape(3, w)[::-1, ::step].T
    return out
P3 = np.array([[1.2249, -0.2247, 0.0], [-0.0420, 1.0419, 0.0], [-0.0197, -0.0786, 1.0979]], np.float32)   # linear P3 to linear sRGB
BANDS = [("overhead", 60, 90), ("mid sky", 20, 45), ("horizon", 1, 10), ("ground", -45, -10)]
rows_out = []; strip = []
for path in sorted(glob.glob(S + "/*.exr")):
    img = read(path); H = img.shape[0]
    lum = img @ np.array([0.229, 0.692, 0.079], np.float32); med = float(np.median(lum))
    el = 90 - 180 * (np.arange(H) + 0.5) / H; cols = []
    for name, lo, hi in BANDS:
        m = (el >= lo) & (el < hi); c = np.median(img[m].reshape(-1, 3), axis=0) @ P3.T
        t = np.clip(c, 0, None) / (med * 4 + 1e-6); t = t / (1 + t); cols.append(tuple(int(v) for v in np.clip(t, 0, 1) ** (1 / 2.2) * 255))
    rows_out.append(((lambda n: n[:8] if len(n) == 36 and n.count('-') == 4 else n)(os.path.basename(path)[:-4]), med, cols)); strip.append(cols)
with open(S + "/palette.tsv", "w") as f:
    f.write("file\tmedian_light\t" + "\t".join(b[0] for b in BANDS) + "\n")
    for k, med, cols in rows_out:
        line = k + "\t%.4f\t" % med + "\t".join("#%02X%02X%02X" % c for c in cols); f.write(line + "\n"); print(line)
a = np.zeros((len(strip) * 60, 4 * 160, 3), np.uint8)
for i, cols in enumerate(strip):
    for j, c in enumerate(cols): a[i * 60:(i + 1) * 60 - 4, j * 160:(j + 1) * 160 - 4] = c
open(S + "/palette.ppm", "wb").write(b"P6 %d %d 255\n" % (a.shape[1], a.shape[0]) + a.tobytes())
