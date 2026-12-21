"""Cut strips of real sky from Laurie's EXR photographs for the launcher (17 Dec 2026).

Each strip is the whole circle, from LO to HI degrees up. Trees, roofs and wires are taken out and the sky round them drawn in.
The exposure is brought to one level, the colour pushed a little. Read only: the photographs are never written to.
Run: ~/miniconda3/bin/python3 tools/exr_clouds.py <folder of .npy strips from strips.py (rows 75 to -3 degrees up)> <out folder>
"""
import sys, numpy as np
from scipy import ndimage as ndi
LO, HI = 5.0, 58.0
# name: photograph, width, colour push, level of the middle light, contrast, white balance
SKIES = {
    'few':    ('aedd21e4',    1440, 1.15, 0.40, 1.15, (0.90, 1.0, 1.02)),
    'fair':   ('5d2fb064',    1440, 1.20, 0.36, 1.25, (1.03, 0.94, 1.16)),
    'broken': ('08-50_15-12', 1200, 1.45, 0.38, 1.35, (1, 1, 1)),
    'grey':   ('15-49_16-12',  800, 1.00, 0.34, 1.50, (1, 1, 1)),
    'wet':    ('c2264588',     800, 0.95, 0.22, 1.55, (1.03, 1, 1.02)),
    'dawn':   ('08-00_15-12', 1200, 1.45, 0.40, 1.30, (1, 1, 1)),
}
# Set two (18 Dec 2026, specs/057): twelve of her 43 stitched captures (tools/sky_stitch.py, tools/pano_strips.py), by sun height and
# cloud. Their light is real, so the level only steps down with the sun and the colour is barely pushed.
SKIES2 = {
    'h_clear':  ('1795993548_RC_-_Top_Field',                        1440, 1.05, 0.42, 1.15, (1, 1, 1)),
    'h_fair':   ('1797600018_1141_18-12',                            1440, 1.05, 0.42, 1.20, (1, 1, 1)),
    'h_broken': ('1797600982_1031_1812',                             1440, 1.05, 0.40, 1.25, (1, 1, 1)),
    'h_heavy':  ('1797508489_Rc_-_Tf_1151_17-12',                    1200, 1.05, 0.40, 1.30, (1, 1, 1)),
    'h_grey':   ('1797265631_RC_-_Top_Field_Dec_14_Overcast_1pm',     800, 1.00, 0.38, 1.45, (1, 1, 1)),
    'l_clear':  ('1797607735_1516',                                  1440, 1.05, 0.38, 1.15, (1, 1, 1)),
    'l_fair':   ('1797606649_1509',                                  1440, 1.05, 0.38, 1.20, (1, 1, 1)),
    'l_broken': ('1797606613_1502',                                  1200, 1.05, 0.36, 1.30, (1, 1, 1)),
    'l_grey':   ('1797265631_RC_-_Top_Field_3pm_Dec_14th_Overcast',   800, 1.00, 0.34, 1.45, (1, 1, 1)),
    'd_clear':  ('1797610394_1556',                                  1200, 1.10, 0.32, 1.20, (1, 1, 1)),
    'd_fire':   ('0800 15-12',                                       1200, 1.20, 0.34, 1.25, (1, 1, 1)),
    'd_grey':   ('1796198471_RC_-_Top_Field_Dawn_Overcast_8am_Decemebr', 800, 1.00, 0.30, 1.40, (1, 1, 1)),
}
src, out = sys.argv[1], sys.argv[2]
if len(sys.argv) > 3 and sys.argv[3] == 'v2': SKIES = SKIES2
W = np.array([.2126, .7152, .0722], np.float32)
def blur(x, m, sy, sx):
    d = ndi.gaussian_filter(m.astype(np.float32), [sy, sx], mode=('nearest', 'wrap'))
    f = np.stack([ndi.gaussian_filter(np.where(m, x[..., c], 0), [sy, sx], mode=('nearest', 'wrap')) for c in range(3)], -1)
    return f / np.maximum(d, 1e-5)[..., None], d
