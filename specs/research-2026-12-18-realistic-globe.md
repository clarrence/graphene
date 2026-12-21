# Realistic globe, research 18 Dec 2026

No code changed, nothing downloaded (HEAD requests only for sizes). Complements `research-2026-12-18-globe-data.md` (data feeds); not repeated here. Confidence: H/M/L. "Unmeasured" = nothing here has been run on the stick.

## Recommendations (first)

1. **Draw with `Canvas.drawVertices` (not `drawBitmapMesh`) on a 5-degree sphere mesh, 2 or 3 passes** (day, night lights, clouds), each a `BitmapShader` (REPEAT) with per-vertex colours carrying the light. Cache the result in a ~560 px bitmap and blit it; only the twinkle dots are drawn on top. Cost (all unmeasured, L): about 1,300 visible quads, about 250k pixels per pass, software raster; guess 3-8 ms a pass on the A55, so 10-20 ms with three. Fine for a picker that turns for a second or two; keep the cache so that stillness costs 1 ms.
2. **Fallback if drawVertices is slow or ignores vertex colours on Fire OS:** a per-pixel lookup table. `lat0` is fixed (18 degrees in `Friend.world()`), so only longitude moves: precompute for each disc pixel a texture row and a column offset once; per frame add the rotation to the column. Cost about 4-6 ms (L) but nearest-neighbour, so it shimmers when slowly rotating. GLES2 quad: skip (needs a GL surface beside the Canvas view, and law says measure first); keep as last resort.
3. **Textures:** NASA Blue Marble (Next Generation) day, Black Marble 2016 gray for lights. Both US-government imagery, credit "NASA Earth Observatory"; pages state no explicit licence, NASA's general policy says generally not copyrighted, credit NASA, no implied endorsement. Fine for a private stick (M).
4. **Weather:** bake one 512x256 cloud alpha map on the Mac from GFS (as the earlier report), push it; drift it slowly in longitude; fake swirls with baked noise (below).
5. **Twinkle:** about 400 baked points, 10 fps ticks only while the picker is awake, then stop (rule: zero frames at rest).
6. **Picking:** Left/Right keep the east-west ring (exists as `EAST[]`), Up/Down jump to the nearest city north/south; every pick recentres the globe on it. 24-30 cities.
7. **Re-entry:** `Sky.LAT/LON` must become per-place state (6 places in Sky.java, 2 outside it); polar day/night and the southern sky are the real risks.

## 1. Drawing the globe

Today's globe: flat polygons plus a 160 px overlay (`earth()`), and `Friend` already draws on the CPU. So think in software Skia, not GPU.

- **`drawBitmapMesh`**: maps the whole bitmap evenly over the grid, so a rotating globe needs a texture seam fix; it also ignores antialiasing (Android docs, H). Colours are multiplied (documented), which would do the day/night. Awkward: the visible half is a window into the texture.
- **`drawVertices`** (same family, `texs` in texture pixels): put vertices in lat/lon cells only over the visible window (centre lon0 plus or minus 95 degrees, 5-degree cells = about 38x36 cells), texture coordinates in pixels beyond the width wrap with `Shader.TileMode.REPEAT`, so no seam. Hidden cells are not emitted; limb cells are clipped by the existing circle clip. Per-vertex colour = day factor (dark navy on the night side, soft over 6-8 degrees of twilight; a 5-degree cell is finer than the twilight band, so affine interpolation shows no seams). Whether colours modulate the shader on Fire OS 8 (Android 11) is documented for the mesh call and expected here, but **test with one frame first** (M).
- **Cost of mesh building**: about 1,400 projections per frame, trivial; reuse `project()` maths.
- **Look:** keep Laurie's "flat people, soft light" rule for characters; this is the planet, so shading with the limb (darken near the edge by a baked vertex colour, a thin pale atmosphere ring drawn as one stroked circle) is allowed by her new brief.
- **Resolution:** the visible half is about 560 px across, half a 1024x512 texture is 512 px, so 1024x512 is about 1:1. Do not go higher.

## 2. Textures: sources, licences, sizes

Sizes below are from HEAD requests today (H) unless noted.

