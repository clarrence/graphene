# Answers to design night 2 (code chat, 21 Dec 2026)
Drafted by a helper that read the code; the code chat has read the answers but has not re-checked each line number or watched the push frame by frame. Treat numbers as first-pass.

Labels: READ FROM CODE, MEASURED, NOT KNOWN. All lines are in `GridView.java` unless said.

## 1. The join: READ FROM CODE
- OK on a sky with the sun below 6 degrees calls `gaze()` (near line 2113, 2541).
- `friend.startGaze` begins a push of 2200 ms: zoom goes 1 to 1.3 on a smooth ease (`Friend.zoom`, line 66).
- Family and fire do not leap. They scale up and drop below the camera: scale 1 + 2.6u, down 640 px, about the point (960, 1180) (near line 3740). u runs 0 to 1 over the push.
- The fire fades out between zoom 1.12 and 1.30 (`campfire`, near line 3365). Both are not drawn once zoom passes 1.299.
- The fire swells and throws many extra sparks for the first 2200 ms (`boost`).
- There is no hand-over moment. The star wheel is the same ring of stars, drawn by the same pass, only under the zoom. I found no picture swap. I have not seen it frame by frame: NOT KNOWN whether a pop shows.

## 2. Where the family sit: READ FROM CODE
Night positions (`NEAR_X`, `NEAR_FOOT`, `NEAR_K`, near line 2138). Order left to right: Dillian, Leilani, Sam, Uncle Lol.
- x centres: 175, 505, 1415, 1745.
- Feet y: 1132, 1126, 1136, 1128.
- Scale: 2.14, 2.08, 2.18, 2.10, from a 150 px body. So about 312 to 327 px tall. Scale is about each foot.
- Colour: flat black 0xFF05070B (`BACK_INK`). Eyes and arms drawn by `turnEyes` / `armEyes`.
- Not mirrored as a rule. A shape flips only while turning (`tn < 0` in `couch`, line 2396).
- Fire: x 960, base y 1062. Logs 904 to 1016. Flames 112, 82, 52 px high (live), widths 38, 28, 18. Ground glow 560 by 220.
- By day they stand at x 500, 810, 1110, 1420, feet 1100, scale 1.7.

## 3. Can the family leave the ground? Mostly yes: READ FROM CODE
- The family are drawn in the big-sky pass. The stargazing layer (comet, names) is drawn after it, so it sits on top of them.
- `friend.plain` only changes their scale and cuts them off at zoom 1.299.
- The blur path (`famBlur`) is off (`FAMILY_SOFT = false`), so `couch()` draws them directly. It is cheap to call from the stargazing layer.
- To draw them after 1.299, call `couch()` there. Nothing blocks this.

## 4. Once per session: READ FROM CODE
- No session flag exists. `gazed` is per visit; it is cleared when stargazing ends (near line 3436).
- `cometSpeedInitialized` is set once per view object, not a true session flag.
- Simplest fix: `static boolean skyUnlocked` in `GridView`. It lasts as long as the app's process (cleared when the stick restarts or the system closes the app). Set it at the end of the first long version.

## 5. The crack: READ FROM CODE
- Made fresh each time. `Bonk.newCracks()` (near line 325) seeds from the uptime clock.
- It builds 14 rays of 7 to 10 jagged points each, reach 1500 to 2400 px, with 3 rings joining them. They are stored in arrays for that one show.
- Bolts could reuse the same generator, with a new seed per bolt.

## 6. Cost: NOT KNOWN
- Unmeasured. The stick's speed in stargazing has never been measured without the screen mirror, which costs about 1.5 of its 4 cores.
- With the mirror on, a busy shelf screen showed a middle frame time of 97 ms (about 10 a second). That is MEASURED, but not for this scene.
- Likely too heavy as described (380 discs, 35 strokes, 60 segments, at 25 a second). Do not build on it yet.
- The code chat will measure a mock of exactly that on the stick before anyone builds on it. No number is guessed.

## 7. Lotties: partly READ (from our motion notes; numbers only)
- Nothing in the code plays any part of the 55 s film on the way in. Which part to use is a design choice. NOT KNOWN as built.
- Leaving order, measured: circle, triangle, quarter-circle, square. About 45 frames apart at 24 a second (about 1.9 s). Each jump is 26 to 42 frames. That chain starts at frame 255 and ends at 432 (10.6 to 18 s).
- The four launching together is at frames 1284 to 1320 (about 1.4 s), with a spread of 6 frames (quarter-circle 1283, square 1286, triangle 1289, circle 1292). It is the closest thing to a shared leap, so yes, use it for the leap from the fire.
- Dip before every leap: 24 px over 10 frames. Eyes shut for the whole leap, open on landing. Shadow shrinks to nothing while airborne. Scale is uniform only.
- Landing spring, used everywhere: scale = 1 - A exp(-2t) sin(4 pi t) (2 Hz, decay 2 per second). A is 5.5 percent, circle 1.8 percent. Built on the stick (build 050), started 260 ms after the choice moves. MEASURED close to the formula.
- Hop eases: the three in `hop()` (line 2226).

## 8. Specs: done
Copied to `to-design-chat/`: `2026-12-21-spec-048-family-comet.md` and `2026-12-21-spec-049-star-console-plan.md`.

## 9. Two clean pictures: not done yet
Laurie is testing on the stick tonight and only one driver may use it at a time. The code chat will take the plates after he has finished.

## What may differ from your assumptions
- Design said the family sit at the campfire in the sky: yes, but only below sun 3.5 degrees (`fireK`); they hop out to the sides when the fire comes.
- The push has them drop below, not leap. The leap is new work.
