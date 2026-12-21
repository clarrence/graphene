package tv.graphene;

/**
 * Baked seasonal calendar for Bristol / North Somerset: what is in season, what to sow
 * outdoors, and one nature line per month. No network. Under 3 KB of source.
 * Soil temperature gates the sow line: too cold means nothing to sow yet.
 */
final class Season {
    // The same harvest as pictures (Laurie, 13 Dec 2026: "actual illustrations of the veggies"). Each is a few flat
    // shapes in two colours, in the cast's own style. A first pass for the design studio to redraw.
    static final String[] VEG = {"leeks", "kale", "parsnips", "purple sprouting", "rhubarb", "watercress", "asparagus",
        "radishes", "spring onions", "broad beans", "elderflower", "strawberries", "peas", "raspberries", "runner beans",
        "courgettes", "sweetcorn", "blackberries", "plums", "apples", "damsons", "pears", "squash", "Brussels sprouts", "quinces"};
    static final int[][] MONTH = {{0, 1, 2}, {3, 4}, {3, 5}, {6, 7, 8}, {6, 9, 10}, {11, 12, 9}, {13, 14, 15},
        {16, 17, 18}, {17, 19, 20}, {19, 21, 22}, {2, 23, 24}, {2, 1, 23}};
    // 0 a root, 1 something round, 2 a stalk, 3 a pod, 4 a leafy head, 5 a cluster of berries
    private static final int[] KIND = {2, 4, 0, 4, 2, 4, 2, 1, 2, 3, 4, 1, 3, 5, 3, 3, 3, 5, 1, 1, 1, 1, 1, 4, 1};
    private static final int G = 0xFF5FA05A;
    private static final int[] C1 = {0xFFF2F0DC, 0xFF3F7F4F, 0xFFEADBB0, 0xFF7A4FA0, 0xFFE0507A, 0xFF6FBF5F, 0xFF7FB060,
        0xFFE0405A, 0xFFF2F0DC, 0xFF7FB060, 0xFFF2EDD0, 0xFFE83A4A, 0xFF6FBF5F, 0xFFE0508A, 0xFF4F9F5A, 0xFF2F7F45,
        0xFFF5D040, 0xFF4A3A7A, 0xFF7A4A9A, 0xFFD83A3A, 0xFF3F4F9A, 0xFFC8D050, 0xFFF09030, 0xFF6FA85A, 0xFFE8D050};
    private static final int[] C2 = {G, G, G, G, G, 0xFF3F7F4F, 0xFF6A5FA0, G, G, 0xFFCFE0A0, G, G, 0xFFB8E08A, G,
        0xFF7FBF7A, 0xFF4F9F5A, 0xFFFFE890, G, G, G, G, G, G, 0xFF8FC87A, G};

