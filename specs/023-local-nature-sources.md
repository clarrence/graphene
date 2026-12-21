# 023: local nature sources for Bristol (research, 13 Dec 2026)

Research only. Nothing built, no `app/` edit, no adb, no commit. Written by a helper instance. Laurie accepts, changes or cuts every part.

**Labels.** **[V]** verified: I fetched it on 13 Dec 2026, about 17:30 UTC, and read the answer. **[L]** likely: from docs, search or memory, not fetched. **[U]** unknown.

**How sizes are given.** "plain" is the body as the server sends it uncompressed. "wire" is what crossed the network with gzip on (curl `--compressed`). Android's `HttpURLConnection` asks for gzip by itself and unpacks it **[L]**; check this once on the telly. Every code cost is a **[G]** guess. Yardsticks from spec 008, all measured: the old river line cost 612 bytes, sound 692, controller eyes 388.

Place used: Bristol centre 51.45 N, 2.59 W. Rounded to 51.5 N, 2.6 W (about 10 km) in the Open-Meteo requests.

## 1. Read first: what was already found (not repeated)

- 009 and `research-2026-12-12/place.md` already named: Open-Meteo marine and air-quality hosts, NOAA Kp, baked veg and bird tables, harmonic tides, and the rule that only weather and Wessex are allowed hosts (amendments 16, 39). I re-fetched the ones below and found them working today.
- `Weather.java` has `RIVER` (Wessex storm-overflow count in a river box, `RIVER_ON = false`). It reads `features[0].attributes` with `n` (sum of Status) and `e` (latest event end).
- **New today:** four things not in the earlier notes. (a) Wessex Water also publishes a **live river-water layer** with river temperature and a bather risk flag for Warleigh Weir. (b) One ArcGIS query can split **sea** and **river** spills. (c) `f=geojson` makes every ArcGIS answer far smaller. (d) The EA gauge API answers two stations in one GET.

## 2. The table

| # | Source | One line for a child on the sofa | Verified today |
|---|---|---|---|
| A | Wessex Water storm overflows, sea and river split | "The river is clean today" or "the sea has 2 overflows spilling" | **[V]** HTTP 200, 211 bytes plain (geojson) |
| B | Wessex Water live river layer, Warleigh Weir | "The Avon at Warleigh is 9.7 degrees. Lower risk to swimmers." | **[V]** HTTP 200, 180 bytes plain (geojson) |
| C | EA flood-monitoring: Netham Weir level and Avonmouth tide gauge | "The river is low. The sea is coming in." | **[V]** HTTP 200, 3,567 bytes plain, 580 wire |
| D | EA bathing-water doc (Clevedon etc.): class, latest sample, risk | "Clevedon beach: Good" | **[V]** HTTP 200, 4,305 bytes plain; risk and sample are from **Sept 2026** (season over) |
| E | Open-Meteo marine: tide height series, sea temperature, waves | "High tide at about 11:40. The sea is 8 degrees." | **[V]** HTTP 200, 1,323 bytes plain, 528 wire |
| F | Open-Meteo air quality and pollen | "Air is clean. Grass pollen: none." | **[V]** HTTP 200, 285 wire (pollen is 0.0 in December: it is a spring and summer model) |
| G | Open-Meteo forecast extras: UV, sunshine, soil moisture | "Sunshine today: 1 h 20" | **[V]** HTTP 200, 553 wire, no new host |
| H | NOAA SWPC planetary Kp | "Aurora watch: look north" (almost never) | **[V]** HTTP 200, 4,707 plain, 408 wire; 2.6 s |
| I | iNaturalist, latest bird near Bristol (v2) | "Someone saw a kingfisher nearby" | **[V]** HTTP 200, 619 bytes plain |
| J | EA flood warnings near Bristol | "No flood warnings" | **[V]** HTTP 200, 815 bytes plain, 0 items today |
| K | AuroraWatch UK | "Aurora status: green" | **[V]** HTTP 200 but **XML only**, 462 bytes; no JSON form (404) |
| L | eBird | recent sightings | **[V]** HTTP 403: needs a key |
| M | EA hydrology: river water temperature | - | **[V]** 0 stations within 60 km of Bristol |
| N | Bristol City Council air quality | - | **[U]** no API found (portal serves downloads); skip |

