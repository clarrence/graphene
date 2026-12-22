# Releases

One entry per build that reached the stick. Newest first. Every line is measured unless marked otherwise.
Undo any release: `adb -s 192.168.0.182:5555 install -r <previous apk>`; the previous APK is the tag named in the entry before it (`git checkout <tag> -- app && app/build.sh`).

## V.002, 22 Dec 2026, 06:43: the leap, the beads, the cloud

On the stick (1,450,817 bytes, `v002.apk` on OWC, fingerprint `40b58c0ec0b03c5b`, commit `b70c0cc`). Undo: install `stick-rollback-2026-12-22-c6b.apk`.

Built from committed code with all candidate switches on. Preceded by six QA candidates (c1–c6b) over the night of 21–22 Dec; c5 filmed on the stick, c6b soak-tested (19 voice words, 0 crashes, 0 ANRs).

- **The leap:** all four launch from the fire together, design's eight poses on quadratic lanes, 24 px dip, lean up to 7° (circle none), shut eyes while 40+ px. Push waits for the last one to lift.
- **Beads on the comet:** four people ride the comet's tail as coloured beads, each at their own depth. Beads hide behind the star name cards (reads the real title box, not a fixed width).
- **Scouts:** one shape flies ahead to the target star on "friend".
- **Cloud layer:** real cloud cover from Open-Meteo drifts across the sky, slid by the wind at cloud height. Three layers (high/mid/low), baked once on the weather thread. 0 drawings at rest.
- **Cards avoid each other:** overlapping star name cards step aside.
- **Ice unlock (OFF):** nine spokes from real stars, cross cracks, late cracks, figures as boldest lines, red/blue fringe. Switch off, waiting for design's six-frame build table.
- **One-name system (OFF):** brief world names (SkyNames.BRIEF), one line under the rule. Switch off, waiting for Laurie to see it.
- **Bead hide fix:** the rule now reads the card's real title box, not a 60 px assumption.
- Stargazing frame time: 53 ms median on the stick (GPU-bound, not any single feature). Soak: memory 22.9 MB native, CPU 52°C.

## 021, 17 Dec 2026, about 20:50: the whole screen cracks

On the stick (342,412 bytes, `gra-phene-021-2026-12-17.apk` on OWC). The bonk's crack covers the whole telly, over everything. The Lottie skeleton of the show for Laurie: `design/motion-sheets/bonk-skeleton-2026-12-17.json`. Not committed.

## 020, 17 Dec 2026, about 20:32: the bonk

On the stick (342,149 bytes, `gra-phene-020-2026-12-17.apk` on OWC). Undo: install 019 and restore the Home helper. Not committed. Opening an app is now the long show from spec 054: rainbow road rush, the screen cracks and hangs, the toad room's family flood it at 8 frames a second, pop up in the tile, grandad bonks it, silver lines, two doors, the app. OK again skips to the bonk. `Magic.BONK = false` brings back 018's opening. Stick: median 18 ms, 95 % 32 ms.

## 019, 17 Dec 2026, about 19:40: each turns round in their own way

On the stick since about 19:40 (337,506 bytes). The build saved as `gra-phene-019-2026-12-17.apk` (OWC) also lifts Dillian in the sky view (x 300, foot 1086); that lift is on the virtual telly only. Undo: install `gra-phene-018-2026-12-17.apk`, then put the Home helper back (`settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService`, `accessibility_enabled 1`). Not committed.

