package tv.graphene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Games of one series stand on the shelf as one stack (Laurie, 21 Dec 2026: "the games that are all of the same series
 * to be grouped as a stack"). The series is worked out from the names alone, on the stick, each time the shelf is read:
 * no list of games is kept in the app, so a game dropped on the Shard tomorrow joins its stack by itself.
 *
 * The rule. A name's stem is its words up to the first figure, Roman figure or dash: "Name Two 3 - Something" gives
 * "name two". Games with the same stem are a series. A stem also takes in the longer names that begin with it
 * ("Name Two Tactics"), if it has two words or more, or a numbered game has shown it to be a series name.
 * ALIAS is for the few a rule cannot know: first words that mean a series whatever follows.
 */
final class Series {
    /** First word (or whole stem) -> the series it belongs to. Small on purpose; add a line when a stack is missing a game. */
    static final String[][] ALIAS = {
        {"crash", "Crash"}, {"ctr", "Crash"},
        {"blood omen", "Legacy of Kain"}, {"legacy of kain", "Legacy of Kain"},
        {"r4", "Ridge Racer"}, {"ridge", "Ridge Racer"},
        {"parappa", "PaRappa"}, {"um jammer lammy", "PaRappa"},
    };

    /**
     * Light genres (Laurie, 21 Dec 2026: "some light genre grouping as well"). The shelf stands in this order, by name within each.
     * A rule is the beginning of a stem (whole words) and the genre's place in KINDS. Anything no rule knows goes last, as "More games".
     */
    static final String[] KINDS = {"Platform", "Adventure", "Role-playing", "Racing", "Fighting", "Horror", "Shooting", "Puzzle and music", "Sport and strategy", "More games"};
    private static final String[][] KIND = {
        {"0", "crash", "ctr", "spyro", "rayman", "croc", "gex", "klonoa", "pandemonium", "ape escape", "tomba", "heart of darkness", "oddworld"},
        {"1", "tomb raider", "metal gear", "syphon filter", "blood omen", "legacy of kain", "castlevania", "medievil"},
        {"2", "alundra", "breath of fire", "chrono", "final fantasy", "grandia", "legend of dragoon", "legend of mana", "lunar", "suikoden",
              "valkyrie profile", "vagrant story", "wild arms", "xenogears", "parasite eve"},
        {"3", "gran turismo", "need for speed", "colin mcrae", "destruction derby", "driver", "micro machines", "motor toon", "ridge racer", "r4",
              "wipeout", "twisted metal", "vigilante"},
        {"4", "tekken", "bloody roar", "bushido blade", "marvel vs", "soul blade", "street fighter"},
        {"5", "resident evil", "dino crisis", "silent hill"},
        {"6", "doom", "quake", "medal of honor", "point blank", "time crisis"},
        {"7", "iq", "parappa", "um jammer", "roll away"},
        {"8", "tony hawks", "civilization", "worms"},
    };
    static int kind(String stem) {
        for (String[] k : KIND) for (int i = 1; i < k.length; i++)
            if (stem.equals(k[i]) || stem.startsWith(k[i] + " ")) return k[0].charAt(0) - '0';
        return KINDS.length - 1;
    }

    /** The words that carry the name: lower case, no "the" in front, cut at the first figure, Roman figure or dash. */
    static String stem(String name) {
        StringBuilder s = new StringBuilder();
        String[] w = name.trim().split("\\s+");
        for (int i = 0; i < w.length; i++) {
            String t = w[i].toLowerCase(Locale.UK).replaceAll("[^a-z0-9]", "");
            if (i == 0 && t.equals("the") && w.length > 1) continue;
            boolean colon = w[i].endsWith(":");
            if (s.length() > 0 && (w[i].equals("-") || t.matches("\\d+|[ivx]{2,}|v|\\d+[a-z]{0,2}|(cd|disc|disk)\\d+"))) break;
            if (t.length() == 0) continue;
            s.append(s.length() > 0 ? " " : "").append(t);
            if (colon) break;
        }
        return s.length() > 0 ? s.toString() : name.toLowerCase(Locale.UK);
    }
    /** Was the name cut short by a figure or a dash? Then what is left is a series name, even if it is one word. */
    private static boolean cut(String name, String stem) {
        return stem.split(" ").length < name.trim().split("\\s+").length - (name.toLowerCase(Locale.UK).startsWith("the ") ? 1 : 0);
    }

    /**
     * The shelf as slots, in the shelf's own order. Each slot is the places (in `games`) of its games: one for a game alone,
     * two or more for a series. `titles` gets each slot's name: the game's, or the series' as its games spell it.
     * `kinds` gets each slot's genre, as a place in KINDS. The slots come genre by genre, in the shelf's order within each.
     */
    static int[][] group(String[][] games, List<String> titles, List<Integer> kinds) {
        int n = games.length;
        String[] stem = new String[n];
        HashSet<String> proven = new HashSet<>();
        HashMap<String, Integer> count = new HashMap<>();
        for (int i = 0; i < n; i++) {
            stem[i] = stem(games[i][0]);
            if (cut(games[i][0], stem[i])) proven.add(stem[i]);
            Integer c = count.get(stem[i]);
            count.put(stem[i], c == null ? 1 : c + 1);
        }
        Map<String, List<Integer>> by = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            String key = null, first = stem[i].split(" ")[0];
            for (String[] a : ALIAS) if (a[0].equals(first) || a[0].equals(stem[i])) key = "=" + a[1];
            if (key == null) {
                key = stem[i];
                // The shortest stem that is this one's beginning, whole words only, and is known to be a series.
                for (int sp = stem[i].indexOf(' '); sp > 0; sp = stem[i].indexOf(' ', sp + 1)) {
                    String head = stem[i].substring(0, sp);
                    if (count.containsKey(head) && (head.indexOf(' ') > 0 || proven.contains(head))) { key = head; break; }
                }
            }
            List<Integer> l = by.get(key);
            if (l == null) by.put(key, l = new ArrayList<>());
            l.add(i);
        }
        int[][] out = new int[by.size()][];
        int o = 0;
        List<Map.Entry<String, List<Integer>>> order = new ArrayList<>(by.entrySet());
        final String[] st = stem;
        java.util.Collections.sort(order, new java.util.Comparator<Map.Entry<String, List<Integer>>>() {      // a stable sort: names keep their order within a genre
            public int compare(Map.Entry<String, List<Integer>> a, Map.Entry<String, List<Integer>> b) { return kind(st[a.getValue().get(0)]) - kind(st[b.getValue().get(0)]); }
        });
        for (Map.Entry<String, List<Integer>> e : order) {
            List<Integer> l = e.getValue();
            kinds.add(kind(stem[l.get(0)]));
            out[o] = new int[l.size()];
            for (int k = 0; k < out[o].length; k++) out[o][k] = l.get(k);
            String first = games[out[o][0]][0];
            if (out[o].length == 1) titles.add(first);
            else if (e.getKey().startsWith("=")) titles.add(e.getKey().substring(1));
            else {      // the series' name as the first game spells it: as many of its words as the stem has
                String[] w = first.trim().split("\\s+");
                int words = e.getKey().split(" ").length + (w[0].equalsIgnoreCase("the") && w.length > 1 ? 1 : 0);
                StringBuilder t = new StringBuilder();
                for (int k = 0; k < Math.min(words, w.length); k++) t.append(k > 0 ? " " : "").append(w[k]);
                titles.add(t.toString().replaceAll("[:\\-]+$", "").trim());
            }
            o++;
        }
        return out;
    }
}
