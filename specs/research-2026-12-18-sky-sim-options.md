# Sky options for gra-phene, ranked by bytes (18 Dec 2026)

Cost is APK/asset bytes first, CPU second. No code was changed. Nothing here was measured on the stick. Every byte and millisecond figure is an estimate from general knowledge unless marked checked. The source links were not opened this session.

## Assumptions

- The launcher draws with the CPU (amendment 18). A bitmap upscale to 1080p is a software blit. I guess 10 to 25 ms for 1920x1080 bilinear on an A55 (unverified).
- At rest it draws nothing but the minute tick. The sky is rebuilt at most once a minute, or for about 1.5 s of motion. So per-frame CPU matters less than total bytes.
- Inputs already known: sun and moon height, cloud cover low/mid/high %, weather code, wind.

## 1. Pre-rendered Blender plates

| Item | Estimate |
|---|---|
| Clear gradient plate, 960x540 JPEG q60 | 8 to 20 KB (smooth, compresses well; banding risk) |
| Broken cumulus plate | 40 to 90 KB (detail compresses badly) |
| Overcast plate | 15 to 35 KB (flat, compresses well) |
| WebP lossy instead of JPEG | about 25 to 35% smaller (unverified; supported on Android 11) |

A convincing day needs about 5 weather states (clear, scattered, broken, overcast, rain) times 8 sun heights (night, twilight, sunrise, low, mid, noon, and back) = 40 plates. At about 40 KB each that is 1.6 MB, which doubles the APK. Blending two neighbouring plates (cross-fade) hides the gaps between heights and costs one extra blit.

Render on demand: 24 hourly plates at 5 to 10 s each is about 2 to 4 min on the PC. Push only today's 6 to 8 plates (about 250 to 350 KB) with the forecast baked in. APK cost is about 0, but it adds a LAN fetch from the PC. That is a new network request and needs Laurie's yes (law 4: LAN only, and amendments 16 and 39). It also breaks when the PC is off, so a fallback gradient is still needed.

CPU: one blit per update. Cheapest, but least flexible. Bytes per quality are the worst of all options.

## 2. Analytic sky into a tiny bitmap

Evaluate per pixel at 240x135 (32,400 pixels), then upscale with filtering. Sky is smooth, so low resolution loses nothing.

| Model | Data bytes | Look | CPU at 240x135 (unverified) |
|---|---|---|---|
| Fitted ramp from her photos: about 24 elevation bands x 3 colours | about 200 B | Good, matches her sky exactly; no sun glow without extra code | under 1 ms |
| Preetham 1999 | about 30 floats (about 120 B) | Fair; known to go wrong near and below the horizon at low sun | about 3 to 6 ms |
| Hosek-Wilkie 2012 | 9 coefficients x 3 channels per turbidity. Fixed 3 to 4 turbidities, one albedo: about 0.4 KB. Full published table is about 10 to 30 KB (unverified) | Best analytic, with sun disk and horizon behaviour; no night | about 4 to 8 ms |
| Bruneton precomputed scattering | Transmittance, irradiance and 3D scattering tables are MBs in float16 (unverified). Shrunk to 64x16x(8x4x8) it could be about 50 to 100 KB, but accuracy suffers | Best physics, including twilight | LUT lookup per pixel, 3 to 5 ms; the bake is the problem |
| Hillaire 2020 sky-view LUT, baked on the PC | A 192x108 RGB table per sun height: 62 KB raw. 96x54 at 12 heights: about 180 KB raw, about 50 KB packed | Very good twilight and horizon | A lookup per pixel |

Verdict: the fitted ramp costs almost nothing. Hosek-Wilkie adds a true sun glow for under 1 KB of data.

## 3. Clouds

