package tv.graphene;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * The vegetable basket for life mode (specs/041-vegetable-basket.md). Twenty vegetables and fruits a UK family
 * knows, for Bristol: when each is in season to eat, when to sow or plant it, when to pick it, one plain tip, and a
 * flat drawing. In season = full colour; out of season = the same lines, faint.
 * Months: bit 0 is January. Self-contained: uses no other launcher class. No allocation while drawing.
 */
final class Veg {
    private Veg() {}

    private static final String[] NAME = {"Carrot", "Parsnip", "Beetroot", "Potato", "Onion", "Garlic", "Leek",
        "Cabbage", "Brussels sprout", "Lettuce", "Pea", "Broad bean", "Courgette", "Squash", "Tomato", "Sweetcorn",
        "Apple", "Strawberry", "Rhubarb", "Blackberry"};
    private static final String[] PL = {"carrots", "parsnips", "beetroot", "potatoes", "onions", "garlic", "leeks",
        "cabbages", "sprouts", "lettuce", "peas", "broad beans", "courgettes", "squash", "tomatoes", "sweetcorn",
        "apples", "strawberries", "rhubarb", "blackberries"};
    // What the month line says is planted or sown, where the eating name would mislead ("Plant apples").
    private static final String[] SOWPL = {"carrots", "parsnips", "beetroot", "potatoes", "onion sets", "garlic",
        "leeks", "cabbages", "sprouts", "lettuce", "peas", "broad beans", "courgettes", "squash", "tomatoes",
        "sweetcorn", "apple trees", "strawberries", "rhubarb crowns", "blackberries"};
    // Planted (sets, tubers, cloves, trees, crowns, plants) rather than sown from seed.
    private static final boolean[] PLANT = {false, false, false, true, true, true, false, false, false, false, false,
        false, false, false, false, false, true, true, true, false};

