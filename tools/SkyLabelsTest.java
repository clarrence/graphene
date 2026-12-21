package tv.graphene;

public final class SkyLabelsTest {
    private static SkyLabels.Candidate candidate(String id, float x, float y, float priority) {
        SkyLabels.Candidate c = new SkyLabels.Candidate(id, id);
        c.x = x; c.y = y; c.priority = priority; c.altitude = 25f; c.visible = true; c.width = 100f;
        return c;
    }

    private static void update(SkyLabels.Layout layout, SkyLabels.Candidate[] items, float dx, float dy, long now) {
        layout.update(items, items.length, 1000f, 600f, 500f, 300f, dx, dy, 480f, 260f, 520f, 320f, now * 10);
    }

    private static boolean contains(SkyLabels.Layout layout, String id) {
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) if (id.equals(layout.label(i).id)) return true;
        return false;
    }

    private static float alpha(SkyLabels.Layout layout, String id) {
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) {
            SkyLabels.Label label = layout.label(i);
            if (id.equals(label.id)) return label.alpha;
        }
        throw new AssertionError("missing " + id);
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void safe(SkyLabels.Layout layout) {
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) {
            SkyLabels.Label a = layout.label(i);
            if (a.id == null) continue;
            check(a.left >= 32 && a.top >= 32 && a.right <= 968 && a.bottom <= 568, "screen margin");
            check(!(a.left < 532 && a.right > 468 && a.top < 332 && a.bottom > 248), "marker collision");
            check(a.alpha >= 0f && a.alpha <= 1f, "alpha bounds");
            for (int j = 0; j < i; j++) {
                SkyLabels.Label b = layout.label(j);
                if (b.id != null) check(!(a.left < b.right && a.right > b.left
                        && a.top < b.bottom && a.bottom > b.top), "label collision");
            }
        }
    }

    public static void main(String[] args) {
        SkyLabels.Candidate a = candidate("a", 220, 100, 1);
        SkyLabels.Candidate b = candidate("b", 400, 100, 1);
        SkyLabels.Candidate c = candidate("c", 600, 100, 1);
        SkyLabels.Candidate d = candidate("d", 800, 180, 1);
        SkyLabels.Candidate e = candidate("e", 240, 450, 1);
        SkyLabels.Candidate f = candidate("f", 700, 450, 1);
        SkyLabels.Candidate[] forward = {a, b, c, d, e, f};
        SkyLabels.Candidate[] reverse = {f, e, d, c, b, a};
        SkyLabels.Layout first = new SkyLabels.Layout(), second = new SkyLabels.Layout();
        update(first, forward, 1, 0, 0); update(second, reverse, 1, 0, 0);
        for (SkyLabels.Candidate item : forward)
            check(contains(first, item.id) == contains(second, item.id), "input ordering changes selection");
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) {
            SkyLabels.Label x = first.label(i), y = second.label(i);
            check(x.id == null ? y.id == null : x.id.equals(y.id) && x.left == y.left && x.top == y.top,
                    "input ordering changes layout");
        }
        safe(first); safe(second);
        check(first.needsAnimation() && first.nextFrameDelay() > 0, "initial reveal must schedule frames");
        check(first.poolAlpha(0) == 0f && first.poolAlpha(350) > 0.9f && first.poolAlpha(700) == 0f, "pool envelope");
        update(first, forward, 1, 0, 240);
        boolean partial = false;
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) {
            SkyLabels.Label label = first.label(i);
            if (label.id != null && label.alpha > 0f && label.alpha < 1f) partial = true;
        }
        check(partial, "labels fade in");
        update(first, forward, 1, 0, 700);
        check(!first.needsAnimation() && first.nextFrameDelay() == -1L, "reveal settles");
        update(first, forward, 1, 0, 5000);
        check(!first.needsAnimation(), "idle remains still");

        SkyLabels.Layout gate = new SkyLabels.Layout();
        SkyLabels.Candidate hidden = candidate("hidden", 100, 150, 100);
        hidden.visible = false;
        SkyLabels.Candidate below = candidate("below", 300, 150, 100);
        below.altitude = 0;
        SkyLabels.Candidate outside = candidate("outside", -1, 150, 100);
        SkyLabels.Candidate good = candidate("good", 700, 300, 0);
        SkyLabels.Candidate[] gated = {hidden, below, outside, good};
        update(gate, gated, 1, 0, 1000);
        check(contains(gate, "good") && !contains(gate, "hidden") && !contains(gate, "below")
                && !contains(gate, "outside"), "visibility and horizon gating");
        good.altitude = -1;
        update(gate, gated, 1, 0, 1100);
        check(!contains(gate, "good"), "below-horizon objects must disappear immediately");

        SkyLabels.Layout stable = new SkyLabels.Layout();
        SkyLabels.Candidate nearLeft = candidate("near-left", 390, 320, 0);
        SkyLabels.Candidate nearRight = candidate("near-right", 610, 320, 0);
        SkyLabels.Candidate nearTop = candidate("near-top", 500, 190, 0);
        SkyLabels.Candidate east = candidate("east", 850, 300, 0);
        SkyLabels.Candidate west = candidate("west", 150, 300, 100);
        SkyLabels.Candidate north = candidate("north", 500, 70, 0);
        SkyLabels.Candidate[] contest = {nearLeft, nearRight, nearTop, east, west, north};
        update(stable, contest, 1, 0, 0);
        update(stable, contest, 1, 0, 700);
        check(contains(stable, "near-left") && contains(stable, "near-right") && contains(stable, "near-top"),
                "nearby names are independent of direction");
        check(contains(stable, "east") && !contains(stable, "west") && !contains(stable, "north"),
                "even a high-priority distant object outside the forward sector stays hidden");
        update(stable, contest, 0, -1, 701);
        check(stable.needsAnimation(), "turn should schedule fades");
        update(stable, contest, 0, -1, 941);
        partial = false;
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) {
            SkyLabels.Label label = stable.label(i);
            if (label.id != null && label.alpha > 0f && label.alpha < 1f) partial = true;
        }
        check(partial, "sector labels fade when turning");
        safe(stable);
        update(stable, contest, 0, -1, 1181);
        check(!contains(stable, "east") && contains(stable, "north"), "turn reveals only the new sector");
        check(contains(stable, "near-left") && contains(stable, "near-right") && contains(stable, "near-top"),
                "nearby names persist while turning");
        for (long t = 1181; t <= 1900; t += 41) { update(stable, contest, 0, -1, t); safe(stable); }
        update(stable, contest, 0, -1, 2000);
        check(!stable.needsAnimation(), "replacement settles");
        nearLeft.x = 245f;
        update(stable, contest, 0, -1, 2001);
        check(contains(stable, "near-left"), "nearby boundary has hysteresis");
        nearLeft.x = 230f;
        update(stable, contest, 0, -1, 2002);
        update(stable, contest, 0, -1, 2482);
        check(!contains(stable, "near-left"), "an object leaving nearby range outside the sector fades away");
        west.pinned = true;
        update(stable, contest, 0, -1, 2483);
        check(contains(stable, "west"), "active destination stays visible outside the sector");

        SkyLabels.Layout emphasis = new SkyLabels.Layout();
        SkyLabels.Candidate localName = candidate("local", 600, 300, 0);
        SkyLabels.Candidate famous = candidate("famous", 150, 300, 0);
        famous.famous = true;
        SkyLabels.Candidate[] names = {localName, famous};
        update(emphasis, names, 1, 0, 0);
        update(emphasis, names, 1, 0, 700);
        check(alpha(emphasis, "local") > 0.99f && alpha(emphasis, "famous") >= 0.55f,
                "aimed nearby and unselected famous names stay legible");
        update(emphasis, names, -1, 0, 701);
        update(emphasis, names, -1, 0, 941);
        check(alpha(emphasis, "local") > 0.83f && alpha(emphasis, "famous") > 0.57f,
                "emphasis changes gradually without making nearby names disappear");
        update(emphasis, names, -1, 0, 1181);
        check(alpha(emphasis, "local") >= 0.83f && alpha(emphasis, "local") < 0.9f
                && alpha(emphasis, "famous") > 0.99f, "turn swaps emphasis");
        update(emphasis, names, 0, -1, 1182);
        update(emphasis, names, 0, -1, 1662);
        check(alpha(emphasis, "famous") >= 0.55f && alpha(emphasis, "famous") < 0.6f,
                "unselected famous names fade to dim, not zero");
        update(emphasis, names, 0, -1, 2000);
        check(!emphasis.needsAnimation(), "dim names settle without flicker");
        update(emphasis, names, -1, 0, 2001);
        update(emphasis, names, -1, 0, 2201);
        float rising = alpha(emphasis, "famous");
        update(emphasis, names, 0, -1, 2202);
        update(emphasis, names, 0, -1, 2301);
        check(alpha(emphasis, "famous") > rising, "an in-progress fade must not reverse when aim changes");
        update(emphasis, names, 0, -1, 3000);
        update(emphasis, names, 0, -1, 3500);
        float localLeft = 0f, localTop = 0f;
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) if ("local".equals(emphasis.label(i).id)) {
            localLeft = emphasis.label(i).left; localTop = emphasis.label(i).top;
        }
        localName.x += 3f; localName.y += 3f;
        update(emphasis, names, 0, -1, 2100);
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) if ("local".equals(emphasis.label(i).id)) {
            check(emphasis.label(i).left == localLeft && emphasis.label(i).top == localTop,
                    "small position jitter keeps the label reservation");
        }
        safe(emphasis);

        SkyLabels.Layout boundary = new SkyLabels.Layout();
        SkyLabels.Candidate edge = candidate("edge", 800, 300, 0);
        SkyLabels.Candidate[] one = {edge};
        update(boundary, one, 1, 0, 0);
        update(boundary, one, 1, 0, 700);
        update(boundary, one, (float) Math.cos(0.55), (float) Math.sin(0.55), 701);
        check(contains(boundary, "edge"), "sector edge retains labels through small rotations");
        update(boundary, one, (float) Math.cos(0.7), (float) Math.sin(0.7), 702);
        update(boundary, one, (float) Math.cos(0.7), (float) Math.sin(0.7), 1182);
        check(!contains(boundary, "edge"), "objects beyond the sector's retained edge fade away");

        SkyLabels.Layout many = new SkyLabels.Layout();
        SkyLabels.Candidate[] sector = new SkyLabels.Candidate[12];
        for (int i = 0; i < sector.length; i++) {
            sector[i] = candidate("sector-" + i, 1100 + i % 3 * 260, 280 + i / 3 * 140, 0);
            sector[i].width = 45;
        }
        many.update(sector, sector.length, 1920, 980, 300, 490, 1, 0, 270, 460, 330, 520, 0);
        int selected = 0;
        for (int i = 0; i < SkyLabels.MAX_LABELS; i++) if (many.label(i).id != null) selected++;
        check(selected == SkyLabels.MAX_SECTOR_LABELS, "sector has a fixed label limit");

        SkyLabels.Layout local = new SkyLabels.Layout();
        SkyLabels.Candidate[] ring = new SkyLabels.Candidate[8];
        for (int i = 0; i < ring.length; i++) {
            double angle = i * Math.PI / 4;
            ring[i] = candidate("local-" + i, 960f + 180f * (float) Math.cos(angle),
                    490f + 180f * (float) Math.sin(angle), 0);
            ring[i].width = 45;
        }
        local.update(ring, ring.length, 1920, 980, 960, 490, 1, 0, 930, 460, 990, 520, 0);
        for (SkyLabels.Candidate item : ring) check(contains(local, item.id), "nearby names are not capped at five");

        SkyLabels.Layout crowded = new SkyLabels.Layout();
        SkyLabels.Candidate[] cluster = {
            candidate("near-marker", 530, 300, 10), candidate("near-edge", 985, 70, 9),
            candidate("close-a", 300, 300, 8), candidate("close-b", 301, 300, 7),
            candidate("close-c", 302, 300, 6), candidate("close-d", 303, 300, 5)
        };
        for (int i = 0; i < 50; i++) {
            float angle = i * 0.1f;
            update(crowded, cluster, (float) Math.cos(angle), (float) Math.sin(angle), i * 50L);
            safe(crowded);
            if (i >= 4) check(crowded.poolAlpha(i * 500L) > 0.95f, "pool stays visible during continuous turning");
        }
        update(crowded, cluster, 0, -1, 3000);
        update(crowded, cluster, 0, -1, 3700);
        check(!crowded.needsAnimation(), "turning settles after release");
        try {
            update(new SkyLabels.Layout(), new SkyLabels.Candidate[] {a, a}, 1, 0, 0);
            throw new AssertionError("duplicate IDs must fail");
        } catch (IllegalArgumentException expected) { }
        try {
            a.x = Float.NaN;
            update(new SkyLabels.Layout(), new SkyLabels.Candidate[] {a}, 1, 0, 0);
            throw new AssertionError("nonfinite positions must fail");
        } catch (IllegalArgumentException expected) { }
        System.out.println("SkyLabelsTest passed");
    }
}
