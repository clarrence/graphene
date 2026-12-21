import java.util.Random;

public class FingerprintTest {
    static final int R = 8000;

    /** A tune: 12 s of notes 0.25 to 0.5 s long, each with two harmonics. */
    static short[] tune(long seed) {
        Random r = new Random(seed);
        short[] s = new short[R * 12];
        int i = 0;
        while (i < s.length) {
            double f = 220 * Math.pow(2, r.nextInt(30) / 12.0);
            int len = R / 4 + r.nextInt(R / 4);
            for (int k = 0; k < len && i < s.length; k++, i++) {
                double t = (double) k / R;
                s[i] = (short) (6000 * Math.sin(2 * Math.PI * f * t) + 3000 * Math.sin(4 * Math.PI * f * t) + 1500 * Math.sin(6 * Math.PI * f * t));
            }
        }
        return s;
    }

    static short[] noisyFrom(short[] a, int skip, double noise, long seed) {
        Random r = new Random(seed);
        short[] s = new short[a.length - skip];
        for (int i = 0; i < s.length; i++) s[i] = (short) Math.max(-32768, Math.min(32767, a[i + skip] + r.nextGaussian() * noise));
        return s;
    }

    public static void main(String[] x) {
        short[] a = tune(1), b = tune(2);
        short[] a2 = noisyFrom(a, R / 2, 3000, 9);   // 0.5 s later start, noise rms 3000 (signal rms about 5000)
        int[] ha = Fingerprint.hashes(a, a.length), hb = Fingerprint.hashes(b, b.length), hq = Fingerprint.hashes(a2, a2.length);
        System.out.println("hashes: A=" + ha.length / 2 + " B=" + hb.length / 2 + " query=" + hq.length / 2);
        System.out.println("A vs A (self)        : " + Fingerprint.score(ha, ha));
        System.out.println("A vs A noisy, -0.5 s : " + Fingerprint.score(ha, hq));
        System.out.println("B vs A noisy, -0.5 s : " + Fingerprint.score(hb, hq));
        System.out.println("A vs B               : " + Fingerprint.score(ha, hb));
        long t0 = System.nanoTime();
        for (int i = 0; i < 20; i++) Fingerprint.hashes(a, a.length);
        double ms = (System.nanoTime() - t0) / 20e6;
        System.out.println("fingerprint 12 s of audio: " + String.format("%.1f", ms) + " ms on this Mac (JIT warm-up included)");
    }
}
