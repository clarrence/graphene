package tv.graphene;

/** Where a big name card sits (CardPlace): off the shapes' lines and the comet, never on another card or off the screen. */
public final class CardPlaceTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static boolean near(float a, float b) { return Math.abs(a - b) < 0.01f; }

    public static void main(String[] args) {
        // How much of a line lies in a box.
        check(near(CardPlace.inside(0, 50, 300, 50, 100, 0, 200, 100), 100f), "a line straight through a box 100 wide hides 100 px");
        check(near(CardPlace.inside(0, 150, 300, 150, 100, 0, 200, 100), 0f), "a line below the box hides nothing");
        check(near(CardPlace.inside(120, 20, 180, 20, 100, 0, 200, 100), 60f), "a line wholly inside counts in full");
        check(near(CardPlace.inside(150, -50, 150, 50, 100, 0, 200, 100), 50f), "a line that ends inside counts to its end");
        check(near(CardPlace.inside(0, 0, 50, 50, 100, 0, 200, 100), 0f), "a line that stops short hides nothing");
        check(near(CardPlace.inside(100, 0, 200, 100, 100, 0, 200, 100), (float) Math.sqrt(20000)), "the diagonal");
        check(near(CardPlace.inside(150, 50, 150, 50, 100, 0, 200, 100), 0f), "a point has no length");

        // The four corners about a star at (500, 500): right-up, left-up, right-down, left-down, as GridView tries them.
        float[][] box = {{560, 380, 860, 500}, {140, 380, 440, 500}, {560, 520, 860, 640}, {140, 520, 440, 640}};
        boolean[] all = {true, true, true, true};
        float[] none = new float[0];
        check(CardPlace.pick(box, all, none, 0, 0, 0, false) == 0, "open sky: the first corner, as before");

        // Orion-like: a line running up and to the right from the star, through the right-up box.
        float[] up = {500, 500, 800, 400};
        check(CardPlace.pick(box, all, up, 1, 0, 0, false) == 1, "a line through the first corner sends the card to the next clear one");
        // Lines through three corners leave only the last.
        float[] three = {500, 500, 800, 400, 500, 500, 200, 420, 500, 500, 820, 600};
        check(CardPlace.pick(box, all, three, 3, 0, 0, false) == 3, "takes the one clear corner");
        // Lines through all four: the corner hiding least.
        float[] four = {500, 500, 800, 400, 500, 500, 200, 420, 500, 500, 820, 600, 400, 560, 430, 600};
        check(CardPlace.pick(box, all, four, 4, 0, 0, false) == 3, "all crossed: the least hidden (a short stub) wins");

        // Never a corner that does not fit, however clear it is.
        boolean[] onlyFirst = {true, false, false, false};
        check(CardPlace.pick(box, onlyFirst, up, 1, 0, 0, false) == 0, "a crossed corner beats one that is off screen or on another card");
        check(CardPlace.pick(box, new boolean[4], none, 0, 0, 0, false) == -1, "nothing fits: says so, and GridView keeps its old rule");

        // The comet's head.
        check(CardPlace.pick(box, all, none, 0, 700, 440, true) == 1, "the comet under the first corner moves the card");
        check(CardPlace.pick(box, all, none, 0, 700, 440, false) == 0, "an older card does not mind the comet");
        check(CardPlace.pick(box, all, none, 0, 500, 100, true) == 0, "the comet well clear changes nothing");
        check(CardPlace.pick(box, all, none, 0, 500, 300, true) == 2, "the beads reach 130 px: a comet just above the star sends the card below");
        // A short line is better hidden than the comet.
        float[] stub = {200, 440, 260, 440};
        check(CardPlace.pick(new float[][] {box[0], box[1]}, new boolean[] {true, true}, stub, 1, 700, 440, true) == 1, "60 px of line is hidden sooner than the comet");

        float[] long1 = {560, 440, 860, 440};
        check(CardPlace.pick(new float[][] {box[0], box[1]}, new boolean[] {true, true}, long1, 1, 300, 440, true) == 1, "300 px of line is worse than the comet, which moves on");
        // A tie keeps the earlier corner (no jumping about for half a pixel).
        float[] even = {600, 440, 700, 440, 200, 440, 300, 440};
        check(CardPlace.pick(box, all, even, 2, 0, 0, false) == 2, "two equal crossings: the first clear corner after them");
        // The shape's name and a card's words: the name moves, never onto the card.
        float[][] cards = {{400f, 500f, 900f, 700f}, {400f, 720f, 900f, 800f}, {0f, 0f, 0f, 0f}, {0f, 0f, 0f, 0f}};
        check(CardPlace.clearY(1500f, 640f, 120f, cards, 2) == 640f, "a shape name beside the cards must stay where it is");
        float y1 = CardPlace.clearY(650f, 640f, 120f, cards, 1);
        check(y1 - 44f >= 700f + 12f, "a shape name on a card's words must step below them, was " + y1);
        float y2 = CardPlace.clearY(650f, 640f, 120f, cards, 2);
        check(y2 - 44f >= 800f + 12f, "stepping below one card must not land on the next, was " + y2);
        float[][] low = {{400f, 800f, 900f, 990f}};
        float y3 = CardPlace.clearY(650f, 900f, 120f, low, 1);
        check(y3 + 14f <= 800f - 12f && y3 >= 110f, "with no room below, the shape name goes above the card, was " + y3);
        // Design's one name system: the world line's rows, and the shape's name beside its figure.
        check(CardPlace.rows("Hoku-lei, in Hawaiian").length == 1, "a short world line must stay on one row");
        String[] two = CardPlace.rows("seven brothers and their sister, chased by a bear, to the Blackfoot (the Plough)");
        check(two.length == 2 && two[1].equals("to the Blackfoot (the Plough)"), "a long world line must put the people on the second row");
        float[] at = new float[2]; float[][] noCards = new float[4][4];
        check(CardPlace.beside(800f, 400f, 1100f, 500f, 80f, noCards, 0, at) && at[1] - 28f >= 500f + 20f && at[0] == 950f, "a wide figure's name must sit below it, clear by 26 px");
        float[][] under = {{700f, 510f, 1200f, 640f}};
        check(CardPlace.beside(800f, 400f, 1100f, 500f, 80f, under, 1, at) && at[1] + 8f <= 400f - 12f, "with a card below the figure, its name must go above");
        float[][] both = {{700f, 510f, 1200f, 640f}, {700f, 300f, 1200f, 395f}};
        check(!CardPlace.beside(800f, 400f, 1100f, 500f, 80f, both, 2, at) && at[1] > 500f, "with both sides taken, the name stays below and is reported as not free");
        check(CardPlace.beside(900f, 300f, 960f, 700f, 80f, noCards, 0, at) && at[0] - 80f >= 960f + 26f, "a tall figure's name must sit to its right");


        System.out.println("CardPlaceTest: all checks passed");
    }
}
