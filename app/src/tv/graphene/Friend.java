package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;

/**
 * Speak, friend, and enter (Laurie, 17 Dec 2026, spec 055; restaged 18 Dec 2026). Up three times in the big sky and we stay in it:
 * GridView pushes in on the star wheel while the day runs on through its sunset into the dark, so the real stars come out (2 to 3 s of it).
 * Then a door glows among them, its words in runes, and grandad toad pops out of a puff of pixels. He is cryptic. OK asks him for a clue,
 * fifteen at most, each one giving more away; he glows like a rainbow when asked and when he uses his wand. "Friend", in any language,
 * and he taps the door: it fills with light and the globe opens in it. Left and Right walk the world's cities. Back or Down: home.
 * The toad runs at 8 pictures a second; the rest at the telly's rate, slowing to 8 a second when nobody has touched anything for 20 s,
 * and the whole thing goes home by itself after 3 minutes alone (cold chips).
 */
final class Friend {
    static final long IN = 1600, DOOR = 2300, PUFF = 3400, TOAD = 3600, ASK = 4000, LEAVE = 950, SLOW = 20000, ALONE = 180000;
    private static final float STEP = 125f;
    long at, word, wrong, deaf, left, touched, cityAt, clueAt, glowAt;
    private float leaveTaken, leaveMorph;
    int clue;
    boolean globe;
    private boolean gazeEntry;
    private final Bonk bonk;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG), mono = new Paint(Paint.ANTI_ALIAS_FLAG),
            text = new Paint(Paint.ANTI_ALIAS_FLAG), px = new Paint(), soft = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF r = new RectF();
    private final Path path = new Path();
    private final java.util.Random any = new java.util.Random(7);

    Friend(Bonk b) {
        bonk = b;
        line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
        mono.setTypeface(Typeface.MONOSPACE); mono.setTextSize(34f);
        text.setTextSize(30f); text.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 12; i++) { float[] h = {i * 30f, 0.62f, 1f}; RAINBOW[i] = new PorterDuffColorFilter(Color.HSVToColor(h), PorterDuff.Mode.SRC_IN); }
        for (int i = 0; i < PN; i++) { pa[i] = any.nextFloat() * 6.28f; pd[i] = 40f + any.nextFloat() * 170f; pc[i] = any.nextInt(4); }
    }

    boolean on() { return at > 0; }
    boolean asking() { return at > 0 && left == 0 && !globe; }
    void start(long n) { plain = false; gazeEntry = false; at = touched = n; word = wrong = deaf = left = cityAt = clueAt = glowAt = hoursAt = 0; hoursOff = 0; clue = 0; eggKnown = false; globe = false; city = 0; lon0 = lonTo = CITY_LON[0]; }
    void leave(long n) {
        if (left == 0) {
            leaveTaken = eggTaken(n);
            leaveMorph = worldMorph(n);
            left = n;
        }
    }
    /** OK: grandad gives the next clue, and glows. False when there is none to give (not yet asking, or all fifteen given). */
    boolean clue(long n) {
        if (!asking() || n - at < ASK || word > 0) return false;
        glowAt = n;
        if (clue >= CLUES.length) return false;
        clue++; clueAt = n; wrong = deaf = 0;
        return true;
    }
    /** How far in GridView pushes on the star wheel: 1 at rest, up to 1.3 by the time grandad comes, and back out as it leaves. */
    float zoom(long n) {
        if (at == 0) return 1f;
        float late = GridView.FAMILY_LEAP && plain && gazeEntry ? Leap.PUSH_AT : 0f;      // with the leap, the push waits until the last of the four has left the ground
        float z = 0.3f * Bonk.soft((n - at - late) / (gazeEntry ? 2200f : 3000f));
        if (left > 0) z *= 1f - Bonk.soft((n - left) / (float) LEAVE);
        return 1f + z;
    }
    void touch(long n) { touched = n; }
    /** 0 to 1 as the globe is born from the sky's ring after the word. */
    float born(long n) { return word > 0 ? Bonk.soft((n - word - GIVE) / 400f) : 0f; }
    /** How much of the screen this covers now, 0 to 1. */
    float cover(long n) {
        if (at == 0) return 0f;
        float a = Bonk.soft((n - at) / (float) IN);
        if (left > 0) a *= 1f - Bonk.soft((n - left) / (float) LEAVE);
        return a;
    }
    /** Done leaving, or alone for too long: switch off. True when it has just gone. */
    boolean over(long n) {
        if (at == 0) return false;
        if (left == 0 && n - touched > ALONE) leave(n);
        if (left > 0 && n - left >= LEAVE) { at = 0; map.free(); return true; }
        return false;
    }
    /**
     * Every frame only while something sweeps (the push in, the door opening, the globe turning). The door and the toad then keep their clock:
     * 24 a second, 8 once left alone. Stargazing and the Earth draw only for what moves (Laurie, 19 Dec 2026, note 7: the globe felt slow; it was
     * drawing 24 times a second with nothing moving): 0 is every frame, more is a wait, -1 is nothing of ours (the sky's own movers ask for themselves).
     */
    long nextFrame(long n) {
        if (n - at < 3300 || word > 0 && n - word < WORLD_DONE + 300f || hoursAt > 0 && n - hoursAt < 300 || cityAt > 0 && n - cityAt < 2900) return 0L;
        if (!plain) return n - touched > SLOW ? (long) STEP : 41L;
        if (left > 0) return 0L;      // leaving: every frame
        if (word == 0) return -1L;      // stargazing
        if (n - word < LOCK + 4200f) return 0L;      // the words come in and the < > say hello
        long since = n - Math.max(word + (long) (LOCK + 600f), Math.max(cityAt > 0 ? cityAt + 2000 : 0, hoursAt));      // the city's name, as air() times it
        if (since < 450 || since >= 14000 && since < 15600) return 0L;      // it fades in, or out
        long d = since < 14000 ? 14000 - since : -1L;
        if (n - touched < TWINKLE_FOR) { long tw = TWINKLE - (n - at) % TWINKLE; if (d < 0 || tw < d) d = tw; }      // the lights' next twinkle, for two minutes after a key
        return d;
    }
    /** The city lights twinkle a step at a time, and only for two minutes after a key: then the Earth holds still, as the big sky does. */
    static final long TWINKLE = 420L, TWINKLE_FOR = 120000L;

    // ---- the word ----
    private static final String[] FRIEND = {"friend", "mellon", "ffrind", "cara", "caraid", "ami", "amie", "amigo", "amiga", "amico", "amica", "amiko", "freund",
            "vriend", "vän", "ven", "venn", "ystävä", "sõber", "draugas", "draugs", "przyjaciel", "přítel", "priateľ", "prieten", "prijatelj", "barát", "друг",
            "приятел", "φίλος", "filos", "arkadaş", "dost", "دوست", "صديق", "sadiq", "חבר", "chaver", "haver", "rafiki", "ọrẹ", "aboki", "umngane", "mitra", "मित्र", "दोस्त",
            "বন্ধু", "nanban", "நண்பன்", "朋友", "pengyou", "友達", "友だち", "ともだち", "tomodachi", "친구", "chingu", "bạn", "kaibigan", "teman", "kawan", "sahabat",
            "aikāne", "hoa", "vinur", "sōbrs", "kamarád", "amik", "lagun"};
    static boolean isFriend(String words) {
        if (words == null) return false;
        String w = words.toLowerCase(java.util.Locale.ROOT);
        String[] tok = w.split("[^\\p{L}\\p{M}]+");
        for (String f : FRIEND) {
            if (f.charAt(0) >= 0x3000) { if (w.contains(f)) return true; continue; }      // Chinese, Japanese, Korean: no spaces to split on
            for (String t : tok) if (t.equals(f) || t.equals(f + "s")) return true;
        }
        return false;
    }
    /** Words heard while he waits. */
    void heard(String words, long n) {
        touched = n;
        if (word > 0) return;
        if (words == null) { deaf = n; return; }
        if (isFriend(words)) { word = glowAt = n; deaf = wrong = 0; } else wrong = n;
    }

    // ---- the world ----
    static final String[] CITY = {"Bristol", "Reykjavík", "New York", "Mexico City", "Honolulu", "Los Angeles", "São Paulo", "Lagos", "Cairo", "Nairobi", "Mumbai", "Beijing", "Tokyo", "Sydney", "Auckland"};
    private static final float[] CITY_LAT = {51.45f, 64.15f, 40.71f, 19.43f, 21.3f, 34.05f, -23.55f, 6.52f, 30.04f, -1.29f, 19.08f, 39.9f, 35.68f, -33.87f, -36.85f},
            CITY_LON = {-2.59f, -21.94f, -74f, -99.13f, -157.86f, -118.24f, -46.63f, 3.38f, 31.24f, 36.82f, 72.88f, 116.4f, 139.69f, 151.21f, 174.76f};
    private static final String[] CITY_TZ = {"Europe/London", "Atlantic/Reykjavik", "America/New_York", "America/Mexico_City", "Pacific/Honolulu", "America/Los_Angeles",
            "America/Sao_Paulo", "Africa/Lagos", "Africa/Cairo", "Africa/Nairobi", "Asia/Kolkata", "Asia/Shanghai", "Asia/Tokyo", "Australia/Sydney", "Pacific/Auckland"};
    // ordered west to east for Left and Right, from Bristol
    private static final int[] EAST = {4, 5, 3, 2, 6, 1, 0, 7, 8, 9, 10, 11, 12, 13, 14};
    private int city, cityDir;
    private float lon0, lonFrom, lonTo;
    /** Left or Right on the globe: the next city that way. False when there is no globe. */
    boolean city(int dir, long n) {
        if (!globe) return false;
        touched = n;
        int k = 0; for (int i = 0; i < EAST.length; i++) if (EAST[i] == city) k = i;
        k = (k + dir + EAST.length) % EAST.length; city = EAST[k];
        lonFrom = lon0; lonTo = CITY_LON[city];
        while (lonTo - lonFrom > 180f) lonTo -= 360f;
        while (lonTo - lonFrom < -180f) lonTo += 360f;
        cityAt = n; cityDir = dir;
        return true;
    }

    // ---- drawing ----
    private static final int PN = 46;
    private final float[] pa = new float[PN], pd = new float[PN];
    private final int[] pc = new int[PN];
    private static final int[] PUFF_C = {0xFF808248, 0xFF4E522C, 0xFFE8C052, 0xFFCFCFD8};
    private final PorterDuffColorFilter[] RAINBOW = new PorterDuffColorFilter[12];
    // Grandad's pixel rainbow: his outline, RIM pixels of his drawing wide, each block of it a hue; eight drawings, the hues one block on in each.
    private static final int RIM = 2, BLOCK = 4;
    private final Bitmap[] rims = new Bitmap[8];
    private Bitmap rim(int k) {
        if (rims[k] != null) return rims[k];
        Bitmap src = bonk.toad(2, false); int w = src.getWidth(), h = src.getHeight(), W = w + 2 * RIM, H = h + 2 * RIM;
        int[] in = new int[w * h]; src.getPixels(in, 0, w, 0, 0, w, h);
        int[] o = new int[W * H];
        float[] hh = {0f, 0.75f, 1f};
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int sx = x - RIM, sy = y - RIM;
            if (sx >= 0 && sy >= 0 && sx < w && sy < h && (in[sy * w + sx] >>> 24) > 40) continue;
            boolean near = false;
            for (int dy = -RIM; dy <= RIM && !near; dy++) for (int dx = -RIM; dx <= RIM && !near; dx++) {
                int ax = sx + dx, ay = sy + dy;
                near = ax >= 0 && ay >= 0 && ax < w && ay < h && (in[ay * w + ax] >>> 24) > 40;
            }
            if (!near) continue;
            int blk = (int) ((Math.atan2(y / BLOCK - H / 2 / BLOCK, x / BLOCK - W / 2 / BLOCK) + Math.PI) / (2 * Math.PI) * 24);
            hh[0] = ((blk + k) % 8) * 45f; o[y * W + x] = Color.HSVToColor(hh);
        }
        return rims[k] = Bitmap.createBitmap(o, W, H, Bitmap.Config.ARGB_8888);
    }
    private final Paint tint = new Paint();

    /** Grandad's clues, each giving a little more away (Laurie, 18 Dec 2026: "a maximum of 15 clues, each one more revealing than the last"). Ours, not the books'. */
    // Clues by the design chat (18 Dec 2026), each under 60 characters, each more revealing than the last. Ours, not the books'.
    static final String[] CLUES = {
        "Hrrm. Some doors open to a word, not a hand.",
        "Push it all you like. It is waiting to be spoken to.",
        "The writing on the arch is an invitation, not a lock.",
        "Read it slowly: the door tells you what to say.",
        "You carry the listening button. The door needs it.",
        "Pedo mellon a minno. Old words, kind ones.",
        "Pedo means speak. Minno means enter. And mellon?",
        "Mellon is what you call someone you are glad to see.",
        "Not a stranger. Not a foe. The other one.",
        "It is not a question to answer. It is a word to say.",
        "A word that sounds like summer fruit in the old tongue.",
        "Any tongue will do: amigo, ami, ffrind, rafiki.",
        "Speak the second word on the arch, in your own words.",
        "Hold the button, and greet the door as a pal.",
        "Hold the microphone button, and say: friend."};

    interface Family { void into(Canvas c); }

    void draw(Canvas g, long n, Family fam, android.view.View v) {
        n0 = n;
        float t = n - at, out = cover(n);
        if (!plain) door(g, n, t, out);
        if (globe) world(g, n, out);
        if (!plain) toad(g, n, t, out);
    }

    // The door, redone by the design chat (18 Dec 2026, from-design-chat/2026-12-18-arch-redo.png): a gently pointed arch, each side an arc
    // whose centre sits a quarter of the half-width across the middle; two lines with our own runes between them (runes.json, 48 grid).
    private static final float DX = 960f, DB = 1004f, DS = 600f, WO = 230f, WI = 166f, WM = 198f, K = 0.25f, TX = 1490f;
    private static final float SWEEP = 78.463f;                // each side's arc, springer to apex: cos = -K / (1 + K)
    private static final float DS_TOP = DS - 1.2247f * WO;     // the apex, y 318
    private static final String RUNES = "pedo mellon a minno";
    private static final int LIT = 16;                         // the letters in it
    // On the word, in ms from it: the wand taps, the runes light one by one, moonlight rises inside, a hold, the lines go, the globe comes.
    static final float R0 = 375f, R_GAP = 60f, R_LIGHT = 300f, FILL0 = R0 + (LIT - 1) * R_GAP + R_LIGHT, FILL = 900f, HOLD = 300f,
            GIVE = FILL0 + FILL + HOLD, LINES = 600f, GLOBE = 1200f, DONE = GIVE + GLOBE;
    private void arch(Path p, float w, boolean close) {
        p.reset(); p.moveTo(DX - w, DB); p.lineTo(DX - w, DS);
        float R = (1f + K) * w;
        r.set(DX + K * w - R, DS - R, DX + K * w + R, DS + R); p.arcTo(r, 180f, SWEEP);
        r.set(DX - K * w - R, DS - R, DX - K * w + R, DS + R); p.arcTo(r, 360f - SWEEP, SWEEP);
        p.lineTo(DX + w, DB);
        if (close) p.close();
    }
    private void door(Canvas g, long n, float t, float out) {
        float a = Bonk.soft((t - DOOR) / 1400f) * out;
        if (a <= 0f) return;
        float s = word > 0 ? n - word : -1f;
        float fillU = s < FILL0 ? 0f : 1f - (float) Math.pow(1f - Math.min(1f, (s - FILL0) / FILL), 3);     // E2: fast first
        float lines = s < GIVE ? 1f : 1f - Bonk.soft((s - GIVE) / LINES);                                   // E3
        float trace = s < GIVE ? 1f : 1f - Bonk.soft((s - GIVE) / 1000f);
        if (fillU > 0f && trace > 0f) {          // moonlight rising inside the arch from the ground
            float top = DS - 1.2247f * WI;
            g.save(); g.clipRect(0f, DB - (DB - top + 4f) * fillU, 1920f, DB);
            arch(path, WI, true); fill.setColor(0xFFDDE8FF); fill.setAlpha((int) (153 * trace * out)); g.drawPath(path, fill);
            g.restore();
        }
        if (lines > 0f) {
            float la = a * lines;
            for (int pass = 0; pass < 2; pass++) {        // a 16 px glow at 16%, then the line
                line.setColor(0xFFCCDDFF);
                line.setStrokeWidth(pass == 0 ? 16f : 3f); line.setAlpha((int) ((pass == 0 ? 41 : 230) * la)); arch(path, WO, false); g.drawPath(path, line);
                if (pass == 1) { line.setStrokeWidth(2.5f); line.setAlpha((int) (191 * la)); }
                else line.setStrokeWidth(16f);
                arch(path, WI, false); g.drawPath(path, line);
            }
            line.setStrokeWidth(3f); line.setAlpha((int) (230 * la));          // the capitals at the springers
            g.drawLine(DX - WO, DS, DX - WO - 18f, DS, line); g.drawLine(DX + WO, DS, DX + WO + 18f, DS, line);
            line.setStrokeWidth(2.5f); g.drawLine(DX - WI, DS, DX - WI + 14f, DS, line); g.drawLine(DX + WI, DS, DX + WI - 14f, DS, line);
            line.setStrokeWidth(2f); line.setAlpha((int) (140 * la)); g.drawLine(DX - WO - 26f, DB, DX + WO + 26f, DB, line);
            // the runes, along the band's middle curve, spaced by length, each turned to the curve
            float R = (1f + K) * WM, half = R * (float) Math.toRadians(SWEEP), L = 2f * half;
            int slots = RUNES.length(), lit = 0;
            for (int i = 0; i < slots; i++) {
                char c = RUNES.charAt(i);
                if (c == ' ') continue;
                float glow = s < 0 ? 0f : Bonk.soft((s - R0 - lit * R_GAP) / R_LIGHT);      // E1
                lit++;
                float d = L * (0.06f + 0.88f * (i + 0.5f) / slots), an, cx;
                if (d < half) { an = 180f + (float) Math.toDegrees(d / R); cx = DX + K * WM; }
                else { an = 360f - SWEEP + (float) Math.toDegrees((d - half) / R); cx = DX - K * WM; }
                double ar = Math.toRadians(an);
                g.save(); g.translate(cx + (float) Math.cos(ar) * R, DS + (float) Math.sin(ar) * R); g.rotate(an + 90f); g.scale(0.95f, 0.95f); g.translate(-24f, -24f);
                line.setColor(0xFFBFD6FF);
                line.setStrokeWidth(9f / 0.95f); line.setAlpha((int) ((46 + 76 * glow) * la)); rune(g, c);
                line.setStrokeWidth(3f / 0.95f); line.setAlpha((int) ((153 + 102 * glow) * la)); rune(g, c);
                g.restore();
            }
        }
        float allLit = s < 0 ? 0f : Bonk.soft((s - R0) / (FILL0 - R0));
        float breathe = s < 0 ? 1f + 0.06f * (float) Math.sin(t * 0.00157f) : 1f;      // 6% over 4 s, until the word
        star(g, DX, DS_TOP - 54f, (22f + 4f * allLit) * breathe, 0xFFEAF2FF, a * (s < GIVE ? 1f : lines));
    }
    // Our runes (design chat, runes.json): 0 a line x1 y1 x2 y2, 1 an arc cx cy r from to (degrees clockwise from 3 o'clock), on a 48 grid.
    private static final String RUNE_KEYS = "pdmnleoai";
    private static final float[][] RUNE = {
        {0, 22, 6, 22, 44, 0, 22, 8, 36, 17, 0, 36, 17, 22, 26},
        {0, 26, 4, 26, 42, 0, 26, 24, 12, 33, 0, 12, 33, 26, 42},
        {0, 6, 20, 42, 20, 1, 15, 20, 7, 0, 180, 1, 31, 20, 7, 0, 180, 1, 42, 24, 4, -90, 180},
        {0, 10, 20, 36, 20, 1, 23, 20, 8, 0, 180, 1, 36, 24, 4, -90, 180},
        {0, 24, 10, 24, 42, 1, 18, 10, 6, 0, 270, 0, 24, 42, 32, 37},
        {1, 20, 30, 4, 180, 360, 1, 28, 30, 4, 0, 180},
        {1, 22, 30, 5, 0, 360, 0, 27, 30, 34, 23},
        {0, 17, 34, 24, 25, 0, 24, 25, 31, 34},
        {0, 24, 24, 24, 35}};
    private void rune(Canvas g, char c) {
        int k = RUNE_KEYS.indexOf(c);
        if (k < 0) return;
        float[] s = RUNE[k];
        for (int i = 0; i < s.length; ) {
            if (s[i] == 0) { g.drawLine(s[i + 1], s[i + 2], s[i + 3], s[i + 4], line); i += 5; }
            else { float rr = s[i + 3]; r.set(s[i + 1] - rr, s[i + 2] - rr, s[i + 1] + rr, s[i + 2] + rr); g.drawArc(r, s[i + 4], s[i + 5] - s[i + 4], false, line); i += 6; }
        }
    }

    private final float[] hsv = new float[3];

    /** Grandad: a puff of pixels, then him, asking. The word: he taps the air behind him and the globe opens there. On the toads' clock. */
    private void toad(Canvas g, long n, float t, float out) {
        float q = t - t % STEP;
        if (q >= PUFF && q < PUFF + 500f) {
            float u = (q - PUFF) / 500f;
            for (int i = 0; i < 14; i++) {
                float d = pd[i] * (0.3f + 0.9f * (float) Math.sqrt(u)), x = TX + (float) Math.cos(pa[i]) * d, y = 840f + (float) Math.sin(pa[i]) * d * 0.7f;
                fill.setColor(PUFF_C[pc[i]]); fill.setAlpha((int) (255 * (1f - u) * out));
                float z = 14f * (1f - 0.6f * u); g.drawRect(x - z, y - z, x + z, y + z, fill);
            }
        }
        if (q < TOAD) return;
        bonk.boil(n);
        long since = word > 0 ? n - word : -1;
        float sc = 3.5f, tw = 104f * sc, th = 98f * sc, x = TX - tw / 2f, y = 1010f - th;
        if (wrong > 0 && n - wrong < 700) x += ((long) ((n - wrong) / STEP) % 2 == 0 ? -10f : 10f);     // no: a shake of the head
        boolean shut = (q % 3100f) < 250f;
        majesty(g, q, x + tw / 2f, y + th * 0.3f, out);
        long gl = glowAt > 0 ? n - glowAt : -1;
        boolean glowing = gl >= 0 && gl < 2000;
        bonk.glow(g, x + tw / 2f, y + th * 0.55f, tw, out);
        if (glowing) {      // design: a pixel rainbow, one of his pixels wide round his outline, the hues stepping round on his 8 fps beat
            float ga = gl < 1500 ? 1f : 1f - Bonk.soft((gl - 1500f) / 500f); int step = (int) (gl / STEP);
            Bitmap rim = rim(step % 8);
            px.setAlpha((int) (255 * ga * out));
            float pad = RIM * tw / (rim.getWidth() - 2 * RIM);
            r.set(x - pad, y - pad, x + tw + pad, y + th + pad); g.drawBitmap(rim, null, r, px);
        }
        px.setAlpha((int) (255 * out));
        r.set(x, y, x + tw, y + th); g.drawBitmap(bonk.toad(2, shut), null, r, px);
        // his wand: resting, then up, then the tap behind him, up and to the right
        float hx = x + tw * 0.14f, hy = y + th * 0.6f, tx = DX, ty = DS + 40f, len = 230f, a;
        long ws = since < 0 ? -1 : since - (long) (STRIP0 - 375f);    // the wand taps the circle round the stars, and the rainbow runs round it from there
        if (eggKnown) { float best = Float.MAX_VALUE; for (int i = 0; i < 72; i++) { float d = (eggX[i] - hx) * (eggX[i] - hx) + (eggY[i] - hy) * (eggY[i] - hy); if (d < best) { best = d; eggTap = i; } } tx = eggX[eggTap]; ty = eggY[eggTap]; }
        else { tx = ringX; ty = ringY; }
        if (ws < 0) a = -1.95f; else if (ws < 250) a = -2.3f; else if (ws < 375) a = -2.7f; else a = (float) Math.atan2(ty - hy, tx - hx);
        if (ws >= 375) len = (float) Math.min(260.0, Math.hypot(tx - hx, ty - hy));
        if (ws >= 1600) a = -1.95f;
        float ex = hx + (float) Math.cos(a) * len, ey = hy + (float) Math.sin(a) * len;
        line.setColor(0xFF6B4A2B); line.setStrokeWidth(10f); line.setAlpha((int) (255 * out)); g.drawLine(hx, hy, ex, ey, line);
        long tap = ws >= 375 ? ws - 375 : gl;            // design: on a tap the star goes white for one frame, then back through gold
        int sc0 = 0xFFFFE27A;
        if (tap >= 0 && tap < 250) sc0 = tap < 40 ? 0xFFFFFFFF : mix(0xFFFFFFFF, 0xFFFFE27A, (tap - 40f) / 210f);
        star(g, ex, ey, 20f, sc0, out);
        if (ws >= 375 && ws < 900) {      // the tap: a ring from the tip
            float u = (ws - 375f) / 525f;
            line.setColor(0xFFFFFFFF); line.setStrokeWidth(4f * (1f - u) + 1f); line.setAlpha((int) (255 * (1f - u) * out));
            g.drawCircle(tx, ty, 20f + 140f * u, line);
        }
        // what he says
        String say; long sayAt;
        if (since >= 0) { say = since < LOCK ? "Welcome, friend." : null; sayAt = word; }
        else if (deaf > 0 && n - deaf < 6000) { say = "I cannot hear you. Nothing that turns sound into words is answering."; sayAt = deaf; }
        else if (wrong > 0 && n - wrong < 2600) { say = "That is not the word."; sayAt = wrong; }
        else if (clue > 0) { say = CLUES[clue - 1]; sayAt = clueAt; }
        else { say = "Hrrm. A door among the stars, and words on it. Can you read them?"; sayAt = at + ASK; }
        if (say != null && q >= ASK) bubble(g, say, Math.max(0f, n - sayAt), x + tw * 0.5f, y + 6f, out);
        if (since < 0 && q >= ASK + 1400f) {
            text.setColor(0xFFDCE6F8); text.setAlpha((int) (200 * Bonk.soft((q - ASK - 1400f) / 600f) * out));
            g.drawText(clue >= CLUES.length ? "Back: home" : "OK: a clue from grandad  ·  Back: home", 960f, 1058f, text);
        }
        if (since >= 0 && !globe && since >= 375) globe = true;
    }

    // Grandad in his glory (Laurie, 18 Dec 2026: "lighter, more majestic and surrounded by god rays"): a pale halo, and rays fanning up
    // from behind his head, turning very slowly (the light is always slow here). Rebuilt on the toads' clock only.
    private final Path rays = new Path(); private float raysQ = -1f, raysX, raysY;
    private android.graphics.RadialGradient rayInk, haloInk;
    private final Paint rayP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private long n0;
    private void majesty(Canvas g, float q, float cx, float cy, float out) {
        float a = Bonk.soft((q - TOAD) / 1200f) * out;
        if (a <= 0f) return;
        if (rayInk == null || cx != raysX || cy != raysY) {
            raysX = cx; raysY = cy; raysQ = -1f;
            rayInk = new android.graphics.RadialGradient(cx, cy, 760f, new int[] {0x38FFF4D6, 0x00FFF4D6}, null, android.graphics.Shader.TileMode.CLAMP);
            haloInk = new android.graphics.RadialGradient(cx, cy, 300f, new int[] {0x55FFF8E4, 0x22FFF2D0, 0x00FFF0C8}, new float[] {0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        }
        if (q != raysQ) {
            raysQ = q; rays.rewind();
            double turn = Math.toRadians(q / 2000f), half = Math.toRadians(1.5);      // design: 7 thin rays, 3 degrees wide, turning as one, 1 degree every 2 s
            for (int i = 0; i < 7; i++) {
                double mid = -Math.PI + (i + 0.5) * Math.PI / 7 + turn % (Math.PI / 7);
                rays.moveTo(cx, cy);
                rays.lineTo(cx + (float) Math.cos(mid - half) * 900f, cy + (float) Math.sin(mid - half) * 900f);
                rays.lineTo(cx + (float) Math.cos(mid + half) * 900f, cy + (float) Math.sin(mid + half) * 900f);
                rays.close();
            }
        }
        rayP.setShader(haloInk); rayP.setAlpha((int) (255 * a)); g.drawCircle(cx, cy, 300f, rayP);
        int rc = -1; if (word > 0 && n0 - word >= LOCK) { rc = g.save(); circ.rewind(); circ.addCircle(GX, GY, GR + 3f, Path.Direction.CW); g.clipPath(circ, android.graphics.Region.Op.DIFFERENCE); }      // the rays pass behind the world
        rayP.setShader(rayInk); g.drawPath(rays, rayP);
        if (rc >= 0) g.restoreToCount(rc);
        rayP.setShader(null);
    }

    /** A speech bubble in the toad room's own manner: cream, a brass edge with his name on it, typed in, its tail down to him. */
    private void bubble(Canvas g, String say, float age, float ax, float ay, float out) {
        int shown = Math.min(say.length(), (int) (age / 32f));
        if (shown <= 0) return;
        String[] rows = wrap(say, 24);
        mono.setTextSize(34f);
        float w = 0; for (String s : rows) w = Math.max(w, mono.measureText(s));
        float bw = w + 64f, bh = rows.length * 46f + 50f, bx = Math.max(20f, Math.min(1900f - bw, ax - bw / 2f)), by = ay - bh - 78f;
        fill.setColor(0xFFF0E6CC); fill.setAlpha((int) (250 * out)); r.set(bx, by, bx + bw, by + bh); g.drawRect(r, fill);
        line.setColor(0xFFC8AA5A); line.setStrokeWidth(4f); line.setAlpha((int) (255 * out)); g.drawRect(r, line);
        float t0 = Math.max(bx + 20f, Math.min(bx + bw - 56f, ax - 18f));
        path.reset(); path.moveTo(t0, by + bh - 2f); path.lineTo(t0 + 36f, by + bh - 2f); path.lineTo(ax, ay - 8f); path.close();
        g.drawPath(path, fill); g.drawLine(t0, by + bh, ax, ay - 8f, line); g.drawLine(t0 + 36f, by + bh, ax, ay - 8f, line);
        mono.setTextSize(24f); fill.setColor(0xFFF0E6CC); float nw = mono.measureText(" grandad ");
        g.drawRect(bx + 24f, by - 14f, bx + 24f + nw, by + 14f, fill);
        mono.setColor(0xFF8A6A2A); mono.setAlpha((int) (255 * out)); g.drawText(" grandad ", bx + 24f, by + 8f, mono);
        mono.setTextSize(34f); mono.setColor(0xFF2A2230); mono.setAlpha((int) (255 * out));
        int left = shown;
        for (int i = 0; i < rows.length && left > 0; i++) {
            String s = rows[i].substring(0, Math.min(rows[i].length(), left));
            g.drawText(s, bx + 32f, by + 56f + i * 46f, mono);
            left -= rows[i].length() + 1;
        }
    }
    private static String[] wrap(String s, int width) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        StringBuilder row = new StringBuilder();
        for (String w : s.split(" ")) {
            if (row.length() > 0 && row.length() + 1 + w.length() > width) { out.add(row.toString()); row.setLength(0); }
            if (row.length() > 0) row.append(' ');
            row.append(w);
        }
        if (row.length() > 0) out.add(row.toString());
        return out.toArray(new String[0]);
    }

    private void star(Canvas g, float x, float y, float rad, int col, float a) {
        path.reset();
        for (int i = 0; i < 10; i++) {
            double an = -Math.PI / 2 + i * Math.PI / 5; float rr = i % 2 == 0 ? rad : rad * 0.45f;
            float px0 = x + (float) Math.cos(an) * rr, py0 = y + (float) Math.sin(an) * rr;
            if (i == 0) path.moveTo(px0, py0); else path.lineTo(px0, py0);
        }
        path.close(); fill.setColor(col); fill.setAlpha((int) (255 * a)); g.drawPath(path, fill);
    }

    /** The world, as lines: its meridians and parallels, where the day ends now, and the cities; one of them chosen. */
    // ---- the world: the star wheel's circle becomes the globe (Laurie, 18 Dec 2026) ----
    // "There's a circle that you've put around the stars. That's the circle that should become the globe via a beautiful strip of rainbow
    // magic, and then elegantly, gently, over 6 seconds ... super duper dramatic and fun, but also make it very clear that it's the world map".
    // From the word, in ms: a rainbow strip runs round the star wheel's horizon (the circle round the stars); the circle draws in to the
    // globe's size; it locks with a flash, a jolt and a short glitch (the crack's own vocabulary); the land traces on, night falls on it,
    // and the cities light up. Then Left and Right go between cities, Up and Down turn the hours.
    // It starts as the door fills with moonlight and takes about six seconds in all (Laurie: "elegantly, gently, over 6 seconds").
    static final float STRIP0 = GIVE - 1000f, MORPH0 = GIVE, LOCK = GIVE + 2300f, LITW = GIVE + 3600f, WORLD_DONE = GIVE + 4800f;      // panel: a longer draw-in (2 s); the lock stays on the sound's hit, 3.3 s after the strip starts
    private static final float GX = 960f, GY = 380f, GR = 255f;
    final float[] eggX = new float[73], eggY = new float[73];       // the circle round the stars, on the screen (GridView fills it each frame)
    boolean eggKnown;
    private int eggTap;
    private int hoursOff;                                              // Up and Down: hours from now
    private long hoursAt;
    private final WorldWeather ww = new WorldWeather(CITY_LAT, CITY_LON);
    private final Path egg = new Path(), land = new Path(), landEdge = new Path();
    private float landKey = Float.NaN, landLen = 1f;
    private final android.graphics.PathMeasure pm = new android.graphics.PathMeasure();

    /** 0 to 1 as the rainbow strip takes the sky's own circle over (GridView fades its line by this). */
    float eggTaken(long n) {
        if (plain && left > 0) {
            float p = (n - left) / (float) LEAVE;
            return leaveTaken * (1f - Bonk.soft((p - 0.7f) / 0.3f));
        }
        return word > 0 ? Bonk.soft((n - word - STRIP0) / 500f) : 0f;
    }
    float eggBrightness(long n) {
        return plain && word > 0 && left > 0
                ? 1f - (1f - 46f / 110f) * Bonk.soft((n - left) / (float) LEAVE) : 1f;
    }
    private float worldMorph(long n) {
        if (word == 0) return 0f;
        if (plain && left > 0) return leaveMorph * (1f - Bonk.soft((n - left) / (0.7f * LEAVE)));
        float s = n - word;
        return plain ? GridView.ease(Math.max(0f, Math.min(1f, (s - STRIP0 - 200f) / (P_SKIN - STRIP0 - 200f))))
                : s < MORPH0 ? 0f : Bonk.soft((s - MORPH0) / (LOCK - 250f - MORPH0));
    }
    /** 0 to 1 as the family step back (down) to make room for the world. */
    float worldIn(long n) { return word > 0 ? Bonk.soft((n - word - LITW) / 900f) : 0f; }      // after the fill: one mover at a time
    /** The globe is up and listening to Left, Right, Up and Down. */
    boolean worldReady(long n) { return word > 0 && n - word >= LITW; }
    /** Up and Down: an hour later or earlier, from a day back to two days on. */
    boolean hours(int d, long n) {
        if (!worldReady(n)) return false;
        int h = Math.max(-24, Math.min(48, hoursOff + d));
        if (h == hoursOff) return false;
        hoursOff = h; hoursAt = touched = n; sunAt = 0; timeWords = null;
        return true;
    }
    private long worldMs() { return System.currentTimeMillis() + hoursOff * 3600000L; }
    /** The camera's shake for GridView, as the circle locks: x, y, degrees. */
    void shake(long n, float[] o) {
        o[0] = o[1] = o[2] = 0f;
        if (word == 0 || plain) return;      // the crack's jolt only: the Earth born from the stars never wobbles (Laurie, 19 Dec 2026)
        float v = n - word - LOCK;
        if (v < 0f || v > 900f) return;
        if (v < 60f) { o[0] = 26f; o[1] = -18f; o[2] = 0.9f; return; }
        float d = (float) Math.exp(-(v - 60f) / 220f), w = (v - 60f) / 1000f;
        o[0] = 22f * d * (float) Math.sin(w * 6.2832 * 7.5); o[1] = 14f * d * (float) Math.sin(w * 6.2832 * 9.1 + 1.3); o[2] = 0.7f * d * (float) Math.sin(w * 6.2832 * 5.3);
    }

    private void world(Canvas g, long n, float out) {
        if (word == 0) return;      // stargazing: no world until it is asked for
        float s = (plain && left > 0 ? left : n) - word;
        if (s < STRIP0) return;
        if (s >= MORPH0 - 200f) ww.want();
        float ecx0 = 0f, ecy0 = 0f, er = 0f; for (int i = 0; i < 72; i++) { ecx0 += eggX[i]; ecy0 += eggY[i]; } ecx0 /= 72f; ecy0 /= 72f;
        for (int i = 0; i < 72; i++) er += (float) Math.hypot(eggX[i] - ecx0, eggY[i] - ecy0); er /= 72f;
        // Laurie, 18 Dec 2026, evening: the plain way in has no door and no grandad. The circle round the stars is reskinned where it is,
        // big, "as if by rainbow pixel magic", and then "we sort of gently, slowly zoom out" to the globe.
        if (plain) { gx = 960f; gy = 520f; gr = PR; }      // Laurie, late: "when the rainbow line comes around the globe, we want the globe to be fully visible on screen"
        else { gx = GX; gy = GY; gr = GR; }
        // 1. the strip of rainbow running round the circle, then the circle drawing in to the globe
        float mo = worldMorph(n);
        egg.rewind();
        float ecx = 0f, ecy = 0f; for (int i = 0; i < 72; i++) { ecx += eggX[i]; ecy += eggY[i]; } ecx /= 72f; ecy /= 72f;
        for (int i = 0; i < 73; i++) {
            // each point of the circle keeps its own direction from the middle as it draws in, so the ring never twists
            double th = eggKnown ? Math.atan2(eggY[i] - ecy, eggX[i] - ecx) : Math.toRadians(i * 5.0 - 90.0);
            float tx = gx + gr * (float) Math.cos(th), ty = gy + gr * (float) Math.sin(th);
            float ex = eggKnown ? eggX[i] : tx + (tx - gx) * 2.2f, ey = eggKnown ? eggY[i] : ty + (ty - gy) * 2.2f;
            float x = ex + (tx - ex) * mo, y = ey + (ty - ey) * mo;
            if (i == 0) egg.moveTo(x, y); else egg.lineTo(x, y);
        }
        float cool = s < LOCK ? 0f : Bonk.soft((s - LOCK) / (LITW - LOCK));      // the rainbow cools to moonlight once the world is there
        if (plain) {
            circleIn(g, s, out, eggTaken(n) * eggBrightness(n));
        }
        else if (cool < 1f) {
            line.setStrokeWidth(2.5f); line.setColor(0xFFDCE6F8); line.setAlpha((int) (120 * (1f - cool) * out)); g.drawPath(egg, line);      // the circle itself, still there under the rainbow
            pm.setPath(egg, false); float L = pm.getLength();
            float grow = Bonk.soft((s - STRIP0) / 1600f), len = L * (0.12f + 0.88f * Math.max(grow * 0.5f, mo)), head = L * (eggTap / 72f + ((s - STRIP0) / 1000f) * (0.35f + 0.65f * mo + 0.4f * mo * mo)) % L;
            int seg = 36;
            for (int k = 0; k < seg; k++) {
                float u0 = head - len * k / seg, u1 = head - len * (k + 1) / seg;
                if (u0 < 0f) { u0 += L; u1 += L; }
                if (u1 < 0f) u1 = 0f;
                seg(u0, u1);
                hsv[0] = (k * 300f / seg + s * 0.12f) % 360f; hsv[1] = 0.75f; hsv[2] = 1f;
                float a = (1f - (float) k / seg * 0.6f) * (1f - cool) * out;
                line.setColor(Color.HSVToColor(hsv));
                line.setStrokeWidth(20f); line.setAlpha((int) (60 * a)); g.drawPath(stripP, line);
                line.setStrokeWidth(8f); line.setAlpha((int) (240 * a)); g.drawPath(stripP, line);
            }
        }
        if (s < (plain ? P_SKIN : LOCK)) return;
        // 2. the lock: a flash, a jolt (GridView), split rings and neon bars, as the crack has them
        float v = s - LOCK;
        if (!plain && v >= 0f && v < 260f) { float fl = v < 60f ? v / 60f : 1f - (v - 60f) / 200f; g.drawColor(((int) (90 * fl * out)) << 24 | 0xFFFFFF); }      // ONE soft flash, 0.26 s, under 40% white (photosensitivity: never more than one)
        if (!plain && v >= 0f && v < 220f) {      // plain: no crack, the sweep is the moment (design, 18 Dec 2026)
            float sp = 10f * (1f - v / 220f);
            line.setStrokeWidth(4f);
            line.setColor(0xFFFF2BD6); line.setAlpha((int) (200 * out)); g.drawCircle(gx - sp, gy, gr, line);
            line.setColor(0xFF2BF3FF); g.drawCircle(gx + sp, gy, gr, line);
            any.setSeed(word);      // the same three bars the whole time, fading: they must not flicker
            for (int k = 0; k < 3; k++) {
                fill.setColor(new int[] {0xFFFF2BD6, 0xFF2BF3FF, 0xFF7CFF4E, 0xFFFFD02B}[any.nextInt(4)]); fill.setAlpha((int) ((80 + any.nextInt(120)) * out * (1f - v / 220f)));
                float y = gy - gr + any.nextFloat() * 2f * gr; g.drawRect(0f, y, 1920f, y + 2f + any.nextFloat() * 14f, fill);
            }
        }
        // 3. the world: sea, land tracing on, night falling across it, the lights of the cities
        if (n - sunAt > 1000L) { sunAt = n; sunNow(); timeWords = null; }
        if (cityAt > 0) { float u = Math.min(1f, (n - cityAt) / 2800f); u = 0.5f - 0.5f * (float) Math.cos(Math.PI * u); lon0 = lonFrom + (lonTo - lonFrom) * u; }      // Laurie: softer and slower, a gentle sine over 2.8 s
        float vf = plain ? s - P_SKIN + 600f : v;      // plain: the blocks show it, so it is there at once
        float lat0 = 18f, fillA = Bonk.soft(vf / 900f) * out, trace = Bonk.soft(vf / 1300f);
        float key = lon0 * 7919f + lat0 + gx * 3.1f + gy * 5.3f + gr * 11.7f;
        if (key != landKey) {
            landKey = key; land.rewind(); landEdge.rewind();
            for (float[] r : Land.RINGS) {
                for (int i = 0; i < r.length; i += 2) {
                    boolean vis = project(r[i], r[i + 1], lat0, gx, gy, gr);
                    float x = pjx, y = pjy;
                    if (!vis) { float dx = x - gx, dy = y - gy, d = (float) Math.hypot(dx, dy); if (d > 0.01f) { x = gx + dx / d * gr; y = gy + dy / d * gr; } }
                    if (i == 0) { land.moveTo(x, y); landEdge.moveTo(x, y); } else { land.lineTo(x, y); landEdge.lineTo(x, y); }
                }
                land.close(); landEdge.close();
            }
            pm.setPath(landEdge, false); float L = 0f; do { L += pm.getLength(); } while (pm.nextContour()); landLen = Math.max(1f, L);
            grid.rewind(); equator.rewind();
            for (int lon = -180; lon < 180; lon += 30) curve(grid, gx, gy, gr, lat0, true, lon);
            for (int lat = -60; lat <= 60; lat += 30) curve(lat == 0 ? equator : grid, gx, gy, gr, lat0, false, lat);
        }
        float rs = plain ? (s - P_SKIN) / (LOCK + 300f - P_SKIN) : 2f;      // the reskin, 0 to 1: blocks of the world appear in a scatter
        int rv = -1;
        float head = rs * 1.22f;
        if (plain && rs < 1.21f) {      // Laurie, 18 Dec 2026, late: no pixels. A wipe like the launcher's transitions, in all the brand's colours:
            blocks.rewind();               // the Earth is uncovered clockwise from 12 o'clock behind a soft band of grandad's seven hues
            r.set(gx - gr - 4f, gy - gr - 4f, gx + gr + 4f, gy + gr + 4f);
            if (head >= 0.999f) blocks.addCircle(gx, gy, gr + 4f, Path.Direction.CW);      // a 360° arc is drawn as nothing: the whole circle, then
            else { blocks.moveTo(gx, gy); blocks.arcTo(r, -90f, Math.max(0.1f, 360f * head), false); blocks.close(); }
            rv = g.save(); g.clipPath(blocks);
        } else if (rs < 1.15f) {
            blocks.rewind(); for (Path fp : fronts) fp.rewind(); any.setSeed(word * 31L);
            float B = 40f; int nb = (int) Math.ceil(2f * gr / B);
            for (int by = 0; by < nb; by++) for (int bx = 0; bx < nb; bx++) {
                float x0 = gx - gr + bx * B, y0 = gy - gr + by * B, dx = x0 + B / 2f - gx, dy = y0 + B / 2f - gy;
                // design 2a (18 Dec 2026): an ordered sweep from 12 o'clock, clockwise, with a leading band 16% wide; each block coloured
                // by its ring from the middle, so the band reads as grandad's rainbow arcs, red outermost. Steady colours: no flicker.
                float ang = (float) (Math.atan2(dx, -dy) / (2 * Math.PI)); if (ang < 0f) ang += 1f;
                float dr = (float) Math.hypot(dx, dy);
                if (dr > gr + B * 0.75f) continue;
                if (ang < head - 0.16f) blocks.addRect(x0, y0, x0 + B, y0 + B, Path.Direction.CW);
                else if (ang < head) { int ring = (int) ((gr - dr) / B); fronts[Math.max(0, ring) % 7].addRect(x0 + 2f, y0 + 2f, x0 + B - 2f, y0 + B - 2f, Path.Direction.CW); }
            }
            rv = g.save(); g.clipPath(blocks);
        }
        Bitmap real = plain ? realEarth(n) : null;
        if (real != null) {      // the Earth as it is, lit by the sun now (Globe): no flat sea, land or grid
            px.setAlpha((int) (255 * fillA)); px.setFilterBitmap(true); r.set(gx - gr, gy - gr, gx + gr, gy + gr); g.drawBitmap(real, null, r, px); px.setFilterBitmap(false);
        } else {
        fill.setColor(0xFF1B4C96); fill.setAlpha((int) (255 * fillA)); g.drawCircle(gx, gy, gr, fill);
        }
        int cl = g.save(); circ.rewind(); circ.addCircle(gx, gy, gr, Path.Direction.CW); g.clipPath(circ);
        if (real == null) {
        fill.setColor(0xFF6FB25C); fill.setAlpha((int) (255 * fillA * Bonk.soft((vf - 500f) / 900f))); g.drawPath(land, fill);
        line.setStrokeWidth(1.4f); line.setColor(0xFF9FB8E8); line.setAlpha((int) (60 * fillA)); g.drawPath(grid, line);
        Bitmap lit = earth(lat0);
        px.setAlpha((int) (255 * fillA)); px.setFilterBitmap(true); r.set(gx - gr, gy - gr, gx + gr, gy + gr); g.drawBitmap(lit, null, r, px); px.setFilterBitmap(false);
        }
        g.restoreToCount(cl);
        if (rv >= 0 && plain) {
            g.restoreToCount(rv);
            if (head > 0f && head < 1.22f) {      // the band: clear at its tail, the seven hues, brightest at the leading edge
                if (wipe == null) {
                    // design: band 22% of the turn, seven flat hues, each in five flat soft steps (hard stops, no smear); the tail melts in
                    int steps = 35; int[] cs = new int[steps * 2 + 2]; float[] ps = new float[steps * 2 + 2];
                    for (int k = 0; k < steps; k++) {
                        int h = k / 5, st = k % 5; float tailA = Math.min(1f, (k + 1) / 12f);      // the first few steps fade up from nothing
                        int c = BANDS[6 - h], a = Math.round(255f * tailA * (0.72f + 0.07f * st));
                        cs[2 * k] = cs[2 * k + 1] = a << 24 | (c & 0xFFFFFF);
                        ps[2 * k] = 0.22f * k / steps; ps[2 * k + 1] = 0.22f * (k + 1) / steps - 0.0001f;
                    }
                    cs[steps * 2] = cs[steps * 2 + 1] = 0; ps[steps * 2] = 0.22f; ps[steps * 2 + 1] = 1f;
                    wipe = new android.graphics.SweepGradient(0f, 0f, cs, ps);
                }
                wipeM.setRotate(-90f + 360f * (head - 0.22f)); wipeM.postTranslate(gx, gy); wipe.setLocalMatrix(wipeM);
                fill.setShader(wipe); fill.setAlpha((int) (185 * out));
                int c3 = g.save(); g.clipPath(circ); g.drawCircle(gx, gy, gr, fill); g.restoreToCount(c3);
                fill.setShader(null);
            }
        } else if (rv >= 0) {
            g.restoreToCount(rv);
            int c3 = g.save(); g.clipPath(circ);      // the front of the reskin: blocks of rainbow, our own pixels
            for (int h = 0; h < 7; h++) { fill.setColor(BANDS[h]); fill.setAlpha((int) (225 * out)); g.drawPath(fronts[h], fill); }      // design's seven rainbow hues, one per block
            g.restoreToCount(c3);
        }
        if (trace > 0f && rs >= 1f && real == null) {       // the coast traces on, then stays as a fine bright edge
            line.setStrokeWidth(2f); line.setColor(0xFFE8F4D8); line.setAlpha((int) (150 * out));
            if (trace < 1f) line.setPathEffect(new android.graphics.DashPathEffect(new float[] {landLen * trace, landLen}, 0f));
            int c2 = g.save(); g.clipPath(circ); g.drawPath(landEdge, line); g.restoreToCount(c2);
            line.setPathEffect(null);
        }
        if (real != null) {      // plain: during the sweep one fine edge only (design: 2 px, white at 45%); then the air and the city's word
            if (rs < 1f) { line.setStrokeWidth(2f); line.setColor(0xFFFFFFFF); line.setAlpha((int) (115 * out)); g.drawCircle(gx, gy, gr, line); return; }
            air(g, out); return;
        }      // plain: the air round the Earth and one quiet word for the city, nothing else
        float ov = v >= 0f && v < 300f ? 1f + 0.04f * (float) Math.sin(Math.PI * v / 300f) : 1f;      // the ring overshoots 4% and settles
        line.setStrokeWidth(cool < 1f ? 8f - 3f * cool : 5f); line.setColor(cool < 1f ? mix(0xFFFFD0F0, 0xFFDCE6F8, cool) : 0xFFDCE6F8); line.setAlpha((int) (235 * out)); g.drawCircle(gx, gy, gr * ov, line);
        float lights = Bonk.soft((s - LITW) / 1000f) * out;
        if (lights > 0f) for (int i = 0; i < LIGHTS.length; i += 2) {
            if (!project(LIGHTS[i], LIGHTS[i + 1], lat0, gx, gy, gr)) continue;
            double[] q = vec(LIGHTS[i], LIGHTS[i + 1]); double d = q[0] * sunV[0] + q[1] * sunV[1] + q[2] * sunV[2];
            if (d > 0.05) continue;
            float on = Bonk.soft((s - LITW - (i * 37 % 900)) / 300f), na = (float) Math.min(1.0, (0.05 - d) / 0.15) * lights * on;
            fill.setColor(0xFFFFC870); fill.setAlpha((int) (80 * na)); g.drawCircle(pjx, pjy, 6.5f, fill);
            fill.setColor(0xFFFFF0C0); fill.setAlpha((int) (240 * na)); g.drawCircle(pjx, pjy, 2.4f, fill);
        }
        for (int i = 0; i < CITY.length; i++) {        // the cities you can go to: a small ring; the chosen one bright
            if (!project(CITY_LAT[i], CITY_LON[i], lat0, gx, gy, gr)) continue;
            line.setStrokeWidth(i == city ? 3f : 1.6f); line.setColor(i == city ? 0xFFFFFFFF : 0xFFDCE6F8); line.setAlpha((int) ((i == city ? 255 : 150) * lights));
            g.drawCircle(pjx, pjy, i == city ? 13f + 2f * (float) Math.sin(n * 0.005f) : 6f, line);
        }
        // 4. the words: it is the world; where, when, and the weather there, simply
        float wa = Bonk.soft((s - (plain ? LOCK + 3300f : LITW + 200f)) / 700f) * out;      // plain: the words wait for the zoom out
        if (wa <= 0f) return;
        text.setTextSize(32f); text.setColor(0xFFF4F2FF); text.setAlpha((int) (235 * wa));
        g.drawText(hoursOff == 0 ? "The world, now" : hoursOff > 0 ? "The world, in " + hoursOff + (hoursOff == 1 ? " hour" : " hours") : "The world, " + (-hoursOff) + (hoursOff == -1 ? " hour ago" : " hours ago"), GX, GY - GR - 34f, text);
        if (timeWords == null || timeCity != city) {
            timeCity = city;
            java.util.Calendar lc = java.util.Calendar.getInstance(zone(city)); lc.setTimeInMillis(worldMs());
            int h = lc.get(java.util.Calendar.HOUR_OF_DAY), mi = lc.get(java.util.Calendar.MINUTE);
            timeWords = (h < 10 ? "0" : "") + h + ":" + (mi < 10 ? "0" : "") + mi + " " + lc.getDisplayName(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.LONG, java.util.Locale.UK) + ", " + (dayAt[city] ? "daytime" : "night-time");
        }
        float ty0 = GY + GR + 74f;
        text.setTextSize(56f); text.setColor(0xFFF4F2FF); text.setAlpha((int) (255 * wa)); g.drawText(CITY[city], GX, ty0, text);
        // < and > either side of the name: they nudge out 6 px when pressed, so it is plain that Left and Right change the city
        float hello = s - LITW - 500f, beat = hello > 0f && hello < 1200f ? 10f * (float) Math.abs(Math.sin(Math.PI * hello / 600f)) : 0f;      // both nudge out twice as the world arrives
        float half = text.measureText(CITY[city]) / 2f + 52f, push = cityAt > 0 ? 8f * (1f - Bonk.soft((n - cityAt) / 300f)) : 0f;
        line.setStrokeWidth(5f); line.setColor(0xFFF4F2FF); line.setAlpha((int) (235 * wa)); line.setStrokeCap(Paint.Cap.ROUND);
        float cy0 = ty0 - 19f, lx = GX - half - beat - (cityDir < 0 ? push : 0f), rx = GX + half + beat + (cityDir > 0 ? push : 0f);
        g.drawLine(lx + 14f, cy0 - 20f, lx, cy0, line); g.drawLine(lx, cy0, lx + 14f, cy0 + 20f, line);
        g.drawLine(rx - 14f, cy0 - 20f, rx, cy0, line); g.drawLine(rx, cy0, rx - 14f, cy0 + 20f, line); line.setStrokeCap(Paint.Cap.BUTT);
        text.setTextSize(32f); text.setColor(0xFFDCE6F8); text.setAlpha((int) (235 * wa)); g.drawText(timeWords, GX, ty0 + 46f, text);
        String wx = ww.at(city, worldMs()); int age = ww.age();
        String wline = wx != null ? wx + (age >= 60 ? "  (asked " + age / 60 + " h ago)" : "") : ww.failed ? "weather: no answer" : "weather: asking";
        text.setTextSize(30f); text.setAlpha((int) (215 * wa)); g.drawText(wline, GX, ty0 + 88f, text);
        // the cities as a row of dots, west to east, the chosen one big and white
        int k = 0; for (int i = 0; i < EAST.length; i++) if (EAST[i] == city) k = i;
        float dx0 = GX - (EAST.length - 1) * 14f;
        for (int i = 0; i < EAST.length; i++) { fill.setColor(0xFFF4F2FF); fill.setAlpha((int) ((i == k ? 255 : 140) * wa)); g.drawCircle(dx0 + i * 28f, ty0 + 128f, i == k ? 11f : 6f, fill); }
        text.setTextSize(30f); text.setColor(0xFFFFFFFF); text.setAlpha((int) (235 * wa)); g.drawText("Left/Right: another city  ·  Up/Down: another hour  ·  Back: home", GX - 70f, 990f, text);      // clear of grandad
    }
    /** The rainbow follows the same horizon as its points move into the globe. */
    private void circleIn(Canvas g, float s, float out, float ringOut) {
        float u = GridView.ease(Math.max(0f, Math.min(1f, (s - STRIP0) / 1400f)));
        if (u <= 0f) return;
        fill.setColor(0xFF070810); fill.setAlpha((int) (150 * u * out));
        g.drawPath(egg, fill);
        line.setStrokeWidth(2.5f); line.setColor(0xFFDCE6F8); line.setAlpha((int) (110 * ringOut));
        g.drawPath(egg, line);
        pm.setPath(egg, false); float length = pm.getLength(), head = length * u;
        float tail = Math.min(length / 9f, head), fade = 1f - Bonk.soft((s - STRIP0 - 1400f) / 300f);
        if (fade <= 0f) return;
        line.setStrokeCap(Paint.Cap.ROUND);
        for (int h = 0; h < 7; h++) {      // red leads, violet trails
            float a0 = head - tail * (h + 1) / 7f, a1 = head - tail * h / 7f;
            seg(a0, a1);
            line.setColor(BANDS[h]);
            line.setStrokeWidth(16f); line.setAlpha((int) (50 * out * fade)); g.drawPath(stripP, line);
            line.setStrokeWidth(6f); line.setAlpha((int) (240 * out * fade)); g.drawPath(stripP, line);
        }
        line.setStrokeCap(Paint.Cap.BUTT);
    }
    private android.graphics.SweepGradient wipe; private final android.graphics.Matrix wipeM = new android.graphics.Matrix();
    private final Path stripP = new Path(), circ = new Path(), blocks = new Path();
    private final Path[] fronts = {new Path(), new Path(), new Path(), new Path(), new Path(), new Path(), new Path()};
    private static final int[] BANDS = {0xFFFF4D4D, 0xFFFF9A2E, 0xFFFFE23A, 0xFF5BEA4B, 0xFF38C8FF, 0xFF5A6BFF, 0xFFB35CFF};      // design 1e, grandad's rainbow
    private float gx = 960f, gy = 400f, gr = 255f;
    boolean plain;
    static final long PLAIN_LEAD = 5600L;      // the push in (3 s) and the hold on the turning stars, before the rainbow starts
    /** Up three times at now: the plain way in (Laurie, 18 Dec 2026): no door, no grandad; the stars turn, then the circle becomes the world. */
    void startPlain(long n) { start(n); plain = true; globe = true; word = n + PLAIN_LEAD - (long) STRIP0; }
    /** Stargazing (Laurie, 19 Dec 2026: OK on a starry big sky pushes in past the family; the globe lives in here, no longer an easter egg):
     *  the same push in and the stars' turn, then a hold for as long as anyone looks. The world only when asked for (world). */
    void startGaze(long n) { start(n); plain = true; globe = true; gazeEntry = true; word = 0; }
    boolean gazing() { return at > 0 && plain && word == 0 && left == 0; }
    /** From stargazing to the world: the stars are already still, so the rainbow starts almost at once. */
    void world(long n) { if (gazing()) { word = n + 300L - (long) STRIP0; touched = n; } }
    /** The gentle turn of the star wheel while we hold on it, degrees. */
    float spin(long n) {      // it slows to a stop as the world comes, so nothing turns two ways at once (Laurie, late)
        if (plain) return 0f;      // stargazing: nothing turns (Laurie, 19 Dec 2026: "the whole screen sort of rotates weirdly")
        if (at == 0) return 0f;
        float t = n - at, stop = PLAIN_LEAD - 400f, tau = 700f;      // the stars come to rest before the wipe, so only one thing ever turns (Laurie: it turned one way, then the other)
        return 0.0012f * (t < stop ? t : stop + tau * (1f - (float) Math.exp(-(t - stop) / tau)));
    }
    static final float PR = 430f;      // the plain globe's radius: big, the whole of it on screen
    private static final float P_SKIN = GIVE + 500f;      // plain: the circle has drawn in; the reskin begins
    private void seg(float a, float b) { stripP.rewind(); pm.getSegment(Math.min(a, b), Math.max(a, b), stripP, true); }
    /** Her landing ring, as a grow: past full a little and back. */
    private static float ring(float u) { return u >= 1f ? 1f : 1f - (float) (Math.cos(u * Math.PI * 2.5) * Math.pow(1f - u, 2.2)); }

    private final Path grid = new Path(), equator = new Path(), dayEdge = new Path();
    private float gridKey = Float.NaN; private long sunAt; private String timeWords; private int timeCity = -1;
    private final double[] e1 = new double[3], e2 = new double[3], sunV = new double[3];
    float ringX = 960f, ringY = 700f;       // where the sky's "now" ring is on the screen (GridView tells us each frame)
    // Big cities, latitude and longitude, for their lights at night (from general knowledge, rounded; not a data source).
    private static final float[] LIGHTS = {51.5f, -0.1f, 48.9f, 2.4f, 52.5f, 13.4f, 40.4f, -3.7f, 41.9f, 12.5f, 55.8f, 37.6f, 41f, 29f, 30f, 31.2f, 6.5f, 3.4f,
        -1.3f, 36.8f, -26.2f, 28f, -33.9f, 18.4f, 25.2f, 55.3f, 24.9f, 67f, 28.6f, 77.2f, 19.1f, 72.9f, 13.1f, 80.3f, 23.8f, 90.4f, 13.8f, 100.5f,
        1.35f, 103.8f, -6.2f, 106.8f, 14.6f, 121f, 22.3f, 114.2f, 31.2f, 121.5f, 39.9f, 116.4f, 37.6f, 127f, 35.7f, 139.7f, 34.7f, 135.5f,
        -33.9f, 151.2f, -37.8f, 145f, -36.8f, 174.8f, 21.3f, -157.9f, 61.2f, -149.9f, 49.3f, -123.1f, 34.1f, -118.2f, 37.8f, -122.4f,
        19.4f, -99.1f, 29.8f, -95.4f, 41.9f, -87.6f, 43.7f, -79.4f, 40.7f, -74f, 25.8f, -80.2f, 4.7f, -74.1f, -12f, -77f, -23.5f, -46.6f,
        -22.9f, -43.2f, -34.6f, -58.4f, -33.4f, -70.6f, 64.1f, -21.9f, 53.3f, -6.3f, 59.3f, 18.1f, 60.2f, 24.9f, 50.1f, 14.4f, 47.5f, 19f, 38f, 23.7f};
    private Bitmap earthPic; private int[] earthPx; private float earthKey = Float.NaN;
    private static final int EP = 160;
    /** The Earth's face, EP pixels across: lit by the sun now (a soft edge of day, warm at the edge), seen from latitude lat0 over lon0. */
    private Bitmap earth(float lat0) {
        float key = lon0 * 1000f + lat0 + (float) (sunV[0] * 7.0 + sunV[1] * 13.0);
        if (earthPic != null && Math.abs(key - earthKey) < 0.5f) return earthPic;
        earthKey = key;
        if (earthPic == null) { earthPic = Bitmap.createBitmap(EP, EP, Bitmap.Config.ARGB_8888); earthPx = new int[EP * EP]; }
        double[] C = vec(lat0, lon0); double lo = Math.toRadians(lon0);
        double[] E = {-Math.sin(lo), Math.cos(lo), 0}, N = cross(C, E);
        for (int j = 0; j < EP; j++) for (int i = 0; i < EP; i++) {
            double u = (i + 0.5) / EP * 2 - 1, v = 1 - (j + 0.5) / EP * 2, rr = u * u + v * v;
            if (rr > 1) { earthPx[j * EP + i] = 0; continue; }
            double z = Math.sqrt(1 - rr), d = (u * E[0] + v * N[0] + z * C[0]) * sunV[0] + (u * E[1] + v * N[1] + z * C[1]) * sunV[1] + (u * E[2] + v * N[2] + z * C[2]) * sunV[2];
            // an overlay on the sea and the land: clear where it is day, deep blue-black at night, a warm band at the edge of the day, a darker rim
            // flat, in three steps (the client: never shaded): day clear, a thin amber band at the edge of the day, night
            int al, cr, cg, cb;
            if (d > 0.035) { al = 0; cr = cg = cb = 0; } else if (d > -0.035) { al = 120; cr = 255; cg = 164; cb = 92; } else { al = 190; cr = 14; cg = 26; cb = 66; }
            earthPx[j * EP + i] = Math.min(255, al) << 24 | cr << 16 | cg << 8 | cb;
        }
        earthPic.setPixels(earthPx, 0, EP, 0, 0, EP, EP);
        return earthPic;
    }
    private final boolean[] dayAt = new boolean[CITY.length];
    private final java.util.TimeZone[] zones = new java.util.TimeZone[CITY.length];
    private java.util.TimeZone zone(int i) { if (zones[i] == null) zones[i] = java.util.TimeZone.getTimeZone(CITY_TZ[i]); return zones[i]; }
    /** Where the sun is overhead now, the edge of the day, and which cities are in daylight. Once a second. */
    private void sunNow() {
        java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(worldMs());
        float hours = c.get(java.util.Calendar.HOUR_OF_DAY) + c.get(java.util.Calendar.MINUTE) / 60f, doy = c.get(java.util.Calendar.DAY_OF_YEAR);
        float dec = -23.44f * (float) Math.cos(2 * Math.PI * (doy + 10) / 365.0), slon = -15f * (hours - 12f);
        double[] sun = vec(dec, slon), a = norm(cross(sun, new double[] {0, 0, 1})), b = cross(sun, a);
        sunDec = dec; sunLon = slon;
        System.arraycopy(a, 0, e1, 0, 3); System.arraycopy(b, 0, e2, 0, 3); System.arraycopy(sun, 0, sunV, 0, 3); earthKey = Float.NaN;
        for (int i = 0; i < CITY.length; i++) { double[] p = vec(CITY_LAT[i], CITY_LON[i]); dayAt[i] = p[0] * sun[0] + p[1] * sun[1] + p[2] * sun[2] > 0; }
        gridKey = Float.NaN;
    }
    private float pjx, pjy, sunDec, sunLon;
    // ---- the real Earth (plain way in) ----
    private final Globe map = new Globe();
    private int twHeld = -1;
    private final int[] codes = new int[CITY.length];
    private final float[] pl = new float[3];
    void prepare(android.content.Context c) { map.load(c); }
    private Bitmap realEarth(long n) {
        if (!map.ready()) return null;
        long got = ww.gotAt();
        if (got > 0) { long w = worldMs(); for (int i = 0; i < CITY.length; i++) codes[i] = ww.codeAt(i, w); map.realClouds(CITY_LAT, CITY_LON, codes, got * 31L + hoursOff); }
        float cloudLon = 0f;      // still: a drift read as the globe turning back the other way
        // The lights' twinkle remakes the whole picture (about 150,000 pixels on the processor): held still until the globe has arrived and settled,
        // so the circle, the wipe and the arrival never wait on it (Laurie, 19 Dec 2026: the globe may be running slow)
        boolean settled = word > 0 && n - word > LOCK + 1400f && (cityAt == 0 || n - cityAt > 2900L);
        if (!settled) twHeld = -1; else if (n - touched < TWINKLE_FOR) twHeld = (int) ((n - at) / TWINKLE);      // after two minutes the last step holds
        return map.picture(lon0, sunDec, sunLon, cloudLon, twHeld);
    }
    private android.graphics.RadialGradient halo; private float haloR;
    private final Paint airP = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Round the real Earth: the thin blue of its air, a glow on the side the sun is, the chosen city, and its name and weather for a while. */
    private void air(Canvas g, float out) {
        long n = android.os.SystemClock.uptimeMillis();
        if (halo == null || haloR != gr) {
            haloR = gr;
            halo = new android.graphics.RadialGradient(gx, gy, gr * 1.16f, new int[] {0x00000000, 0x00000000, 0x6E7FB8FF, 0x307FB8FF, 0x00000000}, new float[] {0f, 0.84f, 0.865f, 0.9f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        }
        airP.setShader(halo); airP.setAlpha((int) (255 * out)); g.drawCircle(gx, gy, gr * 1.16f, airP); airP.setShader(null);
        // the sun's side: where on the disc the sun is, from the same sums the picture uses
        Globe.place(sunDec, sunLon, lon0, pl);
        float sx = gx + pl[0] * gr * 1.02f, sy = gy + pl[1] * gr * 1.02f, sl = (float) Math.hypot(pl[0], pl[1]);
        if (sl > 0.05f) {
            float ex = gx + pl[0] / sl * gr, ey = gy + pl[1] / sl * gr;      // the rim nearest the sun
            float glow = pl[2] < 0f ? 0.5f + 0.5f * Math.min(1f, sl) : 1f - pl[2];      // brightest when the sun is round the back: a rim of light
            airP.setShader(new android.graphics.RadialGradient(ex, ey, gr * 0.5f, new int[] {0x66FFF2D8, 0x22FFD9A0, 0x00FFD9A0}, new float[] {0f, 0.4f, 1f}, android.graphics.Shader.TileMode.CLAMP));
            airP.setAlpha((int) (255 * out * glow)); g.drawCircle(ex, ey, gr * 0.5f, airP); airP.setShader(null);
        }
        // the chosen city: a soft point of light that breathes
        Globe.place(CITY_LAT[city], CITY_LON[city], lon0, pl);
        if (pl[2] <= 0f) return;
        float cx = gx + pl[0] * gr, cy = gy + pl[1] * gr, br = 0.5f + 0.5f * (float) Math.sin(n * 0.004f);
        fill.setColor(0xFFFFF4D6); fill.setAlpha((int) ((70 + 60 * br) * out)); g.drawCircle(cx, cy, 16f + 4f * br, fill);
        fill.setAlpha((int) (255 * out)); g.drawCircle(cx, cy, 5f, fill);
        // its name and weather, beside it, for a few seconds after we arrive or move (then only the light)
        long since = n - Math.max(word + (long) (LOCK + 600f), Math.max(cityAt > 0 ? cityAt + 2000 : 0, hoursAt));      // the name comes once the turn has settled
        // design studio, 19 Dec 2026: name 72 px, weather 48 px with a picture a child can read; it lingers (the client could not read it from the sofa)
        float ta = since < 0 ? 0f : since < 400 ? since / 400f : since < 14000 ? 1f : Math.max(0f, 1f - (since - 14000) / 1500f);
        if (ta <= 0f) return;
        String wx = ww.at(city, worldMs()); int age = ww.age();
        String wl = wx != null ? wx + (age >= 60 ? "  (asked " + age / 60 + " h ago)" : "") : ww.failed ? "no weather: no answer" : "";
        if (hoursOff != 0) wl += (wl.isEmpty() ? "" : "  \u00b7  ") + (hoursOff > 0 ? "in " + hoursOff + (hoursOff == 1 ? " hour" : " hours") : -hoursOff + (hoursOff == -1 ? " hour ago" : " hours ago"));
        text.setTextSize(72f); float nw = text.measureText(CITY[city]); text.setTextSize(48f); nw = Math.max(nw, 76f + text.measureText(wl));
        boolean right = cx + 40f + nw < 1860f; float tx = cx + (right ? 40f : -40f);
        text.setTextAlign(right ? Paint.Align.LEFT : Paint.Align.RIGHT);
        text.setTextSize(72f); text.setColor(0xFFFFFFFF); text.setAlpha((int) (250 * ta * out)); text.setShadowLayer(14f, 0f, 2f, 0xCC000000);
        g.drawText(CITY[city], tx, cy + 4f, text);
        int code = ww.codeAt(city, worldMs());
        float ix = right ? tx + 26f : tx - text.measureText(wl) * 0f - 26f;
        text.setTextSize(48f); text.setColor(0xFFE6EEFF); text.setAlpha((int) (240 * ta * out));
        if (code >= 0) { if (right) { wxPic(g, tx + 26f, cy + 50f, code, dayAt[city], ta * out); if (!wl.isEmpty()) g.drawText(wl, tx + 66f, cy + 68f, text); }
                         else { if (!wl.isEmpty()) g.drawText(wl, tx, cy + 68f, text); wxPic(g, tx - text.measureText(wl) - 40f, cy + 50f, code, dayAt[city], ta * out); } }
        else if (!wl.isEmpty()) g.drawText(wl, tx, cy + 68f, text);
        text.clearShadowLayer(); text.setTextAlign(Paint.Align.CENTER);
    }
    /** The weather as a picture, flat, about 52 px: the sun (or the moon by night), cloud, rain, snow, fog, a storm. WMO codes. */
    private void wxPic(Canvas g, float x, float y, int code, boolean day, float a) {
        boolean clear = code <= 1, part = code == 2, fog = code == 45 || code == 48, snow = code >= 71 && code <= 77 || code == 85 || code == 86,
                storm = code >= 95, rain = !snow && !storm && code >= 51;
        if (clear || part) {
            float sx = part ? x - 8f : x, sy = part ? y - 8f : y;
            fill.setColor(day ? 0xFFFFD36B : 0xFFEEF1F6); fill.setAlpha((int) (255 * a));
            if (day) g.drawCircle(sx, sy, 15f, fill);
            else { g.drawCircle(sx, sy, 15f, fill); fill.setColor(0xFF0A0B0D); g.drawCircle(sx + 8f, sy - 5f, 13f, fill); }      // a crescent, by night
        }
        if (!clear) {      // the cloud: three flat circles and a base
            fill.setColor(rain || storm ? 0xFFB8C2D6 : 0xFFE8ECF4); fill.setAlpha((int) (255 * a));
            float cy = part ? y + 4f : y;
            g.drawCircle(x - 12f, cy + 2f, 11f, fill); g.drawCircle(x + 2f, cy - 6f, 14f, fill); g.drawCircle(x + 15f, cy + 3f, 10f, fill); g.drawRect(x - 12f, cy + 2f, x + 15f, cy + 13f, fill);
        }
        line.setStrokeCap(Paint.Cap.ROUND);
        if (rain) { line.setColor(0xFF7FB6E8); line.setStrokeWidth(4f); line.setAlpha((int) (255 * a)); for (int k = -1; k <= 1; k++) g.drawLine(x + k * 11f + 3f, y + 19f, x + k * 11f - 2f, y + 29f, line); }
        if (snow) { fill.setColor(0xFFFFFFFF); fill.setAlpha((int) (255 * a)); for (int k = -1; k <= 1; k++) g.drawCircle(x + k * 11f, y + 24f + (k & 1) * 4f, 3.5f, fill); }
        if (storm) { line.setColor(0xFFFFD36B); line.setStrokeWidth(4f); line.setAlpha((int) (255 * a)); g.drawLine(x + 2f, y + 16f, x - 4f, y + 26f, line); g.drawLine(x - 4f, y + 26f, x + 4f, y + 26f, line); g.drawLine(x + 4f, y + 26f, x - 2f, y + 36f, line); }
        if (fog) { line.setColor(0xFFDCE2EC); line.setStrokeWidth(4f); line.setAlpha((int) (230 * a)); for (int k = 0; k < 3; k++) g.drawLine(x - 18f + k * 4f, y + 18f + k * 8f, x + 18f - k * 4f, y + 18f + k * 8f, line); }
        line.setStrokeCap(Paint.Cap.BUTT);
    }
    private boolean project(float lat, float lon, float lat0, float cx, float cy, float R) {
        double la = Math.toRadians(lat), lo = Math.toRadians(lon - lon0), l0 = Math.toRadians(lat0);
        double z = Math.sin(l0) * Math.sin(la) + Math.cos(l0) * Math.cos(la) * Math.cos(lo);
        pjx = cx + (float) (R * Math.cos(la) * Math.sin(lo));
        pjy = cy - (float) (R * (Math.cos(l0) * Math.sin(la) - Math.sin(l0) * Math.cos(la) * Math.cos(lo)));
        return z > 0;
    }
    private void curve(Path into, float cx, float cy, float R, float lat0, boolean meridian, float v) {
        boolean pen = false;
        for (int i = 0; i <= 72; i++) {
            float la = meridian ? -90f + i * 2.5f : v, lo = meridian ? v : -180f + i * 5f;
            if (project(la, lo, lat0, cx, cy, R)) { if (pen) into.lineTo(pjx, pjy); else into.moveTo(pjx, pjy); pen = true; } else pen = false;
        }
    }
    private static double[] vec(float lat, float lon) { double la = Math.toRadians(lat), lo = Math.toRadians(lon); return new double[] {Math.cos(la) * Math.cos(lo), Math.cos(la) * Math.sin(lo), Math.sin(la)}; }
    private static double[] cross(double[] a, double[] b) { return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    private static double[] norm(double[] a) { double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]); return new double[] {a[0] / l, a[1] / l, a[2] / l}; }
    private static int mix(int a, int b, float u) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * u), gg = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * u), bb = (int) ((a & 255) + ((b & 255) - (a & 255)) * u);
        return 0xFF000000 | r << 16 | gg << 8 | bb;
    }
}