| Use | Official page | File | Size |
|---|---|---|---|
| Day, base map (Dec) | https://science.nasa.gov/earth/earth-observatory/blue-marble-next-generation/base-map/ | `https://assets.science.nasa.gov/content/dam/science/esd/eo/images/bmng/bmng-base/december/world.200412.3x5400x2700.jpg` (5400x2700) | 1,878,742 B |
| Day, July | same page | `.../bmng-base/july/world.200407.3x5400x2700.jpg` | 1,617,810 B |
| Day, richer relief (optional) | https://science.nasa.gov/earth/earth-observatory/blue-marble-next-generation/base-topography-bathymetry/ | `.../bmng-topography-bathymetry/january/world.topo.bathy.200401.3x5400x2700.jpg` | 2,571,926 B |
| Lights, gray, small | https://science.nasa.gov/earth/earth-observatory/earth-at-night/maps | `https://assets.science.nasa.gov/content/dam/science/esd/eo/images/imagerecords/144000/144897/BlackMarble_2016_01deg_gray.jpg` (3600x1800) | 365,655 B |
| Lights, colour, small (optional) | same page | `.../imagerecords/144000/144898/BlackMarble_2016_01deg.jpg` | 779,638 B |
| Lights, 3 km (not needed) | same page | `.../144898/BlackMarble_2016_3km.jpg` (13500x6750) | 8,106,233 B |

Recommended approval set: **Dec day (1.88 MB) + July day (1.62 MB) + gray lights 0.1 degree (0.37 MB) = 3.9 MB.** Two seasons let snow and green follow the calendar by cross-fading with a vertex colour; Dec only is enough to start (3 of 4 months of the year are near one of them). The monthly files are 2004 composites (the Dec file has northern snow). The `visibleearth.nasa.gov` addresses now redirect to science.nasa.gov (checked), so use the science.nasa.gov pages; the older `eoimages.gsfc.nasa.gov` addresses did not answer.

**Baked, on the Mac:** day 1024x512 lossy WebP q80, about 60-110 KB each (estimate, L); lights 1024x512 as an 8-bit alpha mask (contrast-stretched, small blur so cities glow), about 40-80 KB; cities as a 3-4 point blur kernel. Bitmap memory: 2 MB RGB565 (1 MB) per day texture, 0.5 MB ALPHA_8 lights; inside the budget. Use RGB_565 for the day texture and dither on the Mac to avoid sea banding.

**Terminator in Canvas:** do it per vertex (above), not with a clip path. Night factor `n = smoothstep(0.08, -0.08, dot(sun, p))` with the existing `sunV` from `sunNow()`. Pass 2 draws the lights texture with the same vertices, `PorterDuff.Mode.ADD`/`SCREEN` paint, vertex alpha = n (lights only where dark). The amber band that `earth()` draws can be a one-vertex-colour tint on the terminator row.

## 3. Weather systems

- **Bake:** Mac pulls GFS 1 degree `TCDC` (cloud total, as in the data report) plus, optionally, `PRMSL` and 850 hPa wind; one 512x256 ALPHA_8 PNG/WebP, about 20-50 KB (est.). Push at most 4x/day (GFS has 4 runs). Show its age (law 7) in the existing "asked N h ago" line.
- **Make it look like weather, not blur:** a plain 1 degree field upsampled is smooth blobs. On the Mac multiply it by tiled fractal noise (domain-warped along the wind), then apply a contrast curve, so low cover yields broken cells and high cover yields bands. Bake that in the file; no runtime cost.
- **Swirls cheaply (all baked):** around each pressure low found in PRMSL, rotate the noise sample point by an angle that falls off with distance (a vortex twist); gives comma-shaped frontal clouds at no runtime cost.
- **Motion:** shift cloud texture u by about 0.5 degree a minute relative to the ground while the picker is awake; optional second layer at R*1.01 drawn at half alpha for parallax (doubles the pass cost; skip first).
- **Lighting:** clouds white on the day side, vertex colour dims them to blue-grey on the night side so they hide a little of the city lights (pass order: day, clouds, lights, with lights alpha scaled by 1 - cloud at that spot only if you bake a coarse 64x32 copy; otherwise accept lights over clouds).

## 4. Twinkling cities

- **Pick points on the Mac:** from the 3600x1800 lights map, blur lightly, take local maxima with 0.5 degree non-max suppression, keep the brightest ~400. Store 4 bytes each (lat, lon, brightness, phase): about 1.6 KB. Plus the soft glow already in the texture.
- **Draw:** each point 1 to 3 px (size from brightness), colour mix of warm sodium and cool LED (two palette entries). Visible and night only (reuse `d` test). On the limb, scale by `cos` of view angle so they thin out; this alone sells the curvature.
- **Twinkle:** per point `a = base * (0.75 + 0.25*sin(t*w + phase))` with periods 3 to 9 s, and about 10% of points get a short second flicker. Everything is a function of time, so no state.
- **Zero frames at rest:** cache the globe bitmap; for the twinkle only invalidate the globe rectangle at 8-10 fps while the picker has had a key press in the last ~20 s, then freeze at the current frame and stop. Honest about it: unmeasured energy cost; the clock already allows one drawing a minute, so a stopped twinkle is consistent. (A city point is really never "twinkling" from orbit; this is stylistic and should be called art, not data.)

