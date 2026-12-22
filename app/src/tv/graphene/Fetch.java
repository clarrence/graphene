package tv.graphene;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Games kept on the Shard (spec 059). Laurie, 19 Dec 2026: "the server computer serves the ROMs ... straight onto the
 * internal stick memory". The Shard keeps her own games; the stick fetches one when it is chosen, lets the game it
 * played longest ago go back when it needs room, and copies saves to the Shard so letting a game go never loses one.
 *
 * The server is shard/romserver/romserver.py, on the home network only, behind a login. The address and login come
 * from the Mac, never from the build:
 *   adb shell am broadcast -a tv.graphene.TELL --es shard "192.168.0.86:8642|name:password"
 * Only games this class fetched are ever deleted, and only the game file: saves stay. Nothing on the Shard is deleted.
 */
final class Fetch {
    static final String MARK = "//shard/";          // a shelf path for a game still on the Shard: MARK + folder + "/" + file
    static final String HOST = "192.168.0.86:8642";
    static final long RESERVE = 200L << 20;         // the stick keeps this much free whatever we fetch
    static final int QUIET = 0, FETCHING = 1, ASLEEP = 3, NO_ROOM = 4, FAILED = 5, NO_LOGIN = 6;

    static volatile int state;
    static volatile String doing, last;             // the game coming over (a MARK path), and the last one asked for
    static volatile long got, total;
    static volatile String line = "";               // what went wrong with `last`, in words
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile boolean asking;
    // More than one may be chosen (Laurie, 21 Dec 2026): the rest wait their turn here and come one after another.
    // Kept in memory only: if the launcher is closed, the line is forgotten and the cards go back to "On the Shard".
    static final List<String> waiting = java.util.Collections.synchronizedList(new ArrayList<String>());
    static final Map<String, String> why = new java.util.concurrent.ConcurrentHashMap<>();      // a game that did not come, and why, in words
    private static volatile boolean chained;        // the next go() carries a line on, it does not start one
    private static volatile long batchAt = Long.MAX_VALUE;      // when this line began: games fetched since are not let go to make room for the rest

    /** OK on a game while another is coming: it joins the line, or leaves it if it was there. True if it now waits. */
    static boolean queue(String mark) {
        synchronized (waiting) {
            if (waiting.remove(mark)) return false;
            waiting.add(mark);
            return true;
        }
    }
    /** The next game in the line, taken out of it; null if none. */
    static String next() {
        synchronized (waiting) {
            if (waiting.isEmpty()) return null;
            chained = true;
            return waiting.remove(0);
        }
    }
    private static long askedAt;

    static boolean isShard(String path) { return path != null && path.startsWith(MARK); }
    static String local(String mark) { return Apps.ROMS_DIR + mark.substring(MARK.length()); }
    static boolean on(Context c) { return c.getSharedPreferences("fetch", 0).getString("login", "").length() > 0; }

    /** What the Shard last said it has, for one stick folder: {file, bytes}. From the kept list, so it may be old. */
    static List<String[]> listed(Context c, String folder) {
        List<String[]> out = new ArrayList<>();
        for (String l : c.getSharedPreferences("fetch", 0).getString("list", "").split("\n")) {
            String[] f = l.split("\t");
            if (f.length == 3 && f[0].equals(folder)) out.add(new String[] {f[1], f[2]});
        }
        return out;
    }
    static long size(Context c, String mark) {
        String rel = mark.substring(MARK.length());
        int s = rel.indexOf('/');
        for (String[] g : listed(c, rel.substring(0, s))) if (g[0].equals(rel.substring(s + 1))) return Long.parseLong(g[1]);
        return -1;
    }
    /** How old the kept list is, in minutes (law 7: an old list says so). -1 if there has never been one. */
    static long listAge(Context c) {
        long t = c.getSharedPreferences("fetch", 0).getLong("listAt", 0);
        return t == 0 ? -1 : (System.currentTimeMillis() - t) / 60000L;
    }

