package tv.graphene;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Checks Sky's sums against an almanac, on the Mac. Run: bash tools/sky_check.sh
 * Expected values are for Bristol, typed in from memory of almanac tables (medium confidence), not looked up today.
 * First draft by qwen3:14b on the Shard (job 035): its dates survived, its expected values (all 0) and its
 * check method (did not compile) were replaced.
 */
public class SkyCheck {
    static int fails;

    static Sky at(int y, int mo, int d, int h, int mi, int zoneHours) {
        Sky s = new Sky();
        s.update(ZonedDateTime.of(y, mo, d, h, mi, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli(), zoneHours * 3600000);
        return s;
    }

    static void near(String what, double want, double got, double within) {
        boolean ok = Math.abs(want - got) <= within;
        if (!ok) fails++;
        System.out.printf("%s %-34s wanted %7.2f, found %7.2f (within %.2f)%n", ok ? "PASS" : "FAIL", what, want, got, within);
    }

    static void is(String what, boolean want, boolean got) {
        if (want != got) fails++;
        System.out.printf("%s %-34s wanted %b, found %b%n", want == got ? "PASS" : "FAIL", what, want, got);
    }

    public static void main(String[] a) {
        Sky s = at(2026, 12, 4, 12, 0, 0);                    // winter, clock on GMT
        near("4 Dec noon: sun height (deg)", 16.3, s.sunHeight, 1.5);
        near("4 Dec: sun up (clock hours)", 7.95, s.riseFraction * 24, 0.17);     // 07:57, within 10 minutes
        near("4 Dec: sun down (clock hours)", 16.05, s.setFraction * 24, 0.17);   // 16:03
        s = at(2026, 6, 21, 12, 0, 1);                        // midsummer, clock an hour ahead
        near("21 Jun 13:00: sun height (deg)", 61.9, s.sunHeight, 1.5);
        near("21 Jun: sun up (clock hours)", 4.88, s.riseFraction * 24, 0.17);    // 04:53
        near("21 Jun: sun down (clock hours)", 21.52, s.setFraction * 24, 0.17);  // 21:31
        is("4 Dec 23:00: sun below the line", true, at(2026, 12, 4, 23, 0, 0).sunHeight < -18);
        near("9 Dec 00:52: new moon, lit", 0.0, at(2026, 12, 9, 0, 52, 0).moonLit, 0.03);
        near("24 Dec 01:28: full moon, lit", 1.0, at(2026, 12, 24, 1, 28, 0).moonLit, 0.03);
        is("16 Dec: moon growing", true, at(2026, 12, 16, 12, 0, 0).moonWaxing);
        is("30 Dec: moon shrinking", false, at(2026, 12, 30, 12, 0, 0).moonWaxing);
        System.out.println(fails == 0 ? "all passed" : fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }
}
