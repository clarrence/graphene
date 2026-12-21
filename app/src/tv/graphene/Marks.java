package tv.graphene;

import android.graphics.Path;
import android.graphics.RectF;

/**
 * Three apps' own marks, redrawn flat in our colours (Laurie, 17 Dec 2026, of the shelf: "NTS isn't super obvious what it is ... the official NTS logo
 * and the official Bandcamp logo redesigned into our style and the official Pocket Casts"). Outlines only, no picture files. Each is made once.
 * For this private telly: the marks belong to their makers.
 */
final class Marks {
    private static Path nts, rings;
    /** The three letters, in a box 26 by 26: they run from 3.5 to 22.8 across and 4.6 to 21.2 down. */
    static Path nts() {
        if (nts != null) return nts;
        Path p = new Path();
        String[] s = ("M 227 69 L 223 90 L 208 90 L 213 70 C 214 64 214 59 207 59 C 200 59 197 64 196 70 L 192 87 C 191 92 191 97 192 102 L 206 143 C 208 149 209 156 207 163 L 201 189 C 197 204 186 213 172 213 C 156 213 149 206 153 189 L 158 167 L 173 167 L 168 188 C 166 196 168 200 175 200 C 181 200 185 195 187 188 L 192 165 C 193 160 193 154 191 149 L 178 111 C 176 104 175 99 176 90 L 180 70 C 184 54 194 46 209 46 C 226 46 231 54 227 69 Z M 112 211 L 146 60 L 130 60 L 133 47 L 181 47 L 178 60 L 161 60 L 127 211 L 112 211 Z M 67 211 L 81 66 L 48 211 L 35 211 L 72 48 L 94 48 L 80 187 L 112 47 L 125 47 L 88 211 L 67 211 Z").split(" ");
        float[] v = new float[6];
        for (int i = 0; i < s.length; ) {
            char c = s[i++].charAt(0);
            int n = c == 'C' ? 6 : c == 'Z' ? 0 : 2;
            for (int k = 0; k < n; k++) v[k] = Integer.parseInt(s[i++]) / 10f;
            if (c == 'M') p.moveTo(v[0], v[1]); else if (c == 'L') p.lineTo(v[0], v[1]); else if (c == 'C') p.cubicTo(v[0], v[1], v[2], v[3], v[4], v[5]); else p.close();
        }
        return nts = p;
    }
    /** Pocket Casts: two rings, each three quarters round, open at the bottom right; the middle is 0, 0 and the disc they lie on is 30. */
    static Path rings() {
        if (rings != null) return rings;
        Path p = new Path();
        ring(p, 23.33f, 17.5f); ring(p, 14f, 8.91f);
        return rings = p;
    }
    private static void ring(Path p, float r, float in) {
        p.moveTo(0f, r); p.arcTo(new RectF(-r, -r, r, r), 90f, 270f); p.lineTo(in, 0f); p.arcTo(new RectF(-in, -in, in, in), 0f, -270f); p.close();
    }
}
