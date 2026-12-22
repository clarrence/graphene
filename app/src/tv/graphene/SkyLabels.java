package tv.graphene;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;

/** Reusable, screen-space labels for the aiming sky. Coordinates use the caller's Canvas space. */
final class SkyLabels {
    static final int MAX_CANDIDATES = 128, MAX_LABELS = 32;
    static final int MAX_SECTOR_LABELS = 8;
    static final long FADE_MS = 4800L, POOL_MS = 700L;
    private static final float TEXT_SIZE = 30f;

    /**
     * Reuse candidates and their array. IDs must be unique and stable; altitude is in degrees.
     * Width is set by draw(); pure Layout callers provide their own measured width. Pinned
     * candidates (such as the active destination) are eligible outside the forward sector.
     */
    static final class Candidate {
        String id, name;
        float x, y, altitude, priority, width;
        boolean visible, pinned, famous;

        Candidate(String id, String name) { this.id = id; this.name = name; }
    }

    /** A reserved rectangle includes text, breathing room and its shadow. */
    static final class Label {
        String id, name;
        float left, top, right, bottom, alpha;
        private float anchorX, anchorY;
        private boolean nearby;
        private float startAlpha, target;
        private long changedAt;
    }

    /**
     * Pure screen-space selection and layout; no Android runtime is needed to exercise it.
     * Positions are anchored to the supplied object positions, never to invented sky geometry.
     * Nearby names stay bright, aimed names brighter, and familiar distant names dim.
     * Limits, screen margins and collisions may prevent some names from being placed.
     */
    static final class Layout {
        private static final float PAD = 12f, GAP = 15f, HEIGHT = 52f, MARGIN = 32f;
        private static final float HYSTERESIS = 0.18f;
        private static final float NEAR = 0.38f, NEAR_RETAIN = 0.44f;
        private static final float CONE = 0.8660254f, CONE_RETAIN = 0.819152f;
        private final Label[] labels = new Label[MAX_LABELS];
        private final int[] wanted = new int[MAX_LABELS];
        private final boolean[] wantedNearby = new boolean[MAX_LABELS];
        private final float[] wantedAlpha = new float[MAX_LABELS];
        private final boolean[] used = new boolean[MAX_CANDIDATES];
        private final float[] distances = new float[MAX_CANDIDATES], alignments = new float[MAX_CANDIDATES];
        private final Label[] existing = new Label[MAX_CANDIDATES];
        private boolean initialized, animating;
        private float lastDX, lastDY;
        private long poolAt = Long.MIN_VALUE, poolStart;

        Layout() {
            for (int i = 0; i < labels.length; i++) labels[i] = new Label();
        }

        Label label(int index) { return labels[index]; }
        boolean needsAnimation() { return animating; }
        long nextFrameDelay() { return animating ? 16L : -1L; }

        float poolAlpha(long now) {
            if (poolAt == Long.MIN_VALUE || now < poolAt || now - poolAt >= POOL_MS) return 0f;
            float in = Math.min(1f, Math.max(0f, (now - poolStart) / 180f));
            float out = Math.min(1f, Math.max(0f, (POOL_MS - (now - poolAt)) / 300f));
            return in * in * (3f - 2f * in) * out * out * (3f - 2f * out);
        }

