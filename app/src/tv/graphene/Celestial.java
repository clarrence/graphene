package tv.graphene;

import java.util.Locale;

/** Names and lookup for the same live bodies drawn in the stargazing wheel. */
final class Celestial {
    static final int[] EXTRA_STARS = {11, 13, 14, 15, 23, 41};
    static final String[] EXTRA_NAMES = {"Pollux", "Deneb", "Regulus", "Castor", "Dubhe", "Schedar"};
    // The first six extras keep their original IDs. New entries append after the Moon.
    private static final int[] ADDED_STARS = {
        12, 16, 17, 18, 19, 20, 21, 22, 24, 25, 26, 27, 28, 30, 31, 32, 33, 34, 35, 36,
        37, 38, 39, 40, 42, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58,
        59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78,
        79, 80, 81
    };
    private static final String[] ADDED_NAMES = {
        "Fomalhaut", "Bellatrix", "Elnath", "Alnilam", "Alnitak", "Mintaka", "Saiph", "Alioth",
        "Alkaid", "Mizar", "Merak", "Phecda", "Megrez", "Mirfak", "Alhena", "Hamal", "Alpheratz",
        "Mirach", "Almach", "Algol", "Denebola", "Algieba", "Rasalhague", "Kochab", "Caph",
        "Ruchbah", "Segin", "Alphard", "Menkalinan", "Sadr", "Albireo", "Aljanah", "Fawaris",
        "Enif", "Scheat", "Markab", "Algenib", "Alphecca", "Izar", "Eltanin", "Rastaban",
        "Vindemiatrix", "Zubeneschamali", "Tarazed", "Nunki", "Menkar", "Diphda", "Mirzam",
        "Wezen", "Adhara", "Alcyone", "Sulafat", "Kornephoros", "Zeta Herculis", "Unukalhai", "Sabik",
        "Alderamin", "Pherkad", "Cor Caroli", "Zosma", "Mebsuta", "Dschubba", "Acrab"
    };
    static final int COUNT = 24 + ADDED_STARS.length, SUN = COUNT, EARTH = COUNT + 1;
    private static final String[] EXTRA_LORE = {
        "in the Twins  ·  an orange giant  ·  about 34 light years away",
        "the Swan's tail  ·  a white supergiant  ·  very far away",
        "the Lion's heart  ·  about 79 light years away",
        "in the Twins  ·  six stars that look like one",
        "in the Plough  ·  it and its neighbour point to the Pole Star",
        "in Cassiopeia, the W  ·  an orange giant"
    };

    private Celestial() { }

    static String name(int i) {
        if (i == SUN) return "The Sun";
        if (i < 0 || i >= COUNT) return null;
        return i == 23 ? "The Moon" : i < 11 ? Stars.NAME[i] : i == 11 ? "Pole Star"
                : i < 17 ? Sky.PLANET[i - 12] : i < 23 ? EXTRA_NAMES[i - 17] : ADDED_NAMES[i - 24];
    }

    /** Returns the star catalogue index, or -1 for a non-star or invalid body. */
    static int starIndex(int body) {
        if (body >= 0 && body < 11) return body;
        if (body == 11) return 29;
        if (body >= 17 && body < 23) return EXTRA_STARS[body - 17];
        if (body >= 24 && body < COUNT) return ADDED_STARS[body - 24];
        return -1;
    }

    /** Returns the body ID for a named catalogue star, or -1 if it has no body. */
    static int bodyForStar(int star) {
        if (star >= 0 && star < 11) return star;
        if (star == 29) return 11;
        for (int i = 0; i < EXTRA_STARS.length; i++) if (EXTRA_STARS[i] == star) return 17 + i;
        for (int i = 0; i < ADDED_STARS.length; i++) if (ADDED_STARS[i] == star) return 24 + i;
        return -1;
    }

    /** Returns star lore, or null for a non-star or invalid body. */
    static String lore(int body) {
        if (body == SUN) return "the star at the centre of this sky";
        if (body >= 0 && body < 12) return Stars.LORE[body];
        if (body >= 17 && body < 23) return EXTRA_LORE[body - 17];
        if (body >= 24 && body < COUNT) return "a star in the night sky";
        return null;
    }

    static int index(String words) {
        if (words == null) return -1;
        String s = words.toLowerCase(Locale.ROOT).replaceAll("[^a-z' ]", " ").replaceAll("\\s+", " ").trim();
        s = s.replaceFirst("^(?:please )?(?:i want to |i would like to |i'd like to |can you |could you )?", "");
        s = s.replaceFirst("^(?:take me to|go to|show me|look at|point me at|find|see) (?:the )?", "");
        s = s.replaceFirst("^(?:the|a) ", "").replaceFirst(" (?:please|now)$", "").trim();
        if (s.equals("sun")) return SUN;
        if (s.matches("earth|world|globe")) return EARTH;
        if (s.equals("moon")) return 23;
        if (s.equals("polaris")) return 11;
        for (int i = 0; i < COUNT; i++) if (s.equals(name(i).toLowerCase(Locale.ROOT))) return i;
        // The shapes people know, by their chief star (the ear's own test, 21 Dec 2026: "Orion" and "the Plough" were never understood).
        for (int i = 0; i < FIGURE.length; i += 2) if (s.equals(FIGURE[i])) return index(FIGURE[i + 1]);
        // One short stray word after a name ("pollux a", "saturn me": heard from test voices) is the ear's, not the person's.
        int cut = s.lastIndexOf(' ');
        if (cut > 0 && s.length() - cut <= 4) return index(s.substring(0, cut));
        return -1;
    }
    private static final String[] FIGURE = {"orion", "betelgeuse", "hunter", "betelgeuse", "plough", "dubhe", "big dipper", "dubhe", "cassiopeia", "schedar",
        "twins", "pollux", "gemini", "pollux", "lion", "regulus", "leo", "regulus", "swan", "deneb", "cygnus", "deneb"};

    static String grammarWords() {
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < COUNT; i++) {
            String name = name(i).toLowerCase(Locale.ROOT);
            if (name.equals("the moon")) words.append(", \"the moon\"");
            else words.append(", \"").append(name).append('"');
        }
        for (int i = 0; i < FIGURE.length; i += 2) words.append(", \"").append(FIGURE[i]).append('"');
        return words.append(", \"polaris\", \"the sun\", \"earth\", \"world\", \"globe\"").toString();
    }
}
