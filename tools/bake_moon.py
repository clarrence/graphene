"""Cut Laurie's moon photo (design/moon-from-laurie/moon-hd-2026-12-18.jpg) out of its sky for gra-phene's sky moon. Run with python -I.

Writes app/res/raw/moon_photo.jpg: 128 x 128, grey, the disc filling it, outside it black. Her photo is half lit with the dark half lifted
(earthshine), so the light across it is taken out (divided by a wide blur) and only the ground's own pattern is kept: the seas, the bright
highlands, the craters. The launcher lights that pattern itself from the true phase, so the moon is hers and the light is tonight's."""
import subprocess, numpy as np, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "design/moon-from-laurie/moon-hd-2026-12-18.jpg"; OUT = ROOT / "app/res/raw/moon_photo.jpg"
N = 2000
raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(SRC), "-vf", f"scale={N}:{N}", "-f", "rawvideo", "-pix_fmt", "gray", "-"], capture_output=True, check=True).stdout
a = np.frombuffer(raw, np.uint8).reshape(N, N).astype(np.float32)
# the disc: everything clearly brighter than the sky round it (the dark half is lifted enough to count); the glow is cut by a high bar
# the disc's edge: along 180 rays from near the middle, where the light falls off hardest; then a circle fitted to those points, twice
def edge(cx, cy):
    pts = []
    for th in np.linspace(0, 2 * np.pi, 180, endpoint=False):
        rr = np.arange(150, 600); x = np.clip((cx + rr * np.cos(th)).astype(int), 0, N - 1); y = np.clip((cy + rr * np.sin(th)).astype(int), 0, N - 1)
        prof = np.convolve(a[y, x], np.ones(5) / 5, mode="same"); d = prof[6:] - prof[:-6]
        k = int(np.argmin(d[5:-5])) + 8; pts.append((cx + rr[k] * np.cos(th), cy + rr[k] * np.sin(th)))
    pts = np.array(pts); A = np.c_[2 * pts, np.ones(len(pts))]; b = (pts ** 2).sum(1)
    sol = np.linalg.lstsq(A, b, rcond=None)[0]; return sol[0], sol[1], np.sqrt(sol[2] + sol[0] ** 2 + sol[1] ** 2)
cx, cy, r = edge(N / 2, N / 2); cx, cy, r = edge(cx, cy)
print(f"disc at {cx:.0f},{cy:.0f} radius {r:.0f} px")
r0 = r * 0.985      # just inside the edge, so no sky or glow comes with it
S = 128
yy, xx = np.mgrid[0:S, 0:S].astype(np.float32); u = (xx + 0.5) / S * 2 - 1; v = (yy + 0.5) / S * 2 - 1
sx = np.clip(cx + u * r0, 0, N - 1).astype(int); sy = np.clip(cy + v * r0, 0, N - 1).astype(int)
# average 4 x 4 source pixels per output pixel, so it shrinks cleanly
acc = np.zeros((S, S), np.float32)
st = r0 * 2 / S
for oy in range(4):
    for ox in range(4):
        acc += a[np.clip(sy + int((oy - 1.5) * st / 4), 0, N - 1), np.clip(sx + int((ox - 1.5) * st / 4), 0, N - 1)]
acc /= 16
inside = u * u + v * v < 1
# take the light out: divide by a wide blur of itself (inside the disc only)
def blur(x, k):
    for ax in (0, 1):
        c = np.cumsum(np.pad(x, [(k, k) if i == ax else (0, 0) for i in (0, 1)], mode="edge"), axis=ax)
        x = (np.take(c, range(2 * k, c.shape[ax]), axis=ax) - np.take(c, range(0, c.shape[ax] - 2 * k), axis=ax)) / (2 * k)
    return x
w = inside.astype(np.float32)
# her moon is lit from the top with a straight shadow line across it, so the light is a function of height: each row's median, smoothed
rowm = np.array([np.median(acc[y][inside[y]]) if inside[y].any() else 1.0 for y in range(S)], np.float32)
rowm = np.convolve(np.pad(rowm, 3, mode="edge"), np.ones(7) / 7, mode="valid")
lb = np.maximum(rowm[:, None], 1) * np.ones((1, S), np.float32)
alb = np.where(inside, acc / np.maximum(lb, 1), 0)
alb = np.clip(0.62 + (alb - 1) * 0.9, 0, 1)      # 0.62 is the moon's middle grey; the pattern a little stronger, since it is drawn small
img = (alb * 255 + 0.5).astype(np.uint8)
subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "gray", "-s", f"{S}x{S}", "-i", "-", "-q:v", "3", str(OUT)], input=img.tobytes(), check=True)
print(OUT.name, OUT.stat().st_size)