        /**
         * markerLeft/Top/Right/Bottom must enclose the entire arrow/marker including its stroke.
         * Supply a monotonic timestamp, current positions and visible/altitude on every call.
         * Candidates with duplicate IDs, non-finite fields, invalid bounds or excessive count fail fast.
         */
        void update(Candidate[] candidates, int count, float width, float height,
                    float baseX, float baseY, float dx, float dy,
                    float markerLeft, float markerTop, float markerRight, float markerBottom,
                    long now) {
            if (candidates == null || count < 0 || count > MAX_CANDIDATES || count > candidates.length
                    || !finite(width) || !finite(height) || width <= 0f || height <= 0f
                    || !finite(baseX) || !finite(baseY) || !finite(dx) || !finite(dy)
                    || !finite(markerLeft) || !finite(markerTop) || !finite(markerRight) || !finite(markerBottom)
                    || markerRight < markerLeft || markerBottom < markerTop) {
                throw new IllegalArgumentException("invalid sky label inputs");
            }
            for (int i = 0; i < count; i++) {
                Candidate c = candidates[i];
                if (c == null || c.id == null || c.id.length() == 0 || c.name == null
                        || c.name.length() == 0 || !finite(c.x) || !finite(c.y)
                        || !finite(c.altitude) || !finite(c.priority) || !finite(c.width) || c.width < 0f) {
                    throw new IllegalArgumentException("invalid sky label candidate");
                }
                for (int j = 0; j < i; j++) {
                    if (c.id.equals(candidates[j].id)) throw new IllegalArgumentException("duplicate sky label ID");
                }
                used[i] = false;
            }
            float len = (float) Math.hypot(dx, dy);
            if (len < 0.0001f) { dx = 0f; dy = -1f; }
            else { dx /= len; dy /= len; }
            if (!initialized || (dx - lastDX) * (dx - lastDX) + (dy - lastDY) * (dy - lastDY) > 0.000004f) {
                if (!initialized || now < poolAt || now - poolAt >= POOL_MS) poolStart = now;
                initialized = true; lastDX = dx; lastDY = dy; poolAt = now;
            }
            for (int i = 0; i < count; i++) {
                Candidate c = candidates[i];
                float x = c.x - baseX, y = c.y - baseY;
                float distance = (float) Math.hypot(x, y);
                distances[i] = distance;
                alignments[i] = distance < 1f ? 0f : (x * dx + y * dy) / distance;
                existing[i] = findLabel(c.id);
            }
            int sectorCount = 0;
            float nearRadius = Math.min(width, height);
            for (int i = 0; i < MAX_LABELS; i++) wanted[i] = -1;
            for (int n = 0; n < MAX_LABELS; n++) {
                int best = -1;
                float bestScore = -Float.MAX_VALUE;
                boolean bestNearby = false, bestSector = false;
                float bestAlpha = 0f;
                for (int i = 0; i < count; i++) {
                    Candidate c = candidates[i];
                    if (used[i] || !eligible(c, width, height)) continue;
                    float distance = distances[i], alignment = alignments[i];
                    Label old = existing[i];
                    boolean retained = old != null && old.target > 0f;
                    boolean near = distance <= nearRadius * (retained && old.nearby ? NEAR_RETAIN : NEAR);
                    boolean aimed = alignment >= (retained && !old.nearby ? CONE_RETAIN : CONE);
                    boolean sector = !near && !c.pinned && aimed && sectorCount < MAX_SECTOR_LABELS;
                    if (!near && !c.pinned && !sector && !c.famous) continue;
                    float score = c.pinned ? 2000f + c.priority
                            : near ? 1000f - distance / nearRadius + c.priority * 0.01f
                            : (sector ? 500f : 0f) + c.priority + 0.5f * alignment - distance / (width + height)
                                    + (retained ? HYSTERESIS : 0f);
                    if (best < 0 || score > bestScore || (score == bestScore && c.id.compareTo(candidates[best].id) < 0)) {
                        best = i; bestScore = score; bestNearby = near; bestSector = sector;
                        bestAlpha = c.pinned || aimed && (near || sector) ? 1f : near ? 0.84f : 0.57f;
                    }
                }
                if (best < 0) break;
                wanted[n] = best; wantedNearby[n] = bestNearby; wantedAlpha[n] = bestAlpha; used[best] = true;
                if (bestSector) sectorCount++;
            }

            for (Label label : labels) {
                if (label.id == null) continue;
                advance(label, now);
                int found = find(candidates, count, label.id);
                if (found < 0 || !eligible(candidates[found], width, height)
                        || !safe(label.left, label.top, label.right, label.bottom, width, height,
                                markerLeft, markerTop, markerRight, markerBottom)) {
                    clear(label);
                    continue;
                }
                boolean keep = false;
                float target = 0f;
                for (int i = 0; i < MAX_LABELS; i++) if (wanted[i] == found) {
                    keep = true; target = wantedAlpha[i]; break;
                }
                setTarget(label, target, now);
                if (!keep) {
                    label.name = candidates[found].name;
                    if (!place(label, candidates[found], width, height, markerLeft, markerTop, markerRight, markerBottom)) {
                        clear(label);
                        continue;
                    }
                }
                if (!keep && label.alpha <= 0f) clear(label);
            }
            // Existing reservations take precedence during a crossfade, so labels never overlap.
            for (int n = 0; n < MAX_LABELS; n++) {
                int index = wanted[n];
                if (index < 0) continue;
                Candidate c = candidates[index];
                Label label = findLabel(c.id);
                if (label == null) {
                    label = emptyLabel();
                    if (label == null) continue;
                    if (!place(label, c, width, height, markerLeft, markerTop, markerRight, markerBottom)) continue;
                    label.id = c.id; label.name = c.name; label.alpha = 0f;
                    label.startAlpha = 0f; label.target = wantedAlpha[n]; label.changedAt = now;
                } else {
                    // A reused candidate may move or change name as the view changes.
                    label.name = c.name;
                    if (!place(label, c, width, height, markerLeft, markerTop, markerRight, markerBottom)) clear(label);
                }
                if (label.id != null) label.nearby = wantedNearby[n];
            }
            animating = poolAt != Long.MIN_VALUE && now >= poolAt && now - poolAt < POOL_MS;
            for (Label label : labels) {
                if (label.id != null && label.alpha != label.target) animating = true;
            }
        }

