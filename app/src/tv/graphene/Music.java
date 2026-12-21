package tv.graphene;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import java.util.List;

/**
 * What is playing, from the one shelf app that is playing it. Read on coming back, on the minute, and
 * after a media key; never while drawing. Old state is never shown as new: "paused 3 min" is the
 * session's own clock. See specs/011-music.md.
 */
final class Music {
    MediaController now;                  // the session we last found; the window hands it the remote's media keys
    String line = "";                     // the words for the shelf; empty means draw nothing
    boolean playing;                      // the session we found is playing right now
    static int seen = -2;                 // sessions the ear counted when first allowed: -2 never, -1 refused
    static String last = "";              // the last line read, for the dump
    String again;                         // no session, but we heard this shelf app playing before it shut its player: OK opens it again

    /*
     * The memory (13 Dec 2026). YouTube shuts its player the moment it leaves the screen, so by the time we are
     * back in front there is no session left to read. So we listen while we are away: Android tells us when a
     * shelf app's player starts, changes its title, stops or goes, and we keep the last title and when it stopped.
     * Nothing is asked on a clock; with no player running nothing here runs. Lost if our process is closed.
     */
    static String leftPkg, leftTitle;     // the shelf app last heard playing, and what
    static long leftAt;                   // when it stopped or went (elapsedRealtime)
    private static boolean live, watching;
    private static final java.util.ArrayList<Object> known = new java.util.ArrayList<Object>();
    // The players themselves are held here. Without a hold Android clears a player object away, and its news stops
    // coming without a word (found on the stick, 14 Dec 2026: no change was ever heard).
    private static final java.util.ArrayList<MediaController> held = new java.util.ArrayList<MediaController>();

    static void watch(final Context c) {
        if (watching) return;
        try {
            MediaSessionManager m = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            m.addOnActiveSessionsChangedListener(new MediaSessionManager.OnActiveSessionsChangedListener() {
                @Override public void onActiveSessionsChanged(List<MediaController> all) { hear(all); }
            }, new ComponentName(c, Ear.class));
            watching = true;
            hear(sessions(c));
        } catch (SecurityException refused) { }
    }

    private static void hear(List<MediaController> all) {
        try { hearAll(all); } catch (RuntimeException ignore) { }   // a player dying mid-read must never take the launcher down
    }

    private static void hearAll(List<MediaController> all) {
        for (int i = 0; all != null && i < all.size(); i++) {
            final MediaController mc = all.get(i);
            if (known.contains(mc.getSessionToken())) continue;
            boolean ours = false;
            for (int t = 0; t < Apps.TILES.length; t++) ours |= Apps.TILES[t][0].equals(mc.getPackageName());
            if (!ours) continue;
            known.add(mc.getSessionToken());
            held.add(mc);
            mc.registerCallback(new MediaController.Callback() {
                @Override public void onPlaybackStateChanged(PlaybackState s) { note(mc, false); }
                @Override public void onMetadataChanged(MediaMetadata m) { note(mc, false); }
                @Override public void onSessionDestroyed() { known.remove(mc.getSessionToken()); held.remove(mc); note(mc, true); }
            });
            note(mc, false);
        }
    }

    private static void note(MediaController mc, boolean gone) {
        PlaybackState s = gone ? null : mc.getPlaybackState();
        int st = s == null ? PlaybackState.STATE_NONE : s.getState();
        String pkg = mc.getPackageName();
        if (st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING) {
            MediaMetadata md = mc.getMetadata();
            String title = md == null ? null : md.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (title == null && md != null) title = md.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
            if (title != null || !pkg.equals(leftPkg)) leftTitle = title;
            leftPkg = pkg;
            live = true;
        } else if (live && pkg.equals(leftPkg)) {
            live = false;
            leftAt = SystemClock.elapsedRealtime();
            if (!gone) {      // whatever it calls the stop: YouTube passes through another state on its way to "paused"
                pausedBy = mc; pausedAt = leftAt;
                if (KEEP_ON && leftAt - homeAt < 3000) resume();
            }
        }
    }

    /*
     * Keep it playing (Laurie, 14 Dec 2026: "youtube still stops when quit"). Measured on the stick: on Home the
     * stock home shows for a moment, YouTube pauses itself, and we arrive about 0.3 s later. So: a shelf player that
     * was playing, and paused within three seconds of a Home press (the gap was 0.3 to 1.4 s in five tries), is told to play again, once. A pause the
     * person made themself, earlier than that, is left alone. YouTube must also be set to keep its player on Home
     * (its own setting, General, Background playback: "Only audio (by pressing HOME)"), or there is nothing left to tell.
     */
    static final boolean KEEP_ON = true;
    private static MediaController pausedBy;
    private static long pausedAt, homeAt = -100000L;
    static Runnable heard;                // the view's: look at the players again

