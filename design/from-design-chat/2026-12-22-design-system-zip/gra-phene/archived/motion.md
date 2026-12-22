# Motion

Targets for 4x Cortex-A55 and the GE9215 at 650 MHz. **All numbers are starting budgets, not measurements.** Measure on the stick: `adb shell dumpsys gfxinfo <package> framestats` for UI frames, and compare a build with the field off.

## Budget

| What | Number |
|---|---|
| Render size | 1920x1080 fixed (`SurfaceHolder.setFixedSize`), upscaled by the system on a 4K telly |
| UI frame rate | 60 fps while focus moves; may drop to 30 when still |
| Ambient field | 30 fps cap, 64 particles max, 1 atlas, 1 draw call |
| Labels on screen | 8 max, from a cache of 24 pre-rendered hostname textures (no text drawing per frame) |
| Full-screen blur / shader bloom | none |
| Texture memory | one 2048x2048 atlas max for the field; sprites pre-baked |

## Focus

| Moment | Duration | Easing | What moves |
|---|---|---|---|
| Ring moves to the next tile | `dur-focus-move` 140ms | `ease-snap` | The ring sprite slides. D-pad repeat must never queue: retarget mid-flight and keep the ring's speed. |
| Ring jumps further | 140ms x the square root of (distance / one tile step), capped at `dur-beat` 417ms | `ease-snap` | A move four times as far takes twice as long. See Motion language, conditional easing. |
| Tile grows | `dur-bloom-in` 200ms | `ease-settle` | Scale 1 to 1.08, tile only (labels stay at their size). |
| Tile shrinks / ring fades | `dur-bloom-out` 120ms | `ease-exit` | Scale back, bloom fades. |
| Select | `dur-press` 90ms | `ease-standard` | Scale 1.08 to 1.02 and back. |

The game modes add a pre-baked radial bloom (alpha 0 to 0.6). No blur.

## Shimmer (iridescence in motion)

Iridescence appears only while something moves, so HOME stays honest at rest. One pre-baked edge sprite, scrolled. No shader.

| Where | What shimmers | Duration | Opacity |
|---|---|---|---|
| Focus arrives | A 6px iridescent sweep runs once around the tile's edge, under the ring | `dur-shimmer` 500ms, `ease-settle` | `shimmer` 0.85 |
| Caught call | The six dust motes take the four `iri-*` colours in turn | `dur-dissolve` 900ms | `particle` 0.9 |
| State change | One sweep across the orb ring | `dur-shimmer` 500ms | `shimmer` |
| Rain wipe | Letters pick up `iri-*` as the front passes | `dur-rain-wipe` | |
| Game Mode: Kids focus | The sweep crosses the whole cartridge sticker once (pre-baked sprite, UV scroll) | `dur-shimmer` 500ms | `shimmer` |

Rules: edge and dust only, never behind text (text stays at 7:1 while it plays). One sweep per move, never loops. Stills under Calm. A held D-pad restarts it on every third tile at most, so nothing flashes faster than 3 times a second. Cost: one 320x180 edge sprite, a UV scroll, one extra quad per focused tile. Unmeasured.

## Surfaces and overlay

- Surface to surface: `dur-screen` 280ms, cross-fade plus 24px slide, `ease-settle`.
- Voice overlay: in `dur-overlay-in` 220ms, out `dur-overlay-out` 160ms. Field dims to `field-dim` 0.55.
- KIDS: every transition `dur-kid` 600ms, `ease-standard`, scale never above 1.05, no bounce, no flashing.

## Sky and ambient

| What | Number |
|---|---|
| Day to Night | One `dur-screen` cross-fade at local sunset and sunrise. Never mid-press. |
| Stars | At most 40, two alpha frames each, `dur-twinkle` 2400ms, staggered. Sprites. Off under Calm. |
| Sun and moon | The sun is the circle creature, the moon one flat shape; moved once a minute. No glow shader. |
| The land (AppAmbient) | Starts after focus rests `dur-ambient-rest` 180ms. Four flat shapes; each takes 9 x the square root of its distance in px, clamped 140 to 417ms, `ease-snap`, 60ms apart. Transform and colour only. |

All unmeasured on the stick. Nothing here sits behind text.

## The Night Post

- Particles enter from the right and drift left at 40 to 90 px/s (`dur-drift` 28000ms is the median full crossing), `ease-linear`.
- Size 14 to 28px by payload size on a log scale.
- Caught: the particle stops, splits into 6 dust motes and fades over `dur-dissolve` 900ms. One tone (Sound).
- Rain wipe: once per install, `dur-rain-wipe` 1400ms, 40 columns, letters from blocked hostnames.
- Reduced motion ("Calm" in Settings): the field freezes to a still frame, particles update once a minute.

## Orb

| State | Motion |
|---|---|
| idle | Breath: scale 1 to 1.04 over `dur-orb-breath` 3200ms |
| listening | Radius follows mic level, smoothed 80ms. If the mic level is not available, a slow fixed pulse instead. |
| thinking | Three satellites orbit, one turn per `dur-orb-think-turn` 1400ms |
| speaking | Pulse every `dur-orb-speak-beat` 420ms. Fixed rhythm, not synced to the audio. |
| failed | One 240ms sideways nudge (8px), then still, with words |
| offline | Hollow dashed ring. No motion. |

Nothing flashes faster than 3 times a second.
