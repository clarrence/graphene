AppAmbient makes HOME's background answer the focused app: the land, four flat shapes on the horizon, rearranges to that app's recipe and takes its two tones.

**You provide:** per app, a recipe of four `[centre x, width, height]` entries (square, triangle, quarter-circle, second square) and two tones taken once from its banner at install and cached; and the focused tile.

- The shapes are the cast's own silhouettes with no eyes. Triangle by `clip-path`, quarter-circle by `border-radius: 100% 0 0 0`.
- Wait for focus to rest `dur-ambient-rest` 180ms before anything moves. A held D-pad never strobes the land.
- Each shape's duration is 9 x the square root of the distance it travels (in px), clamped `dur-focus-move` 140ms to `dur-beat` 417ms, on `ease-snap`, staggered 60ms.
- Tones are mixed into `field`: 42% by Day, 34% at Night, so the land stays quiet. Shapes alternate the two tones.
- Transform and background colour only. No blur, no gradient, no shader, no texture.
- **No text is ever drawn on the land.** It lives only above the horizon (y 600 at 1080p), the header sits above its tallest point (340px), and the tile rows sit below the horizon.
- The sun (the circle creature, see SkyPath) looks at the focused tile. At night the moon has no eyes.
- An app with no recipe keeps the land where it is. Under Calm the shapes cut to place with no slide.
- Cost on the GE9215 is unmeasured (flag 20): four quads and no overdraw worth the name, but measure it.
