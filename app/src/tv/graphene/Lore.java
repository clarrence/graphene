package tv.graphene;

/**
 * Old days and old customs, for the almanac. English and West Country lore, one quiet line each, never
 * explained and never a forecast. Written and checked by the studio, 13 Dec 2026; re-drawn from four wells on 14 Dec 2026 (specs/044-lore-lines.md)
 * (design/studio-grunts/2026-12-13-almanac.md): the month lines marked "medium" there are customs that are
 * real but whose date or place varies. Moon names are left out on purpose: only two English ones are well
 * attested, and the popular list is North American.
 */
final class Lore {
    private static final String[] MONTH = {
        "the orchards are wassailed on Old Twelvey",
        "hazel is cut a little at a time and grows again",
        "chiffchaffs arrive; blackthorn flowers white",
        "swallows come home: \u00d3r\u00f3, s\u00e9 do bheatha abhaile",
        "Jack-in-the-Green walks out, all leaves",
        "the commons: wealth we pass on whole to children",
        "in 1549 Kett's men tore down enclosing hedges",
        "first blackberries; the swifts are leaving",
        "the old rhyme of the goose and the common",
        "acorns are falling, and the redwings come in",
        "the Charter of the Forest, 1217, names pannage",
        "'The World Turned Upside Down', a 1646 ballad",
    };
    // The eight old days, as month * 100 + day. The solstices and equinoxes move by a day from year to year.
    private static final int[] DAY = {1221, 202, 320, 501, 621, 801, 922, 1031};
    private static final String[] OLD = {
        "Midwinter, Yule, about now: the shortest day, and the turn",
        "Candlemas, and Imbolc in the Gaelic year: a little more light",
        "The equinox, about now: day and night stand level",
        "May Day, Bealtaine: hawthorn, garlands, the Jack, fires for the cattle",
        "Midsummer, about now: the longest day",
        "Lammas, hlāfmæsse, the loaf-mass; Lughnasadh in the Gaelic year",
        "The equinox, about now: the night begins to win",
        "Hallowe'en, Samhain: the old year's door stands open",
    };

    /** Is this one of the eight old days? month is 0 for January. */
    static boolean old(int month, int day) {
        for (int i = 0; i < DAY.length; i++) if (DAY[i] == (month + 1) * 100 + day) return true;
        return false;
    }

    // More dated customs (Laurie, 14 Dec 2026: "pepper in some more folkloric stuff"). English, many West Country.
    // Sayings are given as sayings, never as a forecast. These do not open the Green Man's eyes: only the eight do.
    private static final int[] WHEN = {101, 105, 106, 117, 120, 201, 214, 301, 325, 401, 423, 424, 430, 529, 623, 715,
        929, 1010, 1101, 1102, 1105, 1111, 1123, 1213, 1224, 1226, 1231};
    private static final String[] CUSTOM = {
        "New Year's Day: the first foot over the step brings the luck",
        "Twelfth Night: the last of Christmas, and the greenery comes down",
        "Old Christmas Day, by the calendar they took away in 1752",
        "Old Twelfth Night: the apple trees are wassailed, cider on their roots",
        "St Agnes' Eve: go to bed without supper and dream of who you will marry",
        "St Brigid's Day, Imbolc: the ewes come into milk, a Brigid's cross over the door",
        "St Valentine's Day: the birds choose their mates",
        "St David's Day: a leek, or a daffodil",
        "Lady Day: the year used to begin today, and the rents fell due",
        "1 April 1649: the Diggers dig St George's Hill. Their song: 'stand up now'",
        "St George's Day: the mummers' hero is killed and gets up again",
        "St Mark's Eve: they said to watch the church porch at midnight",
        "May Eve: out before dawn to bring the may in",
        "Oak Apple Day: a sprig of oak for a king, though the oak is older",
        "Midsummer Eve: fires on the hills",
        "St Swithin's Day: the saying is, rain today and forty days of it",
        "Michaelmas: goose for dinner, and by the old count the pigs go to the oaks",
        "Old Michaelmas: they say pick no blackberries after today",
        "All Hallows: the dark half of the year begins",
        "All Souls: soul cakes at the door",
        "Bonfire Night: fires everywhere, and burning barrels carried at Ottery",
        "Martinmas: by the old count pannage ends; a warm day is St Martin's summer",
        "St Clement's Day: the blacksmiths' feast",
        "St Lucy's Day: the longest night, by the old calendar",
        "Christmas Eve, Bede's Modranecht, the Mothers' Night: the ashen bundle burns, and they said the cattle kneel",
        "St Stephen's Day: the wren boys go round, and sing 'king of all birds'",
        "New Year's Eve: open the back door to let the old year out",
    };

    // The months' old names (Laurie, 16 Dec 2026: "Old English festivals and Gaelic interest"). First the Old English, as Bede
    // gives them in The Reckoning of Time (725), then the Irish. Shown small beside the month, in the life calendar.
    private static final String[] OE = {"Æftera Gēola", "Solmōnaþ", "Hrēþmōnaþ", "Ēosturmōnaþ",
        "Þrimilcemōnaþ", "Ærra Līþa", "Æftera Līþa", "Wēodmōnaþ", "Hāligmōnaþ",
        "Winterfylleþ", "Blōtmōnaþ", "Ærra Gēola"};
    private static final String[] GA = {"Eanáir", "Feabhra", "Márta", "Aibreán", "Bealtaine", "Meitheamh", "Iúil", "Lúnasa",
        "Meán Fómhair", "Deireadh Fómhair", "Samhain", "Nollaig"};
    static String oldMonth(int month) { return OE[month] + "  ·  " + GA[month]; }

    /** 2 for one of the eight old days, 1 for another dated custom, 0 for none: the calendar's small marks (16 Dec 2026). */
    static int kind(int month, int day) {
        int d = (month + 1) * 100 + day;
        for (int x : DAY) if (x == d) return 2;
        for (int x : WHEN) if (x == d) return 1;
        return 0;
    }

    static String line(int month, int day) {
        int d = (month + 1) * 100 + day;
        for (int i = 0; i < DAY.length; i++) if (DAY[i] == d) return OLD[i];
        for (int i = 0; i < WHEN.length; i++) if (WHEN[i] == d) return CUSTOM[i];
        return MONTH[month];
    }

    private Lore() {}
}
