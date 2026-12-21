# Patch: follow the sun, goodnight, crossed eyes

Files: `GridView.java` (all of it, inside `friend`, `eyes`, `pose`'s PEEK case, `build`, new fields) and `Weather.java` (one word). Anchors are exact text from the current file. Nothing here touches `morph`, `moveFocus`, `onDraw`, `diorama` or the life view keys. Nothing is read from disk; `friend`/`eyes` already run only when drawn.

Declarations relied on (all exist): `private float drop, open, open2, lookX, lookY, lean;` / `private static final float EYE_R = 9f, EYE_GAP = 44f, LOOK = 10f;` / `SKY_L = 420f, SKY_R = 1500f, HORIZON = 104f` / `P_SIZE = 150f`, `P_EYE_Y[]` / `private static float ease(float p)` / `Sky: sunHeight, moonHeight, dayFraction` / `Weather: volatile boolean known` / fields `pokeN, friendLook, pokeAt`, `POKE_MS[]`, `sky`, `weather`, shared `stroke`, `fill`. `android.graphics.Paint` is already imported.

---
## 1. Follow the sun (K2)

(a) Seen: on a shelf with no apps the big person's eyes rest turned toward the sun mark on the day line at the top of the screen (the moon mark when the sun is down and the moon is up). At midday that is straight up; at 8 in the morning it is up and to the left. Nothing moves; it is just where they look. Left/right and every poke reply still win while they act.

(b) Edit 1.1. ANCHOR (unique, inside `friend`):
```
        lookX = friendLook * LOOK;
        lookY = 0f;
        if (on && kind == 0) {
```
REPLACEMENT is in section 2 (the two features share this spot, so one combined block is given there). The gaze part of it is:
```java
        lookX = friendLook * LOOK;
        lookY = 0f;
        float hi = sky.sunHeight > 0f ? sky.sunHeight : sky.moonHeight;      // the sun's mark by day, the moon's when it is up
        if (friendLook == 0 && hi > 0f) {
            float dx = SKY_L + (SKY_R - SKY_L) * sky.dayFraction - 960f,
                  dy = HORIZON - hi * 0.6f - (800f - 2.2f * (P_SIZE - P_EYE_Y[w])),   // the eye's place on screen is (960, 800 - 2.2 * (P_SIZE - eyeY))
                  d = (float) Math.sqrt(dx * dx + dy * dy);
            lookX = LOOK * dx / d; lookY = LOOK * dy / d;
        }
```
The mark's place is the same formula `sky()` uses (`SKY_L + w * dayFraction`, `HORIZON - height * deg`, deg 0.6 on the small sky). `d` is never 0: dy is about -500.

(c) Could go wrong: `friendLook` is sticky until `build()` resets it (line `friendLook = 0; pokeAt = 0;`), so after one Left/Right press the person keeps looking sideways and no longer follows the sun. That matches what the file already does; if you want the sun back after a few seconds that needs a timer, which I left out. The grown-up moon mark is drawn at `moonHeight * deg` but the sky strip may be hidden (`skyOpen`); the gaze does not care. Checked by reading: `lookX/lookY` are in friend units before `g.scale(2.2f)`, 10 px is the same range the poke look uses (up to 17). No allocation: `Math.sqrt` on floats only.

(d) Cost guess: about 250 bytes of dex.

---
## 2. Goodnight (K7)

(a) Seen: after dusk the big person rests with eyes half shut; a poke opens them wide for the usual reply and they ease back to half shut over 417 ms. Late at night they rest with eyes fully shut (the same 2.5 px dash a blink makes); the first poke is a slow wake, eyes opening over 667 ms with no hop; later pokes that night get the usual replies. No timer: it all hangs off the poke time and ends by itself.

Rules picked. `night = sky.sunHeight < -6f`: that is where the file already starts its stars (`if (night && sky.sunHeight < -6f)`) and ends twilight, so the person sleeps when the sky does, and it follows the season (4 pm in December, 10 pm in June). `late = night && (dayFraction > 0.9167f || dayFraction < 0.25f)`: after 22:00 and before 06:00, and still dark. A five-year-old's bedtime is inside it. Half shut = openness 0.4 (lid 3.6 px of 9; the spec's guess, unmeasured on the stick).

(b) Edit 2.1. New fields. INSERT-AFTER this exact line:
```
    private boolean pokeLanded;
```
```java
    private boolean wokeUp;     // late at night, this visit: the sleeper has been woken once
    private long wakeAt;        // the poke that did it
```

Edit 2.2. In `build()`. ANCHOR `        friendLook = 0; pokeAt = 0;` REPLACEMENT:
```java
        friendLook = 0; pokeAt = 0; wokeUp = false;
```

