package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.SweepGradient;
import android.graphics.Typeface;

/**
 * Opening an app, the long way (Laurie, 17 Dec 2026, spec 054 "the bonk"). The tile comes forward and stays; a rainbow road
 * rush; the screen cracks and everything hangs; the toad room's family flood the mainframe in layers; then they pop up inside
 * the tile and grandad bonks it with his wand; silver lines wake ("speak, friend, and enter") and the tile opens as two doors.
 * OK again skips to the bonk. The toads run at 8 pictures a second, everything else at the telly's own rate (her note).
 * Times in ms after the press. GridView draws the tile; this draws everything else, in two frames: the screen's, and the
 * tile's own (origin at its middle, units of the shelf, half size hw by hh).
 */
final class Bonk {
    // Laurie, 17 Dec 2026, late: the toad flood is gone ("we don't need to waste time with that"): from the crash, a beat of stillness, then the family.
    static final boolean FLOOD_ON = false;
    // No toads and no wand when an app opens (Laurie, 19 Dec 2026: "maybe the toads aren't needed there ... one thing too many ... a really lovely
    // loader with the crack, but no toads"). The crack, the silver lines and the doors keep their times; the open-out goes back to design.
    static final boolean TOADS_ON = false;
    /** A toad's pop note, silent while they are away. */
    static boolean quiet(int note) { return !TOADS_ON && note >= 20 && note <= 22; }
    // The crack dwells (Laurie, 18 Dec 2026: "dwell on the crack a little longer, then pass rainbows through it before the toads pop up ...
    // a super mega crack hack ... a dramatic camera jolt and then shake"): everything after the crash moves DWELL later.
    static final float DWELL = 1100f;
    // No doors (Laurie, 19 Dec 2026: "the doorway animation is still terrible. Just get rid of it ... Do something more rainbowy, magic-y,
    // dissolve-y, fun for everyone"). The rainbows keep running through the cracks, then the screen melts into soft rainbow motes from the
    // crack's heart outward, leaving black for the app. DOORS_ON = true brings back the silver lines and the sliding doors, times and all.
    static final boolean DOORS_ON = false;
    static final float MELT = 4000f, WAVE = 800f, CELL_MS = 400f;     // the melt starts, its wave crosses the screen, each square takes this long
    static final float IN = 600f, CRASH = 1500f, CRACKED = 1650f, FLOOD_END = 3100f, POP = 2100f + DWELL, POP_GAP = 300f, WIND = 3000f + DWELL,
            HIT = 3300f + DWELL, DOORS = 3900f + DWELL, OPEN = 700f, END = DOORS_ON ? DOORS + OPEN : MELT + WAVE + CELL_MS,
            APP = DOORS_ON ? 4350f + DWELL : END - 100f, SKIP_TO = DOORS_ON ? 2950f + DWELL : MELT - 300f;
    // The hack (Laurie, 18 Dec 2026: "proper full screen glitch effects and sounds that really sell it"): windows after the crash, in ms
    // from it, and how hard; the sound (res/raw/bonk_crack.wav) has its stutter and blips at the same times.
    private static final float[][] GLITCH = {{0f, 420f, 1f}, {700f, 800f, 0.6f}, {1150f, 1220f, 0.5f}, {1480f, 1540f, 0.75f}};
    private static final float G_STEP = 40f;
    static float glitch(float ms) {
        float u = ms - CRASH;
        for (float[] w : GLITCH) if (u >= w[0] && u < w[1]) return w[2] * (w == GLITCH[0] ? 1f - 0.5f * (u / w[1]) : 1f);
        return 0f;
    }
    /** The time to draw at: inside a glitch, some 40 ms steps freeze on the one before, as if the machine hung. */
    static float stutter(float ms) {
        float g = glitch(ms);
        if (g <= 0f) return ms;
        long step = (long) ((ms - CRASH) / G_STEP);
        return (step * 2654435761L >>> 7) % 10 < 3 ? ms - G_STEP - (ms - CRASH) % G_STEP : ms;
    }
    /** Bands of the whole screen that slip sideways this step: fills y0, y1, dx; returns how many. */
    int slips(float ms, float[] y0, float[] y1, float[] dx) {
        float g = glitch(ms);
        if (g <= 0f) return 0;
        any.setSeed((long) ((ms - CRASH) / G_STEP) * 7919L + 13L);
        int n = 1 + (int) (g * (1 + any.nextInt(2)));      // at most 3 bands: each one re-draws the scene (measured 100-200 ms frames with 5)
        n = Math.min(n, y0.length);
        for (int i = 0; i < n; i++) { y0[i] = any.nextFloat() * 1040f; y1[i] = y0[i] + 10f + any.nextFloat() * 130f * g; dx[i] = (any.nextFloat() - 0.5f) * 320f * g; }
        return n;
    }
    /** Neon scan bars across the whole screen, and the crash's white flash. In front of everything. */
    void bars(Canvas g, float ms) {
        float u = ms - CRASH;
        if (u >= 0f && u < 130f) { g.drawColor((int) (230 * (1f - soft(u / 130f))) << 24 | 0xFFFFFF); }
        float s = glitch(ms);
        if (s <= 0f) return;
        any.setSeed((long) (u / G_STEP) * 104729L + 7L);
        int n = 2 + any.nextInt(4);
        for (int i = 0; i < n; i++) {
            int c = new int[] {0xFFFF2BD6, 0xFF2BF3FF, 0xFF7CFF4E, 0xFFFFFFFF, 0xFFFFD02B}[any.nextInt(5)];
            float y = any.nextFloat() * 1080f, h = 2f + any.nextFloat() * any.nextFloat() * 34f;
            ink.setColor(c); ink.setAlpha((int) ((90 + any.nextInt(130)) * s));
            g.drawRect(0f, y, 1920f, y + h, ink);
        }
        if (any.nextFloat() < 0.35f * s) {       // now and then a block of the screen goes to one colour, as a broken buffer does
            float x = any.nextFloat() * 1600f, y = any.nextFloat() * 900f;
            ink.setColor(any.nextBoolean() ? 0xFF2BF3FF : 0xFFFF2BD6); ink.setAlpha((int) (110 * s));
            g.drawRect(x, y, x + 120f + any.nextFloat() * 420f, y + 20f + any.nextFloat() * 120f, ink);
        }
    }

