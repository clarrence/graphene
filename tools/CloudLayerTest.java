package tv.graphene;
/** Checks CloudLayer's sums on the Mac: what is drawn for which cover, that the slide follows the wind, the light, and the clock's clear oval. Run by tools/voice_test.sh. */
public class CloudLayerTest {
    static int bad;
    static void ok(boolean pass, String what) { if (!pass) { bad++; System.out.println("FAIL " + what); } }
    static boolean near(double a, double b) { return Math.abs(a - b) < 1e-3 * Math.max(1.0, Math.abs(b)); }
    static int lit(byte[] a) { int n = 0; for (byte v : a) if (v != 0) n++; return n; }
    static Weather wind(float low, float lowDir, float high, float highDir) {
        Weather w = new Weather(); w.windLow = low; w.windLowDir = lowDir; w.windHigh = high; w.windHighDir = highDir; return w;
    }
    public static void main(String[] args) {
        // 1. Nothing is drawn under the threshold; three layers when broken; one sheet when overcast.
        ok(CloudLayer.plan(0.05f, 0f, 0.08f) == 0, "clear: nothing");
        ok(CloudLayer.plan(0.11f, 0.11f, 0.11f) == 0, "just under the threshold at each level: nothing");
        ok(CloudLayer.plan(0.40f, 0.20f, 0.30f) == 7, "broken: three layers");
        ok(CloudLayer.plan(0.40f, 0.05f, 0.05f) == 4, "low cloud alone: the low layer alone");
        ok(CloudLayer.plan(0.90f, 0.60f, 0.20f) == 8, "overcast: the one sheet");
        for (int i = 0; i < 3; i++) ok(CloudLayer.field(i, 0.119f) == null, "layer " + i + " under the threshold is not made");
        CloudLayer.bake(0.05f, 0f, 0.08f);
        // 2. More cover, more cloud; and it is soft: no dot differs from its neighbour by more than a third of the strongest
        // (a dot is four screen pixels, and the screen smooths between dots, so that is a rim at least twelve pixels wide).
        for (int i = 0; i < 3; i++) {
            byte[] a = CloudLayer.field(i, 0.2f), b = CloudLayer.field(i, 0.5f), c = CloudLayer.field(i, 0.8f);
            ok(lit(a) > 0 && lit(a) < lit(b) && lit(b) < lit(c), "layer " + i + ": more cover gives more cloud (" + lit(a) + ", " + lit(b) + ", " + lit(c) + ")");
            int top = 0, step = 0;
            for (int k = 0; k < b.length; k++) {
                int v = b[k] & 255, x = k % CloudLayer.W; top = Math.max(top, v);
                step = Math.max(step, Math.abs(v - (b[k - x + (x + 1) % CloudLayer.W] & 255)));
                if (k >= CloudLayer.W) step = Math.max(step, Math.abs(v - (b[k - CloudLayer.W] & 255)));
            }
            ok(step * 3 <= top, "layer " + i + " is soft (biggest step " + step + " of " + top + ")");
            for (int x = 0; x < CloudLayer.W; x++) ok(b[(CloudLayer.H - 1) * CloudLayer.W + x] == 0, "layer " + i + ": nothing on the horizon line");
        }
        byte[] s = CloudLayer.sheet();
        for (int y = 0; y < CloudLayer.H; y++) for (int x = 1; x < CloudLayer.W; x++) if (s[y * CloudLayer.W + x] != s[y * CloudLayer.W]) { ok(false, "the sheet is even from side to side"); y = 999; break; }
        for (int y = 110 / 4; y <= 325 / 4; y++) ok(s[y * CloudLayer.W + 240] == 0, "the sheet leaves the clock's rows clear");
        // 3. The slide follows the wind: its speed, and the way it blows.
        float west = CloudLayer.speed(CloudLayer.LOW, wind(40f, 270f, 0f, 0f));
        ok(near(west, Weather.PX_PER_KMH * 40f), "a 40 km/h west wind slides the low layer east at 1.6 px a second (" + west + ")");
        ok(near(CloudLayer.speed(CloudLayer.LOW, wind(40f, 90f, 0f, 0f)), -west), "an east wind slides it the other way");
        ok(near(CloudLayer.speed(CloudLayer.LOW, wind(80f, 270f, 0f, 0f)), 2 * west), "twice the wind, twice the speed");
        ok(Math.abs(CloudLayer.speed(CloudLayer.LOW, wind(40f, 0f, 0f, 0f))) < 1e-4 && Math.abs(CloudLayer.speed(CloudLayer.LOW, wind(40f, 180f, 0f, 0f))) < 1e-4, "wind straight at the sofa or away slides nothing");
        ok(near(CloudLayer.speed(CloudLayer.LOW, wind(40f, 225f, 0f, 0f)), west * Math.sin(Math.PI / 4)), "a south-west wind: only the part across the view");
        ok(near(CloudLayer.speed(CloudLayer.HIGH, wind(0f, 0f, 120f, 270f)), Weather.PX_PER_KMH * 120f * 1.5f / 9f), "the high layer goes by its own wind, six times slower for its height");
        ok(near(CloudLayer.speed(CloudLayer.MID, wind(40f, 270f, 120f, 270f)), (Weather.PX_PER_KMH * 40f + Weather.PX_PER_KMH * 120f) / 2f * 1.5f / 4f), "the middle layer goes by the mean of the two");
        Weather ground = new Weather(); ground.wind = 20f; ground.windDir = 270f;
        ok(near(CloudLayer.speed(CloudLayer.LOW, ground), Weather.PX_PER_KMH * 20f), "with no wind aloft known, the ground wind");
        ok(near(CloudLayer.speed(CloudLayer.LOW, wind(52f, 337.5f, 0f, 0f)), wind(52f, 337.5f, 0f, 0f).drift()), "the low layer's speed is Weather.drift()");
        CloudLayer c = new CloudLayer(); Weather w = wind(40f, 270f, 120f, 270f);
        c.step(w, 1000L); c.step(w, 11000L);
        ok(near(c.slid(CloudLayer.LOW), 16.0) && near(c.slid(CloudLayer.HIGH), 8.0), "10 s of a west wind: low 16 px, high 8 px (" + c.slid(CloudLayer.LOW) + ", " + c.slid(CloudLayer.HIGH) + ")");
        w.windLowDir = 90f; c.step(w, 21000L);
        ok(near(c.slid(CloudLayer.LOW), 0.0), "the wind turns round: the cloud comes back from where it is, with no jump");
        ok(CloudLayer.offset(16f) == CloudLayer.W - 4 && CloudLayer.offset(-16f) == 4 && CloudLayer.offset(0f) == 0, "a slide east is drawn to the left (east is on the left of a screen facing south)");
        // 4. The light.
        float[] day = new float[4], dusk = new float[4], moon = new float[4], dark = new float[4];
        CloudLayer.light(14f, -10f, 0f, day); CloudLayer.light(2f, -10f, 0f, dusk); CloudLayer.light(-40f, 25f, 0.95f, moon); CloudLayer.light(-40f, -10f, 0.95f, dark);
        ok(day[3] == 1f && day[2] > day[0], "by day: whole, pale and a little cool");
        ok(dusk[0] - dusk[2] > 40f, "by a low sun: warm");
        ok(moon[3] > 0.2f && moon[3] < 0.5f, "by moonlight: faint (" + moon[3] + ")");
        ok(dark[3] == 0f, "a moonless night: nothing");
        // 5. The clock and date (screen 745..1175 by 110..325) have no cloud on them.
        byte[] o = CloudLayer.oval();
        for (int y = 110 / 4; y <= 325 / 4; y++) for (int x = 745 / 4; x <= 1175 / 4; x++) if ((o[y * CloudLayer.W + x] & 255) != 255) { ok(false, "cloud inside the clock's box at " + x * 4 + ", " + y * 4); y = 999; break; }
        ok(o[50 * CloudLayer.W + 20] == 0 && o[50 * CloudLayer.W + 460] == 0, "away from the clock the cloud is whole");
        System.out.println(bad == 0 ? "CloudLayerTest: all passed" : "CloudLayerTest: " + bad + " FAILED");
        if (bad != 0) System.exit(1);
    }
}