    // Written December first: the leftmost digit is bit 11 (December), the rightmost bit 0 (January).
    //                  DNOSAJJMAMFJ
    private static final int[] EAT = {
        0b111111100111, // carrot     Jun-Mar (left in the ground or stored)
        0b111000000111, // parsnip    Oct-Mar
        0b111111100001, // beetroot   Jun-Jan
        0b111111100111, // potato     Jun-Mar (stored)
        0b111111000111, // onion      Jul-Mar (stored)
        0b111111100001, // garlic     Jun-Jan (dried)
        0b111100000111, // leek       Sep-Mar
        0b111111111111, // cabbage    all year (different kinds)
        0b111000000011, // sprouts    Oct-Feb
        0b001111110000, // lettuce    May-Oct
        0b000011100000, // pea        Jun-Aug
        0b000001100000, // broad bean Jun-Jul
        0b001111000000, // courgette  Jul-Oct
        0b111100000001, // squash     Sep-Jan (stored)
        0b001111000000, // tomato     Jul-Oct
        0b000110000000, // sweetcorn  Aug-Sep
        0b111110000111, // apple      Aug-Mar (stored)
        0b000011100000, // strawberry Jun-Aug
        0b000001111110, // rhubarb    Feb-Jul (Feb-Mar forced)
        0b000110000000  // blackberry Aug-Sep
    };
    private static final int[] SOW = {
        0b000001111100, // carrot     Mar-Jul
        0b000000011100, // parsnip    Mar-May
        0b000001111000, // beetroot   Apr-Jul
        0b000000001100, // potato     Mar-Apr
        0b001100001100, // onion sets Mar-Apr, Sep-Oct
        0b111000000010, // garlic     Oct-Dec, Feb
        0b000000111100, // leek       Mar-Jun (sow, then plant out)
        0b000011111100, // cabbage    Mar-Aug
        0b000000001100, // sprouts    Mar-Apr
        0b000011111100, // lettuce    Mar-Aug
        0b000000111100, // pea        Mar-Jun
        0b011000001110, // broad bean Feb-Apr, Oct-Nov
        0b000000111000, // courgette  Apr-Jun
        0b000000111000, // squash     Apr-Jun
        0b000000011110, // tomato     Feb-May (indoors, then out)
        0b000000111000, // sweetcorn  Apr-Jun
        0b110000000111, // apple      Nov-Mar, bare-root trees
        0b000110001100, // strawberry Mar-Apr, Aug-Sep
        0b110000000111, // rhubarb    Nov-Mar, crowns
        0               // blackberry: found, not sown
    };
    private static final int[] PICK = {
        0b011111100000, // carrot     Jun-Nov
        0b111000000111, // parsnip    Oct-Mar
        0b001111100000, // beetroot   Jun-Oct
        0b001111100000, // potato     Jun-Oct
        0b000111100000, // onion      Jun-Sep
        0b000011100000, // garlic     Jun-Aug
        0b111100000111, // leek       Sep-Mar
        0b111111111111, // cabbage    all year
        0b111000000011, // sprouts    Oct-Feb
        0b001111110000, // lettuce    May-Oct
        0b000011100000, // pea        Jun-Aug
        0b000001100000, // broad bean Jun-Jul
        0b001111000000, // courgette  Jul-Oct
        0b001100000000, // squash     Sep-Oct
        0b001111000000, // tomato     Jul-Oct
        0b000110000000, // sweetcorn  Aug-Sep
        0b001110000000, // apple      Aug-Oct
        0b000011100000, // strawberry Jun-Aug
        0b000001111000, // rhubarb    Apr-Jul
        0b000110000000  // blackberry Aug-Sep
    };
    private static final String[] TIP = {
        "Sow in early June to dodge the carrot fly.",
        "Sweeter after a frost. Slow to sprout: be patient.",
        "Pick them small for the sweetest taste.",
        "Sprout seed potatoes on a light sill first.",
        "Dry them in the sun before you store them.",
        "Needs a cold winter to split into cloves.",
        "Plant in deep holes for long white stems.",
        "Net them, or caterpillars eat the leaves.",
        "Pick from the bottom of the stalk up.",
        "Cut-and-come-again kinds grow back after picking.",
        "Eat them straight from the pod!",
        "Pinch out the tips to keep blackfly away.",
        "Pick them small and often, or they turn to marrows.",
        "Harden the skin in the sun, then it keeps for months.",
        "Pinch out the side shoots on tall kinds.",
        "Plant in a block, not a row, so wind spreads pollen.",
        "Ripe when it comes away with a gentle twist.",
        "Straw under the berries keeps them clean and dry.",
        "Eat the stalks, never the leaves: they are poisonous.",
        "Pick the dark shiny ones; red ones are not ripe."
    };
    private static final String[] MONTH = {"January", "February", "March", "April", "May", "June", "July", "August",
        "September", "October", "November", "December"};

    static int count() { return NAME.length; }
    static int columns() { return 5; }
    static String name(int v) { return NAME[v]; }
    static String tip(int v) { return TIP[v]; }
    static boolean eat(int v, int month) { return (EAT[v] >> month & 1) != 0; }
    static boolean sow(int v, int month) { return (SOW[v] >> month & 1) != 0; }
    static boolean pick(int v, int month) { return (PICK[v] >> month & 1) != 0; }
    /** Planted (sets, tubers, cloves, crowns, trees) rather than sown from seed: say "Plant", not "Sow". */
    static boolean planted(int v) { return PLANT[v]; }

    // ---- the month's stars: picked now, the shortest picking season first (the most "of now") ----
    private static final int[] TOP = new int[3];
    private static int top(int month) {
        int n = 0;
        for (int len = 1; len <= 12 && n < 3; len++)
            for (int v = 0; v < NAME.length && n < 3; v++)
                if (pick(v, month) && eat(v, month) && Integer.bitCount(PICK[v]) == len) TOP[n++] = v;
        for (int len = 1; len <= 12 && n < 3; len++)           // a thin month: fill up from the store
            for (int v = 0; v < NAME.length && n < 3; v++)
                if (eat(v, month) && !pick(v, month) && Integer.bitCount(EAT[v]) == len) TOP[n++] = v;
        return n;
    }

