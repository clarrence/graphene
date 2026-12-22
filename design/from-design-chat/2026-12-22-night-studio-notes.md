# gra-phene: night studio hand-over

For the code chat and for you. Screen is 1920 x 1080. Nothing here is built into the launcher.

- **[P]** proposal. **[M]** measured (on stills, mocks, renders or by calculation, not on the telly). **[G]** guess.
- Where your build notes and ours differ, **yours win**.

## 1. What is in this folder

| File | What it answers |
|---|---|
| `2026-12-22-stargazing-film.mp4` (+ `-cues.json`) | Design film, 19.9 s, with scratch sound. The way in from the fire, the unlock, the beads on the comet's tail, one scout and its speech. Cue times in the json. Our retest still fails it: see the last section. |
| `2026-12-22-stargazing-storyboard.png` | Twelve frames from the film with captions, and five choices for Laurie. |
| `2026-12-22-strip-remote-and-controller.png` | What the bottom strip shows for each device |
| `2026-12-22-light-behind-the-family.png` | How to calm the glow behind the family |
| `2026-12-22-games-room-idea.png` | What a games room could look like (idea) |
| `2026-12-22-triangles-scene-ideas.png` | What could join the triangle's scene (idea) |
| `2026-12-22-letters-that-move-idea.png` | How words could move around shapes (idea) |
| `2026-12-22-lottie-elastic-study.md` | Which springs and blinks the animation files use |
| `2026-12-22-star-catalogue.csv` | Named stars with position and brightness |

## 2. The family flies with the comet: numbers

All **[P]** unless marked. Build it behind an off switch. The comet stays your wispy rainbow comet.

### Start: no join

- Frame 0 is your campfire scene, unchanged: backs to us, your own shapes.
- Reference boxes from a dusk still **[M]**, x then y: triangle 0–142, 828–1075; circle 242–484, 830–1072; square 1432–1690, 826–1080; quarter-circle 1730–1920, 833–1075.
- Before each leap: a 24 px dip over 10 frames at 24 fps.
- They leave 47 frames apart. All four together is allowed once, as a finale.
- Eyes stay shut in flight and open on landing in the string.
- Every path is a curve. Bodies never squash.

### Following

- Store the comet's path in sky positions: 256 points, one every 8 px.
- Each follower sits a set **distance** back along it, not a set time. No flight means no motion.
- A jump over 200 px resets the string.

| Item | Value |
|---|---|
| Bead size in flight | 56 px |
| Pitch, centre to centre | 62 px |
| Order from the head | triangle, circle, square, quarter-circle |
| Speaker while bubble is up | 80 px; neighbours open to 74 px **[G]** |
| Travelling wave | 30 px amplitude, 420 px wavelength |
| Second, smaller wave | 11 px amplitude, 260 px wavelength |
| Wave strength | 0 at 40 px/s, full at 240 px/s |
| Idle drift (your value) | ±6° rotation at 0.6 Hz, only while frames run |

### Colour run

- Fixed order: gold `#FFB900`, orange `#EE5A22`, green `#AAEA49`, blue `#2A85FF`.
- One step every 420 ms, like an LED strip.
- Blend round the colour wheel at full saturation, over about 120 ms.
- Each wears its own colour to leave, to speak and at rest. The other three then rotate the other three colours, so none doubles.

### Trails and echoes

- Trail: 5 px line, fading over 1.5 s.
- Six echo copies only when fast. Alphas out of 255: 64, 48, 34, 22, 13, 6.
- "Fast" means a dash, or comet over 300 px/s **[G]**.
- Cut trails 16 px clear of names. Names never disappear.

### Orbit

- Starts after 800 ms of slow turning (60–220 px/s, over 20° a second) **[G]**.
- Ring radius 110 px, height at 70%, 100° a second, beads 90° apart.
- Blend in and out over 900 ms with your house ease (0.7, 0, 0.3, 1).

### The scout

| Beat | Value |
|---|---|
| Dip | eyes shut; 24 px over 10 frames |
| Dash | 700 ms curve, off screen towards the real star; rise ease 0.32, 0, 0.33, 1 |
| Away | 4–9 s |
| Return | 900 ms curve; settle ease 0.41, 0, 0, 1 |
| Landing | your spring, A = 5.5%; eyes open |
| Bubble | pops in with your spring, A = 9% |

Spring: scale = rest + A·exp(−2t)·cos(4πt + π/2), t in seconds. Your drop ease for hops is 0.72, 0, 0.64, 1.

