# gra-phene studio session, 19 Dec 2026: Brand v1, stargazing, the clock, the ideas drawer

From the design chat.

Five role passes ran on their own, then a crit:
- strategist
- motion
- colour and light
- type and layout
- wild card

The book, *gra-phene Brand v1*, is a Slides deck with its own link.

Boards in this folder:
- `2026-12-19-stargazing-storyboard.png`
- `2026-12-19-clock-directions.png`
- `2026-12-19-cast-sheet.png`
- `2026-12-19-sky-by-hour.png`
- `2026-12-19-honesty.png`

The five role passes are attached as `2026-12-19-pass-01..05-*.md`.

The children are "the triangle" and "the circle" everywhere. The build's home-screen stills in the book have the name labels painted out.

## The idea
**"The telly that looks out of the window."** It sits under the mission: "A family's telly that knows what day it is outside".
- It is a verb, so it can also fail to see and say so. That is the honesty rule.
- Stargazing and the Earth are further out of the same window.
- Is: grounded, kind, honest.
- Isn't: busy, a casino, for sale.

## The crit: what changed when the roles reviewed each other
1. **No breathing fire pool and no drifting sun patch.** The colour pass proposed a 7 s breathing on the fire glow and a slowly drifting light patch on overcast days. Both are motion at rest, so both are cut.
   - The fire stays exactly as built.
   - The overcast sun patch stays, but still.
2. **No blurred "Turner" clock.** The strategist was right that blur breaks the rules.
   - The type pass was right that the clock still needs atmosphere.
   - The answer is an oval of the hour's air behind the clock in 16 flat steps, plus a 4 px rim on the edge facing the sun or moon. Every digit passes 7:1 (9.6 to 15.2 on the board).
   - This oval is also the colour pass's haze plate, so one device does both jobs.
3. **One typeface: DM Sans.** The type pass wanted Fraunces for the clock, which isn't on this machine and has hairlines that risk the telly. The strategist wanted Roboto with no new file.
   - Crit: one bundled face, DM Sans, Light for the clock and Regular or Medium for everything else. It's a subset of about 40 KB (guess), with Roboto as fallback. It loads once and costs nothing at rest.
   - Laurie picks (Q1).
4. **The stargazing clue.** The strategist offered a ringed star; the design chat offered a faint constellation.
   - Crit: the faint figure. It says "stars live here", where a ring says "button".
   - The figure is whichever bright constellation is highest: Orion in winter. It shows at 16%, still, only when three named stars are clear.
   - Laurie picks (Q2).
5. **OK inside stargazing always opens the Earth.** The motion pass asked about a separate "Earth stop", which would be one more thing to find. Names and stories arrive by themselves when a hop settles, so OK has one job.
6. **Dawn at its true, dark level** on the home sky, as the colour pass says. The clock board lifts dawn a little so its colour shows at board size. The real screen should not.
7. **The family turn spacing** is 750 ms (motion sheet), not 420 ms (build brief), because Laurie asked for it slower. The full show plays the first time each evening; after that it runs at 70% (guess).
8. **The wipe stays as built** (Laurie likes it). It becomes the one rule for all transitions: band width, hues shown and steps grow with the size of the moment, from a 380 ms shelf with 3 hues to 1700 ms into the world with 7 hues. Back runs the reverse, about 40% shorter.
9. **The daytime fire spot.** Three passes agreed that light beats a prop.
   - Recommended: the window patch, a flat warm shape of sun on the ground, set by the real sun's direction and redrawn once a minute with the clock.
   - Yesterday's picnic becomes a weekend extra.
   - Laurie picks (Q3).

## Stargazing (the headline)
The storyboard is drawn from the real sky over Bristol tonight (19 Dec, 21:30):
- The stars, the constellation lines and the star names come from an open star catalogue built from Hipparcos data (d3-celestial, BSD licence; check the licence of its derived data before shipping).
- The moon (77% lit) and Saturn come from an offline ephemeris (pyephem).
- The moon is Laurie's photo, lit to tonight's phase.

**Beat sheet** (from the motion pass):

| ms | What happens |
|---|---|
| 0 | OK on a starry big sky. |
| 0–250 | The family look up. |
| 250–3250 | Push in (E5). The family and fire grow 2.6× and leave by the bottom by 2200; the far stars grow only 1.08×. |
| from 2000 | Stars fade up, brightest first. |
| 3250 | Everything stops dead. Any turn has slowed to zero. |
| 3250–4450 | Hold. |
| 5650 | First pick (the moon, else the brightest planet, else Sirius): ring, then leader, then name. |

**Hop:** the camera glides 900 ms (E1). The old name goes out first; the new one comes in only after the camera settles.

**Constellations:** the lines draw outward from the chosen star at 320 px/s, capped at 2400 ms. Then the name (44 px) and one line of story (30 px) appear.

**Planets:** steady, never twinkle. The ring is larger than the disc, so a planet reads as "a world, not a star".

**The Earth:** the circle draws in (1400 ms), with a seven-hue bead on its leading tip. Then the seven-colour wipe (1200 to 2900 ms) reveals the Earth on your own city, with a wide soft dusk band, the city name at 72 px and the weather at 48 px with a weather picture.

**Back** always goes home in 650 ms.

**Constellation drawings:** the classic figures, drawn by Laurie as single-line drawings (Q4). Until then, lines only.

**Sound:**
- **Star bells:** one bell per hop. Pitch comes from the star's brightness, on a pentatonic set, so every hop sounds right. Soft attack.
- **The way in:** the world sound comes in under the push.
- **The Earth:** one soft bell as it settles.
- Nothing loops.

