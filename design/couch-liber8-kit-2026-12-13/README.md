Use this file first. Everything here is for a 10-foot UI on a Fire TV Stick 4K (D-pad only, 1080p render, weak GPU). Design for that chip, never a flagship.

**The spine is honesty.** The launcher shows what the device is doing. "See your data" is not a screen you visit; it is the wallpaper the whole system lives on. If a pixel could lie about state, delete it.

## The committed direction: the Night Post

A quiet field (`field`): a light sky by day, a dark one with stars at night. The stick's own network calls drift across it as small named particles: an envelope, a parcel, a postcard, each labelled with its real hostname in `data-name`. Calls your DNS block catches dissolve into dust with one soft pentatonic tone. Calls that got out keep drifting. That is the whole image.

Why this one:
- **It is the honesty rule made visible.** Nothing on HOME can say "all good" while the field shows otherwise.
- **Concrete creatures, not abstract tech.** Post is something a four-year-old already understands, so the same image becomes the KIDS "post sorters" toy (surface 3) with no new idea.
- **It is cheap.** At most 64 particles, one atlas, one draw call, 30 fps. It fits the chip. Fancy things (blur, bloom shaders, 4K) are not in the plan.
- **It makes the sound palette mean something.** The tone is the caught call. Hostname hash picks the note, so a host always sounds the same.

Digital rain exists once: the reveal wipe when the first real call is caught after install, built from the letters of blocked hostnames (not katakana). Never as decoration.

## Keep / evolve / kill

| Decision | What | Rule |
|---|---|---|
| KEEP | Pulsing voice orb | Six states: idle, listening, thinking, speaking, failed, offline. See VoiceOrb. |
| KEEP | Pentatonic note per button | It is the entire sound palette. See Sound. |
| EVOLVE | Iridescence | It shimmers when things move, and only then, on HOME. At rest it lives on the game-mode stickers (`iri-*`). See Motion. |
| KILL | Fake "live" badges, glossy chrome | Print the data's age on its face. Grey it past 30 minutes. |
| NEW | The shape cast | Your four creatures are the brand and the motion language. Rebuilt in Rive, light. In KIDS and Game Mode: Kids they are the guides. |
| NEW | Day and Night | HOME is light by day and dark at night, switching at local sunset. The sun is the circle creature on its real arc, with the day's calendar symbols; at night the moon and stars. See Sky. |
| NEW | The land answers the focused app | Four flat shapes on the horizon rearrange for whichever app has focus and take its two tones. See Sky. |
| NEW | Two game modes | Game Mode: Kids and Game Mode: Grown-ups. The only place pixel type lives. See Game modes. |
| KEEP | Pegasus-blunt empty states | Say the plain thing. "No games found :(" |

## Content fundamentals

- Say what is true, in short sentences. No marketing, no cheer, no "oops".
- Sentence case everywhere. The name is lowercase: `couch-liber8`, `liber8`.
- Numbers carry units in words: "12 s ago", "42 min old", never a bare "42".
- Failure copy: what failed, what still works, one action. "No internet. Game Mode and Kids still work."
- "Your own dumps only." The game modes never link to, name or suggest where to get games.
- A smiley is allowed on empty states and nowhere else: `:(`. No emoji.

## Visual foundations

**Themes.** Five, and the ids are stable. `day` (Day) is first and primary: HOME by daylight, a light field that is never pure white. **Light mode is the face:** every preview, screenshot and deck opens in Day. `home` (Night) is the same HOME after sunset: the honest dark screen, with stars; it is a switch, never the default view. `kids` (Kids) is calm: navy field, butter, coral and sky tiles. `arcade` (Game Mode: Kids) is an indigo field with butter sticker tiles and big pixels. `retro` (Game Mode: Grown-ups) is the console shelf: light sticker tiles on deep violet. Wrap a surface in `data-theme="retro"` to switch. Day and Night are one surface: it swaps at local sunrise and sunset, worked out on the stick from a town set by hand (default Bristol). No GPS, no network lookup.

