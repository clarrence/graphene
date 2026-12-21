package tv.graphene;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/**
 * The town's lights on the horizon (Laurie, 16 Dec 2026: "yes, please build in the town's lights into the new horizon").
 * Every light here is a real one: read out of Laurie's own night panorama (Top Field, 19:55 on 16 Dec 2026) by
 * tools/exr_town.py, with its place, strength and colour, and so is the glow of the air over it. The near lamp by the conifer
 * and the house beside it are left out. It stands at its own bearing under the real stars: about 26 to 176 degrees, north-east
 * round to south, good to about 20 degrees (found from where the moon stood in the same picture).
 * Drawn once into a picture; after that it is one picture laid down at night, and nothing by day.
 */
final class Town {
    /** Five letters a light: place (two, base 36, 8.6 to a degree), height, strength 1 to 9, colour 0 white 1 amber 2 red. */
    private static final String LIGHTS = "1a5101a7101a5101q3102g3203i5203m451503405n452613326344263522702217g3527i5327p3717p0217p5427p2417t3427w1117w251830518304186141893618f0218h0208o0218s352902419113097012990319a2509o2419t352a5330ah060ao331ax050b1241b9141bd141be141be011bf341bi061br151c6171cb161cc041cu362cz362d4180dj440dr150dt341du250dx331e7180e9021eb441ek441en150ep020et011ex251ez031f1251fa441fk281fl021hm330hs711jr870js240js990k8971kg731kg861kh961kx860l3841lb651lk940lk840lr620m3730m3840m5921mg660mh730ml051mr041pm111py761q5751q8431qb751qb321qc431qu662qz882rz942s4952sr821sv821t0952tk710";
    /** The air's glow over the town, one letter every three degrees; where a tree stood in front of it, carried across from either side. */
    private static final String GLOW = "aaabbccddddeeeffffffffeeddccccddeeffffffffedcba987";
    static final float X0 = 26f * 1920f / 360f, W = 150f * 1920f / 360f;
    static final int UP = 110, DOWN = 8;
    private static Bitmap home, shelf;

    /** The lights shimmer, as lights seen through miles of air do: each adds its own flicker over the picture, the stronger ones a small star. */
    private static float[] at;
    static void twinkle(Canvas c, float ox, float oy, float on, float ts, Paint p) {
        if (at == null) {
            at = new float[LIGHTS.length() / 5 * 4];
            for (int i = 0, j = 0; i + 4 < LIGHTS.length(); i += 5) {
                at[j++] = Integer.parseInt(LIGHTS.substring(i, i + 2), 36) / 8.6f * 1920f / 360f;
                at[j++] = UP - 1f - (LIGHTS.charAt(i + 2) - '0') * 1.5f; at[j++] = (LIGHTS.charAt(i + 3) - '0') / 9f; at[j++] = LIGHTS.charAt(i + 4) - '0';
            }
        }
        for (int i = 0; i < at.length; i += 4) {
            float s = at[i + 2], v = (float) (Math.sin(ts * (3.1f + i % 13 * 0.41f) + i) * Math.sin(ts * (1.3f + i % 7 * 0.29f) + i * 0.7f));
            if (v <= 0.05f) continue;
            int k = (int) at[i + 3];
            p.setColor(k == 2 ? 0xFFFF7A68 : k == 1 ? 0xFFFFD79A : 0xFFFFFBF0);
            p.setAlpha((int) (on * v * (150f + 105f * s)));
            c.drawCircle(ox + at[i], oy + at[i + 1], 1.1f + 1.5f * s, p);
            p.setAlpha((int) (on * v * 60f * s));
            c.drawCircle(ox + at[i], oy + at[i + 1], 3f + 5f * s, p);
        }
        p.setAlpha(255);
    }

    static Bitmap pic(boolean isHome) {
        Bitmap b = isHome ? home : shelf;
        if (b != null) return b;
        int n = GLOW.length(), rows = 12;
        int[] px = new int[n * rows];
        for (int y = 0; y < rows; y++) for (int x = 0; x < n; x++) {
            float up = (rows - 1 - y) / (float) (rows - 1), g = Character.digit(GLOW.charAt(x), 16) / 15f;
            float ends = Math.min(1f, Math.min(x, n - 1 - x) / 7f), a = g * ends * (1f - up) * (1f - up) * 92f;
            px[y * n + x] = Math.round(a) << 24 | 0xFFDDA6;      // measured: red 1, green 0.86, blue 0.65
        }
        Bitmap glow = Bitmap.createBitmap(px, n, rows, Bitmap.Config.ARGB_8888);
        b = Bitmap.createBitmap((int) W, UP + DOWN, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        c.drawBitmap(glow, null, new android.graphics.RectF(0f, isHome ? 0f : UP * 0.45f, W, UP), p);
        for (int i = 0; i + 4 < LIGHTS.length(); i += 5) {
            float x = Integer.parseInt(LIGHTS.substring(i, i + 2), 36) / 8.6f * 1920f / 360f;
            float y = UP - 1f - (LIGHTS.charAt(i + 2) - '0') * (isHome ? 1.5f : 1f), s = (LIGHTS.charAt(i + 3) - '0') / 9f;
            int k = LIGHTS.charAt(i + 4) - '0', col = k == 2 ? 0xFF5A4A : k == 1 ? 0xFFC070 : 0xFFF3DC;
            float r = 3.5f + 8f * s * s;
            p.setShader(new RadialGradient(x, y, r, (int) (46f + 60f * s) << 24 | col, col, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, r, p);
            p.setShader(null);
            p.setColor((int) (80f + 110f * s) << 24 | (k == 2 ? 0xFF8A78 : k == 1 ? 0xFFDDA8 : 0xFFFBF0));
            c.drawCircle(x, y, 0.7f + 1.1f * s, p);
        }
        if (isHome) home = b;
        else {       // on a shelf the clock has the left end, so the town comes out of the dark after it
            Paint m = new Paint();
            m.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            m.setShader(new android.graphics.LinearGradient(330f - X0, 0f, 560f - X0, 0f, 0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, W, UP + DOWN, m);
            shelf = b;
        }
        return b;
    }
}
