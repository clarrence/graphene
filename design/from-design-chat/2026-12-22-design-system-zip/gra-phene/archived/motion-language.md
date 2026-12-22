# Motion language

Measured from your five Lottie files (Kids masthead, Kids steps, Parents, Teachers, logo), not guessed. Your files run at 24fps; liber8 runs Rive at 30fps, and Rive is time-based, so the durations carry over.

## What your files actually do

- **Two units of time.** Authored keys cluster at 10 frames (417ms, `dur-beat`) and 6 frames (250ms, `dur-snap`).
- **One signature curve.** `cubic-bezier(0.7, 0, 0.3, 1)` (`ease-snap`) on the bobs, nods and hops; `0.75, 0, 0.25, 1` (`ease-pop`) on pops and presses; AE easy ease (`ease-easy`) on scale settles.
- **Baked plugin motion.** Wiggle, excite and jump were baked frame by frame (one layer has 336 one-frame keys). Rive rebuilds each as a few keys plus a state machine, which is lighter.

## The seven gestures

Amounts are relative to the creature's height so they scale with the artboard.

| Gesture | From your file | Keys | Use in liber8 |
|---|---|---|---|
| **press** | Square_Slot: 100 → 96 → 100 | down 96% in `dur-press` 90ms (`ease-exit`), back in `dur-beat` (`ease-pop`) | Select on anything the cast stands for. Your down-stroke was 250ms; a remote press must answer inside 100ms, so the down is faster and your curve lives in the release. |
| **pop** | grey shapes: 100 → 131 → 94.5 → 100 | `dur-beat` up, `dur-snap` under, `dur-beat` settle, `ease-pop` | Something arrives: a profile at the front door, a newly caught call's creature. Never for focus (too big). |
| **excite** | Excite - Scale: +9% kick, decaying | +9% over 3 frames, damped over ~600ms | Focus lands on a cast tile. HOME +4%, KIDS +9%. |
| **hop** | Circle jump: up 8.5% of height, down 7% below rest | rise `dur-beat` ease-out, fall `dur-snap` ease-in, settle 450ms `ease-easy`; ground 100 → 79 → 155 → 100% | Success the honest way: a creature hops once when something really happened (call caught, game launched). |
| **bob** | Square dance: ±9% of height, ±4 to 7°, 417ms each | 4 beats of `dur-beat`, `ease-snap` | Orb speaking: one bob per spoken phrase, not looping. |
| **wiggle** | rotation ±3 to 7°, position ±4% | `dur-wiggle` swings, near-linear | Idle only, and only on screens with nothing else moving. Off under calm. |
| **trace** | grey shapes travel a drawn path | the shape follows a path; the path draws itself | The front door and the once-only reveal. |

The **burst** effect in your Parents file is not carried over: the Night Post dust already does that job, cheaper.

## Orb states as gestures

| Orb state | Eyes | Motion |
|---|---|---|
| idle | open | wiggle, slow |
| listening | look up | still, ground ellipse breathes with `level` |
| thinking | look side to side | small wiggle, 2x speed |
| speaking | open | bob per phrase |
| failed | crossed | one press, then still |
| offline | closed | no motion |

## Conditional easing

The rule your files follow: **the easing depends on what the thing is doing when the key lands, not on which property is keyed.**

| Situation | Curve | Duration |
|---|---|---|
| Rising (against gravity) | ease-out (`ease-settle`) | `dur-beat` 417ms |
| Falling (with gravity) | ease-in (`ease-exit`) | `dur-snap` 250ms. Shorter, because falling speeds up. |
| Landing | squash, then settle on `ease-easy` | about 450ms |
| Bounce | each rebound reaches about 30% of the last height | stop after two |
| Sideways, no gravity (the focus ring, the land's shapes, a creature sliding along) | `ease-snap` | grows with the square root of distance: four times as far takes twice as long. Clamped 140 to 417ms. |

- **Never restart from rest.** Anything still moving when a new command arrives keeps its speed and bends toward the new target.
- **The focus ring uses the sideways rule.** One tile step is `dur-focus-move` 140ms; a jump across the row is longer, up to `dur-beat`.
- **A hop is three situations in a row:** rise, fall, land. That is why one gesture has three curves.
- The 0.3 bounce and the square-root rule are read from the motion arcs in your files; the clamp values are mine, so the D-pad never waits.

## Guides (KIDS and Game Mode: Kids)

- Eyes look at the focused target: the pupils shift up to 9px toward it, in `dur-press`.
- The lead creature travels under the target on the sideways rule, with one hop (half height on KIDS).
- One hop per move. Under calm: eyes only.

## Budget

- At most 2 creatures animating at once on HOME, 4 on KIDS, Game Mode: Kids and the front door.
- Gestures never loop except wiggle, and wiggle stops after 20 s with no input.
- Everything settles, so Rive stops drawing.
- Under calm: no wiggle, no bob, no hop; pop and press shrink to half amplitude.
