package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * The moment before an app opens (Laurie, 17 Dec 2026, spoken: "a tiny sprinkle of magic before the app opens ... sunrise colour
 * drifting into the beautiful stars ... the light passes around them and the dust motes swirl ... 95, 95 in out easing. We cut on
 * the exact middle of it, so that there's a sort of dynamic match cut"). The chosen tile stays; the room round it becomes a sunrise and then
 * the night. This draws the sky, the light and the dust; GridView draws the tile and moves the camera.
 * All pictures and colours are made once; a drawing only moves them.
 */
final class Magic {
    static final boolean ON = true;
    /** The long way in (spec 054, the bonk): false brings back the sunrise and the match cut. */
    static final boolean BONK = true;
    /** The camera's move begins, lasts, and so is cut at its middle: 300 + 1000 / 2 = 800 ms after the press. */
    static final float FROM = 300f, LASTS = 1000f, CUT = FROM + LASTS / 2f, NEAR = 5.2f;
    private static final int N = 84, STARS = 110;
    private final float[] a0 = new float[N], far = new float[N], size = new float[N], fast = new float[N], sx = new float[STARS], sy = new float[STARS], sz = new float[STARS];
    private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG), dot = new Paint(Paint.FILTER_BITMAP_FLAG);
    // Sunrise, night and the glow behind the tile are all soft, so they are mixed into one small picture and the chip stretches it over the screen once.
    // (Measured on the stick, 17 Dec 2026: as two gradients and a glow, each painting the whole screen, a picture took the chip 37 to 59 ms.)
    private static final int W = 128, H = 72;
    private static final int[] DAWN = {0xFF18203C, 0xFF4B3B62, 0xFFC56F68, 0xFFF3B774}, NIGHT = {0xFF040814, 0xFF0A1230, 0xFF1B1C42, 0xFF46304F};
    private static final float[] DAWN_AT = {0f, 0.4f, 0.78f, 1f}, NIGHT_AT = {0f, 0.45f, 0.8f, 1f}, GLOW_AT = {0f, 0.28f, 0.5f, 0.76f, 1f}, GLOW_A = {0.94f, 0.6f, 0.31f, 0.09f, 0f};
    private final Bitmap small = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
    private final int[] px = new int[W * H];
    private final float[] row = new float[3], glowA = new float[257], glowR = new float[257], glowG = new float[257], glowB = new float[257], grain = new float[251];
    private final RectF all = new RectF(0f, 0f, 1920f, 1080f);
    private final Bitmap round = Bitmap.createBitmap(32, 32, Bitmap.Config.ALPHA_8);
    private final RectF at = new RectF();
    private int glowHue = 1;

    Magic() {
        java.util.Random any = new java.util.Random(95);
        for (int i = 0; i < N; i++) { a0[i] = any.nextFloat() * 6.283f; far[i] = 0.75f + 1.5f * any.nextFloat() * any.nextFloat(); size[i] = 2.2f + 5f * any.nextFloat() * any.nextFloat(); fast[i] = 0.6f + 0.8f * any.nextFloat(); }
        for (int i = 0; i < STARS; i++) { sx[i] = any.nextFloat() * 1920f - 960f; sy[i] = any.nextFloat() * 1000f - 540f; sz[i] = 1.4f + 2.6f * (float) Math.pow(any.nextFloat(), 4); }
        for (int i = 0; i < 251; i++) grain[i] = any.nextFloat();      // a grain, so that the stretched colours do not show as bands
        byte[] b = new byte[1024];
        for (int k = 0; k < 1024; k++) b[k] = (byte) Math.round(255f * soft(1f - (float) Math.hypot(k % 32 - 15.5, k / 32 - 15.5) / 15f));
        round.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(b));
    }
    static float soft(float u) { u = u < 0f ? 0f : u > 1f ? 1f : u; return u * u * (3f - 2f * u); }
    /** After Effects' 95 % in, 95 % out: still, then all at once, then still. Half way through it is exactly half way there, and at its fastest. */
    static float ease95(float x) {
        if (x <= 0f) return 0f;
        if (x >= 1f) return 1f;
        float lo = 0f, hi = 1f, s = 0.5f;
        for (int i = 0; i < 18; i++) {
            s = (lo + hi) / 2f;
            float q = 1f - s;
            if (3f * q * q * s * 0.95f + 3f * q * s * s * 0.05f + s * s * s < x) lo = s; else hi = s;
        }
        return s * s * (3f - 2f * s);
    }
    static float move(float ms) { return ease95((ms - FROM) / LASTS); }
    static float covered(float ms) { return soft(ms / 360f); }

    private static float mix(int[] c, float[] at, float v, int shift) {
        int i = 0;
        while (i < at.length - 2 && v > at[i + 1]) i++;
        float u = (v - at[i]) / (at[i + 1] - at[i]), a = c[i] >> shift & 255, b = c[i + 1] >> shift & 255;
        return a + (b - a) * u;
    }
    /** The glow's colour and strength from its middle (0) to its edge (256), by the square of the distance: no square roots for each dot. */
    private void glow(int hue) {
        glowHue = hue;
        int warm = 0xFFD9A0, half = (hue & 0xFEFEFE) / 2 + (warm & 0xFEFEFE) / 2;
        int[] c = {0xFFF1D2, warm, half, half, half};
        for (int i = 0; i <= 256; i++) {
            float d = (float) Math.sqrt(i / 256f);
            int k = 0;
            while (k < 3 && d > GLOW_AT[k + 1]) k++;
            float u = (d - GLOW_AT[k]) / (GLOW_AT[k + 1] - GLOW_AT[k]);
            glowA[i] = GLOW_A[k] + (GLOW_A[k + 1] - GLOW_A[k]) * u;
            glowR[i] = mix(c, GLOW_AT, d, 16); glowG[i] = mix(c, GLOW_AT, d, 8); glowB[i] = mix(c, GLOW_AT, d, 0);
        }
    }
    /** The sky from sunrise to night, with the sun behind the tile (its middle at cx, cy): its light spills past every edge. */
    void sky(Canvas g, int hue, float cx, float cy, float ms, float zoom) {
        if (glowHue != hue) glow(hue);
        float in = covered(ms), dark = soft((ms - 300f) / 480f);
        float r = (330f + 130f * soft(ms / 700f)) * (float) Math.pow(zoom, 0.85), rx = 1920f / W / (r * 1.25f), ry = 1080f / H / r;
        float ox = cx * W / 1920f - 0.5f, oy = (cy + 26f) * H / 1080f - 0.5f, lit = soft((ms - 40f) / 360f) * (1f - 0.35f * soft((ms - 420f) / 400f));
        for (int y = 0, k = 0; y < H; y++) {
            float v = (y + 0.5f) / H, dy = (y - oy) * ry;
            for (int i = 0; i < 3; i++) { float a = mix(DAWN, DAWN_AT, v, 16 - 8 * i); row[i] = a + (mix(NIGHT, NIGHT_AT, v, 16 - 8 * i) - a) * dark; }
            float r0 = row[0], g0 = row[1], b0 = row[2];
            dy *= dy;
            for (int x = 0; x < W; x++, k++) {
                float dx = (x - ox) * rx, d = (dx * dx + dy) * 256f, n = grain[k % 251];
                if (d < 256f) {
                    int i = (int) d;
                    float a = glowA[i] * lit;
                    px[k] = 0xFF000000 | (int) (r0 + (glowR[i] - r0) * a + n) << 16 | (int) (g0 + (glowG[i] - g0) * a + n) << 8 | (int) (b0 + (glowB[i] - b0) * a + n);
                } else px[k] = 0xFF000000 | (int) (r0 + n) << 16 | (int) (g0 + n) << 8 | (int) (b0 + n);
            }
        }
        small.setPixels(px, 0, W, 0, 0, W, H);
        p.setAlpha(Math.round(255f * in));
        g.drawBitmap(small, null, all, p);
        if (dark <= 0f) return;
        dot.setColor(0xFFF2F0FF);
        float out = 1f + 0.16f * (zoom - 1f);          // far away: they open out more slowly than the tile comes near
        for (int i = 0; i < STARS; i++) {
            float x = 960f + sx[i] * out, y = 540f + sy[i] * out, s = sz[i] * 1.6f;
            float on = soft((ms - 340f - (i * 37 % 260)) / 180f) * (0.72f + 0.28f * (float) Math.sin(ms * 0.011f + i * 2.4f));      // they come out one after another
            if (on <= 0f) continue;
            dot.setAlpha(Math.round(235f * on));
            at.set(x - s, y - s, x + s, y + s); g.drawBitmap(round, null, at, dot);
        }
    }
    void beams(Canvas g, float cx, float cy, float ms, float zoom) {
        // Beams: the light passing round the tile. Each is the one soft dot, drawn out long and turned; they swing slowly, the way the dust goes.
        float in = soft((ms - 60f) / 380f), big = (float) Math.pow(zoom, 0.9);
        dot.setColor(0xFFFFE3B0);
        for (int i = 0; i < 11; i++) {
            float turn = i * 32.7f + 9f * (float) Math.sin(i * 2.3f) + ms * 0.016f, reach = (430f + 190f * (float) Math.sin(i * 1.9f + 1f)) * big * (0.7f + 0.3f * in), wide = (15f + 13f * (float) Math.sin(i * 3.1f)) * big + 8f;
            dot.setAlpha(Math.round((36f + 18f * (float) Math.sin(i * 1.3f + ms * 0.004f)) * in));
            g.save(); g.translate(cx, cy); g.rotate(turn);
            at.set(-reach * 0.35f, -wide, reach, wide); g.drawBitmap(round, null, at, dot);
            g.restore();
        }
    }
    /** Dust caught in the turning air. front: the quarter of it that is nearer than the tile. */
    void dust(Canvas g, boolean front, float cx, float cy, float ms, float zoom) {
        float in = soft((ms - 30f) / 300f), t = ms / 1000f, stir = 1.1f * t + 2.2f * t * t;      // it quickens
        dot.setColor(0xFFFFE9C4);
        for (int i = 0; i < N; i++) {
            if ((i % 4 == 0) != front) continue;
            float a = a0[i] + stir * fast[i], reach = far[i] * (1.12f - 0.2f * soft(t / 0.8f)) * (float) Math.pow(zoom, 1.1);
            float x = cx + (float) Math.cos(a) * 235f * reach, y = cy + (float) Math.sin(a) * 150f * reach + 8f * (float) Math.sin(t * 5f + i);
            float r = size[i] * (front ? 1.7f : 1f) * (float) Math.sqrt(zoom);
            dot.setAlpha(Math.round((front ? 130f : 225f) * in * (0.55f + 0.45f * (float) Math.sin(t * 7f * fast[i] + i * 1.9f))));
            at.set(x - r, y - r, x + r, y + r); g.drawBitmap(round, null, at, dot);
        }
    }
}
