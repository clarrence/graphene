package tv.graphene;

/** A small, softened gravity simulation in star-wheel coordinates. */
final class Comet {
    static final int SUN = -2;
    static final double STEP = 1.0 / 120.0;
    static final double GRAVITY = 4000000.0;
    static final float MIN_SPEED = 0f, MAX_SPEED = 3.33f, DEFAULT_SPEED = 0.35f;
    static final int SPEED_STEP_PERCENT = 5;
    private static final double SOFTENING = 35.0, REACH = 500.0;
    private static final double SUN_SOFTENING = 320.0, SUN_MU = 16000000.0;
    private static final double SUN_CAPTURE_RADIUS = 420.0;
    private static final double MAX_TARGET_GRAVITY = 80000000.0, BOOST_ACCELERATION = 24.0;
    private static final double TARGET_SPEED = 180.0, TARGET_SWAY = 46.0;
    private static final double NATURAL_CAPTURE_RADIUS = 190.0, NATURAL_CAPTURE_DELAY = 0.20;
    private static final double SETTLE_RADIUS = 140.0, SETTLE_RATE = 3.0;
    private static final int HISTORY = 160;
    private final float[] trailX = new float[HISTORY], trailY = new float[HISTORY];
    private int trailHead, trailSize;
    private double remainder, targetGravity, targetSoftening, homeX, homeY;
    private double thrustX, thrustY, thrustLeft, boosterX, boosterY;
    private double focusX, focusY, focusGravity, focusSoftening;
    private double naturalTime;
    private int naturalCandidate = -1;
    private float timeScale = 1.0f;
    private int target = -1;
    float x, y, vx, vy;
    int bound = -1;

    static void targetVelocity(float dx, float dy, float[] velocity) {
        double distance = Math.hypot(dx, dy);
        if (distance < 1.0) { dx = 0f; dy = -1f; distance = 1.0; }
        double sideways = Math.min(TARGET_SWAY, TARGET_SPEED * 0.25 * Math.sqrt(100.0 / distance));
        velocity[0] = (float) ((dx * TARGET_SPEED - dy * sideways) / distance);
        velocity[1] = (float) ((dy * TARGET_SPEED + dx * sideways) / distance);
    }

    static void sunTargetVelocity(float dx, float dy, float[] velocity) {
        double distance = Math.hypot(dx, dy);
        if (distance < 1.0) { dx = 0f; dy = -1f; distance = 1.0; }
        double sideways = Math.min(9.0, 20.0 * Math.sqrt(100.0 / distance));
        velocity[0] = (float) ((dx * 130.0 - dy * sideways) / distance);
        velocity[1] = (float) ((dy * 130.0 + dx * sideways) / distance);
    }

    static double targetThrustTime(float distance, float vx, float vy, float desiredX, float desiredY) {
        return Math.max(0.05, Math.min(0.4,
                distance / (4.0 * (Math.hypot(vx, vy) + Math.hypot(desiredX, desiredY) + 1.0))));
    }

    static void targetVelocity(float dx, float dy, float vx, float vy, float[] velocity) {
        targetVelocity(dx, dy, velocity);
        double time = targetThrustTime((float) Math.hypot(dx, dy), vx, vy, velocity[0], velocity[1]);
        targetVelocity((float) (dx - (vx + velocity[0]) * time * 0.5),
                (float) (dy - (vy + velocity[1]) * time * 0.5), velocity);
    }

    void home(float x, float y) {
        homeX = x; homeY = y;
    }

    float speed() { return timeScale; }

    boolean isBound() { return bound >= 0 || bound == SUN; }

    void setSpeed(float speed) {
        if (Float.isNaN(speed) || Float.isInfinite(speed)) throw new IllegalArgumentException("non-finite comet speed");
        timeScale = Math.max(MIN_SPEED, Math.min(MAX_SPEED, speed));
    }

    static final float MAX_BOOST_POWER = 3f;

    void setBooster(float directionX, float directionY, boolean enabled) {
        setBooster(directionX, directionY, enabled ? 1f : 0f);
    }

    /** Power 1 is the remote's held OK; an analog stick may ask for less, or up to MAX_BOOST_POWER. */
    void setBooster(float directionX, float directionY, float power) {
        double length = Math.hypot(directionX, directionY);
        if (!(power > 0f) || length < 1e-6) { boosterX = boosterY = 0.0; return; }
        double scale = Math.min(MAX_BOOST_POWER, power) / length;
        boosterX = directionX * scale;
        boosterY = directionY * scale;
    }

    void launch(float x, float y, float vx, float vy, int target, float targetDistance) {
        this.x = x; this.y = y; this.vx = vx; this.vy = vy;
        this.target = target;
        double speed2 = vx * (double) vx + vy * (double) vy;
        targetGravity = target < 0 ? GRAVITY : target == Celestial.SUN ? SUN_MU
                : Math.max(GRAVITY, Math.min(MAX_TARGET_GRAVITY, 0.6 * speed2 * targetDistance));
        targetSoftening = target == Celestial.SUN ? SUN_SOFTENING
                : Math.max(SOFTENING, Math.cbrt(targetGravity / 256.0));
        thrustX = thrustY = thrustLeft = boosterX = boosterY = 0.0;
        remainder = 0.0; bound = -1; trailHead = trailSize = 0;
        naturalCandidate = -1; naturalTime = 0.0;
        focusX = homeX; focusY = homeY; focusGravity = SUN_MU; focusSoftening = SUN_SOFTENING;
        remember();
    }

