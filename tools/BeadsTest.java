package tv.graphene;

/** The family beads' path follower: set distances, the 200 px reset, and stop means stop. */
public final class BeadsTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Beads beads = new Beads();
        float[] a = new float[2], b = new float[2];
        check(!beads.at(26f, a), "a bead before any path");

        // A straight run, 3 px a call: one stored point about every 8 px, beads at exact distances.
        float moved = 0f;
        for (int i = 0; i <= 100; i++) moved += beads.follow(i * 3f, 50f, 8f, 200f);
        check(Math.abs(moved - 300f) < 0.01f, "distance moved is wrong: " + moved);
        check(beads.points() >= 300 / 9 && beads.points() <= 300 / 8 + 2, "points are not about 8 px apart: " + beads.points());
        for (int k = 1; k <= 4; k++) {
            check(beads.at(26f * k, a), "bead " + k + " missing on a long path");
            check(Math.abs(a[0] - (300f - 26f * k)) < 0.01f && Math.abs(a[1] - 50f) < 0.01f, "bead " + k + " is not 26 px behind the last");
        }
        check(!beads.at(301f, a), "a bead beyond the start of the path");

        // Stop means stop: the same place again moves nothing, and the beads stay put.
        beads.at(52f, a);
        for (int i = 0; i < 50; i++) check(beads.follow(300f, 50f, 8f, 200f) == 0f, "a still comet reported movement");
        beads.at(52f, b);
        check(a[0] == b[0] && a[1] == b[1], "a bead moved while the comet was still");

        // Round a corner the distance is along the path, not straight-line.
        for (int i = 1; i <= 20; i++) beads.follow(300f, 50f + i * 3f, 8f, 200f);
        check(beads.at(78f, a), "bead missing after the corner");
        check(Math.abs(a[0] - 282f) < 3f && Math.abs(a[1] - 50f) < 3f, "distance is not measured along the path: " + a[0] + ", " + a[1]);

        // A jump over 200 px forgets the path; beads come back one by one as it grows.
        check(beads.follow(300f, 400f, 8f, 200f) == 0f, "a jump counted as movement");
        check(beads.points() == 1 && !beads.at(26f, a), "the path survived a jump");
        for (int i = 1; i <= 10; i++) beads.follow(300f + i * 4f, 400f, 8f, 200f);
        check(beads.at(26f, a) && !beads.at(52f, a), "beads did not return one at a time");
        check(beads.follow(499f, 400f, 8f, 200f) > 0f && beads.at(26f, a), "a move under 200 px cleared the path");

        // Never more than 256 points, and the newest stretch is always there.
        for (int i = 0; i < 5000; i++) beads.follow(500f + i * 9f, 400f, 8f, 200f);
        check(beads.points() == Beads.POINTS, "the path grew past 256 points");
        check(beads.at(104f, a) && Math.abs(a[0] - (500f + 4999f * 9f - 104f)) < 0.5f, "the newest path was lost when full");

        // A colour stays with its person: at every tick of the colour clock, for the 40 s of a scout's whole trip and more.
        int[] people = {0xFFFFB900, 0xFFEE5A22, 0xFFAAEA49, 0xFF2A85FF};
        for (float run = 0f; run < 40000f; run += 16f) {
            int step = (int) (run / 420f);
            float mix = Math.min(1f, (run - step * 420f) / 120f);
            for (int k = 0; k < 4; k++) {
                check(Beads.wear(people[k], k, step, mix, false) == people[k], "bead " + k + " wore another colour at " + run + " ms");
                int lit = Beads.wear(people[k], k, step, mix, true), nearest = 0;
                for (int j = 1; j < 4; j++) if (far(lit, people[j]) < far(lit, people[nearest])) nearest = j;
                check(nearest == k, "with the pulse, bead " + k + " read as person " + nearest + " at " + run + " ms");
                check(far(lit, people[k]) <= 0.3 * far(0xFFFFFFFF, people[k]) + 2.0, "the pulse lifted bead " + k + " more than 30 %");
            }
        }

        System.out.println("BeadsTest: all checks passed");
    }
    private static double far(int a, int b) {
        return Math.sqrt(Math.pow((a >> 16 & 255) - (b >> 16 & 255), 2) + Math.pow((a >> 8 & 255) - (b >> 8 & 255), 2) + Math.pow((a & 255) - (b & 255), 2));
    }
}
