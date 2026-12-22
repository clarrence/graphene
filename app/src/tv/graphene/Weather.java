package tv.graphene;

import android.view.View;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The weather, asked at most four times an hour from Open-Meteo (Laurie, 13 Dec 2026: "could be checked more
 * often"; the service itself measures every 15 minutes), and the river, every second time, from
 * Wessex Water's storm-overflow feed (both free, no key).
 * Place rounded to ~10 km. Old weather is never shown as new.
 */
final class Weather {
    private static final long STALE_MS = 15 * 60 * 1000L;
    private static final long RETRY_MS = 5 * 60 * 1000L;
    private static final String URL_TEXT = "https://api.open-meteo.com/v1/forecast?latitude=51.5&longitude=-2.6"   // Sky.LAT and LON to one decimal: about 10 km
            + "&current=temperature_2m,cloud_cover,cloud_cover_low,cloud_cover_high,precipitation,snowfall,wind_speed_10m,wind_direction_10m,wind_gusts_10m,weather_code,visibility"
            // Still the same one question (Laurie's yes, 22 Dec 2026; specs/057-cloud-and-rain.md): the middle layer of cloud, the wind where
            // the clouds are (850 hPa is about 1.5 km up, 300 hPa about 9 km), and the rain for each quarter hour of the next two.
            // The ground wind is the wrong wind for cloud: measured that night, 10 km/h from the WSW below, 52 km/h from the NNW at 1.5 km.
            + ",cloud_cover_mid,wind_speed_850hPa,wind_direction_850hPa,wind_speed_300hPa,wind_direction_300hPa"
            + "&minutely_15=precipitation&forecast_minutely_15=8&past_minutely_15=0"
            // The same one question, with more in the answer (Laurie, 14 Dec 2026: "build better weather awareness"):
            // gusts, fog, the kind of weather, and cloud and rain for each hour of today, so the day line's hours can show theirs.
            + "&hourly=soil_temperature_6cm,cloud_cover,precipitation,weather_code&past_days=14&forecast_days=8&timeformat=unixtime"
            // Laurie, 15 Dec 2026: "could it even go two weeks back, and a week into the future ... driven by Met Office". The same service
            // passes on the Met Office's own model (ukmo), which reaches about seven days ahead; the everyday mix fills what it lacks.
            + "&models=ukmo_seamless,best_match";
    /** The hours held: from midnight BACK days ago to midnight AHEAD days on. */
    static final int BACK = 14, AHEAD = 8, HOURS = (BACK + AHEAD) * 24;
    static int slot(float f) { return (int) Math.floor((f + BACK) * 24f); }
    private static double of(JSONArray met, JSONArray mix, int i, double none) {
        double v = met == null ? Double.NaN : met.optDouble(i);
        if (v != v && mix != null) v = mix.optDouble(i);
        return v != v ? none : v;
    }

    // The river: one small question to Wessex Water's public storm-overflow feed, asked with the weather.
    // "Of the sewer overflows in a box round Bristol, how many are spilling now, and when did the last one stop?"
    // This is overflow status, not a test of the water.
    private static final String RIVER = "https://services.arcgis.com/3SZ6e0uCvPROr4mS/arcgis/rest/services/"
            + "Wessex_Water_Storm_Overflow_Activity/FeatureServer/0/query?f=json&where=Status%3E%3D0"
            + "&geometry=-2.66,51.42,-2.5,51.48&inSR=4326&outStatistics=[{\"statisticType\":\"sum\",\"onStatisticField\":\"Status\","
            + "\"outStatisticFieldName\":\"n\"},{\"statisticType\":\"max\",\"onStatisticField\":\"LatestEventEnd\",\"outStatisticFieldName\":\"e\"}]";
    /** On again for the water card in the life view (13 Dec 2026). The bottom line of the screen stays without it. */
    static final boolean RIVER_ON = true;
    volatile String river = "";

    // The water card's other question, to the Environment Agency's open gauges (Laurie's yes, 13 Dec 2026: the
    // third internet source). The last readings from two gauges: the tide at Avonmouth and the Avon at Netham Weir.
    // Asked with the river, twice an hour. The gauges measure every 15 minutes.
    private static final String WATER = "https://environment.data.gov.uk/flood-monitoring/data/readings?_sorted&_limit=8"
            + "&stationReference=53133&stationReference=53118";
    volatile String tide = "not asked yet", avon = "", waterAge = "";
    private volatile long waterAt;          // when the tide gauge measured it, ms
    private volatile boolean waterOff;
    private long waterTry;
    private volatile int spills = -2;       // -2 not asked, -1 no answer, else how many are spilling now
    private volatile long spillEnd;         // when the last spill stopped, milliseconds

    volatile boolean known;
    volatile float tempC;         // °C at 2 m; NaN until known
    volatile float cloud;         // 0 clear, 1 overcast
    volatile float low = 0.5f, high;   // how much of the sky is low (puffy) and high (thin) cloud, 0 to 1
    volatile float mid;                // and the layer between, 0 to 1
    // The wind where the clouds are: km/h and the degrees it blows FROM. NaN until known; then use wind and windDir instead.
    volatile float windLow = Float.NaN, windLowDir = Float.NaN, windHigh = Float.NaN, windHighDir = Float.NaN;
    // Rain to come: mm in each quarter hour, the first starting at soonAt (seconds). null until known. A forecast, never "now".
    volatile float[] rainSoon;
    volatile long soonAt;

    /**
     * Off until Laurie has seen it (22 Dec 2026, specs/057-cloud-and-rain.md). true: the sky's cloud slides by the wind where the clouds
     * are, at the speed real cloud 1.5 km up crosses this screen. false: the old slide by the ground wind.
     */
    static final boolean CLOUD_WIND = false;
    /** Pixels a second for each km/h of wind straight across the view: cloud 1.5 km up, seen 20 degrees above the horizon, 11 px a degree. */
    static final float PX_PER_KMH = 0.04f;
    /**
     * How fast the low cloud slides, in screen pixels a second. Plus is toward the east (leftward on a screen that faces south), the way
     * a west wind blows it. Only the part of the wind blowing ACROSS the view slides cloud; wind straight at the sofa or away barely does.
     */
    static float drift(float kmh, float fromDeg) { return -PX_PER_KMH * kmh * (float) Math.sin(Math.toRadians(fromDeg)); }
    /** The same for now: the wind at cloud height if the service gave it, else the ground wind. */
    float drift() { return windLow == windLow && windLowDir == windLowDir ? drift(windLow, windLowDir) : drift(wind, windDir); }
    /**
     * How far the cloud has slid, in pixels, added up step by step: each step is the time since the last one at the speed of that moment.
     * So when the wind changes at a refresh, the cloud carries on from where it is, a little faster or slower, and never jumps.
     * (Time gone by times the speed NOW, the old way, moved every cloud at once whenever the speed changed.) Called while drawing.
     */
    float slide(long nowMs) {
        if (slidAt != 0) slid += drift() * (nowMs - slidAt) / 1000.0;
        slidAt = nowMs;
        return (float) slid;
    }
    private double slid;
    private long slidAt;
    volatile float rainMm;        // mm/h right now
    volatile float snow;          // cm in the last hour
    volatile float wind;          // km/h
    volatile float windDir;       // degrees, where it blows FROM (270 is a west wind)
    volatile float soilC = Float.NaN; // soil temperature at 6 cm, °C
    volatile float gust;          // km/h, the strongest gusts
    volatile int code = -1;       // the weather service's own number for the kind of weather (WMO code); -1 unknown
    volatile boolean fog;
    // Hour by hour on the sofa's clock, two weeks back and a week ahead: cloud (0 to 1, NaN where unknown), rain (mm), kind of weather.
    // Hours gone by are the service's own reckoning of what happened; hours to come are its forecast.
    volatile int metTo = -1;                 // the last hour the Met Office itself gave
    volatile float[] dayCloud, dayRain;
    volatile int[] dayCode;

    /** The kind of weather in a word or two, from the service's number. */
    static String word(int c) {
        return c < 0 ? "" : c == 0 ? "clear" : c < 3 ? "some cloud" : c == 3 ? "overcast" : c < 50 ? "fog" : c < 60 ? "drizzle"
                : c < 70 ? "rain" : c < 80 ? "snow" : c < 83 ? "showers" : c < 90 ? "snow showers" : "thunder";
    }
    volatile String line = "weather: not asked yet";
    private volatile String base = "";
    private volatile long at;     // when the weather service measured it, seconds
    volatile boolean offline;

    /** Put the true age into the words. Called when the clock is read, never while drawing. */
    void tell(long nowMs) {
        // Fresh weather shows no age (Laurie, 13 Dec 2026). Late or missing weather still says so (law 7).
        long min = (nowMs / 1000 - at + 30) / 60;
        if (known) line = base + (offline ? "  offline" : min > 40 ? "  " + min + " min ago" : "");
        long h = (nowMs - spillEnd) / 3600000;
        if (RIVER_ON && spills > -2) river = spills < 0 ? "spills: offline" : spills > 0 ? spills + " overflows spilling"
                : "no spills, " + (h < 48 ? h + (h == 1 ? " hour" : " hours") : h / 24 + (h < 72 ? " day" : " days"));
        long wm = (nowMs - waterAt) / 60000;
        waterAge = waterOff ? "offline" : waterAt == 0 || wm < 45 ? "" : wm < 120 ? wm + " min ago" : wm / 60 + " h ago";
    }

    /** Fetch one small page of text. */
    private static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(5000);
        c.setReadTimeout(5000);
        InputStream in = c.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
        in.close();
        return out.toString("UTF-8");
    }

    private volatile long lastTryMs;
    private volatile boolean busy;
    private int tries;

    void refreshIfStale(final View view) {
        long now = System.currentTimeMillis();
        if (busy || now - lastTryMs < STALE_MS) return;
        busy = true;
        lastTryMs = now;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    JSONObject all = new JSONObject(get(URL_TEXT));
                    JSONObject cur = all.getJSONObject("current");
                    cloud = (float) cur.getDouble("cloud_cover") / 100f;
                    low = (float) cur.optDouble("cloud_cover_low", 50) / 100f;
                    high = (float) cur.optDouble("cloud_cover_high", 0) / 100f;
                    mid = (float) cur.optDouble("cloud_cover_mid", 0) / 100f;
                    windLow = (float) cur.optDouble("wind_speed_850hPa");       // a missing value is NaN, not a failed fetch
                    windLowDir = (float) cur.optDouble("wind_direction_850hPa");
                    windHigh = (float) cur.optDouble("wind_speed_300hPa");
                    windHighDir = (float) cur.optDouble("wind_direction_300hPa");
                    JSONObject q = all.optJSONObject("minutely_15");
                    JSONArray qt = q == null ? null : q.optJSONArray("time");
                    if (qt != null && qt.length() > 0) {
                        JSONArray qm = q.optJSONArray("precipitation_ukmo_seamless"), qb = q.optJSONArray("precipitation_best_match");
                        float[] r = new float[qt.length()];
                        for (int i = 0; i < r.length; i++) r[i] = (float) of(qm, qb, i, 0);
                        soonAt = qt.getLong(0); rainSoon = r;
                    } else rainSoon = null;
                    rainMm = (float) cur.getDouble("precipitation");
                    snow = (float) cur.getDouble("snowfall");
                    wind = (float) cur.getDouble("wind_speed_10m");
                    windDir = (float) cur.getDouble("wind_direction_10m");
                    at = cur.getLong("time");
                    tempC = (float) cur.getDouble("temperature_2m");
                    gust = (float) cur.optDouble("wind_gusts_10m", 0);
                    code = cur.optInt("weather_code", -1);
                    fog = code == 45 || code == 48 || cur.optDouble("visibility", 99999) < 1000;
                    String kind = fog ? "fog" : word(code);
                    base = Math.round(tempC) + "°  " + (kind.isEmpty() ? "" : kind + "  ") + Math.round(wind) + " km/h"
                            + (gust > wind + 15f ? ", gusts " + Math.round(gust) : "");
                    JSONObject hr = all.optJSONObject("hourly");
                    if (hr != null) {
                        JSONArray ts = hr.getJSONArray("time"), so = hr.optJSONArray("soil_temperature_6cm_best_match"),
                                cm = hr.optJSONArray("cloud_cover_ukmo_seamless"), cb = hr.optJSONArray("cloud_cover_best_match"),
                                pm = hr.optJSONArray("precipitation_ukmo_seamless"), pb = hr.optJSONArray("precipitation_best_match"),
                                wm = hr.optJSONArray("weather_code_ukmo_seamless"), wb = hr.optJSONArray("weather_code_best_match");
                        java.util.TimeZone tz = java.util.TimeZone.getDefault();
                        long today = (at * 1000L + tz.getOffset(at * 1000L)) / 86400000L;
                        float[] c = new float[HOURS], p = new float[HOURS];
                        int[] w = new int[HOURS];
                        java.util.Arrays.fill(c, Float.NaN);
                        java.util.Arrays.fill(w, -1);
                        int far = -1;
                        for (int i = 0; i < ts.length(); i++) {
                            long ms = ts.getLong(i) * 1000L, local = ms + tz.getOffset(ms);
                            if (so != null && ts.getLong(i) <= at) soilC = (float) so.optDouble(i);   // the hour we are in; a missing value is NaN, not a failed fetch
                            int k = (int) (local / 3600000L - (today - BACK) * 24);
                            if (k < 0 || k >= HOURS) continue;
                            if (cm != null && !cm.isNull(i)) far = k;
                            c[k] = (float) of(cm, cb, i, Double.NaN) / 100f;
                            p[k] = (float) of(pm, pb, i, 0);
                            w[k] = (int) of(wm, wb, i, -1);
                        }
                        dayCloud = c; dayRain = p; dayCode = w; metTo = far;
                    }
                    /*FAKE*/
                    if (CloudLayer.ON) CloudLayer.bake(low, mid, high);      // the cloud layers, made once here and only slid after (off)
                    offline = false;
                    known = true;
                } catch (Exception e) {
                    offline = true;
                    if (!known) line = "weather: offline";
                    lastTryMs = System.currentTimeMillis() - STALE_MS + RETRY_MS;
                }
                long nowMs = System.currentTimeMillis();
                boolean turn = nowMs - waterTry > 1700000;      // its own clock: twice an hour, however often the weather retries
                if (turn) waterTry = nowMs;
                if (turn) try {
                    org.json.JSONArray it = new JSONObject(get(WATER)).getJSONArray("items");
                    float now = Float.NaN, was = Float.NaN, level = Float.NaN;
                    for (int i = 0; i < it.length(); i++) {
                        JSONObject o = it.getJSONObject(i);
                        Object r = o.opt("value");
                        if (!(r instanceof Number)) continue;          // an odd reading is skipped, not fatal
                        float v = ((Number) r).floatValue();
                        if (!o.getString("measure").contains("53118")) { if (level != level) level = v; }
                        else if (now != now) { now = v; waterAt = java.time.Instant.parse(o.getString("dateTime")).toEpochMilli(); }
                        else if (was != was) was = v;
                    }
                    tide = was != was ? "tide: no reading" : now > was ? "tide coming in" : now < was ? "tide going out" : "tide turning";
                    avon = level != level ? "Avon: no reading" : "Avon " + Math.round(level * 100f) / 100f + " m";
                    waterOff = false;
                } catch (Exception e) {
                    waterOff = true;
                }
                if (RIVER_ON && turn) try {
                    JSONObject a = new JSONObject(get(RIVER)).getJSONArray("features").getJSONObject(0).getJSONObject("attributes");
                    spillEnd = a.optLong("e");
                    spills = a.optInt("n");
                    /*FAKE2*/
                } catch (Exception e) {
                    spills = -1;
                }
                tell(System.currentTimeMillis());
                busy = false;
                view.postInvalidate();
            }
        }).start();
    }
}
