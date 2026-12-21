package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Box covers for the games (Laurie, 16 Dec 2026: "select from the actual covers of the games"). They are files on the stick, put
 * there from the Mac, in graphene/covers, one for each game: the game's file name with .webp. None is in the app. They are read
 * one at a time off to the side, so moving is never held up; only the last thirty are kept. No picture: null, and the screen says the name instead.
 */
final class Covers {
    private static final String DIR = "/storage/emulated/0/graphene/covers/";
    private static final HashMap<String, Bitmap> HAVE = new HashMap<>();
    private static final HashMap<String, Long> USED = new HashMap<>();
    private static final HashSet<String> ASKED = new HashSet<>(), NONE = new HashSet<>();
    private static android.os.Handler off;

    static String key(String file) {
        int a = file.lastIndexOf('/') + 1, b = file.lastIndexOf('.');
        return file.substring(a, b > a ? b : file.length());
    }
    /** A fresh look for covers that were not there before: called when the games screen opens. */
    static synchronized void again() { NONE.clear(); names = null; }
    /*
     * A cover need not be named exactly like its game (17 Dec 2026: "Crash Bandicoot 1.chd" never met "Crash Bandicoot (USA).webp").
     * Only the letters and figures before any bracket count, and a last "1" may be missing on either side.
     */
    private static HashMap<String, String> names;
    static String plain(String n) {
        int a = n.indexOf('('), b = n.indexOf('[');
        if (b > 0 && (a < 1 || b < a)) a = b;
        return (a > 0 ? n.substring(0, a) : n).toLowerCase(java.util.Locale.UK).replaceAll("[^a-z0-9]", "");
    }
    private static synchronized File find(String k) {
        File f = new File(DIR + k + ".webp");
        if (f.length() > 0) return f;
        if (names == null) {
            names = new HashMap<>();
            String[] all = new File(DIR).list();
            if (all != null) for (String n : all) if (n.endsWith(".webp")) names.put(plain(n.substring(0, n.length() - 5)), n);
        }
        String p = plain(k), n = names.get(p);
        if (n == null) n = names.get(p.endsWith("1") ? p.substring(0, p.length() - 1) : p + "1");
        return n == null ? f : new File(DIR + n);
    }
    static synchronized void drop() { HAVE.clear(); USED.clear(); }
    /** The covers' width on the stick: what the Mac makes, and what a picture from the Shard is shrunk to (19 Dec 2026). */
    static final int WIDTH = 240;
    /** Is there already a cover for this game, by any of the names find() accepts? */
    static synchronized boolean has(String file) { return find(key(file)).length() > 0; }
    /** Where a new cover for this game goes. */
    static File fileFor(String file) { return new File(DIR + key(file) + ".webp"); }

    static synchronized Bitmap get(final String file, final View v) {
        final String k = key(file);
        Bitmap b = HAVE.get(k);
        if (b != null) { USED.put(k, android.os.SystemClock.uptimeMillis()); return b; }
        if (NONE.contains(k) || !ASKED.add(k)) return null;
        if (off == null) { android.os.HandlerThread t = new android.os.HandlerThread("covers"); t.start(); off = new android.os.Handler(t.getLooper()); }
        off.post(new Runnable() { @Override public void run() {
            Bitmap got = null;
            try { File f = find(k); if (f.length() > 0 && f.length() < 400000) got = BitmapFactory.decodeFile(f.getPath()); } catch (Throwable bad) { }
            synchronized (Covers.class) {
                ASKED.remove(k);
                if (got == null) NONE.add(k);
                else {
                    if (HAVE.size() >= 30) { String old = null; long t = Long.MAX_VALUE; for (String q : HAVE.keySet()) { Long u = USED.get(q); if (u == null || u < t) { t = u == null ? 0 : u; old = q; } } HAVE.remove(old); USED.remove(old); }
                    HAVE.put(k, got); USED.put(k, android.os.SystemClock.uptimeMillis());
                }
            }
            if (got != null) v.postInvalidate();
        } });
        return null;
    }
}
