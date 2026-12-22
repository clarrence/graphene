package tv.graphene;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/**
 * The ice unlock, slice 1 (design's stargazing.md, "Glass and ice: the unlock"; Laurie, 21 Dec 2026: "the cracks in the screen
 * are in fact the constellations ... icicles ... frozen and beauty"). OFF until Laurie has seen specs/qa-ice-unlock/.
 *
 * On OK into stargazing the sky cracks like ice from one real star, the one nearest where the comet is born. 9 spokes run
 * out at 2.4 px a millisecond, each inside its own ninth of the circle. A spoke goes from real star to real star (three at
 * most) and turns at each one; about four in ten stop at a star, the rest run on to the edge (Laurie, 22 Dec 2026: "Bend
 * the spokes"; dead straight they read as a spider's web). Cross cracks leave a spoke's first star 110 ms behind the spoke
 * and stop on the next spoke; six at most, so it is never a net of triangles. 6 late cracks leave other stars and stop square
 * on a spoke. The constellation figures on screen (five at most) are the boldest cracks, breaking as the front reaches them.
 * Each line has a pale fringe: red on the side facing the impact, blue on the far side. All of it stays inside the horizon
 * circle, fades from 1,900 ms, and nothing is drawn from 2,600 ms.
 *
 * Laid out once, on the first frame after OK, in the star wheel's own coordinates (tools/IceUnlockTest.java); drawn inside
 * the camera's push, so every crack stays on its star. A grown crack is three drawLines calls. No fills but one small disc.
 */
final class IceUnlock {
    static final boolean ON = false;
    /** Design: once per session. Here a session is the app's life in memory. */
    static final boolean ONCE = true;

    static final float SPEED = 2.4f, CROSS_LAG = 110f, GROWN = 1500f, HOLD = 1900f, DONE = 2600f;
    static final int SPOKES = 9, LATE = 6, FIGURES = 5, MAX = 96, HOPS = 3, LEGS = SPOKES * (HOPS + 1);
    static final int SPOKE = 0, CROSS = 1, LATE_CRACK = 2, FIGURE = 3;
    static final float W = 1920f, H = 1080f, EDGE = 8f, JOG = 3f, STEP = 140f;
    // Fringe: further off and stronger than the first try (1.6 px off at 100 of 255 could not be seen from the sofa), still one thin line a side.
    private static final float[] OFF = {3f, 2.4f, 2.4f, 4.2f}, WIDE = {1.5f, 1.3f, 1.3f, 3f}, LIT = {170f, 150f, 150f, 240f};      // thin spokes: at 2 px and brighter they lead, and the figures should
    private static final float FRINGE_WIDE = 1.6f, FRINGE_LIT = 175f;
    private static final int RED = 0xFFFF7068, BLUE = 0xFF8CB0FF, WHITE = 0xFFF4F7FF;
    private static final float TAU = 6.2831853f;

    // The cracks. Each: its pieces as x0, y0, x1, y1 (and the same moved aside for the two fringes), how far along each piece
    // ends, when it starts, how long it is, how fast it grows, what kind it is and which star it leaves.
    int n, impact = -1;
    float ix, iy;
    final float[][] white = new float[MAX][], red = new float[MAX][], blue = new float[MAX][], reach = new float[MAX][];
    final float[] t0 = new float[MAX], len = new float[MAX], pace = new float[MAX];      // pace: px a millisecond; 2.4 but for a figure too big to finish in time
    final int[] kind = new int[MAX], star = new int[MAX];
    // The spokes as straight legs from star to star, for the cracks that stop on them. legAt: how far along its spoke a leg starts.
    int legs;
    final float[] legX = new float[LEGS], legY = new float[LEGS], legC = new float[LEGS], legS = new float[LEGS], legL = new float[LEGS], legAt = new float[LEGS];
    final int[] legSpoke = new int[LEGS], legStar = new int[LEGS];
    final float[] spokeD = new float[SPOKES], spokeLen = new float[SPOKES];      // to its first star (-1: none), and its whole length
    final int[] spokeStar = new int[SPOKES];
    final boolean[] spokeStops = new boolean[SPOKES];

