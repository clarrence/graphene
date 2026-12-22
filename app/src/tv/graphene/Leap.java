package tv.graphene;

/**
 * The four leap from the fire into the sky together and become the beads (spec 048 A2, Laurie: "all the characters jump ...").
 * Rebuilt from the measured numbers of his own film's shared launch, never from the film itself (as specs/006 did), and
 * brought to the design studio's eight poses of 22 Dec 2026 (design/from-design-chat/2026-12-22-V002-leap-and-ice-notes.md):
 * quarter-circle first, then square, triangle, circle, 3 frames between each at 24 a second. Each sinks 24 px over 10 frames
 * (ease 0.33, 0, 0.67, 1), then flies for 26 frames (ease 0.33, 0, 0, 0.8: fast off the ground, slow to arrive) along a lane
 * of its own, one quadratic curve, shrinking on the same ease and never squashing. It leans up to 7 degrees into its lane and
 * is upright by arrival; the circle does not turn. Eyes: none from behind, shut from the launch while 40 px or more, none
 * below that. Plain numbers only, nothing made while it runs (tools/LeapTest.java).
 */
final class Leap {
    static final float START = 0f, APART = 3f * 1000f / 24f, DIP_MS = 10f * 1000f / 24f, DIP_PX = 24f, FLY_MS = 26f * 1000f / 24f;
    /** The push into the sky waits until the last one has left the ground, so nobody rides the ground down. */
    static final float PUSH_AT = START + 3f * APART + DIP_MS;
    private static final int[] RANK = {2, 3, 1, 0};      // by person (triangle, circle, square, quarter-circle): who goes when
    // Design's lanes on a 1920 x 1080 screen, found by search so no two bodies touch: where each starts, the curve's control
    // point, and where it ended in their picture. The control point moves by half of however far our start and end are from theirs.
    private static final float[] FROM_X = {101f, 505f, 1415f, 1745f}, FROM_Y = {972f, 970f, 972f, 970f};
    private static final float[] VIA_X = {104f, 460f, 948f, 1889f}, VIA_Y = {437f, 760f, 241f, 223f};
    private static final float[] TO_X = {941f, 934f, 926f, 918f}, TO_Y = {569f, 593f, 617f, 641f};
    private static final float[] LEAN = {7f, 0f, -7f, -7f};

    /** When person k starts to sink, in ms after OK. */
    static float begin(int k) { return START + RANK[k & 3] * APART; }
    /** When person k leaves the ground: the hard cut from the back view to its own colour. */
    static float launch(int k) { return begin(k) + DIP_MS; }
    /** When person k arrives. */
    static float landed(int k) { return begin(k) + DIP_MS + FLY_MS; }
    /** When the last of them has arrived. */
    static float done() { return START + 3f * APART + DIP_MS + FLY_MS; }

    /** Where person k is at t ms after OK: out[0] x, out[1] y, out[2] size, out[3] lean in degrees. From a place and size, to a place and size. */
    static void place(int k, float t, float fromX, float fromY, float fromSize, float toX, float toY, float toSize, float[] out) {
        k &= 3;
        float since = t - begin(k);
        out[0] = fromX; out[1] = fromY; out[2] = fromSize; out[3] = 0f;
        if (since <= 0f) return;
        if (since < DIP_MS) { out[1] = fromY + DIP_PX * Scouts.bez(0.33f, 0f, 0.67f, 1f, since / DIP_MS); return; }
        float u = (since - DIP_MS) / FLY_MS, e = u >= 1f ? 1f : Scouts.bez(0.33f, 0f, 0f, 0.8f, u), a = (1f - e) * (1f - e), b = 2f * e * (1f - e), c = e * e;
        float downY = fromY + DIP_PX;
        float viaX = VIA_X[k] + (fromX - FROM_X[k] + toX - TO_X[k]) * 0.5f, viaY = VIA_Y[k] + (fromY - FROM_Y[k] + toY - TO_Y[k]) * 0.5f;
        out[0] = a * fromX + b * viaX + c * toX;
        out[1] = a * downY + b * viaY + c * toY;
        out[2] = fromSize + (toSize - fromSize) * e;
        out[3] = LEAN[k] * (1f - e);
    }

    /** Whether person k shows its (shut) eyes at t ms after OK, at this size: from the launch, while 40 px or more. */
    static boolean eyed(int k, float t, float size) { return t >= launch(k) && size >= 40f; }

    /** The landing: the family's one spring (2 swings a second, dying at 2 a second; 5.5 % for a shape, 1.8 % for the circle). 1 at rest. */
    static float spring(int k, float t) {
        float dt = (t - landed(k)) / 1000f;
        if (dt <= 0f || dt >= 2f) return 1f;
        return 1f - ((k & 3) == 1 ? 0.018f : 0.055f) * (float) (Math.exp(-2.0 * dt) * Math.sin(4.0 * Math.PI * dt));
    }
}