    // Laurie's line icons (13 Dec 2026, from SVG Repo; credit in design/veg-icons/source/ATTRIBUTION.txt), baked by
    // tools/veg_bake.py into dot-to-dot outlines on an 86 x 86 grid: two characters a corner, a space between rings,
    // "!" between the ink lines and the coloured part. OF says which icon a vegetable wears; -1 keeps the old drawing.
    private static final String[] ICON = {
        "m1f8e1Y2YDB[;[5^1c0i2o7s=uCsHmIfYUaRoRoHoGiGv9 ]4c4c;]A m5r:dG`FYG bImImO_PXSM^IXUK GZK`FeFjEnBp>r:r7p4m3i3e5b;^B_!",   // leek 115
        "s2dAg4g3e3`DcGt@t?s>fCt4t2!T=O>LA2r2t3teXhUiPgKZ@ T@YBeMfRcV7o@_DbEaE_A[FRMXNWNVGPLGUOWOWMMDPA",   // carrot 94
        "DZA[F`IeKkKtYtZsZk]e``e[bZ[bXjWqNqNkLeI`!R2M3J7F6C7@:>>9?6B2G1M2R4V;[DZHXKUOWTXZU^XbZg[lZrUuQuLtGrCn@h>e8`6[7X3 R5V6Z:_9b:d=eAjAnDrIrOnVgXaWZQVTSUOTLQJQGUCX<X8V5S4N4J6F8CAAB=D:G9K:O6",   // broccoli 182
        "R2Q3Q9C<@>?B@FDIHILGOIRJVIYG^IbIfFgBf>c<T9T3 R<W=b>d@dCcE`G]FYCTGPFLCIFEFBDBAE>N=!?A;C7H6M7T>dClJrPtVt[rangfnVpPpLoGkCgAgDkGmKmQed_lZpVqPrJoDh9S9N9K;G?D ESCTDVGVIUHT QSPTPVTVUUUT ^S]T]VaVbUbT K]I^J_N`O_O] W]V^V_Z`[_[] QfPgPhTiUhUf",   // strawberry 230
        "t1m6h3`2X3S7P9Q;]=^FiHjSlToQsLtGt@o8u3u2 a4i7p>qEoMmPlGjE`D`:U9Z6!T<LC<M5S1[1e5l;rBuIuPrUnb[jRjNhP[_RmNpHrBr<o7k4d4[7U=PPCW<",   // eggplant 124
        "hN]QRVFQ>O<P?ZAiDpIsTuXu]s`pckeZjP fRcZai_nXrTrPqMnKiKdM`P[WV @RHTOXJ^HdHjJoLqGoDiBZ!S1M5H;FCDPGQIBL:S4V6Y:]A^H_PbPbNaE_>Z6",   // corn 123
        "J1F2C4E9J<N>R=Q@T@X9a5a4`2[3U8P3 J4N5Q7S:P;L:I8F4!R@ICBH>Q>[DhKqQtVuZt_r`nafhYhOeJ`DZA SCYD_GcLeQdZ^f]m[pYrUrQqLnEfAYAQDJJE RHMIJLHPHSITJTKPNLTJTH",   // mango 146
        "H0C2C6F<L?Q>QDTDS?U:Y7_5`3^2Z3T8O2 H3M4P7R:O<K<G9E4!CD<G7M5V6`<mAtEuHvPrTr^vbugrkkp`qWpPmJfE CGdGiJmOnVn]jfeobr^sVoRoIsDr@n:c8Y9P=J _L[M[NcPdSdVeXgWgQdM",   // food 152
        "^2W4S8Q@SBT@U<V9Y6_4_2!I1E2D3E7H<L>Q>R<N;K:G4M5S9U6O3 Q?N@LBHL?X>bAjDoHrNtSuYt_qcnfhh`gW^LYBT?TASBWDZMdYe_dfbj^nYpTrOrKpFmCiAbAZCVKMNDPBSBQA G_F`FbIhPkRkSjRiNhKfJcI`",   // avocados 165
        "O6N8M>IANAP@P9U9U?WA]AX>W7!BA;D5J2Q1X2`5g<mBpdpgollrft`uXtQrLlEgBdA BDEDAI>O=[@eFm@l:h6b4[4T6M;H JD[DaIdOfXe`agYmKmEgAa@YAQEI `DfDlIpOsWr^pdkidm_mfch]hVfM",   // paprika 154
        "!N1I1C4:;3E1R3]7f?nCpMtXtcpgnofs]uWuNqCk:b3[2U3 N3S5U9U=RASCWIXMWPSPMLFKCHL@L>K=AG;F5J9A>;F6 Z5`6e9l?oDrLlHfFeCcAa@`BbDcFZIVBY<W5 >IAIENMOPQLXJ_?U=V=WIcIjKpCm:f6_4V4Q6M9J eIiJmLrRq]leflbnWqNqMo]chUhSfT[_Z[XZW[YbMlL`NYQTRRVSYR[L`J",   // lettuce 229
    };
    private static final int[] OF = {0, -1, 1, 2, -1, -1, -1, -1, 0, -1, -1, 3, -1, -1, -1, 4, 5, -1, 6, 7, 6, 8, 9, 10, 8};

    static int colour(int v) { return C1[v]; }

    /** Lay vegetable v's icon into two paths, s px to a grid step, top-left at (x, y). False: it has no icon. */
    static boolean shape(android.graphics.Path line, android.graphics.Path acc, int v, float x, float y, float s) {
        line.rewind();
        acc.rewind();
        if (OF[v] < 0) return false;
        String d = ICON[OF[v]];
        android.graphics.Path p = line;
        boolean start = true;
        for (int i = 0; i < d.length(); i++) {
            char c = d.charAt(i);
            if (c == '!') p = acc;
            if (c < '(') { start = true; continue; }
            char e = d.charAt(++i);
            float px = x + (c - 40 - (c > 92 ? 1 : 0)) * s, py = y + (e - 40 - (e > 92 ? 1 : 0)) * s;
            if (start) p.moveTo(px, py); else p.lineTo(px, py);
            start = false;
        }
        return true;
    }

