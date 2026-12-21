# Trace the line where sky meets hedge, trees and roofs in one of Laurie's panoramas (specs/038).
# Out: for each of N steps round the full circle, how many degrees above the level horizon the land stands.
import sys, os, struct, numpy as np
S = "/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies"
def read(path, step=4):
    f = open(path, 'rb'); f.read(8); attrs = {}
    while True:
        name = b''
        while (c := f.read(1)) != b'\0': name += c
        if not name: break
        while f.read(1) != b'\0': pass
        size = struct.unpack('<i', f.read(4))[0]; attrs[name.decode()] = f.read(size)
    x0, y0, x1, y1 = struct.unpack('<4i', attrs['dataWindow']); w, h = x1 - x0 + 1, y1 - y0 + 1
    offs = np.frombuffer(f.read(8 * h), '<u8'); rows = range(h // 4, 5 * h // 8, step)     # 45 degrees up to 22 down
    out = np.zeros((len(rows), (w + step - 1) // step), np.float32)
    for i, y in enumerate(rows):
        f.seek(int(offs[y]) + 8); l = np.frombuffer(f.read(12 * w), '<f4').reshape(3, w)[:, ::step]
        out[i] = 0.079 * l[0] + 0.692 * l[1] + 0.229 * l[2]
    return out, [90 - 180 * (y + 0.5) / h for y in rows]
key, N = sys.argv[1], int(sys.argv[2])
lum, el = read([p for p in (S + "/" + f for f in os.listdir(S)) if os.path.basename(p).startswith(key)][0])
W = lum.shape[1]; sky = np.median(lum[:10], axis=0)                      # the sky's own brightness, column by column
line = np.zeros(W)
for x in range(W):
    dark = lum[:, x] < 0.45 * sky[x]                                     # land is much darker than the sky above it
    run = np.convolve(dark, np.ones(4), 'valid') >= 4                    # four rows in a row: not a twig or noise
    i = int(np.argmax(run)) if run.any() else len(el) - 1
    line[x] = el[i]
out = [float(np.max(line[int(i * W / N):int((i + 1) * W / N)])) for i in range(N)]
print(",".join("%.1f" % v for v in out))
a = np.zeros((120, N * 4, 3), np.uint8) + np.array([190, 205, 212], np.uint8)
for i, v in enumerate(out):
    top = int(round(80 - v * 4)); a[max(0, top):, i * 4:(i + 1) * 4] = (60, 78, 62)
open(sys.argv[3], "wb").write(b"P6 %d %d 255\n" % (a.shape[1], a.shape[0]) + a.tobytes())
