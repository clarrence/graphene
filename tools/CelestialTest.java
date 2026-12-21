package tv.graphene;

public final class CelestialTest {
    public static void main(String[] args) {
        expect(15, "Jupiter");
        expect(0, "Sirius");
        expect(16, "Please take me to Saturn");
        expect(23, "the moon");
        expect(23, "go to the Moon");
        expect(11, "Polaris");
        expect(Celestial.SUN, "the sun");
        if (!"The Sun".equals(Celestial.name(Celestial.SUN))
                || !"the star at the centre of this sky".equals(Celestial.lore(Celestial.SUN))) {
            throw new AssertionError("Sun name and orbit lore");
        }
        expect(Celestial.EARTH, "Show me the Earth");
        expect(Celestial.EARTH, "Please take me to the globe");
        expect(Celestial.EARTH, "I'd like to see the world");
        expect(-1, "Pluto");
        expect(17, "Pollux");
        expect(22, "Schedar");
        expect(24, "Fomalhaut");
        expect(25, "Please show me Bellatrix now");
        expect(26, "go to Elnath");
        expect(82, "I'd like to see Cor Caroli");
        expect(86, "find Acrab please");
        expect(58, "Scheat");
        expect(59, "Markab");
        expect(77, "Zeta Herculis");
        expect(-1, "Sarin");
        equal(12, Celestial.starIndex(24), "Fomalhaut catalogue index");
        equal(16, Celestial.starIndex(25), "Bellatrix catalogue index");
        equal(77, Celestial.starIndex(82), "Cor Caroli catalogue index");
        equal(81, Celestial.starIndex(86), "Acrab catalogue index");

        int[] oldStars = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 29, -1, -1, -1, -1, -1, 11, 13, 14, 15, 23, 41, -1};
        for (int body = 0; body < oldStars.length; body++) {
            equal(oldStars[body], Celestial.starIndex(body), "old body " + body);
        }
        equal(-1, Celestial.starIndex(-1), "negative body");
        equal(-1, Celestial.starIndex(Celestial.SUN), "sun sentinel");
        equal(-1, Celestial.starIndex(Celestial.EARTH), "earth sentinel");
        equal(-1, Celestial.bodyForStar(-1), "negative star");
        equal(-1, Celestial.bodyForStar(43), "unnamed star");
        equal(-1, Celestial.bodyForStar(Stars.N), "out-of-range star");
        for (int body = 0; body < Celestial.COUNT; body++) {
            int star = Celestial.starIndex(body);
            if (star >= 0) {
                equal(body, Celestial.bodyForStar(star), "star round trip " + star);
                expect(body, Celestial.name(body));
                if (Celestial.lore(body) == null || Celestial.lore(body).isEmpty()) {
                    throw new AssertionError("missing star lore for " + body);
                }
            }
        }
        if (!Stars.LORE[0].equals(Celestial.lore(0)) || !Stars.LORE[11].equals(Celestial.lore(11))
                || !Celestial.lore(17).equals("in the Twins  ·  an orange giant  ·  about 34 light years away")
                || Celestial.lore(23) != null) {
            throw new AssertionError("star lore and non-star contract");
        }

        String grammar = Voice.grammar();
        if (!grammar.contains("\"jupiter\"") || !grammar.contains("\"the moon\"") || !grammar.contains("\"polaris\"")
                || !grammar.contains("\"earth\"") || !grammar.contains("\"world\"") || !grammar.contains("\"globe\"")
                || !grammar.contains("\"fomalhaut\"") || !grammar.contains("\"cor caroli\"")
                || !grammar.contains("\"acrab\"")) {
            throw new AssertionError("body names and aliases must be available to the on-stick grammar");
        }
        for (int body = 0; body < Celestial.COUNT; body++) {
            String name = Celestial.name(body).toLowerCase(java.util.Locale.ROOT);
            if (!grammar.contains("\"" + name + "\"")) throw new AssertionError("grammar missing " + name);
        }
    }

    private static void expect(int index, String words) {
        int actual = Celestial.index(words);
        if (actual != index) throw new AssertionError(words + " mapped to " + actual + ", expected " + index);
    }

    private static void equal(int expected, int actual, String label) {
        if (actual != expected) throw new AssertionError(label + ": " + actual + ", expected " + expected);
    }
}
