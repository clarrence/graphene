package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;

/**
 * Cloud on the home screen's sky as a weather map shows it, seen from below (Laurie, 22 Dec 2026: "closer to the Met Office drifting
 * cloud sort of situation. It's a simulation"). Flat soft bands and patches; no marbling, no photograph. Up to three layers, chosen by
 * the real cover at low, middle and high levels: thin streaks high in the picture, patches in the middle, broad banks over the horizon.
 * Under NONE a layer is not drawn. Above SHEET the whole is one even sheet. Lit by the sky's own light: pale by day, warm by a low sun,
 * faint by moonlight, and not there at all on a moonless night.
 *
 * The work is done once. When the weather arrives, each layer is made into a small picture (480 x 101, one byte a dot) on the weather's
 * own thread. After that the layers only slide, by the wind where the clouds are (Weather.drift), and only inside a drawing that was
 * happening anyway: nothing here ever asks for a drawing, so at rest it costs none. The clock and date keep an oval clear of cloud.
 * The look was worked out in tools/cloud_layer_preview.py: the numbers there and here are the same.
 */
final class CloudLayer {
    /** On (Laurie, 22 Dec 2026, after the pictures in specs/qa-cloud-layer: "Switch it on"). false takes the whole layer out of the build. */
    static final boolean ON = true;

    static final int W = 480, H = 101, SCALE = 4;       // the screen shows the small picture four times the size, which is its softness
    static final float NONE = 0.12f, SHEET = 0.85f;
    static final int HIGH = 0, MID = 1, LOW = 2;
    // For each layer: middle row, spread of rows, a patch's half-width from and to, half-height from and to, strongest alpha, edge width,
    // shade by day (cloud bases are greyer the lower they are), and its height in km (300 hPa, about 700 hPa, 850 hPa).
    private static final float[][] L = {
            {15, 9, 40, 84, 3.6f, 6.0f, 0.24f, 0.9f, 1.00f, 9.0f},
            {47, 12, 22, 46, 6.0f, 10.5f, 0.30f, 1.0f, 0.92f, 4.0f},
            {78, 10, 28, 60, 8.0f, 14.0f, 0.38f, 1.1f, 0.82f, 1.5f}};
    private static final int[] SEED = {7, 38, 69};      // fixed: new weather moves the cut-off, never the shapes, so patches grow and shrink where they are
    // The clock and date stand in screen 745..1175 by 110..325. No cloud inside an oval round them (small dots: middle, half-width,
    // half-height); outside it the cloud comes in softly and is whole at 1.7 times the oval.
    private static final float OX = 240f, OY = 54f, OA = 85f, OB = 38f, OFULL = 1.7f;

    private static float soft(float x) { x = x < 0f ? 0f : x > 1f ? 1f : x; return x * x * (3f - 2f * x); }

    /** What to draw for this weather: 0 nothing, 8 the one sheet, else 1 for high + 2 for middle + 4 for low. */
    static int plan(float low, float mid, float high) {
        if (1f - (1f - low) * (1f - mid) * (1f - high) > SHEET) return 8;
        return (high >= NONE ? 1 : 0) | (mid >= NONE ? 2 : 0) | (low >= NONE ? 4 : 0);
    }