    void launchSunOrbit(float radius) {
        if (Float.isNaN(radius) || Float.isInfinite(radius) || radius <= 0f) {
            throw new IllegalArgumentException("Sun orbit radius must be positive and finite");
        }
        double r2 = radius * (double) radius;
        double speed = Math.sqrt(SUN_MU * r2 / Math.pow(r2 + SUN_SOFTENING * SUN_SOFTENING, 1.5));
        launch((float) (homeX + radius), (float) homeY, 0f, (float) speed, -1, radius);
        bound = SUN;
        focusX = homeX; focusY = homeY; focusGravity = SUN_MU; focusSoftening = SUN_SOFTENING;
    }

    void launchTarget(float x, float y, float vx, float vy, float desiredX, float desiredY,
            int target, float targetDistance) {
        launch(x, y, desiredX, desiredY, target, targetDistance);
        this.vx = vx; this.vy = vy;
        thrustLeft = targetThrustTime(targetDistance, vx, vy, desiredX, desiredY);
        thrustX = (desiredX - vx) / thrustLeft;
        thrustY = (desiredY - vy) / thrustLeft;
    }

    void releaseOrbit() {
        if (!isBound()) return;
        double radius = Math.hypot(x - focusX, y - focusY);
        if (radius > 0.0) {
            double potential = focusGravity / Math.sqrt(radius * radius + focusSoftening * focusSoftening);
            double escapeSpeed = Math.sqrt(2.0 * potential) + 12.0;
            double speed = Math.hypot(vx, vy);
            if (speed < escapeSpeed) {
                double scale = escapeSpeed / Math.max(speed, 1e-6);
                vx *= (float) scale; vy *= (float) scale;
            }
        }
        bound = -1;
        target = -1;
        thrustLeft = 0.0;
        naturalCandidate = -1; naturalTime = 0.0;
    }

    void advance(long elapsedMs, float[] bodiesX, float[] bodiesY, boolean[] visible) {
        remainder += Math.min(Math.max(0L, elapsedMs), 100L) / 1000.0 * timeScale;
        while (remainder + 1e-10 >= STEP) {
            step(bodiesX, bodiesY, visible);
            remainder -= STEP;
        }
    }

