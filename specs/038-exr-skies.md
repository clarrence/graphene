# 038: Laurie's EXR skies (14 Dec 2026, about 03:20: "You will store them. You will study them. ... The stick will know its surroundings.")

**Stored:** `/Volumes/OWC-SSD/claude dumping/exr-skies/` (originals stay in `~/Downloads`; copies only; about
200 MB each, so not in Dropbox). Previews in `previews/`, numbers in `study.jsonl`.
**Tools:** `tools/exr_study.py` (reads them by hand; ImageMagick here cannot), `tools/exr_watch.sh` (watches Downloads).

## What they are (measured from the files)
Full-sphere panoramas, twice as wide as tall (about 5,000 to 6,000 px wide), 32-bit floating point, uncompressed,
red green blue, in the Display P3 colour space. No capture date, place or maker is written in the files.
By eye: one grass field with a hedge line and distant houses, in different light; one is a garden with a lit summerhouse.

| File | Size | By eye | Sky : ground light | Brightest point (height above horizon) | Range above median |
|---|---|---|---|---|---|
| 1e863749 | 4968 x 2484 | night, a moon or lamp in haze, noisy | 4.1 | -13° (a ground light) | 5.1 stops |
| 415f8823 | 5936 x 2968 | dusk garden, lit summerhouse | 9.9 | 45° | 5.8 stops |
| aedd21e4 | 5978 x 2989 | blue day, low sun behind cloud | 3.5 | 15° | 4.9 stops |
| bfccebc3 | 5530 x 2765 | deep dusk, moon up, noisy | 6.5 | -2° (horizon glow) | 5.4 stops |
| c2264588 | 5894 x 2947 | overcast day | 7.1 | 0.5° | 4.1 stops |
| e35e422e | 5530 x 2765 | dusk, moon up | 5.2 | 47° (the moon) | 7.5 stops |

Unknown: where and when each was made, what made them, and whether the numbers are true light levels or
relative. The night ones are grainy, and two show curved bands in the sky that look like stitching, not weather.

## What they could give the stick (ideas, nothing built)
1. **A true palette for each hour.** The launcher's sky colours are worked from formulas. These give the measured
   colour of her own sky and her own grass at dusk, day, overcast and moonlight: sky top, horizon glow, ground.
2. **A horizon of her own.** The hedge and tree line as one flat dark shape along the launcher's horizon, baked
   on the Mac from the panorama: a few hundred bytes, no image.
3. **Light direction.** Where the sun or moon sits in each gives the side the shadows under the people fall.
4. **Not on the stick:** the files themselves. One is ten thousand times the launcher.

Needs from Laurie: when and where each was taken, so each can be tied to an hour; and which way is north in them.

## Built, 14 Dec 2026 about 03:45: her land on the day line
- `tools/exr_horizon.py` traces where sky meets hedge, trees and roofs in panorama `c2264588` (the overcast day),
  216 steps round the full circle. The launcher holds it as 216 letters (`GridView.LAND`) and draws it as a low
  dark shape standing on the horizon line. Switch: `HER_LAND`. Cost: about 340 bytes. Picture:
  `design/shots-2026-12-13/v24-her-land-on-the-day-line.png`.
- The trace is rough: it takes "much darker than the sky above" as land, so dark cloud can fool it, and the
  other panoramas traced worse. North is unknown, so the land does not line up with where the sun rises.
- Also: `tools/exr_palette.py` gives sky, horizon and ground colours for each (`specs/038-exr-palette.tsv`). Not used yet.
- Test: the full telly test gave 4 of 10, then 9 of 10 on a second run, with no crash, while another helper was
  using the same virtual telly. To be run again alone before this is called tested. It is on the stick (55,746 bytes).

## 14 Dec 2026, about 04:05: moved, and one of them knows where south is
- **Moved** (Laurie: "you move them to graphene pls"): the nine EXRs are now in `2026-GrapheneCouch/exr-skies/`
  (1.7 GB; each size checked after the move). Downloads holds none. `tools/exr_watch.sh` now moves new ones there.
  An earlier copy is still at `/Volumes/OWC-SSD/claude dumping/exr-skies/` (a spare; delete when wanted).
