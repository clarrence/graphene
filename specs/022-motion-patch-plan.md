# 022: motion patch plan (per-shape motion, the landing before the cut, held OK)

*13 Dec 2026. A plan only: nothing in `app/` was edited, built or installed. Written from a read of `GridView.java` (1,173 lines, the working tree as it stood, which has uncommitted changes, so line numbers may drift by a few if you commit or rebase first) and of the design notes. Every number marked "estimate" is unmeasured. Nothing below has been run.*

Confidence key: **H** read directly from code or notes, **M** derived by arithmetic from the code, **L** a guess about Android or the stick that must be measured.

---

## 0. Two things found while reading that change the plan

1. **On a shelf, every per-shape table is indexed by the tile's column, not by the person (H).** `pose(c, true)` is called with the column `c` (line 1143), and `pose` uses `i & 3` (lines 206, 249). `play(.., focusCol)` makes `mover` the column too, so `BLINK_MS[mover & 3]` (line 128) and `BUMP_K` / `NOPE_D` pick a shape by which tile is lit. A Leilani shelf's wall bump depends on whether you are in column 0, 1, 2 or 3. This is probably part of "they all move the same": on a shelf the four people are randomly mixed. Fixed in section 1, change B0.
2. **A held OK can freeze the screen (H for the code path, L for how often).** Auto-repeats (`getRepeatCount() > 0`) fall past the hop guard at line 787, hit line 788 (`removeCallbacks(frame); running = false; moment = NONE;`), and only then return at line 801. So in today's code, holding OK on a person with no remembered app: `carryOn()` starts NOPE at the first repeat, the second repeat (about 50 ms later, **L**) kills NOPE after one or two drawings and returns without a final `invalidate()`, leaving a half-crouched, eyes-shut person on screen until the next key. The fix (section 3, change C5) is needed by the new hold anyway.

---

## 1. What is per-shape today

Index 0..3 = Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle.

| Thing | Per-shape now? | Where (line) | Values |
|---|---|---|---|
| Colour, pale partner | yes | 320, 321 | `P_COLOUR`, `P_PALE` |
| Body outline | yes | 981-998 (`body`) | triangle (wider base), circle, square, quarter-circle |
| Eye height on the body | yes | 316 | `P_EYE_Y` = 95 / 72 / 60 / 78 |
| Idle blink interval | yes, **but seen at most once** | 98, used 128 | 5000 / 2400 / 6600 / 5800 ms; after a key-driven blink one idle blink fires, then nothing (16 spec) |
| Hop height | yes (height only) | 99, used 189 | 0.42 / 0.36 / 0.28 / 0.33 of the body (63 / 54 / 42 / 50 px) |
| Hop timing (rise 250, hang 333, fall 167) | **no, identical** | 186-188, 157-160 | one curve for all |
| Landing | **no landing is ever seen** (section 2) | 131 | none |
| Wall bump, login lean | yes | 100, used 250 | 10 / 8 / 5 / 7 px |
| Wall bump, shelf look | yes (but see 0.1) | 101, used 251 | 1 / 1 / 0.6 / 0.8 x LOOK |
| Nope crouch depth | yes (but see 0.1) | 102, used 206 | 22 / 18 / 14 / 16 px |
| Nope timing, eyes shut 375 ms, look at you | **no** | 203-208 | identical |
| Blink on focus arrival (208 ms, 5 drawings) | no (and the design notes say it must be 5 frames for every character) | 92, 202 | `EYE` |
| Back with nothing behind (lean) | **no** | 235-241 | 12 px for all |
| Squint (wrong code 2), effort (wrong code 3), lockdown, peek, doze, wake | **no** | 209-231, 232, 242, 243 | identical; only reachable for grown-ups, and `Apps.LOCK` is false now, so unreachable today |
| Eye size, gap, look range | no | 94 | `EYE_R` 9, `EYE_GAP` 44, `LOOK` 10 |
| Shadow | no (width follows `drop` only; its colour never changes) | 883-886 | `1 + drop / 108` |
| Move sound note | yes | 143, `Sound` | by `focusCol` |

What the measured files say each shape is (`design/motion-sheets/measurements.txt`, handover 1b; M = median over the five Lotties, so read with the caveat in amendment 17 that baked expressions make frame counts export artefacts):

| Shape | Character | Measured hints |
|---|---|---|
| Triangle (Dillian) | light, alert, curious, the one who tries hardest | highest jumps; hang 14-16 f; eyes shut longest before an effort (45-48 f); lands and "wobbles finding its feet"; rests with the biggest sway (10 degrees); blink gap 3.3-7.2 s |
| Circle (Leilani) | lively, bouncy | the 0.36 hop is hers (C); practice bounce before a big jump (dip 0.23 to 0.83); blinks most (2.2-2.6 s); dead still at rest in C |
| Square (Sam) | heavy, steady, calm, saves effort for the biggest jump | shortest hang (7-13 f), lowest small hops; blinks least (6.4-6.8 s); eyes shut 23 f before the big one; sways at rest in C (12 degrees) |
| Quarter-circle (Uncle Lol) | solid, willing, watchful | mid hops, even rise/fall, nearly no turn (3-15 degrees); blink gap 5.0-6.6 s; eyes lead |

