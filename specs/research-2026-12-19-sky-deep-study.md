# Sky deep study: her captures re-measured, and the cheapest way to draw them (19 Dec 2026)

Research and files only. No app source touched, nothing built or installed, no photo left the Mac or entered the repo. Confidence tags: **M** = measured here from her stitched HDR panoramas, **E** = my estimate or physics, **W** = web (see the end).

Files made:
- `specs/sky-deep-2026-12-19.tsv`: 43 panoramas x gradient, glow, cloud statistics.
- `/Volumes/OWC-SSD/claude dumping/sky-zips/contact-gradients-2026-12-19.png`: one horizon-to-zenith colour strip per capture, ordered by sun height (-60 to +15 deg).
- `/Volumes/OWC-SSD/claude dumping/sky-zips/contact-panos-by-sun-2026-12-19.jpg`: all 43 panoramas as thumbnails in the same order (index = position in the strip sheet).
- `tools/sky_deep_stats.py`, `sky_deep_fit.py`, `sky_deep_perez.py`, `sky_deep_motion.py` (they read and write a scratch `deep.json`; set the path before re-running; run with `python3 -I`).

## 1. What is in the folder, and the videos

- `exr-skies/` is 4.1 GB: 32 EXRs, 49 `.url` links to the HDR app's zips, `Photos/` (31 JPG) and `Pix/` (26 JPG, mostly copies of Photos, 16 Dec IMG_3693 to 3727), 10 `previews`, `packed-pictures-2026-12-14/`, `light-read-2026-12-14/`, palette and study files. Nothing in it is newer than 18 Dec 19:01.
- The 49 zips (1.7 GB, unzipped 1.8 GB) hold only JPG (4,226), JSON and logs. 43 of them have a stitched panorama in `pano2/` (2048x1024 Radiance HDR, so 0.176 deg a pixel). The six without are the 2024 sets, which have no usable layout.
- **I found no video anywhere**: none in `exr-skies/`, none inside the zips, none in `sky-zips/`, and no sky or cloud clip elsewhere on the drives. The only `.mp4` near it is a cloud-tween test in `_archive/experiments`. If the videos are on her phone or in iCloud they never reached the Mac. **Needs Laurie: where are they?** Until then, time behaviour comes from the nearest thing, the 15:02 to 15:16 run on 18 Dec (ten captures in 14 min) and one 15:35 pair.

## 2. Per-capture re-measurement (43 panoramas)

Method (M): sky pixels only (bright for their row, not green-dominant, above 4 deg); medians per elevation band; sun position from the brightest blob; clouds from the log-luminance of the 40 to 85 deg cap. Compass check: on the 12 day captures the sun blob sits at azimuth 173 to 189, where the solar formula puts it (about 180 to 200), so the panoramas are close to true compass. Per-capture numbers are in the TSV; the patterns follow.

### 2a. Colour from horizon to zenith

Each row: hex at 80 / 45 / 20 / 6 deg up (hue scaled to mid-grey; real brightness in the TSV), sun height.

| Kind | Sun | 80 deg | 45 | 20 | 6 | Shape |
|---|---|---|---|---|---|---|
| Clear, deep blue (29 Nov 14:09) | +11.7 | #4575C7 | #5F9BF7 | #88CBFF | #C0F3FF | saturation falls 0.81 to 0.42 (blue minus red over blue plus red); horizon 4.7x brighter than zenith |
| Clear, sun about to set (18 Dec 15:35) | +2.5 | #5C95E1 | #6BAAF5 | #90DCFF | #B1ECFF | same, brighter band at 12 deg (3.1x) |
| Broken day, sun 5 deg (15:09 to 15:16) | +5 | #486EA3 | #6899D0 | #C9DAE6 | #C1C3B8 | deep blue overhead, hard turn to cream-grey below about 25 deg; horizon 3 to 4x zenith |
| Broken, sun high (17 Dec 11:51) | +15 | #8B97B0 | #A2AFC6 | #D0D4D6 | #C8D0D1 | washed, 2x horizon |
| Overcast bright (14 Dec 1pm, 16 Dec 12:36) | +14 to +15 | #B2C3E2 / #C8D2DD | #BAC9E2 / #C0CBD4 | #ADBDD1 / #B0BAC2 | #A4B1BF / #A5B0B3 | near flat; horizon 0.45 to 0.8 of zenith (darker, not brighter) |
| Overcast neutral (14 Dec 3pm, 9am) | +6 to +9 | #D7D7D0 | #CACAC3 | #BBBBB2 | #B6B6AC | flat grey-green, no blue at all (blue index -0.04 to -0.15) |
| Overcast dawn teal (2 Dec) | +0.3 to +1.1 | #98CEEB | #98CEE8 | #8DBED7 | #83B1C6 | one teal sheet, 0.5 to 0.9 darker at the horizon |
| Frost dawn (17 Dec 08:03) | -1.6 | #6F8DC2 | #799BD0 | #A7C7F2 | #EBEAD0 | blue to straw; horizon 3.1x |
| Lilac dawn (15 Dec 08:00) | -2.4 | #A099BA | #C6B7D5 | #D3BACE | #D3AFB4 | lilac to rose, almost flat (1.3 to 1.9x) |
| Violet dawn (16 Dec 08:00) | -2.0 | #E7BAFF | #D5B5FF | #BDA5FF | #8F80E4 | the odd one: **violet gets darker toward the horizon** (0.43x); one capture, may be a white-balance artefact |
| Deep twilight with glow (16 Dec 07:30) | -7 to -7.5 | #706A78 | #99909C | #E0C3C3 | #FFFFC9 | grey-violet to butter yellow; horizon 7.5x zenith and the glow reaches 30 deg up |
| Night | -35 to -60 | #A3A2A2 to #DCD697 | | | | near neutral; town glow lifts 12 to 20 deg to 2 to 2.6x zenith (olive-straw, not orange) |

