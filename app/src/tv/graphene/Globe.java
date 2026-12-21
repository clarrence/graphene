package tv.graphene;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

/**
 * The real Earth (Laurie, 18 Dec 2026: "a realistic globe with weather systems present and more realistic twinkling cities").
 *
 * Three maps baked on the Mac by tools/bake_globe.py from NASA Earth Observatory imagery (Blue Marble, Black Marble): the day, the lights
 * at night, and clouds. The clouds on the map are imagined (where clouds usually are); over the 15 cities they are made real from the
 * weather asked for them: thick where it is overcast or raining, cleared where it is clear.
 *
 * Drawn with the processor, a pixel at a time, into a small picture that is stretched onto the screen. We look down from a fixed
 * latitude, so where every pixel falls on the map is worked out once (row, and column before turning); each picture after that is
 * table look-ups and a little sum. A new picture only when the globe has turned a column, the clouds have moved, or the lights twinkle.
 */
final class Globe {
    static final int TW = 1024, TH = 512, S = 440;      // map size; picture size (stretched to the globe on screen)
    static final float LAT0 = 22f;                      // we look down from 22° north
    private int[] day; private byte[] night, cloud0, cloud;
    private volatile boolean ready, loading;
    private final float[] cos = new float[TW];
    // per pixel of the picture that is on the globe
    private int count; private int[] at, row, col; private float[] sinLat, cosLat, rim;
    private final Bitmap pic = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
    private final int[] px = new int[S * S];
    private final float[] tw = new float[16];
    private int litN = -1; private int[] litAt = new int[8192], litBase = new int[8192]; private float[] litK = new float[8192]; private byte[] litG = new byte[8192];      // the lit pixels of the last picture
    private long cloudsFor = -1L;

    Globe() { for (int i = 0; i < TW; i++) cos[i] = (float) Math.cos(2 * Math.PI * i / TW); }
    /** Where each pixel of the picture falls on the map (on the loading thread: about 150,000 pixels of trigonometry). */
    private void tables() {
        int n = 0; int[] a = new int[S * S], r = new int[S * S], c = new int[S * S]; float[] sl = new float[S * S], cl = new float[S * S], rm = new float[S * S];
        double l0 = Math.toRadians(LAT0), s0 = Math.sin(l0), c0 = Math.cos(l0);
        for (int j = 0; j < S; j++) for (int i = 0; i < S; i++) {
            double u = (i + 0.5) / S * 2 - 1, v = 1 - (j + 0.5) / S * 2, rr = u * u + v * v;
            if (rr > 1) continue;
            double z = Math.sqrt(1 - rr);
            double x = z * c0 - v * s0, y = u, zz = z * s0 + v * c0;       // the point on the Earth, before turning
            double lat = Math.asin(Math.max(-1, Math.min(1, zz))), lon = Math.atan2(y, x);
            a[n] = j * S + i;
            r[n] = Math.min(TH - 1, Math.max(0, (int) ((0.5 - lat / Math.PI) * TH)));
            c[n] = (int) Math.floor(lon / (2 * Math.PI) * TW);
            sl[n] = (float) Math.sin(lat); cl[n] = (float) Math.cos(lat); rm[n] = (float) z;
            n++;
        }
        count = n; at = a; row = r; col = c; sinLat = sl; cosLat = cl; rim = rm;
    }

