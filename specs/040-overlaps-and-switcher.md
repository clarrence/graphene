# 040: overlaps, a visible app switcher, clearer marks (14 Dec 2026, night)

(Not to be confused with `040-64-bit-and-drives.md`, written earlier the same day.)

## What and why

1. **Overlaps.** Laurie: "you will see some things overlapping each other. We might need to do a quick QA pass on anything like that."
   Text must never sit on text or on a drawing, and never closer than 48 px to a screen edge.
2. **A visible app switcher.** Laurie: "where's my app switcher?" Today the only way back into an app is hidden
   (hold OK on a person, spec 017). Make it visible, honest (each one says how long ago), and reachable with the remote.
3. **Small usability fixes.** The day line's "8" and "4" become "8am" and "4pm"; the bottom row's icons say what they are.

## Acceptance checks

- On the people screen and the shelves, with the sun, the moon, sunrise or sunset chosen, the words do not cross a cloud,
  the sun, the moon, the date, a person, a heading or the clock.
- The date clears the clouds.
- Choosing life, the toads or the music button: nothing is cut by the screen's edge; no pill covers another button.
- After an app has been opened, the people screen shows up to three chips, "back to <app> · <age>", newest first.
  Down from the people reaches them, Left and Right walk them, OK opens that app, Down goes on to life, toads, music,
  Up goes back. With no app remembered there are no chips and Down goes straight to life, as before.
- No new permission, no new internet request, no new motion. Nothing draws at rest that did not before.
- `tools/telly_test.sh`: 10 passed, 0 failed.

## Plan

- What the launcher can know: only its own launches (no usage-stats permission, by rule). It already kept two records:
  each person's last app with its time (persisted, spec 017) and the last four apps opened (session only, no times).
  The second gains a time and a person and is kept in the same small preferences file, written only at launch time.
  So the chips show apps opened **from gra-phene** only: an app reached any other way is not known, and the chips do not
  pretend it is.
- Kids first: with the grown-up code on (`Apps.LOCK`), a chip for an app a grown-up opened is not shown.
- The chips are three more places on the existing bottom-row cursor (`footAt` 3 to 5), so every rule that already quiets
  the people, the blink and the held OK while the bottom row is chosen applies to them unchanged.
- Words for the sun and moon go on the other side of the day line from the body they describe: below it by day (where
  sunrise and sunset already put theirs; the hour marks step aside while they show), above it when the body is under
  the line (the clouds step back to a faint trace while they show).

## Tasks

1. Spec (this file). Baseline pictures.
2. Overlaps: sky words, date, bottom row, the shelf's lower lines. Build, picture, telly test.
3. Switcher chips. Build, picture, telly test.
4. "8am"/"4pm" and bottom-row labels (done together with 2, since the labels are the fix for the clipped life pill).

## Overlaps found and fixed

Pictures from the virtual telly, in `/private/tmp/claude-501/s/069108886904/scratchpad/h1/` (scratch: copy out to keep).
"b-" before, "a-", "n-" (night, sky pretended 8 h ahead), "c-", "z-" after.

| # | Where | Overlap | Fix | Before / after |
|---|---|---|---|---|
| a | people, sun chosen | "Now · sun 15° up · your field…" over the clouds and nearly on the sun | sun and moon words now sit in the row under the day line (where sunrise and sunset put theirs); the "8am"/"4pm" hours step aside while they show; when the chosen ring, or the sun under the line at night, reaches that row, the words go beside it | b-sky / a-sky, n-people-now2, n-people-moon |
| a2 | big sky (OK on the sun) | same words over a cloud | same rule | b-skyok / a-skyok |
| a3 | shelf, sun or moon chosen | words over clouds; at night under the line they would land on the shelf's heading | same rule | a-shelf3-sky, n-shelf-now, n-shelf-moon |
| b | people | date descenders touch the tallest clouds | date baseline 332 → 312 | b-people / a-people |
| c | every screen, life chosen | life pill opened leftwards to x 16, past the edge | each button now carries its name beside it (task 3); chosen, the pill grows rightwards over its own name only. Life pill starts at x 90, its text at 146 | b-life / a-life, a-shelf3-life |
| c2 | bottom row, toads chosen | toads pill ran to x 328, over the music button (x 286–330) when music plays | same; music button moved to clear the toads' pill and its own glow rings (`musicDx` 280, 160 with no toad room) | f-strip (fake-music build, 260 then widened) |
| d1 | people, music playing | the guard that hides the sun line under a long now-playing line measured from the old place, 190 px short | `musicEnd()` measures where the words really end | not reproduced (no music on the telly) |
| d2 | bottom row | the music bars' redraw region was still the old place, so they may not have animated (guess: depends on whether dirty regions are honoured) | region follows the button | not seen |
| d3 | shelf, music playing | now-playing words could run to the screen's right, over the weather | cut to the room before the weather | not seen |
| d4 | shelf with three rows | "back to: …" sat 7 px into the ring of a chosen bottom tile; a message ("would not open") landed on the status row | both go to the middle of the status row, giving way to a long now-playing line | b-backto / c-shelf-backto, c-home |
| d5 | shelf with three rows | LISTEN / CONSOLES headings 5 px under the chosen ring above | headings after the first row drop 6 px when there are three rows | b-shelf3-row1 / c-bandcamp |
| – | checked, nothing found | empty shelf, Consoles screen, names under people, the "back" hints | – | z-empty, b-consoles, z-lifeopen |
| – | left as is | life view: its hint line sits over the blurred, veiled bottom row | not text on text (the row is a blur) | z-lifeopen |

## The switcher, as built

- People screen, between the names and the bottom row: up to three chips, "back to Bandcamp · just now". The age is
  since it was **opened from gra-phene**, not since it was last used (we cannot know that without a permission).
- Down from the people → first chip; Left/Right walk; Down → life; Up from the bottom row → first chip; Up → people.
  OK opens the app; Home from it comes back to the shelf of whoever opened it. No chips: Down goes to life, as before.
- Remembered across restarts (four entries, `carry` preferences, keys `r0`..`r3`); a package that no longer opens is
  dropped from the chips when the people screen is laid out.
- Pictures: c-chips2, c-down, c-walk-strip, c-afterok, c-afterok-people.
- `tools/telly_test.sh`: unchanged; 10 passed, 0 failed (`telly1.txt`).