Findings (M unless noted):
- **The gradient has a fixed shape**: zenith hue is saturated and low in luminance, and from about 30 deg down it desaturates to cream-grey while getting 2 to 5x brighter. It is a horizon haze band, about 12 to 25 deg tall.
- **Overcast skies are not blue and not gradient skies**: three flavours (neutral grey-green, cold teal, pale blue-grey). Their horizon is the same or darker.
- Her 3-stop test: a 3-colour ramp (80, 30 and 6 deg, linear between) reproduces all 8 measured samples to a median 8.3 of 255 per channel (p90 13). Two stops: 15 (p90 23). Five stops would be better still (not measured).
- Fitting a Perez/CIE 5-parameter sky (the standard formula) to individual captures drops the spread of log-luminance from 0.49 to 0.11 on the clear day and 0.4 to 0.14 on the clear low-sun ones, and about 0.5 to 0.12 to 0.15 on broken days at +5. What is left on broken days (0.2 to 0.27) is the clouds. But **the fitted coefficients jump around** (A from -5 to +2, C from 0 to 40): five numbers are not independent enough to fit from one panorama. So: fit a family offline, don't ship per-capture coefficients.
- The CIE overcast formula L = Lz(1 + 2 sin elevation)/3 fits her overcast skies **worse** than the data themselves (rms 0.14 to 0.38 against 0.07 to 0.22 for the fit; her overcast is flatter than the CIE sky, which puts the horizon at a third of zenith).

### 2b. Sun glow

Ring medians of luminance, relative to the 80 to 120 deg ring (M; the sun disc itself is blown out and a lens flare muddies the first ring, so trust rings 2 to 7):

| Sun | 0-3 | 3-6 | 6-12 | 12-24 | 24-48 | 48-80 |
|---|---|---|---|---|---|---|
| +5 deg, broken (15:09 to 15:16, six captures) | 15 to 44 | 5 to 10 | 3.3 to 5.1 | 3.1 to 5.2 | 2.3 to 3.3 | 1.1 to 1.3 |
| +12 to +15 deg, thin cloud | 10 to 15 | 3.1 to 9.7 | 2.0 to 2.9 | 1.9 to 2.4 | 1.3 to 1.6 | 0.8 to 0.9 |
| +0.4 deg clear (15:56) | 4.5 | 3.7 | 3.4 | 2.8 | 2.3 | 1.1 |
| Overcast (any height) | 1.3 to 1.7 | 1.4 to 1.7 | 1.4 to 1.7 | 1.3 to 1.6 | 1.2 to 1.4 | 1.0 to 1.2 |

- **The glow is two things**: a tight core (e-folding about 2 to 5 deg; fitted A = 18 to 90, s = 1.7 to 4.8 deg) and a **wide halo that is 2 to 5x the background out to 25 to 48 deg**. At a low sun the halo is the look. A single exponential fits poorly (rms up to 2); use core + halo, e.g. 1 + 25 exp(-d/2.5 deg) + 3 exp(-d/20 deg) at sun 5 deg, with the halo weight falling to about 1.5 at +15 deg.
- Overcast has no glow, only a 1.3 to 1.7x soft hot-spot: draw it as a very faint wide blob.
- At sun below the horizon the glow becomes a horizon band, not a spot: at -7 deg the whole eastern horizon is 7 to 11x zenith, 20 to 30 deg wide.

