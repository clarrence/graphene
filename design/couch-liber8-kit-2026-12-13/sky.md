# Sky

HOME's field is a sky over a horizon. It is the same surface by day (`data-theme="day"`) and by night (`data-theme="home"`).

## Day and Night are one surface

- It switches at local sunrise and sunset, worked out on the stick from a town set by hand. Default: Bristol, 51.45 N, 2.59 W.
- No GPS and no network lookup. The sums run on the device (flag 19).
- A manual override lives in Settings: follow the sun, always Day, always Night.
- The switch is one `dur-screen` cross-fade. It never happens mid-press.

## Day

- **The sun is the circle creature,** riding its real arc for the town and the date. The arc is a dotted line from sunrise to sunset: low in December, high in June.
- **Its eyes look at the focused tile.**
- **"up" and "down" times are printed** below the horizon at the ends of the arc, in `data-age` style.
- **Calendar: just symbols.** Each event is a pictogram riding the arc at its time. No titles on a shared telly. OK on a symbol shows its title.
- The cast is a step deeper by Day so every body holds 3:1 on the light field; the eyes stay navy.

## Night

- **The moon, with its real phase.** No eyes: the orb is asleep.
- **At most 40 stars,** behind the land. Each twinkles between two alpha frames over `dur-twinkle`, staggered so they never pulse together. Off under Calm.
- A mark on the horizon shows where the sun will come up, with the time.
- **The cast does not change at Night:** bright bodies, navy eyes, the same as in Kids and the game modes.

## The land: the background answers the focused app (AppAmbient)

- Four flat shapes sit on the horizon behind the sun's arc: a square, a triangle, a quarter-circle and a second square. They are the cast's own silhouettes, without eyes.
- **Each app owns a recipe:** a centre, a width and a height for each shape, plus two tones taken once from its banner at install and cached.
- When focus **rests** on a tile for `dur-ambient-rest` 180ms, the shapes slide and grow to that app's recipe and take its tones.
- The tones are mixed into the field: 42% by day, 34% at night. The land stays quiet.
- **Motion:** each shape's duration grows with the square root of how far it travels (9 x the square root of the distance in px, clamped 140 to 417ms), on `ease-snap`, staggered 60ms. A held D-pad never strobes it. Under Calm it cuts.
- **Transform and colour only.** No blur, no gradient, no shader, no texture.
- **No text is ever drawn on the land.** It lives only above the horizon. The header sits above its tallest point (340px); the tile rows sit below the horizon.
- The first version was two blurred colour washes. In a render they read as stains, and blur is the dear thing on this GPU, so it was torn out (flag 20).

## Order, back to front

1. The field.
2. Stars (night).
3. The land.
4. The arc and the calendar symbols.
5. The sun, or the moon.
6. Everything with words on it.

## Cheap by design

- Flat shapes and sprites. Nothing is blurred. Nothing sits behind text.
- The sun and moon move once a minute, not every frame.
- All of it is unmeasured on the stick. If the field has to shed load, stars go first, then the land holds still.

## What the previews compute

- The sun's place, and rise and set: the NOAA low-accuracy equations. Times are shown in UK local time.
- Moon phase: days since a known new moon, divided by the 29.53-day cycle. Right enough to draw.
- Moon position: an approximation. Use a proper ephemeris in the app if it matters.
- The calendar symbols, app names, tones and recipes in the previews are samples.
