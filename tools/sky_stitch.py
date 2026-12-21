#!/usr/bin/env python3
"""sky_stitch.py: turn one HDR-eye capture (16 positions x 5 exposures) into a
level 360 x 180 equirectangular sky (2048x1024), HDR float + tone-mapped JPG.

usage:  ~/miniconda3/bin/python3 -I sky_stitch.py <capture_dir> <out_dir> [--exposure X]

Method (private photos: reads and writes only the paths given, no network):
 1. exiftool: exposure time, ISO, AccelerationVector (gravity in device coords).
 2. Per position: merge the 5 brackets to HDR (Debevec, response curve
    calibrated once per capture; falls back to sRGB if the curve is odd).
 3. Pose seed: gravity gives each camera's pitch and roll; only yaw is
    unknown.  Pairwise SIFT + rotation-only homography RANSAC -> relative
    rotations -> spanning tree -> yaw seeds (layout prior is the fallback for
    unmatched cameras).
 4. Refine: robust least squares on ray directions over all inlier matches
    (per-camera yaw, small pitch/roll with a 1.5 deg prior, one shared focal).
 5. Project to equirect with +up = -gravity (horizon = middle row), per-frame
    gain compensation, feathered weighted blend in linear radiance.
Frames are treated as rectilinear (iPhone ultrawide, already corrected).
"""
import sys, os, re, json, glob, time, subprocess, collections, argparse, heapq
import numpy as np
import cv2
from scipy.optimize import least_squares

W, H = 2048, 1024


# ---------------------------------------------------------------- metadata
def read_meta(d):
    files = sorted(glob.glob(os.path.join(d, '*.jpg')))
    o = subprocess.check_output(['exiftool', '-q', '-q', '-json', '-n', '-ExposureTime', '-ISO',
                                 '-AccelerationVector', '-FocalLengthIn35mmFormat',
                                 '-FileName'] + files)
    pos = collections.defaultdict(list)
    for x in json.loads(o):
        m = re.match(r'.*-(\d+)-(\d+)\.jpg$', x['FileName'])
        if not m or 'AccelerationVector' not in x:
            continue
        g = [float(v) for v in str(x['AccelerationVector']).split()]
        pos[int(m[1])].append(dict(file=os.path.join(d, x['FileName']), t=x['ExposureTime'],
                                   iso=x.get('ISO', 100), g=g, f35=x.get('FocalLengthIn35mmFormat', 13)))
    return pos


def check_layout(pos):
    if sorted(pos) != list(range(16)):
        return False, 'positions %d (%s..%s), not 16' % (len(pos), min(pos, default='-'), max(pos, default='-'))
    for p in pos:
        if len(pos[p]) != 5:
            return False, 'position %d has %d exposures' % (p, len(pos[p]))
    gz = {p: np.mean([e['g'][2] for e in pos[p]]) for p in pos}
    if not (all(abs(gz[p]) < 0.4 for p in range(8)) and all(gz[p] > 0.5 for p in range(8, 12))
            and all(gz[p] < -0.5 for p in range(12, 16))):
        return False, 'gravity pattern not ring8/up4/down4'
    return True, ''


# ---------------------------------------------------------------- HDR merge
def load_stack(entries):
    entries = sorted(entries, key=lambda e: e['t'])
    imgs = [cv2.imread(e['file'], cv2.IMREAD_COLOR | cv2.IMREAD_REDUCED_COLOR_2) for e in entries]
    times = np.array([e['t'] * e['iso'] / 100.0 for e in entries], np.float32)
    return imgs, times


def srgb_to_lin(x):
    x = x.astype(np.float32) / 255.0
    return np.where(x <= 0.04045, x / 12.92, ((x + 0.055) / 1.055) ** 2.4).astype(np.float32)


