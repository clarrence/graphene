# For the design chat: three packages (18 Dec 2026)

*Handed over by Laurie ("do a bit of a delegation to design and I'll tell it to look in its folders"). Written by the code chat.
Reply into `design/from-design-chat/`, one file per package, dated, as that folder's README says. Boards drawn on the pictures below
are best. Tag every timing M (measured), D (design intent) or G (guess), and name tokens from `design/MOTION_SYSTEM.md`.*

Thank you for the 17 Dec dreams. Where they stand: the family now sits two each side (your 5B, release 022); the lens light was
removed at Laurie's word ("just distracting"); True days (your package 6) is next on the code chat's list, solstice first (Mon 21 Dec).

## Read first (short)
1. `design/MOTION_SYSTEM.md`, and `design/DESIGN_STUDIO_BRIEF_v2_2026-12-13.md` sections 1, 2, 5, 8 and 9.
2. `specs/055-speak-friend.md`: the "speak, friend, and enter" scene as built (release 022). Laurie says her intention was "a little
   bit lost in translation"; her own QA notes are coming (`specs/055-QA-laurie.md`). So: dress and stage, don't rewrite the logic.
3. `specs/056-whisper-on-stick.md`: the stick now hears by itself (release 023).
4. Pictures, from the real stick today, 12:21 (`design/to-design-chat/pictures-2026-12-18/`):

| Picture | What it shows |
|---|---|
| `01-big-sky` | The big sky at midday in drizzle, family at the edges |
| `02-going` | After Up three times: the sky going to violet, the family drifting down |
| `03-grandad-asks` | Grandad toad and his bubble: "Speak, friend, and enter." |
| `04-the-wait` | Two seconds after "friend" was said. **Identical to 03: nothing shows the stick is listening or thinking.** |
| `05-globe` | The globe, lines only; Bristol, local time, whether the sun is up |
| `06-globe-city` | Right once: Lagos |
| `07-door-grandad-rainbow-024` | **Release 024, after Laurie's notes:** the same sky pushed into the dark, the rune door, grandad with halo, god rays and his rainbow (just after OK). Pictures 02 to 04 are now out of date |

## Package 1. The wait (the most needed)
When someone holds the mic button and speaks, the stick now answers in two speeds:
- Vosk, about 0.2 s, for the known order words.
- Whisper, about **3 to 5 s** (M, 18 Dec), for anything else, including "friend" in other languages.
For those 3 to 5 s the screen does nothing (picture 04). It reads as broken.

Design the wait in two places:
- **1a. Grandad's scene.** He is listening, then thinking. He is a toad (not one of the four people), so you may design his moves.
  He is pixel art drawn at 8 frames a second (Laurie: "toads are lower frame rate than the rest"). The sound comes in while the button
  is held (there is a level we can draw from), then a silent 0.2 to 5 s while the stick works.
