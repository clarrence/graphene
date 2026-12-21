# 002: Microjoys batch 1, the brief (step 1.1)

*Project Management, 3 Dec 2026. Follows `FLEET.md`. Status: brief written, storyboard not yet approved by Laurie.*

## What we are making

Five small motions on the gra-phene first screen. Each starts on a key press, runs under one second, and ends with the screen drawing nothing.

| # | Name | Trigger | One line |
|---|---|---|---|
| 1 | Ring glide | Left, right, up, down onto another tile | The focus ring travels to the next tile instead of jumping |
| 2 | Tile blink | Ring arrives on a tile | Two eyes on the focused tile shut and open once |
| 3 | OK hop | OK on a tile | The tile lifts, hangs, lands, then the app opens |
| 4 | Edge nudge | Direction key with no tile that way | The ring leans at the wall and settles back |
| 5 | Star rhythm | Fast key presses, at night | More stars light the faster you press |

## Rules every microjoy must pass

1. **Zero frames at rest.** Measured: 20 s untouched, `dumpsys gfxinfo` frame count does not rise.
2. **Ends by itself** within 1,000 ms of the key press.
3. **No allocation while drawing.** No `new` inside `onDraw` or the animation step.
4. **Shapes never squash or stretch** (handover section 1b, rule 1). Position moves; eyes and shadow act.
5. **Timings come from section 1b**, not from taste: blink 208 ms; body curve `cubic-bezier(0.7, 0, 0.3, 1)`; ring move `clamp(9 x sqrt(px), 140, 417)` ms; hang at the top of a hop.
6. **A new key press interrupts cleanly.** No queue of motions building up behind fast presses.
7. **No library, no image file.** Drawn with the shapes Canvas already has.
8. **OK must still open the app** even if the motion is cut short. The hop delays the launch by at most 420 ms.

## Budget for the batch

| Thing | Limit | Today |
|---|---|---|
| APK size | under 100 KB | 20.9 KB |
| RAM on screen (PSS) | under 25 MB | not yet measured on the stick |
| RAM in background | n/a | 8.1 MB, measured 3 Dec with the stick asleep |
| Frames at rest | 0 | 0 on the virtual telly; not yet measured on the stick |
| Frame time while moving | under 16.7 ms for 90% of frames | not yet measured |

## Who does what

| Step | Who |
|---|---|
| Storyboard draft | The Shard (`gpt-oss:20b`), from this brief |
| Storyboard check (1.2, 1.3) | One small Claude checker, against the tokens and section 1b |
| **Storyboard RELEASE** | Laurie approves or amends |
| Numbers for shapes and timings (1.4 to 1.7) | Claude builder, checked by the checker |
| Build (1.8) | Claude builder |
| Build QA (1.9 to 1.11) | Virtual telly first, then the real stick |
| **Build RELEASE** | Laurie, on the sofa with the remote |

## Not in this batch

Sound, the day theme, sensors, kids mode, and anything that moves while nobody is pressing a key.
