# The weather map's cloud layer (22 Dec 2026, switched off)

Follows `specs/057-cloud-and-rain.md`. Laurie's direction: "closer to the Met Office drifting cloud sort of situation. It's a simulation."

**State: switched ON in the code (`CloudLayer.ON = true`; Laurie, 22 Dec 2026: "Switch it on"). Not yet installed on the stick.**

## What was built

- **`app/src/tv/graphene/CloudLayer.java`** (new). Cloud on the home screen's sky only, above the horizon line.
- **Three layers, picked by the real cover** at high, middle and low levels: thin streaks at the top, patches in the middle, broad banks over the horizon. The low layer is in front.
- **Under 12 % a layer is not drawn.** All three under 12 %: nothing at all.
- **Total above 85 %: one even sheet**, the same from side to side.
- **Flat and soft.** Each layer is a sum of soft ovals in loose groups, one size of shape, smoothed once. No noise, no marbling, no photograph.
- **The shapes are fixed.** New weather moves the cut-off, so patches grow and shrink where they are; they do not reshuffle.
- **Lit by the sky's own light:** pale by day, warm by a low sun, faint by moonlight, nothing on a moonless night.
- **Moved by the wind where the clouds are.** Low layer: `Weather.drift()` (850 hPa). High: the 300 hPa wind, six times slower for its height. Middle: the mean of the two (its own wind is not asked for). No wind aloft known: the ground wind.
- **Text stays clear.** Broken cloud keeps out of an oval round the clock and date. The sheet leaves the clock's rows clear the whole width (a hole in an even sheet showed as an eye).
- **Baked once.** Each layer is made into a 480 x 101 picture on the weather's own thread when the weather arrives. After that it only slides, and only inside a drawing that was happening anyway. It never asks for a drawing.
- **Hooks:** one line in `Weather.java` (bake), eight in `GridView.daySkyNow` (draw). Both behind the switch.
- **Preview:** `tools/cloud_layer_preview.py` (same numbers as the Java). **Test:** `tools/CloudLayerTest.java`, run by `tools/voice_test.sh`.

## Pictures

| File | What |
|---|---|
| `preview-sheet.jpg` | The look worked out on the Mac, six scenes, laid over real pictures of the home screen |
| `telly-four.jpg` | The four below on one sheet |
| `telly-1-clear.jpg` | Virtual telly, switch on, 6 % cover: nothing drawn |
| `telly-2-broken.jpg` | Low 40 %, middle 20 %, high 30 %, midday |
| `telly-3-overcast.jpg` | 95 % cover, midday: the one sheet |
| `telly-4-night.jpg` | Broken cloud at 03:58, moon up and nearly full |

Clock and weather were faked in a throwaway copy (`FAKENOW`, the `/*FAKE*/` line). The committed code has no fake in it.

## Numbers (virtual telly on the Mac, not the stick)

| Check | Result |
|---|---|
| Drawings in 10 s at true rest, switch on (200 s after the last key) | **0** |
| Drawings in 10 s just after opening, no key pressed | off 208 and 211; on 206 and 209 (the opening's own life, the same both ways) |
| Whole drawing while keys move the choice, median of 24, two runs each | off 1.06 and 1.44 ms; on 1.59 and 1.13 ms: **no difference beyond the noise** |
| Clear day, switch on against off, dot by dot in the sky | no dot differs by more than the background's own flicker (7 of 765) |
| Broken day, inside the clock's box (745..1175 by 110..325) | 0 dots changed |
| Overcast, inside the clock's box | 0 dots changed |
| APK, switch off | 1,450,817 bytes, the same as before (the code is stripped when off) |
| APK, switch on | 1,454,913 bytes (+4,096, one padding step) |
| Test | slide follows wind speed and direction; nothing under the threshold; softness; light; clear oval: all pass |

**Not measured:** anything on the stick. How long the bake takes on the stick (it runs once per weather, off the drawing thread). The look at ten feet on the real telly.

## The Shard's second opinion (qwen vision, on the preview sheet)

Scores: clear 10, broken day 9, overcast 8, low sun 7, moonlit night 6, moonless night 10. It said: overcast too dark for "pale by day"; low-sun cloud too warm; moonlit cloud too solid. It read an earlier pass of the sheet (before the smoothing and the sheet's lower band moved). Its read is generous and shallow; treat it as a draft. Full answer: `shard-second-opinion.txt`.

## What looks wrong to me

1. **Overcast reads as two grey bars**, one above the clock and one over the horizon, with a dark slot between. It is even, and the text is clear, but it does not say "the whole sky is grey". The clock stands in most of the sky's height, so an honest sheet and "text never on cloud" pull against each other here.
2. **It is quieter on the telly than in the preview.** The home screen draws its sky at about a third strength behind the people and then holds the upper air dark for the clock. Broken cloud by day is there but easy to miss.
3. **By moonlight it is close to invisible** on the telly. The brief said "barely there"; this may be too far.
4. **The patches are lens-shaped.** Soft and flat, but all of one family; real broken cloud has flatter bases. More variety risks marbling.
5. **Each layer repeats every screen width.** A patch leaving the left edge is the one coming in on the right. At real speeds that takes 40 minutes or more, so it should not be seen.
6. **Cloud can lie across the moon** (left and right of the clock are open). Real, but the design rule names the moon.
7. **It moves in steps of four pixels**, one small dot. At real wind speeds that is a step every few seconds, on soft shapes, only while something else moves.
8. **When the day line walks to another hour** the cloud is the cloud of now, thinned if that hour has less cover. It never grows for a cloudier hour.

## What Laurie should judge

1. `telly-2-broken.jpg`: is this the "drifting cloud" feeling, or too faint? One number makes it stronger.
2. ~~`telly-3-overcast.jpg`: two bars with the clock between. Keep, or pass behind the clock, or no sheet?~~ **Decided, 22 Dec 2026: "Keep the two bars."** The code already does this; nothing to change.
3. `telly-4-night.jpg`: should moonlit cloud show more?
4. Low sun (`preview-sheet.jpg`, right of the second row): is the warmth right?
5. Should it also show in the big sky, or stay on the home screen only?

## To see it on a virtual telly

Set `CloudLayer.ON = true` in a scratch copy, then `bash app/build.sh`. Never on the stick until Laurie says.
