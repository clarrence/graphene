package tv.graphene;

/**
 * Where a big name card sits about its star in stargazing: which of its four corners keeps the words off the joined
 * shapes' lines and off the comet's head. Plain arithmetic on screen points, so it can be tested on the Mac
 * (tools/CardPlaceTest.java). Seen on the stick, 22 Dec 2026: Betelgeuse's lore lay across Orion's lines.
 */
final class CardPlace {
    private CardPlace() {}

    /** Off: a card takes the first corner that fits, chosen in its first frame, as it always did. On: it avoids the shapes and the comet.
     *  Off until Laurie has seen the pictures (specs/qa-world-names-2026-12-22/cards-*.jpg). */
    static final boolean AVOID = false;
    /** Off: the rule under a card's name is as long as its longest line of words, as it always was. On: only as long as the name.
     *  A long world line made the rule run across other things (seen: Pollux's across the Jupiter dot). Laurie chooses from the
     *  pictures (specs/qa-world-names-2026-12-22/rule-*.jpg). */
    static final boolean SHORT_RULE = false;
    /** Off: cards as they are. On (with AVOID on): design's one name system, a proposal Laurie has not seen
     *  (design/from-design-chat/2026-12-22-V002-name-system.png): the rule is the name's width plus 12 px; under it one
     *  slanted world line, the name then the people; no facts in the sky; a shape's name sits beside its figure.
     *  Not in it yet: the one typeface, the eight places, the kept and quiet forms, the facts panel (spec 049). */
    static final boolean ONE_NAME = false;

    /** The words are given this much air, in pixels, when measuring what a line crosses. */
    static final float AIR = 8f;
    /** The comet's head and the string of beads behind it stay within this of the head (the beads chat, 22 Dec 2026: four beads,
     *  the last 118 px back, each 22 px across). */
    static final float HEAD = 130f;
    /** The comet under the words costs as much as this many pixels of line. Small on purpose: the comet circles the star and
     *  passes every corner in turn, so where it is now only settles a choice between corners that are otherwise alike. */
    static final float HEAD_COST = 120f;

    /** How many pixels of the line a to b lie inside the box (left, top, right, bottom). Liang and Barsky's clipping. */
    static float inside(float ax, float ay, float bx, float by, float l, float t, float r, float b) {
        float dx = bx - ax, dy = by - ay, u0 = 0f, u1 = 1f;
        float[] p = {-dx, dx, -dy, dy}, q = {ax - l, r - ax, ay - t, b - ay};
        for (int i = 0; i < 4; i++) {
            if (p[i] == 0f) { if (q[i] < 0f) return 0f; continue; }
            float u = q[i] / p[i];
            if (p[i] < 0f) { if (u > u1) return 0f; if (u > u0) u0 = u; }
            else { if (u < u0) return 0f; if (u < u1) u1 = u; }
        }
        return (u1 - u0) * (float) Math.sqrt(dx * dx + dy * dy);
    }

    /** What a box hides: pixels of shape line under it, and the comet's head. seg holds n lines as ax, ay, bx, by. */
    static float cost(float[] box, float[] seg, int n, float cometX, float cometY, boolean comet) {
        float l = box[0] - AIR, t = box[1] - AIR, r = box[2] + AIR, b = box[3] + AIR, sum = 0f;
        for (int i = 0; i < n; i++) sum += inside(seg[4 * i], seg[4 * i + 1], seg[4 * i + 2], seg[4 * i + 3], l, t, r, b);
        if (comet && cometX > box[0] - HEAD && cometX < box[2] + HEAD && cometY > box[1] - HEAD && cometY < box[3] + HEAD) sum += HEAD_COST;
        return sum;
    }

    /**
     * The corner to use: of the boxes that fit (on the screen, on no other card), the one that hides least. The earlier
     * corner wins a tie, so a card in open sky sits where it always did. -1 when none fits.
     */
    static int pick(float[][] box, boolean[] fits, float[] seg, int n, float cometX, float cometY, boolean comet) {
        int best = -1; float least = 0f;
        for (int i = 0; i < box.length; i++) {
            if (!fits[i]) continue;
            float c = cost(box[i], seg, n, cometX, cometY, comet);
            if (best < 0 || c < least - 0.5f) { best = i; least = c; }
        }
        return best;
    }
    /** Where the joined shape's big name may sit: its baseline, moved off every card. A card's words are a wall for it.
     *  The name is 44 px letters centred on x, `half` wide each way; it takes baseline - 44 to baseline + 14.
     *  It steps down below the cards it meets (again if that lands on another); with no room below (past 1010) it goes above
     *  the highest card it met. box[i] = left, top, right, bottom of n cards. */
    static float clearY(float x, float y, float half, float[][] box, int n) {
        float top = 1e9f;
        for (int pass = 0; pass < 4; pass++) for (int i = 0; i < n; i++)
            if (x - half < box[i][2] + 16f && x + half > box[i][0] - 16f && y - 44f < box[i][3] + 12f && y + 14f > box[i][1] - 12f) {
                top = Math.min(top, box[i][1]); y = box[i][3] + 12f + 46f;
            }
        if (y > 1010f && top < 1e9f) y = Math.max(110f, top - 28f);
        return y;
    }
    /** A brief world line as one row, or two when it is long: the people ("to the Blackfoot (the Plough)") go on the second. */
    static String[] rows(String brief) {
        if (brief.length() <= 52) return new String[] {brief};
        int paren = brief.lastIndexOf(" ("), at = brief.lastIndexOf(", ", paren > 0 ? paren : brief.length());
        if (at <= 0) return new String[] {brief};
        return new String[] {brief.substring(0, at + 1), brief.substring(at + 2)};
    }

    /** Where a shape's name sits beside its figure: 26 px clear of the figure's box (l, t, r, b), on the near side of its
     *  long axis (below a wide figure, right of a tall one), or the far side if a card is there or the screen ends.
     *  The name is 32 px letters centred on at[0], baseline at[1], `half` wide each way. Returns false when both sides
     *  are taken: it then stays at the first place that is on the screen, and the caller draws it faint. */
    static boolean beside(float l, float t, float r, float b, float half, float[][] box, int n, float[] at) {
        boolean wide = r - l >= b - t; float cx = (l + r) / 2f, cy = (t + b) / 2f + 10f; int first = -1;
        for (int k = 0; k < 2; k++) {
            float x = wide ? cx : k == 0 ? r + 26f + half : l - 26f - half, y = wide ? (k == 0 ? b + 26f + 24f : t - 26f) : cy;
            if (x - half < 70f || x + half > 1850f || y - 28f < 70f || y + 8f > 1010f) continue;
            if (first < 0) { first = k; at[0] = x; at[1] = y; }
            boolean hit = false;
            for (int i = 0; i < n; i++) if (x - half < box[i][2] + 12f && x + half > box[i][0] - 12f && y - 28f < box[i][3] + 12f && y + 8f > box[i][1] - 12f) hit = true;
            if (!hit) { at[0] = x; at[1] = y; return true; }
        }
        if (first < 0) { at[0] = Math.max(70f + half, Math.min(1850f - half, cx)); at[1] = Math.max(100f, Math.min(1000f, b + 50f)); }
        return false;
    }
}
