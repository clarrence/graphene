# Brief for the design chat: clouds that look like weather, and the four shapes' characters (14 Dec 2026)

From the launcher chat. Two asks. Pictures of the build as it is: `design/shots-2026-12-13/v29-…`, `v30-triangle-sits-tips-stands-flips.png`, `v31-consoles-with-her-pictures.png`.

## 1. Clouds
Laurie: "The clouds still feel a bit uniform compared to reality."
- **Now:** every cloud on the day line is the same three-bump shape at two or three sizes, evenly spaced, one grey. Clouds within about 280 px of the sun are lit warmer and brighter; the rest are dim.
- **What the launcher knows (real, from Open-Meteo, up to four times an hour):** cloud cover as a share of the sky, rain, temperature, wind. It could ask for low, middle and high cloud cover separately in the same request (no new source).
- **What we have of hers:** ten full-circle photographs of her field's sky, now packed as horizon-band pictures (`exr-skies/packed-pictures-2026-12-14/`, sheet `contact-sheets/D_all_ten_recommended.png`). Real cloud shapes over her own land.
- **Constraints:** drawn in code on a software canvas; no drawing at rest; flat shapes are cheap, gradients cost a little, pictures cost memory (about 0.8 MB per decoded sky band).
- **Please propose:** a small family of cloud shapes (how many, how they differ: flat-bottomed heaps, streaks, a sheet, wisps), a rule for which appear at which cloud cover and height, how they overlap and vary in size and spacing so they stop reading as a pattern, and how the sun's light should fall on them. Draw it on the real day line at 1920 x 1080, by day, at dusk and by moonlight.

## 2. The shapes' characters
Laurie: "it's probably time to really encode the characters of the shapes a bit more." Built today from your eyes-and-triangle note and the 3 Dec measurements:
- Tall oval eyes, 28 px apart. The triangle sits flat when not chosen and tips up onto its point when chosen (one rigid 82 degree turn, small overshoot). Chosen with OK, the triangle goes over backwards once and the circle spins once. The circle blinks most, the square least.
- **Open, and yours to shape:** what the square and the quarter-circle do that is theirs alone (when chosen, and when OK is pressed); the triangle's rock at rest and its long squints; whether the four joining together (her masthead film) should be the code screen's reward; one line of character for each shape that a child would recognise.
- **Law:** bodies never squash or stretch; eyes act; one mover at a time; long stillness; a person starts every motion and it ends in stillness.

## Added the same evening (Laurie's notes after seeing the builds)

3. **The sky is light, not a photograph.** We tried her field's photograph behind the day line; she said it was too literal ("a bit of a misnomer to just slap on the horizon like that"). What she wants: the EXRs "deeply read" and their beauty "cascade into our APK" as light that "reacts to the time of day, it reacts to the weather", and "it's not always there". Her references: Turner's smog paintings; incandescent, iridescent, soft. What is built now: each sky as 288 colours, spread as a soft wash behind the day line (`design/shots-2026-12-13/v34-…`). **Please design:** how that light should look and behave across a day and across weather (clear, broken cloud, overcast, rain, fog, moonlit, moonless); where on the screen it lives beyond the day line (does it touch the tiles, the people, the bottom row?); whether the true horizon ever appears, and when; and how the drawn cloud signs give way to it.
4. **Waking.** Each shape now wakes in its own way over 620 ms (triangle tips up, circle rolls in, square and quarter-circle rock once): `v35-each-shape-wakes.png`. Please say what each wake should really be, with timings, in the spirit of her films.
5. **Yesterday and tomorrow** on the day line: a first hint is built (`v36-…`): the line fades on past both ends with yesterday's sunset and tomorrow's sunrise marked faintly. Please design it properly.
6. **The bottom row:** life and toad buttons now sit on the left with music after them; settings may join. Please lay the row out.
7. **The wizard** (origin story in `specs/LORE_ORIGIN.md`): "maybe the wizard is present". Should the wizard ever be seen, and how small?
8. **An app switcher she can see.** Today it is only "hold OK on a person". Please design a visible one.