    /** The Home helper has just answered a press. */
    static void cameHome() {
        homeAt = SystemClock.elapsedRealtime();
        later.removeCallbacks(hush); later.postDelayed(hush, 500); later.postDelayed(hush, 2500);
        if (KEEP_ON && pausedBy != null && homeAt - pausedAt < 3000) resume();
    }

    private static final android.os.Handler later = new android.os.Handler(android.os.Looper.getMainLooper());
    /**
     * Only things people listen to carry on. A film told to play after its screen has gone is "a crazy glitchy mess"
     * (Laurie, 16 Dec 2026: Stremio; until then every shelf app was told).
     */
    private static boolean listening(String pkg) {
        return pkg.equals("app.smarttube.fdroid") || pkg.equals("nl.sanderjanssen.ntstv") || pkg.startsWith("com.bandcamp");
    }
    /** A film app still playing behind us after Home is paused: twice, as it may be busy leaving the first time. */
    private static final Runnable hush = new Runnable() {
        @Override public void run() {
            for (int i = 0; i < held.size(); i++) try {
                MediaController mc = held.get(i);
                PlaybackState ps = mc.getPlaybackState();
                if (mc.getPackageName().startsWith("com.stremio") && ps != null && (ps.getState() == PlaybackState.STATE_PLAYING || ps.getState() == PlaybackState.STATE_BUFFERING)) {
                    mc.getTransportControls().pause();
                    android.util.Log.w("graphene", "film paused: its screen has gone");
                }
            } catch (RuntimeException gone) { }
        }
    };
    private static void resume() {
        final MediaController mc = pausedBy;
        pausedBy = null;
        if (!listening(mc.getPackageName())) return;
        // Kids mode: a grown-up's app is not started again behind a child's screen (spec 046).
        try { if (Apps.LOCK && !Apps.kidsMay(mc.getPackageName())) return; } catch (RuntimeException gone) { return; }
        // Not at once: told to play while it is still leaving the screen, YouTube does not answer (tried on the stick).
        later.postDelayed(new Runnable() {
            @Override public void run() {
                android.util.Log.w("graphene", "keep on: play " + mc.getPackageName());
                try { mc.getTransportControls().play(); } catch (RuntimeException gone) { }
                if (heard != null) heard.run();
            }
        }, 900);
    }

    /**
     * Dismiss PiP / stop non-playing sessions (Laurie, 14 Dec 2026: "a button to turn off picture in picture",
     * "ruthless app killer of anything not playing"). Sends stop to every held session. A playing session gets
     * pause first, then stop — SmartTube exits PiP when stopped. An already-paused or stopped session is told to
     * stop again (harmless), which lets the app release its player.
     */
    void stopAll() {
        for (int i = 0; i < held.size(); i++) {
            try {
                MediaController mc = held.get(i);
                MediaController.TransportControls tc = mc.getTransportControls();
                PlaybackState ps = mc.getPlaybackState();
                if (ps != null && (ps.getState() == PlaybackState.STATE_PLAYING || ps.getState() == PlaybackState.STATE_BUFFERING))
                    tc.pause();
                tc.stop();
            } catch (RuntimeException gone) { }
        }
        now = null; playing = false; line = ""; again = null;
        live = false; pausedBy = null;
        if (heard != null) heard.run();
    }

    /** Has this app a player open, playing or not? */
    static boolean has(Context c, String pkg) {
        try { for (MediaController mc : sessions(c)) if (pkg.equals(mc.getPackageName())) return true; } catch (RuntimeException refused) { }
        return false;
    }

    /** How many sessions can be seen. Logged once by the ear when it is first allowed. */
    static int count(Context c) {
        try { return sessions(c).size(); } catch (SecurityException refused) { return -1; }
    }

    private static List<MediaController> sessions(Context c) {
        MediaSessionManager m = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
        return m.getActiveSessions(new ComponentName(c, Ear.class));
    }

    /** Look again. width and paint cut the title to the shelf. */
    void read(Context c, TextPaint paint, float width) {
        MediaController was = now;
        now = null;
        playing = false;
        line = "";
        again = null;
        try { find(c, paint, width, was); } catch (SecurityException refused) { line = "music: listener off"; }
        last = line;
    }