Edit 2.3. In `friend()`. ANCHOR (these four lines, unique together; the first line alone is not):
```
        boolean on = pokeN > 0 && pokeAt > 0 && e < POKE_MS[kind];
        float up = 0f, turn = 0f, p = e / 750f;
        open = open2 = 1f;
        lookX = friendLook * LOOK;
        lookY = 0f;
```
REPLACEMENT (includes section 1's gaze and section 3's cross flag is set later, see 3.3):
```java
        boolean night = sky.sunHeight < -6f, late = night && (sky.dayFraction > 0.9167f || sky.dayFraction < 0.25f);
        if (late && !wokeUp && pokeAt > 0) { wokeUp = true; wakeAt = pokeAt; }     // the first poke of the night wakes them slowly
        boolean slow = wokeUp && pokeAt == wakeAt && e < 667;
        boolean on = !slow && pokeN > 0 && pokeAt > 0 && e < POKE_MS[kind];
        float up = 0f, turn = 0f, p = e / 750f;
        float rest = !night ? 1f : late && !wokeUp ? 0f : 0.4f;                   // 1 wide, 0.4 half shut, 0 shut
        long es = e - (pokeAt == wakeAt && wokeUp ? 667 : POKE_MS[kind]);         // time since they stopped acting
        boolean settle = !on && !slow && rest < 1f && pokeAt > 0 && es >= 0 && es < 417;
        open = open2 = slow ? ease(e / 667f) : on ? 1f : settle ? 1f - (1f - rest) * ease(es / 417f) : rest;
        lookX = friendLook * LOOK;
        lookY = 0f;
        float hi = sky.sunHeight > 0f ? sky.sunHeight : sky.moonHeight;
        if (friendLook == 0 && hi > 0f) {
            float dx = SKY_L + (SKY_R - SKY_L) * sky.dayFraction - 960f,
                  dy = HORIZON - hi * 0.6f - (800f - 2.2f * (P_SIZE - P_EYE_Y[w])),
                  d = (float) Math.sqrt(dx * dx + dy * dy);
            lookX = LOOK * dx / d; lookY = LOOK * dy / d;
        }
```
Edit 2.4. Keep frames going while the wake or the settle runs. ANCHOR (unique, appears once):
```
        if (on && hasWindowFocus()) invalidate();
```
REPLACEMENT:
```java
        if ((on || slow || settle) && hasWindowFocus()) invalidate();
```
Both end on their own (667 ms / 417 ms after the poke), so zero frames at rest; losing focus stops the invalidate chain, and the next draw on return computes the right pose from the clock.

(c) Could go wrong, and checks by reading. (1) The reply branches (`if (on && kind == 0)` ...) all read `on`; with `slow` true `on` is false so no hop, no look, no landing sound (`pokeLanded` block also needs `on`). (2) Replies that set `open = open2 = ...` (kind 0 landing, kind 2 blink) overwrite my value, fine, they start from fully open. (3) After a slow wake the next poke has a new `pokeAt`, so `pokeAt == wakeAt` is false and it gets the usual reply, then settles to 0.4 (`wokeUp` true so rest is 0.4, not 0). (4) A poke at 21:59 that crosses into "late" while on screen: `wokeUp` flips true with `wakeAt` = that old poke; harmless (`e` is large so `slow` is false, rest 0.4). (5) `pokeAt` is 0 until the first poke after `build()`, so `es` is skipped by `pokeAt > 0`. (6) The OK handler still calls `sound(Sound.MOVE)` on a slow wake: a soft note, I think fine; remove if she wants silence. (7) `sky.update` runs on every clock read (`sky.update(now, offset)` near `weather.tell(now)`), so `night` is current; I did not verify how often that is called while the screen sits idle. (8) The 417 ms settle is a hard start (no ease at e = 0 beyond `ease` itself); ok.

(d) Cost guess: about 600 bytes.

---
## 3. Crossed eyes mean failed

(a) Seen: two small crosses (an X for each eye, round-ended strokes about 5 px) replace the dots/pills for a moment. Cases built: an app that would not open (during the existing eye-read of the line), and a poke on the empty shelf while the weather is offline. Mic refused: left out.

Choice for weather: the large person on the empty shelf, only during a poke reply. Why: a rest face that is crossed whenever the Wi-Fi is down would be loud and constant on a child's screen, and the people screen would show one cross among four. Asking them (a poke) gets the honest answer; the weather line under the sky already shows the "offline" words. The state is `weather.offline`, true after any failed fetch and false after a good one (it is the same flag `tell()` uses for "  offline"). It does not cover "old but no failed try yet" (min > 40 with no flag); that case left out.

(b) Edit 3.1. `Weather.java`, make the flag readable. ANCHOR `    private volatile boolean offline;` REPLACEMENT `    volatile boolean offline;`

