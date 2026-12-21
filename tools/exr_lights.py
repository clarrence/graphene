# Where is the brightest thing in each of Laurie's panoramas (the sun or the moon), and where does the horizon glow?
# Prints the header's attribute names too, in case one holds a capture time. Angles: across 0-360 from the picture's
# left edge (not a compass bearing: north is unknown), up in degrees above the level horizon.
import sys, os, struct, numpy as np
S = "/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies"
for name in sorted(n for n in os.listdir(S) if n.endswith(".exr")):
    f = open(os.path.join(S, name), 'rb'); f.read(8); attrs = {}
    while True:
        k = b''
        while (c := f.read(1)) != b'\0': k += c
        if not k: break
        t = b''
        while (c := f.read(1)) != b'\0': t += c
        size = struct.unpack('<i', f.read(4))[0]; attrs[k.decode()] = (t.decode(), f.read(size))
    x0, y0, x1, y1 = struct.unpack('<4i', attrs['dataWindow'][1]); w, h = x1 - x0 + 1, y1 - y0 + 1
    offs = np.frombuffer(f.read(8 * h), '<u8'); step = 6; rows = range(0, h // 2, step)
    lum = np.zeros((len(rows), (w + step - 1) // step), np.float32)
    for i, y in enumerate(rows):
        f.seek(int(offs[y]) + 8); l = np.frombuffer(f.read(12 * w), '<f4').reshape(3, w)[:, ::step]
        lum[i] = 0.079 * l[0] + 0.692 * l[1] + 0.229 * l[2]
    i, j = np.unravel_index(np.argmax(lum), lum.shape)
    band = lum[int(len(rows) * 0.80):int(len(rows) * 0.93)].mean(axis=0)          # 6 to 18 degrees up: the glow by the horizon
    sm = np.convolve(np.r_[band[-20:], band, band[:20]], np.ones(41) / 41, 'valid'); g = int(np.argmax(sm))
    extra = [k for k in attrs if k not in ('channels', 'compression', 'dataWindow', 'displayWindow', 'lineOrder', 'pixelAspectRatio', 'screenWindowCenter', 'screenWindowWidth', 'chromaticities')]
    print("%s  light at across %5.1f up %4.1f (x%.0f the sky's median)   glow at across %5.1f (x%.1f the band's median)   other header fields: %s" % (
        (lambda n: n[:8] if len(n) == 36 and n.count('-') == 4 else n)(name[:-4]), 360.0 * j / lum.shape[1], 90 - 180.0 * (rows[i] + 0.5) / h, lum[i, j] / max(1e-9, float(np.median(lum))),
        360.0 * g / len(band), sm[g] / max(1e-9, float(np.median(band))), extra or "none"))