### 2c. Cloud cover, type, edges and brightness (M, reading the thumbnails too)

| Class | about n | Zenith-cap spread (log-lum SD) | Bright/dark (p90 over p10) | Edge strength (log-lum per deg, p95) | Look |
|---|---|---|---|---|---|
| Overcast stratus | 9ish | 0.05 to 0.14 | 1.14 to 1.4 | 0.02 to 0.06 | featureless; 3 shades (above) |
| Clear / near clear | 5ish | 0.13 to 0.17 | 1.4 to 1.5 | 0.08 to 0.10 | gradient only; faint haze streaks |
| Broken stratocumulus/cumulus | 14ish | 0.13 to 0.34 | 1.4 to 2.5 | 0.04 to 0.26 | patches 15 to 45 deg across; bright cream tops, grey blue-shadowed bases |
| Cirrus fans (17 Dec 11:51 and 18 Dec 10:31) | 2 | 0.18 to 0.34 | 1.5 to 2.5 | 0.10 to 0.12 | long soft streaks, white on blue |

- **Brightness**: cloud against clear sky differs only 1.4x to 2.5x in the zenith cap, so clouds are modest contrast. The lit cloud faces are **warm** (#E0D6C7 at sun 5.7 deg, cream) and shadowed bases are **cool grey** (#8797AF); the blue sky between them is the saturated #486EA3. Colour contrast beats brightness contrast: that is the cheapest cue to copy.
- **Edge softness**: the steepest edges change log-brightness by 0.1 to 0.25 per degree, which for a typical 0.4 to 0.9 contrast is a **3 to 8 deg transition**. This is an upper bound (the panorama is 0.18 deg a pixel and blurred by stitching), but the thumbnails agree: cumulus tops are crisp, bases and cirrus are soft. **A single blur radius is wrong**; cloud tops need a sharper alpha ramp than bellies.
- **Cloud scale**: a log-luminance field's radial power falls as k to the power -2.5 to -3.7 (median about -3.2 across 30 day captures; the dawn/low sun ones about -3.7). For a 2-D fractal noise, power slope = 2 + 2H, so **H is about 0.6 to 0.85, about 0.7**: each octave's amplitude is 2^-0.7 = 0.62 of the one below. That is the one number that turns a plain value-noise into her clouds: **4 octaves, gain 0.62, lacunarity 2, biggest feature 20 to 45 deg across**. (Caveat M, med: the slope also includes some sky gradient leaking through my high-pass; the spread is wide.)
- **Cloud type that matters for drawing**: the 15:02 to 15:16 run on 18 Dec (thumbnails 22 to 31) is a **cumulus bank lit from the low sun**, its tops cream and bases blue, clearing from 88% to 37% cover; 15:35 is clear. That is the most "designable" family and the best reference.

### 2d. Horizon haze

- At sun height 0 to 12 deg the haze band is 12 to 25 deg tall; its colour is cream (#C0F3FF clear, #D1D6C8 broken) and its luminance 3 to 5x zenith. In overcast the "haze" is just the sky colour, 0.45 to 0.9x.
- The trees and roofs cover 3 to 12 deg all round, so the lowest 6 to 12 deg numbers carry some tree contamination (limits M). The 12 and 20 deg samples are clean.

### 2e. Time behaviour (no video, so only the run)

- **Cloud speed and direction could not be measured**: phase correlation between consecutive panoramas gave a peak strength under 0.1 for all 12 pairs (shifts of 1 to 24 deg a minute at random headings). Each panorama is stitched from about 30 to 60 s of sweeping, so the clouds move while it is built; there is no still to compare. A real clip would settle it.
- What the run does show (M): between 15:02 and 15:16, cover fell 88% to 40% (about 3.4 points a minute), then 5% by 15:33. Zenith brightness fell 296 to 85 (-1.8 EV) in 14 min as the cumulus bank passed over and the sun dropped from 6.0 to 4.6 deg: **cloud, not sun height, drove the light in that window**. Between 15:35 and 15:56 the clear-sky zenith dims from 47.8 to 16.8 (-1.5 EV) as the sun goes from 2.8 to 0.4 deg: about 0.6 EV per sun degree near the horizon.
- Physics (E): angular speed at the zenith is wind / height. Low cumulus at 10 m/s and 1.5 km cross 23 deg a minute; cirrus at 30 m/s and 8 km cross 13 deg a minute; near the horizon both slow a great deal (foreshortening). Over a 1.5 s motion window that is 0.6 deg for low cloud: invisible. **So motion should be a glide once a minute, not a drift.**

## 3. Options compared

Costs for this stick: bytes in the APK; CPU time (the launcher draws on the CPU, so these are for an A55 core, **unmeasured on the stick**, tagged E); looks. Bytes marked M were measured here in WebP on the Mac.

| | Bytes | CPU per redraw (E) | Look | Weaknesses |
|---|---|---|---|---|
| A. Fitted **gradient table** from her sky: per state 5 colours (15 B) + glow core/halo (2 B) + cloud lit/shadow colours (6 B) = about 24 B. 12 sun bands x 4 weather classes = 48 states | **about 1.2 KB** (E) | gradient to a 1-column bitmap, 1,080 rows: well under 1 ms | Exactly her colours; horizon band, haze and dawn glow come with the table | No clouds; smoothness depends on stops (use dithering to kill banding) |
| B. **Perez/CIE family** (5 numbers per quantity) fitted offline to her panoramas | 15 to 30 numbers, **under 0.2 KB** (W) | 1 to 3 ms at 240x135 plus an upscale | Good glow and hour-to-hour smoothness | My fits showed unstable coefficients per capture; no night, no twilight; adds little over A when A is her own measured colours |
| C. **Hosek-Wilkie** | 3,240 floats: 13 to 20 KB (W, memory, not verified); a cut-down table 1 to 3 KB | 4 to 8 ms | Best clear-sky maths | Designed for clear sky and sun above the horizon (W); her skies are mostly broken or overcast and her twilight is the pretty part. The wrong tool |
| D. **Procedural noise clouds** at run time (value-noise, 4 octaves, gain 0.62) | **0 B** data, about 1 KB code | 160x90 cap x 4 octaves = 58k lookups: 1 to 3 ms; redraw once a minute | Soft cumulus; edges can use two alpha ramps (sharp top, soft base) | No sun-lit tops unless a second channel is made (cheap: sample the same noise offset toward the sun) |
| E. **Baked tile**: one 128x128 8-bit tileable fBm tile, scrolled and thresholded | **1.3 to 1.8 KB lossy WebP** (M: 128x128 cloud-shaped tile 1,338 B at q40, 1,838 B at q70; 64x64 0.7 to 1.0 KB; 256x256 2.9 to 4.0 KB) | 1 to 2 ms | Same as D but deterministic, no random seeds in code | Tiles repeat visibly if the sky is wide; use two tiles at different scales |
| F. **Sprite atlas** cut from her photos | real photos do not compress like noise: **10 to 40 KB a sprite** at 256x128 WebP (E, not measured); 8 to 12 sprites = 100 to 400 KB | blits only | Truest cumulus tops and cirrus | Her photos in the app (she said "photos are private... not in the repo"); sprites repeat; lighting is fixed to the day they were shot |
| G. **Blender plates** | clear 8 to 20 KB, broken 40 to 90 KB, overcast 15 to 35 KB at 960x540 (E, from the earlier options file); a 40-plate set 1.6 MB | one blit | Beautiful, but "imagined weather" | Biggest by 100x; fixed to the hours baked; **not** a Blender install on the stick (it is only a tool). The earlier Shard test was 4.5 to 9.3 s a frame |
| H. Strips of her real panoramas (what was switched off) | about 50 to 90 KB per strip | one blit | Real | Laurie found mixing between photo skies distracting |

Reading these: **the colours are the costly-to-invent part and cost 1 KB; clouds are the cheap-to-invent part and cost 0 to 4 KB.** Everything that makes it hers (hue, haze, glow, dawn violet) is a table. Everything that makes it a sky (cloud shapes) is noise with two tuned numbers.

## 4. Is Blender right? (her question)

No, not to ship. A Blender sky is a tool for **checking** a look on the Mac or the Shard, not a thing to put in the app. The reason is arithmetic: the cheapest Blender output that looks good is a plate (8 to 90 KB each), and covering sun heights x weather needs 40 of them (1.6 MB). The same variety costs about 1.2 KB as a table plus 2 to 4 KB of tile. And the tile itself does not need Blender: I made a cloud-shaped tile with ten lines of Python in a few milliseconds and its WebP is 1.3 to 1.8 KB. The Shard's test is useful for one thing: rendering a "good" image to compare the procedural result against, the way she would grade it. (Also from the web check: Blender 4.x's Sky node may have dropped Preetham and Hosek-Wilkie and kept Nishita; unconfirmed. Nishita also does twilight, but nothing here depends on it.)

And yes, **there is something more procedural that runs locally**: everything in A, D and E is a formula plus a few numbers. It runs on the stick with the Canvas the launcher already has, needs no network, and the "zero frames at rest" rule is kept (rebuild the bitmap once a minute; the glide is the only motion).

## 5. Recommendation: A + D/E, no sprites, no plates

**A fitted gradient table plus procedural cumulus noise, rebuilt into a small bitmap once a minute.** About 3 to 6 KB all told (table 1.2 KB, one or two baked tiles 1.5 to 4 KB, or just code), 1 to 4 ms of CPU a minute (E), all from her measurements.

Layers, back to front:
1. **Sky colour** (A): interpolate the 5-stop colour table between the two nearest sun bands, then dither. States and numbers come from the TSV: 12 sun bands (-60, -35, -8, -4, -2, 0, 2, 5, 8, 12, 15 deg), crossed with *clear / broken / overcast-neutral / overcast-teal*. The violet and lilac dawns become the -2 and -4 deg bands with a one-off "cold day" variant. Blend by Open-Meteo cloud cover.
2. **Glow** (A): a radial 2-term glow centred on the sun: core 1 + A exp(-d/2.5 deg) and halo 1 + 3 exp(-d/20 deg), A = 25 at 5 deg falling to 15 at 15 deg; one faint wide blob for overcast; at -7 deg a horizon band instead.
3. **Cloud noise** (D, or E): per layer low/mid/high, threshold at cover: alpha = smoothstep(1-cover, 1-cover+w, n). Use w = 0.08 for cumulus tops and 0.30 for cirrus and bases (that is her 3 to 8 deg edge range); 4 octaves, gain 0.62, biggest feature 30 deg. Lit colour #E0D6C7, shadow #8797AF, tinted by sun band; a second noise lookup offset toward the sun gives the lit side. Wind sets only the once-a-minute glide: 1.5 s ease over 23 deg (low), 13 deg (high).
4. **Horizon haze**: the lowest two stops of the gradient already contain it; add 0.5 darkening for overcast.

Why not the others: B and C add little to A (her measured gradient already *is* the answer, and C is wrong for broken skies and twilight); F puts her photos in the app and adds 100 to 400 KB for a gain the noise nearly matches; G is 100x the bytes; H is what she turned off.

Order of work if she says yes (not started): (1) a Mac script prints the 48-state table; (2) a Mac-only Python preview renders the same formula, so she can grade the look next to her panoramas before any Java; (3) then Java, about 150 lines, for the redraw.

## 6. Limits and what is not known

- **Videos**: not found; speed and direction unmeasured. The motion numbers above are physics (E), not her sky.
- Panoramas are exposure-merged HDR with an unknown tone-mapping base; Lz across captures is "HDR units", so I compare ratios (L_rel), not absolute nits.
- Cloud edge widths and the glow core are upper bounds (stitching blur, sun disc clipped, lens flare).
- Low sky under 12 deg is tree-contaminated (trees 20 to 40 deg all round).
- The violet 16 Dec 08:00 capture is a single oddball; hue noise at twilight ISO.
- Cloud-type words come from the numbers and the thumbnails only; I did not look at individual frames at full size.
- CPU figures are not measured on the stick. The fitted-table error figures cover 43 captures, mostly the same field, same month: not a full year, so summer skies and snow are absent.

## Sources (web, from the research subagent; many PDFs would not open, so some facts are from memory and say so)

- Hosek-Wilkie model page and sample C code: https://cgg.mff.cuni.cz/projects/SkylightModelling/ (the page is confirmed; the dataset size is from memory)
- Blender's copy of the model: projects.blender.org `intern/sky/source/sky_model.cpp`
- Preetham et al. 1999 (Perez formula, linear-in-turbidity coefficients): https://courses.cs.duke.edu/fall01/cps124/resources/p91-preetham.pdf (text unreadable by the tool)
- CIE standard general sky (ISO 15469): https://cie.co.at/publications/spatial-distribution-daylight-cie-standard-general-sky-0
- WMO Cloud Atlas on cloud movement: https://cloudatlas.wmo.int/en/direction-and-speed-of-movement.html (cloud speed is about the wind at its height; shear can send layers different ways)
- Blender Sky Texture node (Nishita): https://docs.blender.org/manual/en/4.1/render/shader_nodes/textures/sky.html
