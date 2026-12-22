# Motion

"The principles of animation DEFINE this brand." Laurie animates for a living; the four shapes come from her own films. Her motion is measured and remade in code. Her animation files are never put in.

## The laws (hers)

- **Bodies never squash or stretch.** They move, turn and scale evenly. The eyes and the shadow do the acting.
- **One mover at a time.** The others watch.
- **Long stillness.** A person starts every motion, and it ends in stillness.
- **Each shape moves as itself.** The triangle turns in the air, the circle bounces and rolls, the square is steadiest.
- **The twelve principles, and softness.** "all transitions and interactions to have a bit more pizzazz ... the 12 animation principles, but also softness ... responsive morphing rather than jump cuts."
- **Start from where it is.** "always transition from where the character's shape has ended up after its animation."

## The one spring, and the leap (measured twice)

Measured twice, by the code chat and by the design studio, from her films. Both got the same numbers. The spring is ON THE STICK (build 050).

| What | Value |
|---|---|
| The spring | 2 swings a second, decay 2 per second: `scale = 1 - A * exp(-2t) * sin(4*pi*t)`, t in seconds from the landing |
| A, a shape landing | 5.5% |
| A, the circle | 1.8% |
| A, a pop-in | 9% |
| Dip before every leap | 24 px down over 10 frames (at 24 a second) |
| Hop rise | `cubic-bezier(0.32, 0, 0.33, 1)` |
| Hop drop | `cubic-bezier(0.72, 0, 0.64, 1)` |
| Hop settle | `cubic-bezier(0.41, 0, 0, 1)` |
| House ease | `cubic-bezier(0.7, 0, 0.3, 1)` |
| Idle drift | within 6 degrees either way, 0.6 a second |
| Eyes | shut for every flight, open on landing |
| Order | one mover at a time, about 2 s apart (45 to 50 frames) |
| All four together | once, as a finale (6 frames apart) |

- Springs are for arrivals. Eases are for flights. Never a spring on a hop, never a second spring.
- Bodies never squash: scale is the same across and down, always.
- Nothing moves at rest.
- Her films drop expressions when exported, so "Elastic" is read from the curve's shape, not from the file.

## House numbers

| What | Value |
|---|---|
| Blink | 208 ms |
| Common beat | 417 ms |
| Easing | `cubic-bezier(0.7, 0, 0.3, 1)` |
| Hang at the top of a jump | 330 to 670 ms (her films: 290 to 830) |
| Hop when chosen with OK | 750 ms |
| Opening into a person's shelf | 1,500 ms |

## Measured from her films

Every jump and blink in her character films was measured frame by frame at 24 fps (`design/motion-sheets/measurements.txt`, made by `analyse.py`). Only the numbers come here. No frame, drawing or file of hers is copied, and nothing from them is public (amendment 15). See the Motion card, which replays each person's biggest jump at its measured timing.

**What all four share**

- Blink: 5 frames, 208 ms (4 to 6 frames in every film).
- No squash: height and width stay within 4% at take-off and landing.
- Before a jump the eyes shut, then the body dips, usually 0.1 to 0.25 of a body.
- Rise: 71 to 95% of the height is reached in the first half of the rise. Fall: only 9 to 39% of the drop happens in its first half. Fast up, float, drop.
- Hang at the top: 7 to 20 frames (290 to 830 ms).
- At rest in her masthead film nothing moves at all. In her teaching film the bodies sway.

**Each one, as itself**

| Person | In her words, from the numbers | Biggest jump | Blinks (median gap) | Before jumping |
|---|---|---|---|---|
| Triangle | light, eager, tries hardest, wobbles | 3.01 bodies; rise 708, hang 667, fall 542 ms; turns +66 (other jumps up to +140) | 3.3 to 7.2 s | long squints, up to 48 frames (2 s) |
| Circle | lively, bouncy, rehearses first | 3.28 bodies; rise 583, hang 583, fall 625 ms | most often: 2.2 to 4.8 s | a practice hop of 0.83 bodies 1.2 s before, then sinks 0.83 of a body |
| Square | heavy, steady, saves effort, sways | 3.62 bodies, its only big one; rise 625, hang 542, fall 708 ms | least often: 2.9 to 6.8 s | one squint of 23 frames (almost 1 s) |
| Quarter-circle | solid, willing, watchful | 2.60 bodies; rise 583, hang 583, fall 667 ms. Its first jump rises and falls in exactly 417 ms each | 5.0 to 6.6 s | barely turns: −15 to +6 degrees |

The triangle rocks at rest (2 swings in 18 s on the stairs; 6 small ones in 28 s teaching). The square sways up to 11.8 degrees in her parents' film. The circle never sways.

**The plan for these** is spec 024: a library of 14 moves, a softness pass, option B (a long hold as rehearsal), option C (a landing "seat"), the kids' ideas K1 to K8, and a build order. None of the library is built yet.

## Built (14 Dec)

**Waking.** When a person is chosen, they wake their own way, with real overshoot (ease-out-back). The body starts 150 ms after the colour.

| Shape | Wake |
|---|---|
| Triangle | 700 ms. Tips up from sitting on a short side to standing on its point: one rigid turn of 82 degrees with a small overshoot. |
| Circle | 560 ms. Rolls 28 degrees over 37 px. |
| Square | 560 ms. Rocks 7 degrees on the corner that is down, counter-rocks 2.5. |
| Quarter-circle | 560 ms. Rocks 8 degrees on the corner that is down, counter-rocks 2.5. |

The one left behind falls back with gravity in 300 ms.

**Chosen with OK.** The triangle goes over backwards once in the air; the circle spins once. Rigid turns inside the 750 ms hop. Then the opening: a hole in the person's own shape, from the pose they ended in.

**Idle life.** For three minutes after the last key, one person blinks every 4 to 8 seconds, each in turn. Of every twelve blinks the circle takes 5, the triangle 3, the square 2, the quarter-circle 2. (In her films the circle blinks about every 2.5 s, the square about every 6.5 s.) Then stillness. This is a change to "nothing moves at rest" and is waiting for Laurie's yes.

**Into the corner.** When a person goes to their shelf, their eyes shrink with the body as ovals and round off into the mark's dots.

**Consoles.** When a machine is chosen, one band of colour crosses its card once in 620 ms, then stops.

## Not built yet

- The triangle rocking on its point at rest (her stairs film: about 2 swings in 18 s; her teachers film: 6 small swings in 28 s).
- The triangle's long squints: eyes shut 10 to 48 frames before a jump.
- What the square and the quarter-circle do that is theirs alone when chosen and when OK is pressed.
- The four joining together, as in her masthead film, held back as the reward on the code screen.
- One line of character for each shape that a child would recognise.

## Open with Laurie

- Arriving at rest: "the way that the character transition animates into its resting position is a bit fast. It just sort of catches the eye a bit." The opening was slowed to 1,500 ms; she has not signed off a timing.
- Whether idle life stays (above).
- Eyes shut during the flip.
