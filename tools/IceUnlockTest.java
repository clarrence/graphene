package tv.graphene;

/** The ice unlock's layout: every crack leaves a real star, none leaves the screen, the counts and times are design's, and all is over by 2,600 ms. */
public final class IceUnlockTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static final int[] FIG_AT = {0, 16, 30, 38, 46, 52, 60};      // as GridView.FIG_AT

    public static void main(String[] args) {
        check(IceUnlock.DONE == 2600f && IceUnlock.SPEED == 2.4f && IceUnlock.CROSS_LAG == 110f, "design's numbers have changed");
        check(IceUnlock.fade(0f) == 1f && IceUnlock.fade(IceUnlock.HOLD) == 1f, "it is not whole while it holds");
        check(IceUnlock.fade(2599f) == 0f && IceUnlock.fade(2600f) == 0f && IceUnlock.fade(99999f) == 0f, "something is still drawn at 2,600 ms");
        check(!IceUnlock.ON, "the switch is on: Laurie has not seen it yet");

        int stars = Stars.N, lates = 0, crosses = 0, figures = 0, mostLines = 0, runs = 300, bends = 0, stopped = 0;
        float sharpest = 0f;
        float slowest = 0f;
        for (int seed = 1; seed <= runs; seed++) {
            // A made-up sky: every star somewhere on the screen, a tenth of them too low to see.
            java.util.Random r = new java.util.Random(seed * 7919L);
            float[] x = new float[stars], y = new float[stars], up = new float[stars];
            for (int i = 0; i < stars; i++) { x[i] = 30f + r.nextFloat() * 1860f; y[i] = 30f + r.nextFloat() * 1020f; up[i] = r.nextFloat() < 0.1f ? 0.2f : 1f; }
            IceUnlock ice = new IceUnlock();
            ice.lay(x, y, up, stars, Stars.LINE, FIG_AT, 960f, 540f, seed);
            String at = " (sky " + seed + ")";
            check(ice.impact >= 0 && up[ice.impact] > 0.6f, "no impact star" + at);
            for (int i = 0; i < stars; i++)
                check(up[i] <= 0.6f || Math.hypot(x[i] - 960f, y[i] - 540f) >= Math.hypot(ice.ix - 960f, ice.iy - 540f) - 0.01, "the impact is not the star nearest the comet's birth" + at);

            int[] kinds = new int[4]; int lines = 0;
            for (int i = 0; i < ice.n; i++) {
                int k = ice.kind[i], s = ice.star[i], m = ice.reach[i].length;
                kinds[k]++; lines += m * 3;
                float[] w = ice.white[i];
                check(s >= 0 && up[s] > 0.6f && w[0] == x[s] && w[1] == y[s], "crack " + i + " does not start at a real star" + at);
                check(k != IceUnlock.SPOKE || s == ice.impact, "a spoke does not start at the impact" + at);
                float ex = w[m * 4 - 2], ey = w[m * 4 - 1], cx = ex - w[0], cy = ey - w[1], cl = (float) Math.hypot(cx, cy);
                for (int j = 0; j < m * 4; j += 2) {
                    for (float[] p : new float[][] {w, ice.red[i], ice.blue[i]})
                        check(p[j] >= 0f && p[j] <= 1920f && p[j + 1] >= 0f && p[j + 1] <= 1080f, "crack " + i + " leaves the screen" + at);
                    float aside = Math.abs((w[j] - w[0]) * cy - (w[j + 1] - w[1]) * cx) / cl;
                    if (k == IceUnlock.SPOKE) {      // a spoke bends: each joint lies within 3 px of one of its straight legs
                        aside = 1e9f;
                        for (int q = 0; q < ice.legs; q++) {
                            float dx = w[j] - ice.legX[q], dy = w[j + 1] - ice.legY[q], along = dx * ice.legC[q] + dy * ice.legS[q];
                            if (along >= -0.5f && along <= ice.legL[q] + 0.5f) aside = Math.min(aside, Math.abs(dy * ice.legC[q] - dx * ice.legS[q]));
                        }
                    }
                    check(aside <= 3.01f, "crack " + i + " steps " + aside + " px aside" + at);
                    float fringe = (float) Math.hypot(ice.red[i][j] - w[j], ice.red[i][j + 1] - w[j + 1]);
                    check(fringe >= 1.59f && fringe <= 4.21f, "a fringe sits " + fringe + " px off its line" + at);
                }
                // red faces the impact (a spoke faces neither)
                if (k != IceUnlock.SPOKE) {
                    float mx = (w[0] + ex) / 2f, my = (w[1] + ey) / 2f, rx = (ice.red[i][0] + ice.red[i][m * 4 - 2]) / 2f, ry = (ice.red[i][1] + ice.red[i][m * 4 - 1]) / 2f;
                    check(Math.hypot(rx - ice.ix, ry - ice.iy) <= Math.hypot(mx - ice.ix, my - ice.iy) + 0.5, "the red is on the far side of crack " + i + at);
                }
                check(ice.ends(i) <= IceUnlock.HOLD, "crack " + i + " is still growing at " + ice.ends(i) + " ms" + at);
                slowest = Math.max(slowest, ice.ends(i));
                if (k == IceUnlock.CROSS || k == IceUnlock.LATE_CRACK) {      // it stops on a spoke; the late ones square to it
                    boolean stops = false;
                    for (int q = 0; q < ice.legs && !stops; q++) {
                        float dx = ex - ice.legX[q], dy = ey - ice.legY[q], along = dx * ice.legC[q] + dy * ice.legS[q], off = Math.abs(dy * ice.legC[q] - dx * ice.legS[q]);
                        if (off > 0.05f || along < -0.05f || along > ice.legL[q] + 0.05f) continue;
                        stops = k == IceUnlock.CROSS || Math.abs(cx * ice.legC[q] + cy * ice.legS[q]) / cl < 0.01f;
                        if (stops && k == IceUnlock.LATE_CRACK) check(ice.ends(i) >= (ice.legAt[q] + along) / IceUnlock.SPEED, "a late crack arrives before the spoke it stops on" + at);
                    }
                    check(stops, (k == IceUnlock.CROSS ? "a cross crack does not end on a spoke" : "a late crack does not stop square on a spoke") + at);
                }
                if (k == IceUnlock.CROSS) {
                    boolean lagged = false;
                    for (int q = 0; q < IceUnlock.SPOKES; q++) if (ice.spokeStar[q] == s) lagged = Math.abs(ice.t0[i] - ice.spokeD[q] / IceUnlock.SPEED - 110f) < 0.01f;
                    check(lagged, "a cross crack is not 110 ms behind its spoke" + at);
                }
            }
            check(kinds[IceUnlock.SPOKE] == 9, kinds[IceUnlock.SPOKE] + " spokes" + at);
            // The spokes bend at real stars only, turn at every one, and never cross each other.
            for (int q = 0; q < ice.legs; q++) {
                boolean firstLeg = q == 0 || ice.legSpoke[q - 1] != ice.legSpoke[q];
                check(firstLeg ? ice.legStar[q] == ice.impact : ice.legStar[q] >= 0 && up[ice.legStar[q]] > 0.6f && ice.legX[q] == x[ice.legStar[q]] && ice.legY[q] == y[ice.legStar[q]], "a spoke bends where there is no star" + at);
                if (!firstLeg) {
                    float bend = (float) Math.abs(Math.atan2(ice.legC[q - 1] * ice.legS[q] - ice.legS[q - 1] * ice.legC[q], ice.legC[q - 1] * ice.legC[q] + ice.legS[q - 1] * ice.legS[q]));
                    check(bend >= 0.06f && bend <= 0.75f, "a spoke turns " + bend + " at a star" + at);
                    bends++; if (bend > sharpest) sharpest = bend;
                }
                for (int p = 0; p < q; p++) {
                    if (ice.legSpoke[p] == ice.legSpoke[q]) continue;
                    float ax = ice.legX[p], ay = ice.legY[p], bx = ax + ice.legC[p] * ice.legL[p], by = ay + ice.legS[p] * ice.legL[p];
                    float cx2 = ice.legX[q], cy2 = ice.legY[q], dx2 = cx2 + ice.legC[q] * ice.legL[q], dy2 = cy2 + ice.legS[q] * ice.legL[q];
                    float d1 = (bx - ax) * (cy2 - ay) - (by - ay) * (cx2 - ax), d2 = (bx - ax) * (dy2 - ay) - (by - ay) * (dx2 - ax);
                    float d3 = (dx2 - cx2) * (ay - cy2) - (dy2 - cy2) * (ax - cx2), d4 = (dx2 - cx2) * (by - cy2) - (dy2 - cy2) * (bx - cx2);
                    check(!(d1 * d2 < -1e-3f && d3 * d4 < -1e-3f), "two spokes cross" + at);
                }
            }
            for (int q = 0; q < IceUnlock.SPOKES; q++) if (ice.spokeStops[q]) stopped++;
            check(kinds[IceUnlock.LATE_CRACK] <= 6, "more than 6 late cracks" + at);
            check(kinds[IceUnlock.CROSS] <= 6, "too few gaps between the spokes: a net" + at);
            check(kinds[IceUnlock.FIGURE] > 0, "no figure cracked" + at);
            lates += kinds[IceUnlock.LATE_CRACK]; crosses += kinds[IceUnlock.CROSS]; figures += kinds[IceUnlock.FIGURE]; mostLines = Math.max(mostLines, lines);
        }
        // Real skies: Bristol on 22 Dec 2026 at 18:00, 21:00, 00:00 and 03:00, placed on the star wheel as GridView.wheel places them.
        // Design's cost was "about 320 thin lines"; allow 420.
        Sky sky = new Sky();
        StringBuilder real = new StringBuilder();
        for (int hour = 18; hour <= 27; hour += 3) {
            long ms = 1797962400000L + (hour - 18) * 3600000L;      // 22 Dec 2026 18:00 UTC
            sky.update(ms, 0);
            float[] x = new float[stars], y = new float[stars], up = new float[stars];
            for (int i = 0; i < stars; i++) {
                sky.starPlace(Stars.RA[i], Stars.DEC[i], sky.dayFraction);
                wheel(sky.alt, sky.az); x[i] = wx; y[i] = wy; up[i] = Math.max(0f, Math.min(1f, (sky.alt + 2f) / 8f));
            }
            float l = 1e9f, t = 1e9f, rr = -1e9f, b = -1e9f;      // the horizon's middle, where the comet is born
            for (int i = 0; i < 72; i++) { wheel(0f, i * 5f); l = Math.min(l, wx); rr = Math.max(rr, wx); t = Math.min(t, wy); b = Math.max(b, wy); }
            IceUnlock ice = new IceUnlock();
            ice.lay(x, y, up, stars, Stars.LINE, FIG_AT, (l + rr) / 2f, (t + b) / 2f, ms);
            int lines = 0, figs = 0, late = 0, cross = 0, through = 0, turns = ice.legs - IceUnlock.SPOKES, stop = 0; float last = 0f;
            for (int i = 0; i < ice.n; i++) { lines += ice.reach[i].length * 3; last = Math.max(last, ice.ends(i)); if (ice.kind[i] == IceUnlock.FIGURE) figs++; if (ice.kind[i] == IceUnlock.LATE_CRACK) late++; if (ice.kind[i] == IceUnlock.CROSS) cross++; }
            for (int q = 0; q < IceUnlock.SPOKES; q++) { if (ice.spokeStar[q] >= 0) through++; if (ice.spokeStops[q]) stop++; }
            check(ice.n > 0 && lines <= 420, lines + " lines at the peak at " + hour % 24 + ":00");
            check(last <= IceUnlock.GROWN + 1f, "still growing at " + last + " ms at " + hour % 24 + ":00");
            real.append("\n  " + hour % 24 + ":00  " + lines + " lines, " + through + " spokes through a star (" + turns + " bends, " + stop + " stop at a star), " + cross + " cross, " + late + " late, " + figs + " figure lines, grown by " + Math.round(last) + " ms");
        }
        // no star to be seen: nothing is laid, and nothing breaks
        IceUnlock none = new IceUnlock();
        none.lay(new float[stars], new float[stars], new float[stars], stars, Stars.LINE, FIG_AT, 960f, 540f, 1L);
        check(none.n == 0 && none.impact < 0, "it cracked an empty sky");
        System.out.println("ice unlock: " + runs + " skies; on average " + lates / (float) runs + " late, " + crosses / (float) runs + " cross, " + figures / (float) runs
                + " figure cracks, " + bends / (float) runs + " bends, " + stopped / (float) runs + " spokes stopping at a star; sharpest bend " + Math.round(Math.toDegrees(sharpest)) + " degrees; most lines " + mostLines + "; last crack grown by " + Math.round(slowest) + " ms" + real);
    }
    private static float wx, wy;
    /** GridView.wheel: the Pole Star the hub at (960, 250), 7 px a degree. */
    private static void wheel(float altDeg, float azDeg) {
        double al = Math.toRadians(altDeg), az = Math.toRadians(azDeg), la = Math.toRadians(Sky.LAT);
        double sd = Math.max(-1.0, Math.min(1.0, Math.sin(al) * Math.sin(la) + Math.cos(al) * Math.cos(la) * Math.cos(az)));
        double dec = Math.asin(sd), cd = Math.max(1e-6, Math.cos(dec));
        double hour = Math.atan2(-Math.sin(az) * Math.cos(al) / cd, (Math.sin(al) - Math.sin(la) * sd) / (Math.cos(la) * cd));
        float r = (float) (90.0 - Math.toDegrees(dec)) * 7f;
        wx = 960f + r * (float) Math.sin(hour); wy = 250f + r * (float) Math.cos(hour);
    }
}
