package tv.graphene;

import android.graphics.Bitmap;

/**
 * The moon, lit like the real one (Laurie, 16 Dec 2026: "I want it to be realistic like the sun is"). Worked out point by point,
 * no picture file: the dark seas with ragged shores, rough bright uplands, craters, the rays of the three young ones. Sunlight falls on
 * that ground as it does up there: nearly even right across a full moon, and broken up by the ground along the line between day and
 * night. The night side is not drawn as a dark disc; it is all but see-through, with a breath of earthlight, as the eye sees it.
 * Made once for each size and phase, then it is one small picture.
 */
final class Moon {
    // The seas as seen from here with north up: across, down (both -1 to 1), half width, half height, how dark.
    private static final float[] SEA = {
        -0.28f, -0.46f, 0.31f, 0.27f, 0.40f,    // Rains
         0.22f, -0.42f, 0.19f, 0.18f, 0.40f,    // Serenity
         0.42f, -0.14f, 0.25f, 0.20f, 0.44f,    // Tranquility
         0.76f, -0.28f, 0.09f, 0.13f, 0.46f,    // Crises
         0.72f,  0.08f, 0.13f, 0.20f, 0.34f,    // Fertility
         0.52f,  0.24f, 0.10f, 0.11f, 0.34f,    // Nectar
        -0.60f, -0.10f, 0.28f, 0.46f, 0.34f,    // the Ocean of Storms
        -0.58f,  0.40f, 0.12f, 0.12f, 0.38f,    // Moisture
        -0.22f,  0.34f, 0.25f, 0.18f, 0.32f,    // Clouds
        -0.10f, -0.02f, 0.16f, 0.10f, 0.22f,    // the Bay in the middle
         0.02f, -0.80f, 0.50f, 0.05f, 0.22f};   // Cold
    // Young craters with rays: across, down, size of the spot, reach of the rays.
    private static final float[] RAY = {-0.13f, 0.68f, 0.045f, 0.75f, -0.34f, -0.16f, 0.04f, 0.26f, -0.61f, -0.14f, 0.03f, 0.18f};
    private static final Bitmap[] PIC = new Bitmap[96];      // 64 for Life and the small signs (the ring in Life has thirty of its own), the last 32 for the sky's moon, so a flight through the days never pushes Life's out
    private static final int[] KEY = new int[96];
    private static int next, nextSky = 64;