## 3. Details per source

### A. Wessex Water storm overflows, river and sea, one request

- **URL (one GET, split by name):**
  `https://services.arcgis.com/3SZ6e0uCvPROr4mS/arcgis/rest/services/Wessex_Water_Storm_Overflow_Activity/FeatureServer/0/query?f=geojson&where=Status%3E%3D0&geometry=-3.05,51.30,-2.50,51.52&inSR=4326&groupByFieldsForStatistics=CASE%20WHEN%20ReceivingWaterCourse%20LIKE%20%27%25ESTUARY%25%27%20OR%20ReceivingWaterCourse%20LIKE%20%27%25CHANNEL%25%27%20OR%20ReceivingWaterCourse%20LIKE%20%27%25BAY%25%27%20THEN%201%20ELSE%200%20END&outStatistics=[{"statisticType":"sum","onStatisticField":"Status","outStatisticFieldName":"n"},{"statisticType":"max","onStatisticField":"LatestEventEnd","outStatisticFieldName":"e"}]`
  (square brackets and quotes need `curl -g` and, in Java, percent-encoding; the existing `RIVER` string already does it.)
- **Answer today [V]:** `{"features":[{"properties":{"n":0,"e":1797122880000,"EXPR_1":0}},{"properties":{"n":0,"e":1796335620060,"EXPR_1":1}}]}`. Group `EXPR_1` 0 is "river and other", 1 is "sea" (names containing ESTUARY, CHANNEL or BAY). River group: none spilling, last one stopped 13 Dec 00:48 UTC. Sea group: none spilling, last stopped 3 Dec.
- **Path:** `features[i].properties.n` (spilling now) and `.e` (last end, ms since 1970). The group key is `EXPR_1`. **Age:** use the layer's `LastUpdated`; today the newest record was 5 minutes old [V]. A second statistic `max(LastUpdated)` is one more small stat (adds about 60 bytes of URL). Without it, show "asked at hh:mm".
- **Meaning of Status [V, from the layer's coded values]:** 1 = Start (spilling), 0 = Stop, -1 = Offline. This **confirms** the guess in spec 008 ("Status 1 is taken to mean spilling"). Whole feed today: 1,427 overflows, 1 spilling (Luckington Brook, Wiltshire, since about 16 Nov, far from Bristol), 11 offline. Filtering `Status>=0` drops the offline ones, so "offline" is never shown as clean. Count offline separately if Laurie wants the honest line "3 not reporting".
- **Caveat [V]:** the sea split is a name match, because the layer has no coastal flag. It is a heuristic. A river outfall called "...Bay" would be mis-sorted. The box covers the Severn estuary from Clevedon to Weston (11 sea monitors today; 285 monitors in all).
- **Changes:** the feed is near real time; `LastUpdated` max was 17:28 UTC on 13 Dec. Ask every 15 to 30 minutes at most; four times an hour is plenty.
- **Licence [V]:** CC BY 4.0, "(c) Wessex Water", dataset made for Water UK's National Storm Overflow Hub. Needs an attribution line somewhere (credits page).
- **Code cost [G]:** about 300 bytes more than the old RIVER code (a second group, a different path). If the old RIVER code is replaced, net maybe +150.
- **What it is not:** overflow status, not a water test. Keep the existing wording rule from spec 008.

### B. Wessex Water live river layer (temperature and bather risk)

- **URL:** `https://services.arcgis.com/3SZ6e0uCvPROr4mS/arcgis/rest/services/water_quality_live_crw_bng/FeatureServer/0/query?f=geojson&where=sitename%3D%27Warleigh%20Weir%27&outFields=temperature,flow,iswatergood,latestreadingdatetime&returnGeometry=false`
- **Answer [V]:** `{"features":[{"properties":{"temperature":9.7,"flow":13.3,"iswatergood":"True","latestreadingdatetime":1797179400000}}]}`. Note `iswatergood` is the **string** "True", not a boolean.
- **Path:** `features[0].properties.temperature` (degrees C), `.flow`, `.iswatergood`, **timestamp** `.latestreadingdatetime` (ms; today 16:30 UTC when asked at 17:30, so a one-hour lag [V]). The layer has an `iswatergood_message` field too ("lower risk to bathers' health from poor water quality"); it is long, so ask for the string flag only.
- **Sites in the layer today [V]:** Warleigh Weir (River Avon, 51.377 N 2.301 W, about 22 km SE of Bristol), Farleigh Hungerford (River Frome, Somerset, about 26 km SE; flag was **False**, higher risk, today), French Weir Park (Taunton), Fordingbridge (Hampshire). Updated every 15 minutes by Wessex Water (record written 17:25 UTC) [V].
- **This is the only river-temperature source I found.** The EA hydrology API has none near Bristol [V] (M).
- **Licence [U]:** the layer's item page shows no licence text. The sibling layer (A) is CC BY 4.0, so likely the same, but unconfirmed. Ask Wessex Water or treat as "show the source, ask before any public release".
- **Status of the site [V by absence]:** Warleigh Weir is **not** in the EA's designated list. The flag is Wessex's own predictor, not the legal bathing-water forecast.
- **Code cost [G]:** about 250 bytes (one GET, three fields).

### C. EA flood-monitoring: river level and tide gauge (one request)

- **URL:** `https://environment.data.gov.uk/flood-monitoring/data/readings?_sorted&_limit=8&stationReference=53133&stationReference=53118`
  Header `Accept: application/json` helps; the server gives JSON for this path anyway.
- **Answer [V]:** 8 readings, newest first, two stations interleaved, 15 minutes apart. `items[i].measure` ends `53133-level-stage-i-15_min-mASD` (Netham Weir, River Avon) or `53118-level-tidal_level-i-15_min-mAOD` (Avonmouth tidal gauge). Today 17:15 UTC: Netham Weir 0.363 m; Avonmouth -2.229 m, and rising 0.5 m every 15 minutes (-3.687, -3.218, -2.727, -2.229).
- **Path:** `items[i].value`, **timestamp** `items[i].dateTime` (ISO, UTC, with `Z`). Tide direction = newest minus the one before. Match stations by `measure` suffix.
- **Smaller if needed:** `?latest&stationReference=53133&stationReference=53118` is 1,153 bytes plain, 459 wire, but gives no tide direction.
- **Context for "low or high" [V]:** Netham Weir typical range 0.151 to 2.91 m, highest ever 3.22 m; so 0.363 is "low". Saltford (53126, River Avon) typical 0.482 to 1.234 m, now 0.694. Avonmouth swing today -4.2 to +5.4 m in 12 hours [V]; the tidal range is about 9 m. Bake the Netham range (two numbers).
- **Traps found [V]:** `E2532` Bristol Netham Lock reads about 6.07 m and barely moves (controlled by the lock; useless as a "river" signal). `E72624` and `E72639` (Avonmouth Portbury) last reported on **11 Dec**, two days stale: do not use. `53118` AVONMOUTH TIDAL is live. Bristol Harbour `53189` is the impounded harbour (0.197 m), not the river. These are exactly the honest-age cases law 7 is for.
- **Changes:** every 15 minutes; asking every 15 minutes is the most that helps. Server sends `cache-control: max-age=300` [V]. The first fetch once took 9 s, later ones 0.3 to 1.5 s [V]: set a timeout and show "no answer".
- **Licence [V]:** Open Government Licence v3.0 (in the response `meta`). Attribution: "Contains Environment Agency information (c) Environment Agency copyright and/or database right 2026" [L, the usual OGL wording].
- **Code cost [G]:** about 350 bytes (loop, match, subtract, one tide word).
- **Flood warnings (J):** `.../flood-monitoring/id/floods?lat=51.45&long=-2.6&dist=15` returned `items: []` [V]. Same host. A child-friendly "flood warning" state costs about 150 bytes [G]; only worth it as a rare alarm.

### D. Designated bathing waters: EA bathing-water API

- **URL (one per site):** `https://environment.data.gov.uk/doc/bathing-water/ukk1202-36000.json` (Clevedon Beach). 4,305 bytes plain [V]. `_properties=` does **not** shrink it [V], and `dist`/`lat` list filters are rejected (400) [V]. Find an id from the list `https://environment.data.gov.uk/doc/bathing-water.json?_pageSize=700&_view=basic` (152,550 bytes plain: bake the ids on the Mac instead).
- **Paths [V]:** `result.primaryTopic.latestComplianceAssessment.complianceClassification.name._value` ("Good"), `...latestRiskPrediction.riskLevel.name._value` ("normal") with `...latestRiskPrediction.expiresAt._value` (timestamp, **2026-10-02T08:29**), `...latestSampleAssessment` (a URL that holds the date: `.../date/20260923/time/170600/...`). `waterQualityImpactedByHeavyRain` (true or false) is on the same object.
- **It is out of season [V].** The bathing season runs 15 May to 30 Sept [L]. The risk forecast expired on 2 Oct, and the newest sample is 23 Sept. Today that data is 11 weeks old. Showing "normal" now would be a fake-live lie. **The yearly class is the only thing that is still true in December**, and it changes once a year, so bake it on the Mac (section 6).
- **Sample values need a second GET [V]:** `https://environment.data.gov.uk/data/bathing-water-quality/in-season/sample/point/36000/date/20260923/time/170600/recordDate/20260923.json` gives `escherichiaColiCount` 210 and `intestinalEnterococciCount` 220 for Clevedon (1,141 to 2,720 bytes). Not worth a request.
- **Licence [L]:** Open Government Licence (same EA open data family); the bathing-water response `meta` was not read for it.
- **Code cost [G]:** about 400 bytes for one site in season (deeply nested path, date from the URL). Only worth it in season.

### E. Open-Meteo marine (tide times, sea temperature)

- **URL:** `https://marine-api.open-meteo.com/v1/marine?latitude=51.5&longitude=-2.8&hourly=sea_level_height_msl,sea_surface_temperature&forecast_days=2&timeformat=unixtime`
- **Answer [V]:** hourly arrays. The grid snapped to 51.54 N, 2.79 W (open Severn). Sea level fell to -4.5 m in the first hours of the series and swings twice a day; sea surface temperature 8.1 to 8.5 degrees. A "current" form is smaller: `...&current=wave_height,sea_surface_temperature,sea_level_height_msl&timeformat=unixtime` gave 254 bytes wire; `current.interval` is 900 s [V].
- **Path:** `hourly.sea_level_height_msl[i]` with `hourly.time[i]` (seconds); `current.time` as the timestamp. High tide = hour with the maximum between neighbours; accuracy about plus or minus 30 minutes unless interpolated.
- **Checked against the gauge [V, one sample]:** at 17:30 the model said -1.55 m; the Avonmouth gauge read -2.229 at 17:15 and was climbing 0.5 m per 15 minutes, so about -1.7 at 17:30. Close, but it is a model, not a measurement. Label it "tide (forecast)".
- **Changes:** model runs a few times a day; asking twice a day is enough.
- **Licence:** Open-Meteo data CC BY 4.0, free tier non-commercial [L, from place.md; read the terms again before any public release].
- **Host:** `marine-api.open-meteo.com` is a **new host** (Open-Meteo family, but not `api.open-meteo.com`).
- **Code cost [G]:** about 450 bytes for next high tide (find maximum, format time).

### F and G. Open-Meteo air quality, pollen, UV, sunshine

- **F URL:** `https://air-quality-api.open-meteo.com/v1/air-quality?latitude=51.5&longitude=-2.6&current=european_aqi,pm2_5,alder_pollen,birch_pollen,grass_pollen&timeformat=unixtime` (**[V]**, 285 wire). Today: `european_aqi` 23, `pm2_5` 4.6, all pollen 0.0. Path `current.european_aqi`, timestamp `current.time` (seconds; `interval` 3600). Pollen is a Europe model; show only March to September [L, from place.md]. **New host.** About 300 bytes of code [G].
- **G URL (no new host):** add to the existing forecast call, for example `&current=...,uv_index` and `&daily=sunshine_duration,daylight_duration,uv_index_max,sunrise,sunset` (**[V]**, 553 wire with soil moisture). `daily.sunshine_duration[0]` is seconds of sun today. These ride on a GET already made, so the cost is a few dozen bytes of URL and about 100 bytes of code [G].
- **Licence:** as E.

### H. NOAA planetary Kp (aurora)

- **URL:** `https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json` **[V]**: 4,707 bytes plain, 408 wire, 2.6 s. The shape is now an **array of objects** (`time_tag`, `Kp`), not the older array of arrays.
- **Path:** last element: `[n-1].Kp`, timestamp `[n-1].time_tag` (UTC, 3-hourly). Today's last is 12:00 UTC, Kp 0.00.
- **Use:** Bristol sees aurora only at about Kp 7 or more [L, from place.md]. Almost always silent. A once-a-year moment. **Public domain** [L].
- **Code cost [G]:** about 200 bytes. Third host. Lowest value per host: it is the first thing to cut.
- **AuroraWatch UK (K):** only XML [V]. The app has no XML parser. Skip.

### I. iNaturalist: the latest bird seen nearby

- **URL (v2, ask for only two fields):** `https://api.inaturalist.org/v2/observations?lat=51.45&lng=-2.59&radius=10&per_page=1&order_by=observed_on&order=desc&iconic_taxa=Aves&quality_grade=research&fields=(observed_on:!t,time_observed_at:!t,taxon:(preferred_common_name:!t))` **[V]**: 619 bytes plain for 3 results (about 250 for 1). The default v1 answer was **280,000 bytes plain**: never use it.
- **Path:** `results[0].taxon.preferred_common_name`; timestamp `results[0].time_observed_at`. Today: European Herring Gull, 13 Dec 11:56. A week's species list with `species_counts` and `d1=<date>` was 279 bytes wire; it found a Common Kingfisher in Bristol this week [V].
- **Honesty:** research-grade records from the public, **not** a sighting at the sofa. Show the age ("seen 5 hours ago, within 10 km"). December gives few records (7 species this week).
- **Terms [L]:** the API asks callers to stay under about 1 request a second and about 10,000 a day; this is far below. Each photo or record has its own observer licence; we use only the species name (a fact) and time, no photos, no user names.
- **Cost [G]:** 200 to 300 bytes of code. Fourth host. The most charming, the least reliable.

### L. eBird, N. Bristol council air quality

- eBird: HTTP 403 without an API key [V]. A key would sit in the APK. Not allowed by Laurie's brief. BTO BirdTrack: no public API found [U].
- Bristol City Council: the portal offers downloads and ArcGIS items, with no documented real-time JSON API [U]; Open-Meteo F already gives a modelled air index for Bristol.

## 4. Designated bathing waters near Bristol (EA register, fetched 13 Dec 2026)

All **officially designated** [V, in the EA list of 464 sites]. Distance is a rough straight line from Bristol centre [G, my arithmetic]. The 2026 class is `latestComplianceAssessment` [V].

| Water | EA id | Type | About | 2026 class | Latest risk forecast | Source here |
|---|---|---|---|---|---|---|
| Henleaze Lake | ukk1100-36050 | Lake, designated 2014 | 5 km N | Good | expired 2 Oct | D. **Members only** (Henleaze Swimming Club) [L, from three web sources]: not a place a visitor can just swim |
| Clevedon Beach | ukk1202-36000 | Coastal/transitional, since 1988 | 19 km W | Good | expired 2 Oct | D. Sample 23 Sept: E. coli 210, intestinal enterococci 220 [V] |
| River Avon at Warleigh Weir | - | **Not designated** | 22 km SE | - | - | B (live) only |
| River Frome at Farleigh Hungerford | ukk2301-36051 | River, designated 2024 | 26 km SE | **Poor** | expired 2 Oct | D, and B (live flag was "higher risk" today) |
| Weston-super-Mare Sand Bay | ukk1202-35900 | Transitional | 28 km SW | Sufficient | expired 2 Oct | D |
| Weston Main | ukk1202-35800 | Transitional | 30 km SW | **Poor** | expired 2 Oct | D |
| Weston-super-Mare Uphill Slipway | ukk1202-35700 | Transitional | 32 km SW | **Poor** | expired 2 Oct | D |
| Brean | ukk2302-35600 | Transitional | 36 km SW | Good | expired 2 Oct | D |
| Berrow North of Unity Farm | ukk2302-35500 | Transitional | 40 km SW | Excellent | expired 2 Oct | D |

- **None in Bristol's river or harbour [V].** Searches for Portishead, Conham, Saltford, Keynsham, Bath returned nothing in the register. Conham River Park: campaigners have applied, but the EA list does not include it today [V by absence, L for the story]. Their pages say a council byelaw bans swimming there [L].
- Weston Main, Uphill and Sand Bay are in the "Poor" or "Sufficient" classes. The "Poor" word must be shown plainly and never softened.
- Beyond 40 km: Minehead, Dunster, Blue Anchor West (Somerset coast) are designated too [V] (not near).
- **Wales:** I did not check the Natural Resources Wales register. Barry and Penarth are over 40 km away [G].

### Informal wild-swimming spots (not designated, not tested by the EA; **do not show as safe**)

| Spot | About | Why it matters | Source |
|---|---|---|---|
| Warleigh Weir, River Avon | 22 km SE | Famous, popular, unsupervised [L]. Wessex Water's live predictor covers it (B). Strong currents near the weir [L]. | B, **informal** |
| Conham River Park, River Avon, Bristol | 6 km E | Swimming banned by a council byelaw [L]; applied for designation; not designated [V]. Do not list. | none |
| Bristol Floating Harbour | in the city | Swimming not allowed [L]. Wessex Water lists it as a "Realtime (Learning)" monitor with no bathing-water status [V]; no live data is published yet. Do not list. | none |
| Clevedon Marine Lake and Portishead Marine Lake | 19 km W and 12 km W | Tidal sea-fed lakes used by local swimmers [L]. Not designated. Access and safety rules not checked [U]. | none (use E for tide, A for sea spills) |
| Chew Valley Lake, Blagdon Lake | 15 to 20 km S | Reservoirs run by Bristol Water. Open swimming is not generally allowed [L, not verified]. Do not list. | none |

Everything in this second table is **[L] or [U]**. The launcher should show these only if each line says "not a designated bathing water; no official water test", or not at all. Safer plan: show the river-spill and tide numbers for these places, never "good for swimming".

## 5. "Of its place" tables to bake (no network)

Sizes are guesses [G].

| Table | Content | Size |
|---|---|---|
| Veg in season (UK) | about 40 crops by 12 months as bit flags, plus short names, hand written by Laurie from her own knowledge (the earlier research warns not to copy retailer tables) | 500 to 900 bytes |
| "Sow now" | about 12 lines gated by live soil temperature, which the weather call already carries | 200 to 400 bytes |
| Meteor showers | 8 showers: Quadrantids about 3 Jan, Lyrids about 22 Apr, Eta Aquariids about 5 May, Perseids about 12 Aug, Orionids about 21 Oct, Leonids about 17 Nov, Geminids about 14 Dec, Ursids about 22 Dec [L, from memory; check each against the IMO calendar on the Mac] | 20 bytes of numbers plus 80 of names |
| Birds arriving and leaving | about 12 lines (swifts late April, swallows April, redwings and fieldfares October) [L] | 250 to 400 bytes |
| Bathing-water class per site | 8 numbers (Excellent to Poor), with the year, from section 4 | about 60 bytes |
| Netham Weir "low or high" range | 0.151 and 2.91 m, from the station record [V] | 8 bytes |
| Bathing season dates | 15 May to 30 Sept (decides when to ask D) | 4 bytes |

## 6. What to bake on the Mac instead of fetch

- The yearly bathing-water class for each site, and its year. Re-bake each November after the EA's annual assessment (class changes once a year).
- Veg, sowing, birds, meteors, ranges, season dates.
- The EA bathing-water ids and site names (the 152 KB list never goes on the stick).
- The `CASE` sea-or-river rule: if Laurie prefers, bake two boxes (a coast strip and a Bristol river box) and drop the name match. This is more honest, and two ArcGIS statistics cost a little more URL.

## 7. Recommended bundle (at most 3 extra requests, in priority order)

1. **Wessex spills, sea and river (source A), replacing the old RIVER request.** Host `services.arcgis.com` is already allowed (amendment 39). One GET, 211 bytes. It gives the river and sea spill picture Laurie asked for and costs about 150 net bytes once the old code goes.
2. **EA gauges: Netham Weir level and Avonmouth tide (source C).** One new host (`environment.data.gov.uk`), one GET, 580 bytes wire. Gives "river low or high" and "tide coming in or going out" with a real gauge timestamp. It is the strongest "plugged into nature" per byte.
3. **Wessex live river layer for Warleigh Weir (source B).** Same host as 1, no new host. 180 bytes. Gives the only real river temperature and a bather-risk flag, honestly labelled "Wessex Water's predictor, not an official test", and only for a spot Wessex monitors. Its licence is unknown (see section 8).

Seasonal swap, not a fourth request: from 15 May to 30 Sept, the EA bathing-water doc for Clevedon (source D) is worth asking instead of 3 on some mornings, because it has the legal "pollution risk" forecast. Out of season, show only the baked class with its year.

Total: 2 hosts (one already approved), about 3 requests, about 900 bytes on the wire per round, about 750 to 850 bytes of code [G]. The tide time (E), air quality and pollen (F), Kp (H) and birds (I) are good second-wave ideas, but each needs its own new host.

## 8. Everything I could not verify

- **Licence of the live river layer (B):** the item page has no licence. Ask Wessex Water or treat it as private-only.
- **That Android sends and unpacks gzip by itself** [L]. Plain sizes are 4 to 20 times larger than wire sizes; check with one real request on the virtual telly.
- **That the EA's 9 s first response was a one-off.** Three later calls took 0.3 to 1.5 s. Keep a timeout.
- **That the sea or river split is right.** It is a name match with no coastal flag in the data. Check a few outfall names against a map before trusting it.
- **Whether the Open-Meteo tide model is good enough for "high tide at hh:mm".** One sample at 17:30 differed from the gauge by about 0.15 m, so it is "likely" only.
- **When the EA bathing-water risk forecast restarts** (should be mid-May [L]) and whether the endpoint keeps the same shape.
- **Whether Henleaze Lake is still members only** [L, from three web pages, not the club's own site].
- **The informal-spot rows in section 4** (all from memory or search, none from an official source). Access rules, byelaws and currents must be checked by Laurie on the ground or on council pages.
- **Wales' bathing waters, Natural Resources Wales data.** Not checked.
- **The meteor shower dates and the veg or bird tables.** From memory; cross-check on the Mac.
- **Code costs in bytes.** All guesses; the only measured numbers are in specs 008 and 009.
- **Terms of use:** read, not legally reviewed: EA OGL v3 [V in `meta`], Wessex CC BY 4.0 [V for A only], Open-Meteo CC BY 4.0 non-commercial [L], NOAA public domain [L], iNaturalist API limits [L]. A credits page costs bytes too (a line of text per source).
- **BTO BirdTrack, UK-AIR, Met Office:** not tried. BirdTrack and Met Office DataHub were judged not worth it in the earlier notes; UK-AIR is XML.
