package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/**
 * The day sky (Laurie, 16 Dec 2026: "I don't want you to just make some more rubbishy clouds. I want you to study the EXRs"; and 18 Dec:
 * "Yes, I would like you to use the real images"). No cloud here is made up. Twelve strips of real sky over Top Field, from her
 * own 360-degree captures, stitched on the Mac (tools/sky_stitch.py) and cut with the trees taken out (tools/exr_clouds.py v2):
 * three lights (the sun high, low, and on the line) by up to five skies (clear to grey), 72 KB in all, plus the one wet sky.
 * Each was taken in its own light, so the light is hers too: the sun's height and the cloud pick the nearest skies and mix them.
 * Where the sun is in a photograph, it is laid where the sun is on screen. Each is the whole circle. Read off the drawing thread,
 * the first time each is wanted, and let go at night. specs/057.
 */
final class Skies {
    // name, the sun's height it was taken under (degrees), its cloud (0 to 1), and where its sun is across the strip (-1: none to show)
    private static final String[] NAME = {"sky2_h_clear", "sky2_h_fair", "sky2_h_broken", "sky2_h_heavy", "sky2_h_grey",
                                          "sky2_l_clear", "sky2_l_fair", "sky2_l_broken", "sky2_l_grey",
                                          "sky2_d_clear", "sky2_d_fire", "sky2_d_grey", "sky_wet"};
    private static final float[] CLOUD = {0.12f, 0.45f, 0.64f, 0.82f, 1f,   0.15f, 0.5f, 0.86f, 1f,   0.12f, 0.6f, 1f,   1f};
    private static final float[] SUN = {0.019f, 0.494f, 0.517f, 0.481f, -1f,   0.514f, 0.872f, 0.523f, -1f,   0.344f, 0.471f, -1f,   -1f};
    private static final int[][] BAND = {{0, 1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11}};   // high, low, on the line
    private static final float[] BAND_AT = {13f, 5.3f, -0.5f};                             // the sun's height each light was taken in
    private static final int WET = 12;
    // Off for now (Laurie, 19 Dec 2026, watching the stick: "maybe we just hold off on real skies at all"; the mixing between them was
    // distracting). true brings all twelve back.
    static final boolean ON = false;
    static final float WIDE = 3960f, HIGH = 440f;                            // on screen: 11 px a degree across, 8.3 up
    private final Bitmap[] pic = new Bitmap[NAME.length];
    private final boolean[] asked = new boolean[NAME.length];
    private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF();
    private final ColorMatrix cm = new ColorMatrix();
    private ColorMatrixColorFilter tint;
    private int tintKey = -1;
    private final View v;
    volatile int rev;        // goes up when a strip has been read, so a kept drawing knows to be made again
    private android.os.Handler off;
    Skies(View v) { this.v = v; }

