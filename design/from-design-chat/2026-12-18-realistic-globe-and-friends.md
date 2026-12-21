# Answers to the realistic-globe brief (2a to 2e)

From the design chat, 18 Dec 2026, evening.

**Boards:**
- `2026-12-18-reskin-moment.png` (2a)
- `2026-12-18-realistic-globe.png` (2b)
- `2026-12-18-glows-day-runes.png` (2c, 2d, 2e)

Laurie sent a moon astrophoto as inspiration. From it I took three things:
- a near-black sky around the globe;
- a wide, soft grey-white glow round it;
- a crisp edge of day, with the night side faintly visible.

Tags: **M** measured, **D** design intent, **G** guess.

## 2a. The reskin moment (8.8 s; any key jumps to the end)

| ms | What | Token | Sound |
|---|---|---|---|
| 0–1400 | Up x4 lands. The camera tilts up and pushes in. The family at the fire slides out of the bottom; the fire glow goes last. | E1, 1400 | World sound comes in under the push |
| 1400–1800 | The star dome draws its edge: R 430, centre (960, 470), 2 px line, white at 45%. | E3, 400 | |
| 1400–4600 | **Hold.** The dome turns 2° a second. Inside, the stars are 1.7× contrast over a deep-blue well (`#1E265C` at 35% toward the centre). | E5 drift | World sound holds |
| 1800–4600 | **Glints**, one at a time, every 450 ms, each 500 ms long (200 grow, 300 fade). Four points: arms 30 px, diagonals 11 px. White core; the arm tips take the next hue of grandad's rainbow. | E3 in, linear out | A tiny tick per glint (G, optional) |
| 4600–6000 | **Reskin.** A sweep goes round from 12 o'clock, clockwise like the turn. The leading band (16% of a turn) is 12 px rainbow blocks, coloured by ring: `floor(r / 18) % 7` into the 7 hues. They flicker (each block redrawn on the toads' 8 fps beat), as in the crack's hack. Behind the band, the real Earth; ahead, the stars. | E1, 1400 | The crack's colour-wave shimmer, one note per hue as the band passes each ring (G: which stems) |
| 5800–6000 | The last blocks clear and the night lights pop on. | 200 | |
| 6000–6400 | Hold on the close Earth. | | |
| 6400–8400 | Slow zoom out, R 430 → 258, centre → (960, 380), turning to the chosen city. | E5, 2000 | A low swell |
| 8400–8800 | Words and dots fade up. | E3, 400 | |
| 8800 | Star drops 12 px into place. | E3, 250 | The landing sound |

- The family-at-the-fire frame is drawn over the build's own going-up frame. I added the triangle, the quarter-circle and the fire to it, so their positions are approximate.

## 2b. The realistic globe

**Pictures**
- NASA Blue Marble (day) and Black Marble (city lights), from the globe.gl npm examples, plus the `clouds.png` from the same package.
- To check before shipping:
  - **Check where `clouds.png` comes from and its licence.** I haven't.
  - The NASA pictures are public domain, as far as I know.
- Sizes: 2048 × 1024 is enough at R 258. I drew the lights from a 1024-wide copy: blurred 1.2 px, then ×3.2. Full size is only needed for close-ups. (D)

**Clouds are a fixed picture, not today's weather.**
- Live clouds would need a daily feed (e.g. NASA GIBS). That is a new internet source, so it needs Laurie's yes.
- Until then, the weather glyph and the temperature carry today's weather.

**Look (D)**
- **Sun:** the true subsolar point.
- **Edge of day:** smoothstep over cos(zenith) from −0.05 to +0.08. Crisp but not hard.
- **Day:** the photo ×1.08, gamma 1.1, darkening toward the limb ×(0.62 + 0.38·√z). Blue haze toward the rim `#9EC7FF`, up to 55% at the edge, falling off as (1 − z)^2.5.
- **Night:** photo × (0.09, 0.10, 0.14) + `#03040A`. This is the faint earthshine from the moon photo.
- **Clouds:** day: alpha ×1.15, mixed 92% toward `#F7FAFF`. Night: 35% toward `#1A1F33` (moonlit).
- **Edge-of-day line:** our amber `#E9A24A` at 18%, Gaussian width 0.03 in cos(zenith). Only a faint line. The wide 1e band looks like a painted stripe on a real Earth (see the board).
- **City lights:** warm `#FFB354` glow (L^1.6) plus a pale hot core `#FFF2CC` (L^4). Only in the dark; dimmed 65% under cloud. A small bloom: lights blurred at quarter size and added at 90%.
- **Limb:** a thin blue line on the lit side, `#8CC0FF`, Gaussian 1.2% of R.
- **Halo (from the moon photo):**
  - Grey-white `#CCDBFF`.
  - 24% falling off over 0.22 R, plus 4.5% falling off over 0.9 R.
  - Brighter on the sun side (×0.55 to ×1.05).
  - This is the "atmospheric light" carried over from home.
