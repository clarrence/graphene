package tv.graphene;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.*;

/**
 * gra-phene's side of the ear on the stick (tv.graphene.ear, specs/051). Held while our own ear is open, so its model is in
 * memory only then. It uses only the stick's Vosk and Whisper models. Nothing here keeps or logs words.
 */
final class Hear {
    private static volatile Messenger to;
    private static ServiceConnection link;
    private static boolean held;

    static boolean there(Context c) {
        try { c.getPackageManager().getPackageInfo("tv.graphene.ear", 0); return true; } catch (Exception none) { return false; }
    }

    static synchronized void hold(Context c) {
        if (held || !there(c)) return;
        link = new ServiceConnection() {
            @Override public void onServiceConnected(ComponentName n, IBinder b) { to = new Messenger(b); }
            @Override public void onServiceDisconnected(ComponentName n) { to = null; }
        };
        Intent i = new Intent().setClassName("tv.graphene.ear", "tv.graphene.ear.Ear").putExtra("words", Voice.grammar());
        try { held = c.getApplicationContext().bindService(i, link, Context.BIND_AUTO_CREATE); } catch (RuntimeException refused) { held = false; }
    }

    // Kept in memory for ten minutes after the last key, here or in another app; loading takes 3 to 10 s, so holding it only for
    // the first word would miss that word.
    private static final android.os.Handler later = new android.os.Handler(Looper.getMainLooper());
    private static Context app;
    private static final Runnable cool = new Runnable() { @Override public void run() { letGo(app); } };
    static void warm(Context c) { app = c.getApplicationContext(); hold(app); later.removeCallbacks(cool); later.postDelayed(cool, 600000L); }

    static synchronized void letGo(Context c) {
        if (!held) return;
        try { c.getApplicationContext().unbindService(link); } catch (RuntimeException gone) { }
        held = false; to = null;
    }

    /** The words, "" for nothing, or null when there is no ear on the stick or it did not answer in time. */
    static String ask(short[] s, int n, long ms) { return ask(s, n, ms, 1); }
    /** The same sound to Whisper on the stick (specs/056): any words, about 3 s. */
    static String deep(short[] s, int n, long ms) { return ask(s, n, ms, 3); }
    private static String ask(short[] s, int n, long ms, int what) {
        Messenger m = to;
        if (m == null) return null;
        byte[] b = new byte[n * 2];
        for (int i = 0; i < n; i++) { b[2 * i] = (byte) s[i]; b[2 * i + 1] = (byte) (s[i] >> 8); }
        final String[] got = {null};
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        Message q = Message.obtain(null, what);
        Bundle d = new Bundle(); d.putByteArray("pcm", b); q.setData(d);
        q.replyTo = new Messenger(new Handler(Looper.getMainLooper()) {
            @Override public void handleMessage(Message a) { got[0] = a.getData().getString("text"); done.countDown(); }
        });
        try { m.send(q); done.await(ms, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (Exception lost) { }
        java.util.Arrays.fill(b, (byte) 0);
        return got[0];
    }
}