## The clock
Four directions over four of Laurie's skies (dawn, noon, storm, night) are on `2026-12-19-clock-directions.png`:
- Space Grotesk Light
- DM Sans Light
- IM Fell English
- Bricolage Light

All pass 7:1. **Pick: DM Sans Light**, because it is the friendliest set of digits and one face can run the whole launcher. IM Fell is the romantic outlier, type cut in Turner's own England. It is lovely and odd, but its rough edges look spooky at ten feet.

## The ideas drawer (30)
Tags: **NOW** = small, fits today's build; **NEXT**; **MAYBE**. Sizes S/M/L. Dates and data sources marked "to check" are unverified.

| # | Idea | Why | Tag | Size |
|---|---|---|---|---|
| 1 | Constellation draws in on each hop, then holds | the picture does the talking | NOW | S |
| 2 | Star name plus one line of story, after the hop settles | same law as the city names | NOW | S |
| 3 | Star bells: pitch from brightness, pentatonic | sound is Laurie's trade; the client asked for "a soft bell" | NOW | S |
| 4 | Moon line: phase and days to full, computed on the stick | her moon photo already knows the phase | NOW | S |
| 5 | Day-length line ("light for 7 h 50, a minute more tomorrow") | the truest sentence; solstice 21 Dec (to check) | NOW | S |
| 6 | Window patch of sun where the fire sits by day | light answers the daytime gap | NOW | S |
| 7 | "Welcome home" when an app closes (in Japanese, the word for frog sounds like "return home") | gives the way back a voice | NOW | S |
| 8 | Football tile: flat lime pitch, the ball as a circle on the centre spot | the shape is the sign, no icons | NOW | S |
| 9 | Download tile as ten seeds, each sprouting with a hard cut at every 10% | can't flicker, can't feel like a slot machine | NOW | S |
| 10 | Download in plain words ("12 of 40 GB, about 40 min"; "stopped", never a spinner) | the honesty rule | NOW | S |
| 11 | Eyes toy on a child's page: the D-pad moves only their eyes | the rules, taught by play | NOW | S |
| 12 | Picture-first day page for the child who can't read yet | fixes the client's real complaint | NOW | M |
| 13 | Planets computed on the stick from orbit formulas, no network | light as hell, no feed to fail | NEXT | M |
| 14 | Meteor showers on their peak nights: one slow streak, only while the view travels (dates to check) | a real date, not a game | NEXT | M |
| 15 | Space station pass chip, marked "predicted" (data feed to check) | the sky is busy for real | NEXT | L |
| 16 | Stories from more than one tradition, curated by Laurie, sourced | kind and honest; her anthropology eye | NEXT | M |
| 17 | Each child pins one star as theirs (a ring in their colour); hops start there | a reason to come back, with no points | NEXT | S |
| 18 | Constellation figures drawn by Laurie | her hand is the brand | NEXT | M |
| 19 | Friends' cities on the globe (a grandparent's town, a parent's) | the client "would pay more" | NEXT | M |
| 20 | OK on a city dives into that city's own big sky | the brand promise | NEXT | L |
| 21 | Toads asleep till February, crossing once on the first mild wet night (threshold to check) | the real year | NEXT | M |
| 22 | Sunset bell, only if the home screen is already on | knows what day it is | NEXT | S |
| 23 | Washing line that tilts to the real wind in three still steps | weather you can read | NEXT | M |
| 24 | The square nods once when a download is done; no badge | one mover, no reward loop | NEXT | S |
| 25 | Severn tide line, with the February bore marked "predicted" (22–23 Feb 2027, to check) | of its place | NEXT | L |
| 26 | Goodnight: at a set bedtime the child's page dims, one bell, then dark | a telly that knows the day | MAYBE | S |
| 27 | Hide stars Bristol can't see, for an honest town sky (around magnitude 4, guess) | mimic the natural world | MAYBE | S |
| 28 | Balloon Fiesta nightglow on its nights (13–14 Aug 2027, to check) | of its place, honest about the wind | MAYBE | M |
| 29 | A starling murmuration on dry dusks in season, labelled as the season, never "tonight" | of its place | MAYBE | M |
| 30 | Planet tones from orbit ratios | a wild nod to the music of the spheres | MAYBE | S |

**Top picks:** 1 + 2 + 3 together (stargazing feels like a place), 5, 6, 9 and 12.

**Hold back:** 15 and 25 until the stars are right. Both need a feed and an "asked 3 h ago" line.

## Open questions for Laurie (5)
1. **Clock and UI face.** Recommend DM Sans (bundled subset, Light for the clock), with Roboto as fallback. Alternative: Roboto Light, adding no file.
2. **Stargazing clue on the big sky.** Recommend the faint constellation figure, still, at 16%. Alternative: one star with a thin still ring.
3. **What sits where the fire is by day.** Recommend the window patch of sun, still, redrawn once a minute. The picnic becomes a weekend extra.
4. **Constellation drawings.** Recommend you draw the twelve winter figures yourself as single-line drawings. Until then, lines only.
5. **The idea line.** Recommend "The telly that looks out of the window" as the book's idea, under the mission.

## Guesses to check on the telly
- The DM Sans subset size.
- The 70% repeat turn.
- The 30 min ink dwell.
- The fire hexes.
- The globe dusk tints.
- The planet colours.
- The low-sun-clear row at 7.09:1, the tightest contrast pass.
- The eye shapes on the cast sheet, which are a sketch of the built ones.
