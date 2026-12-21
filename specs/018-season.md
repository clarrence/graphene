# 018 — Baked seasonal calendar (S8: of its place)

Built 13 Dec 2026 on branch `alive`, virtual telly only.

## What it does

A single line at the bottom-left of the screen, above the "gra-phene" name, shows what is in
season right now, what to sow (gated by the soil temperature at 6 cm from Open-Meteo), and one
nature marker for the month.

**December example:** `in season: parsnips, kale, Brussels sprouts · winter solstice`
**April example:** `in season: asparagus, radishes, spring onions · sow: carrots, beetroot, lettuce · swallows arriving`

The sow line appears only when the soil at 6 cm is warm enough for that month's seeds (7 °C for
April carrots, 10 °C for May runner beans). If the weather hasn't been fetched yet, the sow line
shows without the gate — honest about what it doesn't know. If soil is known and cold, it says
"too cold to sow".

## Data

- **Harvest and sow:** hand-written, Bristol / North Somerset, 12 crops per month, cross-checked
  against Wikipedia (CC BY-SA) and RHS general guidance. No table was copied from any source.
- **Sow temperature thresholds:** from general horticultural guidance (7 °C = carrots, 10 °C = beans).
- **Nature lines:** hand-written, one per month (snowdrops, swallows, swifts, Perseids, solstices).
- **Soil temperature:** from Open-Meteo's hourly `soil_temperature_6cm`, added to the existing
  weather request (`forecast_hours=1`). No new host, no new connection. The existing two-request
  rule is not changed.

## Files

| File | Change |
|---|---|
| `Season.java` | New. Baked calendar: 12-month arrays for harvest, sow, sow threshold, nature. One `line()` method. |
| `Weather.java` | Added `soil_temperature_6cm` to URL, `soilC` field, parse from `hourly` object. |
| `GridView.java` | Added `seasonLine` field, computed in `readSky()`, drawn at LEFT / FOOT - 46. |

## Not built (needs Laurie's yes for new hosts)

- Tides (Open-Meteo marine, a third host)
- Aurora Kp (NOAA, a fourth host)
- Air quality / pollen (Open-Meteo air-quality, a third host)

## QA

- [x] 10/10 telly test, 0 draws at rest
- [x] December line correct: harvest, nature, no sow (nothing to sow in Dec)
- [x] Soil NaN handled: sow shows without gate
- [x] APK 26,337 bytes (budget 43,008; 16,671 left)
- [x] No new network request, no new host