## 5. Picking with a D-pad

- **Nearest-in-direction** (screen space): for the pressed direction `d`, among visible cities choose min of `along + 2*across` where `along` > 0. Works on a flat view but fails at the horizon and at the edge of the picture (nothing "right" visible).
- **Ring list**: already built (west-to-east) and predictable; no dead ends.
- **Recommendation: both.** Left/Right = next on the ring (keeps the existing "< name >" widget), Up/Down = nearest city to the north or south in the globe's frame; if nothing is in that direction, the globe tips and wraps to the nearest in the next band. Every pick ease-turns the globe so the city sits at the centre (the current `lonFrom/lonTo` ease, plus a lat tilt up to about 25 degrees, which means `lat0` becomes a variable: the lookup-table fallback in section 1 then loses its advantage).
- **Count:** 24-30 (now 15, all large). Rule: at most 2 per 30 degrees of longitude, spread across both hemispheres (add Cape Town, Buenos Aires or Santiago, Delhi, Singapore, Moscow, Anchorage-ish), and Laurie's family places. More than ~32 makes the ring tedious with a remote.
- **Weather per city:** `WorldWeather` already asks one multi-city Open-Meteo request; more cities add about 440 B each.

## 6. Re-entering the big sky for another city

Where the fixed place lives: `Sky.LAT`/`LON` is `static final` (Bristol 51.45, -2.59) and is used at Sky.java lines 45, 51, 84, 96, 167, 173, plus `Galaxy.java:97` and `GridView.java:1899`; `Weather.java:20` hard-codes the forecast URL (to 1 decimal).

What must change:
1. **Make place state:** `Sky.setPlace(lat, lon, TimeZone)`; the 8 uses become fields. Everything in the chain (sunrise/sunset, moon rise/set, star rotation, Milky Way, azimuth maths) reads them. About an hour's edit, but regression risk: Bristol must stay bit-identical (test by saving screenshots before).
2. **Time zone:** line 167-173 uses `zoneOffsetMs`, taken from the device; for another city use that city's `TimeZone.getOffset(t)` for the moment being shown (handles DST; `Friend.zone(i)` already has per-city zones). "Now" becomes the city's local wall clock, so label it ("03:10 in Tokyo").
3. **Sun:** sunrise equation fails in the polar day/night (`acos` argument beyond +-1, Sky.java line 45): Reykjavik is fine in June but Svalbard or Anchorage at midsummer give a sun that never sets. Needs a clamp and a "midnight sun" state; her words "sun at midsummer" make this the showcase, so design it, don't patch it. Southern hemisphere: the sun's arc runs north of zenith, seasons invert (midsummer in Sydney is December), the Moon's tilt flips.
4. **Moon:** the sky's own clock (line 96 sidereal time uses LON), so with a new LON rise/set works; topocentric parallax is ignored (up to 1 degree, fine) (M).
5. **Stars/Galaxy:** latitude changes which stars are visible; check `Galaxy.java:97` and the star tables are not trimmed for the north; southern places need the southern stars the catalogue may lack (`Stars.java`: check what it contains). Equator places see all of them.
6. **Weather:** one Open-Meteo forecast for that city (timezone=auto) on entry, cached 30 min; show "asking..." or "no answer" honestly (law 7). Limits are fine: a visit is 1 call. The big-sky weather art (`Skies`) probably assumes Bristol-style conditions; cloud type tables are generic, but check "snow in the tropics" cases.
7. **Visual identity:** if the big sky has any Bristol-specific horizon (hills, skyline), it needs a generic horizon for other places (unchecked; I did not read GridView in full).
8. **Date line and "hours off":** the world picker's `hoursOff` scrubbing across a date line changes the day shown; the sky must take the city's local date, not Bristol's.
9. **Risks:** (a) scope creep: the Moon, planets and stars are only as good as the formulas used; verify against a known almanac for 3 places (Sydney, Reykjavik, Singapore), as the sky checker did for Bristol; (b) one-off numbers like sunrise on the home screen must keep using Bristol; keep `home place` separate from `viewing place`; (c) the transition's "rainbow pixel glitch" re-skin of the dome is a 2D effect and independent of the sky model.

## Not confirmed

Whether `drawVertices` modulates by vertex colours on this Fire OS Skia build; any of the per-frame costs; WebP sizes (estimates); that the weather page's NASA credit line is required for private use (NASA's own policy says credit; wording is courtesy). The pixel dimensions for Blue Marble come from file names (5400x2700), not a page statement.
