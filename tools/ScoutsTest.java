package tv.graphene;

/**
 * The family's scouts: when one leaves, how long each part takes, where it stands, and that a stopped comet calls it back.
 * First draft of the list of checks by qwen3-coder:30b on the Shard (22 Dec 2026); the checks themselves were rewritten.
 */
public final class ScoutsTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final float HX = 100f, HY = 100f, SX = 600f, SY = 300f, DT = 16f;
    private static final float[] at = new float[2], was = new float[2];
    private static float biggestStep;

    /** One frame as the app runs it. Answers whether a scout was ready to leave on it. */
    private static boolean frame(Scouts s, boolean moving) {
        boolean ready = s.tick(DT, moving);
        was[0] = at[0]; was[1] = at[1];
        s.place(HX, HY, 1f, at);
        biggestStep = Math.max(biggestStep, (float) Math.hypot(at[0] - was[0], at[1] - was[1]));
        return ready;
    }
    /** Runs frames while the phase is `phase`; answers how long it lasted, in ms. */
    private static float through(Scouts s, int phase) {
        float ms = 0f;
        check(s.phase() == phase, "expected phase " + phase + ", was " + s.phase());
        while (s.phase() == phase) {
            check(s.out(s.who()) == (phase != Scouts.LAND), "out() is wrong in phase " + phase);
            check(phase == Scouts.LAND ? s.size() > 0.94f && s.size() < 1.06f : s.size() == 1f, "size is wrong in phase " + phase);
            frame(s, true); ms += DT;
            check(ms < 30000f, "phase " + phase + " never ended");
        }
        return ms;
    }
    private static float untilReady(Scouts s) {
        float ms = 0f;
        while (!frame(s, true)) { ms += DT; check(ms < 60000f, "no scout was ever ready"); }
        return ms + DT;
    }

    public static void main(String[] args) {
        Scouts s = new Scouts();
        s.reset(7);
        at[0] = HX; at[1] = HY;

        // Time with the comet still does not count; the first leaves after 8 s of flight.
        for (int i = 0; i < 2000; i++) check(!frame(s, false), "a scout was ready while the comet was still");
        float first = untilReady(s);
        check(first >= 8000f && first <= 8000f + 2f * DT, "first scout ready at " + first + " ms, not 8000");
        check(s.who() == -1 && s.phase() == Scouts.HOME, "someone was out before leaving");

        boolean[] went = new boolean[4];
        for (int trip = 0; trip < 4; trip++) {
            int next = s.next();
            s.leave(HX, HY, SX, SY, 1f);
            check(s.who() == next && !went[next], "turns are not one each: " + next);
            went[next] = true;
            biggestStep = 0f; at[0] = HX; at[1] = HY;

            float dip = through(s, Scouts.DIP), dash = through(s, Scouts.DASH);
            check(Math.abs(dip - Scouts.DIP_MS) <= DT, "the dip took " + dip);
            check(Math.abs(dash - 700f) <= DT, "the dash took " + dash);

            // Away: 34 px short of the star on the line from where it left, and still.
            float ax = at[0], ay = at[1];
            check(Math.abs(Math.hypot(SX - ax, SY - ay) - 34.0) < 0.01, "it does not stand 34 px short of the star");
            check(Math.abs((ax - HX) * (SY - HY) - (ay - HY) * (SX - HX)) < 1f, "it does not stand on the line to the star");
            float away = through(s, Scouts.AWAY);
            check(away >= 4000f - DT && away <= 9000f + DT, "it was away " + away + " ms");

            float back = through(s, Scouts.BACK);
            check(Math.abs(back - 900f) <= DT, "the way back took " + back);
            check(at[0] == HX && at[1] == HY, "it did not land on its own place");
            float land = through(s, Scouts.LAND);
            check(Math.abs(land - 2000f) <= DT, "the landing took " + land);
            check(s.phase() == Scouts.HOME && s.who() == -1, "someone is still out after landing");
            check(biggestStep <= 60f, "it jumped " + biggestStep + " px in one frame");

            float gap = untilReady(s);
            check(gap >= 14000f && gap <= 26000f + 2f * DT, "the next was ready " + gap + " ms after landing");
        }
        check(went[0] && went[1] && went[2] && went[3], "not everyone had a turn in four trips");

        // The comet stops while one is away: it turns back on that frame, and is home in 900 ms. No one else leaves.
        s.leave(HX, HY, SX, SY, 1f);
        at[0] = HX; at[1] = HY;
        through(s, Scouts.DIP); through(s, Scouts.DASH);
        for (int i = 0; i < 20; i++) frame(s, true);
        check(s.phase() == Scouts.AWAY, "not away yet");
        check(!frame(s, false) && s.phase() == Scouts.BACK, "a stopped comet did not call the scout back");
        float back = 0f;
        while (s.phase() == Scouts.BACK) { check(!frame(s, false), "one left while the comet was still"); back += DT; }
        check(back <= 900f + DT && at[0] == HX && at[1] == HY, "it was not home 900 ms after the comet stopped");
        for (int i = 0; i < 3000; i++) check(!frame(s, false), "one left while the comet was still");

        // Stopped in the middle of the dash: back from wherever it had got to, without a jump.
        s.reset(11);
        untilReady(s); s.leave(HX, HY, SX, SY, 1f);
        at[0] = HX; at[1] = HY;
        through(s, Scouts.DIP);
        for (int i = 0; i < 20; i++) frame(s, true);
        biggestStep = 0f;
        frame(s, false);
        check(s.phase() == Scouts.BACK && biggestStep < 1f, "turning back mid-dash jumped " + biggestStep + " px");

        // Echoes are asked by time: none before it has set off, and "0 ms ago" is where it is now.
        s.reset(13);
        untilReady(s); s.leave(HX, HY, SX, SY, 1f);
        float[] was = new float[2], now = new float[2];
        check(!s.echo(40f, HX, HY, was), "an echo during the dip");
        while (s.phase() == Scouts.DIP) { s.tick(DT, true); s.place(HX, HY, 1f, now); }
        check(!s.echo(Scouts.DASH_MS, HX, HY, was), "an echo from before the dash began");
        for (int i = 0; i < 12; i++) { s.tick(DT, true); s.place(HX, HY, 1f, now); }
        check(s.echo(0f, HX, HY, was) && Math.hypot(was[0] - now[0], was[1] - now[1]) < 0.01, "the echo of now is not where it is");
        check(s.echo(40f, HX, HY, was) && Math.hypot(was[0] - now[0], was[1] - now[1]) > 1.0, "the echo of 40 ms ago has not moved");

        System.out.println("ScoutsTest: all checks passed");
    }
}
