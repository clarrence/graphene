package tv.graphene;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

/**
 * The launcher's sounds, made from numbers when it comes on screen. No audio files.
 * Each plain sound is one sine wave whose pitch slides from a start to an end while it fades out.
 * A move now and then wears another voice (pluck, glass, felt, drop) or a baked echo and room; those are
 * made a moment later on a spare thread, and until they are ready the plain voice stands in.
 */
final class Sound implements Runnable {
    static final int MOVE = 0, BUMP = 1, LAND = 2, WRONG = 3, CLOSED = 4;
    private static final int RATE = 22050;

    // One row a sound: start pitch (Hz), end pitch (Hz), length (ms), loudness (0 to 100).
    // The soft set, picked by Laurie by ear over a brighter one (4 Dec 2026). Change a row, rebuild, listen.
    private static final int[][] RECIPE = {
        {660, 660, 40, 30},     // MOVE: the focus lands on someone else
        {180, 140, 70, 40},     // BUMP: a wall, or Back with nothing behind
        {220, 110, 120, 50},    // LAND: the hop comes down
        {300, 200, 180, 40},    // WRONG: not the code
        {200, 60, 600, 50},     // CLOSED: every eye shuts, the couch is closed
    };

    // The other voices, all at the plain move's pitch (660 Hz) so the same pitch maths moves them.
    // A row a voice: attack (ms), length (ms), then a partial each as {pitch x, loudness, fade time (ms)}.
    // Bells and bars ring at odd multiples, not whole ones; that is what makes them sound like glass or wood.
    private static final int KALIMBA = 0, CELESTA = 1, FELT = 2, DROP = 3;
    private static final double[][] VOICE = {
        {2, 320, 1, 1, 150, 5.4, 0.18, 28},             // kalimba: a wooden tine, a short bright tick on top
        {4, 420, 1, 1, 200, 2.76, 0.28, 90, 5.4, 0.1, 40},   // celesta: glass, three inharmonic partials
        {8, 150, 1, 1, 55, 2, 0.3, 35, 3, 0.08, 20},    // felt: a muffled thump of a hammer
    };

    private final AudioTrack[] track = new AudioTrack[RECIPE.length];
    // Spare tracks, in this order: kalimba, celesta, felt, drop, echo+room of plain, echo+room of celesta.
    private volatile AudioTrack[] extra;      // null until the spare thread is done
    private volatile boolean dead;            // release() was called; the spare thread must tidy up and stop