**The finding behind "they all move the same":** the only per-shape things a person sees on a normal visit are hop height (a 21 px spread), the wall-lean amount, and an eye height. Timing, the landing, the arrival blink, the refusal and the idle blink are the same or nearly never seen. The circle's 2.4 s blink rate (the thing that makes her lively) is seen once after a key press, then never.

Rigid-body rule check: every change below moves, tilts sideways (`lean`) or changes eyes and shadow. The one scale is the held-OK moment, and it is a single uniform scale of the whole body, eyes included.

---

## 2. Complaint 2 first: "we still don't see the jump land before the cut"

*(Done first because complaint 1's landing proposal builds on it.)*

### Intent

When a person is chosen they hop, touch down, and the shelf cuts in. Let the touch-down be on screen for five drawings (about 208 ms): contact, the shadow at full width, one blink, then the hard cut on the settled body.

### Where the cut happens today (H, with arithmetic M)

`frame` (lines 118-139) runs, for each step: `invalidate()`, then `if (e < LENGTH[moment]) { postDelayed(this, nextIn(e)); return; }`, and only on the step where `e >= LENGTH` does it reach line 131: `else if (m == HOP) { sound(Sound.LAND); person = mover; build(); }`.

- `invalidate()` on that last step only books a drawing; the drawing runs a moment later, **after** `build()` has set `person` to the chosen person. So the only drawing that would have shown the landed pose (`e` clamped to 750, `drop` exactly 0) is the first shelf drawing. The landing is never shown.
- `hop()` (lines 184-190) lands with a cubic: `up = 1 - p^3`, fast at the very end. Drawings happen at about 0, 42, 84, ... 252, [one held wait to 583], 625, 667, 709, then the step at about 751 ends it. The last login drawing a person sees is at **about 709 ms** (±16 ms of scheduling), where `p = (709 - 583) / 167 = 0.75` and `up = 1 - 0.43 = 0.57`.
- So the last thing seen is the body **57 % of the peak still in the air**: triangle 36 px, circle 31 px, square 24 px, quarter-circle 28 px above the ground, shadow at 0.67 to 0.78 of full width (`sh = 1 + drop/108`), eyes open. Then the shelf. Contact never appears, and the `LAND` sound plays on the cut, 40 ms after the last login drawing.
- The shadow only ever changes width. Its colour is `t.tile` always, so "at its darkest" does not exist in the code (see questions).

### Timing

| | ms | frames at 24 fps | what is on screen |
|---|---|---|---|
| now: rise | 0-250 | 6 | up, eyes open |
| now: hang | 250-583 | 8 (one drawing held) | at the top |
| now: fall | 583-750 | 4 | 625 almost at peak, 667 87 %, 709 57 % |
| now: cut | about 751 | | shelf; contact never drawn |
| after: contact | 750 | drawing 1 | drop 0, shadow full width, eyes half, `LAND` sound |
| after: settle | 750-958 | drawings 2-5 | eyes shut, shut, half, open (the blink `EYE`); per-shape settle (section 1 change B2) |
| after: cut | about 960 | | shelf, eyes open on both sides of the cut |

Drawings for a tap: 12 now, 17 after (+5). Tap-to-shelf time: 750 ms to 958 ms. **Minimum version** if 208 ms is too slow: `LENGTH[HOP] = 875`, and drop `/ 208f` to `/ 125f` in the settle code: three landed drawings (751, 793, 835), blink half / shut / shut, cut on shut eyes.

### Code changes

**A1. Length.** Line 109:

```java
    private static final long[] LENGTH = {0, 208, 375, 667, 2625, 30000, 1834, 208, 667, 750, 167, 667};
```
becomes (the HOP entry 750 to 958, and a 13th entry for the hold in section 3):

```java
    private static final long[] LENGTH = {0, 208, 375, 667, 2625, 30000, 1834, 208, 667, 958, 167, 667, 792};
```

**A2. The landed pose and the blink.** Line 220:

```java
            case HOP: if (me) hop(e); break;
```
becomes (the settle extras from section 3's B2 are included here; if you only want the landing, delete the three lines marked `// B2`):

```java
            case HOP:
                if (!me) break;
                hop(e);
                if (e >= 750) {   // touched down: the blink, with the shape's own settle, and then the cut
                    float u = (e - 750) / 208f;
                    open = EYE[(int) Math.min(4, (e - 750) / (FRAME_MS * LAND_SLOW[shape]))];
                    drop -= LAND_REB[shape] * (float) Math.sin(Math.PI * u);                       // B2
                    lean = LAND_SWAY[shape] * (float) Math.sin(2 * Math.PI * u) * (1f - u);        // B2
                    lookX = AWAY[shape];                                                           // B2
                }
                break;
```
(`LAND_SLOW`, `LAND_REB`, `LAND_SWAY`, `AWAY`, and `shape` are defined in section 1, B0 and B2. For the landing-only version write `EYE[(int) Math.min(4, (e - 750) / FRAME_MS)]`.) `hop(e)` already returns `up = 0` for `ms >= 750` (the `Math.min(1f, ...)` clamp at line 188), so `drop` is exactly 0 for the whole settle.

**A3. The landing sound moves to contact.** Line 131:

```java
            else if (m == HOP) { sound(Sound.LAND); person = mover; build(); }
```
becomes:

```java
            else if (m == HOP) { person = mover; build(); }
```
and in `frame`, line 122 (`invalidate();`) gets a line before it:

```java
            if (moment == HOP && e >= 750 && !landed) { landed = true; sound(Sound.LAND); }
            invalidate();
```
New field next to `lastKey` (line 116): `private boolean landed;`. In `play(...)` (lines 146-153) add `landed = false;` after `moment = m;`. A latch is needed because frames are 42 ms apart with scheduling jitter, so "the first frame at or after 750" cannot be recognised by arithmetic alone. (`EFFORT` also calls `hop()` but is `moment == EFFORT`, so it is unaffected.)

**Bytes (estimate, L):** A1 0; A2 about 90 with B2 lines, about 45 without; A3 about 55. Total about 100 to 145.

---

## 3. Complaint 1: "the characters all move the same"

### Intent

Make the four hop, land, refuse and lean as four different bodies while staying rigid: the triangle is light and fussy, the circle bouncy, the square heavy and still, the quarter-circle watchful with its eyes. Three tiers, cheapest first; tier 1 and the bug fix are the minimum.

### The numbers

| | Triangle | Circle | Square | Quarter-circle | Why (H = notes) |
|---|---|---|---|---|---|
| Hop height (`HOP_H`) | 0.46 | 0.36 | 0.22 | 0.30 | spread widened from 0.42 / 0.36 / 0.28 / 0.33 (63 to 42 px) to 69 / 54 / 33 / 45 px; the circle's 0.36 is her measured C hop (H) |
| Rise ends (`HOP_R`, ms / frames) | 208 / 5 | 250 / 6 | 292 / 7 | 250 / 6 | light leaves the ground quickly, heavy slowly (M) |
| Hang ends (`HOP_F`, ms) | 583 | 542 | 458 | 500 | hang 375 / 292 / 167 / 250 ms = 9 / 7 / 4 / 6 f; measured order triangle > circle > quarter-circle > square (M) |
| Fall (750 - `HOP_F`) | 167 | 208 | 292 | 250 | the remainder; total stays 750 so `EFFORT`'s `2625 = 1875 + 750` and the hang skip stay valid. The cube curve keeps all four fast into the ground. **Check the square feels heavy; if the long fall reads floaty, move 40 ms from its fall to its rise** |
| Settle sideways rock (`LAND_SWAY`, px) | 9 | 0 | 0 | 0 | the triangle "wobbles finding its feet" (H); also its head-shake in the nope |
| Settle rebound (`LAND_REB`, px) | 0 | 14 | 0 | 0 | the circle's practice bounce, kept tiny (H); also its nope pop-up |
| Settle blink speed (`LAND_SLOW`) | 1 | 1 | 2 | 1 | the square closes slowly and the cut lands on shut eyes (the others cut on open eyes); the heavy one is tired by the effort (23 f squint, M) |
| Eyes after settle / refusal (`AWAY`, x px) | 0 | 0 | 0 | -10 | quarter-circle eyes lead and look along the row at the others (it is always rightmost) instead of at you (watchful) |
| Back-with-nothing lean | 15 | 12 | 7.5 | 10.5 | `1.5 x BUMP_L`, replacing the flat 12 |
| Shadow at contact | unchanged | unchanged | unchanged | unchanged | optional, see questions |

Not changed on purpose: the arrival blink stays 208 ms, 5 drawings, for everyone (handover 1b rule 9, "for every character"); idle blink rates stay as spec 016; shapes never deform; no rotation is added (the notes allow turns, the triangle measures up to 140 degrees in the air, but rotation is a new code path and a design call, see questions).

### Code changes

**B0. Shape index by person on a shelf (the bug in section 0).** In `pose` (line 193-196):

```java
        long e = Math.min(SystemClock.uptimeMillis() - mStart, LENGTH[moment]);
        boolean me = i == mover || mover < 0;
        drop = lean = 0f;
```
becomes:

```java
        long e = Math.min(SystemClock.uptimeMillis() - mStart, LENGTH[moment]);
        boolean me = i == mover || mover < 0;
        int shape = (person < 0 ? i : person) & 3;     // on a shelf i is the tile's column; the shape is the person's
        drop = lean = 0f;
        zoom = 1f; wash = 0;                           // the held-OK pose (section 4); safe to add now
```
NOPE (line 206): `NOPE_D[i & 3]` becomes `NOPE_D[shape]`. BUMP (line 249): delete `int sh = i & 3;` and use `shape` in lines 250-251 (`BUMP_L[shape]`, `BUMP_K[shape]`). Do **not** name the new local `s`, `c`, `p` or `sh`: `s` and `c` are already declared without braces inside `case SQUINT` and `case CLOSED`, which share the switch scope. Line 128:

```java
                postDelayed(idleBlink, BLINK_MS[mover & 3]);
```
becomes:

```java
                postDelayed(idleBlink, BLINK_MS[(person < 0 ? mover : person) & 3]);
```
Estimate about 40 bytes.

**B1. Hop timing per shape.** Lines 99 and 186-188. Replace the table and add two:

```java
    private static final float[] HOP_H   = {0.42f, 0.36f, 0.28f, 0.33f}; // hop height factor
```
with:

```java
    private static final float[] HOP_H   = {0.46f, 0.36f, 0.22f, 0.30f}; // hop height factor
    private static final int[] HOP_R = {208, 250, 292, 250};     // the rise ends (ms)
    private static final int[] HOP_F = {583, 542, 458, 500};     // the fall starts (ms); the hop is 750 ms for all four
```
and in `hop()` the three lines

```java
        if (ms < 250) { float p = 1f - ms / 250f; up = 1f - p * p * p; }      // 87% of the height in the first half
        else if (ms < 583) up = 1f;                                           // the hang: 333 ms
        else { float p = Math.min(1f, (ms - 583) / 167f); up = 1f - p * p * p; }   // 12% in the first half
```
become:

```java
        int r = HOP_R[mover & 3], f = HOP_F[mover & 3];
        if (ms < r) { float p = 1f - (float) ms / r; up = 1f - p * p * p; }   // 87% of the height in the first half
        else if (ms < f) up = 1f;                                             // the hang, as long as this shape likes
        else { float p = Math.min(1f, (ms - f) / (750f - f)); up = 1f - p * p * p; }   // 12% in the first half
```
`nextIn` lines 159-160:

```java
        long h = moment == HOP ? e : moment == EFFORT ? e - 1875 : -1;     // the hang, held at the top
        if (h >= 250 && h < 583) return 583 - h;
```
become:

```java
        long h = moment == HOP ? e : moment == EFFORT ? e - 1875 : -1;     // the hang, held at the top
        if (h >= HOP_R[mover & 3] && h < HOP_F[mover & 3]) return HOP_F[mover & 3] - h;
```
(`mover` is never negative while `h >= 0`; a -1 would still index safely through `& 3`.) Estimate about 70 bytes.

**B2. Settle and refusal extras.** New constants beside line 102:

```java
    private static final float[] LAND_SWAY = {9f, 0f, 0f, 0f};       // settle: the triangle's sideways rock, px
    private static final float[] LAND_REB  = {0f, 14f, 0f, 0f};      // settle: the circle's tiny rebound, px
    private static final int[]   LAND_SLOW = {1, 1, 2, 1};           // settle: how slowly the blink runs (2 = the square's heavy blink)
    private static final float[] AWAY      = {0f, 0f, 0f, -LOOK};    // where the eyes end up after a landing or a refusal (x)
```
The settle itself is the `case HOP` in A2. The refusal, lines 203-208:

```java
            case NOPE:   // shut, crouch a tenth, rise without taking off, open looking at you
                if (!me) break;
                open = e < 375 ? 0f : 1f;
                drop = NOPE_D[i & 3] * (e < 167 ? ease(e / 167f) : 1f - ease((e - 167) / 208f));
                if (e >= 375) lookY = LOOK;
                break;
```
becomes:

```java
            case NOPE:   // shut, crouch a tenth, rise without taking off, open looking at you
                if (!me) break;
                open = e < 375 ? 0f : 1f;
                drop = NOPE_D[shape] * (e < 167 ? ease(e / 167f) : 1f - ease((e - 167) / 208f));
                if (e >= 167 && e < 375) drop -= LAND_REB[shape] * (float) Math.sin(Math.PI * (e - 167) / 208.0);   // the circle thinks about a bounce
                lean = LAND_SWAY[shape] * (float) Math.sin(4 * Math.PI * e / 375.0);                                  // the triangle shakes its head
                if (e >= 375) { lookY = LOOK; lookX = AWAY[shape]; }
                break;
```
`lean` is only drawn on the login screen (line 882), which is where a person's NOPE happens (a locked grown-up or a hold with nothing to carry on). On a shelf the rock and rebound do nothing visible (the shelf ignores `lean`; the tile's `drop` is also not drawn there), as the existing crouch already does. Estimate about 180 bytes for the four tables plus A2's lines plus these.

**B3. The Back-with-nothing lean per shape.** Line 238:

```java
                lean = -12f * p;
```
becomes:

```java
                lean = -1.5f * BUMP_L[shape] * p;
```
Estimate +0 to +10 bytes. (This case is on the login screen only.)

### Timing for the changed hop (24 fps)

| Shape | rise | hang | fall | settle | tap to shelf | drawings |
|---|---|---|---|---|---|---|
| Triangle | 208 ms / 5 f | 375 / 9 (one drawing) | 167 / 4 | 208 / 5 | 958 ms | about 16 |
| Circle | 250 / 6 | 292 / 7 | 208 / 5 | 208 / 5 | 958 | about 17 |
| Square | 292 / 7 | 167 / 4 | 292 / 7 | 208 / 5 | 958 | about 18 |
| Quarter-circle | 250 / 6 | 250 / 6 | 250 / 6 | 208 / 5 | 958 | about 17 |

(Drawing counts are M: they depend on whether the hang wait skips drawings, which happens only where the hang is more than one frame.)

---

## 4. Complaint 3: held OK as its own moment

### Intent

A tap still hops in. Held OK (the first auto-repeat) turns the hop's hang into a charge: eyes shut, the whole body grows evenly (never squashed), the person's own colour floods the screen in four steps until the body disappears into it, two navy eyes open on a flat colour, and the app opens over it. The colour holds while the app wakes, and the system's activity fade does the "fade down into the app".

### What happens, step by step

Assumption (**L, must be measured on the stick**): Android sends the first repeat about 500 ms after key-down and then every 50 ms. Measure with `adb shell getevent -lt` while Laurie holds OK, or log `uptimeMillis` in `onKeyDown` when `getRepeatCount() == 1`. The plan tolerates a repeat anywhere from about 250 to 700 ms, see C4.

| Time | Event | Screen |
|---|---|---|
| key-down (repeat 0) | unchanged: `play(HOP, focusCol)` (line 808) | the hop starts for the person; the other three open their eyes and watch (the existing watchers rule) |
| about 500 ms (repeat 1) | `carryOn(false)` checks there is something to carry on to (same checks as today, including NOPE if not), then starts `HOLD` from where the hop is. `HOLD` is moment 12, length 792 | the person is at or near the top of the hop |
| HOLD 0-125 ms (3 f) | eyes close to shut; the body eases to the peak it was already near | anticipation in the eyes, as in every jump in her files |
| 125-542 ms (10 f) | uniform scale from 1 to a per-shape size (triangle 2.4, circle 2.2, square 1.8, quarter-circle 2.1), eased `ease()` (0.7, 0, 0.3, 1), pivoting at the body's bottom-centre so it grows up and sideways, never down into the name | the body grows; eyes grow with it (one scale for the whole body) |
| 250-667 ms (10 f) | the person's colour fills the screen in four steps: 25 %, 50 %, 75 %, 100 % (alpha 64 / 128 / 192 / 255, drawn after the other three people so they sink under it, before the held body) | the other three watch, then are covered; the held body merges into its own colour |
| 667-792 ms (3 f) | flat colour, the held one's eyes open (a hard cut from shut to open), name pill and name still on top | "colour with two eyes" |
| 792 ms | `carryOn(true)` starts the app; the colour stays up | the system's activity transition fades the colour away into the app (see C3), and the colour covers the app's cold start |
| total | about 1.3 s from key-down if the repeat is at 500 ms | about 19 drawings in the HOLD, plus the hop's 12 before |

**What the other three do:** nothing new. The existing watcher rule (eyes open, looking at the lit one) already runs; the colour then covers them. One mover at a time is kept: only the held one moves or changes.

**Let go early (before 667 ms of the HOLD):** the scale and colour cut away in one drawing (a hard cut, which the brand likes), and the hop resumes at the start of its fall: the body drops, lands (section 2, with its settle) and the shelf opens, exactly as for a tap. So "OK means OK; a hold is a bonus". Let go after 667 ms: the app launches anyway (the colour was already full). Alternative, if Laurie dislikes the cut: play the hold backwards (about 60 more bytes); see questions.

**Press and release with nothing to carry on:** NOPE as today. The hop that began at key-down is replaced by NOPE at the first repeat, and the person stays on the people screen (same as today, spec 017).

**Back during the hold:** swallowed (as it is during a hop). Home works as always.

**Resting hint (no motion, no new text):** under the lit person's name, the muted age line already says when. Put a small ring with a dot, the look of the remote's centre button, to the left of that line, only when that person has something to carry on to (the same condition that shows the age). It is two circles at 120 alpha, drawn only when the screen is drawn, so nothing at rest changes. Laurie removed the words "Hold OK" as too wordy, so this is a picture standing in for them. It may not be enough on its own (**L**, only she can say whether it reads).

### Code changes

**C0. Constants, fields, length** (line 107-108 and 109, 115):

```java
            PEEK = 6, LEAN = 7, DOZE = 8, HOP = 9, BUMP = 10, WAKE = 11;
```
becomes `PEEK = 6, LEAN = 7, DOZE = 8, HOP = 9, BUMP = 10, WAKE = 11, HOLD = 12;` and `LENGTH` gets its 13th entry (A1). Beside the other tables:

```java
    private static final float[] HOLD_S = {2.4f, 2.2f, 1.8f, 2.1f};   // how big each one grows (an even scale: it stays rigid)
    private static final long HOLD_FULL = 667;                          // the colour is full: letting go after this still launches
```
and next to `drop, open, ...` (line 115): `private float zoom = 1f, holdFrom; private int wash;`

**C1. The pose** (new case in `pose`, before `case BUMP`):

```java
            case HOLD: {  // held OK: hangs at the top, eyes shut, grows evenly, the colour floods in, eyes open on the colour
                if (!me) break;
                float peak = -HOP_H[shape] * P_SIZE;
                drop = holdFrom + (peak - holdFrom) * Math.min(1f, e / 125f);
                open = e < 125 ? 1f - e / 125f : e < HOLD_FULL ? 0f : 1f;
                zoom = 1f + (HOLD_S[shape] - 1f) * ease((e - 125) / 417f);
                wash = Math.min(255, Math.round(ease((e - 250) / 417f) * 4f) * 64);
                break;
            }
```
(`ease()` clamps its input to 0..1, so negative early values are safe.) `HOP_H` is read as in the hop; if B1 is not applied, this still compiles.

**C2. Drawing** (`login`, lines 873-889). The loop header and first lines:

```java
        for (int i = 0; i < n; i++) {
            boolean lit = i == focusCol;
            pose(i, lit);
```
become (the held one is drawn last, so the colour floods over the rest and under it):

```java
        for (int k = 0; k < n; k++) {
            int i = moment == HOLD ? (k == n - 1 ? mover : k < mover ? k : k + 1) : k;   // while held: the held one last
            boolean lit = i == focusCol;
            pose(i, lit);
            if (wash > 0) g.drawColor(P_COLOUR[i & 3] & 0xFFFFFF | wash << 24);
```
(`pose` resets `wash` to 0 for every person at its top, B0, so only the held one floods.) Then wrap the body and eyes (lines 887-889):

```java
            fill.setColor(lit ? P_COLOUR[i & 3] : t.line);
            body(g, i, cx, top);
            eyes(g, cx, top + P_EYE_Y[i & 3], lit ? NAVY : watching ? t.ink : (moment == CLOSED || moment == DOZE ? t.field : t.inkMuted));
```
become:

```java
            fill.setColor(lit ? P_COLOUR[i & 3] : t.line);
            if (zoom != 1f) { g.save(); g.scale(zoom, zoom, cx, bottom); }
            body(g, i, cx, top);
            eyes(g, cx, top + P_EYE_Y[i & 3], lit ? NAVY : watching ? t.ink : (moment == CLOSED || moment == DOZE ? t.field : t.inkMuted));
            if (zoom != 1f) g.restore();
```
(`bottom` is already `top + P_SIZE` from line 882. `save`, `scale`, `restore` allocate nothing.) And the carry line stops while held (line 899):

```java
            if (lit && asking < 0 && moment != CLOSED && carryLine[i] != null) {
```
becomes `if (lit && asking < 0 && moment != CLOSED && moment != HOLD && carryLine[i] != null) {`. The shadow is untouched: it stays at its small in-the-air size, which is a held breath. The ring-and-dot hint goes inside that same block, after `note.setAlpha(120);`:

```java
                float rx = px(i) - note.measureText(carryLine[i]) / 2f - 30f, ry = ground + 121f;
                stroke.setColor(t.inkMuted); stroke.setStrokeWidth(BORDER_W); stroke.setAlpha(120);
                g.drawCircle(rx, ry, 11f, stroke);
                fill.setColor(t.inkMuted); fill.setAlpha(120);
                g.drawCircle(rx, ry, 4f, fill);
```
(`measureText(String)` is already used in `onDraw` at line 891 with `text`. Both paints get their colour reset by the next `setColor` that follows, at lines 896 and 911-912.)

**C3. Start and finish** (`carryOn`, lines 430-440).

```java
    private void carryOn() {
        if (Apps.LOCK && Apps.GROWN_UP[focusCol]) return;        // the tap already asked the code
        if (carryPkg[focusCol] == null) { play(NOPE, focusCol); sound(Sound.WRONG); return; }
        Intent in = pm.getLeanbackLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) in = pm.getLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) { line = "would not open"; play(NOPE, focusCol); return; }
        if (moment != CLOSED) { removeCallbacks(frame); running = false; moment = NONE; }   // the hop stops mid-air
        wasOn = focusCol;                                        // Home comes back to their shelf (spec 012)
        try { getContext().startActivity(in); sound(Sound.LAND); }
        catch (RuntimeException refused) { line = "would not open"; play(NOPE, focusCol); }
    }
```
becomes:

```java
    private void carryOn(boolean go) {       // false: the first repeat, start the hold. true: the hold is over, open the app
        if (Apps.LOCK && Apps.GROWN_UP[focusCol]) return;        // the tap already asked the code
        if (carryPkg[focusCol] == null) { play(NOPE, focusCol); sound(Sound.WRONG); return; }
        Intent in = pm.getLeanbackLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) in = pm.getLaunchIntentForPackage(carryPkg[focusCol]);
        if (in == null) { line = "would not open"; play(NOPE, focusCol); return; }
        if (!go) { hop(SystemClock.uptimeMillis() - mStart); holdFrom = drop; play(HOLD, focusCol); return; }   // from wherever the hop is
        wasOn = focusCol;                                        // Home comes back to their shelf (spec 012)
        try {
            getContext().startActivity(in);
            ((android.app.Activity) getContext()).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);   // optional, see below
            sound(Sound.LAND);
        }
        catch (RuntimeException refused) { line = "would not open"; play(NOPE, focusCol); }
    }
```
The line `if (moment != CLOSED) { removeCallbacks(frame); running = false; moment = NONE; }` is removed on purpose: after the launch the moment must stay `HOLD` so the drawing already booked by the last frame shows the full colour, not the people screen (the same trap as section 2: `invalidate()` runs before the state change). `onWindowFocusChanged(false)` (line 684) resets the moment once the app has the focus. The finish, in `frame` next to the `m == DOZE` / `m == HOP` branches (lines 130-137):

```java
            else if (m == HOLD) carryOn(true);
```
`overridePendingTransition(fade_in, fade_out)` is the literal "fade down from the colour into the app": it asks the system to dissolve our window into the new one. **L:** unverified on Fire OS 8; the line is separable (delete it and the colour simply holds until the app draws over it). `MainActivity` already sets `setWindowAnimations(0)` for its own window; that is a different thing from this transition. Test on the telly first.

**C4. A repeat that arrives early or late.** Already handled by the `holdFrom` easing in C1 (a repeat before about 250 ms catches the body mid-rise; one after the fall has begun catches it low). If the stick's first repeat turns out to be later than about 750 ms the hop will have ended and the person is in the shelf, so the hold cannot start: measure before building.

**C5. The hop guard and the repeats.** Lines 779-787:

```java
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER)
                && e.getRepeatCount() == 1 && person < 0 && asking < 0 && moment != CLOSED) {
            carryOn();
            return true;
        }
        removeCallbacks(idleBlink);
        idleBlinkFired = false;
        boolean closed = running && moment == CLOSED;
        if (running && moment == HOP || closed && key != KeyEvent.KEYCODE_BACK) return true;
```
become:

```java
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && e.getRepeatCount() > 0) {
            if (e.getRepeatCount() == 1 && person < 0 && asking < 0 && moment != CLOSED) carryOn(false);
            return true;    // a repeat never restarts, kills or redraws a moment (it used to kill a NOPE: section 0.2)
        }
        removeCallbacks(idleBlink);
        idleBlinkFired = false;
        boolean closed = running && moment == CLOSED;
        if (running && (moment == HOP || moment == HOLD) || closed && key != KeyEvent.KEYCODE_BACK) return true;
```
The `HOLD` addition is essential: without it the second repeat reaches line 788 and cancels the hold with no redraw.

**C6. Letting go** (new method, anywhere in the class; there is no `onKeyUp` today so the default `View.onKeyUp` is what runs for a tap, which does nothing for a non-clickable view):

```java
    /** OK let go before the colour is full: it was a slow tap. Cut back to size and finish the hop from where its fall starts. */
    @Override
    public boolean onKeyUp(int key, KeyEvent e) {
        if ((key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) && running && moment == HOLD
                && SystemClock.uptimeMillis() - mStart < HOLD_FULL) {
            play(HOP, mover);
            mStart -= HOP_F[mover & 3];       // without B1 this is 583
            return true;
        }
        return super.onKeyUp(key, e);
    }
```
`play()` posts the frame, so `mStart` is adjusted before the frame runs. The shelf opens at the end of that hop, as for a tap, with section 2's landing.

**C7. Optional.** (a) A rising sound while it grows: `Sound.RECIPE` gets a sixth row, for example `{180, 520, 640, 40}`, the constant `HOLD = 5`, and `sound(Sound.HOLD)` in `carryOn(false)`; check `Sound.play` (line 60 onward, not read) for anything specific to `k`. About 40 bytes. (b) `nextIn`: `if (moment == HOLD && e >= HOLD_FULL) return 792 - e;` saves two identical drawings in the flat-colour phase. About 40 bytes.

**Bytes (estimate, L):** C0 about 50, C1 about 150, C2 about 220 (save/scale, reorder, wash, hint), C3 about 80 without the fade, about 180 with it, C5 about 30, C6 about 120. Total about 650 to 800 bytes. All three complaints together, with tier 2: about 1.2 to 1.5 KB on today's 29,961, so about 31.4 KB of the 42 KB ceiling.

---

## 5. Risks

**Frame counter and the telly test** (`tools/telly_test.sh`, line 25 expects 10-20 for "pick a person"):
- A tap goes from 12 to about 17 drawings; still inside 10-20 but near the edge. Widen to 14-22 when you apply this.
- A hold is not covered by the script. Add a step with `adb shell input keyevent --longpress DPAD_CENTER` (**L:** unverified that `--longpress` produces a real repeat count of 1 on this emulator; if it does not, test the hold by hand in the scrcpy mirror or with `sendevent`). Expect about 12 + 20 drawings, then the app open. The release-early path: tap shorter than the long-press time must still give the tap count (about 17).
- `draws` is incremented in `onDraw`; the hold's 19-20 drawings each also do one full-screen alpha fill on top of the existing `drawPaint(skyPaint)` fill. Check `worst_us` from `dumpsys activity tv.graphene` on the stick: if it passes about 12 ms, replace the alpha steps with two (50 % and 100 %).

**Nothing at rest:**
- Every moment still ends in `running = false`. The hold's last drawing is booked before the launch and the screen then stays flat colour with no clock. If the launched app never takes the focus (a launch that is accepted but does nothing), the person is left looking at a flat colour until a key arrives. Any key recovers it (the guard only blocks while `running`). No timeout is added; adding one safely needs care so it cannot re-launch the app (do not reuse `frame`).
- `onWindowFocusChanged(false)` sets `moment = NONE` when the app takes the focus; Home then follows spec 012 (`home()` reopens the shelf of `wasOn`). The first thing seen on return is the flat colour from the old surface for a drawing or two, then the shelf: a hard cut from colour to shelf, which is on brand.

**The hop guard (`onKeyDown`):**
- Must swallow every key while `HOP` or `HOLD` is running (C5). If you apply A and B but skip C5, nothing new can break: HOP's guard is unchanged.
- A longer HOP (958 ms) widens the window in which keys are swallowed by 208 ms. A child who presses Back or Right during the settle gets nothing; that already happens for the first 750 ms.
- `onKeyUp` is new. `View.onKeyUp` for DPAD_CENTER on a view that is neither clickable nor long-clickable does nothing, so adding an override that only handles the hold cannot change a tap, but test a tap, a short hold under the long-press time, and a long hold.

**The lockdown (`CLOSED`):**
- The lockdown draws `g.drawColor(0x80000000)` after the loop (line 919). `HOLD` cannot coexist with `CLOSED` (`carryOn(false)` requires `moment != CLOSED`; the hold needs `person < 0 && asking < 0`), so the two fills never stack.
- `EFFORT` (third wrong code) calls `hop(e - 1875)`, so B1 changes its hop shape. Its `LENGTH` of 2625 = 1875 + 750 still holds because the hop is still 750 ms. The settle in `case HOP` is `moment == HOP` only and does not run for `EFFORT`.
- `Apps.LOCK` is false, so `NOPE` from a locked tile, `SQUINT`, `EFFORT` and `CLOSED` are not reachable on the stick or the telly today. Flip `Apps.LOCK` to true on the telly to test them. The B0 index fix and the per-shape nope depth apply to them.
- The `watching` flag and the others' eye rules in `login()` (lines 876-881) are untouched. In `HOLD` the held one is drawn last, so the watchers' `open` / `lookX` come from `pose` of each other person as before.

**Other:**
- B0 changes behaviour on every shelf (wall bump, nope depth, idle blink rate now follow the person). Good, but it is a visible change; mention in the release note.
- `pose()` is shared by the login and the shelf. `zoom` and `wash` are reset at the top (B0) so a stale hold pose can never leak onto a shelf.
- The HOP settle uses `lean`, `drop` and `lookX`, all reset at the top of `pose`. `lean` also shifts the shadow's `cx` (line 882 uses `cx` for the shadow too), which is correct for a body that rocks.
- A hold on someone whose last-used package was uninstalled: `getLaunchIntentForPackage` returns null and the hold becomes NOPE with "would not open", as spec 017 says.
- Line numbers in this document are from the working tree with uncommitted changes. Re-find by quoted text, not by number.

---

## 6. Questions only Laurie can answer

1. **How long should a landing be on screen?** 208 ms (five drawings, one whole blink) makes every tap feel a quarter second slower (750 to 958 ms). 125 ms (three drawings) is the minimum that is seen at all.
2. **"Darkest" shadow.** The shadow is a fixed colour that only changes width. Should contact make it darker or wider than at rest (a small overshoot, "the squash goes to the shadow")? Not in this plan; it is two lines.
3. **Is an even scale of the whole body fine for the held moment?** And does she want the body to be lost into its own colour (as drawn), or kept visible, for example by drawing the body in the pale partner colour so it stays a shape on the flood?
4. **Let go early: shelf or stay?** The plan treats a slow tap as a tap (the person lands and the shelf opens). The alternatives are to put the person back on the people screen, or to play the hold backwards.
5. **Does the hold launch by itself after about 1.3 s even if the button is still down?** The plan says yes. The danger is a child who rests a thumb on OK.
6. **Is a ring with a dot the right hint?** Or a short word after all, or nothing?
7. **Idle blinks.** The circle's quick blink (2.4 s) is seen once. Should lively shapes blink two or three times after the last key, then stop? That adds a few drawings after a key, still not at rest.
8. **Turning.** The measured triangle turns up to 140 degrees in a jump and rocks 10 degrees at rest. Are small rigid tilts allowed (a tilt is not a squash), or must bodies only translate? It would be one more transform line in `login()`.
9. **The square's long fall and eyes still shut at the cut.** Right amount of "heavy"?
10. **Does she want a rising sound in the hold?** (C7a.)
11. **Quarter-circle looking left after landing and refusing.** Is "watchful, eyes lead" the right read for Uncle Lol?

Needs the stick, not Laurie: the first-repeat time (about 500 ms assumed), whether `overridePendingTransition` is honoured, and the `worst_us` of a hold drawing.

---

## 7. Where the notes and the code disagree, and which I followed

- Spec 017 says the carry line reads `Hold OK: Stremio · 2 h ago`; the code (line 655) draws only the age after Laurie's 13 Dec cut. I followed the code.
- Handover 1b rule 9 says a blink is 5 frames "for every character"; spec 016 gives per-shape blink rates. I kept the 208 ms blink for all and the per-shape rates as intervals (the plan only varies the landing blink speed for the square, which is a settle gesture, not the arrival blink).
- Spec 006's table says a person going in takes about 20 drawings (guess) and the build measured 12; spec 010 section 7 says rigid and "will have its own blink rate and sway". I followed the measurements and the rigid rule; no sway at rest is added because rest draws nothing.
- Spec 012 section 7 item 6 asks for a scale; the standing rule says no squash. I followed the rule and used only a uniform scale for the held moment, flagged as Laurie's call (question 3).
