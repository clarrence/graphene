# 045: the sky you can step through, YouTube carries on, Consoles, and where kids mode stands (14 Dec 2026, evening)

**State: on the stick, 147,131 bytes. Not committed. Virtual telly test walk: 10 passed, 0 failed.**
Pictures: `design/shots-2026-12-13/v58-youtube-carries-on.png`, `v59-consoles-ring-controller.png`.

## Built
- **Weather awareness.** The same Open-Meteo question now also brings gusts, the weather code, visibility, and
  cloud, rain and code for each hour of today (24 back, 24 on). No new address. Footer: "12°  overcast  14 km/h".
- **Hour pips.** 25 marks under the day line. On the sky, Left and Right step through the hours, sunrise, sunset
  and now. The whole sky takes that hour's colours (from her 13 field captures, exaggerated) and that hour's
  cloud and rain; a pill says "11am · sun 14° up · earlier: overcast" (or "forecast:").
- **Glass people** while on the sky, lit from where the seen sun is.
- **Time to "now" morph.** 1.5 s: the figures melt, a ring of sky colours opens, "now" wells up, then a glint.
  Measured on the stick: about 20 drawings a second in the morph (rough; adb adds delay).
- **YouTube carries on after Home.** Two parts, both needed:
  1. YouTube's own setting (General, Background playback) changed from "Disabled" to "Only audio (by pressing
     HOME)". Undo: same menu, "Disabled".
  2. `Music.KEEP_ON`: a shelf player that paused within 3 s of a Home press is told to play again, once, 0.9 s
     later. A pause the person made is left alone. Set `KEEP_ON = false` to switch it off.
  Measured on the stick, two runs: playing 7 s after Home, sound track "started". It is sound only, no picture.
  **Found on the way:** gra-phene was never hearing players change while away (the player objects were not held,
  so Android cleared them). Fixed (`Music.held`). This also makes the "stopped 3 min" memory work as written.
  **Not tested:** films (Stremio), NTS and Bandcamp with KEEP_ON; a pause made less than 3 s before Home would be
  undone.
- **Consoles.** Moving to a machine now opens a ring of the machines' colours behind its card, once (620 ms). A
  line at the bottom right says which controller is connected, or "No controller connected: games need one".
  It asks the stick only, on opening and on each key. Virtual telly: 0 drawings in 5 s at rest. On the stick the
  screen was not opened (no controller was connected to check the name line).
  **Not done, needs her yes:** installing RetroArch (175 MB, on the shelf; the stick has 2.5 GB free).

## Kids mode and profiles: where it stands (read from the code by a helper; the lines marked * I checked myself)
- Today nothing separates a child from a grown-up: `Apps.LOCK = false`* and the stick's own PIN is off.
- Children's shelves are empty. Grown-up tiles show only on grown-up shelves.
- With LOCK on, the code is asked at: OK on a grown-up*, Channel keys*, held OK*, back-to chips*.
- Holes with LOCK on:
  1. Home came back to the last grown-up's shelf with no code. **Fixed here*** (no change while LOCK is off).
  2. The footer's play button and the remote's media keys work for anyone on the people screen.
  3. Three Home presses reach the stock home, which has no kids' side.
  4. Unknown: what the life view and lists show a child; what the remote's mic button opens.
- With LOCK off, back-to chips show for everyone.
- Not built: kids' tile colours (`Theme.tileWarm` exists, unused); children's shelves chosen with them.

## Hers to decide
1. LOCK back on, the stick's PIN back on, or both, before children use it.
2. May a child pause or play what a grown-up left playing? (Now: yes.)
3. What goes on Dillian's and Leilani's shelves.
4. RetroArch on the stick: yes or no.

## Added 18:55: picture in picture (Laurie: "picture in picture youtube stretch goal as well")
- The stick allows it (`android.software.picture_in_picture`). YouTube's Background playback is now
  **"Picture in picture (by pressing HOME)"**. Undo: same menu, "Only audio (by pressing HOME)" or "Disabled".
- Measured on the stick, one run: after Home the video plays in a small picture, top right, over gra-phene.
  Picture: `design/shots-2026-12-13/v60-youtube-picture-in-picture.png`.
- The small picture sits where the stick puts it (an app cannot move another app's picture). **It covers the clock.**
- No gra-phene code was needed for this; `Music.KEEP_ON` still fires and does no harm.

## Added 19:05 (Laurie: "okay move it", "move the semours manual line to the life section")
- **Shelf clock steps aside:** when YouTube has a player open (playing or paused), the shelf clock is drawn top left.
  It is a guess from what is playing: an app cannot ask where another app's picture is. Picture: `v61-clock-steps-aside.png`.
- **Almanac line** left the people screen and is in life, under the day's lore, on today only, two rows at most.
  Picture: `v61-almanac-line-in-life.png`.
- On the stick: 147,106 bytes. Virtual telly walk 10 of 10 on the build one edit earlier (the last edit only
  dropped "playing" from the clock rule).
- **Seen, not fixed:** the small picture covers the top right of life (the date and lore) and of Óró.
- Kids mode theory: `specs/046-kids-mode-blocks-theory.md`. Óró stick run: `003-Oro/shots/STICK_RUN_2026-12-14-evening.md`.