    /** One layer, W x H, a byte of alpha a dot. null under NONE. Plain sums of soft ovals in loose groups: bands and patches, one size, so nothing marbles. */
    static byte[] field(int layer, float cover) {
        if (cover < NONE) return null;
        float[] p = L[layer];
        float[] f = new float[W * H];
        int s = SEED[layer];
        float[] r = new float[8];
        for (int c = 0; c < 7; c++) {
            for (int i = 0; i < 3; i++) { s = (s * 1103515245 + 12345) & 0x7FFFFFFF; r[i] = s / 2147483648f; }
            float cx = r[0] * W, cy = p[0] + (r[1] + r[2] - 1f) * p[1];
            for (int b = 0; b < 5; b++) {
                for (int i = 0; i < 5; i++) { s = (s * 1103515245 + 12345) & 0x7FFFFFFF; r[i] = s / 2147483648f; }
                float rx = p[2] + (p[3] - p[2]) * r[0], ry = p[4] + (p[5] - p[4]) * r[1];
                float x = cx + (r[2] - 0.5f) * 2.2f * rx, y = cy + (r[3] - 0.5f) * 1.2f * ry, w = 0.6f + 0.4f * r[4];
                int y0 = Math.max(0, (int) Math.ceil(y - ry)), y1 = Math.min(H - 1, (int) (y + ry));
                int x0 = (int) Math.ceil(x - rx), x1 = (int) (x + rx);
                for (int yy = y0; yy <= y1; yy++) {
                    float dy = (yy - y) / ry, row = 1f - dy * dy;
                    for (int xx = x0; xx <= x1; xx++) {
                        float dx = (xx - x) / rx, q = row - dx * dx;
                        if (q > 0f) f[yy * W + Math.floorMod(xx, W)] += w * q * q;      // joins round the ring
                    }
                }
            }
        }
        // Above 40 % the gaps between the patches fill in: an even veil across the layer's own band, thicker with more cover, so a
        // layer at 80 % is a bank with lumps in it and not the same few patches as at 40 %.
        float veil = Math.max(0f, cover - 0.4f) * 2f;
        if (veil > 0f) for (int yy = 0; yy < H; yy++) {
            float v = veil * soft(1f - Math.abs(yy - p[0]) / (2.2f * p[1]));
            if (v > 0f) for (int xx = 0; xx < W; xx++) f[yy * W + xx] += v;
        }
        // The cut-off that leaves this share of the layer's own band as cloud, read from a count of the values (no sorting).
        int b0 = Math.max(0, (int) (p[0] - 2 * p[1])), b1 = Math.min(H, (int) (p[0] + 2 * p[1]) + 1);
        int[] count = new int[512];
        for (int i = b0 * W; i < b1 * W; i++) count[Math.min(511, (int) (f[i] * 100f))]++;
        int want = (int) (Math.min(cover * 1.3f, 0.95f) * (b1 - b0) * W), k = 511;
        for (int sum = 0; k > 0; k--) { sum += count[k]; if (sum >= want) break; }
        float t = Math.max(0.03f, k / 100f);
        for (int i = 0; i < f.length; i++) f[i] = soft((f[i] - t) / p[7]);       // from nothing at the rim, slowly up
        // Where patches lie on one another the sum climbs fast and the rim would be a cut-out: so the picture is smoothed twice over
        // its neighbours (one dot each way for the thin high streaks, two for the others). Done here, once; never while drawing.
        float[] g = new float[W * H];
        int n = layer == HIGH ? 1 : 2;
        for (int pass = 0; pass < 2; pass++) {
            for (int yy = 0; yy < H; yy++) for (int xx = 0; xx < W; xx++) {
                float sum = 0f;
                for (int d = -n; d <= n; d++) sum += f[yy * W + Math.floorMod(xx + d, W)];
                g[yy * W + xx] = sum / (2 * n + 1);
            }
            for (int yy = 0; yy < H; yy++) for (int xx = 0; xx < W; xx++) {
                float sum = 0f;
                for (int d = -n; d <= n; d++) if (yy + d >= 0 && yy + d < H) sum += g[(yy + d) * W + xx];
                f[yy * W + xx] = sum / (2 * n + 1);
            }
        }
        byte[] a = new byte[W * H];
        for (int yy = 0; yy < H; yy++) {
            float foot = soft((H - 1 - yy) / 6f) * p[6] * 255f;       // nothing on the horizon line itself
            for (int xx = 0; xx < W; xx++) a[yy * W + xx] = (byte) (foot * f[yy * W + xx] + 0.5f);
        }
        return a;
    }

    /**
     * The overcast sheet: even from side to side. A hole round the clock shows as an eye in an even sheet, so the clock's rows are left
     * clear the whole width: the sheet lies above the clock (down to row 26) and over the horizon (from row 82, under the date).
     */
    static byte[] sheet() {
        byte[] a = new byte[W * H];
        for (int yy = 0; yy < H; yy++) {
            byte v = (byte) (0.30f * 255f * Math.max(soft((26f - yy) / 26f), soft((yy - 82f) / 12f)) * soft((H - 1 - yy) / 6f) + 0.5f);
            java.util.Arrays.fill(a, yy * W, yy * W + W, v);
        }
        return a;
    }

    /** How much cloud the oval round the clock takes away at each dot: 255 all of it, 0 none. */
    static byte[] oval() {
        byte[] a = new byte[W * H];
        for (int yy = 0; yy < H; yy++) for (int xx = 0; xx < W; xx++) {
            float d = (float) Math.hypot((xx - OX) / OA, (yy - OY) / OB);
            a[yy * W + xx] = (byte) (255f * (1f - soft((d - 1f) / (OFULL - 1f))) + 0.5f);
        }
        return a;
    }

    /**
     * How fast a layer slides, in screen pixels a second; plus is toward the east, as in Weather.drift. The low layer goes by the wind at
     * 850 hPa, the high by the wind at 300 hPa, the middle by the mean of the two (its own wind is not asked for); with no wind aloft
     * known, all go by the ground wind. The higher the cloud, the slower it crosses the same screen: speed over height.
     */
    static float speed(int layer, Weather w) {
        boolean lo = w.windLow == w.windLow && w.windLowDir == w.windLowDir, hi = w.windHigh == w.windHigh && w.windHighDir == w.windHighDir;
        float low = lo ? Weather.drift(w.windLow, w.windLowDir) : Weather.drift(w.wind, w.windDir);
        float high = hi ? Weather.drift(w.windHigh, w.windHighDir) : low;
        return (layer == LOW ? low : layer == HIGH ? high : (low + high) / 2f) * 1.5f / L[layer][9];
    }

