# Design QA request: the sky, the landing, the clouds (13 Dec 2026)

For the design studio. The engineer has built these on the virtual telly. Laurie's reaction so far: "oooh nice getting better". They need a designer's eye, not more engineering guesses.

Pictures: `design/shots-2026-12-13/v9-small.png` (the day line at rest), `v9-big.png` (the grown sky, OK on a mark), `v9-check.png` (both, cropped), `v8-check.png` (clouds), `v7-sticker-crop.png` (stickers).

## What Laurie asked for (her words)

- "im not seeing the suns arc represented at all ... this needs to WOWwwwww magesty of the universe nature, mother earth"
- "so as not to DEPRESS our vit D DEFICIENT viewer, can the SUNS HAZE on the line, be a little more delicious"
- Clouds: "stylised like toystory but with a tiny bit of POSITION wiggle on the individual cloud sections"
- "something a bit more magical in terms of transitioning into the view" (landing on a person; the jump cut stays)
- Moons in the seven-night strip: "I don't know whether the moons have a slightly different shape."

## What is built

1. **Sun's path**: a bold orange line over the daylight hours; grown, it runs on under the horizon as a dotted line. The moon's path is a thin pale line. Midsummer's and midwinter's paths stand behind, faint.
2. **Haze**: six stacked ovals over the daylight hours, rose at the edge (#FF7A6A), orange (#FF9A3C), gold at the heart (#FFD166). Banked down to 60% at night.
3. **Glows**: five soft rings round the moon (and the sun when up).
4. **Stars** (grown view only): 140, one in seven bright with four rays, twinkling.
5. **Clouds**: flat bottom, three bumps (small, big, middling), one merged shape, each bump wiggles about 1.5 px.
6. **Landing**: cut to the person's colour, then a circle opens from where they stood, 420 ms, slow then fast.

## Please judge, at ten feet

1. Does the haze read as warm light, or as stacked bands? (Software drawing: no true gradient is free. A baked gradient strip is possible if bands show.)
2. Haze palette: is rose-orange-gold right against the navy, by night and by day?
3. Is the grown sky majestic or busy? What goes first: the faint solstice paths, the moon's dashed line, some stars?
4. The clock and date show faintly through the grown sky. Keep, or knock out fully?
5. Cloud shape and grey: right family? Should they take the sunset's colour near dusk?
6. Landing reveal: is the full-colour flash too loud for a living room at night? Alternatives in `specs/024-motion-library-and-kids-mode.md` section on landing (the seat, the ripple).
7. The seven moons: same disc with a lit part, or another shape?
8. Time of day and weather across the whole launcher: what else should change with them (background, the cast's colours, shadows)? Laurie: "something that breathes and is in the world, is in nature."

Send back: marks on the pictures or a short list, and any colour values you want changed.