    /** How strongly it shows at t ms after OK: 1, then away between HOLD and DONE. 0 from DONE on. */
    static float fade(float t) {
        if (t < 0f || t >= DONE) return 0f;
        float u = Math.max(0f, Math.min(1f, (t - HOLD) / (DONE - HOLD - 40f)));
        return 1f - u * u * (3f - 2f * u);
    }
    /** When crack i has finished growing, ms after OK. */
    float ends(int i) { return t0[i] + len[i] / pace[i]; }

    private static float turn(float a) { return a - TAU * Math.round(a / TAU); }
    /** How far from (x, y) to the screen's edge, going the way (c, s). */
    private static float toEdge(float x, float y, float c, float s) {
        float lx = c > 1e-6f ? (W - EDGE - x) / c : c < -1e-6f ? (EDGE - x) / c : Float.MAX_VALUE;
        float ly = s > 1e-6f ? (H - EDGE - y) / s : s < -1e-6f ? (EDGE - y) / s : Float.MAX_VALUE;
        return Math.max(0f, Math.min(lx, ly));
    }

    /**
     * Work the whole break out, once. x, y: every star on the star wheel; up: how far above the horizon's haze (over 0.6 is
     * a star you can see); line, figAt: the joined shapes as pairs of stars, and where each shape starts in that list;
     * ox, oy: where the comet is born.
     */
    void lay(float[] x, float[] y, float[] up, int stars, int[] line, int[] figAt, float ox, float oy, long seed) {
        n = 0; legs = 0; impact = -1;
        java.util.Random r = new java.util.Random(seed);
        boolean[] ok = new boolean[stars], used = new boolean[stars];
        float best = Float.MAX_VALUE;
        for (int i = 0; i < stars; i++) {
            ok[i] = up[i] > 0.6f && x[i] > EDGE + 12f && x[i] < W - EDGE - 12f && y[i] > EDGE + 12f && y[i] < H - EDGE - 12f;
            float d = (x[i] - ox) * (x[i] - ox) + (y[i] - oy) * (y[i] - oy);
            if (ok[i] && d < best) { best = d; impact = i; }
        }
        if (impact < 0) return;
        ix = x[impact]; iy = y[impact]; used[impact] = true;

        // 1. Nine spokes, one to each ninth of the circle. Each keeps inside its own ninth, so no two ever cross. It goes to a
        // real star within 14 degrees of its way, then on from star to star, turning at each; then it stops there or runs to the edge.
        float a0 = r.nextFloat() * TAU;
        float[] wx = new float[HOPS + 2], wy = new float[HOPS + 2]; int[] ws = new int[HOPS + 2];
        for (int i = 0; i < SPOKES; i++) {
            float centre = a0 + i * TAU / SPOKES, heading = centre + (r.nextFloat() - 0.5f) * 0.28f, out = 0f;
            int c = 1, cur = -1;
            wx[0] = ix; wy[0] = iy; ws[0] = impact;
            spokeStar[i] = -1; spokeD[i] = -1f;
            for (int hop = 0; hop < HOPS; hop++) {
                float fx = wx[c - 1], fy = wy[c - 1], score = Float.MAX_VALUE, want = hop == 0 ? 320f : 260f, to = 0f;
                int pick = -1;
                for (int s = 0; s < stars; s++) {
                    if (!ok[s] || used[s]) continue;
                    float dx = x[s] - fx, dy = y[s] - fy, d = (float) Math.hypot(dx, dy), a = (float) Math.atan2(dy, dx);
                    float place = Math.abs(turn((float) Math.atan2(y[s] - iy, x[s] - ix) - centre)), far = (float) Math.hypot(x[s] - ix, y[s] - iy);
                    if (hop == 0) { if (d < 90f || place > 0.24f) continue; }
                    else {
                        float bend = Math.abs(turn(a - heading));
                        if (d < 120f || d > 450f || place > 0.3f || far < out + 50f || bend < 0.07f || bend > 0.6f) continue;
                    }
                    if (Math.abs(d - want) >= score) continue;      // nearest to a ring 320 px out, so the cross cracks make a broken ring
                    score = Math.abs(d - want); pick = s; to = a;
                }
                if (pick < 0) break;
                used[pick] = true; cur = pick; heading = to;
                wx[c] = x[pick]; wy[c] = y[pick]; ws[c] = pick; c++;
                out = (float) Math.hypot(x[pick] - ix, y[pick] - iy);
                if (hop == 0) { spokeStar[i] = pick; spokeD[i] = out; }
            }
            spokeStops[i] = cur >= 0 && r.nextFloat() < 0.4f;
            if (!spokeStops[i]) {      // on to the edge: from a star it turns a little off the straight way out, either side, never out of its ninth
                if (cur >= 0) {
                    float straight = (float) Math.atan2(wy[c - 1] - iy, wx[c - 1] - ix), side = r.nextBoolean() ? 1f : -1f, by = 0.1f + 0.15f * r.nextFloat();
                    float one = centre + Math.max(-0.32f, Math.min(0.32f, turn(straight + side * by - centre)));
                    float other = centre + Math.max(-0.32f, Math.min(0.32f, turn(straight - side * by - centre)));
                    float t1 = Math.abs(turn(one - heading)), t2 = Math.abs(turn(other - heading));
                    if (t1 >= 0.07f && t1 <= 0.7f) heading = one;
                    else if (t2 >= 0.07f && t2 <= 0.7f) heading = other;
                    else spokeStops[i] = true;      // no way on that turns a little and not too sharply (40 degrees at most): it stops at the star
                }
            }
            if (!spokeStops[i]) {
                float co = (float) Math.cos(heading), si = (float) Math.sin(heading), l = toEdge(wx[c - 1], wy[c - 1], co, si);
                wx[c] = wx[c - 1] + co * l; wy[c] = wy[c - 1] + si * l; ws[c] = -1; c++;
            }
            float run = 0f;
            for (int k = 0; k + 1 < c; k++) {
                float dx = wx[k + 1] - wx[k], dy = wy[k + 1] - wy[k], l = (float) Math.hypot(dx, dy);
                if (l < 1f) continue;
                legX[legs] = wx[k]; legY[legs] = wy[k]; legC[legs] = dx / l; legS[legs] = dy / l; legL[legs] = l; legAt[legs] = run;
                legSpoke[legs] = i; legStar[legs] = ws[k]; legs++;
                run += l;
            }
            spokeLen[i] = run;
            add(SPOKE, impact, wx, wy, c, 0f, r);
        }

        // 2. Cross cracks: from a spoke's first star, straight to the next spoke, 110 ms after the spoke reached the star. Six at most, so three gaps at least.
        float[] px = new float[2], py = new float[2];
        for (int i = 0, made = 0; i < SPOKES && made < 6; i++) {
            int j = (i + 1) % SPOKES, st = spokeStar[i];
            if (st < 0 || spokeLen[j] < 100f || r.nextFloat() > 0.65f) continue;
            float at = Math.max(60f, Math.min(spokeLen[j] - 20f, spokeD[i] * (0.85f + 0.3f * r.nextFloat())));
            for (int k = 0; k < legs; k++) {
                if (legSpoke[k] != j || at < legAt[k] || at > legAt[k] + legL[k]) continue;
                px[0] = x[st]; py[0] = y[st]; px[1] = legX[k] + legC[k] * (at - legAt[k]); py[1] = legY[k] + legS[k] * (at - legAt[k]);
                add(CROSS, st, px, py, 2, spokeD[i] / SPEED + CROSS_LAG, r);
                made++;
                break;
            }
        }

        // 3. Late cracks: from a star no crack has used, by the shortest way to the nearest piece of any spoke, so it meets it square (a T).
        int[] from = new int[stars]; float[] footX = new float[stars], footY = new float[stars], footAt = new float[stars]; int found = 0;
        for (int s = 0; s < stars; s++) {
            if (!ok[s] || used[s]) continue;
            float near = Float.MAX_VALUE, along = 0f; int on = -1;
            for (int k = 0; k < legs; k++) {
                float dx = x[s] - legX[k], dy = y[s] - legY[k], p = dx * legC[k] + dy * legS[k];
                float d = p < 0f ? (float) Math.hypot(dx, dy) : p > legL[k] ? (float) Math.hypot(dx - legC[k] * legL[k], dy - legS[k] * legL[k]) : Math.abs(dy * legC[k] - dx * legS[k]);
                if (d < near) { near = d; on = k; along = p; }
            }
            if (on < 0 || along < 30f || along > legL[on] - 20f || near < 70f || near > 420f) continue;
            from[found] = s; footX[found] = legX[on] + legC[on] * along; footY[found] = legY[on] + legS[on] * along; footAt[found] = legAt[on] + along; found++;
        }
        for (int k = 0, taken = 0; k < found && taken < LATE; k++) {
            int q = k + r.nextInt(found - k);      // any of them, in no order
            int s = from[q]; float fx = footX[q], fy = footY[q], fa = footAt[q];
            from[q] = from[k]; footX[q] = footX[k]; footY[q] = footY[k]; footAt[q] = footAt[k];
            from[k] = s; footX[k] = fx; footY[k] = fy; footAt[k] = fa;
            boolean crowded = false;
            for (int e = 0; e < k && !crowded; e++) crowded = from[e] >= 0 && Math.hypot(fx - footX[e], fy - footY[e]) < 90.0;
            if (crowded) { from[k] = -1; continue; }
            float way = (float) Math.hypot(fx - x[s], fy - y[s]);
            px[0] = x[s]; py[0] = y[s]; px[1] = fx; py[1] = fy;
            add(LATE_CRACK, s, px, py, 2, Math.max(380f + 70f * taken, fa / SPEED + 60f - way / SPEED), r);      // it arrives after the spoke has passed
            taken++;
        }

        // 4. The figures, boldest: the five with the most lines on screen. Each breaks outward from its star nearest the impact,
        // starting when a front running at the cracks' speed would reach that star.
        int figs = figAt.length - 1; int[] count = new int[figs];
        for (int f = 0; f < figs; f++) for (int k = figAt[f]; k < figAt[f + 1]; k += 2) if (ok[line[k]] && ok[line[k + 1]]) count[f]++;
        float[] arrive = new float[stars];
        for (int pass = 0; pass < FIGURES && pass < figs; pass++) {
            int f = -1;
            for (int q = 0; q < figs; q++) if (count[q] > 0 && (f < 0 || count[q] > count[f])) f = q;
            if (f < 0) break;
            count[f] = 0;
            java.util.Arrays.fill(arrive, Float.MAX_VALUE);
            int first = -1; float nearest = Float.MAX_VALUE;
            for (int k = figAt[f]; k < figAt[f + 1]; k += 2) {
                if (!ok[line[k]] || !ok[line[k + 1]]) continue;
                for (int e = 0; e < 2; e++) { int s = line[k + e]; float d = (float) Math.hypot(x[s] - ix, y[s] - iy); if (d < nearest) { nearest = d; first = s; } }
            }
            arrive[first] = nearest / SPEED;
            for (boolean more = true; more; ) {
                more = false;
                for (int k = figAt[f]; k < figAt[f + 1]; k += 2) {
                    int a = line[k], b = line[k + 1];
                    if (!ok[a] || !ok[b]) continue;
                    float took = (float) Math.hypot(x[a] - x[b], y[a] - y[b]) / SPEED;
                    if (arrive[a] < Float.MAX_VALUE && arrive[a] + took < arrive[b] - 0.01f) { arrive[b] = arrive[a] + took; more = true; }
                    if (arrive[b] < Float.MAX_VALUE && arrive[b] + took < arrive[a] - 0.01f) { arrive[a] = arrive[b] + took; more = true; }
                }
            }
            // A figure that would still be breaking at 1,500 ms breaks faster, so everything stands still before the fade.
            float began = arrive[first], last = began;
            for (int k = figAt[f]; k < figAt[f + 1]; k += 2) {
                int a = line[k], b = line[k + 1];
                if (ok[a] && ok[b] && (arrive[a] < Float.MAX_VALUE || arrive[b] < Float.MAX_VALUE))
                    last = Math.max(last, Math.min(arrive[a], arrive[b]) + (float) Math.hypot(x[a] - x[b], y[a] - y[b]) / SPEED);
            }
            float hurry = last > GROWN ? Math.max(0.05f, (GROWN - began) / (last - began)) : 1f;
            for (int k = figAt[f]; k < figAt[f + 1]; k += 2) {
                int a = line[k], b = line[k + 1];
                if (!ok[a] || !ok[b] || arrive[a] == Float.MAX_VALUE && arrive[b] == Float.MAX_VALUE) continue;
                if (arrive[b] < arrive[a]) { int q = a; a = b; b = q; }
                px[0] = x[a]; py[0] = y[a]; px[1] = x[b]; py[1] = y[b];
                int was = n;
                add(FIGURE, a, px, py, 2, began + (arrive[a] - began) * hurry, r);
                if (n > was) pace[was] = SPEED / hurry;
            }
        }
    }

