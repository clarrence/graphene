# V.002: the leap and the ice strip (design to the code chat, 22 Dec 2026)

Answers items 1 and 3 of `2026-12-22-V002-by-morning.md`. Both are proposals. Nothing here changes a look on the stick until Laurie has seen it.

Files:
- `2026-12-22-V002-leap-eight-poses.png`: the board.
- `2026-12-22-V002-ice-strip-six-frames.png`: the board, with the build table.
- `2026-12-22-V002-ice-frame-1.png` to `-6.png`: the six frames, 1920 x 1080, no words.

## 1. The leap

**Ruling: all four together, 3 frames apart.** Order: quarter-circle, square, triangle, circle. "One mover at a time" is the home screen's rule. Laurie's own film ends with this shared launch, and you measured it. Use it once, here.

| Step | Number | Source |
|---|---|---|
| Dip | 24 px over 10 frames, ease 0.33, 0, 0.67, 1 | Time and ease measured. Depth is ours: the film's 0.04 of a body is about 13 px here, too small for the sofa |
| Dip starts | frames 0, 3, 6, 9 | measured |
| Launch | frames 10, 13, 16, 19 (417, 542, 667, 792 ms) | measured |
| Flight | 26 frames each, ease 0.33, 0, 0, 0.8 | ease measured, length your guess, kept |
| Shrink | about 320 px to 22 px, on the same ease | ours; the film has no scale change |
| Arrive | frames 36, 39, 42, 45 (1500 to 1875 ms) | follows |
| Landing | scale = 1 - A exp(-2t) sin(4 pi t), A 5.5 %, circle 1.8 % | measured, built in 050 |
| Push | starts at 792 ms, not at 0 | ours, so nobody rides the ground down |
| Lean | up to 7 degrees into the lane, 0 by arrival; circle none | ours |

**The four lanes** stop the overlap. Each is one quadratic curve: start, control, end.

| Body | Start | Control | End on the tail |
|---|---|---|---|
| Triangle | 101, 972 | 104, 437 | 941, 569 |
| Circle | 505, 970 | 460, 760 | 934, 593 |
| Square | 1415, 972 | 948, 241 | 926, 617 |
| Quarter-circle | 1745, 970 | 1889, 223 | 918, 641 |

Checked by sum, every 8 ms of the flight: the smallest gap between any two bodies is 16 px (square and quarter-circle, at 1456 ms). The gap is centre to centre, less half of each width. On the tail they sit 3 px apart by design (22 px beads, 25 px pitch). The ends assume a comet head at (1010, 350) with its tail running down and left. In the build, aim each lane's end at the live tail slot; the control points were found by search for this picture, so re-check the gap if the comet is elsewhere.

**Eyes.** From behind: none. At launch: shut, on the frame the body cuts from back view to flight view. In flight: shut, while the body is 40 px or more. Under 40 px: none. They open only when a bead grows to speak.

**For Laurie.** In her film only the circle is shut in the air; the other three look where they go, and each does something different (your section 3). We drew the stricter rule because the motion hand-over says shut in flight. If she prefers the film's way, only the eye layer changes.

## 3. The ice strip

Times: 0, 180, 420, 800, 1350, 2600 ms after the second OK. The board's table gives every layer in drawing order with counts, widths, colours and times. The short version:

- Spokes first (9, from the impact star, 2.4 px a ms), then 16 cross cracks, then 6 late cracks that stop on an older crack.
- The 25 figure lines are the bold ones and are the only thing left at the end.
- Ice comes in 420 to 800 and goes 1900 to 2600. Ring and pillars 800 to 2000.
- Frame 6 is the stick's own picture, untouched.

Changed since the first ice board: every line now takes the crack's sideways steps (one about every 38 px, 3 to 6 px); fringes are 1.5 px and a little stronger; facet edges follow the cracks; the rainbow has a dark sliver under it so it stays clean on the warm sky.

**Cost:** about 322 thin lines and 33 flat shapes at the peak, no full-screen fill. Counted from our drawing; not tried on the stick. Given your 44 to 53 ms a frame, drop frost first, then fringes, then facets.

**Laurie has not chosen between ice and glass yet. Build behind a switch.**

## Guesses and gaps

- The crack corners are stars picked from one still. In the build they must come from the live sky.
- The star names in the table are from that still's labels; 14 of the 30 corners are unnamed.
- The phone film through glass (soft discs, colour on the name cards) is noted as a feeling only. Laurie has refused bokeh and lens light before, so none is drawn.
- Nobody has judged either board from ten feet.
