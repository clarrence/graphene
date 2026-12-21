# gra-phene's motion design system

*17 Dec 2026. Read from Laurie's five TTGI Lotties (keys read in Python, nothing copied into the app; amendment 15). Numbers: `motion-sheets/measurements.txt` (3 Dec, frames) and `motion-sheets/measurements-2026-12-17.md` (keys). Structure first drafted by the Shard, every fact checked and rewritten here. Fuller tables per shape: `specs/024-motion-library-and-kids-mode.md`, section 1.*

**Tags:** M = measured in her films. D = design intent (chosen, from a measured hint). G = guess, test on the telly.

## 1. Seven rules

1. **Rigid and flat.** No body ever scales on one axis, in any of her films (M). A shape may move, tip, hop, grow evenly, or be mirrored (seen from behind). Never squeezed, never shaded.
2. **The eyes act.** Looks, blinks, squints and turns are done by the eyes first; the body follows (M: eye moves lead body moves in every file).
3. **One mover.** One person moves at a time; the others hold, eyes on the mover (M, staging). A group arriving together still ripples, 2 to 3 frames apart (M: 83 to 125 ms).
4. **Long stillness.** At rest her bodies hold dead still for 32 s (M, Kids masthead). On the telly, at rest, nothing draws.
5. **Effort shuts the eyes.** Before a jump the eyes close for 10 to 14 frames (420 to 580 ms) (M).
6. **Every landing rings.** The same settle on all four bodies: size, evenly, 100 → 97.5 → 95.7 → 100 → 102.6 → 100 → 98.4 → 101 → 99.4 → 100 over 33 frames (1.1 s) (M). In the air the body grows evenly to 115 % at the top (M), so a jump comes towards us.
7. **The camera moves, the light answers.** A lens light shows only while the view itself travels (opening the sky view), and only along the line from the light through the middle (D; Laurie: "only on 'camera' movement").

## 2. Curves (as cubic-bezier, from her keys)

| Name | Bezier | Where (M) | In code |
|---|---|---|---|
| E1 strong ease | 0.7, 0, 0.3, 1 | every look, every eye move, the square's shiver | `ease()` |
| E2 launch | 1, 0.2–0.6, 0.67, 1 (as keyed); rendered, the rise covers 71–95 % of its height in the first half | leaving the ground | `rise()` |
| E3 land | 0.1, 0, 0, 1 (as keyed); rendered, the fall covers 9–39 % in its first half | arriving | `fall()` |
| E4 dip | 0.33, 0, 0, 0.74–0.91 | sinking before a jump | `dip()` |
| E5 drift | 0.17, ~0.1, 0.83, ~0.9 | slow wobbles at rest | not used (no rest motion) |

## 3. Tokens

| Token | ms | Curve | Source |
|---|---|---|---|
| frame | 41.7 | | her films are 24 a second |
| blink | 208 (167 triangle, 250 square in one film) | E1 | M |
| look across | 250 (37 px) | E1 | M, triangle |
| eye step | 420 move, then a hold | E1 | M: square and QC looks move 8–11 f and hold 33–300 f |
| effort squint | 420–580 | E1 | M |
| dip | 250–420 (0.1–0.25 body) | E4 | M |
| hop, small | rise 417–583, hang 167–583, fall 250–417 | E2 / E3 | M |
| landing ring | 1,125 | her keys | M |
| turn gap | 750 between people turning round | | D (Laurie: "stagger the turns slower") |
| back gap | 150 between people turning back | | D |

## 4. The four

### Dillian, triangle (light, eager, tries hardest, wobbles)
- **Hop:** dips, launches, tumbles 115–120° in the air onto its next side (M, three jumps in the Steps film).
- **Eyes:** blinks every 3.3–7.2 s; a nervous quiver of 7 px every 4–6 frames for 1.5 s (M).
- **Turns round:** looks at the light (240), shuts its eyes (420), dips 25 px, hops 75 px (rise 500), tumbles 28°, and at the top of the hang a hard cut shows its back, sitting on its side; falls 300, rings. 2.85 s in all (D from M).
- **Turns back:** a smaller hop the other way, the cut at the top, lands on its point, opens its eyes on the ground over one blink (208). 2.2 s (D).

### Leilani, circle (lively, bouncy, rehearses first)
- **Eyes on an arm**, 1.86 bodies long from a point above. They go out one edge, a hidden one-frame jump (−75° to +52°), and in from the other edge, settling in 11 frames (M).
- **Turns round:** 15° the wrong way first (417), then round and gone behind the body (625) (M). The body never turns: there is nothing to see.

### Sam, square (heavy, steady, saves effort)
- **Moves:** never wastes a jump. Shivers on the spot, 25 px up and down with a 4–7° tilt, every 10 frames (M, Parents). Rocks 3–7° at rest in her films (M; not on the telly).
- **Eyes:** slide 44 px in 8 frames; dip 12 px in 10 frames and come back in 18 (M).
- **Turns round:** looks at the light (300), his eyes slide off his side and behind his edge (500), then he walks the box round: onto one corner 7° and down (417 + 417), onto the other 4.5° and down, smaller, saving effort; a half-size ring. 3.6 s (D from M).
- **Turns back:** one rock of 5°, his eyes come in from the other side (600). 1.1 s (D).

### Uncle Lol, quarter-circle (solid, willing, watchful, nearly no turn)
- **Moves:** travels by small hops, a bob of 20–30 px with a 5–13° rock, one every 10–11 frames (M, Teachers); turns at most 3–15° in a jump (M).
- **Eyes lead, in steps:** −8°, hold, −18°, hold, −27° (M), each step 9–11 frames.
- **Turns round:** looks at the light (250), the eyes step out over the curve in three (24, 52, 120 px; 420 each, holds 180), then one small hop, 45 px, tipping 5°, the cut at the top; rings. 4.25 s (D from M).
- **Turns back:** the hop the other way, then the eyes step back in over the curve in two. 2.3 s (D).

## 5. Order

- Whoever was chosen goes first, then outward, nearest first, left before right (D).
- Turning round: each starts 750 ms after the last, so one is always well under way before the next (D).
- Turning back: 150 ms apart, a ripple, as her group arrival (M, 2–3 frames; widened).
- Changed your mind half way? Each goes back to the nearer rest in 350 ms (E1) from wherever they are (D).

## 6. Never

- Squeeze a body's width or height on its own (rule 1).
- Shade a body, or light it from inside. The air round it may react (Laurie, 16 Dec).
- Move two people's bodies at once (eyes may watch).
- Loop anything with nobody there.
- Move a bokeh or lens light when the view is still (Laurie, 17 Dec).
- Copy her Lottie keys or frames into the app. Measure, then remake.

## 7. Open, for Laurie

- The new moves for the triangle, square and quarter-circle that Laurie will animate herself replace sections 4's "turns round" when they come.
- The triangle's quiver, the square's shiver and the quarter-circle's travelling hops are measured but not yet used anywhere.
