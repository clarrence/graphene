package tv.graphene;

/** The world's names (spec 053): every line fits the card, bodies exist, and a line changes only when a card arrives. */
public final class SkyNamesTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(SkyNames.WORLD_NAMES, "WORLD_NAMES is on (Laurie, 22 Dec 2026: \"switch it on\")");
        String[] shapes = {"Orion, the hunter", "the Plough", "Cassiopeia", "the Swan", "the Twins", "the Lion"};
        int lines = 0;
        for (String[] row : SkyNames.BODY) {
            check(row.length >= 2, row[0] + " has no line");
            boolean known = false;
            for (int i = 0; i < Celestial.COUNT; i++) if (row[0].equals(Celestial.name(i))) known = true;
            for (String shape : shapes) if (row[0].equals(shape)) known = true;
            check(known, row[0] + " is not a body or a shape in the sky");
            check(SkyNames.find(row[0]) >= 0 && SkyNames.BODY[SkyNames.find(row[0])] == row, row[0] + " is listed twice");
            for (int k = 1; k < row.length; k++, lines++) {
                String line = row[k];
                check(line.startsWith("to the ") || line.startsWith("in "), "not in the form 'to the people, name: meaning': " + line);
                check(line.indexOf(": ") > 0, "no meaning after a colon: " + line);
                check(!line.toLowerCase(java.util.Locale.ROOT).contains("amazon"), "law 8: " + line);
                String[] cut = SkyNames.cut(line);
                check(cut.length <= 2, "more than two lines: " + line);
                for (String part : cut) check(part.length() <= SkyNames.WIDE && !part.isEmpty(), "too wide for the card (" + part.length() + "): " + part);
                check((cut.length == 1 ? cut[0] : cut[0] + " " + cut[1]).equals(line), "cutting lost words: " + line);
            }
        }
        check(lines >= 100, "expected the sourced lines, found " + lines);

        // A line holds still while its card shows (drawing reads, never advances) and moves on by one when the card comes again.
        check(SkyNames.lines("no such star", null).length == 0, "an unknown body must have no line");
        String[] lore = {"in the Great Dog"};
        check(SkyNames.with(lore, "no such star", null) == lore, "a body without names keeps its lore untouched");
        String[] sirius = SkyNames.BODY[SkyNames.find("Sirius")];
        SkyNames.next("Sirius", null);
        String first = String.join(" ", SkyNames.lines("Sirius", null));
        check(first.equals(sirius[1]), "the first visit shows the first line");
        for (int i = 0; i < 500; i++) check(String.join(" ", SkyNames.lines("Sirius", null)).equals(first), "a line changed while its card was showing");
        String[] both = SkyNames.with(lore, "Sirius", null);
        check(both[0].equals(lore[0]) && both.length == lore.length + SkyNames.lines("Sirius", null).length, "the lore comes first and stays");
        for (int k = 2; k < sirius.length; k++) { SkyNames.next("Sirius", null); check(String.join(" ", SkyNames.lines("Sirius", null)).equals(sirius[k]), "lines are taken in turn"); }
        SkyNames.next("Sirius", null);
        check(String.join(" ", SkyNames.lines("Sirius", null)).equals(first), "after the last line the first comes round again");

        // A star in a shape takes its own lines and the shape's, one from each in turn, and misses none.
        String[] own = SkyNames.BODY[SkyNames.find("Betelgeuse")], orion = SkyNames.BODY[SkyNames.find("Orion, the hunter")];
        java.util.HashSet<String> seen = new java.util.HashSet<String>();
        SkyNames.next("Betelgeuse", "Orion, the hunter");
        check(String.join(" ", SkyNames.lines("Betelgeuse", "Orion, the hunter")).equals(own[1]), "the star's own line comes first");
        SkyNames.next("Betelgeuse", "Orion, the hunter");
        check(String.join(" ", SkyNames.lines("Betelgeuse", "Orion, the hunter")).equals(orion[1]), "then the shape's");
        for (int i = 0; i < own.length + orion.length; i++) { seen.add(String.join(" ", SkyNames.lines("Betelgeuse", "Orion, the hunter"))); SkyNames.next("Betelgeuse", "Orion, the hunter"); }
        check(seen.size() == own.length + orion.length - 2, "a line of the star or its shape was never shown");
        // A star with no lines of its own (Albireo; it was Bellatrix until she got her own) still speaks for its shape.
        check(SkyNames.find("Albireo") < 0, "Albireo was expected to have no line of its own");
        SkyNames.next("Albireo", "the Swan");
        check(SkyNames.lines("Albireo", "the Swan").length > 0, "a star in a shape must show the shape's line");

        // Never more than DEEP lines under a name, whatever the lore.
        String[] three = {"a", "b", "c"};
        for (String[] row : SkyNames.BODY) for (int k = 1; k < row.length; k++) { SkyNames.next(row[0], null); check(SkyNames.with(three, row[0], null).length <= SkyNames.DEEP, "a card deeper than " + SkyNames.DEEP + " lines: " + row[k]); }
        System.out.println("SkyNames: " + lines + " lines for " + SkyNames.BODY.length + " bodies, all fit");
    }
}
