package tv.graphene;

import java.util.ArrayList;
import java.util.List;

/** Checks Series.group on made-up names (never the real shelf). Run by tools/voice_test.sh. */
final class SeriesTest {
    public static void main(String[] a) {
        String[] names = {
            "Apple Quest", "Apple Quest 2 - The Core", "Apple Quest III", "Apple Quest Tactics",
            "Bandit", "Big Race 98", "Big Race 2000", "Big Race World Tour",
            "Crash Party", "CTR", "Crash Runner 2",
            "Legend of Mud", "Legend of Rain",
            "Solo", "The Wheel", "The Wheel 2", "Worms Something", "Zed - First Light", "Zed Returns", "Zog CD1 Undub", "Zog CD2 Undub",
        };
        String[][] g = new String[names.length][];
        for (int i = 0; i < names.length; i++) g[i] = new String[] {names[i], "/x/" + names[i] + ".chd"};
        List<String> t = new ArrayList<>();
        List<Integer> kinds = new ArrayList<>();
        int[][] s = Series.group(g, t, kinds);
        StringBuilder got = new StringBuilder();
        for (int i = 0; i < s.length; i++) got.append(t.get(i)).append('=').append(s[i].length).append(' ');
        // Crash is a platform series and Worms is strategy, by the genre rules: they come first; the rest are "More games", by name.
        String want = "Crash=3 Worms Something=1 Apple Quest=4 Bandit=1 Big Race=3 Legend of Mud=1 Legend of Rain=1 Solo=1 The Wheel=2 Zed=2 Zog=2 ";
        if (kinds.get(0) != 0 || kinds.get(1) != 8 || kinds.get(2) != Series.KINDS.length - 1) { System.out.println("SeriesTest FAILED: genres " + kinds); System.exit(1); }
        if (!got.toString().equals(want)) { System.out.println("SeriesTest FAILED\n got  " + got + "\n want " + want); System.exit(1); }
        int all = 0; for (int[] x : s) all += x.length;
        if (all != names.length) { System.out.println("SeriesTest FAILED: " + all + " games placed of " + names.length); System.exit(1); }
        System.out.println("SeriesTest passed");
    }
}
