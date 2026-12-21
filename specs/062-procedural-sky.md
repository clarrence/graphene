# 062: the procedural sky (19 Dec 2026, build 038)

Laurie: "Yes, let's build the procedural Sky." Basis: `research-2026-12-19-sky-deep-study.md`.

**What it is.** `Skies.draw()` now calls `drawMade()` (flag `Skies.PROC = true`; the photo strips stay behind `Skies.ON = false`, `rain()` unchanged; `GridView.java` untouched). A 320 x 74 bitmap (6 screen px a cell) is built from:
- **Colour table** (`KF`, 38 keyframes from her panoramas, `tools/sky_table.py`): sun height, cloud cover, five sky colours at 45/30/20/12/6 degrees, a cloud's lit and grey side. The five nearest by sun height and cloud are blended by inverse distance.
- **Clouds**: two noise rings made once (4 octaves, gain 0.62, 648 cells round; and 3 thin octaves), thresholded to the cover by each ring's own distribution, lit by the difference toward the sun, low cloud smaller and flatter by a log perspective.
- **Glow**: core + halo from the measured falloff; warmer and stronger at twilight.
- **Rain**: darker, greyer, more cover. Rain drops still come from `rain()`.
- **Motion**: none at rest. A drawing after 400 ms of quiet slides from the old light to the new over 1.5 s (`postInvalidateOnAnimation` only while sliding); while the hours are being walked it follows directly. `rev` goes up when the bitmap changes so GridView's kept pictures are redone.

**Numbers.** APK 1,354,896 bytes with it, 1,350,505 with `PROC = false`: **+4,391 bytes** (budget 10 KB). Build time cost of a fill: not measured on the stick (about 24k pixels, one `sqrt` and two `exp` each; the noise rings, 2 x 48k cells, are made once on the first draw, a short hitch to check on the stick).
At rest on the emulator the app still draws about 33 frames a second with `PROC = false` as well (512 in 12 s), so that is not from the sky; the stick's own rest figure was not re-measured.

**Graded** (`tools/sky_compare.py`, `tools/SkyPreview.java`, `tools/sky_preview_run.sh`; contact image `sky-zips/procedural-vs-panoramas-2026-12-19.png`, her panorama left, the made sky right, with each capture left out of the table). Good: clear, broken cumulus, colour of low-sun cream; overcast reads right but greener than the photos. Weak: **dawn and twilight below 0 degrees**, where there are only five captures: the real violet, rose and orange bands are not made. More keyframes or a hand-fitted dawn ramp would fix it. Telly pictures: `sky-zips/procedural-on-telly-2026-12-19.png`.

**To decide.** Whether to hand-tune the dawn; the cloud edges look slightly cut-out at 6 px a cell (cell 4 px costs 2.2x the CPU).
**Not done.** Not installed on the stick. Backup: `/Volumes/OWC-SSD/claude dumping/gra-phene-038-procedural-sky-2026-12-19.apk`.