    /** Ask the Shard for its list and swap saves, at most every 20 s. `after` runs on the screen's thread, whatever happened. */
    static void refresh(final Context c, final Runnable after) {
        if (!on(c) || asking || askedAt > 0 && android.os.SystemClock.uptimeMillis() - askedAt < 20000L) return;
        asking = true;
        askedAt = android.os.SystemClock.uptimeMillis();
        new Thread("shard-list") { @Override public void run() {
            try {
                HttpURLConnection h = open(c, "/list", 0);
                if (h.getResponseCode() == 401) { state = NO_LOGIN; return; }
                org.json.JSONArray g = new org.json.JSONObject(new String(body(h), "UTF-8")).getJSONArray("games");
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < g.length(); i++) {
                    org.json.JSONArray a = g.getJSONArray(i);
                    s.append(a.getString(0)).append('\t').append(a.getString(1)).append('\t').append(a.getLong(2)).append('\n');
                }
                c.getSharedPreferences("fetch", 0).edit().putString("list", s.toString()).putLong("listAt", System.currentTimeMillis()).apply();
                if (state == ASLEEP || state == NO_LOGIN) state = QUIET;
                covers(c, g);
                saves(c);
            } catch (IOException | org.json.JSONException | RuntimeException e) {
                if (doing == null) state = ASLEEP;
            } finally {
                asking = false;
                MAIN.post(after);
            }
        } }.start();
    }

    /*
     * Box pictures from the Shard (Laurie, 19 Dec 2026: "if I drop more CHDs ... with the album artwork, will they automatically
     * be added?"). A picture that sits beside a game there comes once, shrunk to the covers' own 240 px width, and is kept in
     * graphene/covers under the game's name. A cover already on the stick always wins: one put there by hand is never replaced.
     */
    private static void covers(Context c, org.json.JSONArray g) {
        boolean any = false;
        for (int i = 0; i < g.length(); i++) {
            org.json.JSONArray a = g.optJSONArray(i);
            String pic = a == null ? "" : a.optString(4, "");
            if (pic.length() == 0 || Covers.has(a.optString(1))) continue;
            try {
                HttpURLConnection h = open(c, "/cover/" + path(a.getString(0) + "/" + pic), 0);
                if (h.getResponseCode() != 200) continue;
                byte[] b = body(h);
                android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length, o);
                o.inJustDecodeBounds = false;
                o.inSampleSize = 1;
                while (o.outWidth / (o.inSampleSize * 2) >= Covers.WIDTH) o.inSampleSize *= 2;      // no 4000 px scan held whole
                android.graphics.Bitmap big = android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length, o);
                if (big == null) continue;
                int w = Math.min(Covers.WIDTH, big.getWidth()), hh = Math.round(big.getHeight() * (w / (float) big.getWidth()));
                android.graphics.Bitmap small = android.graphics.Bitmap.createScaledBitmap(big, w, Math.max(1, hh), true);
                File to = Covers.fileFor(a.getString(1)), tmp = new File(to.getPath() + ".part");
                to.getParentFile().mkdirs();
                try (OutputStream out = new FileOutputStream(tmp)) { small.compress(android.graphics.Bitmap.CompressFormat.WEBP, 88, out); }
                if (small != big) small.recycle();
                big.recycle();
                any |= tmp.renameTo(to);
            } catch (IOException | org.json.JSONException | RuntimeException e) {
                android.util.Log.w("graphene", "cover from the Shard: " + e);
            }
        }
        if (any) MAIN.post(new Runnable() { @Override public void run() { Covers.again(); } });
    }

    /** Fetch one game. False if another is already coming. `done` runs on the screen's thread; the game is there if local() exists. */
    static boolean go(final Context c, final String mark, final Runnable done) {
        if (doing != null) return false;
        final long size = size(c, mark);
        doing = last = mark; got = 0; total = Math.max(1, size); state = FETCHING; line = "";
        waiting.remove(mark);
        why.remove(mark);
        if (!chained) batchAt = System.currentTimeMillis();
        chained = false;
        new Thread("shard-fetch") { @Override public void run() {
            File to = new File(local(mark)), part = new File(to.getPath() + ".part");
            boolean answered = false;      // until the Shard answers, any failure means it is asleep or away
            try {
                if (size < 0) throw new IOException("The Shard no longer lists it.");
                to.getParentFile().mkdirs();
                if (!to.getParentFile().canWrite()) { state = FAILED; line = "The stick will not let me put games in its folder. The Mac can allow it."; return; }
                if (!room(c, to, size - part.length())) { state = NO_ROOM; return; }
                long from = part.length();
                HttpURLConnection h = open(c, "/rom/" + path(mark.substring(MARK.length())), from);
                int code = h.getResponseCode();
                answered = true;
                if (code == 401) { state = NO_LOGIN; return; }
                if (code == 200) from = 0;
                else if (code != 206) throw new IOException("The Shard answered " + code + ".");
                got = from;
                try (InputStream in = h.getInputStream(); OutputStream out = new FileOutputStream(part, from > 0)) {
                    byte[] b = new byte[1 << 16];
                    for (int n; (n = in.read(b)) > 0; ) { out.write(b, 0, n); got += n; }
                }
                if (part.length() != size) throw new IOException("Only " + mb(part.length()) + " of " + mb(size) + " came. OK carries on.");
                if (!part.renameTo(to)) throw new IOException("It came, but would not go in the games folder.");
                used(c, to.getPath(), true);
                state = QUIET;
                saves(c);      // its saves, if the Shard keeps any
            } catch (IOException e) {
                if (!answered && !(e.getMessage() != null && e.getMessage().startsWith("The Shard no longer"))) { state = ASLEEP; return; }
                state = FAILED;
                line = e.getClass() != IOException.class      // not one of the plain ones thrown above, with their own words: the system's (a timeout, a dropped line, "unexpected end of stream")
                        ? "The Shard went quiet part-way. OK carries on from " + mb(part.length()) + "." : String.valueOf(e.getMessage());
            } catch (RuntimeException e) {      // never let a fetch take the launcher down with it
                state = FAILED; line = "Something went wrong fetching it: " + e.getClass().getSimpleName() + ".";
            } finally {
                if ((state == FAILED || state == NO_ROOM) && line.length() > 0) why.put(mark, line);
                doing = null;
                MAIN.post(done);
            }
        } }.start();
        return true;
    }

    /** A fetched game was played: it is now the last to go. `add` also counts it as ours. Games we did not fetch are never touched. */
    static void used(Context c, String path, boolean add) {
        SharedPreferences f = c.getSharedPreferences("fetched", 0);
        if (add || f.contains(path)) f.edit().putLong(path, System.currentTimeMillis()).apply();
    }

    /** Room for `need` more bytes, keeping RESERVE free: fetched games go, the one played longest ago first. */
    private static boolean room(Context c, File to, long need) {
        File dir = to.getParentFile();
        dir.mkdirs();
        SharedPreferences f = c.getSharedPreferences("fetched", 0);
        List<Map.Entry<String, ?>> old = new ArrayList<Map.Entry<String, ?>>(f.getAll().entrySet());
        java.util.Collections.sort(old, new java.util.Comparator<Map.Entry<String, ?>>() {
            public int compare(Map.Entry<String, ?> a, Map.Entry<String, ?> b) { return Long.compare((Long) a.getValue(), (Long) b.getValue()); }
        });
        // First, would letting every fetched game go be enough? If not, let none go: say so and keep what is here.
        long could = free(dir) - RESERVE;
        for (java.util.Iterator<Map.Entry<String, ?>> i = old.iterator(); i.hasNext(); ) if ((Long) i.next().getValue() >= batchAt) i.remove();      // came in this line: stays
        for (Map.Entry<String, ?> e : old) if (!e.getKey().equals(to.getPath())) could += new File(e.getKey()).length();
        if (could < need) {
            line = "Not enough room on the stick: it needs " + mb(need) + ", " + mb(Math.max(0, free(dir) - RESERVE)) + " spare.";
            return false;
        }
        String gone = null;
        for (Map.Entry<String, ?> e : old) {
            if (free(dir) >= need + RESERVE) break;
            if (e.getKey().equals(to.getPath())) continue;
            File g = new File(e.getKey());
            if (g.delete() || !g.exists()) { f.edit().remove(e.getKey()).apply(); gone = g.getName(); }
        }
        long spare = free(dir) - RESERVE;
        if (spare >= need) {
            if (gone != null) line = "Made room: " + plain(gone) + " went back to the Shard.";
            return true;
        }
        line = "Not enough room on the stick: it needs " + mb(need) + ", " + mb(Math.max(0, spare)) + " spare.";
        return false;
    }

    /**
     * Saves both ways. RetroArch keeps them beside the games, a folder for each core (roms/ps1/PCSX-ReARMed/...).
     * A newer save on the stick goes to the Shard (which keeps the one before as .prev). A save only the Shard has comes
     * to the stick. A save on the stick is never overwritten from here.
     */
    static void saves(Context c) {
        try {
            org.json.JSONArray there = new org.json.JSONObject(new String(body(open(c, "/saves", 0)), "UTF-8")).getJSONArray("saves");
            Map<String, Long> at = new HashMap<>();
            for (int i = 0; i < there.length(); i++) at.put(there.getJSONArray(i).getString(0), there.getJSONArray(i).getLong(2));
            File roms = new File(Apps.ROMS_DIR);
            String[] machines = roms.list();
            if (machines != null) for (String m : machines) {
                File[] cores = new File(roms, m).listFiles();
                if (cores != null) for (File core : cores) {
                    File[] files = core.isDirectory() ? core.listFiles() : null;
                    if (files != null) for (File s : files) {
                        if (!s.isFile() || s.getName().endsWith(".part") || s.length() > (32 << 20)) continue;
                        String rel = m + "/" + core.getName() + "/" + s.getName();
                        Long t = at.remove(rel);
                        if (t == null || s.lastModified() / 1000 > t + 1) put(c, rel, s);
                    }
                }
            }
            for (Map.Entry<String, Long> e : at.entrySet()) {
                File s = new File(roms, e.getKey());
                if (s.exists()) continue;
                HttpURLConnection h = open(c, "/save/" + path(e.getKey()), 0);
                if (h.getResponseCode() != 200) continue;
                s.getParentFile().mkdirs();
                byte[] b = body(h);
                try (OutputStream out = new FileOutputStream(s)) { out.write(b); }
                s.setLastModified(e.getValue() * 1000);
            }
        } catch (IOException | org.json.JSONException | RuntimeException e) { /* the Shard is away, or a save would not go: next time */ }
    }
    private static void put(Context c, String rel, File s) throws IOException {
        HttpURLConnection h = open(c, "/save/" + path(rel), 0);
        h.setRequestMethod("PUT");
        h.setDoOutput(true);
        h.setFixedLengthStreamingMode(s.length());
        h.setRequestProperty("X-Mtime", String.valueOf(s.lastModified() / 1000));
        try (InputStream in = new FileInputStream(s); OutputStream out = h.getOutputStream()) {
            byte[] b = new byte[1 << 16];
            for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
        }
        h.getResponseCode();
        h.disconnect();
    }

    private static HttpURLConnection open(Context c, String path, long from) throws IOException {
        SharedPreferences p = c.getSharedPreferences("fetch", 0);
        HttpURLConnection h = (HttpURLConnection) new URL("http://" + p.getString("host", HOST) + path).openConnection();
        h.setConnectTimeout(2500);
        h.setReadTimeout(20000);
        h.setRequestProperty("Authorization", "Basic " + android.util.Base64.encodeToString(p.getString("login", "").getBytes("UTF-8"), android.util.Base64.NO_WRAP));
        if (from > 0) h.setRequestProperty("Range", "bytes=" + from + "-");
        return h;
    }
    private static byte[] body(HttpURLConnection h) throws IOException {
        if (h.getResponseCode() != 200) throw new IOException("answered " + h.getResponseCode());
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (InputStream in = h.getInputStream()) { byte[] b = new byte[8192]; for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n); }
        return o.toByteArray();
    }
    private static String path(String rel) {
        StringBuilder s = new StringBuilder();
        for (String p : rel.split("/")) s.append(s.length() > 0 ? "/" : "").append(android.net.Uri.encode(p));
        return s.toString();
    }
    private static long free(File dir) {
        while (dir != null && !dir.exists()) dir = dir.getParentFile();      // StatFs throws on a folder that is not there
        try { return dir == null ? 0 : new android.os.StatFs(dir.getPath()).getAvailableBytes(); } catch (RuntimeException e) { return 0; }
    }
    static String mb(long b) { return Math.max(1, Math.round(b / 1048576.0)) + " MB"; }
    static String plain(String file) {
        int dot = file.lastIndexOf('.'), paren = file.indexOf('(');
        String base = dot > 0 ? file.substring(0, dot) : file;
        return paren > 1 && paren < base.length() ? base.substring(0, paren).trim() : base;
    }
}
