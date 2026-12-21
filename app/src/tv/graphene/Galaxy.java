package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;

/**
 * The Milky Way, where it really is (Laurie, 17 Dec 2026: "GO MILKY WAY"; then, of a small stretched picture of it: "low res image where it could be
 * vector"). No picture file: it is worked out from the real place of the galaxy's disc on the sky, once, to one side, at the screen's own size, so every
 * grain of it is one screen point: a soft band, brighter toward Sagittarius, dust lanes of its own, and some twenty thousand faint stars, thicker where the
 * band is. Andromeda and the Pleiades are in it, in their places. The graphics chip turns it about the Pole Star. How much is light is one thing (pic);
 * what colour it is, and where the ground hides it, is another, very small (tint), made again when the sky has turned one degree.
 */
final class Galaxy {
    private static final float REACH = 130f;          // degrees from the Pole that the picture holds
    private static final int P = 1820, C = 455, L = 64;      // seven points a degree, as the star wheel has; the glow is worked out at a quarter of that
    private static volatile Bitmap pic;
    private static boolean asked;
    // No dither: on the stick it cost 6 ms a frame over the whole sky (the Earth's arrival 45 to 60 a second), and side by side at four times
    // the contrast the glow showed no banding without it (measured 19 Dec 2026, note 7).
    private static final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final float[] shown = new float[L * L];
    private static final int[] ink = new int[L * L];
    private static Bitmap tint;
    private static BitmapShader sh;
    private static float turned = 1e9f;
    private static final Matrix put = new Matrix();