        private static boolean eligible(Candidate c, float width, float height) {
            return c.visible && c.altitude > 0f && c.x >= 0f && c.x <= width && c.y >= 0f && c.y <= height;
        }

        private static boolean finite(float value) { return !Float.isNaN(value) && !Float.isInfinite(value); }
        private Label findLabel(String id) {
            for (Label label : labels) if (id.equals(label.id)) return label;
            return null;
        }
        private Label emptyLabel() {
            for (Label label : labels) if (label.id == null) return label;
            return null;
        }
        private static int find(Candidate[] candidates, int count, String id) {
            for (int i = 0; i < count; i++) if (id.equals(candidates[i].id)) return i;
            return -1;
        }
        private static void clear(Label label) { label.id = null; label.name = null; label.alpha = 0f; }
        private static void advance(Label label, long now) {
            float t = Math.max(0f, Math.min(1f, (now - label.changedAt) / (float) FADE_MS));
            t = t * t * (3f - 2f * t);
            label.alpha = label.startAlpha + (label.target - label.startAlpha) * t;
        }
        private static void setTarget(Label label, float target, long now) {
            if (label.target != target && label.alpha == label.target) {
                label.startAlpha = label.alpha; label.target = target; label.changedAt = now;
            }
        }
        private boolean place(Label label, Candidate c, float width, float height,
                              float ml, float mt, float mr, float mb) {
            float w = c.width + PAD * 2f;
            if (label.id != null && Math.abs(c.x - label.anchorX) < 10f && Math.abs(c.y - label.anchorY) < 10f
                    && Math.abs(label.right - label.left - w) < 0.1f
                    && safe(label.left, label.top, label.right, label.bottom, width, height, ml, mt, mr, mb)
                    && !overlaps(label, label.left, label.top, label.right, label.bottom)) return true;
            for (int p = 0; p < 4; p++) {
                float left = p == 0 ? c.x + GAP : p == 1 ? c.x - GAP - w : c.x - w / 2f;
                float top = p < 2 ? c.y - HEIGHT / 2f : p == 2 ? c.y - GAP - HEIGHT : c.y + GAP;
                float right = left + w, bottom = top + HEIGHT;
                if (!safe(left, top, right, bottom, width, height, ml, mt, mr, mb)) continue;
                if (!overlaps(label, left, top, right, bottom)) {
                    label.left = left; label.top = top; label.right = right; label.bottom = bottom;
                    label.anchorX = c.x; label.anchorY = c.y;
                    return true;
                }
            }
            return false;
        }
        private boolean overlaps(Label label, float left, float top, float right, float bottom) {
            for (Label other : labels) {
                if (other != label && other.id != null && intersects(left, top, right, bottom,
                        other.left, other.top, other.right, other.bottom)) return true;
            }
            return false;
        }
        private static boolean safe(float l, float t, float r, float b, float w, float h,
                                    float ml, float mt, float mr, float mb) {
            return l >= MARGIN && t >= MARGIN && r <= w - MARGIN && b <= h - MARGIN
                    && !intersects(l, t, r, b, ml - PAD, mt - PAD, mr + PAD, mb + PAD);
        }
        private static boolean intersects(float l, float t, float r, float b, float x, float y, float z, float q) {
            return l < z && r > x && t < q && b > y;
        }
    }

