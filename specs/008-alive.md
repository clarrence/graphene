# 008: alive (sound, controller eyes, sun and moon, weather now, the river)

*4 Dec 2026, about 05:00. Asked for and approved by Laurie the same morning. **Built on branch `alive`; measured on the virtual telly only. Not on the stick, not merged.***

The rule that did not change: nothing moves unless a person did something, and it ends in stillness.
The one exception Laurie approved: one drawing a minute so the clock is never wrong.

## What was measured (virtual telly, 4 Dec 2026; high confidence for the virtual telly, nothing known for the stick)

| Slice | What it does | APK bytes | Drawings |
|---|---|---|---|
| start | master `b1b6a05` | 16,680 | 0 at rest |
| A sound | five sounds made from numbers (`Sound.java`), a third as loud after sunset | +692 | 0 extra |
| B eyes | the focused one's eyes follow the controller's left stick; a slow wake after 10 min away | +388 | 1 per stick change (24 a second at most), 17 for the wake |
| C sky | sky strip and a readable moon on the login screen; a line of words; the minute tick | +404 | 1 a minute while on screen |
| D weather | clouds arrive on the wind, rain or snow falls, 1.5 s on coming back | +408 | 33 with fake rain; 0 under a clear sky |
| E river | "river: no spills for 26 h" from Wessex Water's storm-overflow feed | +612 | 0 extra |
| **now** | | **19,184** (budget 20,224, **1,040 left**) | **0 at rest**, bar the minute tick |

RAM: sound costs about 1.5 MB PSS (28.0 against 26.4 MB after six key presses, two runs each way).
The other slices were not measured apart. The stick's RAM budget is tighter: measure there before merging.

## Decisions the code instance made, for Laurie to overrule

- **The sounds: Laurie picked set A, the soft one** (4 Dec 2026, about 06:00), over a brighter set B. Five rows of four numbers in `Sound.RECIPE` (start Hz, end Hz, ms, loudness). Set B is in git history at `f32a8b4`.
- Sounds play on: focus moving, a wall, Back with nothing behind, the hop **landing** (not the press), a wrong code, the couch closing. Nothing plays on Home or on the minute tick.
- The stick is **not swallowed**: it still moves the focus, so the eyes lean first and the focus follows.
- The wake-up replaces the blink only after more than 10 minutes away. It also plays the first time the launcher appears.
- The login sky strip sits 300 px below the header one. In midsummer a hop may brush the night-time sun. Clouds pass close under the date.
- Night colours only, still (`THEME_FOLLOWS_SUN` is off).
- The weather moves only when the launcher comes back on screen, not on every key.
- The river line says what the feed says: **overflow status, not a test of the water.** The box is longitude -2.66 to -2.50, latitude 51.42 to 51.48 (153 overflows on 4 Dec). Status 1 is taken to mean "spilling" (the national Storm Overflow Hub convention; not confirmed against a live spill).
- The weather's age is now worked out each minute. Before, "0 min ago" could sit on screen for hours.

## Not possible, so not built

- Tilt or shake from the controller: this Android version (11) cannot read a controller's motion sensors. The stick itself has none.
- Hearing the real stick from the Mac (amendment 28). The virtual telly's mirror does carry sound.

## Not tried yet

- The real Switch Pro Controller (the stick test used an injected event).
- Snow (no fake for it), a real spill, a failed river request.
- Anything on the stick: RAM, frame time, heat, whether the telly plays the sounds at all.

## How to see the weather on a dry day

`FAKE=1 ./build.sh` builds a copy that believes it is cloudy, raining, blowing 30 km/h from the west, with two overflows spilling. It must never go on the stick.

## Midday additions, 4 Dec 2026 (built while Laurie was away; virtual telly only; hers to keep or cut)

APK **19,607 bytes, 617 left**. The stick still runs tag `on-stick-2026-12-04` (19,184).

| Addition | Measured on the virtual telly |
|---|---|
| Cast colours, navy eyes, pale name bar (TTGI styling, private use) | 0 drawings at rest |
| A note for each character on the move sound | heard through the mirror |
| Eyes follow the weather on coming back | 32 drawings in fake rain |
| Gliding ring on the shelf, 167 ms | 6 drawings a move, as before |
| Full-moon glance on coming back, clear night only | 31 drawings with a fake full moon, 8 without |
| Weather's place written as plain text | 99 bytes saved, same address |

New tools (first drafts by the Shard, fixed and run here): `tools/telly_test.sh` (10 steps, all pass), `tools/sky_check.sh` (11 checks, all pass), `tools/hear.py` (writes the five sounds as WAV files on the Mac).
`FAKE=moon ./build.sh` builds a clear night with a full moon; never for the stick.
Ideas list: `specs/IDEAS_FUN_2026-12-04.md`. The Shard's drafts and their QA: `shard/aerogel/out/QA-2026-12-04-afternoon.md`.

### The Land (4 Dec 2026, afternoon; Laurie: "Yes, build it")

On a shelf the four cast sit small (0.4 size, 60 px) in the bottom-right corner. One looks up at the tiles in its colour with navy eyes; the other three are pale and still. Which one looks follows the highlight's column, and it blinks when the ring moves.
APK **19,763 bytes, 461 left** (it cost 156). Virtual telly: `tools/telly_test.sh` 10 of 10, a shelf move still 6 drawings, 0 at rest. Picture: `design/the-land-emulator-2026-12-04.png`.
**Decided by Laurie, 4 Dec 2026: the looker follows the column** ("Keep by column"), so its colour can differ from the ring's, which is the shelf owner's. Laurie may still overrule: (2) first tried along the bottom under the tiles, but a three-row shelf reaches the bottom, so they moved to the corner; (3) their eyes are 7 px across at 1080p, below the 26 px floor for things that must be read. They are decoration, not information.