    boolean ready() { return ready; }
    /** Let the maps go once the world is closed (about 9 MB); the next visit loads them again, about a second, on its own thread. */
    void free() { if (loading) return; litN = -1; keyLon = Float.NaN; ready = false; day = null; night = cloud0 = cloud = null; at = row = col = null; sinLat = cosLat = rim = null; cloudsFor = -1L; }
    /** Read the three maps, off the drawing thread. */
    void load(final Context ctx) {
        if (ready || loading) return;
        loading = true;
        new Thread(new Runnable() { @Override public void run() {
            try {
                tables();
                int[] d = pixels(ctx, "globe_day"); int[] nl = pixels(ctx, "globe_night"); int[] cl = pixels(ctx, "globe_cloud");
                byte[] nb = new byte[TW * TH], cb = new byte[TW * TH];
                for (int i = 0; i < nb.length; i++) { nb[i] = (byte) (nl[i] & 255); cb[i] = (byte) (cl[i] & 255); }
                day = d; night = nb; cloud0 = cb; cloud = cb.clone(); ready = true;
            } catch (Throwable t) { /* no maps: the flat globe stays */ }
            loading = false;
        } }, "globe-maps").start();
    }
    private static int[] pixels(Context ctx, String name) throws java.io.IOException {
        int id = ctx.getResources().getIdentifier(name, "raw", ctx.getPackageName());
        BitmapFactory.Options o = new BitmapFactory.Options(); o.inPreferredConfig = Bitmap.Config.ARGB_8888; o.inScaled = false;
        Bitmap b;
        try (java.io.InputStream in = ctx.getResources().openRawResource(id)) { b = BitmapFactory.decodeStream(in, null, o); }
        int[] p = new int[TW * TH]; b.getPixels(p, 0, TW, 0, 0, TW, TH); b.recycle();
        return p;
    }

    /** Make the clouds over the cities real: thicker where it is cloudy or wet, cleared where it is clear. When new weather arrives. */
    void realClouds(float[] lat, float[] lon, int[] code, long stamp) {
        if (!ready || stamp == cloudsFor) return;
        cloudsFor = stamp;
        byte[] c = cloud0.clone();
        for (int k = 0; k < lat.length; k++) {
            int w = code[k]; if (w < 0) continue;
            float want = w <= 1 ? 0.05f : w == 2 ? 0.45f : w == 3 ? 0.9f : w >= 45 && w <= 48 ? 0.7f : 0.95f;      // clear, some cloud, overcast, fog, rain and snow
            int cr = (int) ((0.5f - lat[k] / 180f) * TH), cc = (int) ((lon[k] + 180f) / 360f * TW), R = 22;
            float swirl = w >= 61 ? 1f : 0f;      // wet weather comes in a swirl
            for (int dy = -R; dy <= R; dy++) {
                int y = cr + dy; if (y < 0 || y >= TH) continue;
                for (int dx = -R * 2; dx <= R * 2; dx++) {
                    float d = (float) Math.hypot(dx * 0.5f, dy) / R; if (d >= 1f) continue;
                    int x = (cc + dx + TW) % TW, i = y * TW + x;
                    float f = (1f - d * d) * (1f - d * d), old = (c[i] & 255) / 255f;
                    // crisp, not a soft blob: borrow the shapes of the base clouds from elsewhere on the map and let the weather decide how
                    // much of them shows (overcast: nearly all, with gaps; clear: none). Wet weather adds a swirl.
                    float det = (cloud0[y * TW + (x + 397) % TW] & 255) / 214f + (swirl > 0f ? 0.25f * (float) Math.sin(Math.atan2(dy, dx * 0.5f) * 2 + d * 9f) : 0f);
                    float m = (det + want * 1.4f - 0.75f) * 2.6f; m = m <= 0f ? 0f : m >= 1f ? 0.84f : 0.84f * m * m * (3f - 2f * m);
                    float nv = old + (m - old) * f;
                    c[i] = (byte) Math.max(0, Math.min(255, Math.round(nv * 255f)));
                }
            }
        }
        cloud = c; keyLon = Float.NaN;      // new weather: the whole picture again (a twinkle alone would only redo the lights)
    }