    private final Layout layout = new Layout();
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG), pool = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix poolMatrix = new Matrix();
    private final Paint sector = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix sectorMatrix = new Matrix();
    private final RadialGradient poolGradient = new RadialGradient(0f, 0f, 1f,
            new int[] {0x665FD6E7, 0x343B7DB1, 0x164D4389, 0x004D4389},
            new float[] {0f, 0.38f, 0.7f, 1f}, Shader.TileMode.CLAMP);
    private final RadialGradient sectorGradient = new RadialGradient(0f, 0f, 1f,
            new int[] {0x365381A5, 0x24496091, 0x104A4A85, 0x004A4A85},
            new float[] {0f, 0.42f, 0.76f, 1f}, Shader.TileMode.CLAMP);

    SkyLabels() {
        ink.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        ink.setTextSize(TEXT_SIZE);
        ink.setTextAlign(Paint.Align.LEFT);
        pool.setShader(poolGradient);
        sector.setShader(sectorGradient);
    }

    /** Call on the UI thread after updating reusable candidates. Request nextFrameDelay() while positive. */
    void draw(Canvas canvas, Candidate[] candidates, int count, float width, float height,
              float baseX, float baseY, float dx, float dy,
              float markerLeft, float markerTop, float markerRight, float markerBottom, long now) {
        if (canvas == null || candidates == null || count < 0 || count > MAX_CANDIDATES || count > candidates.length)
            throw new IllegalArgumentException("invalid sky label draw inputs");
        for (int i = 0; i < count; i++) {
            if (candidates[i] == null || candidates[i].name == null) throw new IllegalArgumentException("missing candidate");
            candidates[i].width = ink.measureText(candidates[i].name);
        }
        layout.update(candidates, count, width, height, baseX, baseY, dx, dy,
                markerLeft, markerTop, markerRight, markerBottom, now);
        float glow = layout.poolAlpha(now);
        float length = Math.min(width, height) * 0.52f;
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        if (dx * dx + dy * dy < 0.00000001f) angle = -90f;
        sectorMatrix.reset(); sectorMatrix.setScale(length, length * 0.42f);
        sectorMatrix.postTranslate(length, 0f);
        sectorGradient.setLocalMatrix(sectorMatrix);
        sector.setAlpha(Math.round(100f + glow * 55f));
        canvas.save();
        canvas.translate(baseX, baseY); canvas.rotate(angle);
        canvas.drawOval(0f, -length * 0.42f, length * 2f, length * 0.42f, sector);
        canvas.restore();
        if (glow > 0f) {
            poolMatrix.reset(); poolMatrix.setScale(125f, 28f); poolMatrix.postTranslate(baseX, baseY);
            poolGradient.setLocalMatrix(poolMatrix);
            pool.setAlpha(Math.round(glow * 180f));
            canvas.drawOval(baseX - 125f, baseY - 28f, baseX + 125f, baseY + 28f, pool);
        }
        for (int i = 0; i < MAX_LABELS; i++) {
            Label label = layout.label(i);
            if (label.id == null || label.alpha <= 0f) continue;
            ink.setColor(Color.rgb(245, 239, 218));
            ink.setAlpha(Math.round(240f * label.alpha));
            ink.setShadowLayer(7f, 0f, 2f, Color.argb(Math.round(220f * label.alpha), 4, 10, 25));
            canvas.drawText(label.name, label.left + 12f, label.top + 35f, ink);
        }
    }

    /** Whether a point is on, or within `clear` of, a small name now showing. */
    boolean covers(float x, float y, float clear) {
        for (int i = 0; i < MAX_LABELS; i++) {
            Label label = layout.label(i);
            if (label.id != null && label.alpha > 0f && x > label.left - clear && x < label.right + clear
                    && y > label.top - clear && y < label.bottom + clear) return true;
        }
        return false;
    }
    boolean needsAnimation() { return layout.needsAnimation(); }
    long nextFrameDelay() { return layout.nextFrameDelay(); }
}
