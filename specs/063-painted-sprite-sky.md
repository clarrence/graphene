# 063 The painted sky (build 040, 19 Dec 2026)

Laurie: "lean into Turner's paintings" (colour and light only; no paintings in the app), "use the real images", then "Yes, polish and port".

**What it is** (`Skies.drawPaint`, `PROC = true`, `PAINT = true`; the old noise sky stays behind `PAINT = false`):
- a 160 x 37 gradient made in 3 to 5 ms (hand-chosen palettes by sun height: clear, pearl, slate; haze; slow painted drift; sun glow; richer grade), scaled up;
- eight cloud forms cut from her own up-looking photographs, `res/raw/sky_s0..7.webp` (grey light + alpha, 146 KB), read off the drawing thread (about 100 ms), tinted per cloud by the light, 22 slots round the 3960 ring so they **drift and wrap** with `shift`;
- the same forms huge, soft and wide as veils; one pearl lid when closed (cover over 0.78); the sun's glow screened over everything so cloud edges melt into it; an amber slit under a storm at low sun;
- the 1.5 s glide between hours is the old one (it moves h, cloud, wet, sun, drift together; sprites fade by per-slot threshold so nothing blooms); a pure drift glides over 4 s.

**Measured on the stick (3 runs, 19 Dec 2026):** first paint 115 ms once (cold code), then 3 to 5 ms per rebuild; recording all the layers under 1 ms; sprites decoded in 100 to 230 ms on the background thread. Frames at rest over 20 s: 717 with the painted sky, 688 with it off, so the sky adds nothing; the roughly 35 a second at rest comes from elsewhere in the home screen (not this change).
**Bytes:** APK 1,515,160 (up 153 KB on 1,361,909). Backup: `/Volumes/OWC-SSD/claude dumping/gra-phene-040-turner-sprite-sky-2026-12-19.apk`.
**Tools (Mac preview, same numbers):** `tools/sky_paint.py`, `sky_sprites_cut.py`, `sky_sprites_compose.py` (paths point at the scratchpad and `sky-zips`; edit before reuse).
**Open:** sprites are cut from her private photographs and ship inside her private APK only. Dither is not applied to the scaled gradient; watch for banding on the telly. Noon (sun above 12 degrees) was only checked in the Mac preview, December sun on the emulator never gets there.
