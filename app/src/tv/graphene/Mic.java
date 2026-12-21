package tv.graphene;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;
/**
 * The remote's held microphone feeds the on-stick Vosk and Whisper models. Clips are kept in memory only,
 * cleared after recognition, and never sent to another machine. F11/F12 remain local diagnostic paths.
 */
final class Mic {
    static volatile boolean on;
    private static volatile int level;          // loudest sample of the last tenth of a second, 0 to 32767
    private static volatile String what = "";   // which microphone answered, or why none did
    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final int KEEP = 16000 * 12;         // up to 12 s of samples, in memory only
    static volatile int again;                          // test runs: how many more times to listen

    /*
     * Listening for the couch (Laurie, 15 Dec 2026: "pipe it into Stremio and YouTube and everything else"). While the
     * launcher is in front the remote's microphone is open, and only the remote's. It gives nothing at all until
     * the mic button is held, so this hears a held button and never a room. Closed the moment we are not in front, and
     * opened only while the on-stick recognizer is bound. What was said is forgotten after it is handled.
     */
    static volatile boolean stay;                       // keep an ear open while we are in front (only if ALWAYS)
    /**
     * Laurie, 16 Dec 2026: the stick's microphone badge should not be up all the time. So the ear no longer opens while we are
     * in front or after a key: it opens when the stick offers the remote's microphone, which it does when the mic button is
     * held (HomeService's device listener), and shuts 6 s after (it was 20 until that evening: the badge was "still persistent"). true brings back the old way (open while in front).
     */
    static final boolean ALWAYS = false;
    static volatile int held;                           // samples so far from a held button; 0 when nobody is talking
    static volatile boolean asking;                     // the on-stick recognizer is turning it into words
    static final float[] WAVE = new float[48];          // how loud, tenth by tenth: the picture of the voice
    static volatile int waveAt;
    private static volatile Thread ear;
    private static AudioDeviceInfo remote(AudioManager am) {
        for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_INPUTS)) if (String.valueOf(d.getProductName()).contains("Remote")) return d;
        return null;
    }
    /**
     * Is this the remote? By its name, or sound that the stick gives no name to at all: with the button up the stick hands us
     * dead silence (every sample 0) from no named place, which is not speech. HDMI, USB and the stick's own sound have names.
     */
    private static boolean ours(AudioDeviceInfo d, int peak) {
        if (d == null) return peak > 0;
        return String.valueOf(d.getProductName()).contains("Remote") || d.getType() == 26;   // 26: Bluetooth LE
    }
    /**
     * Open for two minutes after a key and shut otherwise, so the stick's microphone badge is not up all day. ("Is anyone else
     * recording" is no sign of the mic button: the stock voice app records all day long. Measured 15 Dec 2026.)
     */
    static volatile long touched;
    private static boolean wanted() { return android.os.SystemClock.elapsedRealtime() - touched < (ALWAYS ? 120000L : watching ? 6000L : 20000L); }
    static void ear(final GridView v) {
        if (!ALWAYS) return;
        stay = true; touched = android.os.SystemClock.elapsedRealtime();
        start(v.getContext().getApplicationContext());
    }
    /**
     * A key in another app (seen by the Home helper, 16 Dec 2026): listen there too, for two minutes, as on the couch. The
     * words then show in a strip over that app (Over), and what is said is done from there.
     */
    static void away(android.content.Context c) {
        if (watching) { Hear.warm(c); return; }      // the button itself is watched for: no need to open on every key
        open(c);
    }
    /*
     * The gate (Laurie, 17 Dec 2026: "when ORO is open, any other microphone intercept should be in the manner of a gate. It should
     * be closed"). Oro listens for itself. While it is on the screen our ear stays shut and no strip is drawn; the press is
     * handed to Oro, which opens the microphone for it. Asked afresh at every press, so there is nothing to forget to undo.
     */
    static final String ORO = "tv.oro";
    static volatile boolean gate;
    private static android.content.Intent sing() {
        return new android.content.Intent("tv.oro.SING").setPackage(ORO).addFlags(android.content.Intent.FLAG_RECEIVER_FOREGROUND | android.content.Intent.FLAG_RECEIVER_REGISTERED_ONLY);
    }
    private static void open(android.content.Context c) {
        gate = !MainActivity.onScreen && HomeService.showing(ORO);
        if (gate) {
            touched = 0;                                   // and shut an ear left open from a moment ago
            Log.w("graphene-mic", "gate shut: passed on");
            c.sendBroadcast(sing());
            return;
        }
        touched = android.os.SystemClock.elapsedRealtime();
        Hear.warm(c);
        start(c.getApplicationContext());
    }
    /*
     * The button itself (16 Dec 2026, after Laurie said "do a backflip" and nothing heard). The stick never hands an app the mic
     * button, and it now lists the remote's microphone all day, so neither can open the ear. But the stick writes one
     * line or two in its own log at the moment the button goes down. With READ_LOGS granted from the Mac (adb shell pm grant tv.graphene
     * android.permission.READ_LOGS; undo: pm revoke), we follow those two tags and nothing else, keep none of it, and open the ear
     * then. So the microphone badge shows only while somebody is talking. Without the grant: the old way, after a key.
     */
    static volatile boolean watching;
    static void watch(android.content.Context c) {
        final android.content.Context cx = c.getApplicationContext();
        if (watching || cx.checkSelfPermission("android.permission.READ_LOGS") != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        watching = true;
        new Thread("button") {
            @Override public void run() {
                Process p = null;
                try {
                    p = Runtime.getRuntime().exec(new String[] {"logcat", "-b", "main", "-T", "1", "-v", "raw", "-s", "DeviceEvent:I", "com_amazon_devicecont..:I"});
                    java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()), 512);
                    Log.w("graphene-mic", "watching for the button");
                    long last = android.os.SystemClock.elapsedRealtime();
                    for (String l; (l = in.readLine()) != null; ) {
                        // Let go: only Oro wants to know, so that the microphone sign leaves with the button.
                        if (gate && l.contains("code: 322, action: 1")) { cx.sendBroadcast(sing().putExtra("up", true)); continue; }
                        if ((l.contains("code: 322, action: 0") || l.contains("mic_button_pressed")) && android.os.SystemClock.elapsedRealtime() - last > 400L) {      // both lines come, 6 ms apart
                            last = android.os.SystemClock.elapsedRealtime(); Log.w("graphene-mic", "button down"); open(cx);
                        }
                    }
                } catch (Throwable t) { Log.w("graphene-mic", "button watch ended: " + t.getClass().getSimpleName()); }
                finally { if (p != null) p.destroy(); watching = false; }
            }
        }.start();
    }
    private static void start(final android.content.Context cx) {
        if (on || ear != null) return;
        if (!Hear.there(cx)) {
            Log.e("graphene-mic", "on-stick speech helper is not installed");
            what = "On-telly voice helper unavailable";
            draw();
            MAIN.postDelayed(new Runnable() {
                @Override public void run() { if (what.equals("On-telly voice helper unavailable")) { what = ""; draw(); } }
            }, 8000L);
            return;
        }
        ear = new Thread() {
            @Override public void run() {
                AudioRecord r = null;
                try {
                    AudioManager am = (AudioManager) cx.getSystemService("audio");
                    // The stick often does not list the remote's microphone until its button is held (15 Dec 2026). So open first, as Oro
                    // does, and let the stick join the remote to us. Anything that did not come from the remote is thrown away unheard.
                    while (stay || wanted()) {
                    if (!wanted()) { Thread.sleep(400); continue; }
                    AudioDeviceInfo want = remote(am);
                    long open = android.os.SystemClock.elapsedRealtime();
                    int min = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    r = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, 16000));
                    if (want != null) r.setPreferredDevice(want);
                    r.startRecording();
                    short[] buf = new short[1600], kept = new short[KEEP];
                    Log.w("graphene-mic", "ear open");
                    int n = 0, quiet = 0, gone = 0, idle = 0;
                    boolean odd = false;
                    while (true) {
                        Thread.sleep(n > 0 ? 50 : 150);
                        if (gate) return;                  // Oro has come up: whatever was half heard is dropped
                        // The stock voice screen may cover us while the button is held; what is being said is still for us. So: a little grace.
                        if (!stay && !wanted() && n == 0 && ++gone > 8) return;
                        if (stay) gone = 0;
                        if (n == 0 && ++idle % 20 == 0) {       // every three seconds: has the remote come or gone? Then start again with it
                            if (!wanted() || want == null && touched > open + 2000L) break;     // a new key: the remote is awake, so ask for it afresh
                            AudioDeviceInfo is = remote(am);
                            if ((is == null) != (want == null) || is != null && is.getId() != want.getId()) break;
                        }
                        int got = r.read(buf, 0, buf.length, AudioRecord.READ_NON_BLOCKING), peak = 0;
                        for (int j = 0; j < got; j++) peak = Math.max(peak, Math.abs(buf[j]));
                        if (got > 0 && !ours(r.getRoutedDevice(), peak)) {
                            if (!odd && peak > 0) { odd = true; Log.w("graphene-mic", "sound not from the remote, ignored"); }
                            got = 0;
                        }
                        if (got > 0) {
                            int k = Math.min(got, KEEP - n); System.arraycopy(buf, 0, kept, n, k); n += k; quiet = 0;
                            WAVE[waveAt = (waveAt + 1) % WAVE.length] = peak / 32768f;
                            held = n; draw();
                            if (!stay) HomeService.hearing();
                        } else if (n > 0) quiet++;
                        if (n == 0 || quiet < 14 && n < KEEP) continue;      // 0.7 s of nothing after sound: the button was let go
                        Log.w("graphene-mic", "heard " + n + " samples");
                        String said = "";
                        if (n >= 6400) {
                            asking = true; draw();
                            said = words(kept, n);
                            asking = false;
                        }
                        java.util.Arrays.fill(kept, (short) 0);              // forgotten
                        final String words = said.startsWith("heard: ") ? said.substring(8, said.length() - 1) : said.equals("could not reach") ? null : "";
                        final boolean tap = n < 6400;
                        n = quiet = 0; held = 0;
                        while (r.read(buf, 0, buf.length, AudioRecord.READ_NON_BLOCKING) > 0) { }     // whatever came while we were away asking
                        MAIN.post(new Runnable() { @Override public void run() { GridView v = GridView.front; if (tap) { if (v != null) v.invalidate(); } else if (MainActivity.onScreen && v != null) v.heard(words); else HomeService.said(v, words); } });
                    }
                    r.release(); r = null;
                    Log.w("graphene-mic", "ear shut");
                    }
                } catch (Throwable t) {
                    Log.e("graphene-mic", "ear: " + t.getClass().getSimpleName());
                } finally {
                    if (r != null) r.release();
                    held = 0; asking = false; ear = null;
                }
            }
        };
        ear.start();
    }

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static void draw() { GridView f = GridView.front; if (f != null) f.postInvalidate(); }

    static void listen(final GridView v, final boolean wake) {
        if (on || ear != null) return;
        on = true; level = 0; what = "listening: hold the mic button and speak";
        new Thread() {
            @Override public void run() {
                AudioRecord r = null;
                try {
                    AudioManager am = (AudioManager) v.getContext().getSystemService("audio");
                    AudioDeviceInfo want = null;
                    for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
                        Log.w("graphene-mic", "input type=" + d.getType() + " name=" + d.getProductName());
                        if (String.valueOf(d.getProductName()).contains("Remote")) want = d;
                    }
                    int min = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    r = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000,
                            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, 3200));
                    if (want != null) Log.w("graphene-mic", "prefer remote=" + r.setPreferredDevice(want));
                    if (wake) {
                        String msg = am.getParameters("search_source_pid;search_source_serial;search_source_vid");
                        am.setParameters(msg);
                        Log.w("graphene-mic", "wake sent, " + msg.length() + " characters");
                    }
                    r.startRecording();
                    short[] buf = new short[1600], kept = new short[KEEP];
                    int n = 0, quiet = 0;
                    for (int i = 0; i < 300; i++) {
                        Thread.sleep(100);   // never wait on a sleeping microphone: take what is there
                        int got = r.read(buf, 0, buf.length, AudioRecord.READ_NON_BLOCKING), peak = 0;
                        for (int j = 0; j < got; j++) peak = Math.max(peak, Math.abs(buf[j]));
                        level = peak;
                        // sound only flows while the button is held, so "got > 0" is "someone is holding it"
                        if (got > 0) { int k = Math.min(got, KEEP - n); System.arraycopy(buf, 0, kept, n, k); n += k; quiet = 0; }
                        else if (n > 0 && ++quiet >= 8) break;      // 0.8 s of nothing after sound: the button was let go
                        if (n >= KEEP) break;
                        if (i == 1) {
                            AudioDeviceInfo from = r.getRoutedDevice();
                            what = from == null ? "no microphone" : from.getProductName() + " (type " + from.getType() + ")";
                            Log.w("graphene-mic", "routed=" + what);
                        }
                        v.postInvalidate();
                    }
                    r.stop();
                    Log.w("graphene-mic", "kept " + n + " samples");
                    if (n < 8000) what = n == 0 ? "heard nothing: no sound came from the remote" : "";
                    else what = words(kept, n);
                    Log.w("graphene-mic", "result: " + what.length() + " characters");     // never the words themselves: children use this telly
                } catch (Throwable t) {
                    what = "could not hear";
                    Log.e("graphene-mic", t.toString());
                } finally {
                    if (r != null) r.release();
                    on = false;
                    v.postInvalidate();
                    if (again > 0) { again--; try { Thread.sleep(3500); } catch (InterruptedException e) { } listen(v, false); }
                }
            }
        }.start();
    }

    /** Vosk first; if it is unsure, the same in-memory clip goes to Whisper on the stick. */
    static String words(short[] kept, int n) {
        String here = Hear.ask(kept, n, 4000);
        // Sure means: no unknown word, and the words mean something (a word dropped from "how many sleeps" left nonsense: 16 Dec 2026).
        boolean sure = understood(here);
        if (sure) { Log.w("graphene-mic", "words from the stick (vosk)"); return "heard: \u201c" + here + "\u201d"; }
        String deep = Hear.deep(kept, n, 30000);
        if (deep != null) deep = deep.replaceAll("^[\\s.!?,]+|[\\s.!?,]+$", "");
        boolean deepSure = understood(deep);
        if (deepSure) { Log.w("graphene-mic", "words from the stick (whisper)"); return "heard: \u201c" + deep + "\u201d"; }
        if (deep != null && !deep.isEmpty() && deep.charAt(0) != '[' && deep.charAt(0) != '(') return "heard: \u201c" + deep + "\u201d";
        if (here != null && !here.isEmpty() && !here.contains("[unk]")) return "heard: \u201c" + here + "\u201d";
        Log.w("graphene-mic", "no on-stick words");
        return here == null ? "could not reach" : "heard: \u201c[unsure]\u201d";
    }

    private static boolean understood(String words) {
        return words != null && !words.isEmpty() && !words.contains("[unk]") && words.charAt(0) != '['
                && (Friend.isFriend(words) || Celestial.index(words) >= 0 || !Voice.of(words).verb.equals("none"));
    }

    static void draw(Canvas g, int ink) {
        if (!on && what.length() == 0) return;
        P.setColor(ink);
        P.setTextSize(34f);
        g.drawText(what, 96f, 984f, P);
        if (on) g.drawRect(96f, 1000f, 96f + 1728f * level / 32768f, 1016f, P);
    }
}
