package tv.graphene;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Path.Op;

/**
 * Renders Laurie's private TTGI-derived Steps bake as Canvas paths; keep the source artwork stick-only.
 */
final class Steps {
    static final boolean ON = true;

    private static final int OFF = 0, FILM = 1, EXIT = 2, REST = 3;
    private static final int CUT_FRAME = 68, CUT_TO_FRAME = 72, END_FRAME = 312, REST_FRAME = 336;
    private static final long EXIT_MS = 1050L;
    private static final float STAIR_SINK = 900f, MARK_SCALE = 0.17f;

    private int w, h, frames, fps, n;
    private byte[] slot, verts;
    private short[][][] place, path;
    private final Path p = new Path(), stairs = new Path(), stairPart = new Path();
    private final Matrix m = new Matrix(), shade = new Matrix();
    private final float[] bounds = new float[4], center = new float[2];
    private int phase;
    private long phaseAt;
    private float exitFromX, exitFromY;
    private int exitFromFrame;
    private float exitFromScale;

    private static final int[] ECHO = {128, 96, 68, 44, 26, 12};
    private static final float FAST = 5f;
    private final Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    {
        glass.setStyle(Paint.Style.FILL);
        shadowPaint.setStyle(Paint.Style.FILL);
    }

    boolean load(Context c) {
        if (place != null) return true;
        int id = c.getResources().getIdentifier("steps", "raw", c.getPackageName());
        if (id == 0) return false;
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(c.getResources().openRawResource(id)))) {
            w = in.readShort(); h = in.readShort(); frames = in.readShort(); fps = in.readShort(); n = in.readShort();
            slot = new byte[n]; verts = new byte[n];
            boolean[] moving = new boolean[n];
            for (int s = 0; s < n; s++) { slot[s] = in.readByte(); verts[s] = in.readByte(); moving[s] = in.readByte() != 0; }
            place = new short[n][5][]; path = new short[n][][];
            for (int s = 0; s < n; s++) {
                for (int k = 0; k < 5; k++) place[s][k] = channel(in, frames);
                path[s] = new short[verts[s] * 6][];
                for (int k = 0; k < verts[s] * 6; k++) path[s][k] = channel(in, moving[s] ? frames : 1);
            }
            return true;
        } catch (Exception broken) {
            place = null;
            path = null;
            return false;
        }
    }

    private static short[] channel(java.io.DataInputStream in, int count) throws java.io.IOException {
        short[] out = new short[count];
        int last = 0;
        for (int f = 0; f < count; f++) {
            int z = 0, shift = 0, b;
            do { b = in.readUnsignedByte(); z |= (b & 0x7F) << shift; shift += 7; } while ((b & 0x80) != 0);
            last += (z >>> 1) ^ -(z & 1);
            out[f] = (short) last;
        }
        return out;
    }

    void reset() {
        phase = OFF;
        phaseAt = 0L;
    }

    void start(long now) {
        phase = FILM;
        phaseAt = now;
    }

    boolean ownsShelfMark() { return phase != OFF; }

    boolean handleKey(int key, int repeat, long now) { return false; }

    private void beginExit(long now, int frame, float scale) {
        phase = EXIT;
        phaseAt = now;
        exitFromFrame = frame;
        center(4, frame, center);
        exitFromX = center[0]; exitFromY = center[1]; exitFromScale = scale;
    }

    private void shape(int s, int f) {
        short[][] pt = path[s];
        int q = pt[0].length > 1 ? f : 0, v = verts[s];
        p.rewind();
        for (int i = 0; i <= v; i++) {
            int a = (i % v) * 6, b = ((i + v - 1) % v) * 6;
            float x = pt[a][q] / 8f, y = pt[a + 1][q] / 8f;
            if (i == 0) { p.moveTo(x, y); continue; }
            p.cubicTo(pt[b][q] / 8f + pt[b + 4][q] / 8f, pt[b + 1][q] / 8f + pt[b + 5][q] / 8f,
                    x + pt[a + 2][q] / 8f, y + pt[a + 3][q] / 8f, x, y);
        }
        p.close();
        short[][] pl = place[s];
        m.setScale(pl[1][f] / 4096f, pl[2][f] / 4096f);
        m.postRotate(pl[0][f] / 64f);
        m.postTranslate(pl[3][f] / 8f, pl[4][f] / 8f);
    }

    private void bounds(int s, int f, float[] out) {
        int q = path[s][0].length > 1 ? f : 0, v = verts[s];
        short[][] pl = place[s];
        float r = pl[0][f] / 64f * 0.017453293f;
        float cs = (float) Math.cos(r), sn = (float) Math.sin(r);
        float sx = pl[1][f] / 4096f, sy = pl[2][f] / 4096f;
        float tx = pl[3][f] / 8f, ty = pl[4][f] / 8f;
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < v; i++) {
            int j = i * 6;
            float x = path[s][j][q] / 8f, y = path[s][j + 1][q] / 8f;
            float px = cs * sx * x - sn * sy * y + tx, py = sn * sx * x + cs * sy * y + ty;
            minX = Math.min(minX, px); maxX = Math.max(maxX, px);
            minY = Math.min(minY, py); maxY = Math.max(maxY, py);
        }
        out[0] = minX; out[1] = minY; out[2] = maxX; out[3] = maxY;
    }

    private void center(int s, int f, float[] out) {
        bounds(s, f, bounds);
        out[0] = (bounds[0] + bounds[2]) * 0.5f;
        out[1] = (bounds[1] + bounds[3]) * 0.5f;
    }

    private void placeCharacter(Canvas g, int frame, float x, float y, float scale, float rotation) {
        center(4, frame, center);
        g.translate(x, y);
        if (rotation != 0f) g.rotate(rotation);
        g.scale(scale, scale);
        g.translate(-center[0], -center[1]);
    }

    private static float unit(float x) { return Math.max(0f, Math.min(1f, x)); }
    private static float ease(float x) { x = unit(x); return x * x * (3f - 2f * x); }
    private static float lerp(float a, float b, float u) { return a + (b - a) * u; }

    private int filmFrame(long elapsed) {
        long fastMs = Math.round(CUT_FRAME * 1000f / (fps * 2f));
        if (elapsed < fastMs) return Math.min(CUT_FRAME - 1, (int) (elapsed * fps * 2f / 1000f));
        return Math.min(END_FRAME, CUT_TO_FRAME + (int) ((elapsed - fastMs) * fps / 1000f));
    }

    long draw(Canvas g, Paint fill, float cx, float ground, float k, int[] colours, int shadow,
              float skew, float lie, float markX, float markY, long now) {
        if (phase == OFF || place == null) return 100L;

        int frame = REST_FRAME, characterFrame = REST_FRAME;
        float characterX, characterY, characterScale = 1f, characterRotation = 0f, stairsSink = 0f;
        boolean stairsVisible = false;
        long due = Math.max(1L, 1000L / fps);
        if (phase == FILM) {
            frame = filmFrame(now - phaseAt);
            if (frame >= END_FRAME) {
                beginExit(now, END_FRAME, 1f);
                frame = END_FRAME;
            }
            characterFrame = frame;
            center(4, frame, center);
            characterX = center[0]; characterY = center[1];
            stairsVisible = true;
        } else if (phase == EXIT) {
            float u = unit((now - phaseAt) / (float) EXIT_MS);
            float carry = exitFromFrame == END_FRAME ? ease(unit(u / 0.82f)) : ease(u);
            float settle = exitFromFrame == END_FRAME ? ease(unit((u - 0.82f) / 0.18f)) : carry;
            frame = exitFromFrame;
            characterFrame = (int) Math.round(lerp(exitFromFrame, REST_FRAME, settle));
            center(4, characterFrame, center);
            float originX = cx - w * k * 0.5f, originY = ground - 824f * k;
            float targetX = (markX - originX) / k, targetY = (markY - originY) / k;
            characterX = lerp(exitFromX, targetX, carry);
            characterY = lerp(exitFromY, targetY, carry) - 112f * 4f * carry * (1f - carry);
            characterScale = lerp(exitFromScale, MARK_SCALE, carry);
            stairsVisible = true;
            stairsSink = STAIR_SINK * ease(u);
            if (u >= 1f) phase = REST;
        } else if (phase == REST) {
            center(4, REST_FRAME, center);
            float originX = cx - w * k * 0.5f, originY = ground - 824f * k;
            characterX = (markX - originX) / k;
            characterY = (markY - originY) / k;
            characterScale = MARK_SCALE;
            due = -1L;
        } else {
            return due;
        }

        g.save();
        drawScene(g, fill, cx, ground, k, colours, shadow, skew, lie, now,
                frame, characterFrame, characterX, characterY, characterScale, characterRotation, stairsVisible, stairsSink);
        g.restore();
        return due;
    }

    private void drawScene(Canvas g, Paint fill, float cx, float ground, float k, int[] colours, int shadow,
                           float skew, float lie, long now, int frame, int characterFrame,
                           float characterX, float characterY, float characterScale, float characterRotation,
                           boolean stairsVisible, float stairsSink) {
        float originX = cx - w * k * 0.5f, originY = ground - 824f * k;
        g.save();
        g.translate(originX, originY);
        g.scale(k, k);
        if (stairsVisible) {
            g.save();
            g.clipRect(0f, 0f, w, 824f);
            g.translate(0f, stairsSink);
            drawStairs(g, colours[2], frame);
            g.restore();
        }
        if (phase != REST) drawShadow(g, characterFrame, characterX, characterY, characterScale, characterRotation, shadow, skew, lie);
        int drawFrame = characterFrame;
        for (int s = 4; s < n; s++) {
            if (s == 4 && phase == FILM) drawEchoes(g, fill, s, frame, colours[0]);
            shape(s, drawFrame);
            g.save();
            placeCharacter(g, drawFrame, characterX, characterY, characterScale, characterRotation);
            g.concat(m);
            fill.setColor(colours[slot[s]]);
            fill.setAlpha(255);
            g.drawPath(p, fill);
            g.restore();
        }
        g.restore();
    }

    private void drawStairs(Canvas g, int ink, int frame) {
        stairs.rewind();
        for (int s = 0; s < 3; s++) {
            shape(s, frame);
            stairPart.set(p);
            stairPart.transform(m);
            if (s == 0) stairs.set(stairPart);
            else stairs.op(stairPart, Op.UNION);
        }
        glass.setColor(ink);
        glass.setAlpha(255);
        g.drawPath(stairs, glass);
    }

    private void drawShadow(Canvas g, int frame, float x, float y, float scale, float rotation,
                            int shadow, float skew, float lie) {
        shape(4, frame);
        bounds(4, frame, bounds);
        center(4, frame, center);
        float angle = rotation * 0.017453293f;
        float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
        float placedBottom = Float.NEGATIVE_INFINITY;
        for (int corner = 0; corner < 4; corner++) {
            float px = (corner & 1) == 0 ? bounds[0] : bounds[2];
            float py = (corner & 2) == 0 ? bounds[1] : bounds[3];
            float dx = (px - center[0]) * scale, dy = (py - center[1]) * scale;
            placedBottom = Math.max(placedBottom, y + sin * dx + cos * dy);
        }
        float above = Math.max(0f, 824f - placedBottom);
        float close = 1f - unit(above / 650f);
        shadowPaint.setColor(shadow);
        shadowPaint.setAlpha(Math.round(Color.alpha(shadow) * (0.22f + 0.78f * close)));
        shade.setValues(new float[] {1f, -skew, skew * 824f, 0f, -lie, 824f * (1f + lie), 0f, 0f, 1f});
        g.save();
        g.concat(shade);
        placeCharacter(g, frame, x, y, scale, rotation);
        g.concat(m);
        g.drawPath(p, shadowPaint);
        g.restore();
    }

    private void drawEchoes(Canvas g, Paint fill, int s, int frame, int ink) {
        if (frame <= 0) return;
        int previous = frame - 1;
        short[][] pl = place[s];
        float speed = (float) Math.hypot((pl[3][frame] - pl[3][previous]) / 8f, (pl[4][frame] - pl[4][previous]) / 8f)
                + Math.abs(pl[0][frame] - pl[0][previous]) / 64f * 1.5f;
        if (speed <= FAST) return;
        for (int j = ECHO.length; j >= 1; j--) {
            int f = frame - j;
            if (f < 0) continue;
            shape(s, f);
            g.save();
            g.concat(m);
            fill.setColor(ink);
            fill.setAlpha(ECHO[j - 1] / 2);
            g.drawPath(p, fill);
            g.restore();
        }
    }
}