    Sound() {
        for (int k = 0; k < RECIPE.length; k++) track[k] = make(tone(RECIPE[k]));
        Thread t = new Thread(this, "sound-spares");
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    @Override public void run() {
        AudioTrack[] x = new AudioTrack[6];
        boolean ok = false;
        try {
            for (int i = 0; i < x.length && !dead; i++) {
                x[i] = make(i < 4 ? voice(i) : space(i == 4 ? tone(RECIPE[MOVE]) : voice(CELESTA)));
                ok = i == x.length - 1;
            }
        } catch (RuntimeException refused) { ok = false; }   // the telly would not give a voice: keep the plain one
        synchronized (this) {                                // release() and this thread must not pass each other
            if (ok && !dead) { extra = x; return; }
        }
        for (AudioTrack t : x) if (t != null) t.release();
    }

    private static AudioTrack make(short[] pcm) {
        AudioTrack t = new AudioTrack(AudioManager.STREAM_MUSIC, RATE, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT, pcm.length * 2, AudioTrack.MODE_STATIC);
        t.write(pcm, 0, pcm.length);
        return t;
    }

    /** A recipe row as numbers. Built from the pure maths below so a Mac can render it to a file. */
    static short[] tone(int[] r) {
        int n = RATE * r[2] / 1000;
        short[] pcm = new short[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            float p = (float) i / n;
            phase += 2 * Math.PI * (r[0] + (r[1] - r[0]) * p) / RATE;
            // In over the first 2 ms so it does not click; out on a curve, like a struck thing.
            float env = Math.min(1f, i / 44f) * (1f - p) * (1f - p);
            pcm[i] = (short) (Math.sin(phase) * env * r[3] * 327);
        }
        return pcm;
    }

    /** Voice v (KALIMBA, CELESTA, FELT, DROP) at 660 Hz: soft in, quiet, peak a little under the plain move's. */
    static short[] voice(int v) {
        double[] r = v < DROP ? VOICE[v] : null;
        int n = RATE * (r != null ? (int) r[1] : 140) / 1000, att = RATE * (r != null ? (int) r[0] : 4) / 1000;
        float[] w = new float[n];
        float peak = 0;
        int parts = r != null ? (r.length - 2) / 3 : 1;
        for (int j = 0; j < parts; j++) {
            double ratio = r != null ? r[2 + 3 * j] : 1, amp = r != null ? r[3 + 3 * j] : 1;
            double fade = Math.exp(-1000.0 / RATE / (r != null ? r[4 + 3 * j] : 45));   // per-sample fall
            double e = amp, phase = 0;
            for (int i = 0; i < n; i++) {
                // The drop is one sine that rushes upward as it falls: 400 Hz rising to 700 Hz in about 25 ms.
                double f = r != null ? 660 * ratio : 700 - 300 * Math.exp(-i * 1000.0 / RATE / 25);
                phase += 2 * Math.PI * f / RATE;
                w[i] += (float) (Math.sin(phase) * e);
                e *= fade;
            }
        }
        for (int i = 0; i < n; i++) {
            // Soft attack, and the last 15 ms eased to exactly zero so the end never ticks.
            float env = Math.min(1f, (float) i / att) * Math.min(1f, (n - 1 - i) / (RATE * 0.015f));
            w[i] *= env;
            peak = Math.max(peak, Math.abs(w[i]));
        }
        float s = RECIPE[MOVE][3] * 327 * 0.85f / peak;
        short[] pcm = new short[n];
        for (int i = 0; i < n; i++) pcm[i] = (short) (w[i] * s);
        return pcm;
    }

    // Reverb room: four feedback combs side by side then two allpasses, all short and primes-ish so
    // they do not ring on one pitch. Lengths are samples at 22,050 Hz.
    private static final int[] COMB = {557, 593, 641, 677}, ALL = {113, 171};

    /**
     * The same note with three echoes (210 ms apart, each about half the last) and a small room behind it.
     * Longer than the note by about a second, always quieter after the note than at it, ending at true zero.
     */
    static short[] space(short[] dry) {
        int d = RATE * 210 / 1000, n = dry.length + RATE * 1050 / 1000;
        float[] w = new float[n], out = new float[n];
        float top = 0;
        for (int i = 0; i < dry.length; i++) {
            top = Math.max(top, Math.abs(dry[i]));
            float g = 1;
            for (int k = 0; k <= 3; k++, g *= 0.45f) w[i + k * d] += dry[i] * g;   // the note, then three echoes
        }
        float[][] cb = new float[4][];
        float[] lp = new float[4];
        for (int c = 0; c < 4; c++) cb[c] = new float[COMB[c]];
        float[][] ab = {new float[ALL[0]], new float[ALL[1]]};
        for (int i = 0; i < n; i++) {
            float x = w[i] * 0.2f, y = 0;
            for (int c = 0; c < 4; c++) {
                int p = i % COMB[c];
                float o = cb[c][p];
                lp[c] = o * 0.65f + lp[c] * 0.35f;       // each trip round the room loses a little treble
                cb[c][p] = x + lp[c] * 0.86f;
                y += o;
            }
            for (int a = 0; a < 2; a++) {
                int p = i % ALL[a];
                float o = ab[a][p];
                ab[a][p] = y + o * 0.5f;
                y = o - y;
            }
            out[i] = w[i] + y * 0.8f;
        }
        float peak = 0, m = RATE * 0.3f;
        for (int i = 0; i < n; i++) {
            out[i] *= Math.min(1f, (n - 1 - i) / m);      // the last 300 ms ease out, so it ends at zero
            peak = Math.max(peak, Math.abs(out[i]));
        }
        float s = peak > top ? top / peak : 1f;           // never louder than the plain note
        short[] pcm = new short[n];
        for (int i = 0; i < n; i++) pcm[i] = (short) (out[i] * s);
        return pcm;
    }

    // The move sound is one note of a five-note scale. Which scale changes every three hours (two for the day,
    // two for after sunset) and the key every day; a step right or down climbs it, left or up comes back (Laurie, 13 Dec 2026). Semitones.
    private static final int[][] MODE = {
        {0, 2, 4, 7, 9},     // bright     (by day)
        {0, 2, 4, 6, 9},     // floating   (by day)
        {0, 3, 5, 7, 10},    // dusky      (after sunset)
        {0, 2, 3, 7, 9},     // wistful    (after sunset)
    };
    // In December a move now and then starts a carol: the next presses play it, one note a press, always on the
    // glass voice. Opening phrases of old melodies (Jingle Bells 1857, Silent Night 1818, the rest traditional),
    // semitones from the tune's home note but each lifted to sit between 2 and 12 so none is high or low.
    private static final int[][] TUNE = {
        {8, 8, 8, 8, 8, 8, 8, 11, 4, 6, 8},                          // Jingle Bells: jin-gle bells x2, jin-gle all the way
        {5, 7, 5, 2, 5, 7, 5, 2, 12, 12, 9, 10, 10, 5},              // Silent Night: si-lent night, ho-ly night, all is calm, all is bright
        {3, 8, 8, 10, 8, 7, 5, 5, 5, 10, 10, 12, 10, 8, 7, 3},       // We Wish You a Merry Christmas, two lines
        {5, 5, 12, 12, 10, 8, 7, 5, 3, 5, 7, 8, 10, 12},             // God Rest Ye Merry, Gentlemen
        {8, 8, 8, 10, 8, 8, 3, 5, 3, 5, 7, 8},                       // Good King Wenceslas
        {5, 5, 0, 5, 7, 0, 9, 7, 9, 10, 9, 7},                       // O Come, All Ye Faithful (Adeste Fideles): o come all ye faith-ful, joy-ful and tri-um-phant
        {0, 5, 5, 4, 5, 9, 9, 7},                                    // Hark! the Herald (Mendelssohn's tune): hark the her-ald an-gels sing
        {11, 9, 8, 6, 4, 6, 8, 4},                                   // Deck the Halls
    };
    private int tune = -1, at, lastTune = -1, special = -1;   // which carol, how far along, the last carol, the last odd voice
    private long lastPress, roomUntil;                         // milliseconds

    /** Play sound k from its start. quiet: a third as loud (after sunset). step: how far along the scale a move is. */
    // Up three times in the big sky (spec 055): the bonk again each time, more broken; then a riser into the stars.
    private AudioTrack odd;
    private void once(short[] pcm, boolean quiet) {
        AudioTrack was = odd; odd = null;
        if (was != null) { try { was.stop(); } catch (IllegalStateException e) { } was.release(); }
        AudioTrack t = make(pcm);
        if (t.getState() != AudioTrack.STATE_INITIALIZED) { t.release(); return; }
        t.setVolume(quiet ? 0.4f : 1f); t.play(); odd = t;
    }
    // Baked sounds (release 024): made on the Shard (shard/sounds/friend_sounds.py), shipped in res/raw at our own rate (22,050 Hz, mono,
    // 16 bit), read once and kept. Their own voice, so the door does not cut the riser. rate: 1 as made; above 1 higher (and shorter).
    private final java.util.concurrent.ConcurrentHashMap<String, short[]> bakedPcm = new java.util.concurrent.ConcurrentHashMap<>();
    private AudioTrack bakedT;
    // Baked sounds are read and handed to the audio system on a worker of their own: done on the drawing thread it cost one 350 ms frame,
    // right on the crack's jolt (measured on the stick, 18 Dec 2026). prime() reads one early so it is ready when it is wanted.
    private final java.util.concurrent.ExecutorService bakery = java.util.concurrent.Executors.newSingleThreadExecutor();
    void prime(final android.content.Context c, final String name) {
        bakery.execute(new Runnable() { @Override public void run() { if (!bakedPcm.containsKey(name)) { short[] p = readRaw(c, name); if (p != null) bakedPcm.put(name, p); } } });
    }
    void baked(final android.content.Context c, final String name, final boolean quiet, final float rate) {
        bakery.execute(new Runnable() { @Override public void run() { bakedNow(c, name, quiet, rate); } });
    }
    private void bakedNow(android.content.Context c, String name, boolean quiet, float rate) {
        short[] pcm = bakedPcm.get(name);
        if (pcm == null) { pcm = readRaw(c, name); if (pcm == null) return; bakedPcm.put(name, pcm); }
        AudioTrack was = bakedT; bakedT = null;
        if (was != null) { try { was.stop(); } catch (IllegalStateException e) { } was.release(); }
        AudioTrack t = make(pcm);
        if (t.getState() != AudioTrack.STATE_INITIALIZED) { t.release(); return; }
        if (rate != 1f) t.setPlaybackRate(Math.round(RATE * rate));
        t.setVolume(quiet ? 0.4f : 0.9f); t.play(); bakedT = t;
    }
    private static short[] readRaw(android.content.Context c, String name) {
        int id = c.getResources().getIdentifier(name, "raw", c.getPackageName());
        if (id == 0) return null;
        try (java.io.InputStream in = c.getResources().openRawResource(id)) {
            java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream(); byte[] b = new byte[16384]; int k;
            while ((k = in.read(b)) > 0) all.write(b, 0, k);
            byte[] w = all.toByteArray();
            int at = 12;      // walk the chunks to "data"
            while (at + 8 <= w.length && !(w[at] == 'd' && w[at + 1] == 'a' && w[at + 2] == 't' && w[at + 3] == 'a'))
                at += 8 + ((w[at + 4] & 255) | (w[at + 5] & 255) << 8 | (w[at + 6] & 255) << 16 | (w[at + 7] & 255) << 24);
            at += 8;
            if (at >= w.length) return null;
            short[] pcm = new short[(w.length - at) / 2];
            for (int i = 0; i < pcm.length; i++) pcm[i] = (short) ((w[at + 2 * i] & 255) | w[at + 2 * i + 1] << 8);
            return pcm;
        } catch (java.io.IOException | RuntimeException e) { return null; }
    }
    void stopBaked() { bakery.execute(new Runnable() { @Override public void run() { AudioTrack was = bakedT; bakedT = null; if (was != null) { try { was.stop(); } catch (IllegalStateException e) { } was.release(); } } }); }
    void stopOdd() { AudioTrack was = odd; odd = null; if (was != null) { try { was.stop(); } catch (IllegalStateException e) { } was.release(); } }
    /** The bump, crushed: fewer bits, held samples, and a comb that sweeps (a phaser of sorts). level 0 is clean. */
    void crushed(int level, boolean quiet) {
        short[] x = tone(new int[] {200 - 25 * level, 120 - 20 * level, 160 + 60 * level, 60});
        int bits = 16 - 4 * level, hold = 1 + 3 * level, q = 1 << (16 - bits);
        short[] y = new short[x.length];
        int held = 0;
        for (int i = 0; i < x.length; i++) {
            if (i % hold == 0) held = x[i] / q * q;
            double d = level == 0 ? 0 : (3 + 6 * level) * (1 + Math.sin(2 * Math.PI * (0.9 + 0.8 * level) * i / RATE));
            int j = i - (int) d;
            float v = held + (level > 0 && j >= 0 ? 0.8f * y[j] * 0.6f : 0f);
            y[i] = (short) Math.max(-32000, Math.min(32000, v));
        }
        once(y, quiet);
    }
    /** A riser: a breath of noise and a tone climbing over 2.6 s, fading at the top. */
    void riser(boolean quiet) {
        int n = RATE * 2600 / 1000;
        short[] y = new short[n];
        double ph = 0, ph2 = 0; java.util.Random r = new java.util.Random(55); float lp = 0;
        for (int i = 0; i < n; i++) {
            float p = (float) i / n, env = p * p * (1f - soft01((p - 0.86f) / 0.14f));
            ph += 2 * Math.PI * (110 + 770 * p * p) / RATE; ph2 += 2 * Math.PI * (220 + 1540 * p * p) * 1.003 / RATE;
            lp += (r.nextFloat() * 2 - 1 - lp) * (0.05f + 0.5f * p);
            y[i] = (short) ((Math.sin(ph) * 0.5 + Math.sin(ph2) * 0.25 + lp * 0.5) * env * 9000);
        }
        once(y, quiet);
    }
    private static float soft01(float u) { u = u < 0f ? 0f : u > 1f ? 1f : u; return u * u * (3f - 2f * u); }
    /** A small chime for the word: two notes, a fifth apart. */
    void chime(boolean quiet) {
        short[] a = tone(new int[] {990, 990, 500, 30}), b = tone(new int[] {1485, 1485, 700, 22});
        short[] y = new short[RATE * 900 / 1000];
        for (int i = 0; i < a.length && i < y.length; i++) y[i] += a[i];
        int off = RATE * 140 / 1000;
        for (int i = 0; i < b.length && i + off < y.length; i++) y[i + off] = (short) (y[i + off] + b[i]);
        once(y, quiet);
    }

    /** One sound at a pitch of our own, with no carol and no room (the bonk's run, spec 054). */
    void note(int k, int semi, boolean quiet) {
        AudioTrack t = track[k];
        if (t == null || t.getState() != AudioTrack.STATE_INITIALIZED) return;
        t.stop(); t.reloadStaticData(); t.setVolume(quiet ? 0.33f : 1f);
        t.setPlaybackRate((int) (RATE * Math.pow(2, semi / 12.0))); t.play();
    }
    void play(int k, boolean quiet, int step) { play(k, quiet, step, -1); }
    /**
     * Laurie, 16 Dec 2026: the moves had become "a little bit too frenetic", the voice jumping about at random. Now the voice
     * says where you are: each shelf row has its own, kept while you stay on it, and the room's echo comes once, on arriving at a
     * new row. Pitch still walks along the row. CHAOS = true brings back the old dice (an idea for a mode of chaos).
     */
    static volatile boolean CHAOS = false;      // said aloud: "chaos mode" on, "calm down" off (16 Dec 2026); forgotten on a restart
    private static final int[] ROW_VOICE = {-1, 0, 2, 3, 1};     // plain, kalimba, felt, drop, celesta
    private int lastPlace = -9;
    void play(int k, boolean quiet, int step, int place) {
        AudioTrack t = track[k];
        int rate = RATE;
        if (k == MOVE) {
            java.util.Calendar c = java.util.Calendar.getInstance();
            int day = c.get(java.util.Calendar.DAY_OF_YEAR), hour = c.get(java.util.Calendar.HOUR_OF_DAY);
            long now = System.nanoTime() / 1000000;
            if (tune >= 0 && now - lastPress > 6000) tune = -1;     // the presses stopped: forget the carol
            lastPress = now;
            if (tune < 0 && c.get(java.util.Calendar.MONTH) == 11 && Math.random() < (CHAOS ? 0.3 : 0.08)) {
                tune = (int) (Math.random() * TUNE.length);
                if (tune == lastTune) tune = (tune + 1) % TUNE.length;
                lastTune = tune;
                at = 0;
            }
            int semi = day * 5 % 7 - 12;                         // the day's key, an octave under the recipe's pitch
            int v = -1;                                          // -1 the plain sine, else which spare voice
            if (tune >= 0) {
                semi += TUNE[tune][at];
                if (++at == TUNE[tune].length) tune = -1;
                special = v = CELESTA;
            } else if (!CHAOS) {
                semi += MODE[(hour / 3 + day & 1) + (quiet ? 2 : 0)][step % 5] + 12 * (step / 5 % 2);   // the sound follows the sky
                v = place < 0 ? -1 : ROW_VOICE[place % ROW_VOICE.length];
            } else {
                semi += MODE[(hour / 3 + day & 1) + (quiet ? 2 : 0)][step % 5] + 12 * (step / 5 % 2);   // the sound follows the sky
                if (Math.random() < 1 / 2.0) {                   // in chaos, every other press another voice, never the same twice running
                    do v = (int) (Math.random() * 4); while (v == special);
                    special = v;
                }
            }
            AudioTrack[] x = extra;
            if (x != null) {
                // About one press in 14 goes through the echo and room, unless the last one is still ringing.
                // Room tracks play at a pitch within 5 semitones either way (folded by an octave if need be) so the tail stays about a second.
                boolean arrive = place != lastPlace && lastPlace != -9;
                if (now > roomUntil && (CHAOS ? Math.random() < 1 / 3.0 : arrive && tune < 0)) {
                    int s = semi < -5 ? semi + 12 : semi > 5 ? semi - 12 : semi;
                    if (s >= -5 && s <= 5) { semi = s; v = v == CELESTA ? 5 : 4; roomUntil = now + 1500; }
                }
                if (v >= 0) t = x[v];
            }
            lastPlace = place;
            rate = (int) (RATE * Math.pow(2, semi / 12.0));
        }
        if (t.getState() != AudioTrack.STATE_INITIALIZED) return;   // the telly refused us a voice: stay silent
        t.stop();
        t.reloadStaticData();
        t.setVolume(quiet ? 0.33f : 1f);
        t.setPlaybackRate(rate);
        t.play();
    }

    void release() {
        if (odd != null) { odd.release(); odd = null; }
        AudioTrack[] x;
        synchronized (this) { dead = true; x = extra; extra = null; }   // the spare thread sees this and clears up after itself
        for (AudioTrack t : track) t.release();
        if (x != null) for (AudioTrack t : x) t.release();
    }
}
