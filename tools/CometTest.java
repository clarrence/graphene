package tv.graphene;

public final class CometTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        float[] x = {0f}, y = {0f};
        boolean[] visible = {true};
        Comet a = new Comet(), b = new Comet();
        a.launch(-700f, 120f, 500f, 0f, -1, 0f);
        b.launch(-700f, 120f, 500f, 0f, -1, 0f);
        for (int i = 0; i < 200; i++) a.advance(10, x, y, visible);
        for (int i = 0; i < 40; i++) b.advance(50, x, y, visible);
        check(Math.hypot(a.x - b.x, a.y - b.y) < 0.2, "step partition changes trajectory");
        check(Math.hypot(a.vx, a.vy) > 250, "approach lost momentum");
        float[] tail = new float[2];
        a.trail(20, tail);
        check(Math.hypot(a.x - tail[0], a.y - tail[1]) > 5, "tail does not follow motion");

        Comet halfSpeed = new Comet(), fullSpeed = new Comet();
        halfSpeed.launch(-700f, 120f, 500f, 0f, -1, 0f);
        fullSpeed.launch(-700f, 120f, 500f, 0f, -1, 0f);
        halfSpeed.setSpeed(0.5f);
        fullSpeed.setSpeed(1f);
        for (int i = 0; i < 200; i++) halfSpeed.advance(10, x, y, visible);
        for (int i = 0; i < 100; i++) fullSpeed.advance(10, x, y, visible);
        check(Math.hypot(halfSpeed.x - fullSpeed.x, halfSpeed.y - fullSpeed.y) < 0.2,
                "speed control changed the physical path instead of simulation time");
        halfSpeed.setSpeed(-1f);
        check(halfSpeed.speed() == 0f, "speed control must stop at zero");
        float stoppedX = halfSpeed.x, stoppedY = halfSpeed.y;
        for (int i = 0; i < 100; i++) halfSpeed.advance(25, x, y, visible);
        check(halfSpeed.x == stoppedX && halfSpeed.y == stoppedY, "zero pace must pause motion");
        halfSpeed.setSpeed(Comet.SPEED_STEP_PERCENT / 100f);
        for (int i = 0; i < 40; i++) halfSpeed.advance(25, x, y, visible);
        check(halfSpeed.speed() == 0.05f && (halfSpeed.x != stoppedX || halfSpeed.y != stoppedY),
                "increasing from zero must resume motion");
        fullSpeed.setSpeed(3.33f);
        check(fullSpeed.speed() == 3.33f, "maximum pace must be reachable");
        fullSpeed.setSpeed(4f);
        check(fullSpeed.speed() == 3.33f, "speed control exceeded its upper bound");

        Comet escape = new Comet();
        escape.launch(0f, 0f, 800f, 0f, -1, 0f);
        for (int i = 0; i < 20; i++) escape.advance(50, x, y, new boolean[] {false});
        check(escape.x > 500f && escape.bound == -1, "free flight was clipped or falsely captured");

        Comet orbit = new Comet();
        orbit.launch(200f, 0f, 0f, 75f, -1, 0f);
        for (int i = 0; i < 400; i++) orbit.advance(25, x, y, visible);
        check(Float.isFinite(orbit.x) && Float.isFinite(orbit.y), "orbit became non-finite");
        check(Math.hypot(orbit.x, orbit.y) < 600 && Math.hypot(orbit.vx, orbit.vy) > 30,
                "bound trajectory did not carry its momentum");

        Comet sunOrbit = new Comet();
        sunOrbit.home(0f, 0f);
        sunOrbit.launchSunOrbit(220f);
        for (int i = 0; i < 1200; i++) sunOrbit.advance(25, new float[0], new float[0], new boolean[0]);
        double sunRadius = Math.hypot(sunOrbit.x, sunOrbit.y);
        check(sunOrbit.bound == Comet.SUN && sunOrbit.isBound(), "the Sun did not remain a capturable orbit point");
        check(sunRadius > 150 && sunRadius < 300 && Math.hypot(sunOrbit.vx, sunOrbit.vy) > 80,
                "the Sun orbit lost its radius or momentum");

        Comet crowdedSunOrbit = new Comet();
        crowdedSunOrbit.home(0f, 0f);
        crowdedSunOrbit.launchSunOrbit(220f);
        float[] nearSunX = {220f}, nearSunY = {10f};
        boolean naturallyCaptured = false;
        for (int i = 0; i < 240; i++) {
            float vx = crowdedSunOrbit.vx, vy = crowdedSunOrbit.vy;
            crowdedSunOrbit.advance(25, nearSunX, nearSunY, visible);
            if (i < 6) check(crowdedSunOrbit.bound == Comet.SUN, "natural capture must dwell before changing focus");
            check(Math.hypot(crowdedSunOrbit.vx - vx, crowdedSunOrbit.vy - vy) < 35,
                    "natural transfer changed velocity abruptly");
            naturallyCaptured |= crowdedSunOrbit.bound == 0;
        }
        check(naturallyCaptured, "a nearby visible star did not naturally acquire the comet");

        Comet unseen = new Comet();
        unseen.home(0f, 0f);
        unseen.launchSunOrbit(220f);
        for (int i = 0; i < 80; i++) unseen.advance(25, nearSunX, nearSunY, new boolean[] {false});
        check(unseen.bound == Comet.SUN, "hidden stars must not capture");

        Comet transfer = new Comet();
        transfer.home(-10000f, -10000f);
        transfer.launch(100f, 0f, 0f, 80f, -1, 0f);
        float[] transferX = {0f, 10000f}, transferY = {0f, 10000f};
        boolean[] transferVisible = {true, false};
        for (int i = 0; i < 20; i++) transfer.advance(25, transferX, transferY, transferVisible);
        check(transfer.bound == 0, "test approach must enter its first star orbit");
        transfer.vx = 0f; transfer.vy = 0f;
        transferX[1] = transfer.x + 10f; transferY[1] = transfer.y + 10f; transferVisible[1] = true;
        boolean changedStar = false;
        for (int i = 0; i < 100; i++) {
            float vx = transfer.vx, vy = transfer.vy;
            transfer.advance(25, transferX, transferY, transferVisible);
            check(Math.hypot(transfer.vx - vx, transfer.vy - vy) < 35,
                    "star-to-star transfer changed velocity abruptly");
            changedStar |= transfer.bound == 1;
        }
        check(changedStar, "a second visible star should acquire a naturally orbiting comet");

        Comet boosted = new Comet();
        Comet coast = new Comet();
        boosted.home(0f, 0f);
        coast.home(0f, 0f);
        boosted.launchSunOrbit(220f);
        coast.launchSunOrbit(220f);
        boosted.setBooster(1f, 0f, true);
        for (int i = 0; i < 20; i++) {
            boosted.advance(25, new float[0], new float[0], new boolean[0]);
            coast.advance(25, new float[0], new float[0], new boolean[0]);
        }
        boosted.setBooster(0f, 0f, false);
        double boostDelta = Math.hypot(boosted.vx - coast.vx, boosted.vy - coast.vy);
        check(boostDelta > 5 && boostDelta < 20,
                "held thrust was not a gentle, bounded acceleration");
        double coastX = boosted.x, coastY = boosted.y;
        for (int i = 0; i < 40; i++) boosted.advance(25, new float[0], new float[0], new boolean[0]);
        check(Math.hypot(boosted.x - coastX, boosted.y - coastY) > 30,
                "the comet stopped moving after thrust ended");

        // An analog stick: half power pushes half as hard as held OK, full stick three times as hard, and never more.
        double[] delta = new double[4];
        float[] powers = {0.5f, 1f, Comet.MAX_BOOST_POWER, 50f};
        for (int p = 0; p < powers.length; p++) {
            Comet stick = new Comet(), still = new Comet();
            stick.home(0f, 0f); still.home(0f, 0f);
            stick.launchSunOrbit(220f); still.launchSunOrbit(220f);
            stick.setBooster(1f, 0f, powers[p]);
            for (int i = 0; i < 20; i++) {
                stick.advance(25, new float[0], new float[0], new boolean[0]);
                still.advance(25, new float[0], new float[0], new boolean[0]);
            }
            delta[p] = Math.hypot(stick.vx - still.vx, stick.vy - still.vy);
        }
        check(Math.abs(delta[1] - boostDelta) < 0.01, "power 1 must equal the remote's held thrust");
        check(Math.abs(delta[0] / delta[1] - 0.5) < 0.05, "half stick was not half the push");
        check(Math.abs(delta[2] / delta[1] - Comet.MAX_BOOST_POWER) < 0.2, "full stick was not the full push");
        check(Math.abs(delta[3] - delta[2]) < 0.01, "stick power was not capped");
        Comet idle = new Comet();
        idle.home(0f, 0f); idle.launchSunOrbit(220f); idle.setBooster(1f, 0f, 0f);
        Comet idleTwin = new Comet();
        idleTwin.home(0f, 0f); idleTwin.launchSunOrbit(220f);
        for (int i = 0; i < 20; i++) {
            idle.advance(25, new float[0], new float[0], new boolean[0]);
            idleTwin.advance(25, new float[0], new float[0], new boolean[0]);
        }
        check(idle.vx == idleTwin.vx && idle.vy == idleTwin.vy, "zero stick power must not push");

        // A tap-release must leave the Sun at every pace (a wrong fix on 21 Dec 2026 kept it bound above about 108 %).
        for (float pace : new float[] {0.05f, 0.35f, 1f, 2f, Comet.MAX_SPEED}) {
            Comet paced = new Comet();
            paced.home(0f, 0f); paced.launchSunOrbit(220f); paced.setSpeed(pace);
            paced.releaseOrbit();
            double kick = Math.hypot(paced.vx, paced.vy);
            check(Math.abs(kick - 299.0) < 2.0, "release speed changed with pace: " + kick + " at " + pace);
            for (int i = 0; i < 8; i++) paced.advance(25, new float[0], new float[0], new boolean[0]);
            check(paced.bound == -1, "tap-release fell back to the Sun at pace " + pace);
        }

        Comet released = new Comet();
        released.home(0f, 0f);
        released.launchSunOrbit(220f);
        released.releaseOrbit();
        check(released.bound == -1, "tap-release did not leave the solar orbit");
        double releasedStart = Math.hypot(released.x, released.y);
        for (int i = 0; i < 400; i++) released.advance(25, new float[0], new float[0], new boolean[0]);
        check(Math.hypot(released.x, released.y) > releasedStart + 100,
                "released comet did not carry its new momentum away from the Sun");

        for (float distance : new float[] {200f, 1000f, 2000f, 10000f}) {
            Comet named = new Comet();
            float[] velocity = new float[2];
            Comet.targetVelocity(distance, 0f, velocity);
            check(Math.hypot(velocity[0], velocity[1]) < 220, "named target launch retained the slingshot speed");
            named.launchTarget(-distance, 0f, 0f, 0f, velocity[0], velocity[1], 0, distance);
            named.home(0f, 0f);
            double nearest = distance;
            boolean arrived = false, stayedBoundBeyondLabelRadius = false;
            double widestAfterArrival = 0, widestLate = 0;
            for (int i = 0; i < 4000; i++) {
                named.advance(25, x, y, visible);
                double r = Math.hypot(named.x, named.y);
                nearest = Math.min(nearest, r);
                arrived |= named.bound == 0;
                stayedBoundBeyondLabelRadius |= arrived && r > 400 && named.bound == 0;
                if (arrived) widestAfterArrival = Math.max(widestAfterArrival, r);
                if (arrived && i >= 3000) widestLate = Math.max(widestLate, r);
                check(Float.isFinite(named.x) && Float.isFinite(named.y), "named orbit became non-finite");
            }
            Comet toSun = new Comet();
            toSun.home(0f, 0f);
            float[] sunVelocity = new float[2];
            Comet.sunTargetVelocity(1200f, 0f, sunVelocity);
            toSun.launchTarget(-1200f, 0f, 0f, 0f, sunVelocity[0], sunVelocity[1],
                    Celestial.SUN, 1200f);
            boolean reachedSun = false;
            boolean[] hiddenBodies = new boolean[Celestial.COUNT];
            float[] hiddenX = new float[Celestial.COUNT], hiddenY = new float[Celestial.COUNT];
            for (int i = 0; i < 4000; i++) {
                toSun.advance(25, hiddenX, hiddenY, hiddenBodies);
                reachedSun |= toSun.bound == Comet.SUN;
            }
            check(reachedSun, "a spoken Sun destination was not captured as an orbit");
            check(nearest < 160 && arrived, "named target was missed at distance " + distance
                    + " (nearest=" + nearest + ", bound=" + named.bound + ", final=" + named.x + "," + named.y + ")");
            // Either it never swings past the label radius (orbits now settle), or it stays bound out there.
            if (distance >= 1000) check(stayedBoundBeyondLabelRadius || widestAfterArrival <= 400,
                    "named orbit lost binding outside the label radius at distance " + distance);
            check(named.bound == 0, "a settled named orbit came unbound at distance " + distance);
            check(widestLate < 300, "a named orbit still swings off screen after settling: " + widestLate + " px at distance " + distance);
        }
        Comet returner = new Comet();
        returner.home(0f, 0f);
        returner.launch(0f, 0f, 800f, 0f, -1, 0f);
        float furthest = 0f;
        for (int i = 0; i < 600; i++) {
            returner.advance(50, x, y, new boolean[] {false});
            furthest = Math.max(furthest, returner.x);
        }
        check(furthest > 10000f && returner.x > 10000f && returner.bound == -1,
                "free flight was artificially pulled back instead of preserving momentum");

        Comet hiddenTarget = new Comet();
        float[] hiddenVelocity = new float[2];
        Comet.targetVelocity(1000f, 0f, hiddenVelocity);
        hiddenTarget.launchTarget(-1000f, 0f, 0f, 0f, hiddenVelocity[0], hiddenVelocity[1], 0, 1000f);
        boolean hiddenArrival = false;
        for (int i = 0; i < 4000; i++) {
            hiddenTarget.advance(25, x, y, new boolean[] {false});
            hiddenArrival |= hiddenTarget.bound == 0;
        }
        check(hiddenArrival, "an explicitly named target below the horizon was not reachable");

        Comet guidedRelease = new Comet();
        guidedRelease.home(-10000f, -10000f);
        guidedRelease.launch(100f, 0f, 0f, 20f, 0, 100f);
        guidedRelease.advance(25, x, y, new boolean[] {false});
        check(guidedRelease.bound == 0, "guided release fixture must reach its hidden target");
        guidedRelease.releaseOrbit();
        guidedRelease.advance(25, x, y, new boolean[] {false});
        check(guidedRelease.bound != 0, "released comet must not remain guided to a hidden target");

        Comet guided = new Comet();
        float[] velocity = new float[2];
        Comet.targetVelocity(1000f, 0f, velocity);
        guided.launchTarget(-1000f, 0f, 170f, -80f, velocity[0], velocity[1], 0, 1000f);
        check(guided.vx == 170f && guided.vy == -80f, "retargeting changed velocity instantly");
        boolean guidedArrival = false;
        float[] nearX = {0f, -950f}, nearY = {0f, 0f};
        for (int i = 0; i < 7200; i++) {
            guided.advance(25, nearX, nearY, new boolean[] {true, true});
            guidedArrival |= guided.bound == 0;
        }
        check(guidedArrival, "a nearby star prevented arrival at the named target");

        Comet close = new Comet();
        Comet.targetVelocity(200f, 0f, velocity);
        close.launchTarget(-200f, 0f, 0f, 0f, velocity[0], velocity[1], 0, 200f);
        int boundSteps = 0, longestBound = 0;
        for (int i = 0; i < 1200; i++) {
            close.advance(25, x, y, visible);
            boundSteps = close.bound == 0 ? boundSteps + 1 : 0;
            longestBound = Math.max(longestBound, boundSteps);
        }
        check(longestBound >= 120, "close named flight did not stay bound long enough to show its label");

        Comet sideways = new Comet();
        Comet.targetVelocity(1000f, 0f, 0f, 950f, velocity);
        sideways.launchTarget(-1000f, 0f, 0f, 950f, velocity[0], velocity[1], 0, 1000f);
        boolean sidewaysArrival = false;
        for (int i = 0; i < 2400; i++) {
            sideways.advance(25, x, y, visible);
            sidewaysArrival |= sideways.bound == 0;
        }
        check(sidewaysArrival, "a sideways-moving comet missed the named target");

        Comet crowded = new Comet();
        Comet.targetVelocity(1000f, 0f, 0f, 0f, velocity);
        crowded.launchTarget(-1000f, 0f, 0f, 0f, velocity[0], velocity[1], 0, 1000f);
        boolean reachedNamed = false;
        float[] crowdedX = {0f, -1020f}, crowdedY = {0f, 0f};
        for (int i = 0; i < 2400; i++) {
            crowded.advance(25, crowdedX, crowdedY, new boolean[] {true, true});
            check(crowded.bound != 1, "named flight falsely labelled a neighbouring star");
            reachedNamed |= crowded.bound == 0;
        }
        check(reachedNamed, "a nearby star cancelled the named launch");
        System.out.println("CometTest passed");
    }
}