    private static float rnd(int x, int y) { int h = x * 374761393 + y * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFF) / 65535f; }
    private static float noise(float x, float y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = x - ix, fy = y - iy; fx = fx * fx * (3f - 2f * fx); fy = fy * fy * (3f - 2f * fy);
        float a = rnd(ix, iy), b = rnd(ix + 1, iy), c = rnd(ix, iy + 1), d = rnd(ix + 1, iy + 1);
        return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
    }
    private static float rough(float x, float y) { return 0.5f * noise(x, y) + 0.27f * noise(x * 2.1f + 7f, y * 2.1f) + 0.15f * noise(x * 4.3f, y * 4.3f + 3f) + 0.08f * noise(x * 8.7f, y * 8.7f); }
    private static float unit(float v) { return v < 0f ? 0f : v > 1f ? 1f : v; }

    // The ground itself, worked out once at 256 across: how bright, and how high.
    private static final int G = 256;
    private static float[] bright, high;
    private static void ground() {
        bright = new float[G * G]; high = new float[G * G];
        for (int y = 0; y < G; y++) for (int x = 0; x < G; x++) {
            float u = (x + 0.5f) / G * 2f - 1f, v = (y + 0.5f) / G * 2f - 1f;
            if (u * u + v * v > 1.05f) continue;
            float wu = u + 0.34f * (rough(u * 4f + 20f, v * 4f) - 0.5f) + 0.09f * (rough(u * 13f, v * 13f) - 0.5f), wv = v + 0.34f * (rough(u * 4f, v * 4f + 40f) - 0.5f) + 0.09f * (rough(u * 13f + 9f, v * 13f) - 0.5f), keep = 1f;
            for (int k = 0; k < SEA.length; k += 5) {
                float a = (wu - SEA[k]) / SEA[k + 2], b = (wv - SEA[k + 1]) / SEA[k + 3], q = unit((1.75f - a * a - b * b) / 1.25f);
                keep *= 1f - SEA[k + 4] * q * q * (3f - 2f * q);       // the seas run into one another
            }
            float sea = Math.min(0.5f, 1f - keep) * (0.8f + 0.4f * rough(u * 3f + 60f, v * 3f));
            float tex = rough(u * 11f + 3f, v * 11f + 9f) - 0.5f, b = 0.9f + 0.5f * tex - sea * (1.05f + 0.6f * tex), h = (sea > 0.1f ? 0.25f : 1f) * tex;
            for (int k = 0; k < RAY.length; k += 4) {
                float dx = u - RAY[k], dy = v - RAY[k + 1], d = (float) Math.sqrt(dx * dx + dy * dy);
                b += 0.20f * unit(1.6f - d / RAY[k + 2]);
                if (d < RAY[k + 3]) {
                    float a = (float) Math.atan2(dy, dx), beam = noise(a * 3.2f + k * 9f + 30f, d * 2f);
                    b += 0.16f * unit((beam - 0.52f) * 4f) * (1f - d / RAY[k + 3]);
                }
            }
            bright[y * G + x] = b; high[y * G + x] = h;
        }
        for (int i = 0; i < 260; i++) {       // craters: a raised lip, a floor, more of them in the south
            float cu = rnd(i, 1) * 2f - 1f, cv = (float) Math.pow(rnd(i, 2), 0.75) * 2f - 1f, r = 0.012f + 0.055f * (float) Math.pow(rnd(i, 3), 4);
            if (cu * cu + cv * cv > 0.94f) continue;
            float sq = (float) Math.sqrt(1f - cu * cu - cv * cv);
            int x0 = (int) ((cu - 2f * r + 1f) * G / 2f), x1 = (int) ((cu + 2f * r + 1f) * G / 2f), y0 = (int) ((cv - 2f * r + 1f) * G / 2f), y1 = (int) ((cv + 2f * r + 1f) * G / 2f);
            for (int y = Math.max(0, y0); y <= Math.min(G - 1, y1); y++) for (int x = Math.max(0, x0); x <= Math.min(G - 1, x1); x++) {
                float du = (x + 0.5f) / G * 2f - 1f - cu, dv = (y + 0.5f) / G * 2f - 1f - cv, rr = cu * cu + cv * cv;
                float along = rr > 0.0001f ? (du * cu + dv * cv) / (float) Math.sqrt(rr) : 0f;      // foreshortened toward the edge
                float d = (float) Math.sqrt(Math.max(0f, du * du + dv * dv + along * along * (1f / (sq * sq + 0.08f) - 1f))) / r;
                if (d < 1.7f) { high[y * G + x] += r * 14f * (d < 1f ? d * d * 1.6f - 0.8f : 0.8f * (1.7f - d) / 0.7f); if (d < 0.85f) bright[y * G + x] -= 0.035f; }
            }
        }
    }
    private static float at(float[] m, float u, float v) {
        float x = (u + 1f) * G / 2f - 0.5f, y = (v + 1f) * G / 2f - 0.5f;
        int ix = Math.max(0, Math.min(G - 2, (int) x)), iy = Math.max(0, Math.min(G - 2, (int) y));
        float fx = unit(x - ix), fy = unit(y - iy); int i = iy * G + ix;
        return (m[i] * (1f - fx) + m[i + 1] * fx) * (1f - fy) + (m[i + G] * (1f - fx) + m[i + G + 1] * fx) * fy;
    }

    /*
     * Never worked out while drawing: that held each key in Life up by a quarter of a second on the stick (measured 16 Dec 2026). A moon not made yet is
     * asked for and made to one side; meanwhile the last one of its size stands in, or nothing. Then the screen is drawn again.
     */
    private static android.os.Handler off;
    private static final java.util.HashSet<Integer> ASKED = new java.util.HashSet<>();
    static synchronized Bitmap pic(final float r, final float lit, final boolean wax, final android.view.View v) {
        final int key = (Math.round(r * 2f) << 8 | Math.round(lit * 60f) << 1 | (wax ? 1 : 0)) + 1;
        Bitmap near = null; int best = 999;
        for (int i = 0; i < PIC.length; i++) {
            if (KEY[i] == key) return PIC[i];
            if (PIC[i] != null && KEY[i] - 1 >> 8 == key - 1 >> 8 && ((KEY[i] ^ key) & 1) == 0) { int far = Math.abs(KEY[i] - key); if (far < best) { best = far; near = PIC[i]; } }
        }
        if (near == null && r == GridView.MOON_SKY) for (int i = 0; i < PIC.length; i++) if (PIC[i] != null && KEY[i] - 1 >> 8 == key - 1 >> 8) { int far = Math.abs(KEY[i] - key); if (far < best) { best = far; near = PIC[i]; } }
        if (ASKED.add(key)) {
            if (off == null) { android.os.HandlerThread t = new android.os.HandlerThread("moon", android.os.Process.THREAD_PRIORITY_BACKGROUND); t.start(); off = new android.os.Handler(t.getLooper()); }
            off.post(new Runnable() { @Override public void run() {
                if (r == GridView.MOON_SKY && photo == null) photo(v.getContext());
                Bitmap b = make(r, lit, wax);
                synchronized (Moon.class) { int at = r == GridView.MOON_SKY ? nextSky : next; PIC[at] = b; KEY[at] = key; if (at >= 64) nextSky = at == 95 ? 64 : at + 1; else next = (at + 1) % 64; ASKED.remove(key); }
                v.postInvalidate();
            } });
        }
        return near;
    }

    /**
     * The moon in the sky, as it looks from a field (Laurie, 17 Dec 2026: "a slither of white with the rest just sort of blending into the sky. But if you
     * look really closely, it's a slightly darker colour than the sky"). No craters at this size. White, a touch softer toward the shadow line; the
     * rest a breath of navy, so it is only just darker than whatever is behind it.
     */
    private static Bitmap plain(float r, float lit, boolean wax) {
        int n = (int) Math.ceil(r) * 2 + 4, ss = 5;
        int[] px = new int[n * n];
        double ph = Math.acos(Math.max(-1.0, Math.min(1.0, 2.0 * lit - 1.0)));
        float sx = (float) Math.sin(ph) * (wax ? 1f : -1f), sz = (float) Math.cos(ph);
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float l = 0f, cover = 0f;
            for (int k = 0; k < ss * ss; k++) {
                float u = (x + (k % ss + 0.5f) / ss - n / 2f) / r, v = (y + (k / ss + 0.5f) / ss - n / 2f) / r, d2 = u * u + v * v;
                if (d2 >= 1f) continue;
                float q = unit((u * sx + (float) Math.sqrt(1f - d2) * sz) / 0.22f);
                cover += 1f; l += q * (2f - q);
            }
            if (cover == 0f) continue;
            l /= cover; cover /= ss * ss;
            float dark = 0.13f * (1f - l), a = l + dark;      // white over navy, the navy nearly clear
            px[y * n + x] = Math.round(255f * a * cover) << 24 | Math.round((255f * l + 10f * dark) / a) << 16 | Math.round((253f * l + 16f * dark) / a) << 8 | Math.round((246f * l + 36f * dark) / a);
        }
        return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
    }
    /**
     * The one moon in the sky, as a long lens sees it, small (Laurie, 17 Dec 2026: "the moon still doesn't appear to be realistic enough").
     * Life's two moons are made elsewhere and are not touched. White-hot along the lit limb, the seas a faint grey in it, the shadow line
     * worn ragged by the ground and falling away softly; the night side is the sky's own colour, with a little earthlight in a thin crescent.
     */
    private static Bitmap real(float r, float lit, boolean wax) {
        if (bright == null) ground();
        int n = (int) Math.ceil(r) * 2 + 4, ss = 7;
        int[] px = new int[n * n];
        double ph = Math.acos(Math.max(-1.0, Math.min(1.0, 2.0 * lit - 1.0)));
        float sx = (float) Math.sin(ph) * (wax ? 1f : -1f), sz = (float) Math.cos(ph), earth = 0.10f * (1f - lit) * (1f - lit), e = 2.5f / G;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float light = 0f, day = 0f, cover = 0f;
            for (int k = 0; k < ss * ss; k++) {
                float u = (x + (k % ss + 0.5f) / ss - n / 2f) / r, v = (y + (k / ss + 0.5f) / ss - n / 2f) / r, d2 = u * u + v * v;
                if (d2 >= 1f) continue;
                float z = (float) Math.sqrt(1f - d2), sun = u * sx + z * sz - (at(high, u + e, v) - at(high, u - e, v)) * 0.5f * sx, mu = Math.max(0f, sun);
                float q = Math.min(1f, 1.75f * mu / (mu + 0.42f * z + 0.06f)) * unit(sun / 0.10f);
                cover += 1f; day += q; light += q * (photo != null ? unit(0.30f + 0.95f * mine(u, v)) : unit(0.40f + 0.66f * at(bright, u, v)));
            }
            if (cover == 0f) continue;
            float l = day > 0f ? light / day : 0f, d = day / cover; cover /= ss * ss;
            float dark = (0.03f + earth) * (1f - d), a = d + dark, er = 10f + 260f * earth;
            px[y * n + x] = Math.round(255f * a * cover) << 24 | Math.round(Math.min(255f, (262f * l * d + er * dark) / a)) << 16 | Math.round(Math.min(255f, (258f * l * d + (er + 8f) * dark) / a)) << 8 | Math.round(Math.min(255f, (247f * l * d + (er + 28f) * dark) / a));
        }
        return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
    }
    // Laurie's own moon (18 Dec 2026: "can my moon be the moon that you see in the live view, the moon that I uploaded?"): her photo, cut out of
    // its sky on the Mac (tools/bake_moon.py) with its light taken out, so only the ground is kept. Lit here by tonight's phase. The sky's moon only.
    private static float[] photo; private static final int PS = 128;
    private static void photo(android.content.Context c) {
        try {
            int id = c.getResources().getIdentifier("moon_photo", "raw", c.getPackageName()); if (id == 0) return;
            Bitmap b = android.graphics.BitmapFactory.decodeStream(c.getResources().openRawResource(id)); if (b == null) return;
            int[] px = new int[PS * PS]; Bitmap s = Bitmap.createScaledBitmap(b, PS, PS, true); s.getPixels(px, 0, PS, 0, 0, PS, PS);
            float[] f = new float[PS * PS]; for (int i = 0; i < f.length; i++) f[i] = (px[i] >> 8 & 255) / 255f;
            photo = f;
        } catch (Exception e) { /* the made moon stands in */ }
    }
    private static float mine(float u, float v) {      // her moon's ground at (u, v), -1..1, smoothly
        float x = (u + 1f) * 0.5f * PS - 0.5f, y = (v + 1f) * 0.5f * PS - 0.5f;
        int x0 = Math.max(0, Math.min(PS - 2, (int) x)), y0 = Math.max(0, Math.min(PS - 2, (int) y)); float fx = unit(x - x0), fy = unit(y - y0);
        float[] p = photo; int i = y0 * PS + x0;
        return (p[i] * (1 - fx) + p[i + 1] * fx) * (1 - fy) + (p[i + PS] * (1 - fx) + p[i + PS + 1] * fx) * fy;
    }
    private static Bitmap make(float r, float lit, boolean wax) {
        if (r == GridView.MOON_SKY) return real(r, lit, wax);
        if (r < 20f) return plain(r, lit, wax);
        if (bright == null) ground();
        int n = (int) Math.ceil(r) * 2 + 4, ss = r < 60f ? 3 : 2;      // small ones are worked out finer and averaged, so they stay smooth
        int[] px = new int[n * n];
        double ph = Math.acos(Math.max(-1.0, Math.min(1.0, 2.0 * lit - 1.0)));      // 0 full, half a turn new
        float sx = (float) Math.sin(ph) * (wax ? 1f : -1f), sz = (float) Math.cos(ph), e = 1.2f / G;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float light = 0f, cover = 0f;
            for (int k = 0; k < ss * ss; k++) {
                float u = (x + (k % ss + 0.5f) / ss - n / 2f) / r, v = (y + (k / ss + 0.5f) / ss - n / 2f) / r, d2 = u * u + v * v;
                if (d2 >= 1f) continue;
                float z = (float) Math.sqrt(1f - d2), hx = at(high, u + e, v) - at(high, u - e, v), sun = u * sx + z * sz - hx * 0.42f * sx;
                float mu = Math.max(0f, sun), l = 1.9f * mu / (mu + 0.55f * z + 0.12f) * unit(sun / 0.06f + 0.2f);
                light += Math.min(1f, l) * (0.5f * at(bright, u, v) + 0.44f); cover += 1f;
            }
            if (cover == 0f) continue;
            float l = light / cover; cover /= ss * ss;
            float seen = Math.min(1f, 0.05f + l * 2.6f) * cover;        // the night side lets the sky through
            l = Math.min(1f, l * 1.22f + 0.03f);
            px[y * n + x] = Math.round(255f * seen) << 24 | Math.round(255f * l + 44f * (1f - l)) << 16 | Math.round(251f * l + 50f * (1f - l)) << 8 | Math.round(236f * l + 66f * (1f - l));
        }
        Bitmap b = Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
        return b;
    }
}