    private float keyLon = Float.NaN, keySun = Float.NaN, keyCloud = Float.NaN; private int keyTw = -1;
    /**
     * The picture of the Earth: centred on longitude lon0, lit by the sun overhead at (dec, sunLon), clouds carried east by cloudLon degrees,
     * the lights at twinkle step tick. Null until the maps are read. Draws only when something has moved.
     */
    Bitmap picture(float lon0, float dec, float sunLon, float cloudLon, int tick) {
        if (!ready) return null;
        int shift = Math.round((lon0 + 180f) / 360f * TW), cs = Math.round(cloudLon / 360f * TW);
        float sk = dec * 1000f + sunLon;
        if (shift == keyLon && sk == keySun && cs == keyCloud && tick == keyTw) return pic;
        boolean onlyLights = shift == keyLon && sk == keySun && cs == keyCloud && litN >= 0;
        keyLon = shift; keySun = sk; keyCloud = cs; keyTw = tick;
        for (int k = 0; k < 16; k++) tw[k] = 0.72f + 0.28f * (float) Math.sin(tick * 0.9f + k * 2.39f);
        if (onlyLights) {      // only the twinkle has moved: just the lit pixels, a few thousand, not the whole Earth (19 Dec 2026, note 7)
            int[] p = px;
            for (int q = 0; q < litN; q++) {
                int b = litBase[q]; float L = litK[q] * tw[litG[q]];
                int ri = (int) ((b >> 16 & 255) + 255f * L), gi = (int) ((b >> 8 & 255) + 190f * L), bi = (int) ((b & 255) + 110f * L);
                p[litAt[q]] = 0xFF000000 | (ri > 255 ? 255 : ri) << 16 | (gi > 255 ? 255 : gi) << 8 | (bi > 255 ? 255 : bi);
            }
            pic.setPixels(p, 0, S, 0, 0, S, S);
            return pic;
        }
        litN = 0;
        float sd = (float) Math.sin(Math.toRadians(dec)), cd = (float) Math.cos(Math.toRadians(dec));
        int sunCol = Math.round((sunLon + 180f) / 360f * TW);
        int[] dy = day; byte[] nt = night, cl = cloud; int[] p = px;
        for (int n = 0; n < count; n++) {
            int c = (col[n] + shift) & (TW - 1), r = row[n], ti = r * TW + c;
            float d = sinLat[n] * sd + cosLat[n] * cd * cos[(c - sunCol) & (TW - 1)];      // the sun's height there: above 0 is day
            float dl = (d + 0.09f) / 0.26f; dl = dl <= 0f ? 0f : dl >= 1f ? 1f : dl * dl * (3f - 2f * dl);      // a wide soft dusk
            int base = dy[ti];
            float lit = 0.07f + 0.93f * dl, z = rim[n];
            float rr = (base >> 16 & 255) * lit, gg = (base >> 8 & 255) * lit, bb = (base & 255) * lit;
            bb += 10f * (1f - dl); gg += 3f * (1f - dl);      // the night side is not black: a little blue earthshine
            float k = (cl[r * TW + ((c - cs) & (TW - 1))] & 255) / 255f * 0.82f;      // never a full white-out (Laurie: "less blown out")
            float cw = 238f * (0.3f + 0.7f * dl);      // clouds at night, faintly moonlit
            rr += (cw - rr) * k; gg += (cw - gg) * k; bb += (cw * 1.04f + 6f - bb) * k;
            if (d > -0.16f && d < 0.07f) {      // the dusk band, wide and soft, in the sky study's twilight hues (design studio colour pass, 19 Dec 2026; tints are guesses)
                int q = (int) ((d + 0.16f) / 0.23f * (DUSK.length - 1)); int tc = DUSK[q]; float ta = (tc >>> 24) / 255f;
                rr += ((tc >> 16 & 255) - rr) * ta; gg += ((tc >> 8 & 255) - gg) * ta; bb += ((tc & 255) - bb) * ta;
            }
            float L = (nt[ti] & 255) / 255f; int grp = (ti * 7 + (ti >> 4)) & 15;
            if (L > 0f && dl < 1f) { float nl = 1f - dl; L *= nl * nl * (1f - 0.75f * k) * 1.35f; } else L = 0f;      // the city lights, before their twinkle
            float tm = d > -0.14f && d < 0.1f ? 1f - Math.abs(d) / 0.14f : 0f;      // the edge of the day is warm, just a breath of it
            if (tm > 0f) { tm *= tm * dl; rr += 40f * tm * (1f - k); gg += 14f * tm * (1f - k); }      // only on the lit side of the line: no dark seam
            float limb = 0.62f + 0.38f * (float) Math.sqrt(z), air = (1f - z); air = air * air * air * dl;      // the edge darkens; the air shows blue at the rim on the day side
            rr = rr * limb + 70f * air; gg = gg * limb + 120f * air; bb = bb * limb + 220f * air;
            if (L > 0f) {      // kept, so a twinkle can redo just this pixel: the lights are added after the limb, which is the same sum
                L *= limb;
                if (litN == litAt.length) { int m2 = litN * 2; litAt = java.util.Arrays.copyOf(litAt, m2); litBase = java.util.Arrays.copyOf(litBase, m2); litK = java.util.Arrays.copyOf(litK, m2); litG = java.util.Arrays.copyOf(litG, m2); }
                litAt[litN] = at[n]; litBase[litN] = (rr > 255f ? 255 : (int) rr) << 16 | (gg > 255f ? 255 : (int) gg) << 8 | (bb > 255f ? 255 : (int) bb); litK[litN] = L; litG[litN] = (byte) grp; litN++;
                float tl = L * tw[grp]; rr += 255f * tl; gg += 190f * tl; bb += 110f * tl;
            }
            int ri = rr > 255f ? 255 : (int) rr, gi = gg > 255f ? 255 : (int) gg, bi = bb > 255f ? 255 : (int) bb;
            p[at[n]] = 0xFF000000 | ri << 16 | gi << 8 | bi;
        }
        pic.setPixels(p, 0, S, 0, 0, S, S);
        return pic;
    }

