package tv.graphene;

/**
 * One of the family leaves the comet's tail for a real star and comes back (spec 048 B7, without the speech bubbles; the
 * design studio's numbers, 22 Dec 2026, section 2). Never two out. They take turns in a shuffled order. The first leaves
 * after 8 s of flight; the next 14 to 26 s after the last landed. Away 4 to 9 s. When the comet stops, a scout that is out
 * comes straight back. Plain numbers only, nothing made while it runs (tools/ScoutsTest.java).
 */
final class Scouts {
    static final int HOME = 0, DIP = 1, DASH = 2, AWAY = 3, BACK = 4, LAND = 5;
    static final float DIP_MS = 10f * 1000f / 24f, DASH_MS = 700f, BACK_MS = 900f, LAND_MS = 2000f;
    static final float DIP_PX = 24f, STAND_OFF = 34f;      // it stops this far short of the star, so the star is never covered
    static final float FIRST_MS = 8000f, GAP_MIN = 14000f, GAP_MAX = 26000f, AWAY_MIN = 4000f, AWAY_MAX = 9000f;

    private int phase = HOME, who = -1, turn;
    private final int[] order = {0, 1, 2, 3};
    private float at, wait = FIRST_MS, awayFor;      // ms into this phase; ms of flight until the next may leave
    private float fromX, fromY, toX, toY, nowX, nowY;      // sky positions
    private int seed = 0x2F6E2B1;

    void reset(int newSeed) {
        phase = HOME; who = -1; turn = 0; at = 0f; wait = FIRST_MS;
        if (newSeed != 0) seed = newSeed;
        shuffle();
    }

    int phase() { return phase; }
    /** Which of the four is out (0 triangle, 1 circle, 2 square, 3 quarter-circle), or -1. Still its number while it lands. */
    int who() { return who; }
    /** Whose turn it is to leave next. */
    int next() { return order[turn]; }
    /** Whether the bead `k` is away from its place on the tail just now (its place is left empty). */
    boolean out(int k) { return k == who && phase != HOME && phase != LAND; }
    /** 0 to 1 through the dash or the way back; 0 otherwise. For the echoes. */
    float rush() { return phase == DASH ? at / DASH_MS : phase == BACK ? at / BACK_MS : 0f; }

    /**
     * Time passes. `moving` is whether the comet moved this frame. Answers true on the frame a scout is ready to leave:
     * then call leave() with its place and a star, or wait(ms) if there is no star to go to.
     */
    boolean tick(float dt, boolean moving) {
        if (phase == HOME) {
            if (!moving) return false;
            wait -= dt;
            return wait <= 0f;
        }
        at += dt;
        if (!moving && (phase == DIP || phase == DASH || phase == AWAY)) { turnBack(); return false; }
        if (phase == DIP && at >= DIP_MS) { phase = DASH; at -= DIP_MS; }
        if (phase == DASH && at >= DASH_MS) { phase = AWAY; at -= DASH_MS; }
        if (phase == AWAY && at >= awayFor) turnBack();
        if (phase == BACK && at >= BACK_MS) { phase = LAND; at -= BACK_MS; }
        if (phase == LAND && at >= LAND_MS) { phase = HOME; who = -1; at = 0f; wait = GAP_MIN + (GAP_MAX - GAP_MIN) * random(); }
        return false;
    }

    void wait(float ms) { wait = ms; }

    /** The next in turn leaves its place (x, y) for the star at (starX, starY); `px` is one screen pixel in sky units. */
    void leave(float x, float y, float starX, float starY, float px) {
        if (phase != HOME) return;
        who = order[turn]; turn++;
        if (turn == 4) { turn = 0; shuffle(); }
        float dx = starX - x, dy = starY - y, d = (float) Math.hypot(dx, dy), stop = Math.min(d, STAND_OFF * px);
        fromX = nowX = x; fromY = nowY = y;
        toX = d > 0f ? starX - dx / d * stop : x; toY = d > 0f ? starY - dy / d * stop : y;
        awayFor = AWAY_MIN + (AWAY_MAX - AWAY_MIN) * random();
        phase = DIP; at = 0f;
    }

