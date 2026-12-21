# For the design chat: the clouds (handed over by Laurie, 13 Dec 2026, about midnight)

Laurie's words on the three tries so far:
1. Bumpy clouds with bits hanging under: "annoying little blobby underhanging bits".
2. Flat-based bumps: "The Toy Story clouds are getting a bit dull ... bring them back to the brand."
3. The same with two eyes: "That doesn't mean slap some eyes on them. I think that's a bit lazy."
4. Three rigid pieces (quarter circle, circle, quarter circle) with a shadow strip: "horrendous".

So the code side has stopped guessing. The clouds on the stick are back to try 2 until design answers.
Pictures of each try: `design/shots-2026-12-13/v15-shelf-ear-memory-flat-clouds.png` (2),
`v16-consoles-logos-cloud-eyes.png` (3), `v17-tiles-as-signs.png` (4).

## What a cloud has to do (these are facts the launcher knows; do not lose them)

- **How many** clouds = the real cloud cover, in sixths (0 to 6), from the weather feed.
- **Which side they sit on and drift in from** = the real wind direction. They move only for about 1.5 s when
  someone comes back to the screen. At rest nothing moves, ever.
- **Rain or snow** falls under them when it is really raining or snowing. Heavy cover may darken them.
- Day, dusk and night each need a colour. At night the moon and stars are behind them.
- Their place and their outline are made up. That part is free.

## Where they live

- On the day line at the top of every shelf: the line is at y 97 on a 1920 x 1080 screen, the clouds sit on it
  across x 420 to 1500. Each is only about 60 to 110 px wide and 50 px tall there. Read from three metres.
- On the opened sky view the same clouds sit higher and can be up to twice that size.

## What the brand asks (Laurie's rules)

- Shapes are rigid. They never squash or stretch. Eyes and shadow do the acting, but eyes on clouds are refused.
- The cast is four flat shapes: triangle, circle, square, quarter circle. Flat colour, navy `#1B1140` eyes.
- Long stillness, one mover at a time, hard cuts on a jump.
- "More considered" is her word for what is missing.

## What the engine can draw cheaply

Flat filled paths: circles, arcs, rectangles, rounded rectangles, straight lines, dashes. One or two flat colours
each, no blur, no gradients inside a cloud, no image files. Up to six on screen. A cloud may be several pieces.

## What we need back

One cloud, drawn as numbers: each piece as a shape with x, y, size in a 100 x 60 box, its colours for day, dusk,
night and heavy weather, and how it arrives and leaves (which piece moves, how far, how long). A hand sketch
photographed is also fine. Put it in `design/from-design-chat/` and tell the code chat it is there.
