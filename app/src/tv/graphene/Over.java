package tv.graphene;

import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;

/**
 * The strip of words over another app (16 Dec 2026, Laurie: the voice "does not overlay the Stremio app or the YouTube app").
 * Drawn by the Home helper, which may put a window over anything without asking for more. It cannot be touched or focused, so
 * the app underneath keeps every key. It draws only while it is up: a few seconds after each spoken order, then it is gone.
 */
final class Over extends View {
    private static final long STAY = 5200L;
    private final WindowManager wm;
    private boolean up;
    private long at;
    private String words = "", says = "";
    private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG), big = new Paint(Paint.ANTI_ALIAS_FLAG), small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();

    Over(android.content.Context c) {
        super(c);
        wm = (WindowManager) c.getSystemService("window");
        pill.setColor(0xE60F173E);
        big.setColor(0xFFFFFFFF); big.setTextSize(40f); big.setTypeface(Typeface.DEFAULT_BOLD); big.setTextAlign(Paint.Align.CENTER); big.setSubpixelText(true);
        small.setColor(0xFFD6DCEB); small.setTextSize(32f); small.setTextAlign(Paint.Align.CENTER); small.setSubpixelText(true);
    }

    /** Listening (words null) or an answer. */
    void show(String w, String s) {
        words = w == null ? "" : w; says = s == null ? "" : s; at = SystemClock.uptimeMillis();
        if (!up) {
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, 200,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
            p.gravity = android.view.Gravity.BOTTOM; p.y = 70;
            try { wm.addView(this, p); up = true; } catch (RuntimeException refused) { return; }
        }
        invalidate();
    }

    void hide() { if (up) { try { wm.removeView(this); } catch (RuntimeException gone) { } up = false; } }

    @Override protected void onDraw(Canvas c) {
        long t = SystemClock.uptimeMillis() - at;
        boolean listening = Mic.held > 0 || Mic.asking;
        if (!listening && (t > STAY + 400 || (words.isEmpty() && says.isEmpty()))) { post(new Runnable() { @Override public void run() { hide(); } }); return; }
        float k = Math.min(1f, t / 180f) * (listening || t < STAY ? 1f : 1f - (t - STAY) / 400f);
        String a = listening ? (Mic.asking ? "…" : "") : words, b = listening ? "" : says;
        float w = Math.max(big.measureText(a), small.measureText(b)) + 120f, cx = getWidth() / 2f;
        if (listening) w = Math.max(w, 360f);
        r.set(cx - w / 2f, 30f, cx + w / 2f, 170f);
        pill.setAlpha((int) (230 * k)); big.setAlpha((int) (255 * k)); small.setAlpha((int) (255 * k));
        c.drawRoundRect(r, 70f, 70f, pill);
        if (listening && !Mic.asking) {                        // the same little wave the launcher draws, from the sound itself
            Paint d = small; float x0 = cx - 140f;
            for (int i = 0; i < 29; i++) {
                float v = Mic.WAVE[(Mic.waveAt + 1 + i + Mic.WAVE.length - 29) % Mic.WAVE.length];
                float h = 6f + Math.min(60f, v * 260f);
                c.drawRoundRect(x0 + i * 10f, 100f - h / 2f, x0 + i * 10f + 5f, 100f + h / 2f, 3f, 3f, d);
            }
        } else if (b.isEmpty()) c.drawText(a, cx, 114f, big);
        else { c.drawText(a, cx, 92f, big); c.drawText(b, cx, 140f, small); }
        if (listening) postInvalidateDelayed(50);              // twenty drawings a second only while sound is coming in
        else if (t < 200) postInvalidateDelayed(30);
        else if (t < STAY) postInvalidateDelayed(STAY - t);
        else postInvalidateDelayed(30);
    }
}
