# Globe data research, 18 Dec 2026

Web reading only. Nothing downloaded or installed. "Unverified" means I did not see it on a live page (or could not measure it). File sizes were not measured.

## Short answer

Top pick: **live-cloud-maps** (matteason). A free 1024x512 real cloud map, rebuilt every 3 hours, CC0 plus a one-line EUMETSAT credit. It fits our globe with no processing.

## 1. Real cloud imagery

| Source | URL / request | Resolution and rate | Key? | Licence | Fit |
|---|---|---|---|---|---|
| live-cloud-maps (EUMETSAT-based, by Matt Eason) | `https://clouds.matteason.co.uk/images/1024x512/clouds.jpg` (also `clouds-alpha.png`, `earth.jpg`) | 1024x512 equirectangular (also 2048, 4096, 8192). New image every 3 h. | No, no account, CORS on | Images and code CC0. Credit "Contains modified EUMETSAT data" required. Source: https://github.com/matteason/live-cloud-maps | Best. Size of the 1024x512 JPEG: unverified, expect tens of KB. |
| NOAA GMGSI global mosaic (IR, water vapour, visible) | https://www.ospo.noaa.gov/products/imagery/gmgsi/ (fetch gave 403, so file URLs unverified) | Every 3 h. Valid roughly 60 to 71 degrees N/S (sources disagree). | Not known | US government work; terms unverified | Possible backup. Needs a Mac to reproject and fill the poles. |
| NASA GIBS WMS | `https://gibs.earthdata.nasa.gov/wms/epsg4326/best/wms.cgi?version=1.1.1&service=WMS&request=GetMap&layers=MODIS_Terra_CorrectedReflectance_TrueColor&srs=EPSG:4326&bbox=-180,-90,180,90&width=1024&height=512&format=image/jpeg&time=YYYY-MM-DD` | MODIS Terra true colour, 250 m native, daily. Near-real-time within about 3.5 h of observation. Gaps between swaths, so a single day has black wedges. | No | NASA open data, credit GIBS. Exact wording unverified. | Real picture but patchy daily. Use 1.1.1 to avoid axis-order trouble (1.3.0 order unverified). Layer ids for VIIRS true colour not confirmed. |
| GIBS geostationary (GOES-East ABI, Himawari AHI GeoColor) | same WMS host, layers on a 10-minute cadence, 90-day rolling | 10 min, but each is one hemisphere disc. Exact layer ids unverified. | No | NASA/NOAA open | Too fiddly: needs stitching. |
| RainViewer infrared satellite | `https://api.rainviewer.com/public/weather-maps.json` | Was 10 min, 2 h window, max zoom 7. | No | Free for personal use | **Dead.** Their transition FAQ says satellite IR was discontinued 1 Jan 2026 (https://rainviewer.com/api/transition-faq.html). Radar only now. |
| Open-Meteo `cloud_cover` | `https://api.open-meteo.com/v1/forecast?latitude=..,..&longitude=..,..&hourly=cloud_cover` | Point data only. Many points per call. No raster. | No | CC BY 4.0 (page hedged with a "?"), non-commercial, free tier 10,000 calls/day | Cannot make a map directly. We already use it for the 15 cities. |
| EUMETSAT EUMETView WMS | `eumetview.eumetsat.int/geoserv/wms` | Host did not resolve from my fetcher. Unverified. | Unknown | EUMETSAT terms | Skip. live-cloud-maps already uses EUMETSAT. |
| OpenWeatherMap cloud tiles | not checked | needs an account key | Yes | not checked | Skip (needs an account). |

## 2. Static enhancements (bake on Mac only)

| Item | Where | Notes |
|---|---|---|
| Blue Marble Next Generation, 12 months of 2004 (with topography and bathymetry) | NASA Visible Earth, collection https://visibleearth.nasa.gov/collection/1484/blue?page=3 and https://science.nasa.gov/earth/earth-observatory/blue-marble-next-generation/ | 5400x2700 JPEG about 2 MB each (reported), PNG about 14 MB. Credit "NASA Earth Observatory". Shrink to 1024x512 on the Mac: 12 maps, snow and green change with the season. |
| Relief shading | The "with topography" variants already have it baked in. Separate DEM (e.g. ETOPO or SRTM) not checked. | Easiest: use the topo variants. |
| Black Marble newer than 2016 | NASA LAADS product VNP46A4, yearly, 2012 to now, 15 arc-second, https://ladsweb.modaps.eosdis.nasa.gov/missions-and-measurements/products/VNP46A4 | Free. Large GeoTIFF tiles (sizes unverified); NASA login may be needed to download (unverified). Mac-only job. Collection 2 is current. |
| Cloud climatology | not researched | Skip, live clouds beat it. |

## 3. Fun live layers

| Layer | Request | Size / rate | Verdict |
|---|---|---|---|
| Aurora oval, NOAA SWPC OVATION | `https://services.swpc.noaa.gov/json/ovation_aurora_latest.json` | **About 919 KB of JSON** (919,255 characters), 1 degree grid, values 0 to about 10, forecast about 30 min ahead (seen: observation 17:02Z, forecast 18:25Z). | Too big for the stick. Mac bakes it to a small grid or an oval polygon, or the stick takes only the Kp value (below). NOAA data is public domain in practice; terms page not read. |
| Kp index | `https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json` | 61 rows, a few KB, every 3 h. | Tiny. Kp sets how far south an oval is drawn, so stick can draw a cheap ring from Kp alone. |
| Earthquakes, USGS | `https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/significant_day.geojson` (or `4.5_day`) | Updated every minute. Small for significant_day (size unverified). | Good: a few pulses. Licence not stated on the page. |
| ISS position | `https://api.wheretheiss.at/v1/satellites/25544` | One small JSON: latitude, longitude, altitude, timestamp. Rate limit not stated. | Fun, tiny, but a dot that moves about 4 degrees a minute needs polling. Could be computed offline instead from a two-line orbit element (unverified approach). |
| Wildfires, NASA FIRMS | `https://firms.modaps.eosdis.nasa.gov/api/area/csv/[MAP_KEY]/VIIRS_SNPP_NRT/world/1` | CSV, large for the world. Needs a free MAP_KEY. 5,000 transactions per 10 min. | Mac only (key = account). Bake to a handful of glow points. |
| Lightning | not researched | | Skip. |
| Sea ice | GIBS polar layers (EPSG:3413, 3031) | not measured | Mac bake only; low beauty gain at 440 px. |
| Day length | computed from date and latitude | zero bytes | Free, no network. |

## Top 5 (beauty on a TV x tiny and simple x free licence)

| Rank | Idea | Exact request | What the stick fetches |
|---|---|---|---|
| 1 | Real clouds, replacing the imagined map | `GET https://clouds.matteason.co.uk/images/1024x512/clouds.jpg` | **Stick fetches this one file, every 3 h at most** (decode JPEG, use as the cloud map). Size unverified, expect tens of KB. Needs owner approval as a new request. Fallback: keep the imagined map if it fails or is old (show age). |
| 2 | Monthly Blue Marble (12 maps with topography) | Visible Earth monthly pages, 5400x2700 JPEG | Bake on Mac only. Ship 12 small maps, or one a month. |
| 3 | Aurora oval from SWPC, drawn on the night side | Mac: `GET .../ovation_aurora_latest.json` | Either bake on Mac (no stick request) or stick fetches Kp only (a few KB). Prefer Kp. |
| 4 | Earthquake pulses | `GET .../summary/significant_day.geojson` | A few KB. Optional, a second new request. |
| 5 | Newer night lights (VNP46A4, 2024 composite) | LAADS download | Bake on Mac only. |

ISS and fires sit below these: ISS is cute but needs frequent polling; fires need an account key.

## Notes and cautions

- live-cloud-maps is a single person's server. It has no uptime promise ("source data may be unavailable"). Honest failure: if the file is older than about 6 h or missing, say so (law 7). A safer plan is for the Mac to run the same recipe (EUMETSAT data plus the repo's script, not checked) and publish one file we control; unverified that this is allowed or easy.
- Its clouds come from geostationary satellites, so the poles are weak. Check at high latitudes.
- Open-Meteo free use is non-commercial. Fine for a private stick.
- GIBS and GMGSI file sizes, and the 3 h file size above, were not measured.

## Sources

- https://github.com/matteason/live-cloud-maps
- https://nasa-gibs.github.io/gibs-api-docs/access-basics/
- https://rainviewer.com/api/transition-faq.html
- https://open-meteo.com/en/docs and https://open-meteo.com/en/terms
- https://services.swpc.noaa.gov/json/ovation_aurora_latest.json
- https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json
- https://earthquake.usgs.gov/earthquakes/feed/v1.0/geojson.php
- https://api.wheretheiss.at/v1/satellites/25544
- https://firms.modaps.eosdis.nasa.gov/api/area/
- https://visibleearth.nasa.gov/collection/1484/blue?page=3
- https://ladsweb.modaps.eosdis.nasa.gov/missions-and-measurements/products/VNP46A4
- https://www.ospo.noaa.gov/products/imagery/gmgsi/