for name, (key, width, sat, level, con, bal) in SKIES.items():
    a = np.maximum(np.load(f'{src}/{key}.npy') * np.array(bal, np.float32), 1e-5); H, N, _ = a.shape; ppd = N / 360.
    el = 75 - (np.arange(H) + .5) / ppd
    L = np.log2(a @ W)
    # What is not sky: much darker than the sky above it, or busy with fine detail, and joined to the ground.
    ref = ndi.gaussian_filter(np.median(L[(el > 35) & (el < 60)], 0), 12 * ppd, mode='wrap')
    fine = ndi.uniform_filter(np.abs(L - ndi.gaussian_filter(L, 1.2, mode=('nearest', 'wrap'))), 5, mode=('nearest', 'wrap'))
    low = el[:, None] < 33
    thing = low & ((L < ref[None] - 1.5) | (fine > 0.06))
    thing[el < 1.5] = True
    thing = ndi.binary_closing(np.pad(thing, ((0, 0), (20, 20)), 'wrap'), iterations=4)[:, 20:-20]
    lab, n = ndi.label(thing); keep = np.unique(lab[el < 2]); thing = np.isin(lab, keep[keep > 0])
    thing = ndi.binary_dilation(np.pad(thing, ((0, 0), (20, 20)), 'wrap'), iterations=int(1.3 * ppd))[:, 20:-20]
    sky = ~thing
    # Draw the sky in behind them, in steps: near neighbours first, far ones where nothing is near.
    f = a.copy(); need = thing.copy()
    for sy, sx in ((1.2, 3), (3, 8), (6, 18), (12, 40)):
        b, d = blur(a, sky, sy * ppd, sx * ppd); ok = need & (d > 0.03); f[ok] = b[ok]; need &= ~ok
    f[need] = b[need]
    soft = np.clip(ndi.gaussian_filter(thing.astype(np.float32), 1.2 * ppd, mode=('nearest', 'wrap')) * 1.0, 0, 1)
    g, _ = blur(f, np.ones(f.shape[:2], bool), .8 * ppd, 2 * ppd)
    f = f * (1 - soft[..., None]) + g * soft[..., None]
    band = f[(el >= LO) & (el <= HI)]
    # One level, and the light side not so much brighter than the far side that half the circle is lost.
    Y = band @ W; wide = np.exp(ndi.gaussian_filter(np.log(Y), [30 * ppd, 35 * ppd], mode=('nearest', 'wrap')))
    band = band * (np.median(Y) / wide)[..., None] ** 0.6 * (level / np.median(Y))
    Y = band @ W; mid = np.median(Y)
    band = band * ((Y / mid) ** (con - 1))[..., None]
    Y = (band @ W)[..., None]; band = np.maximum(Y + (band - Y) * sat, 0)
    band = band * (1 + band / 2.2 ** 2) / (1 + band)                       # bright clouds roll off, never clip flat
    h = round(width / 360 * (HI - LO))
    zoom = [ndi.zoom(ndi.gaussian_filter(band[..., c], [.35 * N / width] * 2, mode=('nearest', 'wrap')), (h / band.shape[0], width / N), order=1, mode='nearest', grid_mode=True) for c in range(3)]
    img = np.clip(np.stack(zoom, -1), 0, 1) ** (1 / 2.2)
    rng = np.random.default_rng(7); u = np.clip(img * 255 + rng.random(img.shape[:2])[..., None] - .0, 0, 255).astype(np.uint8)
    open(f'{out}/{name}.ppm', 'wb').write(b'P6 %d %d 255\n' % (u.shape[1], u.shape[0]) + u.tobytes())
    lum = ndi.gaussian_filter1d((a[(el > -1) & (el < 25)] @ W).mean(0), 4 * ppd, mode='wrap')
    print(name, u.shape, 'taken out: %.0f%% of the band' % (100 * thing[(el >= LO) & (el <= HI)].mean()), 'sun at %.3f across' % (np.argmax(lum) / N))
