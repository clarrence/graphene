# 055 — Speak, friend, and enter (and the quieter big sky)

Laurie, 17 Dec 2026, late. Built the same night on branch `alive`, not committed. Release 022.

## What she asked
- Big sky: god rays off ("they detract from the Milky Way"). Family on one depth, more or less, a little campfire in the gap. Now and then (really now and then) the circle jumps, spins and looks at us; the triangle too. A bit of blur on the family, still nicely visible; mind the cost.
- Up at "now" in the big sky did nothing. Now: Up three times. Each press a bump, more bit-crushed and phased each time; a riser on the third. Then the words and lines go, sumptuously; a few sunset states; dust motes go fun; the family move back past us (their eyes), out of focus; just the stars; grandad toad from a puff of pixels, calmly: "speak, friend, and enter". "Friend" in any language: he taps the space behind him with his wand and a globe appears. Next idea: the world's cities.
- Mid-build: the lens bokeh going in and out of the sky view is distracting: gone. The pixel-toad flood in the app opening is gross: gone, straight to the family popping up for the wand.

## Built
- `rays()`: shafts and the shadow fan scale by (1 − m), so none in the big sky. Lens light: no calls left.
- Family: `NEAR_X {190, 440, 1480, 1735}`, feet 1074–1080, scale 1.42–1.48. Drawn at a quarter size into a small picture and stretched back up (`famBlur`, switch `FAMILY_SOFT`): soft for one small drawing and one stretch.
- Campfire (`campfire`): crossed logs, three flat flame shapes, sparks, a warm ground pool drawn before the family. Flickers at 8 a second for two minutes after the last touch, then settles to still embers (zero frames at rest again).
- Jumps (`idleJump`, `idlePose`): every 40–90 s while the sky view is open, circle and triangle in turn. 3 s: a crouch and a 128 px jump (820 ms), the triangle turns a whole turn in the air and lands facing us; the circle's eyes come round to us. Hold with a blink, a small jump back. Test: `am broadcast -a tv.graphene.TELL --ei jump 1`. Placeholders until Laurie's own moves.
- Up three times (`upTap`): within 2.5 s of each other, within a few minutes of now. `Sound.crushed(1..3)`: the bump with fewer bits, held samples and a swept comb each time. `Sound.riser`: 2.6 s.
- `Friend.java`: cover in over 1.6 s; sky through amber, rose, violet to navy (~0.9–6.6 s); stars from 2.2 s, Milky Way from 3.2 s; warm motes on a slow merry-go-round from 0.6 s; family drift down and out of focus 1.2–6.5 s; a 14-square puff at 6.8 s; grandad (toad-room bitmap ×3, 8 fps) at 7.0 s; the words typed from 7.4 s in a toad-room bubble with his name tab.
- Words (`GridView.heard` → `Friend.heard`): `Friend.isFriend` knows about 75 words in many languages (mellon included). Right: a chime, the wand swings up and taps behind him, a ring, the globe grows with a landing overshoot and he steps aside. Wrong: a shake, "That is not the word." No answer from the Mac: says so plainly.
- Globe: lines only; meridians and parallels every 30°; the edge of the day from today's sun; 15 cities gold by day, blue by night; Left and Right walk west and east (1.2 s glide) with the city's own local time and whether the sun is up.
- Keys: Back or Down go home to the sky (0.7 s fade). Full rate for 20 s after a touch, then 8 a second; home by itself after 3 minutes alone.
- Bonk: `Bonk.FLOOD_ON = false`; family pop 2100, wand 3000, hit 3300, doors 3900, app 4350 ms (was 5650).

## Process
Two internal review passes (code review, simulated client creative director), amend rounds after each, then filmed on the virtual telly and measured on the stick. Notes taken and left are in `RELEASES.md` under 022.

## Restaged, 18 Dec 2026 (release 024)

Laurie: "I imagined it differently ... we already have a wonderful starry circle ... focus in on the beautiful stars for 2 or 3 seconds ... before Grandad Toad pops up. More cryptic ... elvish ... a glowing doorway or rune ... 15 clues ... Grandad glows rainbow whenever you click him and when he uses his wand." Then: "lighter, more majestic, surrounded by god rays", and the toads should boil.

- **No new scene.** Up three times: the big sky stays. It pushes in on the star wheel (1 to 1.3 over 3 s) while the view glides on through tonight's sunset into the dark (to sunset + about 2 h, 2.8 s; already dark: it stays). The day line, hours, midsummer arc and star names fade out; stars, Milky Way, planets, moon and sun stay.
- **The door** (from 2.3 s): a moonlight arch with runes round its inside, "pedo mellon a minno" in our own elvish-flavoured glyphs (not copied from any drawing), a star above. On the word it fills with light and the globe (radius 220) opens in it.
- **Grandad** (3.4 s puff, 3.6 s out) stands right of the threshold, 3.5× size, with a pale halo and 11 god rays turning about 2° a second. Opening line: "Hrrm. A door among the stars, and words on it. Can you read them?"
- **OK: a clue**, 15 at most, each more revealing (`Friend.CLUES`); clue 5 names the listening button, clue 15 says the word. He glows rainbow (two rings of tinted copies, colours turning on his clock) for 2.4 s on each clue and when the wand taps.
- **All toads** are 20% lighter toward a warm pale and boil: three drawings of each, blocks nudged, shown in turn three a second; eyes never nudged.
- **Cost, measured on the stick:** the moving big sky was already 46 to 57 ms a frame (graphics chip time, not drawing code: recording 2.6 to 4.8 ms). In the scene the family, fire, rays, dust and drift clock now rest: 34 ms median. A processor-drawn cache was tried and was far worse (1.4 s frames: hardware pictures copied back): removed.
- **Testing trap:** each `adb shell input keyevent` takes 2 to 3 s to start on the stick, so three separate Ups never count as a triple. Send `input keyevent 19 19 19`.
- **Sounds (024b, same day).** Made on the Shard from numbers (glass-bell partials, a soft pad, a toady "hrm") with Valhalla Supermassive and Dragonfly Plate, the plugins the Levellers project installed: `shard/sounds/friend_sounds.py`, run with `C:\Users\hello\levelers\venv-voices\Scripts\python.exe`. Shipped as `app/res/raw/friend_door.wav` (4.0 s, plays as the door appears at 2.3 s), `friend_clue.wav` (2.2 s, each clue a step higher up a five-note scale) and `friend_open.wav` (5.0 s, the word; replaces the two-note chime). Own voice, so the door does not cut the riser; Back stops it. Quiet after sunset (0.4). Measured: no clipping, peaks 0.7 to 0.8, brightness centre 1.6 to 1.9 kHz. Checked on the stick: tracks start, no errors. **Not heard by anyone yet.** Preview: `design/friend-sounds-024-preview.mp3`. They add about 490 KB to the APK (848,410 bytes).