**Colour.** Field is never pure black or white. Success is blue and failure is rose-red, never green and red, and no status is colour alone: each has a word or a shape. Particle classes have a shape too (envelope = passed, parcel that turns to dust = caught, postcard = unknown).

**Type.** `ui` = Atkinson Hyperlegible Next (400, 700), designed by the Braille Institute for legibility at distance and with low vision. It sets every title, label and sentence. `mono` = Atkinson Hyperlegible Mono (400) for hostnames and ages, because `l`, `1` and `I` must be told apart. Sizes are 1080p px (2px = 1sp). Floors: `body` 36px (18sp) for any sentence, `caption` 28px (14sp) for anything a person must read.

**Pixel type lives in the two game modes and nowhere else.** `retro` = Pixelify Sans and `tag` = Micro 5 appear only under `arcade` and `retro`, and even there only for the mode wordmark and big numerals. Game titles, system tags, labels, hints and sentences stay Atkinson. Pixel type is drawn at multiples of 11px, never under 66px, and every pixel title is looked at in a render before it ships. See Game mode type.

**Headline direction: Transport** (Kinneir and Calvert, the UK road-sign face). The slot is reserved and the file is not shipped: Atkinson Hyperlegible Next Bold stands in until you drop the file in. Do not add a Transport name to a font stack before then.

**Spacing and safe area.** 8px base. Keep everything that matters inside `safe-x` 96px and `safe-y` 54px (5% overscan). HOME: five 320x180 tiles with 32px gaps = 1728px, exactly the safe width.

**Corners.** `radius-md` 16px on HOME, `radius-lg` 24px on Game Mode: Grown-ups, `radius-kid` 40px on KIDS and Game Mode: Kids.

**Focus.** A solid `focus` ring outside a gap of `field` (`focus-ring`), tile scales to 1.08. By Day the ring is the cast's eye navy; at Night it is yellow. The ring is one sprite that slides. The game modes add a bloom sprite. Never rely on scale alone.

**Borders and shadows.** Borders use `line` (3:1+). No drop shadows on HOME. No gradients at rest except the game-mode sticker.

**Iridescence.** On the stick it is motion, not a surface (the prototype is allowed to be far shinier: see Shine, which also says what gets trimmed). When focus arrives a 6px iridescent sweep runs once around the tile edge; a caught call's dust takes the four `iri-*` colours; the rain wipe picks them up. It never sits behind text, never loops, and stops under Calm. At rest HOME is quiet, so a shimmer always means something just happened. In Game Mode: Kids the sweep is generous (it crosses the whole sticker once); in Game Mode: Grown-ups it stays on the edge.

**Imagery.** None on HOME except the sky (sun, moon, stars, calendar symbols), the land (four flat shapes on the horizon) and the cast in its fixed moments (front door, voice orb, empty states). The game modes use the pixel icon pack. KIDS and Game Mode: Kids use the cast as guides. See The cast.

**The cast.** Four flat shapes with two pill eyes: circle (`cast-circle`), square (`cast-square`), triangle (`cast-tri`) and quarter-circle leaf (`cast-leaf`), each on a soft ground ellipse, with unfilled ghost shapes drifting behind. It is your own identity, rebuilt from your Lottie mastheads, and it is the brand. By Day the bodies are a step deeper so they hold 3:1 on the light field; at Night, in Kids and in the game modes they are the bright originals. The eyes are navy in every theme. The eyes tell the truth: closed means asleep (Shard asleep, offline), crossed means failed. A cast colour is never a status colour. See The cast and Motion language.

## Iconography

