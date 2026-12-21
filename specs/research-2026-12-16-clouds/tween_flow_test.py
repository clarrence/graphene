import sys, glob, os, cv2, numpy as np
A, B, out = sys.argv[1], sys.argv[2], sys.argv[3]
def sets(d):
    r = {}
    for f in glob.glob(os.path.join(d, "*.jpg")):
        k = os.path.basename(f).rsplit(".", 1)[0].split("-")   # ID-DIR-EXP
        r.setdefault(k[1], {})[k[2]] = f
    return r
sa, sb = sets(A), sets(B)
best = None
for k in sorted(set(sa) & set(sb)):
    f = sa[k].get("2") or sorted(sa[k].values())[0]
    g = cv2.imread(f, 0); g = cv2.resize(g, (480, int(480 * g.shape[0] / g.shape[1])))
    top = g[: g.shape[0] // 2].astype(np.float32)
    score = top.std() * (top.mean() > 60)          # bright, structured sky
    if best is None or score > best[0]: best = (score, k)
k = best[1]; ea = "2" if "2" in sa[k] else sorted(sa[k])[0]
a = cv2.imread(sa[k][ea]); b = cv2.imread(sb[k].get(ea) or sorted(sb[k].values())[0])
W = 960; a = cv2.resize(a, (W, int(W * a.shape[0] / a.shape[1]))); b = cv2.resize(b, (a.shape[1], a.shape[0]))
# 1. take out the hand-held camera move: features on the whole frame, one homography
ga, gb = cv2.cvtColor(a, cv2.COLOR_BGR2GRAY), cv2.cvtColor(b, cv2.COLOR_BGR2GRAY)
orb = cv2.ORB_create(3000); ka, da = orb.detectAndCompute(ga, None); kb, db = orb.detectAndCompute(gb, None)
m = sorted(cv2.BFMatcher(cv2.NORM_HAMMING, True).match(da, db), key=lambda x: x.distance)[:400]
H, inl = cv2.findHomography(np.float32([kb[x.trainIdx].pt for x in m]), np.float32([ka[x.queryIdx].pt for x in m]), cv2.RANSAC, 3)
b = cv2.warpPerspective(b, H, (W, a.shape[0]), borderMode=cv2.BORDER_REFLECT); gb = cv2.cvtColor(b, cv2.COLOR_BGR2GRAY)
# 2. what is left is the clouds moving: dense flow both ways
dis = cv2.DISOpticalFlow_create(cv2.DISOPTICAL_FLOW_PRESET_MEDIUM)
fab = dis.calc(ga, gb, None); fba = dis.calc(gb, ga, None)
h, w = ga.shape; gx, gy = np.meshgrid(np.arange(w, dtype=np.float32), np.arange(h, dtype=np.float32))
N = 48
for i in range(N + 1):
    t = i / N
    wa = cv2.remap(a, gx - t * fba[..., 0] * -1 * -1 + 0, gy, cv2.INTER_LINEAR) if False else cv2.remap(a, gx + t * fba[..., 0], gy + t * fba[..., 1], cv2.INTER_LINEAR, borderMode=cv2.BORDER_REFLECT)
    wb = cv2.remap(b, gx + (1 - t) * fab[..., 0], gy + (1 - t) * fab[..., 1], cv2.INTER_LINEAR, borderMode=cv2.BORDER_REFLECT)
    cv2.imwrite(os.path.join(out, "%03d.png" % i), cv2.addWeighted(wa, 1 - t, wb, t, 0))
mag = np.hypot(fab[..., 0], fab[..., 1])
print("direction", k, "exposure", ea, "camera matches kept", int(inl.sum()), "of", len(m), "| sky motion median %.1f px, 90th %.1f px (of %d wide)" % (np.median(mag[: h // 2]), np.percentile(mag[: h // 2], 90), W))