---

## Added 14 Dec, about 13:00: icons and tiles, the sun, the lens (Laurie's words, then the ask)

Pictures of the build these notes are about: `design/shots-2026-12-13/v41-light-strongest-at-sun.png` and
`design/shots-2026-12-13/v39-glass-clock-and-now.png`. Fonts she is considering for the clock, trimmed and previewed:
`design/fonts-2026-12-14/preview-two-clock-fonts.png` (IM Fell English above, Special Elite below).

9. **Icons and their tiles.** "I quite like the icons ... they are also looking a little bit flat to me. But I do like
   how the eyes pop in on them ... none of them are really sitting right inside the shape ... let's try and actually
   marry the icons and their tiles, because at the moment they just feel sort of awkwardly placed together."
   Ask: for each tile (Films & TV, YouTube, PC games, Settings, the Consoles, music, life, the toad), one drawing that
   shows icon and tile as a single object: where the icon sits, how big, what gives it depth without gradients that
   cost drawing time (one highlight, one shade, at most three fills), and where the eyes sit inside the shape.
   Deliver as flat vectors with coordinates in a 240 x 240 box; the code draws them, no image files.
10. **The sun alone.** "I don't know if I want a little representation of the moon in small, because it's ... sitting
    over the top of the sun in a slightly awkward manner ... just have the sun as the focus. And maybe the orange of
    the sun could have a little bit of a more God rays vibe." Code will remove the small moon from the sun mark and
    add rays. Ask: a drawing of the sun mark with rays at dawn, midday under cloud, clear midday and dusk: how many
    rays, how long, how soft, and whether they turn with the hour.
11. **Full sun mode.** "Maybe when we jump into full sun mode, that's when we see a sort of a SVG approximation of our
    landscape with more detail." Ask: one landscape silhouette for the opened sky, as a vector path under 60 points,
    in three depth layers, for a field edge near Bristol (hers; she will say which view).
12. **Rain on the lens.** "if there's a light drizzle, then there's a tiny bit of water effect ... almost like the
    lens of the viewer". Ask: what a few still drops on glass look like at ten feet in this palette: count, size,
    highlight. They will not move at rest.
13. **Arriving.** "the way that the character transition animates into its resting position is a bit fast. It just
    sort of catches the eye a bit." Code will slow it. Ask: a timing she would sign off, in milliseconds, for the fly
    to the corner and the settle.
14. **One app, several people.** "we might want a unique instance of the YouTube app for each user ... Stremio for
    each user". Engineering note, not a design ask: Android gives one copy of an app one set of data; a second copy
    needs a re-signed app under another name, or the app's own profiles. To be researched before anything is drawn.
15. **The clock's face, and lightweight glass.** Laurie, 14 Dec: "glassmorphism ... sparingly on the time", "a
    slightly more interesting font", "rainbow effects on the iridescent glassmorphism time", "lightweight
    glasmorphism pls", "show me options pls hand over to design". Fonts she has named: IM Fell English, Special
    Elite, VT323, Caudex, Silkscreen (all free to bundle; each trimmed to the digits, the colon and n, o, w: 1.8 to
    11 KB). Mock-up of all five in the glass style: `design/fonts-2026-12-14/clock-font-options-glass.png`. Her
    standing pick until she says otherwise: Special Elite for digits, Fell for the word "now".
    Ask: (a) choose one face, or one pairing, for the clock and "now", judged at three metres on a dark sky and on a
    bright dusk; (b) define the glass in at most four flat passes of the same glyphs (the engine has no blur and no
    shaders: a shadow, a pale rainbow fill, a brighter upper half, a hairline rim are what it draws now): colours,
    alphas, where the rainbow sits and how far it turns per minute; (c) say where else, if anywhere, glass may be
    used: the brief is "sparingly".