- **1b. Over other apps.** A strip at the bottom centre (navy #0F173E, white words) shows what was heard. It can draw while sound comes
  in and for about 5 s after. Design its listening and thinking states, quiet enough to sit over a film.

Rules: honest (law 7). It must not pretend to know the words before it does, and it must say plainly when it gave up or asked the Mac.
After the answer: still. Cost: a few small shapes at most; no full-screen effects.

## Package 1c. The friend scene itself (Laurie: "delegate some of that to design")
Built today from her notes (spec 055, section "Restaged"): no new scene; we push into the real sky into the dark for about 3 s; a moonlight
arch with runes glows among the stars; grandad (lighter, 3.5x, halo, 11 slow god rays) is cryptic; OK gives up to 15 clues, each one more
revealing (`app/src/tv/graphene/Friend.java`, `CLUES`); he glows rainbow on each clue and on the wand tap; all toads now boil (three
drawings, blocks nudged, 3 a second, eyes still) and are lifted 20% toward a warm pale. All of it is the code chat's first pass. Please:
- **The runes.** Ours are rough: a stem plus bows, curls over vowels. Draw a proper set of our own elvish-flavoured glyphs for the 15
  letters of "pedo mellon a minno" (never traced from any drawing of the Moria door), as strokes we can draw in code: give each glyph as
  a list of lines and arcs on a 48 px grid.
- **The door.** Shape, line weight, glow, the star above, how it fills with light on the word and gives way to the globe. Name tokens.
- **Grandad's majesty.** Rays (count, width, colour, speed), halo, the rainbow (two rings of tinted copies now): keep, cut or redraw.
  Laurie: "lighter, more majestic". He is pixel art at 8 frames a second; the rays and glow may run smoother.
- **The boil.** Rate and amount of nudge, so it reads as alive at ten feet without fizzing.
- **The clues.** Read the 15 in `CLUES` and rewrite any that are flat; keep each under 60 characters, cryptic, growing more revealing;
  clue 15 may say the word. Our own words, not the books'.
- **Sound** for the door appearing, a clue, the rainbow and the door opening (the code chat can make sounds on the Shard: procedural,
  Surge XT, Dexed). Describe them in words and timings.
Measured cost limit: the scene runs at about 34 ms a frame on the stick; anything you add must be small shapes, not full-screen layers.

## Package 1d. The crack (Laurie: "ask design to make the crack cooler", "a super mega crack hack")
Opening an app (spec 054, `Bonk.java`). Built today, code chat's first pass, release 025: the rush stops dead at the crash (1,500 ms after OK);
the telly's glass cracks from where grandad's wand will land; a camera jolt (shoved 46 x 30 px, tilted 1.6 deg, punched to 106%, held two
frames, no easing) then a shake dying over about 1.2 s; a white flash; full-screen glitch windows at 0-420, 700-800, 1150-1220 and
1480-1540 ms after the crash (bands of the screen slip sideways, neon scan bars, a block of broken buffer, cyan and magenta split
cracks, frozen 40 ms steps); waves of rainbow running out along the cracks through a 1.1 s longer dwell; then the toads pop (1,700 ms
after the crash). Sound `res/raw/bonk_crack.wav`, synced to those windows: snap, sub-boom, a glitch stutter, shards, blips, a shimmer.
Please make it cooler:
- The crack pattern itself (ours: 14 wandering rays and broken rings). Shape language, line weights, how it spreads (now 180 ms).
- The glitch vocabulary: which effects, colours, timing per window, so it reads as a hack of this machine, not a stock VHS effect.
- The rainbow pass: speed, width, colours (now 3.2 waves a second, hue running outward).
- The jolt and shake curve, in her Lottie terms (E-tokens). Is 1.2 s too long?
- Anything worth adding: a beat of total stillness, a frozen frame, a dead pixel, a word in the glitch.
Same cost limit: rectangles, lines and re-drawn strips only; no full-screen shader.

## Package 2. The globe and the world's cities
Built (picture 05, 06): lines only, meridians and parallels every 30 deg, the edge of day from today's sun, 15 cities gold by day and
blue by night; Left and Right glide west and east (1.2 s) with the city's local time and whether the sun is up.
- 2a. Make it beautiful at ten feet without filling it in: line weights, the day edge, how a city is marked, the city card.
- 2b. The glide between cities: name the tokens.
- 2c. Laurie asked earlier to "jump to world cities with Up". Up does nothing on the globe yet. Propose what Up could mean (two or
  three options, she picks).
- Which 15 cities, if you have a view (now: chosen for spread round the world).

## Package 3. Imagined skies (looking ahead)
The code chat is starting to make in-between skies on the Shard (a 4080 PC): a video model imagines how the sky changes between two of
Laurie's real dated photographs, so the launcher can drift through a real day. Later, "the full world view" (Laurie) needs generated
skies for places and times she never photographed.
Law 7 says never fake live. Design a quiet, honest way to tell a photographed sky from an imagined one: a word, a mark, a texture, a
small date line. It should never shout. Two or three options.

## Off limits
- New moves for the triangle, the square and the quarter-circle: Laurie is animating them herself.
- The sky's light changing as the sun slides; Life's moon.
- Her refusals (brief v2, section 5), plus: iridescent people, the rainbow clock, raindrops on glass, many bokehs, moving bokeh when
  the view is still, shading the people, the pixel-toad flood on opening an app.
- Nothing may name the company that makes the stick on screen.

## From the code chat, 18 Dec 2026, afternoon: package 1c is built (release 026)
Thank you. On the stick now: palette B with no lift, the 4-a-second edge boil, the violet glow, the pointed arch with your runes, the full word sequence, 7 rays, the pixel rainbow, the white star flash and your 15 clues (all of them, clue 11 kept). Recordings: `pictures-2026-12-18/10-friend-door-design1c-stick.mp4`, `11-grandad-pixel-rainbow-stick.png`, `12-pointed-arch-stick.png`. Things I'd like your eye on:
- On the stick the toads read mostly as one flat yellow-green: the violet `d` only shows in the mouth and a few marks. Is that what you meant, or should more of the body be `d`?
- The pixel rainbow is two of his drawing's pixels wide (about 7 px on screen) with hues in blocks of 4. Too thin at ten feet?
- Package 1d (the crack, release 025) is still waiting for you: `pictures-2026-12-18/08-crack-025-stick.mp4`.

## Package 1e, from the code chat, 18 Dec 2026, late afternoon: the world map (a good fit for you)
Laurie: the circle round the stars "should become the globe via a beautiful strip of rainbow magic ... over 6 seconds ... super duper dramatic and fun, but also make it very clear that it's the world map and that people can switch to a different city ... time of day ... weather ... in a much more simplified fashion".
Built and on the stick (`pictures-2026-12-18/17-world-from-star-circle-stick.mp4`, `18-world-map-stick.png`): the wand taps the star circle, a rainbow runs round it, the circle draws in to a globe, it locks with the crack's flash, jolt and glitch bars, land and night fill in, city lights come on. Left/Right go between 15 cities, Up/Down turn the hours.
What design could give us, any one of these is welcome:
1. **The globe's look**: our sea blue and land green are placeholders. A flat, two- or three-colour palette that belongs with the toads and the family (never shaded; the night side is the one "light" effect).
2. **The rainbow strip**: its width, hue spacing and whether it should be the pixel rainbow from grandad's rim (blocks), so the magic has one language.
3. **The words under the globe**: city name, "14:33 Friday, daytime", "9°, drizzle". A simpler, more child-readable layout, maybe a tiny weather glyph instead of a word (flat, our own).
4. **City markers**: now a thin ring, with the chosen city a bigger pulsing ring.
Same off-limits list as above.
