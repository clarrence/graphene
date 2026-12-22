#!/usr/bin/python3
"""Cloud and rain crossing one of Laurie's EXR skies, from real weather (22 Dec 2026, specs/057-cloud-and-rain.md).

A look test on the Mac. Nothing here runs on the stick and no launcher code is touched.

What it does:
  1. asks Open-Meteo once for Bristol (51.5, -2.6: the same rounded place and host the launcher uses) and keeps the answer;
  2. takes the clear strip as the still sky, and lifts the cloud out of two other strips of hers as see-through layers;
  3. slides each layer round the ring at the speed real cloud at that height would cross this screen;
  4. writes a film, a strip of stills through the coming hours, and one made-up rain picture (labelled as made up).

Run:   /usr/bin/python3 tools/cloud_rain_preview.py            (asks the internet once)
       /usr/bin/python3 tools/cloud_rain_preview.py saved.json (uses a kept answer, asks nothing)
Needs numpy, Pillow and ffmpeg. /usr/bin/python3 has them on Beefer; miniconda's Pillow is broken (libtiff).
"""
import json, math, os, subprocess, sys, time, urllib.request
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
STRIPS = os.path.join(HERE, '..', 'app', 'res', 'drawable-nodpi')
OUT = os.path.join(HERE, '..', 'specs', 'qa-cloud-and-rain')
URL = ('https://api.open-meteo.com/v1/forecast?latitude=51.5&longitude=-2.6'
       '&current=cloud_cover,cloud_cover_low,cloud_cover_mid,cloud_cover_high,precipitation,wind_speed_10m,wind_direction_10m,'
       'wind_speed_850hPa,wind_direction_850hPa,wind_speed_300hPa,wind_direction_300hPa'
       '&minutely_15=precipitation,cloud_cover_low,cloud_cover_mid,cloud_cover_high&forecast_minutely_15=12&past_minutely_15=0'
       '&timeformat=unixtime&timezone=GMT')

# The launcher's own sky: the whole circle is 3960 px (11 px a degree), 440 px high for 53 degrees up, 1920 on screen.
RING, HIGH, WIDE, PXDEG = 3960, 440, 1920, 11.0
BAR = 132                      # the caption under the sky, for the preview only
VIEW_AZ = 180.0                # the screen faces south: east on the left, west on the right
LOW_KM, HIGH_KM = 1.5, 9.0     # how high each layer is taken to be (850 hPa and 300 hPa, roughly)


def drift_px_per_s(kmh, from_deg, height_km, elev_deg=20.0):
    """How fast cloud at this height slides across the screen, in screen px a second. Minus is leftward.

    Cloud height_km up, seen elev_deg above the horizon, is height/sin(elev) away. Its speed over that distance is the
    angle it crosses each second; 11 px a degree turns that into pixels. Only the part of the wind that blows ACROSS
    the view slides it sideways; wind blowing straight at or away from the sofa barely moves it along the horizon.

    TODO(human): Laurie, this is the one place the feel is set. elev_deg=20 is my pick for "the middle of the strip".
    Raise it and everything moves faster (cloud overhead races); lower it and the sky calms. A floor (never under
    0.15 px/s) or a ceiling (never over 4) would also go here. The default below is plain physics, no taste added.
    """
    along = PXDEG * math.degrees((kmh / 3.6) * math.sin(math.radians(elev_deg)) / (height_km * 1000.0))
    across = math.sin(math.radians(from_deg - VIEW_AZ))     # a west wind (270) gives +1: cloud goes left, toward the east
    return -along * across


def compass(deg):
    return ['N', 'NNE', 'NE', 'ENE', 'E', 'ESE', 'SE', 'SSE', 'S', 'SSW', 'SW', 'WSW', 'W', 'WNW', 'NW', 'NNW'][int((deg % 360) / 22.5 + 0.5) % 16]


# ---------- her strips ----------

def strip(name):
    """One strip as numbers 0 to 1, at its own small size (the whole circle across)."""
    return np.asarray(Image.open(os.path.join(STRIPS, name + '.webp')).convert('RGB'), np.float32) / 255.0


