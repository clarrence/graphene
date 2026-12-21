package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Dust in the light, and thin mist on the ground (Laurie, 17 Dec 2026, spoken: "exaggerate the notion of depth and atmosphere with
 * multi-tiered, subtle effects such as dust motes ... as cheaply as possible").
 * Three depths. The far dust is small and slow, the near dust large, soft and quicker, and each depth slides by its own amount as
 * the choice moves along the couch. The dust has no light of its own: it shows near the sun or the moon, and goes dark inside a person's shadow.
 * Light comes down in shafts, and the dust shows only while it is crossing one (Laurie, 17 Dec 2026, twice): it flares, turns, and is gone again.
 * It all lies behind the people, never on them. A key press stirs it; it slows over some seconds and hangs still, and then nothing is drawn.
 * One small round picture drawn many times, which the graphics chip takes in one go. The mist is worked out very small (120 by 42),
 * a dozen times a second while it moves, and laid down large once. Nothing is made while drawing.
 */
final class Motes {
    static final boolean ON = true;
    private static final int N = 160, FAR = 90;           // 90 far, 70 in the middle; the near ones are the front's
    private static final float STIR = 45000f, SETTLE = 30000f;         // full drift, then slowing to nothing, in ms
    private static final float[] SLIDE = {5f, 15f, 36f};             // how far each depth moves for one step along the couch
    private final float[] x = new float[N], y = new float[N], r = new float[N], s = new float[N];
    private final Paint dot = new Paint(Paint.FILTER_BITMAP_FLAG), fog = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final RectF at = new RectF();
    private final Bitmap round = Bitmap.createBitmap(32, 32, Bitmap.Config.ALPHA_8);
    private static final int MW = 120, MH = 42, MK = 16;
    private final float[] lump = new float[256 * 32];
    private final byte[] f = new byte[MW * MH];
    private final java.nio.ByteBuffer fb = java.nio.ByteBuffer.wrap(f);
    private final Bitmap mist = Bitmap.createBitmap(MW, MH, Bitmap.Config.ALPHA_8);
    private float bakedGone = -1e9f, bakedSide, bakedX, bakedY, bakedFloor;
    private static final int F = 84;                                 // in front of everything: 72 bright specks, 12 orbs
    private static int kind(int i) { return i < 72 ? 0 : 1; }
    private final float[] fx = new float[F], fy = new float[F], fr = new float[F], fs = new float[F];
    private final Bitmap orb = Bitmap.createBitmap(64, 64, Bitmap.Config.ALPHA_8);
    /*
     * One light out of focus, and only as the view opens onto the sky (Laurie, 17 Dec 2026, of the many small ones: "turn them off ... just keep one better one
     * that appears only when we transition to viewing the now"). It is light and not a thing: it is added to what is behind it. The hole in a real lens has nine
     * blades, bent so that it is neither a circle nor a polygon; its blur is fullest toward the light, and its soft edge parts into colours.
     */
    private static final int G = 192;
    private volatile Bitmap glass;
    private static float unit01(float v) { return v < 0f ? 0f : v > 1f ? 1f : v; }
    private static Bitmap grind() {
        int[] px = new int[G * G];
        float[] off = {-2.6f, 0f, 2.6f};
        for (int y = 0; y < G; y++) for (int x = 0; x < G; x++) {
            float u = (x + 0.5f) / G * 2f - 1f, v = (y + 0.5f) / G * 2f - 1f, d = (float) Math.hypot(u, v), an = (float) Math.atan2(v, u) + 0.2f, step = 0.69813f;
            float in = an - step * (float) Math.floor(an / step) - step / 2f, flat = 0.9397f / (float) Math.cos(in), edge = 0.94f * (0.7f + 0.3f * flat);       // nine blades, most of the way to round
            int o = 0;
            for (int c = 0; c < 3; c++) {
                float e = (edge - d) * G / 2f + off[c] * -1f, body = ease(e / 30f), rim = (float) Math.exp(-(e - 22f) * (e - 22f) / 260f);
                float warm = c == 0 ? 1f : c == 1 ? 0.72f - 0.1f * v : 0.5f + 0.28f * v;
                float lit = 1f - unit01(((float) Math.hypot(u + 0.1f, v + 0.75f)) / 1.75f), a = warm * body * (0.10f + 0.42f * lit * lit + 0.11f * rim * (0.35f + 0.65f * lit));       // fullest on the side the light is on, nearly nothing on the other
                o = o << 8 | Math.min(255, Math.round(255f * a));
            }
            px[y * G + x] = 0xFF000000 | o;
        }
        return Bitmap.createBitmap(px, G, G, Bitmap.Config.ARGB_8888);
    }
    private final Paint add = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    { add.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.ADD)); }
    /** u: 0 to 1 through its one life. It leaves the light, swells as it crosses the middle of the lens and is gone before it arrives. */
    void lens(Canvas g, float lx, float ly, float light, float u) {
        Bitmap b = glass;
        if (b == null || u <= 0f || u >= 1f) return;
        float go = ease(u), R = 70f + 230f * go, mx = lx + (960f + (960f - lx) * 0.55f + (lx > 960f ? -260f : 260f) - lx) * go, my = ly + (760f - ly) * go;
        add.setAlpha(Math.round(215f * (0.5f + 0.5f * Math.min(1f, light)) * ease(u / 0.3f) * ease((1f - u) / 0.6f)));
        g.save(); g.rotate(24f * u, mx, my);
        at.set(mx - R, my - R, mx + R, my + R);
        g.drawBitmap(b, null, at, add);
        g.restore();
    }
    private int top, high;                                           // where the ground begins, and how far down it goes
    private long stirred = -100000L, was;
    private float t = 40f, gone, side;                                     // the dust's own clock in seconds, and where the couch has slid to
    float pace;                                                      // 1 drifting, 0 still
    boolean moving;                                                  // another drawing is wanted

    Motes(int top) {
        this.top = top; high = 1080 - top;
        java.util.Random any = new java.util.Random(17);
        for (int i = 0; i < N; i++) {
            int d = deep(i);
            x[i] = any.nextFloat() * 2000f; s[i] = any.nextFloat() * 6.283f;
            y[i] = (d == 0 ? 0.04f + 0.5f * any.nextFloat() : d == 1 ? 0.1f + 0.7f * any.nextFloat() : 0.2f + 0.7f * any.nextFloat());
            r[i] = d == 0 ? 2.4f + 1.2f * any.nextFloat() : 4.2f + 2.6f * any.nextFloat();
        }
        byte[] a = new byte[32 * 32];
        for (int k = 0; k < a.length; k++) {
            float u = 1f - (float) Math.hypot(k % 32 - 15.5, k / 32 - 15.5) / 15f;
            a[k] = (byte) (u <= 0f ? 0 : Math.round(255f * ease(u)));
        }
        round.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(a));
        // The mist: slow lumps that meet at the ends, thick in the middle of its height and nothing at its edges.
        Thread grind = new Thread("lens") { @Override public void run() { glass = grind(); } };
        grind.setPriority(Thread.MIN_PRIORITY); grind.start();
        byte[] q = new byte[64 * 64];
        for (int k = 0; k < q.length; k++) {      // an orb: a bright heart in a wide soft halo
            float u = 1f - (float) Math.hypot(k % 64 - 31.5, k / 64 - 31.5) / 31f;
            q[k] = (byte) Math.round(255f * (0.34f * ease(u) * ease(u) + 0.66f * ease((u - 0.72f) / 0.2f)));
        }
        orb.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(q));
        for (int i = 0; i < F; i++) {
            int kind = kind(i);
            fx[i] = any.nextFloat(); fy[i] = any.nextFloat(); fs[i] = any.nextFloat() * 6.283f;
            fr[i] = kind == 0 ? 4f + 5f * any.nextFloat() : 15f + 16f * any.nextFloat();
        }
        for (int k = 0; k < lump.length; k++) {
            double u = k % 256 / 256.0 * 2 * Math.PI, v = k / 256 / 31.0;
            lump[k] = (float) (Math.max(0, Math.min(1, 0.5 + 0.2 * Math.sin(2 * u + 3 * v) + 0.17 * Math.sin(3 * u - 4 * v + 1) + 0.13 * Math.sin(7 * u + 5 * v + 2))) * Math.pow(Math.sin(Math.PI * v), 1.6));
        }
    }
    private static int deep(int i) { return i < FAR ? 0 : 1; }
    /*
     * The shafts: how much light goes out from the sun or moon in each direction, from 0 to half a turn (right, down, left). Made once a drawing while
     * they move; they swing very slowly against one another, as gaps in cloud do.
     */
    private final float[] shaft = new float[257];
    private boolean beams;
    private void shafts() {
        for (int i = 0; i <= 256; i++) {
            float a = i / 256f * 3.14159f;
            float v = 0.50f + 0.30f * (float) Math.sin(9f * a + 1f) + 0.24f * (float) Math.sin(15f * a + 2.6f) + 0.14f * (float) Math.sin(27f * a);      // still: the sun casts them, so they move only when it does (Laurie, 19 Dec 2026)
            shaft[i] = ease((v - 0.46f) / 0.38f);
        }
    }
    private float shaftAt(float dx, float dy) {
        float a = (float) Math.atan2(Math.max(0f, dy), dx) / 3.14159f * 256f; int i = Math.min(255, (int) a);
        return shaft[i] + (shaft[i + 1] - shaft[i]) * (a - i);
    }
    private static float ease(float u) { u = Math.max(0f, Math.min(1f, u)); return u * u * (3f - 2f * u); }

    void stir(long n) { stirred = n; }
    /** A key sends a breath of air along the couch: the dust goes with it, and slows. */
    void puff(float way) { kick = way * 2.6f; }
    private float kick, rose;
    void place(int from) { if (top != from) { top = from; high = 1080 - from; bakedGone = -1e9f; } }

    /** Once a drawing, before the mist: moves the dust's own clock on. want is which person is chosen, counted from the middle of the couch. */
    void tick(long n, float want, float wind) {
        float dt = was == 0L ? 0f : Math.min(100f, n - was);
        if (was == 0L) side = want;
        long was0 = was; was = n;
        pace = 1f - ease((n - stirred - STIR) / SETTLE);
        t += pace * dt / 1000f;
        gone = (gone + (wind * pace + kick) * dt / 1000f) % 1000000f; kick *= (float) Math.exp(-dt / 700f); if (Math.abs(kick) < 0.02f) kick = 0f;
        rose = (rose + pace * dt / 1000f) % 1000000f;          // warm air lifts it, wind or no wind         // how far the wind has carried it: added up, so a new reading never makes it jump
        float dtr = was0 == 0L ? 0f : Math.min(100000f, n - was0);      // the light's ease runs on real time, so it never creeps between far-apart drawings
        side += (want - side) * (1f - (float) Math.exp(-dtr / 420f));
        if (Math.abs(want - side) < 0.004f) side = want;
        moving = pace > 0.004f || side != want || kick != 0f;
        if (moving || !beams) { beams = true; shafts(); }
    }

    /** Two depths of mist, under the light and the shadows; it glows near the light and thins away from it. */
    void mist(int ink, float lx, float ly, float much, float floor) {
        fogInk = ink; fogMuch = much;
        if (much <= 0.01f) return;
        if (Math.abs(side - bakedSide) > 0.02f || Math.abs(lx - bakedX) + Math.abs(ly - bakedY) > 4f || Math.abs(floor - bakedFloor) > 0.03f) {
            bakedGone = gone; bakedSide = side; bakedX = lx; bakedY = ly; bakedFloor = floor;
            float my = high / (float) MH;
            for (int j = 0; j < MH; j++) for (int i = 0; i < MW; i++) {
                float px = (i + 0.5f) * MK, py = (j + 0.5f) * my, sum = 0f;
                for (int d = 0; d < 2; d++) {
                    float v = (py - (d == 0 ? -30f : 190f)) / (d == 0 ? 190f : 430f) * 31f;
                    if (v < 0f || v > 31f) continue;
                    float u = (px + side * SLIDE[d + 1]) / (d == 0 ? 7f : 11f);      // the mist no longer drifts with the wind: its light holds still
                    int u0 = (int) Math.floor(u), row = (int) v * 256;
                    float w = u - u0;
                    sum += (d == 0 ? 1f : 0.63f) * (lump[row + (u0 & 255)] * (1f - w) + lump[row + (u0 + 1 & 255)] * w);
                }
                float dx = (px - lx) / 1050f, dy = (py + top - ly) / 620f, near = Math.max(0f, 1f - (float) Math.sqrt(dx * dx + dy * dy));
                float beam = py + top - ly > 0f ? shaftAt(px - lx, py + top - ly) : 0.5f;
                f[j * MW + i] = (byte) Math.min(255, Math.round(255f * (sum * (0.05f + 0.6f * near * near) + (0.25f + 0.75f * sum) * 1.15f * beam * near + floor * ease((py - 250f) / 260f) * (0.5f + 0.34f * sum + 0.5f * beam) * (1f - 0.45f * Math.abs(px - 960f) / 960f))));
            }
            fb.rewind(); mist.copyPixelsFromBuffer(fb);
        }
    }
    private int fogInk;
    private float fogMuch;
    /** Into the small picture that the background is stretched from, k screen points to each of its own: a layer of its own over the whole screen cost the stick a third of its pictures. */
    void lay(Canvas small, float k) {
        if (fogMuch <= 0.01f) return;
        fog.setColor(fogInk); fog.setAlpha(Math.min(255, Math.round((64f + 66f * bakedFloor) * fogMuch)));
        at.set(0f, top / k, MW * MK / k, 1080f / k);
        small.drawBitmap(mist, null, at, fog);
    }

    /** The dust, after the shadows. shadow is their small picture, w across, k screen points to each of its own. */
    void dust(Canvas g, int ink, float lx, float ly, float light, byte[] shadow, int w, int k, float words) {
        if (light <= 0.01f) return;
        dot.setColor(ink);
        for (int i = 0; i < N; i++) {
            int d = deep(i);
            float go = d == 0 ? 15f : 34f, p = s[i], w0 = y[i] * high;
            // Its own drift, whatever the wind does: slow eddies as wide as a person, so neighbours turn together, and a lift that never stops.
            float u = x[i] + gone * go + (d == 0 ? 20f : 40f) * (float) Math.sin(t * 0.42f + w0 * 0.011f + d) + (6f + 0.4f * go) * (float) Math.sin(t * 0.9f + p) - side * SLIDE[d];
            u = u % 2020f; if (u < 0f) u += 2020f; u -= 50f;        // past each side by more than the largest, so each comes and goes unseen
            float v = (w0 - rose * (d == 0 ? 5f : 11f) * (0.5f + p / 6.283f)) % high; if (v < 0f) v += high;
            v += (d == 0 ? 14f : 26f) * (float) Math.sin(t * 0.37f + u * 0.008f) + 8f * (float) Math.sin(t * 1.1f + p * 3f);
            if (v < 4f || v > high - 4f) continue;
            float far = (float) Math.hypot((u - lx) * 0.8f, v + top - ly), a = 1f - far / 980f;
            if (a <= 0f) continue;
            a *= 0.5f + 0.5f * a;
            if (shadow != null) {
                int cx = Math.max(0, Math.min(w - 1, (int) (u / k))), cy = Math.min(shadow.length / w - 1, (int) (v / k));
                a *= 1f - 0.85f * (shadow[cy * w + cx] & 255) / 255f;
            }
            if (words > 0f) a *= 1f - words * 0.85f * ease(1f - (Math.abs(v - 372f) - 165f) / 50f) * ease(1f - (Math.abs(u - 960f) - 560f) / 120f);       // the sky view's words
            float beam = v + top > ly ? shaftAt(u - lx, v + top - ly) : 0.4f;
            a *= 0.12f + 1.2f * beam;       // seen in a shaft; between them, all but not there
            a *= ease((v - 30f) / 70f) * ease((high - v) / 160f);       // none just under the horizon, where it would pass for a star
            if (shadow != null && words < 0.5f) a *= 1f - 0.85f * ease(1f - (Math.abs(v - 318f) - 34f) / 34f);      // nearly none in the row of names, where it read as a full stop
            a *= 0.22f + 1.1f * glint(i, p);
            a *= light * (d == 0 ? 340f : 400f);
            if (a < 2f) continue;
            dot.setAlpha(Math.min(255, Math.round(a)));
            at.set(u - r[i], top + v - r[i], u + r[i], top + v + r[i]);
            g.drawBitmap(round, null, at, dot);
        }
    }

    /**
     * The nearest of all, in front of the people, the tiles and the words (Laurie, 17 Dec 2026: they "should drift visibly in front of our characters, in front
     * of our buttons"). Bright specks that flare in a shaft, and orbs that glow of themselves.
     */
    /** How deep in the family's shadow a point on the screen is, 0 to 1 (Laurie, 18 Dec 2026: the motes "should react to where they are"). */
    interface Shade { float at(float x, float y); }
    Shade shade;
    /** One in four, for the big sky (Laurie, 19 Dec 2026: "maybe the dust motes are greatly reduced on the big sky view"). */
    boolean thin;
    void front(Canvas g, int ink, float lx, float ly, float light) {
        light = 0.55f + 0.45f * Math.min(1f, light);
        int down = 1080 - top + 90;
        for (int i = 0; i < F; i++) {
            if (thin && (i & 3) != 0) continue;
            int k = kind(i);
            float p = fs[i], go = k == 0 ? 46f : 30f, R = fr[i], wide = 1920f + 2f * R + 20f;
            float u = (fx[i] * wide + gone * go + (k == 0 ? 60f : 44f) * (float) Math.sin(t * 0.4f + p) + (k == 0 ? 24f : 14f) * (float) Math.sin(t * 1.05f + p * 2.3f) - side * (k == 0 ? 30f : 44f)) % wide;
            if (u < 0f) u += wide; u -= R + 10f;
            float v = (fy[i] * down - rose * (k == 0 ? 17f : 12f) * (0.6f + p / 9f)) % down; if (v < 0f) v += down;
            v += (k == 0 ? 30f : 22f) * (float) Math.sin(t * 0.33f + p * 1.9f) + (k == 0 ? 12f : 5f) * (float) Math.sin(t * 1.3f + p);
            float edge = ease((v - 6f) / 80f) * ease((down - 20f - v) / 90f);      // it comes and goes softly at the horizon and the foot of the screen
            if (edge <= 0f) continue;
            float beam = v + top > ly ? shaftAt(u - lx, v + top - ly) : 0.4f, near = Math.max(0f, 1f - (float) Math.hypot(u - lx, v + top - ly) / 1300f), a;
            if (k == 0) { float w = glint(i, p); a = 560f * (0.10f + 0.90f * w) * (0.22f + 0.78f * beam) * (0.6f + 0.4f * near); R *= 0.75f + 0.55f * w; }
            else a = 250f * (0.6f + 0.4f * near) * (0.65f + 0.35f * (float) Math.sin(t * 0.8f + p * 3f));
            a *= light * edge;
            if (shade != null) { float sh = shade.at(u, top + v); if (sh > 0f) { a *= 1f - 0.82f * sh; if (k == 0) R *= 1f - 0.3f * sh; } }      // in their shadow the sun cannot reach a mote: it goes dull and small
            if (a < 2f) continue;
            dot.setColor(k == 0 && i % 3 != 0 ? ink : hue(ink, i % 4)); dot.setAlpha(Math.min(255, Math.round(a)));
            at.set(u - R, top + v - R, u + R, top + v + R);
            g.drawBitmap(k == 0 ? round : orb, null, at, dot);
        }
    }

    /** A mote is a flake, and it turns: dull for most of the way round, then for a moment its face meets the light. Each has its own pace. */
    private float glint(int i, float p) { float w = Math.max(0f, (float) Math.sin(t * (0.9f + 0.27f * (i % 7)) + p * 5f)); return w * w * w; }

    /** Colour parts a little: each is the light leaning to gold, to rose, to sea-green or to a pale blue. */
    private static int hue(int ink, int k) {
        int c = k == 0 ? 0xFFC66A : k == 1 ? 0xFF8FAE : k == 2 ? 0x7FE6D2 : 0x9FB4FF, o = 0xFF;
        for (int sh = 16; sh >= 0; sh -= 8) o = o << 8 | ((ink >> sh & 255) * 30 + (c >> sh & 255) * 70) / 100;
        return o;
    }
}