    /** The camera on the crash: a hard shove, tilt and punch in on the first frames, then a shake dying away over about a second. {dx, dy, degrees, scale}. */
    static void shake(float ms, float[] out) {
        float u = ms - CRASH;
        out[0] = out[1] = out[2] = 0f; out[3] = 1f;
        if (u < 0f || u > 1300f) return;
        if (u < 70f) { out[0] = 46f; out[1] = 30f; out[2] = 1.6f; out[3] = 1.06f; return; }       // the jolt: held two frames, no easing
        float v = u - 70f, amp = (float) Math.exp(-v / 260f);
        out[0] = 30f * amp * (float) Math.sin(v * 0.105f);
        out[1] = 22f * amp * (float) Math.sin(v * 0.131f + 1.3f);
        out[2] = 1.2f * amp * (float) Math.sin(v * 0.083f + 0.4f);
        out[3] = 1f + 0.06f * (float) Math.exp(-v / 160f);
    }
    static final float WIDE = 900f;                   // the tile's width on screen while it hangs in front
    private static final float STEP = 125f;           // the toads' frame: 8 a second

    // The toad room's toads, from its own markup (002-ToadRoom Scene.toad) and palettes. <fg,bg> then the cells; '-' is none.
    private static final int CW = 8, CH = 14, COLS = 13;
    private static final int[][] PAL = new int[3][128];
    private final Bitmap[][][] toads = new Bitmap[3][2][BOIL];       // granny, mummy, grandad; eyes open, eyes shut; three drawings of each
    private final Bitmap[][] toad = new Bitmap[3][2];                // the drawing showing now (boil())
    // Lighter and a little magic (Laurie, 18 Dec 2026: "the toads when overlaid suddenly feel a bit muted ... gentle boil/evolve"): every
    // colour lifted toward a warm pale, and three drawings of each toad with each block nudged and its colour shifted a hair, shown in turn,
    // three a second, like a hand-drawn boil. The eyes are not nudged: the eyes act.
    static final int BOIL = 3; private static final long BOIL_MS = 250L;     // design: 4 a second; 3 may look stuck, above 6 it fizzes
    private static final float LIFT = 0f;      // design: the lift washed them out; light round them instead (glow())
    private static int lift(int c, float u) { u = Math.max(0f, Math.min(1f, u)); int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        return (c & 0xFF000000) | (int) (r + (255 - r) * u) << 16 | (int) (g + (246 - g) * u) << 8 | (int) (b + (216 - b) * u); }
    /** A colour a hair lighter (sh > 0) or darker (sh < 0): the boil's shift, at most 4% (design). */
    private static int tone(int c, float sh) { int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        if (sh >= 0f) return (c & 0xFF000000) | (int) (r + (255 - r) * sh) << 16 | (int) (g + (255 - g) * sh) << 8 | (int) (b + (255 - b) * sh);
        float k = 1f + sh; return (c & 0xFF000000) | (int) (r * k) << 16 | (int) (g * k) << 8 | (int) (b * k); }
    private android.graphics.RadialGradient glowInk; private final Paint glowP = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** A soft violet light behind a toad of width w centred at cx, cy (design: radius 0.85 of its width, 28%). */
    void glow(Canvas g, float cx, float cy, float w, float a) {
        if (a <= 0f) return;
        if (glowInk == null) glowInk = new android.graphics.RadialGradient(0f, 0f, 1f, new int[] {0x478A6BFF, 0x1E8A6BFF, 0x008A6BFF}, new float[] {0f, 0.55f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        float rad = 0.85f * w; glowP.setShader(glowInk); glowP.setAlpha((int) (255 * a));
        g.save(); g.translate(cx, cy); g.scale(rad, rad); g.drawCircle(0f, 0f, 1f, glowP); g.restore();
    }
    /** Picks the drawing for now: call once per frame before drawing toads. */
    void boil(long now) { int k = (int) (now / BOIL_MS % BOIL); for (int w = 0; w < 3; w++) for (int f = 0; f < 2; f++) toad[w][f] = toads[w][f][k]; }
    private final Paint px = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] hsv = {0f, 0.8f, 1f};
    private final java.util.Random any = new java.util.Random();

    Bonk() {
        // Design's palette B, "Moonlit" (18 Dec 2026, their pick; A Jewel and C Poison-dart are in from-design-chat/2026-12-18-toads-and-friend-scene.md):
        // bright greens whose shadows fall into violet, for Laurie's "more saturated, vibrant, sexy, magic".
        pal(0, "gdlysh", 0xFF46D85A, 0xFF5A35B8, 0xFFE4FFB8, 0xFFFFD84A, 0xFFE6ECFF, 0xFFFF8A1F);
        pal(1, "gdly", 0xFF3FE0C8, 0xFF3B2F9E, 0xFFD6FFF4, 0xFFFFE45C);
        pal(2, "gdlys", 0xFFC8E83A, 0xFF6A2FA0, 0xFFFBFFC8, 0xFFFFB43A, 0xFFC8AA5A);
        String[] mouth = {"╰──‿──╯", "╰──◡──╯", "╰─────╯"};
        char[][] spec = {{'[', ']'}, {0, 0}, {'(', ')'}};
        Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        glyph.setTypeface(Typeface.MONOSPACE); glyph.setTextSize(12f); glyph.setTextAlign(Paint.Align.CENTER);
        for (int w = 0; w < 3; w++)
            for (int f = 0; f < 2; f++) {
                char eye = f == 1 ? '‿' : w == 1 ? '◉' : '◒';
                String side = spec[w][0] != 0 ? "<s,g>" + spec[w][0] + "<y,g>" + eye + "<s,g>" + spec[w][1] : "<y,g> " + eye + " ";
                String[] rows = {
                        w == 0 ? "<h,->  ~≈~≈~≈~≈~  " : null,
                        "<g,->  ▄▄▄   ▄▄▄  ",
                        "<g,-> ▐" + side + "<g,->▄▄▄" + side + "<g,->▌ ",
                        "<g,->▐<d,g>  " + mouth[w] + "  <g,->▌",
                        "<d,g> · <d,l>       <d,g> · ",
                        "<d,g>•‿‿<d,l>       <d,g>‿‿•",
                        "<g,-> ▀▀▀▀▀▀▀▀▀▀▀ "};
                for (int k = 0; k < BOIL; k++) {
                    Bitmap b = Bitmap.createBitmap(COLS * CW + 2, 7 * CH + 2, Bitmap.Config.ARGB_8888);
                    Canvas c = new Canvas(b); c.translate(1f, 1f);
                    java.util.Random nudge = new java.util.Random(w * 31 + f * 7 + k * 101 + 5);
                    for (int r = 0; r < 7; r++) if (rows[r] != null) row(c, r, rows[r], PAL[w], glyph, nudge);
                    toads[w][f][k] = b;
                }
                toad[w][f] = toads[w][f][0];
            }
        line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
        int[] rainbow = new int[8];
        for (int i = 0; i < 8; i++) { hsv[0] = i * 360f / 7f; rainbow[i] = Color.HSVToColor(hsv); }
        edgeShade = new SweepGradient(0f, 0f, rainbow, null);
        for (int i = 0; i < STARS; i++) { sa[i] = any.nextFloat() * 6.2832f; sr[i] = 0.05f + any.nextFloat(); }
        for (int i = 0; i < FLOOD; i++) {
            fz[i] = new float[] {0.35f, 0.6f, 1.15f, 1.8f}[i % 4] * (0.85f + 0.3f * any.nextFloat());
            fx[i] = (any.nextFloat() - 0.5f) * 2400f; fy[i] = (any.nextFloat() - 0.5f) * 1300f;
            fv[i] = (any.nextFloat() - 0.5f) * 0.25f; fw[i] = any.nextInt(3); fb[i] = any.nextFloat() * 5f;
        }
    }

    /** A toad, for others to draw: 0 granny, 1 mummy, 2 grandad. */
    android.graphics.Bitmap toad(int w, boolean shut) { return toad[w][shut ? 1 : 0]; }
    private static void pal(int w, String keys, int... c) { for (int i = 0; i < c.length; i++) PAL[w][keys.charAt(i)] = c[i]; }

    /** One row of toad room markup into cells: half blocks as rectangles, every other sign as text. */
    private static void row(Canvas c, int r, String m, int[] pal, Paint glyph, java.util.Random nudge) {
        Paint fill = new Paint();
        int fg = 0, bg = 0, col = 0;
        for (int i = 0; i < m.length(); i++) {
            char ch = m.charAt(i);
            if (ch == '<' && i + 4 < m.length() && m.charAt(i + 2) == ',' && m.charAt(i + 4) == '>') {
                fg = pal[m.charAt(i + 1)]; char b = m.charAt(i + 3); bg = b == '-' ? 0 : pal[b]; i += 4; continue;
            }
            // the boil (design): only the outer edge blocks move, a quarter of a block at most; never the eyes, never the belly
            float x = col * CW + (nudge.nextFloat() - 0.5f) * 2f, y = r * CH + (nudge.nextFloat() - 0.5f) * 2f, sh = (nudge.nextFloat() - 0.5f) * 0.08f;
            boolean eye = ch == '◒' || ch == '◉' || ch == '◐' || ch == '‿';
            if (eye || bg != 0 || fg == pal['l']) { x = col * CW; y = r * CH; }
            if (eye || fg == pal['l'] || bg == pal['l']) sh = 0f;
            if (bg != 0) { fill.setColor(tone(bg, sh)); c.drawRect(x, y, x + CW, y + CH, fill); }
            fill.setColor(tone(fg, sh));
            if (ch == '▄') c.drawRect(x, y + CH / 2f, x + CW, y + CH, fill);
            else if (ch == '▀') c.drawRect(x, y, x + CW, y + CH / 2f, fill);
            else if (ch == '▐') c.drawRect(x + CW / 2f, y, x + CW, y + CH, fill);
            else if (ch == '▌') c.drawRect(x, y, x + CW / 2f, y + CH, fill);
            else if (ch == '◒' || ch == '◉' || ch == '◐') {      // an eye: drawn, not typed, so it reads at ten feet
                fill.setAntiAlias(true); c.drawCircle(x + CW / 2f, y + CH / 2f + 1f, CW / 2f + 0.5f, fill);
                fill.setColor(0xFF1E1A10); c.drawCircle(x + CW / 2f, y + CH / 2f + (ch == '◒' ? 2.2f : 1.2f), CW / 4.2f, fill); fill.setAntiAlias(false);
            } else if (ch == '‿' && fg == pal['y']) { fill.setColor(0xFF1E1A10); c.drawRect(x + 1f, y + CH / 2f + 1f, x + CW - 1f, y + CH / 2f + 3f, fill); }
            else if (ch != ' ') { glyph.setColor(tone(fg, sh)); c.drawText(String.valueOf(ch), x + CW / 2f, y + CH - 3f, glyph); }
            col++;
        }
    }

    static float soft(float u) { u = u < 0f ? 0f : u > 1f ? 1f : u; return u * u * (3f - 2f * u); }
    static float q(float ms) { return ms - ms % STEP; }                         // the toads' clock
    /** How big the tile is, as a multiple of its shelf size: from 1 to hanging in front, E1 over IN. */
    static float zoom(float ms, float shelfW) { return 1f + (WIDE / shelfW - 1f) * GridView.ease(Math.min(1f, ms / IN)); }

    // ---- the screen's frame ----

    /** The room goes dark, then the rainbow road and the stars rush out from behind the tile; at the crash they hang where they are. */
    void rush(Canvas g, float ms, float cx, float cy) {
        g.drawColor((int) (255 * soft(ms / 360f)) << 24 | 0x060A18);
        float m = Math.min(ms, CRASH), a = soft((m - 150f) / 500f) * (ms < CRACKED ? 1f : 1f - soft((ms - CRACKED) / 900f));
        if (a <= 0f) return;
        float s = m / 1000f, go = s + 1.1f * s * s * s;                         // faster and faster
        for (int j = 0; j < 36; j++) {
            double ang = j * 6.2832 / 36 + 0.05 * Math.sin(j * 7.0);
            float dx = (float) Math.cos(ang), dy = (float) Math.sin(ang) * 0.75f;
            hsv[0] = (j * 40f + m * 0.4f) % 360f; hsv[1] = 0.75f; hsv[2] = 1f;
            int hue = Color.HSVToColor(hsv);
            for (int k = 0; k < 3; k++) {
                float p = (go * (0.9f + (j % 5) * 0.12f) + k / 3f + j * 0.37f) % 1f, p2 = p * p;
                float r0 = 260f + p2 * 1500f, r1 = r0 + (30f + 420f * p2) * (0.4f + go);
                line.setColor(hue); line.setAlpha((int) (200 * a * Math.min(1f, p * 4f)));
                line.setStrokeWidth(2f + 12f * p2);
                g.drawLine(cx + dx * r0, cy + dy * r0, cx + dx * r1, cy + dy * r1, line);
            }
        }
        line.setColor(0xFFFFFFFF);
        for (int i = 0; i < STARS; i++) {
            float p = (sr[i] + go * 0.7f) % 1.05f, r0 = 120f + p * p * 1300f, len = 4f + 260f * p * p * Math.min(1f, go);
            float dx = (float) Math.cos(sa[i]), dy = (float) Math.sin(sa[i]);
            line.setAlpha((int) (230 * a * Math.min(1f, p * 3f))); line.setStrokeWidth(1.5f + 2.5f * p);
            g.drawLine(cx + dx * r0, cy + dy * r0, cx + dx * (r0 + len), cy + dy * (r0 + len), line);
        }
    }
    private static final int STARS = 90, FLOOD = 44;
    private final float[] sa = new float[STARS], sr = new float[STARS];
    private final float[] fx = new float[FLOOD], fy = new float[FLOOD], fz = new float[FLOOD], fv = new float[FLOOD], fb = new float[FLOOD];
    private final int[] fw = new int[FLOOD];

    /** Is the toad code frozen here? Short holds, as if the machine hung. */
    static float held(float ms) {
        if (ms > 2250f && ms < 2500f) return 2250f;
        if (ms > 2760f && ms < 2900f) return 2760f;
        return ms;
    }

    /** The toad code: the family, in four depths, drifting as the camera creeps. near: only those in front of the tile. */
    void flood(Canvas g, float ms, float cx, float cy, boolean near) {
        if (!FLOOD_ON || ms < CRACKED || ms > FLOOD_END + 400f) return;
        boil(android.os.SystemClock.uptimeMillis());
        float t = q(held(ms)) - CRACKED, out = soft((ms - FLOOD_END) / 350f);
        float cam = 1f + 0.35f * (t / 1450f) + 2.5f * out;
        for (int i = 0; i < FLOOD; i++) {
            if ((fz[i] >= 1f) != near || t < i * 22f) continue;
            float k = fz[i] * cam, x = cx + (fx[i] + fv[i] * t * 0.9f) * k * 0.55f - 80f * fz[i] * (t / 1450f), y = cy + fy[i] * k * 0.55f;
            float sc = 1.6f * k, w = toad[fw[i]][0].getWidth() * sc, h = toad[fw[i]][0].getHeight() * sc;
            boolean shut = (t / 1000f + fb[i]) % 3.1f < 0.25f;
            px.setAlpha((int) (255 * Math.min(1f, 0.25f + fz[i] * 0.55f) * (1f - out)));
            r.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
            g.drawBitmap(toad[fw[i]][shut ? 1 : 0], null, r, px);
        }
        px.setAlpha(255);
    }
    private final android.graphics.RectF r = new android.graphics.RectF();

    /** The glitch: which bands of the screen slip this toad frame, and by how much. Changes 8 times a second. -1 when none. */
    int tears(float ms, float[] y0, float[] y1, float[] dx) {
        if (!FLOOD_ON || ms < CRACKED || ms > FLOOD_END) return 0;
        long step = (long) (held(ms) / STEP);
        any.setSeed(step * 7919L);
        if (any.nextFloat() < 0.35f) return 0;
        int n = 1 + any.nextInt(3);
        for (int i = 0; i < n; i++) { y0[i] = any.nextFloat() * 1000f; y1[i] = y0[i] + 12f + any.nextFloat() * 90f; dx[i] = (any.nextFloat() - 0.5f) * 140f; }
        return n;
    }
    /** Thin green lines of the infection across the whole screen, on the glitch frames. */
    void scan(Canvas g, int n, float[] y0) {
        line.setColor(0xFF7CFF6A); line.setStrokeWidth(2f);
        for (int i = 0; i < n; i++) { line.setAlpha(140); g.drawLine(0f, y0[i], 1920f, y0[i], line); }
    }

    // ---- the tile's own frame ----

    /** The megastar edge: a turning rainbow round the tile, flashing, shedding sparkles; it hangs at the crash and fades. */
    void edge(Canvas g, float ms, float hw, float hh) {
        float m = Math.min(ms, CRASH), a = soft((ms - 100f) / 300f) * (1f - soft((ms - CRACKED) / 500f));
        if (a <= 0f) return;
        em.setRotate(m * 0.9f); edgeShade.setLocalMatrix(em);
        line.setShader(edgeShade); line.setStrokeWidth(5f);
        line.setAlpha((int) (255 * a * (0.7f + 0.3f * (float) Math.sin(m / 35f))));
        g.drawRoundRect(-hw - 2f, -hh - 2f, hw + 2f, hh + 2f, 10f, 10f, line);
        line.setShader(null);
        for (int i = 0; i < 28; i++) {
            float life = ((m + i * 97f) % 520f) / 520f, born = m - life * 520f;
            if (born < 80f) continue;
            float u = ((i * 0.618f + born * 0.0004f) % 1f) * 2f * (hw + hh), x, y, nx, ny;
            if (u < hw) { x = -hw + 2 * u; y = -hh; nx = 0; ny = -1; } else if (u < hw + hh) { x = hw; y = -hh + 2 * (u - hw); nx = 1; ny = 0; }
            else if (u < 2 * hw + hh) { x = hw - 2 * (u - hw - hh); y = hh; nx = 0; ny = 1; } else { x = -hw; y = hh - 2 * (u - 2 * hw - hh); nx = -1; ny = 0; }
            float d = 6f + 60f * life, sz = 5f * (1f - life);
            x += nx * d; y += ny * d;
            hsv[0] = (i * 51f + m * 0.5f) % 360f; hsv[1] = 0.35f; ink.setColor(Color.HSVToColor(hsv)); ink.setAlpha((int) (255 * a * (1f - life)));
            g.drawRect(x - sz, y - 0.8f, x + sz, y + 0.8f, ink); g.drawRect(x - 0.8f, y - sz, x + 0.8f, y + sz, ink);
        }
    }
    private final SweepGradient edgeShade;
    private final Matrix em = new Matrix();

    /** Where the glass broke, in the tile's frame: up and to the right of the middle. Grandad's wand lands here. */
    static float hitX(float hw) { return 0.22f * hw; }
    static float hitY(float hh) { return -0.28f * hh; }
    // The telly's own glass breaks (Laurie: "crack must be whole screen"): rays from where the wand will land, out past every edge,
    // and rings joining them near the middle, as safety glass breaks. Laid out from the hit, in screen pixels.
    private static final int RAYS = 14, RINGS = 3;
    private final float[][] crackX = new float[RAYS + RINGS * RAYS][], crackY = new float[RAYS + RINGS * RAYS][];
    private int cracksN;

    /** Lay out new cracks (once per show), relative to the hit. */
    void newCracks() {
        any.setSeed(SystemClockish());
        double[] ang = new double[RAYS];
        for (int i = 0; i < RAYS; i++) ang[i] = i * 6.2832 / RAYS + (any.nextFloat() - 0.5) * 0.35;
        float[][] rx = new float[RAYS][], ry = new float[RAYS][];
        for (int i = 0; i < RAYS; i++) {
            int n = 7 + any.nextInt(4);
            rx[i] = new float[n]; ry[i] = new float[n];
            double a = ang[i]; float x = 0f, y = 0f, reach = 1500f + any.nextFloat() * 900f;
            for (int k = 0; k < n; k++) {
                rx[i][k] = x; ry[i][k] = y;
                a += (any.nextFloat() - 0.5f) * 0.5f;
                float step = reach / n * (0.6f + 0.8f * any.nextFloat());
                x += (float) Math.cos(a) * step; y += (float) Math.sin(a) * step;
            }
            crackX[i] = rx[i]; crackY[i] = ry[i];
        }
        cracksN = RAYS;
        for (int i = 0; i < jit.length; i++) jit[i] = any.nextFloat();
        for (int ring = 0; ring < RINGS; ring++) {
            int at = 1 + ring;                                            // the ring joins each ray's point number 'at'
            for (int i = 0; i < RAYS; i++) {
                if (any.nextFloat() < 0.3f) continue;                     // not every link: broken glass is never tidy
                int j = (i + 1) % RAYS;
                if (rx[i].length <= at || rx[j].length <= at) continue;
                float mx = (rx[i][at] + rx[j][at]) / 2f * (0.85f + 0.2f * any.nextFloat()), my = (ry[i][at] + ry[j][at]) / 2f * (0.85f + 0.2f * any.nextFloat());
                crackX[cracksN] = new float[] {rx[i][at], mx, rx[j][at]}; crackY[cracksN] = new float[] {ry[i][at], my, ry[j][at]};
                cracksN++;
            }
        }
    }
    private static long SystemClockish() { return android.os.SystemClock.uptimeMillis(); }

    /** The cracks race out from the hit in 180 ms (rings a beat after) and stay over everything; after the bonk they fade as the silver wakes. */
    void cracks(Canvas g, float ms, float ox, float oy) {
        if (ms < CRASH || cracksN == 0) return;
        float a = DOORS_ON ? 1f - soft((ms - HIT - 60f) / 300f) : 1f;          // without doors the melt covers them
        if (a <= 0f) return;
        // Rainbows through the glass, through the dwell: waves of colour running out along every crack from the hit.
        float rb = soft((ms - CRASH - 220f) / 300f) * (DOORS_ON ? 1f - soft((ms - POP + 150f) / 400f) : 1f + 0.1f * soft((ms - MELT + 600f) / 600f));
        if (rb > 0f) {
            float run = (ms - CRASH - 220f) / 1000f;
            for (int i = 0; i < cracksN; i++) {
                int n = crackX[i].length;
                for (int k = 0; k + 1 < n; k++) {
                    float d = (i < RAYS ? k : 2.5f + k * 0.5f), w = (float) Math.sin((run * 3.2f - d * 0.42f) * Math.PI);
                    if (w <= 0f) continue;
                    w *= w;
                    hsv[0] = ((d * 38f + i * 9f - run * 220f) % 360f + 360f) % 360f; hsv[1] = 0.8f; hsv[2] = 1f;
                    int c = Color.HSVToColor(hsv);
                    float x0 = ox + crackX[i][k], y0 = oy + crackY[i][k], x1 = ox + crackX[i][k + 1], y1 = oy + crackY[i][k + 1];
                    line.setColor(c); line.setAlpha((int) (80 * w * rb)); line.setStrokeWidth(11f); g.drawLine(x0, y0, x1, y1, line);
                    line.setAlpha(Math.min(255, (int) (230 * w * rb))); line.setStrokeWidth(6f); g.drawLine(x0, y0, x1, y1, line);
                }
            }
        }
        float split = glitch(ms) * 12f;       // in a glitch the glass splits into cyan and magenta, as a cheap lens would
        for (int pass = split > 0f ? -2 : 0; pass < 2; pass++) {
            if (pass < 0) {
                line.setColor(pass == -2 ? 0xFFFF2BD6 : 0xFF2BF3FF); line.setAlpha(170); line.setStrokeWidth(3f);
                float sx = pass == -2 ? -split : split;
                for (int i = 0; i < cracksN; i++) {
                    float grow = soft((ms - CRASH - (i < RAYS ? 0f : 60f)) / (i < RAYS ? 180f : 90f));
                    int n = crackX[i].length; float upto = grow * (n - 1);
                    for (int k = 0; k + 1 < n && k < upto; k++) g.drawLine(ox + sx + crackX[i][k], oy + crackY[i][k], ox + sx + crackX[i][k + 1], oy + crackY[i][k + 1], line);
                }
                continue;
            }
            line.setColor(pass == 0 ? 0xFF000000 : 0xFFF4F7FF); line.setAlpha((int) ((pass == 0 ? 110 : 235) * a)); line.setStrokeWidth(pass == 0 ? 5f : 2f);
            for (int i = 0; i < cracksN; i++) {
                float grow = soft((ms - CRASH - (i < RAYS ? 0f : 60f)) / (i < RAYS ? 180f : 90f));
                int n = crackX[i].length; float upto = grow * (n - 1);
                for (int k = 0; k + 1 < n && k < upto; k++) {
                    float f = Math.min(1f, upto - k);
                    g.drawLine(ox + crackX[i][k], oy + crackY[i][k], ox + crackX[i][k] + (crackX[i][k + 1] - crackX[i][k]) * f, oy + crackY[i][k] + (crackY[i][k + 1] - crackY[i][k]) * f, line);
                }
            }
        }
    }

    /** The family pop up inside the tile, grandad last with his wand; the bonk; then they drop away. On the toads' clock. */
    void family(Canvas g, float ms, float hw, float hh) {
        if (!TOADS_ON) return;
        float t = q(ms);
        if (t < POP || t > HIT + 700f) return;
        boil(android.os.SystemClock.uptimeMillis());
        g.save(); g.clipRect(-hw, -hh, hw, hh);
        float tw = 0.3f * 2f * hw, sc = tw / toad[0][0].getWidth(), th = toad[0][0].getHeight() * sc;
        float[] at = {-0.6f * hw, -0.02f * hw, 0.58f * hw};
        int[] who = {0, 1, 2};
        for (int k = 0; k < 3; k++) {
            float u = (t - POP - k * POP_GAP) / 375f;
            if (u < 0f) continue;
            float up = u >= 1f ? 1f : u < 0.34f ? 0.55f : u < 0.67f ? 1.12f : 0.97f;      // three toad frames: half up, over the top, settle
            float down = soft((t - HIT - 150f - (2 - k) * 125f) / 250f);
            float y = hh - th * 1.02f * up + th * down, x = at[k] - tw / 2f;
            if (k == 2) y += 2f * ((t / STEP) % 2f);                                     // grandad breathes hard
            boolean shut = ((t + k * 380f) % 2300f) < 250f || (k == 2 && t >= HIT - 125f && t < HIT + 250f);
            r.set(x, y, x + tw, y + th);
            glow(g, x + tw / 2f, y + th * 0.55f, tw, 1f);
            g.drawBitmap(toad[who[k]][shut ? 1 : 0], null, r, px);
            if (k == 2 && u > 0f) wand(g, t, x + tw * 0.12f, y + th * 0.62f, hw, hh, down);
        }
        g.restore();
        if (ms >= HIT && ms < HIT + 420f) spark(g, (ms - HIT) / 420f, hitX(hw), hitY(hh));
    }

    /** Grandad's wand: up as he arrives, back for the swing, down onto the glass at the hit. */
    private void wand(Canvas g, float t, float px0, float py0, float hw, float hh, float gone) {
        float tx = hitX(hw), ty = hitY(hh), len = (float) Math.hypot(tx - px0, ty - py0);
        float aim = (float) Math.atan2(ty - py0, tx - px0), a;
        if (t < WIND) a = aim + 1.5f; else if (t < HIT - 125f) a = aim + 2.1f; else if (t < HIT) a = aim + 0.9f; else a = aim;
        float ex = px0 + (float) Math.cos(a) * len, ey = py0 + (float) Math.sin(a) * len;
        line.setColor(0xFF6B4A2B); line.setAlpha((int) (255 * (1f - gone))); line.setStrokeWidth(6f);
        g.drawLine(px0, py0, ex, ey, line);
        star(g, ex, ey, 9f, 0xFFFFE27A, 1f - gone);
    }
    private void star(Canvas g, float x, float y, float rad, int col, float a) {
        Path s = starPath; s.reset();
        for (int i = 0; i < 10; i++) {
            double an = -Math.PI / 2 + i * Math.PI / 5; float rr = i % 2 == 0 ? rad : rad * 0.45f;
            if (i == 0) s.moveTo(x + (float) Math.cos(an) * rr, y + (float) Math.sin(an) * rr); else s.lineTo(x + (float) Math.cos(an) * rr, y + (float) Math.sin(an) * rr);
        }
        s.close(); ink.setColor(col); ink.setAlpha((int) (255 * a)); g.drawPath(s, ink);
    }
    private final Path starPath = new Path();

    /** The bonk's spark: eight rays out from the hit, white to gold. */
    private void spark(Canvas g, float u, float x, float y) {
        float e = 1f - (1f - u) * (1f - u);
        line.setStrokeWidth(3f * (1f - u) + 0.8f);
        for (int i = 0; i < 8; i++) {
            double an = i * Math.PI / 4 + 0.2;
            float r0 = 8f + 30f * e, r1 = r0 + 26f * (1f - u);
            line.setColor(i % 2 == 0 ? 0xFFFFFFFF : 0xFFFFD45A); line.setAlpha((int) (255 * (1f - u)));
            g.drawLine(x + (float) Math.cos(an) * r0, y + (float) Math.sin(an) * r0, x + (float) Math.cos(an) * r1, y + (float) Math.sin(an) * r1, line);
        }
        star(g, x, y, 14f * (1f - u) + 4f, 0xFFFFFFFF, 1f - u);
    }

    /** Speak, friend, and enter: silver lines wake round the doors' edges, then an arch and its star, like moonlight finding them. */
    void silver(Canvas g, float ms, float hw, float hh, float fade) {
        if (!DOORS_ON || ms < HIT + 20f) return;
        float edgeU = soft((ms - HIT - 20f) / 420f), archU = soft((ms - HIT - 220f) / 420f);
        Path p = silverPath; p.reset();
        // the outline, drawn from the bottom middle both ways to the top middle; and the parting down the middle
        float eu = edgeU;
        seg(p, 0f, hh, -hw, hh, -hw, -hh, 0f, -hh, eu);
        seg(p, 0f, hh, hw, hh, hw, -hh, 0f, -hh, eu);
        float ar = 0.36f * hw, base = 0.82f * hh, top = -0.05f * hh;
        if (archU > 0f) {
            arch.reset();
            arch.moveTo(-ar, base); arch.lineTo(-ar, top); arch.arcTo(-ar, top - ar, ar, top + ar, 180f, 180f, false); arch.lineTo(ar, base);
            measure.setPath(arch, false);
            float L = measure.getLength();
            measure.getSegment(L * (0.5f - archU / 2f), L * (0.5f + archU / 2f), p, true);
        }
        for (int pass = 0; pass < 2; pass++) {
            line.setColor(0xFFDCE6F8); line.setAlpha((int) ((pass == 0 ? 60 : 235) * fade)); line.setStrokeWidth(pass == 0 ? 7f : 1.8f);
            g.drawPath(p, line);
        }
        if (archU >= 1f) star(g, 0f, top - ar - 0.1f * hh, 7f + 1.5f * (float) Math.sin(ms / 90f), 0xFFF2F6FF, fade * soft((ms - HIT - 640f) / 200f));
    }
    private final Path silverPath = new Path(), arch = new Path();
    private final PathMeasure measure = new PathMeasure();
    /** A three-segment line through four points, drawn up to u of its length. */
    private static void seg(Path p, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, float u) {
        float a = Math.abs(x1 - x0) + Math.abs(y1 - y0), b = Math.abs(x2 - x1) + Math.abs(y2 - y1), c = Math.abs(x3 - x2) + Math.abs(y3 - y2), d = (a + b + c) * u;
        p.moveTo(x0, y0);
        if (d <= a) { p.lineTo(x0 + (x1 - x0) * d / a, y0 + (y1 - y0) * d / a); return; }
        p.lineTo(x1, y1); d -= a;
        if (d <= b) { p.lineTo(x1 + (x2 - x1) * d / b, y1 + (y2 - y1) * d / b); return; }
        p.lineTo(x2, y2); d -= b;
        p.lineTo(x2 + (x3 - x2) * Math.min(1f, d / c), y2 + (y3 - y2) * Math.min(1f, d / c));
    }

    // ---- the melt (no doors) ----
    private static final int D = 60, DC = 1920 / D, DR = 1080 / D;    // squares of the screen: 32 by 18
    private final float[] jit = new float[DC * DR], du = new float[DC * DR], dd = new float[DC * DR];
    private final Paint mote = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** The screen melts into rainbow motes from the crack's heart (ox, oy) outward, a little ragged, and goes black for the app.
     *  Each square darkens while its mote, a rigid round light, lifts, shrinks evenly and fades: no flash, the rainbow rings travel. */
    void dissolve(Canvas g, float ms, float ox, float oy) {
        if (DOORS_ON || ms < MELT) return;
        if (ms >= END) { g.drawColor(0xFF000000); return; }
        float t = ms - MELT, far = 0f;
        for (int k = 0; k < 4; k++) far = Math.max(far, (float) Math.hypot((k & 1) * 1920f - ox, (k >> 1) * 1080f - oy));
        ink.setColor(0xFF000000);
        for (int r = 0; r < DR; r++) {
            int run = -1;
            for (int c = 0; c <= DC; c++) {
                boolean done = false;
                if (c < DC) {
                    int i = r * DC + c;
                    float d = (float) Math.hypot(c * D + D / 2f - ox, r * D + D / 2f - oy) / far;
                    dd[i] = d; du[i] = (t - (d * 0.8f + jit[i] * 0.2f) * WAVE) / CELL_MS;
                    done = du[i] >= 1f;
                    if (done) { if (run < 0) run = c; continue; }
                }
                if (run >= 0) { ink.setAlpha(255); g.drawRect(run * D, r * D, c * D, r * D + D, ink); run = -1; }   // finished squares, one rect a run
                if (c < DC && du[r * DC + c] > 0f) { ink.setAlpha((int) (255 * soft(du[r * DC + c]))); g.drawRect(c * D, r * D, c * D + D, r * D + D, ink); }
            }
        }
        hsv[1] = 0.55f; hsv[2] = 1f;
        for (int i = 0; i < du.length; i++) {
            float u = du[i];
            if (u <= 0f || u >= 1f) continue;
            // scattered, not a grid: each mote has its own place in its square, its own size and its own drift, all from its jitter
            float j = jit[i], fx = j * 7.31f % 1f - 0.5f, fy = j * 13.7f % 1f - 0.5f, sz = 0.55f + j * 3.13f % 1f * 0.9f, side = j * 5.9f % 1f - 0.5f;
            float x = (i % DC) * D + D / 2f + fx * D * 0.8f + side * 50f * u, y = (i / DC) * D + D / 2f + fy * D * 0.8f - 46f * u * u, rad = 20f * sz * (1f - 0.7f * u);
            float a = Math.min(1f, u * 5f) * (1f - u);
            hsv[0] = ((dd[i] * 420f - t * 0.3f) % 360f + 360f) % 360f;
            mote.setColor(Color.HSVToColor(hsv));
            mote.setAlpha((int) (70 * a)); g.drawCircle(x, y, rad * 1.9f, mote);      // its soft light
            mote.setAlpha((int) (235 * a)); g.drawCircle(x, y, rad, mote);
        }
    }

    // ---- sound: a rising run that stops dead at the crash, a pop for each toad, the bonk, the doors ----
    static final float[] NOTE_AT = {150, 290, 420, 540, 650, 750, 840, 920, 990, 1050, 1105, 1155, 1200, 1240, 1275, 1305, 1335, 1362, 1388, 1412,
            POP, POP + POP_GAP, POP + 2 * POP_GAP, DOORS_ON ? HIT : MELT, DOORS_ON ? DOORS : MELT + 260, DOORS_ON ? DOORS + 160 : MELT + 520};
    // without doors the last three are the melt's twinkle, rising
    static final int[] NOTE_SEMI = {-12, -10, -8, -7, -5, -3, -1, 0, 2, 4, 5, 7, 9, 11, 12, 14, 16, 17, 19, 21, -5, -3, 0, DOORS_ON ? -12 : 12, DOORS_ON ? 12 : 16, 19};
    static final int[] NOTE_KIND = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, DOORS_ON ? 2 : 0, 0, 0};    // Sound.MOVE, Sound.LAND
}
