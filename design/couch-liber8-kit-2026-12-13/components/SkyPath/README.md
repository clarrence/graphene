SkyPath draws HOME's sky: the sun, which is the circle creature, on its real arc with calendar symbols riding it; the moon and stars at night.

**You provide:** the town's latitude and longitude (set by hand, default Bristol), the date and time, today's calendar events as a time plus a symbol, and the focused tile.

- Day (`data-theme="day"`): a dotted line along the sun's real path for the date, and the sun at its place on it. "up" and "down" times are printed below the horizon in `data-age`.
- **The sun is the circle creature.** Its eyes look at the focused tile (`guide` class, `--lx` / `--ly`).
- Calendar: a symbol in a 56px disc at its time on the arc. No titles on screen; OK on a symbol shows its title.
- Night (`data-theme="home"`): the moon with its phase and **no eyes** (the orb is asleep), and at most 40 stars twinkling between two alpha frames over `dur-twinkle`. A mark on the horizon shows where the sun comes up, with the time.
- Order, back to front: stars, the land, the arc and symbols, the sun or moon.
- Follow the sun by default; Settings can pin Day or Night. The swap is one `dur-screen` cross-fade.
- Everything is a flat shape or a sprite. Nothing is blurred. No text is drawn on the sky or the land.
- The sums run on the stick. No GPS, no network lookup.
- VoiceView: one element. "Sun down at 16:04. Three things today."
- The moon's position is an approximation; use a proper ephemeris in the app if it matters. Unmeasured on the stick.