    private void find(Context c, TextPaint paint, float width, MediaController was) {
        List<MediaController> all = sessions(c);
        String name = null;
        PlaybackState s = null;
        int best = 0;
        for (int i = 0; i < all.size(); i++) {
            MediaController mc = all.get(i);
            PlaybackState ps = mc.getPlaybackState();
            if (ps == null) continue;
            int st = ps.getState();
            // Playing beats paused. Live radio has no pause: NTS reports "none" once it is stopped, so an app
            // we last saw playing is remembered, or the second press could never start it again.
            int rank = st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING ? 2
                    : st == PlaybackState.STATE_PAUSED
                      || was != null && was.getSessionToken().equals(mc.getSessionToken()) ? 1 : 0;
            if (rank <= best) continue;
            for (int t = 0; t < Apps.TILES.length; t++)            // only shelf apps: the rest are not ours to tell
                if (Apps.TILES[t][0].equals(mc.getPackageName())) {
                    name = Apps.TILES[t].length > 3 ? Apps.TILES[t][3] : mc.getPackageName();
                    now = mc; s = ps; best = rank;
                }
        }
        if (now == null) {
            // Nothing to read now. If we heard a shelf app playing before its player went, say so, with how long ago.
            long min = (SystemClock.elapsedRealtime() - leftAt) / 60000L;
            if (leftPkg == null || live || min > 360) return;
            for (int t = 0; t < Apps.TILES.length; t++)
                if (Apps.TILES[t][0].equals(leftPkg)) name = Apps.TILES[t].length > 3 ? Apps.TILES[t][3] : leftPkg;
            if (name == null) return;
            again = leftPkg;
            String head = leftTitle == null || leftTitle.length() == 0 ? name : name + ": " + leftTitle;
            String tail = "  \u00b7  stopped" + (min < 1 ? "" : min < 60 ? " " + min + " min" : " " + min / 60 + " h");
            line = TextUtils.ellipsize(head, paint, width - paint.measureText(tail), TextUtils.TruncateAt.END) + tail;
            return;
        }
        playing = best == 2;
        MediaMetadata md = now.getMetadata();
        String title = md == null ? null : md.getString(MediaMetadata.METADATA_KEY_TITLE);
        if (title == null && md != null) title = md.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        String state = "playing";
        if (best == 1) {
            long min = (SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime()) / 60000L;
            state = (s.getState() == PlaybackState.STATE_PAUSED ? "paused" : "stopped")
                    + (min < 1 ? "" : min < 60 ? " " + min + " min" : " " + min / 60 + " h");
        }
        String head = title == null || title.length() == 0 ? name : name + ": " + title;
        String tail = "  \u00b7  " + state;
        String g = playing && NTS.equals(now.getPackageName()) ? guess(c) : "";
        line = TextUtils.ellipsize(head, paint, width - paint.measureText(tail), TextUtils.TruncateAt.END) + tail;
        if (g.length() > 0) line = TextUtils.ellipsize(line + g, paint, 1080f, TextUtils.TruncateAt.END).toString();   // room left for the foot's icon
    }

    /*
     * The track on NTS, as a GUESS (specs/037; Laurie, 14 Dec 2026: "yes build it"). NTS does not say what it
     * plays. The Mac listens to NTS's public stream, asks a recogniser, and tells us one line
     * over adb (a broadcast only adb may send): "seconds|NTS 1|artist - title|show". We ask the internet nothing. It is shown as a guess with its
     * age, and not at all once it is five minutes old (law 7). We cannot know which NTS channel is on the telly:
     * the line says which one the Mac heard.
     */
    private static final String NTS = "nl.sanderjanssen.ntstv";
    private static String guess(Context c) {
        try {
            String told = c.getSharedPreferences("tell", 0).getString("guess", null);   // from HomeService's receiver
            if (told == null) return "";
            String[] p = told.split("\\|", -1);
            long min = (System.currentTimeMillis() / 1000L - Long.parseLong(p[0])) / 60L;
            if (min < 0 || min > 5 || p.length < 3) return "";
            String age = min < 1 ? "just now" : min + " min ago";
            return "  \u00b7  " + p[1] + " guess, " + age + ": " + (p[2].length() == 0 ? "no match" : p[2]);   // the age first: a long title must not cut it off
        } catch (Exception unreadable) { return ""; }
    }
}