    /**
     * The cloud's colour and strength from the sky's own light. h: the sun's height in degrees; moonH, moonLit: the moon's height and how
     * much of it is lit. out: red, green, blue (0..255), strength (0..1). Strength is 0 on a moonless night: no light, no cloud to see.
     */
    static void light(float h, float moonH, float moonLit, float[] out) {
        float sun = soft((h + 8f) / 10f), warm = sun * (1f - soft((h - 3f) / 12f)), moon = soft((moonH + 3f) / 8f) * moonLit;
        out[0] = (226f + (255f - 226f) * warm) * sun + 150f * (1f - sun);
        out[1] = (232f + (204f - 232f) * warm) * sun + 166f * (1f - sun);
        out[2] = (240f + (168f - 240f) * warm) * sun + 204f * (1f - sun);
        out[3] = Math.max(sun, 0.45f * moon);
    }

    // ---- what is kept ----

    private static volatile byte[][] made;       // the three layers and, last, the sheet; null where not drawn. Swapped whole by the weather's thread.
    private static volatile int rev;

    /** Called once when the weather arrives, on the weather's own thread: makes the small pictures for this cover. */
    static void bake(float low, float mid, float high) {
        int p = plan(low, mid, high);
        made = new byte[][] {(p & 1) != 0 ? field(HIGH, high) : null, (p & 2) != 0 ? field(MID, mid) : null, (p & 4) != 0 ? field(LOW, low) : null, p == 8 ? sheet() : null};
        rev++;
    }

    private final double[] slid = new double[3];
    private long slidAt;
    /** Adds up how far each layer has slid, step by step, as Weather.slide does: a change of wind changes the speed from here on and never jumps the cloud. */
    void step(Weather w, long nowMs) {
        if (slidAt != 0) for (int i = 0; i < 3; i++) slid[i] += speed(i, w) * (nowMs - slidAt) / 1000.0;
        slidAt = nowMs;
    }
    /** Where a layer that has slid this many screen pixels is drawn, in small dots from the left, 0 to W - 1. */
    static int offset(float slid) { return Math.floorMod(Math.round(-slid / SCALE), W); }
    /** How far a layer has slid, in screen pixels. */
    float slid(int layer) { return (float) slid[layer]; }

    private Bitmap[] pic;                        // the layers as pictures, made from the bytes at the first drawing after a bake
    private Bitmap hole, mix;
    private Canvas mixer;
    private Paint ink, cut, lay;
    private RectF to;
    private int picRev = -1, mixKey;
    private final float[] lit = new float[4];
    static int mixes;                            // how many times the layers were mixed afresh (for the checks)

    /**
     * Draws the cloud into the home screen's sky, the top 404 pixels. Only ever called from inside a drawing; asks for none.
     * part: 1 for now; less when the day line looks at an hour with less cloud than now.
     */
    void draw(Canvas g, Weather w, float h, float moonH, float moonLit, float part, long nowMs) {
        step(w, nowMs);
        byte[][] m = made;
        if (m == null || part <= 0.01f) return;
        light(h, moonH, moonLit, lit);
        if (lit[3] <= 0.01f) return;
        if (m[0] == null && m[1] == null && m[2] == null && m[3] == null) return;
        if (mix == null) {
            mix = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888); mixer = new Canvas(mix);
            hole = Bitmap.createBitmap(W, H, Bitmap.Config.ALPHA_8); hole.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(oval()));
            ink = new Paint(); cut = new Paint(); cut.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
            lay = new Paint(Paint.FILTER_BITMAP_FLAG); to = new RectF(0f, 0f, W * SCALE, H * SCALE); pic = new Bitmap[4];
        }
        if (picRev != rev) {
            picRev = rev;
            for (int i = 0; i < 4; i++) {
                if (m[i] == null) { pic[i] = null; continue; }
                if (pic[i] == null) pic[i] = Bitmap.createBitmap(W, H, Bitmap.Config.ALPHA_8);
                pic[i].copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(m[i]));
            }
            mixKey = 0;
        }
        // Mixed afresh only when a layer has moved a whole small dot (four screen pixels) or the light has changed; otherwise the kept mix is shown again.
        // Plus is toward the east, and east is on the left of a screen that faces south: so a plus slide draws to the left.
        int o0 = offset(slid(0)), o1 = offset(slid(1)), o2 = offset(slid(2));
        int key = 1 + o0 + o1 * 481 + o2 * 231361 + (Math.round(lit[0] / 4f) + Math.round(lit[1] / 4f) * 67 + Math.round(lit[2] / 4f) * 4489 + Math.round(lit[3] * part * 60f) * 300763) * 7;
        if (key != mixKey) {
            mixKey = key; mixes++;
            mix.eraseColor(0);
            float k = lit[3] * part;
            for (int i = 0; i < 4; i++) {
                if (pic[i] == null) continue;
                float shade = i == 3 ? 0.86f : L[i][8];
                ink.setARGB(Math.round(255f * k), Math.round(lit[0] * shade), Math.round(lit[1] * shade), Math.round(lit[2] * shade));
                int o = i == 0 ? o0 : i == 1 ? o1 : i == 2 ? o2 : 0;
                mixer.drawBitmap(pic[i], o, 0f, ink);
                if (o != 0) mixer.drawBitmap(pic[i], o - W, 0f, ink);
            }
            if (pic[3] == null) mixer.drawBitmap(hole, 0f, 0f, cut);
        }
        g.drawBitmap(mix, null, to, lay);
    }
}