    private synchronized Bitmap get(final int i) {
        if (pic[i] != null || asked[i]) return pic[i];
        asked[i] = true;
        if (off == null) { android.os.HandlerThread t = new android.os.HandlerThread("skies", android.os.Process.THREAD_PRIORITY_BACKGROUND); t.start(); off = new android.os.Handler(t.getLooper()); }
        off.post(new Runnable() { @Override public void run() {
            Bitmap b = null;
            try {
                int id = v.getResources().getIdentifier(NAME[i], "drawable", v.getContext().getPackageName());
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inMutable = true; o.inScaled = false;
                b = BitmapFactory.decodeResource(v.getResources(), id, o);
                b.setHasAlpha(true);
                // It thins to nothing toward the line, where the launcher's own horizon light takes over.
                Canvas c = new Canvas(b); Paint q = new Paint(); float h = b.getHeight();
                q.setShader(new LinearGradient(0f, 0f, 0f, h, new int[] {0xFF000000, 0xFF000000, 0xB0000000, 0x30000000, 0}, new float[] {0f, 0.52f, 0.76f, 0.91f, 1f}, Shader.TileMode.CLAMP));
                q.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN)); c.drawPaint(q);
            } catch (Throwable t) { b = null; }
            synchronized (Skies.this) { pic[i] = b; rev++; }
            if (b != null) v.postInvalidate();
        } });
        return null;
    }
    synchronized void drop() {
        if (made != null) { made.recycle(); made = null; built = null; glideAt = 0L; }
        cur = null; nxt = null; pend = null; askedOnce = false;
        for (int i = 0; i < NAME.length; i++) if (pic[i] != null) { pic[i] = null; asked[i] = false; } }

    private static float unit(float x) { return x < 0f ? 0f : x > 1f ? 1f : x; }
    private static float soft(float x) { x = unit(x); return x * x * (3f - 2f * x); }

    private void lay(Canvas g, int i, float a, float shift, float line) {
        if (a <= 0.004f) return;
        Bitmap b = get(i);
        if (b == null) return;
        p.setAlpha(Math.round(255f * Math.min(1f, a)));
        float x = -(shift - WIDE * (float) Math.floor(shift / WIDE));
        for (; x < 1920f; x += WIDE) { box.set(x, line - HIGH, x + WIDE, line); g.drawBitmap(b, null, box, p); }
    }
    /**
     * The photographs carry their own light, so this only darkens toward night under the lowest of them, and greys a little for rain.
     * Below the line the sky goes blue and faint, as hers do.
     */
    private void light(float h, float wet) {
        int key = Math.round(h * 4f) * 64 + Math.round(wet * 20f);
        if (key != tintKey || tint == null) {
            tintKey = key;
            float dark = soft((h + 8f) / 7.5f), k = (1f - 0.16f * wet) * (0.18f + 0.82f * dark);
            cm.setScale(k * (0.86f + 0.14f * dark), k * (0.9f + 0.1f * dark), k, 1f);
            tint = new ColorMatrixColorFilter(cm);
        }
        p.setColorFilter(tint);
    }
    /** One light: the two skies nearest this cloud, the cloudier laid over the clearer. */
    private void band(Canvas g, int[] set, float cloud, float a, float lx, float shift, float line, float wet) {
        if (a <= 0.004f) return;
        int k = 0; while (k < set.length - 2 && cloud > CLOUD[set[k + 1]]) k++;
        int lo = set[k], hi = set[k + 1];
        float u = soft((cloud - CLOUD[lo]) / (CLOUD[hi] - CLOUD[lo] + 0.0001f));
        if (wet >= 1f) return;
        if (u < 1f) lay(g, lo, a, at(lo, lx, shift), line);
        lay(g, hi, a * u, at(hi, lx, shift), line);
    }
    /** Where to start a strip: its photographed sun under the sun on screen, or, where it shows none, drifting with the wind. */
    private static float at(int i, float lx, float shift) { return SUN[i] < 0f ? shift : SUN[i] * WIDE - lx; }
    /**
     * The sky behind everything. h: the sun's height in degrees; cloud 0 to 1; rain in mm an hour; a: how strongly; lx: where the light
     * stands on the screen; shift: how far the sky has drifted; line: where the ground begins.
     */
    private void drawPhotos(Canvas g, float h, float cloud, float rain, float a, float lx, float shift, float line) {
        a *= soft((h + 8f) / 7f);
        if (a <= 0.004f) return;
        float wet = soft(rain / 0.7f);
        light(h, wet);
        // Between two lights, the lower laid first and the higher over it as the sun climbs.
        if (h >= BAND_AT[0]) band(g, BAND[0], cloud, a, lx, shift, line, wet);
        else if (h >= BAND_AT[1]) { float u = soft((h - BAND_AT[1]) / (BAND_AT[0] - BAND_AT[1]));
            if (u < 1f) band(g, BAND[1], cloud, a, lx, shift, line, wet); band(g, BAND[0], cloud, a * u, lx, shift, line, wet); }
        else if (h >= BAND_AT[2]) { float u = soft((h - BAND_AT[2]) / (BAND_AT[1] - BAND_AT[2]));
            if (u < 1f) band(g, BAND[2], cloud, a, lx, shift, line, wet); band(g, BAND[1], cloud, a * u, lx, shift, line, wet); }
        else band(g, BAND[2], cloud, a, lx, shift, line, wet);
        lay(g, WET, a * wet, shift, line);
    }


    // ---------------------------------------------------------------------------------------------------------------------------------
    // The made sky (Laurie, 19 Dec 2026: "Yes, let's build the procedural Sky."). specs/research-2026-12-19-sky-deep-study.md.
    // Colours and glow are measured from her 43 panoramas (tools/sky_table.py); the clouds are noise tuned to her skies (four octaves,
    // each 0.62 of the one below, the biggest some 40 degrees across). No picture is kept: a 320 x 74 bitmap is made again only when the
    // light has really changed, scaled up six times, and slid into place over 1.5 s. At rest nothing is drawn.
    // ---------------------------------------------------------------------------------------------------------------------------------
    static final boolean PROC = false;      // off (Laurie, 19 Dec 2026: "The clouds are just awful. Just turn them off for now")
    static final int PW = 320, PH = 74, FW = 648;          // 6 screen pixels to a cell; the ring of cloud is 648 cells round
    static final float UP = 53f;                           // degrees up the strip shows
    // sun height, cloud cover, the sky at 45, 30, 20, 12 and 6 degrees up, then a cloud's lit side and its grey side
    private static final float[][] KF = {
        {-8.1f, 1.00f, 0x191818, 0x1F1C1D, 0x312B28, 0x3D3129, 0x453429, 0x201E1F, 0x171616},
        {-7.5f, 1.00f, 0x1C1C1D, 0x2A2727, 0x3B3432, 0x4E3D33, 0x553C2D, 0x2D2929, 0x1B1819},
        {-7.0f, 1.00f, 0x282529, 0x312C2F, 0x3C3333, 0x483E37, 0x574535, 0x353032, 0x262225},
        {-6.7f, 1.00f, 0x34373D, 0x333438, 0x3B3C40, 0x3E3D3B, 0x363330, 0x3A3E45, 0x323236},
        {-3.8f, 0.38f, 0x3A4B5A, 0x3F4F5D, 0x44505C, 0x50545B, 0x755A48, 0x5B6065, 0x3B4955},
        {-2.4f, 1.00f, 0x797083, 0x827D8D, 0x82727F, 0x807179, 0x826C6F, 0x9B8E99, 0x766674},
        {-2.0f, 0.61f, 0x857BD3, 0x8076CD, 0x786FC2, 0x6961B1, 0x51509F, 0x9F81CE, 0x9276C0},
        {-1.6f, 0.20f, 0x4C668E, 0x567096, 0x617DA0, 0x718BA9, 0x83929E, 0x7586A3, 0x526889},
        {0.3f, 1.00f, 0x678D9F, 0x638698, 0x5F8193, 0x608394, 0x597A88, 0x6F98A9, 0x63889A},
        {0.4f, 0.12f, 0x4774B0, 0x4D7AB2, 0x6F95C5, 0x5D91BE, 0x5C84A7, 0x879CB3, 0x4F719F},
        {0.7f, 1.00f, 0x648A9C, 0x658B9F, 0x60839A, 0x5D8090, 0x5C7E8B, 0x729DB0, 0x618591},
        {1.0f, 1.00f, 0x758494, 0x728090, 0x717F8D, 0x707E8B, 0x6C7785, 0x808F9F, 0x738090},
        {1.1f, 1.00f, 0x6B929F, 0x628492, 0x638590, 0x61838F, 0x678C95, 0x7299A6, 0x648793},
        {1.9f, 0.40f, 0x577091, 0x6580A3, 0x7793AD, 0x8BA6B3, 0x9EB0AF, 0x7E94AD, 0x5B738F},
        {2.5f, 0.09f, 0x4375AF, 0x4E87CA, 0x5D9BDA, 0x6EACE1, 0x6B9BC1, 0x6394CB, 0x4B76AB},
        {2.8f, 0.05f, 0x3E71AF, 0x4C85C7, 0x5D9AD9, 0x6DA9DE, 0x75A8CD, 0x6499D9, 0x4774AA},
        {4.5f, 0.68f, 0x8192AB, 0x89A1BD, 0x9DB4D5, 0xA2B1BC, 0x85949C, 0xC5CBCB, 0x95A2B0},
        {4.6f, 0.40f, 0x4D7BB2, 0x5B8DC3, 0x70A3D3, 0x97B3C6, 0x9DABAD, 0xA4B3BD, 0x597CA7},
        {4.8f, 0.42f, 0x4672A7, 0x6494C8, 0x87ACCF, 0x97ADBD, 0x9CA7A8, 0xA6B3BB, 0x5376A0},
        {4.9f, 0.39f, 0x4D7AAF, 0x6994C5, 0x88B1D0, 0x9BABB5, 0x9DA5A8, 0xA4B5C3, 0x5A7EA9},
        {5.1f, 0.42f, 0x4D7BB0, 0x7199C9, 0x82ABD3, 0x91ACC6, 0x91A3A7, 0xA8B5C3, 0x6284B0},
        {5.2f, 0.47f, 0x5076A7, 0x7698C3, 0x80A5CC, 0xA3B6BD, 0x95A2A3, 0xABB4B7, 0x6485AB},
        {5.3f, 0.50f, 0x5E83B5, 0x799CC3, 0x7FA1C5, 0x91A8BA, 0x99A1A1, 0xB6B6B2, 0x718AAB},
        {5.5f, 0.61f, 0x6784AF, 0x839CC4, 0x96AAC2, 0xA7BFC8, 0x8B9799, 0xC7C3B6, 0x84909C},
        {5.7f, 0.79f, 0xA4ABB6, 0x98AAC1, 0xACB9C7, 0x97A6A5, 0x889294, 0xF6E4BB, 0xB9B3A4},
        {5.8f, 0.88f, 0x9DADBE, 0x9DAAB6, 0xA7AEB0, 0xA9AFAD, 0x8C969C, 0xDFD4B8, 0xA6A497},
        {6.0f, 0.87f, 0x94A4B8, 0xA2AEBA, 0xA5B1C1, 0xA3ADB2, 0x8B9CA5, 0xDDD5B7, 0x9F9D8B},
        {6.1f, 1.00f, 0xABACA5, 0xA0A09A, 0x9F9E97, 0xA09F95, 0x9B9A92, 0xBCBCB3, 0xA4A59C},
        {8.6f, 1.00f, 0x929986, 0x9BA38C, 0x909781, 0x949B83, 0x9CA287, 0xADB69B, 0x989F88},
        {11.7f, 0.13f, 0x4174C4, 0x538BE0, 0x619FF1, 0x6FADF7, 0x8FC9FC, 0x739FEA, 0x4F7CC5},
        {12.4f, 0.63f, 0xA1ADBE, 0x9AACC6, 0x83A1CC, 0x8FB2D7, 0x9DBACD, 0xE1E3D9, 0xAFB9C1},
        {13.4f, 0.70f, 0xA9B8CC, 0xB1BBC6, 0x9BB0CA, 0x93AFCB, 0x88B7D7, 0xE9EFE9, 0xC0C8CD},
        {14.0f, 0.64f, 0x8EA2BD, 0xA6B9D3, 0x9EB4D9, 0x84B7F6, 0x8CBBE8, 0xF4FAE5, 0xB7C3C5},
        {14.4f, 1.00f, 0xADBBD3, 0x9FAFC8, 0xA0AFC3, 0x9BA8B9, 0x97A4B2, 0xBFD0E2, 0xA4B1C2},
        {15.0f, 1.00f, 0xAEB8C0, 0xA4ADB6, 0x9FA8B0, 0x9DA7AD, 0x959FA3, 0xB9C4CB, 0xA7B1B8},
        {15.0f, 0.49f, 0x6587C7, 0x7FA1DA, 0x8EB0E4, 0x90BDEE, 0xA8C7E4, 0xAEC1DC, 0x819AC5},
        {15.1f, 1.00f, 0xAEB4BA, 0xB4B9C0, 0xC3C7CA, 0xC4C6C0, 0xABB3BC, 0xEBEBDD, 0xAAB0AE},
        {15.2f, 0.82f, 0x94A1B9, 0xA5B1C8, 0xB6C0CD, 0xAFC0D4, 0xAEBCC9, 0xE2E7E9, 0xA5AEBD},
    };
    private static final float[] STOP = {45f, 30f, 20f, 12f, 6f};
    static int skip = -1;                                  // a test sets this to leave one keyframe out, to grade the rest against it
    private static final float[] mixc = new float[21];     // the five skies, lit, grey: r, g, b each
    private static final int[] near = new int[5];
    private static final float[] nearD = new float[5];
    private static byte[] fa, fb;
    private static final float[] cdfA = new float[256], cdfB = new float[256];

    private static float hash(int x, int y, int s) {
        int n = x * 374761393 + y * 668265263 + s * 1274126177;
        n = (n ^ (n >>> 13)) * 1274126177; n ^= n >>> 16;
        return (n & 0xFFFFFF) / 16777216f;
    }
    /** Value noise on a ring (wraps across), summed over octaves; stored as 0 to 255 with its spread of values in cdf. */
    private static byte[] field(int cx, int cy, int oct, float gain, int seed, float[] cdf) {
        float[] t = new float[FW * PH];
        float lo = 9f, hi = -9f;
        for (int r = 0; r < PH; r++) {
            float e = (PH - r - 0.5f) / PH * UP, v = (float) (Math.log((e + 7f) / 7f) / Math.log((UP + 7f) / 7f));   // low cloud is smaller and flatter
            for (int c = 0; c < FW; c++) {
                float sum = 0f, amp = 1f, norm = 0f;
                for (int o = 0; o < oct; o++) {
                    int nx = cx << o;
                    float gx = (float) c / FW * nx, gy = v * cy * (1 << o);
                    int ix = (int) gx, iy = (int) gy;
                    float fx = soft(gx - ix), fy = soft(gy - iy);
                    int x0 = ix % nx, x1 = (ix + 1) % nx;
                    float a = hash(x0, iy, seed + o), b = hash(x1, iy, seed + o), cc = hash(x0, iy + 1, seed + o), d = hash(x1, iy + 1, seed + o);
                    sum += amp * ((a + (b - a) * fx) * (1f - fy) + (cc + (d - cc) * fx) * fy);
                    norm += amp; amp *= gain;
                }
                float q = sum / norm; t[r * FW + c] = q;
                if (q < lo) lo = q;
                if (q > hi) hi = q;
            }
        }
        byte[] f = new byte[FW * PH];
        int[] bins = new int[256];
        for (int i = 0; i < t.length; i++) { int q = Math.round((t[i] - lo) / (hi - lo) * 255f); f[i] = (byte) q; bins[q]++; }
        int run = 0;
        for (int i = 0; i < 256; i++) { run += bins[i]; cdf[i] = (float) run / t.length; }
        return f;
    }
    /** The value above which this share of the sky stands. */
    private static float over(float[] cdf, float cover) {
        float want = 1f - cover;
        int i = 0;
        while (i < 255 && cdf[i] < want) i++;
        return i / 255f;
    }
    /** The five nearest of her skies, by sun height and cloud, weighted by how near. */
    private static void blend(float h, float cl) {
        for (int i = 0; i < 5; i++) { near[i] = -1; nearD[i] = 1e9f; }
        for (int k = 0; k < KF.length; k++) {
            if (k == skip) continue;
            float dh = (h - KF[k][0]) / 2.5f, dc = (cl - KF[k][1]) / 0.14f, d = dh * dh + dc * dc;
            int j = 4;
            if (d >= nearD[j]) continue;
            while (j > 0 && d < nearD[j - 1]) { nearD[j] = nearD[j - 1]; near[j] = near[j - 1]; j--; }
            nearD[j] = d; near[j] = k;
        }
        float tot = 0f;
        for (int i = 0; i < 21; i++) mixc[i] = 0f;
        for (int i = 0; i < 5; i++) {
            if (near[i] < 0) continue;
            float w = 1f / (nearD[i] + 0.04f); tot += w;
            for (int s = 0; s < 7; s++) { int c = (int) KF[near[i]][2 + s]; mixc[s * 3] += w * (c >> 16 & 255); mixc[s * 3 + 1] += w * (c >> 8 & 255); mixc[s * 3 + 2] += w * (c & 255); }
        }
        for (int i = 0; i < 21; i++) mixc[i] /= tot;
    }
    /**
     * The sky, as ARGB, into px (PW x PH). h: the sun's height; cloud 0 to 1; wet 0 to 1 (rain); lx: where the sun stands across the
     * screen (0 to 1920); shift: how far the clouds have drifted, in screen pixels round a 3960 ring. Pure: nothing here touches a View.
     */
    static void fill(int[] px, float h, float cloud, float wet, float lx, float shift) {
        if (fa == null) { fa = field(9, 3, 4, 0.62f, 11, cdfA); fb = field(4, 5, 3, 0.55f, 47, cdfB); }
        blend(h, cloud);
        float[] m = mixc;
        if (wet > 0f) for (int i = 0; i < 21; i++) m[i] = m[i] * (1f - 0.22f * wet) + (i % 3 == 0 ? 124f : i % 3 == 1 ? 134f : 142f) * 0.4f * wet;
        float cover = wet > 0f ? Math.max(cloud, 0.45f + 0.5f * wet) : cloud;
        float thrA = over(cdfA, Math.min(1f, cover)), wA = 0.07f + 0.05f * cover;
        float coverB = Math.min(1f, 0.25f + 0.55f * cloud) * (1f - 0.7f * cover * cover), thrB = over(cdfB, coverB);
        float warm = unit(h / 14f), low = unit(-h / 6f), gr = 255f, gg = 214f + 32f * warm - 64f * low, gb = 160f + 66f * warm - 56f * low;
        float halo = 0.5f * (1f - 0.85f * cloud) * (1f - 0.55f * unit((h - 5f) / 25f)) * (1f - 0.7f * wet) * (1f + 5f * unit(-h / 7f)), core = 0.3f * (1f - cloud) * (1f - cloud) * (1f - wet);
        float sunR = (440f - h * 8.3f) / 6f, sunC = lx / 6f;
        float sA = shift / 3960f * FW, sB = 0.55f * sA;     // the high thin cloud drifts slower
        for (int r = 0; r < PH; r++) {
            float e = (PH - r - 0.5f) / PH * UP;
            int k = 0;
            while (k < 3 && e < STOP[k + 1]) k++;
            float u = e >= STOP[0] ? 0f : e <= STOP[4] ? 1f : (STOP[k] - e) / (STOP[k] - STOP[k + 1]);
            if (e >= STOP[0]) { k = 0; u = 0f; } else if (e <= STOP[4]) { k = 3; u = 1f; }
            float sr = m[k * 3] + (m[k * 3 + 3] - m[k * 3]) * u, sg = m[k * 3 + 1] + (m[k * 3 + 4] - m[k * 3 + 1]) * u, sb = m[k * 3 + 2] + (m[k * 3 + 5] - m[k * 3 + 2]) * u;
            float top = soft(r / (PH * 0.38f));                                  // the top of the strip fades into the night behind it
            int row = r * FW;
            for (int c = 0; c < PW; c++) {
                float rr = sr, gg2 = sg, bb = sb;
                float cx = c * (float) FW * 6f / 3960f;
                float nB = look(fb, row, cx + sB);                              // the high thin cloud
                float aB = soft((nB - thrB) / 0.22f + 0.5f) * 0.38f * (1f - cover * cover);
                if (aB > 0.004f) { rr += (m[18] - rr) * aB; gg2 += (m[19] - gg2) * aB; bb += (m[20] - bb) * aB; }
                float nA = look(fa, row, cx + sA);                              // the cloud
                float aA = soft((nA - thrA) / wA + 0.5f);
                if (aA > 0.004f) {
                    int dx = c < sunC ? 1 : -1, dy = r < sunR ? 1 : -1;
                    int r2 = r + dy < 0 ? 0 : r + dy >= PH ? PH - 1 : r + dy;
                    float nS = look(fa, r2 * FW, cx + sA + dx * 1.1f);
                    float lit = 0.5f + (nA - nS) * 3.2f - Math.max(0f, nA - thrA - 0.12f) * 1.6f;
                    lit = unit(lit) * (1f - 0.6f * wet) * (1f - 0.75f * cover * cover);
                    float cr = m[15] * (1f - lit) + m[12] * lit, cg = m[16] * (1f - lit) + m[13] * lit, cb = m[17] * (1f - lit) + m[14] * lit;
                    rr += (cr - rr) * aA * 0.96f; gg2 += (cg - gg2) * aA * 0.96f; bb += (cb - bb) * aA * 0.96f;
                }
                // the sun's glow: a tight core and a wide halo (measured: 2 to 5 times the sky out to 25 degrees at a low sun)
                float dx = (c - sunC) * 6f / 11f, dy = e - h, d = (float) Math.sqrt(dx * dx + dy * dy);
                float gl = halo * (float) Math.exp(-d / 21f) * 0.32f + core * (float) Math.exp(-d / 3f) * 0.5f;
                if (gl > 0.004f) { rr += (gr - rr) * gl; gg2 += (gg - gg2) * gl; bb += (gb - bb) * gl; }
                px[r * PW + c] = Math.round(255f * top) << 24 | clamp(rr) << 16 | clamp(gg2) << 8 | clamp(bb);
            }
        }
    }
    private static float look(byte[] f, int row, float x) {
        int i = (int) Math.floor(x), j = ((i % FW) + FW) % FW, j1 = j + 1 == FW ? 0 : j + 1;
        float t = x - i, a = (f[row + j] & 255) / 255f, b = (f[row + j1] & 255) / 255f;
        return a + (b - a) * t;
    }
    private static int clamp(float v) { return v < 0f ? 0 : v > 255f ? 255 : (int) (v + 0.5f); }

    // What is on screen now, and where it is gliding to.
    private Bitmap made;
    private final int[] px = new int[PW * PH];
    private final float[] now = new float[5], from = new float[5], to = new float[5];   // h, cloud, wet, lx, shift
    private float[] built;
    private long lastAt, glideAt;
    private static final long GLIDE = 1500L;
    private long glideLen = GLIDE;
    private boolean glide(float[] t, long ms) {
        if (glideAt > 0L) {                                          // on the way: keep going to wherever it is now wanted
            float u = soft((ms - glideAt) / (float) glideLen);
            System.arraycopy(t, 0, to, 0, 5);
            for (int i = 0; i < 5; i++) now[i] = from[i] + (to[i] - from[i]) * u;
            if (ms - glideAt >= glideLen) { glideAt = 0L; System.arraycopy(t, 0, now, 0, 5); return false; }
            return true;
        }
        boolean closeBy = Math.abs(t[3] - now[3]) < 3f && Math.abs(t[0] - now[0]) < 1.5f && Math.abs(t[4] - now[4]) < 400f && Math.abs(t[1] - now[1]) < 0.35f;
        boolean changed = Math.abs(t[0] - now[0]) > 0.01f || Math.abs(t[1] - now[1]) > 0.01f || Math.abs(t[4] - now[4]) > 2f;
        if (made != null && ms - lastAt >= 400L && closeBy && changed) {      // a drawing after a quiet spell: slide into it
            System.arraycopy(now, 0, from, 0, 5); System.arraycopy(t, 0, to, 0, 5); glideAt = ms;
            glideLen = Math.abs(t[0] - now[0]) < 0.05f && Math.abs(t[1] - now[1]) < 0.02f ? 4000L : GLIDE;   // only the drift: slower
            return true;
        }
        System.arraycopy(t, 0, now, 0, 5);
        return false;
    }
    private void drawMade(Canvas g, float h, float cloud, float rain, float a, float lx, float shift, float line) {
        a *= soft((h + 8f) / 7f);
        if (a <= 0.004f) return;
        long ms = SystemClock.uptimeMillis();
        float[] t = {h, cloud, soft(rain / 0.7f), lx, shift};
        boolean moving = glide(t, ms);
        lastAt = ms;
        boolean same = built != null && Math.abs(built[0] - now[0]) < 0.004f && Math.abs(built[1] - now[1]) < 0.004f && Math.abs(built[2] - now[2]) < 0.004f
                && Math.abs(built[3] - now[3]) < 0.2f && Math.abs(built[4] - now[4]) < 0.6f;
        if (!same || made == null) {
            fill(px, now[0], now[1], now[2], now[3], now[4]);
            if (made == null) made = Bitmap.createBitmap(PW, PH, Bitmap.Config.ARGB_8888);
            made.setPixels(px, 0, PW, 0, 0, PW, PH);
            if (built == null) built = new float[5];
            System.arraycopy(now, 0, built, 0, 5);
            rev++;
        }
        p.setColorFilter(null); p.setAlpha(Math.round(255f * Math.min(1f, a)));
        box.set(0f, line - HIGH, 1920f, line);
        g.drawBitmap(made, null, box, p);
        if (moving) v.postInvalidateOnAnimation();
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // The painted sky (Laurie, 19 Dec 2026: "lean into Turner's paintings ... something quite procedural and beautiful and evolving").
    // Nothing is a photograph. A smooth gradient is painted by colours chosen for the sun's height (clear, pearl, slate), with a drifting
    // Turner haze low down. The clouds are made: value noise, twisted back through itself twice (domain warping), laid in a window wider
    // than the screen and drawn small (3 screen pixels a cell, soft when scaled up), lit from the side that faces the sun, then tinted into
    // the haze. They are made off the drawing thread and faded in over the last picture (exactly, so nothing blooms); while the big sky is
    // open the warp creeps on, so the shapes slowly change; at rest one new picture a minute or so, like the clock.
    // tools/sky_proc.py is the Mac preview this follows.
    // ---------------------------------------------------------------------------------------------------------------------------------
    static final boolean PAINT = true;
    static final boolean TIME = false;      // logs how long the clouds take to make (tag skies); off in a release
    private static final int QW = 160, QH = 37;                                    // the gradient: 12 screen pixels to a cell
    private static final int CS = 3, MARGIN = 240, CW = (1920 + 2 * MARGIN) / CS, CH = ((int) HIGH + CS - 1) / CS;   // the clouds: 800 x 147 cells
    private static final int[][] CK = {{-9, 0x070B24, 0x121A45, 0x2A2552, 0x5A2E5C}, {-5, 0x141C52, 0x3E3478, 0xC4607E, 0xFF7A5C}, {-1, 0x22328A, 0x7F5FA6, 0xFF9A5E, 0xFFB05A},
        {2, 0x2A58B2, 0x8FA2D8, 0xFFC48A, 0xFFD48C}, {6, 0x3570C6, 0x86B0E2, 0xF8D9A8, 0xFFE2A8}, {12, 0x3C7CD6, 0x8CBCEE, 0xF0E4C8, 0xFFEFC4}, {22, 0x3A82DC, 0x82BEF0, 0xE6EEF0, 0xFFF4D8}};
    private static final int[][] OK = {{-9, 0x0C1022, 0x161B34, 0x2A2840, 0x4A3550}, {-5, 0x232A48, 0x4A4466, 0xA8808C, 0xE0907C}, {-1, 0x4A5878, 0x8E86A0, 0xE0B8A0, 0xFFC090},
        {2, 0x6A7E9C, 0xA8B2C4, 0xE8D2BC, 0xFFDCA8}, {6, 0x9AA0AE, 0xC2C6CE, 0xD9D6D2, 0xFFE8BE}, {12, 0xA4AAB6, 0xCCD0D6, 0xDADAD6, 0xFFF0CC}, {22, 0xAEB4BE, 0xD4D8DC, 0xDCDCDA, 0xFFF4DC}};
    private static final int[][] RK = {{-9, 0x080C18, 0x10162A, 0x222432, 0x3A3A4C}, {-1, 0x2A3448, 0x4A566C, 0x8A8C98, 0xB0A098}, {6, 0x48586E, 0x6C7C92, 0xA6AEB8, 0xC8C4BC},
        {22, 0x566A82, 0x7E92A6, 0xB4BEC8, 0xD8D4CC}};
    private static void ramp(int[][] K, float h, float[] out) {
        int n = K.length;
        float hh = Math.max(K[0][0], Math.min(K[n - 1][0], h));
        int i = 0;
        while (i < n - 2 && K[i + 1][0] <= hh) i++;
        float u = soft((hh - K[i][0]) / (float) (K[i + 1][0] - K[i][0]));
        for (int c = 0; c < 4; c++) for (int ch = 0; ch < 3; ch++) {
            int s = 16 - 8 * ch;
            out[c * 3 + ch] = ((K[i][c + 1] >> s & 255) * (1f - u) + (K[i + 1][c + 1] >> s & 255) * u) / 255f;
        }
    }
    /** The four colours of the sky (zenith, middle, horizon, glow; r, g, b each, 0 to 1) for this light: clear toward pearl with cloud, toward slate with rain. */
    private static void palette(float h, float cover, float wet, float[] pc, float[] po, float[] pr, float[] out) {
        ramp(CK, h, pc); ramp(OK, h, po); ramp(RK, h, pr);
        float k = soft((cover - 0.35f) / 0.65f) * 0.85f;
        for (int i = 0; i < 12; i++) { float v = pc[i] * (1f - k) + po[i] * k; out[i] = v * (1f - wet) + pr[i] * wet; }
    }
    private static float vn(float x, float y, int s) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = soft(x - ix), fy = soft(y - iy);
        float a = hash(ix, iy, s), b = hash(ix + 1, iy, s), c = hash(ix, iy + 1, s), d = hash(ix + 1, iy + 1, s);
        return (a + (b - a) * fx) * (1f - fy) + (c + (d - c) * fx) * fy;
    }
    private static float fbm(float x, float y, int oct, float gain, int s) {
        float t = 0f, a = 1f, n = 0f, f = 1f;
        for (int o = 0; o < oct; o++) { t += a * vn(x * f + o * 17.3f, y * f + o * 9.1f, s + o); n += a; a *= gain; f *= 2.03f; }
        return t / n;
    }

    // ---- the gradient (main thread, 3 to 5 ms)
    private final float[] pc = new float[12], po = new float[12], pr = new float[12], pal = new float[12];   // Z, M, H, G (r, g, b each) as 0 to 1
    private final float[] pcol = new float[3];
    private float pCov;
    private final Paint sp = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG), gp = new Paint(Paint.DITHER_FLAG);
    private float[] drift;
    /** The gradient alone, as ARGB into px (QW x QH): palette by sun height, haze, a slow painted drift, Turner's smog, the sun's glow, a richer grade. */
    private void paintFill(int[] px, float h, float cover, float wet, float lx, float tau) {
        palette(h, cover, wet, pc, po, pr, pal);
        float cov = unit(cover + wet * 0.5f); pCov = cov;
        if (drift == null) {          // the slow painted patches never change: made once
            drift = new float[QW * QH];
            for (int r = 0; r < QH; r++) for (int c = 0; c < QW; c++)
                drift[r * QW + c] = (vn(c / (float) QW * 3f, r / (float) QH * 2f, 5) + 0.5f * vn(c / (float) QW * 6f, r / (float) QH * 4f, 12)) / 1.5f - 0.5f;
        }
        float clear = 1f - 0.55f * cover, lowSun = 1f - 0.5f * soft(h / 22f), gk = clear * lowSun * (1f - 0.6f * wet), sat = 1.18f + 0.12f * (1f - cov);
        for (int r = 0; r < QH; r++) {
            float e = (QH - r - 0.5f) / QH * UP, t = (float) Math.pow(unit(e / UP), 0.62), low = (float) Math.pow(unit(1f - t * 2.2f), 1.5);
            float band = (float) Math.pow(unit(1f - e / 40f), 1.2);
            for (int c = 0; c < QW; c++) {
                float az = (c * 12f - lx) / 11f, dy = e - h, d = (float) Math.sqrt(az * az + dy * dy);
                float dr = drift[r * QW + c];
                float glow = Math.min(0.92f, Math.max(0f, (0.55f * (float) Math.exp(-d / 34f) + 0.5f * (float) Math.exp(-d / 9f) + 0.35f * (float) Math.exp(-d / 2.8f)) * gk));
                // Turner's smog: warm luminous bands low down, slowly moving
                float sx = c * 12f / 11f, ev = e / UP;
                float s1 = fbm(sx / 22f + tau * 0.6f, ev * 1.6f + tau * 0.2f, 3, 0.5f, 31), s2 = fbm(sx / 9f - tau * 0.4f, ev * 6f, 2, 0.5f, 32);
                float sg = unit((s1 - 0.35f) * 2.2f) * 0.7f + unit((s2 - 0.4f) * 2f) * 0.3f;
                float sm = sg * band * (0.6f + 0.5f * (float) Math.exp(-Math.abs(sx - lx / 11f) / 30f)) * (1f - 0.55f * wet);
                float[] o = pcol;
                for (int ch = 0; ch < 3; ch++) {
                    float s = (pal[ch] * t + pal[3 + ch] * (1f - t)) * (1f - low) + pal[6 + ch] * low;
                    s *= 1f + dr * 0.16f;
                    s = s * (1f - sm) + (pal[6 + ch] * 0.45f + pal[9 + ch] * 0.55f) * sm;
                    o[ch] = s + (pal[9 + ch] - s * 0.5f) * glow;
                }
                float m = (o[0] + o[1] + o[2]) / 3f;
                int rgb = 0;
                for (int ch = 0; ch < 3; ch++) {
                    float v = unit(m + (unit(o[ch]) - m) * sat); v = v * v * (3f - 2f * v) * 0.35f + v * 0.65f;
                    rgb = rgb << 8 | Math.round(255f * unit(v));
                }
                px[r * QW + c] = 0xFF000000 | rgb;
            }
        }
    }

    // ---- the clouds (a background thread)
    /** Makes one picture of cloud: CW x CH cells, 3 screen pixels each, from MARGIN pixels left of the screen to MARGIN right of it. */
    private static final class Maker {
        static final int K = 3, GW = CW / K + 2, GH = CH / K + 2;
        final float[] f = new float[CW * CH], g = new float[CW * CH], fb = new float[CW * CH];
        final float[] p0 = new float[CW], p1 = new float[CH], el = new float[CH];
        final float[] q0 = new float[GW * GH], q1 = new float[GW * GH], r0 = new float[GW * GH], r1 = new float[GW * GH];
        final int[] out = new int[CW * CH], hist = new int[512];
        final float[] pc = new float[12], po = new float[12], pr = new float[12], pal = new float[12];
        private static final float[] GK = {0.0088f, 0.0693f, 0.2403f, 0.363f, 0.2403f, 0.0693f, 0.0088f};
        private static float samp(float[] a, float x, float y) {
            x = x < 0f ? 0f : x > CW - 1.001f ? CW - 1.001f : x; y = y < 0f ? 0f : y > CH - 1.001f ? CH - 1.001f : y;
            int ix = (int) x, iy = (int) y; float fx = x - ix, fy = y - iy, p = a[iy * CW + ix], q = a[iy * CW + ix + 1], r = a[(iy + 1) * CW + ix], s = a[(iy + 1) * CW + ix + 1];
            return (p + (q - p) * fx) * (1f - fy) + (r + (s - r) * fx) * fy;
        }
        void make(float h, float cover, float wet, float lx, float shift, float tau) {
            palette(h, cover, wet, pc, po, pr, pal);
            final float cov = unit(cover + wet * 0.5f), lg = (float) Math.log((UP + 7f) / 7f);
            for (int c = 0; c < CW; c++) p0[c] = (c * CS + CS / 2f - MARGIN + shift) / 11f / 24f + 7f;
            for (int r = 0; r < CH; r++) { float e = (HIGH - (r * CS + CS / 2f)) / 8.3f; el[r] = e; p1[r] = (float) (Math.log((Math.max(e, 0f) + 7f) / 7f) / lg) * 2.4f; }
            // the twist: low, smooth fields, found every K cells and blended between
            for (int gy = 0; gy < GH; gy++) for (int gx = 0; gx < GW; gx++) {
                float x = p0[Math.min(gx * K, CW - 1)], y = p1[Math.min(gy * K, CH - 1)];
                float a = fbm(x * 0.8f + tau * 0.9f, y * 0.8f, 3, 0.5f, 11), b = fbm(x * 0.8f + 5.2f, y * 0.8f + 1.3f - tau * 0.7f, 3, 0.5f, 12);
                int i = gy * GW + gx; q0[i] = a; q1[i] = b;
                r0[i] = fbm(x + 3f * a + 1.7f + tau * 0.5f, y + 3f * b + 9.2f, 3, 0.5f, 13);
                r1[i] = fbm(x + 3f * a + 8.3f, y + 3f * b + 2.8f - tau * 0.4f, 3, 0.5f, 14);
            }
            for (int r = 0; r < CH; r++) {
                float gyf = r / (float) K; int gy = (int) gyf; float fy = gyf - gy;
                for (int c = 0; c < CW; c++) {
                    float gxf = c / (float) K; int gx = (int) gxf; float fx = gxf - gx;
                    int i = gy * GW + gx, j = i + GW;
                    float w00 = (1f - fx) * (1f - fy), w10 = fx * (1f - fy), w01 = (1f - fx) * fy, w11 = fx * fy;
                    float Q0 = q0[i] * w00 + q0[i + 1] * w10 + q0[j] * w01 + q0[j + 1] * w11, Q1 = q1[i] * w00 + q1[i + 1] * w10 + q1[j] * w01 + q1[j + 1] * w11;
                    float R0 = r0[i] * w00 + r0[i + 1] * w10 + r0[j] * w01 + r0[j + 1] * w11, R1 = r1[i] * w00 + r1[i + 1] * w10 + r1[j] * w01 + r1[j + 1] * w11;
                    float x = p0[c], y = p1[r];
                    g[r * CW + c] = fbm(x + 2.7f * R0, y + 2.7f * R1, 4, 0.5f, 15) * 0.75f + fbm(x + 0.5f * Q0, y + 0.5f * Q1, 4, 0.5f, 16) * 0.25f;
                }
            }
            blur7(g, f); blur7t(f, g);
            double sum = 0, sq = 0;
            for (int r = 0; r < CH; r++) for (int c = 0; c < CW; c++) {
                int i = r * CW + c;
                float v = g[i] + 0.08f * (fbm(p0[c] * 6f + 3.1f, p1[r] * 6f + 7.7f, 2, 0.5f, 17) - 0.5f);
                g[i] = v; sum += v; sq += (double) v * v;
            }
            float mean = (float) (sum / g.length), sd = (float) Math.sqrt(Math.max(1e-9, sq / g.length - (double) mean * mean)) + 1e-6f;
            java.util.Arrays.fill(hist, 0);
            for (int i = 0; i < g.length; i++) { float z = (g[i] - mean) / sd; f[i] = z; int b = (int) ((z + 4f) * 64f); hist[b < 0 ? 0 : b > 511 ? 511 : b]++; }
            final float ce = Math.min(1f, cov), want = 1f - ce * 0.97f;
            int run = 0, bi = 0; float need = want * f.length;
            while (bi < 511 && run + hist[bi] < need) { run += hist[bi]; bi++; }
            final float thr = bi / 64f - 4f, wide = 0.75f + 0.6f * ce;
            blur5(f, g); blur5t(g, fb);
            // colours of the day
            float[] Z = {pal[0], pal[1], pal[2]}, M = {pal[3], pal[4], pal[5]}, H = {pal[6], pal[7], pal[8]}, G = {pal[9], pal[10], pal[11]};
            float bk = 1f - cov * 0.12f;
            float[] bright = {bk, 0.97f * bk, 0.9f * bk}, shadow = new float[3], wetL = {0.46f, 0.52f, 0.6f}, wetS = {0.2f, 0.24f, 0.32f}, vio = {0.10f, 0.06f, 0.17f};
            for (int c = 0; c < 3; c++) { float s = (Z[c] * 0.5f + M[c] * 0.5f) * 0.62f + vio[c]; shadow[c] = s * (1f - wet) + wetS[c] * wet; }
            final float sxp = (lx + MARGIN) / CS, syp = (HIGH - h * 8.3f) / CS;
            final float lowK = h < 3f ? 1f : 0f, goldK = unit((3f - h) / 5f);
            float aTop = 0.97f - 0.1f * wet, dis = 0.55f + 0.2f * unit((8f - h) / 12f);
            for (int r = 0; r < CH; r++) {
                float e = el[r], mist = (float) Math.pow(unit(1f - e / 16f), 1.3f);
                float reach = lowK > 0f ? unit(1f - (e - (10f + 4.5f * (h + 6f))) / 16f) : 1f;
                float gold = lowK > 0f ? unit(1f - e / 38f) * goldK : 0f;
                float haze = unit(0.5f + e / 9f);
                for (int c = 0; c < CW; c++) {
                    int i = r * CW + c;
                    float z = f[i];
                    float a = soft((z - thr) / wide + 0.5f);
                    a *= 0.35f + 0.65f * soft(ce / 0.3f);
                    float lid = soft((cover - 0.84f) / 0.14f) * (0.86f + 0.14f * soft((z + 1.5f) / 3f));
                    if (lid > a) a = lid;
                    a *= haze * soft(Math.min(c, CW - 1 - c) / 30f);          // the picture's own ends fade, so no edge is ever seen
                    if (a <= 0.004f) { out[i] = 0; continue; }
                    float vx = sxp - c, vy = syp - r, vl = (float) Math.sqrt(vx * vx + vy * vy) + 1e-3f;
                    float fs = samp(fb, c - vx / vl * 3f, r - vy / vl * 3f);
                    float lit = unit(0.62f + (fb[i] - fs) * 0.75f);
                    float dx = (c - sxp) * CS / 11f, dy = (r - syp) * CS / 8.3f, dist = (float) Math.sqrt(dx * dx + dy * dy);
                    float prox = (float) Math.exp(-dist / 26f);
                    a *= 1f - dis * (float) Math.exp(-Math.pow(dist / (16f + 10f * lowK), 1.3)) * (1f - 0.7f * wet) * (1f - 0.5f * cover * cover);   // light dissolves the cloud round the sun
                    float thin = (1f - soft((z - thr) / (wide * 2.2f))) * (float) Math.exp(-dist / 16f) * 0.4f * (1f - 0.55f * cover) * (1f - wet);
                    float dark = 1f - 0.34f * cov * cov * soft((z + 0.3f) / 2.2f) * (1f - 0.5f * prox);
                    int rgb = 0;
                    for (int ch = 0; ch < 3; ch++) {
                        float litc = bright[ch] * (1f - prox * 0.6f) + G[ch] * prox * 0.85f;
                        litc = litc * (1f - wet) + wetL[ch] * wet;
                        litc = litc * (1f - 0.65f * gold) + G[ch] * 0.65f * gold;
                        float sh = shadow[ch] + (litc - shadow[ch]) * 0.5f * cov;
                        litc = sh + (litc - sh) * reach;
                        float body = sh + (litc - sh) * lit + G[ch] * thin;
                        body = (body * (1f - mist * 0.62f) + H[ch] * mist * 0.62f) * dark;
                        rgb = rgb << 8 | Math.round(255f * unit(body));
                    }
                    out[i] = Math.round(255f * unit(a * aTop)) << 24 | rgb;
                }
            }
        }
        private static void blur7(float[] a, float[] b) {       // across, clamped at the ends
            for (int r = 0; r < CH; r++) for (int c = 0; c < CW; c++) {
                float s = 0f;
                for (int k = -3; k <= 3; k++) { int cc = c + k < 0 ? 0 : c + k >= CW ? CW - 1 : c + k; s += GK[k + 3] * a[r * CW + cc]; }
                b[r * CW + c] = s;
            }
        }
        private static void blur7t(float[] a, float[] b) {      // down
            for (int r = 0; r < CH; r++) for (int c = 0; c < CW; c++) {
                float s = 0f;
                for (int k = -3; k <= 3; k++) { int rr = r + k < 0 ? 0 : r + k >= CH ? CH - 1 : r + k; s += GK[k + 3] * a[rr * CW + c]; }
                b[r * CW + c] = s;
            }
        }
        private static void blur5(float[] a, float[] b) {
            for (int r = 0; r < CH; r++) for (int c = 0; c < CW; c++) {
                int c0 = Math.max(0, c - 2), c1 = Math.max(0, c - 1), c3 = Math.min(CW - 1, c + 1), c4 = Math.min(CW - 1, c + 2), o = r * CW;
                b[o + c] = (a[o + c0] + 4f * a[o + c1] + 6f * a[o + c] + 4f * a[o + c3] + a[o + c4]) / 16f;
            }
        }
        private static void blur5t(float[] a, float[] b) {
            for (int r = 0; r < CH; r++) for (int c = 0; c < CW; c++) {
                int r0 = Math.max(0, r - 2), r1 = Math.max(0, r - 1), r3 = Math.min(CH - 1, r + 1), r4 = Math.min(CH - 1, r + 2);
                b[r * CW + c] = (a[r0 * CW + c] + 4f * a[r1 * CW + c] + 6f * a[r * CW + c] + 4f * a[r3 * CW + c] + a[r4 * CW + c]) / 16f;
            }
        }
    }
    volatile boolean big;                                  // the big sky is open (set by GridView): the shapes may slowly change
    private float tau;                                     // how far the warp has crept
    private long tauAt;
    private Maker maker;
    private Bitmap cur, nxt;                               // the picture on screen and the one fading in
    private volatile Bitmap pend;                          // a finished picture waiting for the drawing thread
    private volatile float pendS;
    private float curS, nxtS, fadeFrom;
    private long fadeAt, lastReq;
    private volatile boolean busy;
    private final float[] asked4 = new float[6];           // what the last picture was asked for: h, cover, wet, lx, shift, tau
    private boolean askedOnce;

    private void request(final float h, final float cover, final float wet, final float lx, final float shift, final float tau0) {
        busy = true; lastReq = SystemClock.uptimeMillis();
        asked4[0] = h; asked4[1] = cover; asked4[2] = wet; asked4[3] = lx; asked4[4] = shift; asked4[5] = tau0; askedOnce = true;
        if (off == null) { android.os.HandlerThread t = new android.os.HandlerThread("skies", android.os.Process.THREAD_PRIORITY_BACKGROUND); t.start(); off = new android.os.Handler(t.getLooper()); }
        off.post(new Runnable() { @Override public void run() {
            try {
                long t0 = TIME ? SystemClock.elapsedRealtime() : 0L;
                if (maker == null) maker = new Maker();
                maker.make(h, cover, wet, lx, shift, tau0);
                Bitmap b = Bitmap.createBitmap(CW, CH, Bitmap.Config.ARGB_8888);
                b.setPixels(maker.out, 0, CW, 0, 0, CW, CH);
                if (TIME) android.util.Log.w("skies", "clouds made in " + (SystemClock.elapsedRealtime() - t0) + " ms");
                pendS = shift; pend = b;
            } catch (Throwable t) { }
            busy = false; rev++; v.postInvalidate();
        } });
    }
    private void cloudAt(Canvas g, Bitmap b, float s0, float sNow, int alpha, android.graphics.PorterDuff.Mode mode) {
        float left = -MARGIN + (s0 - sNow);
        box.set(left, 0f, left + CW * CS, CH * CS);
        sp.setColorFilter(null); sp.setAlpha(alpha);
        sp.setXfermode(mode == null ? null : new PorterDuffXfermode(mode));
        g.drawBitmap(b, null, box, sp);
        sp.setXfermode(null);
    }
    private void drawPaint(Canvas g, float h, float cloud, float rain, float a, float lx, float shift, float line) {
        a *= soft((h + 8f) / 7f);
        if (a <= 0.004f) return;
        long ms = SystemClock.uptimeMillis();
        float[] t = {h, cloud, soft(rain / 0.7f), lx, shift};
        boolean moving = glide(t, ms);
        lastAt = ms;
        // the warp creeps on only while the big sky is open
        if (big) { if (tauAt != 0L) tau += Math.min(0.25f, (ms - tauAt) / 1000f) * 0.012f; tauAt = ms; } else tauAt = 0L;
        boolean same = built != null && Math.abs(built[0] - now[0]) < 0.004f && Math.abs(built[1] - now[1]) < 0.004f && Math.abs(built[2] - now[2]) < 0.004f
                && Math.abs(built[3] - now[3]) < 0.2f && Math.abs(builtTau - tau) < 0.006f;
        if (!same || made == null) {
            long t0 = TIME ? SystemClock.elapsedRealtimeNanos() : 0L;
            paintFill(px, now[0], now[1], now[2], now[3], tau);
            if (TIME) android.util.Log.w("skies", "gradient " + (SystemClock.elapsedRealtimeNanos() - t0) / 1000 + " us");
            if (made == null || made.getWidth() != QW) made = Bitmap.createBitmap(QW, QH, Bitmap.Config.ARGB_8888);
            made.setPixels(px, 0, QW, 0, 0, QW, QH);
            if (built == null) built = new float[5];
            System.arraycopy(now, 0, built, 0, 5); builtTau = tau;
            rev++;
        }
        // is a new picture of cloud wanted? (by where the light is going, not where it is now)
        boolean hard = !askedOnce || Math.abs(t[0] - asked4[0]) > 0.3f || Math.abs(t[1] - asked4[1]) > 0.04f || Math.abs(t[2] - asked4[2]) > 0.04f
                || Math.abs(t[3] - asked4[3]) > 25f || Math.abs(t[4] - asked4[4]) > 120f;
        boolean slow = big && Math.abs(tau - asked4[5]) > 0.025f;
        if (!busy && pend == null && nxt == null && (hard || slow) && ms - lastReq > (hard ? 500L : 2200L)) request(t[0], t[1], t[2], t[3], t[4], tau);
        Bitmap pd = pend;
        if (nxt == null && pd != null) { nxt = pd; nxtS = pendS; pend = null; fadeAt = ms; }
        float u = 1f;
        if (nxt != null) {
            u = soft((ms - fadeAt) / (big ? 2200f : 1500f));
            if (u >= 1f) { cur = nxt; curS = nxtS; nxt = null; }
            else { moving = true; rev++; }
        }
        float hh = now[0], cover = now[1], wet = now[2], sx = now[3], sh0 = now[4];
        float oy = line - HIGH;
        int sv = a < 0.995f ? g.saveLayerAlpha(0f, oy, 1920f, line, Math.round(255f * a)) : g.save();
        g.clipRect(0f, oy, 1920f, line); g.translate(0f, oy);
        sp.setColorFilter(null); sp.setAlpha(255);
        box.set(0f, 0f, 1920f, HIGH);
        g.drawBitmap(made, null, box, sp);
        if (nxt == null) { if (cur != null) cloudAt(g, cur, curS, sh0, 255, null); }
        else if (cur == null) cloudAt(g, nxt, nxtS, sh0, Math.round(255f * u), null);
        else {          // an exact blend of the two pictures: the old one fading out, the new one added in, so no cloud ever blooms or pops
            int s2 = g.saveLayer(0f, 0f, 1920f, HIGH, null);
            cloudAt(g, cur, curS, sh0, Math.round(255f * (1f - u)), null);
            cloudAt(g, nxt, nxtS, sh0, Math.round(255f * u), PorterDuff.Mode.ADD);
            g.restoreToCount(s2);
        }
        // a storm: a slit of amber under the lid at low sun, the top of it darker
        if (wet > 0.3f && hh < 9f) {
            float amp = 0.55f * wet * unit((9f - hh) / 6f);
            int[] cs = new int[6]; float[] ps = new float[6];
            for (int i = 0; i < 6; i++) { ps[i] = i / 5f; cs[i] = Math.round(255f * amp * (float) Math.exp(-Math.pow(ps[i] * 1.8f, 2.0))) << 24 | 0xFF9E47; }
            gp.setShader(new android.graphics.RadialGradient(0f, 0f, 1f, cs, ps, Shader.TileMode.CLAMP));
            gp.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
            g.save(); g.translate(sx, HIGH - 14f); g.scale(900f, 30f); g.drawCircle(0f, 0f, 1f, gp); g.restore();
            gp.setShader(null); gp.setXfermode(null);
            gp.setShader(new LinearGradient(0f, 0f, 0f, HIGH, Math.round(255f * 0.18f * wet) << 24, 0, Shader.TileMode.CLAMP));
            g.drawRect(0f, 0f, 1920f, HIGH, gp);
            gp.setShader(null);
        }
        g.restoreToCount(sv);
        if (moving) v.postInvalidateOnAnimation();
    }
    private float builtTau;

    /**
     * The sky behind everything. h: the sun's height in degrees; cloud 0 to 1; rain in mm an hour; a: how strongly; lx: where the light
     * stands on the screen; shift: how far the sky has drifted; line: where the ground begins.
     */
    void draw(Canvas g, float h, float cloud, float rain, float a, float lx, float shift, float line) {
        if (ON) drawPhotos(g, h, cloud, rain, a, lx, shift, line);
        else if (PROC) { if (PAINT) drawPaint(g, h, cloud, rain, a, lx, shift, line); else drawMade(g, h, cloud, rain, a, lx, shift, line); }
    }

    /*
     * Rain. None of the photographs has any in it, so this is the one part that is drawn, and kept quiet: fine slanting threads at two
     * distances, and the far air going pale. Drizzle is mostly pale air, with short slow specks. Fixed places, so no list is made in a drawing.
     */
    private static final int N = 110;
    private final float[] line4 = new float[N * 4];
    private final Paint thread = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mist = new Paint(Paint.DITHER_FLAG);
    private float mistAt = -1f;
    void rain(Canvas g, float mm, float a, float line, float lean, long now, float dayLight) {
        float heavy = soft((mm - 0.25f) / 2.2f), any = soft(mm / 0.12f) * a;
        if (any <= 0.01f) return;
        if (mistAt != line) {
            mistAt = line;
            mist.setShader(new LinearGradient(0f, line - 260f, 0f, line + 40f, new int[] {0x00B9C4C8, 0x70B9C4C8, 0xA8B9C4C8, 0x00B9C4C8}, new float[] {0f, 0.6f, 0.86f, 1f}, Shader.TileMode.CLAMP));
        }
        mist.setAlpha(Math.round(255f * any * (0.62f - 0.2f * heavy) * (0.25f + 0.75f * dayLight)));
        g.drawRect(0f, line - 260f, 1920f, line + 40f, mist);
        float s = now % 1000000L / 1000f;
        for (int far = 1; far >= 0; far--) {
            int n = Math.round((far == 1 ? N : N * 0.45f) * (0.45f + 0.55f * heavy));
            float fall = (far == 1 ? 330f : 620f) * (0.45f + 0.9f * heavy), len = (far == 1 ? 14f : 30f) * (0.4f + 1.2f * heavy), high = line + 40f;
            for (int i = 0; i < n; i++) {
                float u = i * 0.6180340f + far * 0.31f, w = i * 0.7548777f; u -= (int) u; w -= (int) w;
                float y = (w * (high + 80f) + s * fall * (0.85f + 0.3f * u)) % (high + 80f) - 60f, x = u * 2120f - 100f + lean * (y - 200f);
                float l = len * (0.7f + 0.6f * w); int q = i * 4;
                line4[q] = x; line4[q + 1] = y; line4[q + 2] = x + lean * l; line4[q + 3] = y + l;
            }
            thread.setStrokeWidth(far == 1 ? 1.2f : 1.8f);
            thread.setColor(0xFFDCE6EA); thread.setAlpha(Math.round(any * (far == 1 ? 46f : 62f) * (0.35f + 0.65f * dayLight)));
            g.save(); g.clipRect(0f, 0f, 1920f, line); g.drawLines(line4, 0, n * 4, thread); g.restore();
        }
    }
}