def merge_srgb(imgs, times):
    # One curve for all three channels (the iPhone writes sRGB), and one weight per pixel taken from its brightest channel, so a
    # channel that clips alone cannot tint the sky: Debevec's per-channel curves put rainbow bands round the sun (18 Dec 2026).
    num = 0; den = 0; order = np.argsort(times)
    for k, (im, t) in enumerate(zip(imgs, times)):
        z = im.astype(np.float32) / 255.0
        hi = z.max(2, keepdims=True); lo = z.min(2, keepdims=True)
        w = np.clip((1.0 - np.abs(2 * hi - 1) ** 4) * np.clip(lo * 20, 0, 1), 0, 1)
        if k != order[0]: w = np.where(hi > 0.96, 0.0, w)      # clipped: trust only the shortest exposure there
        w = w + 1e-4
        num = num + w * srgb_to_lin(im) / t
        den = den + w
    return (num / den).astype(np.float32)


def calibrate(pos):
    best = None
    for p in (4, 1, 6, 0, 2):
        imgs, times = load_stack(pos[p])
        small = [cv2.resize(i, None, fx=0.5, fy=0.5, interpolation=cv2.INTER_AREA) for i in imgs]
        cover = np.mean([np.mean((s > 20) & (s < 235)) for s in small])
        if best is None or cover > best[0]:
            best = (cover, small, times)
    _, small, times = best
    try:
        resp = cv2.createCalibrateDebevec(120, 10.0).process(small, times)
        r = resp[:, 0, :]
        if not np.all(np.diff(r, axis=0) > -0.05) or not np.all(np.isfinite(r)):
            return None
        return resp
    except cv2.error:
        return None


def merge_position(entries, resp):
    imgs, times = load_stack(entries)
    if resp is not None and os.environ.get('SKY_DEBEVEC'):
        return cv2.createMergeDebevec().process(imgs, times, resp)
    return merge_srgb(imgs, times)