    private static final String[] LINE = new String[12];
    /** One line for the month, at most 70 characters, e.g. "December: sprouts, parsnips and leeks. Plant garlic." */
    static String line(int month) {
        if (LINE[month] != null) return LINE[month];
        int n = top(month), doing = -1;
        for (int len = 1; len <= 12 && doing < 0; len++)       // the thing with the shortest sowing season
            for (int v = 0; v < NAME.length && doing < 0; v++)
                if (sow(v, month) && Integer.bitCount(SOW[v]) == len) doing = v;
        String s = MONTH[month] + ".";
        for (int keep = n; keep >= 1; keep--) {
            StringBuilder b = new StringBuilder(MONTH[month]).append(':');
            for (int i = 0; i < keep; i++) b.append(i == 0 ? " " : i == keep - 1 ? " and " : ", ").append(PL[TOP[i]]);
            b.append('.');
            if (doing >= 0) b.append(PLANT[doing] ? " Plant " : " Sow ").append(SOWPL[doing]).append('.');
            if (b.length() <= 70) { s = b.toString(); break; }
        }
        return LINE[month] = s;
    }

    // ---- drawing: everything in a unit box (0..1), scaled by the caller's size ----
    private static final Paint F = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint S = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();
    static { S.setStyle(Paint.Style.STROKE); }

    /*
     * Laurie's own line drawings (their Graphene.zip, 13 Dec 2026; the panel wore my shapes until 17 Dec), recoloured, with ten more in the same
     * hand for what the set lacks. Vector drawings made by tools/veg_vector.py; the platform draws them, so they are crisp at any size.
     */
    private static final android.graphics.drawable.Drawable[] PIC = new android.graphics.drawable.Drawable[20];
    static void draw(Canvas g, android.content.Context c, int v, float cx, float cy, float size, int alpha) {
        if (PIC[v] == null) {
            int id = c.getResources().getIdentifier("veg" + v, "drawable", c.getPackageName());
            PIC[v] = c.getDrawable(id); PIC[v].setBounds(0, 0, 148, 148);
        }
        PIC[v].setAlpha(alpha);
        g.save(); g.translate(cx - size / 2f, cy - size / 2f); g.scale(size / 148f, size / 148f); PIC[v].draw(g); g.restore();
    }
    /** The month's own three, side by side, in place of a drawn basket: you see what is in season without a word. */
    static void three(Canvas g, android.content.Context c, float left, float cy, float size, int month) {
        int n = top(month);
        for (int i = 0; i < n; i++) draw(g, c, TOP[i], left + size * (0.5f + i * 1.02f), cy, size, 255);
    }

    private static final String EAT_NOW = "Eat now", SOW_NOW = "Sow now", PLANT_NOW = "Plant now",
        PICK_NOW = "Pick now", NOT_NOW = "Not in season.", BACK_IN = "Back in ", KEY = "Bright ones are in season now.";

