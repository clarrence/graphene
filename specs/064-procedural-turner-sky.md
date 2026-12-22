# 064 The procedural Turner sky (19 Dec 2026): ported, switched OFF

Laurie asked for "something quite procedural and beautiful and evolving" (build 040's photo-sprite clouds were "ugly and strange"). I ported a procedural sky; on seeing it on the stick she said "The clouds are just awful. Just turn them off for now." `Skies.PROC = false`. The code stays behind the flag (set `PROC = true` to see it again; `TIME = true` logs cloud-making time, tag `skies`, via Log.w because R8 strips Log.i).

## How it works (`Skies.drawPaint`, `Skies.Maker`)
1. Gradient (main thread, 8 to 11 ms on the stick, 185 ms cold): palette by sun height (clear / pearl / slate ramps), haze, slow drift, Turner smog bands, 160 x 37 cells scaled up.
2. Clouds (`Maker`, background thread, about 350 ms on the stick, 690 ms cold): hash value noise, domain-warped twice, 800 x 147 cells of 3 screen px in a window 240 px wider each side than the screen; lit from the sun's side, tinted into the haze, dissolving round the sun; picture ends fade so no edge shows.
3. Showing: two pictures mixed exactly (old fades out, new added), 1.5 s (2.2 s in the big sky), so nothing blooms. A new picture is made when the light changes, after 120 px of drift, or (big sky only, `skies.big`) every 2.2 s as the warp creeps (`tau`, 0.012/s).

## Measured on the stick, 19 Dec
Big sky median frame 27 ms with the sky vs 25 ms off. A screened sun glow cost 11 ms a frame, so it was replaced by a dissolve baked into the cloud alpha. Hard horizontal line gone at cloud 40/90/100 on the emulator.

## Removed / moved
Eight photo sprites moved (not deleted) to `/Volumes/OWC-SSD/_unsorted/claude dumping/sky-sprites-webp/`; lid, veils, sprite loader gone. GridView: one line, `skies.big = gm > 0.5f;`.

## Where things are
- Source with the port: backup `Skies-with-procedural-turner-sky-port-2026-12-19.java` in the OWC folder above. No cloud-on APK was saved (the build folder has since been overwritten by other builds); rebuild with `PROC = true`.
- Python preview the port follows: `tools/sky_proc.py`, `tools/sky_proc_strips.py`.
- Why it failed is unknown: Laurie gave no detail. Ask for a reference, a word ("wispier", "less marbled"), or "colour and light only" before touching it again.