    // sun at -9 to +4 degrees: violet in the deep, plum, then a warm breath; alpha in the top byte, fading to nothing at both ends
    private static final int[] DUSK = mkDusk();
    private static int[] mkDusk() {
        float[] el = {-9.2f, -6f, -3f, 0f, 3f, 4.1f}; int[] c = {0x1C1629, 0x1C1629, 0x3A2F55, 0x7A4F6A, 0xC77A55, 0xC77A55}; float[] al = {0f, 0.30f, 0.34f, 0.26f, 0.10f, 0f};
        int[] o = new int[48];
        for (int k = 0; k < 48; k++) {
            float d = -0.16f + 0.23f * k / 47f, e = (float) Math.toDegrees(Math.asin(d)); int j = 0; while (j < el.length - 2 && e > el[j + 1]) j++;
            float u = Math.max(0f, Math.min(1f, (e - el[j]) / (el[j + 1] - el[j]))), a = al[j] + (al[j + 1] - al[j]) * u;
            int c0 = c[j], c1 = c[j + 1]; int r = (int) ((c0 >> 16 & 255) + ((c1 >> 16 & 255) - (c0 >> 16 & 255)) * u), gg = (int) ((c0 >> 8 & 255) + ((c1 >> 8 & 255) - (c0 >> 8 & 255)) * u), b = (int) ((c0 & 255) + ((c1 & 255) - (c0 & 255)) * u);
            o[k] = Math.round(Math.max(0f, a) * 255f) << 24 | r << 16 | gg << 8 | b;
        }
        return o;
    }
    /** Where a place falls on the picture, -1..1 across and down, with z (above 0 is the near side). */
    static void place(float lat, float lon, float lon0, float[] o) {
        double la = Math.toRadians(lat), lo = Math.toRadians(lon - lon0), l0 = Math.toRadians(LAT0);
        o[2] = (float) (Math.sin(l0) * Math.sin(la) + Math.cos(l0) * Math.cos(la) * Math.cos(lo));
        o[0] = (float) (Math.cos(la) * Math.sin(lo));
        o[1] = (float) -(Math.cos(l0) * Math.sin(la) - Math.sin(l0) * Math.cos(la) * Math.cos(lo));
    }
}
