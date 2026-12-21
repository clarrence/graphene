package tv.graphene.ear;

import android.app.Service;
import android.content.Intent;
import android.os.*;
import android.util.Log;
import java.io.*;
import org.vosk.Model;
import org.vosk.Recognizer;

/**
 * Sound in, words out, on the stick. gra-phene binds while its own ear is open (two minutes after a key) and lets go
 * after; the model (about 175 MB in memory) lives only while it is held. The word list comes from gra-phene, in the
 * bind: the words of its orders, plus "[unk]" for anything else. Nothing heard is kept or logged, not even its length.
 *
 * Messages: 1 = hear: data "pcm" (16-bit little-endian 16 kHz mono bytes), replyTo; answer 2: data "text" ("" if nothing).
 * 3 = hear properly (specs/056): the same sound to Whisper tiny (no hint: it cost 6-10 s); answer 2 as above.
 * Whisper is loaded the first time it is asked (about 0.2 s) and let go with the rest. Nothing heard is kept or logged.
 */
public class Ear extends Service {
    private static final String MODEL = "vosk-model-small-en-us-0.15";
    private HandlerThread work;
    private Handler on;
    private volatile Model model;
    private volatile Recognizer rec;
    private volatile String grammar;
    private static final String WHISPER = "ggml-tiny-q5_1.bin";
    private long whisper;

    @Override public IBinder onBind(Intent i) {
        grammar = i.getStringExtra("words");
        work = new HandlerThread("ear", android.os.Process.THREAD_PRIORITY_URGENT_DISPLAY); work.start();   // Whisper's workers inherit this: at default it took 8-12 s beside gra-phene's drawing (specs/056)
        on = new Handler(work.getLooper()) {
            @Override public void handleMessage(Message m) {
                if (m.what != 1 && m.what != 3) return;
                String text = "";
                long at = SystemClock.elapsedRealtime();
                try { text = m.what == 1 ? hear(m.getData().getByteArray("pcm")) : deep(m.getData().getByteArray("pcm")); } catch (Throwable t) { Log.e("graphene-ear", "hear: " + t.getClass().getSimpleName()); }
                Log.w("graphene-ear", (m.what == 1 ? "vosk " : "whisper ") + (SystemClock.elapsedRealtime() - at) + " ms");
                Message back = Message.obtain(null, 2);
                Bundle b = new Bundle(); b.putString("text", text); back.setData(b);
                try { if (m.replyTo != null) m.replyTo.send(back); } catch (RemoteException gone) { }
            }
        };
        on.post(new Runnable() { @Override public void run() { try { ready(); } catch (Throwable t) { Log.e("graphene-ear", "load: " + t.getClass().getSimpleName()); } } });
        return new Messenger(on).getBinder();
    }

    @Override public boolean onUnbind(Intent i) {
        if (on != null) on.post(new Runnable() { @Override public void run() {
            if (rec != null) rec.close(); rec = null;
            if (model != null) model.close(); model = null;
            if (whisper != 0) Whisper.close(whisper); whisper = 0;
            Log.w("graphene-ear", "let go");
            work.quitSafely(); stopSelf();
        } });
        return false;
    }

    private void ready() throws IOException {
        if (rec != null) return;
        long t = SystemClock.elapsedRealtime();
        File dir = new File(getFilesDir(), MODEL);
        if (!new File(dir, "done").exists()) { unpack(MODEL, dir); new File(dir, "done").createNewFile(); }
        model = new Model(dir.getPath());
        rec = grammar != null ? new Recognizer(model, 16000f, grammar) : new Recognizer(model, 16000f);
        Log.w("graphene-ear", "ready in " + (SystemClock.elapsedRealtime() - t) + " ms");
    }

    private String hear(byte[] pcm) throws IOException {
        ready();
        rec.reset();
        for (int at = 0; at < pcm.length; at += 3200) {
            int n = Math.min(3200, pcm.length - at);
            byte[] c = new byte[n]; System.arraycopy(pcm, at, c, 0, n);
            rec.acceptWaveForm(c, n);
        }
        String json = rec.getFinalResult();
        int a = json.indexOf("\"text\" : \"");
        return a < 0 ? "" : json.substring(a + 10, json.lastIndexOf('"')).trim();
    }

    /** Whisper tiny: any words, slower (about 3 s for a short phrase on the stick). */
    private String deep(byte[] pcm) throws IOException {
        if (whisper == 0) {
            File f = new File(getFilesDir(), WHISPER);
            if (!f.exists() || f.length() < 1000000) { unpack(WHISPER, f); }
            whisper = Whisper.open(f.getPath());
            if (whisper == 0) return "";
        }
        float[] s = new float[pcm.length / 2];
        for (int i = 0; i < s.length; i++) s[i] = (short) ((pcm[2 * i] & 0xff) | (pcm[2 * i + 1] << 8)) / 32768f;
        // No hint: the order list as Whisper's prompt (990 characters) cost 6 to 10 s more per clip on the stick, and the words
        // came back right without it (measured 18 Dec 2026, specs/056).
        String text = Whisper.hear(whisper, s, null).trim();
        java.util.Arrays.fill(s, 0f);
        return text;
    }

    /** The model comes inside the app; the first time it is copied out to the app's own folder (about 68 MB, once). */
    private void unpack(String from, File to) throws IOException {
        String[] kids = getAssets().list(from);
        if (kids == null || kids.length == 0) {
            to.getParentFile().mkdirs();
            InputStream in = getAssets().open(from); OutputStream out = new FileOutputStream(to);
            byte[] b = new byte[65536]; for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
            in.close(); out.close(); return;
        }
        to.mkdirs();
        for (String k : kids) unpack(from + "/" + k, new File(to, k));
    }
}
