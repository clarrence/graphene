# gra-phene: constitution

Scope comes first: lightweight, Stremio, Moonlight. See `SCOPE.md`.

The rules every change is checked against. Short on purpose.

1. **The work is done elsewhere.** Anything that can be computed on the Mac at build time is. The stick copies pixels and draws flat shapes.
2. **At rest, zero frames.** Nothing draws unless a key was pressed or a timed gesture is running. No idle loops. One exception (Laurie, 4 Dec 2026): one drawing a minute while on screen, for the clock.
3. **Framework only.** Plain Java, one Activity, one View. No libraries, no Kotlin, no Compose, no AndroidX, no WebView.
4. **No allocation while drawing.** Every Paint, Rect and string is made once, before the first frame.
5. **Measured, not claimed.** Each build records RAM (`dumpsys meminfo`), frame times (`dumpsys gfxinfo`) and temperature (`dumpsys thermalservice`) on the real stick. A number that was not measured is labelled as a guess.
6. **Reversible.** It never claims Home until Laurie says so. Uninstalling it leaves the stick as it was.
7. **Honest.** No fake live states. If an app is missing, the screen says so.
8. **Cute, and light as hell.** A cute couch launcher. No motion in the wireframe, with one exception Laurie asked for: the eyes on the focused tile, which blink once in five drawings (24 a second, as her animations do) and then stop. The TTGI animations inform our choices (rigid shapes, eyes that act, long stillness) but are not built in, and their exact frame counts are not law: the Lotties had baked expressions (Laurie, 3 Dec 2026). **Widened by Laurie, 4 Dec 2026 (`008-alive.md`):** moments, sound, the controller's stick and the weather may move, each started by a person and ending in stillness; and one drawing a minute keeps the clock true.

Budgets, reset 3 Dec 2026 after measuring on the stick:

| Thing | Limit | Measured on the stick | Note |
|---|---|---|---|
| APK | under 64 KB = 65,536 bytes (Laurie, 13 Dec 2026: "Okay, 64 kilobytes is fine for now"; was 42 KB from 6 Dec, 19.75 KB from 3 Dec) | 19,756 bytes on the stick, 12 Dec 2026 (13,107 on 3 Dec) | signed by our own `app/sign_v2.py`, which leaves out 3,515 bytes of page padding that Google's signing tool adds. The old "4 KB steps" were that padding and are gone: a feature now costs what it weighs. Google's verifier checks every build |
| RAM on screen (PSS) | under 24 MB | 20.3 to 23.6 MB | drawing with the processor only. The graphics-chip build read 31.3 to 40.6 MB |
| RAM that is ours alone (USS) | under 16 MB | 10.5 to 13.6 MB | the graphics-chip build read 25 to 33 MB |
| RAM in background | under 10 MB | 4.6 to 8.1 MB | |
| Time to draw one frame | under 16.7 ms | 4 ms (first frame 13.6 ms) | from the app's own meter |
| Frames at rest | 0 | 0 | |
| CPU at rest | 0% | 0% | |
| CPU temperature at rest | below the stock home's | see `thermal-2026-12-03.log` | one run, not a law |

For scale, the stock home read 135.6 MB PSS and 103 MB USS at the same moment.
RAM readings move by several MB between samples; these are ranges from a handful of readings on one evening.
The old "under 25 MB" was a guess made before anything was measured. A whole PlayStation 2 had 32 MB.

9. **Draw with the graphics chip** (changed 15 Dec 2026; until then the processor only, and the RAM rows above are from then). Laurie: the light moved "a little bit jerkily". Measured on the stick with the same keys: processor 42 to 77 ms a picture, about 7 a second; graphics chip 4 ms, about 49 a second, no late frames while the sky glides. It costs memory: 64 to 90 MB on screen, against 38 to 47 MB that morning. `SOFT=1 ./build.sh` builds the old way. At rest it still draws only with the minute.
   What this rule said before: **Draw with the processor, not the graphics chip.** One frame per key press is cheap enough to draw in software (4 ms), and it saves the 9 MB graphics buffer and about 7 MB of the drawing engine. `HARD=1 ./build.sh` builds the other kind for comparison.