    /**
     * Where the scout is now, into out[0], out[1]. (homeX, homeY) is its own place on the tail this frame; `px` is one
     * screen pixel in sky units. Every path is a curve: it bows a fifth of its length to one side.
     */
    void place(float homeX, float homeY, float px, float[] out) {
        float x = homeX, y = homeY;
        if (phase == DIP) {            // a small sink away from the star before the leap
            float dx = toX - homeX, dy = toY - homeY, d = Math.max(0.0001f, (float) Math.hypot(dx, dy));
            float s = (float) Math.sin(Math.PI * 0.5 * Math.min(1f, at / DIP_MS)) * DIP_PX * px;
            x = homeX - dx / d * s; y = homeY - dy / d * s;
            fromX = x; fromY = y;
        } else if (phase == DASH) {
            float e = bez(0.32f, 0f, 0.33f, 1f, at / DASH_MS);
            x = arcX(fromX, fromY, toX, toY, e); y = arcY(fromX, fromY, toX, toY, e);
        } else if (phase == AWAY) { x = toX; y = toY; }
        else if (phase == BACK) {
            float e = bez(0.41f, 0f, 0f, 1f, at / BACK_MS);
            x = arcX(fromX, fromY, homeX, homeY, e); y = arcY(fromX, fromY, homeX, homeY, e);
        }
        nowX = x; nowY = y;
        out[0] = x; out[1] = y;
    }

    /**
     * Where it was `back` ms ago on this dash or way back, into out[0], out[1]; false if it had not set off yet or is not
     * rushing. Asked by time, so the echoes look the same at any frame rate. Changes nothing.
     */
    boolean echo(float back, float homeX, float homeY, float[] out) {
        float then = at - back;
        if (then < 0f || (phase != DASH && phase != BACK)) return false;
        float bx = phase == DASH ? toX : homeX, by = phase == DASH ? toY : homeY;
        float e = phase == DASH ? bez(0.32f, 0f, 0.33f, 1f, then / DASH_MS) : bez(0.41f, 0f, 0f, 1f, then / BACK_MS);
        out[0] = arcX(fromX, fromY, bx, by, e); out[1] = arcY(fromX, fromY, bx, by, e);
        return true;
    }

    /** Its size as it lands: the family's one spring, 5.5 %, the same both ways so it never squashes. 1 otherwise. */
    float size() {
        if (phase != LAND) return 1f;
        float t = at / 1000f;
        return 1f + 0.055f * (float) (Math.exp(-2.0 * t) * Math.cos(4.0 * Math.PI * t + Math.PI / 2.0));
    }

    private void turnBack() { phase = BACK; at = 0f; fromX = nowX; fromY = nowY; }
    private static float arcX(float ax, float ay, float bx, float by, float e) {
        return ax + (bx - ax) * e - (by - ay) * 0.2f * 4f * e * (1f - e);
    }
    private static float arcY(float ax, float ay, float bx, float by, float e) {
        return ay + (by - ay) * e + (bx - ax) * 0.2f * 4f * e * (1f - e);
    }
    private float random() {
        seed = seed * 1103515245 + 12345;
        return ((seed >>> 8) & 0xFFFF) / 65536f;
    }
    private void shuffle() {
        for (int i = 3; i > 0; i--) {
            int j = (int) (random() * (i + 1));
            int keep = order[i]; order[i] = order[j]; order[j] = keep;
        }
    }
    /** A cubic-bezier easing, as in After Effects: x1, y1, x2, y2, then progress 0 to 1. */
    static float bez(float x1, float y1, float x2, float y2, float p) {
        p = Math.max(0f, Math.min(1f, p));
        float lo = 0f, hi = 1f, s = p;
        for (int i = 0; i < 14; i++) {
            s = (lo + hi) / 2f;
            float x = 3f * (1 - s) * (1 - s) * s * x1 + 3f * (1 - s) * s * s * x2 + s * s * s;
            if (x < p) lo = s; else hi = s;
        }
        return 3f * (1 - s) * (1 - s) * s * y1 + 3f * (1 - s) * s * s * y2 + s * s * s;
    }
}
