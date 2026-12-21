# 039: the look, night of 14 Dec 2026 (Laurie's notes while watching the virtual telly)

All on the stick as build 57,865 bytes (installed about 04:12, behind a film; test 10 of 10 on the virtual telly).

| Her words | What changed | Where |
|---|---|---|
| "We don't want these panels to have the names only ... use symbols ... communicate what the app is" | Each known app wears a sign drawn in code: clapperboard, play screen, four keys, radio mast, record, singing face, ball. Not logos. Grey with "not installed" when absent. A stopgap; the family of signs is handed to design (`design/to-design-chat/2026-12-14-panel-signs-brief.md`). | `GridView.appSign`, `sign` cases 10 to 16 |
| "bring back in the awesome retro console stuff" | Arcade, 16-bit, Handheld and The Shard are tiles on the shelf again; each opens the Consoles screen on its own machine. | `Apps.TILES`, `GridView` |
| "the shadows should be lower still" | The shadow is now under the name (138 px below the body's foot), and it falls away from the sun. My reading of "lower"; easy to move. | people drawing |
| "the clouds that are outside of the beam of the sun should be less lit up" | A cloud near the sun's place on the line is bright and warm; the rest, and all of them at night, are dim grey. | cloud loop |
| "the beam of the sun should shine off of everything", then "take off the shine ... or do it really subtly" | A 4 px, faint warm edge on the sun-facing side of each body, by day only. | `GridView.rim` |
| "there should be some idle animation on the characters" | On the people screen one character blinks every 4 to 8 seconds, each in turn, for three minutes after the last key. Then stillness. | `idleLife` |
| "the virtual telly and the stick are more aligned" | YouTube (SmartTube), PC games (Moonlight) and Bandcamp are installed on the virtual telly from `apk-shelf/`. Stremio would not install there (it needs a split the shelf lacks), nor RetroArch (32-bit). | emulator only |

## Changed rule, to be confirmed by Laurie
"At rest, zero frames" now means: zero once idle life has ended (three minutes after the last key). During those
three minutes the people screen draws about one frame a second. `tools/telly_test.sh` allows up to 26 drawings in
its 20 s rest; `tools/still_check.sh` checks the true stillness afterwards. Not yet measured: what this does to the
chips' temperature.

## A test tool
`adb shell am broadcast -a tv.graphene.TELL --ei pretend 420` runs the sky (not the clock) 420 minutes ahead until
the launcher restarts; 0 puts it back. Only adb can send it.

## The sentinel (her words: "putting things on the stick that actually monitor and destroy BozosCorp awfulness")
`stick/sentinel.py` reads the stick over adb and changes nothing. First run, 04:00: Kids, Luna and the profile
picker still off; **the stock voice app is on again** (known: it comes back at every restart). In 24 hours, 18
BozosCorp apps moved 103.9 MB of 7.6 GB; the two largest were `whisperlink` (68 MB) and `device_remote_config_sync`
(29.5 MB). Report: `stick/sentinel-2026-12-14-0405.txt`. Not built: showing this on the launcher; switching
anything off (needs Laurie's word for each new name).

## Stillness, measured 14 Dec 2026 (virtual telly)

`tools/still_check.sh`: 1 drawing in 50 s after the idle blinks ended (the clock's minute). Pass. Heat on the stick with idle life: not measured.

## The shapes' own characters, 14 Dec 2026, about 12:15 (Laurie: "refer back to the original design to see how the eye should be positioned ... encode the characters of the shapes a bit more")

Source: `design/from-design-chat/2026-12-13-eyes-and-triangle.md` (measured from her films by the design chat) and `design/motion-sheets/measurements.txt` (measured 3 Dec).

Built:
- **Eyes:** a tall oval 11 x 27 px (was a round 18 px dot), the pair 28 px apart (was 44), shutting to a wider dash. `EYE_RX`, `EYE_RY`, `EYE_GAP`.
- **Triangle:** the square cut corner to corner, standing on one point with the right angle uppermost (`tri()`). Its eyes sit high, climb toward the far corner and lean about 9 degrees (one turn for both; the note measured 7.5 for the lean). Its shadow sits by the point.
- **Blink rhythm by shape** during idle life: of every twelve blinks the circle takes 5, the triangle 3, the square 2 and the quarter-circle 2 (`IDLE_WHO`). In her films the circle blinks about every 2.5 s, the square about every 6.5 s.
- Verified on the virtual telly: picture `design/shots-2026-12-13/v29-measured-eyes-standing-triangle.png`; telly test 10 of 10; APK 59,665 bytes. On the stick since about 12:20, not seen on its screen.

Not built yet (her films show them; each needs motion work in `pose()`):
- The triangle rocking on its point at rest (her stairs film: about 2 swings in 18 s; her teachers film: 6 small swings in 28 s).
- The triangle's long squints (eyes shut for 10 to 48 frames before a jump).
- The hop and the turn in the air still assume the old flat-based triangle; they pivot on the box, not the point.
- The small shape before a person's name and the wipes still use round eyes.
- Guess, per the design note: how thin ovals read at three metres.

## Afternoon of 14 Dec 2026, about 13:30 (Laurie's notes after seeing the standing triangle)

Built, telly test 10 of 10, APK 66,117 bytes, on the stick behind YouTube (not seen on its screen):
- **Shadows off** (`SHADOWS = false`): the names and shadows were "interacting ... feeling a bit awkward".
- **The triangle has two states.** Neutral: it sits flat on a short side, in the same box as the others. Chosen: it tips up onto its point with a small overshoot. One rigid turn of 82 degrees; the shape never changes. `triStand`, `triAt()`.
- **Chosen with OK:** the triangle goes over backwards once in the air; the circle spins once. Rigid turns during the existing 750 ms hop.
- **Sleepy eyes gone.** Two causes: the person last on rested half shut, and a watcher's idle blink lost its shut frames, leaving only half-open ones.
- **Into the corner:** the eyes now shrink in step with the body as ovals and round off into the mark's dots (they used to jump to round dots at the start).
- **Now.** Up from the top row lands on the sun, and its note starts "Now". Left and Right follow the line as drawn (sunrise, now, sunset in today's order). Up from the sun reaches the moon when it is up.
- **Consoles screen:** six of her 32 x 32 console pictures (arcade, 8-bit, 16-bit, handheld, 32-bit, 64-bit) drawn six times larger with hard edges on a pale plate. `res/drawable-nodpi/c0..c5.png`, 3,235 bytes of pictures. Who drew the pack is not recorded in the kit: private stick only, never published. This sets aside spec 035's "generic forms only" on her word. PC classics and The Shard keep drawn signs. Picture: `design/shots-2026-12-13/v31-consoles-with-her-pictures.png`.
- Budget: Laurie, 14 Dec: "Maybe 42 megabytes is our true ceiling for now." The old ceiling was 64 KB; this build is 589 bytes over it.

Not done: the four console tiles on Uncle Lol's shelf still use drawn signs; clouds still uniform; the joined-shapes animation (held for the code screen); the "now" note covers the date on the people screen.

## Later on 14 Dec 2026 (about 14:30): her sky as a picture, and the opening from the real pose

Built, telly test 10 of 10, APK 151,311 bytes, on the stick behind YouTube (not seen on its screen; drawing time on the stick NOT measured).
- **Her sky pictures.** Nine of her photographs, each a band round the horizon (1024 x 198 WebP, about 9 KB; 86 KB with the tenth, which the launcher does not know yet), in `res/drawable-nodpi/s0..s8.webp`. `backdrop()` lays the chosen one across the whole screen behind the day line, turned so its own sun or moon stands over ours, faded above and below; made once per sky or per 8 px of the light's travel, then one plain copy a drawing. Alpha 150 by day, 215 under the moon. Memory: one 1920 x 300 picture, 2.3 MB. Virtual telly PSS 33.7 MB with it.
- **The opening starts from the shape as it rests** (Laurie: "always transition from where the character's shape has ended up after its animation"). The triangle's cut-out is now the standing triangle itself, about its own middle (`TRI_V`, `irisCX`), not a tidy upright one. The other three already matched.
- Pictures: `design/shots-2026-12-13/v32-her-sky-pictures-day-and-night.png`, `v33-backflip-then-opening-from-standing-triangle.png`.
- **Rive's GPU renderer** (helper, web only, 14 Dec): official figure still 2.32 MB download / 6.0 MB installed for ARM-v7a, needs Kotlin, AndroidX, Compose, Volley, libc++_shared. "GPU Canvas" is an extra layer on top (experimental on Android, Compose-oriented), not a smaller runtime. Unknown: which drawing path the stick's GPU would get, RAM, whether it rests at zero frames, what a bare C++ build weighs. Amendment 36 stands.

Open: the drawn cloud signs sit on top of real photographed clouds; the picture's trees do not line up with the drawn skyline (the line is squashed about four times); the tenth sky (cd2c89ac) is not in the code.

## Evening of 14 Dec 2026: light not pictures, a wake for each shape, yesterday and tomorrow

Laurie on the photographs behind the day line: "taken it a little bit literally ... a bit of a misnomer to just slap on the horizon like that ... deeply read the EXRs for the resplendent beauty and encode it into our APK." Built; APK 74,866 bytes; on the stick behind YouTube (not seen on its screen). Telly test 10 of 10 on the build before the yesterday/tomorrow hint; the hint build was photographed only.
- **Photographs out** (`app/kept-out/sky-photos/`, not in the APK). **Light in:** `SKY_GLOW`, 288 colours a sky (36 directions x 8 heights), made by `tools/exr_light.py` from the sky-only renders of her EXRs, blurred until no object survives. `backdrop()` spreads the lower five heights soft and wide behind the day line, turned so its light stands over ours, dying away on the ground below. No hard line. This is a first reading; a deeper one (fitted light, cloud statistics, per-sky numbers) is being measured in `exr-skies/light-read-2026-12-14/`.
- **It answers to the weather:** thinner as real cloud thickens; her overcast day shows when the weather says over 85 % cloud by day; nothing at all on a moonless night.
- **Each shape wakes its own way** over 620 ms, slow in and out (Laurie: Dillian's was "far too abrupt. There isn't an equivalent animation for the other characters"): triangle tips up, circle rolls in 50 degrees, square rocks 7, quarter-circle rocks 8. Rigid turns. The telly test's "move right" allowance went from 16 to 48 drawings for it (measured 37 to 38).
- **Life and toad buttons on the left**, music after them ("weighted to one side").
- **Yesterday and tomorrow:** on the people screen the day line carries on past both ends and fades; yesterday's sunset and tomorrow's sunrise stand on it, faint. Picture `v36`.
- Pictures: `v34-her-skies-as-light-day-and-night.png`, `v35-each-shape-wakes.png`, `v36-yesterday-and-tomorrow-hint.png`.

Research (helper, web, 14 Dec): compact sky encodings. Recommended for us: keep a small grid but store the sun or moon apart as its own record (direction, colour, glow size); or a Lalonde-Matthews style sun-plus-sky fit of about 50 bytes a sky plus two cloud numbers; spherical harmonics only as a soft wash. PCA across ten skies saves little.

Open: YouTube stops on Home (SmartTube's own background-play setting; the stick does have picture-in-picture: not changed, hers to say); a visible app switcher (only hold-OK exists, spec 017); the wizard on screen; drawn cloud signs still uniform.

## Midday of 14 Dec: two rounds of review, and what changed
Build 77,782 bytes. Virtual telly: 10 passed, 0 failed (one earlier run failed 3 of 10 while the telly reported no
window in front; the rerun on the same code plus one line passed; cause not found). On the stick since about 12:31
and seen there by screenshot. Draw time of the sky picture on the stick: not measured.

Round one (motion, light, sofa) and round two (the same three plus engineering), each reading pictures and code.
- **Light.** Layered and baked once into one picture (`backdrop`): colour wash, overhead-to-horizon gradient, a bloom
  at the real sun or moon, haze on the line with a light side and a far side from each sky's two measured horizon
  colours (`SKY_SIX`, from `exr-skies/light-read-2026-12-14/light.json`), faint rays under broken cloud. No hard
  line. Laurie: the strip was "battling with the rest of the design" and should be "most powerful in the middle of
  the sun": it is now drawn at about half strength and falls to a third far from the light. Not made on a moonless
  night. Verified by picture only for heavy cloud at midday; dusk, clear, rain and moon are judged from code.
- **Clock.** Iridescent glass in the stick's own serif (four passes of the glyphs; redrawn only when the minute
  changes). Choosing the time shows the word "now". Laurie's font ideas, IM Fell English and Special Elite, are not
  in: waiting on her yes to download them.
- **Date.** 38 px, full ink, soft shadow (was 3.3 to 1 on the new light). Hidden while the sky's own line shows.
- **Waking.** Ease-out-back with real overshoot; the triangle 700 ms, others 560 ms, body 150 ms after the colour;
  square and quarter-circle rock on the corner that is down and counter-rock 2.5 degrees; the circle rolls 28 degrees
  over 37 px; the one left behind falls back with gravity in 300 ms. Eyes stay in the opening hole until it is wider
  than the body.
- **Engineering fixes.** The triangle's eye lean no longer leaks past crossed eyes; stale `fromCol` cleared; the
  voice test's home-network check now matches whole addresses only.
- **Open from the reviews.** Eyes shut during the flip; day-line marks "8" and "4"; bottom-row labels; empty-shelf
  wording; the fake sky (`pretend`) shows no tag on screen; yesterday's and tomorrow's marks reuse today's times.
  Overlaps and the visible app switcher: spec 040. Vegetable basket: spec 041. Three tellies: spec 042.
- **Tools.** `tools/lattice.py` reports the source files as atoms and bonds ("Not yet graphene": GridView 11 bonds).

## Afternoon of 14 Dec: build 101,900 bytes
Virtual telly (nanotube): 10 passed, 0 failed. Installed on the stick behind YouTube at about 13:10; not yet seen
on the stick's screen (the 92,659 build before it was seen there). Specs: 040 overlaps and switcher, 041 vegetable
basket, 042 three tellies, 043 research (first draft, sources unchecked).
- Overlaps fixed and "back to <app> · age" chips (spec 040). Day-line marks read "8am" and "4pm".
- Clock: Special Elite digits, IM Fell English for "now" (`res/font`, trimmed; `design/fonts-2026-12-14/`). Laurie
  is still looking at other faces (two option sheets in that folder).
- The sun is alone by day, with twelve still rays; the moon takes the line once the sun is down.
- The opening after choosing a person takes 1,500 ms (was 1,150); the test's allowance for that step is now 115.
- Life mode: the vegetable basket and panel (`Veg.java`); the old stickers and `Season` line are gone.
- Rain on the lens (`Lens.java`): still drops round the edge while the weather reports rain now. Seen only with the
  test switch `LENS_TEST`; not seen in real rain.
- Open: "the ashen faggot" line in life mode (waiting on Laurie); the clock shows faintly through the vegetable
  panel's backing; rays cross below the horizon line.

## Evening of 14 Dec: build 91,765 bytes (version 001)

Installed on the stick about 17:27, 14 Dec 2026. Full entry and undo: `specs/RELEASES.md`, "001".

| Change | What it is | Where |
|---|---|---|
| Turner sun | The orange disc and rays are gone. A warm atmospheric glow: veil, ground light, heart. At dusk a small dot below the line; at night the moon keeps the line, with light rings. | sun and moon drawing |
| Scumble | Soft radial brush dabs in the sky backdrop, thickest near the light source. | sky backdrop |
| Clock digits | Space Grotesk 500 (`res/font/digits.ttf`, trimmed). This replaces the IM Fell digits of the midday build. The clock glass cycles a warm cream, peach and blue tint. | `GridView.java` clock section |
| Lore | New lines: folk ballads, pannage, commons law, the Diggers, the Charter of the Forest, Oak Apple Day, *Óró sé do bheatha abhaile*. The fourth well is written up in `LORE_ORIGIN.md`. | lore pool |
| Life mode | Seasonal vegetable basket, drawn by `Veg.java`; Down opens the vegetable panel. | life mode |
| Rain | Drops on the lens while the real weather reports rain (`Lens.java`). | lens |
| Home | Toad room button opens `tv.toadroom`; "back to X · N ago" chips with honest ages; sun path line in Turner ink. | home screen |

**Size.** APK 91,765 bytes, against 19,184 at `on-stick-2026-12-04`. The soft ceiling is 42 MB (14 Dec), so this is well inside it.

**Checked.** 10 of 10 automated tests on emulator-5586; HomeService active; RECORD_AUDIO granted. Shard vision critique and the manual walk of every screen are not done for this build; the critique result on the earlier Turner sky ("cartoony and flat") stands until it is re-run. Daylight check still owed.

**Conflict in this log.** The 13:10 entry above records a 101,900-byte build and the Special Elite digits. The 91,765 build came after it on the stick, and it has Space Grotesk digits. Treat the byte count and the font as measured; the order of the entries is not clear from the notes, so the 101,900 build's commit should be found with `git log` before any undo.
