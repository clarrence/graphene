# S8 research: of its place (draft, Sonnet helper, 12 Dec 2026)

"Tested" = the helper fetched it on 12 Dec. Confidence in brackets.

**Open-Meteo, no key, same host family.** Data CC BY 4.0, free tier non-commercial (private stick fine) [med on wording].
- Unused daily variables, confirmed on the docs: `sunshine_duration`, `daylight_duration`, `uv_index_max`, `snowfall_sum`, `precipitation_hours`, `et0_fao_evapotranspiration`, `growing_degree_days_base_0_limit_50`, `moon_phase`, `moonrise`, `moonset`, `cloud_cover_mean`, `wind_gusts_10m_max`; hourly `soil_temperature_0cm/6cm/18cm/54cm`. About 1–2 KB more on the existing GET, no new connection.
- **Soil temperature at 6 cm** is the honest "sow now" signal (carrots, beans above ~7–10 °C).
- **Air quality + pollen (tested):** `air-quality-api.open-meteo.com/v1/air-quality?latitude=..&longitude=..&current=european_aqi,pm2_5,alder_pollen,birch_pollen,grass_pollen`, ~0.6 KB; pollen is a Europe model, show March–September only [high format, med accuracy]. A second host.
- **Tides (tested, best find):** `marine-api.open-meteo.com/v1/marine?latitude=51.5&longitude=-3.2&hourly=sea_level_height_msl&forecast_days=2`, ~1 KB, a clean semi-diurnal series with ~8.3 m range (Severn scale); modelled, ~8 km, relative to mean sea level. "High about hh:mm and how big", never navigation [med-high]. A third host.

**Aurora (tested):** `https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json` (read the last row); public domain; visible from Bristol only at Kp ≥ 7, so almost always silent: a once-a-year "look north" [high].

**Tides, other:** UKHO Admiralty Discovery tier needs a key, Avonmouth included [med]. **Harmonic constants computed locally** (M2, S2, N2, K1, O1 for Avonmouth from BODC/NOC or UKHO tables): ~40 lines of Java, no network, ±10 min and ±0.3 m, ignores surge [med; constants unverified]. Fits "sun and moon computed locally".

**Seasonal veg and sowing: bake, don't fetch.** No open API; do not copy Riverford, RHS, BBC Good Food or Eat Seasonably tables (editorial copyright). Facts are free, wording is not: hand-write ~40 crops × 12 months (480 bits) plus 52 short lines, under 3 KB, cross-checked with Wikipedia (CC BY-SA) and Laurie's own garden knowledge; Met Office last-frost dates are public [high on approach].

**Birds:** no open monthly table with a clean licence; bake ~12 hand-written lines (swifts late April, swallows April, redwings and fieldfares October…) [med on dates].

**Skip:** DEFRA UK-AIR (heavy XML), Met Office DataHub (key, GeoJSON, adds nothing), Bristol Open Data (static ArcGIS; maybe baked lore only).

**Three best picks for a calm screen:** (1) a tide line, Open-Meteo marine or local harmonics; (2) a baked season line ("in season", "sow now") gated by live soil temperature from the weather call; (3) aurora Kp as a rare moment only.

**Bake vs fetch.** Bake: calendar, bird lines, lore, harmonic constants. Fetch inside the existing weather call: soil temp, UV, sunshine, snowfall. New hosts: air-quality (0.6 KB), marine (1 KB), NOAA (rare). **The two-request rule (amendments 16, 39) permits only weather and Wessex: any new host needs Laurie's yes.**
