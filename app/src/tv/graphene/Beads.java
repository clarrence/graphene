package tv.graphene;

/**
 * The comet's recent path, for the family to follow as beads (spec 048 B6; the design studio's numbers, 22 Dec 2026).
 * Followers sit a set distance back along the path, not a set time: when the comet stops, they stop.
 * Plain numbers only, nothing made while it runs, so it can be tested on the Mac (tools/BeadsTest.java).
 */
final class Beads {
    static final int POINTS = 256;
    private final float[] px = new float[POINTS], py = new float[POINTS];
    private int newest = -1, count;
    private float headX, headY;
    private boolean has;

    void clear() { newest = -1; count = 0; has = false; }

    /**
     * The head is now here. Keeps a point about every `step`; a move longer than `jump` forgets the path.
     * Answers how far the head moved since the last call (0 at the start, after a jump, and when it has not moved).
     */
    float follow(float x, float y, float step, float jump) {
        if (!has) { start(x, y); return 0f; }
        float moved = (float) Math.hypot(x - headX, y - headY);
        if (moved > jump) { start(x, y); return 0f; }
        headX = x; headY = y;
        if (Math.hypot(x - px[newest], y - py[newest]) >= step) push(x, y);
        return moved;
    }

    /** The place `back` along the path behind the head, into out[0], out[1]. False while the path is shorter than that. */
    boolean at(float back, float[] out) {
        if (!has) return false;
        float fromX = headX, fromY = headY, left = Math.max(0f, back);
        if (left == 0f) { out[0] = fromX; out[1] = fromY; return true; }
        for (int k = 0; k < count; k++) {
            int i = (newest - k + POINTS) % POINTS;
            float dx = px[i] - fromX, dy = py[i] - fromY, d = (float) Math.hypot(dx, dy);
            if (d >= left && d > 0f) {
                float t = left / d;
                out[0] = fromX + dx * t; out[1] = fromY + dy * t;
                return true;
            }
            left -= d; fromX = px[i]; fromY = py[i];
        }
        return false;
    }

    int points() { return count; }

    private void start(float x, float y) { clear(); has = true; headX = x; headY = y; push(x, y); }
    private void push(float x, float y) {
        newest = (newest + 1) % POINTS;
        px[newest] = x; py[newest] = y;
        if (count < POINTS) count++;
    }
    /**
     * The colour bead `k` wears: always its own person's (`own`). With `pulse`, a soft light runs down the string, one bead
     * every tick of `step`: the lit one is lifted at most 30 % towards white (`mix` 0 to 1 fades it in as the last fades
     * out), so its own colour still reads. Never another person's colour (tools/BeadsTest.java).
     */
    static int wear(int own, int k, int step, float mix, boolean pulse) {
        if (!pulse) return own;
        int lit = step & 3;
        float t = 0.3f * (k == lit ? mix : k == (lit + 3 & 3) ? 1f - mix : 0f);
        int r = own >> 16 & 255, g = own >> 8 & 255, b = own & 255;
        r += Math.round((255 - r) * t); g += Math.round((255 - g) * t); b += Math.round((255 - b) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