    /** One crack through these places (c of them), each stretch in pieces of about 140 px with every joint between places up to 3 px aside. The places themselves are exact. */
    private void add(int k, int st, float[] wx, float[] wy, int c, float start, java.util.Random r) {
        if (n >= MAX) return;
        int m = 0;
        for (int q = 0; q + 1 < c; q++) m += Math.max(1, Math.round((float) Math.hypot(wx[q + 1] - wx[q], wy[q + 1] - wy[q]) / STEP));
        float whole = (float) Math.hypot(wx[c - 1] - wx[0], wy[c - 1] - wy[0]);
        if (whole < 1f) return;
        float[] vx = new float[m + 1], vy = new float[m + 1];
        int v = 0;
        vx[0] = wx[0]; vy[0] = wy[0];
        for (int q = 0; q + 1 < c; q++) {
            float dx = wx[q + 1] - wx[q], dy = wy[q + 1] - wy[q], length = Math.max(0.001f, (float) Math.hypot(dx, dy));
            int pieces = Math.max(1, Math.round(length / STEP));
            float ux = dx / length, uy = dy / length;
            for (int j = 1; j < pieces; j++) {
                float along = length * j / pieces + (r.nextFloat() - 0.5f) * 0.4f * length / pieces, side = (r.nextFloat() * 2f - 1f) * JOG;
                v++; vx[v] = wx[q] + ux * along - uy * side; vy[v] = wy[q] + uy * along + ux * side;
            }
            v++; vx[v] = wx[q + 1]; vy[v] = wy[q + 1];
        }
        // Which side faces the impact: red goes there, blue the other way. A spoke faces neither, so it keeps one side throughout.
        float nx0 = -(wy[c - 1] - wy[0]) / whole, ny0 = (wx[c - 1] - wx[0]) / whole;
        float toward = nx0 * ((wx[0] + wx[c - 1]) / 2f - ix) + ny0 * ((wy[0] + wy[c - 1]) / 2f - iy) > 0f ? -1f : 1f, off = OFF[k], run = 0f;
        float[] w = white[n] = new float[m * 4], rd = red[n] = new float[m * 4], bl = blue[n] = new float[m * 4], far = reach[n] = new float[m];
        for (int j = 0; j < m; j++) {
            float sx = vx[j + 1] - vx[j], sy = vy[j + 1] - vy[j], sl = Math.max(0.001f, (float) Math.hypot(sx, sy));
            float nx = -sy / sl * toward * off, ny = sx / sl * toward * off;
            int o = j * 4;
            w[o] = vx[j]; w[o + 1] = vy[j]; w[o + 2] = vx[j + 1]; w[o + 3] = vy[j + 1];
            rd[o] = w[o] + nx; rd[o + 1] = w[o + 1] + ny; rd[o + 2] = w[o + 2] + nx; rd[o + 3] = w[o + 3] + ny;
            bl[o] = w[o] - nx; bl[o + 1] = w[o + 1] - ny; bl[o + 2] = w[o + 2] - nx; bl[o + 3] = w[o + 3] - ny;
            run += sl; far[j] = run;
        }
        kind[n] = k; star[n] = st; t0[n] = start; len[n] = run; pace[n] = SPEED; n++;
    }

