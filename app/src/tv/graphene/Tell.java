package tv.graphene;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;

/**
 * The Mac tells us things: the NTS guess (specs/037) and the bookshelf's numbers for the toad room. It is a
 * broadcast, and only a sender holding DUMP is heard: adb's shell has that, an ordinary app cannot have it.
 * The real stick refuses the Mac entry to our folder (measured 14 Dec 2026), so a file was not possible there.
 * We only listen and keep the last line of each. We ask nothing.
 *   adb shell am broadcast -a tv.graphene.TELL --es guess "seconds|NTS 1|artist - title|show"
 */
final class Tell {
    private static boolean on;
    static volatile long pretendMs;
    static volatile boolean pip;      // a test: lay the shelf out as if a small picture were up
    static volatile float cloud = -1f, rain = -1f;      // a test of the painted sky only; the words keep telling the truth
    static void listen(Context app) {
        if (on) return;
        on = true;
        app.registerReceiver(new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                SharedPreferences.Editor e = c.getSharedPreferences("tell", 0).edit();
                if (i.hasExtra("guess")) e.putString("guess", i.getStringExtra("guess"));
                if (i.hasExtra("toad")) e.putString("toad", i.getStringExtra("toad"));
                // The Shard's game server (spec 059): "address:port|name:password". An empty string forgets it.
                if (i.hasExtra("shard")) {
                    String[] s = String.valueOf(i.getStringExtra("shard")).split("\\|", 2);
                    c.getSharedPreferences("fetch", 0).edit().putString("host", s[0].length() > 0 ? s[0] : Fetch.HOST)
                            .putString("login", s.length > 1 ? s[1] : "").apply();
                }
                // Test (spec 059): fetch one Shard game without the shelf, for tellies with no RetroArch. Logged as "fetch:".
                //   adb shell am broadcast -a tv.graphene.TELL --es fetch "//shard/ps1/Crash Bash (USA).chd"
                if (i.hasExtra("list")) Fetch.refresh(c, new Runnable() { public void run() { android.util.Log.w("graphene", "fetch: list state " + Fetch.state + ", " + Fetch.listed(c, "ps1").size() + " ps1 games"); } });
                if (i.hasExtra("fetch")) {
                    final String mark = i.getStringExtra("fetch");
                    final long t0 = android.os.SystemClock.uptimeMillis();
                    Fetch.go(c, mark, new Runnable() { public void run() {
                        android.util.Log.w("graphene", "fetch: " + mark + " state " + Fetch.state + " here " + new java.io.File(Fetch.local(mark)).exists()
                                + " in " + (android.os.SystemClock.uptimeMillis() - t0) + " ms  " + Fetch.line);
                    } });
                }
                if (i.hasExtra("saves")) new Thread() { public void run() { Fetch.saves(c); android.util.Log.w("graphene", "fetch: saves swapped"); } }.start();
                // Voice test (specs/030): where the Mac's listener is and its shared phrase, "192.168.0.NN:8765|phrase".
                // An empty string forgets it. `--ei ears N` makes the mic test listen N more times.
                if (i.hasExtra("hear")) e.putString("hear", i.getStringExtra("hear"));
                if (i.hasExtra("ears")) Mic.again = Math.max(0, Math.min(60, i.getIntExtra("ears", 0)));
                // A test: the sky (not the clock) runs this many minutes ahead until we are next restarted.
                //   adb shell am broadcast -a tv.graphene.TELL --ei pretend 420      (0 puts it back)
                if (i.hasExtra("pretend")) pretendMs = i.getIntExtra("pretend", 0) * 60000L;
                //   --ei cloud 60 --ei rain 120     the painted sky as if 60% cloud and 1.2 mm an hour; -1 puts each back
                if (i.hasExtra("cloud")) cloud = i.getIntExtra("cloud", -1) < 0 ? -1f : i.getIntExtra("cloud", 0) / 100f;
                if (i.hasExtra("rain")) rain = i.getIntExtra("rain", -1) < 0 ? -1f : i.getIntExtra("rain", 0) / 100f;
                // A test of what words do, without a voice: --es say "open youtube"
                // Test (specs/051): a short recording from the Mac, as if the remote had heard it. Same path as the remote's sound.
                // Test: wake the ear as the remote's microphone would (specs/051), wherever we are.  --ez wake true
                if (i.hasExtra("pip")) pip = i.getIntExtra("pip", 0) == 1;
                if (i.hasExtra("wake")) Mic.away(c);
                // Test (specs/051): what the stick's own ear makes of a recording, read back by the Mac. Test recordings only.
                //   adb shell am broadcast -a tv.graphene.TELL --es echo64 <base64>     (the words come back as the result data)
                if (i.hasExtra("echo64")) {
                    final byte[] b = android.util.Base64.decode(i.getStringExtra("echo64"), 0);
                    final BroadcastReceiver.PendingResult res = goAsync();
                    Hear.warm(c);
                    new Thread() { @Override public void run() {
                        short[] s = new short[b.length / 2];
                        for (int k = 0; k < s.length; k++) s[k] = (short) ((b[2 * k] & 0xFF) | (b[2 * k + 1] << 8));
                        String w = null;
                        for (int t = 0; t < 40 && w == null; t++) { w = Hear.ask(s, s.length, 4000); if (w == null) try { Thread.sleep(500); } catch (InterruptedException e) { } }
                        res.setResultData(String.valueOf(w)); res.finish();
                    } }.start();
                }
                if (i.hasExtra("pcm64")) {
                    final byte[] b = android.util.Base64.decode(i.getStringExtra("pcm64"), 0);
                    Mic.away(c);
                    new Thread() { @Override public void run() {
                        try { Thread.sleep(200); } catch (InterruptedException e) { }
                        short[] s = new short[b.length / 2];
                        for (int k = 0; k < s.length; k++) s[k] = (short) ((b[2 * k] & 0xFF) | (b[2 * k + 1] << 8));
                        String said = Mic.words(s, s.length);
                        final String w = said.startsWith("heard: ") ? said.substring(8, said.length() - 1) : said.equals("could not reach") ? null : "";
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() { @Override public void run() { GridView v = GridView.front; if (MainActivity.onScreen && v != null) v.heard(w); else HomeService.said(v, w); } });
                    } }.start();
                }
                if (i.hasExtra("jump") && GridView.front != null) GridView.front.post(new Runnable() { @Override public void run() { if (GridView.front != null) GridView.front.jumpNow(); } });
                if (i.hasExtra("say")) { final String w = i.getStringExtra("say"); if (MainActivity.onScreen && GridView.front != null) GridView.front.heard(w); else HomeService.said(GridView.front, w); }
                e.apply();
            }
        }, new IntentFilter("tv.graphene.TELL"), "android.permission.DUMP", null);
    }
    private Tell() {}
}
