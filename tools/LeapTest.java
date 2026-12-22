package tv.graphene;

/** The leap from the fire: who goes when, the sink before it, each one's own lane, where and how big each ends, eyes, and the landing. */
public final class LeapTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final float[] FROM_X = {98f, 505f, 1414f, 1808f}, FROM_Y = {960f, 953f, 958f, 960f};      // where they sit in the build

    /** The smallest gap between any two that are both in the air, before the first arrives: middle to middle, less half of each width. */
    private static double gap(float[] fx, float[] fy, float size, float[] tx, float[] ty) {
        float[][] p = new float[4][4]; double least = 1e9;
        for (float t = 0f; t < Leap.landed(3); t += 8f) {
            for (int k = 0; k < 4; k++) Leap.place(k, t, fx[k], fy[k], size, tx[k], ty[k], 22f, p[k]);
            for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) {
                if (t < Leap.launch(i) || t < Leap.launch(j)) continue;
                least = Math.min(least, Math.hypot(p[i][0] - p[j][0], p[i][1] - p[j][1]) - (p[i][2] + p[j][2]) / 2f);
            }
        }
        return least;
    }

    public static void main(String[] args) {
        // Quarter-circle, square, triangle, circle: 125 ms (3 frames) between each; design's frames 10, 13, 16, 19 and 36 to 45.
        int[] order = {3, 2, 0, 1};
        for (int i = 0; i < 4; i++) {
            check(Math.abs(Leap.begin(order[i]) - i * 125f) < 0.01f, "the dips do not start on frames 0, 3, 6, 9");
            check(Math.abs(Leap.launch(order[i]) - (10 + 3 * i) * 1000f / 24f) < 0.01f, "the launches are not on frames 10, 13, 16, 19");
            check(Math.abs(Leap.landed(order[i]) - (36 + 3 * i) * 1000f / 24f) < 0.01f, "the arrivals are not on frames 36, 39, 42, 45");
        }
        check(Math.abs(Leap.done() - 1875f) < 0.01f, "the last does not arrive at 1875 ms");
        check(Math.abs(Leap.PUSH_AT - 791.67f) < 0.01f, "the push does not wait for the last launch");

        float[] at = new float[4];
        for (int k = 0; k < 4; k++) {
            float fx = FROM_X[k], fy = FROM_Y[k], tx = 960f, ty = 400f + 26f * k;
            Leap.place(k, Leap.begin(k), fx, fy, 328f, tx, ty, 22f, at);
            check(at[0] == fx && at[1] == fy && at[2] == 328f && at[3] == 0f, "person " + k + " moved before its turn");
            Leap.place(k, Leap.launch(k) - 0.01f, fx, fy, 328f, tx, ty, 22f, at);
            check(at[0] == fx && Math.abs(at[1] - fy - 24f) < 0.05f && at[2] == 328f, "person " + k + " does not sink 24 px");
            Leap.place(k, Leap.launch(k) + 0.05f, fx, fy, 328f, tx, ty, 22f, at);
            check(Math.abs(at[0] - fx) < 0.5f && Math.abs(at[1] - fy - 24f) < 0.5f, "person " + k + " jumps at the cut to its flight");
            check(Math.abs(Math.abs(at[3]) - (k == 1 ? 0f : 7f)) < 0.05f, "person " + k + " leans " + at[3] + " degrees at the launch");
            Leap.place(k, Leap.landed(k) + 0.05f, fx, fy, 328f, tx, ty, 22f, at);
            check(Math.abs(at[0] - tx) < 0.01f && Math.abs(at[1] - ty) < 0.01f && Math.abs(at[2] - 22f) < 0.01f && Math.abs(at[3]) < 0.01f, "person " + k + " does not arrive upright at its place");
            Leap.place(k, Leap.landed(k) + 5000f, fx, fy, 328f, tx, ty, 22f, at);
            check(Math.abs(at[0] - tx) < 0.01f && Math.abs(at[2] - 22f) < 0.01f, "person " + k + " does not stay arrived");

            float lastX = fx, lastY = fy, lastSize = 328f, highest = fy;
            for (float t = 0f; t <= Leap.landed(k); t += 16f) {
                Leap.place(k, t, fx, fy, 328f, tx, ty, 22f, at);
                check(Math.hypot(at[0] - lastX, at[1] - lastY) < 110.0, "person " + k + " jumped " + Math.hypot(at[0] - lastX, at[1] - lastY) + " px in a frame");
                check(at[2] >= 21.9f && at[2] <= lastSize + 0.01f, "person " + k + " grew: " + at[2]);      // only ever smaller: the same both ways, so never squashed
                lastX = at[0]; lastY = at[1]; lastSize = at[2]; highest = Math.min(highest, at[1]);
            }
        }

        // The lanes keep the four apart. In design's own picture the smallest gap is 16 px (square and quarter-circle).
        double theirs = gap(new float[]{101f, 505f, 1415f, 1745f}, new float[]{948f, 946f, 948f, 946f}, 320f,
                new float[]{941f, 934f, 926f, 918f}, new float[]{569f, 593f, 617f, 641f});
        check(theirs > 15f && theirs < 17f, "design's picture should give a 16 px smallest gap, not " + theirs);
        // In the build they sit a little elsewhere and the string hangs 40 px below the head, 26 px apart. With the comet's head
        // anywhere in the middle of the sky, no two ever touch in the air.
        float[] tx = new float[4], ty = new float[4];
        for (float hx = 520f; hx <= 1400f; hx += 110f) for (float hy = 150f; hy <= 590f; hy += 110f) {
            for (int k = 0; k < 4; k++) { tx[k] = hx; ty[k] = hy + 40f + 26f * k; }
            double least = gap(FROM_X, FROM_Y, 328f, tx, ty);
            check(least > 5.0, "two touch in the air with the comet at " + hx + ", " + hy + ": " + least + " px");
        }

        // Eyes: none from behind (before the launch), shut ones from the launch while 40 px or more, none below that.
        for (int k = 0; k < 4; k++) {
            check(!Leap.eyed(k, Leap.launch(k) - 1f, 328f), "person " + k + " shows eyes from behind");
            check(Leap.eyed(k, Leap.launch(k), 328f) && Leap.eyed(k, Leap.launch(k) + 500f, 40f), "person " + k + " has no eyes in flight");
            check(!Leap.eyed(k, Leap.launch(k) + 900f, 39.9f), "person " + k + " keeps eyes under 40 px");
        }

        // The landing: the one spring, a little smaller first, 5.5 % for a shape and 1.8 % for the circle, still after 2 s.
        for (int k = 0; k < 4; k++) {
            check(Leap.spring(k, Leap.landed(k)) == 1f && Leap.spring(k, Leap.landed(k) + 2000f) == 1f, "person " + k + " is not at rest outside the landing");
            float least = 1f, most = 1f;
            for (float t = 0f; t < 2000f; t += 4f) { float z = Leap.spring(k, Leap.landed(k) + t); least = Math.min(least, z); most = Math.max(most, z); }
            float size = k == 1 ? 0.018f : 0.055f;
            check(1f - least > size * 0.6f && 1f - least < size && most > 1f, "person " + k + " lands with the wrong spring: " + least + " to " + most);
            check(Leap.spring(k, Leap.landed(k) + 60f) < 1f, "person " + k + " does not go smaller first");
        }

        System.out.println("LeapTest: all checks passed");
    }
}
