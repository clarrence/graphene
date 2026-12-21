package tv.graphene;

import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;

/**
 * A drawing kept by the graphics chip, so that showing it again costs almost nothing. Two uses (17 Dec 2026): the people screen while the big sky
 * opens or shuts (it was drawn twice over for every picture, 18 to 34 ms of the processor), and the day's clouds (three soft layers mixed
 * for every picture, though they move a pixel or two a second). Needs Android 10; before that, or without the chip, ready() says no
 * and the caller draws as it always did.
 */
final class Still {
    private final RenderNode node;
    long at;               // when it was last drawn, by uptimeMillis; 0 for never
    private final int w, h;
    /** flat: the chip keeps the finished picture itself, not only the list of things to draw. Worth it when many layers are mixed. */
    Still(int w, int h, boolean flat) {
        this.w = w; this.h = h;
        if (Build.VERSION.SDK_INT >= 29) { node = new RenderNode("still"); node.setPosition(0, 0, w, h); if (flat) node.setUseCompositingLayer(true, null); }
        else node = null;
    }
    boolean ready(Canvas g) { return node != null && g.isHardwareAccelerated(); }
    Canvas open(long now) { at = now; return node.beginRecording(w, h); }
    void shut() { node.endRecording(); }
    boolean kept() { return at != 0 && node.hasDisplayList(); }
    void show(Canvas g) { g.drawRenderNode(node); }
    void show(Canvas g, float alpha) { node.setAlpha(alpha); g.drawRenderNode(node); }
    void drop() { if (at != 0) { at = 0; node.discardDisplayList(); } }
}