def grow(a, mode=Image.BICUBIC):
    """Small strip to the ring's size on screen."""
    if a.ndim == 2:
        return np.asarray(Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8)).resize((RING, HIGH), mode), np.float32) / 255.0
    return np.asarray(Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8)).resize((RING, HIGH), mode), np.float32) / 255.0


def blur(a, r):
    """Soft blur that wraps round the ring (the strip is a circle, so the left edge meets the right)."""
    w = a.shape[1]
    im = Image.fromarray((np.clip(np.concatenate([a, a, a], 1), 0, 1) * 255).astype(np.uint8))
    return np.asarray(im.filter(ImageFilter.GaussianBlur(r)), np.float32)[:, w:2 * w] / 255.0


def smooth(x, lo, hi):
    x = np.clip((x - lo) / (hi - lo), 0, 1)
    return x * x * (3 - 2 * x)


class Layer:
    """Cloud lifted out of one photograph: its own colour, and a 'how much cloud is here' field to cut by the cover."""

    def __init__(self, name, white=0.0, max_alpha=1.0, soft=1.5, edge=9.0):
        rgb = strip(name)
        r, b = rgb[..., 0], rgb[..., 2]
        c = smooth(r / (b + 1e-3), 0.62, 0.92)                 # blue sky has little red; cloud has nearly as much red as blue
        # thick in the middle of a cloud, thin at its edge, with wide soft banks; the blown-out glare round the sun counts as thin,
        # so the first cloud to show is her real, textured cloud and not the featureless glow
        glare = blur(smooth(rgb.min(-1), 0.80, 0.97), 6)
        raw = 0.65 * blur(c, soft) + 0.35 * blur(c, 18) - 0.8 * glare
        # Each point is given its RANK among all points (0 thinnest, 1 thickest), so "cover 35%" is simply "rank over 0.65".
        order = raw.ravel().argsort().argsort().reshape(raw.shape).astype(np.float32) / raw.size
        field = blur(order, 1.5)
        self.edge = edge
        near = blur(c, 14)[..., None]
        fill = np.stack([blur(rgb[..., k] * c, 14) for k in range(3)], -1) / np.maximum(near, 0.02)   # cloud colour carried out past the cloud's edge
        mean = (rgb * c[..., None]).sum((0, 1)) / c.sum()                        # far from any cloud: the photograph's average cloud colour
        trust = np.clip(near / 0.25, 0, 1)
        fill = np.clip(fill, 0, 1) * trust + mean * (1 - trust)
        col = rgb * c[..., None] + fill * (1 - c[..., None])
        if white > 0:                                          # thin high cloud: one soft white, whatever light it was taken in
            col = col * (1 - white) + np.array([0.93, 0.95, 0.98], np.float32) * white
        self.col, self.field, self.max_alpha = grow(col), grow(field), max_alpha

    def alpha(self, cover):
        """The see-through mask for this share of sky covered. On the stick this is ONE colour-matrix line on a baked
        rank strip: a' = edge * a - edge * (1 - cover), which Android clamps to 0..1 by itself."""
        if cover <= 0.005:
            return None
        return np.clip((self.field - (1 - cover)) * self.edge + 0.5, 0, 1) * min(1.0, cover * 8.0) * self.max_alpha