Edit 3.2. `GridView.java`, new field. INSERT-AFTER the line `    private boolean pokeLanded;` (same place as 2.1):
```java
    private boolean cross;      // draw the next eyes() call as two crosses (failed); eyes() puts it down again
```
Edit 3.3. In `friend()`, ANCHOR (unique): `        eyes(g, 0f, top + P_EYE_Y[w], NAVY);` REPLACEMENT:
```java
        cross = on && weather.offline;
        eyes(g, 0f, top + P_EYE_Y[w], NAVY);
```
Edit 3.4. In `eyes()`. ANCHOR (unique, both lines):
```
    private void eyes(Canvas g, float cx, float cy, int colour) {
        fill.setColor(colour);
```
REPLACEMENT:
```java
    private void eyes(Canvas g, float cx, float cy, int colour) {
        fill.setColor(colour);
        if (cross) {      // failed: each eye a small X, drawn with the shared stroke paint, which is put back as found
            cross = false;
            float sw = stroke.getStrokeWidth(), r = EYE_R * 0.8f;
            int sc = stroke.getColor();
            Paint.Cap cap = stroke.getStrokeCap();
            stroke.setColor(colour); stroke.setStrokeWidth(5f); stroke.setStrokeCap(Paint.Cap.ROUND);
            for (int k = -1; k <= 1; k += 2) {
                float ex = cx + k * EYE_GAP / 2f + lookX + skyX, ey = cy + lookY + skyY;
                g.drawLine(ex - r, ey - r, ex + r, ey + r, stroke);
                g.drawLine(ex - r, ey + r, ex + r, ey - r, stroke);
            }
            stroke.setColor(sc); stroke.setStrokeWidth(sw); stroke.setStrokeCap(cap);
            return;
        }
```
(the existing `for (int k = -1; ...)` loop follows unchanged.)

Edit 3.5. App would not open. ANCHOR (unique, in `pose`, case PEEK):
```
                if (me) lookY = LOOK * (e < 1417 ? ease(e / 417f) : 1f - ease((e - 1417) / 417f));
```
REPLACEMENT:
```java
                if (me) { lookY = LOOK * (e < 1417 ? ease(e / 417f) : 1f - ease((e - 1417) / 417f)); cross = true; }
```
`pose()` is always followed by an `eyes()` for that same person (the people-screen loop and the tile eyes), and `eyes()` clears the flag, so a stale `true` cannot leak to another call. Only the mover's eyes (`me`) cross. The PEEK moment is the one played at `play(PEEK, focusCol)` when the tile's launch failed; the two `play(NOPE, ...)` sites (`in == null`, `catch (RuntimeException refused)` on the early path) play NOPE, which is also the wrong-code moment, so I did not cross those.

Mic refused: left out. `Mic.java` is the F11/F12 test listener; it has no refused state, only the free string `what = t.toString()` from a `catch (Throwable)`, and it draws text, not a face. A clean hook would be a new `static volatile boolean refused` plus a rule for when the person shows it, which is invented state. Add it when the real voice feature exists.

(c) Could go wrong: (1) `stroke`'s style, effect and typeface are not touched; its colour, width and cap are restored. `stroke.setPathEffect(FROST)` is set elsewhere (cold weather) and is left in place; a frosty path effect would roughen the crosses, so if `weather.tempC < 0` they may look dashed. I did not test this; if it looks wrong, clear and restore the effect in the same branch. (2) The tile-mark `eyes(...)` call near the shelf header does not call `pose`, so it would draw dots, and `cross` is false there because `eyes()` always clears it. (3) `cross` set in `pose` for a tile whose `eyes` call is skipped (e.g. `closed` path) would leak to the next `eyes` call; I read the people loop and saw each pose is followed by eyes, but did not read every branch of the tile drawer.

(d) Cost guess: about 450 bytes.

---
## Total and unsure

Total guess: about 1.3 KB, so 45 KB budget impact is small. All of it is unbuilt; no compile was run.

Unsure:
- Whether `sky.update` is refreshed while a shelf sits idle (affects when "night" flips; only matters on the next poke or redraw).
- The half-shut value 0.4 and the late-night hours (22:00 to 06:00) are my picks, not measured on the stick.
- The 417 ms settle and the 667 ms wake follow the spec's DOZE/WAKE numbers; the lid minimum is 2.5 px so openness 0 draws a dash, not a line of zero height.
- Whether crossed eyes under `stroke` with the FROST effect read well.
- The line numbers I saw while reading shifted between two reads (someone is editing), so apply by anchor; edits 1.1, 2.3 and 3.3 all sit inside `friend()` and must be done in one pass with the other engineer's changes there.
