# 006: Feedback moments and a classic login screen

*3 Dec 2026, late. Status: **storyboard approved by Laurie** ("okay yes", with the shapes below). **Built 3 Dec 2026, night, on branch `login-and-moments`; measured on the emulator only, not yet on the stick.***

## Built: what was measured (emulator, 3 Dec 2026, night)

Frames are drawings counted by the launcher's own meter (`dumpsys activity tv.graphene`); each count includes the one drawing for the key press. High confidence for the emulator; the stick is not measured.

| Moment | Frames | Spec guess |
|---|---|---|
| At rest, any screen | 0 | 0 |
| Focus lands (blink) | 6 | 5 |
| Back with nothing behind (lean 12 px, eyes dart) | 6 | 5 |
| A person goes in (hop, hang held as one drawing) | 12 | about 20 |
| Wrong code 1 (blink) | 7 | 5 |
| Wrong code 2 (squint; the couch wakes and turns) | 18 | about 17 |
| Wrong code 3 (eyes shut 1.9 s held as one drawing, then the hop) | 15 | about 60 |
| Lockdown, all 30 s, including the wake-up blink | about 95 | about 50 |
| Code prompt left 30 s (slow squint shut, then back to start) | 17 | 16 |
| Opened again / Home (blink) | 6 | 5 |

APK: 13,107 bytes before; 14,032 with the login screen; 15,739 with every moment; 16,386 with the tile marks. Budget 20,224 (19.75 KB), so 3,838 left.

Decisions the code instance made, for Laurie to overrule:
- **Section 1 (locked button) has almost nowhere to happen.** Children never see a grown-up tile, and with a code set a grown-up gets the code slots. It is wired to the one case left: a grown-up picked when no code is set. Say if it should go somewhere else.
- The hop is used for **everyone** who goes in (children, grown-ups with `LOCK` off, and a grown-up after the right code), not only children.
- Wrong-code counting survives Back, so Back cannot dodge the lockdown. It resets on the right code and after the 30 s.
- In the lockdown only Back works on the remote (Home always works). The lockdown also survives leaving the launcher: it runs on the clock, not on frames.
- The eye turn ("look") is 10 px. 6 px was too small to read from the sofa.
- The lockdown costs about 95 drawings, not 50: closing four people's eyes one after another is 34 drawings at 24 a second.
- `YOUNGEST = 0` (Dillian) is a guess for whose eye peeks in the lockdown.
- The login screen has no stars and no sky strip, as in the mock-up.
- Easing is a real cubic-bezier (`bez()` in `GridView`), so `(0.7, 0, 0.3, 1)` and the dart `(0.7, 0, 0.3, 0.3)` are the measured curves, not look-alikes.

Tile marks (CLAUDE.md amendment 33) are built as pixel art from rows of bits, no image file: clapperboard and download arrow at 4 px a dot; WASD keys at 3 px a dot (9 x 9 keys, 27 px, with a dot of air round each letter).

Every gesture is **remade** from the numbers measured in her five TTGI Lotties (design handover, section 1b). No Lottie file, player or baked expression goes on the stick (Laurie: "always remake!"). The TTGI cast is private inspiration for this stick only (CLAUDE.md, amendment 15).

House rules, all from her files: shapes never squash; eyes act first; one mover at a time, the others watch; long stillness; after the moment, zero frames.

Shared numbers: blink 208 ms (5 frames). Eye look 417 ms on `cubic-bezier(0.7, 0, 0.3, 1)`. Eye dart on `(0.7, 0, 0.3, 0.3)`. Squint 9 to 16 frames (375 to 667 ms). Crouch 0.1 to 0.25 of the body's height, by moving down.

## 1. Someone pressed a locked button

**Source: C, "Two on the sofa".** The grey shapes try the slot one at a time, and none fit. The two on the sofa watch.