def ring_noise(periods, gain, seed, squash=1.0, w=RING // 4, h=HIGH // 4):
    """Soft noise that joins up round the ring. Each layer of detail repeats a whole number of times round the circle.
    Rows near the horizon are squashed, the way a flat sheet of cloud looks when seen from underneath, far away."""
    rng = np.random.default_rng(seed)
    up = 1.0 - np.arange(h)[:, None] / h                           # 1 at the top of the strip, 0 on the horizon
    depth = squash / (up + 0.16)                                   # distance along the cloud sheet: far more of it near the horizon
    x = np.arange(w)[None, :] / w
    out = np.zeros((h, w), np.float32); amp = 1.0
    for per in periods:
        rows = int(per * 2.2 * squash) + 3
        lat = rng.random((rows, per)).astype(np.float32)
        fx = x * per; fy = depth * per / 9.0
        ix = np.floor(fx).astype(int); iy = np.floor(fy).astype(int) % (rows - 1)
        tx = fx - np.floor(fx); ty = fy - np.floor(fy)
        tx = tx * tx * (3 - 2 * tx); ty = ty * ty * (3 - 2 * ty)
        a = lat[iy, ix % per] * (1 - tx) + lat[iy, (ix + 1) % per] * tx
        b = lat[iy + 1, ix % per] * (1 - tx) + lat[iy + 1, (ix + 1) % per] * tx
        out += amp * (a * (1 - ty) + b * ty); amp *= gain
    return out


def cloud_light(names=('sky2_h_broken', 'sky2_h_heavy')):
    """The only thing taken from her photographs here: what colour a cloud's sunlit side and its grey side are."""
    px = np.concatenate([strip(n).reshape(-1, 3) for n in names])
    px = px[smooth(px[:, 0] / (px[:, 2] + 1e-3), 0.62, 0.92) > 0.8]
    lum = px.mean(1); lo, hi = np.percentile(lum, [20, 92])
    return px[lum >= hi].mean(0), px[lum <= lo].mean(0)


class SimLayer:
    """Cloud that is made, not photographed (Laurie, 22 Dec 2026: "It's a simulation"). Same hooks as Layer."""

    def __init__(self, periods, gain, seed, lit, grey, squash=1.0, max_alpha=1.0, edge=7.0, sun=(14, -7), flat=0.0):
        raw = ring_noise(periods, gain, seed, squash)
        order = raw.ravel().argsort().argsort().reshape(raw.shape).astype(np.float32) / raw.size
        # lit where the cloud thins toward the sun, grey where it thickens away from it: one subtraction, as build 038 did
        up = np.clip(np.arange(order.shape[0]) + sun[1], 0, order.shape[0] - 1)     # no wrapping top to bottom: only the ring joins up
        toward = np.roll(order, -sun[0], 1)[up]
        light = np.clip(0.55 + 2.2 * (order - toward) - 0.5 * (order - 0.6), 0, 1)[..., None] * (1 - flat) + flat
        self.col = grow(grey * (1 - light) + lit * light)
        self.field, self.max_alpha, self.edge = grow(blur(order, 1.0)), max_alpha, edge

    alpha = Layer.alpha


def window(a, x0):
    """1920 px of the ring starting at x0 (may be a fraction; wraps)."""
    i = int(math.floor(x0)); f = x0 - i
    idx = (np.arange(WIDE) + i) % RING
    if f < 1e-3:
        return a[:, idx]
    return a[:, idx] * (1 - f) + a[:, (idx + 1) % RING] * f


# ---------- the weather ----------

class Wx:
    def __init__(self, d, asked):
        c, m = d['current'], d['minutely_15']
        self.at, self.asked = c['time'], asked
        self.t = np.array(m['time'], float)
        self.low = 1 - (1 - np.array(m['cloud_cover_low'], float) / 100) * (1 - np.array(m['cloud_cover_mid'], float) / 100)
        self.high = np.array(m['cloud_cover_high'], float) / 100
        self.rain = np.array(m['precipitation'], float) * 4         # mm in 15 min -> mm an hour
        self.c = c
        self.v_low = drift_px_per_s(c['wind_speed_850hPa'], c['wind_direction_850hPa'], LOW_KM)
        self.v_high = drift_px_per_s(c['wind_speed_300hPa'], c['wind_direction_300hPa'], HIGH_KM)

    def at_time(self, sec):
        return (float(np.interp(sec, self.t, self.low)), float(np.interp(sec, self.t, self.high)), float(np.interp(sec, self.t, self.rain)))


# ---------- one picture ----------

def font(size):
    for p in ('/System/Library/Fonts/Helvetica.ttc', '/System/Library/Fonts/Supplemental/Arial.ttf'):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


class Painter:
    def __init__(self, sim=False):
        self.clear = grow(strip('sky2_h_clear'))
        self.wet = grow(strip('sky_wet'))
        self.base_x = 0.27 * RING                               # the emptiest stretch of her clear sky, so 0% cover looks like 0%
        if sim:
            # Her photographs give LIGHT only: the sky's colours (her clear sky blurred until no cloud is left) and a cloud's two colours.
            self.clear = grow(blur(blur(strip('sky2_h_clear'), 30), 30)); self.wet = grow(blur(strip('sky_wet'), 25))
            lit, grey = cloud_light()
            self.lowL = SimLayer((5, 11, 23, 47, 95), 0.55, 3, lit, grey)
            self.highL = SimLayer((7, 13, 29), 0.5, 11, np.array([0.95, 0.96, 0.99], np.float32), np.array([0.86, 0.89, 0.94], np.float32),
                                  squash=0.7, max_alpha=0.5, edge=2.2, flat=0.5)
        else:
            self.lowL = Layer('sky2_h_broken')                      # heaps and gaps, lit, from her midday broken sky
            self.highL = Layer('sky2_h_fair', white=1.0, max_alpha=0.5, soft=9, edge=2.5)   # the banks of her fair sky, blurred to a thin veil
        yy = np.arange(HIGH)[:, None] + 0 * np.arange(WIDE)[None, :]
        xx = np.arange(WIDE)[None, :]
        hill = HIGH - 30 - 14 * np.sin(xx / WIDE * math.pi) - 6 * np.sin(xx / 170.0)
        self.ground = np.clip((yy - hill) / 2.0, 0, 1)[..., None]
        rng = np.random.default_rng(7)
        self.streak_seed = rng.random((48, 3))
        self.f1, self.f2 = font(25), font(21)

    def sky(self, low, high, rain, sx_low, sx_high, wind10=(10, 250), tsec=0.0):
        """The sky band, 1920 x 440. Draw calls it stands for on the stick: 1 still sky + up to 2 for each moving layer."""
        base = window(self.clear, self.base_x)
        total = 1 - (1 - low) * (1 - 0.4 * high)
        lum = base.mean(-1, keepdims=True)
        pearl = (0.35 + 0.6 * lum) * np.array([0.80, 0.84, 0.90], np.float32)
        g = 0.75 * total ** 1.6                                 # the still sky pales to pearl as the cover closes
        out = base * (1 - g) + pearl * g
        wet = min(1.0, rain / 1.5)
        if wet > 0:
            out = out * (1 - 0.8 * wet) + window(self.wet, sx_low * 0.5) * 0.8 * wet
        a = self.highL.alpha(high)
        if a is not None:
            aw = window(a, self.base_x + 700 + sx_high)[..., None]
            out = out * (1 - aw) + window(self.highL.col, self.base_x + 700 + sx_high) * aw
        a = self.lowL.alpha(low)
        if a is not None:
            aw = window(a, self.base_x + sx_low)[..., None]
            shade = 1 - 0.38 * low ** 2 - 0.25 * wet           # a full lid is greyer than a lone cloud
            out = out * (1 - aw) + window(self.lowL.col, self.base_x + sx_low) * shade * aw
        if wet > 0:
            out = self.rain(out, wet, sx_low, wind10, tsec)
        gcol = np.array([0.055, 0.085, 0.15], np.float32) * (1 - 0.3 * total)
        return out * (1 - self.ground) + gcol * self.ground

    def rain(self, out, wet, sx_low, wind10, tsec):
        """Rain as three big soft hanging veils that travel with the low cloud, and one sheet of faint slanted streaks."""
        yy = np.arange(HIGH)[:, None] / HIGH
        xx = np.arange(WIDE)[None, :]
        veil = np.zeros((HIGH, WIDE), np.float32)
        for k, (cx, wdt) in enumerate(((500, 520), (1750, 700), (3050, 600))):
            x = (cx - sx_low - self.base_x) % RING
            for xo in (x, x - RING):
                veil += np.exp(-((xx - xo - 60 * yy) / wdt) ** 2 * 3) * smooth(yy, 0.25, 0.95)
        out = out * (1 - 0.45 * wet * np.clip(veil, 0, 1)[..., None]) + np.array([0.42, 0.46, 0.52], np.float32) * 0.18 * wet * np.clip(veil, 0, 1)[..., None]
        lean = math.atan2(wind10[0] / 3.6 * -math.sin(math.radians(wind10[1] - VIEW_AZ)), 6.5)     # drops fall at about 6.5 m/s
        im = Image.new('L', (WIDE, HIGH), 0); d = ImageDraw.Draw(im)
        for sx, sy, sl in self.streak_seed:
            for col in range(0, WIDE + 480, 480):               # the 480 px sheet, tiled across
                x = sx * 480 + col - 240; y = (sy * HIGH + tsec * 900) % (HIGH + 60) - 30; L = 26 + 22 * sl
                d.line((x, y, x + math.tan(lean) * L, y + L), fill=int(70 + 60 * sl), width=2)
        s = np.asarray(im, np.float32)[..., None] / 255.0 * 0.3 * wet
        return out * (1 - s) + np.array([0.80, 0.84, 0.90], np.float32) * s

    WHOLE = (('sky2_h_clear', 0.12), ('sky2_h_fair', 0.45), ('sky2_h_broken', 0.64), ('sky2_h_heavy', 0.82), ('sky2_h_grey', 1.0))

    def whole(self, low, sx_low):
        """Way B, for comparison: no layers. The ONE photograph of hers nearest this cover, whole, slid by the wind. 1 to 2 draws."""
        name = min(self.WHOLE, key=lambda k: abs(k[1] - low))[0]
        if name not in self.cache:
            self.cache[name] = grow(strip(name))
        gcol = np.array([0.055, 0.085, 0.15], np.float32)
        return window(self.cache[name], sx_low) * (1 - self.ground) + gcol * self.ground, name

    cache = {}

    def frame(self, wx, sec_of_data, low, high, rain, sx_low, sx_high, lines, tsec=0.0, whole=False):
        if whole:
            band, name = self.whole(low, sx_low); lines = lines[:-1] + [lines[-1] + ' · her photograph ' + name[5:]]
        else:
            band = self.sky(low, high, rain, sx_low, sx_high, (wx.c['wind_speed_10m'], wx.c['wind_direction_10m']), tsec)
        im = Image.new('RGB', (WIDE, HIGH + BAR), (10, 14, 26))
        im.paste(Image.fromarray((np.clip(band, 0, 1) * 255).astype(np.uint8)), (0, 0))
        d = ImageDraw.Draw(im)
        for i, s in enumerate(lines):
            d.text((28, HIGH + 12 + i * 38), s, font=self.f1 if i == 0 else self.f2, fill=(232, 236, 244) if i == 0 else (160, 170, 190))
        return im


def clock(sec):
    return time.strftime('%H:%M', time.gmtime(sec))


def main():
    os.makedirs(OUT, exist_ok=True)
    files = [a for a in sys.argv[1:] if not a.startswith('--')]
    if files:
        raw = json.load(open(files[0])); asked = raw.get('_asked', raw['current']['time'])
    else:
        raw = json.load(urllib.request.urlopen(URL, timeout=20)); asked = raw['_asked'] = int(time.time())
        json.dump(raw, open(os.path.join(OUT, 'bristol-%s.json' % time.strftime('%Y-%m-%d-%H%M', time.gmtime(asked))), 'w'))
    wx = Wx(raw, asked); c = wx.c; p = Painter(sim=True); pre = 'sim-'
    age = (asked - wx.at) // 60
    head = 'Bristol, rounded to 10 km · Open-Meteo · measured %s GMT, %d min old when asked · simulated cloud, her midday light, tonight\'s numbers' % (clock(wx.at), age)
    winds = 'wind at low-cloud height %d km/h from %s (at the ground %d from %s) · high up %d from %s' % (
        round(c['wind_speed_850hPa']), compass(c['wind_direction_850hPa']), round(c['wind_speed_10m']), compass(c['wind_direction_10m']),
        round(c['wind_speed_300hPa']), compass(c['wind_direction_300hPa']))
    print(head); print(winds)
    print('low layer %.2f px/s, high layer %.2f px/s (minus is leftward)' % (wx.v_low, wx.v_high))

    def film(name, speed, secs=10, fps=30, whole=False):
        nonlocal p, pre
        ff = subprocess.Popen(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', '%dx%d' % (WIDE, HIGH + BAR), '-r', str(fps),
                               '-i', '-', '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-crf', '24', os.path.join(OUT, pre + name)], stdin=subprocess.PIPE)
        for n in range(secs * fps):
            real = n / fps * speed                              # seconds of real weather gone by
            low, high, rain = wx.at_time(wx.at + real)
            tag = 'film clock %s · %s · low cloud %d%%, high %d%%, rain %.1f mm/h · low layer %.1f px/s real' % (
                clock(wx.at + real), 'real speed' if speed == 1 else 'x%d: one second is %s' % (speed, 'one minute' if speed == 60 else '%d s' % speed),
                round(low * 100), round(high * 100), rain, abs(wx.v_low))
            ff.stdin.write(p.frame(wx, real, low, high, rain, -wx.v_low * real, -wx.v_high * real, [head, winds, tag], n / fps, whole).tobytes())
        ff.stdin.close(); ff.wait(); print('wrote', name)

    film('cloud-x60.mp4', 60)
    if '--photos' in sys.argv:                                  # the first night's two photograph ways, kept for comparison
        pre = ''; p = Painter(); film('cloud-x60.mp4', 60); film('cloud-real-speed.mp4', 1); film('whole-photo-x60.mp4', 60, whole=True)
        pre = 'sim-'; p = Painter(sim=True)

    # Stills through the hours the 15-minute forecast covers, each where the cloud would really have got to.
    for whole, out_name in ((False, pre + 'stills-through-the-night.jpg'),):
        rows = []
        for k in range(0, len(wx.t), 2):
            real = wx.t[k] - wx.at
            low, high, rain = wx.at_time(wx.t[k])
            tag = '%s GMT · forecast · low cloud %d%%, high %d%%, rain %.1f mm/h' % (clock(wx.t[k]), round(low * 100), round(high * 100), rain)
            rows.append(p.frame(wx, real, low, high, rain, -wx.v_low * real, -wx.v_high * real, [tag], 0, whole).crop((0, 0, WIDE, HIGH + 52)))
        sheet = Image.new('RGB', (WIDE, sum(r.height for r in rows)))
        y = 0
        for r in rows:
            sheet.paste(r, (0, y)); y += r.height
        sheet.save(os.path.join(OUT, out_name), quality=86); print('wrote', out_name)
    low, high, rain = wx.at_time(wx.at)
    p.frame(wx, 0, low, high, rain, 0, 0, [head, winds, 'now · low cloud %d%%, high %d%%, rain %.1f mm/h' % (round(low * 100), round(high * 100), rain)]).save(
        os.path.join(OUT, pre + 'now.jpg'), quality=90)

    # Made-up pictures, so the looks tonight's weather does not hold can still be judged. Labelled as made up, never as weather.
    fake = 'MADE UP, not tonight\'s weather: '
    p.frame(wx, 0, 0.95, 0.3, 2.0, 400, 0, [fake + 'what rain would look like', 'low cloud 95%, rain 2 mm/h, the real wind · three soft veils and one sheet of streaks'], 0.3).save(
        os.path.join(OUT, pre + 'made-up-rain.jpg'), quality=90)
    p.frame(wx, 0, 0.45, 0.6, 0.0, 900, 300, [fake + 'broken low cloud under thin high cloud', 'low cloud 45%, high 60%, no rain · two layers that move at different speeds'], 0).save(
        os.path.join(OUT, pre + 'made-up-two-layers.jpg'), quality=90)
    print('wrote made-up pictures')


if __name__ == '__main__':
    main()