    /**
     * The opened basket inside (left, top, width, height): every vegetable in a grid of columns() across, in-season
     * ones bright, the rest faint; a ring on chosen; to the side (or below, if the space is tall) its
     * name, what is true this month, and its tip. text is the caller's Paint (its size, colour and alignment are
     * restored afterwards); ink and inkMuted are the two text colours. Nothing is drawn under 26 px or outside.
     */
    static void open(Canvas g, android.content.Context c, float left, float top, float width, float height, int month, int chosen,
                     Paint text, int ink, int inkMuted) {
        float oldSize = text.getTextSize();
        int oldColour = text.getColor();
        Paint.Align oldAlign = text.getTextAlign();
        text.setTextAlign(Paint.Align.LEFT);
        g.save();
        g.clipRect(left, top, left + width, top + height);

        int cols = columns(), rows = (count() + cols - 1) / cols;
        boolean side = width >= height * 1.4f;
        float gridW = side ? width * .58f : width, gridH = side ? height : height * .58f;
        float cell = Math.min(gridW / cols, gridH / rows);
        float gx = left + (gridW - cell * cols) / 2f, gy = top + (gridH - cell * rows) / 2f;
        for (int v = 0; v < count(); v++) {
            float cx = gx + (v % cols + .5f) * cell, cy = gy + (v / cols + .5f) * cell;
            boolean in = eat(v, month);
            if (v == chosen) {
                R.set(cx - cell * .48f, cy - cell * .48f, cx + cell * .48f, cy + cell * .48f);
                S.setStrokeWidth(Math.max(3f, cell * .03f)); S.setColor(ink); g.drawRoundRect(R, cell * .14f, cell * .14f, S);
            }
            draw(g, c, v, cx, cy, cell * .72f, in ? 255 : v == chosen ? 150 : 74);
        }

        // The words. tx, ty: top-left of the text block; tw: its width; bottom: where it must end.
        float tx, ty, tw, bottom = top + height;
        if (side) { tx = left + gridW + width * .03f; tw = left + width - tx; ty = top + height * .06f; }
        else { tx = left + width * .04f; tw = width * .92f; ty = top + gridH + height * .02f; }
        float body = Math.max(26f, Math.min(40f, tw / 16f)), big = Math.max(body * 1.4f, 26f);
        if (chosen >= 0 && chosen < count()) {
            text.setTextSize(big); text.setColor(ink);
            ty += big;
            g.drawText(NAME[chosen], tx, ty, text);
            ty += body * .5f;
            text.setTextSize(body);
            boolean any = false;
            if (eat(chosen, month)) { ty += body * 1.35f; any = true; word(g, EAT_NOW, tx, ty, text, ink); }
            if (sow(chosen, month)) { ty += body * 1.35f; any = true; word(g, PLANT[chosen] ? PLANT_NOW : SOW_NOW, tx, ty, text, ink); }
            if (pick(chosen, month)) { ty += body * 1.35f; any = true; word(g, PICK_NOW, tx, ty, text, ink); }
            if (!any) {
                ty += body * 1.4f;
                text.setColor(inkMuted);
                g.drawText(NOT_NOW, tx, ty, text);
                int back = -1;
                for (int k = 1; k < 12 && back < 0; k++) if (eat(chosen, (month + k) % 12)) back = (month + k) % 12;
                if (back >= 0) {
                    ty += body * 1.3f;
                    g.drawText(BACK_IN, tx, ty, text);
                    float w = text.measureText(BACK_IN);
                    g.drawText(MONTH[back], tx + w, ty, text);
                    g.drawText(".", tx + w + text.measureText(MONTH[back]), ty, text);
                }
            }
            // The tip, wrapped at spaces, in ink.
            ty += body * .6f;
            text.setColor(ink);
            String t = TIP[chosen];
            int i = 0, end = t.length();
            while (i < end && ty + body * 1.3f <= bottom - body * 1.6f) {
                int n = text.breakText(t, i, end, true, tw, null);
                if (i + n < end) { int sp = t.lastIndexOf(' ', i + n); if (sp > i) n = sp - i; }
                ty += body * 1.3f;
                g.drawText(t, i, i + n, tx, ty, text);
                i += n;
                while (i < end && t.charAt(i) == ' ') i++;
            }
        }
        // The key, at the foot of the words.
        text.setTextSize(26f); text.setColor(inkMuted);
        if (text.measureText(KEY) <= tw) g.drawText(KEY, tx, bottom - 26f * .5f, text);

        g.restore();
        text.setTextSize(oldSize); text.setColor(oldColour); text.setTextAlign(oldAlign);
    }

    // One status word with a small glossy green dot before it.
    private static void word(Canvas g, String w, float x, float y, Paint text, int ink) {
        float s = text.getTextSize();
        F.setColor(0xFF8BD05A); g.drawCircle(x + s * .3f, y - s * .33f, s * .26f, F);
        F.setColor(0xD0FFFFFF); g.drawCircle(x + s * .22f, y - s * .42f, s * .07f, F);
        text.setColor(ink);
        g.drawText(w, x + s * .75f, y, text);
    }
}
