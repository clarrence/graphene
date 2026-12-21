# Laurie's sky captures: her Bristol sky in numbers (18 Dec 2026)

49 captures measured from the JPG brackets. No photo left the Mac or entered the repo; I looked at none, only pixel statistics and EXIF. Per-capture table: `sky-captures-2026-12-18.tsv`. Contact sheet (numbered by `sheet_idx`): `/Volumes/OWC-SSD/claude dumping/sky-zips/contact-2026-12-18.jpg`.

## What the 80 files are

- 16 directions x 5 exposures (EV -4, -2, 0, +2, +4). `PREFIX-dddd-e.jpg`: dddd = direction 0000 to 0015, e = exposure. Confidence high.
- 2300x1725, tagged "rotate 90 CW": portrait. Display P3.
- Directions 0 to 7: ring of eight, about 45 deg apart; trees and roofs show, no ground. 8 to 11: four looking up, brightest, no trees. 12 to 15: four looking down, all grass. Grouping high confidence; pitch angles low (an EXR fit gave about +10 to +30, 70 to 90, -60 deg).
- Older sets differ: 2024 "Sky" = 51 positions x 3 exposures; Alien_Mist = 29 x 1; Room1 = 29 x 5, indoors. They have no zenith figure.
- Four zips were missing from `unzipped/`; now unzipped.

## Method

1. Sun: solar formula for 51.45 N, 2.59 W at EXIF mid-time (minus 1 h in BST), with refraction. Check: 15 Dec noon gives 15.3 deg, azimuth 179.
2. Each direction: five exposures merged in linear light. Single frames lie about colour: dark frames cast blue (a neutral cloud reads R/G 0.3 at -2 EV, 0.98 at +4 EV).
3. Sky pixels only: pixels under half the frame's 90th-percentile brightness are dropped (trees, roofs).
4. Zenith = the four up frames. Mid-sky = top 40% of the ring frames. Low sky = lowest sky seen between trees.
5. Cloud: blue index (B-R)/(B+R) in linear light. Spread (10th to 90th) under 0.12 means one uniform sheet, counted overcast; else cloud if index is under 0.35. Check: all six she named "Overcast" score 1.0; the four clear ones 0.05 to 0.13.
6. EXR cross-check (16 pairs): zenith and mid-sky chromaticity agree to median L1 0.04 and 0.06 (0.05 is a visible tint). Worst: 3pm 14 Dec overcast (0.26, 0.34, EXR bluer). Brightness ratios disagree (EXR bands include trees), so I trust the frames.

Limits. Twilight and night frames run at ISO 1000 to 2500: brightness is reliable, hue is noise-tinted. True horizon glow cannot be measured: trees reach 20 to 40 deg everywhere, so low sky is within 5% of mid-sky. Use the EXR strips for it.

## Sun elevation bands

"Exposed" = hue with the brightest region at one level. "At level" = one fixed exposure for all captures. Bv = phone EXIF brightness at the zenith in EV. Median of 41 captures with the 16-direction layout.

| Sun band | n | Bv zenith | zenith, exposed | low sky, exposed | zenith, at level | low sky, at level |
|---|---|---|---|---|---|---|
| night (below -12) | 5 | -5.8 | #919580 | #8F8F72 | black | black |
| -12 to -6 | 4 | -3.7 | #929298 | #958E8A | black | black |
| -6 to 0 | 4 | +4.0 | #8A93BE | #64728A | #181723 | #0F0E16 |
| 0 to 6 | 18 | +8.3 | #7998B3 | #647B8D | #6B8295 | #516875 |
| 6 to 15 | 7 | +9.6 | #8697AE | #626D7D | #A7B6CA | #808DAB |
| above 15 | 3 | +10.1 | #8D96A0 | #727579 | #B5CCE7 | #A7B7CE |

December sun in Bristol peaks at 15.3 deg, so "above 15" is only noon. Night is neutral grey; low sky runs 0.7 to 1.7 times mid-sky brightness at night (town glow), about 1.0 by day. Between -6 and 0 the sky keeps colour (violet 16 Dec, lilac 15 Dec, steel blue on the 17 Dec frost). Zenith brightness rises about 14 EV from -12 to +15 deg, 7.7 EV of it between the -12 to -6 and -6 to 0 bands.

## Overcast against clear

| | overcast (6, sun above 3) | clear (4, sun 0 to 12) |
|---|---|---|
| Zenith, exposed | near-neutral: #8E9888, #949595, #8D96A0, #8696AE (blue minus red -6 to +40) | #5E99D6 (blue minus red about 120) |
| Zenith, at level | #51574D (2 Dec 09:17) to #ECF1F6 (17 Dec 11:47) | #6897C6 at 11.7 deg, #315373 at 2.5, #1E354E at 0.4 |
| Zenith over mid-sky | 1.9 | 1.5 |
| Bv zenith | 6.9 to 11.2 | 6.0 to 9.0 |
| Cloud | #889282 to #8E8F8E, faintly green-grey | small; #9BA8B8 |

Overcast spans 4 EV of brightness at near-neutral hue. The two 2 Dec dawn overcasts (sun 0.3 to 1.1 deg) are the exception: uniform teal-blue (#6E9BB3 exposed, #17252D at level). Clear sky is deeper blue and fades from #6897C6 to #1E354E as the sun drops 12 to 0.4 deg. The 18 Dec 15:02 to 15:16 run (10 captures, sun 6.0 to 4.6) goes from 88% to 37% cloud, a ready-made clearing sequence.

## Palette to match her sky

"Measured" = real level. "Chosen" = hue measured, level set by me.

| Role | Hex | Basis |
|---|---|---|
| night zenith | #0A0B0D | neutral, chosen |
| night town glow | #1B1A14 | olive-warm, chosen |
| twilight zenith (sun -3 to -1) | #181723 | 15 Dec 07:56, measured |
| violet dawn zenith / low | #1C1629 / #0E0B19 | 16 Dec 08:00, measured |
| frost dawn blue | #161F2D | 17 Dec 08:03, measured |
| low-sun clear zenith | #315373 | 18 Dec 15:35, measured |
| clear zenith / low | #6897C6 / #587FAB | 29 Nov 14:09, measured |
| broken-day zenith | #B5CCE7 | 18 Dec 11:41, measured |
| overcast zenith bright / typical / dim | #ECF1F6 / #939BA4 / #51574D | measured |
| overcast dawn teal | #17252D | 2 Dec 08:00, measured |
| field ground | #1D230C | dark olive, about a tenth of the sky |

Low-sun clear is about 2 EV darker than overcast noon.

## Wrong or odd names and times

- Zip "12" = 15 Dec 08:54 (the EXR calls it 08-50).
- `Top_1137_17-13`: shot 11:47; "17-13" should be 17-12. `9am_Overcast`: shot 09:17.
- `Top_field_Night` (30 Nov 06:57): sun -8 deg, twilight. `Dawn_002` was shot four minutes before `Dawn_001`; both precede civil dawn.
- The 1pm and 3pm 14 Dec captures share a file number.
- File numbers are save times, not shot times: the two 2 Dec overcasts carry 14 Dec, `Anx_lawn_Dawn` (30 Nov) carries 16 Dec.
- `Tf_2035` took 429 s; others 30 to 70 s.
- 2024 Sky sets carry BST clocks (converted). `Room1` is indoors.
- Other names are right within 4 minutes.
