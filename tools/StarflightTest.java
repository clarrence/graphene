package tv.graphene;

public final class StarflightTest {
    private static void near(float actual, float expected) {
        if (Math.abs(actual - expected) > 0.001f) throw new AssertionError(actual + " != " + expected);
    }

    public static void main(String[] args) {
        if (Starflight.range(0L) >= Starflight.range(1300L)
                || Starflight.range(1300L) >= Starflight.range(Starflight.FULL_CHARGE_MS)
                || Starflight.range(Starflight.FULL_CHARGE_MS) != Starflight.range(6000L)) {
            throw new AssertionError("charge must increase range and cap at full charge");
        }

        float[] p = new float[2];
        Starflight.point(100f, 200f, 500f, 600f, 80f, 100f, 0f, p);
        near(p[0], 100f);
        near(p[1], 200f);
        Starflight.point(100f, 200f, 500f, 600f, 80f, 100f, 1f, p);
        near(p[0], 500f);
        near(p[1], 600f);
        Starflight.point(100f, 200f, 500f, 600f, 80f, 100f, 0.5f, p);
        if (Math.abs(p[0] - 300f) < 1f || p[1] >= 400f) throw new AssertionError("flight should swing and arc");

        Starflight.endpoint(100f, 200f, 0f, -2f, 300f, p);
        near(p[0], 100f);
        near(p[1], -100f);
        if (Starflight.duration(400f) <= 0L) throw new AssertionError("flight duration must be positive");

        float[] direction = {1f, 0f};
        for (int i = 0; i < 100; i++) Starflight.turn(direction, 1, 100L);
        if (Math.atan2(direction[1], direction[0]) < 0.3) throw new AssertionError("a held turn must pass two full revolutions");
        for (int i = 0; i < 100; i++) Starflight.turn(direction, -1, 100L);
        near(direction[0], 1f); near(direction[1], 0f);
        Starflight.turn(direction, 1, 150L);
        near(direction[0], (float) Math.cos(0.195)); near(direction[1], (float) Math.sin(0.195));
        float[] returnAim = {0f, -1f};
        if (!Starflight.turnToward(returnAim, 1f, 0f, 16L, 0.7f))
            throw new AssertionError("idle return should move gradually toward the selected body");
        if (Math.hypot(returnAim[0], returnAim[1]) < 0.999f)
            throw new AssertionError("idle return must preserve a unit direction");
        for (int i = 0; i < 200; i++) Starflight.turnToward(returnAim, 1f, 0f, 50L, 0.7f);
        near(returnAim[0], 1f); near(returnAim[1], 0f);
        if (Starflight.turnToward(returnAim, 1f, 0f, 16L, 0.7f))
            throw new AssertionError("settled aim should stop requesting motion");
        int[][] keys = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] key : keys) for (int a = 0; a < 8; a++) {
            double angle = a * Math.PI / 4.0;
            float x = (float) Math.cos(angle), y = (float) Math.sin(angle);
            int sign = Starflight.turnDirection(x, y, key[0], key[1]);
            if (sign == 0) throw new AssertionError("every arrow must turn from every direction");
            float tangent = -y * key[0] + x * key[1];
            if (Math.abs(tangent) > 0.001f && tangent * sign < 0f) throw new AssertionError("initial turn must follow the pressed arrow");
        }

        float[] first = new float[2], later = new float[2];
        Starflight.orbit(200f, 300f, 40f, 0.7, 1, 0L, first);
        for (long ms = 0; ms <= 60000; ms += 137) {
            Starflight.orbit(200f, 300f, 40f, 0.7, 1, ms, later);
            near((float) Math.hypot(later[0] - 200f, later[1] - 300f), 40f);
        }
        Starflight.orbit(200f, 300f, 40f, 0.7, 1, 1000L, later);
        if (Math.hypot(later[0] - first[0], later[1] - first[1]) < 1f) throw new AssertionError("captured travel must continue");
        Starflight.orbit(200f, 300f, 40f, 0.7, -1, 1000L, p);
        if (Math.hypot(later[0] - p[0], later[1] - p[1]) < 1f) throw new AssertionError("orbit direction must follow the approach");

        float[] xs = {100f, 100f, 400f, 0f}, ys = {0f, 0f, 0f, 0f};
        boolean[] visible = {true, true, true, false};
        if (Starflight.capturePath(0f, 0f, 105f, 0f, 0f, 0f, xs, ys, visible, -1) != 0) throw new AssertionError("ties must choose the first visible body");
        if (Starflight.capturePath(0f, 0f, 105f, 0f, 0f, 0f, xs, ys, visible, 0) != 1) throw new AssertionError("the departed body must be excluded");
        if (Starflight.capturePath(0f, 0f, 105f, 0f, 0f, 0f, xs, ys, new boolean[] {false, false, false, true}, 3) != -1) throw new AssertionError("hidden and excluded bodies cannot capture");
        if (Starflight.capturePath(1000f, 1000f, 1100f, 1000f, 0f, 0f, xs, ys, visible, -1) != -1) throw new AssertionError("a distant miss must remain a miss");
        if (Starflight.capturePath(0f, 0f, 800f, 0f, 0f, 0f, new float[] {400f}, new float[] {100f}, new boolean[] {true}, -1) != 0) throw new AssertionError("a body near the middle of the arc must attract");
        if (Starflight.capturePath(0f, 0f, 800f, 0f, 0f, 0f, new float[] {400f}, new float[] {200f}, new boolean[] {true}, -1) != -1) throw new AssertionError("a body outside the attraction radius must not capture");
        if (Starflight.capturePath(0f, 0f, 800f, 0f, 0f, 0f, new float[] {-30f}, new float[] {0f}, new boolean[] {true}, -1) != -1) throw new AssertionError("a nearby body behind the shot must not pull it backwards");
        try {
            Starflight.capturePath(0f, 0f, 1f, 1f, 0f, 0f, new float[0], new float[1], new boolean[1], -1);
            throw new AssertionError("mismatched body arrays must fail");
        } catch (IllegalArgumentException expected) { }
        near(Starflight.depth(0f), 1f);
        near(Starflight.depth(1f), 1f);
        if (Starflight.depth(0.5f) <= Starflight.depth(0.25f)) throw new AssertionError("depth must peak at mid-flight");

        float[] free = new float[2], captured = new float[2];
        Starflight.point(0f, 0f, 500f, 100f, 50f, 80f, 0.8f, free);
        Starflight.point(0f, 0f, 500f, 100f, 50f, 80f, 0.8f, true, captured);
        if (Math.hypot(free[0] - captured[0], free[1] - captured[1]) < 1f) throw new AssertionError("captured flight should bend into its target");
        Starflight.point(0f, 0f, 500f, 100f, 50f, 80f, 1f, true, captured);
        near(captured[0], 500f);
        near(captured[1], 100f);
        Starflight.captureCurve(0f, 0f, 800f, 0f, 440f, 100f, 50f, 80f, 0.5f, 0.25f, 0.2f, 40f, 0, 1, 3000f, captured);
        Starflight.point(0f, 0f, 800f, 0f, 50f, 80f, 0.1f, free);
        near(captured[0], free[0]);
        near(captured[1], free[1]);
        Starflight.captureCurve(0f, 0f, 800f, 0f, 440f, 100f, 50f, 80f, 0.5f, 0.25f, 0.8f, 40f, 0, 1, 3000f, captured);
        Starflight.point(0f, 0f, 800f, 0f, 50f, 80f, 0.4f, free);
        if (Math.hypot(captured[0] - free[0], captured[1] - free[1]) < 1f) throw new AssertionError("attraction should bend only after entering the capture region");
        Starflight.captureCurve(0f, 0f, 800f, 0f, 440f, 100f, 50f, 80f, 0.5f, 0.25f, 1f, 40f, 0, 1, 3000f, captured);
        near(captured[0], 440f);
        near(captured[1], 100f);
        Starflight.orbit(400f, 100f, 40f, 0, 1, 0L, free);
        near(captured[0], free[0]); near(captured[1], free[1]);
        Starflight.captureCurve(0f, 0f, 800f, 0f, 440f, 100f, 50f, 80f, 0.5f, 0.25f,
                2995f / 3000f, 40f, 0, 1, 3000f, captured);
        Starflight.orbit(400f, 100f, 40f, 0, 1, 5L, free);
        float inX = (440f - captured[0]) / 5f, inY = (100f - captured[1]) / 5f;
        float outX = (free[0] - 440f) / 5f, outY = (free[1] - 100f) / 5f;
        if (Math.hypot(inX - outX, inY - outY) > 0.01f) throw new AssertionError("capture must preserve the orbit's velocity");
    }
}
