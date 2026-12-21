package tv.graphene;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The weather in the globe's cities (Laurie, 18 Dec 2026: "select a new city and then they can go change the time of day and see weather").
 * One question to Open-Meteo (the host the stick already asks) for all the cities at once, only when the globe opens, at most once
 * every 30 minutes; hour by hour from yesterday to two days on, so the time of day can be turned. Cities' places are public; nothing of ours is sent.
 * Old answers are never shown as new: age() says how old, and nothing is shown when there is no answer.
 */
final class WorldWeather {
    private static final long FRESH_MS = 30 * 60 * 1000L, RETRY_MS = 5 * 60 * 1000L;
    private final float[] lat, lon;
    private volatile long[] hours;           // unix seconds, shared by every city
    private volatile float[][] temp;         // °C
    private volatile int[][] code;           // WMO code
    private volatile long askedAt, gotAt;
    volatile boolean failed;

    WorldWeather(float[] lat, float[] lon) { this.lat = lat; this.lon = lon; }

    /** Ask, if what we have is old and we have not just tried. Off the drawing thread. */
    void want() {
        long now = System.currentTimeMillis();
        if (now - gotAt < FRESH_MS || now - askedAt < RETRY_MS) return;
        askedAt = now;
        new Thread(new Runnable() { @Override public void run() { fetch(); } }, "world-weather").start();
    }

    private void fetch() {
        StringBuilder la = new StringBuilder(), lo = new StringBuilder();
        for (int i = 0; i < lat.length; i++) {
            if (i > 0) { la.append(','); lo.append(','); }
            la.append(Math.round(lat[i] * 10f) / 10f); lo.append(Math.round(lon[i] * 10f) / 10f);
        }
        String u = "https://api.open-meteo.com/v1/forecast?latitude=" + la + "&longitude=" + lo
                + "&hourly=temperature_2m,weather_code&past_days=1&forecast_days=3&timeformat=unixtime";
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(8000); c.setReadTimeout(10000);
            InputStream in = c.getInputStream(); ByteArrayOutputStream all = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int k;
            while ((k = in.read(b)) > 0) all.write(b, 0, k);
            String body = all.toString("UTF-8");
            JSONArray arr = body.trim().startsWith("[") ? new JSONArray(body) : new JSONArray().put(new JSONObject(body));
            long[] h = null; float[][] t = new float[lat.length][]; int[][] w = new int[lat.length][];
            for (int i = 0; i < arr.length() && i < lat.length; i++) {
                JSONObject hr = arr.getJSONObject(i).getJSONObject("hourly");
                JSONArray ti = hr.getJSONArray("time"), te = hr.getJSONArray("temperature_2m"), co = hr.getJSONArray("weather_code");
                if (h == null) { h = new long[ti.length()]; for (int j = 0; j < h.length; j++) h[j] = ti.getLong(j); }
                t[i] = new float[te.length()]; w[i] = new int[co.length()];
                for (int j = 0; j < t[i].length; j++) { t[i][j] = (float) te.optDouble(j, Double.NaN); w[i][j] = co.optInt(j, -1); }
            }
            hours = h; temp = t; code = w; gotAt = System.currentTimeMillis(); failed = false;
        } catch (Exception e) {
            failed = true;
        } finally { if (c != null) c.disconnect(); }
    }

    /** "9°, some cloud" for a city at a moment (ms), or null when not known. */
    String at(int city, long whenMs) {
        long[] h = hours; float[][] t = temp; int[][] w = code;
        if (h == null || t == null || city >= t.length || t[city] == null) return null;
        long s = whenMs / 1000L; int best = -1; long bd = Long.MAX_VALUE;
        for (int j = 0; j < h.length; j++) { long d = Math.abs(h[j] - s); if (d < bd) { bd = d; best = j; } }
        if (best < 0 || bd > 5400L) return null;
        float c = t[city][best];
        String word = Weather.word(w[city][best]);
        return (c == c ? Math.round(c) + "°" : "") + (word.isEmpty() ? "" : (c == c ? ", " : "") + word);
    }
    /** The WMO weather code for a city at a moment, or -1 when not known (the globe's real clouds). */
    int codeAt(int city, long whenMs) {
        long[] h = hours; int[][] w = code;
        if (h == null || w == null || city >= w.length || w[city] == null) return -1;
        long s = whenMs / 1000L; int best = -1; long bd = Long.MAX_VALUE;
        for (int j = 0; j < h.length; j++) { long d = Math.abs(h[j] - s); if (d < bd) { bd = d; best = j; } }
        return best < 0 || bd > 5400L ? -1 : w[city][best];
    }
    long gotAt() { return gotAt; }
    /** How long ago the answer came, in minutes; -1 when there is none. */
    int age() { return gotAt == 0 ? -1 : (int) ((System.currentTimeMillis() - gotAt) / 60000L); }
}