- **No more card turn.** Her films never squeeze a shape's width (read from her Lotties tonight), and the card turn did. Now (`turnPose`, `design/MOTION_SYSTEM.md`): the triangle shuts its eyes, dips, hops and tumbles, a hard cut at the top shows its back sitting on its side, and it lands with her ring; the square's eyes slide off his side and he walks the box round on two corners; the quarter-circle's eyes step out over his curve in three, then one small hop round. The circle as 018.
- **Slower, one after another:** 750 ms between people turning round (was 190), 150 ms turning back. Changing your mind half way sends each back to the nearer rest in 350 ms.
- **The family from behind** is bigger and uneven: each at their own depth and size (1.22 to 1.95), the near ones cut by the screen's foot, nobody over the words.
- **The lens light** shows only while the view itself travels (opening and closing the sky view), riding the camera's move; no longer on Up.
- Measured on the stick: turn plus dust, median 27 ms a frame (95 %: 36); dust alone 22 ms; at rest 18 drawings in 10 s (blinks). After every key press the dust drifts at full speed for 45 s and settles over 30 s (that is 018's design, not new): about 75 s of drawing per press. Worth a look for cold chips.
- Virtual telly: turn and turn back filmed at midday and at night; no crashes on either.

## 017 and 018, 17 Dec 2026, about 15:55 and 16:15: they turn to look at the sky

018 is on the stick: 333,952 bytes, `gra-phene-018-2026-12-17.apk` (OWC). 017 is saved beside it. Not committed.

- **Up turns everyone round**, the chosen one first. Flat shapes turn like a card and end as their own mirror image (black, no eyes). Going in, the same four walk forward and stand either side of the words. The separate drawings of backs are gone.
- **The circle never turns its body** (018). Its eyes go round it, remade from Laurie's films: an arm 1.86 radii long hung above the middle, hidden by the body's edge; 15 degrees the wrong way in 417 ms, out in 625, in again from the other side (`armMove`, `armEyes`). The other three stay as they are until Laurie animates new moves.
- **Bokeh**: the many are gone (018: "horrendous"). One soft light crosses the view for 2.8 s on Up and on opening the sky (`Motes.lens`), added to the picture, not laid over it. Orbs stay.
- **Dust in front of people, tiles and words** (`Motes.front`), also on the shelves. Motes are mostly dull and flare when they face the light or cross a shaft (`glint`). They drift with no wind; 45 s at full, 30 s to settle.
- **Milky Way at the screen's own size** (`Galaxy.java`, 1820 x 1820, one byte a point, about 3.3 MB), with dust lanes, thousands of faint stars, Andromeda and the Pleiades.
- **Faults found and fixed:** the sky's 1.5 s swell had been jumping to its end, in and out (`skyWatch`); shadows ran one picture behind moving bodies; "Sun up in 16 hours" showed for about 7 minutes before sunset.

Measured on the stick, the same tour each time (016, then 018). Middle gap between pictures: along the people 17 and 17 ms; turning 21 and 20; opening the sky 18 and 24; sitting in the sky 35 and 17; a step at night 33 and 19; a step on a shelf 50 and 24 (016 drew only a few there). Memory straight after the tour 161 and 170 MB; 017 settled to 92 MB later. At rest 18 drawings in 20 s, on the people screen and turned round. No gra-phene crashes. 017 was read by a second reader; the changes in 018 were not. Life is unchanged (picture compared with 016). Not judged yet: how it looks from the sofa.

## 016, 17 Dec 2026, 15:05: the sky view, shafts of light, the marks

On the stick. 328,514 bytes (rebuilt at 15:08: "Sun down in 1 hours" now says "1 hour", found by the QA walk; the same slip in the river's spill age was fixed in `Weather.java` by that session). Saved as `gra-phene-016-2026-12-17.apk` (OWC). From Laurie's spoken notes and "motes too stationary", "bokehs need work", "go MILKY WAY".

- **One moon, one sun.** The people screen and the sky view draw the same ones (`moonUp`, `sunDraw`). The moon holds its place across the screen, goes down behind the horizon instead of fading, warms when low, is smaller (27 px across, was 34) and has its seas (`Moon.real`). Life's moons are made by other code; old and new pictures of Life's large moon match.
- **The sky view** keeps the mist, shafts, dust and lens light. Closing takes 2.1 s (was 1.25). Reopened halfway, it goes on from where it is.
- **The family**: all four in view, popping up one by one 210 ms apart, swaying with the wind and with each step through the hours. Nothing is drawn on them; the glow is behind.
- **The Milky Way** (`Galaxy.java`), from the galaxy's real place on the sky. Only in real dark, dimmed by a bright moon, cut off by the horizon.
- **Dust** (`Motes.java`): light comes down in slow-swinging shafts and the dust shows as it crosses one. Quicker drift, 20 s to settle. Bokeh: even discs with a bright rim, gold, rose and sea-green, many sizes.
- **Tiles**: the sign alone; the name comes with the choice. "Uncle Lol" in the heading is now only the small character. NTS, Bandcamp and Pocket Casts redrawn from their own outlines (`Marks.java`): private telly only, the marks belong to their makers. Oro: a singer with a hand cupped to the ear, eyes shut until chosen.

Measured on the stick: moving along the people, processor 3 to 4 ms a picture and a picture every 17 ms; sky view opening a picture every 20 ms, closing 19, stepping at night 34; at rest 20 drawings in 20 s; 86 MB; no gra-phene crashes. Reviewed by a second reader: four faults fixed. Not judged yet: how it looks from the sofa.

## 015 (17 Dec 2026, about 14:22; on the stick; not committed)

From Laurie's spoken notes that afternoon.

- **Air on the people screen** (`Motes.java`): dust in three depths, mist near the light, five faint lens discs. Stirred by a key, still after about 10 s.
- **Tiles in the light:** icon colours are no longer dimmed. The panel reacts instead: a band of window light by day, a pool of the icon's own colour at night.
- **The shelf makes room for a small picture** (`reshelve`, `budge`): Films & TV, YouTube and PC games stay on the top line and the rest move down. A tile that stays on its line slides; one that changes line fades out and in. About 1.1 s. Checked on the stick with a real small picture (YouTube, at 1424,54 to 1808,270). `TELL --ei pip 1` pretends there is one.
- **The moment before an app opens** (`Magic.java`, `Magic.ON`): sunrise, then stars, dust and beams round the chosen tile, the icon hops, and a 95/95 zoom is cut at its middle, 800 ms after the press. The app is asked for early by the time it took before (prefs "lag"). Back calls it off. Only app tiles have it, not the game shelves.
  - The app took over at 756 to 851 ms in four unfilmed or lightly filmed launches, and at 1135 ms in one that was being filmed (Films & TV). This is when Android hands over the screen; the app's own first picture may come later.
  - First version: 37 to 59 ms a picture on the chip, about 20 a second. Sunrise, night and glow are now mixed into one 128 x 72 picture that is stretched once: about 50 a second while the shelf fades, about 60 after. The first picture of the first launch took 44 ms.
- **Independent review** (a second agent, read only) found one crash and six smaller faults. Fixed: shelf change during a glide (crash), keys left dead if the shelf locked mid-moment, Back and volume during it, focus on the wrong tile after the picture closed, a small picture lower down, repeated names, the zoom's middle on a shrunken shelf. The crash case was replayed on the virtual telly: none.
- People screen on the stick, 014 then this work: processor 17 to 18 ms a picture both times; at rest 24 then 18 drawings in 20 s.
- Not our fault, seen once: BozosCorp's video app crashed about eleven times in a minute around 14:24, then stopped.
- Test walk 6 of 10: the three old limits, and "at rest again", because the dust is still settling when it counts.
- Size 323,096 bytes. Saved as `/Volumes/OWC-SSD/claude dumping/gra-phene-015-2026-12-17.apk`.

## 014 (17 Dec 2026, about 12:46; on the stick; not committed)

- **Every game on the stick has its box** (54 Jaguar, 1 PlayStation). The 14 missing Jaguar covers came from the libretro-thumbnails library on GitHub, where they had slightly different names. Crash had a cover all along; its name did not match the game's.
- **Looser matching** (`Covers.find`): brackets, capitals, punctuation and a last "1" no longer matter.
- **Box shelves for Arcade, 8-bit, 16-bit and Handheld**, as soon as a game is in the machine's folder; with none, the card opens RetroArch as before. Tried on the stick with two empty pretend cartridges (removed since): the shelf shows. No real game has been launched from these four.
- **A shelf opens on the game last played from it.** Built; not checked on screen.
- **`tools/get_covers.py`** finds missing covers and puts them on the stick. Its check for what is missing has been run; its fetching has not, because nothing is missing.
- Crash launched on the stick to its opening titles, and Home came back.
- **Leaving the big sky is not smoother.** Over the move itself: 46 to 48 pictures a second, 15 to 17 of about 60 late, worst 33 ms. Drawing the two sliding halves less often, and mixing the clouds less often, made no measurable difference; the second was undone.
- Test walk on the virtual telly 7 of 10, the same three old limits. No crashes in the stick's log.
- Size 313,152 bytes. Saved as `/Volumes/OWC-SSD/claude dumping/gra-phene-014-2026-12-17.apk`.

## 013 (17 Dec 2026, 12:24; on the stick; not committed)

- **The gate** (Laurie: "when ORO is open, any other microphone intercept should be ... closed"). While Óró is on the screen gra-phene's ear stays shut and draws no strip; the press is passed to Óró (`tv.oro.SING`). The flicker was both apps opening the one microphone. Checked on the stick by writing the button's log line: Óró alone recorded. A real held button has not been tried since.
- **Shadows** grow out of every corner. They used to begin at nothing exactly where they touched the body, so a light gap opened there. Checked at five times of day on the virtual telly.
- **Pocket Casts** 8.26 (from the apk shelf, signed by Shifty Jelly, has its own telly screen) is on the stick and on Uncle Lol's shelf, with a microphone mark. Undo: `adb uninstall au.com.shiftyjelly.pocketcasts` and drop its line in `Apps.TILES`.
- Size 312,406 bytes. Saved as `/Volumes/OWC-SSD/claude dumping/gra-phene-013-2026-12-17.apk`.

## 012 (17 Dec 2026, 11:47; on the stick; not committed)

Everything in 011, and:

- **Speed, measured on the stick** (pictures a second, two runs each; `Still.java` keeps finished pictures on the graphics chip):

| | 010 | 011 | 012 |
|---|---|---|---|
| Person to shelf | about 60, then 15 to 20 once the colour comes | 48 | 53 to 56, worst gap 34 ms |
| Back to people | the same | 43 to 47 | 58, one gap of about 60 ms at the start |
| Into the big sky | not measured this way | 55 | 54 |
| Out of the big sky | not measured this way | 33 | 42 |

- **The other end of the year.** The big sky has a dotted arc for the sun's path at midsummer (at midwinter, in the summer half).
- **Words for the days that matter**, in the bottom line: "Shortest day on Monday", "full on Christmas Eve", then how many more minutes of light there are than on the shortest day, until the end of January. The turns of the year and the full moons are
  Meeus's formulas, within 1 minute of nine almanac times (`tools/TurnTest.java`). The line moves left when the weather line is long.
- **Big sky words:** their shadow used to arrive before them, as a dark smudge. It fades in with them now.

Checked: 0 crashes on both; mic watcher running; 24 drawings in 20 s at rest on the stick; walk 7 of 10 (the same three old limits). Memory on the stick 123 MB, of which about 74 MB is the graphics chip's; about 41 MB of that can be taken back by the system at any time. The date's contrast is 6.0 to 7.4, by the weather.
Size 312,003 bytes. Open: leaving the big sky is still the slowest; the memory.

**Why the stick vanished at about 08:43:** very likely no power. Its five-minute log stops after 08:39 with no crash recorded, and it stayed away over two and a half hours, where a crash would have restarted it. Not proven. Its temperature sensor is stuck (30.019 after a start and half an hour later), so temperatures read since this restart mean nothing.
Undo: `/Volumes/OWC-SSD/claude dumping/gra-phene-009-2026-12-16.apk`. This build is beside it as `gra-phene-012-2026-12-17.apk`.

## 011 (draft, 17 Dec 2026, morning; not committed; see "Where it is" below)

From Laurie's notes of 17 Dec, and their 16 Dec wish for a day sky made from the EXRs and not "more rubbishy clouds".

- **Day sky.** Six strips of real sky from Laurie's own photographs, trees taken out on the Mac (`tools/exr_strips.py`, `tools/exr_clouds.py`), 86 KB in all. This
  changes the earlier rule that no photograph was inside the app: small soft ones are now. Weather picks and mixes them (few, fair, broken, grey, wet, and a pink dawn for a low sun); the sun's height
  tints them; they drift with the wind. `Skies.java`. The rain itself is drawn: no photograph has rain in it. Test it with
  `--ei cloud 60 --ei rain 120` on the TELL broadcast (-1 puts each back; the words keep telling the truth).
- **Moon in the sky.** The sun's size, plain white, no craters, the dark part only just darker than the sky. It leans as the real one does and stays above the line. It steps aside behind the clock.
  In Life it keeps its detail, at about half the strength.
- **Shadows.** Softer edges (at least 13 points wide), a finer map, and no crease where two cross.
- **Transition.** Same shapes and times, drawn as triangles and not as five soft-edged clips. Before, on the stick: 14 ms a picture until the colour comes, then about 50 ms between pictures (up to 71 ms on the graphics chip). After: see 012.
- **Life.** Calendar numbers share one line, dots sit by their number, weekday letters are bigger. Laurie's own vegetable drawings (Graphene.zip, 13 Dec) replace mine, recoloured; ten the set lacks
  (parsnip, beetroot, onion, sprout, lettuce, pea, broad bean, courgette, tomato, rhubarb) are drawn in the same hand (`tools/veg_vector.py`). Menu opens the vegetables in one press. The hint line no longer reaches them.
- **Hills** no longer end in a cliff at midnight.

Checked on the virtual telly: 0 crashes; test walk 7 of 10 (the three misses are the old limits for wall, Back and leaving); clock contrast 8.6 to 9.9 to 1 in six weathers, and, after a second go at about 10:45, the date at 6.9 to 7.4 (the middle value of the ground round its letters; our rule is 7). The upper air is now held back most behind the date and least above the clock, where the clouds show.
Size 308,546 bytes (010 was 194,569).

**Where it is:** an earlier build of this morning was put on the stick at about 08:43 and its checksum matched. Seconds later the stick left the network, and the cause is not known. The last build (hills, contrast) waits on the Mac and at
`/Volumes/OWC-SSD/claude dumping/gra-phene-011-2026-12-17.apk`. Undo: install `gra-phene-009-2026-12-16.apk` from the same folder, then the two Home helper lines in `specs/003-home-and-back.md`.

## 010 (draft, on the stick since 22:20, 16 Dec 2026; not committed)

From Laurie's second test note that evening. 194,569 bytes. Undo: `adb -s 192.168.0.182:5555 install -r "/Volumes/OWC-SSD/claude dumping/gra-phene-009-2026-12-16.apk"`, then the two Home helper settings lines.

- **Voice back.** Fault of 009: the stick now lists the remote's microphone all day, so the "microphone appeared" signal that opened the ear never came. Now gra-phene watches two tags of the stick's own log for the mic button and opens the ear then, so the badge shows only while the button is used. Tested with a sent key: open 0.27 s after the press, shut 6 s later. **Not yet tested with a real voice.**
- **New permission: READ_LOGS.** It lets the app read the stick's log. Only the two button lines are used; nothing is kept. Granted with `adb shell pm grant tv.graphene android.permission.READ_LOGS` (restart the app after); undo `pm revoke`. Without it the ear opens for 20 s after any key. Whether the grant outlives a restart of the stick: not tested.
- **Moon** worked out point by point (seas, craters, rays, broken shadow line), see-through on its night side, leaning to the sun. One moon in the big sky, not two. Made off the drawing thread.
- **Sun's road**: same scale above and below the line, so it is one wave. Orange "now" dots gone.
- **Shadows**: worked out per point, no layers. Nothing climbs over the horizon.
- **Sky**: stars and town twinkle for 30 s after a key, then change once a second. A shooting star every 6 to 16 minutes of dark (not seen yet on the stick).
- **Going in**: full colour about 0.3 s; frame of five tones.
- **Figures** black at night and in the big sky. **Tile signs** smaller, centred.
- **Retro games**: drifting sunset and dawn light, leaning cards with glints, a six-across grid of box covers (`Covers.java`, files in `/storage/emulated/0/graphene/covers/`). 41 covers are on the stick; a game without one shows its name.
- **Life**: smaller calendar, moon ring always on show, colour by month and day (before, the backdrop was today's whichever day was chosen). Green man and the ghost of the clock gone.

Measured on the stick, time for each drawing, middle / 95 in 100: people 14 / 26 ms (009: 27 to 29 / 30 to 36), shelf 7 / 11, big sky 21 / 24, Life 9 / 11 (250 / 300 in the first try at this build), consoles 9 / 11, covers 14 / 61. At rest: 6 to 12 drawings in 9 s. Memory 49 to 107 MB; up to 163 MB after a tour of every screen, most of it pictures the graphics chip keeps. 0 crashes.
Seen once, not traced: 678 drawings in 20 s, about 45 s after a Home press soon after installing. Two later checks were normal.
Test walk: 6 of 10. Misses: wall 28 (limit 7), Back 28 (8), leaving 51 (50), rest just after keys 240 (26): the twinkle. Limits not changed.
Not done: the day sky. The second cloud study is in `specs/research-2026-12-16-clouds/` (contact.png). Its sunset is good; its day clouds and rain are not good enough to build. No photograph of hers has rain in it.

## 009 (draft, on the stick since about 21:00, 16 Dec 2026; not committed)

From Laurie's long test note that evening. 187,380 bytes.

- Shadows are thrown from where each body's edge really is at that drawing (turns, jumps, rolls). Painted at a quarter size, so edges are soft; where two cross the darker wins. Their light follows the real one with about 0.3 s of weight, and they sink to a trace, never to nothing.
- The moon is a lit ball with the real seas (`Moon.java`), and stands in its true place on the people screen. The sun burns down over 10 degrees. Stars flash now and then; planets' glow breathes.
- The town's lights (`Town.java`): 110 real lights and the glow, read from `Top Field 19-55 16-12.exr` by `tools/exr_town.py`. Bearing good to about 20 degrees.
- Big sky: opens in 1.9 s (was 1.15); words, then the hint under them, rise and fade in. The family stand in the foreground, backs to us, out of focus.
- Going in: the person grows until they are the colour, holds, then the shelf opens (2 s). Going out has the same growth from the small mark.
- A spoken name or backflip from inside a shelf waits 1.5 s, until the people are there.
- Tiles: see-through, in any brand colour, colourful by day and dark by night; the rainbow ring is on every shelf.
- Retro games: PlayStation 1, N64 (not set up), Jaguar on its own card (it had been behind the N64 picture), the Shard blue.
- Microphone shuts 6 s after the button (was 20).

Test walk: 7 of 10. The three misses are drawing counts over their old limits (wall 11 for 7, Back 13 for 8, leaving 58 for 50): shadows now follow the bump, and leaving is longer. Limits not changed yet.
Not done: clouds, drizzle and rain by day. Study begun, unfinished: `specs/research-2026-12-16-clouds/`.

## 008 (draft, on the stick): light round the people, Crash plays (16 Dec 2026, 20:31)
APK 180723 bytes. Everything 007 has, and:
- **People and light.** Laurie: "never shade the shapes, they are flat, but the atmosphere around them can react". Those not chosen sink to one flat dark as the sun goes (the same dark as in the sky view). Behind the bodies only: a faint glow on the light's side, and a shadow that widens away from the sun or moon and fades out. No light up, no shadows. `GridView.rays()`; `LIGHT_PEOPLE = false` reverts.
- **Crash Bandicoot 1** (Sam's own rip, Laurie's word) is on the stick, checksum the same as the Mac's copy. It opened from Retro games, 32-bit, to its title screen at 59.99 frames a second. Not played with a controller.
- **Crash fixed:** opening the 32-bit card stopped gra-phene (Android will not list `/storage` for an app). The scanner now asks Android for the drives.
- **New permission, read only:** READ_EXTERNAL_STORAGE, to list the games folder. The app now aims at Android 10 (target 29), because target 30 hides such files. Granted with `adb shell pm grant tv.graphene android.permission.READ_EXTERNAL_STORAGE`; undo with `pm revoke`. Not known: whether the grant lasts through a restart. Games on a USB drive: written, not tested.
- **"back to" a game opens the game**, not RetroArch's menu; left with Home, it carries on where it was (both tried on the stick with Crash).
- **Game lists** (PlayStation, Jaguar) are one drawing now, in the Retro games colours.
- **Calendar:** a colour wash from the EXR palette, marks for festivals, and the basket follows the month shown. **Voice:** "chaos mode", "calm down".
- Checks: test walk 10 of 10, 0 crashes (virtual telly). At rest about one drawing a second; a day passing in 15 s is the old flash, not new. On the stick during that flash: half the drawings within 11 ms, 95% within 23 ms. Memory there after a tour of the screens: 97.7 MB PSS, one reading.

## 007 (draft, replaced by 008): quieter mic, travelling frame, calmer sounds, one games tile (16 Dec 2026, 19:10)
From Laurie's note at about 18:20. Ideas and details: `specs/052-ideas-16-dec-evening.md`. APK 178,591 bytes.
- **Mic badge:** the ear was held open whenever gra-phene was in front, so the stick's mic badge was always up (the stick's audio log showed recording start and stop every 6 s). It now opens only when the stick offers the remote's microphone (the mic button), then shuts 20 s later. `Mic.ALWAYS` reverts. Not yet tested with a real voice.
- **Frame follows the person** into their corner on choosing them, and the hole grows to make up the distance (checked frame by frame; nothing is still coloured when it ends).
- **Sounds:** one voice per shelf row, and the echo only on arriving at a new row (it used to be dice). `Sound.CHAOS` reverts. Two more carols: Adeste Fideles, and Hark! the Herald.
- **Calendar:** Gaelic and Old English names on the old days, and Bede's and the Irish month names beside the month.
- **Games:** Uncle Lol's four console tiles are now one, "Retro games", in PLAY. Its screen wears the shelves' colours and ring, with her pixel pictures and no plates. `GridView.ELECTRIC` reverts.
- Checks: test walk 10 of 10, 0 crashes (virtual telly). The stick's Wi-Fi was very slow this evening (ping 0.6 to 3 s), so installs took minutes.

## 006 (draft, virtual telly only; the stick was offline): sun mode (16 Dec 2026, 15:50)

The design studio's board "silhouettes by day, dozing at night" (artifact AyaxDwGRzS5G4UdboAXV81), built in `GridView.sunMode()`. With the sky chosen, the people go one at a time to flat silhouettes the colour of the ground under that sky (1,800 ms each, 600 ms apart), pale eyes, never shaded. Past sunset they doze, square, quarter-circle, triangle, circle, 1,600 ms each; back to day they wake circle, triangle, quarter-circle, square, 600 ms each. A second doze starts from where the eyes are (first build snapped them open when the sun slid back across midnight; fixed). APK 178,506 bytes. Virtual telly: test walk 10 of 10, twice; no crashes; drawings at rest in the walk's usual band (6 to 17 in 6 to 8 s); dozing at rest 0 frames. **Not measured on the stick.** Night silhouettes read as dark navy against the night sky, still visible (the board's open question). Screenshots in the session scratchpad only. Later the same afternoon, after a cheap review: the silhouettes run on their own clock (a key during the 15 s return flash had turned all four dark at once, because the flash also writes `skyOutAt`), and leaving or re-entering the sky mid-change blends from where each person was; a small dead band at dusk so a glide cannot flap; the voice strip no longer lingers empty after a short tap; the mic listener is added once per process and the strip hides when the helper is switched off; a spoken order meant for a screen that has gone opens a fresh one. APK 178,719 bytes; walk 10 of 10; no crashes. Traced the same day: the once-a-second drawing in the night sky was the idle blink (one person every 4 to 8 s for 3 minutes after a key) blinking people whose eyes were already shut. Asleep people no longer blink. Measured on the virtual telly: night, asleep, 0 drawings in 8 s (twice, after the dozing ends); day, awake, 18 in 16 s (the blinks, wanted). APK 178,757 bytes.

## 005: voice over other apps, a surer ear (on the stick 16 Dec 2026, about 14:50)

gra-phene 173,745 bytes. A strip of words over Stremio, YouTube and the rest (`Over.java`); the stick's own ear right on 16 of 24 test recordings, wrong on none. Spec: `specs/051-voice-helper.md`. Not yet tried with a real voice over another app.

## 004: the stick's own ear (on the stick 16 Dec 2026, 12:57)

gra-phene 171,255 bytes plus the new helper `tv.graphene.ear` (51 MB). Spec: `specs/051-voice-helper.md`. Laurie's voice understood on the stick itself, four times.

## 003: calmer sky, one Back, quiet films (branch `alive`, uncommitted, on the stick 16 Dec 2026, 12:23)

APK 168,581 bytes. What changed and what was checked: `specs/049-16-dec-calmer-sky.md`. Memory and heat not measured again.

## 002: planet weight, floating picture, voice (branch `alive`, uncommitted, on the stick 15 Dec 2026, 09:33)

What changed: `specs/048-planet-weight-voice-pip.md`.

| Measure | Value |
|---|---|
| APK | 170,016 bytes (updated 13:17 the same day: the ear and the flashes) |
| Drawings a second while the light moves | 49 (7 that morning) |
| At rest | 2 drawings in 25 s |
| Memory on screen | 64 to 90 MB (38 to 47 MB that morning) |
| CPU | 49.9 °C after an hour of testing; GPU 35.6 °C. One reading, room not recorded |
| Crashes | none seen |

## 001 — Turner sky, scumble and the commons lore (branch `alive`, on the stick 14 Dec 2026 about 17:27)

**What changed, for Laurie.** The first named release. Seven things:

1. **Turner sun.** The orange disc and its rays are gone. The sun is a warm atmospheric glow: a veil over the sky, light on the ground, a heart at the centre. At dusk it shrinks to a small dot below the line; at night the moon keeps the line, with light rings.
2. **Scumble.** Soft radial brush dabs in the sky backdrop, thickest near the light source, like Turner's layered paint.
3. **Clock digits in Space Grotesk 500** (was IM Fell). The clock glass cycles a warm cream, peach and blue tint through the day.
4. **New lore lines.** Folk ballads, pannage, commons law, the Diggers, the Charter of the Forest, Oak Apple Day, and *Óró sé do bheatha abhaile*. They join the three wells in `LORE_ORIGIN.md`, which is now four (see that file).
5. **Life mode: the vegetable basket.** Seasonal, drawn in code by `Veg.java`. Down from the basket opens a detail panel for the chosen vegetable.
6. **Rain on the lens.** Drops gather round the edge while the real weather says it is raining (`Lens.java`). Seen only with the test switch; not yet seen in real rain.
7. **Home screen.** A Toad room button opens `tv.toadroom`. "back to X · N ago" chips show the last app with an honest age. The sun path line takes Turner-coloured ink. The moon keeps the night with light rings. Sky backdrop alpha is 215 on the people screen and 150 on the shelves.

| Measure | Value | How |
|---|---|---|
| APK | 91,765 bytes (soft ceiling 42 MB, 14 Dec; well inside) | `wc -c app/build/gra-phene.apk` |
| Size cost | +72,581 bytes from `on-stick-2026-12-04` (19,184) | delta |
| Install | about 17:27, 14 Dec 2026 | `adb install -r` |
| HomeService | active | `dumpsys activity service` (helper ritual) |
| RECORD_AUDIO | granted | `dumpsys package` |
| Automated tests | 10 of 10 passed | `tools/telly_test.sh` on emulator-5586 |
| Stick screen, RAM, frame time, temperature | **not measured** in this entry | the law forbids opening gra-phene over ADB without asking |

**QA passes.**

- **Automated.** 10 of 10 on emulator-5586.
- **Shard vision critique** (`qwen2.5vl:7b`, `tools/shard_snoop.sh`). The earlier critique of the Turner sky called it "cartoony and flat". A daylight check of the sky was still owed when the handover was written; the critique has not been re-run on this build.
- **Manual walk.** **Pending.** Every screen still to walk: life mode, vegetable panel, all four shelves, login, rain state. Not done in this entry.

**Known open.**

- The Turner sky has not had a daylight check on the emulator or the stick.
- The dusk band is still somewhat orange; the baked sky gradient contributes.
- The oak lines are written into the lore pool but not yet placed on a screen (login or empty shelf, Laurie's call).

**Undo.** The previous tagged build on the stick is `on-stick-2026-12-12-7` (24,905 bytes; the last tag in this log before 14 Dec). Do not use `on-stick-2026-12-04`: it is 19,184 bytes and would roll back eight releases. Caveat: `specs/039-look-14-dec-night.md` records untagged 14 Dec builds on the stick (57,865 bytes at 04:12; 101,900 bytes at 13:10). `on-stick-2026-12-12-7` is therefore the last tagged build, not necessarily the one installed just before this release. To undo to the exact prior install, find the 13:10 build's commit with `git log`, tag it, and use that tag instead. Then:

```bash
git checkout on-stick-2026-12-12-7 -- app && app/build.sh
adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk
```

## virtual-telly-2026-12-13-8 — sunlight gradient + icons (branch `alive`)

**What changed, for Laurie.** Two things:

1. **Sunlight gradient.** The flat dark background is now a soft vertical gradient that
   follows the real Bristol sun. Golden hour warms the top; blue hour brings lilac; twilight
   deepens to indigo; deep night is the same dark field as before. One `LinearGradient`
   rebuilt once a minute, composited by the GPU in a single call.
2. **Icons.** The app list icon (108×108) and the Fire TV banner (320×180) now show the
   cast under a gradient sky with stars and a moon crescent. The kids are in front, the
   grown-ups behind. All eyes look right — toward the telly.

| Measure | Value | How |
|---|---|---|
| APK | 29,136 bytes (budget 43,008; 13,872 left) | `wc -c` |
| Size cost | 2,174 bytes from -13-6 | delta |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | yes | `adb install` |

**Undo.** `git checkout virtual-telly-2026-12-13-6 -- app && app/build.sh`.

## virtual-telly-2026-12-13-7 — sunlight gradient (branch `alive`)

**What changed, for Laurie.** The flat background is now a soft vertical gradient that
follows the real sun. Golden hour paints the top warm; blue hour brings a bruised lilac;
twilight deepens to indigo; deep night is the same dark field as before. It moves with the
minute tick — one `LinearGradient` rebuilt in `readSky()`, never in draw. The GPU composites it
in one call; the CPU cost is the same as the flat fill it replaced.

| Measure | Value | How |
|---|---|---|
| APK | 27,434 bytes (budget 43,008; 15,574 left) | `wc -c` |
| Size cost | 472 bytes from -13-6 | delta |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | pending — permission blocked | — |

**Undo.** `git checkout virtual-telly-2026-12-13-6 -- app && app/build.sh`.

## virtual-telly-2026-12-13-6 — four microjoys (branch `alive`, Bronze batch)

**What changed, for Laurie.** Four small touches, the kind the studio calls microjoys:

1. **"hours" not "h".** Footer words a five-year-old can read: "3 hours ago" not "3 h ago",
   "Sun up in 2 hours" not "2 h", "no spills for 12 hours" not "12 h". Everywhere.
2. **Frost.** Below 0 °C the horizon line is drawn dotted, like a frozen puddle.
3. **New-moon dark.** On the new moon (the darkest sky), all stars are bright.
4. **Last chosen stays a little awake.** Coming back to the people screen, whoever was picked
   last has half-open eyes. The others are shut. A tiny "I remember you."

| Measure | Value | How |
|---|---|---|
| APK | 26,962 bytes (budget 43,008; 16,046 left) | `wc -c` |
| Size cost | 212 bytes from -13-5 | delta |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | not yet — virtual telly only | — |

**Undo.** `git checkout virtual-telly-2026-12-13-5 -- app && app/build.sh`.

## virtual-telly-2026-12-13-5 — remote keys: channel switch + menu (branch `alive`, S7)

**What changed, for Laurie.** Three new remote keys:

- **Channel down / up** switches directly to the next/previous person from the shelf, without
  going back to the "who's on the couch" screen. Wraps around. Skips locked grown-up shelves
  when the code is on (it isn't right now). Fastest way to hop between Sam and Uncle Lol.
- **Menu** returns to the people screen from any shelf. Same as Back from the shelf.

Both keys do nothing on the people screen and nothing during the grown-up code entry.

| Measure | Value | How |
|---|---|---|
| APK | 26,750 bytes (budget 43,008; 16,258 left) | `wc -c` |
| Size cost | 66 bytes from -13-4 | delta |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Manual test | Channel down on shelf: switches person; Menu: returns to people; Channel up from people: no-op | emulator-5584 |
| Stick install | not yet — virtual telly only | — |

**Undo.** `git checkout virtual-telly-2026-12-13-4 -- app && app/build.sh`.

## virtual-telly-2026-12-13-4 — back to + child/adult colours (branch `alive`, S3 + S5)

**What changed, for Laurie.** Two things in one build:

1. **"Back to" line (S3).** The shelf shows what gra-phene opened this session at the bottom left,
   newest first: `back to: Stremio · NTS`. On a grown-up shelf it sits above the music line; on a
   kid shelf it takes the music line's spot. It never claims "running" — only "opened". The list
   is session-only: restart clears it. Up to four apps, deduplicated. This is the text-line version;
   a full navigable row is a later build.

2. **Child/adult tile colours (S5).** Kids' shelves use warm-tinted tiles; grown-ups stay cool.
   See -13-3 notes below for the hex values.

| Measure | Value | How |
|---|---|---|
| APK | 26,684 bytes (budget 43,008; 16,324 left) | `wc -c` |
| Size cost | 304 bytes (back to) + 43 bytes (warm tiles) = 347 from -13-2 | delta |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | not yet — virtual telly only | — |

**Undo.** `git checkout virtual-telly-2026-12-13-2 -- app && app/build.sh`.

## virtual-telly-2026-12-13-3 — child/adult tile colours (branch `alive`, S5)

**What changed, for Laurie.** Kids' shelves (Dillian, Leilani) now use warm-tinted tile
backgrounds; grown-up shelves (Sam, Uncle Lol) stay cool. Same lightness, different temperature,
so the two sides tell apart at a glance. The difference is subtle — a cream tint on day, a brown
tint on night. Right now the kids' shelves are empty, so the warm tiles won't show until tiles are
added for the kids. **Needs Laurie's eye** (S5 is CLIENT APPROVAL) — the warm tint may need tuning.

| Measure | Value | How |
|---|---|---|
| APK | 26,380 bytes (budget 43,008; 16,628 left) | `wc -c` |
| Size cost | 43 bytes (two new Theme ints + one conditional) | delta from -13-2 |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | not yet — virtual telly only | — |

**Night warm tile:** `#171412` (unfocused), `#221D18` (focused).
**Day warm tile:** `#FCF8F4` (unfocused), `#FFFBF5` (focused).

**Undo.** `git checkout virtual-telly-2026-12-13-2 -- app && app/build.sh`.

## virtual-telly-2026-12-13-2 — seasonal calendar (branch `alive`, spec 018)

**What changed, for Laurie.** A line at the bottom left tells you what's in season right now
(parsnips, kale, Brussels sprouts in December), what to sow when the soil is warm enough, and
one nature note for the month (winter solstice). It updates on the minute tick with everything
else. The sow line is honest: if the soil temperature hasn't come back yet it shows the sowing
anyway; if the soil is too cold, it says so. No new internet request — the soil temperature
rides on the existing weather call.

| Measure | Value | How |
|---|---|---|
| APK | 26,337 bytes (budget 43,008; 16,671 left) | `wc -c` |
| Size cost | 1,129 bytes (Season.java + Weather + GridView changes) | delta from -13-1 |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | not yet — virtual telly only | — |

**Not built (need Laurie's yes).** Tides, aurora, pollen — each is a new network host.

**Undo.** `git checkout virtual-telly-2026-12-13-1 -- app && app/build.sh`.

## virtual-telly-2026-12-13-1 — per-shape motion (branch `alive`, spec 016)

**What changed, for Laurie.** Every shape moves like itself now. Dillian (triangle) blinks slowly
every 5 s, hops high and leans hard at walls. Leilani (circle) blinks fast, every 2.4 s, hops
gently and barely pushes a wall. Sam (square) is steady: deep blinks every 6.6 s, the lowest
hop and the softest wall lean. Uncle Lol (quarter-circle) sits between, with his own numbers.
After any key-driven blink, one idle blink fires at the character's own pace, then silence —
zero draws at rest.

| Measure | Value | How |
|---|---|---|
| APK | 25,208 bytes (budget 43,008; 17,800 left) | `wc -c` |
| Size cost | 303 bytes (per-shape constants + idle blink logic) | delta from -12-7 |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Stick install | not yet — virtual telly only | — |

**Spec.** `specs/016-per-shape-motion.md`. Constants from measured Lottie medians (spec 010 §7).

**Undo.** `git checkout on-stick-2026-12-12-7 -- app && app/build.sh`.

## on-stick-2026-12-12-7 — the logo (branch `alive`)

**What changed, for Laurie.** gra-phene has a face now. Two vector drawables drawn in code, no
bitmap: a **banner** (320×180, for Fire OS's app list) showing the four cast shapes sitting together
under the moon and sky line — the family on the couch; and a **square icon** (108×108) with the
cast 2×2. Both on the night field, all four colours, navy eyes.

| Measure | Value | How |
|---|---|---|
| APK | 24,905 bytes (budget 43,008; 18,103 left) | `wc -c` |
| Size cost | 1,914 bytes (two vector XMLs + manifest) | delta from -6 |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Icon visible | App info on the virtual telly shows all four shapes | screenshot |
| Stick install | 22:56; ServiceRecord bound | `adb install -r`, the ritual |

**Undo.** `git checkout on-stick-2026-12-12-6 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`, then the two helper switch-on lines from specs/003.

## on-stick-2026-12-12-6 — carry on + moon fix (branch `alive`, specs 017, 014)

**What changed, for Laurie.** Two new things since the look build:

1. **Carry on (spec 017).** Hold OK on a person and their last app opens straight away — no shelf,
   no walking. Under the lit person's name sits one muted line, `Hold OK: NTS · just now`, honestly
   aged, which quietly teaches the gesture by existing. The memory survives a full restart. It never
   slips round the grown-up code. Settings tiles never write a memory.

2. **The moon fix (commit 2093b93).** The moon is now astronomically honest at every phase: one
   path, half circle + half ellipse, correct whether waxing or waning. The old code drew it right
   only near full.

| Measure | Value | How |
|---|---|---|
| APK | 22,991 bytes (budget 43,008; 20,017 left) | `wc -c` |
| Virtual telly test | 10 of 10, 0 drawings at rest | `tools/telly_test.sh` |
| Carry-on: hold on Uncle Lol after NTS | NTS opened directly | emulator, manual |
| Carry-on: hold on Dillian (no memory) | stayed on gra-phene (NOPE) | emulator, manual |
| Carry-on: cold restart | memory survived, line still shows | `am force-stop` then relaunch |
| Carry-on: settings tile | no memory written (pkgAt is null) | emulator, manual |
| Stick install | 22:55; ServiceRecord bound, pid 2335 | `adb install -r`, then the two helper lines, then `dumpsys` |
| Helper after install | wiped by the reinstall, switched back on, bound | the ritual |
| On-screen RAM and frame time | **not measured**: the law forbids opening gra-phene over ADB; read after Laurie opens it | |

**Also closed.** The 5.6–13 ms draw times from earlier stick readings were device state, not a
regression. A/B on one virtual telly: 4 Dec build 1.7 ms, 12 Dec look build 0.9 ms. The code got
cheaper (fewer stars, simpler clouds, no doubled text). Final confirmation needs the dump next time
gra-phene is open on the real stick.

**Undo.** `git checkout on-stick-2026-12-12-5 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`, then the two helper switch-on lines from specs/003.

## on-stick-2026-12-12-5 — the look (branch `alive`, spec 014)

**What changed, for Laurie.** The design reply, built: no wordmark on shelves, focus is the ring
alone, human names everywhere (never a package name), one status line along the bottom, tighter
corners (radius 8), clouds as fine dashes, the sky line inside the safe area — and the moon is
now astronomically honest at every phase, riding the line. Open gra-phene once from the app list;
then judge radius 8, the dash clouds and the smaller WASD keys from the sofa (spec 014 §3).

**Found on the way.** A mouse over a scrcpy window sends motion events in pixels; the lit eyes
read them as a joystick and flew off-screen until restart. Fixed here (joystick-class sources
only). Every build from 008 to 19:56 today had it.

| Measure | Value | How |
|---|---|---|
| APK | 21,986 bytes (budget 43,008; 21,022 left) | `wc -c` |
| Virtual telly test | 10 of 10 | `tools/telly_test.sh` |
| Moon gate | 8 phases drawn beside the design picture, all match | `design/moon-gate-emulator-2026-12-12.png` |
| Stick install | 21:00:43; `service check package` answered "found" first | `adb install -r` |
| Helper after install | wiped by the reinstall (as specs/003 now says), switched back on, **ServiceRecord bound, pid 25102** | the two switch-on lines, then `dumpsys` |
| Stick RAM, background | 9.1 MB PSS just after restart; the other session read 9.95 MB minutes later — either side of the 10 MB budget line from one restart. Re-read cold tomorrow before calling it anything | two `dumpsys meminfo` reads, ~21:00 |
| Temperature | CPU sensors 49.6 and 59.7 °C right after the day's third install; read again cold before worrying | `dumpsys thermalservice` |
| On-screen RAM and frame time | **not measured**: the law forbids opening gra-phene over ADB; read after Laurie opens it | |

**Note.** The 19:56:33 install (22,003 bytes, Home/Settings fix, commit `ab712d7`) sits between
release 3 and this one; its entry and tag (`-4`) are the other session's to write.

**Undo.** `git checkout ab712d7 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`, then the two helper switch-on lines from specs/003.

## on-stick-2026-12-12-4 — Home and Settings work again (branch `alive`, commit `ab712d7`)

**What changed, for Laurie.** You reported that Settings would not open from the stock home, and
that Home had stopped bringing gra-phene back. You thought our old button remapping had caused it.
It had not: the archive is explicit that nothing on the stick's key tables was ever changed, and
the helper that used to do that is already off. It was one fault of ours, showing up as two.

**The cause, from the stick's own log.** With its names blocked at DNS, the stock home sits on an
error page and keeps re-announcing its window: three `NavigationActivity` creations in seven
seconds at 19:10. gra-phene could not tell that from a Home press, so it threw itself over Settings
a second after Settings opened, and three of those inside eight seconds tripped the three-press
escape hatch and muted Home for thirty seconds. Both of your symptoms, one cause.

**The fix.** gra-phene now ignores the home re-announcing itself while gra-phene is already in
front; it leaves Settings alone for four seconds after Settings opens; and when it cannot yet tell
the two apart it waits 250 ms and answers only if something paused it, because a real press always
pauses us and churn never does. Your deliberate three-press escape to the stock home still works.
New tile under MORE, **The stick**, which opens the settings app directly instead of going through
the stock home, so there is a door into developer options even while that page is dead.

**Found on the way.** A reinstall **does** clear the helper on the stick. `specs/003` said it did
not, from one run on 3 Dec; that line is struck through and corrected. This may be why Home was
dead at 02:10 on 4 Dec with no cause found (amendment 40) — there was an install that night.

| Measure | Value | How |
|---|---|---|
| APK | 22,003 bytes (budget 43,008; 21,005 left) | `wc -c` |
| Virtual telly test | 10 of 10, after two runs failed on emulator contention with the other session | `tools/telly_test.sh` |
| Stick install | 19:56:33 | `adb install -r` |
| Helper after install | **wiped by the reinstall**, Home dead until switched back on; then bound | the two switch-on lines, then `dumpsys` |
| Stick RAM, background | 5.5 MB PSS (budget 10) | `dumpsys meminfo` |
| Crash | none | `logcat` |
| Home on the couch | **not measured**: only Laurie can press it, and the law forbids opening screens over ADB | |
| Known fault, fixed in -5 | the scrcpy mouse bug was still live in this build | |

**QA.** Three reviewers. One found that the first version of this fix broke the three-press escape
hatch (the debounce stopped presses counting) and that churn under gra-phene was untouched; both
were rebuilt before anything reached the stick. The deferred 250 ms check exists because the stock
launcher has no counterpart on the virtual telly, so the event order cannot be tried before install.

**Also in this commit, not on the stick:** `specs/013-game-shelf.md` and `tools/shelf.sh` — heavy
apps live on the Shard and stream onto the stick. `list` and `add` work; `install` has never been
run against the stick; `remove` refuses outright until a throwaway app proves that Android's `-k`
flag really keeps a save on Fire OS. Nobody has watched that work, and the stick will not let
anything read a save to check.

**Undo.** `git checkout on-stick-2026-12-12-3 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`, then the two helper switch-on lines from specs/003.

## on-stick-2026-12-12-3 — Play/Pause works, and the couch remembers you (branch `alive`)

**What changed, for Laurie.** Play/Pause on the remote now stops and starts NTS from gra-phene. After a stop the shelf says `NTS: Channel 1  ·  stopped`. Home or Back keeps the highlight on the person who left, and their shelf opens on the tile they were on; after ten quiet minutes it goes back to the first child. Specs: `011-music.md` (Keys), `012-home-back-and-people.md`.

**Release 2's fault.** The now-playing line and background play worked (seen by Laurie on the sofa); Play/Pause did nothing, because NTS refused a command sent under gra-phene's name. QA missed it: the keys were only tested with no player. The real NTS app is now on the virtual telly, and the press is part of the test.

| Measure | Value | How |
|---|---|---|
| APK | 21,584 bytes (budget 43,008) | `wc -c` |
| Virtual telly test | 10 of 10 | `tools/telly_test.sh` |
| Play/Pause against real NTS | 6 presses of 6: stopped, started, stopped… one drawing each | virtual telly, Android 15 |
| Ten idle minutes | highlight back on Dillian | virtual telly |
| Stick install | 18:58:20; music kept playing; helper and ear still allowed; no new system crash | `dumpsys package`, logcat |
| Stick RAM, background | 6.2 MB | `dumpsys meminfo` |
| **Play/Pause on the stick itself** | **not seen yet** | needs Laurie's remote |
| **Draw time on the stick** | release 2 read 5.6 and 13.0 ms, worst 53.9 ms, against 4 ms on 4 Dec. **Looked for, 12 Dec night:** on one virtual telly the 4 Dec build draws in 1.7 ms and the 12 Dec look build in 0.9 ms — the code got cheaper, not dearer. The slow stick readings were the device's state that evening (three installs, NTS playing), not a regression. Confirm with the dump next time gra-phene is open on the stick | A/B on emulator-5584, both builds, same keys |

**Undo.** `git checkout on-stick-2026-12-12-2 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`.

## on-stick-2026-12-12-2 — music the launcher knows (branch `alive`, spec 011)

**What changed, for Laurie.** On a grown-up's shelf, one muted line at the bottom says what a shelf app is playing: `NTS: <title>  ·  playing`, or `paused 3 min` from the app's own clock. No line when nothing of ours plays. Play/Pause, Rewind and Fast-forward on the remote now go to that app while gra-phene is in front. No overlay, no new motion. The permission was granted once from the Mac; if it ever drops, the shelf says `music: listener off` and the switch-on line in `011-music.md` brings it back.

**Sofa test still owed.** Play NTS, press Home: the line should appear within a minute (or at once on coming back). Press Play/Pause on the remote with gra-phene in front: NTS should pause. Tell me what the line said.

| Measure | Value | How |
|---|---|---|
| APK | 21,358 bytes (budget 43,008; 21,650 left) | `wc -c` |
| Signature | valid | `apksigner verify` |
| Virtual telly test | 10 of 10, twice | `tools/telly_test.sh` |
| Grant tests | listener off → line; grant → no line; read works unbound; media key with no session → 0 draws, passed to Android | virtual telly, screenshots `design/music-*-emulator-2026-12-12.png` |
| Stick install | 18:14:23 (stick and Mac clocks agree) | `dumpsys package` |
| Stick grant | `tv.graphene/tv.graphene.Ear` in `enabled_notification_listeners`; ear snoozed, not live | `settings get secure`, `dumpsys notification` |
| Ear's first count | `ear=0`: the read worked and nothing was playing (−1 would mean refused) | `dumpsys activity tv.graphene` |
| Stick RAM, background | PSS 5.3 MB (budget 10) | `dumpsys meminfo` |
| Stick RAM, on screen | PSS 14.4 MB (budget 24; 16.4 on the 4 Dec build) | `dumpsys meminfo`, 18:16, gra-phene in front after the system restart below |
| Draw time | last 10.6 ms, worst 17.3 ms, two minutes after a system restart with the CPU at 49 °C; the 4 Dec figure was 4 ms. **Re-measure when the stick has cooled**; may be post-restart noise | the dump |
| Temperature | CPU 49.0 °C, GPU 36.2 °C (a real reading at last; the 27.8 °C earlier was stale) | `dumpsys thermalservice` |
| The line itself, the keys | **not seen**: nothing was playing | |

**The stick's system restarted twice between the releases** (reported by the USM session, confirmed in logcat): `Fatal signal 7 (SIGBUS)` in system_server's PackageInstaller thread at 18:10:01 and 18:12:38, both while that session installed a 63 MB app. system_server came back at 18:12:43; the Home helper, the grants and all apps survived; NTS stopped playing. Release 2 went on at 18:14:23, after the second recovery. New habit before any stick install: `adb shell service check package` must answer "found".

**QA passes.** Engineering: SecurityException caught; no session, no line, no crash; Amazon's sessions skipped by the shelf test; keys swallowed only with a session; `Ear` kept by R8 under its own name (seen in `dumpsys package`); zero draws at rest. Motion: no new motion; the minute tick already redrew. Visual: the line sits at the shelf's note position, 28 px muted; on Uncle Lol's two-row shelf that is y≈786, clear of Settings. LE copy: `music: listener off`, `NTS: … · playing`, `· paused 3 min`, `· paused 2 h`; no package names; no company names.

**Undo.** `adb -s 192.168.0.182:5555 shell cmd notification disallow_listener tv.graphene/tv.graphene.Ear`, then `git checkout on-stick-2026-12-12-1 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`.

## on-stick-2026-12-12-1 — studio release 1 (branch `alive`)

**What changed, for Laurie.** Nothing moves differently. The shelf is packed: five tiles across before a second line, each group's heading above its first tile. Sam's shelf gets USM 2 and PC League; Uncle Lol's gets NTS and Bandcamp under a new LISTEN heading; Dillian's and Leilani's stay empty. The four small corner figures (The Land) are gone. The colourways and the name pill from 4 Dec reach the stick for the first time. The ring and the focused tile's border take the chosen person's colour; that, and the name in the heading, say who is on.

**Not in this release.** The 6 Dec big sky (pale field by sun height, one disc). It sits on branch `sky` (worktree `/Volumes/OWC-SSD/claude-dumping-worktrees/graphene-sky`) until Laurie has seen a fake-day build on the virtual telly.

| Measure | Value | How |
|---|---|---|
| APK | 19,970 bytes (budget 43,008; 23,038 left) | `wc -c app/build/gra-phene.apk` |
| Signature | valid | `apksigner verify` |
| Virtual telly test | 10 of 10 pass, twice; one earlier run failed "at rest again" with 41 drawings in 20 s and did not repeat (cause unknown, one run of three) | `tools/telly_test.sh` |
| Stick install | 18:00:49, versionName 0.1-wireframe | `dumpsys package` |
| Stick RAM, background (NTS in front) | PSS 6.2 MB (budget 10) | `dumpsys meminfo tv.graphene` |
| Stick RAM, on screen | **not measured**: NTS was in front at install time and the law forbids opening gra-phene over ADB; read it the next time Laurie presses Home | |
| Frame time on the stick | not measured, same reason | |
| Temperature | CPU 27.8 °C, GPU 21.0 °C, identical to three decimals across three reads over 20 minutes, so suspect a stale sensor rather than a cold chip | `dumpsys thermalservice` |
| HomeService | alive, pid 28597 | `dumpsys activity service` |

**QA passes.** Engineering: zero drawings at rest (two clean runs), no new allocation in draw (the packer runs in `build()`), budgets held. Motion: no motion change; eyes on the focused tile and the gliding ring unchanged. Visual: screenshots `design/shelf-unclelol-emulator-2026-12-12.png`, `design/shelf-sam-emulator-2026-12-12.png` (virtual telly, so tiles read "not installed"; on the stick they resolve). LE copy: new words on screen are "LISTEN", "NTS", "Bandcamp", "USM 2", "PC League"; no company names.

**Undo.** `git checkout on-stick-2026-12-04 -- app && app/build.sh && adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`.

## on-stick-2026-12-04 — alive (4 Dec 2026, 05:35)

See `specs/008-alive.md`. APK 19,184 bytes. Stayed on the stick until 12 Dec.

## 022 — Speak, friend, and enter (17 Dec 2026, late)
Spec `055-speak-friend.md`. 351,220 bytes. Backup: OWC `gra-phene-022-speak-friend-2026-12-17.apk`.
- Big sky: no light shafts or shadow fan; no lens bokeh anywhere; family on one depth round a small campfire, softened by a quarter-size draw; the circle and triangle jump and look at us every 40–90 s (placeholders for Laurie's moves).
- Up three times at now: crushed bumps, a riser, the stars, grandad, the word in ~70 languages, the globe and 15 cities.
- Bonk: no toad flood; app opens at 4.35 s (was 5.65).
- Internal review (code): 11 findings, all fixed (stuck keys if the sky closed under the stars; per-frame Calendar/format and 1,700 projections; 8 MB layers in the fades; doubled fire redraws; "drugs" opening the door; key repeats; the riser outliving the scene).
- Simulated client: taken — richer sunset (amber, rose, violet, navy), warm motes, a short 14-square puff, bubble centred over him, a higher jump; family kept in frame. Left — the sky view's hint contrast (older screen, separate job) and slower fire (a fire at 3–5 s cycles reads as a lamp).
- Virtual telly: no crashes; Menu mid-scene returns cleanly. Stick: see below.
- Stick (installed ~21:55 after 5 idle minutes; helper back on): stars → grandad → "friend" → globe → Lagos all work. Stars scene frames: median 38 ms, 90th 53, 99th 61 over 1,720 frames (it drops to 8 a second after 20 s untouched). CPU 45.0 °C, GPU 32.4.

## 023 — Whisper on the stick, behind Vosk (18 Dec 2026, late morning)
Laurie: "lets try whisper on the stick", "dual stream", "can Vosk look for glossary words and then Whisper grab the more
complicated bits?", "Yes, wire it in". Spec: `056-whisper-on-stick.md`. Nothing committed.
- Vosk first (orders, ~0.2 s); off-list word -> Whisper tiny on the stick (any words, 2.7 to 4.8 s); both unsure -> the Mac.
- Ear app 51.3 -> 84.7 MB (Whisper model 32.2 MB + our bridge 1.2 MB). gra-phene 351,220 -> 351,432 bytes.
- Measured on the stick with Mac voices: "friend", "amigo", "Freund" answered by Whisper on the stick; "banana" passed to the Mac.
- QA: one pass by me (engineering), no review rounds yet. Laurie's real voice not yet tried.
- Undo: reinstall `gra-phene-ear-051-before-whisper-2026-12-18.apk` from the OWC drive (`adb install -r -d`).

## 024 — Speak, friend, restaged (18 Dec 2026, on the stick, not committed)
Push into the real sky into the dark, a glowing rune door, grandad cryptic with 15 clues on OK, rainbow glow, halo and god rays; all toads lighter and boiling. 353,299 bytes. Spec 055 "Restaged". Backup: `/Volumes/OWC-SSD/claude dumping/gra-phene-024-friend-door-2026-12-18.apk`; undo to 023: install `gra-phene-023-whisper-2026-12-18.apk` from the same folder, then restore the Home helper.
024b — the friend scene's sounds (door, clue, word), baked on the Shard. 848,410 bytes. Backup `gra-phene-024b-friend-sounds-2026-12-18.apk`.

## 025 — the super mega crack (18 Dec 2026, on the stick, not committed)
Laurie: "an insanely amazing CRACK SCREEN sound, dwell on the crack a little longer, then pass rainbows through it before the toads pop up ... a dramatic camera jolt and then shake", "proper full screen glitch effects and sounds that really sell it". `Bonk.java`: everything after the crash 1,100 ms later (`DWELL`); `shake()`: jolt 46 x 30 px, 1.6 deg, 106% held 70 ms, then a shake dying over 1.2 s; `glitch()` windows 0-420, 700-800, 1150-1220, 1480-1540 ms after the crash: bands of the whole screen slip (re-drawn strips), neon bars, a broken-buffer block, cyan/magenta split cracks, frozen 40 ms steps, a white flash; rainbow waves out along the cracks through the dwell. Sound `res/raw/bonk_crack.wav` (2.3 s) from `shard/sounds/friend_sounds.py` `crack()` on the Shard: dry snap and 55→32 Hz sub-boom, a crushed stutter and crackle to 420 ms, shards, blips at 700/1150/1480 ms, a shimmer cresting at 1.65 s. Recorded on the stick: `design/to-design-chat/pictures-2026-12-18/08-crack-025-stick.mp4` (no sound: the stick cannot record its own audio). Not yet heard by anyone. 952,203 bytes. Backup `gra-phene-025-crack-2026-12-18.apk`; undo: install 024b from the same folder, restore the Home helper. Design brief package 1d asks design to make it cooler.

## 026 — design's friend scene and toads (18 Dec 2026, on the stick, not committed)
From `design/from-design-chat/2026-12-18-toads-and-friend-scene.md` (package 1c). Toads: palette B "Moonlit" (design's pick; A and C are in the note, one line each in `Bonk()` to swap), no lift, boil 4 a second with only edge blocks moving (at most 1 px) and at most 4% lightness, a violet glow behind each toad. Friend scene: the pointed arch (spring line 600, apex 318), design's own runes from `runes.json` along the band, capitals and a ground line, the star breathing until the word; on the word the runes light 60 ms apart, moonlight rises inside (900 ms), a hold, the lines fade and the globe rises out of the light (`Friend.R0 … DONE`, about 4 s). Grandad: 7 thin rays turning 1 degree every 2 s, a pixel rainbow round his outline instead of the tinted copies, the wand's star flashing white on a tap; design's 15 clues. Seen on the stick by recording: `design/to-design-chat/pictures-2026-12-18/10-friend-door-design1c-stick.mp4`, 11, 12. Frame cost not re-measured. 953,540 bytes. Backup `gra-phene-026-design-friend-2026-12-18.apk`; undo: 025 from the same folder.

## 027 — globe from the sky's ring, sliding doors, tiles that arrive (18 Dec 2026, on the stick, not committed)
Laurie: "you're still introducing a new globe where we had a perfectly serviceable, wonderful star with a circle around it ... we are in the same scene ... looking through the family's eyes"; the app opening's "weird folding" at the end; tiles "in a staggered and exciting way"; close background apps.
- Friend scene: the sky's "now" ring stays during the scene (it gently breathes); after the word the wand taps it and the globe is born there with rainbow rings rolling out, rising over the stars. The globe is now the Earth lit by the sun now (day blue, night dark, a warm band at the edge of the day; `Friend.earth()`, a 160 px picture rebuilt only when the view or the sun moves) with 52 big cities' lights in the dark part (coordinates from general knowledge, no data). The family stay in view at their own size (the push-in goes past them), eased 70 px down, drawn once and held while grandad is out.
- App opening: the doors slide apart, rigid, with a soft light flooding out through the gap (was a 3D swing that bent the picture). Timing unchanged. The crack's glitch draws at most 3 slipped bands (was 5) and a thinner rainbow glow; baked sounds now load on their own thread and the crack sound is read when OK is pressed (one 350 ms frame at the jolt).
- Tiles: when a person is chosen they rise in one by one, 80 ms apart, as the iris finishes.
- `tools/tidy_stick.sh` (Mac, over ADB): closes background app processes that are not in front or playing; never gra-phene or the stock home. Run once at 14:2x: 8 processes closed, truly free memory 36 → 49 MB, "Free RAM" about the same (Android already counts cached apps as free). Not scheduled.
- Measured: friend scene opening 40 ms a frame median (32 without the family), the word 44 ms; app opening 46 ms median while Stremio loads. Crack-only frames not cleanly re-measured.
- Research for live globe data: `specs/research-2026-12-18-globe-data.md` (its agent fetched sample files from the providers to measure them, the largest about 0.9 MB, into a temporary folder).
956,571 bytes. Backup `gra-phene-027-globe-doors-tiles-2026-12-18.apk`; undo: 026 from the same folder.

## 028 — the circle round the stars becomes the world (18 Dec 2026, on the stick, not committed)
Laurie: "There's a circle that you've put around the stars. That's the circle that should become the globe via a beautiful strip of rainbow magic ... over 6 seconds ... make it very clear that it's the world map and that people can switch to a different city ... time of day ... weather ... simplified."
- After "friend": grandad's wand taps the star wheel's circle (the horizon); a rainbow strip runs round it from there; the whole circle draws in to a globe over 2 s (each point keeps its direction, so it never twists), holds a quarter second, and locks: one soft flash (under 40% white, 0.26 s), a camera jolt and shake, split rings and three steady glitch bars (never flickering). Sea, land and coastline fill in, night falls flat in three steps (day, an amber band, night), the ring overshoots 4% and cools to moonlight, city lights come on in the dark. The family step back (smaller) after the fill. Grandad's rays pass behind the world.
- The world: "The world, now"; the city name with < > either side (they nudge twice when it arrives, and on each press), local time and day/night, the weather there ("9°, drizzle", or "asking", "no answer", "asked 2 h ago"), a row of 15 city dots. Left/Right: another city; Up/Down: an hour later or earlier (a day back to two days on), night and weather follow. Back: home.
- Sound: `friend_world.wav`, 6 s (bell arpeggio, a whoosh as it draws in, impact and glitch at the lock, a pad with plucks as the lights come on), made on the Mac from `shard/sounds/friend_sounds.py --world`; starts with the strip. Laurie has not heard it.
- New internet request: Open-Meteo (the host the stick already asks) for 15 public city places at once, only when the world opens, at most every 30 minutes. Laurie said yes, 18 Dec 2026 ("Yes, keep it"); recorded as amendment 44 in CLAUDE.md.
- Coastlines: `Land.java`, ~300 points drawn from general knowledge, approximate; to be replaced by Natural Earth with her OK.
- Process: a simulated client review (8 amends, 7 made) and five cheap reviewers (kid, parent, motion, accessibility, performance); their notes in `design/review-2026-12-18-world/`. The accessibility reviewer caught the glitch bars changing 25 times a second: fixed.
- Full tour on the stick: couch, shelf tiles, big sky, friend door, clue, world, cities, hours, back, app crack and doors into Stremio, Home: all reached, 0 crashes. Frames over the tour: median 13 ms, 90th 48 ms, 99th 73 ms; during the world reveal median 32 ms, 99th 150 ms (the lock). Memory 91 to 125 MB PSS.
- Tools: `tools/world_test.sh`, `tools/full_tour.sh`, `tools/tidy_stick.sh`.
1,227,299 bytes (the new sound is 265 KB; research says Opus would shrink all four sounds to ~40 KB). Backup `gra-phene-028-world-from-star-circle-2026-12-18.apk`; undo: 027.

## 029, 18 Dec 2026 (on the stick, not committed; backup `/Volumes/OWC-SSD/claude dumping/gra-phene-029-turns-chips-fire-2026-12-18.apk`, 1,230,145 bytes)

From Laurie's notes of 18 Dec afternoon. Checked on the stick; 0 crashes in the crash buffer.

- **New way into the world:** Up three times at "now" in the big sky. We push past the family and the campfire into the stars, hold there while they slowly turn, then the circle reskins block by block in design's seven rainbow hues and zooms out to the globe. Back goes home. The "speak, friend" door is kept for another easter egg (Laurie: "save the whole speak friend doorway for another thing").
- **Turns:** left to right, gaps 420 ms (were 750, outward from the chosen one); Uncle Lol's turn 1.6 times faster; Leilani leaps 90 px and rolls once, eyes going round with her. Whole turn about 3 s. Lottie timings informed this only.
- **Family in the big sky:** 15% bigger about the foot of the screen, softer (drawn from a picture a fifth of the size), lifted by the sky's light. Dust motes go dull and small inside their shadow.
- **Campfire:** lit whoever opens the sky, at any hour (it only lit when someone was chosen).
- **"back to" chips:** the glow and fill use the app's own one or two colours, read from its icon, as a gradient; dark words on light colours.
- **Toad:** green #46D85A (design 026).
- Frames during the globe flow: median 46 ms, 99th 300 ms (the reskin). Not yet tuned.
- Not built yet: the realistic globe (research in `specs/research-2026-12-18-realistic-globe.md`; NASA textures need Laurie's OK, 3.9 MB), clickable cities that re-enter the big sky, the runes-round-a-circle door, Laurie's HD moon (saved privately in `design/moon-from-laurie/`, EXIF stripped).

## 030, 18 Dec 2026 (on the stick, not committed; backup `/Volumes/OWC-SSD/claude dumping/gra-phene-030-real-globe-2026-12-18.apk`, 1,385,377 bytes)

From Laurie's notes on 029 ("the globe is clearly a separate asset ... I want this to be a really immersive thing"). Checked on the stick; 0 crashes.

- **Up three times anywhere on the day's graph** (not only at now).
- **The family and fire no longer turn with the stars;** the stars' turn slows to a stop as the world arrives, so nothing turns two ways.
- **The circle of the sky draws in to the globe while the rainbow runs round it** (one line all the way), ending big and centred (radius 430 px), the whole of it on screen.
- **The real Earth** (`Globe.java`): NASA Blue Marble (December) by day, Black Marble lights by night, credit NASA Earth Observatory. Lit by today's sun with a soft dusk; lights twinkle gently on the night side (2.4 steps a second, small change: safe). Clouds: an imagined base map (`tools/bake_globe.py`), made real over the 15 cities from their weather (thick where overcast or wet, cleared where clear); they drift east at 24° a minute. Drawn by the processor into a 440 px picture, only when something moves; at rest median 7 ms a frame.
- **No text panel and no instructions.** A soft light on the chosen city, with its name and weather beside it for six seconds after arriving or moving (data age still shown when over an hour old). A thin blue air halo and a warm glow on the rim nearest the sun.
- Left/Right turn the globe to the next city; Up/Down move the hour; Back returns to the big sky.
- APK 1,385,377 bytes (+155 KB for the three maps).
- Frames during the way in: median about 50 ms, 99th 150 to 250 ms (the reskin and the lock). Not tuned.
- Design brief: `design/to-design-chat/2026-12-18-immersive-globe/BRIEF.md` (package 3).
- Not built: OK on a city to enter that city's big sky (needs the sky to take any place, not only Bristol); Back as the reverse of the way in; the July map for northern summer.

## 031, 18 Dec 2026 (on the stick, not committed; backup `/Volumes/OWC-SSD/claude dumping/gra-phene-031-wipe-moon-2026-12-18.apk`, 1,406,924 bytes)

From Laurie's notes on 030. Checked on the stick; 0 crashes.

- **No pixels in the plain way in.** The Earth is uncovered by a clockwise wipe from 12 o'clock, led by a soft band of grandad's seven colours whose tail melts in (a SweepGradient). It replaces the scattered blocks and design's ordered block sweep; Laurie: "I do not like the pixel effect". The crack's flash and split rings are off in the plain way in. Fixed a bug: a 360° arc is drawn as nothing, so the Earth vanished at the end of the wipe.
- **Clouds** (`tools/bake_globe.py`): crisper and wispier (more fine detail, stretched east-west, warped), never pure white (top 84%, drawn at 82%), thinned near the poles. Over the 15 cities the real weather now chooses how much of the cloud's own shapes show, rather than painting a soft blob.
- **One thing turns at a time:** the stars come to rest before the wipe, and the clouds no longer drift (the drift read as the globe turning back).
- **Going to a city** is a 2.8 s sine (was 1.2 s); the name and weather wait until the turn has settled.
- **Laurie's moon** is the sky's moon (home screen and big sky; Life's moons untouched). `tools/bake_moon.py` cuts the disc out of her photo by fitting a circle to its edge, takes out its light row by row, and keeps only the ground; the launcher lights it with tonight's phase. `res/raw/moon_photo.jpg`, 128 px, about 7 KB. If the photo is not hers, the build must stay private (it is).
- Frames during the way in: median 48 ms, 99th 150 ms.

## 032, 18 Dec 2026 (on the stick, not committed; backup `/Volumes/OWC-SSD/claude dumping/gra-phene-032-dust-memory-retro-2026-12-18.apk`, 1,408,923 bytes)

From a full QA walk of 031 (every screen; 0 crashes) and a mock client session (`design/to-design-chat/2026-12-18-client-session-031.md`).

- **Dust motes draw at 30 frames a second while they drift and 15 as they settle**, not 60. They still drift for 45 s after a key and settle over 30 s (Laurie's look, unchanged). Measured 10 s after a key: 359 frames (was about 600); at rest after 95 s: 9 frames in 10 s.
- **The globe's maps are let go when the world closes** (about 9 MB) and load again on the next visit. A second visit tested: works.
- **Retro games cards** from the USM session: the nine cards now cover 38 more machines, and N64 is set up (their GridView change, four lines). Not yet tried with a real game on the stick.
- **Found, not fixed:** graphics memory (GL mtrack) rises to about 150 MB at the first big-sky visit and stays while gra-phene is in front (total PSS 68 MB at start, 230 to 265 MB after the sky). It is the drawing cache, capped, not a leak; it is freed when another app opens. Cutting it means fewer full-screen pictures in the sky.
- **QA findings still open:** the moon sits on the "Capella" label in the big sky; a pale yellow triangle in the corner of Dillian's empty shelf; moon 70% lit in the big sky vs 67% in Life; unfocused tiles show no names.

## 033, 18 Dec 2026 (on the stick since 20:53, installed asleep and not yet opened there; not committed; backup `/Volumes/OWC-SSD/claude dumping/gra-phene-033-real-skies-2026-12-18.apk`, 1,343,455 bytes)

Laurie's real skies, all of them (specs/057). Her 49 captures were stitched on the Mac into level 360° panoramas (`tools/sky_stitch.py`); 43 worked, and 6 use another layout and were skipped. Each frame's gravity reading gives which way is up. The HDR merge uses the sRGB curve for all three channels, because Debevec put rainbow bands round the sun. Twelve were picked: the sun high, low or on the line, by clear to grey. They were cut with the trees taken out (`tools/exr_clouds.py v2`) and are 72 KB of WebP, replacing the five old strips (the wet one stays). `Skies.java` now picks the two nearest skies by cloud, within the two nearest lights by the sun's height. A photographed sun is laid under the sun on screen. The made-up warm tint is gone; only the darkening toward night stays. The globe maps are now WebP (105 KB against 163 KB, PSNR 40 to 49 dB). The APK is 65 KB smaller than 032.

Checked on the virtual telly:
- 0 crashes;
- the big sky at 12, 50 and 100% cloud, against 032;
- the day view;
- the globe.

Not yet checked:
- on the stick;
- frames per second;
- memory with all strips loaded.

Seen: tonight's real drizzle greys the air over any painted sky, so the real skies show most on a dry day. Old strips: `/Volumes/OWC-SSD/claude dumping/sky-strips-v1-backup-2026-12-18/`. Globe JPEGs: `globe-jpg-backup-2026-12-18/`.

033, virtual client review (19 Dec 2026, about 11:45). The first set of screenshots was of the first Up, the day line. There the upper air is held back on purpose (the `pool` in `GridView.daySky`) so the white clock keeps 7:1, and the sky came out at about half its brightness. The client read that as "buried". In the true big sky (Up twice: `design/033-real-skies-big-sky.jpg`), the photographs show at full strength, and clear, broken and grey read apart at noon, low sun and dusk.

Raised and left as they are, for Laurie to decide:
- The held-back air on home and on the day line (the house's clock rule).
- The dust motes read as stars in daylight.
- At dusk with a clear sky, the launcher's own orange horizon air sits under the blue photograph and can look like a seam.
- A few dark smudges low in the grey strips.

No code changed from the review.

033, Laurie on the dust motes (19 Dec 2026): "Keep them". They stay in daylight.

## 034 to 037 (19 Dec 2026, Laurie's live QA on the stick)
- 034: real skies off (`Skies.ON`); the circle no longer rolls (`LEILANI_ROLL`); campfire only at night; big-sky words off (`BIG_WORDS`); shelf tiles start at 55% of the iris.
- 035: no soft family (`FAMILY_SOFT` false), so the same sharp shapes go in and out; switcher chips are one colour (`CHIP_APP_COLOURS`); with the emulation session's Football games tile.
- 036: turn stagger 200 ms (was 420), each turn at its own speed; a quarter of the motes in the big sky; a glow round the family's feet.
- 037: **stargazing**. OK on a starry big sky pushes in past the family. Left and Right hop between the named stars, the Pole Star and the planets, each with a line (written from memory, not checked against a catalogue). OK opens the Earth, which now lives here; Back goes home. Up three times is gone. A clue, "OK · stargazing", shows on the starry big sky. A moon- or sun-coloured halo is behind each body in the big sky.
- Stick storage: the eight switched-off BozosCorp apps were rolled back to factory versions and kept switched off, and caches were trimmed. Free space went from 681 MB to 1.55 GB. Backup and undo: `/Volumes/OWC-SSD/claude dumping/bozoscorp-updates-backup-2026-12-19/`.
- 037b: no toads or wand when an app opens (`Bonk.TOADS_ON`); the crack and doors stay.
- 038: by day the family huddle nearer the middle and a little closer; they hop out to the sides as the fire comes in. Stargazing: nothing rotates; Up and Down hop too (Down no longer leaves); stargazing ends if the time is day (the glitch Laurie found). The clue is now a slow-breathing star on the hidden sun's ring, with little stars rising and "OK · look up at the stars".
- Idea (Laurie): myths about the stars from different cultures, popping up in stargazing. A note only, not built.
- 042: Menu on the people screen opens the life panel again (it had been acting as OK). Back closes it.
- 043: the made sky is off (`Skies.PROC = false`; Laurie: "The clouds are just awful. Just turn them off for now"). Clear sky, no clouds.
- 044: Retro games in Laurie's order (PlayStation 1, N64, Dreamcast, PC games, Handheld / Jaguar, 8-bit, 16-bit, Arcade, The Shard); it opens on PlayStation 1. Cards keep their place in `Apps.MACHINES`; `POS_CARD`/`CARD_POS` set where they sit.
- 045: no gap on a shelf: a later group that fits whole into a hole on an earlier line goes there (Settings moves up to the top right). With a floating picture up the first line is shorter and the tiles make room again. Menu: the stock quick-settings panel cannot be opened by an app (its screen is not exported; tried by name, by action and by broadcast), so Menu keeps opening gra-phene's own life panel.

## 046 (21 Dec 2026, evening): the controller steers the comet, and a lost comet can be caught

Laurie lost the comet at 333 % and asked for joystick control and better ways to steer it.

- **Left stick steers** (Nintendo Pro Controller). Past a quarter of its travel it sets the aim; past half it also pushes, up to three times the remote's held OK at full travel. L and R are slower and faster; + is Menu (Earth). The stick is swallowed while stargazing so the system does not also turn it into arrow keys.
- **Tap OK in open space: catch a star.** A tap on a bound comet still lets go. A tap on a free comet flies it to the lit body the aim points at (within about 35 degrees), else the nearest; the Sun always counts. Nothing on screen says so (Laurie: no instructions).
- **The studio's comet** (`design/from-design-chat/2026-12-21-stargazing-and-small-text.md`, answers 1 and 2; `GridView.STUDIO_COMET`, false brings the old one back). A flat cream head with three soft rings and a green tail in four steps; the tail's length is the speed (60 to 200 px). Letting go draws one ring, once. The strip has no words: a small comet between two pairs of chevrons, for 4 s after the speed changes or the comet is let go, then nothing. The Earth is a small blue disc where it really is; out of view it becomes a sign at the screen's edge with a chevron, three dots and "near", "far" or "very far".
- Not built from that answer yet: edge signs for the comet's target and the moon, the single label face (answer 3), the playing picture's rules (answer 4), the voice bar (answer 5).
- **Why the comet was lost** (checked by simulation, `tools/CometTest.java`): a free comet keeps its speed for ever, on purpose. Speed only plays the same path faster: 60 s after a release it is 3,422 px out at 35 %, 7,829 px at 100 % and 21,343 px at 333 %. The camera follows the comet, so the stars leave the screen, not the comet.
- **Withdrawn:** a change made earlier the same day that divided the release kick by the square root of the speed. It was wrong: above about 108 % a tap-release fell straight back to the Sun, and at 35 % the kick was bigger (506 against 299). It was on the stick for about an hour. A test now checks release at five speeds.
- Not checked by a person with the controller in hand. Checked on the stick by sending stick positions from the Mac with `adb shell input joystick motionevent MOVE <x> <y>` (each from -1 to 1): the aim arrow follows the stick and goes when it is centred. Thrust strength was not measured that way. `sendevent` to the controller's device is refused on this stick. The tester's notes: `specs/qa-stargazing-2026-12-21/LOG.md`.
- Seen: the controller's right stick rests at about a third of its travel on one axis (drift or not centred). Nothing uses the right stick.
- Found: the small playing picture is the YouTube app's own window, drawn by the system (bounds 1424,54 to 1808,270). gra-phene cannot hide or move it, so the studio's answer 4 ("hidden while stargazing") cannot be built as written. What can be built: star names keep clear of that rectangle (`HomeService` already knows it).
- 046b (19:52): an OK tap is timed by the key's own down and up times. The tester found a tap made within about 3 s of a speed press did nothing at 333 %; the likely cause is the tap being handled late and read as a hold. Menu on the Earth view goes back to the stars (there was no way back but Back, Up, Up, OK). Neither is checked on the stick yet: two sessions pressed keys at once and the stills were mixed.
- 046c (built 20:05, NOT on the stick: the tester has it): the sky keeps its names while a named star shows its big name. All names used to vanish for about 10 s then (`flightControls` skipped `drawSkyLabels`); now only that star's small name gives way. From Copilot's handover of 21 Dec. Not seen on a screen yet.
- Open, for Laurie: the studio's strip has no percentage; Laurie had asked for the pace with small icons by the controls. `GridView.STUDIO_COMET = false` brings the worded strip back.
- 046d (on the stick 20:12): **the rainbow comet is back** (Laurie, of the studio's flat green one: "you've seemingly destroyed the look and feel of the comet"). `GridView.STUDIO_COMET_BODY = false`. The wordless strip stays (Laurie: "Keep it wordless"); its small comet is now the same rainbow wisp, its length the pace. The Earth's disc and edge sign stay. Includes 046c. Rule for next time: a studio answer that changes how the comet or the cast look goes to Laurie as a picture before it goes on the stick. Copy of the build it replaced: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-21-2010.apk`.

## 047 (21 Dec 2026, about 21:30): the comet cannot leave the screen

- From the QA video (`specs/qa-video-2026-12-21/ANALYSIS.md`): at 333 % with the joystick held full the comet was off the screen for about 6 s. The camera's glide closes 12 % of the gap each frame, and a fast comet outran it. Now, whatever the glide leaves outside a box 240 px in from the sides and 180 px from top and bottom, the camera takes at once.
- Checked on the stick: 333 %, let go, joystick full right for 7 s, six stills 1.2 s apart and one 6 s after centring. The comet's head is on screen in all seven, near the right side.
- Not fixed: a comet let go at 333 % still flies into empty sky ("very far", no names). The other faults in ANALYSIS.md are open.
- Copy of the build it replaced (046d): `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-21-046d.apk`.
- 047b (on the stick 21:06): **named flights end beside the star.** Seen on the stick: after "pollux" the big name showed while the comet swung hundreds of px away, off the screen (a comet caught at speed kept a long ellipse). Now, while the comet is bound to a star and nobody is pushing, the outward part of its speed is eased beyond 140 px, so each swing reaches less far; nothing snaps. The camera's safe box now counts for a caught comet too. Checked on the stick at normal pace: "pollux", "betelgeuse" and "sirius" each ended with the comet beside the star and its big name (about 26 s after the word at 35 %). "saturn" showed its name with the comet beside it, but a still 18 s later had the comet near Orion: not understood. `CometTest` now checks a named orbit stays bound and within 300 px once settled. Rollback copy of 047: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-21-047.apk`.

## 048a (built 21 Dec 2026, about 21:40; NOT on the stick: Laurie is playing on 047b)

- **Big names stay.** Laurie: "I want the text about an orbiting thing to stay on until we've orbited 3 more things, and then they start to disappear." A body's big name used to go after 10 s. Now the newest three orbited bodies keep theirs, and the fourth fades over 1.2 s when a new one is orbited. Any star or planet the comet orbits gets one (before, mostly only spoken ones); the Sun only when named. A kept name that is off the screen is not drawn; only the newest shows an edge arrow.
- Not seen on a screen. Known risk: more big names on screen at once means more of them sitting on small names (already a fault). The built file waits at `/Volumes/OWC-SSD/_unsorted/claude dumping/gra-phene-048a-not-installed.apk`.
- Laurie's brief for what comes next: `specs/048-family-comet.md`.

## 048b (on the stick 21 Dec 2026, about 22:05)

- 048a went on the stick at about 21:50 and showed its known risk at once: three full big names sat on each other and on the small names (`specs/qa-048b/before-048a.jpg`).
- **Fix:** only the newest big name keeps its lines of facts. Older ones shrink to the name alone (60 px to 40 px over 0.6 s). Each big name picks a side of its star that is on screen and on no other big name, and keeps that side. A small name whose place is under a big name waits out of sight.
- **Checked on the stick:** five stars named in turn (Pollux, Betelgeuse, Sirius, Capella, Procyon), a still after each: `specs/qa-048b/after-048b.jpg`. No big name sits on another; Betelgeuse's went once three more had been orbited. Still seen: "Orion, the hunter" close under Betelgeuse's name; the Earth disc over one line of Capella's facts. Movement between stills was not watched.
- Built from committed work plus this change only: two other chats had unfinished edits in the same file, so the build was made from a clean copy. The built file: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-2026-12-21-048b.apk`.

## 049 (on the stick 21 Dec 2026, 21:38)

- **PlayStation shelf** (from the PlayStation chat, commit `2f86761`): games of one series stand as a stack of jewel cases; OK fans the stack out on an arc with the shelf blurred behind; the shelf is ordered by genre; OK on a second game while one is being fetched puts it in a line.
- **Sam is a grown-up** (Laurie, 21 Dec: "Sam is 40 years old"): his football games no longer count as a child's.
- **Checked on the stick, with the real covers:** the shelf, the Crash stack fanning out (7 cases), moving along the fan, Back to the shelf: `specs/qa-stacks-2026-12-21/6-on-the-stick-049.jpg`. Stargazing was not re-walked on this build; its code is unchanged from 048b.
- **Slow:** over that walk, half the frames took 97 ms or more (about 10 a second), 636 frames. Laurie's mirror window was running, which takes about 1.5 of the 4 cores, so the true figure is better than this and unmeasured.
- **Not checked:** fetching several games in a line from the Shard (nothing was fetched), disc labels, the genre calls.
- Seen: the fan's last case runs off the right edge at 7 cases; a genre label ("Adventure") sits tight between two rows.

## 050 (built 21 Dec 2026, about 21:50; NOT on the stick: it is full)

- **The family's spring.** From the study of Laurie's films: every landing settles at 2.0 swings a second, dying away at 2.0 a second, first a little smaller than rest and then over; 5.5 % for a shape, 1.8 % for the circle; even in both directions. Used when the choice moves to a person on the home screen, and on the two touch-downs of the now-and-then jump. `GridView.FAMILY_SPRING` switches it off.
- **Not seen anywhere.** Three installs failed without my noticing ("not enough space"); the measurements I took were of build 049. The stick still runs 049.
- **Why it is full:** six PlayStation games (about 2 GB) arrived between 21:43 and 21:47. Free space is about 250 MB; the stick refuses installs under 10 % free (516 MB).
- **Slimming done first (21:45):** every app's cache cleared, loose test pictures and recordings, the shop's ad-picture cache, a leftover speech model and emulator part in the test folder (copies are on the Mac). That freed about 360 MB before the games arrived.
- **Seen on 049 and unexplained:** the home screen draws 20 to 40 frames a second at rest at night. "At rest, zero frames" is not true there.

## 050 is on the stick (21 Dec 2026, 21:55)

- **Low-space limit lowered** on Laurie's yes ("Lower the limit"): `adb shell settings put global sys_storage_threshold_percentage 3` (was 10). Undo: the same line with 10. The stick had 249 MB free, under the old 516 MB limit, so it refused installs.
- **Installed and proved:** the file on the stick and the built file have the same fingerprint (sha256 begins `f8583ca91565568a`). From now on every install is checked this way.
- **The spring, measured on the stick** from a recording, the choice moving to Uncle Lol: the shape's area went 6.6 % smaller, then 4.7 % over, then 1.8 % under, 1.0 % over, 0.9 % under, and still. The formula predicts 8.0 under, 5.1 over, 3.2 under, 1.9 over, 1.1 under. Same shape; the recording is coarse (the stick draws about 10 to 15 frames a second while it records). Not judged by eye at three metres.

## 051a: on the stick, 21 Dec 2026, 23:47 (voice words and star names)
- **Install proved:** the stick's file and the built file have the same fingerprint (`7e8239857d210ed9`). Rollback copy of 050: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-21-050.apk`.
- **Star names:** four stars carried a neighbour's name (found against design's catalogue). Now Aljanah, Zubeneschamali, Nunki, Pherkad. All 78 matched stars within 0.01 degrees.
- **Voice:** "Orion", "the Plough", "Cassiopeia", "the Twins", "the Lion", "the Swan" (and "big dipper", "gemini", "leo", "cygnus", "hunter") go to the shape's chief star. One short stray word after a name is forgiven.
- **Tested on the stick's own ear** with 96 synthetic clips (8 Kokoro voices, 12 words, a little room noise): 68 of 96 word-for-word before. After: Orion 8 of 8 (was 0), the Plough 8 of 8 (was 0). Still weak: Betelgeuse 5 of 8, Capella 5 of 8. No real voice and no child's voice was tested.
- **Not checked:** that saying "orion" flies the comet to Betelgeuse on the stick (the still was taken but not looked at).
- **Rest, measured on the stick with the mirror running:** home screen 214 drawings in 10 s one minute after a key, 12 in 10 s at 2.5 minutes, 433 in 10 s at 3 minutes. Read from code by a helper: dust drifts about 75 s after any key or return, and a flare runs 15 s every 4 minutes. So the home screen is rarely at true rest.
- **Stargazing with the mirror on:** 44 ms a frame in orbit (about 23 a second).

## 051b: on the stick, 22 Dec 2026, 01:35 (the Earth marker gone)
- **Install proved:** stick and built file share the fingerprint `71438ef9388b3e6c`. Built from committed work only (`a249b0a`). Rollback copy of 051a: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-22-051a.apk`.
- **Changed for the eye:** the blue and green Earth marker and its edge sign are not drawn in stargazing (`EARTH_MARKER = false`). Menu still flies home.
- **Also inside, all switched off:** family beads, scouts, world sky names, cloud-height wind. The weather question now asks six more fields.
- **Seen on the stick:** saying "orion" flies to Betelgeuse and shows "Orion, the hunter"; no marker; no crash. Picture: `specs/qa-earth-marker/5-on-the-stick-orion-no-marker.jpg`.
- **Faults seen in that picture:** Betelgeuse's three lore lines sit on top of Orion's joined lines; the comet's head rests on the last letter of "Orion, the hunter".
- **A first install failed safely:** a copy made with `git archive` has no signing key (the key is not in git), so the build made a new key and the stick refused it. Copy `app/graphene-ec.keystore` into a clean copy before building.

## 001B candidate 3: on the stick, 22 Dec 2026, 03:18 (Laurie: "install the new version on the stick and test it")
- **Install proved:** stick and built file share the fingerprint `adb94693dbc8ff3d`. Built in a scratch copy from `6bb358e` with these turned on there only: family beads, scouts, the leap, cloud wind, cards that step aside. World names are on in the commit. Earth marker off. Rollback copy of 051b: `/Volumes/OWC-SSD/_unsorted/claude dumping/stick-rollback-2026-12-22-051b.apk`.
- **Tested on the stick, 03:18 to 03:27, no mirror running, no crash:** home at rest, the way in twice, eleven flights by typed word, Menu to the Earth, Back home, the day line scrubbed.
- **Measured:** home at rest 15 ms a drawing (210 drawings in 10 s, one minute after a key). Stargazing 44 to 53 ms a drawing, every one slower than a screen refresh; the launcher used about half of one core's share (55 %). Memory 225 MB. CPU 52 °C, GPU 37 °C, skin 37 °C at start and end (the reading did not change; it may be cached).
- **Seen working:** the leap from the fire (film strip `specs/qa-001B/c3-stick-leap-strip.jpg`), beads in their own colours, world lines in several tongues, cards stepping aside, Sirius below the horizon.
- **Faults seen:** the leap's shapes overlap and have no eyes; "the Twins" label prints across Pollux's and Castor's card text; the comet's head can sit on a card's underline (Dubhe); stargazing is 4 to 5 times slower than the 9 to 12 ms measured on 20 Dec, cause not found.
- **Not tested:** Laurie's voice (asked for two names; nothing was heard in 45 s), the PlayStation fan's speed, a controller.
- **Film:** `specs/qa-001B/c3-stick-3min.mp4` (3 minutes, small copy); full size on the OWC drive beside the candidate.
