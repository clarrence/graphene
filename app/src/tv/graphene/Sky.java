package tv.graphene;

/**
 * Where the sun and moon really are, worked out from the clock and one place on Earth.
 * Plain arithmetic, no network, no lookups. Good to a few minutes, which is plenty for a telly.
 */
final class Sky {
    // The sofa. City-level only. Change these two numbers if the stick moves house.
    static final double LAT = 51.45, LON = -2.59;

    float sunHeight;      // degrees above the horizon; negative means below it
    float dayFraction;    // 0 at local midnight, 0.5 at midday, 1 at the next midnight
    float riseFraction, setFraction;   // the same scale, for sunrise and sunset
    float moonLit;        // 0 new, 1 full
    float moonAge;        // days since the new moon, 0 to 29.53
    boolean moonWaxing;   // true while it is growing
    float moonHeight;     // degrees above the horizon, roughly (see moonAt)
    static final double TILT = Math.toRadians(23.44);   // midsummer; midwinter is its negative
    double tiltNow;       // how far the Earth leans the sofa towards the sun today
    double noonF;         // solar noon, as a fraction of the day
    private double nowDays;   // now, in days since 1 Jan 1970 (UTC)

    /*
     * The year's two turns and the next full moon (17 Dec 2026). Jean Meeus's formulas, the main terms only: checked on the Mac against the
     * almanac's times for 2024 to 2030 (tools/TurnTest.java). Days since 1 Jan 1970, UTC.
     */
    static double turn(int year, boolean winter) {
        double y = (year - 2000) / 1000.0, j = winter ? 2451900.05952 + 365242.74049 * y - 0.06223 * y * y : 2451716.56767 + 365241.62603 * y + 0.00325 * y * y;
        double t = (j - 2451545.0) / 36525.0, w = Math.toRadians(35999.373 * t - 2.47), s = 0;
        for (int i = 0; i < TURN.length; i += 3) s += TURN[i] * Math.cos(Math.toRadians(TURN[i + 1] + TURN[i + 2] * t));
        return j + 0.00001 * s / (1 + 0.0334 * Math.cos(w) + 0.0007 * Math.cos(2 * w)) - 2440587.5 - 0.0008;
    }
    private static final double[] TURN = {485, 324.96, 1934.136, 203, 337.23, 32964.467, 199, 342.08, 20.186, 182, 27.85, 445267.112, 156, 73.14, 45036.886, 136, 171.52, 22518.443,
            77, 222.54, 65928.934, 74, 296.72, 3034.906, 70, 243.58, 9037.513, 58, 119.81, 33718.147, 52, 297.17, 150.678, 50, 21.02, 2281.226};
    static double nextFull(double from) {
        for (double k = Math.floor((from - 10962.6) / 29.530588861) - 0.5; ; k++) {
            double m = Math.toRadians(2.5534 + 29.1053567 * k), n = Math.toRadians(201.5643 + 385.81693528 * k), q = Math.toRadians(160.7108 + 390.67050284 * k);
            double at = 2451550.09766 + 29.530588861 * k - 0.40614 * Math.sin(n) + 0.17302 * Math.sin(m) + 0.01614 * Math.sin(2 * n) + 0.01043 * Math.sin(2 * q)
                    + 0.00734 * Math.sin(n - m) - 0.00515 * Math.sin(n + m) + 0.00209 * Math.sin(2 * m) - 2440587.5 - 0.0008;
            if (at > from) return at;
        }
    }
    /** How long the sun is up, in minutes, for a lean of the Earth. */
    static double upFor(double lean) {
        double lat = Math.toRadians(LAT), c = (Math.sin(Math.toRadians(-0.833)) - Math.sin(lat) * Math.sin(lean)) / (Math.cos(lat) * Math.cos(lean));
        return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, c)))) * 8;
    }

    /** The sun's height in degrees at a time of day (0 to 1), for a given lean of the Earth. */
    float sunAt(float f, double tilt) {
        double lat = Math.toRadians(LAT);
        return (float) Math.toDegrees(Math.asin(Math.sin(lat) * Math.sin(tilt)
                + Math.cos(lat) * Math.cos(tilt) * Math.cos(2 * Math.PI * (f - noonF))));
    }

    /*
     * Other days (15 Dec 2026): the big sky runs from two weeks back to a week ahead, so each day has its own lean of
     * the Earth, its own midday, sunrise and sunset. Day 0 is today; a moment is counted in days from today's midnight.
     */
    private static final int BACK = 15, DAYS = 25;
    private final float[] dTilt = new float[DAYS], dNoon = new float[DAYS], dRise = new float[DAYS], dSet = new float[DAYS];
    private static int at(int day) { return Math.max(0, Math.min(DAYS - 1, day + BACK)); }
    float riseOn(int day) { return day + dRise[at(day)]; }
    float setOn(int day) { return day + dSet[at(day)]; }
    float noonOn(int day) { return day + dNoon[at(day)]; }
    private static float mix(float[] row, float f) { int d = (int) Math.floor(f); float u = f - d; return row[at(d)] + (row[at(d + 1)] - row[at(d)]) * u; }
    /** The sun's height at any moment held. */
    float sunOn(float f) { sunPlace(f); return alt; }

    /**
     * The moon's height at a time of day, roughly: it crosses the south later than the sun by its age,
     * and is taken to be up for half the day. Its rising can be out by an hour or more. Good enough to
     * say "the moon is up", not to plan by.
     */
    float moonAt(float f) { moonPlace(f); return alt; }

    // Where something is in this sofa's sky: alt is degrees above the horizon, az is degrees round from north
    // through east (90), south (180) and west (270). Set by the three place methods below.
    float alt, az;
    private double sunLong;   // where the sun is on its yearly circle, radians from the March equinox

    /** From an hour angle (how long since it crossed the south, radians) and a declination (radians). */
    private void place(double ha, double dec) {
        double lat = Math.toRadians(LAT);
        alt = (float) Math.toDegrees(Math.asin(Math.sin(lat) * Math.sin(dec) + Math.cos(lat) * Math.cos(dec) * Math.cos(ha)));
        double a = Math.toDegrees(Math.atan2(-Math.cos(dec) * Math.sin(ha), Math.sin(dec) * Math.cos(lat) - Math.cos(dec) * Math.cos(ha) * Math.sin(lat)));
        az = (float) (a < 0 ? a + 360 : a);
    }

    /** The sun at a time of day (0 to 1; below 0 is yesterday, above 1 tomorrow): sets alt and az. */
    void sunPlace(float f) { place(2 * Math.PI * (f - mix(dNoon, f)), mix(dTilt, f)); }

    /** A star (right ascension in hours, declination in degrees) at a time of day: sets alt and az. */
    void starPlace(float raH, float decDeg, float f) {
        double d = nowDays + (f - dayFraction) - 10957.5;                         // days since noon, 1 Jan 2000
        double lst = (18.697374558 + 24.06570982441908 * d) * 15.0 + LON;         // the sky's own clock here, degrees
        place(Math.toRadians(lst - raH * 15.0), Math.toRadians(decDeg));
    }

    /*
     * The planets (Laurie, 15 Dec 2026: "procedural accurate enough is fine, include planets"). Each goes round the
     * sun on a fixed oval that turns slowly: six numbers and how fast each changes in a century (the standard short
     * table for 1800 to 2050). Good to a fraction of a degree, which is a few pixels here. Rows: Mercury, Venus,
     * Mars, Jupiter, Saturn, then the Earth. Columns: size of the oval, how squashed, its tilt, where the planet is
     * along it, where its near point is, where it crosses the Earth's plane; then the six rates.
     */
    static final String[] PLANET = {"Mercury", "Venus", "Mars", "Jupiter", "Saturn"};
    private static final double[][] ORBIT = {
        {0.38709927, 0.20563593, 7.00497902, 252.25032350, 77.45779628, 48.33076593, 0.00000037, 0.00001906, -0.00594749, 149472.67411175, 0.16047689, -0.12534081},
        {0.72333566, 0.00677672, 3.39467605, 181.97909950, 131.60246718, 76.67984255, 0.00000390, -0.00004107, -0.00078890, 58517.81538729, 0.00268329, -0.27769418},
        {1.52371034, 0.09339410, 1.84969142, -4.55343205, -23.94362959, 49.55953891, 0.00001847, 0.00007882, -0.00813131, 19140.30268499, 0.44441088, -0.29257343},
        {5.20288700, 0.04838624, 1.30439695, 34.39644051, 14.72847983, 100.47390909, -0.00011607, -0.00013253, -0.00183714, 3034.74612775, 0.21252668, 0.20469106},
        {9.53667594, 0.05386179, 2.48599187, 49.95424423, 92.59887831, 113.66242448, -0.00125060, -0.00050991, 0.00193609, 1222.49362201, -0.41897216, -0.28867794},
        {1.00000261, 0.01671123, -0.00001531, 100.46457166, 102.93768193, 0.0, 0.00000562, -0.00004392, -0.01294668, 35999.37244981, 0.32327364, 0.0}};
    private final double[] xyz = new double[3];
    double planetRa, planetDec;   // hours and degrees, set by planetPlace (kept for checking the sums on the Mac)

    /** Where a body is round the sun, in the Earth's plane: sets xyz. t is centuries since 2000. */
    private void round(int p, double t) {
        double[] o = ORBIT[p];
        double a = o[0] + o[6] * t, e = o[1] + o[7] * t, inc = Math.toRadians(o[2] + o[8] * t);
        double peri = o[4] + o[10] * t, node = Math.toRadians(o[5] + o[11] * t), w = Math.toRadians(peri) - node;
        double m = Math.toRadians(((o[3] + o[9] * t - peri) % 360 + 540) % 360 - 180), ea = m;
        for (int i = 0; i < 6; i++) ea -= (ea - e * Math.sin(ea) - m) / (1 - e * Math.cos(ea));
        double x = a * (Math.cos(ea) - e), y = a * Math.sqrt(1 - e * e) * Math.sin(ea);
        double cw = Math.cos(w), sw = Math.sin(w), cn = Math.cos(node), sn = Math.sin(node), ci = Math.cos(inc), si = Math.sin(inc);
        xyz[0] = (cw * cn - sw * sn * ci) * x + (-sw * cn - cw * sn * ci) * y;
        xyz[1] = (cw * sn + sw * cn * ci) * x + (-sw * sn + cw * cn * ci) * y;
        xyz[2] = sw * si * x + cw * si * y;
    }

    /** A planet (0 Mercury to 4 Saturn) at a time of day counted from today: sets alt and az. */
    void planetPlace(int p, float f) {
        double t = (nowDays + (f - dayFraction) - 10957.5) / 36525.0;
        round(5, t);
        double ex = xyz[0], ey = xyz[1], ez = xyz[2];
        round(p, t);
        double x = xyz[0] - ex, y = xyz[1] - ey, z = xyz[2] - ez;
        double yq = y * Math.cos(TILT) - z * Math.sin(TILT), zq = y * Math.sin(TILT) + z * Math.cos(TILT);
        planetRa = (Math.toDegrees(Math.atan2(yq, x)) / 15.0 + 24) % 24;
        planetDec = Math.toDegrees(Math.atan2(zq, Math.sqrt(x * x + yq * yq)));
        starPlace((float) planetRa, (float) planetDec, f);
    }

    /** How much of the moon is lit at a time of day counted from today (0 new, 1 full). */
    float litAt(float f) { return (float) ((1 - Math.cos(2 * Math.PI * (moonAge + f - dayFraction) / 29.530588)) / 2); }
    boolean waxAt(float f) { double a = (moonAge + f - dayFraction) % 29.530588; if (a < 0) a += 29.530588; return a < 14.765; }

    private static double ra(double lon) { return Math.atan2(Math.cos(TILT) * Math.sin(lon), Math.cos(lon)); }

    /**
     * The moon at a time of day. It is taken to ride the sun's yearly circle, ahead of the sun by its age;
     * the real moon strays up to five degrees from that circle, so this can be out by about that much.
     */
    void moonPlace(float f) {
        double sun = sunLong + 2 * Math.PI * (f - dayFraction) / 365.25, lon = sun + 2 * Math.PI * (moonAge + f - dayFraction) / 29.530588;
        place(2 * Math.PI * (f - mix(dNoon, f)) - ra(lon) + ra(sun), Math.asin(Math.sin(TILT) * Math.sin(lon)));
    }

    void update(long nowMs, int zoneOffsetMs) {
        double days = nowMs / 86400000.0;                      // days since 1 Jan 1970, UTC
        double localHours = ((nowMs + zoneOffsetMs) % 86400000L) / 3600000.0;
        dayFraction = (float) (localHours / 24.0);
        nowDays = days;

        int dayOfYear = (int) ((days + 0.5 - 10957.0) % 365.25);   // rough, from 1 Jan 2000
        double lat = Math.toRadians(LAT), zoneHours = zoneOffsetMs / 3600000.0;
        for (int i = 0; i < DAYS; i++) {
            int doy = dayOfYear + i - BACK;
            double b = 2 * Math.PI * (doy - 81) / 364.0;
            double eqTimeMin = 9.87 * Math.sin(2 * b) - 7.53 * Math.cos(b) - 1.5 * Math.sin(b);
            double lean = Math.toRadians(-23.44 * Math.cos(2 * Math.PI * (doy + 10) / 365.0));
            double mid = 12.0 - LON / 15.0 - eqTimeMin / 60.0 + zoneHours;   // local clock time of solar noon
            // Half the length of the day, in hours. -0.833 degrees allows for the air bending the light.
            double c = (Math.sin(Math.toRadians(-0.833)) - Math.sin(lat) * Math.sin(lean)) / (Math.cos(lat) * Math.cos(lean));
            double half = c >= 1 ? 0 : c <= -1 ? 12 : Math.toDegrees(Math.acos(c)) / 15.0;
            dTilt[i] = (float) lean; dNoon[i] = (float) (mid / 24.0);
            dRise[i] = (float) ((mid - half) / 24.0); dSet[i] = (float) ((mid + half) / 24.0);
            if (i == BACK) { tiltNow = lean; noonF = mid / 24.0; }
        }
        riseFraction = dRise[BACK]; setFraction = dSet[BACK];
        double tilt = tiltNow, noon = noonF * 24.0;
        double hourAngle = Math.toRadians(15.0 * (localHours - noon));
        sunHeight = (float) Math.toDegrees(Math.asin(
                Math.sin(lat) * Math.sin(tilt) + Math.cos(lat) * Math.cos(tilt) * Math.cos(hourAngle)));

        // The moon repeats every 29.53 days. A known new moon: 6 Jan 2000, 18:14 UTC.
        double age = (days - 10962.76) % 29.530588;
        if (age < 0) age += 29.530588;
        moonLit = (float) ((1 - Math.cos(2 * Math.PI * age / 29.530588)) / 2);
        moonWaxing = age < 14.765;
        moonAge = (float) age;
        sunLong = 2 * Math.PI * (dayOfYear - 79) / 365.25;
        moonHeight = moonAt(dayFraction);
        /*FAKEMOON*/
    }

    /** Runs on the Mac to check the sums: java Sky.java  (prints today's numbers). */
    public static void main(String[] a) {
        Sky s = new Sky();
        long now = a.length > 0 ? Long.parseLong(a[0]) : System.currentTimeMillis();
        s.update(now, java.util.TimeZone.getTimeZone("Europe/London").getOffset(now));
        s.sunPlace(s.dayFraction); System.out.printf("sun az %.0f alt %.1f%n", s.az, s.alt);
        for (int i : new int[] {0, 2, 6, 29, 23}) { s.starPlace(Stars.RA[i], Stars.DEC[i], s.dayFraction); System.out.printf("star %d: az %.1f alt %.1f%n", i, s.az, s.alt); }
        for (int i = 0; i < 5; i++) { s.planetPlace(i, s.dayFraction); System.out.printf("%s: RA %.2f h, dec %.1f, az %.0f alt %.0f%n", PLANET[i], s.planetRa, s.planetDec, s.az, s.alt); }
        System.out.println("stars " + Stars.N + " " + Stars.DEC.length + " " + Stars.MAG.length);
        System.out.printf("sun %.1f deg, rise %s, set %s, moon %.0f%% %s%n", s.sunHeight,
                hm(s.riseFraction), hm(s.setFraction), s.moonLit * 100, s.moonWaxing ? "waxing" : "waning");
    }
    private static String hm(float f) { int m = Math.round(f * 1440); return String.format("%02d:%02d", m / 60, m % 60); }
}