1. 0 ms. The tile's eyes shut to dashes (anticipation, as before every jump in her files).
2. 0 to 167 ms. The tile crouches 18 px (a tenth of its height). It does not squash; it moves down.
3. 167 to 375 ms. It rises back, **without taking off**. A practice bounce that thinks better of it (B: the circle's 0.8 practice bounce, cut short).
4. 375 ms. Eyes open, already looking **at you** (a dart: straight down-centre, towards the sofa).
5. Line under the tile: "Locked. Ask a grown-up."

- **Length:** 375 ms, then still. **Feeling:** "nope, not for me", without a buzzer.

## 2. Wrong code, first try

**Source: E, "The mark".** The logo that only blinks and reads its own name.

1. The four code dots empty (no motion).
2. The grown-up's tile blinks once, 208 ms. Nothing else moves.
3. Line: "Not quite."

- **Length:** 208 ms. The smallest possible "hm".

## 3. Wrong code, second try

**Source: C step 5, and rule 11: when one acts, the others watch.**

1. The grown-up's tile does a long squint: 16 frames, 667 ms.
2. During it, every other person on the screen turns their eyes **towards it**, one after another, 100 ms apart (darts, 417 ms each).
3. Line: "Still not it."

- **Length:** about 700 ms. **Feeling:** the whole couch turns to look.

## 4. Wrong code, third try

**Source: A, "The triangle takes the stairs", step 5:** eyes shut for 45 frames before a big effort.

1. Eyes shut, held 45 frames (1,875 ms). The others keep looking at it.
2. A small hop: 0.36 of a body (C: the orange circle's bounce), fast off the ground, a hang of 8 frames, a fast landing. The shadow shrinks under it.
3. Eyes open, looking down at the dots.
4. Line: "One more try, then a rest."

- **Length:** about 2.6 s. **Feeling:** it is really trying to remember.

## 5. LOCKDOWN (fake)

It is a 30-second pause, nothing more. The real lock is still the stick's PIN.

**Source: A's joke (all that effort, back where it began), and the cast's own rule: closed eyes mean asleep.**

1. One at a time, right to left, each person's eyes close: a slow 16-frame squint into shut. 250 ms apart. One mover at a time.
2. The screen dims one step (one colour change, no fade).
3. Line: "Couch closed for 30 s." It counts down once a second (30 redraws in all).
4. At 12 s, **one** eye on one tile (the youngest's) opens, looks left and right, and shuts again. 600 ms. The only joke.
5. At 30 s, all eyes open together, one blink, the line clears. Codes work again.

- During the 30 s, code presses do nothing. Back and Home still work.
- **Cost:** about 50 frames in 30 s. Then zero.

## 6. More small moments from the same gestures

| Moment | Gesture | Source | Frames |
|---|---|---|---|
| An app would not open | Eyes look down at the line "would not open", hold 1 s, back up | E: the logo reads its own name | about 25 |
| Back on a screen with nothing behind | Ring leans 12 px at the wall, eyes dart the same way | 002 storyboard, edge nudge | 5 |
| Home brings you back | The focused tile blinks once | E | 5 |
| A grown-up's shelf locks itself (5 min idle) | Eyes close in a slow squint, the shelf turns to the people screen | Cast rule: closed = asleep | 16 |
| A child picks their own name | The small hop: 0.36 body, hang 8 frames | C: the orange circle | about 20 |
| Weather comes back after being offline | The sun or moon is redrawn once; nothing moves | Rule 12: most of the time, nothing moves | 1 |

**Cost guess (not measured):** each moment is a few numbers and a timer inside `GridView`. No image, no new class. Perhaps 100 to 300 bytes each. Budget left: about 7 KB.

## 7. A classic login screen

Mock-up: `design/login-proposal-2026-12-03.png`.

The "who's on the couch" screen becomes a proper login, laid out like the old computer ones: everything in one centred column.

1. **Top centre:** a big clock, the date under it. The time is the first thing a classic login gives you.
2. **Middle:** one shape per person, in a row, names under them. Each person **is** a cast shape. **Laurie's pick, 3 Dec 2026: Dillian the triangle, Leilani the circle, Sam the square, Uncle Lol the quarter-circle.** The focused one is awake; the others' eyes are shut.
3. **Under the chosen grown-up:** the code as four pale outline slots, like the outlines in B. Each press fills one. A wrong code is moments 2 to 5 above.
4. **Bottom left:** the gra-phene wordmark, small. **Bottom right:** the weather and its age, honest as now.
5. Children still go straight in. With `Apps.LOCK` off, grown-ups do too.

Why it fits: a login screen is the one place that is allowed to be still and wait. It is the brand's rest state made into a screen.
