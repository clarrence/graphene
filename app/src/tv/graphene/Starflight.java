package tv.graphene;

/** Lightweight projectile paths for the stargazing flight. */
final class Starflight {
    static final long FULL_CHARGE_MS = 2600L;
    private static final float BASE_RANGE = 120f, CHARGED_RANGE = 820f;
    static final float TURN_SPEED = 1.3f, CAPTURE_RADIUS = 150f;
    static final long ORBIT_PERIOD_MS = 9000L;

    private Starflight() { }

    static float charge(long heldMs) {
        return clamp(heldMs / (float) FULL_CHARGE_MS);
    }

    static float range(long heldMs) {
        float p = charge(heldMs);
        return BASE_RANGE + CHARGED_RANGE * p * p;
    }

    static long duration(float distance) {
        return Math.max(2200L, Math.min(5200L, 1800L + Math.round(distance * 2.4f)));
    }

    static void endpoint(float x, float y, float dx, float dy, float distance, float[] out) {
        float length = (float) Math.hypot(dx, dy);
        if (length < 0.001f) { dx = 0f; dy = -1f; length = 1f; }
        out[0] = x + dx / length * distance;
        out[1] = y + dy / length * distance;
    }

    static int turnDirection(float x, float y, int dx, int dy) {
        float tangent = -y * dx + x * dy;
        if (Math.abs(tangent) > 0.001f) return tangent > 0f ? 1 : -1;
        return dx != 0 ? dx : -dy;
    }

    static void turn(float[] direction, int sign, long elapsedMs) {
        if (sign == 0 || elapsedMs <= 0L) return;
        double angle = sign * TURN_SPEED * elapsedMs / 1000.0;
        float x = direction[0], y = direction[1];
        direction[0] = (float) (x * Math.cos(angle) - y * Math.sin(angle));
        direction[1] = (float) (x * Math.sin(angle) + y * Math.cos(angle));
    }

    static boolean turnToward(float[] direction, float dx, float dy, long elapsedMs, float speed) {
        double distance = Math.hypot(dx, dy);
        if (distance < 1.0 || elapsedMs <= 0L || speed <= 0f) return false;
        double current = Math.atan2(direction[1], direction[0]);
        double target = Math.atan2(dy, dx);
        double difference = Math.atan2(Math.sin(target - current), Math.cos(target - current));
        double maximum = speed * Math.min(elapsedMs, 50L) / 1000.0;
        if (Math.abs(difference) <= maximum + 0.001) {
            direction[0] = (float) (dx / distance);
            direction[1] = (float) (dy / distance);
            return false;
        }
        double angle = Math.copySign(maximum, difference);
        float x = direction[0], y = direction[1];
        direction[0] = (float) (x * Math.cos(angle) - y * Math.sin(angle));
        direction[1] = (float) (x * Math.sin(angle) + y * Math.cos(angle));
        return true;
    }

    static void orbit(float cx, float cy, float radius, double start, int direction, long elapsedMs, float[] out) {
        double angle = start + direction * 2.0 * Math.PI * (Math.max(0L, elapsedMs) % ORBIT_PERIOD_MS) / ORBIT_PERIOD_MS;
        out[0] = cx + radius * (float) Math.cos(angle);
        out[1] = cy + radius * (float) Math.sin(angle);
    }

    static int capturePath(float sx, float sy, float ex, float ey, float swing, float arc,
                           float[] xs, float[] ys, boolean[] visible, int exclude) {
        return capturePath(sx, sy, ex, ey, swing, arc, xs, ys, visible, exclude, null);
    }

    static int capturePath(float sx, float sy, float ex, float ey, float swing, float arc,
                           float[] xs, float[] ys, boolean[] visible, int exclude, float[] captureAt) {
        float[] pathX = new float[29], pathY = new float[29], p = new float[2];
        for (int sample = 4; sample <= 32; sample++) {
            point(sx, sy, ex, ey, swing, arc, sample / 32f, p);
            pathX[sample - 4] = p[0]; pathY[sample - 4] = p[1];
        }
        return captureSamples(sx, sy, pathX, pathY, xs, ys, visible, exclude, captureAt);
    }