    private void step(float[] bodiesX, float[] bodiesY, boolean[] visible) {
        double ax = 0, ay = 0;
        if (isBound() && (target < 0 || bound == target || bound == SUN && target == Celestial.SUN)) thrustLeft = 0.0;
        if (thrustLeft > 0.0) {
            double fraction = Math.min(STEP, thrustLeft) / STEP;
            ax += thrustX * fraction; ay += thrustY * fraction;
            thrustLeft -= STEP;
        }
        ax += boosterX * BOOST_ACCELERATION;
        ay += boosterY * BOOST_ACCELERATION;

        // A comet caught at speed swung out on a long ellipse, hundreds of px from its star and off the screen while the star's
        // name showed (seen on the stick, 21 Dec 2026). While it is bound to a star and nobody is pushing, the outward part of
        // its speed is eased beyond SETTLE_RADIUS, so each swing reaches less far. Nothing snaps: inward and sideways speed are
        // untouched, and a push or a let-go switches this off.
        if (bound >= 0 && boosterX == 0.0 && boosterY == 0.0) {
            double rx = x - focusX, ry = y - focusY, r = Math.sqrt(rx * rx + ry * ry);
            if (r > SETTLE_RADIUS) {
                double outward = (vx * rx + vy * ry) / r;
                if (outward > 0.0) {
                    double k = SETTLE_RATE * Math.min(1.0, (r - SETTLE_RADIUS) / SETTLE_RADIUS);
                    ax -= k * outward * rx / r; ay -= k * outward * ry / r;
                }
            }
        }

        double hx = x - homeX, hy = y - homeY;
        double homeR2 = hx * hx + hy * hy;
        if (homeR2 > 0.0) {
            double soft = homeR2 + SUN_SOFTENING * SUN_SOFTENING;
            double force = SUN_MU / (soft * Math.sqrt(soft));
            if (target >= 0 && target != Celestial.SUN || bound >= 0) force *= 0.02;
            ax -= hx * force; ay -= hy * force;
        }
        for (int i = 0; i < bodiesX.length; i++) {
            if (!visible[i] && i != target) continue;
            double dx = bodiesX[i] - x, dy = bodiesY[i] - y, r2 = dx * dx + dy * dy;
            if (i != target && r2 >= REACH * REACH) continue;
            double fade = i == target ? 1.0 : 1.0 - r2 / (REACH * REACH);
            double smoothing = i == target ? targetSoftening : SOFTENING;
            double soft = r2 + smoothing * smoothing;
            double force = (i == target ? targetGravity : GRAVITY) * fade * fade / (soft * Math.sqrt(soft));
            if (target >= 0 && i != target || bound >= 0 && i != bound || bound == SUN)
                force *= target < 0 && i < 24 ? 0.25 : 0.02;
            ax += dx * force; ay += dy * force;
        }
        vx += (float) (ax * STEP); vy += (float) (ay * STEP);
        x += (float) (vx * STEP); y += (float) (vy * STEP);

        int previous = bound;
        int natural = -1;
        double naturalClosest = NATURAL_CAPTURE_RADIUS * NATURAL_CAPTURE_RADIUS;
        if (target < 0) {
            double oldDistance = previous == SUN ? Math.hypot(x - homeX, y - homeY)
                    : previous >= 0 ? Math.hypot(x - bodiesX[previous], y - bodiesY[previous])
                    : Double.POSITIVE_INFINITY;
            for (int i = 0; i < bodiesX.length && i < 24; i++) {
                if (!visible[i] || i == previous) continue;
                double dx = bodiesX[i] - x, dy = bodiesY[i] - y, r2 = dx * dx + dy * dy;
                if (r2 >= naturalClosest || Math.sqrt(r2) >= oldDistance * 0.7) continue;
                double radius = Math.sqrt(r2 + SOFTENING * SOFTENING);
                double potential = GRAVITY * Math.max(0.0, 1.0 / radius + 2.0 * radius / (REACH * REACH)
                        - radius * radius * radius / (3.0 * REACH * REACH * REACH * REACH) - 8.0 / (3.0 * REACH));
                if (0.5 * (vx * (double) vx + vy * (double) vy) >= potential) continue;
                natural = i; naturalClosest = r2;
            }
        }
        if (natural != naturalCandidate) { naturalCandidate = natural; naturalTime = 0.0; }
        else if (natural >= 0) naturalTime += STEP;
        bound = -1;
        double closest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < bodiesX.length; i++) {
            if (!visible[i] && i != target) continue;
            if (target >= 0 && i != target) continue;
            if (target < 0 && (previous == SUN || previous >= 0 && i != previous)) continue;
            double dx = bodiesX[i] - x, dy = bodiesY[i] - y, r2 = dx * dx + dy * dy;
            if (r2 >= closest || (i != previous && r2 >= 160.0 * 160.0)) continue;
            double smoothing = i == target ? targetSoftening : SOFTENING;
            double radius = Math.sqrt(r2 + smoothing * smoothing);
            double potential = i == target ? targetGravity / radius
                    : GRAVITY * Math.max(0.0, 1.0 / radius + 2.0 * radius / (REACH * REACH)
                    - radius * radius * radius / (3.0 * REACH * REACH * REACH * REACH) - 8.0 / (3.0 * REACH));
            double energy = 0.5 * (vx * (double) vx + vy * (double) vy) - potential;
            if (energy < (i == previous ? potential * 0.15 : 0.0)) { closest = r2; bound = i; }
        }
        if (target == Celestial.SUN || target < 0 && (previous < 0 || previous == SUN)) {
            double dx = homeX - x, dy = homeY - y, r2 = dx * dx + dy * dy;
            if (r2 < closest && (previous == SUN || r2 < SUN_CAPTURE_RADIUS * SUN_CAPTURE_RADIUS)) {
                double mu = target == Celestial.SUN ? targetGravity : SUN_MU;
                double smoothing = target == Celestial.SUN ? targetSoftening : SUN_SOFTENING;
                double potential = mu / Math.sqrt(r2 + smoothing * smoothing);
                double energy = 0.5 * (vx * (double) vx + vy * (double) vy) - potential;
                if (energy < (previous == SUN ? potential * 0.15 : 0.0)) bound = SUN;
            }
        }
        if (naturalCandidate >= 0 && naturalTime >= NATURAL_CAPTURE_DELAY) {
            bound = naturalCandidate;
            naturalCandidate = -1; naturalTime = 0.0;
        }
        if (bound == SUN) {
            focusX = homeX; focusY = homeY; focusGravity = target == Celestial.SUN ? targetGravity : SUN_MU;
            focusSoftening = target == Celestial.SUN ? targetSoftening : SUN_SOFTENING;
        } else if (bound >= 0) {
            focusX = bodiesX[bound]; focusY = bodiesY[bound];
            focusGravity = bound == target ? targetGravity : GRAVITY;
            focusSoftening = bound == target ? targetSoftening : SOFTENING;
        }
        remember();
    }

    private void remember() {
        trailX[trailHead] = x; trailY[trailHead] = y;
        trailHead = (trailHead + 1) % HISTORY;
        trailSize = Math.min(HISTORY, trailSize + 1);
    }

    void trail(int stepsBack, float[] point) {
        int back = Math.min(Math.max(0, stepsBack), trailSize - 1);
        int i = (trailHead - 1 - back + HISTORY) % HISTORY;
        point[0] = trailX[i]; point[1] = trailY[i];
    }
}