The retro icon pack is 23 PNGs, 32x32, RGBA, 1px black outline, light bodies. That is 21 systems; two have a second version (GBC_1/GBC_2, SAT_1/SAT_2). Draw them only at whole multiples (4x = 128, 6x = 192, 8x = 256), with nearest-neighbour filtering, centred on the sticker. Never smooth, never rotate the icon (tilt the sticker instead). The black outline is why the sticker base is light: dark pads (PS2, VITA, PSP, SAT_1) vanish on a dark tile. Details: Assets to make.

## Contrast (WCAG 2, computed from the hex values)

Floors I held in all five themes: 7:1 for text, 4.5:1 for status text, 3:1 for borders, rings, particles, orbs, cast bodies on the field and eyes on a body.

| pair | Day | Night | Kids | Game Mode: Kids | Game Mode: Grown-ups |
|---|---|---|---|---|---|
| `ink` on `field` | 15.2 | 17.2 | 13.5 | 15.5 | 16.7 |
| `ink-muted` on `field` | 6.6 | 9.7 | 9.9 | 10.2 | 9.5 |
| `ink-stale` on `field` | 5.2 | 6.6 | 7.3 | 7.5 | 7.4 |
| `tile-ink` on `tile` | 17.2 | 15.8 | 12.3 | 15.8 | 14.4 |
| `tile-ink` on `tile-focus` | 18.0 | 13.7 | 14.2 | 17.6 | 16.5 |
| `line` on `field` | 3.7 | 3.6 | 4.5 | 5.0 | 5.1 |
| `focus` on `field` | 13.2 | 13.5 | 15.4 | 16.4 | 14.7 |
| `caught` on `field` | 4.5 | 10.2 | 10.4 | 11.0 | 9.8 |
| `passed` on `field` | 4.6 | 11.3 | 10.8 | 11.4 | 10.8 |
| `unknown` on `field` | 5.0 | 10.6 | 10.2 | 10.9 | 10.1 |
| `ok` on `field` | 5.4 | 10.2 | 10.4 | 11.0 | 9.8 |
| `warn` on `field` | 5.3 | 15.0 | 11.8 | 12.6 | 14.3 |
| `fail` on `field` | 5.0 | 6.6 | 5.7 | 6.7 | 6.3 |
| `orb-idle` on `field` | 4.6 | 9.4 | 7.4 | 7.9 | 9.0 |
| `orb-listen` on `field` | 3.8 | 15.9 | 12.6 | 13.4 | 15.1 |
| `orb-think` on `field` | 4.3 | 10.6 | 8.4 | 8.9 | 10.1 |
| `orb-speak` on `field` | 3.9 | 10.2 | 8.1 | 8.6 | 9.8 |
| `orb-fail` on `field` | 5.0 | 6.6 | 5.7 | 6.7 | 6.3 |
| `orb-off` on `field` | 3.7 | 5.7 | 4.5 | 5.0 | 5.1 |
| `cast-circle` on `field` | 3.1 | 6.7 | 5.3 | 5.7 | 6.4 |
| `cast-square` on `field` | 3.1 | 13.9 | 11.0 | 11.7 | 13.2 |
| `cast-tri` on `field` | 3.0 | 12.4 | 9.9 | 10.5 | 11.9 |
| `cast-leaf` on `field` | 3.1 | 6.7 | 5.3 | 5.7 | 6.4 |
| `cast-eye` on `cast-circle` | 4.3 | 5.4 | 5.4 | 5.4 | 5.4 |
| `cast-eye` on `cast-square` | 4.3 | 11.1 | 11.1 | 11.1 | 11.1 |
| `cast-eye` on `cast-tri` | 4.4 | 9.9 | 9.9 | 9.9 | 9.9 |
| `cast-eye` on `cast-leaf` | 4.3 | 5.4 | 5.4 | 5.4 | 5.4 |

`ink` is for text on `field` only. On any tile use `tile-ink`. Check on the actual telly: panels, overscan and picture modes change what 7:1 looks like.

## Rive

This will be rebuilt in Rive. Every component here is written as a state machine with named inputs so it ports directly. See Rive map.
