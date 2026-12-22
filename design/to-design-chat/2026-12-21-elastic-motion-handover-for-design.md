# Hand-over for the design studio: the spring and hop rules, as numbers

Written 21 Dec 2026 by the code chat. Stands alone. It carries rules and numbers only: no artwork, no key data. All numbers were measured by computing from source animation files (nothing was judged by eye), then re-run a second time against those files.

## 1. What and why

We are writing the choreography of four shapes (triangle, circle, square, quarter-circle) flying behind the comet. We want their motion to feel like the family of motion Laurie has already made: rigid shapes, one spring, one ease, eyes that act. The source of that family turned out to be small: five After Effects effects settings that never change. So the launcher can reproduce it with a formula per shape, a handful of numbers, and no baked frames. That keeps gra-phene light (formula and numbers, not keyframe tables) and keeps the motion recognisably Laurie's.

## 2. Measured facts

### 2.1 The spring (one set covers everything)

Scale springs on landing. Same decay and frequency in every move measured, only the amplitude differs.

`scale(t) = B + A * exp(-2 * dt) * cos(4*pi*dt + ph)`, dt = seconds since the landing (at 24 fps one full swing is 12 frames), B = resting scale in percent.

| Measure | Value |
|---|---|
| Decay k | 2.0 per second |
| Frequency | 2.0 Hz (one full swing = 0.5 s = 12 frames; a half-swing = 6 frames) |
| Phase from the landing frame | pi/2 (first swing squashes below rest, then overshoots) |
| Amplitude A, shape landing | 5.5 % (triangle at 133 % rest: 5.5 % of that) |
| Amplitude A, circle landing | 1.8 % |
| Amplitude A, a symbol popping in | 9.0 % |
| Amplitude A, big drop onto a step | 9.4 % (smaller repeats 3.1, then 1.0-1.3) |
| Fit error | under 0.3 % in every case; typically under 0.03 % |

Use 2.0 Hz and 2.0 /s in code, not frame counts.

Scale is always uniform: x and y scale equal. Shapes never squash.

### 2.2 The effect settings behind it (After Effects Excite and Jump)

| Effect | Setting | Value |
|---|---|---|
| Excite, scale (bodies, symbols) | Overshoot / Bounce / Friction | 20 / 40 / 40 |
| Excite, scale (outline slots, pops) | Overshoot / Bounce / Friction | 30 / 40 / 30 (fits badly; not reduced to a formula) |
| Jump, position | Jump / Stretch / Gravity / Max Jumps | 0 / 60 / 8 / 8 |
| Wiggle, rotation (idle drift) | Amplitude / Frequency / Octaves / Multiplier | 6 degrees / 0.6 / 1 / 0.5 |

Idle rotation drift therefore stays inside plus or minus 6 degrees at about 0.6 Hz; seen in motion as 5-13 degree drifts.

### 2.3 Eases (cubic-bezier x1,y1,x2,y2)

| Name | Curve | Used for |
|---|---|---|
| House ease | 0.7, 0, 0.3, 1 | Slides, travel, most position changes |
| Hop rise | 0.32, 0, 0.33, 1 | Going up |
| Hop drop | 0.72, 0, 0.64, 1 | Coming down |
| Hop settle | 0.41, 0, 0, 1 | Small last settling move (about 13 frames) |

Measured: each reproduces the source within 0.14 px. A spring is wrong for hops: it misses by 0.8 to 8 px.

### 2.4 Leaps, bounces, landings

| Rule | Value |
|---|---|
| Dip before a leap (anticipation) | 24 px down over 10 frames, same for all four shapes |
| In flight | uniform stretch of 105-115 % |
| Landing | first the scale spring above; shadow returns from 0 |
| Shadow | shrinks to 0 while the shape is airborne; scales with height |
| Ball bounce (ground drops) | gravity 800 px/s^2, restitution 0.6 |

### 2.5 Eyes

| Rule | Value |
|---|---|
| Open | 46 high, closed 7 high (a slit) |
| Blink recipe | 21 frames: 5 closing, 4 shut, 7 opening with 5 % overshoot, 5 settling (about 0.875 s) |
| Shut-time | the closed span is about 6 frames (0.25 s) |
| In flight | eyes shut for every leap, open on landing |
| Who blinks | scattered between shapes; three moments of all four together in 55 s |
| Look | eyes counter-rotate so they stay upright while a body spins |

### 2.6 Order and holds

| Rule | Value |
|---|---|
| One mover at a time | leaves are 45-50 frames apart (about 1.9-2.1 s) |
| Order when leaving a stack | top first: circle, triangle, quarter-circle, square |
| Leap length | 26-42 frames (1.1-1.75 s) |
| Hold | long stillness after the moves: the longest measured is 35 s with only eyes acting |
| Loop | the film ends with all four launching together (spread of 6 frames) and the last frame matches the first |

## 3. How to use this in the comet choreography

1. Keep the four shapes rigid. Move them by position and rotation; change scale only uniformly.
2. Drive every arrival (a shape touching, passing the comet, settling into a slot) with the one scale spring in 2.1: k 2.0, 2.0 Hz, phase pi/2, A 5.5 % for a normal arrival, 9 % for a pop-in, smaller for a light touch. Never make up another spring.
3. Drive every hop or flight arc with the three eases in 2.3, not a spring. Add the 24 px / 10 frame dip first.
4. Idle drift: rotation wiggle, plus or minus 6 degrees at 0.6 Hz, whenever a shape is at rest.
5. Send shapes one at a time, 45-50 frames apart; the whole group launching together is allowed once, as a finale.
6. Eyes shut in flight, open on landing, blinking on their own schedule at rest. Eyes act; bodies do not squash.
7. Keep at-rest frames at zero: long holds, as long as the story needs.

## 4. Requirements

- Numbers above are the law of this family; deviate only if Laurie says so.
- Express every move as a formula plus a few numbers. No baked per-frame tables.
- Plain Java on one Canvas, no animation player, within gra-phene's budget.
- Judge at ten feet.

## 5. Still open (not measured)

- Phase for later landings of the big-drop case (the peaks fall between frames).
- The exact Excite formula for the shapes' short settles (fits use few samples).
- A model for the outline pops (fit errors 1.2 to 1.7 %).
- The launch and fall of one long jump (about 2,800 px/s^2, a hard cut).
- Whether the circle's face rolls with its body.
- Gravity differs between rise and fall in one hop (so the hop is not one ballistic arc).

## 6. Acceptance checks

1. A landing shows a squash first (about 4 % in the first 3 frames), then overshoot, settling in under 1.5 s with no visible ringing after.
2. Scale x and y stay equal on every frame.
3. Spring k and frequency are 2.0 and 2.0 Hz in the code, once, shared.
4. Every flight starts with a visible 24 px dip over 10 frames.
5. Eyes are shut for the whole flight.
6. Leaves are 45-50 frames apart.
7. At rest, no frames are drawn except the clock tick.
8. Someone who knows Laurie's other work should say "that's the family".

## 7. Must not

- No squash and stretch of the bodies (non-uniform scale).
- No second spring, no springs on hops.
- No artwork, files, frame data or names copied from the source films into the app or into public material.
- No player library, no baked keyframe tables.
