package tv.graphene;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Rain on the lens (Laurie, 14 Dec 2026: "if there's a light drizzle, then there's a tiny bit of water effect ...
 * almost like the lens of the viewer when the viewer is in the APK").
 *
 * A few still drops on the glass between you and the launcher. They do not move: they are drawn with whatever else
 * is being drawn, and cost nothing at rest. Where they sit comes from a seed (the hour of the day), so the same hour
 * always has the same drops and a new hour has new ones. They keep to the edges; the middle of the screen stays clear
 * for reading. More rain, more drops.
 *
 * The Shard wrote a first draft of this (shard/aerogel/out/041_drizzle_on_glass.md). It did not compile and drew
 * flat ovals; this is the rewrite. His idea of placing drops with a small counting formula, not a Random, is kept.
 */
final class Lens {
    private static final RectF box = new RectF();

    private Lens() { }

    /** How many drops for this much rain in the hour (mm). None when dry; never more than 22. */
    static int count(float rainMm) {
        if (rainMm < 0.05f) return 0;
        return Math.min(22, 5 + Math.round(rainMm * 6f));
    }

    /**
     * Draws `count` drops over a picture w by h. `p` is any fill paint the caller owns: its colour, alpha and style are
     * put back before returning. No objects are made here.
     */
    static void drops(Canvas g, Paint p, int seed, int count, float w, float h) {
        if (count <= 0) return;
        int colour = p.getColor();
        Paint.Style style = p.getStyle();
        float sw = p.getStrokeWidth();
        int s = seed * 1103515245 + 12345;
        for (int i = 0; i < count; i++) {
            s = s * 1103515245 + 12345; float u = ((s >>> 8) & 0xFFFF) / 65535f;
            s = s * 1103515245 + 12345; float v = ((s >>> 8) & 0xFFFF) / 65535f;
            s = s * 1103515245 + 12345; float r = 7f + ((s >>> 8) & 0xFF) / 255f * 15f;
            s = s * 1103515245 + 12345; float tall = 1.05f + ((s >>> 8) & 0xFF) / 255f * 0.3f;   // a drop hangs a little
            // Keep to a frame round the edge: push anything in the middle 56 percent out to the nearer side.
            float x = u * w, y = v * h;
            if (Math.abs(u - 0.5f) < 0.28f && Math.abs(v - 0.5f) < 0.28f) {
                if ((i & 1) == 0) x = u < 0.5f ? u * 0.4f * w : w - (1f - u) * 0.4f * w;
                else y = v < 0.5f ? v * 0.4f * h : h - (1f - v) * 0.4f * h;
            }
            x = Math.max(r + 8f, Math.min(w - r - 8f, x));
            y = Math.max(r + 8f, Math.min(h - r * tall - 150f, y));     // clear of the line of words along the bottom
            box.set(x - r, y - r * tall, x + r, y + r * tall);
            // the body: a breath of light, as if the picture behind were a little brighter through the water
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x10FFFFFF);
            g.drawOval(box, p);
            // the lower edge is darker, where the drop is thickest
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2f);
            p.setColor(0x26000000);
            g.drawArc(box, 20f, 140f, false, p);
            // the upper edge catches the light
            p.setColor(0x30FFFFFF);
            g.drawArc(box, 200f, 140f, false, p);
            // one small bright dot, upper left
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x8CFFFFFF);
            g.drawCircle(x - r * 0.35f, y - r * tall * 0.4f, Math.max(1.5f, r * 0.16f), p);
        }
        p.setStyle(style);
        p.setStrokeWidth(sw);
        p.setColor(colour);
    }
}
