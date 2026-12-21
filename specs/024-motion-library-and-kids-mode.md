# 024: the motion library, the softness pass, and the kids' side

*13 Dec 2026. Written by the studio's motion lead. A plan only: no code was edited, built or run. Read from `design/HANDOVER_DESIGN_GRAPHENE_2026-12-03.md` (section 1b), `design/motion-sheets/measurements.txt`, specs 006, 010, 012, 016, 022, and the motion tables and `pose`, `leave`, `home`, `onKeyDown`, `carryOn`, `diorama`, `morph` in `app/src/tv/graphene/GridView.java` as the working tree stands today.*

**How to read the tags.**
- **measured** = a number read from one of Laurie's five TTGI Lotties, by `design/motion-sheets/analyse.py`, kept in `design/motion-sheets/measurements.txt`.
- **design intent** = a number someone chose, from a measured hint or from taste.
- **guess** = a number nobody measured and nothing backs. Test it on the telly.
- **not measured** = no number exists. None is invented here.

**Law that holds.** Amendment 15: the Lottie files and artwork are never copied and nothing from them is public. Only measured rules are used, and every gesture is remade in code. Amendment 17: the files had expressions baked in, so key counts are export artefacts, not law. Shapes never squash. One mover at a time. Zero drawings at rest.

**Source files** (all in Laurie's TTGI folder, measured through `measurements.txt`):
- `Kids_01_Steps_v4` (call it STEPS)
- `Kids_Masthead_v4` (MAST)
- `Parents_Masthead_v5` (PARENTS)
- `Teachers_Masthead_v5` (TEACH)
- `Logo_Horizontal_v3` (LOGO)

---

## 1. What the Lotties taught us

### What all four share (measured)

- The body never squashes. Height stays within 4 percent of rest on every jump (MAST land `sy` 0.96 to 1.05; STEPS 1.00).
- The squash goes to the eyes and the shadow.
- A blink is 5 frames, 208 ms, in nearly every file (MAST, TEACH, PARENTS circle). STEPS triangle is 4 frames (167 ms). PARENTS square is 6 frames (250 ms). LOGO circle is 6 frames (250 ms).
- Before a big jump the eyes shut, then the body dips 0.1 to 0.25 of its height by moving down (STEPS dips 0.09, 0.17, 0.25; MAST 0.03 to 0.23, and 0.83 for the circle's big jump).
- Up is fast, the top is slow, down is fast into the ground. Up covers 71 to 95 percent of the height in the first half of the rise. Down covers 9 to 39 percent in the first half of the fall.
- Hangs run 7 to 20 frames (about 290 to 830 ms).
- At rest the bodies are dead still in MAST for 32 s (0.0 degrees of turn, under 1.1 px of drift). Only the eyes live.
- Staging: one mover, the others watch (handover 1b rule 11; seen in the storyboards, no number).

### The triangle: Dillian, a child

Five words: light, eager, tries hardest, wobbles.

| Thing | Value | Source | Tag | In code? |
|---|---|---|---|---|
| Biggest hops | 3.01 bodies (MAST f107), 2.12 (STEPS f67), 1.64, 1.63, 1.54, 0.81, 0.51 | MAST, STEPS, TEACH | measured | no; code hop is 0.46 body |
| Rise, hang, fall of the big jumps | rise 708 / hang 16 f (667) / fall 542 (MAST f107); rise 750 / hang 16 f / fall 500 (STEPS f67); rise 1000 / hang 15 f / fall 625 (TEACH f149, a somersault) | as listed | measured | partly: `HOP_R` 208, `HOP_F` 583 are design intent, short because a launcher hop is small |
| Small hop (0.51 body) | rise 583, hang 14 f, fall 250 | MAST f1299 | measured | no |
| Turn in the air | +140 degrees (STEPS f67), +66 (MAST f107), -59, -43, -19, +11, -5 | STEPS, MAST, TEACH | measured | **no: no rotation exists in the code** |
| Anticipation | eyes shut 10 f (STEPS f64), 45 f before the second stairs jump, 48 f before the somersault (TEACH f137), 14 f (MAST f100) | STEPS, TEACH, MAST | measured | partly: `EFFORT` 1,875 ms shut exists but is unreachable while `Apps.LOCK` is false |
| Dip before a jump | 0.09, 0.17, 0.25, 0.18, 0.08, 0.03 of a body | STEPS, MAST, TEACH | measured | partly: nope crouch 22 px is design intent |
| Landing | "wobbles through several rotations, finding its feet" (storyboard text in handover 1b step 4); no numbers | STEPS | measured as a note, not a number | partly: `LAND_SWAY` 9 px is design intent |
| Blink gaps | median 4.4 s (STEPS), 3.3 s (MAST), 7.2 s (TEACH); blink 4 to 5 f | STEPS, MAST, TEACH | measured | partly: `BLINK_MS` 5000, design intent, between the three |
| Long squints | 10 f, 45 f, 11 f (STEPS); 14 f, 24 f (MAST); 48 f, 13 f (TEACH) | as listed | measured | no |
| At rest | sways: 69.9 degrees over 18 s with 2 swings (STEPS, a rock on the foot of the stairs); 10.1 degrees, 6 swings in 28 s, bob 11.8 px (TEACH); dead still 0.0 (MAST) | as listed | measured | no: rest sway needs drawings at rest |
| Hop height (launcher) | 0.46 body, 69 px | `HOP_H` | design intent (spec 022 widened spec 016's 0.42) | yes |
| Wall bump | 10 px login lean, look 1.0 x LOOK, nope crouch 22 px | `BUMP_L`, `BUMP_K`, `NOPE_D` | design intent | yes |

- **Eye habits.** Blinks often enough to look alert in STEPS, rarely in TEACH. Shuts the eyes longest before an effort (measured). Looks at what it is about to leap at (storyboard, no number).
- **Never.** Squashes. Stays still after landing (it wobbles). Hops in the launcher more than 0.46 of a body (design intent).

### The circle: Leilani, a child

Five words: lively, bouncy, rehearses first.

| Thing | Value | Source | Tag | In code? |
|---|---|---|---|---|
| The small hop | 0.36 bodies, rise 458, hang 10 f, fall 500, dip 0.14 | PARENTS f185 | measured | yes: `HOP_H` 0.36 (rise 250 / fall 208 in code are design intent) |
| Other hops | 0.83 (rise 583, hang 11 f, fall 583, dip 0.23), 0.69, 0.58, 0.90 (TEACH, fall 375, dip 0.23) | MAST, TEACH | measured | no |
| The big jump | 3.28 bodies, rise 583, hang 14 f, fall 625, dip 0.83 | MAST f166 | measured | no |
| Practice bounce | 0.83 body at f136, then the 3.28 jump at f166 (30 frames later) | MAST | measured | partly: `LAND_REB` 14 px rebound is design intent |
| Land | `sy` 1.03 to 1.04 and `sx` 1.03 to 1.04 (a 3 to 4 percent grow on landing) | MAST f136, f166 | measured | no (and below the squash line) |
| Blink gaps | median 2.2 s (PARENTS), 2.6 s (MAST), 3.0 s (LOGO), 4.8 s (TEACH); 19 closes in MAST, the most of any shape | as listed | measured | partly: `BLINK_MS` 2400 |
| Long squints | 9 f, 9 f, 9 f, 10 f (PARENTS); 14, 9, 9, 16 f (MAST); 11, 13 f (TEACH); eight of 9 to 16 f (LOGO) | as listed | measured | no |
| At rest | dead still, 0.0 degrees, bob 0.0 to 1.1 px (PARENTS, MAST, LOGO). TEACH shows a 359.9 degree range: not interpreted, probably a spin. | as listed | measured | yes (nothing moves) |
| Wall bump | 8 px, 1.0 x LOOK, crouch 18 px | `BUMP_L` etc. | design intent | yes |

- **Eye habits.** The most blinks. Many short squints (9 to 10 f). Stares at whoever is about to move.
- **Never.** Sways at rest. Picks a long wait before a hop. Her anticipation is the practice bounce, not shut eyes.

### The square: Sam, a parent

Five words: heavy, steady, saves effort, sways.

| Thing | Value | Source | Tag | In code? |
|---|---|---|---|---|
| The big jump | 3.62 bodies, rise 625, hang 13 f, fall 708, dip 0.10, turn -4 degrees; eyes shut 23 f before it | MAST f399 | measured | no |
| Small hop | 0.47 bodies, rise 583, hang 7 f (the shortest hang), fall 375 | MAST f1296 | measured | partly: `HOP_H` 0.22 is design intent |
| Landing | `sy` 0.96, `sx` 1.03 (a 3 to 4 percent give; the only squash-like number, and under the 4 percent line) | MAST f399 | measured | no, on purpose |
| Blink gaps | median 6.4 s (MAST), 2.9 s (PARENTS), 6.8 s (TEACH); blink 4 f, 5 f, 6 f | as listed | measured | partly: `BLINK_MS` 6600 |
| Long squints | 23 f (MAST), 9 f (TEACH); none in PARENTS | as listed | measured | no |
| At rest | PARENTS: sways 11.8 degrees, 4 swings in 28 s, bob 29 px, tipping toward the circle. TEACH: 8.6 degrees, 5 swings. MAST: dead still. | PARENTS, TEACH, MAST | measured | no |
| Hang and fall in the launcher | hang ends 458, fall 292 | `HOP_F` | design intent | yes |
| Wall bump | 5 px, 0.6 x LOOK, crouch 14 px | `BUMP_L` etc. | design intent | yes |
| Landing blink | closes slowly (`LAND_SLOW` 2), cut falls on shut eyes | `LAND_SLOW` | design intent (the 23 f squint is the measured hint) | yes |

- **Eye habits.** Blinks least in the big masthead, most like the others in PARENTS where it sits beside the circle. Closes its eyes long before the one big effort. Leans toward the one it is with.
- **Never.** Wastes a jump. Hops high for a small thing.

### The quarter circle: Uncle Lol, the teacher

Five words: solid, willing, watchful, nearly no turn.

| Thing | Value | Source | Tag | In code? |
|---|---|---|---|---|
| Hops | 1.68 bodies (rise 417, hang 8 f, fall 417, turn -3 degrees, dip 0.18, MAST f67); 2.60 bodies (rise 583, hang 14 f, fall 667, across 2.53, MAST f354); 1.09 bodies (rise 542, hang 10 f, fall 542, MAST f1293) | MAST | measured | partly: `HOP_H` 0.30 is design intent |
| Rise and fall are even | rise 417 / fall 417; 542 / 542 | MAST | measured | partly: `HOP_R` 250 / fall 250 |
| Turn | -3, +6, -15 degrees: very little | MAST | measured | no (and no rotation exists) |
| Blink gaps | median 5.0 s (MAST), 6.6 s (TEACH); blink 5 f | as listed | measured | partly: `BLINK_MS` 5800 |
| Long squints | 15 f (MAST), 11 f (TEACH) | as listed | measured | no |
| At rest | MAST 0.0 degrees; TEACH 4.4 degrees, 6 swings in 28 s, bob 9.9 px (shifts weight on its own clock) | as listed | measured | no |
| Eyes | "looks at the board, everyone looks at it" (TEACH storyboard, no number) | handover 1b, piece D | measured as a note | partly: `AWAY` -10 px looks along the row, design intent |
| Wall bump | 7 px, 0.8 x LOOK, crouch 16 px | `BUMP_L` etc. | design intent | yes |

- **Eye habits.** Even, regular blinks. Eyes lead the body. Looks at the thing the others look at.
- **Never.** Spins. Makes a show of a landing.

### What the code already holds, and what it does not (read 13 Dec)

- Built, from design intent: per-shape blink gap, hop height, rise, hang, fall (`BLINK_MS`, `HOP_H`, `HOP_R`, `HOP_F`), landing settle (`LAND_SWAY`, `LAND_REB`, `LAND_SLOW`), eyes after a refusal (`AWAY`), wall bumps (`BUMP_L`, `BUMP_K`), refusal crouch (`NOPE_D`), held-OK growth (`HOLD_S`).
- Measured but not built: rotation in the air (the triangle's 66 to 140 degrees), long squints before an effort for the person (only wired to the grown-up code), idle sway at rest for triangle, square and quarter circle, the circle's practice bounce as a real second hop, the 3 to 4 percent landing give.
- Reachable only if `Apps.LOCK` is on: SQUINT, EFFORT, CLOSED (the lockdown), PEEK of the one eye. These are the best-made moments in the code and nobody sees them. Section 6 gives them a home on the kids' side.

---

## 2. The motion library

Thirteen moves. Each one is a few numbers and one switch case in `pose`. Easing words: **ease** is `cubic-bezier(0.7, 0, 0.3, 1)` (measured, handover 1b rule 8), **dart** is `(0.7, 0, 0.3, 0.3)` (measured), **out** is fast then settling (the cubic `1-(1-t)^3` that `morph` uses, design intent), **in** is slow then fast.

Principles by number (the 12): 1 squash and stretch (turned into eyes and shadow, never the body), 2 anticipation, 3 staging, 4 pose to pose (hand-set keys, not frame-by-frame), 5 follow-through, 6 slow in slow out, 7 arcs, 8 secondary action, 9 timing, 10 exaggeration, 11 solid drawing (the rigid shape), 12 appeal.

| # | Move | Duration | Easing | Principles | How each shape does it | State |
|---|---|---|---|---|---|---|
| 1 | **Blink** | 208 ms, 5 drawings: half, shut, shut, half, open | stepped | 9, 8 | Same 208 ms for all (measured). Differs only in how often it comes (gap table in section 1). | built (`BLINK`, `EYE`) |
| 2 | **Look** (eyes only) | 417 ms | ease | 3, 6, 8 | Same. The quarter circle looks along the row (`AWAY`); the others at you. | built (`lookX`, `lookY`; the controller stick drives it live) |
| 3 | **Dart** | 417 ms | dart | 3, 6 | Same. Used when others turn to watch the mover (`SQUINT`, 100 ms apart). | partly: the curve exists and is used only in the grown-up code moment |
| 4 | **Hop** | 750 ms for all; rise 208 to 292, hang 292 to 375 of that, fall 167 to 292 | rise out (87 percent in the first half), hang held as one drawing, fall in | 2, 6, 7, 9, 11 | Triangle 0.46 body and quick off the ground; circle 0.36; square 0.22 and slow to leave and slow to land; quarter circle 0.30 with even rise and fall. All design intent. | built |
| 5 | **Land** (settle) | 208 ms after the hop, then the cut | blink steps; sway or rebound as sine | 5, 8 | Triangle rocks 9 px sideways, finding its feet. Circle rebounds 14 px. Square blinks slowly and the cut lands on shut eyes. Quarter circle looks along the row. | built (`HOP` after 750 ms) |
| 6 | **Crouch / nope** | 375 ms | ease down 167, ease up 208 | 2, 10 | Depth 22 / 18 / 14 / 16 px; the circle thinks about a bounce; the triangle shakes its head. | built (`NOPE`) |
| 7 | **Lean / bump** | 167 to 208 ms | sine | 5, 8 | Login lean 10 / 8 / 5 / 7 px; shelf eye look 1.0 / 1.0 / 0.6 / 0.8 of `LOOK`. | built (`BUMP`, `LEAN`) |
| 8 | **Squint** | 667 ms (16 f) | in then out, triangular | 2, 8 | Circle: many short ones (9 to 10 f). Square: the one long one (23 f). Triangle: the longest before an effort (45 to 48 f). Quarter circle: 11 to 15 f. | partly: `SQUINT`, `EFFORT` exist; only the grown-up code reaches them |
| 9 | **Doze / wake** | 667 ms each way | linear close, ease open | 6, 8 | Same for all, slowest on the square (intent). | built (`DOZE`, `WAKE`) |
| 10 | **Charge / grow** | 792 ms in the held-OK moment; shut 125, grow 417, flood 417 | ease | 2, 10, 4 | One even scale, never a stretch: triangle 2.4, circle 2.2, square 1.8, quarter circle 2.1 (design intent). | built (`HOLD`); not yet seen on the stick |
| 11 | **Morph** (circle to pill) | 260 ms | out | 6, 8, 12 | Not a body move: the highlights, the music button, the clouds, the day line grow between circle and pill. All shapes share it. | built (`morph`, `ease` runnable); used when the choice changes, not when things close or appear |
| 12 | **Slot-fit and burst** | fit 260, then bounce 750, then burst 167 | out, hop, linear | 3, 8, 5 | The fitting shape glides into its outline and the circle bounces 0.36; eight short lines flick out of the slot. From PARENTS (piece C: fit at 7.0 s, circle bounce 7.7 s, burst 8.0 s, from the storyboard times, not frame-measured). | not built |
| 13 | **Turn** (rotation in the air) | across the hop's hang | ease | 7, 10, 11 | Triangle turns up to 66 degrees in a 1-body hop (measured range 5 to 140). Quarter circle 3 to 15 degrees. Square 4. Circle 1 to 10. Rigid; eyes turn with the body. | not built; needs `g.rotate` around the body centre |
| 14 | **Iris / seat** | 333 ms | ease | 3, 7, 12 | The landing view (section 5, option C): the body flies on an arc to its small seat in the header. Same path for all; the arc's height scales with `HOP_H`. | not built |

**What each shape does differently, in one line.** Triangle: lifts, turns, wobbles and tries hard. Circle: bounces, practises, blinks fast, never sways. Square: slow to leave, heavy to land, sways at rest. Quarter circle: even and quiet, eyes lead.

---

## 3. Softness pass

Laurie's ask: "responsive morphing rather than jump cuts". The **landing jump cut stays.** Everything here is under 300 ms and uses a move from section 2.

I read where the screen changes in `GridView.java`. Ranked by how much a person on the sofa would feel it (guess, ordered by how often it happens times how much of the screen changes).

| Rank | Where it cuts today | What happens now | Proposed morph or settle | Move | Cost |
|---|---|---|---|---|---|
| 1 | **Back, Menu or Home from a shelf to the people screen** (`leave()`, `home()` call `build()`, the whole screen swaps in one drawing; Back, Menu, and the Home bounce all end here) | The shelf is gone, the people row is there, the person you were is back with no travel | "Unseat": the people row is drawn at once and the person's small header shape flies from the header seat back to its place on the row in 250 ms, arc up, eyes first. The mirror of section 5. | Iris / seat, reversed | medium |
| 2 | **OK on a tile** (`startActivity` with no transition set; `carryOn` sets a fade, a normal launch does not) | The app opens on the system's default animation, the tile does nothing | The ring squeezes: 125 ms the tile's eyes shut and the ring grows 12 px (a pill growing out of the tile, then 167 ms fading); the same fade `carryOn` already uses (`fade_in` / `fade_out`) on the app start. Sound `LAND` stays. | Crouch (eyes) + morph | small |
| 3 | **Life view closes** (`lifeOpen = false` in `onKeyDown`) and **big sky closes** (`skyOpen = false`) | They open in 260 ms and close in one drawing | Close with the opening played backwards, 200 ms, `morph` run from 1 to 0 | Morph | small |
| 4 | **Focus on the people row** (the lit person's body colour, the pale pill under the name and the body vs the unlit grey swap in one drawing) | The colour jumps | Colour blend 0 to 1 over 125 ms (three drawings) using the existing `blend`; the name pill grows from a circle to a pill in 260 ms (the same `morph`) | Morph | small |
| 5 | **Focus on a shelf tile** (the fill changes from `tile` to `tileFocus` in one drawing while the ring already glides 167 ms) | The ring arrives gently but the fill is a cut | Blend the fill over the ring's 167 ms with the same glide clock (no new timer) | Morph | small |
| 6 | **Channel up and down change the person** (`person = next; build()`) | The whole shelf swaps in one drawing | Blink-masked cut: eyes close (84 ms), the shelf swaps on the shut drawing, eyes open (125 ms). The cut hides behind the blink. 209 ms total. | Blink | small |
| 7 | **Text lines appear** (`line`, "would not open", the carry line, the now-playing line, the weather line) | Words appear in one drawing | Alpha 0 to full over 125 ms | none (alpha) | small |
| 8 | **Held OK colour clears** (`unwash` after 3 s sets `moment = NONE`) | If the app never came, the whole screen is a flat colour, then it cuts back | Fade the colour out in 250 ms | Morph | small |
| 9 | **Code slots appear** (`asking` set; only with `Apps.LOCK` on, so unreachable today) | Four slots appear at once | Slots open from four circles to four outlines, 260 ms, 60 ms apart | Morph | small |
| 10 | **Now playing / the music button appears or leaves** (`musicLine`, when `music.now` appears) | One drawing | Circle to pill in 260 ms; the pill to circle when it leaves | Morph | small |

**Kept as cuts, on purpose.**
- The landing: the person hops, the settle shows 208 ms (spec 022), then one hard cut onto the shelf. Laurie: "I still like the landing jump cut."
- Letting go of a held OK early: the scale and colour cut away in one drawing (spec 022 section 4; "a hard cut, which the brand likes").
- The lockdown dim: one colour step, no fade (006 section 5).

**Not changed**: the sound, the sky light, the weather. No timer is added: every item above runs on an existing clock (`frame`, `morph`, the glide).

---

## 4. Inviting the long hold

**The problem (Laurie, 13 Dec).** "I still can't see what has visually enticed the user or explained to the user that a long hold will reopen the last app." Today: a ring with a dot and the age line, drawn at alpha 120 beside it. It is a picture of the OK button. It does not say "hold".

**What the hold does (built, `HOLD`, spec 022):** the eyes shut, the body grows evenly, the person's colour floods the screen, two eyes open on the colour, and the app opens.

**The idea behind all three options:** show the thing the hold does, in small, once. A hold is a duration, so show a duration. No words.

### Option A: the glance

After the person is lit and 2 s pass with no key, the eyes look down at the age line and the ring, once (look 417 ms, hold 417 ms, back 417 ms). 1,250 ms, no body move.
- Costs almost nothing. Reads as "look here". Does not say "hold".
- State: a design guess that the eyes alone are weak.

### Option B: the rehearsal (recommended)

A quarter-size rehearsal of the real hold, once, when a person is lit and has something to carry on to.
1. 0 to 125 ms: eyes shut (the real hold's anticipation; measured rule).
2. 125 to 417 ms: the body grows evenly to 1.12 (design intent; the real hold goes to 1.8 to 2.4) on ease. A disc of the person's pale colour rises behind it from the body to 1.4 times the body width, alpha up to 90 of 255 (guess).
3. 417 to 500 ms: held.
4. 500 to 750 ms: back to 1.0 and the disc fades, ease. Eyes open, look down at the ring and age line (look 417 ms).
5. End. Total about 1,170 ms. Zero drawings after.

When: 1,500 ms after the person is lit (guess, long enough for the eye to settle on them), and only if the carry line exists. At most the first two arrivals per person per day, then never again that day (guess; stops it nagging). Never while a moment runs. Any key cancels it; the new moment replaces it.
- Why it works: it is the real thing, smaller. It explains, and it is the brand: eyes shut, even growth, colour.
- Cost: medium. It reuses `HOLD`'s scale and wash code at a smaller scale; no new draw path. About 12 drawings, once.
- Honest unknown: whether 1.12 reads as "growing" or as "breathing" at ten feet. Test on the telly.

### Option C: the filling pill

Under the name, the age line sits in a pill outline. After 1.5 s a filled pill grows left to right inside it in 667 ms (the length of the hold, measured: 16 frames) then empties in 167 ms. The ring and its dot sit at the left end like a button being pressed.
- Costs small. Says "press and keep pressing" in the way a progress bar does.
- Risk: it can read as a loading bar. It is not a shape doing something, so it is the least in the brand.

### Recommendation: B, with C's pill outline kept as the resting hint

Keep the dot-in-ring resting hint (alpha 120, no motion). Add the rehearsal B. Do not add words. If B reads as breathing, fall back to A plus C.

---

## 5. Landing into a person's view

**The moment.** A person is picked. They hop and settle (958 ms, built). Then one hard cut onto their shelf. Laurie: more magical in the transition into the view. The cut stays; what comes after it must carry the person into the view. All three options run after the cut, under 400 ms.

### Option A: the iris

After the cut, the shelf is hidden under the person's colour. A circle of the shelf opens from the body's ground point to the full screen in 333 ms (ease). The body is in the small header seat when it ends.
- Costs medium. Needs a circular clip; `clipPath` on the stick's hardware canvas is **not measured**. A fallback without a clip is a disc of colour fading, which is weaker.
- It is a transition, not a character. Closest to a film wipe.

### Option B: the ripple of tiles

After the cut, the tiles come in one after another from the body's place, each moving on an arc to its slot (B's idea: each leaps into its own slot). 5 tiles x 50 ms stagger + 150 ms each = 400 ms.
- Costs medium to large: every tile gets a position and an arc. Breaks "one mover at a time" and the tiles are not characters.
- It fights the brand's stillness. It also touches the draw of every tile.

### Option C: the seat (recommended)

After the cut, the shelf is drawn at once, with the person's header shape not yet there. The body that just landed (still drawn at the big size, on the same pixels) flies on an arc to its small seat in the header (where `grid` draws the 0.17 scale shape at the left of the row label) and shrinks evenly to 0.17 on the way.
1. 0 ms: cut. The shelf appears under the body; the body is where it landed, at full size.
2. 0 to 333 ms: the body travels from the centre of the screen to the seat on an arc. It bows up by `HOP_H` of a body (so the triangle arcs higher, the square lower). Ease. Uniform scale 1.0 to 0.17, rigid, no squash. The eyes look along the path of travel, not at you.
3. 250 to 333 ms: the eyes turn to the first tile.
4. 333 ms: the body sits. The first tile's eyes blink once (208 ms) to say "here". The row label's pill grows out of the shape in the same 333 ms.
- Why it fits: the shape that just landed is the one on the shelf. Continuity, not decoration. It is the kids' side's way to know whose shelf it is, and it replaces nothing.
- Cost: medium. A new moment `SEAT` (333 ms) that draws the shelf and the flying body, and hides the header seat until it ends. About 9 drawings at 24 a second. **Not measured on the stick.**
- Open: the uniform scale 1.0 to 0.17 needs Laurie's yes (it is the same ruling `HOLD` waits on).
- The reverse (section 3, rank 1) is the same code run backwards.

### Recommendation: C, the seat, 333 ms.

---

## 6. Kids' side

**What is there today (read 13 Dec).** Dillian's and Leilani's shelves hold no apps (`Apps.TILES`: every tile is for the grown-ups, Sam or Uncle Lol). The child opens a shelf and finds the header and nothing else. Whatever a child finds must be the kids' side. Nothing below needs the internet beyond the weather the stick already reads. Nothing below is a reward system or a streak. Laurie's brief: "fleshing out the kids modes, making them a bit more fun".

Each item names its library move (section 2), its timing, and a cost: small (a row in a table and a case in `pose`), medium (a new moment or a new state), large (a new screen or a game).

### K1. Poke (small) *first kids' feature*

- **Seen.** On a child's empty shelf the chosen person is shown large, in the middle, with a pill that says nothing. OK pokes them. The replies come in turn: 1 a hop with the person's own hop height; 2 a look to one side and back; 3 a double blink; 4 the triangle's turn or the circle's practice bounce; then it starts again.
- **Timings.** Hop 750 ms and settle 208 ms (built). Look 417 ms out, 417 ms back. Double blink 208 + 125 + 208 = 541 ms (the gap is a guess). Turn in the air across the hang (triangle only, not built).
- **Moves.** Hop, Land, Look, Blink, Turn.
- **Cost.** Small for the first three replies (reuse `HOP`, `BLINK`, `LOOK`); medium if the turn is built.
- **Why.** It gives a five-year-old a thing to do on an empty shelf, and a thing that answers. It teaches cause and effect: press, shape moves.

### K2. Follow the sun (small)

- **Seen.** In the day, the child's shape glances up at the sun mark on the sky line for 417 ms, then back, once, 3 s after arriving. At night it glances at the moon. If the sky is clear and it is daytime and the child has been inside a while, the shape looks at "outside" (the window side, up and left) and gives a squint of 9 frames (375 ms), the circle's short one. Nothing is said.
- **Timings.** Glance 417 ms, hold 625 ms, return 417 ms. The delay is a guess.
- **Moves.** Look, Squint.
- **Cost.** Small. The eyes already follow the sun for the grown-up view (glances at the moon exist). It is a nudge toward going outside (product vision, 2 Dec 2026), not a rule.
- **Never.** A countdown, a lock or a nag. The shape looks once.

### K3. Weather on the body (small)

- **Seen.** The weather changes how the shape rests, once, when the shelf arrives. Wind: the shape leans with the wind side, the triangle most (9 px), the square least (5 px) (the `LAND_SWAY` numbers). Rain: the eyes squint 9 frames and look up. Snow: both eyes follow a slow fall, a 1,000 ms downward look. Clear: nothing.
- **Timings.** Lean 417 ms and back 417 ms; squint 375 ms; look down 1,000 ms (all design intent).
- **Moves.** Lean, Squint, Look.
- **Cost.** Small. The weather and wind side are already read for the air glows. Honest: only moves when the reading is fresh (law 7); with an old reading, no motion.
- **Why.** It ties the child to the real sky, which is the stick's story ("of its place").

### K4. Count the clouds (small)

- **Seen.** The clouds on the sky line are pills in pairs, as many as the real cover in sixths. On OK on the sky, the pills blink in turn, 250 ms apart, one at a time, and the child's eyes look at each as it does. The five-year-old counts them. At the last pill, the person hops once.
- **Timings.** Each pill lights 208 ms; 250 ms stagger; the final hop 750 ms.
- **Moves.** Look, Blink, Hop, Morph.
- **Cost.** Small to medium: lights each pill in sequence (a counter and an `i` test), no new art.
- **Why.** It makes the weather a number a child can count, and it is true.

### K5. Copycat (large)

- **Seen.** The four shapes sit in a row, each with its own note (the `Sound` notes by column already exist). They light in turn with their note: the triangle, then the circle, then maybe the square. The child repeats the order with the direction pad: left for the triangle, up for the circle, and so on. Right: the shape hops 0.36 and plays its note. Wrong: the nope crouch, the eyes look at the right one, and it plays again. Sequences start at 2 for a five-year-old and grow to 5 for an older child, set by how many they got right (no score on screen).
- **Timings.** Light 417 ms, gap 167 ms, so a 3-step sequence runs about 1.7 s. Hop 750 ms. Nope 375 ms.
- **Moves.** Hop, Land, Crouch, Look, Dart.
- **Cost.** Large: a game state, a sequence, a rule for growing. But all the moves exist.
- **Why.** It is the one real game that needs only four buttons, the four shapes and their notes. Staging: one mover at a time, which the sequence is.
- **Never.** A score, a streak, a timer.

### K6. The tower (medium)

- **Seen.** On the people screen only, hold Up for 1 s and the four stack: Sam stays, Uncle Lol hops onto Sam (1.68 body, MAST f67), Dillian shuts his eyes and leaps on top as a hat (3.0 bodies, MAST f107), Leilani practises a bounce (0.83 body) then leaps to the top (3.28 bodies, MAST f166). Then they sit. Hold Up again and they hop back to their places.
- **Timings.** From MAST, in measured seconds: 2.8 s the quarter circle hops, 4.5 s the triangle leaps, 5.7 s the circle's practice bounce, 6.9 s the circle's big jump. Compress to 2 s for a launcher (design intent, the real piece runs 8 s).
- **Moves.** Hop (big), Turn, Squint (the shut eyes), Land.
- **Cost.** Medium: a scripted sequence of four moves, a second row of body positions.
- **Why.** It is a secret a child finds by holding a button. It lives on the shared people screen, which is the front door, but it opens nothing.
- **Open.** Whether this belongs on the people screen, which grown-ups also use. Laurie's call.

### K7. Goodnight (small)

- **Seen.** After sunset, three minutes after the last key on a child's shelf, the shape dozes: eyes close slowly (667 ms), the screen dims one step (one colour change, as in the lockdown), the stars come up. Any key: eyes open (667 ms, the wake) and the colour returns.
- **Timings.** Close 667 ms; open 667 ms. The 3 min delay is a guess.
- **Moves.** Doze, Wake.
- **Cost.** Small: `DOZE` and `WAKE` exist and the idle timer exists for grown-ups. Needs one more idle rule for children at dusk.
- **Why.** It says "it is evening" without saying it. It also saves the stick's drawings (zero at rest, which was already the rule).

### K8. The grown-up lock moment, remade from the measured gestures (medium)

The kids and adult switch. Today `Apps.LOCK` is off, so this never plays. It is spec 006 sections 1 to 5, rebuilt on the PARENTS piece (C: "Two on the sofa") instead of four plain slots.

**The outline.** Under Sam or Uncle Lol, the code prompt is one pale outline of that person's shape: a slot, as in the piece (a grey square drifts to a slot that fits only the square).

**The child tries the slot.** A child who presses OK on a grown-up's shape: their shape hops over (arc, 0.36 body) and tries the slot. It does not fit. It slips back (260 ms). The others watch, eyes looking at the slot. This is the measured piece: "the circle tries it, the quarter circle tries it, the triangle tries it, none fit" (handover 1b piece C). One mover at a time.

**A wrong code.**
- First: a blink (208 ms), as built.
- Second: a squint (667 ms), the others turn their eyes in turn, 100 ms apart, as built.
- Third: the eyes stay shut 1,875 ms (the triangle's 45 frame effort, measured), then a 0.36 hop, as built.
- Lockdown: all four close their eyes right to left, 250 ms apart; the screen dims one step; 30 s; one eye peeks at 12 s; all open together. As built (`CLOSED`).
- None of this changes. It only needs to be reachable.

**The right code (new).** The grown-up's own shape glides into the slot in 260 ms and fits (morph, out). 750 ms later the circle, who watches, bounces 0.36 body (PARENTS f185: fit at 7.0 s, bounce at 7.7 s, burst at 8.0 s: gaps 700 ms and 300 ms, from the storyboard times, not frame-measured). Then a burst of eight short lines out of the slot (167 ms, design intent, not measured). Then the shelf opens with the same hop and landing a child gets.

**The way out.** When the grown-up has been idle 5 min (built, `idleLock`) the shape squints, slips out of the slot (PARENTS at 48 s: the grey square slips out), and the people screen is back.

- **Moves.** Slot-fit and burst, Hop, Squint, Doze, Dart.
- **Cost.** Medium: the outline replaces four slots; the fit and burst are new; the rest exists.
- **Rule.** Whatever a child finds must be the kids' side. This moment is about stopping the child at the grown-up's door; it never shows a child a grown-up tile. And with `LOCK` off the stick's own PIN stays the real lock (CLAUDE.md law, covenant).
- **Open.** Whether to turn `Apps.LOCK` on to see it (Laurie's call; the stick's parental controls are also off today).

### How these fit the two ages

- A five-year-old: K1 poke, K2 follow the sun, K4 count the clouds, K7 goodnight. No reading, one button, an answer each time.
- A slightly older child: K3 weather on the body, K5 copycat (sequences grow), K6 the tower, K8's slot story. More to find, more to do.

---

## 7. Build order

Smallest and most felt first. Each lands on its own; the build gate (four QA passes, 10 of 10 on the virtual telly, zero drawings at rest) applies to each.

1. **The rehearsal (section 4, option B).** Answers the thing she can't see. Medium, reuses `HOLD`'s scale and wash. About 1,170 ms, once.
2. **OK on a tile squeezes and fades** (section 3, rank 2). Small. 125 ms eyes shut and ring grows, system fade on launch. Every launch feels it.
3. **Closing is the opening played backwards** (section 3, rank 3). Small. Life view and big sky, 200 ms.
4. **Colour blend on focus** (section 3, ranks 4 and 5). Small. People row 125 ms; shelf tile fill on the ring's 167 ms; the name pill grows from a circle.
5. **The seat, and the unseat** (section 5 option C and section 3 rank 1). Medium. 333 ms in, 250 ms back. Needs her yes on uniform scale.
6. **Blink-masked person switch and text fades** (section 3, ranks 6 and 7). Small. 209 ms and 125 ms.
7. **K1 Poke on the child's empty shelf** (section 6). Small to medium. The first kids' feature, because their shelf is empty today.
8. **K7 Goodnight and K2 Follow the sun** (section 6). Small each. Both reuse built moves and give the child's shelf something even when nobody presses.

**After these.** K3, K4, K8 (needs her ruling on turning `LOCK` on), then K6 and K5. Rotation in the air (move 13) comes with K1's fourth reply or the tower, whichever is first.

**Questions only Laurie can answer.**
1. May the body scale uniformly (the held OK already does; the seat and the rehearsal do too)? Her original line was "shapes never squash"; uniform scale is not a squash, but it is hers to say.
2. Should the tower (K6) live on the shared people screen, or somewhere only a child reaches?
3. Is `Apps.LOCK` coming back on, so K8 can be seen?
4. May the rehearsal show only twice per person per day, or never repeat once she has used a hold?

**What this spec has not measured.** Anything on the stick's screen. The frame cost of the seat, the iris's clip, and the rehearsal's wash are unmeasured there. Whether 1.12 reads as growth at ten feet. The eye gaps in K1, K2 and K7 (guesses). Every cost word is a guess, not bytes.
