package tv.graphene;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

/**
 * The Home button. Fire OS always opens its own home screen; nothing without root can stop that.
 * Android tells this service when that screen appears, and it puts gra-phene back on top.
 * It only listens to the two home packages (res/xml/home_service.xml) and reads nothing on screen.
 * Off until someone switches it on; the undo is in specs/003-home-and-back.md.
 */
public final class HomeService extends AccessibilityService {
    private long last, quietUntil, settings, launched;   // settings: when their Settings screen was last seen
    private int recent;                        // redirects close together
    private boolean stockFront;                // the last thing we heard was the stock home arriving

    /*
     * Measured on the stick, 12 Dec 2026. With its content blocked at DNS, the stock home sits on an
     * error page and re-announces its window every few seconds: three in seven seconds were logged.
     * Each one looked like a Home press, which broke two things at once. Settings got covered by us
     * a second after it opened, and three "presses" in eight seconds muted Home for thirty. Two
     * guards below tell churn from a real press, and neither reads anything on screen.
     */
    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence name = e.getClassName();
        if (name == null) return;
        String screen = name.toString();
        long now = SystemClock.uptimeMillis();
        later.removeCallbacks(pressed);   // a window opened: the ordinary path below deals with this press
        if (screen.indexOf("HomeActivity") < 0) {
            // Settings lives in the same package as the home screen, so we hear it open. Note when.
            if (screen.indexOf("Settings") >= 0) settings = now;
            return;
        }
        // Guard one. If we are still the screen in front, this is one of two things, and right now
        // they look identical: the home churning underneath us, or a Home press whose onPause has
        // not reached us yet. Pressing Home always pauses us; churn never does. So do not decide
        // now — ask again in a moment, and let the pause be the thing that tells them apart.
        // (Android almost certainly pauses us first, which is the straight path below. This covers
        // the case where it does not. The stock launcher only exists on the real stick, so neither
        // order can be tried on the virtual telly: the cost of being wrong is the Home button
        // appearing dead, which is the fault this whole change exists to fix.)
        stockFront = true;
        if (MainActivity.onScreen) { later.removeCallbacks(settle); later.postDelayed(settle, 250); return; }
        consider(now);
    }

    private final android.os.Handler later = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable settle = new Runnable() {
        @Override public void run() { consider(SystemClock.uptimeMillis()); }
    };

    /** The home screen is up and we are not. Is this a press worth answering? */
    private void consider(long now) {
        // Still in front after waiting: nothing paused us, so that was churn, not a press.
        if (MainActivity.onScreen) return;
        // Guard two: she opened Settings a moment ago and the home churned under it. Leave her be.
        if (now - settings < 4000) return;
        if (now < quietUntil) return;
        // Three presses inside eight seconds is someone asking for the stock home on purpose.
        // Count every press, including ones too close together to act on, or a fast triple-tap
        // would never reach three.
        android.util.Log.w("graphene", "home via=window dt=" + (now - last) + " recent=" + recent + " sinceLaunch=" + (now - launched));
        Music.cameHome();
        // One press can announce itself twice, and the second announcement used to be counted as a second press:
        // two honest presses then read as three, and Home went quiet for thirty seconds (13 Dec 2026). An
        // announcement within half a second of our own answer is that same press, and is not counted at all.
        if (now - launched < 500) return;
        recent = now - last < 8000 ? recent + 1 : 1;
        last = now;
        if (recent >= 3) { recent = 0; quietUntil = now + 30000; return; }
        stockFront = false;
        try {
            launched = now;
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException refused) {
            quietUntil = now + 30000;          // the system said no; do not crash, do not nag
        }
    }

    /*
     * Home pressed while the stock home is already in front opens no window, so nothing above ever hears it
     * (specs/020 section 4: the press that "only makes a tone"). So we also ask to see the key. We never
     * swallow it. We wait a moment: if a window opens, that was an ordinary press and the code above
     * answers it. If none does and we are not in front, the stock home was already there: come back.
     * Not yet known: whether Fire OS lets the Home key reach here at all. The log line says, on the stick.
     */
    @Override
    protected boolean onKeyEvent(android.view.KeyEvent k) {
        if (++keys == 1 || keys % 40 == 0) android.util.Log.w("graphene", "keys seen by the helper: " + keys);
        if (k.getKeyCode() == android.view.KeyEvent.KEYCODE_HOME && k.getAction() == android.view.KeyEvent.ACTION_DOWN
                && k.getRepeatCount() == 0) {
            android.util.Log.w("graphene", "home key seen");
            later.removeCallbacks(pressed);
            later.postDelayed(pressed, 600);
        }
        // In another app (16 Dec 2026): a key wakes the ear there too (Mic.away). Back while a spoken order waits takes it back.
        if (k.getAction() == android.view.KeyEvent.ACTION_DOWN && !MainActivity.onScreen && k.getKeyCode() != android.view.KeyEvent.KEYCODE_HOME) {
            if (k.getKeyCode() == android.view.KeyEvent.KEYCODE_BACK && GridView.front != null && GridView.front.dropOrder()) {
                if (over != null) over.show("", "Left alone");
                return true;
            }
            Mic.away(this);
        }
        return false;
    }

    private final Runnable pressed = new Runnable() {
        @Override public void run() {
            long now = SystemClock.uptimeMillis();
            // Only when the stock home was the last thing heard, never during the quiet thirty seconds,
            // never just after their Settings opened. Presses are counted as consider() counts them, so
            // three in a row still mean "leave me on the stock home".
            if (!stockFront || MainActivity.onScreen || now < quietUntil || now - settings < 4000) return;
            android.util.Log.w("graphene", "home via=key dt=" + (now - last) + " recent=" + recent + " sinceLaunch=" + (now - launched));
            Music.cameHome();
            if (now - launched < 500) return;
            recent = now - last < 8000 ? recent + 1 : 1;
            last = now;
            if (recent >= 3) { recent = 0; quietUntil = now + 30000; return; }
            stockFront = false;
            try {
                launched = now;
                startActivity(new Intent(HomeService.this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException refused) {
                quietUntil = now + 30000;
            }
        }
    };

    /*
     * The floating picture (15 Dec 2026, Laurie). Android tells a helper like this one which windows are on the screen. We
     * ask two things only: is one of them a floating picture, and where are its edges. Never what it shows.
     */
    private static HomeService me;
    static android.graphics.Rect pip() {
        if (me == null) return null;
        try {
            // Android keeps the last answer and only forgets it when a window event arrives, and we hear almost none (two packages).
            // Handing it our own settings again makes it forget (found on the stick: it said "floating" two seconds after it was not).
            me.setServiceInfo(me.getServiceInfo());
            for (android.view.accessibility.AccessibilityWindowInfo w : me.getWindows())
                if (w.isInPictureInPictureMode()) { android.graphics.Rect r = new android.graphics.Rect(); w.getBoundsInScreen(r); return r.isEmpty() ? null : r; }
        } catch (RuntimeException refused) { }
        return null;
    }

    /** Is this app's window on the screen? The same list of windows; only the owner's name is read. */
    static boolean showing(String pkg) {
        final HomeService h = me;
        if (h == null) return false;
        try {
            h.setServiceInfo(h.getServiceInfo());
            for (android.view.accessibility.AccessibilityWindowInfo w : h.getWindows()) {
                android.view.accessibility.AccessibilityNodeInfo n = w.getRoot();
                if (n != null && pkg.contentEquals(String.valueOf(n.getPackageName()))) return true;
            }
        } catch (RuntimeException refused) { }
        return false;
    }

    /**
     * Close it, then open next (or come back to the couch). Nothing can close another app's picture directly: pausing and
     * stopping leave it up (tried). What works, tried on the stick 15 Dec 2026: open YouTube, which takes its picture back
     * to full size, press Back once, which ends the video, and leave. YouTube's own history keeps the place. About two seconds.
     */
    static boolean shutPip(final Intent next) {
        final HomeService h = me;
        if (h == null || h.closing || pip() == null) return false;
        Intent tube = h.getPackageManager().getLeanbackLaunchIntentForPackage("app.smarttube.fdroid");
        if (tube == null) return false;
        h.closing = true;
        h.launched = SystemClock.uptimeMillis();
        try { h.startActivity(tube.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException refused) { h.closing = false; return false; }
        h.later.postDelayed(new Runnable() {
            int waits;
            @Override public void run() {
                if (pip() != null && ++waits < 25) { h.later.postDelayed(this, 80); return; }     // not full size yet
                final boolean full = pip() == null;
                h.later.postDelayed(new Runnable() {
                    int backs;
                    @Override public void run() {
                        // A Back pressed while it is still growing to full size is lost, so its player is the judge: still there, press again.
                        if (full && backs < 4 && Music.has(h, "app.smarttube.fdroid")) { backs++; h.performGlobalAction(GLOBAL_ACTION_BACK); h.later.postDelayed(this, 600); return; }
                        android.util.Log.w("graphene", "picture closed: full=" + full + " waits=" + waits + " backs=" + backs);
                        h.closing = false;
                        h.launched = SystemClock.uptimeMillis();
                        // The launcher goes underneath whatever is opened, or leaving that app would land in YouTube (seen 16 Dec 2026).
                        Intent us = new Intent(h, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        try { h.startActivity(us); if (next != null) h.startActivity(new Intent(next).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException refused) { }
                    }
                }, 450);
            }
        }, 300);
        return true;
    }
    private boolean closing;
    private int keys;

    /** Voice over another app: the strip shows the sound coming in, then the words and what will happen. */
    private Over over;
    static void hearing() {
        final HomeService h = me;
        if (h != null) h.later.post(new Runnable() { @Override public void run() { if (h.over == null) h.over = new Over(h); if (Mic.held > 0 && !Mic.gate && !MainActivity.onScreen) h.over.show(null, null); } });
    }
    /** Orders about the launcher's own screen (the sky, a person, good night) bring it forward first; the rest happen where she is. */
    static void said(GridView v, String words) {
        if (v != null && !v.isAttachedToWindow()) v = null;     // a screen that has gone: its timers would never run
        if (v == null) {                                        // no launcher screen in memory: open it, and it takes the words from there
            GridView.waiting = words; HomeService h = me;
            if (h != null) try { h.launched = SystemClock.uptimeMillis(); h.startActivity(new Intent(h, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException refused) { }
            return;
        }
        v.heard(words);
        HomeService h = me;
        Voice o = v.order;
        String verb = o == null ? "" : o.verb;
        if (verb.equals("sky") || verb.equals("person") || verb.equals("flip") || verb.equals("night") || verb.equals("toads") || verb.equals("life")) {
            if (h != null) { if (h.over != null) h.over.hide(); h.launched = SystemClock.uptimeMillis();
                try { h.startActivity(new Intent(h, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (RuntimeException refused) { } }
            return;
        }
        if (h == null) return;
        if (h.over == null) h.over = new Over(h);
        h.over.show(v.orderWords, v.orderSays);
    }
    private static boolean heardDevices;
    @Override public boolean onUnbind(Intent i) { me = null; if (over != null) over.hide(); return super.onUnbind(i); }

    /** Switched on: start listening for shelf apps' players, so we know what was on when one shuts as it leaves. */
    @Override
    protected void onServiceConnected() {
        me = this;
        android.util.Log.w("graphene", "helper flags " + Integer.toHexString(getServiceInfo().flags) + " caps " + getServiceInfo().getCapabilities());
        Music.watch(getApplicationContext());
        // Fire OS never hands this helper the remote's keys (flags 0x60 asked, nothing came: 16 Dec 2026). So in another app the ear
        // wakes on the remote's microphone itself: the stick lists it when the mic button is held.
        final android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
        if (heardDevices) return;          // once per process: a second switch-on must not add a second listener
        heardDevices = true;
        am.registerAudioDeviceCallback(new android.media.AudioDeviceCallback() {
            @Override public void onAudioDevicesAdded(android.media.AudioDeviceInfo[] ds) {
                for (android.media.AudioDeviceInfo d : ds) if (d.isSource()) {
                    android.util.Log.w("graphene", "sound source came: type " + d.getType() + (String.valueOf(d.getProductName()).contains("Remote") ? " (remote)" : ""));
                    if ((!Mic.ALWAYS || !MainActivity.onScreen) && String.valueOf(d.getProductName()).contains("Remote")) Mic.away(HomeService.this);
                }
            }
            @Override public void onAudioDevicesRemoved(android.media.AudioDeviceInfo[] ds) {
                for (android.media.AudioDeviceInfo d : ds) if (d.isSource()) android.util.Log.w("graphene", "sound source went: type " + d.getType());
            }
        }, later);
        Tell.listen(getApplicationContext());
        Mic.watch(this);
    }

    @Override
    public void onInterrupt() { }
}
