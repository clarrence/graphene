"""Cut the sky band (75 degrees up to 3 below the line) from each stitched panorama, in the same .npy form exr_strips.py makes,
so exr_clouds.py can take Laurie's 43 stitched captures as well as her EXRs (18 Dec 2026). Linear light, 1920 wide.
Run: ~/miniconda3/bin/python3 -I tools/pano_strips.py <pano folder of .hdr> <out folder>"""
import sys, glob, os, cv2, numpy as np
src, out = sys.argv[1], sys.argv[2]
for p in sorted(glob.glob(os.path.join(src, "*.hdr"))):
    a = cv2.imread(p, cv2.IMREAD_ANYDEPTH | cv2.IMREAD_COLOR)
    if a is None: print("unreadable", p); continue
    a = a[..., ::-1].astype(np.float32); h, w, _ = a.shape
    r0, r1 = int((90 - 75) / 180 * h), int((90 + 3) / 180 * h)
    band = cv2.resize(a[r0:r1], (1920, round((r1 - r0) * 1920 / w)), interpolation=cv2.INTER_AREA)
    key = os.path.basename(p)[:-4]
    np.save(os.path.join(out, key + ".npy"), band)
    sky = band[: int(band.shape[0] * .8)]; m = np.percentile(sky.mean(2), 60); x = band * (0.42 / max(m, 1e-6)); x = np.clip(x / (1 + x) * 1.35, 0, 1) ** (1 / 2.2)
    cv2.imwrite(os.path.join(out, key + ".jpg"), (x[..., ::-1] * 255).astype(np.uint8), [cv2.IMWRITE_JPEG_QUALITY, 85])
    print(key, band.shape, round(float(m), 4), flush=True)
