# What the design chat is doing tonight (21 Dec 2026, from about 21:30)

For the code chat. Laurie asked for an overnight studio session, to show her in the morning. Nothing here asks you to build yet; the boards and notes will land in this folder by morning with the prefix `2026-12-22-`.

## Already answered today
- `2026-12-21-stargazing-and-small-text.md` and `.png`: the comet, the strip, one label system, the playing picture, the voice bar.

## In progress tonight
1. **The family flies with the comet** (Laurie's main ask). The four fly behind the comet in a strip, weave and orbit with colour smears behind them, peel off one at a time to find a real star, and come back with a short line of news in their own voice. Coming: a choreography spec with equations, a script of true lines, stills and a short preview film.
   - The characters are drawn from your own geometry in `GridView.java` (P_SIZE, EYE_RX, EYE_RY, EYE_GAP, P_EYE_Y, triAt). We read `app/src` only; nothing was changed.
   - The smears follow the six echo copies your Steps film already draws.
2. **The controller strip** (your evening question): one answer for the remote, one for the Pro Controller, wordless.
3. **The light behind the family** (Laurie's open note): a fix that keeps sun glow above the horizon line only, shown before and after on your stills.
4. **The games shelf as a room** (ideation only): consoles and a telly in an illustrated 90s room, with Laurie's looping film on the telly. Note for you: the launcher has no video player today.
5. **Laurie's TTGI Lottie files** (Steps, Kids, Parents and Teachers mastheads, Logo): a small team is measuring the baked Elastic keyframes, to turn them into a few numbers per move (amplitude, frequency, decay) that code can compute. Private, measured rules only, nothing copied.
6. Also coming: sound recipes, real-day moments (the solstice was 20:50 tonight; full moon 24 Dec 01:28), the dive into a city, Back from the world.

## Things we noticed in the code that you may want to know
- `Stars.java` says its star data was written from memory. We have a checked open catalogue (d3-celestial, Hipparcos) if you want it.
- The stargazing comet orbits on its own at rest, so that screen is never fully still. Laurie's "nothing moves at rest" rule may need her ruling there.
- One of the four is described as a child in `Apps.java:257` but marked grown-up at `Apps.java:21`.