### Scheduling and rest

- First scout after 8 s of flight. Then 14–26 s from landing to the next launch.
- Never two out. Take turns in a shuffled order.
- Only stars above 10° **now**.
- Comet stops: ease to a strip in 900 ms, trails gone by then, then zero frames.
- A scout still away comes straight back. Its news waits.

### Three choices for you

1. Family fly **only while the comet flies** (recommended), or drift when it is parked.
2. First visit: **all four leap together** (recommended; one by one takes about 6 s, longer than the unlock), or one by one. Together uses up your single finale.
3. Colour run **always in flight** (recommended), or only when fast.

## 3. The speech bubble

- **Shape:** pill, 40 px corners, small tail to the speaker.
- **Fill:** triangle `#FFE999`, circle `#FCE3D6`, square `#DCF7B1`, quarter-circle `#D2E3FD`.
- **Type:** 32 px, navy `#0F173E`, two lines at most, 40 characters each.
- **Time:** 4 s **[G]**, then 300 ms fade. One per 12 s at most.
- **Place:** beside where the speaker lands, and it stays still. Drop the tail if the speaker moves 120 px away.
- **Avoid:** names, bodies, the voice bar and the playing picture.

"Computed" was calculated for Bristol. "To check" comes from memory. "Now" is only true at certain times.

| Who | Line | Mark |
|---|---|---|
| triangle | Brightest star in the night sky. I checked. | to check |
| circle | It's orange. Properly orange. (Betelgeuse) | to check |
| quarter-circle | It doesn't move. Sailors liked that. (Polaris) | barely moves: computed; sailors: to check |
| square | The moon's right beside them. Bring binoculars. (Pleiades) | computed, now |
| triangle | It would float, in a big enough bath. (Saturn) | to check |
| quarter-circle | Galileo thought it had ears. Fair mistake. | to check |
| circle | It's the tail of the swan. (Deneb) | to check |
| circle | A tiny huddle of blue ones. (Pleiades) | to check |
| triangle | One dot. Six stars hiding in it. (Castor) | to check |
| triangle | Went past Saturn. It has ears. | play; use after Galileo |
| circle | Cloud. The stars are still behind it. | only when cloudy |
| square | It's a morning one just now. Look south-east. (Venus) | computed, now |

Rise times must be worked out live. Tonight in Bristol Sirius rose at 20:20 but clears 10° only at about 21:42 **[M]**.

## 4. The unlock, once per session

The first time stargazing opens. About 3.5 s, running over your own 2.2 s push. A session ends when the telly sleeps **[G]**. All timings **[P]**.

| ms | Part | Built from |
|---|---|---|
| 0–2200 | push; bonfire parallax: embers, fire and hills at different speeds | your push and fire |
| 200–3500 | colour rolls up the sky in flat bands | melt wave, `Bonk.java:506-530` |
| 400, 800, 1900 | rainbow lightning, tapered and flickering | crack lines and colour run, `Bonk.java:325-372` |
| 700–2900 | fireworks with falling, trailing sparks | the fire's sparks; `Bonk.java:429-453` |
| 900–2400 | two flat toads pop in, each with a soft puff of smoke | your pixel toad, `Friend.java:161-186`; puff, `Motes.java:137` |
| 1200–3000 | rainbow road arcs up for the leap | seven-band strip, `Friend.java:608-660` |
| 1400–2600 | rain and a gust of wind | `Skies.java:697-729`; `Motes.java:137` |
| 600–3500 | motes in a Fibonacci spiral | `Motes.java` |
| 2500–3500 | constellations glow brighter | three flat strokes: 9, 4.5, 1.8 px |

- **Motes:** you asked for five times. That is 800 on top of today's 160. We propose 377, settling to 75. Turns of 137.5° make the spiral.
- **After:** keep soft colour, motes and bright constellations while flying. Never dead black. All freeze 1.2 s after the comet rests.
- **Safety:** no more than 3 big flashes a second. The earlier cut passed: worst 1 a second, no red flash **[M]**. Not certified, not tried on a telly. Measure again with these timings.
- **Honesty:** caption "Real stars. The fireworks and weather are pretend."
- **Skip:** any press ends it.

**If frames drop, cut in this order:** motes to 144; glows at constellation ends; firework sparks from 89 to 34 per burst; rain. Never the family.

## 5. The strip: remote and controller

No words. It follows whichever device sent the last input. **[P]**

