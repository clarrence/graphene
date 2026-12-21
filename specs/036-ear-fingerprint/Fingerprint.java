/**
 * Shazam-style constellation fingerprint, plain Java, no libraries. Reference only: not in app/.
 * Input: PCM 16-bit mono (8,000 or 11,025 Hz). Output: int[] of (hash, frame) pairs.
 * hash = f1(8 bits) | f2(8 bits) | frameGap(6 bits). Frame = 256 samples; FFT = 512 points.
 * The inner loops allocate nothing; buffers are made once per call, outside them.
 */
public final class Fingerprint {
    static final int N = 512, HOP = 256, BINS = N / 2, GAP = 30, FAN = 3;
    static final int[] EDGE = {4, 16, 40, 90, 255};   // four bands: one peak at most from each, per frame

    /** Returns [hash0, frame0, hash1, frame1, ...]. Length is always even. */
    public static int[] hashes(short[] pcm, int n) {
        int frames = (n - N) / HOP + 1;
        if (frames < 2) return new int[0];
        float[] cs = new float[BINS], sn = new float[BINS], win = new float[N];
        for (int i = 0; i < BINS; i++) { cs[i] = (float) Math.cos(-2 * Math.PI * i / N); sn[i] = (float) Math.sin(-2 * Math.PI * i / N); }
        for (int i = 0; i < N; i++) win[i] = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * i / (N - 1)));
        float[] re = new float[N], im = new float[N], pw = new float[BINS];
        int[] pf = new int[frames * 4], pb = new int[frames * 4];
        int np = 0;
        for (int f = 0; f < frames; f++) {
            int o = f * HOP;
            for (int i = 0; i < N; i++) { re[i] = pcm[o + i] * win[i]; im[i] = 0; }
            fft(re, im, cs, sn);
            float sum = 0;
            for (int i = 0; i < BINS; i++) { pw[i] = re[i] * re[i] + im[i] * im[i]; sum += pw[i]; }
            float floor = sum / BINS * 6f;   // a peak must stand well above the frame's average
            for (int b = 0; b < 4; b++) {
                int best = -1; float m = floor;
                for (int i = EDGE[b]; i < EDGE[b + 1]; i++) if (pw[i] > m) { m = pw[i]; best = i; }
                if (best >= 0) { pf[np] = f; pb[np] = best; np++; }
            }
        }
        int[] out = new int[np * FAN * 2];
        int k = 0;
        for (int a = 0; a < np; a++) {
            int fan = 0;
            for (int t = a + 1; t < np && fan < FAN; t++) {
                int gap = pf[t] - pf[a];
                if (gap == 0) continue;
                if (gap > GAP) break;
                out[k++] = (pb[a] << 14) | (pb[t] << 6) | gap;
                out[k++] = pf[a];
                fan++;
            }
        }
        int[] r = new int[k];
        System.arraycopy(out, 0, r, 0, k);
        return r;
    }

    /** Votes for one time offset: the count of matching hashes that agree on (frameInA - frameInB), +-1. */
    public static int score(int[] a, int[] b) {
        int[] hist = new int[4096];
        for (int i = 0; i < a.length; i += 2)
            for (int j = 0; j < b.length; j += 2)
                if (a[i] == b[j]) hist[(a[i + 1] - b[j + 1] + 2048) & 4095]++;
        int best = 0;
        for (int d = 1; d < 4095; d++) best = Math.max(best, hist[d - 1] + hist[d] + hist[d + 1]);
        return best;
    }

    /** In-place radix-2 FFT, N = 512. cs and sn hold the twiddles for N/2 bins. */
    static void fft(float[] re, float[] im, float[] cs, float[] sn) {
        for (int i = 1, j = 0; i < N; i++) {
            int bit = N >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) { float t = re[i]; re[i] = re[j]; re[j] = t; t = im[i]; im[i] = im[j]; im[j] = t; }
        }
        for (int len = 2; len <= N; len <<= 1) {
            int half = len >> 1, step = N / len;
            for (int i = 0; i < N; i += len)
                for (int j = 0; j < half; j++) {
                    float wr = cs[j * step], wi = sn[j * step];
                    int p = i + j, q = p + half;
                    float xr = re[q] * wr - im[q] * wi, xi = re[q] * wi + im[q] * wr;
                    re[q] = re[p] - xr; im[q] = im[p] - xi;
                    re[p] += xr; im[p] += xi;
                }
        }
    }
}