- **What they are, seen:** six in daylight (one a garden with a pergola and a bare tree, five a field edged with
  hedge, trees and roofs) and three at night with the moon up (34, 47 and 47 degrees above the horizon).
- **Measured** (`tools/exr_lights.py`): the brightest point in each and where the horizon glows. No file records
  when it was taken. `415f8823` has the sun 5.9 degrees up with the glow beside it (sunrise or sunset).
- **South, conditionally:** in `aedd21e4` the sun is 15.5 degrees up. At Bristol in mid December the sun reaches
  15.2 at most, so if that photograph is from this month, its sun is due south. The launcher's land is now traced
  from that one and turned so south is the middle of the day line (`design/shots-2026-12-13/v25-her-land-facing-south.png`).
  Guessed, not known: the month, and that left to right in the picture is east to west.
- **To ask Laurie:** roughly when each was taken. With a time, the three moons each give a compass bearing too.

## 14 Dec 2026, about 04:15: ten skies in 1,308 bytes
- A tenth arrived (`cd2c89ac`, "one more just made now"): deep night, very dark and grainy, town glow along the
  horizon and one bright lamp. Its skyline trace is not to be trusted (the grain fools it).
- **`specs/038-skies.txt`** (copy at `exr-skies/skies.txt`): one line a sky. Kind (day, dusk, night), where the
  light is, how bright, four colours (overhead, mid sky, horizon, ground) and the skyline in 72 steps. 1,308 bytes
  for all ten, from 2 GB: small enough to live inside the launcher. Laurie: "if there's a way that you can encode
  all of that information into a smaller file, then that can get into the launcher ... some super duper wonder".
- **Not built yet:** the launcher using it. The idea: at any hour, pick the sky of hers that fits (day, dusk,
  night, how much cloud) and draw her field from these numbers: her sky colours as the gradient, her land as the
  silhouette, her light where it was. The Shard described each picture (`shard/aerogel/out/exr-2026-12-14/`,
  drafts, unchecked; he mistook the midday one for evening).

## Built, 14 Dec 2026, 09:45: the launcher picks from nine of her skies

- **What it does.** Each minute the launcher picks the sky whose light stood nearest to where the real sun or moon stands now (sun skies while the sun is above −4°, moon skies after), and turns that sky's land so its light is under ours on the day line. Code: `GridView.field()`, data `SKY_*` (nine lines from `038-skies.txt`).
- **What it says.** Choosing the sun (by day) or the moon (by night) on the day line adds "your field, sun 16° up" to the note, so the picture's own light height is always printed.
- **Left out.** The tenth sky (`cd2c89ac`, no light): too dark for the skyline trace to be trusted. A moonless night shows the land of the lowest-moon night.
- **Verified (virtual telly).** Four pretend hours gave four different lands (`design/shots-2026-12-13/v28-nine-skies-four-hours.png`). Telly test 10 of 10. APK 58,888 bytes (was 57,865).
- **Verified (stick).** Installed at 09:45 while the stick was asleep; size 58,888, Home helper listed, mic grant in place. Not yet seen on the stick's screen.
- **Guessed, not known.** That her photographs run east to west from left to right; when each was taken. The four colours of each sky are packed but not yet used.

## Built, 14 Dec 2026, about 10:20: each sky's colours

- The chosen sky's own colours are now drawn: a low, wide glow round the light (its horizon colour, fading through its mid-sky colour), and the land tinted toward its ground colour (40% by day, 20% by night). Data `SKY_COL`, code in `GridView.field()` and `sky()`.
- Verified (virtual telly): telly test 10 of 10; APK 59,430 bytes. At ten feet the glow is faint; whether it reads as "radiance" is Laurie's call.
- Stick: installed behind Óró at about 10:25; not seen on its screen.