| Method | Bytes | CPU at 240x135 | Notes |
|---|---|---|---|
| CPU value-noise fBm, 4 octaves, per pixel | 0 B data, about 1 KB code | about 3 to 8 ms per rebuild (unverified) | Soft, blobby; no self-shadow |
| Baked tileable tile, 256x256 8-bit grey, WebP | about 8 to 20 KB each | scroll plus threshold, about 2 to 4 ms | Real Blender shape |
| Same tile, 128x128 | about 3 to 6 KB | cheaper | Visibly soft at 1080p, which suits distant sky |
| Tile with 2 channels: density and sun-lit | about 15 to 35 KB | one more multiply | Gives bright tops and dark bellies; the big realism win |
| Parallax cards (low, mid, high) | tiles shared | 3 blits | Low cloud moves fastest, high slowest; wind sets speed |

Mapping Open-Meteo to layers: each of low, mid, high cover is a threshold on that layer's tile. Pixel alpha = smoothstep(1 - cover, 1 - cover + 0.15, tile). So 30% cover gives scattered patches and 90% gives near-solid. Assign tiles: low = cumulus (chunky), mid = altocumulus (small cells), high = cirrus streaks. Weather code adds tint: rain darkens the low layer, fog lifts the horizon to grey. Wind drives scroll speed. Scrolling needs frames, so keep it to the brief motion window, and snap the clouds to a new offset on each minute tick.

## 4. Hybrids

| Hybrid | Bytes | Quality |
|---|---|---|
| A. Analytic sky + procedural noise clouds | about 3 KB code | Acceptable |
| B. Analytic sky + 3 baked cloud tiles (2-channel) + ramp fitted from her photos | about 50 to 70 KB | Strong |
| C. B plus baked sky-view LUT at 12 sun heights | about 100 to 130 KB | Strongest; adds good twilight |

## Recommendations

### Ultimate quality per byte: hybrid B, about 60 KB

- Sky colour: ramp fitted to her own sky photos (about 200 B), with a Hosek-Wilkie-style sun glow term (about 400 B).
- Clouds: three 256x256 2-channel WebP tiles from Blender, density and sun-lit, about 15 to 20 KB each.
- Rebuilt at 240x135 once a minute, then one filtered blit. About 10 ms CPU per rebuild (unverified, measure it).
- Optional dither noise of one pixel to stop gradient banding.
- Shrink the three globe JPEGs to WebP as well: a larger saving than the whole sky.

### Cheapest acceptable: hybrid A, under 3 KB, no assets

- Fitted ramp for sun height, plus fBm noise thresholded by low/mid/high cover. Grey tint for rain.
- It reads as a sky from a distance. Clouds will look flat.

### Not recommended

- Shipping 40 plates: 1.6 MB for less flexibility.
- Bruneton in full: its tables are too large for what we gain.
- Pushing daily plates from the PC: only worth it if the PC is always on and a LAN request is approved.

## Hard limits (where it looks fake)

- Low sun through broken cloud: god rays, glowing edges, orange undersides. Needs volumetrics; a 2-channel tile only fakes it.
- Storms, rain shafts, lightning, mammatus: not covered.
- Fine cirrus, halos, sun dogs: tiles are too coarse at 256 px.
- Night: stars and moon glow are a separate small sprite job.
- Cloud edges at 240x135 upscaled are soft. Fine for distance; poor if the sky fills the screen at close view.
- Open-Meteo gives percentages, not shapes. Two 50% days look the same.
- Banding in dusk gradients on 8-bit output unless dithered.

## Sources

- Preetham, Shirley, Smits 1999: https://www.cs.utah.edu/~shirley/papers/sunsky/sunsky.pdf
- Hosek and Wilkie 2012: https://cgg.mff.cuni.cz/projects/SkylightModelling/
- Bruneton and Neyret, reference implementation: https://ebruneton.github.io/precomputed_atmospheric_scattering/
- Hillaire 2020, scalable sky and atmosphere: https://sebh.github.io/publications/egsr2020.pdf
- Open-Meteo cloud cover fields: https://open-meteo.com/en/docs
- Android WebP: https://developer.android.com/studio/write/convert-webp

All byte and CPU numbers above are unverified estimates. Next step if she says yes: bake one tile and time the rebuild on the stick.
