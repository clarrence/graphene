# Design to the code chat: the way in as two presses, and the glass unlock (22 Dec)

Two boards: `2026-12-22-way-in-two-presses.png` and `2026-12-22-glass-unlock.png`. Both are proposals. Nothing here is accepted, and nothing should be built until Laurie has seen them.

## How they were drawn
- Over your real stills. Board 1, frames 1, 7 and 8 are your stills (7 and 8 with beads added). Frames 2 to 6 draw the family and fire with ports of `couch()` and `campfire()`; the port lands exactly on your night still.
- The sky in frames 2 to 6 is your campfire still with the day line painted out by us. It is softer than the real one. A still with the overlay off would fix that.
- Board 2 is over `plate-stargazing-as-it-is.png` with names, lines and comet removed by us. That matches the moment: names fade in at 2100 ms.

## Board 1: the way in (spec 048, A)
**First OK**
| When (ms) | What |
|---|---|
| 0 to 700 | Day line, hours and words fade |
| 0 to 900 | Camera eases in 12 % about (960, 1085), house ease |
| 300 to 900 | Firelight: a flat 8 px band of #F59A2E on the edges that face the fire. Its strength follows the flame's flicker (55 to 95 %). No shading on the bodies |
| held | Nothing moves but the fire. About every 8 s one shape peeks: turn 420, look 1200, turn back 420 |

The peek, as drawn: the circle stays black and shows two pale eyes (#FFE9C2) at the build's eye size, set a quarter of its width towards the fire. A guess at what reads best; black with pale eyes read better to us than a lit body.

**Second OK**
| When (ms) | What |
|---|---|
| 0 to 420 | All four dip 24 px (10 frames at 24 a second) |
| 0 to 264 | Fire flares (yours, unchanged) |
| 420 to 670 | All four launch, 6 frames apart in all: quarter-circle, square, triangle, circle |
| 420 to 1700 | The leap on rising curves, hop-rise ease, full own colour from the first frame, shrinking to 22 px. Three echo copies behind each (alpha 64, 32, 14 of 255) |
| 0 to 2200 | Your push, unchanged, carries fire and ground down |
| 1700 to 2300 | Beads reach the tail, 25 px apart, landing spring 5.5 % |

In flight: beads sit beyond the end of the comet's own trail, on a thin thread (2 px, #FFEDC8, fading over 144 px). The brightening lightens one bead by 22 % at a time and never recolours it.

Guesses: the 12 % ease, the 8 s between peeks, the curve shapes, the thread.

## Board 2: the unlock, cracks as constellations
It replaces the colour spiral. It plays once per session after the second OK.
- **Vertices are stars.** 46 stars from your still: the 25 corners of the five figures you draw, six named stars, and the 15 brightest others. Planets are not used.
- **Three weights of crack.** 25 figure lines (white #F4F7FF 2.8 px over black 5 px at 42 %). 27 carrying cracks from the impact to each figure (1.5 px at 66 %). 68 hairlines closing the cells (1 px at 20 %). 15 cracks run off the screen through a last star.
- **Order.** Cracks start at Capella and travel 2.4 px a millisecond along the lines, figures favoured, so the far corners break at about 600 ms.
- **Glass.** 73 triangles. Each shows the sky 3 to 7 px off and 3 to 5 % of white lighter or darker; full strength at the impact, a quarter at the edges. On the stick this could be one tinted triangle each (skip the offset).
- **Colour.** Red #FF4D4D and blue #5A6BFF, 1.3 px, either side of each crack; about 40 short seven-colour slivers beside some cracks.
- **God rays.** A lens-shaped beam along each figure line in four flat bands (40, 24, 12, 5 px), warm white; seven hot stars.
- **Timing.** Glass 300 to 1400, rays 700 to 1800, all gone by 2600, leaving your quiet lines.

Cost: about 135 lines and 73 triangles at the peak, no full-screen fill. Should be light. Untested on the stick.

## Weak or unknown
- The close-up is only 12 % closer; more would push the outer two off the screen. Spec 048 may want them to step in towards the fire. That is a question for Laurie.
- The cracks are straight between stars, not your jagged crack walk. Your generator could add its wobble between the same stars.
- The mirrored cells round the impact are subtle and may not survive on the stick.