    /** Draw vegetable v in a 64 px box whose top-left corner is (x, y). stroke must be a stroking paint. */
    static void draw(android.graphics.Canvas g, android.graphics.Paint fill, android.graphics.Paint stroke,
                     android.graphics.Path path, int v, float x, float y) {
        fill.setColor(C1[v]);
        stroke.setColor(C2[v]);
        stroke.setStrokeWidth(5f);
        switch (KIND[v]) {
            case 0:
                path.rewind(); path.moveTo(x + 14, y + 18); path.lineTo(x + 50, y + 18); path.lineTo(x + 32, y + 62); path.close();
                g.drawPath(path, fill);
                for (int i = -1; i <= 1; i++) g.drawLine(x + 32, y + 18, x + 32 + i * 12, y + 2, stroke);
                break;
            case 1:
                g.drawCircle(x + 32, y + 38, 22, fill);
                g.drawLine(x + 32, y + 16, x + 39, y + 4, stroke);
                break;
            case 2:
                fill.setColor(C2[v]); g.drawRoundRect(x + 23, y + 2, x + 41, y + 62, 9, 9, fill);
                fill.setColor(C1[v]); g.drawRoundRect(x + 23, y + 34, x + 41, y + 62, 9, 9, fill);
                break;
            case 3:
                g.save();
                g.rotate(-30, x + 32, y + 32);
                g.drawOval(x + 4, y + 22, x + 60, y + 42, fill);
                fill.setColor(C2[v]);
                for (int i = 0; i < 3; i++) g.drawCircle(x + 18 + i * 14, y + 32, 5, fill);
                g.restore();
                break;
            case 4:
                g.drawLine(x + 32, y + 40, x + 32, y + 62, stroke);
                for (int i = 0; i < 5; i++) g.drawCircle(x + 12 + i * 10, y + 28 - i % 2 * 12, 13, fill);
                break;
            default:
                g.drawLine(x + 32, y + 16, x + 32, y + 4, stroke);
                for (int i = 0; i < 6; i++) g.drawCircle(x + 18 + i % 3 * 14 + i / 3 * 7, y + 26 + i / 3 * 15, 9, fill);
        }
    }

    private static final String[] HARVEST = {
        "leeks, kale, parsnips",
        "purple sprouting, forced rhubarb",
        "purple sprouting, watercress",
        "asparagus, radishes, spring onions",
        "asparagus, broad beans, elderflower",
        "strawberries, peas, broad beans",
        "raspberries, runner beans, courgettes",
        "sweetcorn, blackberries, plums",
        "blackberries, apples, damsons",
        "apples, pears, squash",
        "parsnips, Brussels sprouts, quinces",
        "parsnips, kale, Brussels sprouts"
    };

    private static final String[] SOW = {
        "",
        "broad beans under cover",
        "peas, broad beans, parsnips",
        "carrots, beetroot, lettuce",
        "runner beans, courgettes, sweetcorn",
        "salad leaves, French beans",
        "spring cabbage, turnips",
        "overwintering onions",
        "winter lettuce",
        "broad beans, garlic",
        "garlic",
        ""
    };

    private static final float[] SOW_TEMP = {
        0, 0, 5, 7, 10, 7, 7, 7, 5, 5, 5, 0
    };

    private static final String[] NATURE = {
        "shortest days behind us",
        "snowdrops",
        "daffodils and frogspawn",
        "swallows arriving",
        "swifts overhead",
        "longest day",
        "house martins feeding young",
        "Perseid meteors mid-month",
        "swallows gathering",
        "redwings arriving",
        "fieldfares, bare oaks",
        "winter solstice"
    };

    static String line(int month, float soilC, boolean soilKnown) {
        int m = month < 0 || month > 11 ? 0 : month;
        StringBuilder sb = new StringBuilder();
        sb.append("in season: ").append(HARVEST[m]);
        String sow = SOW[m];
        if (sow.length() > 0) {
            if (!soilKnown || soilC >= SOW_TEMP[m])
                sb.append(" · sow: ").append(sow);
            else
                sb.append(" · too cold to sow");
        }
        sb.append(" · ").append(NATURE[m]);
        return sb.toString();
    }
}