    // ---- drawing: the only part that needs the telly ----
    private static IceUnlock one;
    private static boolean shown;
    private long laid;
    private Paint ink;      // made on the first drawing, so the layout can be tested off the telly

    /**
     * GridView's one call, each frame of stargazing, inside the sky's camera. stamp: when OK was pressed (a new one lays a new
     * break); t: ms since then; within: the horizon's circle, which no crack leaves (Laurie's rule for the shape lines,
     * 19 Dec 2026); scale: the camera's, so lines keep their width. True while it still wants frames.
     */
    static boolean show(Canvas g, long stamp, float t, float[] x, float[] y, float[] up, int[] figAt, float ox, float oy, Path within, float scale) {
        if (one == null) one = new IceUnlock();
        IceUnlock o = one;
        if (stamp != o.laid) {
            o.laid = stamp; o.n = 0;
            if (t < 400f && !(ONCE && shown)) { o.lay(x, y, up, Stars.N, Stars.LINE, figAt, ox, oy, stamp); shown = true; }
        }
        float a = fade(t);
        if (o.n == 0 || a <= 0f) return false;
        float thin = 1f / Math.max(0.5f, scale);
        if (o.ink == null) o.ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        int clip = g.save();
        g.clipPath(within);
        o.ink.setStyle(Paint.Style.STROKE);
        o.pass(g, t, o.red, RED, FRINGE_LIT * a, thin, false);
        o.pass(g, t, o.blue, BLUE, FRINGE_LIT * a, thin, false);
        o.pass(g, t, o.white, WHITE, a, thin, true);
        // the one point of light: bright and a little big on the impact, a plain point after
        float pop = 1f - Math.min(1f, t / 320f);
        o.ink.setStyle(Paint.Style.FILL); o.ink.setColor(WHITE); o.ink.setAlpha(Math.round(255f * a));
        g.drawCircle(o.ix, o.iy, (3.5f + 6f * pop * pop) * thin, o.ink);
        g.restoreToCount(clip);
        return true;
    }

    /** Every crack as far as it has grown, in one colour. bold: the white line itself, each kind at its own width; else a thin fringe. */
    private void pass(Canvas g, float t, float[][] lines, int colour, float alpha, float thin, boolean bold) {
        ink.setColor(colour);
        if (!bold) { ink.setStrokeWidth(FRINGE_WIDE * thin); ink.setAlpha(Math.round(alpha)); }
        for (int i = 0; i < n; i++) {
            float grown = (t - t0[i]) * pace[i];
            if (grown <= 0f) continue;
            if (bold) { ink.setStrokeWidth(WIDE[kind[i]] * thin); ink.setAlpha(Math.round(LIT[kind[i]] * alpha)); }
            float[] p = lines[i], far = reach[i];
            if (grown >= len[i]) { g.drawLines(p, ink); continue; }
            int j = 0;
            while (far[j] < grown) j++;
            if (j > 0) g.drawLines(p, 0, j * 4, ink);
            float before = j > 0 ? far[j - 1] : 0f, f = (grown - before) / (far[j] - before);
            int o = j * 4;
            g.drawLine(p[o], p[o + 1], p[o] + (p[o + 2] - p[o]) * f, p[o + 1] + (p[o + 3] - p[o + 1]) * f, ink);
        }
    }
}