# ---------------------------------------------------------------- geometry
def Ry(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rodrigues(v):
    return cv2.Rodrigues(np.asarray(v, np.float64))[0]


def gravity_basis(g_dev):
    """camera->world matrix at yaw 0. World: x right, y DOWN, z forward.
    Upright-portrait image (EXIF applied): cam x = dev x, cam y = -dev y, cam z = -dev z."""
    gx, gy, gz = g_dev
    d = np.array([gx, -gy, -gz]); d /= np.linalg.norm(d)
    z = np.array([0, 0, 1.0])
    f = z - d * (z @ d); f /= np.linalg.norm(f)
    x = np.cross(d, f)
    return np.vstack([x, d, f])


def prior_yaw(i):
    if i < 8:
        return np.radians(45.0 * i)
    return np.radians(90.0 * ((i - 8) % 4) + 45.0)


# ---------------------------------------------------------------- dense alignment
# SIFT between these wide frames gave too few matches (grass, big perspective
# change), so alignment is photometric: gravity-levelled frames are compared in a
# gain-free, high-passed log-luminance domain over their overlap.

def norm_image(rad, sigma):
    L = rad.mean(axis=2)
    lg = np.log(L + 1e-3 * np.median(L) + 1e-9)
    hp = lg - cv2.GaussianBlur(lg, (0, 0), 30)
    hp = cv2.GaussianBlur(hp, (0, 0), sigma)
    sd = np.sqrt(cv2.GaussianBlur(hp * hp, (0, 0), 30)) + 0.02
    return (hp / sd).astype(np.float32)


def pix_rays(pts, f, cx, cy):
    r = np.stack([(pts[:, 0] - cx) / f, (pts[:, 1] - cy) / f, np.ones(len(pts))], 1)
    return r / np.linalg.norm(r, axis=1, keepdims=True)


def sample_pts(w, h, stride, margin=6):
    yy, xx = np.mgrid[margin:h - margin:stride, margin:w - margin:stride]
    return np.stack([xx.ravel(), yy.ravel()], 1).astype(np.float64)


def pair_resid(Ri, Rj, f, Ni, Nj, pts, vals_i, cx, cy, ew):
    """residual of image i's samples against image j; invalid -> 0; weights by edge feather"""
    wr = pix_rays(pts, f, cx, cy) @ Ri.T            # world rays of i's samples
    c = wr @ Rj                                      # into camera j
    z = c[:, 2]
    zz = np.where(z > 0.05, z, 1.0)
    u = f * c[:, 0] / zz + cx; v = f * c[:, 1] / zz + cy
    m = (z > 0.05) & (u > 2) & (u < Nj.shape[1] - 3) & (v > 2) & (v < Nj.shape[0] - 3)
    out = np.zeros(len(pts))
    if m.sum() == 0:
        return out, 0
    uu = u[m].astype(np.float32); vv = v[m].astype(np.float32)
    s = cv2.remap(Nj, uu.reshape(-1, 1), vv.reshape(-1, 1), cv2.INTER_LINEAR).ravel()
    out[m] = (vals_i[m] - s) * ew[m]
    return out, int(m.sum())


class Dense:
    def __init__(self, rads, Ms, f0, w, h):
        self.rads, self.Ms, self.f0, self.w, self.h = rads, Ms, f0, w, h
        self.n = len(rads)
        self.cx, self.cy = (w - 1) / 2.0, (h - 1) / 2.0

    def set_level(self, sigma, stride):
        self.pts = sample_pts(self.w, self.h, stride)
        xx, yy = self.pts[:, 0], self.pts[:, 1]
        d = np.minimum(np.minimum(xx, self.w - 1 - xx) / (self.w / 4.0), np.minimum(yy, self.h - 1 - yy) / (self.h / 4.0))
        self.ew = np.clip(d, 0, 1)            # down-weight image borders (vignette, stretch)
        self.N = [norm_image(r, sigma) for r in self.rads]
        self.vals = [cv2.remap(N, self.pts[:, 0].astype(np.float32).reshape(-1, 1),
                               self.pts[:, 1].astype(np.float32).reshape(-1, 1), cv2.INTER_LINEAR).ravel()
                     for N in self.N]

    def Rcw(self, i, yaw, dp, dr):
        return Ry(yaw[i]) @ self.Ms[i] @ rodrigues([dp[i], 0, dr[i]])

    def pairs_for(self, Rs, f, ids_a, ids_b, min_overlap=3000):
        res = []
        for i in ids_a:
            for j in ids_b:
                if i == j:
                    continue
                res.append((i, j))
        return res

    def cost_scan(self, i, yaw_i, placed, Rs, f):
        """mean squared residual of camera i at yaw_i vs already placed cameras"""
        Ri = Ry(yaw_i) @ self.Ms[i]
        tot = 0.0; cnt = 0
        for j in placed:
            r, nv = pair_resid(Ri, Rs[j], f, self.N[i], self.N[j], self.pts, self.vals[i], self.cx, self.cy, self.ew)
            tot += float(np.sum(r * r)); cnt += nv
        return (tot / cnt if cnt > 1500 else 9.0), cnt

    def solve(self, yaw, dp, dr, f, active, max_nfev=25):
        n = self.n
        act = sorted(active)
        k = len(act)
        # pairs with real overlap at current pose
        Rs = {i: self.Rcw(i, yaw, dp, dr) for i in act}
        pairs = []
        for i in act:
            for j in act:
                if i != j:
                    _, nv = pair_resid(Rs[i], Rs[j], f, self.N[i], self.N[j], self.pts, self.vals[i], self.cx, self.cy, self.ew)
                    if nv > 2500:
                        pairs.append((i, j, nv))
        idx = {c: a for a, c in enumerate(act)}
        sig = np.radians(1.5)

        def unpack(x):
            y = yaw.copy(); p = dp.copy(); r = dr.copy()
            for c, a in idx.items():
                y[c] = x[a]; p[c] = x[k + a]; r[c] = x[2 * k + a]
            return y, p, r, x[3 * k] * self.f0

        def fun(x):
            y, p, r, ff = unpack(x)
            Rl = {c: self.Rcw(c, y, p, r) for c in act}
            out = []
            for i, j, nv in pairs:
                res, _ = pair_resid(Rl[i], Rl[j], ff, self.N[i], self.N[j], self.pts, self.vals[i], self.cx, self.cy, self.ew)
                out.append(res / np.sqrt(max(nv, 2500)) * 8.0)
            out.append(x[k:2 * k] / sig); out.append(x[2 * k:3 * k] / sig)
            out.append(np.array([(x[0] - 0) * 0.0]))
            return np.concatenate(out)

        x0 = np.concatenate([[yaw[c] for c in act], [dp[c] for c in act], [dr[c] for c in act], [f / self.f0]])
        lb = np.concatenate([np.full(k, -np.inf), np.full(2 * k, np.radians(-6)), [0.8]])
        ub = np.concatenate([np.full(k, np.inf), np.full(2 * k, np.radians(6)), [1.25]])
        x0[k:3 * k] = np.clip(x0[k:3 * k], lb[k:3 * k] + 1e-6, ub[k:3 * k] - 1e-6)
        # sparsity: residual blocks per pair depend on (yaw,dp,dr of i and j, f)
        rows = []; off = 0
        import scipy.sparse as sp
        S = sp.lil_matrix((sum(len(self.pts) for _ in pairs) + 2 * k + 1, 3 * k + 1), dtype=int)
        for i, j, nv in pairs:
            for c in (i, j):
                a = idx[c]
                for q in (a, k + a, 2 * k + a):
                    S[off:off + len(self.pts), q] = 1
            S[off:off + len(self.pts), 3 * k] = 1
            off += len(self.pts)
        for a in range(k):
            S[off + a, k + a] = 1; S[off + k + a, 2 * k + a] = 1
        r0 = fun(x0)
        res = least_squares(fun, x0, bounds=(lb, ub), loss='soft_l1', f_scale=0.6, jac_sparsity=S.tocsr(),
                            max_nfev=max_nfev, x_scale=np.concatenate([np.full(3 * k, 0.02), [0.05]]))
        y, p, r, ff = unpack(res.x)
        r1 = fun(res.x)
        return y, p, r, ff, float(np.mean(r0 ** 2)), float(np.mean(r1 ** 2))


# ---------------------------------------------------------------- projection
def make_dirs(w, h):
    lon = (np.arange(w) + 0.5) / w * 2 * np.pi - np.pi
    lat = np.pi / 2 - (np.arange(h) + 0.5) / h * np.pi
    LON, LAT = np.meshgrid(lon, lat)
    return np.stack([np.cos(LAT) * np.sin(LON), -np.sin(LAT), np.cos(LAT) * np.cos(LON)], -1).astype(np.float64)


def feather(h, w):
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    d = np.minimum(np.minimum(xx, w - 1 - xx) / (w / 2.0), np.minimum(yy, h - 1 - yy) / (h / 2.0))
    d = np.clip(d, 0, 1)
    return (d * d * (3 - 2 * d)).astype(np.float32) + 1e-4


def project(rad, wmap, Rcw, f, cx, cy, dirs):
    c = dirs @ Rcw
    z = c[..., 2]
    zz = np.where(z > 0.02, z, 1.0)
    u = (f * c[..., 0] / zz + cx).astype(np.float32)
    v = (f * c[..., 1] / zz + cy).astype(np.float32)
    valid = (z > 0.02) & (u >= 0) & (u <= rad.shape[1] - 1) & (v >= 0) & (v <= rad.shape[0] - 1)
    u[~valid] = -1; v[~valid] = -1
    img = cv2.remap(rad, u, v, cv2.INTER_LINEAR, borderMode=cv2.BORDER_CONSTANT, borderValue=0)
    ww = cv2.remap(wmap, u, v, cv2.INTER_LINEAR, borderMode=cv2.BORDER_CONSTANT, borderValue=0)
    return img, ww * valid


def solve_gains(rads, Rs, f, cx, cy, wmap):
    dirs = make_dirs(512, 256)
    n = len(rads)
    layers = []
    for i in range(n):
        layers.append(project(cv2.resize(rads[i], None, fx=0.5, fy=0.5, interpolation=cv2.INTER_AREA),
                              cv2.resize(wmap, None, fx=0.5, fy=0.5), Rs[i], f / 2, cx / 2, cy / 2, dirs))
    G = np.zeros((n, 3))
    for c in range(3):
        rows = []; rhs = []
        for i in range(n):
            for j in range(i + 1, n):
                m = (layers[i][1] > 0.3) & (layers[j][1] > 0.3)
                if m.sum() < 400:
                    continue
                a = layers[i][0][..., c][m]; b = layers[j][0][..., c][m]
                keep = (a > 1e-7) & (b > 1e-7)
                if keep.sum() < 300:
                    continue
                r = np.median(np.log(a[keep]) - np.log(b[keep]))
                wt = np.sqrt(min(int(keep.sum()), 5000))
                row = np.zeros(n); row[i] = wt; row[j] = -wt
                rows.append(row); rhs.append(-r * wt)
        if not rows:
            continue
        A = np.vstack([np.array(rows), 5.0 * np.eye(n)]); b = np.concatenate([rhs, np.zeros(n)])
        G[:, c] = np.clip(np.linalg.lstsq(A, b, rcond=None)[0], -1.5, 1.5)
    return np.exp(G).astype(np.float32)


def tonemap(hdr, exposure):
    x = np.maximum(hdr * exposure, 0)
    y = np.clip((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0, 1)     # ACES fit
    y = np.where(y <= 0.0031308, 12.92 * y, 1.055 * np.power(y, 1 / 2.4) - 0.055)
    return (np.clip(y, 0, 1) * 255 + 0.5).astype(np.uint8)


def horizon_stats(pano8):
    """per 16 column blocks: row of the strongest vertical step near the middle"""
    g = cv2.GaussianBlur(cv2.cvtColor(pano8, cv2.COLOR_BGR2GRAY).astype(np.float32), (0, 0), 2)
    rows = []
    for b in range(16):
        d = np.abs(np.diff(g[:, b * 128:(b + 1) * 128].mean(1)))[380:660]
        rows.append(int(np.argmax(d)) + 380)
    return rows


# ---------------------------------------------------------------- main
def stitch(cap, out, exposure=None):
    t0 = time.time()
    name = os.path.basename(os.path.normpath(cap))
    log = dict(capture=name)
    pos = read_meta(cap)
    ok, why = check_layout(pos)
    if not ok:
        log['status'] = 'skipped: layout differs: ' + why
        return log
    resp = calibrate(pos)
    log['response'] = 'debevec' if resp is not None else 'sRGB fallback'
    n = 16
    rads, Ms, feats = [], [], []
    for p in range(n):
        rad = merge_position(pos[p], resp)
        rads.append(rad)
        Ms.append(gravity_basis(np.mean([e['g'] for e in pos[p]], axis=0)))
    h, w = rads[0].shape[:2]
    f0 = (pos[0][0]['f35'] or 13) * np.hypot(w, h) / np.hypot(36, 24)
    log['f0_px'] = round(float(f0), 1)
    log['elev_deg'] = [round(float(np.degrees(np.arcsin(np.clip(-Ms[i][1, 2], -1, 1)))), 1) for i in range(n)]
    D = Dense(rads, Ms, f0, w, h)
    yaw = np.array([prior_yaw(i) for i in range(n)]); dp = np.zeros(n); dr = np.zeros(n); f = f0
    # stage 1: ring, coarse to fine
    ring = list(range(8))
    D.set_level(7.0, 12)
    yaw, dp, dr, f, c0, c1 = D.solve(yaw, dp, dr, f, ring, 15)
    log['ring_cost'] = [round(c0, 4), round(c1, 4)]
    # stage 2: the up row and the down row are each 4 frames at 90 deg steps with an
    # unknown common offset: scan the offset against what is already placed
    placed = list(ring)
    for grp, span in ((list(range(8, 12)), 12), (list(range(12, 16)), 6)):
        Rs = {j: D.Rcw(j, yaw, dp, dr) for j in placed}
        best = (9e9, 0.0)
        # clean captures put both rows within 4 deg of 0; the down row (grass, parallax) is least reliable
        for th in np.radians(np.arange(-span, span + 0.1, 2)):
            tot = 0.0
            for k, i in enumerate(grp):
                cst, cnt = D.cost_scan(i, th + k * np.pi / 2, placed, Rs, f)
                tot += cst
            if tot < best[0]:
                best = (tot, th)
        for i_, i in enumerate(grp):
            yaw[i] = best[1] + i_ * np.pi / 2
        log.setdefault('row_offset_deg', []).append([round(float(np.degrees(best[1]) % 360), 1), round(best[0] / 4, 3)])
        placed += grp
    # stage 3: everything together, coarse to fine
    for sg, st, nf in ((7.0, 12, 12), (3.5, 8, 12), (1.8, 7, 12)):
        D.set_level(sg, st)
        yaw, dp, dr, f, c0, c1 = D.solve(yaw, dp, dr, f, list(range(n)), nf)
    log['all_cost'] = [round(c0, 4), round(c1, 4)]
    rig = D
    log['f_px'] = round(float(f), 1)
    log['yaw_deg'] = [round(float(np.degrees(yaw[i])), 1) for i in range(n)]
    log['dpitch_deg'] = [round(float(np.degrees(v)), 2) for v in dp]
    log['droll_deg'] = [round(float(np.degrees(v)), 2) for v in dr]
    Rs = [D.Rcw(i, yaw, dp, dr) for i in range(n)]
    cx, cy = (w - 1) / 2.0, (h - 1) / 2.0
    wmap = feather(h, w)
    gains = solve_gains(rads, Rs, f, cx, cy, wmap)
    log['gains'] = [[round(float(v), 2) for v in g] for g in gains]
    log['gain_range'] = [round(float(gains.min()), 3), round(float(gains.max()), 3)]
    dirs = make_dirs(W, H)
    num = np.zeros((H, W, 3), np.float32); den = np.zeros((H, W, 1), np.float32)
    for i in range(n):
        src = cv2.GaussianBlur(rads[i] * gains[i][None, None, :], (0, 0), 0.7)
        im, ww = project(src, wmap, Rs[i], f, cx, cy, dirs)
        ww = ww[..., None] ** 2
        num += im * ww; den += ww
    hdr = np.where(den > 1e-9, num / np.maximum(den, 1e-9), 0).astype(np.float32)
    hole = den[..., 0] <= 1e-9
    log['coverage'] = round(float(1 - hole.mean()), 4)
    if hole.any():
        b = cv2.GaussianBlur(hdr, (0, 0), 20); wb = cv2.GaussianBlur((~hole).astype(np.float32), (0, 0), 20)
        hdr = np.where(hole[..., None], b / np.maximum(wb[..., None], 1e-6), hdr)
    L = hdr.mean(2)
    log['radiance_median'] = float(np.median(L)); log['radiance_p99'] = float(np.percentile(L, 99))
    if exposure is None:
        # roughly what a camera's auto-exposure would do, but night stays dark: 3.9e-5 at a sunny median of 4300
        exposure = float(0.013 * max(log['radiance_median'], 1e-3) ** -0.7)
    log['exposure'] = exposure
    jpg = tonemap(hdr, exposure)
    log['horizon_rows'] = horizon_stats(jpg)
    os.makedirs(out, exist_ok=True)
    cv2.imwrite(os.path.join(out, name + '.jpg'), jpg, [cv2.IMWRITE_JPEG_QUALITY, 92])
    try:
        cv2.imwrite(os.path.join(out, name + '.hdr'), hdr)
    except cv2.error as e:
        log['hdr_write'] = str(e)[:80]
    log['status'] = 'ok'
    log['seconds'] = round(time.time() - t0, 1)
    return log


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('capture'); ap.add_argument('out')
    ap.add_argument('--exposure', type=float, default=None)
    a = ap.parse_args()
    lg = stitch(a.capture, a.out, a.exposure)
    os.makedirs(os.path.join(a.out, 'logs'), exist_ok=True)
    json.dump(lg, open(os.path.join(a.out, 'logs', lg['capture'] + '.json'), 'w'), indent=1)
    print(json.dumps(lg))
