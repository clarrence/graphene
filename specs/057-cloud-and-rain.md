# 057 Cloud and rain: where they come from and how they move (22 Dec 2026)

Research and a look test on the Mac. **No launcher code changed, nothing on the stick.** (`057-real-skies-plan.md` is an older, separate file.)

**Laurie's direction, 22 Dec:** "none of the clouds have to match my EXI... closer to the Met Office drifting cloud sort of situation. It's a simulation." Rough renders are improved on the Shard, then "resample it as our lighting engine, and then make it lightweight again." About 60 EXRs wait on his phone; this plan does not wait for them.

## 1. Today (read from the code)

- **One weather question** to Open-Meteo, four times an hour at most, place rounded to 51.5, -2.6. Used: cloud (total, low, high), rain, snow, wind **at 10 m above the ground**, temperature, weather code, visibility, hourly cloud and rain.
- Wessex Water and two Environment Agency gauges twice an hour; 15 world cities while the map is open.
- **Cloud drawn:** a painted gradient that greys with cover. His photographed strips (`Skies.ON`) and the noise clouds of build 038 (`Skies.PROC`) are both switched off.
- **Movement:** one slide, `0.6 + 0.12 x wind` px a second, by the ground wind.

## 2. Data sources

| Source | Gives | Key | Updates | Cost to the stick | Licence | Verdict |
|---|---|---|---|---|---|---|
| **Open-Meteo, more fields** ([terms](https://open-meteo.com/en/terms)) | mid cloud, wind at cloud height, rain each 15 min | none | 15 min | **no new request**; +831 bytes on 23,532 (measured) | CC-BY 4.0, non-commercial | **Do this** |
| RainViewer radar ([API](https://www.rainviewer.com/api.html)) | real rain, past 2 hours, zoom 7 | none | 10 min | 2 new requests, new host | personal use, credit required | Later |
| Met Office DataHub | forecasts, maps | **needed** | hourly | breaks "no keys" | own terms | No |
| Met Office UKV on AWS ([registry](https://registry.opendata.aws/met-office-uk-deterministic/)) | raw 2 km model | none | 3 to 6 h late | too big for a stick | CC BY-SA | No |
| EUMETSAT ([EUMETView](https://view.eumetsat.int)) | cloud from space, the world | none | 10 to 15 min | 1 new request, 31 KB for the UK (measured) | not read | World map, later |

The Shard's qwen3.5:27b tabulated the pages; I read them too and its cells matched.

**The one addition**, inside the question already asked: `cloud_cover_mid`, `wind_speed_850hPa`, `wind_direction_850hPa`, `wind_speed_300hPa`, `wind_direction_300hPa`, and `minutely_15=precipitation`.

**Why, measured at 00:30:** ground wind 10 km/h from the west-south-west; at low-cloud height **52 km/h from the north-north-west**.

## 3. Movement

Where cloud sits is worked out from the clock, like the sun.

- **Speed**, px a second = `0.175 x km/h x sin(20 degrees) / height in km x the share of wind blowing across the view`. Low cloud taken as 1.5 km up, high 9 km.
- **Tonight:** low layer **0.75 px/s**, high **0.29**. Real speed is nearly still.
- **At rest:** nothing new moves. Cloud steps to its true place at the clock's one drawing a minute (about 45 px tonight) and glides for the allowed 1.5 s on coming back.
- **Draws:** one still sky, two for each of two cloud layers, two for rain (one strip of soft veils, one tiled sheet of streaks). Seven at most.
- **Limit:** a strip cannot show cloud coming over the top.

## 4. The look test

`tools/cloud_rain_preview.py`, pictures in `specs/qa-cloud-and-rain/`.

- **Simulated cloud (the direction now):** `sim-cloud-x60.mp4`, `sim-stills-through-the-night.jpg`. Noise that joins round the ring, cut by the real cover, two heights, slid by the real winds. His photographs give light only: the sky's colours and a cloud's lit and grey colours. **It is a rough render: flat and smooth.** That is the stage his pipeline expects.
- **From the first pass, kept to compare:** whole photograph slid (`whole-photo-*`, looks real, five covers only); cloud cut from photographs (`cloud-*`, `stills-through-the-night.jpg`, blobby).
- **Made up, labelled so:** `sim-made-up-rain.jpg`, `sim-made-up-two-layers.jpg`.

## 5. What the Shard can do today (measured)

- **Judge a picture: yes.** qwen3-vl:8b looked at the rough sky, said where the sun was, named three faults and scored it 3 out of 10, in 38 s.
- **Improve a picture: no.** Its 26 models read and write words. None makes images.
- **Blender 5.3 is on it** and renders physical cloud from the weather in 4.5 to 9.3 s a frame (18 Dec, `tools/shard_sky/`). The Mac cannot start it.
- **Needed:** an image-to-image model installed at the Shard's keyboard, a download of several GB, and a way for the Mac to hand it jobs. Unmeasured.

## 6. Restyle mode (idea, not built)

"Restyle to the paintings of Turner with voice commands."

- **Speed, from the makers' own table:** StreamDiffusion on an RTX 4090 at 512 x 512 gives 94 pictures a second in one step, 37 in four ([README](https://github.com/cumulo-autumn/StreamDiffusion)). The 4080 Super will be slower; my guess is two thirds. It also runs inside TouchDesigner as an add-on (from memory, not checked).
- **Run ahead makes speed nearly irrelevant.** The forecast is known two hours ahead in 15-minute steps. The Shard paints the sky strips for those steps; the stick only plays finished strips. That is a few pictures an hour, so a plain slow model would do. Fast models matter only for how soon a new style appears after it is asked for.
- **Rules it must keep:** with the Shard asleep the stick draws its own simulated sky. Each strip carries the hour it was painted for and is never shown for another. Fetching strips is a new request, to the home network only: Laurie's yes. Turner is long out of copyright.

## 7. Measured and not

**Measured:** request size; tonight's winds; picture sizes; the Shard's judging time; the look, by eye, on the Mac. **On a virtual telly** (throwaway build: `CLOUD_WIND` on, painted clouds on, clock faked to midday): the slide advanced 0.79 px a second; the wind predicted 0.79 (`telly-switch-on-*`).
**Not measured:** anything on the stick; any image model on the Shard; cloud heights are assumed.
**Found:** every cloud in the launcher is switched off today (`Skies.ON`, `Skies.PROC`), so `CLOUD_WIND` moves nothing until clouds come back. The home screen's "flash" also runs the sky through a day every few minutes, which reshuffles the cloud far more than the wind does.

## 8. Recommendation

1. Add the six fields (Laurie's yes, please).
2. On the stick, drive the simulated cloud by cover at two heights and the cloud-height winds, switched off until he has seen it. (Built for one layer: `Weather.CLOUD_WIND`, off.)
3. At the Shard's keyboard, install one image-to-image model. Then: rough render, improved on the Shard, judged by the vision model, sampled into the light table (`tools/sky_table.py`).
4. Restyle mode after that, by run-ahead strips.
