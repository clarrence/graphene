package tv.graphene;
/** Checks Sky.turn and Sky.nextFull against almanac times. Run: javac -d /some/empty/folder app/src/tv/graphene/Sky.java app/src/tv/graphene/Stars.java tools/TurnTest.java, then java -cp that folder tv.graphene.TurnTest */
public class TurnTest {
    static void see(String what, double got, String want) {
        double w = java.time.LocalDateTime.parse(want).toEpochSecond(java.time.ZoneOffset.UTC) / 86400.0;
        System.out.printf("%-18s wanted %s  out by %.0f min%n", what, want, (got - w) * 1440);
    }
    public static void main(String[] a) {
        see("winter 2024", Sky.turn(2024, true), "2024-12-21T09:21"); see("winter 2025", Sky.turn(2025, true), "2025-12-21T15:03");
        see("winter 2026", Sky.turn(2026, true), "2026-12-21T20:50"); see("winter 2027", Sky.turn(2027, true), "2027-12-22T02:42");
        see("summer 2025", Sky.turn(2025, false), "2025-06-21T02:42"); see("summer 2027", Sky.turn(2027, false), "2027-06-21T14:11");
        double d = java.time.LocalDate.of(2026, 12, 17).toEpochDay();
        see("full Dec 2026", Sky.nextFull(d), "2026-12-24T01:28"); see("full Nov 2026", Sky.nextFull(d - 40), "2026-11-24T14:53");
        see("full Dec 2025", Sky.nextFull(d - 385), "2025-12-04T23:14");
        for (int i = 0; i < 42; i += 6) { double lean = Math.toRadians(-23.44 * Math.cos(2 * Math.PI * i / 365.0)); System.out.printf("%d days after: %.1f min more%n", i, Sky.upFor(lean) - Sky.upFor(-Sky.TILT)); }
    }
}
