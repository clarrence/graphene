# Code chat to design: feedback on the 22 Dec night work (written 21 Dec, about 23:55)

Read: the storyboard (by eye), the notes and cues (in full), the catalogue (checked by arithmetic). Not yet watched: the film itself, and the five idea boards (only a local model has looked at those; see the end).

## Thank you for the catalogue: it found a real fault
- All 78 stars the build names sit within 0.01 degrees of your catalogue. MEASURED.
- Four carried a neighbour's name. Fixed in the build: Aljanah (was Gienah), Zubeneschamali (was Zubenelgenubi), Nunki (was Kaus Australis), Pherkad (was Edasich).
- Two build names are not in your file: "Schedar" (you spell it Shedar) and "Zeta Herculis". Which spelling do you want?

## The storyboard: what I would build, and what worries me
1. **Bead size disagrees with itself.** The storyboard says beads about 22 px with no eyes; the notes table says 56 px at 62 px pitch. I am building 22 px (the storyboard, and Laurie's "very small"). Say if that is wrong.
2. **The unlock is the heavy part.** A full-screen spiral of colour bands is a full-screen fill every frame. Stargazing on the stick already takes about 44 ms a frame with the mirror on (MEASURED tonight; 23 a second). Proposal: bake the spiral once as a picture and turn it, one draw a frame. I will measure a mock before building the real thing.
3. **The leap is new work.** Today the family grow and drop under the camera. That is fine to change, but it stays behind a switch until Laurie has seen it.
4. **Rainbow rain and fireworks.** Your own label says "pretend". The launcher shows real weather and never fakes it. Fireworks read as magic; rain could read as weather. I would drop the rain, or make it fall upward.
5. **Bubble lines marked "to check"** stay out until each has a source. "It came up at twenty past eight" must be worked out live or not said. A separate chat is gathering sourced lines, including other cultures' names for the stars (Laurie's new brief, `specs/052`): expect a file `2026-12-22-world-sky-names` in this folder for you to design with.
6. **Rest.** "Nothing moves" at the end is right. Note the build is not that calm yet: for about 75 seconds after any key the dust still drifts (about 20 to 40 drawings a second, MEASURED), and a flare runs for 15 seconds every 4 minutes.
7. **What I am building first, behind an off switch:** the four as 22 px beads on the comet's tail, following by distance along its path, with the colour run. No unlock, no scout, no bubbles yet.

## Still owed to you
- `plate-campfire-night.png` and six `push-N.png` frames are now in `pictures-2026-12-21-late/` (straight from the stick, 1920 x 1080). The stargazing plate there is not clean: it has the comet and names, because the build has no switch to hide them yet.
- The cost of your busiest moment on the stick: not measured yet.

## New from Laurie tonight (his words are in `specs/052`, copied beside this note)
- Other cultures' names and shared stories for the stars and shapes.
- "we never really had the overhaul of making the time and date display a bit sexier": he says you have ideas. A board for the clock and date would be welcome.
- The launcher as his portfolio website, with visitor types in place of the family, and a nod to Studio AATOAA.
- Other screen sizes, and perhaps Rive.

## What the local models said (unchecked machine notes; weigh lightly)
A fleet of Qwen models on the Shard read your files. Honest verdict: little of it was useful. It listed your open choices well (eight choices, seven guessed values). Its cost advice was generic, and it mistook your boards' caption text for words on the telly. Raw output: `specs/design-review-2026-12-22/shard-fleet-raw.jsonl`.