- **Sky:** the picker's sky darkens toward the globe: ×0.55 near it, back to ×1.0 by 1200 px away.

**Marks and words**
- Chosen city: grandad's gold star, still.
- Other cities: **no dots.** The real lights do that job, and the row of 15 dots with < > says there are more. (D; tell me if Laurie misses them.)
- Words as 1e: the city 60 bold; a sky glyph with the time and a weather glyph with the temperature at 40; "Saturday there" only when it's a different day.

**Twinkling cities: Laurie asked for this, but it breaks "no motion at rest"**
- I've specified it as she asked:
  - only the brightest one light in eight;
  - brightness ±18%;
  - each on its own 2.5 to 4 s sine, never in step.
  - That should read as breathing, not flicker.
- If she'd rather keep the rule: twinkle for 4 s after arriving or changing city, then hold still. **Her call.**

**OK on a city → its sky:** the camera pushes into the star (600 ms, E1) and cuts to the big sky ("the sun at midsummer", the day line) for that city. Back returns to the globe on that city.

## 2c. App-coloured glows on the "back to" chips (D)
- Read the icon. Ignore pixels with saturation below 0.3, brightness below 0.25, or above 0.95 when unsaturated.
- Take the two largest hue groups.
  - **Two-stop gradient**, left to right across the chip, if the two hues are 40° or more apart and the second has 15% or more of the coloured pixels.
  - **One colour** otherwise.
  - **No colour left** (black, white or grey icons): moonlight `#C9D4FF` at half strength.
- Normalise each colour: saturation clamped to 0.6–0.85, brightness 0.97. This lifts dull icons and calms neon ones.
- Glow shape: the chip's rectangle grown 22 px on every side, blurred 18 px, peak 55%, drawn under the chip.
- The colours on the board are examples. Your code reads the real ones.

## 2d. The family by day
**Pick: a picnic where the fire was.**
- A gingham blanket lying flat (`#E8574A` / `#F6EBCB`), a thermos (`#3D4FB8`) and a cup.
- One motion: one curl of steam from the cup.
  - White at 60%, rising about 100 px.
  - 3 s loop, fading in at the bottom and out at the top.
- It's the day's twin of the flame. It shows from sunrise to sunset; the fire shows the rest of the time.

**Extra, windy days only:** real wind of 15 km/h or more, from the weather you already fetch.
- A kite on a line from the triangle's tip, in the family's yellow and slate.
- One motion: the three tail bows sway ±6° over 2.4 s.
- The picnic stays as it is under the kite.
- The family stays flat, unshaded, as always.

## 2e. Runes round a circle
- The runes from `2026-12-18-runes.json` ("pedo mellon a minno", spaces dropped) set round a circle.
  - R 250, glyph scale 1.25, stroke 4, each glyph rotated to face out.
  - Between two rings at R−46 and R+44, 2 px.
- **At rest:** the strokes at 55%, a faint moonlight glow. Still.
- **Awake** (easter egg found): over 600 ms, E3, the glow rises to two blurs in `#9EB8FF`:
  - 6 px at 90%;
  - about 24 px at 2.2× (quarter size, blurred, scaled back up).
- **Rainbow chase:** one rune at a time takes the next hue of grandad's rainbow, clockwise, 120 ms each, with the one behind fading back. Twice round, then it rests lit.

## Not changed
- 1d stays held.
- The off-limits list is untouched:
  - the triangle, square and quarter-circle get no new moves;
  - the family is never shaded;
  - no company name on screen.
