package tv.graphene;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

/**
 * Draws the one screen and handles the remote. Everything is worked out once in the
 * constructor; onDraw only paints. Nothing is drawn unless a key changed something.
 * Every position below is from the design chat's first-screen table (1920 x 1080).
 */
final class GridView extends View {
    private static final String TAG = "graphene";

    // Safe area and grid.
    private static final float LEFT = 96f, RIGHT = 1824f, HEADER_BASE = 98f;
    private static final float FIRST_LABEL_TOP = 158f, LABEL_TO_TILE = 68f;
    // Radius 16 -> 8 and ring 25 -> 17: the TE pass (spec 014), "closer to a machined edge".
    private static final float TILE_W = 320f, TILE_H = 180f, GAP = 32f, RADIUS = 8f;
    private static final float RING_GROW = 9f, RING_RADIUS = 17f, RING_W = 6f, BORDER_W = 2f;
    private static final int PER_LINE = 5;
    private static final float SUGGEST_X = LEFT + 3 * (TILE_W + GAP);   // wireframe: beside the first three tiles
    private static final String[] ORDER = {"WATCH", "PLAY", "LISTEN", "CONSOLES", "MORE"};

    // The screen is rebuilt whenever the person changes (build()), never while drawing.
    private String[] rowTitle;            // heading for the row, or null if it continues the group above
    private String[][] label;             // [row][col] tile text, already cut to fit
    private String[][] under;             // [row][col] a small honest note under the name, or null
    private Intent[][] launch;            // [row][col] what OK opens, or null
    private String[][] groupHead;         // [row][col] a group's heading above its first tile, else null
    private float[] rowY;                 // top edge of each row's tiles
    private int focusRow, focusCol;

    // Who is on the couch. -1 is the "who's on the couch" screen, which is where we always start
    // and where a grown-up's shelf falls back to as soon as the launcher is left.
    private final PackageManager pm;
    private int person = -1;
    // Where everyone was (12 Dec 2026). Leaving a shelf by Home or Back keeps the highlight on the person who
    // left, and their shelf opens again on the tile they were on. After LONG_AWAY_MS without a key the
    // highlight goes back to the first child: kids first.
    private int wasOn;
    private final int[] spot = new int[Apps.PEOPLE.length];   // row * 8 + column
    private long pressedAt;
    // Carry on (spec 017): each person's last app, from our own launch records, honestly aged.
    // carryLine is built off the draw path (readSky) so onDraw allocates nothing.
    private final String[] carryName = new String[Apps.PEOPLE.length];
    private final String[] carryPkg = new String[Apps.PEOPLE.length];
    private final long[] carryAt = new long[Apps.PEOPLE.length];
    private final String[] carryLine = new String[Apps.PEOPLE.length];
    private final String[] backToPkg = new String[4];   // last 4 opened from here, newest first
    private final String[] backToName = new String[4];
    // Spec 040: each with when and by whom, kept in the "carry" file (written only at launch), for the switcher chips.
    private final long[] backToAt = new long[4];
    private final int[] backToWho = new int[4];
    private final boolean[] backToGone = new boolean[4];  // it would not open when last looked (build())
    private int backToCount;
    // The switcher (spec 040): up to three chips on the people screen, "back to <app> · <age>", newest first.
    // Built in readSky, never while drawing. On the bottom-row cursor they are footAt 3, 4 and 5.
    private static final int CHIPS = 3;
    private static final float CHIP_Y = 900f;
    private final String[] chipLine = new String[CHIPS];
    private final int[] chipOf = new int[CHIPS];
    private final float[] chipX = new float[CHIPS], chipW = new float[CHIPS];
    private int chipCount;
    private final TextPaint chipP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private String backToLine = "";                     // built in readSky, drawn on the shelf
    /** An app's logo at the size it is drawn, 100 px, and the big original let go: five logos were costing megabytes. */
    private final java.util.HashMap<String, android.graphics.drawable.Drawable> logos = new java.util.HashMap<String, android.graphics.drawable.Drawable>();
    private android.graphics.drawable.Drawable small(String pkg, android.graphics.drawable.Drawable d) {
        android.graphics.drawable.Drawable had = logos.get(pkg);
        if (had != null || d == null) return had;
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, 100, 100);
        d.draw(new Canvas(b));
        had = new android.graphics.drawable.BitmapDrawable(getResources(), b);
        logos.put(pkg, had);
        return had;
    }
    private android.graphics.drawable.Drawable[][] iconAt;   // [row][col] the app's own picture, read from the app itself, or null
    private int[][] consoleAt;            // [row][col] 0: an ordinary tile; 1 to 4: which console drawing it carries
    private String[][] pkgAt;             // [row][col] the tile's package, null for the settings tiles
    private int asking = -1;              // the grown-up whose code we are waiting for, or -1
    private int codePos;
    private boolean codeGood;
    private String line = "";             // one line of plain words under the tiles
    private final String[] suggest = new String[6];   // a heading with its age, then up to five titles
    private int suggestCount;

    // A grown-up shelf also locks by itself if nobody presses anything for this long. The telly can be
    // switched off without the stick noticing, and the next person to pick up the remote may be a child.
    private static final long GROWN_UP_IDLE_MS = 5 * 60 * 1000;
    // A code prompt left open closes itself sooner, so a half-typed code is never left for the next person.
    private static final long CODE_IDLE_MS = 30 * 1000;
    // Left alone, the focused one's eyes close slowly (DOZE), and only then does the shelf lock.
    // One idle blink at the shape's own rate after a key-driven blink ends, then nothing.
    private boolean idleBlinkFired;
    private final Runnable idleBlink = new Runnable() {
        @Override public void run() { idleBlinkFired = true; if (!running) play(BLINK, focusCol); }
    };

    // Idle life (Laurie, 14 Dec 2026: "there should be some idle animation on the characters"). On the people
    // screen, one of them blinks every few seconds, each in turn, never two at once. It runs for three minutes after
    // the last key and then everything is still again, so a telly left on overnight still draws nothing.
    private static final long IDLE_LIFE_MS = 3 * 60 * 1000;
    private long lifeFrom;
    private int idleN;
    // Who blinks, in turn. In her films the circle blinks most (about every 2.5 s), the triangle next (3 to 7 s),
    // the quarter-circle and the square least (about every 6.5 s). Twelve turns: circle 5, triangle 3, the others 2 each.
    private static final int[] IDLE_WHO = {1, 0, 1, 3, 1, 0, 2, 1, 0, 3, 1, 2};
    private final Runnable idleLife = new Runnable() {
        @Override public void run() {
            if (person >= 0 || !hasWindowFocus() || SystemClock.elapsedRealtime() - lifeFrom > IDLE_LIFE_MS) return;
            if (!running && asking < 0 && moment != CLOSED && moment != DOZE && !lifeOpen && !consOpen) {
                idleN++;
                int who = IDLE_WHO[idleN % IDLE_WHO.length] % Apps.PEOPLE.length;
                if (shut[who & 3] < 0.5f) play(BLINK, who);     // asleep in sun mode: a blink of shut eyes is a drawing nobody sees (16 Dec 2026)
            }
            postDelayed(this, 3800 + (idleN * 2654435761L >>> 12) % 4200);
        }
    };
    private void liven() { motes.stir(SystemClock.uptimeMillis()); lifeFrom = SystemClock.elapsedRealtime(); removeCallbacks(idleLife); postDelayed(idleLife, 6000); }

    private final Runnable idleLock = new Runnable() {
        @Override public void run() { if (moment != CLOSED) play(DOZE, focusCol); }
    };

    // The eyes. The focused one is awake: two eyes, big enough to read from the sofa.
    // A blink is Laurie's: five drawings at 24 a second (half, shut, shut, half, open), 208 ms.
    private static final float[] EYE = {0.5f, 0f, 0f, 0.5f, 1f};
    private static final long FRAME_MS = 42;          // one frame at 24 frames a second
    // The eyes, measured against Laurie's originals by the design chat (design/from-design-chat/2026-12-13-eyes-and-triangle.md;
    // Laurie: "the eyes never match the original"): a tall oval 11 x 27, the pair 28 apart, shutting to a wider dash.
    private static final float EYE_R = 9f, EYE_RX = 5.5f, EYE_RY = 13.5f, EYE_GAP = 28f, LOOK = 10f;
    private static final boolean SHADOWS = false;   // off (Laurie, 14 Dec 2026: the names and the shadows "interacting ... feeling a bit awkward"); true brings them back
    private boolean eyeLean;      // set just before eyes() for the triangle: its eyes sit high and lean with the body

    // Per-shape motion (spec 016, from the measured Lottie medians in spec 010 §7).
    // Index by person & 3: triangle, circle, square, quarter-circle.
    private static final long[] BLINK_MS = {5000, 2400, 6600, 5800};     // idle blink interval
    private static final float[] HOP_H   = {0.62f, 0.36f, 0.22f, 0.30f}; // hop height factor
    // Laurie, 15 Dec 2026, the third time: Dillian's flip is "far too quick. You need to check in the original animation
    // analysis". There (design/motion-sheets/measurements.txt) the triangle's five jumps take 542 to 1000 ms to rise, hang 375
    // to 833 ms and fall in 500 to 667 ms. So his jump is those middle values; the other three keep the small hop.
    private static final int[] HOP_A = {210, 0, 0, 0};           // it gathers itself, eyes shut, before it goes
    private static final int[] HOP_R = {960, 250, 292, 250};     // the rise ends (ms): light leaves the ground fast, heavy slowly
    private static final int[] HOP_F = {1480, 542, 458, 500};    // the fall starts (ms)
    private static final int[] HOP_E = {2020, 750, 750, 750};    // touching down
    private static final int FLOOD = 250;                          // after landing, the person's own colour grows out of them and fills the screen
    private long len(int m) { return m == HOP ? HOP_E[mover & 3] + 208 + FLOOD : LENGTH[m]; }
    private static final float[] LAND_SWAY = {9f, 0f, 0f, 0f};   // touching down: the triangle rocks, finding its feet (px)
    private static final float[] LAND_REB  = {0f, 14f, 0f, 0f};  // touching down: the circle's tiny rebound (px)
    private static final int[]   LAND_SLOW = {1, 1, 2, 1};       // touching down: the square blinks slowly, heavy
    private static final float[] AWAY      = {0f, 0f, 0f, -LOOK};   // after landing or refusing: the quarter-circle watches the others
    private static final float[] HOLD_S = {2.4f, 2.2f, 1.8f, 2.1f}; // held OK: how big each grows (one even scale: it stays rigid)
    private static final long HOLD_FULL = 667;                   // held OK: the colour is full; letting go after this still opens the app
    private static final float[] BUMP_L  = {10f, 8f, 5f, 7f};            // login wall-lean px
    private static final float[] BUMP_K  = {1f, 1f, 0.6f, 0.8f};         // shelf wall-look factor
    private static final float[] NOPE_D  = {22f, 18f, 14f, 16f};         // nope crouch depth

    // Moments (spec 006). One at a time, each a few numbers on one clock. While one runs we draw 24 frames
    // a second, only while something is actually moving; when it ends the clock stops and its last
    // drawing stays until the next key. Every number is from the design handover, section 1b.
    private static final int NONE = 0, BLINK = 1, NOPE = 2, SQUINT = 3, EFFORT = 4, CLOSED = 5,
            PEEK = 6, LEAN = 7, DOZE = 8, HOP = 9, BUMP = 10, WAKE = 11, HOLD = 12;
    private static final long[] LENGTH = {0, 208, 375, 667, 2625, 30000, 1834, 208, 667, 958, 167, 667, 792};
    private static final String[] WRONG = {"Not quite.", "Still not it.", "One more try, then a rest."};
    private static final int YOUNGEST = 0;  // whose one eye peeks in the lockdown (a guess: Laurie to say)
    private int moment, mover, wrong;      // what is playing, who acts (-1: everyone), wrong codes in a row
    private long mStart;
    private boolean running, watching;     // the clock is going; the others have woken to watch the grown-up
    private float drop, open, open2, lookX, lookY, lean;   // the pose of the one being drawn, from pose()
    private int lastKey, wash;             // wash: how much of the held person's colour covers the screen (0 to 255)
    private float zoom = 1f, holdFrom;
    private boolean landed;

    private final Runnable frame = new Runnable() {
        @Override public void run() {
            long e = SystemClock.uptimeMillis() - mStart;
            if (moment == CLOSED) line = e < 30000 ? "Couch closed for " + (30 - e / 1000) + " s" : "";
            if (moment == HOP && e >= HOP_E[mover & 3] && !landed) { landed = true; sound(Sound.LAND); }   // the sound is the feet, not the cut
            invalidate();
            if (e < len(moment)) { postDelayed(this, nextIn(e)); return; }
            running = false;
            int m = moment;
            if (m == BLINK && mover >= 0 && !idleBlinkFired) {
                removeCallbacks(idleBlink);
                postDelayed(idleBlink, BLINK_MS[(person < 0 ? mover : person) & 3]);
            }
            if (m == DOZE) { moment = NONE; lock(); }
            else if (m == HOP) {
                int arrived = mover;
                person = arrived;
                build();
                if (arrived == 0 && rowCount() == 0 && Steps.ON && steps.load(getContext())) {
                    iris = irisFly = false;
                } else {
                    wipe(arrived, 1500f /* was 1500: "a bit slower on the way in" (16 Dec 2026); was 1150: the arrival "catches the eye" (Laurie, 14 Dec 2026) */);
                    irisFly = true;
                }
            }
            else if (m == HOLD) carryOn(true);
            else if (m == CLOSED) {        // all eyes open together, one blink; the code prompt gets its 30 s again
                wrong = 0;
                play(BLINK, -1);
                removeCallbacks(idleLock);
                if (asking >= 0) postDelayed(idleLock, CODE_IDLE_MS);
            }
        }
    };

    // The sounds exist only while we are on screen. After sunset they play a third as loud.
    private Sound sound;
    private int held;     // how many repeats into a held key: a held arrow sounds on its first press and every fourth repeat
    private void sound(int k) { if (sound != null && (held % 4 == 0 || k != Sound.MOVE && k != Sound.BUMP)) sound.play(k, sky.sunHeight < 0, person < 0 || !Sound.CHAOS ? focusCol : focusCol + 2 * focusRow, person < 0 ? -1 : focusRow); }

    /** Start a moment for one person (or -1 for everyone). The first drawing goes out at once. */
    private void play(int m, int who) {
        removeCallbacks(frame);
        removeCallbacks(unwash);
        moment = m;
        landed = false;
        mover = who;
        mStart = SystemClock.uptimeMillis();
        running = true;
        post(frame);
    }

    /** How long until the next drawing that differs. Within a hold, wait for its end, not 24 times a second. */
    private long nextIn(long e) {
        if (moment == PEEK && e >= 417 && e < 1417) return 1417 - e;
        if (moment == EFFORT && e < 1875) return 1875 - e;                 // eyes shut, nothing moves
        long h = moment == HOP ? e : moment == EFFORT ? e - 1875 : -1;     // the hang, held at the top
        if (moment == EFFORT && h >= HOP_R[1] && h < HOP_F[1]) return HOP_F[1] - h;
        if (moment == HOLD && e >= HOLD_FULL) return 792 - e;      // flat colour: nothing changes
        if (moment == CLOSED && (e > 1417 && e < 12000 || e > 12600 && e < 29999))
            return Math.min(1000 - e % 1000, e < 12000 ? 12000 - e : 30000 - e);
        return FRAME_MS;
    }

    /** A cubic-bezier easing, as in After Effects or CSS: x1, y1, x2, y2, then progress 0 to 1. */
    private static float bez(float x1, float y1, float x2, float y2, float p) {
        p = Math.max(0f, Math.min(1f, p));
        float lo = 0f, hi = 1f, s = p;
        for (int i = 0; i < 14; i++) {     // find the curve's s for this x, by halving
            s = (lo + hi) / 2f;
            float x = 3f * (1 - s) * (1 - s) * s * x1 + 3f * (1 - s) * s * s * x2 + s * s * s;
            if (x < p) lo = s; else hi = s;
        }
        return 3f * (1 - s) * (1 - s) * s * y1 + 3f * (1 - s) * s * s * y2 + s * s * s;
    }
    static float ease(float p) { return bez(0.7f, 0f, 0.3f, 1f, p); }      // looks and bodies
    private static float dart(float p) { return bez(0.7f, 0f, 0.3f, 0.3f, p); }    // arrives without braking

    /**
     * The small hop (C: the orange circle): 0.36 of a body, fast off the ground, a hang of 8 frames,
     * fast into the ground. Sets drop in pixels (negative is up). The shadow follows drop.
     */
    private void hop(long ms) {
        float up;
        int k = moment == EFFORT ? 1 : mover & 3, a = HOP_A[k], r = HOP_R[k], f = HOP_F[k];
        if (ms < a) up = 0f;
        else if (ms < r) { float p = 1f - (float) (ms - a) / (r - a); up = 1f - p * p * p; }   // 87% of the height in the first half
        else if (ms < f) up = 1f;                                             // the hang, as long as this shape likes
        else { float p = Math.min(1f, (ms - f) / (float) (HOP_E[k] - f)); up = 1f - p * p * p; }   // 12% in the first half
        drop = -HOP_H[mover & 3] * P_SIZE * up;
    }

    /** Work out person (or tile) i's pose at this moment. awake: the focused one, whose eyes are open at rest. */
    private void pose(int i, boolean awake) {
        long e = Math.min(SystemClock.uptimeMillis() - mStart, len(moment));
        boolean me = i == mover || mover < 0;
        int shape = (person < 0 ? i : person) & 3;   // on a shelf i is the tile's column; the shape is the person's
        drop = lean = 0f;
        zoom = 1f; wash = 0;
        lookX = awake ? stickX : 0f;       // the focused one's eyes follow the controller's left stick
        lookY = awake ? stickY : 0f;
        open = awake || watching ? 1f : 0f;
        if (watching && asking >= 0 && i != asking) lookX = i < asking ? LOOK : -LOOK;   // the others watch
        switch (moment) {
            case BLINK: if (me) open = EYE[(int) Math.min(4, e / FRAME_MS)]; break;
            case NOPE:   // shut, crouch a tenth, rise without taking off, open looking at you
                if (!me) break;
                open = e < 375 ? 0f : 1f;
                drop = NOPE_D[shape] * (e < 167 ? ease(e / 167f) : 1f - ease((e - 167) / 208f));
                if (e >= 167 && e < 375) drop -= LAND_REB[shape] * (float) Math.sin(Math.PI * (e - 167) / 208.0);   // the circle thinks about a bounce
                lean = LAND_SWAY[shape] * (float) Math.sin(4 * Math.PI * e / 375.0);                                  // the triangle shakes its head
                if (e >= 375) { lookY = LOOK; lookX = AWAY[shape]; }
                break;
            case SQUINT:  // the grown-up squints 16 frames; the others wake and turn, 100 ms apart
                if (me) { open = 1f - Math.min(1f, Math.min(e, 667 - e) / 167f) * 0.8f; break; }
                long s = e - (i > mover ? i - 1 : i) * 100L;
                open = s < 0 ? 0f : 1f;
                lookX *= dart(s / 417f);
                break;
            case EFFORT:  // eyes shut 45 frames, the small hop, eyes open looking down at the slots
                if (!me) break;
                if (e < 1875) open = 0f;
                else { hop(e - 1875); if (e >= 2625) lookY = LOOK; }
                break;
            case HOP:
                if (!me) break;
                hop(e);
                if (e < HOP_A[shape]) open = Math.max(0f, 1f - e / 90f);       // eyes shut, gathering
                else if (e < HOP_A[shape] + 120) open = HOP_A[shape] == 0 ? open : (e - HOP_A[shape]) / 120f;
                if (e >= HOP_E[shape]) {   // touched down: one blink and the shape's own settle, on screen before the cut
                    long on = e - HOP_E[shape];
                    float u = Math.min(1f, on / 208f);
                    open = EYE[(int) Math.min(4, on / (FRAME_MS * LAND_SLOW[shape]))];
                    drop -= LAND_REB[shape] * (float) Math.sin(Math.PI * u);
                    lean = LAND_SWAY[shape] * (float) Math.sin(2 * Math.PI * u) * (1f - u);
                    lookX = AWAY[shape];
                }
                break;
            case HOLD: {  // held OK: hang at the top, eyes shut, grow evenly, the colour floods in, eyes open on the colour
                if (!me) break;
                drop = holdFrom + (-HOP_H[shape] * P_SIZE - holdFrom) * Math.min(1f, e / 125f);
                open = e < 125 ? 1f - e / 125f : e < HOLD_FULL ? 0f : 1f;
                zoom = 1f + (HOLD_S[shape] - 1f) * ease((e - 125) / 417f);
                wash = Math.min(255, Math.round(ease((e - 250) / 417f) * 4f) * 64);
                break;
            }
            case CLOSED: {  // right to left, a slow squint into shut, 250 ms apart
                long c = e - (Apps.PEOPLE.length - 1 - i) * 250L;
                if (c > 0) open *= 1f - Math.min(1f, c / 667f);
                if (i == YOUNGEST && e >= 12000 && e < 12600) {
                    // TODO(human): the one joke. One eye opens, looks left and right, shuts again.
                    // e - 12000 runs 0 to 600 ms. Set open2 (this eye's openness, 0 to 1) and lookX.
                    open2 = 1f;
                    return;
                }
                break;
            }
            case PEEK:  // an app would not open: the eyes read the line under the tile, then come back up
                if (me) { lookY = LOOK * (e < 1417 ? ease(e / 417f) : 1f - ease((e - 1417) / 417f)); cross = true; }   // it would not open
                break;
            case LEAN: {  // Back with nothing behind: lean 12 px at the wall, eyes dart the same way
                if (!me) break;
                float p = (float) Math.sin(Math.PI * e / 208.0);
                lean = -1.5f * BUMP_L[shape] * p;
                lookX = -LOOK * p;
                break;
            }
            case DOZE: if (me) open *= 1f - Math.min(1f, e / 667f); break;
            case WAKE: if (me) open *= ease(e / 667f); break;      // back after a long while: the eyes open slowly
            case BUMP: {
                if (!me) break;
                float bp = (float) Math.sin(Math.PI * e / 167.0);
                boolean horiz = lastKey == KeyEvent.KEYCODE_DPAD_LEFT || lastKey == KeyEvent.KEYCODE_DPAD_RIGHT;
                float sign = (lastKey == KeyEvent.KEYCODE_DPAD_RIGHT || lastKey == KeyEvent.KEYCODE_DPAD_DOWN) ? 1f : -1f;
                if (person < 0) { if (horiz) lean = sign * BUMP_L[shape] * bp; else drop = sign * 6f * bp; }
                else { if (horiz) lookX = sign * LOOK * BUMP_K[shape] * bp; else lookY = sign * LOOK * BUMP_K[shape] * bp; }
                break;
            }
        }
        open2 = open;
    }

    // The controller's left stick, as eye movement in pixels. The eyes lean before the stick has gone far
    // enough to count as a press, so they look where the focus is about to go.
    private float stickX, stickY;
    private long dueAt;                   // a drawing is already booked for this time (the stick, the weather)

    /** Book one drawing a frame from now, unless one is booked already. At most 24 a second, whoever asks. */
    /** One more drawing in a while, and only one waiting at a time. (postInvalidateDelayed in a drawing piles up: every other cause of a drawing adds a chain.) */
    private boolean laterOn;
    private final Runnable laterRun = new Runnable() { @Override public void run() { laterOn = false; invalidate(); } };
    private void later(long ms) { if (!laterOn) { laterOn = true; postDelayed(laterRun, ms); } }
    private void dustSoon(long ms) { long now = SystemClock.uptimeMillis(); if (now >= dueAt) { dueAt = now + ms; postInvalidateDelayed(ms); } }
    private void soon() {
        long now = SystemClock.uptimeMillis();
        if (now >= dueAt) { dueAt = now + FRAME_MS; postInvalidateDelayed(FRAME_MS); }
    }
    private long leftAt;                  // when we were last covered or left
    private static final long LONG_AWAY_MS = 10 * 60 * 1000;

    @Override
    public boolean onGenericMotionEvent(android.view.MotionEvent e) {
        // Joysticks only. A mouse (the scrcpy window, or a cursor parked over the virtual telly)
        // also sends these events, with AXIS_X in PIXELS — one hover and the lit eyes leave the
        // screen until the process dies. Caught on the virtual telly, 12 Dec 2026 (spec 014 QA).
        if ((e.getSource() & android.view.InputDevice.SOURCE_CLASS_JOYSTICK) == 0) return super.onGenericMotionEvent(e);
        float x = e.getAxisValue(android.view.MotionEvent.AXIS_X), y = e.getAxisValue(android.view.MotionEvent.AXIS_Y);
        if (x * x + y * y < 0.02f) x = y = 0f;                   // a resting stick is never quite at zero
        if (Math.abs(x * LOOK - stickX) + Math.abs(y * LOOK - stickY) >= 1f || x == 0f && y == 0f && (stickX != 0f || stickY != 0f)) {
            stickX = x * LOOK;
            stickY = y * LOOK;
            soon();
        }
        if (friend.gazing() && flyOn) {
            float m = (float) Math.hypot(x, y);
            boolean live = m >= PAD_AIM;
            if (live || padAim) {
                long n = SystemClock.uptimeMillis();
                advanceFlight(n);                                 // the push so far is settled before it changes
                padAim = live;
                float thrust = live ? Math.max(0f, Math.min(1f, (m - PAD_THRUST) / (1f - PAD_THRUST))) : 0f;
                if (thrust > 0f && padThrust == 0f) padThrustAt = n;
                padThrust = thrust;
                if (live) { aimX = x / m; aimY = y / m; aimAt = aimReturnAt = n; friend.touch(n); }
                invalidate();
                // Swallowed, or the system would also turn the stick into arrow keys and the two would fight over the aim.
                // The controller's own arrow pad arrives in the same event (the hat), so that is let through.
                if (e.getAxisValue(android.view.MotionEvent.AXIS_HAT_X) == 0f && e.getAxisValue(android.view.MotionEvent.AXIS_HAT_Y) == 0f) return true;
            }
        } else { padAim = false; padThrust = 0f; }
        return super.onGenericMotionEvent(e);                    // not swallowed: the stick still moves the focus
    }

    private float glideX, glideY;         // the tile the focus ring is gliding from
    private long glideAt = -1000;
    private int glideR = -1, glideC = -1, fromCol = -1;   // the tile, and the person, the focus has just left

    private long lastPress;
    private int burst;                    // quick presses in a row, 0 to 4; lights more stars

    // A meter, read from the Mac with "dumpsys activity tv.graphene". Costs two clock reads a frame.
    static int draws;
    static long lastDrawNs, worstDrawNs;

    // Later: Day while the sun is up, Night once it is down. For now, Night only (Laurie, 3 Dec 2026).
    private static final boolean THEME_FOLLOWS_SUN = false;
    private Theme theme = Theme.NIGHT;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint clock = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint note = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final android.graphics.Path path = new android.graphics.Path();

    // The login screen (spec 006, section 7; design/login-proposal-2026-12-03.png). One centred column:
    // a big clock and the date, the people as cast shapes in a row, the code slots under a grown-up,
    // the name bottom left and the weather bottom right. The person's number picks the shape:
    // Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle (Laurie, 3 Dec 2026).
    private static final float P_TOP = 480f, P_SIZE = 150f, P_PITCH = 270f;
    private static final float[] P_EYE_Y = {18.5f, 72f, 60f, 78f};  // triangle low, circle centred, square high, quarter-circle mid
    private static final float SLOT = 40f, SLOT_GAP = 16f, FOOT = 1008f;
    // The cast's own colours, from the family they come from: one lit in full colour with navy eyes, the
    // others resting in grey. Each colour has a pale partner, used as the bar behind the lit one's name.
    private static final int[] P_COLOUR = {0xFFFFB900, 0xFFEE5A22, 0xFFAAEA49, 0xFF2A85FF};
    private static final int[] P_PALE = {0xFFFFE999, 0xFFFCE3D6, 0xFFDCF7B1, 0xFFD2E3FD};
    private static final int NAVY = 0xFF0F173E;
    private CharSequence date = "";
    private String almanacLine = null;
    private String moonLine = "", moonSoon = "";
    private String skyShort = "";          // the same without the turn of the year, for when there is no room
    private String skyLine = "";          // for the children: when the sun turns, where the moon is going

    // The sky sits in the header, between the name and the clock: a horizon line, the sun where
    // it really is, the moon as it really looks, clouds and rain from the weather.
    private static final float SKY_L = 420f, SKY_R = 1500f, HORIZON = 104f;   // inside the safe area (014)
    /*
     * The land on the day line is Laurie's own (specs/038; 14 Dec 2026: "if there's some way that the beauty and
     * the radiance of the EXR files ... can be carried over into our launcher"). One of her full-circle photographs
     * of the field, traced on the Mac where sky meets hedge, trees and roofs (tools/exr_horizon.py), 216 steps
     * round the whole circle, each a height from 0 to f. No picture is on the telly: these letters are the land.
     * Which one, and which way round: the blue-sky one (aedd21e4). Its sun stands 15.5 degrees up, and 15.2 is the
     * most the sun reaches at Bristol in mid December, so IF it was taken this month that sun is due south. The
     * trace is turned so that place is the middle of the line, where the sun is at midday. Guessed, not known:
     * the month it was taken, and that the photograph runs east to west from left to right.
     */
    private static final boolean HER_LAND = true;
    /*
     * Nine of her skies, packed (specs/038-skies.txt; Laurie, 14 Dec 2026: "if there's a way that you can encode
     * all of that information into a smaller file, then that can get into the launcher"). For each: what lit it
     * (0 the sun, 1 the moon), how far across the picture that light stood (degrees from its left edge), how high
     * it stood, the tallest thing on the skyline in degrees, and the skyline itself, 72 steps round the circle.
     * The launcher picks the sky whose light stood nearest to where the real sun or moon stands now, and turns
     * its land so that light is under ours. The tenth sky (a night with no light) is left out: too dark to trace.
     * Guessed, not known: that her photographs run east to west from left to right.
     */
    private static final int[] SKY_BY = {0, 1, 0, 0, 0, 0, 1, 0, 1};
    private static final int[] SKY_AZ = {28, 149, 62, 156, 47, 209, 107, 98, 171};
    private static final int[] SKY_UP = {71, 34, 6, 78, 4, 16, 47, 0, 47};
    private static final int[] SKY_TOP = {42, 19, 40, 30, 35, 22, 20, 23, 26};
    private static final String[] SKY_LAND = {
        "553222223688888998bcdeeeeeddddaaaabcdeedcbaaaa9988776337b9cfffefeefdcc9b",
        "777788988554acc922211222420025664468cdcdec9889aa53343368afff743332288877",
        "becec1112122222227a99986567aceefffffeddda85679abccba97776666533338baeffe",
        "3423223322662333344664355ccba99aacedcb897aeffffa668cc88974556bb811111111",
        "2345433445544334443663355434666659999bbb86665bcd989ab87799ffffc9764aa732",
        "e951000212121222224455228bb934435668878aa95789cddbcffeaaacffd87677676688",
        "544112221dffb335567655659bb9bdeed99bb86666667eff86322112a321220016110255",
        "aabcdcbb66665566bcffb4444558895569aaa8adecefebbbdd98cb8898bce9744444affd",
        "333222223222100101100002224ab7874566426667bdefff668888659955554556654334"};
    // Each sky's own colours, measured from the photograph: overhead, mid sky, at the horizon, the ground.
    private static final int[][] SKY_COL = {
        {0xD6E1E5, 0xB7C9D1, 0x768580, 0x5B6F52}, {0x929295, 0xA2A0A2, 0xA8A29E, 0x5F5E5B}, {0xB7C9D4, 0xC7D0D7, 0x998273, 0x5F5D47},
        {0xCFD2CD, 0xC0C4BD, 0x737669, 0x6A713D}, {0xC9D8DD, 0xBCCDD3, 0x606E6D, 0x5B6C4C}, {0x7D8FB0, 0x899FBD, 0x646D73, 0x5A6B5F},
        {0xADAAAF, 0xBAB6BA, 0xB1A49F, 0x68665B}, {0xBDD0D7, 0xA5BCC6, 0x62756D, 0x566B49}, {0x939097, 0xA39EA2, 0xA09188, 0x5D5849}};
    private final Paint fieldGlow = new Paint();
    private final android.graphics.Matrix fieldSquash = new android.graphics.Matrix();
    private int landInk;
    private final android.graphics.Path land = new android.graphics.Path();
    private int landSky = -1, landTurn = -1;
    /** Choose her sky for this minute and turn its land. Called from readSky, never while drawing. */
    /*
     * Her sky as light, not as a picture. First go (14 Dec 2026) laid her photograph behind the day line; Laurie:
     * "taken it a little bit literally ... a bit of a misnomer to just slap on the horizon like that ... deeply read
     * the EXRs for the resplendent beauty and encode it into our APK." So each sky is now 288 numbers read from it on
     * the Mac (tools/exr_light.py): the colour of its light in 36 directions round the circle at 8 heights. No tree,
     * no roof, no cloud edge survives; only where the light is and what colour. Here it is spread wide and soft
     * behind the day line, turned so its sun or moon stands over ours, with a dimmer echo of it on the ground below.
     * Made once when the sky or the hour changes; after that one plain copy a drawing.
     */
    private static final String[] SKY_GLOW = {
        "ecf3f6ebf3f6ebf3f6ebf3f6ecf3f6ebf3f6ebf3f6ebf3f6ebf3f6ebf3f6ebf3f6ebf3f6eaf3f5eaf2f5e9f2f5e9f2f5e9f2f5e9f2f5e9f2f5e8f2f5e8f2f5e8f2f5e8f2f5e8f1f5e8f1f5e8f1f5e8f1f5e8f2f5e8f2f5e9f2f5e9f2f5eaf3f6ebf3f6ebf3f6ecf3f6ecf3f6ebf3f6ebf3f5ebf3f6ebf3f6ebf3f6ebf3f5ebf3f5eaf2f5e9f2f5e8f1f4e8f1f4e8f1f4e7f1f4e7f0f3e6f0f3e6f0f3e6f0f3e6eff3e6eff3e5eff3e4eff2e4eff2e3eff2e2eef2e2edf2e2eef2e3eef2e4eff3e5eff3e6eff3e7f1f4e7f1f4e8f1f4e8f1f4e9f2f5eaf2f5e9f2f5eaf2f5e9f1f4e8f1f4e9f1f4eaf2f5ebf3f5eaf2f5e9f1f4e7f0f3e6eff2e5eff2e5eff2e4eff2e4eef2e3eef2e3eef2e2edf1e1edf1e1edf1e0ecf0dfebf0deebefdceaefdbe9eedae9eedae9eedce9efdeebf0e0ebf1e2edf2e3eef2e3eff2e5eff3e7f0f3e8f1f4e8f1f4e8f1f4e6f0f3e6f0f3e7f0f3e7f1f4e8f1f4e8f1f4e7f0f3e6f0f3e6f0f3e6f0f3e5eff3e4eff2e2edf1dfebefddeaeedceaeeddebeeddebefdceaeedae9edd9e8edd5e6ebd2e3eacfe1e8cde0e7cfe1e8d3e3ead6e5ebd9e8eddceaeedeebf0e2edf1e5eff2e7f0f3e6eff2e6f0f3e7f0f3e6f0f3e5eff2e3eef1e1ecf0e1ecf0e1ecf0e3edf1e5eff2e6f0f3e5eff2e3eef1deeaeed5e4ead1e2e8d4e4e9d9e8ecdae9edd8e7ecd4e4ead0e2e9cbdfe6c5dae2c0d8e0bfd7e0c3d9e2c8dce5cee0e7d5e4ead9e7edddeaefe1edf1e4eff2e5eff2e2edf0e3eef1e5eef2e4eef2e3eef1dfeaeedae7ecd8e6ebdae8ece0ebefe5eff2e6f0f3e5eff2e3eef1dbe8eccedfe6cadde4cfe1e6d7e7ebd9e8ecd5e5ebd0e1e8cadfe6c3dae2bbd4deb7d2dbb7d1dbbdd5dec4d9e1cbdee6d4e4ead9e7edddeaefe1ecf1e2edf1e2edf1dfebefdfebefe0ebf0e2ecf0e1ecefdde9edd8e5ead6e5e9d8e6ebdfebefe4eff2e6f0f3e5eff2e3eef1dbe8eccddee5c9dce3cee0e6d7e7ebd9e8ecd5e5ebcfe1e8c9dee5c1d9e1b8d2dcb3cfd9b3cfd9bad3dcc2d8e0cbdee6d4e4ead9e7edddeaefe1ecf1e2edf1e1ecf0deeaeedde9eeddeaeee1ecefe1ecefdde9edd8e5ead6e5e9d8e6ebdfebefe4eff2e6f0f3e5eff2e3eef1dbe8eccddee5c9dce3cee0e6d7e7ebd9e8ecd5e5ebcfe1e8c9dee5c1d9e1b8d2dcb3cfd9b2ced8b9d2dbc2d8e0cbdee6d4e4ead9e7edddeaefe1ecf1e2edf1e1ecf0",   // 0625a54e
        "47484a46464a45454944454843444843444743434643434644444744444744444744434642424642424642424643424643434744434745434745434645434745444745444746454846454948464b49474d4a494d4a4a4f4b4b504c4c514d4c504d4c504c4c4f4a4b4e49494d4c4d504e4e514e4e52504e52504e524e4d504c4b4d4d4b4d4e4c4f504e514f4e504c4c4f4a494d47474b45464944454945464a47474b4a484c4b484c4c494c4c484b4b474a4a47494a474a4b494d4d4b514f4e535151555352565553575754575653565352545150534e4e5155565a59595e5c5c605f5d61605d61605b5e5d595b5e595b5f5a5d5f5b5d5d5a5c59575a5554575050534b4c50484b4e494b4f4b4c514e4c52504e52514e52514d51504c4f4e4a4c4c484b4d4a4e504e5254525758565a5d595c605b5d605b5d5d585c58565a5554595253585c5d6361626765656a69676c6b686c6b676a6a65676a63666a64666964666663656260625b5b5e56575a535356515154525154525154515054504f554f4e534f4d524f4c504d494d4a464a4b474b4f4c4f5753565e595c625d5f615d605e5c605b595f56575d55565c56585d6a696d716e73757275787476797477787376757072746d6f736b6d706a6b6d686a686567616163605f60605f5e5b5959545355515054515054514f54504d534d4a514a484e47454b4541464743474f494b59535460595a625c5e5e5b605b5b61595a6058595e5a5a60606065897f7d938785988b889b8d899a8c8a9589888b8182837a7b7e7374796f6f746c6c6d6768656264616061605f5e5857584f4f534b4b504a4b504c4c514e4c514e4b4f4a474b4543474542464e474959504f615757635b5c615b5d5f5b5e5d5a5e5c5a5d605d5f6a6667797171a89488b29c90b7a095b8a39abaa69db5a39ca395929689888f807d8776737e6f6c7167676360625c5c605a5a5e5a575b5955595350544b4a4f49494e4c4b504e4c4f4e4a4c4d484a504a4b574f4e615653695e5b685f5e645d5e635c5d625b5b605a596a625f7f726d95847bb49c8cbca393bea597c0a89cc3aea3beaba2ab9b979f908d9b8985937e7886746f746a686461645f5e625d5c61605c60625c5e5a56584d4b5049494e4c4b504f4c50504a4d524b4c57504f5c53516257536b5e5b6a605e655e5e675e5d665d5a645b5770645e87776e9f8c7f",   // 1e863749
        "bcd3dfbdd3e0bdd4e0bed4e1bed5e1bfd5e1bfd5e2bfd5e2bed5e2bed5e1bed5e1bed5e1bed5e1bed4e0bdd4e0bcd3dfbcd3dfbcd3dfbcd3dfbcd3e0bcd3e0bcd3e0bbd3e0bbd3e0bbd2dfbbd2dfbad1dfb8d0dfb8d0deb7d0deb6d0deb6d0deb7d0deb7d1deb9d1debad2dfc0d6e3c2d7e4c4d8e4c5d9e5c7dae6c8dbe6c9dbe6c8dbe6c7dae6c5d9e5c4d9e5c4d9e4c5d9e4c6d9e4c6d9e4c5d7e3c4d7e3c4d7e2c5d7e2c5d8e3c6d8e3c6d9e3c5d8e3c5d8e3c4d8e3c3d7e3c0d5e2bdd4e1bbd3e0b9d2e0b8d1dfb7d0deb7d1deb9d1dfbbd3e0bed4e1c6dae5c9dde7ccdee8d0e0e9d3e2ebd4e3ebd5e3ecd5e3ecd3e2ebd0e0eacfdee9ccdde8ccdce7cddde7cedde7cedde6cddce6cbdbe5cbdbe5ccdce5cddce5cedde6cedde6cedde6cddde6cbdce5c8dbe4c3d8e3c0d7e3bed6e2bdd5e1bbd4e0bad3e0bcd3e0bed5e2c1d6e3ccdde8d1e1ead4e2ead9e4ebdde7eddfe8eee0e9eee0e9eedfe8eedce7edd9e6ecd6e3ead2e0e9d1dfe8d1dfe7d1dfe7d1dee7cfdee6cfdde5d0dee6d2dfe6d3dfe7d3e0e7d3e0e7d2dfe7d1dfe6cedee6cadce5c6dae5c4d9e4c1d7e3bfd6e3bdd5e2bed5e2c1d7e3c5d9e4d0dfe8d6e3eadae3e9dfe5e9e4e8ece7eaede9ecede9eceee8ecefe6ebefe2eaeedde7edd7e4ead3e1e8d0dfe7d1dee6d2dee6d1dee6d0dde5d3dfe6d5e0e7d7e0e7d8e0e7d6e0e7d5dfe6d4dee5d2dee5cedde5cbdbe5c8dae4c5d9e3c2d8e3c0d6e2bfd6e1c3d8e3c8dbe5d0dfe7d6e1e8dce0e5e1e0e2e6e3e4ebe6e6eeeae8efecebeeedecebedefe8edefe3e9eddbe5e9d5e2e7d1dfe6d1dee6d2dee6d1dee6d0dde5d3dee6d7dfe6d9dfe6d9dfe5d8dfe6d5dfe6d4dee5d3dce3d0dae2ced9e2cad8e2c7d8e1c4d8e1c0d5e0bfd4e0c2d7e2c8dae4d0dfe7d8e1e7e0e0e0e9e0dbefe3ddf2e7dff4eae1f4ece4f2ece8edededeaeceee5eaecdde5e9d6e2e7d1dfe6d1dee6d2dee6d1dee6d0dde5d3dee6d7dfe6d9dee5d9dfe5d8dfe6d5dfe6d4dee5d3dbe2d1d9e0ced7dfcad6dfc7d5dec5d5dec1d3ddbed3dfc2d7e2c8dae4d0dfe7dae2e6e5e2def2e5d7f7e9daf9eee0faefe2f9eee2f4ede6edededeaeceee5eaecdde5e9d6e2e7d1dfe6d1dee6d2dee6d1dee6d0dde5d3dee6d7dfe6d9dee5d9dfe5d8dfe6d5dfe6d4dee5d3dbe2d1d9e0ced7dfcad6dec6d4dcc5d3dbc1d2dbbed3dec2d7e2c8dae4",   // 415f8823
        "e0e3dfe0e3dfe1e4dfe2e5e0e2e5e1e2e6e1e3e6e1e3e6e1e3e6e2e3e6e1e3e6e2e4e6e2e4e6e2e4e7e2e4e7e2e4e7e2e4e7e3e4e7e2e4e7e2e3e6e2e3e6e1e2e6e1e2e5e1e1e4e0e1e4e0e1e4e0e0e4dfe0e3dfdfe3dedfe3dedfe3dedfe3dedfe3dee0e3dee0e3dee0e3dee1e4dfe2e5e0e2e6e0e3e6e1e3e6e1e3e6e1e3e6e1e3e6e2e3e6e2e4e7e2e4e7e2e4e7e2e4e7e2e4e7e2e4e7e3e5e7e3e5e7e3e4e7e3e4e7e2e4e7e1e3e6e0e2e5dfe1e4dfe0e4dee0e3dee0e4dedfe3dedee2dddee2dddee2dddfe2dddfe2dddfe2dddfe2dde0e3dee0e3dee3e6e1e4e7e1e3e6e1e2e6e0e3e5e0e3e6e1e4e7e2e4e7e2e4e7e2e4e7e2e4e7e2e3e6e1e2e5e1e2e5e0e2e5dfe2e5dfe2e5dfe2e5dfe1e4dee0e3dddfe3dcdee2dcdee2dcdde1dcdde1dbdde1dbdde1dbdde1dbdee2dcdee2dcdee2dcdee2dcdee2dcdfe2dde0e4dee2e5e0e2e4dfe2e5dfe0e3dddee2dcdfe2dcdfe2dde2e5dfe2e5e0e2e5e0e1e4dfe1e3dedfe2dddee1dbdde0dadcdfd9dbdfd9dce0d9dce0d9dce0d9dbdfd8daded7daded7daddd7d9ddd6d8dcd5d8ddd5d8ddd6daded7dbdfd9dcdfd9dbdfd9dce0d9dde0dadde1dbdfe2dce0e3dedcdfdadcdfd8daddd6d8dcd5d7dbd4d8dbd5dcdfd9dee2dbdee2dbdde0dadbdfd8d9ddd6d6dad3d4d8d1d2d6cfd3d7d0d6dad3d7dbd4d7dcd4d7dbd4d6dad3d6dad2d5d8d1d1d5cdcfd3cbcfd4ccd1d6ced5d9d1d7dbd4d7dbd5d7dbd4d8dcd5d9dcd5d9ddd6dbded8dcdfd9d4d8d0d4d8d0d4d8d0d3d7cfd2d6ced1d5cdd3d7cfd6dad2d6dad3d8dbd3d9dcd5d8dbd4d3d7cfced3cacbd0c7ccd0c8d0d4cdd4d7d0d4d8d0d3d7cfd3d7cfd3d7cfd1d4ccc8cdc4c2c7bec4cac0c9cec5cdd1c9cfd4cccfd4ccd0d4ccd0d4ccd0d4ccd1d5cdd4d8d0d4d8d1ccd1c8cfd3cad0d5cbd1d5ccd1d4cccfd3cad0d4cbcfd3cacdd1c8cfd4cad4d8cfd6dad2d3d6cecdd1c8c9cdc4c9cdc5ced2cad3d6cfd3d7cfd1d5ccd1d5ccd2d6ced0d4cbc5cac0bdc2b8c0c5bcc5cac1c8cdc4c8cec4c8cdc4cacfc6cad0c6c8cdc3c9cec4cacfc6cbd0c7ccd0c7ced2c9cfd4cad2d5ccd2d6cdd2d5ccd2d6cdcfd3c9c9cec4cbd0c6d0d5cbd3d7cfd2d6cdcdd1c8c9cdc4c9cdc5ced2cad3d6cfd3d7cfd1d5ccd1d5ccd2d6ced0d4cbc5cac0bcc2b7bfc5bbc4c9c0c6cbc1c6cbc1c5cbc0c8cdc3c8cdc3c4cabfc3c8bdc6cbc0c8cdc3",   // 73520073
        "ddeaefddeaefddeaefddeaefddeaefdceaeeddeaeeddeaeedeeaefdeebefdfebf0dfecf0e0ecf0e0ecf0dfecf0dfebf0dfebefdfebefdeebefdeeaefddeaefdceaefddeaefddeaefdeeaefdeeaefdeebefdeeaefdeebefdeebefdfebf0dfebf0dfebefdeebefdeebefddeaefddeaeedce9eedce9eedbe9eddbe8eddae8eddbe8eddbe9eedce9eeddeaefdfebf0dfecf0dfebefdfebefdeebf0ddebefddeaefddeaeedbe9eedbe8eddae7eddae7eddbe8eddbe9eedce9eeddeaefdceaeedde9eedde9eeddeaeedeebf0dfecf0dfecf0dfebf0deebefddebefddeaeedeeaeedeebefddebefddeaeedbe9eedbe9edd9e8edd9e8eddae8eddbe9eedbe9eddbe8eddbe8eddbe9eddbe9eddbe9eddae8edd8e7ecd7e6ebd7e6ebd8e6ecdae8eddae8eddae8eddae8edd9e7ecd8e6ebd8e6ebd8e7ebdae8eddae8eddae8eddbe9eddce9eedceaeedce9edddeaeedeeaeeddebefdceaeedae8edd6e6ebd4e4ebd3e4ead4e5ead6e6ebd7e6ebd7e6ebd9e7ecdae8ecdae8eddae8edd8e7ecd6e5ead5e4e9d4e4e9d5e4ead6e5ebd6e6ebd6e5ead5e4ead5e4e9d4e4e9d4e4e9d4e4e9d5e4e9d4e4e9d4e4e9d7e6ebdae8ecdbe9edd4e4e9d4e4ead6e6ead9e7ecd8e6ebd2e3e9ccdfe7c9dde5c7dce4cadfe6d0e2e8d3e4e9d6e6ead9e8ecd9e8edd9e8ecd8e7ebd5e5ead3e2e8d2e2e7d1e1e7d1e1e6d1e1e7d1e2e7d0e1e6d0e0e6d1e1e7d1e2e7d2e3e8d2e3e8d2e3e8d0e1e7cfe1e7d2e2e8d5e5e9d5e5eac5dae2c6dbe3cadde4ccdfe5c9dde4c4dae2c0d7e0bed6dfbcd5dec0d8e0c8dce4cfe1e7d5e5ebd8e7ebd8e7ecd8e7ecd6e6ebd2e2e8cfe0e6cee0e6cddee4ccdee4cddfe5cddfe4ccdee4ccdee4cddfe5cedfe5cfe1e6d1e2e7d0e0e6cadde4c5dae1c6dbe2c6dce3c5dbe2c4dae1c6dbe2c6dbe2c0d8dfbad4ddb6d1dbb7d2dbb8d1dbb7d1dbbad3ddc0d7e0c8dde4d1e2e8d5e5ead5e6ead6e5ead4e4e9d0e1e7cee0e6cddfe5cadce3c8dbe1cadce3cbdde4cadce3cadde3cbdde4cbdde4cee0e5d0e1e6cee0e6c6dae1bcd4ddbdd5debfd7dfc0d7dfc6dbe2c9dde3c6dce2bfd7deb7d2dbb3cfd9b5d0dab6d0dab6d1dbb8d2dcbcd5dec5dae2cee0e7d2e4e9d4e5e9d5e5ead4e4e9d0e1e7cee0e6cddfe5c9dce3c7dae1cadce3cbdde4cadce3cadde3cbdde4cbdde4cee0e5d0e1e6cee0e6c5d9e1bbd3dcbbd4ddbfd7dfc0d8e0",   // 84a9c8ce
        "7490bf738fbe738fbe728ebe728ebd728ebd728dbd718dbd718dbd718ebd728ebe728ebe748fbf7490bf7591c07692c17894c27995c37b96c37b97c47c97c47c98c47c97c47c97c47b97c47b97c47b96c37a96c37995c37894c27793c17792c17691c07591bf7591bf7490bf728ebf738fbf738fc0728fc0728ebf728ebf718dbe708dbe708dbe708cbe708cbe718dbf748fc07691c17893c37b96c57e99c7819cc8859fca87a1cb87a1cb85a0ca849eca829cc87f99c67d97c57b95c47a93c37a93c37992c27690c1758ec0738dbf738dbf738ebf738ebf758ec37691c37692c47693c47694c47693c47693c37592c37491c1738fc1738ec1748ec27790c47a93c57c96c7819cc986a1cc8ca6cf92acd294add292acd18fa9d08ca5ce87a0cb8299c97d93c5798ec3788bc1788dc2788cc27489c07286bf7085be7087be728ac0738cc17993c87c97c97d9acb7f9ccc7f9dcc7f9ecc7f9dcb7e9cca7b99c87895c67793c67893c77b94c97e97ca809bcb85a1cd8ba7d092add399b3d69eb6d69cb5d597b0d292abd18ca5ce849ccb7e94c8788cc47689c2778ac27689c17283bf707fbd6f80be7186c0748ac3768ec57b9bca80a0ce83a3d087a7d289a9d389a9d388a8d287a6d182a2cf7e9dcc7c9bcc7d9bcc7e9dcd81a0ce82a3ce87a7cf8eadd295b2d39fb9d6a6bed7a7bdd6a1b8d49bb3d394aed18aa6ce819fcb7a98c77897c47997c37691c27189c07087c0718ac17390c47594c67797c882a7ce89acd28eb1d492b4d795b6d895b6d893b5d790b2d68caed487aad186a9d085a8d087aad18badd190afd099b3cfa1b8d1a8bed3b1c4d6b8c8d8bbc9d8b6c6d7acbfd5a0b8d393b0d187a9ce7fa2ca80a3c786a6c682a3c57b9cc57b9cc47c9ec57ca1c77da3c97da3cb8db1d09abbd5a4c2d9a9c5dcaac6dca9c5dca6c3dba3c2da9ebfd999bbd798b9d597b7d395b5d39ab6d2a4b8ccacbac7b4bfc9bdc5cec1c9d1c6cdd4d0d3d8d0d5dac1ccd8aabfd498b4d18cadcf83a7cb89aac98fadc88aaac784a7c686a7c485a6c285a9c688adcb87adcd93b6d1a7c3d8b7cedcbcd1debbd0deb8cddbb4cbdab2cbdbacc9dba5c4d9a4c1d5a2bdd29bb8d2a1b9d0acbccab3bbc3b8bfc5c1c6cbc4c9cec8cdd1d5d6d7d8d9dac8d0d8adc0d498b4d18cadcf84a7cb8babc991aec88babc786a8c687a8c286a5bf86a9c48baeca8bb0cd",   // aedd21e4
        "777076787077777076776f76766f76746e75716d746f6c736c6a726a697069687068676f68666f68666f68676f6a67706b68706d68716d69716e69716f69716f69716f6a716f6a716e6b726f6b726f6c736f6c736f6c74706d74716e75726e75726f75746f75756f75766f767e777e80787e80787e7f777d7c757c78737b7270796f6e776c6c756a6b746b6a736969726968706867706866706966706b68716c69726f6a73716c73726c73726b73726c74716b74706c74716e76726f7774707775717876727978737a78747b79747b7a757c7b757c7c767d857e84888085888085867f83827d827c798076757e74747c75737b77757b78747b777379746f76726d756f6b736d6a726c68726a67716d6972706c74726d75736d75726d75726e757470777972797c747a7e767c7f787e80797f817b81817d82827d83827d83827d83837d8391898e948a8d95898c9287898c84888480867f7d857f7d84817d84848085868185817d8177747b737078716d76716d75706c756d6a746b69736c6a746f6c75706d75726e767771777d737880757a7e767b7b777e7c79817d7c8481808684828986848a88858c8a878d8d888d9f989da3989ca49799a293949c8f90938a8d8c858b88848a8582898382878381867e7c8277757d75727b727079736f78747078746f78736f77716e776f6d77716e767770768074778276797d757b79767d7978807d7c8481808888868d8c8a91908e9494919898949b9b969cb7adaeb9adaeb9abaab6a4a2ae9c9aa594949c9091928c908b888e88858a878288867f84817b817d787f79757d79747c7a747c7b747b7e767c7f767b7b747a7a737881757887777885797b81797d7f797f807b818580858d888c9691959d979ba39c9fa9a1a4afa6a8b3a9abd3c2bbd5c4bdd3c2bbcab7b0bda8a2b19e9aaa9c9aa49a9b9c9495968d8e95898b8f8688867f857f7b817b777e7c767d7f777e80787e827a7e857a7d85797b86797a8a79798d7a798c7c7c8b7d7e897c7d857a7c8a7f7f968b8aa79b99b0a39fb5a7a2bfafa9c9b8b1cfbdb7decbc1e3d0c4e2cec0d7c1b5c4aea5b5a29cb1a29fada29fa499979c908f988d8c91888a8680857f7b817a777e7c767d7f787e81797e837a7e857b7d867a7a897a7a8d7a798e7b79907e7c907f7c8c7d7a8778768b7c779b8a84b3a097beaa9fc2ada0ccb4a5d6beaedac5b8",   // bfccebc3
        "cee2e9cfe3e9d0e3e9d1e4ead1e4ead2e4ebd2e4ebd2e5ebd3e5ebd3e5ebd3e6ecd3e6ecd3e6ecd2e5ebd2e5ebd2e4ebd1e4ead1e4ead0e4ead0e4ead0e3eacee2eacee2e9cde1e9cce0e8cce0e8cbe0e8cbe0e7cadfe7c9dfe7c9dfe7cadfe7cadfe7cbe0e8cce1e9cce1e9cce1e7cee3e9d0e4ead2e5ead2e5ebd3e5ebd4e5ebd4e5ebd4e5ebd3e5ecd3e6ebd3e6ecd3e6ecd4e6ecd4e7ecd3e6ecd3e5ebd1e4ebd0e3eacfe3e9cde2e9cbe0e8cadfe7c8dee6c7dde5c6dde5c5dbe4c2dae3c1d9e3c0d8e2c2d9e3c4dce4c6dce5c8dee6cadfe7cadfe7cbe1e7cee2e8cfe3e8d2e5ead3e6ebd5e6ecd6e7edd7e7edd6e7edd5e6ecd3e5ebd2e4ead2e6ebd2e5ebd1e5ead0e3eacfe3e9cee2e9cce1e8cbe1e7c9e0e6c6dee5c5dde5c3dbe3c1dae2bfd8e1bbd5dfb5d2dcb2cfdab1cedab4d0dcb9d4dfbed8e1c4dbe4c7dee5c9dfe6cfe3e9d2e5ead4e6ebd6e7ecd8e8edd9e9eedaeaefdbeaefdbeaefd9e9eed7e7edd4e6ebd0e4e9cbe1e7c7dee5c4dce4c4dce4c4dce4c2dbe3c1dae2bfd9e1bdd8e0bcd6dfb9d5deb8d3ddb5d1dbaccbd6a2c4d09ec1ce9cc0ce9dc0cea2c4d1abcad6b9d3dec3dae3c9dee6cee2e8d4e6ebd6e8edd7e8edd8e8edd9eaeedbebefdcecf0dcebf0dbeaefd8e9edd4e6ebcde1e8c4dce3bad5dfb5d2dcb5d1dcb4d1dbb1cfd9b0ced8afcdd8aeccd7adccd7adccd7abc9d5a3c4d198bbc98db3c38bb2c28cb2c38bb3c38db5c594b9c9a4c5d2b5d1dbc2d9e2cadfe6d1e4ead2e5ebd1e5ead0e4ead0e4ead1e5ead4e6ecd7e7edd8e8edd6e7ecd1e4eac8dee5bcd7e0b1cfdbabcbd7aacbd7a8c9d5a3c5d1a0c3cfa0c2cf9fc1cf9fc0ce9dc0ce98bbca8fb4c485acbd81a9ba83abbc84acbd83acbd83acbd85aebf91b7c6a3c5d2b7d3ddcbe0e7d2e5ead0e4eacce1e8c8dfe6c6dee5c5dde5c9e0e7cfe3e9d4e6ebcee2e9c7dde5bed7e0b4d1dbaacbd6a4c6d3a4c7d2a5c7d29fc2ce9bbfcc9abecc99bdcc99bccb96bac98fb5c587aebf80a8b97ea6b77fa7b880a9b97fa9ba80aabb83acbc8cb4c29dc1ceb5d2dccbe0e7d2e5ead0e4eacae0e7c5dde5c3dbe3c2dbe3c6dde5cee2e8d1e4eacadfe6c1d9e1b8d3ddb0ced9a6c8d4a0c4d0a1c5d1a4c6d29fc2ce9bbfcc9abecc99bdcc98bccb95b9c98fb4c486adbe7fa7b87da5b67ea6b77fa8b880a9ba83acbc86aebd8db3c29dc0cdb5d2dc",   // c2264588
        "4e4a524e4a524e4a524e4a524e4a524e4a524e4a524d4a524d4a524c4a524b495249485147475047475045464f45454f44444e44444d44444d44444d44434d45444d45444d46444d47444e49454e4a454e4b464f4b474f4b47504c47504c48514c48514d49514d49514d4952514e56514e57524e57534f58555159565259575259565159545158514f584e4e574c4c564a4b544a4b53494a5249495249485149475049474f49464f48454f46454e46444d44434c44434c46444c49454d4b464f4c474f4b47504c48514d4a534d4b534f4c54504d55504e565b555c5b565d5b575f5c59605f5a62605b62625c63635c62605b625b596157576054555f54545d54535b545259535057524f56504d544e4c524e4a524d4a524c49504b485048464f45454e45444d46444d48464e4a47504b49514e4c53524e565650575953595a545b5a555c5d5b63605d656460676863696a646a6c656a6e656a70656b6e666b68646b64626b616069605e665e5c635a596058565d58585d56555b4f4e564c4b544b4a524b4a534c4a534c4a524b49514a48514846504847504a4951504c535951555f54595f565a5d575d5c58605c596162616966656d6c6a71746f757872777c73777f72768070737e6f72776e72746d72716b716c676e64626a5d5d6459596159586056555c504f574d4c554c4a534c4a544c4b544d4b53514c54534d54514b534d4a53514c535a505462545761565a5d575c5b585f5c5b625e5d66736c71797377837b7e8e8487978a8c9b8d8e9c8c8d9b8887998281927d7b8c7a79857678766d716662675d5b615e5b615f5a615d575e58545b555159524f57514d56514d56504d55554f565a51575b5155584f545c515563545665575863595c615a5e625c60665f646b656a85767592817ea18e88b19b95bca69ec2aca4c4afa8c3aea6bda79eb49990aa8f859b867f807472655f615c5659655d60696064645e635c595f57555d54515a534f58524e57524e575751585b52585b50535c4f516253546757566a5a5a6a5c5c6a5d5e6d60607365657a6c6b8f7a73a2887db49788c4a595ceaf9ed5b9a7dac1b0dbc4b3d7beaeccb1a0bfa391ab9385887a7467605e5c5556665e606a62666560645e5a6058555d54525a544f58524e57524e575751585a52575a4e515a4d4e6152526857566d5c5a6e5e5c6d5e5d70615f786663816d69",   // e35e422e
    };
    // Measured from each of her skies in true light (exr-skies/light-read-2026-12-14): overhead, half way up and at the
    // horizon, each on the light's side and then on the far side. The horizon's two colours give the picture a
    // light side and a far side (round two of review: "no light side and no far side").
    private static final int[][] SKY_SIX = {
        {0x668391, 0x5D7A87, 0x5A7682, 0x3F5865, 0x688592, 0x668391},
        {0x252527, 0x2B2B2D, 0x373537, 0x38373A, 0x4C4341, 0x3D3531},
        {0x445D75, 0x405970, 0x728391, 0x576C7D, 0xD79A63, 0x3E586C},
        {0x798074, 0x6D746A, 0x636A5E, 0x686E63, 0x737B70, 0x4A4F44},
        {0x5D7B8A, 0x5E7B8B, 0x55727F, 0x526D7A, 0x5F7D8E, 0x607D8C},
        {0x556EA0, 0x4C6597, 0x6883B1, 0x5772AA, 0x4F6899, 0x95AEBF},
        {0x2A292D, 0x2D2B2F, 0x353337, 0x373539, 0x2B292C, 0x674E42},
        {0x5F8292, 0x537486, 0x688B9A, 0x355160, 0x5A7E8E, 0x5B7D8E},
        {0x26272D, 0x2E2B30, 0x343339, 0x3C383D, 0x2A282E, 0x936D5C}};
    private android.graphics.Bitmap skyPic;
    private int picSky = -1, picAt = -9999;
    private final Paint picP = new Paint();
    private static final float PIC_LINE = 300f, PIC_H = 470f;     // where the day line lies in the light's own picture, and its height
    private static int rich(int c, float k) {                     // the same colour, more of it
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(c | 0xFF000000, hsv);
        hsv[1] = Math.min(1f, hsv[1] * k);
        return android.graphics.Color.HSVToColor(hsv);
    }
    private static int thin(int c, float a) { return Math.round(Math.max(0f, Math.min(255f, a))) << 24 | (c & 0xFFFFFF); }
    /*
     * Second reading (the same evening; four reviewers, and Laurie: "The EXRs are merely a jumping off point from which
     * you will infer and create"; "Think of Turner's paintings of the smog"). The first wash was a flat grey band:
     * averaged colours cannot hold a sun. So the light is now built in layers, once, into one picture:
     *   1. her sky's 288 colours, soft and faint, for the lie of the light round the circle;
     *   2. her sky from overhead to horizon, top to bottom, its colours deepened;
     *   3. a bloom where the real sun or moon stands, in her sky's brightest colour warmed by how high the light is:
     *      rose-gold when low, pale gold when high, silver for the moon; wide and thin under cloud, tight when clear;
     *   4. a haze along the horizon instead of a hard line, lying a little way onto the ground;
     *   5. a few faint rays, only by day under broken cloud.
     * Rain banks it all down. Nothing here moves; it is remade when the hour, the sky or the weather changes.
     */
    private void backdrop(int best, float lx) {
        float cloud = weather.known ? weather.cloud : 0.3f, sunH = sky.sunHeight;
        boolean moon = SKY_BY[best] == 1, rain = weather.known && weather.rainMm > 0.1f, dusk = !moon && sunH < 6f;
        int at = Math.round(lx / 8f) * 31 + Math.round(cloud * 5f) * 7919 + Math.round(Math.max(-8f, Math.min(8f, sunH))) * 104729 + (rain ? 1 : 0);
        if (best == picSky && at == picAt) return;
        picSky = best; picAt = at;
        if (sunH < -6f && sky.moonHeight <= 0f) return;   // a moonless night shows no light, so none is made (engineering review)
        try {
            String hex = SKY_GLOW[best];
            int[] px = new int[38 * 5];                   // the lower sky: 0 to 56 degrees up, the top of it first
            int lightC = 0, most = -1;
            for (int i = 0; i < px.length; i++) {         // one direction more at each end, so the circle joins without a seam
                int cell = 108 + (i / 38) * 36 + ((i % 38) + 35) % 36;
                px[i] = 0xFF000000 | Integer.parseInt(hex.substring(cell * 6, cell * 6 + 6), 16);
                int lum = (px[i] >> 16 & 255) * 3 + (px[i] >> 8 & 255) * 6 + (px[i] & 255);
                if (lum > most) { most = lum; lightC = px[i]; }
            }
            android.graphics.Bitmap src = android.graphics.Bitmap.createBitmap(px, 38, 5, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Bitmap mid = android.graphics.Bitmap.createScaledBitmap(src, 304, 40, true);   // two soft steps, not one hard one
            if (skyPic == null) skyPic = android.graphics.Bitmap.createBitmap(1920, (int) PIC_H, android.graphics.Bitmap.Config.ARGB_8888);
            skyPic.eraseColor(0);
            Canvas c = new Canvas(skyPic);
            Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
            android.graphics.Shader.TileMode CL = android.graphics.Shader.TileMode.CLAMP;
            // 1. the lie of her light round the circle, faint
            float x = lx - SKY_AZ[best] / 360f * 1920f;
            x -= 1920f * (float) Math.floor(x / 1920f);
            for (int k = -1; k <= 0; k++) {
                float l = x + k * 1920f - 53.33f, r = l + 2026.67f;
                c.save(); c.clipRect(x + k * 1920f, 0f, x + k * 1920f + 1920f, PIC_H);
                c.drawBitmap(mid, null, new RectF(l, PIC_LINE - 220f, r, PIC_LINE), p);
                c.restore();
            }
            src.recycle(); mid.recycle();
            android.graphics.Bitmap row = android.graphics.Bitmap.createBitmap(skyPic, 0, (int) PIC_LINE - 2, 1920, 1);
            c.drawBitmap(row, null, new RectF(0f, PIC_LINE - 1f, 1920f, PIC_H), p);
            row.recycle();
            p.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, PIC_H, new int[] {0, 0, 0x52000000, 0x38000000, 0},
                    new float[] {0f, 0.19f, 0.69f, 0.75f, 1f}, CL));
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            c.drawPaint(p);
            p.setXfermode(null);
            // the colours: hers, deepened; the light's own, warmed by where the real light stands
            int[] col = SKY_COL[best];
            float deep = rain ? 1.2f : 1.7f - 0.4f * cloud;
            int zen = rich(col[0], deep), mids = rich(col[1], deep), hor = rich(col[2], deep + 0.2f);
            if (rain) { zen = blend(zen, 0xFF2A3440, 0.3f); mids = blend(mids, 0xFF2A3440, 0.2f); }
            zen = blend(zen, 0xFF34455A, 0.3f);           // cool overhead, warm at the horizon: the smoke in a Turner
            int warm = moon ? 0xFFC9D6F2 : sunInk();        // the same colour as the sun itself (see sunInk)
            lightC = blend(blend(rich(lightC, 1.35f), warm, 0.7f), mids, 0.22f * cloud);
            // 2. overhead to horizon
            p.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, PIC_LINE + 60f, new int[] {thin(zen, 0f), thin(zen, 34f), thin(mids, 62f), thin(hor, 104f), thin(hor, 0f)},
                    new float[] {0f, 0.25f, 0.55f, 0.83f, 1f}, CL));
            c.drawPaint(p);
            hor = blend(hor, lightC, 0.25f);
            // 3. the bloom: tighter and lower (round two), so it reads as the light itself and stays off the date
            float cy = PIC_LINE - 12f, R = Math.min(700f, (moon ? 380f : dusk ? 600f : 420f) * (1f + 0.25f * cloud));
            float A = Math.min(100f, (moon ? 78f : 132f) * (1f - 0.5f * cloud) * (rain ? 0.4f : 1f));
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.setScale(1f, 0.35f, lx, cy);
            android.graphics.RadialGradient rg = new android.graphics.RadialGradient(lx, cy, R,
                    new int[] {thin(lightC, A), thin(lightC, A * 0.6f), thin(blend(lightC, mids, 0.5f), A * 0.19f), thin(mids, 0f)}, new float[] {0f, 0.25f, 0.6f, 1f}, CL);
            rg.setLocalMatrix(m);
            p.setShader(rg);
            c.drawPaint(p);
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.ADD));
            p.setShader(new android.graphics.RadialGradient(lx, cy + 20f, moon ? 110f : 160f, thin(lightC, 70f * (1f - 0.6f * cloud)), thin(lightC, 0f), CL));
            c.drawPaint(p);
            // 5. rays: by day, under broken cloud only
            if (!moon && !rain && sunH > 0f && cloud > 0.2f && cloud < 0.9f) {
                p.setShader(new android.graphics.RadialGradient(lx, cy, 560f, thin(lightC, 8f), thin(lightC, 0f), CL));
                android.graphics.Path ray = new android.graphics.Path();
                float[] fan = {-58f, 9f, -21f, 6f, 17f, 10f, 49f, 7f};       // each: degrees from straight up, half its width
                for (int k = 0; k < fan.length; k += 2) {
                    double a0 = Math.toRadians(fan[k] - fan[k + 1]), a1 = Math.toRadians(fan[k] + fan[k + 1]);
                    ray.rewind(); ray.moveTo(lx, cy);
                    ray.lineTo(lx + 600f * (float) Math.sin(a0), cy - 600f * (float) Math.cos(a0));
                    ray.lineTo(lx + 600f * (float) Math.sin(a1), cy - 600f * (float) Math.cos(a1));
                    ray.close();
                    c.drawPath(ray, p);
                }
            }
            p.setXfermode(null);
            // 4. haze on the horizon, with a light side and a far side from her sky's two measured horizon colours,
            //    warmed toward the light; it rises 55 px, lies 70 px onto the ground, and has no edge anywhere.
            int[] six = SKY_SIX[best];
            int near = blend(blend(rich(six[4], deep), lightC, 0.3f), 0xFFFFFFFF, 0.12f), far = blend(rich(six[5], deep), zen, 0.25f), half = blend(near, far, 0.5f);
            android.graphics.Shader across = new android.graphics.LinearGradient(lx - 960f, 0f, lx + 960f, 0f,
                    new int[] {far, half, near, half, far}, new float[] {0f, 0.25f, 0.5f, 0.75f, 1f}, android.graphics.Shader.TileMode.MIRROR);
            float top = rain ? 150f : 120f;
            android.graphics.Shader updown = new android.graphics.LinearGradient(0f, PIC_LINE - 55f, 0f, PIC_LINE + 70f,
                    new int[] {0, thin(0, top * 0.58f), thin(0, top), thin(0, top * 0.4f), 0}, new float[] {0f, 0.3f, 0.44f, 0.7f, 1f}, CL);
            p.setShader(new android.graphics.ComposeShader(across, updown, android.graphics.PorterDuff.Mode.DST_IN));
            c.drawRect(0f, PIC_LINE - 55f, 1920f, PIC_LINE + 70f, p);
            // 5. Scumble (Laurie, 14 Dec 2026: "I want it to feel like Turner"). He dragged thin dry paint across wet
            //    sky, so his air has a grain of long soft strokes. Sixty of them, each with no edge, in the light's
            //    colour, a rose and the far grey-blue, thickest near the light and the line. Fixed places (a counting
            //    formula, not chance), painted once into the picture; nothing is added to a frame.
            if (!moon) {
                int seed = 1775 + best * 31;        // 1775: the year he was born
                int[] paint = {blend(lightC, 0xFFFFFFFF, 0.35f), 0xFFE9B9A2, far, blend(lightC, 0xFFD9A441, 0.4f)};
                for (int k = 0; k < 60; k++) {
                    seed = seed * 1103515245 + 12345; float u = ((seed >>> 8) & 0xFFFF) / 65535f;
                    seed = seed * 1103515245 + 12345; float v = ((seed >>> 8) & 0xFFFF) / 65535f;
                    seed = seed * 1103515245 + 12345; float q = ((seed >>> 8) & 0xFFFF) / 65535f;
                    float bx = lx + (u - 0.5f) * (u - 0.5f) * Math.signum(u - 0.5f) * 3400f;   // crowded toward the light
                    float by = PIC_LINE - 6f - v * v * 190f;                                        // and toward the line
                    float half2 = 90f + q * 200f, tall = 9f + v * 26f;      // short and thick: dabs, not stripes
                    float near2 = 1f - Math.min(1f, Math.abs(bx - lx) / 760f);              // and they thin out away from the light
                    c.save(); c.translate(bx, by); c.rotate((q - 0.5f) * 16f); c.scale(half2, tall);
                    p.setShader(new android.graphics.RadialGradient(0f, 0f, 1f, thin(paint[k & 3], (8f + 24f * (1f - v)) * (0.25f + 0.75f * near2)), thin(paint[k & 3], 0f), CL));
                    c.drawCircle(0f, 0f, 1f, p);
                    c.restore();
                }
            }
            // everything dies away below the line over 170 px: light on the ground, not a second sky
            p.setShader(new android.graphics.LinearGradient(0f, PIC_LINE, 0f, PIC_H, new int[] {0xFF000000, 0x66000000, 0}, new float[] {0f, 0.4f, 1f}, CL));
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            c.drawRect(0f, PIC_LINE, 1920f, PIC_H, p);
            // and it thins to nothing at its top, so no edge shows under the clock
            p.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, 150f, 0, 0xFF000000, CL));
            c.drawRect(0f, 0f, 1920f, 150f, p);
            // Laurie, 14 Dec 2026: "the power of the horizon line is most powerful in the middle of the sun". So the
            // whole picture is strongest at the light and falls to a third of itself far to either side.
            p.setShader(new android.graphics.LinearGradient(lx - 1000f, 0f, lx, 0f, new int[] {0x55000000, 0x99000000, 0xFF000000},
                    new float[] {0f, 0.5f, 1f}, android.graphics.Shader.TileMode.MIRROR));
            c.drawRect(0f, 0f, 1920f, PIC_H, p);
            p.setXfermode(null);
        } catch (Throwable e) { skyPic = null; }      // no light read is an honest plain sky, never a crash
    }
    private void field() {
        boolean sun = sky.sunHeight > -4f;
        int by = sun || sky.moonHeight <= 0f ? (sun ? 0 : 1) : 1, best = 0;
        float want = sun ? Math.max(0f, sky.sunHeight) : Math.max(0f, sky.moonHeight), gap = 999f;
        for (int i = 0; i < SKY_BY.length; i++) {
            float d = Math.abs(SKY_UP[i] - want);
            if (SKY_BY[i] == by && d < gap) { gap = d; best = i; }
        }
        // The light answers to the weather too (Laurie, 14 Dec 2026: "it reacts to the time of day, it reacts to the
        // weather"). Under a sky the weather says is nearly all cloud, by day, it is her own overcast day that shows.
        if (by == 0 && weather.known && weather.cloud > 0.85f) best = 7;
        int turn = ((Math.round(sky.dayFraction * 72f - SKY_AZ[best] / 5f) % 72) + 72) % 72;
        // Her sky's light, as a low wide glow round where our light stands: its horizon colour, then its mid sky, then nothing.
        int[] c = SKY_COL[best];
        int a = by == 0 ? 64 : 30;
        float lx = SKY_L + (SKY_R - SKY_L) * sky.dayFraction;
        android.graphics.RadialGradient rg = new android.graphics.RadialGradient(lx, HORIZON, 420f,
                new int[] {a << 24 | c[2], a * 2 / 3 << 24 | c[1], a / 4 << 24 | c[0], c[0]}, new float[] {0f, 0.35f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        fieldSquash.setScale(1f, 0.2f, lx, HORIZON);
        rg.setLocalMatrix(fieldSquash);
        fieldGlow.setShader(rg);
        landInk = 0xFF000000 | c[3];
        backdrop(best, lx);
        if (best == landSky && turn == landTurn) return;
        landSky = best; landTurn = turn;
        float step = (SKY_R - SKY_L) / 72f, tall = Math.min(26f, SKY_TOP[best] * 0.75f) / 15f;
        String l = SKY_LAND[best];
        land.rewind();
        land.moveTo(SKY_L, HORIZON);
        // The two ends meet half way: they are neighbours in the photograph, and a cliff stood there at midnight (17 Dec 2026).
        float meet = (Character.digit(l.charAt((72 - turn) % 72), 16) + Character.digit(l.charAt((143 - turn) % 72), 16)) / 2f * tall;
        for (int p = 0; p < 72; p++) {
            float h = Character.digit(l.charAt((p - turn + 72) % 72), 16) * tall;
            if (p == 0) land.lineTo(SKY_L, HORIZON - meet);
            land.lineTo(SKY_L + (p + 0.5f) * step, HORIZON - h);      // one point a step: slopes, not stairs
            if (p == 71) land.lineTo(SKY_R, HORIZON - meet);
        }
        land.lineTo(SKY_R, HORIZON);
        land.close();
    }
    private static final android.graphics.DashPathEffect FROST = new android.graphics.DashPathEffect(new float[]{8f, 6f}, 0f);
    private static final float MOON_X = 1570f, MOON_R = 22f;

    private final Sky sky = new Sky();
    private final Weather weather = new Weather();
    // A player we told to carry on (Music.cameHome): read it again once it has had a second, so the line is not left saying "paused".
    private final Runnable reread = new Runnable() {
        @Override public void run() { readMusic(); invalidate(); }
    };
    { Music.heard = new Runnable() { @Override public void run() { removeCallbacks(reread); postDelayed(reread, 1200); } }; }
    private final Music music = new Music();
    private final java.util.TimeZone zone = java.util.TimeZone.getDefault();
    private final char[] clockText = {'0', '0', ':', '0', '0'};

    // Stars: fixed places, worked out once. Each key press changes which ones are bright, so they
    // twinkle when someone is there and are perfectly still when nobody is.
    private int twinkle, still;      // still: minutes since a key
    private static final float[] CLOUD_X = {480f, 700f, 900f, 1100f, 1300f, 600f};
    private static final float[] CLOUD_W = {130f, 100f, 150f, 110f, 130f, 80f};

    // The weather right now: for GUST_MS after we come back on screen the clouds arrive on the wind and
    // the rain or snow falls. Then it holds still. With no cloud and no rain, nothing moves at all.
    private static final float GUST_MS = 1500f;
    private long gustAt = -100000;
    private float skyX, skyY;             // where the weather is pulling every eye, in pixels

    private final Runnable skyTick = new Runnable() {
        @Override public void run() {
            // The one thing that draws with nobody there: once a minute, on the minute, while we are on
            // screen, so the clock, the sun and the moon are never wrong (Laurie, 4 Dec 2026).
            if (person < 0 && asking < 0 && SystemClock.elapsedRealtime() - pressedAt > LONG_AWAY_MS) wasOn = focusCol = 0;
            readSky();
            weather.refreshIfStale(GridView.this);
            readMusic();   // (spec 040: room left for the weather at the right) and what a shelf app is playing (specs/011)
            twinkle++; still++;                             // the stars shift with the minute, as the sky does
            if ((still < 32 ? twinkle % 4 : still % 16) == 0 && nightAt == 0 && skyAt < 0 && !skyOpen && !lifeOpen && !consOpen && hasWindowFocus()) flareAt = SystemClock.uptimeMillis();   // a flash of brilliance
            Music.watch(getContext().getApplicationContext());   // free once it is listening; catches a grant given late
            ((android.app.Activity) getContext()).setMediaController(music.now);
            if (!hasMusic() && footAt == 0) { footAt = -1; glow(); }
            removeCallbacks(beat);
            post(beat);
            invalidate();
            if (hasWindowFocus()) postDelayed(this, 60000 - System.currentTimeMillis() % 60000);
        }
    };

    GridView(Context c) {
        super(c);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setDefaultFocusHighlightEnabled(false);   // Android would draw its own green frame round the whole view

        stroke.setStyle(Paint.Style.STROKE);
        ring.setShader(new android.graphics.ComposeShader(new android.graphics.SweepGradient(0f, 0f,
                new int[] {0xFFFF8FB0, 0xFFFFC878, 0xFFFFF3B8, 0xFF9FE8C8, 0xFF8FB8FF, 0xFFC79BFF, 0xFFFF8FB0}, null), BAND, android.graphics.PorterDuff.Mode.DST_IN));
        personRing.setShader(new android.graphics.ComposeShader(new android.graphics.SweepGradient(0f, 0f,
                new int[] {HUE[0], HUE[1], HUE[2], HUE[3], HUE[JAG], HUE[5], HUE[0]}, null), BAND, android.graphics.PorterDuff.Mode.DST_IN));
        head.setTextSize(28f);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        for (Paint p : new Paint[] {head, note, text, clock, big}) p.setSubpixelText(true);     // names glide with their marks instead of hopping pixel to pixel
        head.setLetterSpacing(1.5f / 28f);
        text.setTextSize(36f);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        clock.setTextSize(44f);
        clock.setTextAlign(Paint.Align.RIGHT);
        note.setTextSize(28f);
        big.setTextSize(160f);                    // T_CLOCK (014 tokens)
        big.setTextAlign(Paint.Align.CENTER);
        // The clock's face: Space Grotesk, medium, trimmed on the Mac to the fourteen characters the clock draws.
        // (Laurie, 14 Dec 2026: Special Elite and Fell were "too unusual ... chose a more subtle one"; she had named
        // Space Grotesk herself.) If the file is missing, the stick's own serif stands in.
        faceDigits = face("digits");
        big.setTypeface(faceDigits);

        android.content.SharedPreferences sp = c.getSharedPreferences("carry", 0);
        for (int i = 0; i < Apps.PEOPLE.length; i++) {
            String s = sp.getString("c" + i, null);
            if (s == null) continue;
            int a = s.indexOf('\n'), b = s.lastIndexOf('\n');
            if (a < 1 || b <= a) continue;
            carryName[i] = s.substring(0, a);
            carryPkg[i] = s.substring(a + 1, b);
            try { carryAt[i] = Long.parseLong(s.substring(b + 1)); } catch (NumberFormatException ignore) { }
        }
        for (int i = 0; i < backToPkg.length; i++) {      // the switcher's memory (spec 040): who, name, package, when
            String[] f = sp.getString("r" + i, "").split("\n");
            if (f.length != 4) break;
            try {
                backToWho[i] = Integer.parseInt(f[0]); backToName[i] = f[1]; backToPkg[i] = f[2]; backToAt[i] = Long.parseLong(f[3]);
                if (backToWho[i] < 0 || backToWho[i] >= Apps.PEOPLE.length) break;
            } catch (NumberFormatException bad) { break; }
            backToCount = i + 1;
        }
        chipP.setTextSize(26f);
        readSky();

        pm = c.getPackageManager();
        Music.watch(c.getApplicationContext());   // listen for shelf apps' players while we are away (see Music)
        build();
    }

    private void opened(int who, String name, String pkg) {
        if (pkg == null) return;
        int end = Math.min(backToCount, backToPkg.length - 1);
        for (int i = 0; i < backToCount; i++) if (pkg.equals(backToPkg[i])) { end = i; break; }   // dedup: shift it to front
        if (end == backToCount) backToCount++;
        for (int j = end; j > 0; j--) {
            backToPkg[j] = backToPkg[j-1]; backToName[j] = backToName[j-1];
            backToAt[j] = backToAt[j-1]; backToWho[j] = backToWho[j-1]; backToGone[j] = backToGone[j-1];
        }
        backToPkg[0] = pkg; backToName[0] = name; backToAt[0] = System.currentTimeMillis(); backToWho[0] = who; backToGone[0] = false;
        android.content.SharedPreferences.Editor ed = getContext().getSharedPreferences("carry", 0).edit();
        for (int i = 0; i < backToCount; i++) ed.putString("r" + i, backToWho[i] + "\n" + backToName[i] + "\n" + backToPkg[i] + "\n" + backToAt[i]);
        ed.apply();
    }

    /** OK on a switcher chip: that app opens, and Home from it comes back to the shelf of whoever last opened it. */
    private void chipOk(int k) {
        int i = chipOf[k];
        String pkg = backToPkg[i], name = backToName[i];
        int who = backToWho[i];
        Intent in = gameAgain(name, pkg);
        if (in == null && name != null) for (String[][] sh : Apps.shelf) for (String[] a : sh) if (a[0].equals(name) && Fetch.isShard(a[1])) {
            backToGone[i] = true; line = name + " went back to the Shard: fetch it from Retro games"; sound(Sound.WRONG); return;      // its file left this telly; opening bare RetroArch would not be "back to" it
        }
        if (in == null) in = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (in == null) in = pm.getLaunchIntentForPackage(pkg);
        try {
            if (in == null) throw new RuntimeException();
            go(in, pkg);
            ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            wasOn = who;                                         // Home comes back to their shelf (spec 012)
            carry(who, name, pkg);
            opened(who, name, pkg);
            sound(Sound.LAND);
        } catch (RuntimeException refused) { backToGone[i] = true; line = name + " would not open"; sound(Sound.WRONG); }
    }

    /*
     * The floating picture (Laurie, 15 Dec 2026: "is there a way to detect ... picture-in-picture ... adapt the layout of the
     * launcher around it and maybe even have ... a light halo playing around it"; it is "over persistent" and stays over Films
     * & TV). The Home helper can ask Android where the picture is: its four edges, never what is in it. While it is
     * there it wears a halo and the shelf leaves room. Back on the people screen closes it, and holding Back does anywhere.
     * Opening Films & TV closes it first, and so does opening anything while it is paused.
     */
    private android.graphics.Rect pip;
    // The magic before an app (see Magic): since when, when the app was asked for, and the middle of its tile.
    private final Magic magic = new Magic();
    private long magicAt, magicWent;
    private float magicX, magicY;
    private final Runnable magicGo = new Runnable() { @Override public void run() { if (magicAt > 0 && person >= 0) openTile(); else if (magicAt > 0) magicStop(); } };
    private final Runnable magicEnd = new Runnable() { @Override public void run() { if (magicAt > 0) { magicAt = magicWent = 0L; lock(); leaveAt = 0; invalidate(); } } };      // no goodbye colour: nobody is there to see it
    /** Something is over us. While an app we asked for is coming up, the shelf stays until it is covered; magicEnd shuts it. */
    void paused() { if (magicWent == 0) lock(); }
    void magicStop() { removeCallbacks(magicGo); removeCallbacks(magicEnd); magicAt = magicWent = 0L; invalidate(); }
    private void openTile() {
        try {
            go(launch[focusRow][focusCol], pkgAt[focusRow][focusCol]);
            int how = Magic.ON ? 0 : android.R.anim.fade_in;          // a cut is a cut
            ((android.app.Activity) getContext()).overridePendingTransition(how, Magic.ON ? 0 : android.R.anim.fade_out);
            carry(person, label[focusRow][focusCol], pkgAt[focusRow][focusCol]);   // spec 017
            opened(person, label[focusRow][focusCol], pkgAt[focusRow][focusCol]);
            if (magicAt > 0) { magicWent = SystemClock.uptimeMillis(); postDelayed(magicEnd, 3000); }      // the shelf shuts once it is covered (onWindowFocusChanged), or after 3 s whatever happens
            else lock();                         // the app is opening: the shelf is gone before we are
        } catch (RuntimeException refused) {
            magicStop();
            launch[focusRow][focusCol] = null;   // removed, or not allowed: say so, honestly
            under[focusRow][focusCol] = "would not open";
            play(PEEK, focusCol);                // the eyes read it
        }
    }
    private void magicDraw(Canvas g, Theme t) {
        float ms = SystemClock.uptimeMillis() - magicAt;
        if (Magic.BONK) { bonkDraw(g, t, ms); return; }
        float mv = Magic.move(ms), z = 1f + (Magic.NEAR - 1f) * mv;
        float cx = magicX + (960f - magicX) * mv, cy = magicY + (540f - magicY) * mv;
        if (Magic.covered(ms) < 1f) scene(g, t);       // the shelf, until the sunrise has covered it
        magic.sky(g, tileHue(consoleAt[focusRow][focusCol], pkgAt[focusRow][focusCol]), cx, cy, ms, z);
        magic.beams(g, cx, cy, ms, z);
        magic.dust(g, false, cx, cy, ms, z);
        g.save(); g.translate(cx, cy); g.scale(z, z); g.translate(-magicX, -magicY);
        solo = true; grid(g, t, true); solo = false;
        g.restore();
        magic.dust(g, true, cx, cy, ms, z);
        if (ms < Magic.FROM + Magic.LASTS + 400f) invalidate();
    }

    // The bonk (spec 054): the tile hangs in front, the rush, the crash, the toads, grandad's wand, the doors.
    private final Bonk bonk = new Bonk();
    private int bonkNote;
    private boolean crackHeard; private final float[] jolt = new float[4], slipY0 = new float[5], slipY1 = new float[5], slipDx = new float[5];
    private final float[] tearY0 = new float[3], tearY1 = new float[3], tearDx = new float[3];
    private final android.graphics.Matrix doorM = new android.graphics.Matrix();
    private void bonkDraw(Canvas g, Theme t, float real) {
        float ms = Bonk.stutter(real);       // in a glitch some steps freeze (the camera and the sound go on)
        float hw = TILE_W * shelfK / 2f, hh = TILE_H * shelfK / 2f;
        float u = ease(Math.min(1f, ms / Bonk.IN)), z = Bonk.zoom(ms, 2f * hw);
        float cx = magicX + (960f - magicX) * u, cy = magicY + (540f - magicY) * u;
        while (bonkNote < Bonk.NOTE_AT.length && ms >= Bonk.NOTE_AT[bonkNote]) {
            if (sound != null && ms - Bonk.NOTE_AT[bonkNote] < 200f && !Bonk.quiet(bonkNote)) sound.note(Bonk.NOTE_KIND[bonkNote], Bonk.NOTE_SEMI[bonkNote], sky.sunHeight < 0);
            bonkNote++;
        }
        if (ms < 360f) scene(g, t);
        if (!crackHeard && real >= Bonk.CRASH) { crackHeard = true; if (sound != null && real - Bonk.CRASH < 300f) sound.baked(getContext(), "bonk_crack", sky.sunHeight < 0, 1f); }
        Bonk.shake(real, jolt);
        int shook = g.save();
        if (jolt[3] != 1f || jolt[0] != 0f) { g.translate(jolt[0], jolt[1]); g.rotate(jolt[2], 960f, 540f); g.scale(jolt[3], jolt[3], 960f, 540f); }
        bonk.rush(g, ms, cx, cy);
        bonk.flood(g, ms, cx, cy, false);
        int tears = bonk.tears(ms, tearY0, tearY1, tearDx);
        float open = Bonk.soft((ms - Bonk.DOORS) / Bonk.OPEN);
        if (!Bonk.DOORS_ON || open <= 0f) {
            g.save(); g.translate(cx, cy); g.scale(z, z);
            bonkFace(g, t, ms, hw, hh);
            g.restore();
        } else {
            // The doors slide apart and light pours through the gap (Laurie, 18 Dec 2026: the old swing "folded" oddly; same timing, so it
            // still meets the app's own loading). Rigid halves, no bend; the light is drawn first so the halves pass in front of its edges.
            float slide = hw * 1.25f * open * open;
            float gap = slide * z, glowW = 40f + gap + 1500f * Bonk.soft(open / 0.6f);      // full by the time the app arrives (APP is 450 ms after DOORS)
            fill.setShader(new android.graphics.LinearGradient(cx - glowW, 0f, cx + glowW, 0f, new int[] {0x00FFE9C4, 0xCCFFEBC8, 0xFFFFFAF0, 0xCCFFEBC8, 0x00FFE9C4},
                    new float[] {0f, 0.3f, 0.5f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP));
            fill.setAlpha((int) (255 * Math.min(1f, open * 4f)));
            g.drawRect(cx - glowW, 0f, cx + glowW, 1080f, fill);
            fill.setShader(null);
            fill.setColor(0xFFFFFFFF); fill.setAlpha((int) (255 * (1f - open)));
            g.drawRect(cx - gap, cy - hh * z, cx + gap, cy + hh * z, fill);
            fill.setAlpha(255);
            for (int side = -1; side <= 1; side += 2) {
                g.save(); g.translate(cx + side * slide * z, cy); g.scale(z, z);
                g.clipRect(side < 0 ? -hw : 0f, -hh, side < 0 ? 0f : hw, hh);
                bonkFace(g, t, ms, hw, hh);
                g.restore();
            }
        }
        for (int i = 0; i < tears; i++) {                              // the glitch: bands of the tile slip sideways
            g.save(); g.clipRect(0f, tearY0[i], 1920f, tearY1[i]); g.translate(cx + tearDx[i], cy); g.scale(z, z);
            bonkFace(g, t, ms, hw, hh);
            g.restore();
        }
        bonk.flood(g, ms, cx, cy, true);
        bonk.scan(g, tears, tearY0);
        bonk.cracks(g, ms, cx + Bonk.hitX(hw) * z, cy + Bonk.hitY(hh) * z);      // the telly's glass, in front of everything
        bonk.dissolve(g, ms, cx + Bonk.hitX(hw) * z, cy + Bonk.hitY(hh) * z);    // no doors: the screen melts to rainbow motes, then black
        int slips = bonk.slips(real, slipY0, slipY1, slipDx);
        for (int i = 0; i < slips; i++) {                             // the hack: bands of the whole screen slip sideways
            g.save(); g.clipRect(0f, slipY0[i], 1920f, slipY1[i]); g.drawColor(0xFF060A18); g.translate(slipDx[i], 0f);
            bonk.rush(g, ms, cx, cy);
            g.save(); g.translate(cx, cy); g.scale(z, z); bonkFace(g, t, ms, hw, hh); g.restore();
            bonk.cracks(g, ms, cx + Bonk.hitX(hw) * z, cy + Bonk.hitY(hh) * z);
            g.restore();
        }
        g.restoreToCount(shook);
        bonk.bars(g, real);
        if (ms < Bonk.END + 4000f) invalidate();
    }
    /** The tile and what happens on it, in the tile's own frame (its middle at 0, 0). */
    private void bonkFace(Canvas g, Theme t, float ms, float hw, float hh) {
        g.save(); g.translate(-magicX, -magicY); solo = true; grid(g, t, true); solo = false; g.restore();
        bonk.edge(g, ms, hw, hh);
        bonk.family(g, ms, hw, hh);
        bonk.silver(g, ms, hw, hh, 1f);
    }
    /** OK again during the show: straight to the family, up and waiting, and the bonk. */
    private void bonkSkip() {
        long now = SystemClock.uptimeMillis();
        if (now - magicAt >= Bonk.SKIP_TO) return;
        magicAt = now - (long) Bonk.SKIP_TO;
        while (bonkNote < Bonk.NOTE_AT.length && Bonk.NOTE_AT[bonkNote] < Bonk.SKIP_TO) bonkNote++;
        crackHeard = true;
        bonk.newCracks();
        int lag = getContext().getSharedPreferences("lag", 0).getInt(String.valueOf(pkgAt[focusRow][focusCol]), 150);
        removeCallbacks(magicGo); postDelayed(magicGo, (long) (Bonk.APP - Bonk.SKIP_TO) - Math.min(450, lag));
        invalidate();
    }
    private final Runnable pipLook = new Runnable() {
        @Override public void run() {
            removeCallbacks(this);
            android.graphics.Rect was = pip;
            pip = hasWindowFocus() || pipAgain-- > 0 ? Tell.pip ? new android.graphics.Rect(1344, 54, 1824, 324) : HomeService.pip() : was;
            if (was == null ? pip != null : !was.equals(pip)) { if (was == null) pipAt = SystemClock.uptimeMillis(); invalidate(); }
            reshelve();      // also when it could not a moment ago, with another view open
            if (hasWindowFocus()) postDelayed(this, pip != null || music.now != null ? 1500L : 8000L);
        }
    };
    private int pipAgain;
    private long pipAt;
    private void go(Intent in, String pkg) {
        boolean inWay = pip != null && !"app.smarttube.fdroid".equals(pkg) && ("com.stremio.one".equals(pkg) || !music.playing);
        if (!inWay || !HomeService.shutPip(in)) getContext().startActivity(in);
    }
    private final Paint pipP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.SweepGradient haloS = new android.graphics.SweepGradient(0f, 0f, new int[] {0xFFFF8FB0, 0xFFFFC878, 0x66FFF3B8, 0xFF7FD8C8, 0xFF8FB8FF, 0x66C79BFF, 0xFFFF8FB0}, null);
    { pipP.setStyle(Paint.Style.STROKE); pipP.setShader(haloS); }
    /** The pipP: soft bands of the sky's colours round the picture, turning slowly while it plays and still when it is paused. */
    private void pipHalo(Canvas g, Theme t) {
        if (pip == null) return;
        float in = soft((SystemClock.uptimeMillis() - pipAt) / 1400f);
        boolean turning = music.playing && hasWindowFocus() && SystemClock.elapsedRealtime() - pressedAt < 120000L;
        turn.setRotate(SystemClock.uptimeMillis() % 24000L * 0.015f);
        turn.postTranslate(pip.exactCenterX(), pip.exactCenterY());
        haloS.setLocalMatrix(turn);
        for (int k = 9; k >= 0; k--) {
            float out = 2f + k * 4.5f;
            pipP.setStrokeWidth(k == 0 ? 3f : 10f);
            pipP.setAlpha(Math.round(in * (k == 0 ? 220f : 64f * (1f - k / 10f) * (1f - k / 10f))));
            g.drawRoundRect(pip.left - out, pip.top - out, pip.right + out, pip.bottom + out, 8f + out, 8f + out, pipP);
        }
        note.setTextSize(26f); note.setTextAlign(Paint.Align.CENTER); note.setColor(t.inkMuted); note.setAlpha(Math.round(255f * in));
        g.drawText(person < 0 ? "Back closes it" : "hold Back to close it", pip.exactCenterX(), pip.bottom + 48f, note);
        note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
        if (in < 1f) invalidate(); else if (turning) { removeCallbacks(again); postDelayed(again, 66); }
    }

    /** One game, opened straight in RetroArch: which machine (core), which file, which settings. */
    private static Intent game(String core, String file, String cfg) {
        return new Intent().setClassName("com.retroarch.ra32", Apps.RA_ACTIVITY)
                .putExtra("LIBRETRO", Apps.CORES_DIR + core + "_libretro_android.so").putExtra("ROM", file)
                .putExtra("CONFIGFILE", "/data/user/0/com.retroarch.ra32/" + cfg + ".cfg");
    }
    /** "back to Crash" means Crash, not RetroArch's menu (16 Dec 2026). Null if it is no game, or its file has gone. */
    private static Intent shelfGame(int m, String file) {
        if (m == 4) return game("pcsx_rearmed", file, "psx");
        if (file.endsWith(".swf")) return new Intent().setClassName(Apps.FLASH, Apps.FLASH + ".Play").putExtra("swf", file);      // a Flash game: our own player, not RetroArch (specs/051-flash-games.md)
        String core = Apps.coreFor(file);      // each card's folders have their own core (18 Dec 2026)
        return new Intent().setClassName("com.retroarch.ra32", Apps.RA_ACTIVITY).putExtra("LIBRETRO", Apps.CORES_DIR + (core != null ? core + "_libretro_android.so" : Apps.MACHINES[m][3])).putExtra("ROM", file);      // with RetroArch's own settings
    }
    private Intent gameAgain(String name, String pkg) {
        if (name == null || !"com.retroarch.ra32".equals(pkg) && !Apps.FLASH.equals(pkg)) return null;
        Apps.scan(getContext());
        for (int m = 0; m < Apps.shelf.length; m++) for (String[] a : Apps.shelf[m]) if (a[0].equals(name)) return Fetch.isShard(a[1]) ? null : shelfGame(m, a[1]);
        for (String[] a : Apps.JAGUAR) if (a[0].equals(name)) return game("virtualjaguar", Apps.ROMS_DIR + "jaguar/" + a[1], "jag");
        return null;
    }

    /** Remember who launched what, for the hold-OK shortcut. Written only at launch time. */
    private void carry(int who, String name, String pkg) {
        if (pkg == null) return;
        carryName[who] = name;
        carryPkg[who] = pkg;
        carryAt[who] = System.currentTimeMillis();
        getContext().getSharedPreferences("carry", 0).edit()
                .putString("c" + who, name + "\n" + pkg + "\n" + carryAt[who]).apply();
    }

    /** Held OK on a person: their last app opens directly. Never slips round the grown-up code. */
    private void carryOn(boolean now) {   // false: the first repeat, start the hold. true: the hold is over, open the app
        if (Apps.LOCK && Apps.GROWN_UP[focusCol]) return;        // the tap already asked the code
        if (carryPkg[focusCol] == null) { play(NOPE, focusCol); sound(Sound.WRONG); return; }
        Intent in = gameAgain(carryName[focusCol], carryPkg[focusCol]);
        if (in == null) in = pm.getLeanbackLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) in = pm.getLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) { line = "would not open"; play(NOPE, focusCol); return; }
        if (!now) {                                               // grow from wherever the hop has got to
            hop(SystemClock.uptimeMillis() - mStart);
            holdFrom = drop;
            play(HOLD, focusCol);
            return;
        }
        wasOn = focusCol;                                        // Home comes back to their shelf (spec 012)
        try {
            // The moment stays HOLD, so the colour stays up while the app wakes; losing the window resets it.
            go(in, carryPkg[focusCol]);
            ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            sound(Sound.LAND);
            postDelayed(unwash, 3000);
        }
        catch (RuntimeException refused) { line = "would not open"; play(NOPE, focusCol); }
    }

    /** The app was asked for and never came: do not leave a screen of flat colour. */
    private final Runnable unwash = new Runnable() {
        @Override public void run() { if (moment == HOLD && !running) { moment = NONE; invalidate(); } }
    };

    private static final long HELD_MS = 400;   // OK down this long on a person: carry on (a tap is well under 300)
    private final Runnable heldOk = new Runnable() {
        @Override public void run() {
            if (person < 0 && !friend.gazing() && asking < 0 && moment != CLOSED && moment != HOLD && skyAt < 0 && footAt < 0 && !lifeOpen && hasWindowFocus()) carryOn(false);
        }
    };

    /** (Was: OK let go before the colour is full: it was a slow tap. Cut back to size and finish the hop from the start of its fall. */
    @Override
    public boolean onKeyUp(int key, KeyEvent e) {
        if (friend.gazing() && (key == KeyEvent.KEYCODE_MEDIA_REWIND || key == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD)) return true;
        if ((key >= KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE && key <= KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
                || key == KeyEvent.KEYCODE_MEDIA_PLAY || key == KeyEvent.KEYCODE_MEDIA_PAUSE) && kidsKeep()) return true;   // (046) as on the way down
        if (aimBit(key) != 0 && friend.gazing()) {
            long n = SystemClock.uptimeMillis();
            aimUpdate(n);
            aimKeys &= ~aimBit(key);
            aimReturnAt = n;
            if (aimTurnKey == aimBit(key)) {
                int next = (aimKeys & 1) != 0 ? 1 : (aimKeys & 2) != 0 ? 2 : (aimKeys & 4) != 0 ? 4 : (aimKeys & 8) != 0 ? 8 : 0;
                aimSetTurn(next);
            }
            invalidate();
            return true;
        }
        // 14 Dec 2026: letting go early used to turn a hold back into a tap, and a hold needed about 1.1 s and the
        // remote's own repeat signal. Now gra-phene times it: OK still down after HELD_MS is a hold, and it is kept.
        if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) {
            removeCallbacks(heldOk);
            if (thrustAt >= 0L) {
                long n = SystemClock.uptimeMillis(), heldMs = Math.max(0L, n - thrustAt);
                // The key's own times, not when we got round to it: with the screen busy drawing (just after a speed press) a
                // quick tap was handled late, measured as a hold, and did nothing (tester, 21 Dec 2026).
                if (e != null && e.getDownTime() > 0L) heldMs = Math.max(0L, e.getEventTime() - e.getDownTime());
                if (friend.gazing()) {
                    advanceFlight(n);
                    thrustAt = -1L;
                    comet.setBooster(0f, 0f, false);
                    friend.touch(n);
                    if (heldMs < 180L && comet.isBound()) {
                        comet.releaseOrbit();
                        namedTarget = -1;
                        releaseAt = paceAt = n;
                        advanceFlight(n);
                    } else if (heldMs < 180L) {
                        // A tap lets go of a star; a tap in open space catches the next one. A free comet keeps its speed
                        // for ever, so without this it could only be lost (Laurie lost it at 333 %, 21 Dec 2026).
                        int body = aimedBody(n);
                        if (body >= 0) launchFlight(body, n);
                    }
                    sound(Sound.MOVE);
                    invalidate();
                    return true;
                }
                thrustAt = -1L;
                comet.setBooster(0f, 0f, false);
            }
        }
        return super.onKeyUp(key, e);
    }

    private static String age(long t) {
        long m = Math.max(0, (System.currentTimeMillis() - t) / 60000);
        return m < 1 ? "just now" : m < 60 ? m + " min ago"
                : m < 90 ? "1 hour ago" : m < 1440 ? (m + 30) / 60 + " hours ago" : m < 2880 ? "1 day ago" : m / 1440 + " days ago";
    }

    /**
     * Kids first. Put the people screen back, now, if a grown-up's shelf or code prompt is showing.
     * Called the instant the launcher is left (an app opens, Home, sleep, the window is covered) and
     * when a grown-up has been idle, so the last thing ever drawn before leaving is the people screen.
     */
    void lock() {
        removeCallbacks(idleLock);
        if (asking >= 0 || (person >= 0 && Apps.GROWN_UP[person])) {
            leave();
            invalidate();
        }
    }

    /** Back to the people screen, remembering who left and which tile they were on. */
    private void leave() {
        if (person >= 0) { wasOn = person; spot[person] = place(); wipe(person, 950f); }
        person = -1;
        build();
    }

    /** Lay the screen out for whoever is on the couch. Called when the person changes. */
    private void build() {
        if (Apps.LOCK) { readMusic(); ((android.app.Activity) getContext()).setMediaController(music.now); }   // who is asking has changed (046)
        skyAt = footAt = -1; skyOpen = false;
        toadGo = getContext().getPackageManager().getLaunchIntentForPackage("tv.toadroom");
        if (toadGo == null) toadGo = getContext().getPackageManager().getLeanbackLaunchIntentForPackage("tv.toadroom");
        musicDx = toadGo != null ? 280f : 160f;   // clear of the toads' pill and the music's own glow rings
        lifeOpen = consOpen = jagOpen = psxOpen = false; closing = 0; fromCol = -1;
        friendLook = 0; pokeAt = 0; wokeUp = false;
        steps.reset(); removeCallbacks(stepsNext);
        focusRow = focusCol = 0;
        budgeX = budgeY = null;      // a glide belongs to the shelf it was measured on
        asking = -1;
        watching = false;
        line = "";
        suggestCount = 0;
        if (moment != CLOSED) { removeCallbacks(frame); running = false; moment = NONE; }
        if (person < 0) {
            focusCol = wasOn;
            int people = Apps.PEOPLE.length;
            rowTitle = new String[] {"WHO'S ON THE COUCH"};
            label = new String[][] {Apps.PEOPLE};
            launch = new Intent[][] {new Intent[people]};
            pkgAt = new String[][] {new String[people]};
            iconAt = new android.graphics.drawable.Drawable[][] {new android.graphics.drawable.Drawable[people]};
            consoleAt = new int[][] {new int[people]};
            under = new String[][] {new String[people]};
            for (int i = 0; i < people; i++) under[0][i] = Apps.LOCK && Apps.GROWN_UP[i] ? "locked" : null;
            rowY = new float[] {FIRST_LABEL_TOP + LABEL_TO_TILE};
            for (int i = 0; i < backToCount; i++)            // the switcher shows only what would open (spec 040)
                backToGone[i] = pm.getLeanbackLaunchIntentForPackage(backToPkg[i]) == null && pm.getLaunchIntentForPackage(backToPkg[i]) == null;
            return;
        }
        // Sort the tile list into rows. Android's own answer wins; the list's hint is the fallback.
        int n = Apps.TILES.length;
        String[] heading = new String[n];
        String[] name = new String[n];
        Intent[] open = new Intent[n];
        android.graphics.drawable.Drawable[] icon = new android.graphics.drawable.Drawable[n];
        for (int i = 0; i < n; i++) {
            if (!Apps.sees(person, i)) continue;         // heading stays null, so the tile is in no row
            String pkg = Apps.TILES[i][0];
            heading[i] = Apps.TILES[i][1];
            if (pkg.equals(BALL_TILE)) { name[i] = Apps.TILES[i][3]; continue; }      // Sam's football games: a ball, and a shelf behind it
            if (pkg.startsWith("console:")) {            // a console: a name, a drawing, and perhaps an app behind it
                name[i] = Apps.TILES[i][3];
                if (pkg.length() > 8) {
                    open[i] = pm.getLeanbackLaunchIntentForPackage(pkg.substring(8));
                    if (open[i] == null) open[i] = pm.getLaunchIntentForPackage(pkg.substring(8));
                }
                continue;
            }
            if (Apps.SETTINGS.equals(pkg) || Apps.DEVICE.equals(pkg)) {
                boolean device = Apps.DEVICE.equals(pkg);
                name[i] = device ? Apps.TILES[i][3] : "Settings";
                // ACTION_SETTINGS goes through the stock home, which cannot load its own screens
                // while its names are blocked. DEVICE_INFO_SETTINGS opens the settings app itself
                // and works either way (measured on the stick, 12 Dec 2026; specs/013).
                Intent in = new Intent(device
                        ? android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS
                        : android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                open[i] = in.resolveActivity(pm) != null ? in : null;
                continue;
            }
            try {
                ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
                name[i] = pm.getApplicationLabel(ai).toString();
                icon[i] = LOGOS ? small(ai.packageName, pm.getApplicationIcon(ai)) : null;   // not drawn, so not loaded (memory)     // the app's own logo, from the app: nothing of theirs is inside ours
                if (Apps.TILES[i].length > 3) name[i] = Apps.TILES[i][3];   // a shorter name we chose
                Intent in = pm.getLeanbackLaunchIntentForPackage(pkg);
                if (in == null) in = pm.getLaunchIntentForPackage(pkg);
                open[i] = in;
                if (ai.category == ApplicationInfo.CATEGORY_GAME || (ai.flags & ApplicationInfo.FLAG_IS_GAME) != 0) heading[i] = "PLAY";
                else if (ai.category == ApplicationInfo.CATEGORY_VIDEO) heading[i] = "WATCH";
                Log.i(TAG, pkg + " category=" + ai.category + " -> " + heading[i]);
            } catch (PackageManager.NameNotFoundException e) {
                // Never a package name on screen (014): the list's own short name stands in.
                name[i] = Apps.TILES[i].length > 3 ? Apps.TILES[i][3] : pkg;
                Log.i(TAG, pkg + " not installed");
            }
            name[i] = TextUtils.ellipsize(name[i], text, TILE_W - 48f, TextUtils.TruncateAt.END).toString();
        }
        int[] count = new int[ORDER.length];
        for (int i = 0; i < n; i++)
            for (int k = 0; k < ORDER.length; k++)
                if (ORDER[k].equals(heading[i])) count[k]++;
        // Pack the groups onto lines (12 Dec 2026): a group starts a new line only when the line being
        // filled cannot take all of it; each group's heading sits above its first tile. Two groups of
        // two and one of one share a line, so a grown-up with five apps and Settings fills two lines, not four.
        // With a floating picture up, the first line holds only what fits beside it, and a group may then run on to the
        // next line with its heading said again (Laurie, 17 Dec 2026: Films & TV, YouTube and PC games stay at the top, "a space left").
        int rows = 0, col = 0;
        packed = firstFit();
        int[][] cellR = new int[ORDER.length][], cellC = new int[ORDER.length][];
        int[] width = new int[n + 1];
        for (int k = 0; k < ORDER.length; k++) {
            if (count[k] == 0) continue;
            cellR[k] = new int[count[k]]; cellC[k] = new int[count[k]];
            // A later group that fits whole into a gap on an earlier line goes there, so no line is left with a hole
            // (Laurie, 19 Dec 2026: the top-right gap "looks a little bit broken"). With a floating picture up the first
            // line is shorter, so the group stays below and the tiles make room for it again.
            int gapAt = -1;
            for (int r = 0; r < rows - 1 && gapAt < 0; r++) if (width[r] + count[k] <= (r == 0 ? packed : PER_LINE)) gapAt = r;
            if (gapAt >= 0) {
                for (int j = 0; j < count[k]; j++) { cellR[k][j] = gapAt; cellC[k][j] = width[gapAt]++; }
                continue;
            }
            int cap = rows == 1 ? packed : PER_LINE;
            boolean runOn = rows == 1 && packed < PER_LINE && col < cap;
            if (rows == 0 || col + count[k] > cap && !runOn) { rows++; col = 0; }
            for (int j = 0; j < count[k]; j++) {
                if (col == (rows == 1 ? packed : PER_LINE)) { rows++; col = 0; }
                cellR[k][j] = rows - 1; cellC[k][j] = col++;
                width[rows - 1] = col;
            }
        }
        rowTitle = new String[rows];
        groupHead = new String[rows][];
        iconAt = new android.graphics.drawable.Drawable[rows][];
        consoleAt = new int[rows][];
        label = new String[rows][];
        launch = new Intent[rows][];
        pkgAt = new String[rows][];
        under = new String[rows][];
        for (int r = 0; r < rows; r++) {
            groupHead[r] = new String[width[r]];
            label[r] = new String[width[r]];
            launch[r] = new Intent[width[r]];
            pkgAt[r] = new String[width[r]];
            iconAt[r] = new android.graphics.drawable.Drawable[width[r]];
            consoleAt[r] = new int[width[r]];
            under[r] = new String[width[r]];
        }
        int consoles = 0;
        for (int k = 0; k < ORDER.length; k++) {
            int j = 0, was = -1;
            for (int i = 0; i < n; i++) {
                if (!ORDER[k].equals(heading[i])) continue;
                int r = cellR[k][j], c = cellC[k][j++];
                if (was < 0 || was == 0 && r == 1 && packed < PER_LINE) groupHead[r][c] = ORDER[k];
                was = r;
                label[r][c] = name[i];
                launch[r][c] = open[i];
                String p = Apps.TILES[i][0];
                boolean console = p.startsWith("console:"), ball = p.equals(BALL_TILE);
                pkgAt[r][c] = Apps.SETTINGS.equals(p) || Apps.DEVICE.equals(p) || ball ? null : console ? p.length() > 8 ? p.substring(8) : null : p;
                under[r][c] = console || ball ? null : open[i] == null ? "not installed" : null;
                iconAt[r][c] = icon[i];
                if (console) consoleAt[r][c] = ++consoles;
                if (ball) consoleAt[r][c] = BALL;
            }
        }
        for (int r = 0; r < rows; r++) rowTitle[r] = groupHead[r][0];   // null: this line continues a group
        layRows(rows);
        if (rows > 0) {                               // back to the tile they left, if the shelf still has it
            focusCol = spot[person];
            while (focusRow < rows - 1 && focusCol >= width[focusRow]) focusCol -= width[focusRow++];
            focusCol = Math.min(width[focusRow] - 1, focusCol);
        }
        if (Apps.SUGGEST) readSuggestions();
        String who = Apps.PEOPLE[person];
        if (rows > 0) groupHead[0][0] = groupHead[0][0] + "";      // the little character before it says whose shelf this is (Laurie, 17 Dec 2026: "maybe we don't need the title Uncle Lol")
        else if (person == 0 && Steps.ON && steps.load(getContext())) {
            line = "";       // his film says it instead (Laurie, 19 Dec 2026)
            steps.start(SystemClock.uptimeMillis());
        }
        else line = who + "'s shelf is empty. A grown-up fills it.   Back: who's on the couch";
    }

    /**
     * Read the small file the Mac left for us. A line starting "#" is the heading (it carries the date),
     * "K" is for children, "G" for grown-ups. No file, or anything wrong with it: no list, and no fuss.
     */
    private void readSuggestions() {
        char mine = Apps.GROWN_UP[person] ? 'G' : 'K';
        try {
            java.io.BufferedReader in = new java.io.BufferedReader(new java.io.FileReader(
                    new java.io.File(getContext().getExternalFilesDir(null), "suggest.txt")));
            for (String l; suggestCount < suggest.length && (l = in.readLine()) != null; )
                if (l.length() > 2 && (l.charAt(0) == '#' || l.charAt(0) == mine)) suggest[suggestCount++] = l.substring(2);
            in.close();
        } catch (Exception none) {
            suggestCount = 0;
        }
    }

    private static float tileX(int col) { return LEFT + col * (TILE_W + GAP); }

    /** Take the remote's focus straight away. Without this, Android spends the first key press giving it to us. */
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        requestFocus();
    }

    private int rowCount() { return rowTitle.length; }
    /*
     * The shelf's grid (Laurie, 15 Dec 2026: "rebuild the grid of the tiles so that we can never have this overlap thing").
     * The tiles own the space from FIRST_LABEL_TOP to SHELF_END, and the foot of the screen owns everything under
     * it. The rows are measured first; spare room opens the headings and then the gaps, too little closes them, and if even
     * the closest setting is too tall the whole shelf is drawn smaller. No row is ever placed past SHELF_END.
     */
    private static final float SHELF_END = 922f;
    private float shelfK = 1f;            // the shelf's size: 1 unless there are more rows than fit
    private float shelfTop = FIRST_LABEL_TOP;
    private void layRows(int rows) {
        shelfTop = FIRST_LABEL_TOP;
        int heads = 0;
        for (int i = 0; i < rows; i++) if (rowTitle[i] != null) heads++;
        float room = SHELF_END - shelfTop - rows * TILE_H;
        float headH = LABEL_TO_TILE, gap = 56f, over = heads * headH + Math.max(0, rows - 1) * gap - room;
        if (over > 0f) { float g = Math.min(gap - 30f, over / Math.max(1, rows - 1)); gap -= g; over -= g * (rows - 1); }
        if (over > 0f && heads > 0) { float h = Math.min(headH - 60f, over / heads); headH -= h; over -= h * heads; }
        shelfK = over > 0.5f ? (SHELF_END - shelfTop) / (SHELF_END - shelfTop + over) : 1f;
        rowY = new float[rows];
        float y = shelfTop;
        for (int i = 0; i < rows; i++) {
            if (rowTitle[i] != null) y += headH; else if (i > 0) y -= Math.max(0f, gap - GAP);    // a group's second line sits a gutter away
            if (i == 1 && pip != null && pip.top <= 400 && tileX(label[1].length - 1) + TILE_W > pip.left - 40f) y = Math.max(y, pip.bottom + 70f + (rowTitle[1] != null ? 58f : 0f));     // under the picture and its words
            rowY[i] = y;
            y += TILE_H + gap;
        }
        if (y - gap > SHELF_END) shelfK = Math.min(shelfK, (SHELF_END - shelfTop) / (y - gap - shelfTop));
    }
    /** Which tile is lit, counted along the shelf: the same number however the lines are packed. */
    private int place() { int n = focusCol; for (int r = 0; r < focusRow; r++) n += tilesInRow(r); return n; }
    private int packed = PER_LINE;         // how many tiles the first line was packed with
    private int firstFit() { return person < 0 || pip == null || pip.top > 400 ? PER_LINE : Math.max(1, Math.min(PER_LINE, (int) ((pip.left - 40f - LEFT + GAP) / (TILE_W + GAP)))); }
    /*
     * The shelf makes room (Laurie, 17 Dec 2026: "maybe there's a softer animation as the tiles budge down"). Every tile glides from where it was to its
     * new place, each a breath after the one before it; the headings fade in where they now belong.
     */
    private static final float BUDGE = 1100f, BREATH = 35f;
    private long budgeAt = -100000L;
    private float[][] budgeX, budgeY;
    private float budge(int r, int c) { return 1f - soft((SystemClock.uptimeMillis() - budgeAt - BREATH * (r * PER_LINE + c)) / BUDGE); }
    private void reshelve() {
        if (person < 0 || rowCount() == 0 || packed == firstFit() || magicAt > 0 || consOpen || lifeOpen || skyOpen || closing != 0 || running || asking >= 0) return;
        java.util.HashMap<String, float[]> was = new java.util.HashMap<>();
        for (int r = 0; r < rowCount(); r++) for (int c = 0; c < tilesInRow(r); c++) {
            float k = budgeX == null ? 0f : budge(r, c);
            was.put(label[r][c] + pkgAt[r][c], new float[] {tileX(c) + (k > 0f ? budgeX[r][c] * k : 0f), shelfY(rowY[r] + (k > 0f ? budgeY[r][c] * k : 0f))});
        }
        String on = label[focusRow][focusCol] + pkgAt[focusRow][focusCol];
        int sky = skyAt, foot = footAt;
        build();
        skyAt = sky; footAt = foot;
        budgeX = new float[rowCount()][PER_LINE]; budgeY = new float[rowCount()][PER_LINE];
        for (int r = 0; r < rowCount(); r++) for (int c = 0; c < tilesInRow(r); c++) {
            float[] w = was.get(label[r][c] + pkgAt[r][c]);
            if (w != null) { budgeX[r][c] = w[0] - tileX(c); budgeY[r][c] = shelfTop + (w[1] - shelfTop) / shelfK - rowY[r]; }
            if ((label[r][c] + pkgAt[r][c]).equals(on)) { focusRow = r; focusCol = c; }
        }
        glideR = glideC = -1; glideAt = -100000L; budgeAt = SystemClock.uptimeMillis();
        invalidate();
    }
    private float shelfY(float y) { return shelfTop + (y - shelfTop) * shelfK; }

    private int tilesInRow(int row) { return label[row].length; }

    /** Ask the clock where the sun and moon are. Called on a key press or on coming back, never while drawing. */
    private void readSky() {
        long now = System.currentTimeMillis();
        int offset = zone.getOffset(now);
        sky.update(now + Tell.pretendMs, offset);     // the clock stays true; only the sky pretends, and only on adb's word
        theme = THEME_FOLLOWS_SUN && sky.sunHeight > 0 ? Theme.DAY : Theme.NIGHT;
        int minutes = (int) (((now + offset) / 60000L) % 1440L);
        clockText[0] = (char) ('0' + minutes / 600);
        clockText[1] = (char) ('0' + minutes / 60 % 10);
        clockText[3] = (char) ('0' + minutes % 60 / 10);
        clockText[4] = (char) ('0' + minutes % 10);
        date = android.text.format.DateFormat.format("EEEE d MMMM", now);
        if (Almanac.ON) { java.util.Calendar ac = java.util.Calendar.getInstance(); ac.setTimeInMillis(now); almanacLine = Almanac.pick(ac.get(java.util.Calendar.MONTH) + 1, minutes / 60, ac.get(java.util.Calendar.DAY_OF_YEAR)); }
        weather.tell(now);
        boolean up = sky.dayFraction > sky.riseFraction && sky.dayFraction < sky.setFraction;      // by the sunset itself, when the last edge goes: by the sun's middle this was some seven minutes early (seen on film, 17 Dec 2026)
        float f = (up ? sky.setFraction : sky.riseFraction) - sky.dayFraction;
        int min = Math.round((f < 0 ? f + 1f : f) * 1440f);
        int days = Math.round((sky.moonWaxing ? 14.77f : 29.53f) - sky.moonAge);
        skyLine = (up ? "Sun down in " : "Sun up in ") + (min < 60 ? min + " min" : min < 90 ? "1 hour" : (min + 30) / 60 + " hours")
                + "  \u00b7  " + (moonLine = "Moon " + (sky.moonWaxing ? "growing, full in " : "shrinking, new in ")
                + days + (days == 1 ? " day" : " days"));
        // The days that matter, said as a person would (17 Dec 2026): a full moon that falls at Christmas, and the turn of the year.
        {
            long today = (now + offset + Tell.pretendMs) / 86400000L; int year = java.time.LocalDate.ofEpochDay(today).getYear();
            long full = (long) Math.floor(Sky.nextFull((now + Tell.pretendMs) / 86400000.0) + offset / 86400000.0);
            java.time.LocalDate fd = java.time.LocalDate.ofEpochDay(full);
            if (full - today < 12 && full > today && fd.getMonthValue() == 12 && (fd.getDayOfMonth() == 24 || fd.getDayOfMonth() == 25)) {
                String was = moonLine;
                moonLine = "Moon growing, full on Christmas " + (fd.getDayOfMonth() == 24 ? "Eve" : "Day");
                skyLine = skyLine.replace(was, moonLine);
            }
            skyShort = skyLine;
            for (int w = 0; w < 2; w++) {
                long d = (long) Math.floor(Sky.turn(year, w == 0) + offset / 86400000.0) - today;
                String which = w == 0 ? "Shortest day" : "Longest day", say = null;
                if (d == 0) say = w == 0 ? "The shortest day" : "The longest day";
                else if (d == 1) say = which + " tomorrow";
                else if (d > 1 && d < 7) say = which + " on " + android.text.format.DateFormat.format("EEEE", now + Tell.pretendMs + d * 86400000L);
                if (say != null) skyLine += "  \u00b7  " + say;
            }
            // After the turn the light comes back, slowly at first: said only once it is a whole minute, and until the end of January.
            long since = today - (long) Math.floor(Sky.turn(java.time.LocalDate.ofEpochDay(today - 60).getYear(), true) + offset / 86400000.0);
            int more = since > 0 && since < 42 ? (int) (Sky.upFor(sky.tiltNow) - Sky.upFor(-Sky.TILT)) : 0;
            if (more > 0) skyLine += "  \u00b7  " + more + " more minute" + (more == 1 ? "" : "s") + " of light";
        }
        moonSoon = (sky.moonWaxing ? "full in " : "new in ") + days + (days == 1 ? " day" : " days");
        if (backToCount > 0) {
            StringBuilder bt = new StringBuilder("back to: ");
            for (int i = 0; i < backToCount; i++) { if (i > 0) bt.append(" · "); bt.append(backToName[i]); }
            backToLine = bt.toString();
        } else backToLine = "";
        chipCount = 0;                                   // the switcher (spec 040): built here, never in onDraw
        float chipsW = 0f;
        for (int i = 0; person < 0 && i < backToCount && chipCount < CHIPS; i++) {
            if (backToGone[i] || Apps.LOCK && Apps.GROWN_UP[backToWho[i]]) continue;   // kids first: no way round the code
            chipOf[chipCount] = i;
            chipLine[chipCount] = "back to " + TextUtils.ellipsize(backToName[i], chipP, 260f, TextUtils.TruncateAt.END) + "  \u00b7  " + age(backToAt[i]);
            chipW[chipCount] = chipP.measureText(chipLine[chipCount]) + 44f;
            chipsW += chipW[chipCount++] + 24f;
        }
        for (int k = 0, x = 0; k < chipCount; k++) { chipX[k] = 960f - (chipsW - 24f) / 2f + x; x += Math.round(chipW[k] + 24f); }
        for (int k = 0; k < chipCount; k++) appInk(backToPkg[chipOf[k]], k);      // after the places are known: the gradient runs across each chip
        if (footAt >= 3 + chipCount) footAt = chipCount > 0 ? 2 + chipCount : -1;
        onAir = -1;
        for (int i = 0; i < Apps.PEOPLE.length; i++) {   // built here, never in onDraw (spec 017)
            carryLine[i] = carryName[i] == null ? null : age(carryAt[i]);   // just the timing (Laurie, 13 Dec 2026)
            if (carryName[i] != null && (onAir < 0 || carryAt[i] > carryAt[onAir])) onAir = i;
        }
        // The day's light as shapes (Laurie, 13 Dec 2026: "a subtle band of ... feathered light", "the majesty of
        // arcing, orbiting celestial bodies"). Four domes over the day line, built here once a minute, never
        // while drawing: the sun's path today, at midsummer and at midwinter, and the moon's path today.
        for (int k = 0; k < 2; k++) {   // sunrise and sunset: the hour by the mark, the exact time when chosen
            int m = Math.round((k == 0 ? sky.riseFraction : sky.setFraction) * 1440f) % 1440;
            int h = (m + 30) / 60 % 24;                                       // the nearest hour, by the twelve-hour clock
            sunHour[k] = ((h + 11) % 12 + 1) + (h < 12 ? "am" : "pm");       // "8am" and "4pm": a bare 8 and 4 read as anything (spec 040)
            sunTime[k] = (k == 0 ? "Sun up " : "Sun down ") + m / 600 + m / 60 % 10 + ":" + m % 60 / 10 + m % 10;
        }
        String wNow = weather.known ? weather.fog ? "fog" : Weather.word(weather.code) : "";
        sunNow = (sky.sunHeight > 0f ? "Now  \u00b7  sun " + Math.round(sky.sunHeight) + "\u00b0 high" : "Now") + (wNow.isEmpty() ? "" : "  \u00b7  " + wNow);      // no "Now": the clock says when
        if (HER_LAND) field();
        placeStars();
        glow();
    }

    // The sky can be chosen: Up from the top row reaches sunrise, sunset and (when it is up) the moon.
    private int skyAt = -1;               // -1 not on the sky, 0 sunrise, 1 sunset, 2 the moon
    private final String[] sunHour = {"", ""}, sunTime = {"", ""};
    private String sunNow = "";
    // The hours can be chosen too (Laurie, 14 Dec 2026: "use the ... hour pips on the timeline to dynamically change the
    // time of day and colours"). skyAt 4: an hour's pip is chosen, and the whole sky shows that hour: its light, and
    // the cloud the weather service gives for it. The clock stays true in the corner of the mind: the pill says which hour.
    private float peekF;
    private final char[] peekText = {'0', '0', ':', '0', '0'};
    private String peekWords = "";
    /*
     * The moment being looked at, in days from today's midnight (Laurie, 15 Dec 2026: "a nice smooth animation from
     * now to wherever sun up is, and then to midday ... we animate smoothly between the points"). It glides: every
     * move along the day line sets where it is going, and the light, the stars and the people follow it there.
     */
    private float seenF() { return skyAt >= 0 || skyOpen || SystemClock.uptimeMillis() - viewAt < viewMs ? viewNow() : sky.dayFraction; }
    private boolean skyWas;
    private long skyInAt = -100000L, skyOutAt = -100000L, flareAt = -100000L;
    private static final float FLARE_MS = 15000f;
    /** Notices the sky being entered or left, wherever that happened, and starts the light swelling or settling. */
    private void skyWatch() {
        boolean on = skyAt >= 0;
        if (on == skyWas) return;
        skyWas = on;
        long n = SystemClock.uptimeMillis();
        // From wherever it had got to, by the move that was under way until now. (It used to ask skyOn(), which already sees the new choice and the old clock, so it answered
        // "all the way" and the light jumped, in and out: found on film, 17 Dec 2026.)
        skyFrom = on ? skyFrom * (1f - soft((n - skyOutAt) / SKY_OUT)) : skyFrom + (1f - skyFrom) * soft((n - skyInAt) / SKY_IN);
        settle();
        if (on) { skyInAt = n; if (n - viewAt >= viewMs) jump(sky.dayFraction); }
        else { skyOutAt = n; glide(sky.dayFraction, 2400f); }
    }
    private float skyFrom;
    /** Slow at both ends and never a jolt: speed, and the change of speed, both start and end at nothing. */
    private static float soft(float u) { u = unit(u); return u * u * u * (u * (u * 6f - 15f) + 10f); }
    private static final float SKY_IN = 1500f, SKY_OUT = 1900f;
    private float skyOn(long n) {
        return skyAt >= 0 ? skyFrom + (1f - skyFrom) * soft((n - skyInAt) / SKY_IN) : skyFrom * (1f - soft((n - skyOutAt) / SKY_OUT));
    }
    /** How far the canvas is given over to the sky: 0 at rest, 1 while the day line is chosen. Slow in and out. */
    private float skyOn() { return skyOn(SystemClock.uptimeMillis()); }
    /*
     * A flash of brilliance (Laurie, 15 Dec 2026: "when we're not interacting with it, I want just little flashes
     * here and there ... a bit of just like swirling use of the EXR colour light information"). Every few minutes,
     * at rest, the canvas runs through a whole day of her skies in fifteen seconds (six was a rush: Laurie, 15 Dec): the light travels the day line once,
     * dawn to dusk to dark, and comes home. 0 to 1 while it runs, otherwise -1.
     */
    private float flareU() { float u = (SystemClock.uptimeMillis() - flareAt) / FLARE_MS; return u >= 0f && u < 1f ? u : -1f; }
    /** The moment the light is drawn for: the seen moment, carried round a whole day during a flash. */
    private float lightF() { float u = flareU(); return seenF() + (u > 0f ? soft(u) : 0f); }
    private boolean skyBusy() {
        long n = SystemClock.uptimeMillis();
        return n - viewAt < viewMs || n - skyInAt < SKY_IN || n - skyOutAt < SKY_OUT || n - skyTouch < 350L || flareU() >= 0f
                || skyOpen && n - openAt < Math.max(OPEN_MS, 2900f) || closing == 2 || footAt >= 0 && morph < 1f;
    }
    private boolean skySettle;
    /** A key lands during a flash: the light glides home from wherever the flash had taken it. It used to be cut dead, and the sky jumped. */
    private void settle() {
        float u = flareU();
        if (u < 0f) return;
        long n = SystemClock.uptimeMillis();
        float at = lightF();
        flareAt = -100000L;
        jump(at >= 1f ? at - 1f : at);
        glide(sky.dayFraction, 2600f);
        skyFrom = 0.9f * (float) Math.sin(Math.PI * u);
        skyOutAt = n;
    }
    private void peekSay() {      // on a key press, never while drawing
        float h = sky.sunOn(peekF);
        int mm = Math.round(peekF * 1440f) % 1440;
        String w = wordAt(peekF);
        // The hour itself says whether it has been or is to come (Laurie, 15 Dec 2026: just "overcast", no "forecast:").
        peekWords = (peekF == 0f ? "Midnight, last night" : peekF == 1f ? "Midnight tonight"
                : (Math.abs(peekF - (float) sky.noonF) < 0.002f ? "Midday " : "") + mm / 600 + mm / 60 % 10 + ":" + mm % 60 / 10 + mm % 10)
                + (h > 0f ? "  \u00b7  sun " + Math.round(h) + "\u00b0 high" : "") + (w.isEmpty() ? "" : "  \u00b7  " + w);
    }
    /** The weather service's word for a moment, or nothing where it gave none. */
    private String wordAt(float f) {
        int[] codes = weather.dayCode;
        int i = Weather.slot(f);
        return weather.known && codes != null && i >= 0 && i < codes.length && codes[i] >= 0 ? Weather.word(codes[i]) : "";
    }

    // The extras can be chosen too (Laurie, 13 Dec 2026): Up from the top row reaches sunrise and sunset;
    // Down from the bottom row reaches the music button and the life button. A pill or a circle marks the one chosen.
    private int footAt = -1;              // -1 not on the bottom row, 0 the music button, 1 the life button
    private boolean lifeOpen;             // the life view (the widgets) is up

    private boolean skyKey(int key) {
        boolean left = key == KeyEvent.KEYCODE_DPAD_LEFT, right = key == KeyEvent.KEYCODE_DPAD_RIGHT;
        int was = skyAt * 8 + footAt;
        float wasF = viewToF;
        long nowMs = SystemClock.uptimeMillis();
        if (skyAt < 0 && footAt < 0) {
            if (key == KeyEvent.KEYCODE_DPAD_UP && focusRow == 0) skyAt = 2;      // the gate: Up only chooses "now" on the day line
            else if (key == KeyEvent.KEYCODE_DPAD_DOWN && focusRow >= rowCount() - 1) footAt = person < 0 && chipCount > 0 ? 3 : 1;   // the switcher's chips first (spec 040)
            else return false;
        } else if (skyAt >= 0) {
            // Left and Right go along the line as it is drawn: sunrise, now and sunset in the order they stand today.
            // The moon shares "now" with the sun: Up from the sun reaches it, Down comes back.
            if (key == KeyEvent.KEYCODE_DPAD_DOWN) { if (skyAt == 3) skyAt = 2; else { skyAt = -1; if (skyOpen) shut(2); skyOpen = false; } }
            // Up again goes in (Laurie, 14 Dec 2026: "you either click on 8 a.m. or 4 p.m. or the sun or moon ... or you
            // press up again to sort of go into that mode"). OK on a mark does the same.
            else if (key == KeyEvent.KEYCODE_DPAD_UP) { openSky(); return true; }
            else if (left || right) {
                // The stops: the 24 hours, and sunrise, sunset and now where they stand among them. An hour that
                // sits within about 20 minutes of one of those three gives way to it.
                // The turns of the day, in the order they stand: sunrise, midday, sunset, and now among them. The light
                // glides from one to the next; nothing jumps. (The hours themselves live in the big sky.)
                float at = viewToF, best = 9f, toF = at;
                int to = skyAt;
                // And the two ends (Laurie, 15 Dec 2026: "the extremities ... the middle of the night before and the middle of the night after").
                for (int k = 0; k < 6; k++) {
                    float x = k == 0 ? sky.riseFraction : k == 1 ? sky.setFraction : k == 2 ? sky.dayFraction : k == 3 ? (float) sky.noonF : k - 4, d = right ? x - at : at - x;
                    if (k >= 3 && Math.abs(x - sky.dayFraction) < 0.015f) continue;      // midday and midnight give way to now when they all but coincide
                    if (d > 0.0005f && d < best) { best = d; to = k >= 3 ? 4 : k; toF = x; }
                }
                if (best < 9f) {
                    skyAt = to; peekF = toF;
                    glide(toF, 2200f + 2600f * Math.min(1f, best * 1.6f));
                }
            }
        } else if (footAt >= 3) {           // the switcher's chips (spec 040): between the people and the bottom row
            if (key == KeyEvent.KEYCODE_DPAD_UP) footAt = -1;
            else if (key == KeyEvent.KEYCODE_DPAD_DOWN) footAt = 1;
            else if (left) { if (footAt > 3) footAt--; }
            else if (right) { if (footAt < 2 + chipCount) footAt++; }
        } else {
            if (key == KeyEvent.KEYCODE_DPAD_UP) footAt = person < 0 && chipCount > 0 ? 3 : -1;
            else if (left) { if (footAt == 0) footAt = toadGo != null ? 2 : 1; else if (footAt == 2) footAt = 1; }     // as they stand: life, toad, music
            else if (right) { if (footAt == 1) footAt = toadGo != null ? 2 : hasMusic() ? 0 : 1; else if (footAt == 2 && hasMusic()) footAt = 0; }
        }
        if (skyAt >= 0) { motes.stir(nowMs); if (left || right) rock(key); }
        if (skyAt == 4) peekSay();
        boolean moved = was != skyAt * 8 + footAt || wasF != viewToF;
        sound(moved ? Sound.MOVE : Sound.BUMP);   // at an end it says so
        skyWatch();
        glowSoft();
        if (moved) { fromCol = was == -9 && person < 0 ? focusCol : -1; morph(); }   // the pill moves; the grown sky stays grown (it used to collapse and regrow: Laurie, 13 Dec 2026)
        invalidate();
        return true;
    }

    /*
     * The big sky, second go (Laurie, 13 Dec 2026: "allow the sun timeline to grow"; then, having seen the first:
     * "far too sudden", "everything gets knocked back so much", and the marks must be choosable first). Up chooses
     * a mark on the day line: sunrise, sunset, the sun, the moon. OK on one grows the day line itself, the same
     * drawing, into the middle of the screen over a quarter of a second, taller, with the stars out at night and
     * the week's moons under it. It is a chart of the day, left to right, as sun and moon charts usually are.
     */
    private boolean skyOpen;
    private long driftAt;
    // While the big sky is up it is a picture someone asked to look at, so its stars keep twinkling: 25 drawings a second.
    private final Runnable drift = new Runnable() {
        @Override public void run() {
            // Two minutes of drifting, then the picture holds still: nothing left open may draw for ever.
            if (skyOpen && hasWindowFocus() && SystemClock.uptimeMillis() - driftAt < 120000L) { if (!friend.on()) invalidate(); postDelayed(this, 40); }      // grandad keeps his own clock
        }
    };
    /*
     * Softness (spec 024 section 3; Laurie, 13 Dec 2026: "responsive morphing rather than jump cuts"). A view that
     * opened with a motion closes with it played backwards, in 200 ms. The state changes at once, so keys behave as
     * if it were already shut; only the drawing lingers. 1 the life view, 2 the big sky.
     */
    private int onAir = -1;      // who last opened something: the green dot is theirs while sound plays
    private int closing;
    private long closeAt;
    private final Runnable closer = new Runnable() {
        @Override public void run() {
            invalidate();
            if (closing != 0 && hasWindowFocus() && SystemClock.uptimeMillis() - closeAt < closeLen) postDelayed(this, 33); else { closing = 0; invalidate(); }
        }
    };
    private long closeLen = 200L;
    /*
     * Voice (15 Dec 2026). Words arrive here from the on-stick Vosk/Whisper engines (Mic), or from adb as a test (Tell). First they are
     * shown, with what is about to happen; then, after a moment in which Back takes it back, it happens. Voice knows what words
     * mean; this does it.
     */
    static volatile String waiting;      // words heard while no launcher screen was in memory (HomeService.said)
    static GridView front;                // the view in front, for a test from the Mac
    Voice order;
    private long nightAt;                 // when "good night" was said; 0 when awake
    String orderWords = "", orderSays = "";
    private long orderAt = -100000L;
    private static final long ORDER_WAIT = 1700L, ORDER_STAY = 5200L;
    void heard(String words) {
        long n = SystemClock.uptimeMillis();
        if (friend.gazing() && words != null) {
            int body = Celestial.index(words);
            if (body == Celestial.EARTH) {
                gazeEarth(n);
                return;
            }
            if (body >= 0) {
                friend.touch(n);
                gazeMessage = "";
                pendingBody = body;
                invalidate();
                return;
            }
            if (Friend.isFriend(words)) freezeTraveler(n);
        }
        if (friend.on() && !skyOpen) friend.at = 0;
        if (friend.on()) { boolean was = friend.globe; friend.heard(words, n); if (!was && words != null && Friend.isFriend(words) && sound != null) { sound.baked(getContext(), "friend_open", sky.sunHeight < 0, 1f); sound.prime(getContext(), "friend_world");
                final boolean q = sky.sunHeight < 0; postDelayed(new Runnable() { @Override public void run() { if (sound != null && friend.on() && friend.globe) sound.baked(getContext(), "friend_world", q, 1f); } }, (long) Friend.STRIP0); } else if (words != null && !friend.globe) sound(Sound.BUMP); invalidate(); return; }
        pressedAt = SystemClock.elapsedRealtime();
        settle();
        removeCallbacks(orderGo);
        orderAt = n;
        if (words == null) { order = null; orderWords = ""; orderSays = "The on-telly voice helper did not answer. Try again."; sound(Sound.BUMP); invalidate(); return; }
        order = Apps.LOCK && (person < 0 || !Apps.GROWN_UP[person]) ? null : Voice.of(words);      // a child's screen searches nothing
        orderWords = words.isEmpty() ? "" : "\u201c" + words + "\u201d";
        orderSays = order == null ? "Voice is on a grown-up's shelf" : order.verb.equals("say") ? answer(order.arg) : order.says;
        boolean does = order != null && !order.verb.equals("say") && !order.verb.equals("none");
        sound(does ? Sound.LAND : order != null && order.verb.equals("say") ? Sound.MOVE : Sound.BUMP);
        if (does) postDelayed(orderGo, ORDER_WAIT); else order = null;
        invalidate();
    }
    /** Back in another app, while a spoken order waits (Over): take it back. */
    boolean dropOrder() {
        if (order == null) return false;
        removeCallbacks(orderGo); order = null; orderAt = -100000L; sound(Sound.BUMP); return true;
    }
    private final Runnable orderGo = new Runnable() { @Override public void run() { Voice o = order; order = null; orderAt = -100000L; if (o != null) obey(o); invalidate(); } };

    private String answer(String what) {
        if (what.equals("weather")) return weather.line.isEmpty() ? "I have no weather yet" : weather.line;
        if (what.equals("time")) return "It is " + new String(clockText);
        if (what.equals("moon")) return moonLine + (sky.moonHeight > 0f ? ", up in the sky now" : ", below the horizon");
        if (what.equals("sun")) return skyLine.substring(0, skyLine.indexOf("  "));
        java.util.Calendar c = java.util.Calendar.getInstance();
        int was = c.get(java.util.Calendar.DAY_OF_YEAR), year = c.get(java.util.Calendar.YEAR);
        c.set(year, 11, 25);
        int left = c.get(java.util.Calendar.DAY_OF_YEAR) - was;
        return left == 0 ? "It is Christmas Day!" : left < 0 ? "It has just been" : left == 1 ? "One sleep!" : left + " sleeps";
    }

    /** Someone is called for by name, or Dillian for a backflip. From inside a shelf: go home, let the people arrive, and only then move (Laurie, 16 Dec 2026). */
    private void hopTo(final int who) {
        boolean far = person >= 0 || skyOpen || lifeOpen || consOpen || skyAt >= 0;
        if (person >= 0) leave();
        lifeOpen = consOpen = jagOpen = psxOpen = skyOpen = false; skyAt = footAt = -1;
        invalidate();
        postDelayed(new Runnable() { @Override public void run() {
            if (person >= 0 || running && moment == HOP) return;
            if (focusCol != who) { focusCol = who; morph(); }
            play(HOP, who);
        } }, far ? 1500L : 0L);
    }
    private void obey(Voice o) {
        String v = o.verb;
        try {
            if (v.equals("app")) {
                Intent in;
                if (o.arg.equals(Apps.DEVICE)) in = new Intent(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                else { in = pm.getLeanbackLaunchIntentForPackage(o.arg); if (in == null) in = pm.getLaunchIntentForPackage(o.arg); }
                if (in == null) throw new RuntimeException();
                go(in, o.arg);
            } else if (v.equals("youtube") || v.equals("films")) {
                boolean films = v.equals("films");
                String pkg = films ? "com.stremio.one" : "app.smarttube.fdroid";
                // Both tried on the stick, 15 Dec 2026: each opens on the results for these words.
                go(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse((films ? "stremio:///search?search=" : "https://www.youtube.com/results?search_query=")
                        + android.net.Uri.encode(o.arg))).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), pkg);
            } else if (v.equals("person")) {
                hopTo(Integer.parseInt(o.arg));
            } else if (v.equals("pause") || v.equals("play")) {
                if (music.now == null) { if (remembered()) reopen(); else { orderSays = "Nothing is on"; orderWords = ""; orderAt = SystemClock.uptimeMillis(); } return; }
                if (v.equals("play")) music.now.getTransportControls().play(); else music.now.getTransportControls().pause();
                removeCallbacks(skyTick); postDelayed(skyTick, 700);
            } else if (v.equals("stop")) {
                if (pip == null || !HomeService.shutPip(null)) { music.stopAll(); readMusic(); }
            } else if (v.equals("sky")) {
                int sp = o.arg.indexOf(' '), d = Integer.parseInt(o.arg.substring(0, sp));
                String k = o.arg.substring(sp + 1);
                float f = k.equals("rise") ? sky.riseOn(d) : k.equals("set") ? sky.setOn(d) : k.equals("noon") ? sky.noonOn(d) : k.equals("night") ? d + 1f : d + sky.dayFraction;
                lifeOpen = consOpen = jagOpen = psxOpen = false;
                if (skyAt < 0) skyAt = 2;
                openSky();
                glide(Math.max(LO, Math.min(HI, f)), 2600f + 1400f * Math.min(3f, Math.abs(f - viewNow())));
                bigSay();
            } else if (v.equals("toads")) { if (toadGo == null) throw new RuntimeException(); footAt = 2; footOk(); footAt = -1; }
            else if (v.equals("life")) { skyAt = -1; skyOpen = false; footAt = 1; footOk(); }
            else if (v.equals("chaos")) { Sound.CHAOS = o.arg.equals("on"); sound(Sound.LAND); }
            else if (v.equals("flip")) hopTo(0);
            else if (v.equals("night")) { if (person >= 0) leave(); skyAt = footAt = -1; skyOpen = lifeOpen = false; sound(Sound.CLOSED); nightAt = SystemClock.uptimeMillis(); }
        } catch (RuntimeException refused) { orderWords = ""; orderSays = "That would not open"; orderAt = SystemClock.uptimeMillis(); sound(Sound.WRONG); }
    }

    /** The voice on the screen: while the button is held, its shape in the sky's colours; then the words, and what they will do. */
    private void voiceDraw(Canvas g, Theme t) {
        long n = SystemClock.uptimeMillis(), since = n - orderAt;
        boolean talking = Mic.held > 0 || Mic.asking;
        if (!talking && since > ORDER_STAY) return;
        float in = talking ? 1f : soft(since / 260f) * (order != null ? 1f : 1f - soft((since - ORDER_STAY + 700f) / 700f));
        blob.setShader(new android.graphics.LinearGradient(0f, 560f, 0f, 1080f, new int[] {0x00060A12, 0xE6060A12, 0xF2060A12}, new float[] {0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP));
        blob.setAlpha(Math.round(255f * in));
        g.drawRect(0f, 560f, 1920f, 1080f, blob);
        blob.setShader(null); blob.setAlpha(255);
        note.setTextAlign(Paint.Align.CENTER);
        if (talking) {
            turn.setRotate(n % 12000L * 0.03f); turn.postTranslate(960f, 850f);
            haloS.setLocalMatrix(turn);
            pipP.setStrokeWidth(10f); pipP.setStrokeCap(Paint.Cap.ROUND); pipP.setAlpha(235);
            int w = Mic.WAVE.length;
            for (int i = 0; i < w; i++) {            // newest in the middle, older ones travelling out both ways
                float a = Mic.asking ? 0.10f + 0.08f * (float) Math.sin(n / 160f + i * 0.5f) : (float) Math.sqrt(Mic.WAVE[(Mic.waveAt - i + 2 * w) % w]), half = 5f + 105f * a * (1f - i / (float) w);
                g.drawLine(960f + i * 17f, 850f - half, 960f + i * 17f, 850f + half, pipP);
                g.drawLine(960f - i * 17f, 850f - half, 960f - i * 17f, 850f + half, pipP);
            }
            pipP.setStrokeCap(Paint.Cap.BUTT);
            note.setColor(t.inkMuted); note.setTextSize(30f);
            g.drawText(Mic.asking ? "finding the words" : "listening", 960f, 1022f, note);
            invalidate();
        } else {
            int a = Math.round(255f * in);
            if (orderWords.length() > 0) {
                note.setTextSize(60f);
                float wide = note.measureText(orderWords);
                if (wide > 1640f) note.setTextSize(Math.max(30f, 60f * 1640f / wide));
                note.setColor(t.ink); note.setAlpha(a);
                g.drawText(orderWords, 960f, 850f, note);
            }
            note.setTextSize(36f); note.setColor(P_PALE[Math.max(0, person) & 3]); note.setAlpha(a);
            g.drawText(orderSays, 960f, 924f, note);
            if (order != null) {                     // the moment in which it can be taken back, as a line running out
                float left = 1f - Math.min(1f, since / (float) ORDER_WAIT);
                stroke.setColor(t.inkMuted); stroke.setStrokeWidth(4f);
                g.drawLine(960f - 220f * left, 962f, 960f + 220f * left, 962f, stroke);
                stroke.setStrokeWidth(BORDER_W);
                note.setTextSize(26f); note.setColor(t.inkMuted); note.setAlpha(a);
                g.drawText("OK: now   \u00b7   Back: never mind", 960f, 1022f, note);
            }
            invalidate();
        }
        note.setAlpha(255); note.setTextSize(26f); note.setTextAlign(Paint.Align.LEFT);
    }

    private void shut(int what) { closing = what; closeLen = what == 2 ? (long) SHUT_MS + 20L : 200L; closeAt = SystemClock.uptimeMillis(); removeCallbacks(closer); post(closer); }
    /** How open the closing view still is: 1 just asked to shut, 0 gone. Slow out. */
    private float left() { float u = Math.min(1f, (SystemClock.uptimeMillis() - closeAt) / 200f); return (1f - u) * (1f - u); }

    private boolean inBig, noField;   // true only while the big sky is opening: the day line in its own place hides, and the field is already drawn


    /*
     * The big sky, fourth go (Laurie, 15 Dec 2026: "the only way the main view is going to work is if it's actually a
     * literal sort of morph, zoom in to the current canvas, because that's where all the wonderful colour information
     * is happening"; "we've lost the hourly delineation pips ... this hourly checking of the weather"; the three days
     * "need to be the focus in the centre of the page with the stars around it"; "the clouds are terrible").
     * So it is the day line itself, grown. The canvas keeps its light and the light keeps gliding. The line rises to
     * the middle of the screen and widens until an hour is 60 pixels: a ribbon three days long that slides under a
     * fixed mark in the middle, yesterday into today into tomorrow. Each hour has its pip and, where the weather
     * service gave one, its cloud and rain. Behind it the real stars turn about the Pole Star as the hours pass,
     * as they do: a star wheel, with the top of the sky over the middle of the screen. Left and Right go hour by
     * hour, stopping at sunrise, midday and sunset on the way; held, they glide.
     */
    private long openAt = -100000L, skyTouch = -100000L;
    private float viewFromF, viewToF, viewMs = 700f;
    private long viewAt = -100000L;
    // From two weeks back to the end of the day a week from now (Laurie, 15 Dec 2026: "could it even go two weeks back, and a week into the future").
    private static final int LO = -Weather.BACK, HI = Weather.AHEAD;
    private final String[] dayName = new String[HI - LO];
    private String bigHead = "", bigLine = "";
    private final android.graphics.Path bigWave = new android.graphics.Path(), bigHump = new android.graphics.Path(), bigNight = new android.graphics.Path(), egg = new android.graphics.Path();
    private android.graphics.Shader bigStrip;
    private static final float BY = 400f;      // where the line of the big sky lies: higher, so there is room for the whole of the sun's road under it
    private static final float AZ = 1920f / 360f, BD = 1440f, WK = 7f, WCX = 960f, WCY = 250f;
    private final float[] spx = new float[Stars.N], spy = new float[Stars.N], spa = new float[Stars.N], spk = new float[Stars.N], spu = new float[Stars.N];
    private final float[] stAz = new float[Stars.N], stAlt = new float[Stars.N];      // the stars now, for the small views: set in readSky
    private static final String[] COMPASS = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};
    private static final String[] HOUR_NAME = new String[24];
    static { for (int i = 0; i < 24; i++) HOUR_NAME[i] = ((i + 11) % 12 + 1) + (i < 12 ? "am" : "pm"); }

    private static float unit(float v) { return Math.max(0f, Math.min(1f, v)); }

    /** One of her sky's three colours (0 top, 1 middle, 2 horizon) for a height of the sun, with nothing held back. */
    private static int rawSky(float h, int j) {
        int k = 0;
        while (k < SKY_DEG.length - 2 && h > SKY_DEG[k + 1]) k++;
        int[] row = j == 0 ? SKY_ZEN : j == 1 ? SKY_MID : SKY_HOR;
        return blend(row[k], row[k + 1], unit((h - SKY_DEG[k]) / (SKY_DEG[k + 1] - SKY_DEG[k])));
    }

    /** The cloud at a moment (in days from today's midnight), 0 to 1. Where the weather service gave no figure: a middling 0.3, as when there is no weather at all. */
    private float cloudOf(float f) {
        if (Tell.cloud >= 0f) return Tell.cloud;
        if (!weather.known) return 0.3f;
        float near = Math.abs(f - sky.dayFraction) / 0.04f;
        if (near < 1f) return weather.cloud + (hourCloud(f) - weather.cloud) * soft(near);
        return hourCloud(f);
    }
    private float hourCloud(float f) {
        float[] c = weather.dayCloud;
        if (c == null) return 0.3f;
        float x = (f + Weather.BACK) * 24f - 0.5f;             // between the middles of two hours, a mix of both: no steps in the light
        int i = (int) Math.floor(x);
        float a = i < 0 || i >= c.length || c[i] != c[i] ? 0.3f : c[i], b = i < -1 || i >= c.length - 1 || c[i + 1] != c[i + 1] ? 0.3f : c[i + 1];
        return a + (b - a) * (x - i);
    }
    private float rainOf(float f) {
        if (Tell.rain >= 0f) return Tell.rain;
        if (!weather.known) return 0f;
        if (Math.abs(f - sky.dayFraction) < 0.02f) return weather.rainMm;
        float[] r = weather.dayRain;
        if (r == null) return 0f;
        float x = (f + Weather.BACK) * 24f - 0.5f;
        int i = (int) Math.floor(x);
        float a = i < 0 || i >= r.length ? 0f : r[i], b = i < -1 || i >= r.length - 1 ? 0f : r[i + 1];
        return a + (b - a) * (x - i);
    }

    private void placeStars() {
        for (int i = 0; i < Stars.N; i++) { sky.starPlace(Stars.RA[i], Stars.DEC[i], sky.dayFraction); stAz[i] = sky.az; stAlt[i] = sky.alt; }
        for (int i = 0; i < 5; i++) { sky.planetPlace(i, sky.dayFraction); plAz[i] = sky.az; plAlt[i] = sky.alt; }
    }
    // The planets: steady lights, no twinkle, each in its own colour. Mercury, Venus, Mars, Jupiter, Saturn.
    private final float[] plAz = new float[5], plAlt = new float[5];
    private static final int[] PLANET_INK = {0xFFC9C4BC, 0xFFFFFBF0, 0xFFFF9466, 0xFFFFF0D2, 0xFFEAD9A0};
    private static final float[] PLANET_R = {2.2f, 4.2f, 3.2f, 3.8f, 3f};

    /*
     * The weight of the planet (Laurie, 15 Dec 2026: "I want to feel the weight of the planet revolving ... deeply soft
     * easing with a gradual, super gradual approach"). The moment looked at moves like something heavy: every glide
     * starts with the speed and the push it already has, and arrives with neither (the curve of least jerk). So a
     * second press half way through bends the movement; it never stops and starts again.
     */
    private float viewV, viewA;           // its speed and its push when the glide began, in days over the whole glide
    private float viewNow() {
        float u = (SystemClock.uptimeMillis() - viewAt) / viewMs;
        if (u >= 1f) return viewToF;
        if (u <= 0f) return viewFromF;
        float h = viewToF - viewFromF, c3 = 10f * h - 6f * viewV - 1.5f * viewA, c4 = -15f * h + 8f * viewV + 1.5f * viewA, c5 = 6f * h - 3f * viewV - 0.5f * viewA;
        return viewFromF + u * (viewV + u * (0.5f * viewA + u * (c3 + u * (c4 + u * c5))));
    }
    private void glide(float to, float ms) {
        long n = SystemClock.uptimeMillis();
        float at = viewNow(), u = (n - viewAt) / viewMs, v = 0f, a = 0f;
        if (u > 0f && u < 1f) {
            float h = viewToF - viewFromF, c3 = 10f * h - 6f * viewV - 1.5f * viewA, c4 = -15f * h + 8f * viewV + 1.5f * viewA, c5 = 6f * h - 3f * viewV - 0.5f * viewA;
            v = (viewV + u * (viewA + u * (3f * c3 + u * (4f * c4 + u * 5f * c5)))) / viewMs;
            a = (viewA + u * (6f * c3 + u * (12f * c4 + u * 20f * c5))) / (viewMs * viewMs);
        }
        viewFromF = at; viewToF = to; viewAt = n; viewMs = ms; viewV = v * ms; viewA = a * ms * ms;
    }
    private void jump(float to) { viewFromF = viewToF = to; viewV = viewA = 0f; viewAt = SystemClock.uptimeMillis() - 100000L; }
    private static final float OPEN_MS = 1900f, SHUT_MS = 2100f;      // was 1250: "quite quick" (Laurie, 17 Dec 2026)

    /** The other way round: how far along a soft move is when it has covered this much. */
    private static float softAt(float v) { if (v <= 0f) return 0f; if (v >= 1f) return 1f; float lo = 0f, hi = 1f; for (int i = 0; i < 14; i++) { float u = (lo + hi) / 2f; if (soft(u) < v) lo = u; else hi = u; } return lo; }

    /** How open the big sky is: 0 the day line as it sits, 1 fully grown. Slow in and out, both ways. */
    private float bigM() {
        long n = SystemClock.uptimeMillis();
        return skyOpen ? soft((n - openAt) / OPEN_MS) : closing == 2 ? 1f - soft((n - closeAt) / SHUT_MS) : 0f;
    }

    /*
     * The star wheel: where a thing at a height and a compass direction falls on it. The Pole Star is the hub, near
     * the top of the screen; the point straight overhead is the middle of the screen; south is downward, east to
     * the left, as on a paper star wheel held up to the sky. Shapes keep their true form and only turn.
     */
    private float wx, wy;
    private void wheel(float altDeg, float azDeg) {
        double al = Math.toRadians(altDeg), az = Math.toRadians(azDeg), la = Math.toRadians(Sky.LAT);
        double sd = Math.max(-1.0, Math.min(1.0, Math.sin(al) * Math.sin(la) + Math.cos(al) * Math.cos(la) * Math.cos(az)));
        double dec = Math.asin(sd), cd = Math.max(1e-6, Math.cos(dec));
        double hour = Math.atan2(-Math.sin(az) * Math.cos(al) / cd, (Math.sin(al) - Math.sin(la) * sd) / (Math.cos(la) * cd));
        float r = (float) (90.0 - Math.toDegrees(dec)) * WK;
        wx = WCX + r * (float) Math.sin(hour); wy = WCY + r * (float) Math.cos(hour);
    }

    /** Everything the big sky needs that does not change while it is up: made here, on the key press. */
    private void openSky() {
        if (skyOpen) return;
        long ms = System.currentTimeMillis(), n = SystemClock.uptimeMillis();
        for (int d = LO; d < HI; d++) dayName[d - LO] = d == -1 ? "Yesterday" : d == 0 ? "Today" : d == 1 ? "Tomorrow"
                : android.text.format.DateFormat.format("EEEE d MMMM", ms + d * 86400000L).toString();
        int[] c = new int[25]; float[] p = new float[25];
        for (int h = 0; h <= 24; h++) {         // her skies round one day, laid end to end under the ribbon
            float sh = sky.sunOn(h / 24f);
            c[h] = blend(rawSky(sh, 1), rawSky(sh, 2), 0.4f) | 0xFF000000;
            p[h] = h / 24f;
        }
        c[24] = c[0];
        bigStrip = new android.graphics.LinearGradient(0f, 0f, BD, 0f, c, p, android.graphics.Shader.TileMode.REPEAT);
        if (egg.isEmpty()) {
            for (int a = 0; a <= 72; a++) {        // the horizon on the star wheel: it stands still while the stars cross it
                wheel(0f, a * 5f);
                if (a == 0) egg.moveTo(wx, wy); else egg.lineTo(wx, wy);
            }
        }
        float at = viewNow();                   // it opens on the moment already being looked at
        jump(at);
        float m0 = bigM(), was = soft((m0 - 0.25f) / 0.75f);       // opened again while it shuts: the view and the four go on from where they are
        for (int i = 0; i < 4; i++) upIn[i] = upFrom[i] = closing == 2 ? upIn[i] * was : 0f;
        motes.stir(n); lensAt = n;
        openAt = n - (long) (OPEN_MS * softAt(m0)); skyTouch = n; skyOpen = true; closing = 0;
        bigSay();
        sound(Sound.LAND);
        removeCallbacks(drift); driftAt = n; postDelayed(drift, 600);
        invalidate();
    }

    /** The words for the moment being gone to. On a key press, never while drawing. */
    private void bigSay() {
        float f = viewToF;
        int d = (int) Math.floor(f);
        float fr = f - d;
        int m = Math.round(fr * 1440f) % 1440;
        String kind = Math.abs(f - sky.riseOn(d)) < 0.0015f ? "Sunrise  ·  " : Math.abs(f - sky.noonOn(d)) < 0.0015f ? "Midday  ·  "
                : Math.abs(f - sky.setOn(d)) < 0.0015f ? "Sunset  ·  " : "";
        bigHead = kind + dayName[Math.max(0, Math.min(HI - LO - 1, d - LO))] + "  " + m / 600 + m / 60 % 10 + ":" + m % 60 / 10 + m % 10;
        sky.sunPlace(f);
        String sun = sky.alt > 0.5f ? "Sun " + Math.round(sky.alt) + "° up in the " + COMPASS[Math.round(sky.az / 45f) % 8]
                : sky.alt > -1.2f ? "Sun on the horizon, " + COMPASS[Math.round(sky.az / 45f) % 8] : "Sun " + Math.round(-sky.alt) + "° below the horizon";
        sky.moonPlace(f);
        String moon = "moon " + Math.round(sky.litAt(f) * 100f) + "% lit, " + (sky.alt > 0f ? "up in the " + COMPASS[Math.round(sky.az / 45f) % 8] : "down");
        String w = wordAt(f);
        bigLine = (w.isEmpty() ? "" : w.substring(0, 1).toUpperCase() + w.substring(1) + "  ·  ") + sun + "  ·  " + moon;
        bigHint = f > sky.dayFraction + 0.04f && !w.isEmpty() ? Weather.slot(f) <= weather.metTo ? "The weather ahead is the Met Office's" : "Past the Met Office's reach: a mix of other forecasts" : "Left, Right: hour by hour   ·   hold to fly   ·   Up: now   ·   Down: back";
    }
    private String bigHint = "";
    private static final boolean BIG_WORDS = false;

    /** A key along the hours: everyone rocks, and the dust goes with it. */
    private void rock(int key) {
        swayAt = SystemClock.uptimeMillis(); swayTo = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1f : 1f;
        if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) motes.puff(swayTo);
    }
    private void bigKey(int key, int rep) {
        long n = SystemClock.uptimeMillis();
        if (n - driftAt > 110000L) { removeCallbacks(drift); postDelayed(drift, 83); }
        driftAt = skyTouch = n; motes.stir(n);
        if (rep == 0) rock(key);
        if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
            int dir = key == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            if (rep == 0) {
                // A press: the next hour this way. Sunrise, midday, sunset and now are stops too, and an hour standing
                // within a quarter of an hour of one of them gives way to it.
                float at = viewToF, best = 9f, to = at;
                int dn = (int) Math.floor(at);
                for (int d = dn - 1; d <= dn + 1; d++) for (int k = 0; k < 3; k++) {
                    float x = k == 0 ? sky.riseOn(d) : k == 1 ? sky.noonOn(d) : sky.setOn(d), dd = (x - at) * dir;
                    if (dd > 0.002f && dd < best) { best = dd; to = x; }
                }
                float nd = (sky.dayFraction - at) * dir;
                if (nd > 0.002f && nd < best) { best = nd; to = sky.dayFraction; }
                float hx = (dir > 0 ? (float) Math.floor(at * 24f + 0.06f) + 1f : (float) Math.ceil(at * 24f - 0.06f) - 1f) / 24f, dh = (hx - at) * dir;
                if (Math.abs(hx - to) > 0.011f && dh < best) { best = dh; to = hx; }
                if (best == 9f || to < LO || to > HI) { sound(Sound.BUMP); return; }
                glide(to, 1100f + 900f * Math.min(1f, best * 4f));
                sound(Sound.MOVE);
            } else {                 // held: it gathers way, like something heavy being pushed: from an hour or so a second to a day and a half
                float u = Math.min(1f, rep / 70f);
                glide(Math.max(LO, Math.min(HI, viewToF + dir * (0.004f + 0.075f * u * u))), 900f);
            }
            bigSay(); invalidate();
            return;
        }
        if (rep > 0) return;
        if (key == KeyEvent.KEYCODE_DPAD_UP) {       // Up: back to now
            // Up three times anywhere on the day's line goes out to the world (Laurie, 18 Dec 2026, late: "press our sequence of 3 ups at any point
            // on the graph"); the first Up away from now still glides back to now.
            // Up three times no longer goes to the world (Laurie, 19 Dec 2026: "a bit confusing ... hiding some cool functionality"): stargazing holds it now.
            if (Math.abs(viewToF - sky.dayFraction) < 0.0025f) return;
            glide(sky.dayFraction, 2300f + 2300f * Math.min(1f, Math.abs(viewNow() - sky.dayFraction) / 3f));
            sound(Sound.MOVE); bigSay(); invalidate();
            return;
        }
        // OK on a starry sky: stargazing (Laurie, 19 Dec 2026: "the camera push in ... the characters and the campfire are now behind the camera ... jump
        // around from star to star and see their names"). The globe lives in there.
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && starry()) { gaze(n); return; }
        // Down, OK or Back: out, to the same moment on the day line (or to now, from another day).
        float m0 = bigM();
        skyOpen = false;
        shut(2); closeAt -= (long) (SHUT_MS * softAt(1f - m0));      // shut while still opening: from where it had got to
        float f = viewToF;
        if (f < 0f || f > 1f) glide(f = sky.dayFraction, 2300f);
        skyAt = Math.abs(f - sky.dayFraction) < 0.002f ? 2 : Math.abs(f - sky.riseFraction) < 0.002f ? 0 : Math.abs(f - sky.setFraction) < 0.002f ? 1 : 4;
        peekF = f;
        if (skyAt == 4) peekSay();
        sound(Sound.LAND); glowSoft(); invalidate();
    }

    /*
     * The family watching the sky with you. The same four people all the way (Laurie, 17 Dec 2026: "when we press up, the characters all turn around to look at
     * the scene"): on Up each turns round, whoever was chosen first, and going in they walk forward, two to each side of the words, and stand there black
     * against the lit air with their shadows falling toward you. There are no drawings of backs: a flat shape seen from behind is its own mirror image.
     */
    // Bigger and less neat (Laurie, 17 Dec 2026: "the family from behind are a little too neatly placed and small"): each at their own depth,
    // the nearer lower and larger, cut by the screen's foot; nobody covers the words in the middle (they end at x 591 to 1335, y 885).
    // By day they huddle in the middle, a little nearer us and off the foot of the screen; as the fire comes in at dusk they hop out to the sides
    // (Laurie, 19 Dec 2026: "in the daytime they could be all huddled more closely together ... a little bit closer to the camera ... hop over to the
    // sides when the campfire animates in").
    private static final float[] DAY_X = {500f, 810f, 1110f, 1420f}; private static final float DAY_FOOT = 1100f, DAY_K = 1.7f;      // nearer the camera (Laurie, 19 Dec 2026: "they aren't close enough to the camera at all")
    private float fireK() { return soft((-sky.sunOn(viewNow()) - 1f) / 5f); }
    private static final float[] NEAR_X = {175f, 505f, 1415f, 1745f}, NEAR_FOOT = {1132f, 1126f, 1136f, 1128f}, NEAR_K = {2.14f, 2.08f, 2.18f, 2.1f};      // one depth, more or less, round a fire (Laurie, 17 Dec 2026)
    private final float[] turnNow = new float[4], turnFrom = new float[4], glance = new float[4];
    private final float[] upIn = new float[4], upFrom = new float[4];      // opened from a shelf, where nobody was standing: how far up each is
    private long swayAt = -100000L;
    private float swayTo = 1f;
    /** How far over a person leans now, degrees: each key sets them rocking once, all day a little with the wind. Only with their backs to us. */
    private float sway(int i, long n) {
        float s1 = (n - swayAt) / 1000f - 0.07f * (swayTo > 0f ? i : 3 - i), ts = n % 1000000L / 1000f, wind = weather.known ? Math.min(1f, weather.wind / 35f) : 0.3f;
        return (s1 > 0f && s1 < 4f ? swayTo * 6f * (float) (Math.exp(-s1 * 2.1f) * Math.sin(s1 * 5f)) : 0f) * turnNow[i & 3];      // no wind sway at rest: it moved their shadows, and the light must answer only to the sun and moon (Laurie, 19 Dec 2026)
    }
    /** A flat thing turning on its foot: 1 facing us, 0 edge on, -1 its back. Never thinner than its own edge. */
    private static float card(float turn) { float c = (float) Math.cos(Math.PI * turn); return Math.abs(c) < 0.09f ? (c < 0f ? -0.09f : 0.09f) : c; }
    /** With no canvas it only works out where they stand. */
    private long lensAt = -100000L;
    /** The one light in the lens, as the view turns to the sky and again as it opens. */
    private void lens(Canvas g, long n) {
        // Only while the view itself travels (Laurie, 17 Dec 2026: "lose the moving bokeh unless its well considered and only on 'camera' movement").
        // It rides the camera: as the view opens it crosses from the light through the middle, as a flare does; closing, it goes back. Still view, none.
        float u = bigM();
        if (u <= 0.01f || u >= 0.99f) return;
        float li = lightF(); li -= (float) Math.floor(li);
        float sx = sky.sunOn(li) > -9f ? SKY_L + (SKY_R - SKY_L) * li : airX;      // from the sun while there is any of it, or else the moon
        motes.lens(g, sx + (960f - sx) * (sky.sunOn(li) > -9f ? bigM() : 0f), person < 0 ? HORIZON + 300f + (BY - HORIZON - 300f) * bigM() : HORIZON + (BY - HORIZON) * bigM(), airS, u);
        invalidate();
    }
    /*
     * The circle never turns its body: there is nothing to see. Its eyes go round it (Laurie, 17 Dec 2026: "the eyes pseudo 3d arc around with a little bit of
     * anticipation, check the og lotties"). Measured in her films: they hang on an arm 1.86 bodies' radius long, from a point above, and the body's edge hides
     * them. 15 degrees the wrong way first, in 10 of her pictures (24 a second); then 15 for the sweep out; they come in again on the other side in 11, and settle.
     */
    private static final float ARM = 139.5f, ROUND = 64f;
    private float arm, armFrom, armWay = 1f;
    private final android.graphics.Path eyeHole = new android.graphics.Path();
    private void armMove(boolean in, long at, int far, long n) {
        if (in) {
            float u = (n - at - far * 190f) / 417f, w = (n - at - far * 190f - 417f) / 625f;
            arm = w > 0f ? armWay * (-15f + (ROUND + 15f) * soft(w)) : armFrom + (-15f * armWay - armFrom) * soft(u);
            if (Math.abs(armFrom) >= ROUND - 1f) arm = armFrom;       // already round there
        } else {
            float u = (n - at - far * 70f) / 560f, w = (n - at - far * 70f - 560f) / 420f;
            if (Math.abs(armFrom) < ROUND - 1f) arm = armFrom * (1f - soft(u));       // called back part way: it only comes back
            else if (u <= 0f) arm = armFrom;
            else { float d = 1f - unit(u); arm = armFrom > 0f ? -ROUND + (ROUND + 5f) * (1f - d * d * d) : ROUND - (ROUND + 5f) * (1f - d * d * d); if (w > 0f) arm *= 1f - soft(w); }
        }
    }
    private void armEyes(Canvas g, float cx, float top, int colour) {
        if (Math.abs(arm) >= ROUND - 1f) return;
        if (arm == 0f) { eyes(g, cx, top + P_EYE_Y[1], colour); return; }
        eyeHole.reset(); eyeHole.addCircle(cx, top + P_SIZE / 2f, P_SIZE / 2f, android.graphics.Path.Direction.CW);
        g.save(); g.clipPath(eyeHole); g.rotate(-arm, cx, top + P_EYE_Y[1] - ARM);
        eyes(g, cx, top + P_EYE_Y[1], colour);
        g.restore();
    }
    /** How wide a person stands just now: the flat ones turn like a card; the circle is round from every side. */
    private float wide(int i) { return i == 1 || i == 2 || !backOn[i] ? 1f : -1f; }
    /*
     * Turning round to watch the sky (Laurie, 17 Dec 2026: "invent better ways for the non circle characters to turn around and stagger the turns
     * slower with more character"). Her films never turn a flat shape by squeezing its width (no body in them scales on one axis), so nobody does
     * here. Each turns in their own way, from what her five Lotties measure (design/motion-sheets/measurements-2026-12-17.md):
     *  - the triangle, eager: looks at the light, shuts its eyes (her 10 to 14 frames before an effort), dips, hops and tumbles, and at the top of
     *    the hop the hard cut shows its back (a flat shape from behind is its mirror). Lands with her ring.
     *  - the square, heavy: his eyes slide off his side in her stepped look, then he walks the box round on its corners, twice, the second smaller.
     *  - the quarter-circle, watchful: the eyes lead, stepping out over the curve in three (her -8, -18, -27 degree steps), then one small hop round.
     * One starts as the last is well under way, whoever was chosen first.
     */
    // Tighter again and quicker (Laurie, 19 Dec 2026: "a little bit too slow and a bit clunky ... less of a stagger"; was 420).
    private static final float TURN_GAP = 200f, BACK_GAP = 100f;      // Laurie, 18 Dec 2026: "stagger too pronounced ... make it tighter" (was 750, 150)
    private static final int T_NONE = 0, T_IN = 1, T_TO_BACK = 2, T_OUT = 3, T_TO_FRONT = 4;
    private final int[] tMode = new int[4];
    private final long[] tAt = new long[4];
    private final boolean[] backOn = new boolean[4];      // facing away just now: no eyes; the triangle and quarter-circle mirrored
    private final float[] cLift = new float[4], cRot = new float[4], cOpen = new float[4], cEx = new float[4], cEy = new float[4];
    private float pLift, pRot, pPx, pPy, pRing, pOpen, pEx, pEy, pMirX; private boolean pEyes, pClip;
    /** Her landing ring: the size evenly, never one way only. Frames after touching down, and the size there. */
    private static final float[] RING_F = {0f, 1f, 3f, 6f, 9f, 12f, 15f, 21f, 27f, 33f}, RING_S = {1f, 0.975f, 0.957f, 1f, 1.026f, 1f, 0.984f, 1.01f, 0.994f, 1f};
    private static float ring(float ms, float amp) {
        float f = ms / 41.667f;
        if (f <= 0f || f >= 33f) return 1f;
        int k = 1; while (RING_F[k] < f) k++;
        float u = (f - RING_F[k - 1]) / (RING_F[k] - RING_F[k - 1]), c = 0.5f - 0.5f * (float) Math.cos(Math.PI * u);
        return 1f + amp * (RING_S[k - 1] + (RING_S[k] - RING_S[k - 1]) * c - 1f);
    }
    private static float rise(float u) { u = unit(u); return 1f - (float) Math.pow(1f - u, 2.6); }   // 71 to 95 % of the height in the first half (measured)
    private static float fall(float u) { u = unit(u); return (float) Math.pow(u, 2.4); }             // 9 to 39 % in the first half (measured)
    private static float dip(float u) { return bez(0.33f, 0f, 0f, 0.8f, unit(u)); }                // sinking into the bottom, her E4
    private static float seg(float t, float a, float b) { return (t - a) / (b - a); }
    private static final float[] TURN_LEN = {2845f, 0f, 3600f, 4250f}, BACK_LEN = {2175f, 0f, 1100f, 2330f};
    /** A hop: dip, rise, hang (the cut half way), fall, ring. Sets pLift and pRing; returns the hop's own time in its hang, 0..1, or -1 before, 2 after. */
    private float hop(float t, float t0, float dipD, float dipH, float riseD, float h, float hang, float fallD, float ringAmp) {
        float a = t0 + dipD, b = a + riseD, c = b + hang, d = c + fallD;
        if (t < t0) return -1f;
        if (t < a) { pLift = -dipH * dip(seg(t, t0, a)); return -1f; }
        if (t < b) { pLift = -dipH + (h + dipH) * rise(seg(t, a, b)); pRing = 1f + 0.05f * Math.max(0f, pLift) / 75f; return -1f; }
        if (t < c) { pLift = h + 2f * (float) Math.sin(Math.PI * seg(t, b, c)); pRing = 1f + 0.05f * h / 75f; return seg(t, b, c); }
        if (t < d) { pLift = h * (1f - fall(seg(t, c, d))); pRing = 1f + 0.05f * pLift / 75f; return 2f; }
        pLift = 0f; pRing = ring(t - d, ringAmp); return 3f;
    }
    /** Where person k is in their turn at n. Only the triangle, square and quarter-circle: the circle's eyes have their own arm. */
    private void turnPose(int k, long n) {
        pLift = pRot = pEx = pEy = 0f; pRing = 1f; pOpen = 1f; pEyes = !backOn[k]; pClip = false; pPx = 0f; pPy = 0f; pMirX = k == 0 ? -17.8f : 0f;
        int mode = tMode[k];
        if (mode == T_NONE || k == 1) return;
        float t = (n - tAt[k]) * (k == 3 ? 1.6f : 1f);      // Uncle Lol's turn was too slow (Laurie, 18 Dec 2026). Each turn keeps its own speed; only the stagger tightened (19 Dec)
        if (t < 0f) { if (mode == T_IN || mode == T_TO_BACK) { pLift = cLift[k]; pRot = cRot[k]; pOpen = cOpen[k]; pEx = cEx[k]; pEy = cEy[k]; pClip = pEx != 0f || pEy != 0f; } return; }
        float s = turnSide(k);
        if (mode == T_TO_BACK || mode == T_TO_FRONT) {       // called back part way: home to the nearer rest, from wherever they were
            float u = ease(t / 350f), w = 1f - u;
            pLift = cLift[k] * w; pRot = cRot[k] * w; pOpen = cOpen[k] + (1f - cOpen[k]) * u; pEx = cEx[k] * w; pEy = cEy[k] * w; pClip = true;
            if (mode == T_TO_BACK) { pEyes = false; backOn[k] = true; } else glance[k] *= w;
            if (t >= 350f) { tMode[k] = T_NONE; turnNow[k] = mode == T_TO_BACK ? 1f : 0f; }
            return;
        }
        boolean in = mode == T_IN;
        float len = in ? TURN_LEN[k] : BACK_LEN[k];
        turnNow[k] = in ? Math.min(1f, t / len) : 1f - Math.min(1f, t / len);
        if (k == 0) {
            pPx = -17.8f; pPy = -107f;      // it tumbles about its own middle
            if (in) {
                glance[0] = soft(t / 240f);
                pOpen = 1f - ease(seg(t, 250f, 670f));
                float h = hop(t, 250f, 420f, 25f, 500f, 75f, 250f, 300f, 1f);
                if (h == -1f && t > 670f) pRot = 28f * ease(seg(t, 670f, 1170f));
                else if (h >= 0f && h < 1f) { if (h < 0.5f) pRot = 28f + 4f * h; else { backOn[0] = true; pRot = -30f + 2f * (h - 0.5f); } }
                else if (h >= 2f) { backOn[0] = true; pRot = h == 2f ? -29f * (1f - ease(seg(t, 1420f, 1720f))) : 0f; }
                if (backOn[0]) pEyes = false;
            } else {
                glance[0] = 0f;
                float h = hop(t, 0f, 250f, 15f, 400f, 55f, 150f, 250f, 0.8f);
                if (h == -1f && t > 250f) pRot = -18f * ease(seg(t, 250f, 650f));
                else if (h >= 0f && h < 1f) { if (h < 0.5f) pRot = -18f; else { backOn[0] = false; pRot = 18f; } }
                else if (h >= 2f) { backOn[0] = false; pRot = h == 2f ? 18f * (1f - ease(seg(t, 800f, 1050f))) : 0f; }
                pEyes = !backOn[0];
                pOpen = ease(seg(t, 1050f, 1258f));       // they open on the ground, one blink's length (208 ms)
            }
        } else if (k == 2) {
            pPy = 0f;
            if (in) {
                glance[2] = soft(t / 300f);
                pEx = s * 115f * ease(seg(t, 300f, 800f)); pClip = true;
                if (t >= 800f) { backOn[2] = true; pEyes = false; }
                float r1 = t < 1217f ? ease(seg(t, 800f, 1217f)) : 1f - ease(seg(t, 1217f, 1634f)), r2 = t < 2051f ? ease(seg(t, 1634f, 2051f)) : 1f - ease(seg(t, 2051f, 2468f));
                if (t < 1634f) { pRot = s * 7f * r1; pPx = s * 75f; } else { pRot = -s * 4.5f * r2; pPx = -s * 75f; }
                pRing = ring(t - 2468f, 0.5f);
            } else {
                glance[2] = 0f;
                float r = t < 417f ? ease(t / 417f) : 1f - ease(seg(t, 417f, 834f));
                pRot = -s * 5f * r; pPx = -s * 75f;
                if (t >= 500f) { backOn[2] = false; pEyes = true; }
                pEx = -s * 115f * (1f - ease(seg(t, 500f, 1100f))); pClip = true;
            }
        } else {
            // The eyes step out over the curve, along the line from the square corner through them.
            float vx = 75f, vy = -(P_SIZE - P_EYE_Y[3]), vl = (float) Math.hypot(vx, vy);
            vx /= vl; vy /= vl;
            if (in) {
                glance[3] = soft(t / 250f);
                float d = 0f; float[] at = {250f, 850f, 1450f}, to = {24f, 52f, 120f};
                for (int j = 0; j < 3; j++) if (t >= at[j]) d = (j == 0 ? 0f : to[j - 1]) + (to[j] - (j == 0 ? 0f : to[j - 1])) * ease(seg(t, at[j], at[j] + 420f));
                pEx = vx * d; pEy = vy * d; pClip = true;
                float h = hop(t, 1870f, 250f, 12f, 417f, 45f, 167f, 417f, 0.8f);
                if (h == -1f && t > 2120f) pRot = 5f * ease(seg(t, 2120f, 2537f));
                else if (h >= 0f && h < 1f) { if (h < 0.5f) pRot = 5f; else { backOn[3] = true; pRot = -5f; } }
                else if (h >= 2f) { backOn[3] = true; pRot = h == 2f ? -5f * (1f - ease(seg(t, 2704f, 3121f))) : 0f; }
                if (t >= 1870f) { pEyes = false; backOn[3] = true; }
            } else {
                glance[3] = 0f;
                float h = hop(t, 0f, 200f, 10f, 417f, 40f, 167f, 417f, 0.8f);
                if (h == -1f && t > 200f) pRot = -5f * ease(seg(t, 200f, 617f));
                else if (h >= 0f && h < 1f) { if (h < 0.5f) pRot = -5f; else { backOn[3] = false; pRot = 5f; } }
                else if (h >= 2f) { backOn[3] = false; pRot = h == 2f ? 5f * (1f - ease(seg(t, 784f, 1201f))) : 0f; }
                pEyes = !backOn[3];
                float d = 120f * (t < 1621f ? 1f - 0.55f * ease(seg(t, 1201f, 1621f)) : 0.45f * (1f - ease(seg(t, 1801f, 2221f))));
                pEx = vx * d; pEy = vy * d; pClip = true;
            }
        }
        if (t >= len) { tMode[k] = T_NONE; turnNow[k] = in ? 1f : 0f; backOn[k] = in; pEx = pEy = 0f; }
    }
    /** Which way a person turns: toward the light, as people do. */
    private float turnSide(int k) { float li = lightF(); li -= (float) Math.floor(li); return SKY_L + (SKY_R - SKY_L) * li < px(k) ? -1f : 1f; }
    /** Start everyone's turn, or their turn back: the chosen first, then outward, each well after the last. */
    private void turnStart(boolean in, long n) {
        int r = 0;
        for (int k = 0; k < 4; k++) {      // left to right (Laurie, 18 Dec 2026), not outward from the chosen
            long at = n + (long) (r++ * (in ? TURN_GAP : BACK_GAP));
            if (k == 1) { circleAt = at; continue; }
            turnPose(k, n);      // where they are now, so a change of mind starts from there
            cLift[k] = pLift; cRot[k] = pRot; cOpen[k] = pOpen; cEx[k] = pEx; cEy[k] = pEy;
            boolean back = backOn[k];
            if (k == 0 && in && !back) cStand = focusCol == 0 ? 1f : 0f;
            tAt[k] = at;
            if (in) tMode[k] = back ? T_TO_BACK : T_IN;
            else tMode[k] = back ? T_OUT : T_TO_FRONT;
            if (tMode[k] == T_TO_BACK || tMode[k] == T_TO_FRONT) tAt[k] = n;      // undoing is now, not after a wait
        }
    }
    private long circleAt;
    private static final boolean LEILANI_ROLL = false;
    private float cStand = 1f;      // whether the triangle stood on its point as it began to turn
    /** Whether anyone is still turning. */
    private boolean turning(long n) {
        for (int k = 0; k < 4; k++) if (k != 1 && tMode[k] != T_NONE) return true;
        return false;
    }
    /** The person's turn, put on the canvas: lift, tip about the pivot, her ring, and the mirror if their back is to us. */
    /** Leilani's turn is the fanciest (Laurie, 18 Dec 2026): a leap and one whole roll, rigid, her eyes going round with her as she turns away. */
    private void leilaniLeap(long n) {
        // No leap and no roll (Laurie, 19 Dec 2026: "it shouldn't be doing the sort of sideways roly poly weirdness ... check the original
        // animations"). As in her films, the circle never turns its body: only its eyes go round it (armEyes).
        if (!LEILANI_ROLL) return;
        if (circleAt <= 0L || skyAt < 0) return;
        float lu = (n - circleAt - 120f) / 820f;
        if (lu <= 0f || lu >= 1f) return;
        pLift = 90f * (float) Math.sin(Math.PI * lu); pRot = 360f * ease(lu); pPy = -P_SIZE / 2f;      // she turns about her own middle
    }
    private void turnApply(Canvas g, float cx, float foot) {
        g.translate(0f, -pLift);
        if (pRot != 0f) g.rotate(pRot, cx + pPx, foot + pPy);
        if (pRing != 1f) g.scale(pRing, pRing, cx, foot);
    }
    private final android.graphics.Path bodyHole = new android.graphics.Path();
    /** The eyes of a turning person, kept inside their body, so they go behind its edge. */
    private void turnEyes(Canvas g, int k, float cx, float top, int colour) {
        if (!pEyes) { eyeLean = false; return; }
        open = Math.min(open, pOpen); open2 = Math.min(open2, pOpen);
        lookX += pEx; lookY += pEy;
        if (pClip) {
            bodyHole.reset();
            if (k == 0) tri(bodyHole, cx, top);
            else if (k == 2) bodyHole.addRect(cx - 75f, top, cx + 75f, top + P_SIZE, android.graphics.Path.Direction.CW);
            else { bodyHole.moveTo(cx - 75f, top + P_SIZE); bodyHole.lineTo(cx + 75f, top + P_SIZE); bodyHole.arcTo(cx - 225f, top, cx + 75f, top + 2f * P_SIZE, 0f, -90f, false); bodyHole.close(); }
            g.save(); g.clipPath(bodyHole);
        }
        eyeLean = k == 0;
        eyes(g, cx, top + P_EYE_Y[k], colour);
        if (pClip) g.restore();
        lookX -= pEx; lookY -= pEy;
    }

    private boolean fireTo, fireKnown; private long fireAt;
    /** How lit the fire is: the family step aside first, then it catches (Laurie, 19 Dec 2026: "like they're in danger of being burnt"); going, it dies first, then they come back in. */
    private float fireShow(long n) {
        if (!skyOpen) return soft((-sky.sunOn(viewNow()) - 1f) / 5f);
        if (fireAt == 0L) return fireTo ? 1f : 0f;
        return fireTo ? soft((n - fireAt - 1900f) / 700f) : 1f - soft((n - fireAt) / 450f);
    }
    private static final float[] FIRE_LAG = {0f, 260f, 390f, 130f};      // one after another, never all at once
    /** Person i's hop to or from the fire at n (big sky): sets pLift and pRing; returns 0..1 in the hang, -1 before it, 2 falling, 3 ringing, 4 done. */
    private float fireHop(int i, long n) {
        boolean want = fireK() > 0.5f;
        if (!fireKnown || !skyOpen) { fireKnown = skyOpen; fireTo = want; fireAt = 0L; }
        else if (want != fireTo) { fireTo = want; fireAt = n - openAt < 2500L ? 0L : n; }      // while the sky is still opening (and the time gliding to where it was left) they are simply in place
        if (fireAt == 0L) return 4f;
        float t = n - fireAt - FIRE_LAG[i];
        if (t > 3700f) return 4f;
        if (i == 0 || i == 2) invalidate();
        if (!fireTo) t -= 450f;      // going: the fire dies first
        return hop(t, 0f, 420f, 25f, 500f, 75f, 250f, 330f, 1f);      // her measured hop, the one the turns use
    }
    private void couch(Canvas g, Theme t, float m, long n) {
        for (int i = 0; i < 4; i++) {
            float rank = 0.07f * (i == 0 || i == 3 ? 0 : 1), e = person < 0 ? soft((m - rank) / 0.9f) : 1f, drop = 0f;
            if (person >= 0) {       // up, a little past, and back: rigid, each in their own time
                if (skyOpen) {
                    float u = unit((n - openAt - 1000f - i * 210f) / 680f), d = u - 1f, up = u <= 0f ? 0f : 1f + 2.7f * d * d * d + 1.7f * d * d;
                    if (up >= upFrom[i]) upFrom[i] = 0f; else up = upFrom[i];
                    upIn[i] = up; drop = (1f - up) * 330f;
                } else drop = (1f - upIn[i] * soft((m - 0.25f) / 0.75f)) * 330f;
                turnNow[i] = 1f; arm = ROUND * armWay; if (i != 1) { backOn[i] = true; tMode[i] = T_NONE; }
            }
            // Out to the sides when the fire comes, and back in when it goes: a hop from her measured rules (Laurie, 19 Dec 2026: the sine slide
            // "doesn't use our motion design system"): a dip, a rise, the hard cut to the new place at the top, the fall, the landing ring.
            float hr = fireHop(i, n), nk = (hr >= 0.5f) == fireTo ? 1f : 0f, hopUp = 0f;
            if (fireAt == 0L) nk = fireTo ? 1f : 0f;
            float nX = DAY_X[i] + (NEAR_X[i] - DAY_X[i]) * nk, nF = DAY_FOOT + (NEAR_FOOT[i] - DAY_FOOT) * nk - hopUp, nK = DAY_K + (NEAR_K[i] - DAY_K) * nk;
            float cx = px(i) + (nX - px(i)) * e, foot = P_TOP + P_SIZE + (nF - P_TOP - P_SIZE) * e + drop, k = 1f + (nK - 1f) * e, top = foot - P_SIZE, lean = sway(i, n), tn = wide(i);
            if (top > 1100f) { airN[i] = 0; continue; }
            float st = triStand; triStand = 0f;
            if (i != 1) turnPose(i, n); else { pLift = pRot = pPx = pPy = pMirX = 0f; pRing = 1f; pEyes = false;
                // Leilani's turn is the fanciest (Laurie, 18 Dec 2026): a little leap and one whole roll, rigid, as she turns
                leilaniLeap(n);
            }
            if (idleWho == i && skyOpen && person >= 0) { idlePose(i, n); tn = wide(i); }
            if (fireAt > 0L && hr < 4f) fireHop(i, n);      // the hop wins over any other pose while it runs
            if (g == null) { airTurn = tn; airMx = cx + pMirX; airSee(i, cx, top - pLift * k, k, lean + pRot, cx + pPx, foot + pPy - pLift * k, 0f); airTurn = 1f; airMx = Float.NaN; triStand = st; continue; }
            g.save(); g.scale(k, k, cx, foot); bigHalo(g, m, cx, top); turnApply(g, cx, foot); g.rotate(lean, cx, foot); if (tn < 0f) g.scale(-1f, 1f, cx + pMirX, foot);
            fill.setColor(BACK_INK);
            body(g, i, cx, top);
            if (i == 1) { open = open2 = 1f; lookX = lookY = skyX = skyY = 0f; armEyes(g, cx, top, SIL_EYE); }
            else { open = open2 = 1f; lookX = lookY = skyX = skyY = 0f; turnEyes(g, i, cx, top, SIL_EYE); }
            g.restore();
            triStand = st;
        }
    }
    private static final boolean CHIP_APP_COLOURS = false;
    private static final int BACK_INK = 0xFF05070B;      // black (Laurie, 17 Dec 2026: "they should be black")
    private float airTurn = 1f, airMx = Float.NaN;      // the mirror line of a body seen from behind, if not its middle
    private float blow() { return weather.known ? (Math.sin(Math.toRadians(weather.windDir)) < 0 ? 1f : -1f) * Math.min(2.2f, 0.7f + 0.03f * weather.wind) : 0.8f; }

    // ---- 17 Dec 2026, late (spec 055): the fire, the soft family, the jumps, Up three times, and the stars ----
    private final Friend friend = new Friend(bonk);
    private final Friend.Family famInto = new Friend.Family() { @Override public void into(Canvas c) { long n = SystemClock.uptimeMillis(); campfire(c, n, 1f, true); couch(c, theme, 1f, n); campfire(c, n, 1f, false); } };
    /*
     * Stargazing and the Earth draw only for what moves (Laurie, 19 Dec 2026, note 7). Each mover says when it next needs a drawing with want();
     * one clock, cancelled and set again each drawing, so waits never pile up (they had: up to 60 drawings a second with nothing moving).
     * The stars twinkle at 24 a second for two minutes after a key, as the big sky's do; then the picture holds still.
     */
    private long gzWant = Long.MAX_VALUE;
    private void want(long d) { if (d < gzWant) gzWant = Math.max(0L, d); }
    private final Runnable gzTick = new Runnable() { @Override public void run() { invalidate(); } };
    private static final long STARS_FOR = 120000L, STARS_STEP = 41L;
    private void friendNext(long n) {
        long d = friend.nextFrame(n);
        if (d >= 0L) want(d);
        if (friend.gazing() && flyOn) want(0L);
        if (friend.gazing() && !flyOn && thrustAt < 0L)
            want(Math.max(1L, friend.touched + 18000L - n));
        if (friend.plain && n - friend.touched < STARS_FOR) want(STARS_STEP);
        if (friend.plain) want(Friend.ALONE - (n - friend.touched) + 20L);      // one drawing when it has been alone long enough to go home by itself
        long w = gzWant; gzWant = Long.MAX_VALUE;
        removeCallbacks(gzTick);
        if (!hasWindowFocus() || w == Long.MAX_VALUE) return;
        if (w == 0L) postInvalidateOnAnimation(); else postDelayed(gzTick, w);
    }
    private void friendKey(int key) {
        long n = SystemClock.uptimeMillis();
        friend.touch(n);
        if (friend.gazing()) {
            if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT
                    || key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN) {
                aimDown(key, n);
                sound(Sound.MOVE);
            }
            else if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) {
                if (thrustAt < 0L) {
                    thrustAt = n;
                    comet.setBooster(aimX, aimY, true);
                    sound(Sound.MOVE);
                }
            } else if (key == KeyEvent.KEYCODE_BACK) { aimKeys = 0; thrustAt = -1L; comet.setBooster(0f, 0f, false); friend.leave(n); if (sound != null) { sound.stopOdd(); sound.stopBaked(); } sound(Sound.LAND); }
            else if (key != KeyEvent.KEYCODE_VOLUME_UP && key != KeyEvent.KEYCODE_VOLUME_DOWN) sound(Sound.BUMP);
            invalidate(); return;
        }
        if ((key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN) && friend.worldReady(n)) sound(friend.hours(key == KeyEvent.KEYCODE_DPAD_UP ? 1 : -1, n) ? Sound.MOVE : Sound.BUMP);
        else if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_DPAD_DOWN) { friend.leave(n); if (sound != null) { sound.stopOdd(); sound.stopBaked(); } sound(Sound.LAND); }
        else if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) {
            // each clue a step higher up a five-note scale, round again after five (Laurie's grandad clears his throat, then sparkles)
            if (friend.clue(n) && sound != null) sound.baked(getContext(), "friend_clue", sky.sunHeight < 0, (float) Math.pow(2, CLUE_STEP[(friend.clue - 1) % 5] / 12.0));
            else sound(Sound.BUMP);
        }
        else if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) sound(friend.city(key == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1, n) ? Sound.MOVE : Sound.BUMP);
        else if (key != KeyEvent.KEYCODE_VOLUME_UP && key != KeyEvent.KEYCODE_VOLUME_DOWN) sound(Sound.BUMP);
        invalidate();
    }
    private void gazeEarth(long n) {
        freezeTraveler(n);
        thrustAt = -1L; comet.setBooster(0f, 0f, false); aimKeys = 0; friend.world(n);
        if (sound != null) {
            sound.prime(getContext(), "friend_world");
            final boolean quiet = sky.sunHeight < 0;
            postDelayed(new Runnable() { @Override public void run() {
                if (sound != null && friend.on() && friend.word > 0) sound.baked(getContext(), "friend_world", quiet, 1f);
            } }, 300L);
        }
        invalidate();
    }
    private static final int[] CLUE_STEP = {0, 2, 4, 7, 9};
    private boolean starry() { return sky.sunOn(viewNow()) < -6f; }
    /** The way into stargazing, shown where OK acts (Laurie, 19 Dec 2026: "something a bit more magical and a bit more visual"): the ring on the hidden
     *  sun wakes into a slow-breathing star, small stars drift up out of it, and its words sit under it. */
    /** The way into stargazing (Laurie, 19 Dec 2026): the plain white ring on the set sun, and now and then, every 7 s while the big sky is open
     *  at night, one soft swell of light and a few sparks out of it, then stillness again. No rainbow ("not nice at all"), no words. */
    private void starClue(Canvas g, long n, float cx, float cy, float m) {
        if (!skyOpen || person >= 0 || friend.on() || !starry()) return;
        float a = soft((m - 0.6f) / 0.4f);
        if (a <= 0f) { invalidate(); return; }
        long since = n - openAt - 1600L; if (since < 0L) { postInvalidateDelayed(-since); return; }
        long ph = since % CLUE_EVERY;
        if (ph < CLUE_LEN) {
            float u = ph / (float) CLUE_LEN, sw = (float) Math.sin(Math.PI * Math.min(1f, u / 0.7f)), r0 = 12f + 3f * m;
            fill.setColor(0xFFFFF4DC); fill.setAlpha(Math.round(60f * sw * a)); g.drawCircle(cx, cy, r0 + 34f * bez(0.3f, 0f, 0.2f, 1f, Math.min(1f, u / 0.7f)), fill);
            stroke.setColor(0xFFFFF4DC); stroke.setStrokeWidth(2.5f); stroke.setAlpha(Math.round(200f * sw * a)); g.drawCircle(cx, cy, r0 + 6f * sw, stroke);
            for (int k = 0; k < 7; k++) {      // sparks thrown out, slowing, fading
                double ang = Math.toRadians(k * 51.4 + 20 + (since / CLUE_EVERY) * 23 % 360);
                float d = r0 + 10f + 70f * bez(0.15f, 0f, 0.35f, 1f, u) * (0.75f + 0.25f * ((k * 3) % 4) / 3f);
                fill.setAlpha(Math.round(230f * a * (1f - u))); g.drawCircle(cx + d * (float) Math.cos(ang), cy + d * (float) Math.sin(ang), 3f - 1.6f * u, fill);
            }
            fill.setAlpha(255); stroke.setAlpha(255);
            invalidate();
        } else if (hasWindowFocus()) postInvalidateDelayed(CLUE_EVERY - ph);      // still until the next one
    }
    private static final long CLUE_EVERY = 7000L, CLUE_LEN = 1300L;
    /** By day, a still patch of sun on the ground where the fire sits at night (Laurie, 19 Dec 2026). Flat soft bands, no glow on the family. */
    private static final boolean SUN_PATCH = false;      // off (Laurie, 19 Dec 2026: the pool of light beneath them, "we don't need that at all")
    private void sunPatch(Canvas g, float m) {
        float a = soft((m - 0.6f) / 0.4f) * soft((sky.sunOn(viewNow()) + 1f) / 6f);
        if (a <= 0.01f) return;
        int c = blend(airInk, 0xFFFFF1D6, 0.4f);
        fill.setColor(c);
        float[] w = {980f, 720f, 470f}, h = {120f, 86f, 56f}, al = {16f, 18f, 22f};
        for (int k = 0; k < 3; k++) { fill.setAlpha(Math.round(al[k] * a)); box.set(960f - w[k] / 2f, 1062f - h[k] / 2f, 960f + w[k] / 2f, 1062f + h[k] / 2f); g.drawOval(box, fill); }
        fill.setAlpha(255);
    }
    private boolean gazed; private float gzOX = WCX, gzOY = WCY + 270f;
    private void gaze(long n) {
        gazed = true;
        android.graphics.RectF bounds = new android.graphics.RectF();
        egg.computeBounds(bounds, true);
        gzOX = bounds.centerX(); gzOY = bounds.centerY();
        comet.home(gzOX, gzOY);
        if (!cometSpeedInitialized) { comet.setSpeed(Comet.DEFAULT_SPEED); cometSpeedInitialized = true; }
        gazeFit = 1.3f;
        gazeFramed = true; gazeScale = 1f; gazeTranslateX = gazeTranslateY = 0f;
        gazeCamX = gzOX; gazeCamY = gzOY;
        final boolean quiet = sky.sunHeight < 0;
        friend.prepare(getContext()); friend.startGaze(n); idleWho = -1; gzSel = Celestial.SUN; lastAimBody = Celestial.SUN; activeTarget = namedTarget = -1;
        comet.launchSunOrbit(220f); flyOn = true; gzRang = true; pendingBody = -1; aimReturnAt = n;
        thrustAt = -1L; flightOriginX = gzOX; flightOriginY = gzOY; gazeMessage = "";
        java.util.Arrays.fill(cardBody, -1);
        cometAt = captureAt = gzAt = n; automaticFlight = false;
        aimX = 0f; aimY = -1f; aimKeys = aimTurn = aimTurnKey = 0; aimAt = n; padAim = false; padThrust = 0f;
        if (sound != null) sound.prime(getContext(), "friend_world");
        postDelayed(new Runnable() { @Override public void run() { if (sound != null && friend.on()) sound.riser(quiet); } }, 200L);
        invalidate();
    }
    // What can be hopped to while stargazing: the eleven named stars, the Pole Star, the five planets, and six more that make the shapes
    // (Laurie, 19 Dec 2026: "make the constellations a bit clearer"). Where each is on the star wheel, before the push in.
    private static final int GZ = Celestial.COUNT;      // 23: the moon
    private static int gzOf(int star) { return Celestial.bodyForStar(star); }
    private static int starOf(int gz) { return Celestial.starIndex(gz); }
    private final float[] gzX = new float[GZ], gzY = new float[GZ];
    private final float[] gzAlt = new float[GZ];
    private final boolean[] gzOn = new boolean[GZ], gzUp = new boolean[GZ];
    private final SkyLabels skyLabels = new SkyLabels();
    private final SkyLabels.Candidate[] skyLabelCandidates = makeSkyLabelCandidates();
    private static SkyLabels.Candidate[] makeSkyLabelCandidates() {
        SkyLabels.Candidate[] candidates = new SkyLabels.Candidate[GZ + 1 + FIG_NAME.length];
        for (int body = 0; body <= GZ; body++)
            candidates[body] = new SkyLabels.Candidate("body-" + body, Celestial.name(body));
        for (int i = 0; i < FIG_NAME.length; i++)
            candidates[GZ + 1 + i] = new SkyLabels.Candidate("figure-" + i, FIG_NAME[i]);
        return candidates;
    }
    private int gzSel = -1;
    private int activeTarget = -1;
    private int namedTarget = -1;
    private int lastAimBody = -1;
    private float flightOriginX = WCX, flightOriginY = WCY, aimX, aimY = -1f;
    private long thrustAt = -1L, gazeMessageAt, aimAt, aimReturnAt, cometAt, captureAt;
    private int aimKeys, aimTurn, aimTurnKey;
    // The controller's left stick in stargazing: past PAD_AIM it points the comet, past PAD_THRUST it also pushes, harder the further it goes.
    private boolean padAim; private float padThrust; private long padThrustAt;
    private static final float PAD_AIM = 0.25f, PAD_THRUST = 0.5f;
    private boolean gazeFramed, automaticFlight;
    private float gazeFit = 1f, gazeScale = 1f, gazeTranslateX, gazeTranslateY;
    private float gazeCamX, gazeCamY;
    private float gazeSunX, gazeSunY;
    private int pendingBody = -1;
    private String gazeMessage = "";
    private final float[] flightPoint = new float[2], aimVector = new float[2];
    private final Comet comet = new Comet();
    private boolean cometSpeedInitialized;
    private String cometPaceLabel = "Comet · 35%";
    private static final int[] FLIGHT_RAINBOW = {0xFFFF5D65, 0xFFFFB84A, 0xFFFFE76A, 0xFF72E6A2, 0xFF70C8FF, 0xFFC99BFF};
    private final Paint spaceSunRays = new Paint(Paint.ANTI_ALIAS_FLAG);
    {
        android.graphics.RadialGradient rays = new android.graphics.RadialGradient(0f, 0f, 1f,
                new int[] {0x32FFD69D, 0x1BDFAB8B, 0x0C9B9BC0, 0x009B9BC0},
                new float[] {0f, 0.35f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        android.graphics.Matrix rayShape = new android.graphics.Matrix();
        rayShape.setScale(1500f, 310f); rayShape.postTranslate(400f, 0f);
        rays.setLocalMatrix(rayShape);
        spaceSunRays.setShader(rays);
    }
    private static final long AIM_RETURN_DELAY = 500L;
    private static final float AIM_RETURN_SPEED = 0.7f;

    private static int aimBit(int key) {
        return key == KeyEvent.KEYCODE_DPAD_LEFT ? 1 : key == KeyEvent.KEYCODE_DPAD_RIGHT ? 2
                : key == KeyEvent.KEYCODE_DPAD_UP ? 4 : key == KeyEvent.KEYCODE_DPAD_DOWN ? 8 : 0;
    }

    private void aimUpdate(long n) {
        if (aimAt <= 0L || aimKeys == 0 || aimTurn == 0) { aimAt = n; return; }
        aimVector[0] = aimX; aimVector[1] = aimY;
        Starflight.turn(aimVector, aimTurn, Math.max(0L, n - aimAt));
        aimX = aimVector[0]; aimY = aimVector[1];
        aimAt = n;
    }

    private void aimSetTurn(int bit) {
        int dx = bit == 1 ? -1 : bit == 2 ? 1 : 0, dy = bit == 4 ? -1 : bit == 8 ? 1 : 0;
        aimTurnKey = bit;
        aimTurn = bit == 0 ? 0 : Starflight.turnDirection(aimX, aimY, dx, dy);
    }

    private boolean aimReturn(long n) {
        if (aimKeys != 0 || thrustAt >= 0L || padAim || lastAimBody < 0
                || lastAimBody > GZ) {
            aimReturnAt = n;
            return false;
        }
        if (n - aimAt < AIM_RETURN_DELAY || aimReturnAt <= 0L) {
            aimReturnAt = n;
            return false;
        }
        long elapsed = Math.min(50L, Math.max(0L, n - aimReturnAt));
        aimReturnAt = n;
        travelerAt(n);
        aimVector[0] = aimX; aimVector[1] = aimY;
        boolean turning = Starflight.turnToward(aimVector, gzBodyX(lastAimBody) - hx, gzBodyY(lastAimBody) - hy,
                elapsed, AIM_RETURN_SPEED);
        aimX = aimVector[0]; aimY = aimVector[1];
        return turning;
    }

    private void aimDown(int key, long n) {
        aimUpdate(n);
        int bit = aimBit(key);
        if ((aimKeys & bit) == 0) {
            aimKeys |= bit;
            aimSetTurn(bit);
            aimAt = n - 90L;
            aimReturnAt = n;
            aimUpdate(n);
        }
    }

    /** The lit body the aim points at, within about 35 degrees; if none, the nearest. The Sun always counts, so there is always a way back. */
    private int aimedBody(long n) {
        travelerAt(n);
        int best = -1, near = -1;
        float bestCos = 0.82f, nearest = Float.MAX_VALUE;
        for (int body = 0; body <= GZ; body++) {
            if (body != Celestial.SUN && (!gzOn[body] || !gzUp[body]
                    || Float.isNaN(gzAlt[body]) || Float.isInfinite(gzAlt[body]))) continue;
            float dx = gzBodyX(body) - hx, dy = gzBodyY(body) - hy, d = (float) Math.hypot(dx, dy);
            if (Float.isNaN(d) || Float.isInfinite(d) || d < 60f) continue;      // not the one it is already at
            if (d < nearest) { nearest = d; near = body; }
            float cos = (dx * aimX + dy * aimY) / d;
            if (cos > bestCos) { bestCos = cos; best = body; }
        }
        return best >= 0 ? best : near;
    }

    private void freezeTraveler(long n) {
        advanceFlight(n);
        thrustAt = -1L;
        comet.setBooster(0f, 0f, false);
        travelerAt(n); flightOriginX = hx; flightOriginY = hy; flyOn = false; gzSel = -1; activeTarget = namedTarget = -1;
    }

    private float gzBodyX(int body) { return body == Celestial.SUN ? gzOX : gzX[body]; }
    private float gzBodyY(int body) { return body == Celestial.SUN ? gzOY : gzY[body]; }

    private void launchFlight(int target, long n) {
        if (target < 0 || target > GZ) throw new IllegalArgumentException("invalid flight target " + target);
        namedTarget = target;
        if (flyOn && comet.isBound() && comet.bound == target) {
            activeTarget = target;
            lastAimBody = target;
            captureAt = n;
            gzRang = false;
            pushCard(target, n);
            return;
        }
        advanceFlight(n);
        travelerAt(n);
        float sx = hx, sy = hy, dx = gzBodyX(target) - sx, dy = gzBodyY(target) - sy;
        float distance = (float) Math.hypot(dx, dy);
        float oldVx = flyOn ? comet.vx : 0f, oldVy = flyOn ? comet.vy : 0f;
        if (target == Celestial.SUN) Comet.sunTargetVelocity(dx, dy, aimVector);
        else Comet.targetVelocity(dx, dy, oldVx, oldVy, aimVector);
        comet.launchTarget(sx, sy, oldVx, oldVy, aimVector[0], aimVector[1], target, distance);
        activeTarget = target;
        cometAt = gzAt = n; captureAt = 0L; gzSel = -1;
        lastAimBody = target;
        thrustAt = -1L; comet.setBooster(0f, 0f, false);
        flyOn = true; automaticFlight = false; gzRang = false; gazeMessage = "";
    }

    private void pendingFlight(long n) {
        if (pendingBody < 0) return;
        int body = pendingBody; pendingBody = -1;
        if (body < 0 || body > GZ) {
            gazeMessage = "That celestial body has no mapped direction";
            gazeMessageAt = n;
            invalidate();
            return;
        }
        float x = gzBodyX(body), y = gzBodyY(body);
        if (body != Celestial.SUN && (Float.isNaN(gzAlt[body]) || Float.isInfinite(gzAlt[body])
                || Float.isNaN(x) || Float.isInfinite(x) || Float.isNaN(y) || Float.isInfinite(y))) {
            gazeMessage = gzName(body) + " has no mapped direction tonight";
            gazeMessageAt = n;
            return;
        }
        launchFlight(body, n);
    }

    private static final int[] PENTA = {0, 2, 4, 7, 9, 12, 14};
    private boolean gzRang = true;
    private long gzAt; private boolean flyOn; private float hx, hy;
    private boolean flying(long n) { return flyOn && !comet.isBound(); }
    private boolean orbiting(long n) { return flyOn && comet.isBound(); }
    private void advanceFlight(long n) {
        if (!flyOn) return;
        comet.setBooster(aimX, aimY, thrustAt >= 0L ? 1f : padAim ? padThrust * Comet.MAX_BOOST_POWER : 0f);
        comet.advance(Math.max(0L, n - cometAt), gzX, gzY, gzUp);
        cometAt = n;
        int selected = comet.bound == Comet.SUN ? Celestial.SUN : comet.bound;
        if (gzSel != selected) {
            gzSel = selected; captureAt = n; gzRang = false;
            if (gzSel >= 0 && (gzSel != Celestial.SUN || gzSel == namedTarget)) pushCard(gzSel, n);
            if (gzSel >= 0) {
                lastAimBody = gzSel;
                activeTarget = gzSel;
            } else activeTarget = -1;
        }
    }
    private void travelerAt(long n) {
        if (flyOn) { hx = comet.x; hy = comet.y; }
        else { hx = flightOriginX; hy = flightOriginY; }
    }
    private float cpx, cpy;
    /** A point of the star wheel to the screen, through its current framing. */
    private void camPt(float x, float y, float zz) {
        if (gazeFramed && friend.on()) {
            cpx = gazeTranslateX + gazeScale * x; cpy = gazeTranslateY + gazeScale * y;
        } else {
            cpx = WCX + (x - WCX) * zz; cpy = WCY + 120f + (y - WCY - 120f) * zz;
        }
    }
    private boolean skyVisible(float x, float y) {
        if (friend.gazing() && gazeFramed) {
            x = gazeTranslateX + gazeScale * x; y = gazeTranslateY + gazeScale * y;
        }
        return x >= -30f && x <= 1950f && y >= -30f && y <= 1110f;
    }
    private void gazeDust(Canvas g, long n, float dark) {
        float left = -gazeTranslateX / gazeScale, top = -gazeTranslateY / gazeScale;
        int firstX = (int) Math.floor(left / 400f) - 1, firstY = (int) Math.floor(top / 400f) - 1;
        int cols = (int) Math.ceil(1920f / (400f * gazeScale)) + 3;
        int rows = (int) Math.ceil(1080f / (400f * gazeScale)) + 3;
        fill.setColor(0xFFDCE8FF);
        for (int iy = firstY; iy < firstY + rows; iy++) for (int ix = firstX; ix < firstX + cols; ix++) {
            for (int k = 0; k < 10; k++) {
                int hash = ix * 73856093 ^ iy * 19349663 ^ k * 83492791;
                hash ^= hash >>> 13; hash *= 1274126177; hash ^= hash >>> 16;
                float x = ix * 400f + (hash & 1023) * (400f / 1024f);
                float y = iy * 400f + ((hash >>> 10) & 1023) * (400f / 1024f);
                float wink = 0.5f + 0.5f * (float) Math.sin(n * 0.001f * (0.7f + (hash & 7) * 0.08f) + (hash & 255));
                fill.setAlpha(Math.round(dark * (40f + 95f * wink)));
                g.drawCircle(x, y, (hash & 8) == 0 ? 1.9f : 1.2f, fill);
            }
        }
        fill.setAlpha(255);
    }
    private static String gzName(int i) { return Celestial.name(i); }
    private String gzLore(int i) { return i == 23 ? Math.round(100f * sky.litAt(viewNow())) + "% lit" : i >= 12 && i < 17 ? i == 13 ? "a planet  ·  the brightest thing in the sky after the moon" : "a planet  ·  planets shine steady; stars twinkle" : Celestial.lore(i); }
    // The shape the chosen star belongs to draws itself out from it after the landing.
    private static final int[] FIG_AT = {0, 16, 30, 38, 46, 52, 60};
    private static final String[] FIG_NAME = {"Orion, the hunter", "the Plough", "Cassiopeia", "the Swan", "the Twins", "the Lion"};
    private final int[] figD = new int[Stars.N]; private int figFor = -2, figG = -1, figMax; private float figX, figY, figLow;
    private static final float FIG_SEG = 340f;
    /** Which joined shape a body's star belongs to, or -1. */
    private int figOf(int body) { int st = body >= 0 ? starOf(body) : -1; if (st >= 0) for (int k = 0; k < Stars.LINE.length; k++) if (Stars.LINE[k] == st) for (int f = 0; f < 6; f++) if (k >= FIG_AT[f] && k < FIG_AT[f + 1]) return f; return -1; }
    private void figureFind() {
        figFor = gzSel; figG = -1; figMax = 0; java.util.Arrays.fill(figD, -1);
        int st = gzSel >= 0 ? starOf(gzSel) : -1; if (st < 0) return;
        for (int k = 0; k < Stars.LINE.length && figG < 0; k++) if (Stars.LINE[k] == st) for (int f = 0; f < 6; f++) if (k >= FIG_AT[f] && k < FIG_AT[f + 1]) figG = f;
        if (figG < 0) return;
        figD[st] = 0; figMax = 0;
        for (boolean more = true; more; ) { more = false;      // how many lines out from the chosen star each star is
            for (int k = FIG_AT[figG]; k < FIG_AT[figG + 1]; k += 2) { int a = Stars.LINE[k], b = Stars.LINE[k + 1];
                if (figD[a] >= 0 && figD[b] < 0) { figD[b] = figD[a] + 1; more = true; } else if (figD[b] >= 0 && figD[a] < 0) { figD[a] = figD[b] + 1; more = true; }
                figMax = Math.max(figMax, Math.max(figD[a], figD[b])); } }
    }
    private void figureDraw(Canvas g, long n, float dark) {
        if (figFor != gzSel) figureFind();
        if (figG < 0 || gzSel < 0 || flying(n)) return;
        float t = n - captureAt - 250f;
        if (t <= 0f) return;
        stroke.setColor(0xFFEEF1F6); stroke.setStrokeWidth(2.8f); stroke.setStrokeCap(Paint.Cap.ROUND);
        float sx = 0f, sy = 0f, low = -1e9f; int c = 0;
        for (int k = FIG_AT[figG]; k < FIG_AT[figG + 1]; k += 2) {
            int a = Stars.LINE[k], b = Stars.LINE[k + 1]; if (figD[a] > figD[b]) { int q = a; a = b; b = q; }
            float u = soft((t - figD[a] * FIG_SEG * 0.8f) / FIG_SEG);      // outward from the chosen star, each line overlapping the last a little
            sx += spx[a] + spx[b]; sy += spy[a] + spy[b]; c += 2; low = Math.max(low, Math.max(spy[a], spy[b]));
            if (u <= 0f) continue;
            stroke.setAlpha(Math.round(210f * dark * u));
            g.drawLine(spx[a], spy[a], spx[a] + (spx[b] - spx[a]) * u, spy[a] + (spy[b] - spy[a]) * u, stroke);
        }
        figX = sx / c; figY = sy / c; figLow = low;
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
    }
    /** The original four arrows introduce the controls, then leave the sky still. */
    private void gazeStart(Canvas g, long n, float zz, float in) {
        travelerAt(n); camPt(hx, hy, zz); float x = cpx, y = cpy, t = n - friend.at - 2300f;
        stroke.setColor(0xFFEEF1F6);
        float gone = 1f - soft((t - 2700f) / 500f);
        if (t > 0f && gone > 0f) {
            stroke.setStrokeWidth(4f); stroke.setStrokeCap(Paint.Cap.ROUND);
            for (int k = 0; k < 4; k++) {
                float u = unit((t - k * 230f) / 340f); if (u <= 0f) continue;
                float pop = u < 1f ? 1f + 0.18f * (float) Math.sin(Math.PI * u) * (1f - u) * 2f : 1f;
                float d = 44f + 20f * bez(0.3f, 0f, 0.2f, 1f, u), s = 14f * pop * Math.min(1f, u * 2f);
                double a = Math.toRadians(-90 + 90 * k); float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
                float px = x + dx * d, py = y + dy * d;
                stroke.setAlpha(Math.round(235f * in * gone * Math.min(1f, u * 2f)));
                g.drawLine(px - dx * s * 0.5f - dy * s, py - dy * s * 0.5f + dx * s, px + dx * s * 0.5f, py + dy * s * 0.5f, stroke);
                g.drawLine(px - dx * s * 0.5f + dy * s, py - dy * s * 0.5f - dx * s, px + dx * s * 0.5f, py + dy * s * 0.5f, stroke);
            }
            stroke.setStrokeCap(Paint.Cap.BUTT);
        }
        stroke.setAlpha(255);
        if (t < 3300f || in < 1f) invalidate();
    }

    private void flightControls(Canvas g, long n, float zz, float in) {
        travelerAt(n); camPt(hx, hy, zz); float x = cpx, y = cpy;
        float ax = x + aimX * 45f, ay = y + aimY * 45f;
        float markerRadius = 24f;
        if (aimKeys != 0 || thrustAt >= 0L || padAim) {
            stroke.setColor(0xFFF6F8FF); stroke.setStrokeWidth(4f);
            stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setAlpha(Math.round(235f * in));
            g.drawLine(ax - aimX * 13f - aimY * 9f, ay - aimY * 13f + aimX * 9f, ax, ay, stroke);
            g.drawLine(ax - aimX * 13f + aimY * 9f, ay - aimY * 13f - aimX * 9f, ax, ay, stroke);
            stroke.setStrokeCap(Paint.Cap.BUTT);
        }
        if (thrustAt >= 0L || padAim && padThrust > 0f) {
            long held = Math.max(0L, n - (thrustAt >= 0L ? thrustAt : padThrustAt));
            float pulse = 0.78f + 0.22f * (float) Math.sin(held * 0.018f);
            float length = 22f + Math.min(24f, held * 0.018f);
            markerRadius = 38f;
            stroke.setStrokeCap(Paint.Cap.ROUND);
            for (int k = 0; k < 3; k++) {
                stroke.setColor(FLIGHT_RAINBOW[(k + (int) (held / 160L)) % FLIGHT_RAINBOW.length]);
                stroke.setStrokeWidth(3.2f - k * 0.6f);
                stroke.setAlpha(Math.round((125f - k * 25f) * pulse * in));
                float tail = length + k * 7f;
                g.drawLine(x - aimX * tail - aimY * (k - 1) * 3f, y - aimY * tail + aimX * (k - 1) * 3f,
                        x - aimX * (tail + 10f) - aimY * (k - 1) * 5f,
                        y - aimY * (tail + 10f) + aimX * (k - 1) * 5f, stroke);
            }
            stroke.setStrokeCap(Paint.Cap.BUTT);
            stroke.setAlpha(255);
            want(0L);
        }
        stroke.setAlpha(255);
        // Every name used to vanish for 10 s while a named star showed its big name (Laurie: flicker "destroys the illusion").
        // Now only that one star's small name gives way to its big one; the rest of the sky keeps its names.
        drawSkyLabels(g, n, zz, x, y, ax, ay, markerRadius);
        if (gazeMessage.length() > 0) {
            float fade = 1f - soft((n - gazeMessageAt - 6200f) / 1000f);
            if (fade > 0f) {
                note.setTextAlign(Paint.Align.CENTER); note.setTextSize(31f); note.setColor(0xFFEEF1F6);
                note.setAlpha(Math.round(235f * in * fade)); g.drawText(gazeMessage, 960f, 954f, note);
                note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
                if (fade < 1f) invalidate(); else want(Math.max(1L, gazeMessageAt + 6200L - n));
            } else gazeMessage = "";
        }
        if (STUDIO_COMET) { studioStrip(g, n, zz, in); return; }
        boolean earthReturn = friend.gazing() && flyOn;
        float earthHint = earthReturn ? 1f
                : soft((n - friend.at - 2700f) / 500f) * (1f - soft((n - friend.at - 8500f) / 700f));
        if (earthHint > 0f) {
            note.setTextAlign(Paint.Align.CENTER); note.setTextSize(28f); note.setColor(0xFFEEF1F6);
            note.setAlpha(Math.round(180f * in * earthHint)); g.drawText("Menu  ·  Earth", 960f, 1024f, note);
            note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
            if (earthReturn) drawEarthArrow(g, x, y, zz, in);
        }
        note.setTextSize(26f); note.setColor(theme.inkMuted); note.setAlpha(Math.round(225f * in));      // was 24 px at 185: under the 26 px floor
        note.setTextAlign(Paint.Align.LEFT); g.drawText("REW  ·  slower", 112f, 1012f, note);
        note.setTextAlign(Paint.Align.CENTER); g.drawText(cometPaceLabel, 960f, 986f, note);
        note.setTextAlign(Paint.Align.RIGHT); g.drawText("faster  ·  FF", 1808f, 1012f, note);
        stroke.setColor(theme.inkMuted); stroke.setAlpha(Math.round(185f * in));
        stroke.setStrokeWidth(2.5f); stroke.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 2; i++) {
            float left = 78f + i * 12f, right = 1822f + i * 12f;
            g.drawLine(left + 5f, 995f, left, 1002f, stroke);
            g.drawLine(left, 1002f, left + 5f, 1009f, stroke);
            g.drawLine(right, 995f, right + 5f, 1002f, stroke);
            g.drawLine(right + 5f, 1002f, right, 1009f, stroke);
        }
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
        note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
    }

    // The studio's answers of 21 Dec 2026 (design/from-design-chat/2026-12-21-stargazing-and-small-text.md): a flat comet whose tail
    // length is its speed, no words in the strip, and a sign at the screen's edge for the Earth when it is out of view.
    // false brings back the rainbow comet and the worded strip.
    private static final boolean STUDIO_COMET = true;      // the wordless strip and the Earth's sign (Laurie: "Keep it wordless")
    private static final boolean STUDIO_COMET_BODY = false;      // the studio's flat comet in the sky; false is the wispy rainbow one
    private static final int COMET_HEAD = 0xFFFFF7E0, COMET_GLOW = 0xFFFFEDB8, COMET_TAIL = 0xFF5BEA4B, SIGN_INK = 0xFFEEF1F6;
    private static final float[] TAIL_ALPHA = {0.75f, 0.50f, 0.32f, 0.18f};
    private static final float[] GLOW_R = {48f, 32f, 20f}, GLOW_A = {0.06f, 0.043f, 0.089f};      // stacked discs: 6 %, 10 %, 18 % where they overlap
    private final android.graphics.Path cometTail = new android.graphics.Path();
    private long releaseAt = -1L, paceAt = -100000L;
    private float signX = Float.NaN, signY;

    /** The comet, pointing along (ux, uy). scale 1 in the sky (head 24 px across, tail 60 to 200 px), smaller for its copy in the strip. */
    private void cometGlyph(Canvas g, float x, float y, float ux, float uy, float pace, float scale, float alpha) {
        float length = (60f + 140f * Math.max(0f, Math.min(1f, pace / Comet.MAX_SPEED))) * scale, half = 14f * scale;
        fill.setColor(COMET_TAIL);
        for (int k = 0; k < 4; k++) {
            float a = k / 4f, b = (k + 1) / 4f, wa = half * (1f - a), wb = half * (1f - b);
            float ax = x - ux * length * a, ay = y - uy * length * a, bx = x - ux * length * b, by = y - uy * length * b;
            cometTail.rewind();
            cometTail.moveTo(ax - uy * wa, ay + ux * wa); cometTail.lineTo(ax + uy * wa, ay - ux * wa);
            cometTail.lineTo(bx + uy * wb, by - ux * wb); cometTail.lineTo(bx - uy * wb, by + ux * wb); cometTail.close();
            fill.setAlpha(Math.round(255f * TAIL_ALPHA[k] * alpha)); g.drawPath(cometTail, fill);
        }
        fill.setColor(COMET_GLOW);
        for (int k = 0; k < 3; k++) { fill.setAlpha(Math.round(255f * GLOW_A[k] * alpha)); g.drawCircle(x, y, GLOW_R[k] * scale, fill); }
        fill.setColor(COMET_HEAD); fill.setAlpha(Math.round(255f * alpha)); g.drawCircle(x, y, 12f * scale, fill);
        fill.setAlpha(255);
    }

    /** No words: the comet's copy with its tail at the current speed, between the remote's two pairs of chevrons, for 4 s after the speed
     *  changes or the comet is let go, then gone. The Earth's edge sign takes the place of "Menu · Earth". */
    private void studioStrip(Canvas g, long n, float zz, float in) {
        signX = Float.NaN;
        if (EARTH_MARKER && friend.gazing() && flyOn) earthSign(g, zz, in);
        float show = 1f - soft((n - paceAt - 4000f) / 600f);
        if (show <= 0f) return;
        float a = in * show;
        // the Earth's sign slides along the edge; when it is at the bottom middle the strip sits above it
        float y = signX == signX && signY > 900f && Math.abs(signX - 960f) < 330f ? 880f : 1000f;
        if (STUDIO_COMET_BODY) cometGlyph(g, 1030f, y, 1f, 0f, comet.speed(), 0.75f, a);
        else {
            float pace = Math.max(0f, Math.min(1f, comet.speed() / Comet.MAX_SPEED)), length = 36f + 150f * pace;
            int phase = (int) (((n - gzAt) / 110L) % FLIGHT_RAINBOW.length);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            for (int k = 0; k < 12; k++) {
                float x0 = 1040f - length * k / 12f, x1 = 1040f - length * (k + 1) / 12f;
                stroke.setColor(FLIGHT_RAINBOW[(k / 3 + phase) % FLIGHT_RAINBOW.length]);
                stroke.setStrokeWidth(Math.max(0.9f, 5.5f - k * 0.38f));
                stroke.setAlpha(Math.round(205f * a * (1f - k / 13f)));
                g.drawLine(x0, y, x1, y, stroke);
            }
            fill.setColor(FLIGHT_RAINBOW[phase]); fill.setAlpha(Math.round(38f * a)); g.drawCircle(1040f, y, 18f, fill);
            fill.setColor(0xFFFFF5D9); fill.setAlpha(Math.round(235f * a)); g.drawCircle(1040f, y, 4.5f, fill); fill.setAlpha(255);
        }
        stroke.setColor(SIGN_INK); stroke.setStrokeWidth(5f); stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setAlpha(Math.round(255f * 0.7f * a));
        for (int i = 0; i < 2; i++) {
            float l = 780f + i * 24f, r = 1116f + i * 24f;
            g.drawLine(l + 9f, y - 18f, l - 9f, y, stroke); g.drawLine(l - 9f, y, l + 9f, y + 18f, stroke);
            g.drawLine(r - 9f, y - 18f, r + 9f, y, stroke); g.drawLine(r + 9f, y, r - 9f, y + 18f, stroke);
        }
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
    }

    /** The Earth when it is out of view: a small copy 40 px in from the edge on the true line from the screen's centre, a chevron
     *  pointing out, three dots filled by how far (under one screen, one to three, further) and the word for it. Nothing is guessed:
     *  the line and the distance are the comet's real ones. */
    // Laurie, 22 Dec 2026, wants "the weird blue and green circle in the middle ... gone". false: neither the disc nor its edge
    // sign is drawn; Menu and the word "earth" still fly home. Left true until he has seen specs/qa-earth-marker/.
    static final boolean EARTH_MARKER = false;
    private void earthSign(Canvas g, float zz, float alpha) {
        camPt(gzOX, gzOY, zz);
        float ex = cpx, ey = cpy;
        if (ex >= 0f && ex <= 1920f && ey >= 0f && ey <= 1080f) {      // in view: the Earth itself, the same small disc, where it really is
            fill.setColor(0xFF3D7BE0); fill.setAlpha(Math.round(255f * alpha)); g.drawCircle(ex, ey, 16f, fill);
            fill.setColor(COMET_TAIL); fill.setAlpha(Math.round(255f * alpha)); g.drawCircle(ex - 4f, ey - 3f, 6f, fill);
            fill.setAlpha(255);
            return;
        }
        float dx = ex - 960f, dy = ey - 540f, d = (float) Math.hypot(dx, dy);
        if (Float.isNaN(d) || Float.isInfinite(d) || d < 1f) return;
        float ux = dx / d, uy = dy / d;
        float reach = Math.min(Math.abs(ux) > 1e-4f ? 920f / Math.abs(ux) : Float.MAX_VALUE, Math.abs(uy) > 1e-4f ? 500f / Math.abs(uy) : Float.MAX_VALUE);
        float px = 960f + ux * reach, py = 540f + uy * reach;
        signX = px; signY = py;
        int a = Math.round(255f * alpha), far = d < 1920f ? 1 : d < 5760f ? 2 : 3;
        fill.setColor(0xFF3D7BE0); fill.setAlpha(a); g.drawCircle(px, py, 16f, fill);
        fill.setColor(COMET_TAIL); fill.setAlpha(a); g.drawCircle(px - 4f, py - 3f, 6f, fill);
        stroke.setColor(SIGN_INK); stroke.setStrokeWidth(5f); stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setAlpha(a);
        float tx = px + ux * 36f, ty = py + uy * 36f;
        g.drawLine(tx, ty, tx - ux * 12f - uy * 18f, ty - uy * 12f + ux * 18f, stroke);
        g.drawLine(tx, ty, tx - ux * 12f + uy * 18f, ty - uy * 12f - ux * 18f, stroke);
        stroke.setStrokeWidth(2f);
        fill.setColor(SIGN_INK);
        for (int i = 0; i < 3; i++) {
            float qx = px - ux * (38f + i * 24f), qy = py - uy * (38f + i * 24f);
            if (i < far) { fill.setAlpha(a); g.drawCircle(qx, qy, 6f, fill); }
            else g.drawCircle(qx, qy, 5f, stroke);
        }
        note.setTextSize(32f); note.setColor(SIGN_INK); note.setAlpha(a); note.setTextAlign(Paint.Align.CENTER);
        g.drawText(far == 1 ? "near" : far == 2 ? "far" : "very far", px - ux * 134f, py - uy * 134f + 11f, note);
        note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
        fill.setAlpha(255); stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
    }

    private void drawEarthArrow(Canvas g, float x, float y, float zz, float alpha) {
        camPt(gzOX, gzOY, zz);
        float dx = cpx - x, dy = cpy - y, distance = (float) Math.hypot(dx, dy);
        if (distance < 220f) return;
        float ux = dx / distance, uy = dy / distance, ax = 848f, ay = 1010f;
        float tx = ax + ux * 14f, ty = ay + uy * 14f;
        stroke.setColor(0xFFD8EAFF); stroke.setStrokeWidth(3f);
        stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setAlpha(Math.round(220f * alpha));
        g.drawLine(ax - ux * 14f, ay - uy * 14f, tx, ty, stroke);
        g.drawLine(tx, ty, tx - ux * 8f - uy * 6f, ty - uy * 8f + ux * 6f, stroke);
        g.drawLine(tx, ty, tx - ux * 8f + uy * 6f, ty - uy * 8f - ux * 6f, stroke);
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
    }

    private void drawSkyLabels(Canvas g, long n, float zz, float x, float y, float ax, float ay, float markerRadius) {
        for (int body = 0; body <= GZ; body++) {
            SkyLabels.Candidate candidate = skyLabelCandidates[body];
            boolean sun = body == Celestial.SUN;
            boolean destination = body == activeTarget && flyOn;
            boolean on = sun ? destination : gzOn[body];
            boolean up = sun || gzUp[body];
            candidate.name = gzName(body);
            float bodyX = gzBodyX(body), bodyY = gzBodyY(body);
            if (destination) {
                camPt(bodyX, bodyY, zz);
                float targetX = cpx, targetY = cpy;
                if (targetX < 90f || targetX > 1830f || targetY < 90f || targetY > 890f) {
                    float dx = targetX - 960f, dy = targetY - 540f;
                    candidate.name = (Math.abs(dx) / 960f > Math.abs(dy) / 540f
                            ? (dx < 0f ? "\u2190 " : "\u2192 ")
                            : (dy < 0f ? "\u2191 " : "\u2193 ")) + gzName(body);
                    targetX = Math.max(90f, Math.min(1830f, targetX));
                    targetY = Math.max(90f, Math.min(890f, targetY));
                }
                candidate.x = targetX;
                candidate.y = targetY;
            } else {
                camPt(bodyX, bodyY, zz);
                candidate.x = cpx;
                candidate.y = cpy;
            }
            if (friend.gazing() && (aimKeys != 0 || flyOn)) {
                float phase = n * 0.0011f + body * 2.399f;
                candidate.x += 0.45f * (float) Math.sin(phase);
                candidate.y += 0.45f * (float) Math.sin(phase * 0.83f + 1.7f);
            }
            candidate.altitude = sun ? 90f : !up && friend.gazing() && on ? 1f : gzAlt[body];
            candidate.visible = (on || destination) && (body < 24 || sun && destination)
                    && !carded(body) && !underCard(candidate.x, candidate.y);
            candidate.pinned = destination;
            candidate.famous = body < 24;
            int star = starOf(body);
            candidate.priority = (body >= 12 && body < 17 ? 0.5f : body == 23 ? 0.5f
                    : body < 12 ? 0.4f : star >= 0 ? (2.5f - Stars.MAG[star]) * 0.03f : 0f)
                    - (!up ? 0.12f : 0f);
        }
        for (int fig = 0; fig < FIG_NAME.length; fig++) {
            SkyLabels.Candidate candidate = skyLabelCandidates[GZ + 1 + fig];
            float sx = 0f, sy = 0f;
            int count = 0;
            for (int k = FIG_AT[fig]; k < FIG_AT[fig + 1]; k++) {
                int star = Stars.LINE[k];
                boolean seen = false;
                for (int previous = FIG_AT[fig]; previous < k; previous++)
                    if (Stars.LINE[previous] == star) { seen = true; break; }
                if (seen) continue;
                if (spu[star] <= 0.6f || !skyVisible(spx[star], spy[star])) continue;
                sx += spx[star]; sy += spy[star]; count++;
            }
            if (count > 0) camPt(sx / count, sy / count, zz);
            candidate.x = count > 0 ? cpx : 0f;
            candidate.y = count > 0 ? cpy : 0f;
            candidate.altitude = 1f; candidate.visible = count >= 2 && !underCard(candidate.x, candidate.y) && !(CardPlace.AVOID && nearCard(candidate.x, candidate.y, 280f, 60f))
                    && !(CardPlace.AVOID && fig == figG && figFor == gzSel && gzSel >= 0);      // its name is already under it in big letters; the small one sat under the card's words once the card moved off the shape
            candidate.famous = true; candidate.priority = 0.5f; candidate.pinned = false;
        }
        float pad = markerRadius + 10f;
        skyLabels.draw(g, skyLabelCandidates, skyLabelCandidates.length, 1920f, 980f, x, y, aimX, aimY,
                Math.min(x, ax) - pad, Math.min(y, ay) - pad,
                Math.max(x, ax) + pad, Math.max(y, ay) + pad, n);
        long delay = skyLabels.nextFrameDelay();
        if (delay >= 0L) want(delay);
    }

    private void travelerRing(Canvas g, long n, float zz) {
        if (!flyOn) return;
        float u = Math.max(0f, Math.min(1f, (zz - 1f) / 0.3f));
        camPt(gazeSunX, gazeSunY, zz); float x0 = cpx, y0 = cpy;
        travelerAt(n); camPt(hx, hy, zz);
        float x = x0 + (cpx - x0) * u, y = y0 + (cpy - y0) * u;
        float r0 = 15f * gazeScale, radius = r0 + (26f - r0) * u;
        if (flyOn) radius += (7f - radius) * soft((n - gzAt) / 400f);
        stroke.setColor(0xFFEEF1F6); stroke.setStrokeWidth(3f - 0.5f * u); stroke.setAlpha(255);
        g.drawCircle(x, y, radius, stroke);
    }

    private void drawFlight(Canvas g, long n, float zz) {
        float u = Math.max(0f, (n - gzAt) / 2400f), fin = soft((n - gzAt) / 100f);
        int colourPhase = (int) (((n - gzAt) / 110L) % FLIGHT_RAINBOW.length);
        travelerAt(n); camPt(hx, hy, zz);
        float headX = cpx, headY = cpy, depth = 1f + (u < 1f ? 0.9f * (float) Math.sin(Math.PI * u) : 0f);
        if (STUDIO_COMET_BODY) {      // off: Laurie, 21 Dec 2026, of the studio's flat green comet: "destroyed the look and feel"
            float v = (float) Math.hypot(comet.vx, comet.vy);
            cometGlyph(g, headX, headY, v > 1f ? comet.vx / v : aimX, v > 1f ? comet.vy / v : aimY, comet.speed(), 1f, fin);
            if (releaseAt >= 0L) {      // let go: one soft ring, 24 to 96 px across in 600 ms, once
                float r = (n - releaseAt) / 600f;
                if (r >= 1f) releaseAt = -1L;
                else {
                    float e = 1f - (1f - r) * (1f - r) * (1f - r);
                    stroke.setColor(COMET_HEAD); stroke.setStrokeWidth(3f); stroke.setAlpha(Math.round(200f * (1f - r) * fin));
                    g.drawCircle(headX, headY, 12f + 36f * e, stroke); stroke.setAlpha(255);
                }
            }
            travelerAt(n);
            want(0L);
            return;
        }
        float previousX = headX, previousY = headY;
        float trailSpeed = Math.min(1f, comet.speed());
        int segments = Math.max(2, Math.round(16f * trailSpeed));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        for (int k = 0; k < segments; k++) {
            comet.trail((k + 1) * 7, flightPoint);
            camPt(flightPoint[0], flightPoint[1], zz); float x0 = cpx, y0 = cpy;
            stroke.setColor(FLIGHT_RAINBOW[(k / 3 + colourPhase) % FLIGHT_RAINBOW.length]);
            stroke.setStrokeWidth(Math.max(0.9f, 5.5f - k * 0.28f) * (0.55f + 0.45f * trailSpeed) * depth);
            stroke.setAlpha(Math.round(205f * fin * (1f - k / (segments + 1f))));
            g.drawLine(x0, y0, previousX, previousY, stroke);
            previousX = x0; previousY = y0;
        }
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
        if (FAMILY_BEADS) drawBeads(g, n, zz, fin);      // over the wisp, behind the head
        fill.setColor(FLIGHT_RAINBOW[colourPhase]);
        fill.setAlpha(Math.round(38f * fin)); g.drawCircle(headX, headY, 20f * depth, fill);
        fill.setColor(0xFFFFF5D9); fill.setAlpha(Math.round(235f * fin)); g.drawCircle(headX, headY, 3.8f * depth, fill); fill.setAlpha(255);
        travelerAt(n);
        want(0L);
    }
    /** The traveler and its destination's label; the words arrive only after capture. */
    private void gazeLabel(Canvas g, long n) {
        if (friend.gazing() && !starry()) { friend.leave(n); invalidate(); }      // never stargazing by day (the glitch Laurie found, 19 Dec 2026)
        if (!friend.gazing()) return;
        float in = soft((n - friend.at - 2100f) / 700f);
        if (FAMILY_LEAP) drawLeap(g, n, friend.zoom(n));
        if (in <= 0f) { invalidate(); return; }
        float zz = friend.zoom(n);
        pendingFlight(n);
        sky.sunPlace(viewNow());
        wheel(0f, sky.az);
        camPt(wx, wy, zz);
        float sx = cpx - 960f, sy = cpy - 540f;
        if (sx * sx + sy * sy < 1f) { sx = 0f; sy = 1f; }
        float edge = Math.min(1150f / Math.max(0.001f, Math.abs(sx)),
                710f / Math.max(0.001f, Math.abs(sy)));
        float rayX = 960f + sx * edge, rayY = 540f + sy * edge;
        float rayAngle = (float) Math.toDegrees(Math.atan2(540f - rayY, 960f - rayX));
        spaceSunRays.setAlpha(Math.round(255f * in));
        g.save(); g.translate(rayX, rayY); g.rotate(rayAngle);
        g.drawOval(-1100f, -310f, 1900f, 310f, spaceSunRays);
        g.rotate(13f);
        g.drawOval(-1100f, -310f, 1900f, 310f, spaceSunRays);
        g.rotate(-26f);
        g.drawOval(-1100f, -310f, 1900f, 310f, spaceSunRays);
        g.restore();
        if (flying(n) || orbiting(n)) drawFlight(g, n, zz);
        drawCards(g, n, zz, in);
        flightControls(g, n, zz, in);
    }

    // Laurie, 21 Dec 2026: "When we orbit something, we're not holding the text on for long enough. I want the text about an
    // orbiting thing to stay on until we've orbited 3 more things, and then they start to disappear." A body's big name used
    // to go after 10 s. Now the last bodies orbited keep theirs; the fourth-newest fades over 1.2 s when a new one arrives.
    private final int[] cardBody = {-1, -1, -1, -1};
    private final long[] cardAt = new long[4], cardGo = new long[4];
    private final int[] cardSide = new int[4], cardUp = new int[4];      // where each sits about its body; 0 = not chosen yet
    private final float[][] cardBox = new float[4][4];                    // left, top, right, bottom as last drawn
    /** A small name whose place is under a big name waits out of sight: one name per patch of sky, never two on top of each other. */
    private boolean underCard(float x, float y) {
        if (CardPlace.AVOID && figNameHalf > 0f && SystemClock.uptimeMillis() - figNameAt < 500L      // the shape's big name, where it was last drawn (it may have stepped clear of a card onto a small label: seen over "Sirius")
                && x > figNameX - figNameHalf - 190f && x < figNameX + figNameHalf + 110f && y > figNameY - 44f - 30f && y < figNameY + 14f + 30f) return true;
        for (int i = 0; i < 4; i++) if (cardBody[i] >= 0 && cardBox[i][2] > cardBox[i][0]
                && x > cardBox[i][0] - 190f && x < cardBox[i][2] + (CardPlace.AVOID ? 190f : 110f) && y > cardBox[i][1] - (CardPlace.AVOID ? 60f : 30f) && y < cardBox[i][3] + (CardPlace.AVOID ? 60f : 30f)) return true;      // AVOID: a small label may be set to the left of its star, so the right side needs the same reach (seen 22 Dec 2026: "Aldebaran" on Alcyone's words)
        return false;
    }
    /** A shape's small name is as wide as a card and may be set either side of its point, so it keeps this far from every big name. */
    private boolean nearCard(float x, float y, float reach, float rise) {
        for (int i = 0; i < 4; i++) if (cardBody[i] >= 0 && cardBox[i][2] > cardBox[i][0]
                && x > cardBox[i][0] - reach && x < cardBox[i][2] + reach && y > cardBox[i][1] - rise && y < cardBox[i][3] + rise) return true;
        return false;
    }
    private void pushCard(int body, long n) {
        if (body < 0 || cardBody[0] == body) return;
        int from = 3;
        for (int i = 1; i < 4; i++) if (cardBody[i] == body) from = i;      // orbited again: it comes back to the front
        float[] spare = cardBox[from];
        for (int i = from; i > 0; i--) { cardBody[i] = cardBody[i - 1]; cardAt[i] = cardAt[i - 1]; cardGo[i] = cardGo[i - 1];
            cardSide[i] = cardSide[i - 1]; cardUp[i] = cardUp[i - 1]; cardBox[i] = cardBox[i - 1]; }
        cardBody[0] = body; cardAt[0] = n; cardGo[0] = 0L; cardSide[0] = cardUp[0] = 0; cardBox[0] = spare; spare[0] = spare[2] = 0f;
        if (SkyNames.WORLD_NAMES) { int f = figOf(body); SkyNames.next(gzName(body), f >= 0 ? FIG_NAME[f] : null); }      // its next line from the world's names: only here, as the card arrives
        if (cardBody[3] >= 0 && cardGo[3] == 0L) cardGo[3] = n;
    }
    private final float[][] placeBox = new float[4][4]; private final boolean[] placeFits = new boolean[4];
    private final float[] placeSeg = new float[Stars.LINE.length * 4 + 96];      // the shapes' lines, then up to eight more: the shape's big name, other named bodies
    /** For the beads chat: the letters of each big name as last drawn (left, top, right, bottom; left == right when the name is not showing).
     *  The name alone, not its rule or the lines under it; cardBox is the whole card. Same slots as cardBody. */
    final float[][] cardTitle = new float[4][4];
    private float figNameX, figNameY, figNameHalf; private long figNameAt; private final float[] besideAt = new float[2];      // where the chosen shape's big name was last drawn (it may step clear of a card)
    private final float[][] obst = new float[4][4]; private final boolean[] obstOn = new boolean[4];
    /** The other big names a card must keep off, into obst. how 0: none. 1: where they are drawn now. 2: where they will be once
     *  the view has slid by (sx, sy), each shrunk to its name alone, as an older card is. A card whose star is off the screen
     *  during the slide has no box yet, so only this sees it coming (seen 22 Dec 2026: Pollux's card landed on Betelgeuse's). */
    private void cardObstacles(int slot, int how, float zz, float sx, float sy) {
        for (int j = 0; j < 4; j++) {
            obstOn[j] = false;
            if (how == 0 || j == slot || cardBody[j] < 0) continue;
            if (how == 1) { if (cardBox[j][2] > cardBox[j][0]) { System.arraycopy(cardBox[j], 0, obst[j], 0, 4); obstOn[j] = true; } continue; }
            int bj = cardBody[j]; camPt(gzBodyX(bj), gzBodyY(bj), zz); float x = cpx + sx, y = cpy + sy;
            if (x < 120f || x > 1800f || y < 120f || y > 960f) continue;
            float rr = bj == Celestial.SUN ? 36f : bj == 23 ? 46f : bj >= 12 && bj < 17 ? 30f : 24f;
            note.setTextSize(40f); float w = note.measureText(gzName(bj));
            int side = cardSide[j] != 0 ? cardSide[j] : 1, upDir = cardUp[j] != 0 ? cardUp[j] : -1;
            float ex = x + side * ((rr + 6f) * 0.82f + 59f), ey = y + upDir * ((rr + 6f) * 0.57f + 41f);
            obst[j][0] = side > 0 ? ex : ex - w - 16f; obst[j][2] = side > 0 ? ex + w + 16f : ex; obst[j][1] = ey - 60f; obst[j][3] = ey + 10f; obstOn[j] = true;
        }
    }
    /** A big name's box on one side of its body, written into box; true when it is on the screen and on none of the obstacles. */
    private boolean cardFits(float x, float y, float rr, float w, float above, float below, int side, int upDir, float[] box) {
        float ex = x + side * ((rr + 6f) * 0.82f + 59f), ey = y + upDir * ((rr + 6f) * 0.57f + 41f);
        float l = side > 0 ? ex : ex - w - 16f, r = side > 0 ? ex + w + 16f : ex, tp = ey - above, bt = ey + below;
        box[0] = l; box[1] = tp; box[2] = r; box[3] = bt;
        if (!(l > 70f && r < 1850f && tp > 60f && bt < 1000f)) return false;
        for (int j = 0; j < 4; j++) if (obstOn[j] && l < obst[j][2] + 24f && r > obst[j][0] - 24f && tp < obst[j][3] + 16f && bt > obst[j][1] - 16f) return false;
        return true;
    }
    private boolean carded(int body) { for (int i = 0; i < 4; i++) if (cardBody[i] == body) return true; return false; }
    private void drawCards(Canvas g, long n, float zz, float in) {
        for (int i = 3; i >= 0; i--) {
            if (cardBody[i] < 0) continue;
            float t = n - cardAt[i], out = cardGo[i] > 0L ? 1f - soft((n - cardGo[i]) / 1200f) : 1f;
            if (out <= 0f) { cardBody[i] = -1; continue; }
            float busy = 1400f + figMax * FIG_SEG + 800f;      // the ring, leader, words and the figure drawing in; then still
            if (t < busy || out < 1f) invalidate();
            if (i == 0 && !gzRang && cardBody[0] == gzSel) { gzRang = true; if (sound != null) { int st = starOf(gzSel); float mg = gzSel == 23 ? -3f : st >= 0 ? Stars.MAG[st] : -0.5f; sound.note(Sound.MOVE, PENTA[Math.max(0, Math.min(6, (int) ((2.6f - mg) / 0.6f)))], sky.sunHeight < 0); } }
            float old = i == 0 ? 0f : soft((n - cardAt[i - 1]) / 600f);      // an older one shrinks to its name alone as the new one arrives
            if (old > 0f && old < 1f) invalidate();
            drawCard(g, zz, in, i, t, out, old);
        }
        note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT); stroke.setAlpha(255);
    }
    private void drawCard(Canvas g, float zz, float in, int slot, float t, float out, float old) {
        int body = cardBody[slot]; boolean newest = slot == 0; float big = 60f - 20f * old;
        camPt(gzBodyX(body), gzBodyY(body), zz); float x = cpx, y = cpy; final float rawX = x, rawY = y; cardTitle[slot][0] = cardTitle[slot][2] = 0f;
        boolean offscreen = x < 120f || x > 1800f || y < 120f || y > 960f;
        String direction = "";
        if (offscreen && !newest) { cardBox[slot][0] = cardBox[slot][2] = 0f; return; }
        if (offscreen) {
            float dx = x - 960f, dy = y - 540f;
            direction = Math.abs(dx) / 960f > Math.abs(dy) / 540f ? (dx < 0f ? "← " : "→ ") : (dy < 0f ? "↑ " : "↓ ");
            x = Math.max(160f, Math.min(1760f, x));
            y = Math.max(160f, Math.min(850f, y));
        }
        boolean planet = body >= 12 && body < 17;
        float rr = body == Celestial.SUN ? 36f : body == 23 ? 46f : planet ? 30f : 24f;
        float lead = soft((t - 350f) / 400f), name = soft((t - 750f) / 400f), lore = soft((t - 950f) / 400f);
        stroke.setColor(0xFFEEF1F6); stroke.setStrokeWidth(3f); stroke.setAlpha(Math.round(230f * in));
        String loreText = gzLore(body);
        if (loreText == null) loreText = "";
        String nm = direction + gzName(body); String[] lines = loreText.isEmpty() ? new String[0] : loreText.split("  ·  ");
        if (SkyNames.WORLD_NAMES && body != Celestial.SUN) { int f = figOf(body); lines = SkyNames.with(lines, gzName(body), f >= 0 ? FIG_NAME[f] : null); }      // one line from the world's names, after the lore
        if (old >= 1f) lines = new String[0];
        final boolean one = CardPlace.ONE_NAME;      // design's one name system (proposal of 22 Dec 2026, off until Laurie has seen it): a rule as long as the name, one world line under it, no facts in the sky
        if (one && old < 1f) { int f = figOf(body); String b = SkyNames.WORLD_NAMES && body != Celestial.SUN ? SkyNames.brief(gzName(body), f >= 0 ? FIG_NAME[f] : null) : null; lines = b == null ? new String[0] : CardPlace.rows(b); }
        note.setTextSize(big); float w = note.measureText(nm); final float nameW = w; note.setTextSize(one ? 30f : 32f); if (one) note.setTextSkewX(-0.2f); for (String l : lines) w = Math.max(w, note.measureText(l)); note.setTextSkewX(0f);
        // Keeps the side it chose; looks again only if it would leave the screen or meet another big name. Then, of the four
        // sides that are on screen and on no other big name, takes the one whose words hide least of the joined shapes' lines
        // and of the comet's head (CardPlace; seen on the stick, 22 Dec 2026: Betelgeuse's lore lay across Orion's lines).
        float below = lines.length == 0 ? 10f : one ? 46f + 36f * (lines.length - 1) : 54f + 42f * (lines.length - 1), above = big + 20f;
        int side = cardSide[slot], upDir = cardUp[slot];
        // The view slides the chosen star to the middle of the screen over its first second (measured, 22 Dec 2026: 841 px down
        // to 540 in about 1 s, zoom steady). Nothing of the card shows for the first 350 ms, so until then it chooses afresh each
        // frame, and chooses for where everything will be once the slide is over: all of it moved by (sx, sy).
        // Order of care (the tester's walk, 22 Dec 2026): never on another big name; then off the shapes' lines; then the comet.
        // The newest card holds its place once shown; an older one that meets it moves to a free corner, or hides until one is free.
        boolean early = CardPlace.AVOID && newest && t < 350f;
        boolean slide = early && body == gzSel && !(gazeFramed && friend.on());
        float sx = slide ? 960f - rawX : 0f, sy = slide ? 540f - rawY : 0f;
        cardObstacles(slot, CardPlace.AVOID && newest ? 0 : 1, zz, 0f, 0f);
        if (side == 0 || early || !cardFits(x, y, rr, w, above, below, side, upDir, cardBox[slot])) {
            float px = slide ? 960f : x, py = slide ? 540f : y;
            cardObstacles(slot, slide ? 2 : 1, zz, sx, sy);
            for (int q = 0; q < 4; q++) placeFits[q] = cardFits(px, py, rr, w, above, below, (q & 1) == 0 ? 1 : -1, q < 2 ? -1 : 1, placeBox[q]);
            int lines2 = 0; final int own = CardPlace.AVOID && body >= 0 ? figOf(body) : -1;
            for (int k = 0; k + 1 < Stars.LINE.length; k += 2) { int a = Stars.LINE[k], b = Stars.LINE[k + 1];
                camPt(spx[a], spy[a], zz); placeSeg[4 * lines2] = cpx + sx; placeSeg[4 * lines2 + 1] = cpy + sy;
                camPt(spx[b], spy[b], zz); placeSeg[4 * lines2 + 2] = cpx + sx; placeSeg[4 * lines2 + 3] = cpy + sy; lines2++;
                if (CardPlace.AVOID && own >= 0 && k >= FIG_AT[own] && k < FIG_AT[own + 1]) { System.arraycopy(placeSeg, 4 * lines2 - 4, placeSeg, 4 * lines2, 4); lines2++; } }      // the card's own shape counts twice: it would sooner cross a neighbour
            if (CardPlace.AVOID) {
                int fig = gzSel >= 0 ? figOf(gzSel) : -1;
                if (fig >= 0) {      // the chosen shape's big name, where drawCard puts it (under the shape's lowest star): its top and bottom edges count as lines
                    float mx = 0f, low = -1e9f; int c = 0;
                    for (int k = FIG_AT[fig]; k < FIG_AT[fig + 1]; k++) { int st = Stars.LINE[k]; mx += spx[st]; c++; low = Math.max(low, spy[st]); }
                    camPt(mx / c, low, zz); note.setTextSize(44f); float half = note.measureText(FIG_NAME[fig]) / 2f;
                    float fx = Math.max(260f, Math.min(1660f, cpx + sx)), base = Math.min(1010f, cpy + sy + 100f);
                    for (int e = 0; e < 2; e++) { placeSeg[4 * lines2] = fx - half; placeSeg[4 * lines2 + 2] = fx + half; placeSeg[4 * lines2 + 1] = placeSeg[4 * lines2 + 3] = e == 0 ? base - 44f : base + 14f; lines2++; }
                }
                for (int j = 0; j < 4; j++) if (j != slot && cardBody[j] >= 0) {      // another named body under the words counts as 200 px of line
                    camPt(gzBodyX(cardBody[j]), gzBodyY(cardBody[j]), zz);
                    for (int e = 0; e < 2; e++) { placeSeg[4 * lines2] = cpx + sx - 50f; placeSeg[4 * lines2 + 2] = cpx + sx + 50f; placeSeg[4 * lines2 + 1] = placeSeg[4 * lines2 + 3] = cpy + sy; lines2++; }
                }
            }
            camPt(hx, hy, zz); float cx = cpx + sx, cy = cpy + sy;
            int q = CardPlace.pick(placeBox, placeFits, placeSeg, CardPlace.AVOID ? lines2 : 0, cx, cy, CardPlace.AVOID && newest);
            if (q >= 0 && CardPlace.AVOID && newest) {      // a free corner that lays the words across a shape (seen 22 Dec 2026: Betelgeuse's words over Orion, walled in by two old names) is worse than moving an old name: old names then count as cost, not as walls, and give way
                float c0 = CardPlace.cost(placeBox[q], placeSeg, lines2, cx, cy, true);
                if (c0 > 150f) {
                    int n2 = lines2;
                    for (int j = 0; j < 4; j++) if (obstOn[j]) for (int e = 0; e < 3; e++) {      // three lines across each old name: covering it whole costs three times its width
                        placeSeg[4 * n2] = obst[j][0]; placeSeg[4 * n2 + 2] = obst[j][2]; placeSeg[4 * n2 + 1] = placeSeg[4 * n2 + 3] = obst[j][1] + (obst[j][3] - obst[j][1]) * e / 2f; n2++; }
                    cardObstacles(slot, 0, zz, 0f, 0f);
                    for (int k = 0; k < 4; k++) placeFits[k] = cardFits(px, py, rr, w, above, below, (k & 1) == 0 ? 1 : -1, k < 2 ? -1 : 1, placeBox[k]);
                    int q2 = CardPlace.pick(placeBox, placeFits, placeSeg, n2, cx, cy, true);
                    if (q2 >= 0 && CardPlace.cost(placeBox[q2], placeSeg, n2, cx, cy, true) < c0 - 100f) q = q2;
                }
            }
            if (q < 0 && CardPlace.AVOID && !newest) { cardBox[slot][0] = cardBox[slot][2] = 0f; return; }      // an older name with no free corner waits out of sight
            if (q < 0 && CardPlace.AVOID) {      // the newest finds every corner taken: it takes the best on the screen, and the older names give way
                cardObstacles(slot, 0, zz, 0f, 0f);
                for (int k = 0; k < 4; k++) placeFits[k] = cardFits(px, py, rr, w, above, below, (k & 1) == 0 ? 1 : -1, k < 2 ? -1 : 1, placeBox[k]);
                q = CardPlace.pick(placeBox, placeFits, placeSeg, lines2, cx, cy, true);
            }
            if (q >= 0) { side = (q & 1) == 0 ? 1 : -1; upDir = q < 2 ? -1 : 1; }
            else { side = x + rr + 70f + w > 1830f ? -1 : 1; upDir = y - 140f < 80f ? 1 : -1; }      // nowhere is free: the old rule
            cardObstacles(slot, 0, zz, 0f, 0f);
            cardFits(x, y, rr, w, above, below, side, upDir, cardBox[slot]);      // its box as it is on the screen now
        }
        cardSide[slot] = side; cardUp[slot] = upDir; float up = upDir;
        float lx0 = x + side * (rr + 6f) * 0.82f, ly0 = y + up * (rr + 6f) * 0.57f, lx1 = lx0 + side * 59f * lead, ly1 = ly0 + up * 41f * lead;
        stroke.setStrokeWidth(3f); stroke.setAlpha(Math.round(230f * in * out));
        if (lead > 0f && !offscreen) g.drawLine(lx0, ly0, lx1, ly1, stroke);
        float shelf = ((one ? nameW - 4f : CardPlace.SHORT_RULE ? nameW : w) + 16f) * soft((t - 600f) / 350f);      // SHORT_RULE: the rule is as long as the name, not the longest line under it
        if (shelf > 0f) g.drawLine(lx1, ly1, lx1 + side * shelf, ly1, stroke);
        float tx = lx1 + side * 8f; note.setTextAlign(side > 0 ? Paint.Align.LEFT : Paint.Align.RIGHT);
        if (name > 0f) {
            note.setShadowLayer(10f, 0f, 1f, Math.round(0xA6 * in * name * out) << 24);
            note.setColor(0xFFEEF1F6); note.setTextSize(big); note.setAlpha(Math.round(255f * in * name * out)); g.drawText(nm, tx, ly1 - 16f + 8f * (1f - name), note);
            cardTitle[slot][0] = side > 0 ? tx : tx - nameW; cardTitle[slot][2] = cardTitle[slot][0] + nameW; cardTitle[slot][1] = ly1 - 16f - big * 0.76f; cardTitle[slot][3] = ly1 - 16f + big * 0.22f;
            if (one) {      // the world line: 8 px under the rule, cream, slanted, one line (two when it is very long)
                note.setColor(0xFFF5EFDA); note.setTextSize(30f); note.setTextSkewX(-0.2f); note.setAlpha(Math.round(255f * in * lore * out * (1f - old)));
                for (int k = 0; k < lines.length; k++) g.drawText(lines[k], tx, ly1 + 36f + 36f * k, note);
                note.setTextSkewX(0f);
            } else {
            note.setColor(theme.inkMuted); note.setTextSize(32f); note.setAlpha(Math.round(235f * in * lore * out * (1f - old)));
            for (int k = 0; k < lines.length; k++) g.drawText(lines[k], tx, ly1 + 44f + 42f * k + 6f * (1f - lore), note);
            }
            note.clearShadowLayer();
        }
        if (figFor == body && figG >= 0) {      // the shape's own name, under it, once it has drawn
            float fa = soft((t - 250f - figMax * FIG_SEG * 0.8f - FIG_SEG) / 450f) * out;
            if (fa > 0f && one) {      // the shape's name beside its figure, 26 px clear of its lines; if a card is there, the far side; if both are taken it stays, faded
                float l = 1e9f, tp = 1e9f, r = -1e9f, bt = -1e9f;
                for (int k = FIG_AT[figG]; k < FIG_AT[figG + 1]; k++) { int st = Stars.LINE[k]; camPt(spx[st], spy[st], zz); l = Math.min(l, cpx); r = Math.max(r, cpx); tp = Math.min(tp, cpy); bt = Math.max(bt, cpy); }
                note.setTextAlign(Paint.Align.CENTER); note.setTextSize(32f); note.setTextSkewX(-0.2f); float half = note.measureText(FIG_NAME[figG]) / 2f;
                int n = 0;
                for (int i = 0; i < 4; i++) if (cardBody[i] >= 0 && cardBox[i][2] > cardBox[i][0]) System.arraycopy(cardBox[i], 0, obst[n++], 0, 4);
                boolean free = CardPlace.beside(l, tp, r, bt, half, obst, n, besideAt);
                figNameX = besideAt[0]; figNameY = besideAt[1]; figNameHalf = half; figNameAt = SystemClock.uptimeMillis();
                note.setColor(0xFFB2BEF4); note.setAlpha(Math.round(235f * fa * in * (free ? 1f : 0.35f)));
                note.setShadowLayer(10f, 0f, 1f, Math.round(0xA6 * fa * in) << 24); g.drawText(FIG_NAME[figG], besideAt[0], besideAt[1], note); note.clearShadowLayer(); note.setTextSkewX(0f);
            } else
            if (fa > 0f) { camPt(figX, figLow, zz); note.setTextAlign(Paint.Align.CENTER); note.setTextSize(44f); note.setColor(0xFFCAD8FF); note.setAlpha(Math.round(230f * fa * in));
                float fx = Math.max(260f, Math.min(1660f, cpx)), fy = Math.min(1010f, cpy + 100f);
                if (CardPlace.AVOID) {      // a card's words are a wall for the shape's name (seen 22 Dec 2026: "the Lion" over Regulus's first line; "the Twins" over Pollux's on the stick): the name moves, never the card
                    int n = 0;
                    for (int i = 0; i < 4; i++) if (cardBody[i] >= 0 && cardBox[i][2] > cardBox[i][0]) System.arraycopy(cardBox[i], 0, obst[n++], 0, 4);
                    fy = CardPlace.clearY(fx, fy, note.measureText(FIG_NAME[figG]) / 2f, obst, n);
                    figNameX = fx; figNameY = fy; figNameHalf = note.measureText(FIG_NAME[figG]) / 2f; figNameAt = SystemClock.uptimeMillis();
                }
                note.setShadowLayer(10f, 0f, 1f, Math.round(0xA6 * fa * in) << 24); g.drawText(FIG_NAME[figG], fx, fy, note); note.clearShadowLayer(); }
        }
    }
    private int upN; private long upLast;
    /** Up at now, in the big sky: the bump, more broken each time; the third time a riser, and the stars. */
    private void upTap(long n) {
        if (n - upLast > 2500L) upN = 0;
        upLast = n; upN++;
        final boolean quiet = sky.sunHeight < 0;
        if (sound != null) sound.crushed(upN, quiet);
        if (upN >= 3) {
            upN = 0;
            postDelayed(new Runnable() { @Override public void run() { if (sound != null && friend.on()) sound.riser(quiet); } }, 320L);
            // Laurie, 18 Dec 2026, evening: no door and no grandad on the way to the world (the door waits for another easter egg; Friend.start
            // still draws it). The push in past the family, a hold on the turning stars, then the circle becomes the world, with its sound.
            gazeFramed = false; friend.prepare(getContext()); friend.startPlain(n); idleWho = -1;
            if (sound != null) sound.prime(getContext(), "friend_world");
            postDelayed(new Runnable() { @Override public void run() { if (sound != null && friend.on() && friend.plain) sound.baked(getContext(), "friend_world", quiet, 1f); } }, Friend.PLAIN_LEAD);
            // the day runs on through its sunset into the dark, so the stars come out (already dark: stay)
            if (sky.sunHeight > -12f) glide(sky.setFraction + 0.08f, 2800f);
            invalidate();
        }
    }

    // The family a little out of focus (Laurie: "a bit of blur back on them ... still nice and visible"): drawn at a quarter size into a
    // small picture and stretched back up, so the softness costs a small drawing and one stretch, not a blur.
    private android.graphics.Bitmap famPic; private Canvas famC; private boolean famHeld;
    private final android.graphics.Matrix famM = new android.graphics.Matrix();
    // Laurie, 18 Dec 2026: "a bit closer to the camera, a bit more blurry, and ... still have atmospheric light effects on them": 15% bigger about
    // the foot of the screen, drawn from a picture a fifth of the size (was a quarter), and tinted by the light of the sky they stand in.
    private final android.graphics.RectF famBox = new android.graphics.RectF(-144f, 344f, 2064f, 1080f);
    private int famTint;
    private final Paint famP = new Paint(Paint.FILTER_BITMAP_FLAG);
    // Off (Laurie, 19 Dec 2026: "you sort of fade into other shapes ... I'd rather you didn't ... the slight blur on the characters isn't
    // really working for me"): the same sharp shapes all the way in and out.
    static boolean FAMILY_SOFT = false;
    // The family's own picture tells the motes where their shadow is: the family stand between us and the light (big sky only).
    private final Motes.Shade famShade = new Motes.Shade() { @Override public float at(float x, float y) {
        android.graphics.Bitmap b = famPic; if (b == null || friend.on() || !skyOpen) return 0f;
        int px = (int) ((x - famBox.left) / famBox.width() * b.getWidth()), py = (int) ((y - famBox.top) / famBox.height() * b.getHeight());
        if (px < 0 || py < 0 || px >= b.getWidth() || py >= b.getHeight()) return 0f;
        return (b.getPixel(px, py) >>> 24) / 255f; } };
    private void famBlur(Canvas g, Theme t, float m, long n) {
        motes.shade = famShade;
        if (!FAMILY_SOFT) { couch(g, t, m, n); return; }
        if (famPic == null) { famPic = android.graphics.Bitmap.createBitmap(384, 128, android.graphics.Bitmap.Config.ARGB_8888); famC = new Canvas(famPic); }
        if (!(friend.on() && famHeld)) {      // while grandad is out the family hold still: drawn once, not every frame (no upload each frame)
            famPic.eraseColor(0);
            famM.setTranslate(0f, -440f); famM.postScale(0.2f, 0.2f); famC.setMatrix(famM);
            couch(famC, t, m, n);
            famHeld = friend.on() && skyOpen && n - openAt > 2600L;      // held only once they have finished rising, or they freeze hidden below
        }
        // No jump into the softness (Laurie, 19 Dec 2026: the sharp family was swapped at once for soft ones a little out of place and size).
        // The soft picture starts exactly over the sharp one and grows to its nearer place as the sky opens, and the sharp one gives way to it.
        float k = soft(m);
        famNow.set(famBox.left * k, 440f + (famBox.top - 440f) * k, 1920f + (famBox.right - 1920f) * k, 1080f);
        if (k < 1f) { int s0 = g.saveLayerAlpha(0f, 0f, 1920f, 1080f, Math.round(255f * (1f - k))); couch(g, t, m, n); g.restoreToCount(s0); }
        int tint = blend(0xFF000000, airInk, 0.14f);      // the air between us and them: a little of the sky's light on the black
        if (tint != famTint) { famTint = tint; famP.setColorFilter(new android.graphics.LightingColorFilter(0xFFFFFF, tint & 0xFFFFFF)); }      // adds the air's light: the black lifts, the fire keeps its colour
        famP.setAlpha(Math.round(255f * k));
        g.drawBitmap(famPic, null, famNow, famP);
        famP.setAlpha(255);
    }
    private final android.graphics.RectF famNow = new android.graphics.RectF();
    /** The air's own light lifted round the family's feet, so the same sharp shapes still stand in an atmosphere (Laurie, 19 Dec 2026: "raise the
     *  brightness a little bit of the bottom of the screen in that view ... the same sort of atmospheric light effects around the characters"). */
    private void groundGlow(Canvas g, float m) {
        if (m <= 0.01f) return;
        int c = blend(airInk, 0xFFFFFFFF, 0.18f);
        if (c != glowInk) { glowInk = c; glowShade = new android.graphics.RadialGradient(960f, 1180f, 1150f, new int[]{c & 0x00FFFFFF | 0x80000000, c & 0x00FFFFFF | 0x30000000, c & 0x00FFFFFF}, new float[]{0f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP); }
        fill.setShader(glowShade); fill.setAlpha(Math.round(255f * soft(m))); g.drawRect(-200f, 560f, 2120f, 1300f, fill); fill.setShader(null); fill.setAlpha(255);
    }
    private int glowInk; private android.graphics.Shader glowShade;

    // A little campfire in the space between them (Laurie, 17 Dec 2026). Flat shapes, never shaded; its light is on the ground.
    private final Runnable fireTick = new Runnable() { @Override public void run() { invalidate(); } };
    private android.graphics.RadialGradient fireGlow;
    private final android.graphics.Path fireP = new android.graphics.Path();
    private void campfire(Canvas g, long n, float m, boolean glow) {
        // Lit at every hour, whoever opened the sky (Laurie, 18 Dec 2026: "Campfire's gone ... show it all day"); it was only lit when someone was chosen.
        // Only at night (Laurie, 19 Dec 2026: "perhaps also the campfire only appears at night"): lit as the sun goes 1 degree under, full by 6.
        float away = friend.plain ? 1f - soft((friend.zoom(n) - 1.12f) / 0.18f) : 1f;
        float a = soft((m - 0.6f) / 0.4f) * fireShow(n) * away, pu = friend.plain && friend.at > 0 ? (n - friend.at) / 2200f : 2f;
        if (a <= 0f) return;
        // into stargazing the fire swells and throws up many more of its own drifting sparks, then settles (Laurie, 19 Dec 2026)
        float boost = pu < 0f || pu >= 1f ? 0f : pu < 0.12f ? soft(pu / 0.12f) : 1f - soft((pu - 0.12f) / 0.88f);
        // It flickers at the toads' 8 a second for two minutes after the last touch, then settles to embers and stays still (cold chips).
        boolean live = boost > 0f || skyOpen && n - Math.max(skyTouch, openAt) < 120000L && friend.cover(n) < 1f;
        float x = 960f, base = 1062f, ts = live ? (n - n % 125L) % 1000000L / 1000f : 0f, f = live ? 0.85f + 0.15f * (float) Math.sin(ts * 7.3f) * (float) Math.sin(ts * 3.1f + 1f) : 0.55f;
        if (live && glow && hasWindowFocus()) { removeCallbacks(fireTick); postDelayed(fireTick, 125L); }
        if (glow) {
            if (fireGlow == null) fireGlow = new android.graphics.RadialGradient(0f, 0f, 1f, new int[] {0x70FF9A3C, 0x30FF7A2C, 0x00FF6A20}, new float[] {0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP);
            blob.setShader(fireGlow); blob.setAlpha(Math.round(Math.min(255f, 255f * a * f * (1f + 0.5f * boost))));
            g.save(); g.translate(x, base - 20f); g.scale(560f * (1f + 0.25f * boost), 220f * (1f + 0.4f * boost)); g.drawCircle(0f, 0f, 1f, blob); g.restore();
            blob.setShader(null); blob.setAlpha(255);
            return;
        }
        stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setStrokeWidth(15f); stroke.setColor(0xFF3A2416); stroke.setAlpha(Math.round(255f * a));
        g.drawLine(904f, base + 6f, 1016f, base - 14f, stroke); g.drawLine(904f, base - 14f, 1016f, base + 6f, stroke);
        stroke.setStrokeCap(Paint.Cap.BUTT);
        int[] col = {0xFFE2542A, 0xFFF59A2E, 0xFFFFE07A};
        for (int k = 0; k < 3; k++) {
            float h = (live ? 112f - 30f * k : 46f - 12f * k) * (live ? 0.82f + 0.18f * (float) Math.sin(ts * (8.1f + 2.3f * k) + k * 2f) : 1f) * (1f + 0.9f * boost), w = (38f - 10f * k) * (1f + 0.2f * boost), sway = 9f * (float) Math.sin(ts * (3.7f + k) + k);
            fireP.rewind(); fireP.moveTo(x - w, base - 6f); fireP.quadTo(x - w, base - h * 0.5f, x + sway, base - h); fireP.quadTo(x + w, base - h * 0.5f, x + w, base - 6f); fireP.close();
            fill.setColor(col[k]); fill.setAlpha(Math.round(255f * a)); g.drawPath(fireP, fill);
        }
        int many = live ? 5 + Math.round(34f * boost) : 0;
        for (int k = 0; k < many; k++) {      // sparks going up; in the burst, many more, wider and higher
            float u = (ts * (0.45f + 0.1f * (k % 5)) + k * 0.37f) % 1f, wide = k < 5 ? 26f : 40f + (k % 7) * 14f, up = k < 5 ? 200f : 260f + (k % 4) * 70f;
            fill.setColor(0xFFFFD27A); fill.setAlpha(Math.round(220f * a * (1f - u) * (k < 5 ? 1f : boost)));
            g.drawCircle(x + wide * (float) Math.sin(u * 7f + k * 2f), base - 90f - up * u, 3f * (1f - u) + 1f, fill);
        }
        if (boost > 0f) invalidate();
        fill.setAlpha(255);
    }

    // Now and then (Laurie: "really occasional") the circle or the triangle jumps, comes round to look at us a moment, and jumps back.
    private int idleWho = -1, idleNext = 1; private long idleAt; private boolean idleQueued;
    private static final float IDLE_LEN = 3000f;
    private final Runnable idleJump = new Runnable() { @Override public void run() {
        idleQueued = false;
        if (!skyOpen || person < 0 || friend.on() || !hasWindowFocus()) return;
        idleWho = idleNext; idleNext ^= 1; idleAt = SystemClock.uptimeMillis(); invalidate();
        land(idleWho, idleAt + 820L); land(idleWho, idleAt + 2880L);      // the two touch-downs of the jump and the jump back
        idleQueued = true; postDelayed(this, 40000L + (long) (Math.random() * 50000L));
    } };
    /** A jump now (from the Mac, for testing: TELL --ei jump 1). */
    void jumpNow() { removeCallbacks(idleJump); idleQueued = false; idleJump.run(); }
    private static float hopUp(float t, float t0, float len, float h) {
        float u = (t - t0) / len;
        if (u <= 0f || u >= 1f) return 0f;
        return u < 0.16f ? -8f * (float) Math.sin(Math.PI * u / 0.16f) : h * (float) Math.sin(Math.PI * (u - 0.16f) / 0.84f);
    }
    private void idlePose(int i, long n) {
        float t = n - idleAt;
        if (t >= IDLE_LEN) { idleWho = -1; pLift = pRot = 0f; return; }
        boolean front = t > 440f && t < 2560f;
        pLift = hopUp(t, 0f, 820f, 128f) + hopUp(t, 2240f, 640f, 52f); pPx = 0f; pPy = -P_SIZE * 0.5f;
        if (i == 0) {
            pRot = t < 760f ? 360f * ease(unit((t - 120f) / 640f)) : 0f;      // a whole turn in the air, rigid
            backOn[0] = !front;
            if (front) { pEyes = true; pOpen = t > 1500f && t < 1700f ? 0.1f : 1f; pEx = pEy = 0f; pClip = false; }
        } else {
            pRot = 0f;
            arm = ROUND * armWay * (t < 2240f ? 1f - ease(unit((t - 150f) / 520f)) : ease(unit((t - 2360f) / 460f)));      // the eyes come round to us, and go back
        }
        invalidate();
    }

    private void bigSky(Canvas g, Theme t, float m) {
        long n = SystemClock.uptimeMillis();
        if (friend.gazing() && orbiting(n) && !automaticFlight && hasWindowFocus()) friend.touch(n);
        if (friend.over(n)) { if (!gazed) glide(sky.dayFraction, 2600f); gazed = false; invalidate(); }      // from stargazing the time stays where you were (Laurie, 19 Dec 2026)      // the scene has gone: the day comes back to now
        bigSkyDraw(g, t, m, true);
    }
    private final float[] jolt3 = new float[3];
    private void bigSkyDraw(Canvas g, Theme t, float m, boolean over) {
        long n = SystemClock.uptimeMillis();
        if (!friend.on()) gazeFramed = false;
        if (friend.gazing() && flyOn) advanceFlight(n);
        if (friend.gazing() && aimKeys != 0) { aimUpdate(n); want(16L); }
        else if (friend.gazing() && aimReturn(n)) want(16L);
        if (skyOpen && person >= 0 && !idleQueued) { idleQueued = true; postDelayed(idleJump, 25000L + (long) (Math.random() * 30000L)); }
        float fc = friend.cover(n);
        // Speak, friend (Laurie, 18 Dec 2026): no new scene. We push in on the star wheel of this same sky, and the scene is drawn over it.
        int zoomed = -1;
        if (fc > 0f) {
            float z = friend.zoom(n); zoomed = g.save(); friend.shake(n, jolt3);
            if (jolt3[0] != 0f) { g.translate(jolt3[0], jolt3[1]); g.rotate(jolt3[2], 960f, 540f); }
            if (gazeFramed) {
                float p = Math.max(0f, Math.min(1f, (z - 1f) / 0.3f));
                float capturePush = friend.gazing() && flyOn && comet.isBound()
                        ? 0.025f * soft((n - captureAt) / 900f) : 0f;
                gazeScale = (1f + (gazeFit - 1f) * p) * (1f + capturePush);
                if (friend.gazing() && flyOn && p > 0f) {
                    boolean captured = comet.isBound();
                    float followX = captured ? gzBodyX(comet.bound == Comet.SUN ? Celestial.SUN : comet.bound) : comet.x;
                    float followY = captured ? gzBodyY(comet.bound == Comet.SUN ? Celestial.SUN : comet.bound) : comet.y;
                    float sx = gzOX + (960f - gzOX) * p
                            + gazeScale * (followX - gzOX - p * (gazeCamX - gzOX));
                    float sy = gzOY + (540f - gzOY) * p
                            + gazeScale * (followY - gzOY - p * (gazeCamY - gzOY));
                    float targetX = captured ? 960f : Math.max(680f, Math.min(1240f, sx));
                    float targetY = captured ? 540f : Math.max(360f, Math.min(720f, sy));
                    float cameraGain = gazeScale * Math.max(0.15f, p);
                    gazeCamX += (sx - targetX) * 0.12f / cameraGain;
                    gazeCamY += (sy - targetY) * 0.12f / cameraGain;
                    // The glide above closes 12 % of the gap each frame, so a fast comet (333 %, full stick) outran it and left the
                    // screen for about 6 s (QA video, 21 Dec 2026). Whatever the glide leaves outside this box the camera takes at once.
                    if (p > 0.5f) {      // caught or free: the box is about the comet itself, not the star the camera rests on
                        float nx = gzOX + (960f - gzOX) * p + gazeScale * (comet.x - gzOX - p * (gazeCamX - gzOX));
                        float ny = gzOY + (540f - gzOY) * p + gazeScale * (comet.y - gzOY - p * (gazeCamY - gzOY));
                        float overX = nx < 240f ? nx - 240f : nx > 1680f ? nx - 1680f : 0f;
                        float overY = ny < 180f ? ny - 180f : ny > 900f ? ny - 900f : 0f;
                        gazeCamX += overX / (gazeScale * p);
                        gazeCamY += overY / (gazeScale * p);
                    }
                }
                float cameraX = gzOX + (gazeCamX - gzOX) * p;
                float cameraY = gzOY + (gazeCamY - gzOY) * p;
                gazeTranslateX = gzOX + (960f - gzOX) * p - gazeScale * cameraX;
                gazeTranslateY = gzOY + (540f - gzOY) * p - gazeScale * cameraY;
                g.translate(gazeTranslateX, gazeTranslateY); g.scale(gazeScale, gazeScale);
            } else {
                g.scale(z, z, WCX, WCY + 120f); g.rotate(friend.spin(n), WCX, WCY);
            }
        }
        float bare = 1f - fc;      // the sky's words and lines leave with it; the stars, the Milky Way, the planets, the moon and the sun stay
        float f = viewNow(), h = sky.sunOn(f), ts = n % 1000000L / 1000f;
        float w = SKY_R - SKY_L, y0 = HORIZON + (person < 0 ? 300f : 0f), sd = person < 0 ? 0.8f : 0.6f;
        // The line as it sits (m 0) and fully grown (m 1), and every stage between: where a moment falls, and how tall a degree is.
        float D = w + (BD - w) * m, ox = SKY_L + (960f - f * BD - SKY_L) * m, Y = y0 + (BY - y0) * m;
        float dA = sd + (3.2f - sd) * m, dB = dA, S = 170f * m;      // the same height for a degree above and below (Laurie, 16 Dec 2026: the dip "doesn't look like a particularly sinuous arcing shape")
        int am = Math.round(255f * m);

        // What lay on the line in its small place (her hedge, the haze, the light of now) stretches with it and melts away as it grows.
        float melt = 1f - soft(m * 1.7f);
        melt += (1f - melt) * soft((h + 4f) / 8f);      // the horizon band stays in the big sky by day, and goes at night so the stars are clear (Laurie, 19 Dec 2026)
        if (melt > 0f && linePic != null) {
            picP.setAlpha(Math.round(255f * melt));
            g.save(); g.translate(ox, Y); g.scale(D / w, 1f + m); g.translate(-SKY_L, -LINE_UP);
            g.drawBitmap(linePic, 0f, 0f, picP); g.restore();
            if (skyPic != null && Math.abs(f - sky.dayFraction) < 0.05f) { picP.setAlpha(Math.round((person < 0 ? 215 : 150) * melt)); g.drawBitmap(skyPic, 0f, Y - PIC_LINE, picP); }
        }

        // The star wheel, behind everything.
        float dark = unit((-h - 3f) / 7f) * m * (1f - 0.3f * cloudOf(f));
        if (!(dark > 0f)) { java.util.Arrays.fill(gzOn, false); java.util.Arrays.fill(gzUp, false); }
        if (dark > 0f) {
            if (friend.gazing() && gazeFramed) gazeDust(g, n, dark);
            sky.starPlace(0f, 0f, f); wheel(sky.alt, sky.az);
            sky.moonPlace(f);
            Galaxy.draw(g, WCX, WCY, WK, (float) Math.toDegrees(Math.atan2(wx - WCX, wy - WCY)), dark * soft((-h - 7f) / 9f) * (1f - 0.45f * sky.litAt(f) * soft((sky.alt + 1f) / 8f)), this);      // a bright moon washes it out, as it does
            stroke.setColor(t.inkMuted); stroke.setStrokeWidth(2f); stroke.setAlpha(Math.round((friend.on() ? 110f * (1f - friend.eggTaken(n)) * friend.eggBrightness(n) : 46f) * dark * (friend.on() ? 1f : bare)));
            g.drawPath(egg, stroke);              // the horizon: inside it is up
            note.setTextSize(26f); note.setTextAlign(Paint.Align.CENTER); note.setColor(t.inkMuted); note.setAlpha(Math.round(150f * dark * bare));
            g.drawText("east", WCX - 90f * WK - 44f, WCY + 9f, note);
            g.drawText("west", WCX + 90f * WK + 44f, WCY + 9f, note);
            for (int i = 0; i < Stars.N; i++) {
                sky.starPlace(Stars.RA[i], Stars.DEC[i], f);
                float alt = sky.alt, mag = Stars.MAG[i];
                wheel(alt, sky.az);
                spx[i] = wx; spy[i] = wy; spu[i] = unit((alt + 2f) / 8f);
                float a = dark * ((friend.gazing() ? 0.22f : 0.13f) + (friend.gazing() ? 0.78f : 0.87f) * spu[i])
                        * (mag < 0.5f ? 255f : mag < 1.5f ? 225f : mag < 2.5f ? 170f : 120f);
                // Twinklier (Laurie, 15 Dec 2026). Two slow waves that never line up, so no star keeps time with another; low ones shiver more, as they do.
                float shiver = 0.5f + 0.5f * (float) (Math.sin(ts * (1.7f + i % 7 * 0.43f) + i * 2.1f) * Math.sin(ts * (0.9f + i % 5 * 0.31f) + i));
                a *= 1f - (0.56f + 0.26f * (1f - Math.min(1f, alt / 40f))) * shiver;
                // and now and then one of the brighter ones flashes (Laurie, 16 Dec 2026: "a little bit more twinkly")
                float wink = (float) Math.sin(ts * (0.55f + i % 11 * 0.07f) + i * 1.7f);
                float wt = friend.gazing() ? 0.73f : 0.93f;
                spk[i] = mag < (friend.gazing() ? 3.2f : 2.5f) && wink > wt ? (wink - wt) / (1f - wt) : 0f;
                a = Math.min(255f, a * (1f + 0.9f * spk[i]));
                spa[i] = skyVisible(wx, wy) ? a : 0f;
                int gs = gzOf(i);
                if (gs >= 0) {
                    gzX[gs] = wx; gzY[gs] = wy; gzAlt[gs] = alt; gzUp[gs] = spu[i] > 0.6f;
                    gzOn[gs] = friend.gazing() ? skyVisible(wx, wy)
                            : gzUp[gs] && wx > 80f && wx < 1840f && wy > 60f && wy < 980f;
                }
            }
            stroke.setColor(t.ink); stroke.setStrokeWidth(1.5f);
            float gzk = friend.gazing() ? soft((n - friend.at - 2600f) / 1200f) : 0f;      // stargazing: the shapes clearer (Laurie, 19 Dec 2026)
            if (gzk > 0f) { stroke.setColor(0xFFCAD8FF); stroke.setStrokeWidth(1.5f + 0.9f * gzk); }
            int lc = -1; if (gzk > 0f) { lc = g.save(); g.clipPath(egg); }      // stargazing: the lines stay inside the circle (Laurie, 19 Dec 2026)
            for (int k = 0; k < Stars.LINE.length; k += 2) {       // the shapes people know, faintly
                int a = Stars.LINE[k], b = Stars.LINE[k + 1];
                if (spa[a] <= 0f && spa[b] <= 0f) continue;
                if (spa[a] <= 0f || spa[b] <= 0f) { if (gzk <= 0f) continue; }      // stargazing: a line still shows when one end twinkles low or is just off screen
                float lit = gzk > 0f ? 0.24f + 0.30f * gzk : 0.24f;
                stroke.setAlpha(Math.round(lit * (gzk > 0f ? 200f * dark : Math.min(spa[a], spa[b]))));
                g.drawLine(spx[a], spy[a], spx[b], spy[b], stroke);
            }
            if (gzk > 0f) figureDraw(g, n, dark);
            if (lc >= 0) g.restoreToCount(lc);
            if (IceUnlock.ON && friend.gazing() && IceUnlock.show(g, friend.at, n - friend.at, spx, spy, spu, FIG_AT, gzOX, gzOY, egg, gazeScale)) invalidate();      // the way in: the sky cracks like ice along the shapes, inside the circle, gone by 2,600 ms (IceUnlock.java; off)
            fill.setColor(t.ink);
            note.setTextAlign(Paint.Align.LEFT); note.setColor(t.inkMuted);
            for (int i = 0; i < Stars.N; i++) {
                if (spa[i] <= 0f) continue;
                float mag = Stars.MAG[i];
                fill.setAlpha(Math.round(spa[i]));
                g.drawCircle(spx[i], spy[i], mag < 0.5f ? 3.6f : mag < 1.5f ? 3f : mag < 2.5f ? 2.3f : 1.7f, fill);
                if (mag < 1.8f) {        // the rays of the bright ones open and close with their light
                    float ray = (mag < 0.5f ? 15f : mag < 1.2f ? 11f : 8f) * Math.min(1f, spa[i] / 230f) * (1f + 0.9f * spk[i]);
                    stroke.setAlpha(Math.round(spa[i] * 0.5f));
                    g.drawLine(spx[i] - ray, spy[i], spx[i] + ray, spy[i], stroke);
                    g.drawLine(spx[i], spy[i] - ray, spx[i], spy[i] + ray, stroke);
                }
                if (!friend.gazing() && (i < Stars.NAME.length || i == 29) && spu[i] > 0.6f && !(spy[i] > Y - 20f && spy[i] < Y + 590f && spx[i] > 300f && spx[i] < 1560f)) {       // named only while it is up, and never under the ribbon or its words
                    note.setAlpha(Math.round(spa[i] * 0.62f * bare));
                    boolean edge = spx[i] > 1740f;
                    note.setTextAlign(edge ? Paint.Align.RIGHT : Paint.Align.LEFT);
                    g.drawText(i == 29 ? "Pole Star" : Stars.NAME[i], spx[i] + (edge ? -14f : 14f), spy[i] + 9f, note);
                }
            }
            for (int i = 0; i < 5; i++) {       // the planets, worked out from the date
                sky.planetPlace(i, f);
                float up = unit((sky.alt + 2f) / 8f), a = dark * (0.13f + 0.87f * up);
                wheel(sky.alt, sky.az);
                gzX[12 + i] = wx; gzY[12 + i] = wy; gzAlt[12 + i] = sky.alt; gzUp[12 + i] = up > 0.6f;
                gzOn[12 + i] = friend.gazing() ? skyVisible(wx, wy)
                        : gzUp[12 + i] && wx > 80f && wx < 1840f && wy > 60f && wy < 980f;
                if (!skyVisible(wx, wy)) continue;
                fill.setColor(PLANET_INK[i]);
                float breathe = 0.5f + 0.5f * (float) Math.sin(ts * (0.8f + i * 0.17f) + i * 1.9f);      // planets do not twinkle; they glow, and the glow breathes
                fill.setAlpha(Math.round((46f + 40f * breathe) * a)); g.drawCircle(wx, wy, PLANET_R[i] * (2.3f + 0.7f * breathe), fill);
                fill.setAlpha(Math.round(255f * a)); g.drawCircle(wx, wy, PLANET_R[i], fill);
                if (!friend.gazing() && up > 0.6f && !(wy > Y - 20f && wy < Y + 590f && wx > 300f && wx < 1560f)) {
                    boolean edge = wx > 1740f;
                    note.setTextAlign(edge ? Paint.Align.RIGHT : Paint.Align.LEFT);
                    note.setColor(blend(PLANET_INK[i], t.inkMuted, 0.4f)); note.setAlpha(Math.round(200f * a * bare));
                    g.drawText(Sky.PLANET[i], wx + (edge ? -14f : 14f), wy + 9f, note);
                }
            }
            sky.moonPlace(seenF()); gzX[23] = sky.az * AZ; gzY[23] = Y - sky.alt * MOON_K; gzAlt[23] = sky.alt; gzUp[23] = sky.alt > 3f;
            gzOn[23] = friend.gazing() ? skyVisible(gzX[23], gzY[23]) : false;
            sky.moonPlace(f);
            note.setAlpha(255); fill.setAlpha(255);
        }
        sunMode();
        couch(null, t, m, n);       // where everyone stands now, so their light and shadows are never a picture behind them
        boolean hid = fc >= 1f;       // grandad is out: what lies under the push in (the family, the fire, the rays, the dust) is not painted (the chip's time, 18 Dec 2026)
        if (!hid) rays(g, m);
        moonUp(g, Y, m);

        // While grandad is out the ribbon, the hours and the midsummer arc fade, then are not drawn at all (clipped to nothing: cheap).
        int bareL = fc <= 0f ? -1 : fc >= 0.99f ? g.save() : g.saveLayerAlpha(0f, 0f, 1920f, 1080f, Math.round(255f * bare));
        if (fc >= 0.99f) g.clipRect(0f, 0f, 0f, 0f);
        // The ribbon. First the sun's height as one wave over as much of the three days as shows: hills by day, dashed under the line by night.
        float fL = Math.max(LO, (-40f - ox) / D), fR = Math.min(HI, (1960f - ox) / D);
        int steps = Math.max(2, (int) Math.ceil((fR - fL) * 96f));
        bigWave.rewind();
        for (int i = 0; i <= steps; i++) {
            float fi = fL + (fR - fL) * i / steps, hh = sky.sunOn(fi), x = ox + fi * D, y = Y - hh * (hh > 0f ? dA : dB);
            if (i == 0) bigWave.moveTo(x, y); else bigWave.lineTo(x, y);
        }
        bigHump.set(bigWave);
        bigHump.lineTo(ox + fR * D, Y + 400f); bigHump.lineTo(ox + fL * D, Y + 400f); bigHump.close();
        // The night under the line, as its own shape: the wave held to the line wherever the sun is up. It was a rectangle with the hump cut out
        // (clipOutPath), which made the chip draw a mask of the whole band every frame: 10 of the time glide's 18 ms (measured on the stick, 19 Dec 2026).
        bigNight.rewind(); bigNight.moveTo(ox + fL * D, Y);
        for (int i = 0; i <= steps; i++) {
            float fi = fL + (fR - fL) * i / steps, hh = sky.sunOn(fi);
            bigNight.lineTo(ox + fi * D, hh > 0f ? Y : Math.min(Y + 400f, Y - hh * dB));
        }
        bigNight.lineTo(ox + fR * D, Y); bigNight.close();
        g.save();
        g.clipRect(0f, Y - 700f, 1920f, Y);
        fill.setColor(t.accent); fill.setAlpha(54);
        g.drawPath(bigHump, fill);
        stroke.setColor(GOLD); stroke.setStrokeWidth(2f + m); stroke.setAlpha(225);
        g.drawPath(bigWave, stroke);
        g.restore();
        g.save();
        g.clipRect(0f, Y, 1920f, Y + 400f);
        fill.setColor(0xFF4A62B8); fill.setAlpha(Math.round(26f * m));       // under the line: the night, as deep as it really goes
        g.drawPath(bigNight, fill);
        float nl = ox + fL * D, nr = ox + fR * D;      // past the three days' ends, the band is all night, as the cut-out rectangle drew it
        if (nl > 0f) g.drawRect(0f, Y, nl, Y + 400f, fill);
        if (nr < 1920f) g.drawRect(nr, Y, 1920f, Y + 400f, fill);
        stroke.setAlpha(130); stroke.setStrokeWidth(2f); stroke.setPathEffect(DASH);
        g.drawPath(bigWave, stroke);
        stroke.setPathEffect(null);
        g.restore();
        stroke.setColor(t.inkMuted); stroke.setStrokeWidth(2f); stroke.setAlpha(255);
        g.drawLine(Math.max(0f, ox + LO * D), Y, Math.min(1920f, ox + HI * D), Y, stroke);

        // The hours: a pip each, a name every three, and what the weather service gave for each: a grey bar, taller
        // the more cloud, and blue strokes for rain. Hours to come are fainter: they are a forecast.
        int h0 = (int) Math.ceil(fL * 24f), h1 = (int) Math.floor(fR * 24f), nowI = (int) Math.floor(sky.dayFraction * 24f);
        float[] dc = weather.known ? weather.dayCloud : null, dr = weather.known ? weather.dayRain : null;
        float hw = D / 24f;
        note.setTextSize(26f); note.setTextAlign(Paint.Align.CENTER);
        for (int hh = h0; hh <= h1 && m > 0.02f; hh++) {
            float x = ox + hh * hw;
            int hod = (hh % 24 + 24) % 24, idx = hh + Weather.BACK * 24;
            stroke.setColor(t.inkMuted);
            if (hod == 0) {       // midnight: where one day hands over to the next
                stroke.setStrokeWidth(2f); stroke.setAlpha(Math.round(150f * m));
                g.drawLine(x, Y - 62f * m, x, Y + (116f + 170f) * m, stroke);
            } else {
                stroke.setStrokeWidth(hod % 6 == 0 ? 3f : 2f); stroke.setAlpha(Math.round((hod % 3 == 0 ? 230f : 140f) * m));
                g.drawLine(x, Y + 3f, x, Y + (hod % 6 == 0 ? 20f : hod % 3 == 0 ? 15f : 9f), stroke);
                if (hod % 3 == 0) { note.setColor(t.inkMuted); note.setAlpha(am); g.drawText(HOUR_NAME[hod], x, Y + 62f + S, note); if (hod % 6 == 0) { stroke.setStrokeWidth(1.5f); stroke.setAlpha(Math.round(34f * m)); g.drawLine(x, Y + 24f, x, Y + 32f + S, stroke); } }
            }
            if (dc != null && idx >= 0 && idx < dc.length && dc[idx] == dc[idx]) {
                fill.setColor(t.inkMuted); fill.setAlpha(Math.round((hh > nowI ? 95f : 170f) * m));
                g.drawRect(x + 2f, Y + 74f + S, x + hw - 2f, Y + 77f + S + 9f * dc[idx], fill);
                if (dr != null && dr[idx] > 0.05f) {
                    int drops = dr[idx] > 2f ? 3 : dr[idx] > 0.5f ? 2 : 1;
                    stroke.setColor(0xFF7FB6E8); stroke.setStrokeWidth(2f); stroke.setAlpha(Math.round((hh > nowI ? 150f : 255f) * m));
                    for (int j = 1; j <= drops; j++) { float rx = x + hw * j / (drops + 1f); g.drawLine(rx + 2f, Y + 89f + S, rx - 2f, Y + 96f + S, stroke); }
                }
            }
        }
        // Her skies along the three days: the colours the canvas is wearing, hour by hour.
        g.save();
        float near = (float) Math.floor(f);      // measured from the day looked at, so the colours stay sharp far from today
        g.translate(ox + near * D, 0f);
        g.scale(D / BD, 1f);
        blob.setShader(bigStrip); blob.setAlpha(am);
        g.drawRect(Math.max(-1f, LO - near) * BD, Y + 102f + S, Math.min(2f, HI - near) * BD, Y + 116f + S, blob);
        blob.setShader(null); blob.setAlpha(255);
        g.restore();
        note.setTextSize(30f);
        for (int d = Math.max(LO, (int) near - 1); d <= Math.min(HI - 1, (int) near + 1); d++) {       // each day's name, under as much of that day as shows
            float xa = Math.max(ox + d * D, 0f), xb = Math.min(ox + (d + 1) * D, 1920f);
            if (xb - xa < 280f) continue;
            note.setColor(d == 0 ? t.ink : t.inkMuted); note.setAlpha(am);
            float nx = Math.max(xa + 170f, Math.min(xb - 170f, ox + (d + 0.5f) * D)), nw = note.measureText(dayName[d - LO]) / 2f;
            g.drawText(dayName[d - LO], nx, Y + 158f + S, note);
            if (m > 0.6f) moon(g, nx + nw + 32f, Y + 148f + S, 12f, sky.litAt(d + 0.9f), sky.waxAt(d + 0.9f), t);     // that evening's moon, beside the day it belongs to
        }
        // Where the sun will climb to at the other end of the year, as a dotted arc high over this one (17 Dec 2026): why the days are short, and what is coming back.
        float ga = m * soft((m - 0.5f) / 0.5f) * (skyOpen ? soft((n - openAt - 1300f) / 1600f) : 1f);
        if (ga > 0.01f) {
            double lean = sky.tiltNow < 0 ? Sky.TILT : -Sky.TILT;
            int c = 0;
            for (int i = (int) Math.ceil(fL * 72f); i <= fR * 72f && c < farArc.length - 1; i++) {
                float hh = sky.sunAt(i / 72f, lean);
                if (hh > 0f) { farArc[c++] = ox + i / 72f * D; farArc[c++] = Y - hh * dA; }
            }
            stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setStrokeWidth(5f); stroke.setColor(0xFFFFE9C4); stroke.setAlpha(Math.round(185f * ga));
            g.drawPoints(farArc, 0, c, stroke);
            stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255);
            float nx = ox + ((float) Math.floor(f) + (float) sky.noonF) * D;
            note.setTextSize(26f); note.setTextAlign(Paint.Align.CENTER); note.setColor(0xFFFFEFD2); note.setAlpha(Math.round(215f * ga));
            g.drawText(lean > 0 ? "the sun at midsummer" : "the sun at midwinter", nx, Y - sky.sunAt((float) sky.noonF, lean) * dA - 22f, note);
        }
        if (bareL >= 0) g.restoreToCount(bareL);
        float cx = ox + f * D, cy = Y - h * (h > 0f ? dA : dB);
        gazeSunX = cx; gazeSunY = cy;
        // It burns down (Laurie, 16 Dec 2026: "perhaps there is a more gradual burning out of the sun"): from 2 degrees up to 8 under,
        // the heart shrinks and reddens, the veil lies down wide along the line, and the moon comes up out of the same dark.
        if (!friend.gazing()) sunDraw(g, cx, cy, Y, h, soft((h + 7f) / 9f), 1f + 0.4f * m);
        if (bare > 0.01f) {
            stroke.setColor(t.ink); stroke.setStrokeWidth(2f); stroke.setAlpha(Math.round(150f * m * bare));
            g.drawLine(cx, Y - 76f * m, cx, Y + (120f + 170f) * m, stroke);
            stroke.setStrokeWidth(3f); stroke.setAlpha(Math.round(255f * bare));
            if (!(gazeFramed && friend.on())) g.drawCircle(cx, cy, 12f + 3f * m, stroke);
            stroke.setAlpha(255);
            starClue(g, n, cx, cy, m * bare);
        }
        if (fc > 0f) {       // the circle round the stars, where it falls on the screen under the push in: the globe is made from it (Laurie, 18 Dec 2026)
            float zz = friend.zoom(n);
            float sp = (float) Math.toRadians(friend.spin(n)), sc = (float) Math.cos(sp), ss = (float) Math.sin(sp);
            for (int i = 0; i < 73; i++) { wheel(0f, i * 5f); float rx = WCX + (wx - WCX) * sc - (wy - WCY) * ss, ry = WCY + (wx - WCX) * ss + (wy - WCY) * sc; camPt(rx, ry, zz); friend.eggX[i] = cpx; friend.eggY[i] = cpy; }
            friend.eggKnown = true;
        }

        if (fc <= 0f) { if (SUN_PATCH) sunPatch(g, m); campfire(g, n, m, true); famBlur(g, t, m, n); campfire(g, n, m, false); }
        else {       // we look through the family's eyes: the push in goes past them, so they stay their own size and ease down a little
            int fam = g.save(); float zz = friend.zoom(n);
            if (gazeFramed) { g.scale(1f / gazeScale, 1f / gazeScale); g.translate(-gazeTranslateX, -gazeTranslateY); }
            else { g.rotate(-friend.spin(n), WCX, WCY); g.scale(1f / zz, 1f / zz, WCX, WCY + 120f); }
            float wi = friend.worldIn(n);      // the stars turn; the family and their fire do not (Laurie: the fire went round to the corner)
            if (friend.plain) { float u = (zz - 1f) / 0.3f; g.scale(1f + 2.6f * u, 1f + 2.6f * u, WCX, 1180f); g.translate(0f, 640f * u); }      // further: right past them, so they and the fire are gone (Laurie, 19 Dec 2026)      // we go past them: they grow and drop away below as the camera pushes in
            else { g.translate(0f, 70f * fc - 40f * wi); if (wi > 0f) g.scale(1f - 0.2f * wi, 1f - 0.2f * wi, WCX, 1080f); }      // they step back as the world comes: smaller, lower, still watching
            if (!(friend.plain && zz > 1.299f)) { campfire(g, n, m, true); if (FAMILY_LEAP && friend.plain) motes.shade = famShade; else famBlur(g, t, m, n); campfire(g, n, m, false); }      // switched off once we are through
            g.restoreToCount(fam);
        }
        if (Motes.ON && !hid) { motes.thin = true; motes.front(g, airInk, airX, airY, airS); motes.thin = false; }      // no lens light (Laurie, 17 Dec 2026: "just distracting")
        // Trimmed to the day and the time (Laurie, 19 Dec 2026: "all of that information is taking up quite a lot of space ... we've got the
        // times and we've got weather and such on the timeline ... trim that down quite a lot"). BIG_WORDS true brings the rest back.
        // And then the day and time too (Laurie, 19 Dec 2026: "we've got that on the timeline ... it detracts from the beauty"; "Remove the ... line").
        if (BIG_WORDS && m > 0.02f) {
            note.setTextAlign(Paint.Align.CENTER);
            // In After Effects' words (Laurie, 16 Dec 2026): the hint is parented to the moment's words. They come in once the line has
            // almost arrived, rising the last few pixels together; the hint follows half a second after.
            float wa = skyOpen ? soft((n - openAt - 900f) / 1100f) : soft((m - 0.35f) / 0.65f), ha = skyOpen ? soft((n - openAt - 1600f) / 1200f) : wa, lift = 22f * (1f - wa);
            wa *= 1f - fc; ha *= 1f - fc;      // the sky's own words step back while grandad is out
            if (wa > 0f) note.setShadowLayer(9f, 0f, 1f, Math.round(0xA6 * wa) << 24);      // a see-through shadow colour ignores the paint's own fade, so it came in before its words, as a smudge
            note.setColor(t.ink); note.setTextSize(BIG_WORDS ? 52f : 38f); note.setAlpha(Math.round(255f * wa));
            g.drawText(bigHead, 960f, Y + 226f + S + lift, note);
            if (BIG_WORDS) {
            note.setTextSize(30f); note.setAlpha(Math.round(225f * wa));
            g.drawText(bigLine, 960f, Y + 272f + S + lift, note);
            note.clearShadowLayer();
            note.setColor(t.inkMuted); note.setTextSize(26f); note.setAlpha(Math.round(190f * ha));
            g.drawText(bigHint, 960f, Y + 324f + S + lift, note);
            } else note.clearShadowLayer();
        }
        note.setAlpha(255); note.setTextAlign(Paint.Align.LEFT);
        fill.setAlpha(255);
        stroke.setAlpha(255); stroke.setColor(t.line); stroke.setStrokeWidth(BORDER_W);
        if (zoomed >= 0) g.restoreToCount(zoomed);
        gazeLabel(g, n);
        if (fc > 0f && over) { friend.draw(g, n, famInto, this); friendNext(n); }
        if (gazeFramed && friend.gazing()) travelerRing(g, n, friend.zoom(n));
    }

    /** The real stars over the small views, a little after sundown: north at the edges, south in the middle, as in the big sky. */
    private void stars(Canvas g, Theme t, float hy) {
        float sf = seenF();
        boolean live = Math.abs(sf - sky.dayFraction) > 0.0005f;      // looked at another hour, they stand where they stood then, and turn as it glides
        float dark = unit((-(live ? sky.sunOn(sf) : sky.sunHeight) - 3f) / 6f);
        if (dark <= 0f) return;
        dark *= 1f - 0.3f * cloudOf(sf);          // cloud dims them, never hides them
        long now = SystemClock.uptimeMillis();
        float lim = 9f, k = (hy - 10f) / 90f, ts = now % 1000000L / 1000f;
        // They move for half a minute after a key; left alone they change with the once-a-second drawing, so the stick can rest.
        if (person < 0 && hasWindowFocus() && SystemClock.elapsedRealtime() - pressedAt < 30000L) later(80);
        if (person < 0) meteor(g, now, dark);
        fill.setColor(t.ink); stroke.setColor(t.ink); stroke.setStrokeWidth(1.5f);
        for (int i = 0; i < Stars.N; i++) {
            float mag = Stars.MAG[i];
            float az = stAz[i], alt = stAlt[i];
            if (live) { sky.starPlace(Stars.RA[i], Stars.DEC[i], sf); az = sky.az; alt = sky.alt; }
            if (mag > lim || alt < 2f) continue;
            float x = az * AZ, y = hy - alt * k;
            float a = dark * Math.min(1f, alt / 8f) * (mag < 0.5f ? 255f : mag < 1.5f ? 225f : mag < 2.5f ? 170f : 120f);
            // Really twinkling (Laurie, 16 Dec 2026), each in its own time, the low ones more; now and then one flashes.
            float sh = (float) (Math.sin(ts * (2.3f + i % 7 * 0.53f) + i * 2.1f) * Math.sin(ts * (1.1f + i % 5 * 0.37f) + i)), wink = (float) Math.sin(ts * (0.6f + i % 11 * 0.08f) + i * 1.7f);
            float pop = mag < 2.5f && wink > 0.9f ? (wink - 0.9f) * 10f : 0f;
            a = Math.min(255f, a * (0.62f + 0.38f * sh - 0.12f * (1f - Math.min(1f, alt / 40f))) * (1f + 1.2f * pop));
            fill.setAlpha(Math.round(a));
            g.drawCircle(x, y, mag < 0.5f ? 3.4f : mag < 1.5f ? 2.8f : mag < 2.5f ? 2.1f : 1.6f, fill);
            if (mag < 1.2f) {
                stroke.setAlpha(Math.round(a * 0.55f));
                float ray = 8f * (0.7f + 0.3f * sh) + 9f * pop;
                g.drawLine(x - ray, y, x + ray, y, stroke);
                g.drawLine(x, y - ray, x, y + ray, stroke);
            }
        }
        for (int i = 0; i < 5; i++) {
            float az = plAz[i], alt = plAlt[i];
            if (live) { sky.planetPlace(i, sf); az = sky.az; alt = sky.alt; }
            if (alt < 2f) continue;
            float x = az * AZ, y = hy - alt * k, a = dark * Math.min(1f, alt / 6f);
            fill.setColor(PLANET_INK[i]);
            fill.setAlpha(Math.round(60f * a)); g.drawCircle(x, y, PLANET_R[i] * 2.4f, fill);
            fill.setAlpha(Math.round(255f * a)); g.drawCircle(x, y, PLANET_R[i], fill);
        }
        fill.setAlpha(255); stroke.setAlpha(255); stroke.setStrokeWidth(BORDER_W);
    }

    /** A shooting star, very rarely: one every six to sixteen minutes of a dark sky with the people on screen, gone in 0.8 s. */
    private long meteorAt, meteorNext;
    private float meteorX, meteorY, meteorDX, meteorDY;
    private final java.util.Random chance = new java.util.Random();
    private void meteor(Canvas g, long now, float dark) {
        if (meteorNext == 0L) meteorNext = now + 90000L + chance.nextInt(400000);
        if (now > meteorNext && dark > 0.6f) {
            meteorAt = now; meteorNext = now + 360000L + chance.nextInt(600000);
            boolean left = chance.nextBoolean();
            meteorX = left ? 1250f + chance.nextInt(500) : 150f + chance.nextInt(500); meteorY = 30f + chance.nextInt(90);
            meteorDX = (left ? -1f : 1f) * (320f + chance.nextInt(260)); meteorDY = 90f + chance.nextInt(130);
        }
        float u = (now - meteorAt) / 800f;
        if (meteorAt == 0L || u >= 1f) return;
        float head = 1f - (1f - u) * (1f - u), a = dark * (float) Math.sin(Math.PI * Math.pow(u, 0.6));
        stroke.setColor(0xFFF6F8FF); stroke.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 9; i++) {
            float p = Math.max(0f, head - i * 0.035f), q = Math.max(0f, head - (i + 1) * 0.035f);
            stroke.setStrokeWidth(3.4f - i * 0.32f); stroke.setAlpha(Math.round(255f * a * (1f - i / 9f)));
            g.drawLine(meteorX + meteorDX * p, meteorY + meteorDY * p, meteorX + meteorDX * q, meteorY + meteorDY * q, stroke);
        }
        stroke.setStrokeCap(Paint.Cap.BUTT); stroke.setAlpha(255); stroke.setStrokeWidth(BORDER_W);
        invalidate();
    }

    /** The town's lights, once the sky is dark enough to see them by. They come on as dusk falls and go as dawn comes. */
    private void town(Canvas g, boolean home, float y, float k) {
        float on = soft((-sky.sunOn(unit(seenF() - (float) Math.floor(seenF()))) + 1f) / 8f) * k;
        if (on <= 0.01f) return;
        picP.setAlpha(Math.round(255f * on));
        g.drawBitmap(Town.pic(home), Town.X0, y - Town.UP, picP);
        picP.setAlpha(255);
        if (home) Town.twinkle(g, Town.X0, y - Town.UP, on, SystemClock.uptimeMillis() % 1000000L / 1000f, fill);
    }

    private void pill(Canvas g, Theme t, String words, float x, float y, boolean on) {
        note.setTextAlign(Paint.Align.CENTER);
        if (on) {
            float half = (note.measureText(words) / 2f + 18f) * (0.4f + 0.6f * morph);
            note.setAlpha(Math.round(255f * morph));
            x = Math.max(LEFT + half, Math.min(RIGHT - half, x));
            fill.setColor(t.field);      // a dark rest behind the words, so they read over a moon or the haze
            fill.setAlpha(Math.round(215f * morph));
            box.set(x - half, y - 30f, x + half, y + 12f);
            g.drawRoundRect(box, 21f, 21f, fill);
            fill.setAlpha(255);
        }
        note.setColor(on ? t.ink : t.inkMuted);     // chosen: bright plain words by the mark; the white pill was the loudest thing on screen
        g.drawText(words, x, y, note);
        note.setTextAlign(Paint.Align.LEFT);
        note.setColor(t.inkMuted);
    }

    /** OK on the bottom row: the music button plays or pauses; the life button opens the life view. */
    private void footOk() {
        if (footAt >= 3) { chipOk(footAt - 3); return; }
        if (footAt == 2) {
            try {
                String live = getContext().getSharedPreferences("tell", 0).getString("toad", null);
                if (live != null) toadGo.putExtra("live", live);    // the bookshelf's numbers, as the Mac last told us
                getContext().startActivity(toadGo);
                ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                sound(Sound.LAND);
            } catch (RuntimeException refused) { toadGo = null; footAt = 1; invalidate(); }
            return;
        }
        if (footAt == 0) {
            if (music.now == null) { if (remembered()) reopen(); return; }
            if (music.playing) music.now.getTransportControls().pause(); else music.now.getTransportControls().play();
            music.playing = !music.playing;       // shown at once; the truth is read again in a moment
            removeCallbacks(beat);
            post(beat);
            removeCallbacks(skyTick);
            postDelayed(skyTick, 700);
            return;
        }
        java.util.Calendar c = java.util.Calendar.getInstance();
        month = c.get(java.util.Calendar.MONTH);
        calToday = c.get(java.util.Calendar.DAY_OF_MONTH);
        calDays = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        c.set(java.util.Calendar.DAY_OF_MONTH, 1);
        calStart = (c.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7;   // Monday first
        // The rest of the scene goes soft: it is drawn once, twelve times smaller, and stretched back. Then it is
        // lightened a touch, and the day's light bleeds across it.
        veilCanvas.save();
        veilCanvas.scale(1f / 12f, 1f / 12f);
        plain = true; scene(veilCanvas, theme); plain = false;
        veilCanvas.restore();
        veilCanvas.drawColor(0x1CFFFFFF);
        blob(veilCanvas, SKY_L + (SKY_R - SKY_L) * sky.dayFraction, HORIZON + (person < 0 ? 300f : 0f), 1200f, light(), 80f);
        if (soft == null) { soft = android.graphics.Bitmap.createBitmap(1920, 1080, android.graphics.Bitmap.Config.RGB_565); }   // half the memory; it sits under a dark veil, so the coarser colour does not show
        new Canvas(soft).drawBitmap(veil, null, SCREEN, airPaint);
        almOff = 0;
        almMoon = false;
        todoAt = -1;
        todoLoad(person);
        almanac();
        bakeStrip();
        pillFromX = pillX; pillFromY = pillY;
        lifeOpen = true;
        vegAt = -1; vegPick = 0;
        morph();
        sound(Sound.LAND);
        invalidate();
    }

    private int month, calToday, calDays, calStart;
    private int vegAt = -1, vegPick;  // the vegetable basket in life: -1 shut, 1 open (spec 041)

    /*
     * Circles become pills (Laurie, 13 Dec 2026: "pills can become circles responsively", "more reactive morphing").
     * morph runs from 0 to 1 in a quarter of a second, fast then settling, each time something new is chosen. Whatever
     * is chosen draws itself between its circle and its pill by it. About eight drawings, then still.
     */
    /*
     * The wipe (Laurie, 13 Dec 2026: "can the wipes be tuned to the shapes? they are cooool, can they be longer more
     * dynamic and with more of the 12 principles ... jazzy watery like cheaply awesome"). The screen cuts to the
     * person's colour and a hole in their own shape opens from where they stand: triangle, circle, square, quarter
     * circle. What it borrows from the twelve:
     *   anticipation      the hole draws in a little before it goes;
     *   slow in, slow out it grows by multiplying, so it creeps and then rushes;
     *   follow-through    two paler layers of the same colour trail it, each a beat behind, like water running off;
     *   arcs              the shape turns as it opens, the trailing layers turning less;
     *   secondary action  the edge ripples, and the ripples run round it.
     * Going in takes 820 ms; coming back out to the people, 560 ms. Nothing here is a squash: the shape only scales.
     */
    private boolean iris;
    private int irisWho;
    private float irisX, irisY, irisLen = 1f;
    private boolean irisFly;              // going in from the people: the person shrinks across to their mark, to follow by eye
    private float markY() { return rowCount() > 0 ? shelfY(rowY[0] - 50f) : FIRST_LABEL_TOP; }
    private long irisAt;
    private float irisCX;     // the middle the hole grows from (the triangle's is not under its foot)
    // The standing triangle's three corners from its own middle, in units of half a body (75 px).
    private static final float[] TRI_V = {-0.4756f, 1.4267f, -0.7556f, -0.5867f, 1.2311f, -0.84f};

    /** A person's own shape growing from where it is until it is the whole screen, a paler copy one beat ahead. The eyes stay put. */
    private void flood(Canvas g, int who, float cx, float top, float k, float u) {
        u = unit(u);
        float my = top + ((who & 3) == 0 ? P_SIZE - 107f : P_SIZE / 2f) * k, mx = cx - ((who & 3) == 0 ? 17.83f * k : 0f);
        for (int q = 1; q >= 0; q--) {
            float v = unit(u + q * 0.1f);
            if (q == 1 && u <= 0f) continue;
            float z = (float) Math.pow(52.0 / k, v * v * (1.6f - 0.6f * v));
            int tone = q == 0 ? P_COLOUR[who & 3] : blend(P_COLOUR[who & 3], 0xFFFFFFFF, 0.3f);
            if (z * k > 2.2f) {        // large: triangles, not a path (see ring)
                for (int i = 0; i < RN; i++) { float a = ringA(who & 3, i), c = (float) Math.cos(a), sn = (float) Math.sin(a), d = reach(who & 3, c, sn) * 75f * z * k; ringX[i] = c * d; ringY[i] = sn * d; }
                ringCX = mx; ringCY = my; ring(g, tone, 0f);
                continue;
            }
            fill.setColor(tone);
            g.save(); g.translate(mx, my); g.scale(z * k, z * k); g.translate(-mx, -my);
            g.translate(mx - (mx - cx) / k - cx, 0f);
            body(g, who, cx, my - (my - top) / k); g.restore();
        }
        if (k == 1f) { open = open2 = 1f; eyeLean = (who & 3) == 0; eyes(g, cx, top + P_EYE_Y[who & 3], NAVY); }
    }
    /** Back, from a shelf: the colour grows out of their small mark first, then the people are there behind it. */
    private long leaveAt;
    private static final float LEAVE = 230f;
    private final Runnable out = new Runnable() { @Override public void run() { if (leaveAt == 0) return; leaveAt = 0; if (person >= 0) leave(); invalidate(); } };
    private void leaveSoon() { leaveAt = SystemClock.uptimeMillis(); postDelayed(out, (long) LEAVE); invalidate(); }

    private void wipe(int who, float ms) {
        irisWho = who & 3;
        irisX = px(who);
        // The hole opens from the shape exactly as it has come to rest (Laurie, 14 Dec 2026: "always transition from where
        // the character's shape has ended up after its animation"). The triangle rests standing on its point, so its
        // hole is that same standing triangle, about its own middle, not a tidy upright one.
        irisCX = irisX - ((who & 3) == 0 ? 17.83f : 0f);
        irisY = P_TOP + ((who & 3) == 0 ? P_SIZE - 107f : P_SIZE / 2f);
        irisFly = false;
        irisLen = ms;
        irisAt = SystemClock.uptimeMillis();
        iris = true;
    }

    /** The direction of the ring's point number i: every five degrees, but exactly at the triangle's corners, so they stay sharp. */
    private static float ringA(int who, int i) {
        float a = i * 0.0872665f;
        if (who == 0) for (int e = 0; e < 6; e += 2) {
            float k = (float) Math.atan2(TRI_V[e + 1], TRI_V[e]); if (k < 0f) k += 6.2831853f;
            if (Math.abs(k - a) <= 0.0436333f) return k;
        }
        return a;
    }
    /** How far a person's shape reaches from its middle in this direction, in half bodies. */
    private static float reach(int who, float c, float sn) {
        if (who == 1) return 1f;
        if (who == 0) {       // the triangle as it stands: how far each way before a side is met
            float q = 9f;
            for (int e = 0; e < 6; e += 2) {
                float ax = TRI_V[e], ay = TRI_V[e + 1], bx = TRI_V[(e + 2) % 6] - ax, by = TRI_V[(e + 3) % 6] - ay, den = c * by - sn * bx;
                if (Math.abs(den) > 0.0001f) { float far = (ax * by - ay * bx) / den; if (far > 0f && far < q) q = far; }
            }
            return q;
        }
        if (who == 3) {       // the quarter circle: two straight sides and the arc, seen from its middle
            float q = c - sn;
            q = (float) Math.sqrt(q * q + 2f) - q;
            if (c < -0.01f) q = Math.min(q, -1f / c);
            if (sn > 0.01f) q = Math.min(q, 1f / sn);
            return q;
        }
        return 1f / Math.max(Math.abs(c), Math.abs(sn));      // the square
    }
    /** One layer's hole at u (0 shut, 1 past the screen's far corner), into the ring. */
    // Laurie, 16 Dec 2026: the frame should follow the person as they fly to their corner. The holes' middle moves with the body.
    private float holeDX, holeDY, holeGrow;
    private void hole(float u, int layer) {
        u = Math.max(0f, u);
        float go = Math.max(0f, (u - 0.04f) / 0.96f);      // it starts opening at once: the full colour was held too long (Laurie, 16 Dec 2026)
        float r = 78f * (1f - 0.1f * (float) Math.sin(Math.PI * Math.min(1f, u / 0.1f)))   // the breath in
                * (float) Math.pow(46.0, go * Math.sqrt(go));                                  // and the rush
        r += holeGrow;      // a frame that travels must still reach the far corner by the end
        float turn = go * (0.9f - layer * 0.16f), cy = irisY + holeDY, run = u * 9f + layer * 2f;
        path.rewind();
        for (int i = 0; i < 72; i++) {
            float a = ringA(irisWho, i), c = (float) Math.cos(a), sn = (float) Math.sin(a), q;
            q = reach(irisWho, c, sn);
            q *= r * (1f + 0.05f * go * (float) Math.sin(a * 5f + run));     // the ripple grows with the hole
            float ct = (float) Math.cos(turn), st = (float) Math.sin(turn), x = q * c, y = q * sn;
            ringX[i] = x * ct - y * st;
            ringY[i] = (c * q) * st + y * ct;
        }
        ringCX = irisCX + holeDX; ringCY = cy;
    }
    /*
     * The edge of a hole or of a growing person as a ring of triangles, with a thin rim that fades to nothing, which is what makes it smooth. It was
     * five soft-edged path clips a picture, each over the whole screen: 70 ms on the stick's graphics chip, so the transition ran at
     * about 20 pictures a second (measured 17 Dec 2026; Laurie had seen it). The same shapes, sizes and times as before.
     */
    private static final int RN = 72;
    private final float[] ringX = new float[RN], ringY = new float[RN], ringV = new float[RN * 6];
    private final int[] ringC = new int[RN * 3];
    private static final short[] RING_I = new short[RN * 12];
    static {
        for (int i = 0, o = 0; i < RN; i++) {
            int a = i * 3, b = (i + 1) % RN * 3;
            for (int k = 0; k < 2; k++) { RING_I[o++] = (short) (a + k); RING_I[o++] = (short) (b + k); RING_I[o++] = (short) (a + k + 1); RING_I[o++] = (short) (b + k); RING_I[o++] = (short) (b + k + 1); RING_I[o++] = (short) (a + k + 1); }
        }
    }
    private final Paint ringP = new Paint();
    private final float[][] holeX = new float[5][RN], holeY = new float[5][RN];
    private final float[] holeMost = new float[5];
    private final int[] holeTone = new int[5];
    private float ringMost() { float m = 0f; for (int i = 0; i < RN; i++) m = Math.max(m, ringX[i] * ringX[i] + ringY[i] * ringY[i]); return (float) Math.sqrt(m); }
    private float ringCX, ringCY;
    /** The last ring worked out, in one colour: from its edge out to this far from its middle, or (far 0) everything inside it. Answers how far out its edge reaches. */
    private float ring(Canvas g, int colour, float far) {
        float most = 0f;
        for (int i = 0, v = 0, c = 0; i < RN; i++) {
            float x = ringX[i], y = ringY[i], d = Math.max(1f, (float) Math.sqrt(x * x + y * y)), out = far > 0f ? Math.max(far, d + 2f) : 0f;
            if (d > most) most = d;
            float s0 = (far > 0f ? d - 0.9f : d + 0.9f) / d, s1 = (far > 0f ? d + 0.9f : d - 0.9f) / d, s2 = out / d;
            ringV[v++] = ringCX + x * s0; ringV[v++] = ringCY + y * s0; ringC[c++] = colour & 0xFFFFFF;
            ringV[v++] = ringCX + x * s1; ringV[v++] = ringCY + y * s1; ringC[c++] = colour | 0xFF000000;
            ringV[v++] = ringCX + x * s2; ringV[v++] = ringCY + y * s2; ringC[c++] = colour | 0xFF000000;
        }
        ringP.setColor(0xFFFFFFFF);
        g.drawVertices(Canvas.VertexMode.TRIANGLES, ringV.length, ringV, 0, null, 0, ringC, 0, RING_I, 0, RING_I.length, ringP);
        return most;
    }
    private float morph = 1f;
    private long morphAt;
    private final Runnable ease = new Runnable() {
        @Override public void run() {
            float u = 1f - Math.min(1f, (SystemClock.uptimeMillis() - morphAt) / 260f);
            morph = 1f - u * u * u;
            invalidate();
            if (u > 0f && hasWindowFocus()) postDelayed(this, 33); else morph = 1f;
        }
    };
    private void morph() { morphAt = SystemClock.uptimeMillis(); morph = 0f; removeCallbacks(ease); post(ease);
        if (person < 0 && asking < 0) land(focusCol, morphAt + 260L); }      // the colour arrives on the chosen one: it settles as a landing does

    // The family's one spring, measured from Laurie's own films on 21 Dec 2026 (design/to-design-chat/2026-12-21-elastic-
    // motion-handover-for-design.md): every landing settles at 2.0 swings a second, dying away at 2.0 a second, first a
    // little smaller than rest, then over. Only the size differs: 5.5 % for a shape, 1.8 % for the circle. Even in both
    // directions, so no shape ever squashes. Still again after 2 s.
    static final boolean FAMILY_SPRING = true;
    // The family as beads on the comet's tail (spec 048 B6; design's numbers of 22 Dec 2026, section 2). Laurie: "very
    // small", bunched "like a rainbow bead", colour "coursing through them like an LED strip". OFF until he has seen a
    // picture (specs/qa-family-beads/). The four shapes at 22 px with no eyes, 26 px apart along the path the comet has
    // flown: by distance, not time, so a still comet means still beads. Triangle nearest the head, then circle, square,
    // quarter-circle. The four colours step one place along every 420 ms, blending over 120 ms, only while the comet moves.
    // A bead that would sit on a name is left out. Costs 4 drawings a frame (and 4 save/restore pairs); nothing is made.
    static final boolean FAMILY_BEADS = false;
    // Stage two (22 Dec 2026), both OFF until Laurie has seen specs/qa-family-scouts/:
    // FAMILY_SCOUTS: one bead at a time leaves the tail for a real star more than 10 degrees up now, waits there 4 to 9 s and
    // comes back to its place (Scouts.java has the numbers). Its place on the tail stays empty while it is out. No speech yet.
    // BEAD_PULSE: design's request (reply of 22 Dec): each bead keeps its own colour and the light running down the thread is a
    // brightening, not a recolour, so you can always tell who is who. false is the first slice's run of the four colours.
    static final boolean FAMILY_SCOUTS = false, BEAD_PULSE = false;
    private static final float BEAD = 22f, BEAD_PITCH = 26f, BEAD_LEAD = 40f;      // the first sits 40 px behind the head, clear of its 20 px glow (was 26: the triangle's tip was inside it)
    private final Beads beads = new Beads();
    private final Scouts scouts = new Scouts();
    private final float[] echoPoint = new float[2];
    private float beadRun, beadStill; private long beadAt;
    private void drawBeads(Canvas g, long n, float zz, float fin) {
        float scale = gazeFramed && friend.on() ? gazeScale : zz;
        if (scale < 0.001f) return;
        if (n - beadAt > 1500L) {      // a new flight: everyone starts on the tail
            beads.clear(); scouts.reset((int) n | 1);
            if (FAMILY_LEAP && n - friend.at < 4000L)      // straight after the leap: a short made-up path hanging below the head, so the four land strung out and never sit under the head
                for (float d = 360f; d > 0f; d -= 9f) beads.follow(comet.x, comet.y + d / scale, 8f / scale, 2000f / scale);
        }
        float moved = beads.follow(comet.x, comet.y, 8f / scale, 200f / scale);
        long dt = Math.max(0L, Math.min(100L, n - beadAt)); beadAt = n;
        beadStill = moved * scale > 0.05f ? 0f : beadStill + dt;
        boolean moving = beadStill < 400f;      // stopped means still for 0.4 s: one frame without a step of the flight is not a stop
        if (moving) beadRun = (beadRun + dt) % 1680f;      // the colour clock runs only while the comet moves
        int step = (int) (beadRun / 420f);
        float mix = Math.min(1f, (beadRun - step * 420f) / 120f), size = BEAD / P_SIZE;
        float stood = triStand; triStand = 1f;      // the triangle as it stands, whatever the home screen left it doing
        beadFigHalf = 0f;      // the joined shape's own name under a big name (drawCard draws it): where it is this frame
        if (figG >= 0 && carded(figFor)) {
            camPt(figX, figLow, zz);
            beadFigX = Math.max(260f, Math.min(1660f, cpx)); beadFigY = Math.min(1010f, cpy + 100f);
            if (CardPlace.AVOID && SystemClock.uptimeMillis() - figNameAt < 500L) { beadFigX = figNameX; beadFigY = figNameY; }      // world-sky-names chat: drawCard may have moved the name clear of a card
            beadFigHalf = 11f * FIG_NAME[figG].length();      // 44 px letters: about their half width, without measuring
        }
        if (FAMILY_SCOUTS && scouts.tick(dt, moving)) {
            int star = scoutStar(n, scale);
            if (star < 0 || !beads.at((BEAD_LEAD + BEAD_PITCH * 3f) / scale, flightPoint)) scouts.wait(2000f);      // nowhere to go, or the tail is not out yet
            else {
                beads.at((BEAD_LEAD + BEAD_PITCH * scouts.next()) / scale, flightPoint);      // from its own place on the tail
                scouts.leave(flightPoint[0], flightPoint[1], gzX[star], gzY[star], 1f / scale);
            }
        }
        float leapT = n - friend.at;
        for (int k = 0; k < 4; k++) {
            boolean has = beads.at((BEAD_LEAD + BEAD_PITCH * k) / scale, flightPoint);
            boolean scout = FAMILY_SCOUTS && k == scouts.who();
            if (FAMILY_LEAP && leapT < Leap.landed(k)) continue;      // still on its way up from the fire
            if (!has && !scout) break;      // the path is still too short: they string out one by one
            float beadSize = size, homeX = 0f, homeY = 0f;
            if (scout) {
                if (!has) { flightPoint[0] = comet.x; flightPoint[1] = comet.y; }
                homeX = flightPoint[0]; homeY = flightPoint[1];
                scouts.place(flightPoint[0], flightPoint[1], 1f / scale, flightPoint);
                beadSize *= scouts.size();
            }
            if (FAMILY_LEAP) beadSize *= Leap.spring(k, leapT);      // the landing settles on the family's one spring
            float sx = flightPoint[0], sy = flightPoint[1];
            camPt(sx, sy, zz);
            float x = cpx, y = cpy;
            if (beadOnCard(x, y, 10f + BEAD / 2f) || skyLabels.covers(x, y, 6f + BEAD / 2f)) continue;      // a name is never covered; only the bead that would touch the words hides (a 16 px margin hid the whole string at once, 001B c2)
            int own = P_COLOUR[k];      // a colour stays with its person, whatever the place in the string
            fill.setColor(Beads.wear(own, k, step, mix, BEAD_PULSE && !(scout && scouts.out(k))));
            if (scout && scouts.out(k)) {      // away from the string: a thin thread in its colour back to its own place, so it reads as one of the family
                float hx = x, hy = y;
                camPt(homeX, homeY, zz);
                stroke.setColor(own); stroke.setAlpha(Math.round(70f * fin)); stroke.setStrokeWidth(2f);
                g.drawLine(cpx, cpy, hx, hy, stroke);
            }
            if (scout && scouts.rush() > 0f) {      // fast: three fading copies of where it was 40, 80 and 120 ms ago
                for (int q = 2; q >= 0; q--) {
                    if (!scouts.echo(40f * (q + 1), homeX, homeY, echoPoint)) continue;
                    camPt(echoPoint[0], echoPoint[1], zz);
                    fill.setAlpha(Math.round((q == 0 ? 64f : q == 1 ? 34f : 13f) * fin));
                    g.save(); g.translate(cpx, cpy); g.scale(beadSize, beadSize); body(g, k, 0f, -P_SIZE / 2f); g.restore();
                }
            }
            fill.setAlpha(Math.round(255f * fin));
            g.save(); g.translate(x, y); g.scale(beadSize, beadSize);
            body(g, k, 0f, -P_SIZE / 2f);      // the people's own shapes: flat, never shaded, never squashed
            g.restore();
        }
        triStand = stood; fill.setAlpha(255);
    }
    // FAMILY_LEAP (stage two, slice 3; OFF until Laurie has seen specs/qa-family-leap/): on OK into stargazing the four do not
    // drop away below the camera. They sink 24 px, black and seen from behind, turn to their own colours as they leave the ground
    // and leap together from where they sit by the fire, each shrinking along its own lane to the comet, where each becomes its bead (Leap.java has the measured numbers). Their
    // places by the fire are measured from a still. The triangle and quarter-circle leap mirrored, as they sit with their backs to us. 4 drawings a frame for 2 s, once.
    static final boolean FAMILY_LEAP = false;
    private static final float[] LEAP_X = {98f, 505f, 1414f, 1808f}, LEAP_Y = {960f, 953f, 958f, 960f};      // their middles by the fire at night, measured from a still of this build (22 Dec 2026)
    private static final float LEAP_SIZE = 328f;
    private final float[] leapPoint = new float[4];
    private void drawLeap(Canvas g, long n, float zz) {
        float t = n - friend.at;
        if (t < 0f || t > 4000f) return;
        boolean tail = n - beadAt < 100L;      // the beads are being drawn now
        float scale = gazeFramed && friend.on() ? gazeScale : zz;
        camPt(comet.x, comet.y, zz);
        float headX = cpx, headY = cpy, stood = triStand; triStand = 1f;
        float wasOpen = open, wasOpen2 = open2, wasLookX = lookX, wasLookY = lookY;
        for (int k = 0; k < 4; k++) {
            if (tail && t >= Leap.landed(k)) continue;      // arrived, and the flight is drawing: this one is a bead on the tail now
            float back = BEAD_LEAD + BEAD_PITCH * k, toX = headX, toY = headY + back;      // each to its own place on the string, so they arrive already strung out: straight below the head until the comet has a path
            if (tail && scale > 0.001f && beads.at(back / scale, flightPoint)) { camPt(flightPoint[0], flightPoint[1], zz); toX = cpx; toY = cpy; }
            boolean away = t >= Leap.launch(k);      // the hard cut: black and seen from behind until it leaves the ground, then its own colour
            if (away) {      // a thin line in its own colour where it has just been (design's eight poses, 22 Dec 2026)
                stroke.setColor(P_COLOUR[k]); stroke.setAlpha(90); stroke.setStrokeWidth(2f);
                Leap.place(k, Math.max(Leap.launch(k), t - 160f), LEAP_X[k], LEAP_Y[k], LEAP_SIZE, toX, toY, BEAD, leapPoint);
                for (int q = 3; q >= 0; q--) {
                    float px = leapPoint[0], py = leapPoint[1];
                    Leap.place(k, Math.max(Leap.launch(k), t - 40f * q), LEAP_X[k], LEAP_Y[k], LEAP_SIZE, toX, toY, BEAD, leapPoint);
                    g.drawLine(px, py, leapPoint[0], leapPoint[1], stroke);
                }
            }
            Leap.place(k, t, LEAP_X[k], LEAP_Y[k], LEAP_SIZE, toX, toY, BEAD, leapPoint);
            float size = leapPoint[2] / P_SIZE;
            fill.setColor(away ? P_COLOUR[k] : BACK_INK); fill.setAlpha(255);
            g.save(); g.translate(leapPoint[0], leapPoint[1]); g.rotate(leapPoint[3]); g.scale(k == 0 || k == 3 ? -size : size, size);
            body(g, k, 0f, -P_SIZE / 2f);      // the people's own shapes, flat; the same size both ways, so never squashed
            if (Leap.eyed(k, t, leapPoint[2])) {      // eyes act: none from behind, shut from the launch while 40 px or more, none below. Beads have none.
                open = open2 = 0f; lookX = lookY = 0f; eyeLean = k == 0;
                eyes(g, 0f, -P_SIZE / 2f + P_EYE_Y[k], NAVY);
            }
            g.restore();
        }
        triStand = stood; open = wasOpen; open2 = wasOpen2; lookX = wasLookX; lookY = wasLookY;
        invalidate();
    }
    /** Whether a bead here would touch a big name's words, or come within `clear` of them. Tighter than underCard, whose wide
     *  margin is for whole small names: with that, the beads vanished for most of an orbit round a named star (seen 22 Dec 2026). */
    private float beadFigX, beadFigY, beadFigHalf;
    private boolean beadOnCard(float x, float y, float clear) {
        if (beadFigHalf > 0f && Math.abs(x - beadFigX) < beadFigHalf + clear && y > beadFigY - 36f - clear && y < beadFigY + 10f + clear) return true;
        // A big name's box (cardBox, set by drawCard) is the whole card: 80 px for the name, then its lines. Letters fill only
        // part of it: the name is as wide as its own word, on the side the card hangs (cardSide); the lines run the full width
        // from 14 px under the rule. A bead hides only where it would come within `clear` of those letters (001B c3: with the
        // whole box and a small margin the beads sat against the "J" of Jupiter; with a wide one the whole string vanished).
        for (int i = 0; i < 4; i++) {
            if (cardBody[i] < 0 || cardBox[i][2] <= cardBox[i][0]) continue;
            float l = cardBox[i][0], tp = cardBox[i][1], r = cardBox[i][2], bt = cardBox[i][3];
            if (y <= tp - clear || y >= bt + clear || x <= l - clear || x >= r + clear) continue;
            if (beadNameOf[i] != cardBody[i]) {      // the name's width, measured once for each name
                beadInk.setTypeface(note.getTypeface()); beadInk.setTextSize(60f);
                beadNameW[i] = beadInk.measureText(gzName(cardBody[i])); beadNameOf[i] = cardBody[i];
            }
            float nl = cardSide[i] < 0 ? r - 8f - beadNameW[i] : l + 8f, nr = nl + beadNameW[i], nt = tp + 14f, nb = Math.min(bt, tp + 70f);
            float[] title = cardTitle[i];      // the letters as drawCard last drew them: an older name is smaller than 60 px (001B c4: Betelgeuse's, measured at full size, hid two beads 60 px from its letters)
            if (title[2] > title[0]) { nl = title[0]; nt = title[1]; nr = title[2]; nb = title[3]; }
            if (y > nt - clear && y < nb + clear && x > nl - clear && x < nr + clear) return true;      // the name
            if (bt - tp > 110f && y > tp + 94f - clear && x > l + 8f - clear && x < r - 8f + clear) return true;      // its lines, if it has any (an older name has none)
        }
        return false;
    }
    private final Paint beadInk = new Paint();
    private final float[] beadNameW = new float[4];
    private final int[] beadNameOf = {-1, -1, -1, -1};
    /** A real body for a scout to visit: one of the planets, the Moon and the famous stars more than 10 degrees up now, not the one
     *  the comet is at, and at least 150 px from the comet on screen. -1 if there is none. Which one changes from visit to visit. */
    private int scoutStar(long n, float scale) {
        int count = 0, pick = -1;
        for (int pass = 0; pass < 2; pass++) {
            int want = pass == 0 ? -1 : (int) ((n / 7L) % Math.max(1, count)), seen = 0;
            for (int body = 0; body < 24; body++) {
                if (!gzUp[body] || gzAlt[body] <= 10f || body == comet.bound) continue;
                if (Math.hypot(gzX[body] - comet.x, gzY[body] - comet.y) * scale < 150.0) continue;
                if (pass == 0) count++; else if (seen++ == want) pick = body;
            }
            if (count == 0) return -1;
        }
        return pick;
    }
    private final long[] landA = new long[4], landB = new long[4];
    private void land(int who, long at) { int k = who & 3; landB[k] = landA[k]; landA[k] = at; }
    private float springOf(int who, long n) {
        if (!FAMILY_SPRING) return 1f;
        int k = who & 3; float z = 1f, size = k == 1 ? 0.018f : 0.055f;
        for (int j = 0; j < 2; j++) {
            float dt = (n - (j == 0 ? landA[k] : landB[k])) / 1000f;
            if (dt <= 0f || dt >= 2f) { if (dt <= 0f && dt > -3.5f) invalidate(); continue; }
            z -= size * (float) (Math.exp(-2.0 * dt) * Math.sin(4.0 * Math.PI * dt));
            invalidate();
        }
        return z;
    }

    // The audio glow: the people's colours and the audio violet in a ring that turns behind the button while music plays.
    private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);
    { halo.setStyle(Paint.Style.STROKE);
      halo.setColor(AUDIO); }      // one colour, the sound's own (Laurie, 14 Dec 2026: the rainbow here was "kind of annoying")
    // A test switch: FAKEMUSIC=1 ./build.sh sets it, to see the playing effect with no player. Never on the stick.
    private static final boolean FAKE_MUSIC = false;
    /*
     * Kids mode, the sound (spec 046, block 3; Laurie, 14 Dec 2026: "we need to make it so Dillian can't accidentally
     * get into adult mode"). With the grown-up code on, what a grown-up's app is playing is not offered to anyone but
     * a grown-up on their own shelf: no button, no title, and the remote's media keys are handed to nobody. With the
     * code off this changes nothing.
     */
    /** Kids mode: is the remote's media key to be kept from the players? True when nobody we may tell is playing. */
    boolean kidsKeep() { return Apps.LOCK && !(person >= 0 && Apps.GROWN_UP[person]) && music.now == null; }

    private void readMusic() {
        music.read(getContext(), note, RIGHT - LEFT - musicDx - 124f - 56f - Math.max(260f, note.measureText(weather.line)));      // up to the weather, never into it
        if (!Apps.LOCK || person >= 0 && Apps.GROWN_UP[person]) return;
        String pkg = null;
        try { pkg = music.now != null ? music.now.getPackageName() : music.again; } catch (RuntimeException gone) { }
        if (pkg != null && !Apps.kidsMay(pkg)) { music.now = null; music.playing = false; music.line = ""; music.again = null; }
    }

    private boolean hasMusic() { return FAKE_MUSIC || music.now != null || remembered(); }

    /** The remembered app counts only on a shelf that holds it: a child's screen never offers a grown-up's app (QA gate, 13 Dec). */
    private boolean remembered() {
        if (music.again == null || person < 0 || pkgAt == null) return false;
        for (int r = 0; r < pkgAt.length; r++)
            for (int c = 0; c < pkgAt[r].length; c++)
                if (music.again.equals(pkgAt[r][c])) return true;
        return false;
    }

    /** The player went when its app left the screen (YouTube does this). Open the app again: it is the only way back to it. */
    private void reopen() {
        Intent in = pm.getLeanbackLaunchIntentForPackage(music.again);
        if (in == null) in = pm.getLaunchIntentForPackage(music.again);
        if (in == null) { line = "would not open"; invalidate(); return; }
        try {
            getContext().startActivity(in);
            ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (RuntimeException refused) { line = "would not open"; invalidate(); }
    }
    private int beats;
    private float mix;                    // the music button: 0 paused (a triangle), 1 playing (two bars), between: crossfading
    private static final int AUDIO = 0xFFA78BFF;   // the audio signal's own colour: a violet none of the four people has
    // Life and the toad sit on the left now, the music after them (Laurie, 14 Dec 2026: "weighted to one side").
    // Spec 040: each button now says its name beside it, always (the life pill used to open leftwards off the screen's
    // edge, and the toad's ran over the music button). So the three sit a little further apart; the music button moves
    // up beside life when the toad room is not on this telly.
    private static final float LIFE_X = LEFT + 22f, TOAD_X = LEFT + 134f;
    private float musicDx = 280f;                 // the music button's place after life (and the toads)
    private float musicEnd() {                    // where the now-playing words end, as musicLine draws them
        return hasMusic() ? LEFT + 124f + musicDx + note.measureText(music.line)
                : music.again == null ? LEFT + musicDx + note.measureText(music.line) : LEFT + musicDx;
    }
    private static final boolean LOGOS = false;   // an app's own picture on its tile: off (see the tile drawing)
    private Intent toadGo;                        // the toad room, if it is on this telly: a second button beside life
    private static final String[] LIFE = {"IN SEASON", "MOON", "WATER", "LIST", "CALENDAR"};
    private final android.graphics.Bitmap veil = android.graphics.Bitmap.createBitmap(160, 90, android.graphics.Bitmap.Config.ARGB_8888);
    private final Canvas veilCanvas = new Canvas(veil);

    /*
     * The music button's small clock. While something plays, the five bars of the signal breathe, eight drawings a
     * second, and only that corner of the screen is redrawn. On pause the bars sink to dots over half a second and
     * the clock stops. This is drawing "at rest", which the constitution forbade: Laurie asked for it on 13 Dec 2026
     * ("a placeholder effect when playing that calmly stops when its paused"). With nothing playing, nothing runs.
     */
    private final Runnable beat = new Runnable() {
        @Override public void run() {
            float to = FAKE_MUSIC || music.now != null && music.playing ? 1f : 0f;
            mix += Math.max(-0.25f, Math.min(0.25f, to - mix));
            // Every two seconds, ask again whether it is still playing: the bars must not dance over silence.
            if (++beats % 16 == 0) { readMusic(); if (!hasMusic() && footAt == 0) { footAt = -1; glow(); } }
            if (!lifeOpen) invalidate((int) (LEFT + musicDx) - 26, 934, (int) (LEFT + musicDx) + 124, 1046);   // the button's own corner (spec 040: this was still the old place)
            if ((to > 0f || mix > 0f) && hasWindowFocus()) postDelayed(this, 125);
        }
    };

    /** Now playing, bottom left: the button (chosen: a filled circle), the signal, then the words. */
    private void musicLine(Canvas g, Theme t, float y) {
        if (!hasMusic()) { if (music.again == null) g.drawText(music.line, LEFT, y, note); return; }
        float cx = LEFT + 22f, cy = y - 10f;
        boolean on = footAt == 0;
        if (mix > 0f) {          // three soft rings, each wider and fainter: a glow without a blur
            g.save();
            g.translate(cx, cy);
            g.rotate(SystemClock.uptimeMillis() % 4000L * 0.09f);
            for (int i = 0; i < 3; i++) {
                halo.setStrokeWidth(5f + i * 5f);
                halo.setAlpha(Math.round(mix * (210 >> i * 2)));
                g.drawCircle(0f, 0f, 26f + i * 4.5f, halo);
            }
            g.restore();
        }
        if (on) {                // chosen: the circle stretches into a pill that takes the signal in
            fill.setColor(t.ink);
            box.set(cx - 24f, cy - 24f, cx + 24f + 68f * morph, cy + 24f);
            g.drawRoundRect(box, 24f, 24f, fill);
        } else { stroke.setColor(t.inkMuted); stroke.setStrokeWidth(BORDER_W); g.drawCircle(cx, cy, 22f, stroke); }
        fill.setColor(on ? t.field : t.ink);
        fill.setAlpha(Math.round(255f * (1f - mix)));          // the triangle fades out as the two bars fade in
        path.rewind(); path.moveTo(cx - 6f, cy - 10f); path.lineTo(cx + 11f, cy); path.lineTo(cx - 6f, cy + 10f); path.close();
        g.drawPath(path, fill);
        fill.setAlpha(Math.round(255f * mix));
        g.drawRect(cx - 8f, cy - 9f, cx - 2f, cy + 9f, fill);
        g.drawRect(cx + 2f, cy - 9f, cx + 8f, cy + 9f, fill);
        fill.setColor(AUDIO);
        float sec = SystemClock.uptimeMillis() % 100000L / 1000f;
        for (int i = 0; i < 5; i++) {
            float h = 3f + 15f * mix * (0.3f + 0.7f * Math.abs((float) Math.sin(sec * (1.1f + 0.3f * i) + i * 1.7f)));
            g.drawRoundRect(cx + 38f + i * 11f, cy - h, cx + 44f + i * 11f, cy + h, 3f, 3f, fill);
        }
        g.drawText(music.line, LEFT + 124f, y, note);
    }

    /** The life button: a calendar leaf with a rune that is also a sprout. Chosen: a filled circle behind it. */
    /** The toad room's button (Laurie, 14 Dec 2026: "a little bit hidden. It should be more like where life is"). */
    private void toadButton(Canvas g, Theme t, float y) {
        if (toadGo == null) return;
        float x = TOAD_X, cy = y - 10f;
        boolean on = footAt == 2;
        named(g, t, "toads", x, cy, on);
        if (on) note.setColor(t.inkMuted);
        fill.setColor(on ? t.field : t.inkMuted);      // a toad, face on: a wide low body and two eyes standing proud
        box.set(x - 16f, cy - 4f, x + 16f, cy + 16f);
        g.drawRoundRect(box, 9f, 9f, fill);
        g.drawCircle(x - 9f, cy - 6f, 6.5f, fill);
        g.drawCircle(x + 9f, cy - 6f, 6.5f, fill);
        fill.setColor(on ? t.ink : t.field);
        g.drawCircle(x - 9f, cy - 6f, 2.4f, fill);
        g.drawCircle(x + 9f, cy - 6f, 2.4f, fill);
    }

    /**
     * A bottom-row button's name, always beside it, muted (spec 040). Chosen: the circle behind the icon stretches right
     * over the name and the name turns dark on it, so nothing reaches past the button's own space.
     */
    private void named(Canvas g, Theme t, String name, float x, float cy, boolean on) {
        float w = note.measureText(name);
        if (on) {
            fill.setColor(t.ink);
            box.set(x - 28f, cy - 28f, x + 28f + (w + 14f) * morph, cy + 28f);
            g.drawRoundRect(box, 28f, 28f, fill);
        }
        note.setColor(on ? blend(t.inkMuted, t.field, morph) : t.inkMuted);
        g.drawText(name, x + 28f, cy + 9f, note);
        note.setColor(t.inkMuted);
    }

    private void lifeButton(Canvas g, Theme t, float y) {
        float x = LIFE_X, cy = y - 10f;
        boolean on = footAt == 1;
        named(g, t, "life", x, cy, on);
        stroke.setColor(on ? t.field : t.inkMuted);
        stroke.setStrokeWidth(3f);
        g.drawRoundRect(x - 14f, cy - 12f, x + 14f, cy + 16f, 4f, 4f, stroke);
        g.drawLine(x - 7f, cy - 17f, x - 7f, cy - 9f, stroke);
        g.drawLine(x + 7f, cy - 17f, x + 7f, cy - 9f, stroke);
        g.drawLine(x - 3f, cy - 4f, x - 3f, cy + 11f, stroke);
        g.drawLine(x - 3f, cy + 2f, x + 6f, cy - 5f, stroke);
        g.drawLine(x - 3f, cy + 8f, x + 6f, cy + 1f, stroke);
        stroke.setStrokeWidth(BORDER_W);
    }

    /*
     * The almanac (Laurie, 13 Dec 2026: "the vegetables thing is an absolute mess", "moon is meaningless. If you
     * can't click it, then you can't see the full moon cycle", "why can't we see when the sun comes up the next day
     * ... attached to the calendar ... scan through the days", "folklore ... the Green Man, but like subtly").
     * One screen over the softened scene: a month you walk through, and for the chosen day its sun, the next
     * morning's sunrise, its moon, and one line of old lore. OK opens the whole moon. Studio proposal:
     * design/studio-grunts/2026-12-13-almanac.md. Everything written here is worked out in almanac(), on a key
     * press, never while drawing.
     */
    private final java.util.Calendar alm = java.util.Calendar.getInstance();
    private final Sky aSky = new Sky(), bSky = new Sky();
    private int almOff, almDom, almMonth, almDays, almStart, almTodayDom;
    private boolean almMoon, aGreen;
    private float pillX, pillY, pillFromX, pillFromY, aRise, aSet, aNextRise, aAge;
    private String aMonth = "", aYear = "", aDate = "", aRel = "", aLore = "", aUp = "", aDown = "", aNext = "", aLen = "", aDiff = "", aMoon1 = "", aMoon2 = "", aDayOf = "";
    private final int[] aMark = new int[32];                     // each day of the month: 0, or 1 new, 2 first quarter, 3 full, 4 last quarter
    private final String[] aQ = {"", "", "", ""};                // the next of each after the chosen day, with its date
    private static final String[] QNAME = {"New", "First quarter", "Full", "Last quarter"}, NUM = new String[32];
    static { for (int i = 0; i < 32; i++) NUM[i] = String.valueOf(i); }
    private static final int GOLD = 0xFFFFB900, DEEP = 0xFF0B1230;

    private static String hm(float f) { int m = Math.round(f * 1440f) % 1440; return "" + m / 600 + m / 60 % 10 + ":" + m % 60 / 10 + m % 10; }
    private void skyOn(Sky s, java.util.Calendar c) { long ms = c.getTimeInMillis(); s.update(ms, zone.getOffset(ms)); }
    /** Which quarter of the moon falls on a day whose moon is this old at noon: 0 to 3, or -1. */
    private static int quarter(float age) {
        for (int q = 0; q < 4; q++) {
            float d = age - q * 7.382647f;
            if (d >= -0.5f && d < 0.5f || q == 0 && 29.530588f - age <= 0.5f) return q;
        }
        return -1;
    }

    private void almanac() {
        alm.setTimeInMillis(System.currentTimeMillis());
        alm.set(java.util.Calendar.HOUR_OF_DAY, 12); alm.set(java.util.Calendar.MINUTE, 0); alm.set(java.util.Calendar.SECOND, 0);
        int tDom = alm.get(java.util.Calendar.DAY_OF_MONTH), tMon = alm.get(java.util.Calendar.MONTH), tYear = alm.get(java.util.Calendar.YEAR);
        alm.add(java.util.Calendar.DAY_OF_MONTH, almOff);
        almDom = alm.get(java.util.Calendar.DAY_OF_MONTH);
        almMonth = alm.get(java.util.Calendar.MONTH);
        int year = alm.get(java.util.Calendar.YEAR);
        almTodayDom = almMonth == tMon && year == tYear ? tDom : -1;
        skyOn(aSky, alm);
        aRise = aSky.riseFraction; aSet = aSky.setFraction; aAge = aSky.moonAge;
        aDate = android.text.format.DateFormat.format("EEEE d MMMM", alm).toString();
        aMonth = android.text.format.DateFormat.format("MMMM", alm).toString();
        aYear = String.valueOf(year);
        aRel = almOff == 0 ? "today" : almOff == 1 ? "tomorrow" : almOff == -1 ? "yesterday" : almOff > 0 ? "in " + almOff + " days" : -almOff + " days ago";
        aGreen = Lore.old(almMonth, almDom);
        aLore = aGreen ? Lore.line(almMonth, almDom) : "In " + aMonth + ": " + Lore.line(almMonth, almDom);
        float len = aSet - aRise;
        java.util.Calendar c = (java.util.Calendar) alm.clone();
        c.add(java.util.Calendar.DAY_OF_MONTH, -1); skyOn(bSky, c);
        int diff = Math.round((len - (bSky.setFraction - bSky.riseFraction)) * 86400f), ad = Math.abs(diff);
        c.add(java.util.Calendar.DAY_OF_MONTH, 2); skyOn(bSky, c);
        aNextRise = bSky.riseFraction;
        int lm = Math.round(len * 1440f), old = Math.min(29, Math.round(aAge));
        aUp = hm(aRise); aDown = hm(aSet); aNext = hm(aNextRise);
        aLen = lm / 60 + " h " + lm % 60 + " min of daylight";
        aDiff = ad < 5 ? "the same as the day before" : "about " + (ad >= 60 ? ad / 60 + " min " : "") + ad % 60 + " s " + (diff > 0 ? "longer" : "shorter") + " than the day before";
        aMoon1 = (aSky.moonWaxing ? "Growing, " : "Shrinking, ") + old + (old == 1 ? " day old" : " days old");
        aMoon2 = Math.round(aSky.moonLit * 100f) + "% lit";
        aDayOf = "day " + old + " of 29\u00bd";
        // The next of each quarter after the chosen day. Worked from the moon's average month, so a date can be a day out.
        for (int q = 0; q < 4; q++) aQ[q] = "";
        for (int n = 1; n <= 30; n++) {
            c.setTimeInMillis(alm.getTimeInMillis()); c.add(java.util.Calendar.DAY_OF_MONTH, n); skyOn(bSky, c);
            int q = quarter(bSky.moonAge);
            if (q >= 0 && aQ[q].length() == 0) aQ[q] = QNAME[q] + "   " + android.text.format.DateFormat.format("EEE d MMM", c);
        }
        // The month's grid, Monday first, and the four quarter days in it.
        c.setTimeInMillis(alm.getTimeInMillis());
        almDays = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        for (int d = 1; d <= almDays; d++) {
            c.set(java.util.Calendar.DAY_OF_MONTH, d); skyOn(bSky, c);
            aMark[d] = quarter(bSky.moonAge) + 1;
            if (d == 1) almStart = (c.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7;
        }
        int at = almStart + almDom - 1;
        pillX = 160f + at % 7 * 128f; pillY = 244f + at / 7 * 96f;
    }

    /*
     * A list for each person (specs/034; Laurie, 14 Dec 2026: "build the to-do list per person"; in her voice note
     * the life view has "a to-do list per logged-in person"). Up to four short things, kept on the stick. They are
     * ticked here with OK and written from the Mac for now (tools/todo.sh): the telly has no keyboard. Honest
     * about that on screen. Nothing leaves the stick.
     */
    private static final int TODO_MAX = 4;
    private final String[] todo = new String[TODO_MAX];
    private final boolean[] todoDone = new boolean[TODO_MAX];
    private int todoN, todoAt = -1, todoWho = -1;
    private String todoHead = "";

    private void todoLoad(int who) {
        todoN = 0; todoWho = who;
        if (who < 0) return;
        todoHead = Apps.PEOPLE[who] + "'s list";
        String all = getContext().getSharedPreferences("todo", 0).getString("t" + who, "");
        for (String line : all.split("\n"))
            if (line.length() > 2 && todoN < TODO_MAX) { todoDone[todoN] = line.charAt(0) == '1'; todo[todoN++] = line.substring(2); }
    }
    private void todoSave(int who) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < todoN; i++) b.append(todoDone[i] ? "1|" : "0|").append(todo[i]).append('\n');
        getContext().getSharedPreferences("todo", 0).edit().putString("t" + who, b.toString()).apply();
    }
    /** From the Mac: "Sam|feed the cat" adds one; "Sam|-" clears the ticked ones; "Sam|--" clears them all. */
    void todoFrom(String msg) {
        if (msg == null) return;
        int bar = msg.indexOf('|'), who = -1;
        if (bar < 1) return;
        for (int i = 0; i < Apps.PEOPLE.length; i++) if (Apps.PEOPLE[i].equalsIgnoreCase(msg.substring(0, bar).trim())) who = i;
        if (who < 0) return;
        String what = msg.substring(bar + 1).replace('\n', ' ').replace('|', ' ').trim();
        int keepWho = todoWho;
        todoLoad(who);
        if (what.equals("--")) todoN = 0;
        else if (what.equals("-")) { int n = 0; for (int i = 0; i < todoN; i++) if (!todoDone[i]) { todo[n] = todo[i]; todoDone[n++] = false; } todoN = n; }
        else if (what.length() > 0 && todoN < TODO_MAX) { todo[todoN] = what.length() > 38 ? what.substring(0, 38) : what; todoDone[todoN++] = false; }
        todoSave(who);
        if (keepWho != who) todoLoad(keepWho);
        todoAt = -1;
        invalidate();
    }

    private static float lit(float age) { return (1f - (float) Math.cos(2 * Math.PI * age / 29.530588)) / 2f; }

    private void life(Canvas g, Theme t) {
        if (washGrad != null) { blob.setShader(washGrad); blob.setAlpha(0xFF); g.drawRect(0f, 0f, 1920f, 1080f, blob); blob.setShader(null); blob.setAlpha(255); }
        else g.drawColor(0xFF0B1230);
        if (vegAt == 1) {                          // the opened basket covers the whole screen but the hint line (spec 041)
            g.drawColor(0xF20B1230);               // the clock and people behind it are gone, not ghosts (they showed through at A0)
            Veg.open(g, getContext(), 96f, 60f, 1728f, 850f, almMonth, vegPick, text, t.ink, t.inkMuted);
            note.setTextSize(28f); note.setColor(t.inkMuted);
            g.drawText(Veg.line(almMonth), 96f, 960f, note);
            note.setTextSize(26f);
            g.drawText("arrows: choose     Back: the calendar", 96f, 1020f, note);
            note.setTextSize(28f);
            return;
        }
        // The month, on the left: smaller now (Laurie, 16 Dec 2026), so the moon's ring has the room.
        g.save(); g.scale(0.78f, 0.78f, 96f, 60f);
        text.setTextSize(56f); text.setColor(t.ink);
        g.drawText(aMonth, 96f, 118f, text);
        note.setTextSize(34f); note.setColor(t.inkMuted);
        g.drawText(aYear, 116f + text.measureText(aMonth), 118f, note);
        g.drawText(Lore.oldMonth(almMonth), 140f + text.measureText(aMonth) + note.measureText(aYear) + 16f, 118f, note);
        note.setTextSize(34f); note.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 7; i++) g.drawText("MTWTFSS", i, i + 1, 160f + i * 128f, 184f, note);
        float px = pillFromX + (pillX - pillFromX) * morph, py = pillFromY + (pillY - pillFromY) * morph;
        fill.setColor(GOLD);
        g.drawRoundRect(px - 56f, py - 40f, px + 56f, py + 40f, 40f, 40f, fill);     // the chosen day
        text.setTextSize(36f); text.setTextAlign(Paint.Align.CENTER);
        for (int d = 1; d <= almDays; d++) {
            int at = almStart + d - 1, m = aMark[d];
            float cx = 160f + at % 7 * 128f, cy = 244f + at / 7 * 96f;
            boolean on = d == almDom;
            if (d == almTodayDom && !on) { stroke.setColor(GOLD); stroke.setStrokeWidth(3f); g.drawRoundRect(cx - 56f, cy - 40f, cx + 56f, cy + 40f, 40f, 40f, stroke); }
            text.setColor(on ? DEEP : t.ink);
            g.drawText(NUM[d], cx, cy + 11f, text);      // every number on one line, moon or no moon under it (17 Dec 2026)
            float ex = cx + text.measureText(NUM[d]) / 2f + 11f;
            // The old days and the dated customs (Laurie, 16 Dec 2026: "permeate our calendar with more important days and pagan
            // festivals"): a small leaf by the number for the eight, a seed of gold for the rest. Step onto it for its line.
            int lk = Lore.kind(almMonth, d);
            if (lk == 2) { fill.setColor(on ? DEEP : 0xFF7FB069); g.save(); g.rotate(-40f, ex, cy - 14f); box.set(ex - 8f, cy - 19f, ex + 8f, cy - 9f); g.drawOval(box, fill); g.restore(); }
            else if (lk == 1) { fill.setColor(on ? DEEP : blend(GOLD, 0xFF0B1230, 0.25f)); g.drawCircle(ex - 1f, cy - 13f, 4f, fill); }
            if (m > 0) {             // a quarter of the moon falls on this day: its small sign under the number
                int ink = on ? DEEP : t.ink;
                float my = cy + 27f;
                stroke.setColor(ink); stroke.setStrokeWidth(2f); fill.setColor(ink);
                if (m == 3) g.drawCircle(cx, my, 7f, fill);
                else {
                    g.drawCircle(cx, my, 6f, stroke);
                    if (m != 1) { box.set(cx - 6f, my - 6f, cx + 6f, my + 6f); g.drawArc(box, m == 2 ? -90f : 90f, 180f, true, fill); }
                }
            }
        }
        g.restore();
        // The chosen day, under the month.
        text.setTextAlign(Paint.Align.LEFT); note.setTextAlign(Paint.Align.LEFT);
        text.setTextSize(44f); text.setColor(t.ink);
        g.drawText(aDate, 96f, 690f, text);
        note.setTextSize(28f); note.setColor(seaInk);
        g.drawText(aRel, 116f + text.measureText(aDate), 690f, note);
        note.setColor(t.inkMuted);
        int lf = note.breakText(aLore, true, 800f, null);
        if (lf < aLore.length()) { int sp = aLore.lastIndexOf(' ', lf); if (sp > 0) lf = sp; }
        g.drawText(aLore, 0, lf, 96f, 734f, note);
        if (lf < aLore.length()) g.drawText(TextUtils.ellipsize(aLore.substring(lf).trim(), note, 800f, TextUtils.TruncateAt.END).toString(), 96f, 770f, note);
        if (Almanac.ON && almanacLine != null && almDom == almTodayDom && almOff == 0 && todoWho < 0)      // the bookshelf's line for this month and hour
            g.drawText(TextUtils.ellipsize(almanacLine, note, 800f, TextUtils.TruncateAt.END).toString(), 96f, 830f, note);
        // The whole moon, always here now and large (Laurie, 16 Dec 2026: "more of a focus of that lovely moon cycle"): thirty moons
        // in a ring, new at the top, running clockwise. The chosen day's stands ringed, and large in the middle.
        {
            int at = Math.round(aAge * 30f / 29.530588f) % 30;
            for (int i = 0; i < 30; i++) {
                double a = 2 * Math.PI * i / 30 - Math.PI / 2;
                float mx = 1456f + 268f * (float) Math.cos(a), my = 372f + 268f * (float) Math.sin(a), age = i * 29.530588f / 30f;
                stroke.setColor(t.inkMuted); stroke.setStrokeWidth(1.5f); stroke.setAlpha(70); g.drawCircle(mx, my, 21f, stroke); stroke.setAlpha(255);      // so the dark ones have a place too
                moon(g, mx, my, 21f, lit(age), age < 14.765f, t);
                if (i == at) { stroke.setColor(GOLD); stroke.setStrokeWidth(4f); g.drawCircle(mx, my, 24f + 7f * morph, stroke); }
            }
            moonGlow(g, 1456f + (aSky.moonWaxing ? 112f : -112f) * (1f - aSky.moonLit), 330f, 250f, 0.15f + 0.45f * aSky.moonLit);
            moon(g, 1456f, 330f, 112f, aSky.moonLit, aSky.moonWaxing, t);
            text.setTextAlign(Paint.Align.CENTER); note.setTextAlign(Paint.Align.CENTER);
            text.setTextSize(34f); text.setColor(t.ink);
            g.drawText(aMoon1, 1456f, 494f, text);
            note.setTextSize(28f); note.setColor(t.inkMuted);
            g.drawText(aMoon2, 1456f, 532f, note);
            text.setTextAlign(Paint.Align.LEFT); note.setTextAlign(Paint.Align.LEFT);
        }
        if (almMoon) {
            text.setTextSize(34f); text.setColor(t.ink);
            for (int k = 0; k < 4; k++) g.drawText(aQ[k], 1180f, 754f + k * 52f, text);
            note.setTextSize(26f);
            g.drawText("worked from the moon's average month: a date can be a day out", 1100f, 968f, note);
        } else {
            // The sun: a day and a half on one line, midnight to the next noon, so the next morning is already there.
            // The EXR sky strip (Laurie, 14 Dec 2026): pre-baked in bakeStrip(), drawn here as one rect. No
            // allocation per frame — the gradient is a field, rebuilt only when the calendar day changes.
            float x0 = 1088f, hour = 736f / 36f, ly = 724f;
            if (stripGrad != null) {
                blob.setShader(stripGrad);
                g.drawRoundRect(x0, ly - 20f, 1824f, ly + 6f, 4f, 4f, blob);
                blob.setShader(null);
            }
            stroke.setColor(t.inkMuted); stroke.setStrokeWidth(4f);
            g.drawLine(x0 + 24f * hour, ly - 22f, x0 + 24f * hour, ly + 10f, stroke);        // midnight
            fill.setColor(GOLD);
            g.drawRect(x0 + aRise * 24f * hour, ly - 18f, x0 + aSet * 24f * hour, ly - 2f, fill);
            stroke.setColor(GOLD); stroke.setStrokeWidth(3f);
            g.drawRect(x0 + (24f + aNextRise * 24f) * hour, ly - 17f, 1822f, ly - 3f, stroke);  // the next day's light, not yet: an outline
            text.setTextSize(38f);
            g.drawText(aUp, x0 + aRise * 24f * hour, ly + 52f, text);
            g.drawText(aDown, x0 + aSet * 24f * hour, ly + 52f, text);
            note.setTextSize(26f);
            g.drawText("up", x0 + aRise * 24f * hour, ly + 80f, note);
            g.drawText("down", x0 + aSet * 24f * hour, ly + 80f, note);
            text.setTextAlign(Paint.Align.RIGHT); note.setTextAlign(Paint.Align.RIGHT);
            g.drawText(aNext, 1824f, ly + 52f, text);
            g.drawText("next morning", 1824f, ly + 80f, note);
            text.setTextAlign(Paint.Align.LEFT); note.setTextAlign(Paint.Align.LEFT);
            text.setTextSize(30f);
            g.drawText(aLen, 1088f, 852f, text);
            note.setTextSize(26f);
            g.drawText(aDiff, 1104f + text.measureText(aLen), 852f, note);
        }
        if (todoWho >= 0) {                       // the person's list, under the month
            note.setTextSize(28f); note.setColor(t.inkMuted);
            g.drawText(todoHead, 96f, 826f, note);
            if (todoN == 0) g.drawText("Nothing on it. For now a list is written from the Mac.", 96f, 870f, note);
            text.setTextSize(32f);
            for (int i = 0; i < todoN; i++) {
                float y = 870f + i * 42f;
                boolean on = i == todoAt, done = todoDone[i];
                stroke.setColor(on ? GOLD : t.inkMuted); stroke.setStrokeWidth(on ? 4f : 3f);
                g.drawRoundRect(96f, y - 24f, 122f, y + 2f, 6f, 6f, stroke);
                if (done) { fill.setColor(GOLD); g.drawRoundRect(101f, y - 19f, 117f, y - 3f, 3f, 3f, fill); }
                text.setColor(done ? t.inkMuted : t.ink);
                g.drawText(todo[i], 140f, y, text);
                if (done) { stroke.setColor(t.inkMuted); stroke.setStrokeWidth(3f); g.drawLine(138f, y - 11f, 142f + text.measureText(todo[i]), y - 11f, stroke); }
            }
        }
        if (!almMoon) {                           // the vegetable basket, shut, under the sun and moon (spec 041)
            Veg.three(g, getContext(), 1084f, 918f, 72f, almMonth);      // Laurie's own drawings, the shown month's three
            String vl = Veg.line(almMonth);
            note.setTextSize(28f); note.setColor(t.inkMuted);
            int n1 = note.breakText(vl, true, 500f, null);
            if (n1 < vl.length()) { int sp = vl.lastIndexOf(' ', n1); if (sp > 0) n1 = sp; }
            g.drawText(vl, 0, n1, 1324f, n1 < vl.length() ? 910f : 928f, note);
            if (n1 < vl.length()) g.drawText(vl, n1 + 1, vl.length(), 1324f, 946f, note);
            note.setColor(t.inkMuted);
        }
        note.setTextSize(26f); note.setColor(t.inkMuted);
        g.drawText(almMoon ? "left right: a day     up down: a week     OK or Back: the day" : todoAt >= 0 ? "up down: choose     OK: tick     Menu: vegetables     Back: calendar"
                : todoN > 0 ? "left right: a day     up down: a week     OK: the moon     Menu: the list     Back: out" : "left right: a day     up down: a week     OK: the moon     Menu: vegetables     Back: out", 96f, 1020f, note);
        note.setTextSize(28f);
        text.setTextSize(36f);
        stroke.setStrokeWidth(BORDER_W);
    }

    /*
     * The air (Laurie, 13 Dec 2026: a "subtle ... roving multipoint gradient", "responsive to the time of day
     * and weather"). Up to three soft glows on the field: the light (where the sun is on the day line, its
     * colour from how high it is, dimmer under cloud; the moon's at night), the weather (on the side the wind
     * blows from, greyer with cloud), and the thing chosen on the sky. They are painted here, small, once a
     * minute and when the choice moves; drawing only stretches the small picture over the screen.
     */
    private final android.graphics.Bitmap air = android.graphics.Bitmap.createBitmap(160, 90, android.graphics.Bitmap.Config.ARGB_8888);
    private final Canvas airCanvas = new Canvas(air);
    private final Paint airPaint = new Paint(Paint.FILTER_BITMAP_FLAG), blob = new Paint();
    private static final android.graphics.Rect SCREEN = new android.graphics.Rect(0, 0, 1920, 1080);

    /*
     * Her skies (Laurie, 14 Dec 2026: thirteen photographs of the whole sky from the one field, night to noon, summer
     * and winter; "analyse it all, exaggerate where necessary ... reacts to weather and time"; then "convert into a
     * procedural lightweight equivalent, chasing Turner's iridescence, smog"). None of the photographs is in here.
     * What is: seven rows of three colours read from them on the Mac (top of the sky, middle, the horizon), each row
     * for a height of the sun, pushed further than the camera saw. The sky between two rows is a mix of them. Cloud
     * pulls it toward the blue-steel grey of her overcast skies, rain darkens it, fog flattens it.
     */
    private static final float[] SKY_DEG = {-18f, -8f, -3f, 0f, 5f, 14f, 40f};
    private static final int[] SKY_ZEN = {0x05070F, 0x0B1030, 0x14285E, 0x1B2A5C, 0x2A4E9C, 0x2456C8, 0x2F7BE0},
            SKY_MID = {0x0A1020, 0x2A2456, 0x3C4F9A, 0x8A4A7A, 0xC88A8A, 0x6FA0E0, 0x7FBCF0},
            SKY_HOR = {0x141A2E, 0x7A3A5C, 0xE8866A, 0xFF7A3C, 0xFFC27A, 0xFFE9B8, 0xDDF0FF};
    private int skyZ, skyM, skyH;         // the sky being looked at: top, middle, horizon
    private android.graphics.Shader stripGrad;   // the EXR sky strip for the life section: baked once per day change

    private void skyPalette(float h, float cloud, float rain, boolean fog) {
        int k = 0;
        while (k < SKY_DEG.length - 2 && h > SKY_DEG[k + 1]) k++;
        float u = Math.max(0f, Math.min(1f, (h - SKY_DEG[k]) / (SKY_DEG[k + 1] - SKY_DEG[k])));
        float day = Math.max(0f, Math.min(1f, (h + 8f) / 14f)), grey = fog ? 0.95f : cloud * cloud * 0.66f;
        float wet = Math.min(0.35f, rain * 0.12f), smog = 0.34f * day;      // the telly's words are pale: full daylight is held back so they still read
        for (int j = 0; j < 3; j++) {
            int[] row = j == 0 ? SKY_ZEN : j == 1 ? SKY_MID : SKY_HOR;
            int c = blend(row[k], row[k + 1], u);
            c = blend(c, blend(j == 0 ? 0xFF0B0E14 : j == 1 ? 0xFF10141B : 0xFF171B22, j == 0 ? 0xFF5E7A90 : j == 1 ? 0xFF8FA3B0 : 0xFFB9C4C0, day), grey);
            c = blend(c, 0xFF0A0D12, Math.max(wet, smog));
            if (j == 0) skyZ = c; else if (j == 1) skyM = c; else skyH = c;
        }
    }

    /** Pre-bake the EXR sky strip for life's sun timeline. Called once when the life section opens, not per frame. */
    private void bakeStrip() {
        int[] c = new int[37]; float[] p = new float[37];
        for (int h = 0; h < 37; h++) {
            float frac = h / 36f, sh = aSky.sunOn(frac < 1f ? frac : frac - 1f);
            int sk = 0; while (sk < SKY_DEG.length - 2 && sh > SKY_DEG[sk + 1]) sk++;
            float su = Math.max(0f, Math.min(1f, (sh - SKY_DEG[sk]) / (SKY_DEG[sk + 1] - SKY_DEG[sk])));
            int mid = blend(SKY_MID[sk], SKY_MID[sk + 1], su), hor = blend(SKY_HOR[sk], SKY_HOR[sk + 1], su);
            c[h] = blend(mid, hor, 0.4f) | 0xFF000000;
            p[h] = h / 36f;
        }
        stripGrad = new android.graphics.LinearGradient(1088f, 0f, 1824f, 0f, c, p, android.graphics.Shader.TileMode.CLAMP);
        // The wash behind the whole calendar (Laurie, 16 Dec 2026: "color shifting that is in the background layer, that is
        // inspired by perhaps the EXR analysis"). From the same EXR-measured sky as the strip: the chosen day's highest light
        // at the top, its sunset at the foot, both sunk deep into the navy so the words keep their contrast. Baked with the
        // strip, on a change of day; nothing per frame. Summer days come up bluer and paler, winter ones greyer and lower.
        int hi = 0, lo = 0; float best = -99f;
        for (int h = 0; h < 24; h++) { float sh = aSky.sunOn(h / 36f); if (sh > best) { best = sh; hi = h; } }
        float near = 99f;
        for (int h = hi; h < 36; h++) { float sh = Math.abs(aSky.sunOn(h / 36f < 1f ? h / 36f : 0f)); if (sh < near) { near = sh; lo = h; } }
        int top = blend(c[hi] | 0xFF000000, 0xFF0B1230, 0.66f), foot = blend(c[lo] | 0xFF000000, 0xFF0B1230, 0.64f);
        // The year's own colour (Laurie, 16 Dec 2026: "there isn't a color shifting through the seasons and days"): ice, violet, first
        // green, gold, harvest, ember, and each day a step between its month and the next.
        float into = (almDom - 15.5f) / almDays;
        int m2 = (almMonth + (into < 0f ? 11 : 1)) % 12;
        int sea = blend(SEASON[almMonth] | 0xFF000000, SEASON[m2] | 0xFF000000, Math.abs(into)), sea2 = blend(SEASON2[almMonth] | 0xFF000000, SEASON2[m2] | 0xFF000000, Math.abs(into));
        seaInk = blend(sea, 0xFFFFFFFF, 0.6f);
        washGrad = new android.graphics.LinearGradient(0f, 0f, 420f, 1080f, new int[] {blend(top, sea, 0.62f), blend(0xFF0B1230, sea, 0.2f), 0xFF0A1028, blend(foot, sea2, 0.55f)}, new float[] {0f, 0.42f, 0.66f, 1f}, android.graphics.Shader.TileMode.CLAMP);
    }
    private int seaInk = 0xFFAEB8C9;
    private static final int[] SEASON = {0x1F4A6B, 0x3B3F7A, 0x2C6A68, 0x2F7A58, 0x3D8044, 0x7A7A28, 0x96702A, 0x9A5A26, 0x8E4428, 0x7C2F2C, 0x4C2E54, 0x22406F},
        SEASON2 = {0x35305E, 0x6A3A62, 0x7A6A3A, 0x9A6A7A, 0x8A8A40, 0x2C7A7A, 0x2E6A86, 0x6A3E6A, 0x5A3A6A, 0x8A5A22, 0x2E4468, 0x5A2A4A};
    private android.graphics.Shader washGrad;

    /** The light, now, at once: the small picture, then stretched over the screen on this thread (about 60 ms on the stick). */
    private void glow() {
        skyWatch();
        paintAir();
        invalidate();
    }
    private void glowSoft() { skyWatch(); paintAir(); }

    /*
     * The light on the screen. Until 15 Dec 2026 the processor drew everything, and stretching this small picture over
     * the screen was the slowest part: the stick drew about 7 pictures a second while the light moved. Now the graphics chip draws
     * (measured the same morning: 37 a second, 4.5 ms of work a picture instead of 42), and stretching is what it is for.
     */
    private final android.graphics.Bitmap airMist = android.graphics.Bitmap.createBitmap(160, 90, android.graphics.Bitmap.Config.ARGB_8888);
    private final Canvas airMix = new Canvas(airMist);
    private void under(Canvas g) {
        boolean misty = Motes.ON && LIGHT_PEOPLE && (plain ? person < 0 : !consOpen && !lifeOpen);
        if (misty) { airMix.drawBitmap(air, 0f, 0f, null); motes.lay(airMix, 12f); }
        g.drawBitmap(misty ? airMist : air, null, SCREEN, airPaint);
        daySky(g);
    }
    /** Laurie's own sky over Top Field, by the weather and the sun (see Skies). Behind the people it is a breath of it, the whole of it once the sky is chosen. */
    private final Skies skies = new Skies(this);
    private final CloudLayer clouds = new CloudLayer();
    private final Paint pool = new Paint(Paint.DITHER_FLAG);
    { pool.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, HORIZON + 300f, new int[] {0x200B1018, 0x7C0B1018, 0xA40B1018, 0x000B1018}, new float[] {0f, 0.3f, 0.78f, 1f}, android.graphics.Shader.TileMode.CLAMP)); }
    private final Still leaf = new Still(1920, 1080, false), cloudy = new Still(1920, 450, true);
    private int cloudyKey, calmKey;
    private final Still calm = new Still(1920, (int) HORIZON + 310, true);
    private void daySky(Canvas g) {
        // Behind the people, with nothing on the move in the sky: clouds and the hold-back as one finished picture (the hold-back alone cost 8 pictures a second in the jump to a shelf).
        if (person < 0 && calm.ready(g) && bigM() <= 0f && !skyBusy()) {
            long n = SystemClock.uptimeMillis();
            int key = skies.rev * 31 + Float.floatToIntBits(skyOn()) + Float.floatToIntBits(lightF()) * 7 + Math.round(Tell.cloud * 100f) * 13 + Math.round(Tell.rain * 100f);
            if (!calm.kept() || key != calmKey || n - calm.at > 900L) { calmKey = key; daySkyNow(calm.open(n)); calm.shut(); }
            calm.show(g);
            return;
        }
        calm.drop();
        daySkyNow(g);
    }
    private void daySkyNow(Canvas g) {
        float gm = bigM(); skies.big = gm > 0.5f;
        if (person >= 0 && gm <= 0f) { cloudy.drop(); return; }
        float at = lightF(), h = Math.abs(at - sky.dayFraction) > 0.002f ? sky.sunOn(at) : sky.sunHeight;
        if (CloudLayer.ON && person < 0 && gm <= 0f && weather.known) {
            // The weather map's cloud (off): by the light of the moment looked at, and thinner where the day line shows an hour with less cloud than now.
            boolean away = Math.abs(at - sky.dayFraction) > 0.002f;
            float mUp = sky.moonHeight, mLit = sky.moonLit;
            if (away) { sky.moonPlace(at); mUp = sky.alt; mLit = sky.litAt(at); }
            clouds.draw(g, weather, h, mUp, mLit, away ? Math.min(1f, cloudOf(at) / Math.max(0.05f, weather.cloud)) : 1f, SystemClock.uptimeMillis());
        }
        if (h < -8f) { cloudy.drop(); if (gm <= 0f && sky.sunHeight < -10f) skies.drop(); return; }
        float line = HORIZON + (person < 0 ? 300f : 0f); line += (BY - line) * gm;
        float a = person < 0 ? 0.36f + 0.34f * skyOn() : 0f; a += (0.94f - a) * gm;
        float lx = SKY_L + (SKY_R - SKY_L) * (at - (float) Math.floor(at)); lx += (960f - lx) * gm;
        long n = SystemClock.uptimeMillis();
        float cl = cloudOf(at), mm = rainOf(at), wind = weather.known ? weather.wind : 8f;
        // It moves with the hours as they are walked through, and by itself as slowly as real cloud, the way and as fast as the wind blows.
        float way = weather.known && Math.sin(Math.toRadians(weather.windDir)) < 0 ? 1f : -1f, shift = at * 1300f + (Weather.CLOUD_WIND ? weather.slide(n) : (n % 100000000L) / 1000f * way * (0.6f + 0.12f * wind));
        if (cloudy.ready(g)) {
            // The chip keeps the finished sky and slides and fades it; the layers are mixed afresh at every picture only while the hours are being walked,
            // nine times a second while the big sky is up, and once a second behind the people, where they move a pixel or two in that time.
            boolean walk = n - viewAt < viewMs || n - skyTouch < 350L || flareU() >= 0f;
            int key = skies.rev * 31 + Math.round(Tell.cloud * 100f) * 13 + Math.round(Tell.rain * 100f) + (weather.known ? Math.round(weather.cloud * 50f) * 101 : 0);
            if (walk || !cloudy.kept() || key != cloudyKey || n - cloudy.at > (gm > 0f ? 110L : 850L)) { cloudyKey = key; skies.draw(cloudy.open(n), h, cl, mm, 1f, lx, shift, 446f); cloudy.shut(); }
            g.save(); g.translate(0f, line - 440f); cloudy.show(g, a); g.restore();
        } else skies.draw(g, h, cl, mm, a, lx, shift, line + 6f);
        if (person < 0 && gm < 1f) {       // the upper air held back, the whole width of it, so the clock and date read against a bright day (a dark pool behind the words alone showed as a smudge)
            pool.setAlpha(Math.round(255f * soft((h + 8f) / 8f) * (1f - gm)));
            g.drawRect(0f, 0f, 1920f, HORIZON + 300f, pool);
        }
        if (mm > 0f && (gm > 0f || skyOn() > 0f)) skies.rain(g, mm, Math.max(gm, skyOn()), line, -way * Math.min(0.5f, 0.06f + wind * 0.012f), n, unit((h + 6f) / 10f));
    }
    private float mBx, mBy;
    private void paintAir() {
        airCanvas.drawColor(theme.field);
        float gm = bigM(), u = flareU(), fl = u < 0f ? 0f : (float) Math.sin(Math.PI * u);
        float w = SKY_R - SKY_L, y0 = HORIZON + (person < 0 ? 300f : 0f), y = y0 + (BY - y0) * gm;
        // The sky as it is at the moment being looked at: now, or wherever the day line has been taken to.
        float at = lightF();
        boolean away = Math.abs(at - sky.dayFraction) > 0.002f;
        float h = away ? sky.sunOn(at) : sky.sunHeight;
        float cl = cloudOf(at), wetNow = rainOf(at);
        skyPalette(h, cl, wetNow, weather.known && !away && weather.fog);
        float rest = person < 0 ? 0.25f : 0.14f, sk = skyOn();
        float on = rest + (1f - rest) * Math.max(sk, 0.85f * fl), hy = y / 12f, span = hy + 40f;     // chosen: the whole sky; otherwise a breath of it
        blob.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, span,
                new int[] {thin(skyZ, 205f * on), thin(skyM, 215f * on), thin(skyH, 230f * on), thin(skyH, 0f)},
                new float[] {0f, 0.55f * hy / span, hy / span, 1f}, android.graphics.Shader.TileMode.CLAMP));
        airCanvas.drawPaint(blob);
        // Turner's air: no colour alone. Rose to one side of the light, ochre to the other, a sea-green high up.
        float lx = SKY_L + w * (at < 0f || at > 1f ? at - (float) Math.floor(at) : at);      // exactly 1 is midnight tonight, at the right end
        lx += (960f - lx) * gm;                // in the big sky the moment looked at is the middle of the screen
        blob(airCanvas, lx - 420f, y - 90f, 620f, 0xFF8FB0, 30f * on);
        blob(airCanvas, lx + 420f, y - 60f, 620f, 0xFFC878, 26f * on);
        blob(airCanvas, 1920f - lx, 40f, 760f, 0x7FD8C8, 16f * on);
        float dim = 1f - 0.6f * cl;
        // Everything below rises and sinks with the sun; nothing switches at a fixed height, or the sky would jump as the hours glide.
        float up = soft((h + 10f) / 8f);
        if (up > 0f) blob(airCanvas, lx, y, 900f, lightAt(h), (52f - 18f * soft((h - 2f) / 8f)) * dim * up);
        if (up < 1f) {
            // Night keeps its lights (Laurie, 13 Dec 2026: "the guide that is nature"). The moon's, from where the
            // moon is, as strong as it is lit; with no moon up, the stars' own faint light; and the sun, under the
            // line where it really is, as a low ember.
            float mUp = sky.moonHeight, mLit = sky.moonLit, nt = 1f - up;
            if (away) { sky.moonPlace(at); mUp = sky.alt; mLit = sky.litAt(at); }
            float ml = soft((mUp + 3f) / 8f);
            if ((person < 0 || gm > 0f) && ml > 0f) { float mw = person < 0 ? 1f : gm; sky.moonPlace(at); mBx = lx + (sky.az * AZ - lx) * mw; mBy = y - 160f + (HORIZON + 300f - sky.alt * MOON_K - y + 160f) * mw; } else { mBx = lx; mBy = y - 160f; }
            blob(airCanvas, mBx, mBy, 800f, 0x8FA8D8, 40f * (0.3f + mLit) * dim * ml * nt);
            blob(airCanvas, 960f, y - 260f, 1000f, 0x8FA8D8, 14f * dim * (1f - ml) * nt);
            blob(airCanvas, lx, y + 170f, 520f, 0xFF9A4A, 14f * nt);
        }
        if (weather.known) blob(airCanvas, 960f + 700f * (float) Math.sin(Math.toRadians(weather.windDir)), 780f, 900f,
                weather.cloud > 0.5f ? 0x7F8FA6 : 0x2F6FB0, 16f + 26f * weather.cloud);
        if (sk > 0f) blob(airCanvas, lx, y, 620f, blend(0xFFFF7A30, 0xFFFF7FA0, soft(1.4f - Math.abs(h) / 9f)) & 0xFFFFFF, 70f * sk * (0.12f + 0.88f * up) * (1f - 0.6f * soft((cl - 0.7f) / 0.25f)));
        // The time glows while the day line is chosen (Laurie, 15 Dec 2026): the sky's own colour, behind the figures.
        if (sk > 0f && person < 0 && gm < 1f) blob(airCanvas, 960f, 190f, 520f, blend(skyH, 0xFFFFFFFF, 0.35f) & 0xFFFFFF, 95f * sk * (1f - gm));
        if (footAt >= 3) blob(airCanvas, chipX[footAt - 3] + chipW[footAt - 3] / 2f, CHIP_Y, 520f, 0x7FCF8A, 60f);
        else if (footAt >= 0) blob(airCanvas, footAt == 0 ? LEFT + musicDx : footAt == 2 ? TOAD_X : LIFE_X, 1000f, 520f, footAt == 0 ? AUDIO & 0xFFFFFF : 0x7FCF8A, 60f);
    }

    private final Paint fadeP = new Paint();
    private android.graphics.Bitmap soft;       // the life view's veil at full size; made the first time that view opens

    /** The colour of the light now: day, golden hour, dusk, or the moon's. */
    private int light() { return lightAt(sky.sunHeight); }
    private int lightAt(float h) {
        int c = h > 3f ? blend(0xFFFF9A4A, 0xFFFFE9B0, soft((h - 3f) / 7f)) : h > -3f ? blend(0xFFB06AD0, 0xFFFF9A4A, soft((h + 3f) / 6f)) : blend(0xFF8FA8D8, 0xFFB06AD0, soft((h + 10f) / 7f));
        return c & 0xFFFFFF;
    }

    private void blob(Canvas airCanvas, float x, float y, float r, int rgb, float alpha) {
        blob.setShader(new android.graphics.RadialGradient(x / 12f, y / 12f, r / 12f,
                rgb | Math.round(alpha) << 24, rgb, android.graphics.Shader.TileMode.CLAMP));
        airCanvas.drawPaint(blob);
    }

    private final float[] farArc = new float[600];
    private static final android.graphics.DashPathEffect DASH = new android.graphics.DashPathEffect(new float[] {5f, 9f}, 0f);

    /*
     * The days run on (Laurie, 15 Dec 2026: "this continuation from days into days"; the haze "finishes a tiny bit
     * abruptly"; the next day "is just a white line"). The whole width of the screen is one stretch of time, from the
     * evening before to the morning after: her hedge, each day's haze, the sun's road and the moon's, with no seam at
     * midnight. It is drawn once into this strip when the minute changes, and then the strip as a whole fades out over
     * its ends, so nothing on it can stop short. Each haze is a soft round light squashed flat, not stacked ovals.
     */
    private android.graphics.Bitmap linePic;
    private Canvas lineCanvas;
    private static final float LINE_UP = 150f;       // how much room the strip has above the line
    private int lineKey = -1;
    private void lineStrip(Theme t, boolean home) {
        int key = (Math.round(sky.dayFraction * 1440f) * 2 + (home ? 1 : 0)) * 64 + landSky;
        if (key == lineKey) return;
        lineKey = key;
        if (linePic == null) { linePic = android.graphics.Bitmap.createBitmap(1920, (int) LINE_UP + 4, android.graphics.Bitmap.Config.ARGB_8888); lineCanvas = new Canvas(linePic); }
        linePic.eraseColor(0);
        Canvas c = lineCanvas;
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        float w = SKY_R - SKY_L, deg = home ? 0.8f : 0.6f, day = soft((sky.sunHeight + 6f) / 14f), tw = Math.max(0f, 1f - Math.abs(sky.sunHeight) / 14f);
        c.save();
        c.translate(0f, LINE_UP);
        c.clipRect(0f, -LINE_UP, 1920f, 2f);
        android.graphics.Path a = new android.graphics.Path(), b = new android.graphics.Path();
        for (int i = 0; i <= 240; i++) {
            float x = i * 8f, f = (x - SKY_L) / w, up = -sky.sunOn(f) * deg, mn = -sky.moonAt(f) * deg;
            if (i == 0) { a.moveTo(x, up); b.moveTo(x, mn); } else { a.lineTo(x, up); b.lineTo(x, mn); }
        }
        for (int d = -1; d <= 1; d++) {
            float mid = SKY_L + w * (d + dNoon()), far = 455f, tall = (home ? 118f : 92f) / far;
            android.graphics.RadialGradient rg = new android.graphics.RadialGradient(mid, 0f, far,
                    new int[] {thin(0xFFFFE29A, 150f), thin(0xFFFFC27A, 118f), thin(0xFFFF9E70, 66f), thin(blend(0xFFC0617A, 0xFFFF8F7A, day), 26f), thin(0xFFB0607A, 7f), thin(0xFFB0607A, 0f)},
                    new float[] {0f, 0.24f, 0.46f, 0.68f, 0.86f, 1f}, android.graphics.Shader.TileMode.CLAMP);
            fieldSquash.setScale(1f, tall, mid, 0f);
            rg.setLocalMatrix(fieldSquash);
            q.setShader(rg); q.setAlpha(Math.round(255f * (d == 0 ? 0.5f + 0.5f * day : 0.5f)));
            c.drawRect(mid - far, -LINE_UP, mid + far, 0f, q);
        }
        if (tw > 0f) {        // dawn and dusk lie along the line either side of the sun
            float sx = SKY_L + w * sky.dayFraction;
            android.graphics.RadialGradient rg = new android.graphics.RadialGradient(sx, 0f, 820f, new int[] {thin(0xFFFF7A30, 96f * tw), thin(0xFFFF7A30, 40f * tw), 0x00FF7A30}, new float[] {0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP);
            fieldSquash.setScale(1f, 0.055f, sx, 0f);
            rg.setLocalMatrix(fieldSquash);
            q.setShader(rg); q.setAlpha(255);
            c.drawRect(0f, -60f, 1920f, 0f, q);
        }
        q.setShader(null);
        if (HER_LAND && landSky >= 0) {
            q.setColor(blend(t.line, landInk, 0.2f));
            for (int d = -1; d <= 1; d++) { c.save(); c.translate(d * w, -HORIZON); c.drawPath(land, q); c.restore(); }      // the land goes right round, so its ends meet
        }
        q.setStyle(Paint.Style.STROKE);
        c.save(); c.clipRect(0f, -LINE_UP, 1920f, 0f);
        q.setColor(t.ink); q.setAlpha(96); q.setStrokeWidth(1.5f); c.drawPath(b, q);
        q.setColor(sunInk()); q.setAlpha(175); q.setStrokeWidth(2f); c.drawPath(a, q);
        c.restore();
        q.setColor(t.inkMuted); q.setAlpha(170); q.setStrokeWidth(BORDER_W);
        if (weather.known && weather.tempC < 0f) q.setPathEffect(FROST);
        c.drawLine(0f, 0f, 1920f, 0f, q);
        c.restore();
        // One long fade over everything: full under today, half gone by midnight, nothing at the glass. A shelf has its clock and its name at the ends, so there it goes sooner.
        Paint m = new Paint();
        m.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
        m.setShader(new android.graphics.LinearGradient(0f, 0f, 1920f, 0f, new int[] {0x00000000, 0x24000000, 0x82000000, 0xE0000000, 0xFF000000, 0xFF000000, 0xE0000000, 0x82000000, 0x24000000, 0x00000000},
                home ? new float[] {0f, 0.07f, 0.17f, 0.27f, 0.36f, 0.64f, 0.73f, 0.83f, 0.93f, 1f} : new float[] {0.16f, 0.2f, 0.26f, 0.32f, 0.39f, 0.61f, 0.68f, 0.74f, 0.8f, 0.84f}, android.graphics.Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, 1920f, LINE_UP + 4f, m);
    }
    private float dNoon() { return (float) sky.noonF; }

    @Override
    public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (!has) { aimKeys = 0; thrustAt = -1L; padAim = false; padThrust = 0f; comet.setBooster(0f, 0f, false); }
        if (has) Fetch.refresh(getContext(), shardBack);      // back from a game: its saves go to the Shard (spec 059)
        if (has) liven(); else { removeCallbacks(idleLife); removeCallbacks(idleJump); idleQueued = false; friend.at = 0; idleWho = -1; if (sound != null) sound.stopOdd(); }
        removeCallbacks(skyTick);
        removeCallbacks(frame);
        removeCallbacks(idleBlink);
        if (!has && magicWent > 0) {        // covered by the app we asked for: note how long it took, and shut the shelf under it a moment later
            int lag = (int) (SystemClock.uptimeMillis() - magicWent);
            android.content.SharedPreferences pr = getContext().getSharedPreferences("lag", 0);
            String k = String.valueOf(pkgAt[focusRow][focusCol]);
            if (lag < 2000) pr.edit().putInt(k, pr.contains(k) ? (pr.getInt(k, 0) + lag) / 2 : lag).apply();
            Log.w(TAG, "magic: covered " + lag + " ms after asking, " + (SystemClock.uptimeMillis() - magicAt) + " ms after the press (the cut is at " + (int) Magic.CUT + ")");
            removeCallbacks(magicEnd); postDelayed(magicEnd, 1500);      // well after the app has covered us: sooner, the goodbye showed (seen on the virtual telly)
        } else if (magicAt > 0) { boolean went = magicWent > 0; magicStop(); if (went) { lock(); leaveAt = 0; } }      // back so soon: never onto the shelf they left
        if (!has && magicWent == 0) { lock(); closing = 0; iris = lifeOpen = consOpen = jagOpen = psxOpen = skyOpen = false; skyAt = footAt = -1; if (moment != CLOSED) { running = false; moment = NONE; } }
        removeCallbacks(hintGo);
        hintAt = 0;
        if (has && person < 0) postDelayed(hintGo, 2000);
        if (has && sound == null) sound = new Sound();
        if (!has && sound != null) { sound.release(); sound = null; }
        long now = SystemClock.elapsedRealtime();
        if (!has) leftAt = now;
        removeCallbacks(pipLook);
        front = has ? this : front;
        if (has) { Mic.ear(this); Mic.watch(getContext()); warmEar(); if (waiting != null) { final String w = waiting; waiting = null; post(new Runnable() { @Override public void run() { heard(w); } }); } } else Mic.stay = false;      // the ear and the stick's word list stay for their time: Over
        if (has) {
            postDelayed(pipLook, 250); pipAgain = 0;
            gustAt = SystemClock.uptimeMillis();   // show the weather moving for a second and a half
            if (now - leftAt > 60000L && skyAt < 0) { flareAt = SystemClock.uptimeMillis() + 500L; postInvalidateDelayed(520L); }   // back after a while: one flash of the day's light
            skyTick.run();
            if (moment != CLOSED && now - leftAt > LONG_AWAY_MS) play(WAKE, focusCol);
            else if (running) post(frame);
        }
    }

    /**
     * The remote was pressed. dRow is -1 for up, +1 for down; dCol is -1 for left,
     * +1 for right; the other one is 0. Stop at the edges, like a wall.
     */
    private void moveFocus(int dRow, int dCol) {
        if (rowCount() == 0) return;
        int oldRow = focusRow, oldCol = focusCol;
        focusRow = Math.max(0, Math.min(rowCount() - 1, focusRow + dRow));
        focusCol = Math.max(0, Math.min(tilesInRow(focusRow) - 1, focusCol + dCol));
        boolean moved = focusRow != oldRow || focusCol != oldCol;
        if (moved && person >= 0) { glideX = tileX(oldCol); glideY = rowY[oldRow]; glideAt = SystemClock.uptimeMillis(); glideR = oldRow; glideC = oldCol; }
        if (moved && person < 0) { fromCol = oldCol; morph(); }      // the colour passes from one person to the next
        play(moved ? BLINK : BUMP, focusCol);   // a wall: lean into it and bounce back
        sound(moved ? Sound.MOVE : Sound.BUMP);
    }

    /** A direction was pressed while we wait for the grown-up code. All four presses are taken before we answer. */
    private void codeKey(int key) {
        if (codePos == 0) codeGood = true;
        if (key != Apps.CODE[codePos]) codeGood = false;
        if (++codePos < Apps.CODE.length) return;
        codePos = 0;                                       // the slots empty, with no motion
        if (codeGood) { wrong = 0; play(HOP, asking); return; }   // in, with the same hop a child gets
        line = WRONG[Math.min(2, wrong)];
        watching = wrong > 0;                              // from the second try, the couch turns to look
        play(++wrong == 1 ? BLINK : wrong == 2 ? SQUINT : wrong == 3 ? EFFORT : CLOSED, asking);
        sound(wrong > 3 ? Sound.CLOSED : Sound.WRONG);
    }

    /**
     * Home pressed (Laurie, 12 Dec: "home should go back to whatever user is logged in").
     * Coming back from an app, the shelf of whoever is on opens again — for everyone, grown-ups
     * included, so this reopens what lock() just put away (no frame is drawn between the two).
     * Home while already on the couch goes up one step: shelf to people. Told apart by how long
     * we were gone: a Home press on the couch bounces back through the stock home in about 270 ms,
     * an app visit lasts seconds to hours. A kid's shelf was never put away, so for them the first
     * branch changes nothing. specs/012.
     */
    void home() {
        long away = SystemClock.elapsedRealtime() - leftAt;
        // leftAt == 0 means a fresh instance that nobody ever left (measured on the virtual telly,
        // 12 Dec: a recreated activity would otherwise count "away" from boot and open a shelf).
        if (away > BOUNCE_MS && leftAt > 0 && person < 0 && wasOn >= 0 && !(Apps.LOCK && Apps.GROWN_UP[wasOn])) { person = wasOn; build(); }   // with the code on, Home never walks round it (045)
        else if (away <= BOUNCE_MS && person >= 0) leave();
        play(BLINK, focusCol);
        invalidate();
    }

    /** Longer than any Home bounce (measured 270 ms), shorter than any real visit to an app. */
    private static final long BOUNCE_MS = 4000;

    @Override
    public boolean onKeyDown(int key, KeyEvent e) {
        if (leaveAt > 0) { removeCallbacks(out); out.run(); }
        settle();
        if (order != null) {                  // a spoken order is waiting: Back takes it back, OK hurries it, anything else lets it go
            removeCallbacks(orderGo);
            if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) { orderGo.run(); return true; }
            order = null; orderAt = -100000L; invalidate();
            if (key == KeyEvent.KEYCODE_BACK) { sound(Sound.BUMP); return true; }
        }
        orderAt = -100000L;
        if (nightAt > 0) { nightAt = 0; play(WAKE, focusCol); invalidate(); }
        if (key == KeyEvent.KEYCODE_BACK && pip != null && (e.getRepeatCount() == 1 || e.getRepeatCount() == 0 && person < 0 && asking < 0 && !lifeOpen && !consOpen && !skyOpen && skyAt < 0 && footAt < 0)) {
            if (HomeService.shutPip(null)) { line = ""; sound(Sound.LAND); return true; }
        }
        if (key == KeyEvent.KEYCODE_BACK && e.getRepeatCount() > 0) return true;      // a held Back is one Back: its repeats used to stop the music
        if (key == KeyEvent.KEYCODE_ESCAPE) key = KeyEvent.KEYCODE_BACK;      // a keyboard's Escape is the remote's Back
        if (friend.gazing()) {      // the controller's shoulder buttons are the remote's REW and FF; its + is Menu
            if (key == KeyEvent.KEYCODE_BUTTON_L1) key = KeyEvent.KEYCODE_MEDIA_REWIND;
            else if (key == KeyEvent.KEYCODE_BUTTON_R1) key = KeyEvent.KEYCODE_MEDIA_FAST_FORWARD;
            else if (key == KeyEvent.KEYCODE_BUTTON_START) key = KeyEvent.KEYCODE_MENU;
        }
        if (friend.gazing() && (key == KeyEvent.KEYCODE_MEDIA_REWIND || key == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD)) {
            long n = SystemClock.uptimeMillis();
            advanceFlight(n);
            float before = comet.speed();
            int change = key == KeyEvent.KEYCODE_MEDIA_REWIND ? -Comet.SPEED_STEP_PERCENT : Comet.SPEED_STEP_PERCENT;
            comet.setSpeed((Math.round(before * 100f) + change) / 100f);
            friend.touch(n);
            if (comet.speed() != before) {
                cometPaceLabel = "Comet · " + Math.round(comet.speed() * 100f) + "%";
                paceAt = n;
                sound(Sound.MOVE);
            }
            invalidate();
            return true;
        }
        // Kids mode (046), before anything else can pass the key on: with nobody we may tell playing, a media key
        // stops here. Left unhandled, Android gives it to whatever is playing (seen on the stick, twice).
        if ((key >= KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE && key <= KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
                || key == KeyEvent.KEYCODE_MEDIA_PLAY || key == KeyEvent.KEYCODE_MEDIA_PAUSE) && kidsKeep()) return true;
        pressedAt = SystemClock.elapsedRealtime();
        if (magicAt > 0 && (key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN || key == KeyEvent.KEYCODE_VOLUME_MUTE)) return false;
        if (magicAt > 0) {      // Back calls it off; after the app has been asked for, it shuts the shelf, so a slow app never means a dead remote
            if (key == KeyEvent.KEYCODE_BACK) { boolean went = magicWent > 0; magicStop(); if (went) { lock(); leaveAt = 0; } }
            else if (Magic.BONK && magicWent == 0 && (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_BUTTON_A)) bonkSkip();
            return true;
        }
        liven();
        if (consOpen && ballOpen && (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ENTER
                || key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_CENTER)) return ballKey(key, e);
        if ((psxOpen || jagOpen) && (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ENTER
                || key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_CENTER)) {
            final boolean jag = jagOpen;
            if (!jag && fanOn) return fanKey(key, e);
            final String[][] games = jag ? Apps.JAGUAR : slots();
            int at = jag ? jagAt : psxAt, was = at, n = games.length;
            if (key == KeyEvent.KEYCODE_BACK) { jagOpen = psxOpen = false; Covers.drop(); invalidate(); return true; }
            if (key == KeyEvent.KEYCODE_DPAD_LEFT) { if (at > 0) at--; }
            else if (key == KeyEvent.KEYCODE_DPAD_RIGHT) { if (at < n - 1) at++; }
            else if (key == KeyEvent.KEYCODE_DPAD_UP) { if (at >= COV_COLS) at -= COV_COLS; }
            else if (key == KeyEvent.KEYCODE_DPAD_DOWN) { if (at / COV_COLS < (n - 1) / COV_COLS) at = Math.min(n - 1, at + COV_COLS); }
            else if (e.getRepeatCount() > 0) return true;
            else {
                if (!jag && slotGames[at].length > 1) fanOpen(at);
                else if (!jag && Fetch.isShard(games[at][1])) fetchOne(games[at][0], games[at][1], true);
                else playShelf(jag, games[at][0], games[at][1]);
                invalidate(); return true;
            }
            if (at != was) {
                long nt = SystemClock.uptimeMillis();
                covFrom = covRow(nt); covTo = Math.max(0f, Math.min(Math.max(0, (n - 1) / COV_COLS - COV_ROWS + 1), covTo)); int row = at / COV_COLS;
                if (row < covTo) covTo = row; else if (row > covTo + COV_ROWS - 1) covTo = row - COV_ROWS + 1;
                covAt = nt; tiltFrom(at % COV_COLS - was % COV_COLS, row - was / COV_COLS); sound(Sound.MOVE);
            } else if (e.getRepeatCount() == 0) sound(Sound.BUMP);
            if (jag) jagAt = at; else psxAt = at;
            invalidate(); return true;
        }
        if (consOpen && (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ENTER
                || key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_CENTER)) {
            int was = consAt;
            pads();
            int pos = CARD_POS[consAt];      // move by place on the screen; consAt stays the card (its place in Apps.MACHINES)
            if (key == KeyEvent.KEYCODE_DPAD_LEFT) { if (pos % 5 > 0) consAt = POS_CARD[pos - 1]; }
            else if (key == KeyEvent.KEYCODE_DPAD_RIGHT) { if (pos % 5 < 4 && pos < CARDS - 1) consAt = POS_CARD[pos + 1]; }
            else if (key == KeyEvent.KEYCODE_DPAD_UP) { if (pos > 4) consAt = POS_CARD[pos - 5]; }
            else if (key == KeyEvent.KEYCODE_DPAD_DOWN) { if (pos < 5) consAt = POS_CARD[Math.min(CARDS - 1, pos + 5)]; }
            else if (e.getRepeatCount() > 0) return true;
            else if (key == KeyEvent.KEYCODE_BACK) { consOpen = jagOpen = psxOpen = false; invalidate(); return true; }
            else if (consAt <= JAG && consGo[consAt] != null && (consAt == 4 || consAt == JAG || consAt < SHELVES && Apps.shelf[consAt].length > 0)) {
                if (consAt < SHELVES) { psxOf = consAt; Apps.scan(getContext()); }
                final String[][] games = consAt == JAG ? Apps.JAGUAR : consAt < SHELVES ? slots() : Apps.shelf[consAt];
                if (games.length == 0) {
                    consLine = Apps.romsShut ? "I may not look in the games folder yet. The Mac can allow it." : "No games yet. Put .chd files in RetroArch/roms/ps1.";
                    sound(Sound.BUMP); invalidate(); return true;
                }
                // The shelf opens on the game last played from it.
                String lastOne = getContext().getSharedPreferences("shelf", 0).getString(Apps.MACHINES[consAt][4], "");
                int at = 0; for (int i = 0; i < games.length; i++) if (games[i][0].equals(lastOne)) at = i;
                if (consAt < SHELVES) at = slotWith(lastOne, at);      // last played from inside a stack: the shelf opens on that stack
                if (consAt == JAG) { jagOpen = true; jagAt = at; } else { psxOpen = true; psxAt = at; fanOn = false; }
                covOpen(); covFrom = covTo = Math.max(0, Math.min(at / COV_COLS, (games.length - 1) / COV_COLS - COV_ROWS + 1));
                sound(Sound.LAND); invalidate(); return true;
            } else if (consGo[consAt] != null) {
                try {
                    getContext().startActivity(consGo[consAt]);
                    ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    carry(person, Apps.MACHINES[consAt][0], Apps.MACHINES[consAt][2]);
                    opened(person, Apps.MACHINES[consAt][0], Apps.MACHINES[consAt][2]);
                    lock();
                } catch (RuntimeException refused) { consGo[consAt] = null; consLine = "It would not open."; }
                invalidate();
                return true;
            } else {
                consLine = consAt < PCG ? "Not set up. It needs RetroArch on the stick, and games you own."
                        : "Not set up. It would play from the Shard, with games you own.";
                sound(Sound.BUMP); invalidate(); return true;
            }
            if (was != consAt) { tiltFrom(CARD_POS[consAt] % 5 - CARD_POS[was] % 5, CARD_POS[consAt] / 5 - CARD_POS[was] / 5); consLine = ""; sheenAt = SystemClock.uptimeMillis(); sound(Sound.MOVE); }
            else if (e.getRepeatCount() == 0) sound(Sound.BUMP);
            invalidate();
            return true;
        }
        if (lifeOpen && (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_MENU || key == KeyEvent.KEYCODE_ENTER
                || key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_CENTER)) {
            // The vegetable basket (spec 041): Menu goes calendar, list, vegetables, calendar, and opens them at once (17 Dec 2026).
            if (vegAt >= 0 && !almMoon) {
                int cols = Veg.columns(), n = Veg.count(), was = vegPick;
                if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_MENU) { vegAt = -1; sound(Sound.MOVE); }
                else {
                    if (key == KeyEvent.KEYCODE_DPAD_LEFT && vegPick % cols > 0) vegPick--;
                    else if (key == KeyEvent.KEYCODE_DPAD_RIGHT && vegPick % cols < cols - 1 && vegPick < n - 1) vegPick++;
                    else if (key == KeyEvent.KEYCODE_DPAD_UP && vegPick >= cols) vegPick -= cols;
                    else if (key == KeyEvent.KEYCODE_DPAD_DOWN && vegPick + cols < n) vegPick += cols;
                    else if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) return true;
                    sound(was != vegPick ? Sound.MOVE : Sound.BUMP);
                }
                invalidate();
                return true;
            }
            // The person's list (specs/034): Menu steps into it and out; there, up and down choose, OK ticks.
            if (todoAt >= 0 || key == KeyEvent.KEYCODE_MENU && !almMoon) {
                if (e.getRepeatCount() > 0) return true;
                if (todoAt < 0) { if (todoN > 0) todoAt = 0; else vegAt = 1; sound(Sound.MOVE); }
                else if (key == KeyEvent.KEYCODE_DPAD_UP) { if (todoAt > 0) { todoAt--; sound(Sound.MOVE); } }
                else if (key == KeyEvent.KEYCODE_DPAD_DOWN) { if (todoAt < todoN - 1) todoAt++; else { todoAt = -1; vegAt = 1; } sound(Sound.MOVE); }
                else if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) { todoDone[todoAt] = !todoDone[todoAt]; todoSave(todoWho); sound(Sound.LAND); }
                else if (key == KeyEvent.KEYCODE_BACK) todoAt = -1;
                else if (key == KeyEvent.KEYCODE_MENU) { todoAt = -1; vegAt = 1; sound(Sound.MOVE); }
                invalidate();
                return true;
            }
            // The almanac: left and right walk a day, up and down a week; OK opens the whole moon; Back goes out.
            int step = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : key == KeyEvent.KEYCODE_DPAD_RIGHT ? 1
                    : key == KeyEvent.KEYCODE_DPAD_UP ? -7 : key == KeyEvent.KEYCODE_DPAD_DOWN ? 7 : 0;
            if (step != 0) {
                if (Math.abs(almOff + step) > 400) return true;
                float fx = pillFromX + (pillX - pillFromX) * morph, fy = pillFromY + (pillY - pillFromY) * morph;
                int was = almMonth;
                almOff += step;
                almanac(); bakeStrip();
                boolean snap = was != almMonth || e.getRepeatCount() > 0;    // a new month, or a held key: no glide
                pillFromX = snap ? pillX : fx; pillFromY = snap ? pillY : fy;
                if (e.getRepeatCount() == 0) { sound(Sound.MOVE); morph(); } else invalidate();
            } else if (e.getRepeatCount() > 0) return true;
            else if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) { almMoon = !almMoon; sound(Sound.LAND); morph(); }
            else if (almMoon) { almMoon = false; morph(); }
            else { lifeOpen = false; shut(1); }
            return true;
        }
        if (key == KeyEvent.KEYCODE_F12 || key == KeyEvent.KEYCODE_F11) { Mic.listen(this, key == KeyEvent.KEYCODE_F11); return true; }   // TEST: specs/014 section 6
        // Play/Pause, Rewind and Fast-forward are not ours to handle: skyTick told the window which player we
        // mean, and Android delivers the button under its own name. Sent under ours, NTS refuses it: apps
        // cannot see each other since Android 11, so it thinks gra-phene does not exist (specs/011).
        if (key >= KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE && key <= KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
                || key == KeyEvent.KEYCODE_MEDIA_PLAY || key == KeyEvent.KEYCODE_MEDIA_PAUSE) {
            // Kids mode (046): with nobody to hand the key to, Android would give it to whatever is playing anyway
            // (seen on the stick: Play/Pause from the top view started a grown-up's video). So the key stops here.
            if (kidsKeep()) return true;
            // No player left to hand the key to, but we heard one before it went: Play opens that app again.
            if (music.now == null && remembered() && e.getRepeatCount() == 0
                    && (key == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || key == KeyEvent.KEYCODE_MEDIA_PLAY)) { reopen(); return true; }
            removeCallbacks(skyTick);         // the app answers in its own time (NTS: 300 ms): look again once,
            postDelayed(skyTick, 700);        // one drawing, and the tick books its own next minute from there
        }
        if (key == KeyEvent.KEYCODE_CHANNEL_UP || key == KeyEvent.KEYCODE_CHANNEL_DOWN) {
            int dir = key == KeyEvent.KEYCODE_CHANNEL_UP ? -1 : 1;
            if (asking >= 0) return true;
            // On the people screen the channel keys step along the people (Laurie, 13 Dec 2026: they did nothing).
            if (person < 0) return onKeyDown(dir < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT, e);
            int next = (person + dir + Apps.PEOPLE.length) % Apps.PEOPLE.length;
            if (Apps.LOCK && Apps.GROWN_UP[next]) return true;    // cannot skip into a locked shelf
            spot[person] = place();
            int col = focusCol;
            person = next; build(); wipe(next, 800f); irisX = irisCX = LEFT + 14f; irisY = markY() + 4f + P_EYE_Y[next & 3] * 0.17f;   // from shelf to shelf it opens out of their mark
            focusCol = rowCount() > 0 ? Math.min(col, label[0].length - 1) : 0;   // keep roughly the same column
            readSky(); invalidate();
            return true;
        }
        if (key == KeyEvent.KEYCODE_MENU) {
            if (friend.gazing()) { if (e.getRepeatCount() == 0) gazeEarth(SystemClock.uptimeMillis()); return true; }
            // Menu on the Earth goes back to the stars: there was no way back but Back, Up, Up, OK (tester, 21 Dec 2026).
            if (gazed && friend.on() && friend.word > 0 && starry()) { if (e.getRepeatCount() == 0) gaze(SystemClock.uptimeMillis()); return true; }
            if (person >= 0) { leave(); readSky(); invalidate(); return true; }
            // On the people screen Menu opens the life panel, the slide-over (Laurie, 19 Dec 2026: "get it back to what it used to do").
            // It used to act as OK, which she found wrong. Menu again, or Back, closes it (handled above).
            if (e.getRepeatCount() > 0 || friend.on() || skyOpen) return true;
            footAt = 1; footOk(); return true;
        }
        if (person == 0 && rowCount() == 0 && Steps.ON && steps.load(getContext())) {
            if (steps.handleKey(key, e.getRepeatCount(), SystemClock.uptimeMillis())) {
                sound(key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER ? Sound.LAND : Sound.MOVE);
                invalidate();
                return true;
            }
            if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                    || key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_RIGHT) return true;
        }
        if (key != KeyEvent.KEYCODE_BACK && key != KeyEvent.KEYCODE_ENTER
                && (key < KeyEvent.KEYCODE_DPAD_UP || key > KeyEvent.KEYCODE_DPAD_CENTER)) return super.onKeyDown(key, e);
        if (friend.on() && !skyOpen) { friend.at = 0; sound.stopOdd(); }
        if (friend.on()) { if (e.getRepeatCount() == 0) friendKey(key); return true; }
        if (skyOpen) { bigKey(key, e.getRepeatCount()); return true; }
        lastKey = key;
        held = e.getRepeatCount();
        removeCallbacks(hintGo);
        hintAt = 0;
        if (person < 0 && (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT)) postDelayed(hintGo, 2000);
        // Held OK on a person (the tap's hop is still in the air): carry on where they left off.
        // Checked before the hop guard below, which would swallow the repeat (spec 017).
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && e.getRepeatCount() > 0) {
            return true;    // a repeat never restarts or kills a moment (it used to freeze a refusal half-way)
        }
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && person < 0) { removeCallbacks(heldOk); postDelayed(heldOk, HELD_MS); }
        removeCallbacks(idleBlink);
        idleBlinkFired = false;
        boolean closed = running && moment == CLOSED;
        if (running && (moment == HOP || moment == HOLD) || closed && key != KeyEvent.KEYCODE_BACK) return true;
        if (!closed) { removeCallbacks(frame); running = false; moment = NONE; }
        switch (key) {
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (asking >= 0) { if (e.getRepeatCount() == 0) codeKey(key); break; }
                if (skyKey(key)) break;
                if (person >= 0 && rowCount() == 0) friendLook = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1;   // they look where you point
                if (person < 0) line = "";
                moveFocus(key == KeyEvent.KEYCODE_DPAD_UP ? -1 : key == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0,
                          key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : key == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0);
                break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                if (footAt >= 0 && asking < 0) { if (e.getRepeatCount() == 0) footOk(); break; }
                if (skyAt >= 0) { if (e.getRepeatCount() == 0) openSky(); return true; }   // OK on a mark opens the big sky
                if (person >= 0 && rowCount() == 0 && skyAt < 0 && asking < 0 && e.getRepeatCount() == 0) {   // an empty shelf: OK pokes its person
                    pokeN++; pokeLanded = false; pokeAt = SystemClock.uptimeMillis(); sound(Sound.MOVE); invalidate(); return true;
                }
                if (e.getRepeatCount() > 0 || asking >= 0 || rowCount() == 0 || skyAt >= 0) return true;
                if (person < 0) {
                    // Someone picked a person. A child goes straight in. A grown-up is asked for the code.
                    if (Apps.LOCK && Apps.GROWN_UP[focusCol]) {
                        if (Apps.CODE.length == 0) { line = "Locked. Ask a grown-up."; play(NOPE, focusCol); break; }
                        asking = focusCol; codePos = 0; line = "";
                    }
                    else play(HOP, focusCol);                // one small hop, then in
                    break;
                }
                if (consoleAt[focusRow][focusCol] == BALL) { football(); break; }
                if (consoleAt[focusRow][focusCol] > 0) {
                    consoles();
                    consAt = new int[] {4, 2, 3, 8}[(consoleAt[focusRow][focusCol] - 1) & 3];   // the machine whose tile it was; Retro games opens on PlayStation 1, first on screen (19 Dec 2026)
                    break;
                }
                if (launch[focusRow][focusCol] != null) {
                    if (android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS.equals(
                            launch[focusRow][focusCol].getAction())) {
                        magicStop();
                        openTile();
                        break;
                    }
                    if (!Magic.ON) { openTile(); break; }
                    magicAt = SystemClock.uptimeMillis(); magicWent = 0L;
                    magicX = LEFT + (tileX(focusCol) + TILE_W / 2f - LEFT) * shelfK; magicY = shelfY(rowY[focusRow] + TILE_H / 2f);
                    if (!Magic.BONK) sound(Sound.LAND);
                    bonkNote = 0; crackHeard = false; bonk.newCracks(); if (sound != null) sound.prime(getContext(), "bonk_crack");
                    // Asked for a little early, by as long as this app took to appear the last times, so that it appears at the cut (the bonk: as the doors open).
                    int lag = getContext().getSharedPreferences("lag", 0).getInt(String.valueOf(pkgAt[focusRow][focusCol]), 150);
                    postDelayed(magicGo, (long) (Magic.BONK ? Bonk.APP : Magic.CUT) - Math.min(450, lag));
                    invalidate();
                }
                break;
            case KeyEvent.KEYCODE_BACK:
                // Back steps out: out of the code, then out of a shelf. On the first screen it goes nowhere,
                // because there is nothing behind the launcher.
                if (asking >= 0) { asking = -1; watching = false; line = ""; break; }
                if (skyOpen) { skyOpen = false; shut(2); break; }                                  // Back shrinks the big sky first
                if (skyAt >= 0 || footAt >= 0) { skyAt = footAt = -1; glowSoft(); break; }   // Back puts the big sky away first
                if (person >= 0) { leaveSoon(); break; }
                // Back on the top view: if something is playing or paused, stop it all and dismiss PiP
                // (Laurie, 14 Dec 2026: "a button to turn off picture in picture", "ruthless app killer").
                if (music.now != null || music.again != null) {
                    music.stopAll();
                    readMusic();
                    line = "stopped";
                    sound(Sound.LAND);
                    break;
                }
                play(LEAN, focusCol);
                sound(Sound.BUMP);
                break;
            default:
                return super.onKeyDown(key, e);
        }
        removeCallbacks(idleLock);
        if (asking >= 0) postDelayed(idleLock, CODE_IDLE_MS);
        else if (person >= 0 && Apps.GROWN_UP[person]) postDelayed(idleLock, GROWN_UP_IDLE_MS);
        readSky();     // a key press is the moment to look at the clock again
        if (Mic.ALWAYS) Mic.touched = SystemClock.elapsedRealtime();
        else if (!Mic.watching) Mic.away(getContext());      // the button cannot be watched for: the old way, 20 s after a key
        warmEar();
        twinkle++; still = 0;     // and to re-light the stars
        long now = SystemClock.uptimeMillis();
        burst = now - lastPress < 2000 ? Math.min(4, burst + 1) : 0;   // quick presses light more of them
        lastPress = now;
        invalidate();  // one press, one frame
        return true;
    }

    @Override
    protected void onDraw(Canvas g) {
        final Theme t = theme;
        final boolean night = t == Theme.NIGHT;
        final long t0 = System.nanoTime();
        if (magicAt > 0 && person >= 0 && rowCount() > 0) magicDraw(g, t);
        else if (consOpen && ballOpen) balls(g);
        else if (consOpen) { if (!(psxOpen && fanHides())) cons(g); if (jagOpen) jag(g); if (psxOpen) psx(g); }      // an open fan's backdrop covers the whole screen: the cards under it are not drawn, and their drifting light books no drawings
        else if (lifeOpen) { g.drawBitmap(soft, 0f, 0f, null); life(g, t); }
        else {
            skyWatch();
            float bm = bigM();
            if (bm <= 0f || bm >= 1f) leaf.drop();
            if (bm <= 0f) scene(g, t);
            else {
                // The zoom: the light stays; everything above the day line leaves upward and everything below it
                // downward, while the line itself grows into the middle (bigSky draws it at every stage).
                under(g);
                float hy = HORIZON + (person < 0 ? 300f : 0f), e = Math.min(1f, bm * 1.5f);
                if (e < 1f) {                                  // from two thirds of the way both halves are off the screen: nothing to draw
                    noField = inBig = true;
                    boolean kept = leaf.ready(g);
                    if (kept && (!leaf.kept() || SystemClock.uptimeMillis() - leaf.at > 260L)) { scene(leaf.open(SystemClock.uptimeMillis()), t); leaf.shut(); }     // both halves are the same picture: drawn once or twice in the whole move, and slid by the chip
                    g.save(); g.translate(0f, -e * (hy + 60f)); g.clipRect(0f, -2000f, 1920f, hy); if (kept) leaf.show(g); else scene(g, t); g.restore();
                    g.save(); g.translate(0f, e * (1090f - hy)); g.clipRect(0f, hy, 1920f, 3000f); if (kept) leaf.show(g); else scene(g, t); g.restore();
                    noField = inBig = false;
                }
                bigSky(g, t, bm);
            }
            // While the light is on the move, keep making new skies and keep drawing; once more when it stops.
            if (skyBusy() && hasWindowFocus()) { skySettle = true; glowSoft(); postInvalidateOnAnimation(); }
            else if (skySettle) { skySettle = false; glowSoft(); }
            if (closing == 1) {                      // the life view lifts off: it fades, six drawings
                // The soft scene fades; the words cut hard. (A fade of the whole view needed a spare screen: 8 MB.)
                fadeP.setAlpha(Math.round(255f * left()));
                g.drawBitmap(soft, 0f, 0f, fadeP);
            }
        }
        if (moment == HOP && running && person < 0 && !skyOpen && !lifeOpen && !consOpen) {       // it used to cut to the colour; now the colour is the person, growing (Laurie, 16 Dec 2026: "it does suddenly change color")
            float fu = (SystemClock.uptimeMillis() - mStart - HOP_E[mover & 3] - 130f) / (FLOOD + 40f);
            if (fu > 0f) flood(g, mover, px(mover), P_TOP, 1f, fu);
        }
        if (leaveAt > 0 && person >= 0) { flood(g, person, LEFT + 14f, markY() + 4f, 0.17f, (SystemClock.uptimeMillis() - leaveAt) / LEAVE); invalidate(); }
        float iu = (SystemClock.uptimeMillis() - irisAt) / irisLen;
        if (iris && iu < 1f && hasWindowFocus()) {
            holeDX = holeDY = holeGrow = 0f;
            if (irisFly) {      // the same path and timing as the body below, so frame and person travel as one
                float f = ease(Math.max(0f, Math.min(1f, (iu - 0.45f) / 0.5f))), sc = 1f - 0.83f * f;
                float tx = irisX + (LEFT + 14f - irisX) * f, ty = P_TOP + (markY() + 4f - P_TOP) * f;
                holeDX = tx + (irisCX - irisX) * sc - irisCX;
                holeDY = ty + (irisY - P_TOP) * sc - irisY;
                holeGrow = 2.4f * (float) Math.hypot(holeDX, holeDY) * f;   // more than the distance: the shapes are not round, and the far corner is far
            }
            float far = 2500f;
            for (int k = 0; k < 5; k++) {          // five tones, the best part of it; each only as far out as the hole before it, so little is painted twice
                hole(iu * 1.2f - k * 0.05f, k);
                int tone = k == 0 ? P_COLOUR[irisWho] : k == 3 ? blend(P_COLOUR[irisWho], 0xFFFFFFFF, 0.3f) : k == 2 ? blend(P_COLOUR[irisWho], 0xFF0B1230, 0.35f) : k == 1 ? blend(P_COLOUR[irisWho], 0xFFFFFFFF, 0.6f) : P_PALE[irisWho];
                holeMost[k] = ringMost();
                System.arraycopy(ringX, 0, holeX[k], 0, RN); System.arraycopy(ringY, 0, holeY[k], 0, RN); holeTone[k] = tone;
            }
            for (int k = 4; k >= 0; k--) {
                System.arraycopy(holeX[k], 0, ringX, 0, RN); System.arraycopy(holeY[k], 0, ringY, 0, RN);
                ring(g, holeTone[k], k == 0 ? far : holeMost[k - 1] + 4f);
            }
            if (irisFly) {       // the person themself: across the colour to their mark, shrinking as they go
                float f = ease(Math.max(0f, Math.min(1f, (iu - 0.45f) / 0.5f))), sc = 1f - 0.83f * f;     // stays in the hole until the hole is wider than the body, then goes (round two: two things were moving apart)
                float tx = irisX + (LEFT + 14f - irisX) * f, ty = P_TOP + (markY() + 4f - P_TOP) * f;
                fill.setColor(P_COLOUR[irisWho]);
                g.save(); g.translate(tx, ty); g.scale(sc, sc); body(g, irisWho, 0f, 0f); g.restore();
                fill.setColor(NAVY);
                // the eyes shrink in step with the body and round off into the mark's two dots (they used to jump to round dots at once)
                float ex = EYE_RX + (2.2f - EYE_RX) * f, eh = EYE_RY + (2.2f - EYE_RY) * f, eg = EYE_GAP / 2f + (4.5f - EYE_GAP / 2f) * f;
                float ey = ty + P_EYE_Y[irisWho] * sc;
                for (int k = -1; k <= 1; k += 2) { box.set(tx + k * eg - ex, ey - eh, tx + k * eg + ex, ey + eh); g.drawOval(box, fill); }
            }
            invalidate();        // it draws itself on until it is open
        } else iris = false;
        Mic.draw(g, t.ink);
        voiceDraw(g, t);
        long ns = System.nanoTime() - t0;
        lastDrawNs = ns;
        if (ns > worstDrawNs) worstDrawNs = ns;
        draws++;
    }

    /*
     * Poke: the first thing on the children's side (spec 024, K1; Laurie, 13 Dec 2026: "time to start fleshing out
     * the kids modes, making them a bit more fun"). A shelf with no apps is not empty: its person stands on it,
     * large. OK pokes them and they answer, a different answer each time, then round again:
     *   1 a hop, with the hang at the top and a blink on landing (750 ms up and down, 208 ms blink: measured);
     *   2 a look to one side and back (417 ms out, held, 417 ms back: measured);
     *   3 two quick blinks (208 ms each: measured; the 125 ms between is a guess);
     *   4 their own trick: the triangle turns a third of the way round in the air; the others bounce twice.
     * Left and right make them look that way. The body never squashes: it moves and turns. The eyes act.
     * At rest nothing is drawn. Press, shape answers: cause and effect, for a five-year-old.
     */
    /*
     * The invitation to hold OK (spec 024 section 4, option B; Laurie, 13 Dec 2026: "I still can't see what has
     * visually enticed the user or explained to the user that a long hold will reopen the last app"). No words: the
     * person rehearses the hold, small, once. Eyes shut (125 ms), the body grows evenly to 1.12 with a pale disc of
     * their colour behind (292 ms), holds, comes back (250 ms), eyes open, and they look down at the ring and the
     * age line under their name. It starts 2 s after you arrive on a person who has something to carry on to, at
     * most twice a person until the launcher restarts. Any key stops it. Measured: the eye-shut and the look.
     * Guesses: the 2 s, the 1.12, the twice.
     */
    private long hintAt;
    private final int[] hinted = new int[4];
    private final Runnable hintGo = new Runnable() {
        @Override public void run() {
            if (hintAt == 0) {
                int i = focusCol & 3;
                if (person >= 0 || !hasWindowFocus() || running || asking >= 0 || skyAt >= 0 || footAt >= 0 || lifeOpen
                        || focusCol >= carryLine.length || carryLine[focusCol] == null || hinted[i] >= 2) return;
                hinted[i]++;
                hintAt = SystemClock.uptimeMillis();
            }
            invalidate();
            if (SystemClock.uptimeMillis() - hintAt < 1584) postDelayed(this, FRAME_MS); else hintAt = 0;
        }
    };

    private static final int[] POKE_MS = {958, 1250, 541, 958};
    private int pokeN, friendLook;
    private long pokeAt;
    private boolean pokeLanded;
    private boolean wokeUp;     // late at night, this visit: the sleeper has been woken once
    private long wakeAt;        // the poke that did it
    private boolean cross;      // draw the next eyes() as two crosses (failed); eyes() puts it down again

    /** Dillian's empty shelf: Laurie's "Steps" film, baked (see Steps). It asks for its next frame only while drawn, so leaving stops it. */
    private final Steps steps = new Steps();
    private final int[] stepsInk = new int[3];
    private void stepsDraw(Canvas g) {
        // The home screen's light on them (Laurie, 19 Dec 2026): the air's tint from shelfAir(), cooler and dimmer by moonlight,
        // and a shadow cast away from where the light stands on the day line (airX), longer and fainter as the light gets low.
        boolean moon = sky.sunHeight < -6f;
        for (int i = 0; i < 3; i++) {
            int c = i == 0 ? P_COLOUR[0] : i == 1 ? NAVY : P_PALE[0];
            if (i == 2) c = blend(c, airInk | 0xFF000000, 0.18f);
            if (moon && i == 2) c = blend(c, 0xFF7F95C8, 0.35f);
            stepsInk[i] = c;
        }
        float skew = Math.max(-1.2f, Math.min(1.2f, (960f - airX) / 700f));
        int shadow = (Math.round(255f * 0.48f * Math.max(0.45f, Math.min(1f, airS))) << 24)
                | (blend(airInk | 0xFF000000, P_COLOUR[0], 0.22f) & 0xFFFFFF);
        long due = steps.draw(g, fill, 812f, 940f, 1.15f, stepsInk, shadow, skew,
                0.3f + 0.25f * (1f - Math.min(1f, airS)), LEFT + 14f, markY() + 4f, SystemClock.uptimeMillis());
        removeCallbacks(stepsNext);                       // one frame asked for at a time, however often others draw
        if (due > 0L && !inBig && hasWindowFocus()) postDelayed(stepsNext, due);
    }
    private final Runnable stepsNext = new Runnable() { public void run() { invalidate(); } };

    private void friend(Canvas g, Theme t) {
        int w = person & 3, kind = (pokeN - 1) & 3;
        long e = SystemClock.uptimeMillis() - pokeAt;
        if (w == 0 && (kind == 0 || kind == 3)) e /= 2;      // the triangle jumps at half the others' pace, as in her films
        // Goodnight (spec 024, K7): they sleep when the sky does. After dusk (sun 6 degrees down, where the stars
        // come out) the eyes rest half shut; from ten at night to six, shut. A poke opens them for the reply and
        // they settle again over 417 ms. The first poke of a late night is a slow wake, 667 ms, and no trick.
        boolean night = sky.sunHeight < -6f, late = night && (sky.dayFraction > 0.9167f || sky.dayFraction < 0.25f);
        if (late && !wokeUp && pokeAt > 0) { wokeUp = true; wakeAt = pokeAt; }
        boolean slow = wokeUp && pokeAt == wakeAt && e < 667;
        boolean on = !slow && pokeN > 0 && pokeAt > 0 && e < POKE_MS[kind];
        float up = 0f, turn = 0f, p = e / 750f;
        float rest = late && !wokeUp ? 0f : 1f;   // shut is the one special mode (asleep, late); otherwise wide. The half-shut night rest read as wrong (Laurie, 13 Dec).                   // 1 wide, 0.4 half shut, 0 shut
        long es = e - (pokeAt == wakeAt && wokeUp ? 667 : POKE_MS[kind]);         // time since they stopped acting
        boolean settle = !on && !slow && rest < 1f && pokeAt > 0 && es >= 0 && es < 417;
        open = open2 = slow ? ease(e / 667f) : on ? 1f : settle ? 1f - (1f - rest) * ease(es / 417f) : rest;
        lookX = friendLook * LOOK;
        lookY = 0f;
        // Follow the sun (K2): at rest they look toward the sun's mark on the day line, or the moon's when it is up.
        float hi = sky.sunHeight > 0f ? sky.sunHeight : sky.moonHeight;
        if (friendLook == 0 && hi > 0f) {
            float dx = SKY_L + (SKY_R - SKY_L) * sky.dayFraction - 960f,
                  dy = HORIZON - hi * 0.6f - (800f - 2.2f * (P_SIZE - P_EYE_Y[w])),
                  d = (float) Math.sqrt(dx * dx + dy * dy);
            lookX = LOOK * dx / d; lookY = LOOK * dy / d;
        }
        if (on && kind == 0) {
            if (p < 1f) up = 54f * (1f - (2f * p - 1f) * (2f * p - 1f) * (2f * p - 1f) * (2f * p - 1f));   // quick off, a hang, quick down
            else open = open2 = Math.abs(1f - 2f * (e - 750f) / 208f);
        } else if (on && kind == 1) {
            float q = e < 417 ? ease(e / 417f) : e < 833 ? 1f : 1f - ease((e - 833f) / 417f);
            lookX = ((pokeN & 4) == 0 ? 1.7f : -1.7f) * LOOK * q + friendLook * LOOK * (1f - q);   // a big look: they are big
        } else if (on && kind == 2) {
            float b = e < 208 ? e / 208f : e < 333 ? 0f : (e - 333f) / 208f;
            open = open2 = Math.abs(1f - 2f * b);
        } else if (on) {
            p = e / 958f;
            if (w == 0) { up = 64f * (1f - (2f * p - 1f) * (2f * p - 1f) * (2f * p - 1f) * (2f * p - 1f)); turn = 120f * ease(p); }
            else up = 26f * (float) Math.abs(Math.sin(p * 2.0 * Math.PI));
        }
        if (on && !pokeLanded && (kind == 0 && e >= 750 || kind == 3 && e >= 900)) { pokeLanded = true; sound(Sound.LAND); }
        g.save();
        g.translate(960f, 800f);
        g.scale(2.2f, 2.2f);
        float top = -P_SIZE - up;
        fill.setColor(P_COLOUR[w]);
        if (turn != 0f) { g.save(); g.rotate(turn, 0f, top + P_SIZE * 2f / 3f); }
        body(g, person, 0f, top);
        if (turn != 0f) g.restore();
        cross = on && weather.offline;      // poked while the weather cannot be reached: an honest answer
        eyeLean = w == 0;
        eyes(g, 0f, top + P_EYE_Y[w], NAVY);
        g.restore();
        if ((on || slow || settle) && hasWindowFocus()) invalidate();
    }

    private void scene(Canvas g, Theme t) {
        long a0 = System.nanoTime();
        if (!noField) under(g);           // the field, with its slow glows (see glow())
        nsAir = System.nanoTime() - a0;
        if (person < 0) login(g, t);
        else { if (!inBig) shelfAir(g); grid(g, t, t == Theme.NIGHT); if (rowCount() == 0) { if (person == 0 && Steps.ON && steps.load(getContext())) stepsDraw(g); else friend(g, t); } }
        if (Motes.ON && !inBig && !plain) { motes.front(g, airInk, airX, person < 0 ? airY : HORIZON, airS); }
        pipHalo(g, t);
        // Rain on the lens: still drops round the edge while it is really raining (see Lens). Old weather gets none.
        int wet = LENS_TEST ? 14 : DROPS && weather.known ? Lens.count(weather.rainMm) : 0;
        if (wet > 0) Lens.drops(g, fill, (int) (System.currentTimeMillis() / 3600000L), wet, 1920f, 1080f);
    }
    /** The same air on a shelf: shafts down from the sun on the day line, dust in them, behind the tiles; and the nearest dust in front (see Motes.front). */
    private boolean plain;      // the picture Life's backdrop is made from: no dust in front, and no mist where there was none before, so Life stays as Laurie approved it
    private void shelfAir(Canvas g) {
        if (!Motes.ON || plain) return;
        float at = lightF(), lf = at - (float) Math.floor(at), alt = sky.sunOn(lf), sun = soft((alt + 6f) / 10f);
        long n = SystemClock.uptimeMillis();
        airAt = 0L;       // back on the people screen the light starts where it is, with no glide from here
        airX = SKY_L + (SKY_R - SKY_L) * lf; airS = Math.max(0.3f, sun);
        int c = blend(blend(skyH | 0xFF000000, lightAt(alt) | 0xFF000000, 0.5f), 0xFFFFFFFF, 0.35f);
        airInk = blend(c, 0xFFFFFFFF, 0.35f);
        motes.place((int) HORIZON);
        motes.tick(n, focusCol - 2f, blow());
        motes.mist(c, airX, HORIZON - 20f, airS * 0.8f, 0f);
        motes.dust(g, airInk, airX, HORIZON - 20f, airS, null, 0, 1, 0f);
        if (motes.moving && hasWindowFocus()) dustSoon(motes.pace > 0.45f ? 33L : 66L);
    }
    private static final boolean LENS_TEST = false;    // true shows 14 drops whatever the weather, to look at them

    /*
     * The time, as iridescent glass (Laurie, 14 Dec 2026: "glassmorphism ... sparingly on the time", "a slightly more
     * interesting font", "rainbow effects on the iridescent glassmorphism time", and chosen, "it just replaces with
     * the word now, because we are always living in now"). A serif the stick already carries. Four passes of the same
     * glyphs: a soft dark shadow so it reads on any sky; a pale rainbow body you can half see the light through; a
     * brighter upper half, as glass catches light; a hairline rim. The rainbow turns a little with every minute and
     * leans toward where the sun is. Nothing animates: it is drawn when the minute changes, like the rest.
     */
    private final Paint sunP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private android.graphics.Shader sunVeil, sunHeart, sunWake;
    private int sunKey;
    /** The sun's colour for its height, from Turner's palette: rose-ochre on the line, Naples yellow, then near white. */
    private int sunInk() { return sunInk(sky.sunHeight); }
    private static int sunInk(float h) {
        if (h < 8f) return blend(0xFFE7A27C, 0xFFF3CF8E, Math.max(0f, Math.min(1f, (h + 2f) / 10f)));
        return blend(0xFFF3CF8E, 0xFFFBF0CF, Math.min(1f, (h - 8f) / 28f));
    }
    private Typeface faceDigits;
    private Typeface face(String name) {
        try {
            int id = getResources().getIdentifier(name, "font", getContext().getPackageName());
            if (id != 0) return getResources().getFont(id);
        } catch (Throwable e) { }
        return Typeface.create("serif", Typeface.NORMAL);
    }
    private final Runnable again = new Runnable() { @Override public void run() { invalidate(); } };
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    // The ring is one paint: the colours go round, and a second paint lets them show only in a soft band. No blurring:
    // blurred rings and four blurred passes of the figures drew 10 pictures a second on the stick (measured, 14 Dec 2026).
    private static final android.graphics.RadialGradient BAND = new android.graphics.RadialGradient(0f, 0f, 100f,
            new int[] {0, 0, 0xFFFFFFFF, 0x66FFFFFF, 0}, new float[] {0f, 0.62f, 0.8f, 0.9f, 1f}, android.graphics.Shader.TileMode.CLAMP);
    /*
     * The time (Laurie, 15 Dec 2026: plain in the ordinary view, "jazzy iridescent" when she goes up to the sun,
     * "perhaps bringing back that rainbow halo, but in a more subtle manner"; glass had got "a little bit samey ...
     * maybe the stars twinkling are always sort of connected within the time"). At rest: five quiet figures. When the sky is
     * chosen they turn into windows. Through each you see a sky of jewel colours sliding by as the hours do, with its
     * own few stars, joined up like a constellation. Every minute has its own. A faint rainbow turns behind.
     */
    private int clockKey = -1, csN;
    private final android.graphics.Path clockPath = new android.graphics.Path();
    private android.graphics.Bitmap clockDim;
    private final float[] csX = new float[44], csY = new float[44];
    private final int[] csTo = new int[44];
    /** When the minute changes: the figures' outline, the soft dark behind them, and the stars that fit inside them. */
    // In the back pocket (Laurie, 16 Dec 2026): the rainbow clock with its constellations, the iridescent people, the drops on
    // the glass and the few falling strokes under the line. All still here; true brings one back. The studio is thinking.
    private static final boolean LIGHT_PEOPLE = true;      // 16 Dec 2026: people darken with the light, and the air round them shows it (rays)
    private static final boolean RAINBOW_CLOCK = false, OPAL = false, DROPS = false, RAIN_ON_LINE = false;
    // The stick's own ear (tv.graphene.ear) keeps its model in memory (about 120 MB) while we are in front and someone pressed
    // a key in the last ten minutes. Loading it takes about 6 s, so holding it for the first word only would miss that word.
    private void warmEar() { Hear.warm(getContext()); }
    private void clockSet(int key) {
        clockKey = key;
        big.setTypeface(faceDigits); big.setStyle(Paint.Style.FILL);
        big.getTextPath(clockText, 0, 5, 960f, 245f, clockPath);
        if (clockDim == null) clockDim = android.graphics.Bitmap.createBitmap(340, 130, android.graphics.Bitmap.Config.ARGB_8888);
        clockDim.eraseColor(0);
        Canvas c = new Canvas(clockDim);       // half size: it is a blur
        c.scale(0.5f, 0.5f); c.translate(-620f, -62f);
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        q.setColor(0x8C000000); q.setMaskFilter(new android.graphics.BlurMaskFilter(22f, android.graphics.BlurMaskFilter.Blur.NORMAL));
        c.drawPath(clockPath, q);
        android.graphics.Region in = new android.graphics.Region();
        in.setPath(clockPath, new android.graphics.Region(600, 60, 1320, 300));
        java.util.Random any = new java.util.Random(key);
        csN = 0;
        float left = 960f - big.measureText(clockText, 0, 5) / 2f;
        for (int d = 0; d < 5; d++) {
            float wide = big.measureText(clockText, d, 1);
            int from = csN;
            for (int k = 0; k < 500 && csN - from < (d == 2 ? 2 : 10); k++) {
                int x = (int) (left + any.nextFloat() * wide), y = 120 + any.nextInt(140);
                if (!in.contains(x - 6, y) || !in.contains(x + 6, y) || !in.contains(x, y - 6) || !in.contains(x, y + 6)) continue;
                boolean room = true;
                for (int j = from; j < csN; j++) room &= Math.hypot(csX[j] - x, csY[j] - y) > 21;
                if (room) { csX[csN] = x; csY[csN++] = y; }
            }
            for (int a = from; a < csN; a++) {       // each joined to the nearest one before it
                csTo[a] = -1;
                double near = 64;
                for (int b = from; b < a; b++) { double far = Math.hypot(csX[a] - csX[b], csY[a] - csY[b]); if (far < near) { near = far; csTo[a] = b; } }
            }
            left += wide;
        }
    }
    private void glassClock(Canvas g, Theme t) {
        int key = (clockText[0] * 1000 + clockText[1] * 100 + clockText[3] * 10 + clockText[4]) & 0xFFFF;
        if (key != clockKey) clockSet(key);
        float fu = flareU(), k = Math.max(skyOn(), fu < 0f ? 0f : 0.9f * (float) Math.sin(Math.PI * fu));
        sunP.setShader(null); sunP.setAlpha(255);
        big.setStyle(Paint.Style.FILL);
        if (!RAINBOW_CLOCK) {                 // the numbers only warm a little towards the light on the horizon
            box.set(620f, 62f, 1300f, 322f);
            g.drawBitmap(clockDim, null, box, airPaint);
            big.setColor(blend(t.ink, blend(skyH | 0xFF000000, 0xFFFFFFFF, 0.45f), 0.75f * k)); big.setAlpha(Math.round(238f + 17f * k));
            g.drawPath(clockPath, big);
            return;
        }
        if (k > 0f) {                         // the rainbow, behind: wide, thin and faint, turning with the hours
            g.save(); g.translate(960f, 192f); g.scale(4.1f, 1.75f); g.rotate(seenF() * 360f);
            ring.setAlpha(Math.round(92f * k));
            g.drawCircle(0f, 0f, 100f, ring);
            g.restore();
        }
        box.set(620f, 62f, 1300f, 322f);
        g.drawBitmap(clockDim, null, box, airPaint);
        if (k < 1f) { big.setColor(t.ink); big.setAlpha(Math.round(238f * (1f - k))); g.drawPath(clockPath, big); }
        if (k > 0f) {
            float ts = SystemClock.uptimeMillis() % 1000000L / 1000f, at = (seenF() * 1300f + ts * 9f) % 620f;
            int hor = skyH | 0xFF000000, mid = skyM | 0xFF000000;
            big.setShader(new android.graphics.LinearGradient(660f - at, 90f, 1180f - at, 428f, new int[] {0xFF5B3FC4, blend(0xFFC23F8E, hor, 0.25f), blend(0xFFEE7A4A, hor, 0.35f), 0xFFD99A34,
                    blend(0xFF2F9E96, mid, 0.2f), blend(0xFF2C62C8, mid, 0.3f), 0xFF5B3FC4}, null, android.graphics.Shader.TileMode.REPEAT));
            big.setAlpha(Math.round(244f * k));
            g.drawPath(clockPath, big);                 // the window
            big.setShader(null);
            big.setStyle(Paint.Style.STROKE); big.setStrokeWidth(2.5f); big.setColor(0xFFFFFFFF); big.setAlpha(Math.round(225f * k));
            g.drawPath(clockPath, big);                 // its edge
            big.setStyle(Paint.Style.FILL);
            stroke.setColor(0xFFFFFFFF); stroke.setStrokeWidth(1.5f); stroke.setAlpha(Math.round(105f * k));
            for (int i = 0; i < csN; i++) if (csTo[i] >= 0) g.drawLine(csX[i], csY[i], csX[csTo[i]], csY[csTo[i]], stroke);
            fill.setColor(0xFFFFFFFF);
            for (int i = 0; i < csN; i++) {
                float tw = 0.5f + 0.5f * (float) (Math.sin(ts * (1.3f + i % 5 * 0.37f) + i * 1.9f) * Math.sin(ts * 0.8f + i)), a = k * (0.5f + 0.5f * tw), rr = i % 4 == 0 ? 3.1f : 2.1f;
                fill.setAlpha(Math.round(255f * a));
                g.drawCircle(csX[i], csY[i], rr, fill);
                if (i % 4 == 0) {
                    float ray = 5f + 9f * tw;
                    stroke.setAlpha(Math.round(210f * a));
                    g.drawLine(csX[i] - ray, csY[i], csX[i] + ray, csY[i], stroke);
                    g.drawLine(csX[i], csY[i] - ray, csX[i], csY[i] + ray, stroke);
                }
            }
            fill.setAlpha(255); stroke.setAlpha(255); stroke.setStrokeWidth(BORDER_W);
            // While someone is at the sky the stars go on twinkling, for two minutes after the last key; then all is still.
            if (skyAt >= 0 && hasWindowFocus() && SystemClock.elapsedRealtime() - pressedAt < 120000L) { removeCallbacks(again); postDelayed(again, 40); }
        }
    }

    /** The login screen: nothing here moves unless a key, or a moment, asks it to. */
    private void login(Canvas g, Theme t) {
        stars(g, t, HORIZON + 300f);
        if (!inBig) moonUp(g, HORIZON + 300f, 0f);       // while the sky view opens, it draws the moon itself
        glassClock(g, t);
        text.setTextAlign(Paint.Align.CENTER);
        note.setTextSize(38f);
        note.setColor(0xFFFFFFFF);
        note.setTextAlign(Paint.Align.CENTER);
        note.setShadowLayer(12f, 0f, 1f, 0xD0000000);      // the light behind it had taken its contrast to 3.3 to 1
        // 312, was 332: its descenders touched the tallest clouds' tops (spec 040).
        if (skyAt < 0) g.drawText(date, 0, date.length(), 960f, 312f, note);     // the sky's own line takes this place when the sky is chosen: they overlapped (Laurie, 14 Dec 2026)
        // (The almanac's line lived here until 14 Dec 2026; Laurie: "move the semours manual line to the life section". See life().)
        note.clearShadowLayer();
        sky(g, t, t == Theme.NIGHT, 300f, 48f);   // the same sky as the shelves, with a moon big enough to read (014: r 48)
        int n = Apps.PEOPLE.length;
        if (!inBig) { sunMode(); rays(g, 0f); }       // while the sky view opens it draws the light and the people itself, so they are one set all the way
        for (int o = 0; o < n; o++) {
            int i = moment == HOLD ? (o == n - 1 ? mover : o < mover ? o : o + 1) : o;   // while held: the held one last
            if (inBig) { text.setColor(t.inkMuted); g.drawText(Apps.PEOPLE[i], px(i), P_TOP + P_SIZE + 103f, text); continue; }
            boolean lit = i == focusCol && skyAt < 0 && footAt < 0;   // chosen elsewhere: the person rests, so there is one cursor
            pose(i, lit);
            if (wash > 0) g.drawColor(P_COLOUR[i & 3] & 0xFFFFFF | wash << 24);
            // Watchers: eyes open, looking at the focused one (the Lottie rule: others watch)
            // (Laurie, 14 Dec 2026: "when idle, the character eyes get this strange sleepy eye vibe". Two causes, both gone:
            // the one who was last on rested half shut, and a watcher's idle blink lost its shut frames, leaving only the half-open ones.)
            if (!lit && moment != CLOSED && moment != DOZE && !(moment == BLINK && i == mover) && open < 1f) {
                open = 1f; open2 = 1f;
                lookX = focusCol > i ? LOOK * 0.5f : focusCol < i ? -LOOK * 0.5f : 0f;
            }
            float doze = shut[i & 3];
            if (doze > 0f) { open *= 1f - doze; open2 = open; lookX = lookY = 0f; }
            if (nightAt > 0) {       // "good night": one after another, along the couch, every eye closes and stays closed until a key
                long sl = SystemClock.uptimeMillis() - nightAt;
                open *= 1f - soft((sl - i * 420f) / 1300f); open2 = open; lookX = lookY = 0f;
                if (sl < 2700L) invalidate();
            }
            float hg = 0f;      // the rehearsal's growth, 0 to 1
            if (lit && hintAt > 0) {
                long he = SystemClock.uptimeMillis() - hintAt;
                hg = he < 125 ? 0f : he < 417 ? ease((he - 125) / 292f) : he < 500 ? 1f : he < 750 ? 1f - ease((he - 500) / 250f) : 0f;
                if (he < 750) open = open2 = he < 125 ? 1f - he / 125f : he < 625 ? 0f : (he - 625) / 125f;
                else lookY = LOOK * (he < 1000 ? ease((he - 750) / 250f) : he < 1300 ? 1f : 1f - ease((he - 1300) / 284f));   // down at the ring
            }
            float z = zoom * (1f + 0.12f * hg) * springOf(i, SystemClock.uptimeMillis());
            float cx = px(i) + lean, l = cx - P_SIZE / 2f, top = P_TOP + drop, bottom = top + P_SIZE, ground = P_TOP + P_SIZE;
            if (hg > 0f) {
                fill.setColor(P_PALE[i & 3]);
                fill.setAlpha(Math.round(90f * hg));
                g.drawCircle(cx, top + P_SIZE / 2f, P_SIZE * (0.5f + 0.3f * hg), fill);
                fill.setAlpha(255);
            }
            float sh = 1f + drop / (0.72f * P_SIZE);
            fill.setColor(t.tile);
            // Measured from Laurie's own files (14 Dec 2026: "the drop shadow shouldn't be right underneath ... much lower ...
            // check the source files"): there the shadow is 0.47 of the body's width and 7 times wider than tall, and its
            // middle sits up to 0.32 of the body's height below the body. Here that is 70 x 10 px, 46 px down.
            // Lower again (Laurie, 14 Dec 2026, later: "the shadows should be lower still"): now under the name, so
            // the name hangs between the body and its shadow. And "the beam of the sun should shine off of everything":
            // the shadow falls away from the sun, and the body's sun-facing edge is lit (rim, below). By night, neither.
            float lf = lightF(); lf -= (float) Math.floor(lf);
            float sunX = SKY_L + (SKY_R - SKY_L) * lf, day = Math.max(0f, Math.min(1f, (sky.sunOn(lf) + 4f) / 10f));
            float fu = flareU(), lightK = !OPAL ? 0f : Math.max(skyOn(), fu < 0f ? 0f : 0.85f * (float) Math.sin(Math.PI * fu));
            int rest = t.line;
            float cast = day * Math.max(-34f, Math.min(34f, (cx - sunX) * 0.07f));
            float under = cx + cast - ((i & 3) == 0 ? 22.5f : 0f);     // the triangle's shadow sits by the point it stands on
            box.set(under - 40f * sh, ground + 138f - 5.5f * sh, under + 40f * sh, ground + 138f + 5.5f * sh);
            if (SHADOWS) g.drawOval(box, fill);
            float tint = Math.min(1f, morph * 2f);      // 130 ms: the colour arrives on the new one as it drains from the old
            fill.setColor(lit ? blend(rest, P_COLOUR[i & 3], tint) : i == fromCol && morph < 1f ? blend(P_COLOUR[i & 3], rest, tint) : rest);
            if (z != 1f) { g.save(); g.scale(z, z, cx, bottom); }
            // Waking (Laurie, 14 Dec 2026: Dillian's was "far too abrupt. There isn't an equivalent animation for the
            // other characters"). Each shape now wakes in its own way over 620 ms, slow in and slow out, a touch past
            // and back: the triangle tips up onto its point, the circle rolls in, the square and the quarter-circle
            // rock once and settle. All rigid turns; nothing bends.
            // Round one of review (motion): the first curve had no real overshoot and stopped dead. Now: out and a
            // little past (7 %) at about 60 % of the time, then rest with no speed left. The triangle starts slower,
            // like something finding its balance (700 ms); the others take 560. The eyes lead: the body starts 150 ms
            // after the colour arrives. The one left behind settles in 300 ms.
            long since = SystemClock.uptimeMillis() - morphAt;
            float wu = Math.max(0f, Math.min(1f, (since - (lit ? ((i & 3) == 0 ? 250f : 180f) : 0f)) / ((i & 3) == 0 ? 1150f : 800f)));     // slower, 15 Dec 2026: his rise in her films is 540 to 1000 ms
            float wq = (i & 3) == 0 ? (float) Math.pow(wu, 1.4) : wu, wd = wq - 1f, wk = 1f + 2.4f * wd * wd * wd + 1.4f * wd * wd;
            float wo = Math.min(1f, since / ((i & 3) == 0 ? 720f : 450f)), ws = wo * wo * (3f - 2f * wo);
            boolean hopping = moment == HOP && i == mover;
            triStand = (i & 3) != 0 || hopping ? 1f : lit ? wk : i == fromCol ? 1f - wo * wo : 0f;   // it falls back as things fall: slowly, then faster
            // Turning round, the tumble in the air is its fall onto its side (her films: it tumbles onto its next side), so it does not also fall on the ground.
            if ((i & 3) == 0 && (tMode[0] != T_NONE || backOn[0])) triStand = backOn[0] ? 0f : tMode[0] == T_IN || tMode[0] == T_TO_BACK ? cStand : triStand;
            if ((lit && wu < 1f) || (i == fromCol && wo < 1f) || hopping) invalidate();
            // Chosen with OK: the triangle goes over backwards once in the air, and the circle spins (her films). Rigid turns.
            // The turn is done by 600 ms, quick early and long to settle, so the landing is upright; the triangle turns
            // about its own middle, not the middle of its box.
            float flip = 0f, pivot = top + P_SIZE / 2f, pivX = cx, roll = 0f;
            if (hopping && (i & 3) < 2) {
                float fe = SystemClock.uptimeMillis() - mStart;
                flip = (i & 3) == 0 ? -360f * soft((fe - 260f) / 1500f) : 360f * soft(fe / 700f);      // his turn fills the whole jump, and is upright for the landing
                if ((i & 3) == 0) { pivX = cx - 17.8f; pivot = top + 43f; }
            } else if (lit && !hopping && wu < 1f && (i & 3) != 0 && SystemClock.uptimeMillis() - silAt >= 4500L) {       // turning back from the sky, the circle's eyes are the whole move
                if ((i & 3) == 1) { flip = WAKE_TURN[1] * (1f - wk); roll = -37f * (1f - wk); }   // the circle rolls in along the ground: 28 degrees is 37 px
                else {            // the square and the quarter-circle rock: over, back a little the other way (2.5 degrees), and still.
                    flip = WAKE_TURN[i & 3] * (1f - wu) * (1f - wu) * (float) Math.cos(2.5 * Math.PI * wu);
                    pivot = top + P_SIZE; pivX = cx + (flip > 0f ? 75f : -75f);   // always on the corner that is down, so nothing sinks
                }
            }
            if (flip != 0f) { g.save(); g.translate(roll, 0f); g.rotate(flip, pivX, pivot); }
            // Rainbow ring behind the chosen person (Laurie, 14 Dec 2026: "remove the people turn to glass but
            // borrow the rainbow effect from the gamedeck"). Same HUE sweep as the Consoles ring, behind the lit one,
            // opening once over 620 ms and gone. Glass removed same day.
            if (lit && morph < 1f) {
                float ru = morph, ro = 1f - (1f - ru) * (1f - ru) * (1f - ru), rg = 1.2f + 1.2f * ro;
                g.save(); g.translate(cx, top + P_SIZE / 2f); g.scale(1.1f * rg, rg); g.rotate(90f * ro);
                personRing.setAlpha(Math.round(180f * (float) Math.sin(Math.PI * ru)));
                g.drawCircle(0f, 0f, 72f, personRing); g.restore();
            }
            float sl = sil(i & 3);
            int sunk = blend(silGround, 0xFF04060A, 0.82f);
            // In the light of the hour (Laurie, 16 Dec 2026: the people "tastefully ... get darkened by the change in light", and
            // "dark! never shade the shapes, they are flat, but the atmosphere around them can react"). One flat colour each,
            // sunk toward the sky's own dark as the sun goes; the chosen one keeps their colour. The light is in the air: rays().
            float dusk = !LIGHT_PEOPLE ? 0f : 1f - Math.max(0f, Math.min(1f, (sky.sunOn(lf) - 2f) / 12f));      // dark from a low sun down
            if (dusk > 0f) fill.setColor(blend(fill.getColor(), sunk, dusk * (lit ? 0.06f : 0.96f * (i == fromCol && morph < 1f ? tint : 1f))));
            if (sl > 0f) fill.setColor(blend(fill.getColor(), BACK_INK, sl));
            int k3 = i & 3; long tNow = SystemClock.uptimeMillis();
            if (k3 != 1) turnPose(k3, tNow); else { pLift = pRot = pPx = pPy = pMirX = 0f; pRing = 1f; pEyes = true; leilaniLeap(tNow); }
            float tn = wide(k3), rock = turnNow[k3] > 0f ? sway(k3, tNow) : 0f;
            boolean about = turnNow[k3] > 0f || (k3 != 1 && (tMode[k3] != T_NONE || backOn[k3]));
            if (about) { g.save(); turnApply(g, cx, top + P_SIZE); g.rotate(rock, cx, top + P_SIZE); if (tn < 0f) g.scale(-1f, 1f, cx + pMirX, top + P_SIZE); airTurn = tn; airMx = cx + pMirX; }
            if (about && flip == 0f) airSee(k3, cx, top - pLift, z, rock + pRot, cx + pPx, top + P_SIZE + pPy - pLift, 0f); else airSee(k3, cx, top, z, flip, pivX, pivot, flip != 0f ? roll : 0f);
            airTurn = 1f; airMx = Float.NaN;
            body(g, i, cx, top);
            if (lightK > 0f) opal(g, i, cx, top, lightK);
            eyeLean = (i & 3) == 0;
            int eye = lit ? NAVY : blend(watching ? t.ink : moment == CLOSED || moment == DOZE ? t.field : t.inkMuted, NAVY, lightK);
            if (glance[i & 3] > 0f) {       // the eyes go first: over to the light, then the body follows them round
                float gl = glance[i & 3], to = SKY_L + (SKY_R - SKY_L) * lf - cx;
                lookX += (LOOK * Math.max(-1f, Math.min(1f, to / 300f)) - lookX) * gl; lookY += (-LOOK * 0.9f - lookY) * gl;
            }
            if ((i & 3) == 1 && arm != 0f) armEyes(g, cx, top, sl > 0f ? blend(eye, SIL_EYE, sl) : eye);
            else if (about && k3 != 1) turnEyes(g, k3, cx, top, sl > 0f ? blend(eye, SIL_EYE, sl) : eye);
            else if (turnNow[k3] < 0.5f) eyes(g, cx, top + P_EYE_Y[k3], sl > 0f ? blend(eye, SIL_EYE, sl) : eye); else eyeLean = false;
            if (about) g.restore();
            if (flip != 0f) g.restore();
            if (i == fromCol && wo >= 1f && !lit) fromCol = -1;      // its sitting down is over; a later change must not replay it
            triStand = 1f;
            if (z != 1f) g.restore();
            if (lit) {
                float half = (text.measureText(Apps.PEOPLE[i]) / 2f + 20f) * (0.45f + 0.55f * morph);   // the pill opens from a bead
                box.set(px(i) - half, ground + 66f, px(i) + half, ground + 118f);
                fill.setColor(P_PALE[i & 3]);
                g.drawRoundRect(box, 26f, 26f, fill);
            }
            text.setColor(lit ? NAVY : t.inkMuted);
            g.drawText(Apps.PEOPLE[i], px(i), ground + 103f, text);
            // Nothing under the name (Laurie, 14 Dec 2026: "I don't think we need anything below. It feels messy ...
            // maybe a green online symbol if someone's playing something"). The dot marks the person who last opened
            // something, while sound is really playing. That is our best reading of whose it is, not a certainty.
            if (i == onAir && music.now != null && music.playing) {
                fill.setColor(0xFF3DDC84);
                g.drawCircle(px(i) + text.measureText(Apps.PEOPLE[i]) / 2f + 34f, ground + 91f, 9f, fill);
            }
            cx = px(i);
            bottom = ground;
            if (i == asking) {
                // Four pale outline slots; each press fills one.
                for (int k = 0; k < Apps.CODE.length; k++) {
                    float sx = cx - (Apps.CODE.length * (SLOT + SLOT_GAP) - SLOT_GAP) / 2f + k * (SLOT + SLOT_GAP);
                    box.set(sx, bottom + 110f, sx + SLOT, bottom + 110f + SLOT);
                    Paint p = k < codePos ? fill : stroke;
                    p.setColor(k < codePos ? t.inkMuted : t.line);
                    stroke.setStrokeWidth(BORDER_W);
                    g.drawRoundRect(box, 6f, 6f, p);
                }
            }
        }
        if (airNew && LIGHT_PEOPLE) invalidate();      // a body has moved on since its shadow was made
        // The lockdown: once every eye is shut, the screen dims one step. One colour change, no fade.
        if (moment == CLOSED && running && SystemClock.uptimeMillis() - mStart > 1417) g.drawColor(0x80000000);
        g.drawText(line.isEmpty() && asking >= 0 ? "Grown-up code" : line,
                px(asking >= 0 ? asking : focusCol), P_TOP + P_SIZE + 196f, note);
        text.setTextAlign(Paint.Align.LEFT);
        note.setTextAlign(Paint.Align.LEFT);
        // The switcher (spec 040): "back to <app> · <age>", newest first, up to three. Down from the people reaches them.
        // One colour for every chip (Laurie, 19 Dec 2026: "it's not really working for me ... they should just be constant, just one colour").
        for (int k = 0; k < chipCount; k++) {
            if (CHIP_APP_COLOURS && footAt == 3 + k && chipShade[k] != null) {      // the glow is the app's own colours (Laurie, 18 Dec 2026), not the person's green
                box.set(chipX[k] - 14f, CHIP_Y - 49f, chipX[k] + chipW[k] + 14f, CHIP_Y + 29f);
                fill.setShader(chipShade[k]); fill.setAlpha(Math.round(90f * morph)); g.drawRoundRect(box, 39f, 39f, fill);
                box.set(chipX[k] - 6f, CHIP_Y - 41f, chipX[k] + chipW[k] + 6f, CHIP_Y + 21f);
                fill.setAlpha(Math.round(140f * morph)); g.drawRoundRect(box, 31f, 31f, fill); fill.setShader(null); fill.setAlpha(255);
            }
            boolean on = footAt == 3 + k;
            box.set(chipX[k], CHIP_Y - 35f, chipX[k] + chipW[k], CHIP_Y + 15f);
            stroke.setColor(t.line); stroke.setStrokeWidth(BORDER_W);
            g.drawRoundRect(box, 25f, 25f, stroke);
            if (on) { if (CHIP_APP_COLOURS && chipShade[k] != null) fill.setShader(chipShade[k]); else fill.setColor(t.ink); fill.setAlpha(Math.round(255f * morph)); g.drawRoundRect(box, 25f, 25f, fill); fill.setShader(null); fill.setAlpha(255); }
            chipP.setColor(on ? blend(t.inkMuted, CHIP_APP_COLOURS && chipShade[k] != null ? chipText[k] : t.field, morph) : t.inkMuted);
            g.drawText(chipLine[k], chipX[k] + 22f, CHIP_Y, chipP);
        }
        // Bottom left is now playing, on every screen (Laurie, 13 Dec 2026). The launcher's name and the
        // in-season line went; the season line is still worked out, for the design studio to place or drop.
        g.save(); g.translate(musicDx, 0f); musicLine(g, t, FOOT); g.restore();
        lifeButton(g, t, FOOT);
        toadButton(g, t, FOOT);
        note.setTextAlign(Paint.Align.CENTER);
        // The sun-and-moon line gives way when the now-playing line is long enough to run under it.
        // It also makes room for a long weather line (gusts), by standing a little to the left of the middle.
        float wl = RIGHT - note.measureText(weather.line) - 52f, ml = musicEnd() + 40f, sw = note.measureText(skyLine);
        String said = skyLine;
        if (wl - ml < sw) { said = skyShort; sw = note.measureText(said); }
        if (wl - ml >= sw) g.drawText(said, Math.max(ml + sw / 2f, Math.min(960f, wl - sw / 2f)), FOOT, note);   // spec 040: it measured from the old place, 190 px short
        note.setTextAlign(Paint.Align.RIGHT);
        g.drawText(weather.line, RIGHT, FOOT, note);   // the river line is off "for now" (Laurie, 13 Dec 2026)
        note.setTextAlign(Paint.Align.LEFT);
        note.setTextSize(28f);
    }

    // The tile marks (clapperboard, arrow, keys) were removed on 13 Dec 2026; they are in git history.

    // Each chip's colours, from its app's own icon (Laurie, 18 Dec 2026: "extrapolate the main color from each app, or ... the main two colors with a
    // gradient"). Worked out when the chips are built, never in onDraw: the icon drawn 24 px, its two most common lively colours (dull, black
    // and white pixels skipped), a two-stop gradient across the chip; one colour when the second is near the first, the person's own when the icon is all dull.
    private final android.graphics.LinearGradient[] chipShade = new android.graphics.LinearGradient[CHIPS];
    private final int[] chipText = new int[CHIPS];
    private final java.util.HashMap<String, int[]> inkOf = new java.util.HashMap<>();
    private void appInk(String pkg, int k) {
        int[] c = inkOf.get(pkg);
        if (c == null) {
            c = new int[0];
            try {
                android.graphics.drawable.Drawable d = getContext().getPackageManager().getApplicationIcon(pkg);
                android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(24, 24, android.graphics.Bitmap.Config.ARGB_8888);
                Canvas bc = new Canvas(b); d.setBounds(0, 0, 24, 24); d.draw(bc);
                int[] votes = new int[64], sum = new int[64 * 3]; float[] hsvp = new float[3];
                for (int y = 0; y < 24; y++) for (int x = 0; x < 24; x++) {
                    int px = b.getPixel(x, y); if ((px >>> 24) < 200) continue;
                    android.graphics.Color.colorToHSV(px, hsvp); if (hsvp[1] < 0.3f || hsvp[2] < 0.25f) continue;      // dull, grey, black, white: not the app's colour
                    int bin = (int) (hsvp[0] / 360f * 63.99f); votes[bin]++;
                    sum[bin * 3] += px >> 16 & 255; sum[bin * 3 + 1] += px >> 8 & 255; sum[bin * 3 + 2] += px & 255;
                }
                b.recycle();
                int a1 = -1, a2 = -1;
                for (int i = 0; i < 64; i++) { if (votes[i] == 0) continue; if (a1 < 0 || votes[i] > votes[a1]) { a2 = a1; a1 = i; } else if (a2 < 0 || votes[i] > votes[a2]) a2 = i; }
                if (a1 >= 0 && votes[a1] >= 12) {
                    int c1 = col(sum, votes, a1);
                    boolean two = a2 >= 0 && votes[a2] >= 10 && Math.min(Math.abs(a1 - a2), 64 - Math.abs(a1 - a2)) > 5;
                    c = two ? new int[] {c1, col(sum, votes, a2)} : new int[] {c1};
                }
            } catch (Exception e) { c = new int[0]; }
            inkOf.put(pkg, c);
        }
        if (c.length == 0) { chipShade[k] = null; return; }
        int c0 = c[0], c2 = c.length > 1 ? c[1] : blend(c[0], 0xFFFFFFFF, 0.25f);
        chipShade[k] = new android.graphics.LinearGradient(chipX[k], 0f, chipX[k] + chipW[k], 0f, c0, c2, android.graphics.Shader.TileMode.CLAMP);
        float lum = 0.5f * (lumOf(c0) + lumOf(c2));
        chipText[k] = lum > 0.55f ? 0xFF10131A : 0xFFFFFFFF;      // dark words on a light app colour, white on a dark one
    }
    private static int col(int[] sum, int[] votes, int i) { int v = votes[i]; return 0xFF000000 | (sum[i * 3] / v) << 16 | (sum[i * 3 + 1] / v) << 8 | (sum[i * 3 + 2] / v); }
    private static float lumOf(int c) { return (0.2126f * (c >> 16 & 255) + 0.7152f * (c >> 8 & 255) + 0.0722f * (c & 255)) / 255f; }

    private static float px(int i) { return 960f + (i - (Apps.PEOPLE.length - 1) / 2f) * P_PITCH; }
    private static int blend(int a, int b, float t) {
        float s = 1f - t;
        return (0xFF << 24)
                | (Math.round(((a >> 16) & 0xFF) * s + ((b >> 16) & 0xFF) * t) << 16)
                | (Math.round(((a >> 8) & 0xFF) * s + ((b >> 8) & 0xFF) * t) << 8)
                | Math.round((a & 0xFF) * s + (b & 0xFF) * t);
    }

    /** Two eyes around cx, as pose() left them: open and open2 (1 wide, 0 a shut dash), looking lookX, lookY. */
    /** One of the cast, in whatever colour fill holds: its shape, centred on cx, with its top edge at top. */
    /*
     * In the light (Laurie, 15 Dec 2026: the shading "just doesn't work for me at all ... they actually work best when
     * they're nice and flat"; instead they "take on the iridescence of the glass effect ... with a trend towards the
     * colour of the actual character"). So a body is one flat shape always. When the sky is chosen, a run of colours
     * slides across it: mostly its own, opening into the sky's colours, rose and sea-green. It moves as the hours move.
     */
    private void opal(Canvas g, int i, float cx, float top, float k) {
        int own = P_COLOUR[i & 3], pale = P_PALE[i & 3];
        float at = (seenF() * 1500f + i * 130f + SystemClock.uptimeMillis() % 3600000L * 0.012f) % 560f;
        fill.setShader(new android.graphics.LinearGradient(cx - at, top, cx - at + 440f, top + 345f, new int[] {own, blend(own, skyH, 0.45f), blend(pale, 0xFFFF8FB0, 0.5f),
                blend(own, 0xFFB79BFF, 0.5f), blend(own, skyM, 0.35f), blend(own, 0xFF7FE0D0, 0.6f), blend(pale, 0xFFFFFFFF, 0.25f), own}, null, android.graphics.Shader.TileMode.REPEAT));
        fill.setAlpha(Math.round(255f * k));
        body(g, i, cx, top);
        fill.setShader(null); fill.setAlpha(255);
    }

    private void body(Canvas g, int i, float cx, float top) {
        float l = cx - P_SIZE / 2f, bottom = top + P_SIZE;
        switch (i & 3) {
            case 0:   // triangle — wider base, the Dillian character
                path.reset();
                tri(path, cx, top);
                g.drawPath(path, fill);
                break;
            case 1: g.drawCircle(cx, top + P_SIZE / 2f, P_SIZE / 2f, fill); break;
            case 2: g.drawRect(l, top, l + P_SIZE, bottom, fill); break;
            default:
                box.set(l - P_SIZE, top, l + P_SIZE, bottom + P_SIZE);
                g.drawArc(box, -90f, 90f, true, fill);
        }
    }

    /*
     * Sun mode (the design studio's board, 16 Dec 2026: "silhouettes by day, dozing at night"; blind-tested, chosen
     * over sitting down, which read as squashed). While the sky is chosen, the people turn one at a time into flat
     * silhouettes the colour of the ground under the sky (1,800 ms each, 600 ms apart), with pale eyes. Never shaded:
     * one flat colour each. If the chosen moment is after sunset, they doze: the square first, the circle last, each
     * closing over 1,600 ms, the next 400 ms after. Back to day, they wake the other way round, 600 ms each.
     * Drawn only while something moves; at rest, no frames.
     */
    private static final int SIL_EYE = 0xFFAEB8C9;
    private static final int[] DOZE_RANK = {2, 3, 0, 1}, WAKE_RANK = {1, 0, 3, 2};   // by shape: triangle, circle, square, quarter
    private final float[] shut = new float[4], shutFrom = new float[4];
    private long sunDozeAt = -1L, sunWakeAt = -1L;
    private int silGround;
    private final float[] silNow = new float[4], silFrom = new float[4];
    private long silAt = -100000L;
    private boolean silIn, sunNight;
    /** How far person {@code k} has gone to silhouette: in one at a time, out together, always from where it was. */
    private float sil(int k) { return silNow[k]; }
    /*
     * The air round the people (16 Dec 2026). A glow on the side the light comes from, and a shadow falling away from it, both
     * behind every body: nothing is drawn on a shape. The same evening, Laurie: "we need to link the shadows to the characters
     * in a more meaningful way". So each body, as it is drawn, leaves behind where its own edge really is (airSee: turned,
     * tipped, jumped, leaned), and the shadow is thrown from that edge. If a body has moved since the shadow was made, one more
     * drawing is asked for, so the two always end together.
     * Every point of the ground is worked out on its own, small (a quarter size) and laid down large: how far inside the shadow it is, and how
     * far from the body. The edge is sharp by the body and wider the further it falls. No layers, so no steps to see;
     * where two cross they melt together. Every edge is at least three points wide, so no steps can show (Laurie, 17 Dec 2026: "a bit crunchy"). The light they answer to follows the real one with a little
     * weight, so a quick hop along the day line swings them gently. With no sun or moon they sink to a trace, never to nothing.
     */
    private static final int AIR_TOP = (int) HORIZON + 300, AIR_W = 480, AIR_H = 168, AIR_K = 4;
    private android.graphics.Bitmap airPic;
    private final byte[] airA = new byte[AIR_W * AIR_H];
    private final java.nio.ByteBuffer airB = java.nio.ByteBuffer.wrap(airA);
    private final Paint airLay = new Paint(Paint.FILTER_BITMAP_FLAG), rayP = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final android.graphics.RectF airBox = new android.graphics.RectF(0f, AIR_TOP, 1920f, AIR_TOP + AIR_H * AIR_K);
    private final float[][] airPt = new float[4][48];
    private final int[] airN = new int[4];
    private boolean airNew = true;
    private int airGlowKey = -1;
    private android.graphics.Shader airGlow;
    private long airAt;
    private float airX, airY, airS, airLen;
    private final float[] airE = new float[6];      // the edge seen so far: least angle, x, y; greatest angle, x, y
    private void airEdge(float x, float y, float lx, float ly, float dx, float dy) {
        float vx = x - lx, vy = y - ly, a = (dx * vy - dy * vx) / Math.max(1f, dx * vx + dy * vy);
        if (a < airE[0]) { airE[0] = a; airE[1] = x; airE[2] = y; }
        if (a > airE[3]) { airE[3] = a; airE[4] = x; airE[5] = y; }
    }
    private int airK;
    private float airStep = 0.25f;      // how far an edge may move before its shadow is made again: finer for a step along the couch, coarser for a sway
    private void airPut(int i, float x, float y, float px, float py, float c, float sn, float roll, float z, float cx, float bottom) {
        float mx = Float.isNaN(airMx) ? cx : airMx; x = mx + (x - mx) * airTurn;
        float u = px + (x - px) * c - (y - py) * sn + roll, v = py + (x - px) * sn + (y - py) * c;
        u = cx + (u - cx) * z; v = bottom + (v - bottom) * z;
        float[] q = airPt[i];
        if (Math.abs(q[airK] - u) > airStep || Math.abs(q[airK + 1] - v) > airStep) { airNew = true; q[airK] = u; q[airK + 1] = v; }
        airK += 2;
    }
    /** Where this body's edge is at this drawing, with every turn, roll and swelling it has. */
    private void airSee(int i, float cx, float top, float z, float flip, float px, float py, float roll) {
        float c = (float) Math.cos(Math.toRadians(flip)), sn = (float) Math.sin(Math.toRadians(flip)), bottom = top + P_SIZE, m = top + P_SIZE / 2f;
        airK = 0;
        if (i == 0) {
            triAt(cx, 0f, 0f); airPut(0, triX, bottom, px, py, c, sn, roll, z, cx, bottom);
            triAt(cx, -21f, -151f); airPut(0, triX, bottom + triY, px, py, c, sn, roll, z, cx, bottom);
            triAt(cx, 128f, -170f); airPut(0, triX, bottom + triY, px, py, c, sn, roll, z, cx, bottom);
        } else if (i == 1) for (int k = 0; k < 24; k++) airPut(1, cx + 75f * (float) Math.cos(k * 0.2618f), m + 75f * (float) Math.sin(k * 0.2618f), px, py, c, sn, roll, z, cx, bottom);
        else {
            airPut(i, cx - 75f, top, px, py, c, sn, roll, z, cx, bottom); airPut(i, cx - 75f, bottom, px, py, c, sn, roll, z, cx, bottom); airPut(i, cx + 75f, bottom, px, py, c, sn, roll, z, cx, bottom);
            if (i == 2) airPut(2, cx + 75f, top, px, py, c, sn, roll, z, cx, bottom);
            else for (int k = 1; k < 8; k++) airPut(3, cx - 75f + 150f * (float) Math.cos(k * 0.19635f), bottom - 150f * (float) Math.sin(k * 0.19635f), px, py, c, sn, roll, z, cx, bottom);
        }
        airN[i] = airK;
    }
    private final Motes motes = new Motes(AIR_TOP);
    /** m: how open the sky view is. There the light is the sun in the middle of the screen, or the moon, and the air on the ground is lit more, so black shapes stand out against it. */
    private void rays(Canvas g, float m) {
        if (!LIGHT_PEOPLE) return;
        float at = lightF(), lf = at - (float) Math.floor(at), alt = sky.sunOn(lf), sun = soft((alt + 6f) / 10f);
        // The light: the sun on the day line, or once it has gone the moon where it really stands; with neither, what little the night sky gives.
        sky.moonPlace(at);
        float mUp = soft((sky.alt + 1f) / 8f) * (1f - sun), moon = mUp * (0.45f + 0.4f * sky.litAt(at));
        float lx = SKY_L + (SKY_R - SKY_L) * lf, ly = HORIZON + 215f;
        lx += (960f - lx) * m; ly += (330f - ly) * m;
        if (mUp > 0f) { lx += (sky.az * AZ - lx) * mUp; ly += (HORIZON + 300f - sky.alt * MOON_K - ly) * mUp; }
        airSun = sun; airMoon = moon;
        bigKeep = 1f - friend.cover(SystemClock.uptimeMillis());
        float want = Math.max(0.24f + 0.34f * m, Math.max(sun, moon)), len = 300f + 150f * (1f - unit(alt / 16f)) + 130f * m;
        airStep = turnNow[0] >= 1f && turnNow[1] >= 1f && turnNow[2] >= 1f && turnNow[3] >= 1f && (m <= 0f || m >= 1f) && motes.pace > 0.02f ? 2.2f : 0.25f;
        long n = SystemClock.uptimeMillis();
        float dt = airAt == 0L ? 100000f : Math.min(100000f, n - airAt), k = 1f - (float) Math.exp(-dt / 300f), ks = 1f - (float) Math.exp(-dt / 520f);      // real time since the last drawing: with drawings far apart at rest, a 100 ms cap made the light creep on by itself (Laurie, 19 Dec 2026)
        airAt = n;
        if (dt < 1000f && m <= 0f && Math.abs(lx - airX) > 560f) {      // round midnight, or from the last of the sun across to the moon: sink, cross over unseen, rise again
            want = 0f; ks = 1f - (float) Math.exp(-dt / 160f);
            if (airS < 0.05f) { airX = lx; airY = ly; }
        } else { airX += (lx - airX) * k; airY += (ly - airY) * k; }
        airS += (want - airS) * ks; airLen += (len - airLen) * k;
        if (Math.abs(lx - airX) < 0.6f && Math.abs(ly - airY) < 0.6f && Math.abs(want - airS) < 0.006f) { airX = lx; airY = ly; airS = want; airLen = len; }
        else invalidate();
        int c = blend(blend(skyH | 0xFF000000, lightAt(alt) | 0xFF000000, 0.5f), 0xFFFFFFFF, 0.35f);
        if (airGlow == null || (c & 0xF8F8F8) != airGlowKey) {
            airGlowKey = c & 0xF8F8F8;
            airGlow = new android.graphics.RadialGradient(0f, 0f, 230f, new int[] {thin(c, 78f), thin(c, 44f), thin(c, 13f), thin(c, 0f)}, new float[] {0f, 0.35f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        }
        // The wind outside carries the dust the way it blows, quicker when it blows harder; rain takes most of it out of the air.
        float blow = blow();
        if (Motes.ON) {
            motes.place(AIR_TOP);
            motes.tick(n, m > 0.5f ? 2f * (float) Math.sin(viewNow() * 6.2832f) : focusCol - (Apps.PEOPLE.length - 1) / 2f, blow);
            motes.mist(c, airX, airY, airS * (1f - 0.5f * (1f - m) * unit((alt - 8f) / 20f)) * (1f - m + 0.5f * m * bigKeep), Math.max(0.35f * skyOn(), m) * (1f - m));      // the big sky keeps a little of the shafts, on the ground only (Laurie, 19 Dec 2026: "they don't have shafts of light like in the main view")      // none in the big sky (Laurie, 17 Dec 2026: the rays "detract from the Milky Way")
            if (motes.moving && hasWindowFocus()) dustSoon(motes.pace > 0.45f ? 33L : 66L);      // dust is slow: 30 frames a second while it drifts, 15 as it settles (QA 18 Dec 2026: it ran at 60 for 75 s after every key)
        }
        if (airPic == null) airPic = android.graphics.Bitmap.createBitmap(AIR_W, AIR_H, android.graphics.Bitmap.Config.ALPHA_8);
        boolean made = airNew || airX != airWasX || airY != airWasY || airLen != airWasLen;
        if (made) {
            airNew = false; airWasX = airX; airWasY = airY; airWasLen = airLen;
            java.util.Arrays.fill(airA, (byte) 0);
        }
        g.save(); g.clipRect(0f, AIR_TOP, 1920f, 1080f);      // light and shadow lie on the ground: neither climbs over the horizon and the town
        for (int i = 0; i < 4; i++) {
            if (airN[i] == 0) continue;
            float[] q = airPt[i];
            float mx = 0f, my = 0f;
            for (int j = 0; j < airN[i]; j += 2) { mx += q[j]; my += q[j + 1]; }
            mx /= airN[i] / 2f; my /= airN[i] / 2f;
            float dx = mx - airX, dy = my - airY, d = Math.max(1f, (float) Math.hypot(dx, dy));
            dx /= d; dy /= d;
            rayP.setShader(airGlow); rayP.setAlpha(Math.round(255f * airS * (0.45f + 0.55f * Math.max(0f, 1f - d / 900f)) * (1f - m)));
            if (m < 1f) { g.save(); g.translate(mx - dx * 40f * (1f + m), my - dy * 40f * (1f + m)); g.scale(1f + 0.9f * m, 1f + 0.9f * m); g.drawCircle(0f, 0f, 230f, rayP); g.restore(); }      // home screen only: in the big sky no glow behind them (Laurie, 19 Dec 2026: "too much"), the shafts and shadows do it      // in the sky view the whole ground is lit instead (the mist's floor)
            if (!made) continue;
            airE[0] = 99f; airE[3] = -99f;
            for (int j = 0; j < airN[i]; j += 2) airEdge(q[j], q[j + 1], airX, airY, dx, dy);
            shade(dx, dy, d);
        }
        if (made) { airB.rewind(); airPic.copyPixelsFromBuffer(airB); }
        airLay.setColor(0xFF05070C); airLay.setAlpha(Math.round(172f * airS * (1f - m + 0.9f * m * bigKeep)));
        g.drawBitmap(airPic, null, airBox, airLay);
        if (Motes.ON) motes.dust(g, blend(c, 0xFFFFFFFF, 0.35f), airX, airY, airS * (1f - 0.7f * unit(rainOf(at))), airA, AIR_W, AIR_K, m);
        airInk = blend(c, 0xFFFFFFFF, 0.35f);
        g.restore();
    }
    /** One body's shadow into the small picture: airE holds the two edges the light touches. The darkest wins where two meet. */
    private int airInk = 0xFFFFE9C4;
    private float bigKeep;
    private float airSun, airMoon;
    /** In the big sky, the home screen's light behind each body comes back (Laurie, 19 Dec 2026: "the moon, when it comes out, adds some sort of
     *  atmospheric light to the characters ... borrow some of that wonderful atmospheric light work"): the same soft halo, a little toward the
     *  light, moonlit blue when the moon is the light, as strong as the light is. */
    private void bigHalo(Canvas g, float m, float cx, float top) {
        float lit = soft((m - 0.2f) / 0.8f) * (0.3f + 0.7f * Math.max(airSun, airMoon));
        if (!BIG_HALO || lit <= 0.01f || person >= 0) return;
        int c = blend(airInk, 0xFFC9D8FF, airMoon > airSun ? 0.6f : 0f);
        if (haloShade == null || (c & 0xF8F8F8) != haloKey) { haloKey = c & 0xF8F8F8;
            haloShade = new android.graphics.RadialGradient(0f, 0f, 250f, new int[] {thin(c, 70f), thin(c, 40f), thin(c, 12f), thin(c, 0f)}, new float[] {0f, 0.35f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP); }
        float mx = cx, my = top + P_SIZE * 0.55f, dx = airX - mx, dy = airY - my, d = Math.max(1f, (float) Math.hypot(dx, dy));
        rayP.setShader(haloShade); rayP.setAlpha(Math.round(255f * lit));
        g.save(); g.translate(mx + dx / d * 30f, my + dy / d * 30f); g.drawCircle(0f, 0f, 250f, rayP); g.restore(); rayP.setShader(null);
    }
    private static final boolean BIG_HALO = false;      // off with the ground glow (Laurie, 19 Dec 2026: "far too big a very poorly considered light patch")
    private int haloKey; private android.graphics.Shader haloShade;
    private void shade(float dx, float dy, float d) {
        float a1 = airE[0], a2 = airE[3], f1 = dx * (airE[1] - airX) + dy * (airE[2] - airY), f2 = dx * (airE[4] - airX) + dy * (airE[5] - airY);
        float span = Math.max(0.0001f, a2 - a1), near = Math.min(f1, f2) - 2f, far = d + airLen;
        // Only the part of the picture this shadow can reach: its four far corners, softness and all.
        float f0 = Math.max(1f, near), soft = 8f + 0.1f * airLen, x0 = 1e9f, x1 = -1e9f, y0 = 1e9f, y1 = -1e9f;
        for (int q = 0; q < 4; q++) {
            float f = q < 2 ? f0 : far, sd = (q & 1) == 0 ? a1 * f - soft : a2 * f + soft, vx = airX + dx * f - dy * sd, vy = airY + dy * f + dx * sd;
            x0 = Math.min(x0, vx); x1 = Math.max(x1, vx); y0 = Math.min(y0, vy); y1 = Math.max(y1, vy);
        }
        int fromX = Math.max(0, (int) (x0 / AIR_K) - 1), toX = Math.min(AIR_W, (int) (x1 / AIR_K) + 2), fromY = Math.max(0, (int) ((y0 - AIR_TOP) / AIR_K) - 1), toY = Math.min(AIR_H, (int) ((y1 - AIR_TOP) / AIR_K) + 2);
        for (int y = fromY; y < toY; y++) {
            float vy = AIR_TOP + (y + 0.5f) * AIR_K - airY, top = y < 13 ? (y + 0.5f) / 13.5f : 1f;
            int row = y * AIR_W;
            for (int x = fromX; x < toX; x++) {
                float vx = (x + 0.5f) * AIR_K - airX, f = dx * vx + dy * vy;
                if (f <= near || f >= far) continue;
                float a = (dx * vy - dy * vx) / f, t = Math.max(0f, f - d), w = (13f + 0.19f * t) / f;      // how soft the edge is here
                float u1 = (a - a1) / w + 0.5f, u2 = (a2 - a) / w + 0.5f;
                if (u1 <= 0f || u2 <= 0f) continue;
                // Already full where it touches the body: it used to begin there at nothing, so a light gap opened at every corner with a
                // loose dark peak beside it (Laurie, 17 Dec 2026, on the square at midday). The rise is now short and hidden
                // under the body; begun any sooner, it leaves a dark rim on the side the sun is on.
                float start = (f - f1 - (f2 - f1) * Math.max(0f, Math.min(1f, (a - a1) / span)) + 2f) / 7f;
                if (start <= 0f) continue;
                float c = (u1 < 1f ? u1 * u1 * (3f - 2f * u1) : 1f) * (u2 < 1f ? u2 * u2 * (3f - 2f * u2) : 1f), q = 1f - t / airLen;
                c *= q * q * (0.55f + 0.45f * q) * top * (start < 1f ? start : 1f);
                // Where two cross they run into one another without a crease: what light the first lets by, the second takes its share of.
                int v = (int) (255f * c), was = airA[row + x] & 255;
                airA[row + x] = (byte) (was == 0 ? v : 255 - (255 - was) * (255 - v) / 255);
            }
        }
    }
    private float airWasX, airWasY, airWasLen;
    private static final float MOON_K = (HORIZON + 300f - 10f) / 90f;      // pixels a degree up, as the stars on the people screen are laid
    private void sunMode() {
        long n = SystemClock.uptimeMillis();
        boolean in = skyAt >= 0;      // its own clock: the flare's settle() also writes skyOutAt, which once flashed them dark
        if (in != silIn) { silIn = in; silAt = n; System.arraycopy(silNow, 0, silFrom, 0, 4); System.arraycopy(turnNow, 0, turnFrom, 0, 4); armFrom = arm; if (in) { float li = lightF(); armWay = SKY_L + (SKY_R - SKY_L) * (li - (float) Math.floor(li)) < px(1) - 40f ? -1f : 1f; }  turnStart(in, n); }
        boolean silMoving = false;
        for (int k = 0; k < 4; k++) {
            float u = in ? (n - silAt - 120f - k * 120f) / 900f : (n - silAt) / 900f;      // left to right, tighter
            silNow[k] = in ? silFrom[k] + (1f - silFrom[k]) * soft(u) : silFrom[k] * (1f - soft(u));
            if (u < 1f && silFrom[k] != (in ? 1f : 0f)) silMoving = true;
            // Whoever was chosen turns first and the rest follow, one after another outward from them: eyes, then body. Coming back all face us almost together.
            int far = k;
            float tu = in ? (n - silAt - 170f - far * 190f) / 900f : (n - silAt - far * 70f) / 760f, gu = in ? (n - silAt - far * 190f) / 240f : 1f;
            if (k == 1) {      // the circle: her arm of eyes, on its own turn in the order
                float cu = in ? (n - circleAt - 170f) / 900f : (n - circleAt) / 760f;
                turnNow[1] = in ? turnFrom[1] + (1f - turnFrom[1]) * soft(cu) : turnFrom[1] * (1f - soft(cu));
                armMove(in, circleAt, 0, n); glance[1] = 0f;
                if (n - circleAt < 1100f) silMoving = true;
            } else { turnPose(k, n); if (tMode[k] != T_NONE) silMoving = true; }
        }
        silGround = blend(blend(skyH | 0xFF000000, 0xFF000000, 0.2f), 0xFF0A0D12, 0.15f);
        float lf = lightF(); lf -= (float) Math.floor(lf);
        float alt = sky.sunOn(lf);
        sunNight = skyAt >= 0 && (sunNight ? alt < -1f : alt < -2f);   // a small dead band, so a glide through dusk cannot flap
        boolean night = sunNight;
        if (night && sunDozeAt < 0) { sunDozeAt = n; sunWakeAt = -1L; System.arraycopy(shut, 0, shutFrom, 0, 4); }
        else if (!night && sunDozeAt >= 0) { sunDozeAt = -1L; sunWakeAt = n; System.arraycopy(shut, 0, shutFrom, 0, 4); }
        boolean moving = silMoving;
        for (int k = 0; k < 4; k++) {
            if (sunDozeAt >= 0) { float u = (n - sunDozeAt - DOZE_RANK[k] * 2000f) / 1600f; shut[k] = Math.max(shutFrom[k], soft(u)); if (u < 1f) moving = true; }   // from wherever the eyes are: no snap open
            else if (sunWakeAt >= 0) { float u = (n - sunWakeAt - WAKE_RANK[k] * 700f) / 600f; shut[k] = shutFrom[k] * (1f - soft(u)); if (u < 1f) moving = true; }
            else shut[k] = 0f;
        }
        if (sunWakeAt >= 0 && !moving) sunWakeAt = -1L;
        if (moving) invalidate();
    }
    private void eyes(Canvas g, float cx, float cy, int colour) {
        fill.setColor(colour);
        boolean lean = eyeLean; eyeLean = false;      // read before any early return, or the lean leaks into the next pair of eyes
        if (lean) {       // the triangle's eyes ride its body: found from its foot, leaning only as it stands
            triAt(cx, 47.5f, -131.5f);
            cy = cy - P_EYE_Y[0] + P_SIZE + triY; cx = triX;
            g.save(); g.rotate(-9f * Math.min(1f, triStand), cx, cy);
        }     // the triangle: the pair climbs toward the far corner, tops toward the right angle
        if (cross) {      // failed: each eye a small cross (from Laurie's older kit: crossed means failed, shut means asleep)
            cross = false;
            float sw = stroke.getStrokeWidth(), r = EYE_R * 0.8f;
            int sc = stroke.getColor();
            Paint.Cap cap = stroke.getStrokeCap();
            android.graphics.PathEffect pe = stroke.getPathEffect();
            stroke.setColor(colour); stroke.setStrokeWidth(5f); stroke.setStrokeCap(Paint.Cap.ROUND); stroke.setPathEffect(null);
            for (int k = -1; k <= 1; k += 2) {
                float ex = cx + k * EYE_GAP / 2f + lookX + skyX, ey = cy + lookY + skyY;
                g.drawLine(ex - r, ey - r, ex + r, ey + r, stroke);
                g.drawLine(ex - r, ey + r, ex + r, ey - r, stroke);
            }
            stroke.setColor(sc); stroke.setStrokeWidth(sw); stroke.setStrokeCap(cap); stroke.setPathEffect(pe);
            if (lean) g.restore();
            return;
        }
        for (int k = -1; k <= 1; k += 2) {
            float o = k < 0 ? open : open2, lid = Math.max(3f, EYE_RY * o), rx = EYE_RX + (8.5f - EYE_RX) * (1f - Math.min(1f, o));
            float ex = cx + k * EYE_GAP / 2f + lookX + skyX, ey = cy + lookY + skyY;
            box.set(ex - rx, ey - lid, ex + rx, ey + lid);
            g.drawRoundRect(box, rx, Math.min(lid, rx * 2.5f), fill);    // an oval when open, a round-ended dash when shut
        }
        if (lean) g.restore();
    }
    /** The triangle: the square cut corner to corner, standing on one point, right angle uppermost (her originals). */
    private void tri(android.graphics.Path p, float cx, float top) {
        float y0 = top + P_SIZE;
        triAt(cx, 0f, 0f); float x0 = triX;
        p.moveTo(x0, y0);
        triAt(cx, -21f, -151f); p.lineTo(triX, y0 + triY);
        triAt(cx, 128f, -170f); p.lineTo(triX, y0 + triY);
        p.close();
    }
    /*
     * The triangle has two states (Laurie, 14 Dec 2026: "Dillian's triangle is in more of a neutral state ... bounces
     * into its true state only when selected"). Neutral: it sits flat on one short side, in the same box as the
     * others. Chosen: it tips up onto its point, as in her originals. One rigid turn of 82 degrees about the point,
     * while the point slides under the middle; the shape itself never changes. triStand: 0 sitting, 1 standing
     * (a little past 1 while it bounces).
     */
    private float triStand = 1f, triX, triY;
    private static final float[] WAKE_TURN = {0f, -28f, -7f, 8f};   // degrees each shape starts turned by when it wakes
    private void triAt(float cx, float x, float y) {      // where a point of the standing triangle is now, from the foot
        double a = Math.toRadians(82.0 * (1f - triStand));
        float c = (float) Math.cos(a), sn = (float) Math.sin(a);
        triX = cx + 75f + (-53.5f - 75f) * Math.min(1f, triStand) + x * c + y * sn;
        triY = -x * sn + y * c;
    }

    /** The sky strip, drawn dy pixels below the header's place, with a moon of radius r. Both screens use it. */
    private void sky(Canvas g, Theme t, boolean night, float dy, float r) {
        note.setTextSize(26f);       // the bottom line of the screen is written at this size too
        if (inBig) { skyX = skyY = 0f; return; }       // the big sky is drawing the line itself, growing
        boolean home = dy > 0f;
        float w = SKY_R - SKY_L, deg = home ? 0.8f : 0.6f;
        // The moment looked at. The sun itself travels there: it is the light, so it goes where the light goes.
        float sf = unit(seenF()), away = soft(Math.abs(sf - sky.dayFraction) / 0.1f), sh = away > 0f ? sky.sunOn(sf) : sky.sunHeight;
        g.save();
        g.translate(0f, dy);
        if (HER_LAND && skyPic != null && landSky >= 0) {      // her sky's own light, read from her photographs, behind it all
            // "It's not always there": none on a night with no moon; it is now's light, so it goes as another hour is looked at.
            boolean dark = sky.sunHeight < -6f && sky.moonHeight <= 0f;
            picP.setAlpha(dark ? 0 : Math.round((home ? 215 : 150) * (1f - away)));
            g.drawBitmap(skyPic, 0f, HORIZON - PIC_LINE, picP);
        }
        lineStrip(t, home);
        g.drawBitmap(linePic, 0f, HORIZON - LINE_UP, null);
        town(g, home, HORIZON, 1f);
        // Midnight at each end: a small tick, where one day hands over to the next.
        stroke.setColor(t.inkMuted); stroke.setStrokeWidth(2f); stroke.setAlpha(120);
        if (home) for (int d = 0; d < 2; d++) g.drawLine(SKY_L + d * w, HORIZON - 7f, SKY_L + d * w, HORIZON + 7f, stroke);
        stroke.setAlpha(255);
        if (skyAt == 2) {      // "now" is chosen: its place on the line stands up like sunrise and sunset do, so the cursor is never lost under the line
            stroke.setColor(t.accent); stroke.setStrokeWidth(5f);
            float x = SKY_L + w * sky.dayFraction; g.drawLine(x, HORIZON - 12f, x, HORIZON + 12f, stroke);
        }
        note.setTextAlign(Paint.Align.CENTER);
        for (int k = 0; k < 2; k++) {   // sunrise and sunset: a taller mark, its hour under it; chosen, the exact time
            float x = SKY_L + w * (k == 0 ? sky.riseFraction : sky.setFraction);
            boolean on = skyAt == k;
            stroke.setColor(on ? t.accent : t.inkMuted);
            stroke.setStrokeWidth(on ? 5f : 3f);
            g.drawLine(x, HORIZON - 12f, x, HORIZON + 12f, stroke);
            // The sun's or the moon's words take this row while they show; the hours step aside (spec 040).
            if (skyAt < 2) pill(g, t, on ? sunTime[k] : sunHour[k], x, HORIZON + 42f, on);      // chosen: the hour opens into the exact time
            note.setTextAlign(Paint.Align.CENTER);
        }
        note.setTextAlign(Paint.Align.LEFT);
        note.setColor(t.inkMuted);
        /*
         * The sun, after Turner (Laurie, 14 Dec 2026: "I want the sun to feel like the painter Turner ... that bright
         * orange isn't really working for me, and the God rays feel a little bit cartoony"). In his skies the sun is
         * not a disc with spokes: it is the palest place in a veil of warm air, with no edge, and its light lies on
         * the water under it. So: a wide soft veil in the sun's own colour (rose-ochre low, Naples yellow higher,
         * near white overhead), a small white-gold heart with no outline, and a faint column of light on the ground
         * below. The paints are made round the middle and moved, and remade only when the sun's height has changed.
         */
        float sx = SKY_L + w * sf, sy = HORIZON - sh * deg, over = soft((sh + 7f) / 9f);       // it burns down slowly, from 2 degrees up to 7 under (Laurie, 16 Dec 2026: "a more gradual burning out")
        sunDraw(g, sx, sy, HORIZON, sh, over, 1f);
        // The moon takes the line once the sun is down (Laurie, 14 Dec 2026: by day the sun is alone), with its own light in soft rings.
        float my = HORIZON, night2 = 1f - over;
        if (night2 > 0f) {
            sky.moonPlace(sf);
            float mh = away > 0f ? sky.alt : sky.moonHeight, lit = sky.litAt(sf);
            my = HORIZON - mh * deg;
            stroke.setStrokeWidth(2f);
            if (mh > 0f && !home) {
                moonGlow(g, sx, my, 64f, night2 * (0.3f + 0.6f * lit));
                moon(g, sx, my, 10f, lit, sky.waxAt(sf), night2);
            } else { stroke.setColor(t.inkMuted); stroke.setAlpha(Math.round(150f * night2)); g.drawCircle(sx, sy, 8f, stroke); stroke.setAlpha(255); }       // neither is up: a quiet ring where the sun is, under the line
        }
        if (sh < -7f) {       // the actual Sun, faint and still below the horizon, not mistaken for the Galactic Center
            fill.setColor(0xFFF6F2E8); fill.setAlpha(165);
            g.drawCircle(sx, sy, 6f, fill);
            fill.setAlpha(255);
        }
        float sk = skyOn();
        if (sk > 0f) {       // the ring rides with it
            stroke.setColor(t.ink); stroke.setStrokeWidth(3f); stroke.setAlpha(Math.round(255f * sk));
            g.drawCircle(sx, sy, 22f, stroke); stroke.setAlpha(255);
        }
        if (skyAt == 2 || skyAt == 3) {       // its words go on last
            // Always the row under the line, where sunrise and sunset put theirs: under the body by day, and beside it
            // when the sun under the line, or the ring, reaches that row (spec 040).
            String words = skyAt == 2 ? sunNow : moonLine;
            float half = note.measureText(words) / 2f + 18f, x = sx;
            if (sy + 23.5f > HORIZON + 12f) x = sx + 36f + 2f * half <= RIGHT ? sx + 36f + half : sx - 36f - half;
            pill(g, t, words, x, HORIZON + 42f, true);
        }
        if (skyAt == 4) {       // midday or a midnight is chosen: its mark stands up, and it says what it knows
            float x = SKY_L + w * peekF;
            stroke.setColor(t.accent); stroke.setStrokeWidth(5f);
            g.drawLine(x, HORIZON - 12f, x, HORIZON + 12f, stroke);
            float half = note.measureText(peekWords) / 2f + 18f, low = -sky.sunOn(peekF) * deg;
            pill(g, t, peekWords, low + 23.5f > 12f && low < 80f ? x + (x < 960f ? 1f : -1f) * (36f + half) : x, HORIZON + 42f, true);
        }
        stroke.setColor(t.line); stroke.setStrokeWidth(BORDER_W);
        skyX = skyY = 0f;
        // A full moon on a night with nothing else moving: on coming back, every eye goes up to it once.
        float gm = (SystemClock.uptimeMillis() - gustAt) / GUST_MS;
        if (gm < 1f && sky.sunHeight < 0 && sky.moonLit > 0.97f && sky.moonHeight > 0f) { soon(); skyY = -LOOK * (float) Math.sin(Math.PI * gm); }
        if (weather.known) {
            int clouds = Math.round(weather.cloud * CLOUD_X.length);
            boolean snowing = weather.snow > 0f;
            int drops = Math.min(12, Math.round(snowing ? weather.snow * 10f : weather.rainMm * 6f));
            float gp = Math.min(1f, (SystemClock.uptimeMillis() - gustAt) / GUST_MS);
            float blow = -(float) Math.sin(Math.toRadians(weather.windDir)) * Math.min(60f, weather.wind * 2f);
            if (gp < 1f && clouds + drops > 0) {
                soon();
                float s = LOOK * (float) Math.sin(Math.PI * gp);   // every eye goes up to the rain, or along with the clouds, and back
                if (drops > 0) skyY = -s; else skyX = blow < 0 ? -s : s;
            }
            // No clouds on the line (Laurie, 15 Dec 2026: "the clouds are terrible. Just get rid of them altogether").
            // The sky's colour carries the cloud now: it greys as the cover thickens. Rain and snow still fall.
            fill.setColor(t.inkMuted); stroke.setColor(t.inkMuted);
            for (int i = 0; RAIN_ON_LINE && i < drops; i++) {
                float rx = CLOUD_X[i % CLOUD_X.length] + 20f + (i / CLOUD_X.length) * 40f;
                float fall = gp < 1f ? (gp * (snowing ? 2f : 5f) + i * 0.37f) % 1f * 16f : 0f;
                if (snowing) g.drawCircle(rx + blow * 0.1f * fall / 16f, HORIZON + 14f + fall, 3f, fill);
                else g.drawLine(rx, HORIZON + 10f + fall, rx + blow * 0.1f, HORIZON + 26f + fall, stroke);   // slanted by the wind
            }
            stroke.setColor(t.line);
        }
        g.restore();
    }

    /**
     * The moon as it really looks: one filled path, a half circle (the lit edge) and a half
     * ellipse (the shadow line), correct at every phase. lit is the lit fraction, 0 new to
     * 1 full; waxing is lit on the right, which is right for Bristol to the eye. No motion:
     * it redraws with the minute tick, like the clock. Design reply §2 (spec 014).
     */
    private void moon(Canvas g, float cx, float cy, float r, float lit, boolean wax, Theme t) { moon(g, cx, cy, r, lit, wax, 1f); }
    private float moonTurn;      // how far the lit side leans, degrees: set before a moon that stands in the real sky, 0 otherwise
    private void moon(Canvas g, float cx, float cy, float r, float lit, boolean wax, float alpha) {
        if (alpha <= 0f) return;
        android.graphics.Bitmap b = Moon.pic(r, lit, wax, this);
        if (b == null) return;
        moonP.setAlpha(Math.round(255f * Math.min(1f, alpha)));
        g.save(); g.rotate(moonTurn, cx, cy);
        g.drawBitmap(b, cx - b.getWidth() / 2f, cy - b.getHeight() / 2f, moonP);
        g.restore();
    }
    /** The lit side of the moon faces the sun, wherever that is, so a half moon lies back as it sets. Screen right is west, as when facing south. */
    private float moonLean(float f) {
        sky.moonPlace(f);
        double am = Math.toRadians(sky.alt), zm = Math.toRadians(sky.az);
        sky.sunPlace(f);
        double as = Math.toRadians(sky.alt), dz = Math.toRadians(sky.az) - zm;
        float chi = (float) Math.toDegrees(Math.atan2(Math.cos(as) * Math.sin(dz), Math.sin(as) * Math.cos(am) - Math.cos(as) * Math.sin(am) * Math.cos(dz)));
        return chi - (sky.waxAt(f) ? 90f : -90f);
    }
    /** The sun, the same on the people screen and in the sky view (Laurie, 17 Dec 2026: "I want its brilliance to remain"). big: its size, 1 on the line. */
    private void sunDraw(Canvas g, float sx, float sy, float hy, float sh, float over, float big) {
        if (over > 0f) {
            int key = Math.round(sh * 3f);
            if (sunVeil == null || key != sunKey) {
                sunKey = key;
                int ink = sunInk(sh);
                sunVeil = new android.graphics.RadialGradient(0f, 0f, 150f,
                        new int[] {thin(blend(ink, 0xFFFFFFFF, 0.55f), 150f), thin(ink, 84f), thin(blend(ink, 0xFFB98A6A, 0.5f), 30f), thin(ink, 0f)},
                        new float[] {0f, 0.16f, 0.5f, 1f}, android.graphics.Shader.TileMode.CLAMP);
                sunHeart = new android.graphics.RadialGradient(0f, 0f, 15f,
                        new int[] {0xFFFFFDF4, thin(blend(ink, 0xFFFFFFFF, 0.7f), 235f), thin(ink, 0f)}, new float[] {0f, 0.55f, 1f}, android.graphics.Shader.TileMode.CLAMP);
                sunWake = new android.graphics.RadialGradient(0f, 0f, 120f,
                        new int[] {thin(blend(ink, 0xFFFFFFFF, 0.45f), 70f), thin(ink, 22f), thin(ink, 0f)}, new float[] {0f, 0.4f, 1f}, android.graphics.Shader.TileMode.CLAMP);
            }
            sunP.setShader(sunVeil);
            sunP.setAlpha(Math.round(255f * over));
            g.save(); g.translate(sx, sy); g.scale(1.7f * big, big);                       // wider than tall: air, not a ball
            g.drawCircle(0f, 0f, 150f, sunP);
            g.scale(4.2f / 1.7f, 0.26f);                                            // and the light lying along the horizon, as his does
            g.drawCircle(0f, 0f, 150f, sunP);
            g.restore();
            sunP.setShader(sunWake);                                   // its light on the ground: one soft column, no edge
            g.save(); g.clipRect(0f, hy, 4000f, 4000f); g.translate(sx, hy); g.scale(0.3f * big, big);
            g.drawCircle(0f, 0f, 120f, sunP);
            g.restore();
            sunP.setShader(sunHeart);
            float ember = 0.35f + 0.65f * soft((sh + 6f) / 8f);       // the heart shrinks to an ember as it goes under
            g.save(); g.translate(sx, sy); g.scale(ember * big, ember * big); g.drawCircle(0f, 0f, 15f, sunP); g.restore();
            sunP.setAlpha(255);
        }
    }
    private final Paint moonP = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), moonVeil = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    { moonVeil.setShader(new android.graphics.RadialGradient(0f, 0f, 100f, new int[] {thin(0xFFFBFAF2, 165f), thin(0xFFDDE4F6, 78f), thin(0xFFAFC0EA, 24f), thin(0xFF8FA8D8, 0f)},
            new float[] {0f, 0.2f, 0.52f, 1f}, android.graphics.Shader.TileMode.CLAMP)); }
    /** The moon's own light in the air round it, soft and without an edge, as the sun has: stronger the more of it is lit. */
    private void moonGlow(Canvas g, float cx, float cy, float r, float alpha) {
        if (alpha <= 0.01f) return;
        moonVeil.setAlpha(Math.round(255f * Math.min(1f, alpha)));
        g.save(); g.translate(cx, cy); g.scale(r / 100f, r / 100f); g.drawCircle(0f, 0f, 100f, moonVeil); g.restore();
    }
    /**
     * The moon on the people screen, where it really stands among the stars (Laurie, 16 Dec 2026: "it could also appear in the
     * right place on the main screen"): south in the middle, as high as it is. By day too when it is up, as a pale one. Behind
     * the clock and the date it dims, so they stay easy to read.
     */
    static final float MOON_SKY = 13.5f;      // the sun's own size, near enough (Laurie, 17 Dec 2026: "It should be a similar size")
    /**
     * One moon for both screens, in one place, so it never moves as the sky view opens (Laurie, 17 Dec 2026: "the moon is one of the things
     * that drifts away ... It should be the same moon that's on the next page"). m: how open the sky view is. It does not fade as it goes
     * down: it dims and warms in the thick air, and slips behind the horizon, as the real one does.
     */
    private void moonUp(Canvas g, float hy, float m) {
        float sf = seenF(), h = sky.sunOn(sf);
        sky.moonPlace(sf);
        float alt = sky.alt, here = person < 0 ? 1f : m;
        if (alt < -4f || here <= 0f) return;
        float x = sky.az * AZ, y = hy - alt * MOON_K, lit = sky.litAt(sf), night = soft((-h + 2f) / 8f), high = soft((alt + 2f) / 13f);
        float a = here * (0.5f + 0.5f * high) * (0.66f + 0.34f * night) * (1f - cloudOf(sf) * (0.5f - 0.2f * night));
        float in = Math.max(Math.abs(x - 960f) / 222f, Math.abs(y - 215f) / 125f);       // 1 at the edge of the words' box
        float clear = soft((in - 0.95f) / 0.18f), a0 = a; clear += (1f - clear) * soft((m - 0.4f) / 0.4f);      // not until the clock has gone up and away: it is drawn over it
         a *= 0.4f + 0.6f * clear;      // behind the clock its light stays and it does not: a white fleck among the digits read as dirt
        // As the sun is: a burning white thing in lit air, not a sign for a moon.
        boolean wax = sky.waxAt(sf);
        float lean = moonLean(sf), la = (float) Math.toRadians(lean), off = MOON_SKY * (1f - lit) * (wax ? 1f : -1f), x2 = x + off * (float) Math.cos(la), y2 = y + off * (float) Math.sin(la), up = soft((alt + 3f) / 5f);
        moonGlow(g, x2, y2, 230f, a * up * night * (0.2f + 0.3f * lit));
        moonGlow(g, x2, y2, 70f, a * up * night * (0.4f + 0.5f * lit));
        int warm = Math.round(12f * (1f - soft(alt / 12f)));
        if (warm != moonWarm) { moonWarm = warm; moonTint = warm == 0 ? null : new android.graphics.LightingColorFilter(blend(0xFFFFFFFF, 0xFFFFA868, warm / 12f), 0); }
        moonP.setColorFilter(moonTint); moonTurn = lean;
        g.save(); g.clipRect(0f, -2000f, 1920f, hy);
        moon(g, x, y, MOON_SKY, lit, wax, a0 * clear);
        g.restore();
        moonP.setColorFilter(null); moonTurn = 0f;
    }
    private int moonWarm;
    private android.graphics.ColorFilter moonTint;

    private static final float GLIDE = 260f, TIP = 900f;
    private final android.graphics.Camera cam = new android.graphics.Camera();
    private final android.graphics.Matrix tilt = new android.graphics.Matrix();
    private final Paint gleam = new Paint(Paint.ANTI_ALIAS_FLAG), bathe = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG), rimP = new Paint(Paint.ANTI_ALIAS_FLAG);
    { rimP.setStyle(Paint.Style.STROKE); rimP.setStrokeWidth(BORDER_W); }
    private int batheKey = -1;
    /** The light the tiles stand in: from where the sun or moon is on the line, in the sky's colours of that moment. */
    /** Which of the brand's colours a tile is made of: by what it is for, so it never changes from person to person. */
    // Where each drawn sign's own middle is: how far right of 160, and how far down. By sign number.
    private static final float[] SIGN_DX = new float[32], SIGN_MY = new float[32];
    static {
        java.util.Arrays.fill(SIGN_MY, 70f);
        SIGN_MY[0] = 62f; SIGN_MY[1] = 67f; SIGN_DX[10] = 2f; SIGN_MY[10] = 68f; SIGN_MY[11] = 71f; SIGN_MY[12] = 66f; SIGN_MY[13] = 64f; SIGN_MY[14] = 72f; SIGN_DX[15] = 8f; SIGN_MY[15] = 73f; SIGN_MY[13] = 72f; SIGN_DX[14] = -5f; SIGN_MY[14] = 70f; SIGN_MY[17] = 72f; SIGN_MY[16] = 72f;
    }
    private static int tileHue(int con, String pkg) {
        if (con > 0) return P_COLOUR[0];
        if (pkg == null) return P_COLOUR[2];
        switch (appSign(pkg)) {
            case 10: return AUDIO;
            case 11: return P_COLOUR[1];
            case 12: return P_COLOUR[3];
            case 13: return 0xFFE9EEF8;
            case 14: return 0xFF35D0FF;
            case 15: case 16: return P_COLOUR[0];
            case 17: return P_COLOUR[1];
            default: return P_COLOUR[2];
        }
    }
    private final Paint paneP = new Paint(Paint.DITHER_FLAG), poolP = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final android.graphics.Matrix poolM = new android.graphics.Matrix();
    private final int[] poolHue = new int[10];
    private final android.graphics.Shader[] poolSh = new android.graphics.Shader[10];
    private final android.graphics.Shader pane = new android.graphics.LinearGradient(0f, 0f, 620f, 250f,
            new int[] {0x00FFF3DC, 0x00FFF3DC, 0x2EFFF3DC, 0x2EFFF3DC, 0x00FFF3DC, 0x00FFF3DC, 0x1AFFF3DC, 0x00FFF3DC}, new float[] {0f, 0.2f, 0.3f, 0.46f, 0.56f, 0.66f, 0.74f, 0.84f}, android.graphics.Shader.TileMode.REPEAT);
    private float tileDay;      // 1 with the sun well up, 0 in the dark, as for the people
    private void litUp(Theme t) {
        { float f = lightF(); f -= (float) Math.floor(f); tileDay = soft((sky.sunOn(f) + 4f) / 14f); }
        float at = lightF(), k = skyOn(), h = Math.abs(at - sky.dayFraction) > 0.002f ? sky.sunOn(at) : sky.sunHeight;
        float lx = SKY_L + (SKY_R - SKY_L) * (at < 0f || at > 1f ? at - (float) Math.floor(at) : at), up = soft((h + 8f) / 12f);
        // The window's light lies where the sun puts it, and slides a little with each step along the shelf, as a reflection does when you lean.
        float gu = soft((SystemClock.uptimeMillis() - glideAt) / GLIDE), from = glideR >= 0 ? glideC * 22f + glideR * 34f : focusCol * 22f + focusRow * 34f;
        poolM.setTranslate((960f - lx) * 0.8f - from - (focusCol * 22f + focusRow * 34f - from) * gu, 0f); pane.setLocalMatrix(poolM);
        paneP.setShader(null); paneP.setShader(pane); paneP.setAlpha(Math.round(255f * tileDay * (1f - 0.55f * cloudOf(at))));
        int key = (Math.round(lx / 3f) * 64 + Math.round(k * 63f)) * 31 + (skyH & 0xFCFCFC);
        if (key == batheKey) return;
        batheKey = key;
        int c = blend(skyH | 0xFF000000, lightAt(h) | 0xFF000000, 0.5f), far = skyM;
        float a = (30f + 62f * up) * (1f + 0.7f * k);
        bathe.setShader(new android.graphics.RadialGradient(lx, HORIZON, 1250f, new int[] {thin(c, a), thin(blend(c, far | 0xFF000000, 0.5f), a * 0.5f), thin(far, a * 0.16f)}, new float[] {0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP));
        rimP.setShader(new android.graphics.RadialGradient(lx, HORIZON, 1000f, new int[] {thin(blend(c, 0xFFFFFFFF, 0.3f), 2.1f * a), thin(c, a * 0.7f), thin(c, 0f)}, new float[] {0f, 0.45f, 1f}, android.graphics.Shader.TileMode.CLAMP));
    }

    private boolean solo;      // the magic: draw the chosen tile alone, and no ring
    private void grid(Canvas g, Theme t, boolean night) {
        if (!solo) { stars(g, t, HORIZON);      // the real ones; everything else is drawn over them

        // Header: the clock on the right, the sky across the top. The wordmark stays on the login
        // screen only; the row label already says whose shelf this is (014, the TE pass).
        clock.setColor(t.ink);
        // YouTube with a player open (playing or paused) while we are in front most likely has its small picture up, top right, where the clock is
        // (Laurie, 14 Dec 2026: "okay move it"). An app cannot ask where another app's picture is, so this is a guess
        // from what is playing; the clock then sits top left, which is empty on every shelf.
        boolean aside = true;      // always top left (16 Dec 2026): a floating picture, or the stick's microphone badge, sits top right
        if (aside) { clock.setTextAlign(Paint.Align.LEFT); g.drawText(clockText, 0, 5, LEFT, HEADER_BASE, clock); clock.setTextAlign(Paint.Align.RIGHT); }
        else g.drawText(clockText, 0, 5, RIGHT, HEADER_BASE, clock);

        long s0 = System.nanoTime();
        sky(g, t, night, 0f, MOON_R);
        nsSky = System.nanoTime() - s0;
        }

        // The grid. The person's own shape, small, sits before their name (Laurie, 13 Dec 2026).
        int group = 0;
        g.save();
        g.scale(shelfK, shelfK, LEFT, shelfTop);
        litUp(t);
        float headY = rowCount() > 0 ? rowY[0] - 58f : FIRST_LABEL_TOP;
        boolean movingHeaderMark = iris && irisFly
                || person == 0 && rowCount() == 0 && Steps.ON && steps.ownsShelfMark();
        if (!solo && !movingHeaderMark) {
        fill.setColor(P_COLOUR[person & 3]);
        g.save();
        g.translate(LEFT + 14f, headY + 4f);
        g.scale(0.17f, 0.17f);
        body(g, person, 0f, 0f);
        g.restore();
        // Tiny eyes on the mark (Laurie, 13 Dec 2026). Two still dots: at this size a lid or a glance would not read.
        fill.setColor(NAVY);
        for (int k = -1; k <= 1; k += 2) g.drawCircle(LEFT + 14f + k * 4.5f, headY + 4f + P_EYE_Y[person & 3] * 0.17f, 2.2f, fill);
        }
        head.setColor(t.inkMuted);
        for (int r = 0; r < rowCount(); r++) {
            for (int c = 0; c < tilesInRow(r); c++) {
                if (solo && (r != focusRow || c != focusCol)) continue;
                float mv = budgeX == null ? 0f : budge(r, c);
                // The tiles come in one after another once a person is chosen (Laurie, 18 Dec 2026: "in a staggered and exciting way"):
                // each rises from below, a little past and back, rigid; along the shelf in reading order, 80 ms apart, as the iris finishes.
                float inU = 1f, inLift = 0f;
                if (!solo && person >= 0) {
                    float since = SystemClock.uptimeMillis() - irisAt - irisLen * 0.55f - (r * 4 + c) * 80f;      // a touch earlier, as the iris is half open (Laurie, 19 Dec 2026; was 0.8)
                    if (since < 520f) {
                        inU = Math.max(0f, since / 520f); float d = inU - 1f, up = inU <= 0f ? 0f : 1f + 2.7f * d * d * d + 1.7f * d * d;
                        inLift = 70f * (1f - up); soon();
                    }
                }
                if (inU <= 0f) continue;
                int inL = inU < 0.5f ? g.saveLayerAlpha(tileX(c) - 60f, rowY[r] - 80f, tileX(c) + TILE_W + 60f, rowY[r] + TILE_H + 140f, Math.round(255f * soft(inU * 2f))) : -1;
                if (inLift != 0f) { if (inL < 0) inL = g.save(); g.translate(0f, inLift); }
                if (groupHead[r][c] != null && !solo) {
                    if (r + c > 0) head.setAlpha(Math.round(255f * (1f - mv) * (1f - mv)));
                    g.drawText(groupHead[r][c], tileX(c) + (r + c == 0 ? 44f : 0f), rowY[r] - 30f, head);
                    head.setAlpha(255);
                }
                boolean lit = r == focusRow && c == focusCol && skyAt < 0 && footAt < 0;   // chosen elsewhere: the tile rests
                String small = under[r][c];
                boolean missing = person >= 0 && launch[r][c] == null;
                float x = tileX(c), y = rowY[r];
                int veil = -1;
                if (mv > 0f) {
                    // One that stays on its line slides. One that goes to another line would plough over the rest, so it sinks away where it was and rises where it belongs.
                    if (Math.abs(budgeY[r][c]) < TILE_H * 0.6f) { x += budgeX[r][c] * mv; y += budgeY[r][c] * mv; }
                    else {
                        boolean off = mv > 0.5f;
                        float seen = soft(off ? mv * 2f - 1f : 1f - mv * 2f);
                        if (off) { x += budgeX[r][c]; y += budgeY[r][c] + 26f * (1f - seen); } else y += 26f * (1f - seen);
                        veil = g.saveLayerAlpha(x - 60f, y - 60f, x + TILE_W + 60f, y + TILE_H + 60f, Math.round(255f * seen));
                    }
                    invalidate();
                }
                box.set(x, y, x + TILE_W, y + TILE_H);
                // One hue, the person's, a step stronger for each group along the shelf: tints of one colour,
                // like hills going back into the air (Laurie, 13 Dec 2026).
                if (groupHead[r][c] != null) group++;
                long gl = SystemClock.uptimeMillis() - glideAt;
                float fo = lit ? soft(gl / GLIDE) : r == glideR && c == glideC ? 1f - soft(gl / GLIDE) : 0f;       // the fill arrives with the ring
                // A little depth (Laurie, 15 Dec 2026: "a tiny bit of faux 3D ... when they're selected"). The chosen tile is pushed
                // by the ring landing on it: it tips away from where the ring came from, rocks once the other way and lies flat.
                // Its sign stands a little in front of it, so the two slide over each other, and a gleam crosses as it tips.
                float tip = 0f, tx = 0f, ty = 0f;
                if (lit && gl < TIP) {
                    float u = gl / TIP;
                    tip = (float) (Math.sin(u * Math.PI * 2.0) * Math.pow(1f - u, 1.6)) * 15f;
                    tx = Math.signum(x - glideX) * (Math.abs(x - glideX) >= Math.abs(y - glideY) ? 1f : 0f);
                    ty = tx != 0f ? 0f : Math.signum(y - glideY);
                    soon();
                }
                g.save();
                if (tip != 0f) {
                    cam.save(); cam.setLocation(0f, 0f, -16f); cam.rotateY(tx * tip); cam.rotateX(-ty * tip * 1.3f); cam.getMatrix(tilt); cam.restore();
                    tilt.preTranslate(-x - TILE_W / 2f, -y - TILE_H / 2f); tilt.postTranslate(x + TILE_W / 2f, y + TILE_H / 2f);
                    g.concat(tilt);
                }
                int con = consoleAt[r][c];
                // Glass in any of the brand's colours (Laurie, 16 Dec 2026: not recoloured to the person; "more see-through", and they
                // should "mimic how the characters behave on the top screen"). So: the sky shows through; by day every tile
                // carries its colour, as the sun goes they sink to dark glass, and the chosen one keeps its colour, like the people.
                int hue = tileHue(con, pkgAt[r][c]);
                fill.setColor(blend(blend(t.tile, hue, 0.08f + 0.12f * tileDay), blend(t.tileFocus, hue, 0.36f), fo));
                fill.setAlpha(solo ? 255 : Math.round(150f + 20f * tileDay + 60f * fo));
                g.drawRoundRect(box, RADIUS, RADIUS, fill);
                fill.setAlpha(255);
                // The light falls on the furniture too (Laurie, 15 Dec 2026: "light bleeds into everything"): one glow, placed on the
                // screen where the sun or moon is, is laid over every tile, so the near ones are warm and the far ones are not.
                g.drawRoundRect(box, RADIUS, RADIUS, bathe);
                if (tileDay > 0.02f) g.drawRoundRect(box, RADIUS, RADIUS, paneP);      // daylight through one window, across them all
                if (tileDay < 0.98f && (launch[r][c] != null || con > 0)) {                          // at night each sign lights its own panel a little
                    int hk = 0; while (hk < poolHue.length - 1 && poolHue[hk] != 0 && poolHue[hk] != hue) hk++;
                    if (poolHue[hk] != hue) { poolHue[hk] = hue; poolSh[hk] = new android.graphics.RadialGradient(0f, 0f, 175f, new int[] {thin(hue, 120f), thin(hue, 62f), thin(hue, 16f), thin(hue, 0f)}, new float[] {0f, 0.3f, 0.7f, 1f}, android.graphics.Shader.TileMode.CLAMP); }
                    poolM.setTranslate(x + 160f, y + 72f); poolSh[hk].setLocalMatrix(poolM);
                    poolP.setShader(null); poolP.setShader(poolSh[hk]); poolP.setAlpha(Math.round(255f * (1f - tileDay) * (1f - 0.45f * fo)));
                    g.drawRoundRect(box, RADIUS, RADIUS, poolP);
                }
                if (tip != 0f) {
                    float gx = x + TILE_W * (0.5f + tip * 0.06f * (tx != 0f ? tx : ty));
                    gleam.setShader(new android.graphics.LinearGradient(gx - 90f, y, gx + 90f, y + 60f, new int[] {0x00FFFFFF, 0x00FFFFFF | Math.round(Math.min(46f, Math.abs(tip) * 7f)) << 24, 0x00FFFFFF}, null, android.graphics.Shader.TileMode.CLAMP));
                    g.drawRoundRect(box, RADIUS, RADIUS, gleam);
                }
                if (!lit) {                                  // focus is the ring alone, not three lines deep (014)
                    stroke.setColor(t.line);
                    stroke.setStrokeWidth(BORDER_W);
                    stroke.setColor(blend(t.line, hue, 0.25f + 0.35f * tileDay));
                    g.drawRoundRect(box, RADIUS, RADIUS, stroke); g.drawRoundRect(box, RADIUS, RADIUS, rimP);
                }
                /*
                 * The tile is the sign (studio proposal, 13 Dec 2026, after Laurie: "tiny little icons in the corner ...
                 * laughable", "Empire of Signs"). One large gesture fills the top of the tile with room left empty round
                 * it; the name is a caption, bottom left. An app wears its own icon, large. A thing no app owns is
                 * drawn here from flat shapes with the person's colour as its face. Chosen, the eyes belong to the
                 * sign: on the face of a drawn sign, or peeping over the top edge of an icon.
                 */
                if (lit) pose(c, true);
                android.graphics.drawable.Drawable pic = iconAt[r][c];
                boolean set = launch[r][c] != null || con > 0;
                // 14 Dec 2026, Laurie on the pasted app logos: "looking bad ... when I said use the original icons, I
                // didn't mean in that way"; the drawn signs she likes. So an app is its name alone until design answers.
                // Then, the same night: "We don't want these panels to have the names only ... use symbols, to be
                // beautiful ... and to communicate what the app is." So each app we know gets a drawn sign of what it
                // is for (a clapperboard, a play screen, keys, a mast, a record, a voice, a ball): nobody's logo.
                int as = con == 0 ? appSign(pkgAt[r][c]) : 0;
                if (set) signFace = hue;      // its true colour at every hour: dimmed with the sun it went muddy, lime to olive and yellow to brown (Laurie, 17 Dec 2026). The panel takes the light instead
                g.save();       // the sign: it stands in front of the tile, and a tile that will not open keeps room for saying why
                g.translate(tx * tip * 1.1f, ty * tip * 1.1f - 3f * fo);
                if (magicAt > 0 && lit) {      // the sign hops for joy as it is chosen: up, a lean one way and the other, and down, rigid all the way
                    float hu = Math.min(1f, (SystemClock.uptimeMillis() - magicAt) / 560f);
                    g.translate(0f, -15f * (float) Math.sin(Math.PI * hu)); g.rotate(9f * (float) (Math.sin(2.0 * Math.PI * hu) * (1.0 - 0.4 * hu)), x + 160f, y + 70f);
                }
                // Smaller, and each sign's own middle on the tile's middle (Laurie, 16 Dec 2026: "a bit off-center ... scale them down").
                int mid = (as > 0 ? as : con) & 31;
                boolean says = !set || small != null || !known(as, con, pkgAt[r][c]);      // a tile with something to explain keeps its words
                float nm = says ? 1f : fo;      // the sign alone, larger; its name rises as the ring arrives (Laurie, 17 Dec 2026: "do we need to take up so much room with the title ... or is it now obvious what they are?")
                float sk = set ? 0.98f - 0.13f * nm : 0.7f;
                g.translate(x + 160f, y + (set ? 90f - 20f * nm : 60f)); g.scale(sk, sk); g.translate(-x - 160f - SIGN_DX[mid], -y - SIGN_MY[mid]);
                if (as > 0) {
                    sign(g, t, as, x, y, set, lit);
                }
                else if (!LOGOS && launch[r][c] != null && con == 0 && pkgAt[r][c] != null) { if (lit) eyes(g, x + 160f, y + 70f, t.ink); }
                else if (pic != null) {
                    if (lit) eyes(g, x + 160f, y + 30f, t.ink);     // half hidden behind the icon's top edge
                    pic.setBounds((int) x + 110, (int) y + 28, (int) x + 210, (int) y + 128);
                    pic.setAlpha(set ? 255 : 90);                   // there, but it will not open: faded, and the caption says why
                    pic.draw(g);
                    pic.setAlpha(255);
                } else if (con > 0 || pkgAt[r][c] == null) sign(g, t, con, x, y, set, lit);
                else {                                           // an app that is not on this telly: an empty, dashed package
                    stroke.setColor(t.inkMuted); stroke.setStrokeWidth(3f); stroke.setPathEffect(MISSING);
                    g.drawRoundRect(x + 72f, y + 26f, x + 248f, y + 122f, 10f, 10f, stroke);
                    stroke.setPathEffect(null); stroke.setStrokeWidth(BORDER_W);
                }
                g.restore();
                signFace = 0;
                text.setTextSize(30f);
                text.setColor(set ? t.ink : t.inkMuted);
                // Sign and name share one middle line (Laurie, 15 Dec 2026: "centre the funny icons").
                String why = small != null ? small : !set ? "not installed" : null;
                text.setTextAlign(Paint.Align.CENTER);
                if (nm > 0.01f) { text.setAlpha(Math.round(255f * nm)); g.drawText(label[r][c], x + 160f, y + (why == null ? 154f + 14f * (1f - nm) : 134f), text); text.setAlpha(255); }
                text.setTextAlign(Paint.Align.LEFT);
                text.setTextSize(36f);
                if (why != null) {
                    note.setColor(t.inkMuted); note.setTextAlign(Paint.Align.CENTER);
                    g.drawText(why, x + 160f, y + 167f, note);
                    note.setTextAlign(Paint.Align.LEFT);
                }
                if (lit && !solo) {
                    float back = 1f - ease(gl / GLIDE);   // the ring glides in
                    box.set(x, y, x + TILE_W, y + TILE_H);
                    box.offset((glideX - x) * back, (glideY - y) * back);
                    box.inset(-RING_GROW, -RING_GROW);
                    stroke.setColor(skyAt >= 0 || footAt >= 0 ? t.line : P_COLOUR[person & 3]);   // the ring goes quiet while the sky is chosen
                    stroke.setStrokeWidth(RING_W);
                    if (skyAt < 0 && footAt < 0) {        // on every shelf now, not only the consoles (Laurie, 16 Dec 2026: "move that jazzy rainbow effect ... top level")
                        // The electric edge: the ring is a turning sweep of colour with two wider, fainter copies as its
                        // glow. It turns for six seconds after the ring lands, slowing all the way, then holds still.
                        float u = Math.min(1f, (SystemClock.uptimeMillis() - glideAt) / 6000f);
                        if (u < 1f) soon();
                        spin(box.centerX(), box.centerY(), 40f + (r * 3 + c) * 67f + 720f * (1f - (1f - u) * (1f - u)));
                        for (int k = 2; k >= 0; k--) {
                            edge.setStrokeWidth(RING_W + k * 9f + (1f - u) * k * 5f);
                            edge.setAlpha(k == 0 ? 255 : Math.round(46f * (k == 1 ? 1f : 0.5f) * (1f + 1.1f * (1f - u))));
                            g.drawRoundRect(box, RING_RADIUS, RING_RADIUS, edge);
                        }
                    } else g.drawRoundRect(box, RING_RADIUS, RING_RADIUS, stroke);
                }
                g.restore();
                if (veil >= 0) g.restoreToCount(veil);
                if (inL >= 0) g.restoreToCount(inL);
            }
        }
        g.restore();
        if (solo) return;
        // No cast on the shelf (Laurie, 12 Dec 2026): the chosen person's colour on the ring and the name says who is on.
        // The Land (four small figures bottom right, 4 Dec) was overkill; it is in git history at babcbc3.
        // Suggestions, when switched on and the Mac has left a list: plain words in the empty right-hand side.
        for (int i = 0; i < suggestCount; i++)
            g.drawText(suggest[i], SUGGEST_X, FIRST_LABEL_TOP + 28f + i * 48f, i == 0 ? head : note);
        // One line of plain words: why a shelf is empty.
        note.setColor(t.inkMuted);
        float noteY = (rowCount() > 0 ? shelfY(rowY[rowCount() - 1] + TILE_H) : FIRST_LABEL_TOP) + 76f;
        if (person < 0 || Apps.GROWN_UP[person]) {
            // Spec 040: under a third row of tiles these words landed on the status row, and "back to" sat on the chosen
            // tile's ring. Now a third row sends the words to the middle of the status row, and "back to" lives there too,
            // giving way to the words, and to a long now-playing line.
            boolean low = noteY > STATUS_Y - 70f;
            if (!low) g.drawText(line, LEFT, noteY, note);
            String mid = low && !line.isEmpty() ? line : backToLine;
            note.setTextAlign(Paint.Align.CENTER);
            float half = note.measureText(mid) / 2f + 40f;       // only where there is room on both sides of it
            if (!mid.isEmpty() && musicEnd() < 960f - half && RIGHT - note.measureText(weather.line) > 960f + half) g.drawText(mid, 960f, STATUS_Y, note);
            note.setTextAlign(Paint.Align.LEFT);
            // One status row on one baseline (014): now playing on the left, the readings on the right.
            g.save(); g.translate(musicDx, 0f); musicLine(g, t, STATUS_Y); g.restore();
            lifeButton(g, t, STATUS_Y);
            toadButton(g, t, STATUS_Y);
            note.setTextAlign(Paint.Align.RIGHT);
            g.drawText(weather.line, RIGHT, STATUS_Y, note);
            note.setTextAlign(Paint.Align.LEFT);
        }
    }

    // The consoles' edge: one sweep of colour, turned about the tile's own middle.
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Matrix turn = new android.graphics.Matrix();
    private final android.graphics.SweepGradient sweep = new android.graphics.SweepGradient(0f, 0f,
            new int[] {AUDIO, 0xFF35D0FF, 0xFF2B3BFF, 0xFFFF5FD2, 0xFFFFD166, AUDIO}, null);
    { edge.setStyle(Paint.Style.STROKE); edge.setShader(sweep); }

    private void spin(float cx, float cy, float deg) {
        turn.setRotate(deg);
        turn.postTranslate(cx, cy);
        sweep.setLocalMatrix(turn);
    }

    private static final android.graphics.DashPathEffect MISSING = new android.graphics.DashPathEffect(new float[] {10f, 8f}, 0f);

    /**
     * A drawn sign, for a thing no app owns: 0 settings, 1 arcade, 2 sixteen-bit, 3 handheld, 4 the Shard. Flat
     * shapes inside the tile's box at x, y. The person's colour is its face; the eyes sit on the face when chosen.
     * Not set up: the face goes grey. Generic forms only, nobody's product.
     */
    /** Which drawn sign an app wears, by what it is for; 0 means none is drawn for it yet. */
    /** Does the sign alone say what this is? An app we have no sign for keeps its name. */
    private static boolean known(int as, int con, String pkg) { return as > 0 && as != 16 || con > 0 || pkg == null; }
    private static int appSign(String pkg) {
        if (pkg == null) return 0;
        if (pkg.equals("com.stremio.one")) return 10;
        if (pkg.startsWith("app.smarttube")) return 11;
        if (pkg.equals("com.limelight")) return 12;
        if (pkg.equals("nl.sanderjanssen.ntstv")) return 13;
        if (pkg.equals("com.bandcamp.android")) return 14;
        if (pkg.equals("tv.oro")) return 15;
        if (pkg.equals("au.com.shiftyjelly.pocketcasts")) return 17;
        if (pkg.startsWith("no.mwmai.")) return 16;
        return 0;
    }

    private void sign(Canvas g, Theme t, int which, float x, float y, boolean set, boolean lit) {
        int face = signFace != 0 ? signFace : set ? P_COLOUR[person & 3] : t.inkMuted, ink = signInk != 0 ? signInk : set ? t.ink : t.inkMuted;
        float ex = 160f, ey = 36f, es = 0.55f;
        stroke.setColor(ink);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        switch (which) {
            case 0:    // settings: three sliders, a knob on each
                stroke.setStrokeWidth(8f);
                for (int i = 0; i < 3; i++) g.drawLine(x + 70f, y + 30f + i * 32f, x + 250f, y + 30f + i * 32f, stroke);
                fill.setColor(face);
                g.drawCircle(x + 110f, y + 30f, 18f, fill); g.drawCircle(x + 200f, y + 62f, 18f, fill); g.drawCircle(x + 140f, y + 94f, 18f, fill);
                ex = 200f; ey = 61f; es = 0.4f;
                break;
            case 1:    // arcade: a slab, a shaft, a ball for a face, one button
                fill.setColor(ink);
                g.drawRoundRect(x + 80f, y + 96f, x + 240f, y + 120f, 6f, 6f, fill);
                g.drawCircle(x + 216f, y + 84f, 9f, fill);
                stroke.setStrokeWidth(10f);
                g.drawLine(x + 160f, y + 96f, x + 160f, y + 50f, stroke);
                fill.setColor(face);
                g.drawCircle(x + 160f, y + 38f, 24f, fill);
                ey = 37f;
                break;
            case 2:    // sixteen-bit: a wide pad, a cross and two buttons
                fill.setColor(face);
                g.drawRoundRect(x + 60f, y + 30f, x + 260f, y + 104f, 16f, 16f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 86f, y + 61f, x + 122f, y + 73f, fill); g.drawRect(x + 98f, y + 49f, x + 110f, y + 85f, fill);
                g.drawCircle(x + 216f, y + 74f, 9f, fill); g.drawCircle(x + 240f, y + 58f, 9f, fill);
                ex = 163f; ey = 62f; es = 0.6f;
                break;
            case 3:    // handheld: a tall body, a screen where the eyes live, a cross and two buttons
                fill.setColor(face);
                g.drawRoundRect(x + 118f, y + 10f, x + 202f, y + 122f, 12f, 12f, fill);
                fill.setColor(ink);
                g.drawRoundRect(x + 130f, y + 22f, x + 190f, y + 64f, 4f, 4f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 132f, y + 88f, x + 152f, y + 96f, fill); g.drawRect(x + 138f, y + 82f, x + 146f, y + 102f, fill);
                g.drawCircle(x + 176f, y + 90f, 5f, fill); g.drawCircle(x + 188f, y + 100f, 5f, fill);
                ey = 43f; es = 0.5f;
                break;
            case 5:    // eight-bit: a flat brick of a pad, a cross, two pills, two buttons in a row
                fill.setColor(face);
                g.drawRoundRect(x + 70f, y + 38f, x + 250f, y + 102f, 4f, 4f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 88f, y + 66f, x + 122f, y + 76f, fill); g.drawRect(x + 100f, y + 54f, x + 110f, y + 88f, fill);
                g.drawRoundRect(x + 142f, y + 82f, x + 162f, y + 89f, 3f, 3f, fill); g.drawRoundRect(x + 168f, y + 82f, x + 188f, y + 89f, 3f, 3f, fill);
                g.drawCircle(x + 210f, y + 74f, 9f, fill); g.drawCircle(x + 234f, y + 74f, 9f, fill);
                ex = 165f; ey = 58f; es = 0.4f;
                break;
            case 6:    // thirty-two-bit: a pad with two grips, a cross and a diamond of four
                fill.setColor(face);
                g.drawRoundRect(x + 80f, y + 26f, x + 240f, y + 84f, 20f, 20f, fill);
                g.drawRoundRect(x + 80f, y + 50f, x + 122f, y + 120f, 18f, 18f, fill);
                g.drawRoundRect(x + 198f, y + 50f, x + 240f, y + 120f, 18f, 18f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 94f, y + 51f, x + 124f, y + 59f, fill); g.drawRect(x + 105f, y + 40f, x + 113f, y + 70f, fill);
                g.drawCircle(x + 211f, y + 43f, 5f, fill); g.drawCircle(x + 223f, y + 55f, 5f, fill);
                g.drawCircle(x + 211f, y + 67f, 5f, fill); g.drawCircle(x + 199f, y + 55f, 5f, fill);
                ex = 160f; ey = 54f; es = 0.42f;
                break;
            case 7:    // sixty-four-bit: three prongs, a thumbstick on the middle one
                fill.setColor(face);
                g.drawRoundRect(x + 74f, y + 24f, x + 246f, y + 74f, 22f, 22f, fill);
                g.drawRoundRect(x + 74f, y + 46f, x + 112f, y + 114f, 17f, 17f, fill);
                g.drawRoundRect(x + 141f, y + 46f, x + 179f, y + 122f, 17f, 17f, fill);
                g.drawRoundRect(x + 208f, y + 46f, x + 246f, y + 114f, 17f, 17f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 84f, y + 46f, x + 108f, y + 53f, fill); g.drawRect(x + 92.5f, y + 37.5f, x + 99.5f, y + 61.5f, fill);
                g.drawCircle(x + 160f, y + 94f, 9f, fill);
                g.drawCircle(x + 218f, y + 44f, 6f, fill); g.drawCircle(x + 232f, y + 56f, 6f, fill);
                ex = 160f; ey = 48f; es = 0.4f;
                break;
            case 9:    // the Jaguar: a broad pad with a telephone's worth of keys
                fill.setColor(face);
                g.drawRoundRect(x + 84f, y + 18f, x + 236f, y + 120f, 24f, 24f, fill);
                fill.setColor(NAVY);
                g.drawRect(x + 96f, y + 43f, x + 126f, y + 51f, fill); g.drawRect(x + 107f, y + 32f, x + 115f, y + 62f, fill);
                for (int i = 0; i < 3; i++) g.drawCircle(x + 196f + i * 14f, y + 56f - i * 9f, 6f, fill);
                fill.setColor(ink);
                for (int i = 0; i < 12; i++) g.drawRoundRect(x + 137f + i % 3 * 17f, y + 72f + i / 3 * 11f, x + 149f + i % 3 * 17f, y + 79f + i / 3 * 11f, 2f, 2f, fill);
                ex = 160f; ey = 40f; es = 0.4f;
                break;
            case 8:    // PC classics: a deep old monitor on its stand; the eyes are on the screen
                fill.setColor(ink);
                g.drawRoundRect(x + 96f, y + 8f, x + 224f, y + 98f, 10f, 10f, fill);
                g.drawRect(x + 146f, y + 98f, x + 174f, y + 110f, fill);
                g.drawRoundRect(x + 112f, y + 108f, x + 208f, y + 120f, 5f, 5f, fill);
                fill.setColor(face);
                g.drawRoundRect(x + 107f, y + 19f, x + 213f, y + 87f, 5f, 5f, fill);
                ex = 160f; ey = 52f; es = 0.55f;
                break;
            case 10:   // films and telly: a clapperboard, its stick lifted; the eyes are on the slate
                fill.setColor(face);
                g.drawRoundRect(x + 98f, y + 54f, x + 222f, y + 120f, 8f, 8f, fill);
                g.save();
                g.rotate(-12f, x + 98f, y + 50f);
                fill.setColor(ink);
                g.drawRoundRect(x + 98f, y + 30f, x + 226f, y + 50f, 4f, 4f, fill);
                fill.setColor(NAVY);
                for (int i = 0; i < 4; i++) {
                    path.rewind(); path.moveTo(x + 108f + i * 30f, y + 50f); path.lineTo(x + 120f + i * 30f, y + 30f);
                    path.lineTo(x + 132f + i * 30f, y + 30f); path.lineTo(x + 120f + i * 30f, y + 50f); path.close();
                    g.drawPath(path, fill);
                }
                g.restore();
                ex = 160f; ey = 88f; es = 0.5f;
                break;
            case 11:   // videos: a screen with a play mark; the eyes peep over its top
                fill.setColor(face);
                g.drawRoundRect(x + 84f, y + 26f, x + 236f, y + 116f, 22f, 22f, fill);
                fill.setColor(NAVY);
                path.rewind(); path.moveTo(x + 144f, y + 50f); path.lineTo(x + 144f, y + 96f); path.lineTo(x + 186f, y + 73f); path.close();
                g.drawPath(path, fill);
                ex = 160f; ey = 39f; es = 0.3f;
                break;
            case 12:   // PC games: four keys, the hand's home on a keyboard
                fill.setColor(ink);
                g.drawRoundRect(x + 140f, y + 22f, x + 180f, y + 62f, 7f, 7f, fill);
                fill.setColor(face);
                for (int i = 0; i < 3; i++) g.drawRoundRect(x + 94f + i * 46f, y + 70f, x + 134f + i * 46f, y + 110f, 7f, 7f, fill);
                ex = 160f; ey = 90f; es = 0.3f;
                break;
            case 13:   // NTS: its three letters on a panel, the face above them
                fill.setColor(face);
                g.drawRoundRect(x + 104f, y + 8f, x + 216f, y + 136f, 8f, 8f, fill);
                fill.setColor(NAVY);
                g.save(); g.translate(x + 160f - 13.1f * 4.5f, y + 43f - 4.7f * 4.5f); g.scale(4.5f, 4.5f); g.drawPath(Marks.nts(), fill); g.restore();
                ex = 160f; ey = 26f; es = 0.4f;
                break;
            case 14:   // Bandcamp: the leaning slab, with a face on it
                fill.setColor(face);
                path.rewind(); path.moveTo(x + 84f, y + 112f); path.lineTo(x + 180f, y + 112f); path.lineTo(x + 225f, y + 29f); path.lineTo(x + 129f, y + 29f); path.close();
                g.drawPath(path, fill);
                ex = 156f; ey = 68f; es = 0.6f;
                break;
            case 17:   // Pocket Casts: the disc and its two open rings, a face in the middle
                fill.setColor(face);
                g.drawCircle(x + 160f, y + 72f, 58f, fill);
                fill.setColor(NAVY);
                g.save(); g.translate(x + 160f, y + 72f); g.scale(1.933f, 1.933f); g.drawPath(Marks.rings(), fill); g.restore();
                ex = 160f; ey = 72f; es = 0.3f;
                break;
            case 15:   // singing as the old singers do, a hand cupped behind the ear to hear themselves, eyes shut (Laurie, 17 Dec 2026, of Ewan MacColl)
                fill.setColor(face);
                g.drawCircle(x + 142f, y + 72f, 52f, fill);
                g.drawCircle(x + 196f, y + 70f, 13f, fill);                      // the ear
                fill.setColor(NAVY);
                g.drawCircle(x + 197f, y + 70f, 5.5f, fill);
                box.set(x + 116f, y + 82f, x + 144f, y + 112f); g.drawOval(box, fill);      // the mouth, wide on a long vowel
                if (!lit) {
                    stroke.setColor(NAVY); stroke.setStrokeWidth(5f);
                    for (int k = 0; k < 2; k++) { box.set(x + 110f + k * 30f, y + 50f, x + 126f + k * 30f, y + 64f); g.drawArc(box, 20f, 140f, false, stroke); }
                    stroke.setColor(ink);
                }
                stroke.setStrokeWidth(19f);                                          // the hand: fingers round the back of the ear, and the arm, in one
                box.set(x + 160f, y + 34f, x + 226f, y + 106f);
                path.rewind(); path.arcTo(box, -72f, 132f, true); path.lineTo(x + 236f, y + 132f);
                stroke.setStrokeJoin(Paint.Join.ROUND); g.drawPath(path, stroke); stroke.setStrokeJoin(Paint.Join.MITER);
                stroke.setColor(NAVY); stroke.setStrokeWidth(3f);
                for (int k = 0; k < 2; k++) {
                    double q = Math.toRadians(-44 + k * 30);
                    float qc = (float) Math.cos(q), qs = (float) Math.sin(q);
                    g.drawLine(x + 193f + 30f * qc, y + 70f + 33f * qs, x + 193f + 41f * qc, y + 70f + 44f * qs, stroke);
                }
                stroke.setColor(ink);
                ex = 130f; ey = 58f; es = 0.5f;
                break;
            case 16: { // football (19 Dec 2026, Laurie: "the icon is quite poor"): a goal, its net, and the ball in front with a face
                stroke.setStrokeWidth(3f); stroke.setAlpha(90);                      // the net, faint behind
                for (int i = 1; i < 6; i++) g.drawLine(x + 70f + i * 30f, y + 20f, x + 70f + i * 30f, y + 124f, stroke);
                for (int i = 1; i < 4; i++) g.drawLine(x + 70f, y + 20f + i * 26f, x + 250f, y + 20f + i * 26f, stroke);
                stroke.setAlpha(255); stroke.setStrokeWidth(9f);                     // the posts and the bar, as thick as the sliders
                path.rewind(); path.moveTo(x + 70f, y + 126f); path.lineTo(x + 70f, y + 18f); path.lineTo(x + 250f, y + 18f); path.lineTo(x + 250f, y + 126f);
                stroke.setStrokeJoin(Paint.Join.ROUND); g.drawPath(path, stroke); stroke.setStrokeJoin(Paint.Join.MITER);
                float bx = x + 186f, by = y + 94f, br = 42f;
                fill.setColor(face);
                g.drawCircle(bx, by, br, fill);
                g.save();                                                            // the ball's patches, round its rim only: its middle is its face
                path.rewind(); path.addCircle(bx, by, br, android.graphics.Path.Direction.CW); g.clipPath(path);
                fill.setColor(NAVY);
                for (int k = 0; k < 5; k++) {
                    double a0 = Math.toRadians(-54 + k * 72);
                    float px = bx + 41f * (float) Math.cos(a0), py = by + 41f * (float) Math.sin(a0);
                    path.rewind();
                    for (int i = 0; i < 5; i++) {
                        double a = a0 + Math.toRadians(i * 72);      // a corner outwards, so a flat side faces the middle
                        if (i == 0) path.moveTo(px + 15f * (float) Math.cos(a), py + 15f * (float) Math.sin(a));
                        else path.lineTo(px + 15f * (float) Math.cos(a), py + 15f * (float) Math.sin(a));
                    }
                    path.close(); g.drawPath(path, fill);
                }
                g.restore();
                ex = 186f; ey = 88f; es = 0.46f;
                break;
            }
            default:   // the Shard: a splinter standing on the attic floor
                fill.setColor(face);
                path.rewind(); path.moveTo(x + 130f, y + 122f); path.lineTo(x + 158f, y + 6f); path.lineTo(x + 186f, y + 28f); path.lineTo(x + 202f, y + 122f); path.close();
                g.drawPath(path, fill);
                stroke.setStrokeWidth(6f);
                g.drawLine(x + 96f, y + 122f, x + 236f, y + 122f, stroke);
                ex = 168f; ey = 70f;
        }
        stroke.setStrokeCap(Paint.Cap.BUTT);
        stroke.setStrokeWidth(BORDER_W);
        if (lit) {
            g.save();
            g.translate(x + ex, y + ey);
            g.scale(es, es);
            eyes(g, 0f, 0f, NAVY);
            g.restore();
        }
    }

    /*
     * The Consoles screen (specs/035; Laurie, 14 Dec 2026: "the console and handheld stuff fleshed out with the
     * wonderful icons and the new iridescent gaming vibes"). Its own dark, whatever the hour. Eight machines, each a
     * large drawn sign in its own colour inside an edge of turning colour. Moving to one sends a band of that colour
     * across it once, then everything is still: no drawing at rest. Honest: a machine with no app behind it says
     * "not set up", is drawn fainter, and OK says what it would need.
     */
    private boolean consOpen, jagOpen, psxOpen;
    private int consAt = 4, signFace, signInk, jagAt, psxAt, psxOf = 4;      // psxOf: whose box shelf is open, by its place in Apps.MACHINES
    private long sheenAt;
    private String consLine = "";
    /*
     * The cards by their place in Apps.MACHINES. Named, so a card can be put in without hunting numbers (19 Dec 2026: Dreamcast
     * went in after N64, Laurie: "PlayStation 1, then N64, then Dreamcast"). The first SHELVES cards have box shelves (Apps.shelf).
     */
    private static final int SHELVES = Apps.shelf.length, JAG = 7, PCG = 8, SHARD = 9, CARDS = 10;
    // The order on screen, left to right, top to bottom (Laurie, 19 Dec 2026: "PlayStation, then N64, then PC games, then handheld,
    // then Jaguar, then 8-bit, then 16-bit, then arcade, then shard"; Dreamcast, added that day, sits after N64 as she asked earlier).
    private static final int[] POS_CARD = {4, 5, 6, 8, 3, 7, 1, 2, 0, 9};      // place -> card (index in Apps.MACHINES)
    private static final int[] CARD_POS = {8, 6, 7, 4, 0, 1, 2, 5, 3, 9};      // card -> place
    private final Intent[] consGo = new Intent[CARDS];
    private static final int[] SIGN_OF = {1, 5, 2, 3, 6, 7, 6, 9, 8, 4};
    private static final int[] HUE = {0xFFFF5FD2, 0xFFFFD166, 0xFF35D0FF, 0xFF5FF0C0, AUDIO, 0xFFFF8A5F, 0xFFFFA347, 0xFFEE5A22, 0xFF7C9BFF, 0xFF2A85FF};      // the Shard is blue (Laurie, 16 Dec 2026)
    // Laurie, 16 Dec 2026: the console page "deviates from the rest", "out-of-date effects", icons "crudely placed on our squares".
    // So it now wears the shelves' own night colours, a plain edge and the person's ring, and her pictures stand without plates.
    // ELECTRIC = true brings back the purple, the turning rainbow edges and the burst of colour.
    private static final boolean ELECTRIC = false;
    private static final int CONS_DARK = ELECTRIC ? 0xFF0A0620 : 0xFF0A0D12, CONS_CARD = ELECTRIC ? 0xFF1B1140 : 0xFF1A2740,
        CONS_INK = ELECTRIC ? 0xFFF2EEFF : 0xFFEEF1F6, CONS_DIM = ELECTRIC ? 0xFFA79FCB : 0xFFAEB8C9;
    private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    { sheen.setShader(sweep); }

    private final android.graphics.Bitmap[] consPic = new android.graphics.Bitmap[CARDS];
    private final Paint hard = new Paint();      // no smoothing: pixel drawings scale by whole numbers
    private void consoles() {
        Apps.scan(getContext());
        Fetch.refresh(getContext(), shardBack);      // what the Shard has now (spec 059); the kept list shows meanwhile
        android.content.pm.PackageManager pm = getContext().getPackageManager();
        for (int i = 0; i < CARDS; i++) {
            String p = Apps.MACHINES[i][2];
            String core = Apps.MACHINES[i][3];
            if (p.length() == 0) { consGo[i] = null; continue; }
            if (core.startsWith("sunshine:")) {
                String appId = core.substring(9);     // Moonlight reads it as text: a number gives "Provided App is not valid" (tried 16 Dec 2026)
                consGo[i] = new Intent(Intent.ACTION_MAIN);
                consGo[i].setClassName(p, Apps.ML_TRAMPOLINE);
                consGo[i].putExtra("UUID", Apps.SUNSHINE_UUID);
                consGo[i].putExtra("Name", Apps.SUNSHINE_NAME);
                consGo[i].putExtra("AppId", appId);
                consGo[i].putExtra("AppName", Apps.MACHINES[i][4]);
            } else if (core.length() > 0) {
                consGo[i] = new Intent();
                consGo[i].setClassName(p, Apps.RA_ACTIVITY);
                consGo[i].putExtra("LIBRETRO", Apps.CORES_DIR + core);
            } else {
                consGo[i] = pm.getLeanbackLaunchIntentForPackage(p);
                if (consGo[i] == null) consGo[i] = pm.getLaunchIntentForPackage(p);
            }
        }
        // Her own console pictures (Laurie, 14 Dec 2026: "those wonderful PNG icons of the different consoles ... that
        // sort of awesome retro feel"). Six 32 x 32 pixel drawings from her kit, drawn six times larger with hard
        // edges. Who drew them is not recorded in the kit, so they are for this private stick only, never published.
        // Dreamcast is the pack's own (c6). Jaguar (c7) and PC games (c8) were drawn on 19 Dec 2026 in the pack's manner, 32 x 32,
        // a black outline and light-edge shading, because the pack has neither (Laurie: "a pixel icon that matches the others").
        // The Shard keeps its drawn sign.
        hard.setFilterBitmap(false);      // new paints smooth pictures by default; these must stay hard-edged
        if (consPic[0] == null) {
            android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
            o.inScaled = false;
            for (int i = 0; i < CARDS; i++) {
                int id = getResources().getIdentifier("c" + i, "drawable", getContext().getPackageName());
                if (id != 0) consPic[i] = android.graphics.BitmapFactory.decodeResource(getResources(), id, o);
            }
        }
        consLine = "";
        Covers.again(); tiltFrom(1, 0); duskOpen = SystemClock.uptimeMillis();
        pads();
        consRing.setShader(new android.graphics.ComposeShader(new android.graphics.SweepGradient(0f, 0f,
                new int[] {HUE[0], HUE[1], HUE[2], HUE[3], HUE[JAG], HUE[5], HUE[0]}, null), BAND, android.graphics.PorterDuff.Mode.DST_IN));
        consOpen = true; ballOpen = false;
        sheenAt = SystemClock.uptimeMillis();
        sound(Sound.LAND);
        invalidate();
    }

    /*
     * Is there a controller? (Laurie, 14 Dec 2026: "build and improve our gaming placeholder".) Asked of the stick
     * itself when the screen opens and on each key, never on a clock and never of the network: anything connected that
     * has thumbsticks counts; the remote does not. The screen says which, or says plainly that there is none.
     */
    private String padLine = "";
    private boolean padOn;
    private final Paint consRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint personRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private void pads() {
        String name = null;
        int n = 0;
        int[] ids = android.view.InputDevice.getDeviceIds();
        for (int k = 0; k < ids.length; k++) {
            android.view.InputDevice d = android.view.InputDevice.getDevice(ids[k]);
            if (d == null || d.isVirtual() || (d.getSources() & android.view.InputDevice.SOURCE_JOYSTICK) != android.view.InputDevice.SOURCE_JOYSTICK) continue;
            if (n++ == 0) name = d.getName();
        }
        padOn = n > 0;
        padLine = n == 0 ? "No controller connected: games need one" : n == 1 ? "Controller: " + name : n + " controllers: " + name + " and " + (n - 1) + " more";
    }

    /*
     * The light behind the games (Laurie, 16 Dec 2026: "bring back a bit of the EXR magic ... a beautiful sunset or a beautiful
     * sunrise with a little bit of movement. We don't need an actual sun, a little bit of movement to the gradients"). Two small
     * pictures in the colours read from her photographs, a dusk and a dawn, made once; each drifts by itself and one fades slowly
     * into the other and back. It moves for two minutes after a key and then holds still.
     */
    private android.graphics.Bitmap duskPic, dawnPic;
    private long duskOpen;
    private static final int[][] DUSK = {{0x0B1030, 0x2A2456, 0x8A4A7A, 0xFF7A3C, 0x5A2A3C, 0x0A0D18}, {0x14285E, 0x3C4F9A, 0xC88A8A, 0xFFC27A, 0x4A3A5C, 0x0A0D18}};
    private static final float[] DUSK_AT = {0f, 0.26f, 0.5f, 0.68f, 0.84f, 1f};
    private android.graphics.Bitmap dusk(int k) {
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(128, 72, android.graphics.Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint q = new Paint(Paint.DITHER_FLAG);
        int[] col = new int[6];
        for (int i = 0; i < 6; i++) col[i] = 0xFF000000 | DUSK[k][i];
        q.setShader(new android.graphics.LinearGradient(0f, 0f, k == 0 ? 10f : -12f, 72f, col, DUSK_AT, android.graphics.Shader.TileMode.CLAMP));
        c.drawPaint(q);
        float[] bx = k == 0 ? new float[] {92f, 50f, 46f, 20f, 44f, 34f, 110f, 10f, 44f} : new float[] {34f, 50f, 50f, 104f, 40f, 36f, 64f, 8f, 40f};      // places where the light gathers
        int[] bc = k == 0 ? new int[] {0xB0FFB060, 0x70FF5F8A, 0x60407FE0} : new int[] {0xA0FFE0A0, 0x60FF8FB0, 0x5060C8E0};
        for (int i = 0; i < 3; i++) {
            android.graphics.RadialGradient rg = new android.graphics.RadialGradient(bx[i * 3], bx[i * 3 + 1], bx[i * 3 + 2], bc[i], bc[i] & 0xFFFFFF, android.graphics.Shader.TileMode.CLAMP);
            fieldSquash.setScale(1f, 0.45f, 0f, bx[i * 3 + 1]); rg.setLocalMatrix(fieldSquash);
            q.setShader(rg); c.drawPaint(q);
        }
        return b;
    }
    private final Paint duskP = new Paint(Paint.FILTER_BITMAP_FLAG);
    private void duskLight(Canvas g) {
        if (duskPic == null) { duskPic = dusk(0); dawnPic = dusk(1); }
        long n = SystemClock.uptimeMillis();
        float s = n % 10000000L / 1000f;
        duskP.setAlpha(255);
        box.set(-200f + 110f * (float) Math.sin(s * 0.11f), -80f + 50f * (float) Math.sin(s * 0.083f), 2120f + 110f * (float) Math.sin(s * 0.097f), 1180f + 60f * (float) Math.sin(s * 0.07f));
        g.drawBitmap(duskPic, null, box, duskP);
        duskP.setAlpha(Math.round(255f * (0.5f + 0.5f * (float) Math.sin(s * 0.16f))));
        box.set(-260f + 150f * (float) Math.sin(s * 0.09f + 2f), -60f + 60f * (float) Math.sin(s * 0.061f), 2180f + 120f * (float) Math.sin(s * 0.12f), 1160f + 70f * (float) Math.sin(s * 0.09f + 1f));
        g.drawBitmap(dawnPic, null, box, duskP);
        g.drawColor(0x42060A16);      // so the words and the cards stand clear of it
        if (hasWindowFocus() && SystemClock.elapsedRealtime() - pressedAt < 120000L) later(50);
    }
    // The push a card gets when the choice lands on it, from the side the choice came from: as on the shelves, and a little more.
    private float tiltX, tiltY;
    private long tiltAt;
    private void tiltFrom(int dx, int dy) { tiltX = Math.signum(dx); tiltY = tiltX != 0f ? 0f : Math.signum(dy); tiltAt = SystemClock.uptimeMillis(); }
    private float tipX, tipY;      // what the card in hand leans by, degrees
    private void tipCard(Canvas g, float cx, float cy) {
        long n = SystemClock.uptimeMillis();
        float u = Math.min(1f, (n - tiltAt) / 1100f), k = (float) (Math.sin(u * Math.PI * 2.0) * Math.pow(1f - u, 1.5)) * 17f, s = n % 1000000L / 1000f, idle = soft(u);
        tipX = tiltX * k + 2.6f * idle * (float) Math.sin(s * 0.9f); tipY = -tiltY * k * 1.2f + 2f * idle * (float) Math.sin(s * 0.7f + 1f);      // at rest it still breathes, as if held
        cam.save(); cam.setLocation(0f, 0f, -16f); cam.rotateY(tipX); cam.rotateX(tipY); cam.getMatrix(tilt); cam.restore();
        tilt.preTranslate(-cx, -cy); tilt.postTranslate(cx, cy);
        g.concat(tilt);
    }
    private final android.graphics.SweepGradient spark = new android.graphics.SweepGradient(0f, 0f, new int[] {0x00FFFFFF, 0x00FFFFFF, 0xFFFFFFFF, 0x00FFFFFF, 0x00FFFFFF, 0xC0FFFFFF, 0x00FFFFFF, 0x00FFFFFF},
            new float[] {0f, 0.08f, 0.13f, 0.18f, 0.58f, 0.63f, 0.68f, 1f});
    private final Paint sparkP = new Paint(Paint.ANTI_ALIAS_FLAG);
    { sparkP.setStyle(Paint.Style.STROKE); sparkP.setShader(spark); }
    /** The shining edge: the run of colours, its glow, and two white glints that slide round the corners as the card leans. */
    private void shiny(Canvas g, android.graphics.RectF b, float round, float seed) {
        float s = SystemClock.uptimeMillis() % 1000000L / 1000f, deg = seed + s * 34f + tipX * 9f;
        b.inset(-RING_GROW, -RING_GROW);
        spin(b.centerX(), b.centerY(), deg);
        for (int k = 3; k >= 0; k--) {
            edge.setStrokeWidth(RING_W + k * 11f); edge.setAlpha(k == 0 ? 255 : 66 / k);
            g.drawRoundRect(b, round, round, edge);
        }
        turn.setRotate(-s * 26f + tipX * 14f + tipY * 10f); turn.postTranslate(b.centerX(), b.centerY()); spark.setLocalMatrix(turn);
        sparkP.setStrokeWidth(RING_W + 8f); sparkP.setAlpha(70); g.drawRoundRect(b, round, round, sparkP);
        sparkP.setStrokeWidth(RING_W); sparkP.setAlpha(255); g.drawRoundRect(b, round, round, sparkP);
        b.inset(RING_GROW, RING_GROW);
    }
    /** A slanting gleam across a card, where its lean puts it. */
    private void gloss(Canvas g, android.graphics.RectF b, float round) {
        float gx = b.centerX() + (tipX + tipY) * 0.07f * b.width();
        gleam.setShader(new android.graphics.LinearGradient(gx - 130f, b.top, gx + 130f, b.top + 90f, new int[] {0x00FFFFFF, 0x00FFFFFF | Math.round(Math.min(64f, 12f + Math.abs(tipX + tipY) * 6f)) << 24, 0x00FFFFFF}, null, android.graphics.Shader.TileMode.CLAMP));
        g.drawRoundRect(b, round, round, gleam);
    }

    private void cons(Canvas g) {
        duskLight(g);
        text.setColor(CONS_INK); text.setTextSize(64f);
        g.drawText("Retro games", 96f, 150f, text);
        note.setColor(CONS_INK); note.setTextSize(28f);
        // (The line under the title went, 19 Dec 2026: Laurie, "Don't need that.")
        for (int o = 0; o < CARDS; o++) {
            int i = o == CARDS - 1 ? consAt : o < consAt ? o : o + 1;      // the chosen one last: it stands in front
            float bx = 96f + (CARD_POS[i] % 5) * 350f, by = 250f + (CARD_POS[i] / 5) * 366f;
            boolean lit = i == consAt, set = consGo[i] != null;
            g.save();
            if (lit) tipCard(g, bx + 164f, by + 165f); else tipX = tipY = 0f;
            box.set(bx, by, bx + 328f, by + 330f);
            fill.setColor(lit ? blend(CONS_CARD, HUE[i], 0.22f) : blend(CONS_DARK, HUE[i], 0.06f)); fill.setAlpha(lit ? 226 : 172);
            g.drawRoundRect(box, 28f, 28f, fill);
            fill.setAlpha(255);
            if (lit) { gloss(g, box, 28f); shiny(g, box, 28f + RING_GROW, 40f + i * 45f); }
            else { spin(bx + 164f, by + 165f, 40f + i * 45f); edge.setStrokeWidth(2.5f); edge.setAlpha(set ? 130 : 60); g.drawRoundRect(box, 28f, 28f, edge); }
            signFace = set || lit ? HUE[i] : blend(HUE[i], CONS_CARD, 0.45f);
            signInk = set || lit ? CONS_INK : CONS_DIM;
            g.save();
            if (lit) { g.translate(tipX * 1.5f, -tipY * 1.5f); g.scale(1.06f, 1.06f, bx + 164f, by + 120f); }      // the picture floats in front of its card
            if (consPic[i] != null) {          // the picture stands on the card, centred, whole pixels kept sharp
                hard.setAlpha(set || lit ? 255 : 140);
                box.set(bx + 68f, by + 24f, bx + 260f, by + 216f);
                g.drawBitmap(consPic[i], null, box, hard);
            } else {
                g.save(); g.translate(bx - 60f, by + 34f); g.scale(1.4f, 1.4f);
                sign(g, theme, SIGN_OF[i], 0f, 0f, true, lit);
                g.restore();
            }
            g.restore();
            signFace = signInk = 0;
            text.setTextSize(36f); text.setColor(lit || set ? CONS_INK : CONS_DIM);
            text.setTextAlign(Paint.Align.CENTER); note.setTextAlign(Paint.Align.CENTER);
            g.drawText(Apps.MACHINES[i][0], bx + 164f, by + 268f, text);
            note.setTextSize(26f); note.setColor(lit ? CONS_INK : CONS_DIM);
            String sub = i == PCG && !set ? ""      // Laurie, 19 Dec 2026: just "PC games"; the dim card and OK still say it is not set up
                : !set ? "not set up yet"
                : i == SHARD ? "opens PC games"
                : i == JAG ? Apps.JAGUAR.length + " games"
                : i < SHELVES && Apps.shelf[i].length > 0 ? Apps.shelf[i].length == 1 ? "1 game" : Apps.shelf[i].length + " games"
                : i == 4 ? "no games yet"
                : "opens RetroArch";
            g.drawText(sub, bx + 164f, by + 304f, note);
            text.setTextAlign(Paint.Align.LEFT); note.setTextAlign(Paint.Align.LEFT);
            g.restore();
        }
        note.setTextSize(26f); note.setColor(CONS_INK);
        g.drawText(consLine.length() > 0 ? consLine : "OK: open     Back: out", 96f, 1030f, note);
        note.setTextAlign(Paint.Align.RIGHT);
        g.drawText(padLine, 1824f, 1030f, note);
        note.setTextAlign(Paint.Align.LEFT);
        stroke.setStrokeWidth(BORDER_W);
    }

    private void jag(Canvas g) { covers(g, Apps.JAGUAR, jagAt, 0xFFEE5A22); }

    /*
     * Sam's football games (Laurie, 19 Dec 2026): one tile of his own, a ball, that opens his managers as a shelf of boxes,
     * like Retro games and then Jaguar. It borrows the games screen (consOpen) so the sky, the motes and Home treat it the same.
     */
    private static final String BALL_TILE = "football:";
    private static final int BALL = 16;      // in consoleAt: this tile; 16 is also the ball's drawn sign
    private boolean ballOpen;
    private int ballAt;
    private final String[][] ballCards = new String[Apps.FOOTBALL.length][];
    private final boolean[] ballHere = new boolean[Apps.FOOTBALL.length];
    private void football() {
        android.content.pm.PackageManager pm = getContext().getPackageManager();
        for (int i = 0; i < Apps.FOOTBALL.length; i++) {
            ballHere[i] = pm.getLeanbackLaunchIntentForPackage(Apps.FOOTBALL[i][1]) != null || pm.getLaunchIntentForPackage(Apps.FOOTBALL[i][1]) != null;
            ballCards[i] = new String[] {Apps.FOOTBALL[i][0], Apps.FOOTBALL[i][0]};
        }
        String lastOne = getContext().getSharedPreferences("shelf", 0).getString("football", "");
        ballAt = 0; for (int i = 0; i < ballCards.length; i++) if (Apps.FOOTBALL[i][0].equals(lastOne)) ballAt = i;
        consLine = "";
        Covers.again(); covOpen(); duskOpen = SystemClock.uptimeMillis();
        covFrom = covTo = Math.max(0, Math.min(ballAt / COV_COLS,
                (ballCards.length - 1) / COV_COLS - COV_ROWS + 1));
        consOpen = ballOpen = true; jagOpen = psxOpen = false;
        sound(Sound.LAND);
        invalidate();
    }
    private void balls(Canvas g) {
        String said = consLine;
        if (said.length() == 0 && !ballHere[ballAt]) consLine = "Not on this telly yet     Back: out";      // said honestly, below, not on the box
        covers(g, ballCards, ballAt, P_COLOUR[0]);
        consLine = said;
    }
    private boolean ballKey(int key, KeyEvent e) {
        int was = ballAt, n = ballCards.length;
        if (key == KeyEvent.KEYCODE_BACK) { consOpen = ballOpen = false; Covers.drop(); invalidate(); return true; }
        if (key == KeyEvent.KEYCODE_DPAD_LEFT) { if (ballAt > 0) ballAt--; }
        else if (key == KeyEvent.KEYCODE_DPAD_RIGHT) { if (ballAt < n - 1) ballAt++; }
        else if (key == KeyEvent.KEYCODE_DPAD_UP) { if (ballAt >= COV_COLS) ballAt -= COV_COLS; }
        else if (key == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (ballAt / COV_COLS < (n - 1) / COV_COLS) ballAt = Math.min(n - 1, ballAt + COV_COLS);
        }
        else if (e.getRepeatCount() > 0) return true;
        else {
            String pkg = Apps.FOOTBALL[ballAt][1], name = Apps.FOOTBALL[ballAt][0];
            android.content.pm.PackageManager pm = getContext().getPackageManager();
            Intent in = pm.getLeanbackLaunchIntentForPackage(pkg);
            if (in == null) in = pm.getLaunchIntentForPackage(pkg);
            if (in == null) { consLine = "That game is not on this telly yet."; sound(Sound.BUMP); invalidate(); return true; }
            try {
                go(in, pkg);
                ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                carry(person, name, pkg);
                opened(person, name, pkg);
                getContext().getSharedPreferences("shelf", 0).edit().putString("football", name).apply();
                lock();
            } catch (RuntimeException refused) { consLine = "It would not open."; }
            invalidate(); return true;
        }
        if (ballAt != was) {
            long nt = SystemClock.uptimeMillis();
            covFrom = covRow(nt);
            covTo = Math.max(0f, Math.min(Math.max(0, (n - 1) / COV_COLS - COV_ROWS + 1), covTo));
            int row = ballAt / COV_COLS;
            if (row < covTo) covTo = row;
            else if (row > covTo + COV_ROWS - 1) covTo = row - COV_ROWS + 1;
            covAt = nt;
            tiltFrom(ballAt % COV_COLS - was % COV_COLS, row - was / COV_COLS);
            sound(Sound.MOVE);
        } else if (e.getRepeatCount() == 0) sound(Sound.BUMP);
        invalidate(); return true;
    }
    private void psx(Canvas g) {
        String[][] games = slots();
        if (psxAt >= games.length) return;
        if (fanHides()) {      // the fan's backdrop covers the shelf: nothing under it is drawn
            fan(g);
            if (Fetch.doing != null) postInvalidateDelayed(66);
            return;
        }
        String keep = consLine;
        int many = slotGames[psxAt].length;
        if (consLine.length() == 0 && many > 1) consLine = many + " games      OK: open the stack      Back: out";
        else if (consLine.length() == 0 && Fetch.isShard(games[psxAt][1])) consLine = shardLine(games[psxAt][1]);
        covStack = slotGames;
        covers(g, games, psxAt, 0xFF7C9BFF);
        covStack = null;
        consLine = keep;
        if (fanOn) fan(g);
        if (Fetch.doing != null) postInvalidateDelayed(66);      // the bar fills while a game comes over: about 15 drawings a second, only then
    }

    private void playShelf(boolean jag, String name, String file) {
        if (!jag && file.startsWith("/") && !new java.io.File(file).exists()) {      // deleted while this shelf was open: read the shelf again and say so
            shardBack.run();
            consLine = name + " is no longer on this telly."; sound(Sound.WRONG); invalidate(); return;
        }
        Intent rom = jag ? game("virtualjaguar", Apps.ROMS_DIR + "jaguar/" + file, "jag") : shelfGame(psxOf, file);
        try {
            getContext().startActivity(rom);
            ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            String by = rom.getComponent().getPackageName();      // RetroArch, or the Flash player
            carry(person, name, by);
            opened(person, name, by);
            getContext().getSharedPreferences("shelf", 0).edit().putString(jag ? "jaguar" : Apps.MACHINES[psxOf][4], name).apply();
            if (!jag) Fetch.used(getContext(), file, false);      // a fetched game just played is the last to be let go
            lock();
        } catch (RuntimeException refused) { consLine = file.endsWith(".swf") ? "The Flash player is not on this telly yet." : "It would not open."; }
    }

    // Games from the Shard (spec 059). ---------------------------------------------------------------------------------
    private float barShown;
    /** The Shard answered, or did not: look again, keeping the same game in front. */
    private final Runnable shardBack = new Runnable() { @Override public void run() {
        String was = psxOpen && psxAt < slots().length ? slots()[psxAt][0] : null;
        Apps.scan(getContext());
        String[][] g = slots();
        if (was != null) for (int i = 0; i < g.length; i++) if (g[i][0].equals(was)) psxAt = i;
        if (psxAt >= g.length) psxAt = Math.max(0, g.length - 1);
        if (consOpen) invalidate();
    } };
    /**
     * OK on a game still on the Shard: fetch it, then play it if its card is still in front (they pressed OK to play).
     * OK on another while one is coming: it waits its turn (OK again takes it out). Games that waited are fetched, never opened:
     * `play` is true only for the one pressed with nothing coming, and only if nothing else was chosen after it.
     */
    private void fetchOne(final String name, final String mark, final boolean play) {
        if (Fetch.doing != null) { if (!mark.equals(Fetch.doing)) sound(Fetch.queue(mark) ? Sound.LAND : Sound.MOVE); return; }
        barShown = 0f;
        Fetch.go(getContext(), mark, new Runnable() { @Override public void run() {
            shardBack.run();
            String[] f = front();
            boolean came = new java.io.File(Fetch.local(mark)).exists();
            // The Shard asleep, or not knowing us, would fail the rest too: they stay waiting, and OK on any carries the line on.
            String next = Fetch.state == Fetch.ASLEEP || Fetch.state == Fetch.NO_LOGIN ? null : Fetch.next();
            if (!came) sound(Sound.BUMP);
            else if (play && next == null && psxOpen && hasWindowFocus() && f != null && f[0].equals(name) && !Fetch.isShard(f[1]))
                playShelf(false, name, f[1]);
            if (next != null) fetchOne(Fetch.plain(next.substring(next.lastIndexOf('/') + 1)), next, false);
            invalidate();
        } });
        if (play) sound(Sound.LAND);
    }
    private String shardLine(String p) {
        int line = Fetch.waiting.size(), turn = Fetch.waiting.indexOf(p);
        if (p.equals(Fetch.doing))
            return "Coming from the Shard:  " + (int) (100 * Fetch.got / Fetch.total) + "%      " + Fetch.mb(Fetch.got) + " of " + Fetch.mb(Fetch.total)
                    + (line > 0 ? "      " + line + " waiting" : "");
        if (turn >= 0 && Fetch.doing != null) return "Waiting its turn: " + (turn + 1) + " of " + line + " in the line      OK: take it out";
        if (Fetch.doing != null)
            return "On the Shard      OK: fetch it after " + Fetch.plain(Fetch.doing.substring(Fetch.doing.lastIndexOf('/') + 1)) + " ("
                    + (int) (100 * Fetch.got / Fetch.total) + "%)";
        long t = getContext().getSharedPreferences("fetch", 0).getLong("listAt", 0);
        if (Fetch.state == Fetch.ASLEEP) return "The Shard is asleep. Wake it, then OK." + (t > 0 ? "     Its list is from " + age(t) + "." : "");
        if (Fetch.state == Fetch.NO_LOGIN) return "The Shard did not know this stick. The Mac can set it up again.";
        String why = Fetch.why.get(p);
        if (why != null) return why;
        if (turn >= 0) return "Still waiting: the line stopped.      OK: carry on";
        long s = Fetch.size(getContext(), p);
        return "On the Shard" + (s > 0 ? ", " + Fetch.mb(s) : "") + "      OK: fetch it and play      Back: out";
    }
    /** A game still on the Shard wears a small down arrow; the one coming over fills a bar along its foot, a soft light running along it. */
    private void shardMark(Canvas g, RectF card, String p) {
        float x = card.right - 30f, y = card.top + 30f;
        boolean waits = Fetch.waiting.contains(p);
        fill.setColor(Fetch.why.containsKey(p) && !waits && !p.equals(Fetch.doing) ? 0xE07A2020 : 0xE0101828);      // did not come: the arrow's disc goes dull red
        g.drawCircle(x, y, 20f, fill);
        Paint.Cap cap = stroke.getStrokeCap();
        stroke.setColor(CONS_INK); stroke.setStrokeWidth(4f); stroke.setStrokeCap(Paint.Cap.ROUND);
        g.drawLine(x, y - 10f, x, y + 9f, stroke); g.drawLine(x - 8f, y + 1f, x, y + 9f, stroke); g.drawLine(x + 8f, y + 1f, x, y + 9f, stroke);
        stroke.setStrokeCap(cap);
        if (waits) {      // waiting its turn: the bar's empty track, nothing in it yet
            float l = card.left + 12f, r = card.right - 12f, b = card.bottom - 14f;
            fill.setColor(0xE8080C18); g.drawRoundRect(l - 3f, b - 21f, r + 3f, b + 3f, 12f, 12f, fill);
            stroke.setColor(0x80FFFFFF); stroke.setStrokeWidth(2f); g.drawRoundRect(l - 3f, b - 21f, r + 3f, b + 3f, 12f, 12f, stroke);
            stroke.setColor(CONS_INK); fill.setColor(0xFFFFFFFF);
        }
        if (!p.equals(Fetch.doing)) return;
        float k = Math.min(1f, Fetch.got / (float) Fetch.total);
        barShown = k < barShown ? k : barShown + (k - barShown) * 0.5f;
        // 19 Dec 2026, Laurie: "the colouring of the loading bar could be slightly improved, just to be a bit more obvious".
        // Thicker, warm gold on a near-black track with a light edge: it reads against any box from the sofa.
        float l = card.left + 12f, r = card.right - 12f, b = card.bottom - 14f, h = 18f, w = (r - l) * barShown;
        fill.setColor(0xE8080C18); g.drawRoundRect(l - 3f, b - h - 3f, r + 3f, b + 3f, 12f, 12f, fill);
        stroke.setColor(0x80FFFFFF); stroke.setStrokeWidth(2f); g.drawRoundRect(l - 3f, b - h - 3f, r + 3f, b + 3f, 12f, 12f, stroke);
        fill.setColor(0xFFFFC23D); g.drawRoundRect(l, b - h, l + Math.max(h, w), b, 9f, 9f, fill);
        if (w > 40f) {
            float sx = l + w * ((SystemClock.uptimeMillis() % 1200L) / 1200f);
            fill.setColor(0xB0FFFFFF); g.drawRoundRect(Math.max(l, sx - 20f), b - h, Math.min(l + w, sx + 20f), b, 9f, 9f, fill);
        }
        stroke.setColor(CONS_INK);
        fill.setColor(0xFFFFFFFF);
    }

    // Series stacks and their cases (Laurie, 21 Dec 2026). ----------------------------------------------------------------
    // "the games that are all of the same series to be grouped as a stack ... when clicked on to open, fan out in front and
    // move into the foreground. Everything else, including the text layer, moves into the background and blurs."
    // Series.java says which games are one series. The blur is the screen drawn once, small, when the stack opens, and shown
    // large: no blur is worked out while anything moves, and nothing is drawn once the fan has landed.
    private String[][] slotOf, slotList;      // slotOf: the shelf the slots were made from (made again when the shelf is read again)
    private int[][] slotGames = new int[0][];
    private int[][] covStack;                 // set while the box shelf draws: how many games stand in each place
    private int[] slotKind = new int[0];      // each place's genre, as a place in Series.KINDS; the shelf stands genre by genre
    private static final java.util.regex.Pattern DISC = java.util.regex.Pattern.compile("(?i)(?:disc|disk|cd) ?(\\d)");
    /** Discs of one game have one name: the fan says which disc, from the file's name. */
    private static String disc(String[] game) {
        java.util.regex.Matcher d = DISC.matcher(game[1].substring(game[1].lastIndexOf('/') + 1));
        return !DISC.matcher(game[0]).find() && d.find() ? "  ·  disc " + d.group(1) : "";
    }
    private String[][] slots() {
        String[][] all = Apps.shelf[psxOf];
        if (slotOf != all) {
            java.util.List<String> t = new java.util.ArrayList<>();
            java.util.List<Integer> kinds = new java.util.ArrayList<>();
            slotGames = Series.group(all, t, kinds);
            slotKind = new int[kinds.size()];
            for (int i = 0; i < slotKind.length; i++) slotKind[i] = kinds.get(i);
            slotList = new String[slotGames.length][];
            for (int i = 0; i < slotList.length; i++)
                slotList[i] = slotGames[i].length == 1 ? all[slotGames[i][0]] : new String[] {t.get(i), all[slotGames[i][0]][1]};
            slotOf = all;
        }
        return slotList;
    }
    private String[] member(int slot, int k) { return Apps.shelf[psxOf][slotGames[slot][k]]; }
    private int slotWith(String name, int or) {
        slots();
        for (int i = 0; i < slotGames.length; i++) for (int k = 0; k < slotGames[i].length; k++) if (member(i, k)[0].equals(name)) return i;
        return or;
    }
    /** The game a press of OK would mean now: a game alone, or the one picked from an open fan. A shut stack: none. */
    private String[] front() {
        if (psxAt >= slots().length) return null;
        int n = slotGames[psxAt].length;
        return n == 1 ? member(psxAt, 0) : fanOn && !fanShut ? member(psxAt, Math.min(fanPick, n - 1)) : null;
    }
    /** What a stack's arrow and bar speak for: the game coming, else one waiting, else one that did not come, else any still on the Shard. */
    private String slotMark(int slot) {
        String wait = null, bad = null, there = null;
        for (int k = 0; k < slotGames[slot].length; k++) {
            String p = member(slot, k)[1];
            if (!Fetch.isShard(p)) continue;
            if (p.equals(Fetch.doing)) return p;
            if (wait == null && Fetch.waiting.contains(p)) wait = p;
            if (bad == null && Fetch.why.containsKey(p)) bad = p;
            if (there == null) there = p;
        }
        return wait != null ? wait : bad != null ? bad : there;
    }

    // The case. A cover is a printed sheet behind clear plastic: a soft shadow under it, the hinge down the left with its two
    // lugs, a light top and left edge, a dark right and foot, and one still band of light across the lid.
    private final Paint sheenP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Matrix sheenM = new android.graphics.Matrix();
    private final android.graphics.LinearGradient lidLight = new android.graphics.LinearGradient(0f, 0f, 1f, 0.55f,
            new int[] {0x00FFFFFF, 0x00FFFFFF, 0x24FFFFFF, 0x0AFFFFFF, 0x1CFFFFFF, 0x00FFFFFF, 0x00FFFFFF},
            new float[] {0f, 0.30f, 0.40f, 0.46f, 0.52f, 0.62f, 1f}, android.graphics.Shader.TileMode.CLAMP);
    { sheenP.setShader(lidLight); }
    private void caseShadow(Canvas g, RectF b) {
        fill.setColor(0xFF000000);
        fill.setAlpha(46); g.drawRoundRect(b.left + 2f, b.top + 6f, b.right + 9f, b.bottom + 13f, 8f, 8f, fill);
        fill.setAlpha(60); g.drawRoundRect(b.left + 1f, b.top + 3f, b.right + 5f, b.bottom + 7f, 6f, 6f, fill);
        fill.setAlpha(255);
    }
    /** The cases behind the front one in a stack: their top and right edges show, up to two of them. */
    private void caseBacks(Canvas g, RectF b, int many) {
        for (int k = Math.min(many, 3) - 1; k >= 1; k--) {
            float d = k * 10f;
            fill.setColor(0xFF000000); fill.setAlpha(50); g.drawRoundRect(b.left + d + 3f, b.top - d + 5f, b.right + d + 5f, b.bottom - d + 7f, 5f, 5f, fill); fill.setAlpha(255);
            fill.setColor(k == 1 ? 0xFF2A3348 : 0xFF1E2638); g.drawRoundRect(b.left + d, b.top - d, b.right + d, b.bottom - d, 5f, 5f, fill);
            stroke.setStrokeWidth(2f);
            stroke.setColor(0x66FFFFFF); g.drawLine(b.left + d + 4f, b.top - d + 1f, b.right + d - 4f, b.top - d + 1f, stroke);
            stroke.setColor(0x30FFFFFF); g.drawLine(b.right + d - 1f, b.top - d + 4f, b.right + d - 1f, b.bottom - d - 4f, stroke);
        }
        stroke.setColor(CONS_INK);
    }
    private void jewel(Canvas g, RectF b) {
        float w = b.width(), h = b.height(), hw = w * 0.085f, x = b.left + hw;
        fill.setColor(0xFF05070C); fill.setAlpha(58); g.drawRect(b.left, b.top, x, b.bottom, fill);                  // the hinge: thicker plastic, so darker
        fill.setColor(0xFFFFFFFF); fill.setAlpha(40);
        g.drawRoundRect(b.left + 3f, b.top + h * 0.045f, x - 3f, b.top + h * 0.115f, 2f, 2f, fill);                   // its two lugs
        g.drawRoundRect(b.left + 3f, b.bottom - h * 0.115f, x - 3f, b.bottom - h * 0.045f, 2f, 2f, fill);
        fill.setAlpha(255);
        stroke.setStrokeWidth(2f);
        stroke.setColor(0x38FFFFFF); g.drawLine(b.left + hw * 0.34f, b.top + 2f, b.left + hw * 0.34f, b.bottom - 2f, stroke);
        stroke.setColor(0x70000000); g.drawLine(x, b.top + 1f, x, b.bottom - 1f, stroke);                             // where the lid meets the hinge
        stroke.setColor(0x30FFFFFF); g.drawLine(x + 2f, b.top + 1f, x + 2f, b.bottom - 1f, stroke);
        sheenM.setScale(w, h); sheenM.postTranslate(b.left, b.top); lidLight.setLocalMatrix(sheenM);
        g.drawRect(b, sheenP);                                                                                        // the lid's still light
        stroke.setColor(0x8CFFFFFF); g.drawLine(b.left + 1f, b.top + 1f, b.right - 1f, b.top + 1f, stroke);
        stroke.setColor(0x4CFFFFFF); g.drawLine(b.left + 1f, b.top + 1f, b.left + 1f, b.bottom - 1f, stroke);
        stroke.setColor(0x80000000); g.drawLine(b.left + 1f, b.bottom - 1f, b.right - 1f, b.bottom - 1f, stroke);
        stroke.setColor(0x66000000); g.drawLine(b.right - 1f, b.top + 1f, b.right - 1f, b.bottom - 1f, stroke);
        stroke.setColor(CONS_INK);
    }

    // The fan. One case leaves the stack after another, 45 ms apart, each taking 420 ms to its place on an arc; the picked
    // one stands upright and a little forward. Back gathers them again in 240 ms.
    private boolean fanOn, fanShut;
    private long fanT, fanPickAt;
    private int fanPick, fanWas;
    private float fanX, fanY;
    private android.graphics.Bitmap fanBlur, fanBack;      // the soft shelf; and, once the fan is open, the soft shelf with its veil as one picture
    private android.graphics.Bitmap[] fanPic;               // each case drawn once (cover, hinge, light), then only moved
    private boolean[] fanArt;                               // whether that picture had its cover yet
    private static final float FAN_PIC = 338f;              // the largest a case is drawn: the picked one
    private static final long FAN_RING_MS = 6000L;          // how long the picked case's ring keeps running after the last press
    private final Paint plainP = new Paint();
    private final RectF picBox = new RectF(0f, 0f, 310f, 310f);
    private boolean fanHides() { return fanOn && !fanShut && fanBack != null; }
    private void fanFree() {
        if (fanBlur != null) { fanBlur.recycle(); fanBlur = null; }
        if (fanBack != null) { fanBack.recycle(); fanBack = null; }
        if (fanPic != null) for (android.graphics.Bitmap b : fanPic) if (b != null) b.recycle();
        fanPic = null; fanArt = null;
    }
    /** A case's face: its cover (or its name on a card) under the jewel case, in the box given. */
    private void caseFace(Canvas g, RectF box, String[] m, android.graphics.Bitmap b) {
        if (b != null) {
            int side = Math.min(b.getWidth(), b.getHeight());
            coverSrc.set((b.getWidth() - side) / 2, (b.getHeight() - side) / 2, (b.getWidth() + side) / 2, (b.getHeight() + side) / 2);
            g.drawBitmap(b, coverSrc, box, coverP);
        } else {
            fill.setColor(blend(CONS_DARK, 0xFF7C9BFF, 0.34f)); g.drawRect(box, fill);
            note.setTextSize(28f); note.setColor(CONS_INK); note.setTextAlign(Paint.Align.CENTER);
            String name = m[0]; float ny = box.centerY() - 20f;
            for (int line = 0, from = 0; line < 4 && from < name.length(); line++) {
                int c = note.breakText(name, from, name.length(), true, box.width() - 50f, null), to = from + c;
                if (to < name.length()) { int sp = name.lastIndexOf(' ', to); if (sp > from) to = sp; }
                g.drawText(name, from, to, box.centerX() + 8f, ny + line * 34f, note);
                from = to; while (from < name.length() && name.charAt(from) == ' ') from++;
            }
            note.setTextAlign(Paint.Align.LEFT);
        }
        jewel(g, box);
    }
    /** The picture of case i, made the first time it is asked for, and again once its cover has been read. */
    private android.graphics.Bitmap casePic(int i, int n, String[] m) {
        if (fanPic == null || fanPic.length != n) {
            if (fanPic != null) for (android.graphics.Bitmap b : fanPic) if (b != null) b.recycle();
            fanPic = new android.graphics.Bitmap[n]; fanArt = new boolean[n];
        }
        android.graphics.Bitmap art = Covers.get(m[1], this);
        if (fanPic[i] != null && (fanArt[i] || art == null)) return fanPic[i];
        try {
            if (fanPic[i] == null) fanPic[i] = android.graphics.Bitmap.createBitmap((int) FAN_PIC, (int) FAN_PIC, android.graphics.Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(fanPic[i]);
            c.scale(FAN_PIC / 310f, FAN_PIC / 310f);      // drawn as the 310 case it is in the fan, so its lines and letters keep their size there
            caseFace(c, picBox, m, art);
            fanArt[i] = art != null;
        } catch (RuntimeException | OutOfMemoryError none) { fanPic[i] = null; }
        return fanPic[i];
    }
    private final Paint blurP = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF fanBox = new RectF(), whole = new RectF(0f, 0f, 1920f, 1080f);
    private void fanOpen(int slot) {
        long n = SystemClock.uptimeMillis();
        fanX = COV_LEFT + COV_TILE / 2f + slot % COV_COLS * COV_STEP;
        fanY = COV_TOP + COV_TILE / 2f + (slot / COV_COLS - covRow(n)) * COV_STEP;
        fanFree();
        try {      // the screen as it stands, a quarter size, then halved twice: shown large again it is soft
            android.graphics.Bitmap a = android.graphics.Bitmap.createBitmap(480, 270, android.graphics.Bitmap.Config.RGB_565);
            Canvas c = new Canvas(a);
            c.scale(0.25f, 0.25f);
            draw(c);
            android.graphics.Bitmap h = android.graphics.Bitmap.createScaledBitmap(a, 240, 135, true);
            fanBlur = android.graphics.Bitmap.createScaledBitmap(h, 120, 68, true);
            a.recycle(); h.recycle();
        } catch (RuntimeException | OutOfMemoryError none) { fanBlur = null; }      // no picture: the dark veil alone
        fanOn = true; fanShut = false; fanT = SystemClock.uptimeMillis(); fanPick = fanWas = 0; fanPickAt = 0L;
        sound(Sound.LAND);
    }
    private boolean fanKey(int key, KeyEvent e) {
        int n = slotGames[psxAt].length;
        long now = SystemClock.uptimeMillis();
        if (fanShut) return true;
        if (key == KeyEvent.KEYCODE_BACK) { fanShut = true; fanT = now; sound(Sound.MOVE); }
        else if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
            int to = Math.max(0, Math.min(n - 1, fanPick + (key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1)));
            if (to != fanPick) { fanWas = fanPick; fanPick = to; fanPickAt = now; consLine = ""; sound(Sound.MOVE); }
            else if (e.getRepeatCount() == 0) sound(Sound.BUMP);
        } else if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && e.getRepeatCount() == 0) {
            String[] m = member(psxAt, Math.min(fanPick, n - 1));
            if (Fetch.isShard(m[1])) fetchOne(m[0], m[1], true); else playShelf(false, m[0], m[1]);
        }
        invalidate(); return true;
    }
    private void fan(Canvas g) {
        int n = psxAt < slotGames.length ? slotGames[psxAt].length : 0;
        if (n < 2) { fanOn = false; fanFree(); invalidate(); return; }      // the shelf was read again and the stack is no more
        if (fanPick >= n) fanPick = n - 1;
        long now = SystemClock.uptimeMillis();
        float k = fanShut ? 1f - Math.min(1f, (now - fanT) / 240f) : Math.min(1f, (now - fanT) / 300f);
        if (fanShut && k <= 0f) { fanOn = false; fanFree(); invalidate(); return; }
        boolean moving = k < 1f, ring = false;
        if (k >= 1f && fanBack == null && fanBlur != null) try {      // open: the soft shelf and its veil become one half-size picture, made once
            fanBack = android.graphics.Bitmap.createBitmap(960, 540, android.graphics.Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(fanBack);
            c.scale(0.5f, 0.5f);
            blurP.setAlpha(255); c.drawBitmap(fanBlur, null, whole, blurP);
            fill.setColor(0xFF060A16); fill.setAlpha(110); c.drawRect(whole, fill); fill.setAlpha(255);
        } catch (RuntimeException | OutOfMemoryError none) { fanBack = null; }
        if (k >= 1f && fanBack != null) g.drawBitmap(fanBack, null, whole, plainP);
        else {
            if (fanBlur != null) { blurP.setAlpha(Math.round(255f * k)); g.drawBitmap(fanBlur, null, whole, blurP); }
            fill.setColor(0xFF060A16); fill.setAlpha(Math.round((fanBlur != null ? 110f : 200f) * k)); g.drawRect(whole, fill); fill.setAlpha(255);
        }
        float mid = (n - 1) / 2f, gap = Math.min(360f, 1420f / (n - 1)), lean = Math.min(7f, 42f / n);
        float pick = ease(Math.min(1f, (now - fanPickAt) / 180f));
        if (pick < 1f) moving = true;
        for (int o = 0; o < n; o++) {
            int i = o == n - 1 ? fanPick : o < fanPick ? o : o + 1;      // the picked one last: it stands in front
            float e = fanShut ? ease(k) : ease(Math.max(0f, Math.min(1f, (now - fanT - i * 45f) / 420f)));
            if (e < 1f) moving = true;
            float q = i == fanPick ? pick : i == fanWas ? 1f - pick : 0f;
            float tx = 960f + (i - mid) * gap, ty = 470f + (i - mid) * (i - mid) * Math.min(14f, 90f / n);
            float x = fanX + (tx - fanX) * e, y = fanY + (ty - fanY) * e - 30f * q * e;
            float half = (COV_TILE + (310f - COV_TILE) * e) * (1f + 0.09f * q * e) / 2f;
            String[] m = member(psxAt, i);
            g.save();
            g.rotate((i - mid) * lean * e * (1f - q), x, y);
            fanBox.set(x - half, y - half, x + half, y + half);
            caseShadow(g, fanBox);
            android.graphics.Bitmap pic = casePic(i, n, m);
            if (pic != null) g.drawBitmap(pic, null, fanBox, coverP);
            else caseFace(g, fanBox, m, Covers.get(m[1], this));
            if (i != fanPick) { fill.setColor(0xFF060A16); fill.setAlpha(Math.round(56f * e)); g.drawRect(fanBox, fill); fill.setAlpha(255); }
            else if (e >= 1f && !fanShut) { tipX = tipY = 0f; shiny(g, fanBox, 8f, 40f); ring = true; }      // the ring's colours run, as on the shelf's card in hand
            if (Fetch.isShard(m[1])) shardMark(g, fanBox, m[1]);
            g.restore();
        }
        // The words for the fan, sharp, above the blurred ones.
        String[] m = member(psxAt, fanPick);
        int a = Math.round(255f * k);
        text.setTextAlign(Paint.Align.CENTER); note.setTextAlign(Paint.Align.CENTER);
        note.setTextSize(28f); note.setColor(CONS_INK); note.setAlpha(a);
        g.drawText(slotList[psxAt][0] + "      " + (fanPick + 1) + " of " + n, 960f, 170f, note);
        text.setTextSize(44f); text.setColor(CONS_INK); text.setAlpha(a);
        g.drawText(m[0] + disc(m), 960f, 800f, text);
        note.setTextSize(26f);
        g.drawText(consLine.length() > 0 ? consLine : Fetch.isShard(m[1]) ? shardLine(m[1]).replace("Back: out", "Back: the shelf") : "OK: play     Back: the shelf", 960f, 846f, note);
        text.setAlpha(255); note.setAlpha(255);
        text.setTextAlign(Paint.Align.LEFT); note.setTextAlign(Paint.Align.LEFT);
        if (moving) invalidate();
        else if (ring && now - Math.max(fanT, fanPickAt) < FAN_RING_MS) soon();      // the ring runs at 24 a second for a while after a press, then stands: at rest, no drawings
    }

    /*
     * Five square covers across and three rows down, with the same measured gutter in both directions.
     * Missing art stays a named card; it never borrows another game's picture.
     */
    private static final int COV_COLS = 5, COV_ROWS = 3;
    private static final float COV_TILE = 250f, COV_GAP = 40f;
    private static final float COV_LEFT = (1920f - (COV_COLS * COV_TILE + (COV_COLS - 1) * COV_GAP)) / 2f;
    private static final float COV_TOP = 83f;
    private static final float COV_STEP = COV_TILE + COV_GAP;
    private float covFrom, covTo;
    private long covAt;
    private void covOpen() { covFrom = covTo = 0f; covAt = 0L; tiltFrom(0, -1); }
    private float covRow(long n) { return covFrom + (covTo - covFrom) * ease(Math.min(1f, (n - covAt) / 320f)); }
    private void covers(Canvas g, String[][] games, int at, int hue) {
        duskLight(g);
        long n = SystemClock.uptimeMillis();
        float row = covRow(n);
        if (n - covAt < 320L) invalidate();
        int r0 = Math.max(0, (int) Math.floor(row) - 1), last = Math.min(games.length, (r0 + COV_ROWS + 2) * COV_COLS);
        g.save(); g.clipRect(0f, 65f, 1920f, 930f);
        for (int pass = 0; pass < 2; pass++) for (int i = r0 * COV_COLS; i < last; i++) {
            boolean lit = i == at;
            if (lit != (pass == 1)) continue;
            float cx = COV_LEFT + COV_TILE / 2f + i % COV_COLS * COV_STEP;
            float cy = COV_TOP + COV_TILE / 2f + (i / COV_COLS - row) * COV_STEP;
            if (cy < 0f || cy > 1130f) continue;
            android.graphics.Bitmap b = Covers.get(games[i][1], this);
            float w = COV_TILE, h = COV_TILE;
            g.save();
            if (lit) { tipCard(g, cx, cy); g.scale(1.07f, 1.07f, cx, cy); } else tipX = tipY = 0f;
            box.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f);
            if (covStack != null) { if (covStack[i].length > 1) caseBacks(g, box, covStack[i].length); caseShadow(g, box); }
            if (b != null) {
                int side = Math.min(b.getWidth(), b.getHeight());
                coverSrc.set((b.getWidth() - side) / 2, (b.getHeight() - side) / 2,
                        (b.getWidth() + side) / 2, (b.getHeight() + side) / 2);
                g.drawBitmap(b, coverSrc, box, coverP);
            }
            else {
                fill.setColor(blend(CONS_DARK, hue, lit ? 0.42f : 0.2f)); fill.setAlpha(225);
                g.drawRoundRect(box, 10f, 10f, fill); fill.setAlpha(255);
                note.setTextSize(28f); note.setColor(CONS_INK); note.setTextAlign(Paint.Align.CENTER);
                String name = games[i][0]; float y = cy - 20f;
                for (int line = 0, from = 0; line < 4 && from < name.length(); line++) {
                    int c = note.breakText(name, from, name.length(), true, w - 24f, null), to = from + c;
                    if (to < name.length()) { int sp = name.lastIndexOf(' ', to); if (sp > from) to = sp; }
                    g.drawText(name, from, to, cx, y + line * 34f, note);
                    from = to; while (from < name.length() && name.charAt(from) == ' ') from++;
                }
                note.setTextAlign(Paint.Align.LEFT);
            }
            if (covStack != null) jewel(g, box);
            if (lit) { gloss(g, box, 10f); shiny(g, box, 14f, 40f); }
            else { fill.setColor(0xFF060A16); fill.setAlpha(64); g.drawRoundRect(box, 10f, 10f, fill); fill.setAlpha(255); }      // the others stand back a little
            String mk = covStack == null ? games[i][1] : slotMark(i);
            if (mk != null && Fetch.isShard(mk)) shardMark(g, box, mk);
            g.restore();
        }
        g.restore();
        if (covStack != null) {      // a genre's name is a tab on the top corner of its first case (22 Dec 2026: in the gutter it read as the case above's)
            note.setTextSize(26f);
            for (int i = r0 * COV_COLS; i < last && i < slotKind.length; i++) {
                if (i > 0 && slotKind[i] == slotKind[i - 1]) continue;
                float lx = COV_LEFT + i % COV_COLS * COV_STEP, ty = COV_TOP + (i / COV_COLS - row) * COV_STEP;
                if (ty < 62f || ty > 930f) continue;
                String kind = Series.KINDS[slotKind[i]];
                fill.setColor(0xFF060A16); fill.setAlpha(224);
                g.drawRoundRect(lx - 8f, ty - 16f, lx + note.measureText(kind) + 20f, ty + 24f, 8f, 8f, fill); fill.setAlpha(255);
                note.setColor(CONS_INK); g.drawText(kind, lx + 6f, ty + 13f, note);
            }
        }
        text.setTextSize(40f); text.setColor(CONS_INK);
        g.drawText(games[at][0], 96f, 992f, text);
        note.setTextSize(26f); note.setColor(CONS_INK);
        g.drawText(consLine.length() > 0 ? consLine : "OK: play     Back: out", 96f, 1036f, note);
        note.setTextAlign(Paint.Align.RIGHT);
        g.drawText((covStack != null && at < slotKind.length ? Series.KINDS[slotKind[at]] + "      " : "") + (at + 1) + " of " + games.length, 1824f, 1036f, note);
        note.setTextAlign(Paint.Align.LEFT);
    }
    private final Paint coverP = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Rect coverSrc = new android.graphics.Rect();

    /** (The first console drawings, 48 px in a corner: replaced by sign(). Kept out of the build by nobody calling it.) */
    private void glyph(Canvas g, Theme t, int which, float x, float y) {
        stroke.setColor(t.ink);
        stroke.setStrokeWidth(3f);
        fill.setColor(0xFFFFD166);
        switch (which) {
            case 1:    // arcade: a stick with a gold ball, on a base
                g.drawRoundRect(x + 4f, y + 34f, x + 44f, y + 46f, 4f, 4f, stroke);
                g.drawLine(x + 24f, y + 34f, x + 24f, y + 16f, stroke);
                g.drawCircle(x + 24f, y + 11f, 7f, fill);
                break;
            case 2:    // 16-bit: the cross of a direction pad, a gold middle
                g.drawRoundRect(x + 17f, y + 5f, x + 31f, y + 43f, 4f, 4f, stroke);
                g.drawRoundRect(x + 5f, y + 17f, x + 43f, y + 31f, 4f, 4f, stroke);
                g.drawCircle(x + 24f, y + 24f, 4f, fill);
                break;
            case 3:    // handheld: a body, a gold screen, two buttons
                g.drawRoundRect(x + 9f, y + 2f, x + 39f, y + 46f, 6f, 6f, stroke);
                g.drawRect(x + 15f, y + 8f, x + 33f, y + 24f, fill);
                fill.setColor(t.ink);
                g.drawCircle(x + 19f, y + 35f, 2.5f, fill);
                g.drawCircle(x + 29f, y + 35f, 2.5f, fill);
                break;
            default:   // the Shard: a tall splinter, one gold facet
                path.rewind(); path.moveTo(x + 26f, y + 1f); path.lineTo(x + 41f, y + 46f); path.lineTo(x + 8f, y + 46f); path.close();
                g.drawPath(path, stroke);
                stroke.setColor(0xFFFFD166);
                g.drawLine(x + 26f, y + 1f, x + 21f, y + 46f, stroke);
        }
        stroke.setStrokeWidth(BORDER_W);
    }

    static long nsAir, nsSky;      // how long the field and the sky strip took in the last drawing (for the dump)
    private static final float STATUS_Y = 1000f;   // the one reading baseline (014 tokens)
}
