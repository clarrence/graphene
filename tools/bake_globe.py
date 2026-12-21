"""Bake the globe's three maps for gra-phene from NASA Earth Observatory imagery (credit: NASA Earth Observatory).

Run with python -I. Reads the downloads folder, writes app/res/raw/globe_day.webp, globe_night.webp, globe_cloud.webp (by way of JPEG) (1024 x 512, equirectangular,
west edge at -180). The clouds are IMAGINED: fractal noise shaped by where clouds usually are (the storm tracks near 50 degrees, the band of
storms near the equator, clear deserts near 25 degrees). The launcher adds real cloud over the 15 cities from the weather it asks for.
"""
import sys, pathlib, subprocess
W, H = 1024, 512
import numpy as np
# Pillow is broken on this Mac (18 Dec 2026), so ffmpeg reads, scales and writes the pictures; numpy does the rest.
def load(path, gray=False):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-vf", f"scale={W}:{H}:flags=lanczos", "-f", "rawvideo", "-pix_fmt",
                          "gray" if gray else "rgb24", "-"], capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.uint8).reshape((H, W) if gray else (H, W, 3))
def save(a, path, q):
    gray = a.ndim == 2
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "gray" if gray else "rgb24", "-s", f"{W}x{H}", "-i", "-",
                    "-q:v", str(q), "-pix_fmt", "gray" if gray else "yuvj444p", str(path)], input=a.tobytes(), check=True)
def up(g):
    """A small grid of noise, smoothly stretched to W x H (wrapping east-west)."""
    gh, gw = g.shape
    y = np.linspace(0, gh - 1, H); x = np.linspace(0, gw, W, endpoint=False)
    y0 = np.floor(y).astype(int); x0 = np.floor(x).astype(int); fy = y - y0; fx = x - x0
    fy = fy * fy * (3 - 2 * fy); fx = fx * fx * (3 - 2 * fx)
    y1 = np.minimum(y0 + 1, gh - 1); x1 = (x0 + 1) % gw
    a = g[y0][:, x0]; b = g[y0][:, x1]; c = g[y1][:, x0]; d = g[y1][:, x1]
    return (a * (1 - fx) + b * fx) * (1 - fy)[:, None] + (c * (1 - fx) + d * fx) * fy[:, None]

SRC = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "/Volumes/OWC-SSD/claude dumping/nasa-maps-2026-12-18")
OUT = pathlib.Path(__file__).resolve().parent.parent / "app" / "res" / "raw"

def day(month):
    name = {12: "world.200412.3x5400x2700.jpg", 7: "world.200407.3x5400x2700.jpg"}[month]
    a = load(SRC / name).astype(np.float32) / 255.0
    a = np.clip((a - 0.02) * 1.08, 0, 1) ** 0.92      # a touch brighter for a dark room at ten feet
    return (a * 255 + 0.5).astype(np.uint8)

def night():
    a = load(SRC / "BlackMarble_2016_01deg_gray.jpg", True).astype(np.float32) / 255.0
    a = np.clip((a - 0.05) / 0.95, 0, 1) ** 0.75      # the faint haze goes; towns stay, brighter
    return (a * 255 + 0.5).astype(np.uint8)

def clouds(seed=7):
    rng = np.random.default_rng(seed)
    acc = np.zeros((H, W), np.float32)
    # Laurie, 18 Dec 2026: "a little less fuzzy and a little bit less blown out". So: more fine detail (the high octaves stay strong),
    # each octave stretched east-west as the winds stretch real cloud, and the field warped by a second noise so edges go wispy, not round.
    for octave, amp in ((8, 1.0), (16, 0.62), (32, 0.45), (64, 0.32), (128, 0.22), (256, 0.13)):
        acc += amp * up(rng.random((octave // 3 + 1, octave)).astype(np.float32))      # wraps east to west: no seam at the date line
    acc = (acc - acc.min()) / (acc.max() - acc.min())
    wx = up(rng.random((9, 24)).astype(np.float32)) + 0.5 * up(rng.random((17, 48)).astype(np.float32))
    wy = up(rng.random((9, 24)).astype(np.float32)) + 0.5 * up(rng.random((17, 48)).astype(np.float32))
    yy0, xx0 = np.mgrid[0:H, 0:W].astype(np.float32)
    acc = acc[np.clip(yy0 + 6 * (wy - 0.75), 0, H - 1).astype(int), ((xx0 + 22 * (wx - 0.75)) % W).astype(int)]
    lat = np.linspace(90, -90, H)[:, None]
    where = (0.55 * np.exp(-((np.abs(lat) - 52) / 14) ** 2)          # the storm tracks
             + 0.45 * np.exp(-((lat - 6) / 7) ** 2)                    # the band of storms by the equator
             - 0.35 * np.exp(-((np.abs(lat) - 24) / 8) ** 2)           # the clear deserts
             + 0.25)
    c = np.clip((acc - 0.52 + 0.42 * where) * 3.2, 0, 1); c = 0.84 * c * c * (3 - 2 * c)      # crisp edges; even the thickest is not pure white      # most of the world is clear; cloud in bands and swirls
    # a few swirls, as low pressure makes: twist the field round a handful of points in the storm tracks
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    out = c.copy()
    for _ in range(6):
        cy = H / 2 + rng.choice([-1, 1]) * rng.uniform(0.25, 0.33) * H
        cx = rng.uniform(0, W)
        dx = (xx - cx + W / 2) % W - W / 2; dy = yy - cy
        r = np.hypot(dx, dy); th = 2.2 * np.exp(-r / 38.0) * (1 if cy < H / 2 else -1)
        sx = (cx + dx * np.cos(th) - dy * np.sin(th)) % W; sy = np.clip(cy + dx * np.sin(th) + dy * np.cos(th), 0, H - 1)
        m = r < 260      # the twist fades out smoothly well inside this, so there is no edge
        out[m] = out[sy[m].astype(int), sx[m].astype(int)]
    out *= np.clip((82 - np.abs(lat)) / 14, 0.15, 1)      # thin near the poles, where the flat map pinches to a point and streaks
    return (np.clip(out, 0, 1) * 255 + 0.5).astype(np.uint8)

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    save(day(12), OUT / "globe_day.jpg", 3)
    save(night(), OUT / "globe_night.jpg", 3)
    save(clouds(), OUT / "globe_cloud.jpg", 4)
    # Since 18 Dec 2026 the app carries WebP (quality 86: 105 KB against 163 KB of JPEG, PSNR 40 to 49 dB). Two files of one name in res/raw
    # will not build, so each JPEG becomes WebP here and goes.
    for n in ("globe_day", "globe_night", "globe_cloud"):
        subprocess.run(["cwebp", "-quiet", "-q", "86", "-m", "6", str(OUT / f"{n}.jpg"), "-o", str(OUT / f"{n}.webp")], check=True)
        (OUT / f"{n}.jpg").unlink()
    for f in ("globe_day.jpg", "globe_night.jpg", "globe_cloud.jpg"):
        print(f, (OUT / f).stat().st_size)