    static int captureSamples(float sx, float sy, float[] pathX, float[] pathY,
                              float[] xs, float[] ys, boolean[] visible, int exclude, float[] captureAt) {
        if (xs.length != visible.length || ys.length != visible.length) {
            throw new IllegalArgumentException("body positions and visibility must have the same length");
        }
        if (pathX.length != 29 || pathY.length != 29) throw new IllegalArgumentException("expected 29 flight samples");
        int best = -1;
        float nearest = CAPTURE_RADIUS * CAPTURE_RADIUS;
        float[] closest = new float[visible.length];
        float[] progress = new float[visible.length];
        float[] entry = new float[visible.length];
        java.util.Arrays.fill(closest, Float.POSITIVE_INFINITY);
        java.util.Arrays.fill(entry, Float.POSITIVE_INFINITY);
        for (int sample = 4; sample <= 32; sample++) {
            for (int i = 0; i < visible.length; i++) {
                if (!visible[i] || i == exclude) continue;
                float dx = xs[i] - pathX[sample - 4], dy = ys[i] - pathY[sample - 4], distance = dx * dx + dy * dy;
                if (distance <= CAPTURE_RADIUS * CAPTURE_RADIUS && entry[i] == Float.POSITIVE_INFINITY) entry[i] = sample / 32f;
                if (distance < closest[i]) { closest[i] = distance; progress[i] = sample / 32f; }
            }
        }
        for (int i = 0; i < visible.length; i++) {
            if (!visible[i] || i == exclude) continue;
            float initial = (float) Math.hypot(xs[i] - sx, ys[i] - sy);
            float approach = Math.max(0f, initial - 12f);
            if (closest[i] < approach * approach && closest[i] <= nearest) {
                if (best < 0 || closest[i] < nearest) {
                    nearest = closest[i];
                    best = i;
                }
            }
        }
        if (best >= 0 && captureAt != null) { captureAt[0] = progress[best]; captureAt[1] = entry[best]; }
        return best;
    }

    static void captureCurve(float sx, float sy, float gx, float gy, float tx, float ty,
                             float swing, float arc, float captureAt, float entryAt, float progress,
                             float radius, double angle, int direction, float durationMs, float[] out) {
        float t = clamp(progress), hit = Math.max(0.001f, clamp(captureAt));
        float begin = Math.min(clamp(entryAt), hit * 0.9f), start = begin / hit;
        if (t <= start) { point(sx, sy, gx, gy, swing, arc, t * hit, out); return; }
        point(sx, sy, gx, gy, swing, arc, begin, out);
        float x0 = out[0], y0 = out[1];
        float lo = Math.max(0f, begin - 0.001f), hi = Math.min(hit, begin + 0.001f);
        point(sx, sy, gx, gy, swing, arc, lo, out);
        float xl = out[0], yl = out[1];
        point(sx, sy, gx, gy, swing, arc, hi, out);
        float v0x = (out[0] - xl) * (hit - begin) / (hi - lo);
        float v0y = (out[1] - yl) * (hit - begin) / (hi - lo);
        float speed = (float) (direction * radius * 2.0 * Math.PI * durationMs * (1f - start) / ORBIT_PERIOD_MS);
        float v1x = -(float) Math.sin(angle) * speed, v1y = (float) Math.cos(angle) * speed;
        float q = (t - start) / (1f - start), q2 = q * q, q3 = q2 * q;
        float h00 = 2f * q3 - 3f * q2 + 1f, h10 = q3 - 2f * q2 + q;
        float h01 = -2f * q3 + 3f * q2, h11 = q3 - q2;
        out[0] = h00 * x0 + h10 * v0x + h01 * tx + h11 * v1x;
        out[1] = h00 * y0 + h10 * v0y + h01 * ty + h11 * v1y;
    }

    static void point(float sx, float sy, float ex, float ey, float swing, float arc, float progress, float[] out) {
        point(sx, sy, ex, ey, swing, arc, progress, false, out);
    }

    static void point(float sx, float sy, float ex, float ey, float swing, float arc, float progress, boolean captured, float[] out) {
        float t = clamp(progress), u = t * t * (3f - 2f * t);
        float bow = (float) Math.sin(Math.PI * u);
        float dx = ex - sx, dy = ey - sy, length = (float) Math.hypot(dx, dy);
        float px = length < 0.001f ? 1f : -dy / length;
        float py = length < 0.001f ? 0f : dx / length;
        out[0] = sx + dx * u + px * swing * bow;
        out[1] = sy + dy * u + py * swing * bow - arc * bow;
        if (captured) {
            float approach = clamp((u - 0.48f) / 0.52f);
            float orbit = 4f * approach * (1f - approach) * Math.min(42f, length * 0.1f);
            double angle = Math.PI * 1.5 * approach;
            out[0] += orbit * (float) Math.cos(angle);
            out[1] += orbit * (float) Math.sin(angle);
        }
    }

    static float depth(float progress) {
        return 1f + 1.4f * (float) Math.sin(Math.PI * clamp(progress));
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
