# Read an uncompressed 32-bit float scanline EXR (B,G,R) by hand; write a small preview and a few numbers.
import sys, struct, json, numpy as np
def read(path, step=8):
    f = open(path, 'rb'); assert struct.unpack('<I', f.read(4))[0] == 20000630; f.read(4)
    attrs = {}
    while True:
        name = b''
        while (c := f.read(1)) != b'\0': name += c
        if not name: break
        typ = b''
        while (c := f.read(1)) != b'\0': typ += c
        size = struct.unpack('<i', f.read(4))[0]; attrs[name.decode()] = (typ.decode(), f.read(size))
    assert attrs['compression'][1] == b'\0', 'compressed'
    x0, y0, x1, y1 = struct.unpack('<4i', attrs['dataWindow'][1]); w, h = x1 - x0 + 1, y1 - y0 + 1
    offs = np.frombuffer(f.read(8 * h), '<u8')
    rows = range(0, h, step); out = np.zeros((len(rows), (w + step - 1) // step, 3), np.float32)
    for i, y in enumerate(rows):
        f.seek(int(offs[y]) + 8); line = np.frombuffer(f.read(12 * w), '<f4').reshape(3, w)   # B, G, R
        out[i] = line[::-1, ::step].T
    return out, w, h
path, outjpg = sys.argv[1], sys.argv[2]
img, w, h = read(path)
lum = img @ np.array([0.229, 0.692, 0.079], np.float32)          # Display P3 luminance weights
H, W = lum.shape
iy, ix = np.unravel_index(np.argmax(lum), lum.shape)
el = 90 - 180 * (iy + 0.5) / H; az = 360 * (ix + 0.5) / W - 180
cosw = np.cos(np.radians(90 - 180 * (np.arange(H) + 0.5) / H))[:, None]     # solid-angle weight per row
def mean(a, m): wgt = np.broadcast_to(cosw, lum.shape) * m; return (a * wgt[..., None]).sum((0, 1)) / wgt.sum()
up = np.zeros_like(lum); up[:H // 2] = 1; dn = 1 - up
sky, gnd = mean(img, up), mean(img, dn)
med = float(np.median(lum)); p99 = float(np.percentile(lum, 99.9))
info = dict(file=(lambda n: n[:8] if len(n) == 36 and n.count('-') == 4 else n)(path.split('/')[-1][:-4]), size=[w, h], max=float(lum.max()), median=med, p999=p99,
            stops=float(np.log2(max(lum.max(), 1e-6) / max(med, 1e-6))), brightest=dict(elev=round(float(el), 1), azim=round(float(az), 1)),
            sky_rgb=[round(float(v), 3) for v in sky], ground_rgb=[round(float(v), 3) for v in gnd],
            sky_over_ground=round(float((sky @ [0.229, 0.692, 0.079]) / max(gnd @ [0.229, 0.692, 0.079], 1e-6)), 2))
print(json.dumps(info))
t = img / (med * 4 + 1e-6); t = t / (1 + t)                       # simple filmic squeeze around the median
a = (np.clip(t, 0, 1) ** (1 / 2.2) * 255).astype(np.uint8)
open(outjpg, 'wb').write(b'P6 %d %d 255\n' % (a.shape[1], a.shape[0]) + a.tobytes())