| | Remote | Controller |
|---|---|---|
| Size | 520 x 80 | 480 x 80 |
| Shows | back arrows, comet, forward arrows, Menu, arrow, Earth | stick, comet, +, arrow, Earth |
| L and R | none | appear only while held |

- Centre x 960, y 986. Plate `#121722` at 92%, corners 40. Ink `#EEF1F6`.
- Stick ring radius 32. Earth 32 px. Key letters 26 px.
- The comet is a small copy of yours. Its tail shows speed: 30–60 px.
- Shows on arrival, speed change and release. After 4 s, once still, fades over 600 ms.
- Hides while the voice bar or the lesson is up.

**Lesson, once ever:** 760 x 150, top at y 860. Nudge the stick and the comet turns (0.9 s). Push fully and it flies (1 s). Fade (0.6 s). Any press ends it and still counts.

**Test:** which codes +, L and R send, and where a light push becomes full.

## 6. The light behind the family

Put a lid on the horizon. **[P]**

| Item | Value |
|---|---|
| Sun glow | only above the line, y 404 (about 400 in the big sky) |
| Shape | 10 flat half-ovals at the sun's x |
| Radii | 600 x 100 down to 90 x 24 px |
| Dusk | `#C77A55`, alpha 0.035 each |
| Noon | `#E8D9B8` **[G]**, 0.028 |
| Dawn | `#7C7388`, 0.035 |
| Cloud, rain, fog | alpha x 0.3 **[G]** |
| Night | no sun glow; fire as built |

- Remove the pale pillar and the reflections below the line.
- Keep the sun disc, hills and town lights.
- No text between y 304 and 404 at noon.

**Honest finding:** in our dusk mock, with the glow gone, the three resting shapes sit at about **1.07:1** against the ground (1.17 to 1.43 before) **[M]**. They read by their eyes. Check on the telly.

## 7. Smaller answers and rulings

| Idea | Ruling | Key number |
|---|---|---|
| Back from the world | changed: slower wipe, fewer colours | 600 ms, 3 colours, 30% band |
| Weather picture on a city | passed | 96 px picture |
| Dive into a city | changed: thinner ring, no halo split | ring 210 px, at most 30% of screen |
| Solstice | passed; say it in the past tense now | 20:50, 21 Dec |
| Full moon | passed; look on the evening of the 23rd | full 01:28, 24 Dec |
| Sound recipes | passed on paper, unheard; add sound off | −12 dB after 20:00 **[G]** |
| Comet breath sound | changed: rarer | once per 8 s |
| Slingshot chime | dropped | nothing triggers it |
| Under-the-floor galaxy | not tonight | 3.35 s was too long |
| Jupiter's four moons | changed: bigger, quicker | 2.2 s, 120 px disc |
| Moving the playing picture | dropped | it belongs to another app |

## 8. Open questions for you

1. Family still when the comet parks: **yes** or no?
2. First leap: **together** or single?
3. Bead size: **56** or 64? Our art test asked for 60–70.
4. Controller strip: **480** or 720?
5. Glow to fix: home, sky or **both**?
6. Keep the dive's opening circle: **yes** or no?

### What we got wrong tonight

- We drew white and green comets. Yours stays.
- Our first cut had the family facing us.
- Our beads were too small.
- Our sky went dead black.


## Added last: what changed after this note was drafted, and what the retest says

- **Beads are now far smaller (Laurie, 22:15):** about 22 px, 25 px apart, no eyes, strung on a thread that carries the comet's tail on through them. A pulse of rainbow light runs down the thread and through each bead every 520 ms. Only the one who speaks grows (to 80 px) and opens its eyes. Where sections above say 56 px or 62 px, read 22 px and 25 px.
- **The film is drawn from your code:** `campfire()`, the family at the fire, `drawFlight`'s comet, the crack's line (smoothed into curves) and the toad are ports. The sky's colours are a smoothed copy of `02-comet-alone.jpg`; the stars are placed by us in your wheel projection for Bristol, 21 Dec, 22:00.
- **Retest of the film: still a fail.** Honest list: stars draw over the leaping bodies; the beads lose who is who when the pulse turns them pale; the speech is up 2.85 s for 15 words and needs about 5 s; the star's two fact lines measure 24 px and must be 26; the encoded last second is still but not bit-identical; the comet is hard to find from the sofa. The tester also disliked the toads and the huge cropped family, but those are the build's own, so they stay.
- **Flashes:** measured pass (worst second: one flash over about a third of the screen).
