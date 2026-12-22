# Sixteen scenarios on virtual tellies, judged by Qwen (21 Dec 2026, 23:05 to 23:40)

Build: the committed tree at `106e0db` (1,442,625 bytes), built from a clean copy. Tools: `tools/fleet/run.py` (keys, screenshots, logs) and `tools/fleet/judge.py` (Qwen).

## How it ran
- Four read-only virtual tellies on the Mac at a time (ports 5600 to 5606), four rounds. Not on the Shard: it takes model requests only, no login.
- A first try with eight at once was thrown away: the tellies starved and showed system "not responding" boxes.
- Judges, both on the Shard: `qwen3-vl:8b` read all 105 screenshots; `qwen3.5:9b` summed up each scenario. No other model judged.
- The tellies are phone pictures of Android 15 at 1920 x 1080 with a gesture bar on the bottom edge. They are 64-bit and draw without a graphics chip, so frame times here (100 to 300 ms) say nothing about the stick.

## Results
| # | Scenario | Crashes | Run valid | Qwen flagged |
|---|---|---|---|---|
| 01 | home at rest | 0 | yes | 0 of 2 |
| 02 | moving between the four | 0 | yes | 0 of 12 |
| 03 to 06 | each person's shelf | 0 | yes | 1 of 28 (false alarm) |
| 07 | big sky, later and back | 0 | yes | 0 of 5 |
| 08 | entering stargazing | 0 | yes | 3 of 7 |
| 09 | four named stars by voice word | 0 | yes | 0 of 8 |
| 10 | flying by hand, pace strip | 0 | yes | 0 of 6 |
| 11 | the Earth and back | 0 | yes | 1 of 4 |
| 12 | friend door and the world | 0 | yes | 1 of 7 |
| 13 | Sam, retro games, PlayStation | 0 | yes | 1 of 7 |
| 14 | every console card | 0 | yes | 0 of 10 |
| 15 | 220 random keys | 0 | yes | 0 of 2 |
| 16 | seven spoken phrases at home | 0 | yes | 0 of 7 |

## Faults found (each checked by eye by the code chat unless marked)
1. **The launcher keeps drawing at rest.** In the last 10 seconds of every scenario it drew 76 to 197 times, including the home screen with nothing pressed (76). Same fault as seen on the stick. Cause not found.
2. **"3pm" is cut to "3p" at the right edge** of the big sky's time line. Found by Qwen, confirmed by eye.
3. **Sirius's card:** the pointer line and the comet sit on the first letters of "in the Great Dog". Found by eye; Qwen missed it.
4. **"It would not open."** shows bottom left after OK on a console that is not set up (N64). The words are honest but say nothing about why; and the bottom line sits on the screen edge. On the telly check whether it is cut.
5. **"Adhara: a star in the night sky"** is a filler line (no real fact for that star). Found by eye.
6. Qwen's three "cut off" flags in scenario 08 are the same time-line edge as fault 2, not new faults.

## What worked
- Names: the newest star has its big name and lines, older ones keep a smaller name, and Pollux's went after three more stars (Betelgeuse, Sirius, Capella). Seen in stills.
- 220 random keys: no crash, and four Backs brought it home.
- Spoken phrases at home ("moon", "saturn", "play music", nonsense) changed nothing on screen and broke nothing. Not checked: whether any should do something there.

## Limits
- Qwen's vision model reads words well but missed the one overlap a person would see, and its text summaries are bland ("no real faults"). Use it to find blank screens, system boxes and cut words; not to judge look.
- Stills only. No motion, sound, speed, memory or heat was judged.
- Empty shelves: the tellies have no games or apps, so real covers, the Crash fan and the fetch queue were not exercised.
- Contact sheet of the six stills checked by eye: `contact-sheet-checked-by-eye.jpg`. Per-scenario data: `*/judged.json`.
