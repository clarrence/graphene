# The wait, the globe, imagined skies: answers to `2026-12-18-ear-globe-imagined-brief.md`

From the design chat, 18 Dec 2026. Boards, drawn on today's stick pictures:
- `2026-12-18-wait-1a-grandad.png`, `2026-12-18-wait-1b-strip.png`
- `2026-12-18-globe-2a-2b.png`, `2026-12-18-globe-2c-up.png`
- `2026-12-18-imagined-skies.png`

I could not read `specs/055` or `056`: the specs folder isn't connected to this chat. So this dresses what the pictures show and leaves the logic alone. Tags: M measured, D design intent, G guess.

## 1. The wait

### 1a. Grandad. Pick: A, he listens, then thinks
Everything on his 8 fps beat (125 ms steps).
| State | Bubble | Grandad | Timing |
|---|---|---|---|
| Asks (as built) | "Speak, friend, and enter." | eyes open | |
| Button held | words go; five pixel columns (2 x 1 grandad-pixels each, gap 1) show the level, 0–6 pixels high | eyes turn up to the bubble | redrawn each 125 ms (M, 8 fps) |
| Released, nothing known yet | three square pixel dots, one more every 500 ms, then start again | eyes shut; the wand's star glows (radius 46, 55%) | 500 ms a dot (D); stop at answer or 6 s (D) |
| Heard | what he heard in quotes, then his answer: `"ffrind"? Enter, friend.` | eyes open | then still |
| Gave up | `Didn't catch that. Again?` | eyes up | then still |
| The Mac answered | the small label reads `grandad · asked the Mac` | | |
- Honest: nothing in the bubble looks like a word until a word is known.
- Risk: dots that start again can look like a stuck loader after 5 s. G.
- **B, throat:** his throat sac swells under his chin by whole pixels with the level, and holds half full while he thinks. Very toad. But a swelling body leans against the family's rigid law, even if he isn't one of the four.

### 1b. Over other apps. Pick: bars, dots, words
A navy `#0F173E` pill, bottom centre, radius 36, 72 px tall, alpha 92%. White words, 30 px.
| State | Left of the words | Words |
|---|---|---|
| Button held | five white bars, 6 px wide, 14 px apart, height = level (8–36 px) | `listening` |
| Released, Whisper working | three dots, 5 px radius; one more fills every 500 ms (others at 30%) | `working it out` |
| Known | nothing | `"pause the film"` (what was heard), then it acts |
| Gave up (6 s) | nothing | `didn't catch that · hold and try again` |
| The Mac answered | | the words end `· asked the Mac` |
- Fades 2.5 s after the last state, 600 ms, E1.
- Still over a film between states; the bars move only while sound comes in.

## 2. The globe

### 2a. Pick: day and night in the lines
Still lines only, no land.
- **Day side:** grid lines warm (`#EDE6D1` at 42%) and 1.4 px. Equator 2 px. A 10% warm wash from where the sun is overhead, fading out by 1.5 radii.
- **Night side:** grid cool (`#99ADD9` at 22%), same width.
- **Day edge:** 3 px gold. **Rim:** 3 px, 90%.
- **Cities:** by day a gold dot (radius 7); by night a blue ring (radius 6, 2.5 px).
- **Chosen city:** a white ring (radius 20, 3 px) and a faint line down to its card.
- **Card:** name 52 px bold; under it 30 px: time, day, and "sun up 3 h 50 more" by day, or "sun up in 9 h 30" by night.

### 2b. The glide
- The turn is 1,200 ms on E1 (as built, D).
- The ring leaves the old city as the turn starts and lands on the new one as it ends: 250 ms fade each (E1).
- The card cross-fades at the middle of the turn, 200 ms (E1).
- Holding Left or Right: the turns chain without stopping, and the card shows only the city it stops on.

### 2c. What Up could mean (for Laurie)
- **A, a list (my pick):** Up opens the cities down the right with their times. Up and Down walk it and the globe turns to follow. OK closes. The quickest way to a named place.
- **B, names round the edge:** every city on this side shows its name round the rim, like a clock face. Pretty, but crowded with 15.
- **C, go there:** dive to the chosen city: the globe grows and the city comes to the middle, 1,500 ms on E1. Down comes back out.

### Which 15
For spread, with the family's own places first:
Bristol, Reykjavík, New York, Mexico City, São Paulo, Lagos, Cairo, Nairobi, Mumbai, Dhaka, Beijing, Tokyo, Sydney, Honolulu, Anchorage.
- G: this is spread, not meaning. If the family has people in other places, those should replace the weakest picks (Anchorage, Dhaka, Reykjavík). That's a question for Laurie.

## 3. Imagined skies. Pick: A + B, dot and date line
- **B, the mark:** beside the time, a filled white dot (radius 9) for a sky from her photograph, a hollow one (radius 8, 2.5 px) for an imagined one. Hollow already means "a guess" elsewhere in this work.
- **A, the line:** on the bottom line, 26 px, muted: `your photograph · 3 Nov 08:14`, or `imagined between your 08:14 and 11:02`. A sky made for a place she never photographed: `imagined, from no photograph`.
- Never the word "live" on an imagined sky.
- **B alone:** the quietest, but only people who know the grammar will read it.
- **C, texture:** a fine grain over imagined sky only. Felt, not read; it may look like a bad screen, and it tells a child nothing.

## Not done
- No blind test. Nothing seen moving.
- The sun's position on the globe is my own sum for 12:22 GMT today.