    private static float rnd(int x, int y) { int h = x * 374761393 + y * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFF) / 65535f; }
    private static float noise(float x, float y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y); float fx = x - ix, fy = y - iy; fx = fx * fx * (3f - 2f * fx); fy = fy * fy * (3f - 2f * fy);
        float a = rnd(ix, iy), b = rnd(ix + 1, iy), c = rnd(ix, iy + 1), d = rnd(ix + 1, iy + 1);
        return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
    }
    private static float cloud(float x, float y) { return 0.46f * noise(x, y) + 0.27f * noise(x * 2.1f + 9f, y * 2.1f) + 0.17f * noise(x * 4.3f, y * 4.3f + 5f) + 0.10f * noise(x * 8.9f + 3f, y * 8.9f); }
    private static float unit(float v) { return v < 0f ? 0f : v > 1f ? 1f : v; }

    private static void dot(byte[] a, float x, float y, float r, float light) {
        int x0 = Math.max(0, (int) (x - r - 1)), x1 = Math.min(P - 1, (int) (x + r + 1)), y0 = Math.max(0, (int) (y - r - 1)), y1 = Math.min(P - 1, (int) (y + r + 1));
        for (int j = y0; j <= y1; j++) for (int i = x0; i <= x1; i++) {
            float k = unit(r + 0.5f - (float) Math.hypot(i + 0.5f - x, j + 0.5f - y)) * light;
            int at = j * P + i, was = a[at] & 255;
            if (k > 0f) a[at] = (byte) (was + (int) ((255 - was) * k));
        }
    }
    /** Where a place on the sky lies in the picture: hours round, degrees up. */
    private static float pu(float ra, float dec) { return P / 2f - (90f - dec) * 7f * (float) Math.sin(Math.toRadians(ra * 15f)); }
    private static float pv(float ra, float dec) { return P / 2f + (90f - dec) * 7f * (float) Math.cos(Math.toRadians(ra * 15f)); }

    private static Bitmap make() {
        float[] glow = new float[C * C];
        double gd = Math.toRadians(27.128), ga = Math.toRadians(192.859), l0 = Math.toRadians(122.932);      // the galaxy's own north pole on our sky
        for (int y = 0; y < C; y++) for (int x = 0; x < C; x++) {
            double u = ((x + 0.5) / C * 2 - 1) * REACH, v = ((y + 0.5) / C * 2 - 1) * REACH, far = Math.hypot(u, v);
            if (far > REACH) continue;
            double dec = Math.toRadians(90 - far), ra = -Math.atan2(u, v);       // the wheel at midnight of the stars: right ascension runs backwards
            float b = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, Math.sin(dec) * Math.sin(gd) + Math.cos(dec) * Math.cos(gd) * Math.cos(ra - ga)))));
            if (Math.abs(b) > 44f) continue;
            double l = l0 - Math.atan2(Math.cos(dec) * Math.sin(ra - ga), Math.sin(dec) * Math.cos(gd) - Math.cos(dec) * Math.sin(gd) * Math.cos(ra - ga));
            float ld = (float) Math.toDegrees(Math.atan2(Math.sin(l), Math.cos(l)));                          // 0 toward the middle of the galaxy
            float core = (float) Math.exp(-ld * ld / 3200f), cyg = (float) Math.exp(-(ld - 78) * (ld - 78) / 420f), p = (float) u, q = (float) v;
            float wa = noise(p * 0.07f + 20f, q * 0.07f) - 0.5f, wb = noise(p * 0.07f, q * 0.07f + 60f) - 0.5f;      // the noise itself is pushed about, so it curls like smoke
            float n = cloud((p + 14f * wa) * 0.12f + 40f, (q + 14f * wb) * 0.12f + 40f), n2 = cloud((p + 9f * wb) * 0.3f + 90f, (q + 9f * wa) * 0.3f);
            float wide = 7.5f + 8f * core + 2.5f * cyg, off = b + (n - 0.5f) * 8f;
            float a = (float) Math.exp(-off * off / (wide * wide)) * (0.36f + 0.64f * core + 0.4f * cyg) * (0.3f + 1.4f * n);
            float lane = 1f - Math.abs(2f * n2 - 1f) * 2.6f, rift = 1f - Math.abs(b - 1.2f + (n - 0.5f) * 11f) / (2.2f + 3.4f * core);
            lane = unit(lane) * (float) Math.exp(-b * b / 60f); rift = unit(rift) * unit((95f - Math.abs(ld - 35f)) / 45f);
            a *= (1f - 0.55f * lane * lane * (3f - 2f * lane)) * (1f - 0.78f * rift * rift * (3f - 2f * rift));
            glow[y * C + x] = (unit(a) * 0.9f + 0.09f * (float) Math.exp(-b * b / 700f)) * unit((float) (REACH - far) / 12f);
        }
        byte[] px = new byte[P * P];
        for (int y = 0; y < P; y++) {
            float fy = Math.max(0f, Math.min(C - 1.01f, (y + 0.5f) / 4f - 0.5f)); int iy = (int) fy; fy -= iy;
            for (int x = 0; x < P; x++) {
                float fx = Math.max(0f, Math.min(C - 1.01f, (x + 0.5f) / 4f - 0.5f)); int ix = (int) fx, k = iy * C + ix; fx -= ix;
                float a = (glow[k] * (1f - fx) + glow[k + 1] * fx) * (1f - fy) + (glow[k + C] * (1f - fx) + glow[k + C + 1] * fx) * fy;
                if (a > 0f) px[y * P + x] = (byte) (108f * a + rnd(x, y));       // the last bit is shaken, so no steps show
            }
        }
        java.util.Random any = new java.util.Random(2026);
        for (int i = 0; i < 150000; i++) {       // most of these land where there is little light, and are thrown away
            float x = any.nextFloat() * P, y = any.nextFloat() * P, keep = any.nextFloat(), b = any.nextFloat(), g = glow[(int) (y / 4f) * C + (int) (x / 4f)];
            if (g <= 0f && Math.hypot(x - P / 2f, y - P / 2f) > P / 2f - 2f || keep > 0.035f + 0.42f * g) continue;
            b = b * b * b;
            dot(px, x, y, 0.45f + 0.75f * b, (0.16f + 0.6f * b) * (0.55f + 0.45f * g));
        }
        float ax = pu(0.712f, 41.27f), ay = pv(0.712f, 41.27f);       // the Andromeda galaxy: the furthest thing an eye can see without help
        for (int j = -14; j <= 14; j++) for (int i = -14; i <= 14; i++) {
            float s = (i * 0.82f + j * 0.57f) / 11f, w = (i * -0.57f + j * 0.82f) / 3.6f, a = (float) Math.exp(-(s * s + w * w) * 1.4f) * 0.5f;
            int at = ((int) ay + j) * P + (int) ax + i, was = px[at] & 255; px[at] = (byte) (was + (int) ((255 - was) * a));
        }
        float[] seven = {0f, 0f, 2.6f, 1.2f, 5.6f, 0.4f, 3.4f, -3f, 7.6f, -1.6f, -2.2f, 2.4f, 5f, 3.6f};      // the Pleiades
        for (int i = 0; i < 7; i++) dot(px, pu(3.79f, 24.1f) + seven[i * 2], pv(3.79f, 24.1f) + seven[i * 2 + 1], 1f, 0.75f);
        Bitmap b = Bitmap.createBitmap(P, P, Bitmap.Config.ALPHA_8);
        b.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(px));
        double la = Math.toRadians(Sky.LAT);
        for (int y = 0; y < L; y++) for (int x = 0; x < L; x++) {       // the ground: it stands still while the stars turn; low down the air thickens and takes the light
            double u = ((x + 0.5) / L * 2 - 1) * REACH, v = ((y + 0.5) / L * 2 - 1) * REACH, dec = Math.toRadians(90 - Math.hypot(u, v)), hour = Math.atan2(u, v);
            float k = unit(((float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, Math.sin(dec) * Math.sin(la) + Math.cos(dec) * Math.cos(la) * Math.cos(hour))))) + 1f) / 24f);
            shown[y * L + x] = k * k * (3f - 2f * k);
        }
        return b;
    }
    static void draw(Canvas g, float cx, float cy, float perDegree, float turn, float much, final android.view.View v) {
        Bitmap b = pic;
        if (b == null) {
            if (!asked) { asked = true; Thread t = new Thread("galaxy") { @Override public void run() { pic = make(); v.postInvalidate(); } }; t.setPriority(Thread.MIN_PRIORITY); t.start(); }
            return;
        }
        if (much <= 0.004f) return;
        float r = REACH * perDegree;
        if (Math.abs(turn - turned) > 1f) {
            turned = turn;
            double back = Math.toRadians(turn); float c = (float) Math.cos(back), s = (float) Math.sin(back), ku = (pu(17.76f, -29f) / P * 2f - 1f) * REACH, kv = (pv(17.76f, -29f) / P * 2f - 1f) * REACH;
            for (int y = 0; y < L; y++) for (int x = 0; x < L; x++) {
                float u = ((x + 0.5f) / L * 2f - 1f) * REACH, w = ((y + 0.5f) / L * 2f - 1f) * REACH, pu = u * c - w * s, pw = u * s + w * c;       // this place on the turned picture
                float warm = unit(1.15f - (float) Math.hypot(pu - ku, pw - kv) / 62f), a = shown[y * L + x];
                ink[y * L + x] = Math.round(255f * a) << 24 | Math.round(196 + 59 * warm) << 16 | Math.round(212 + 14 * warm) << 8 | Math.round(255 - 58 * warm);
            }
            if (tint == null) tint = Bitmap.createBitmap(L, L, Bitmap.Config.ARGB_8888);
            tint.setPixels(ink, 0, L, 0, 0, L, L);
            sh = new BitmapShader(tint, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
        put.setScale(2f * r / L, 2f * r / L); put.postTranslate(cx - r, cy - r); put.postRotate(turn, cx, cy);      // it stays where the ground is while the canvas turns
        sh.setLocalMatrix(put);
        paint.setShader(null); paint.setShader(sh); paint.setAlpha(Math.round(255f * unit(much)));
        g.save(); g.rotate(-turn, cx, cy);
        g.drawBitmap(b, cx - P / 2f, cy - P / 2f, paint);
        g.restore();
    }
}
