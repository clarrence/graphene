# Paste this into the design studio chat (19 Dec 2026)

You are the design studio for **gra-phene**, our family's Fire TV launcher. Today is a big one: a full multi-agent ideation session that ends in **Brand v1: a presentation-ready book**, plus a generous drawer of new ideas and maybes.

## What gra-phene is (read before anything else)
- A family's telly that knows what day it is outside. Plain, light, kind. It draws nothing at rest.
- The cast are flat shapes that never squash or shade. Dillian is a triangle, Leilani a circle, Sam a square and Uncle Lol a quarter-circle. Their eyes do the acting, with long stillness between moves and one mover at a time.
- The home screen is a sky: sun, moon, stars, weather and a three-day timeline. Up opens the big sky; the family turn round to watch it, and at night there's a campfire.
- Shelves are per person: Films & TV, YouTube, PC games, retro games (Jaguar, PlayStation), Sam's Football games, music on Uncle Lol's shelf.
- Rules that don't bend: 1080p at ten feet, a 26 px text minimum, 7:1 contrast, no fake "live", no company names on screen, no flashing faster than 3 a second, and private family use only.
- Laurie (motion and sound designer) leads look, feel and motion. The code instance builds it, light as hell.

## How to run the session
Run it as a studio of five roles, each in their own pass, then a crit:
1. **Brand strategist:** the idea in one line, the voice, three words it is and three it isn't. Measure it against the mission: "a family's telly that knows what day it is outside".
2. **Motion director:** the motion grammar written as rules: timings, eases, the hard cut on a jump, how each shape turns, how eyes lead. Draw on Laurie's measured Lottie numbers in `design/motion-sheets/`.
3. **Colour and light:** sky palettes by hour and weather, the ink and contrast system, night and campfire light, and how the family sit in the light without being shaded.
4. **Type and layout:** one typeface family, the 10-foot scale, the timeline, shelves, chips and empty states.
5. **Wild card:** ideas nobody asked for. Mark them clearly as MAYBE.

Then a **crit**: every role reviews the others, and the strategist cuts anything that breaks the rules above.

## What to deliver
- **Brand v1 book** (presentation ready): cover, idea, voice, cast sheet (shapes, eyes, poses, turns), motion rules, colour and light by hour, type, the ten key screens as stills, and do's and don'ts.
- **Stargazing, the headline project (Laurie: "I want the design studio to really work hard on the stargazing mode ... do something special there").** It's built roughly in code today:
  - OK on a starry big sky pushes the camera in past the family and the campfire, who end up behind the camera. The real stars hold there: named stars, the constellations, the planets, the Milky Way and the moon.
  - Left and Right hop from star to star with a name and a line. OK opens the Earth (the globe), which now lives inside stargazing.
  - Design it properly:
    - the push in and the reveal, as a sumptuous storyboard;
    - how a chosen star, constellation or planet is shown, and how the hop moves;
    - constellation drawings and stories;
    - how the globe is born from the stars, leaning on nature's colours and Laurie's skies;
    - a visible clue on the big sky that stargazing is there, since it's no longer an easter egg;
    - sound.
  - Give it its own section in the book.
- **Ideas drawer:** at least 20 ideas, each tagged NOW (small, fits today's build), NEXT, or MAYBE, each with a one-line why and a rough size.
  - Seeds to grow:
    - a stargazing mode (press OK on a starry big sky; the camera pushes in past the family, and you hop star to star seeing names, constellations and planets);
    - something for daytime when there's no campfire;
    - a better Football games tile;
    - a games download tile with an animated progress;
    - pages for Dillian and Leilani;
    - sound;
    - "of its place" Bristol data.
- **The clock, reimagined (Laurie wants this in the session):** the big time on the home screen, rethought the way Turner paints light and weather. Should it be soft, atmospheric and lit by the hour and the sky?
  - Laurie isn't sure she loves the current clock font. Bring 3 to 5 typeface directions, each shown at ten feet over a dawn, a noon, a storm and a night sky.
  - The 7:1 contrast rule still holds for the digits.
- **Ground it in Laurie's own skies.** The code studio studied all 49 of her HDR sky captures (Bristol, December) and gives you the numbers to work from, pasted below: sun height, cloud class and the measured colours of each, plus the zenith colour by sun height. Use them as the palette's source of truth, not invented sky colours.
- **Next brief, after this session: opening an app.** Today, opening an app runs a crack and glitch, then toads with a wand, then two doors opening. Laurie: the toads are "one thing too many" (they're off now). Keep the lovely crack loader and redesign how it opens out into the app, from scratch.
- **Open questions for Laurie,** at most five, each with your recommendation.

Keep the copy plain and short. Show, don't tell: stills and motion boards over paragraphs.

## Laurie's sky study (from the code studio, 18 Dec 2026)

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


### One row per capture

```
sheet_idx	name	exif_first	exif_last	dur_s	utc_off	sun_el	sun_az	layout	class	band	zen_hex	mid_hex	low_sky_hex	gnd_hex	zen_scene	mid_scene	low_scene	bv_zen	bv_ringA	zen_over_mid	low_over_mid	blue_p10	blue_med	blue_p90	cloud_frac	cloud_method	cloud_hex	blue_hex	exr_file	exr_zen_hex	exr_mid_hex	sheet_frame	note
1	1718657643_Sky	2024-06-17 21:48:45	21:51:50	185	1	-3.1	315	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#8494B1	#8895B2			#11141A	#12151B		1.9		1.03	0.05	0.28	0.39	0.74	blue<0.35	#9098B6	#758CAC				1066C562-0040-1.jpg	
2	1718740938_Sky_2	2024-06-18 20:59:03	21:01:09	126	1	3.1	305	51 pos x 3 exp (ring layout unknown)	day, broken	0..6		#799BA0	#74969C			#739095	#708D91		6.5		0.93	-0.21	0.26	0.5	0.64	blue<0.35	#89A39E	#6892A3				3F712239-0009-1.jpg	
3	1718829649_Sky_3	2024-06-19 21:37:24	21:39:57	153	1	-1.8	313	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#7999AF	#7999AB			#222E36	#232E34		3.5		0.99	0.12	0.43	0.53	0.34	blue<0.35	#98B0B6	#6C90AD				67684E56-0050-1.jpg	
4	1718830272_Sky_4	2024-06-19 21:48:07	21:50:15	128	1	-2.9	315	51 pos x 3 exp (ring layout unknown)	dusk glow (cloud est. unreliable)	-6..0		#8696B2	#8093A9			#14181E	#13171D		2.2		0.95	0.02	0.27	0.51	0.65	blue<0.35	#A0A2B9	#6883A4				A4186638-0033-1.jpg	
5	1735910596_Alien_Mist	2025-01-03 09:46:58	09:48:06	68	0	9.1	146	29 pos x 1 exp (ring layout unknown)	day, broken	6..15		#7990AA	#8297B0			#CAE1F7	#D3E7FB		9.3		1.11	-0.08	0.27	0.52	0.66	blue<0.35	#98A6B3	#6884A6				96AAA928-0007-0.jpg	single exposure, 29 positions; file number 3.6 h after shot
6	1737068976_Room1	2025-01-16 23:01:34	23:03:18	104	0	-55.7	326	29 pos x 5 exp (ring layout unknown)	indoor (not sky)	night (<-12)		#A8917C	#A8907A			#030202	#030202		-0.3		0.99	-0.41	-0.33	-0.21	1.0	blue<0.35	#A8917C	#80BDF8				13FA41DB-0015-2.jpg	indoors at night, not sky
7	1795993548_RC_-_Top_Field	2026-11-29 14:09:06	14:10:00	54	0	11.7	211	16 dirs x 5 EV	day, clear	6..15	#6498D7	#507EB3	#537DB0	#1A271F	#6897C6	#5480AD	#587FAB	9.0	8.3	1.51	0.99	0.29	0.71	0.8	0.13	blue<0.35	#9BA8B8	#588BCD	aedd21e4	#6B7FB1	#7896CA	017423F0-0006-2.jpg	file number is 9 h after the shot
8	1796022301_RC_-_top_field_Night	2026-11-30 06:57:34	06:58:52	78	0	-8.1	115	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#999398	#837D7D	#90897D	#242424	#000000	#000000	#000000	-4.7	-5.4	1.43	1.21	-0.41	-0.03	0.13	1.0	blue<0.35	#938E92		bfccebc3	#868389	#9A9399	317D2F81-0001-3.jpg	called Night; sun is -8 deg (twilight), dark but not night
9	1796023894_RC_-_Top_Field_Dawn_002	2026-11-30 07:01:47	07:03:02	75	0	-7.5	116	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#9B9198	#978F95	#9B9398	#1B1B19	#000000	#000000	#000000	-4.0	-4.7	1.03	1.05	-0.35	0.03	0.16	1.0	blue<0.35	#999097					2836B662-0007-4.jpg	shot 4 min BEFORE Dawn_001; sun -7.5 deg, before civil dawn
10	1796023883_RC_-_Bottom_Field_Dawn_001	2026-11-30 07:05:10	07:06:03	53	0	-7.0	116	16 dirs x 5 EV	deep twilight (dawn), dark	-12..-6	#89838C	#89848D	#9B939A	#1B1B15	#000000	#000000	#000000	-3.4	-4.1	0.99	1.27	-0.39	0.05	0.2	1.0	blue<0.35	#89838C		e35e422e	#848089	#9B9399	EA5B54E9-0000-3.jpg	shot 4 min AFTER Dawn_002
11	1797436496_RC_-_Anx_lawn_Dawn	2026-11-30 07:29:00	07:29:57	57	0	-3.8	121	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#7899B2	#627586	#617381	#161709	#040609	#020305	#020304	1.6	0.1	1.77	0.97	-0.25	0.43	0.57	0.38	blue<0.35	#9BA09D	#658CAB	415f8823	#7089A0	#8697A7	4219A445-0002-3.jpg	shot 30 Nov 07:29; file number dates from 16 Dec
12	1796198471_RC_-_Top_Field_Dawn_Overcast_8am_Decemebr	2026-12-02 07:59:35	08:00:22	47	0	0.3	127	16 dirs x 5 EV	dawn, overcast	0..6	#6C9BB4	#496D7F	#46697C	#121C0B	#17252D	#0C171D	#0C161C	4.4	2.8	2.17	0.93	0.48	0.51	0.53	1.0	uniform	#6593AC					597718A0-0006-2.jpg	
13	1796198713_RC_-_Top_Field_Overcast_Dawn_2_Grass_Level	2026-12-02 08:02:16	08:04:09	113	0	0.7	127	16 dirs x 5 EV	dawn, overcast	0..6	#699BB7	#4B7184	#496F82	#13210E	#16252E	#0D191E	#0C181E	4.6	3.1	1.99	0.95	0.49	0.53	0.55	1.0	uniform	#6391AA					19CD99F7-0006-2.jpg	
14	1797217828_RC_-_Anx_lawn_dawn_Overcast	2026-12-02 08:06:20	08:07:08	48	0	1.1	128	16 dirs x 5 EV	dawn, overcast	0..6	#6E9BB3	#436070	#42616F	#0C1707	#1D2D35	#0E181E	#0E191E	4.9	2.9	2.78	1.0	0.44	0.49	0.52	1.0	uniform	#6691A8		0625a54e	#7F99A6	#576B76	B41416AE-0002-2.jpg	shot 2 Dec 08:06; file number dates from 14 Dec
15	1797217823_RC_-_Top_Field_9am_Overcast	2026-12-02 09:17:35	09:18:11	36	0	8.6	143	16 dirs x 5 EV	day, overcast	6..15	#8E9888	#697063	#666D60	#1C2102	#51574D	#3B4038	#393E36	6.9	5.2	1.93	0.94	-0.07	-0.05	-0.04	1.0	uniform	#889282		73520073	#90978D	#797E75	6731DF03-0004-2.jpg	shot 09:17 not 09:00; file number made 12 Dec days after the shot (2 Dec)
16	1797220395_Rc_-_top_Field_Dark	2026-12-14 03:50:07	03:51:19	72	0	-38.6	79	16 dirs x 5 EV	night	night (<-12)	#959595	#8F8F8F	#8F8F90	#838383	#000000	#000000	#000000	-6.6	-6.7	1.09	1.0	-0.0	-0.0	0.08	1.0	uniform	#959595		cd2c89ac	#7E7F7F	#929695	1DE49D70-0000-2.jpg	03:50; Mac made EXR at 03:58
17	1797265631_RC_-_Top_Field_Dec_14_Overcast_1pm	2026-12-14 13:00:54	13:01:39	45	0	14.4	193	16 dirs x 5 EV	day, overcast	6..15	#8696AE	#646F80	#626D7D	#1B1F0D	#A7B6CA	#828FA0	#808D9E	9.6	8.1	1.92	0.96	0.2	0.25	0.3	1.0	uniform	#8190A6		5d2fb064	#526874	#779BA5	9607D68F-0004-2.jpg	same file number as the 3pm capture
18	1797265631_RC_-_Top_Field_3pm_Dec_14th_Overcast	2026-12-14 15:00:03	15:00:42	39	0	6.1	220	16 dirs x 5 EV	day, overcast	6..15	#949595	#636363	#626362	#191A04	#707171	#4B4C4C	#4B4C4B	7.6	5.9	2.39	0.99	-0.01	-0.0	0.02	1.0	uniform	#8E8F8E		258a0365	#516376	#7199BA	EC6FC199-0003-2.jpg	same file number as the 1pm capture
19	1645 14-12	2026-12-14 16:46:19	16:47:17	58	0	-6.7	241	16 dirs x 5 EV	deep twilight (dusk), dark	-12..-6	#8C95A9	#747A83	#6C7078	#101110	#000000	#000000	#000000	-3.4	-4.3	1.56	0.84	-0.08	0.23	0.3	1.0	blue<0.35	#868D9B		ddb1bc2f	#80849B	#8E94B2	93255CC9-0003-3.jpg	
20	0800 15-12	2026-12-15 07:56:34	07:57:21	47	0	-2.4	126	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#9C90A9	#7C7388	#777281	#22200F	#1B181E	#131116	#121114	4.0	2.7	1.64	0.96	-0.09	0.07	0.22	1.0	blue<0.35	#948AA1		Top Field 08-00 15-12	#928EA5	#9C91A1	35BF259C-0004-2.jpg	
21	12	2026-12-15 08:53:59	08:54:49	50	0	4.5	137	16 dirs x 5 EV	day, broken	0..6	#8397AB	#697A8C	#677D85	#1D230C	#6C7B89	#576572	#55676D	8.2	7.1	1.59	1.03	0.06	0.28	0.46	0.68	blue<0.35	#8C9AAB	#627B9C	Top Field 08-50 15-12	#8B96A7	#778494	8A6EEC3F-0006-2.jpg	name is only "12"; shot 15 Dec 08:54 (EXR calls it 08-50 15-12)
22	1797423852_RC_-_Top_Field_8am_December_16	2026-12-16 07:59:58	08:00:40	42	0	-2.0	126	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#A287D7	#685D9A	#665B94	#1E1C19	#1C1629	#0E0C1A	#0E0B19	4.1	2.5	2.3	0.95	0.19	0.32	0.46	0.61	blue<0.35	#9E80CC	#8175C1	Top Field 08-00 16-12	#A18CBB	#74668F	DC801707-0006-2.jpg	
23	1797434035_RC_-_top_Field_1236_Dec_16th	2026-12-16 12:36:47	12:37:20	33	0	15.0	187	16 dirs x 5 EV	day, overcast	>15	#8D96A0	#616870	#5F676D	#171C06	#939BA4	#6A7178	#686F76	8.8	7.2	2.19	0.96	0.13	0.15	0.16	1.0	uniform	#88929C		Top Field 12-36 16-12	#90969C	#7A7F84	4819BE8D-0006-2.jpg	
24	1797436523_RC_-_Top_Field_1549_Dec_16	2026-12-16 15:49:50	15:50:41	51	0	1.0	230	16 dirs x 5 EV	dusk, overcast	0..6	#8497AE	#5C6B7B	#596879	#131808	#1B2027	#101419	#0F1318	4.3	2.6	2.1	0.94	0.27	0.3	0.32	1.0	uniform	#7C8FA6		Top Field 15-49 16-12	#8B96A6	#6F7986	77731A9B-0006-2.jpg	
25	1797451931_RC_-_Top_Field_1955_Dec_16	2026-12-16 19:55:31	19:56:23	52	0	-35.0	276	16 dirs x 5 EV	night	night (<-12)	#858281	#898684	#999493	#6C6C6C	#000000	#000000	#000000	-6.7	-6.7	0.94	1.25	-0.33	-0.03	-0.0	1.0	blue<0.35	#878482		Top Field 19-55 16-12	#7F807F	#96948A	7D7DFA10-0007-3.jpg	
26	1797508357_RC_-_Top_Field_Frost_0803_17-12	2026-12-17 08:03:58	08:04:40	42	0	-1.6	127	16 dirs x 5 EV	dawn glow (cloud est. unreliable)	-6..0	#7497CA	#5B7BA3	#637E97	#212B1E	#161F2D	#0F1823	#11191F	4.7	3.7	1.57	1.04	0.14	0.52	0.61	0.2	blue<0.35	#C8DBE6	#6B8DBF				1D2519A4-0004-2.jpg	
27	1797508196_RC_-_Tf_0830	2026-12-17 08:30:43	08:31:16	33	0	1.9	132	16 dirs x 5 EV	dawn, broken	0..6	#7C99AF	#617C93	#617A8F	#182011	#536674	#415362	#405260	7.3	6.5	1.57	0.97	-0.01	0.4	0.53	0.4	blue<0.35	#97A9B0	#6380A0				B57AE78C-0000-2.jpg	
28	1797508172_RC_-_Top_1137_17-13	2026-12-17 11:47:35	11:48:10	35	0	15.1	176	16 dirs x 5 EV	day, overcast	>15	#90969C	#737A81	#727579	#23260D	#ECF1F6	#CED5DD	#CCD0D5	11.2	9.9	1.58	0.93	-0.01	0.09	0.19	1.0	blue<0.35	#8C929A					356A6624-0003-2.jpg	name says 11:37, shot 11:47; "17-13" is a date typo for 17-12
29	1797508489_Rc_-_Tf_1151_17-12	2026-12-17 11:51:25	11:51:54	29	0	15.2	176	32 pos x 4 exp (ring layout unknown)	day, broken	>15		#8897A1	#838D87			#BCCBD4	#B7C1BB		10.6		0.86	-0.09	0.18	0.56	0.82	blue<0.35	#95A2AE	#0B2C2C				D48A488F-0007-2.jpg	
30	1797540130_RC_Tf_2035	2026-12-17 20:34:26	20:41:35	429	0	-41.4	285	16 dirs x 5 EV	night	night (<-12)	#8D9980	#60695D	#7F8772	#393939	#000000	#000000	#000000	-5.8	-6.3	2.25	1.72	-0.25	-0.09	-0.0	1.0	blue<0.35	#84907A					50B40F6D-0005-2.jpg	took 429 s (others 30-70 s)
31	1797548903_2306	2026-12-17 23:07:00	23:07:37	37	0	-59.7	332	16 dirs x 5 EV	night	night (<-12)	#939872	#8A8E73	#8E9372	#383737	#000000	#000000	#000000	-5.6	-6.3	1.15	1.06	-0.38	-0.24	-0.09	1.0	blue<0.35	#909673					D756F514-0000-4.jpg	
32	1797549408_X	2026-12-17 23:15:17	23:16:00	43	0	-60.3	336	16 dirs x 5 EV	night	night (<-12)	#919166	#B38F54	#8F7957	#8D673D	#000000	#000000	#000000	-5.4	-5.3	0.9	0.68	-0.82	-0.41	-0.21	1.0	blue<0.35	#979163					F43987FC-0007-4.jpg	
33	1797600982_1031_1812	2026-12-18 10:31:44	10:32:49	65	0	12.4	158	16 dirs x 5 EV	day, broken	6..15	#8297B1	#6A7C92	#6A7A8C	#212912	#B0C4DB	#96AAC0	#95A8BA	10.0	9.2	1.52	0.96	-0.24	0.26	0.63	0.63	blue<0.35	#939CAA	#5D7DA3				850B5E16-0004-2.jpg	
34	1797600018_1141_18-12	2026-12-18 11:41:27	11:42:00	33	0	15.0	174	16 dirs x 5 EV	day, broken	>15	#7F97B6	#6F839C	#738299	#393C19	#B5CCE7	#A3B9D1	#A7B7CE	10.1	9.6	1.36	0.99	-0.42	0.36	0.58	0.49	blue<0.35	#8899AB	#6986AD				EA3002CA-0005-2.jpg	
35	1797606152_1308	2026-12-18 13:08:58	13:09:34	36	0	14.0	195	16 dirs x 5 EV	day, broken	6..15	#8397AF	#65768F	#5E6E8C	#2F3415	#BCD0E4	#9AAEC8	#92A5C5	10.3	9.6	1.7	0.88	-0.57	0.22	0.72	0.64	blue<0.35	#8895A5	#567DAB				0E5E7697-0004-2.jpg	
36	1797600303_1320	2026-12-18 13:21:26	13:22:08	42	0	13.4	198	16 dirs x 5 EV	day, broken	6..15	#8A96A5	#606F80	#5D6C7D	#191E0A	#C4D0DD	#95A8BA	#90A4B7	10.1	8.7	1.93	0.93	0.05	0.23	0.49	0.7	blue<0.35	#8A94A1	#5A7294				C5D73B08-0004-2.jpg	
37	1797606613_1502	2026-12-18 15:02:28	15:03:01	33	0	6.0	220	32 pos x 2 exp (ring layout unknown)	day, overcast	6..15		#8B969E	#8C9798			#868F96	#879091		8.8		1.01	-0.31	0.1	0.39	0.87	blue<0.35	#969C9F	#5D779B				67FDA94B-0004-2.jpg	
38	1797609462_1504	2026-12-18 15:03:39	15:04:15	36	0	5.8	220	16 dirs x 5 EV	day, overcast	0..6	#8D969E	#6A757F	#6C757C	#1F2109	#9FA8AE	#7D8892	#7F8890	9.3	8.2	1.73	1.0	-0.23	0.09	0.39	0.88	blue<0.35	#8A9292	#5D7794				515D54C7-0006-2.jpg	
39	1797606440_1505	2026-12-18 15:04:45	15:05:47	62	0	5.7	220	16 dirs x 5 EV	day, broken	0..6	#8797A4	#727B8B	#787D86	#1F230A	#94A2AD	#808897	#858A92	9.1	8.2	1.53	1.04	-0.22	0.14	0.47	0.79	blue<0.35	#8C9697	#617A9A				70AF8FFA-0007-2.jpg	
40	1797607737_1507	2026-12-18 15:07:27	15:07:57	30	0	5.5	221	16 dirs x 5 EV	day, broken	0..6	#8697A7	#717D87	#6A777A	#171D0A	#8A99A5	#76828B	#707C7E	8.8	7.7	1.51	0.88	-0.16	0.22	0.61	0.61	blue<0.35	#939897	#5A789D				EF4EAFE8-0000-2.jpg	
41	1797606649_1509	2026-12-18 15:09:21	15:09:51	30	0	5.3	221	16 dirs x 5 EV	day, broken	0..6	#8397AC	#6C7E8E	#707E8C	#121C09	#8799AA	#718291	#76828F	8.6	7.8	1.5	1.01	-0.09	0.34	0.68	0.5	blue<0.35	#8E9696	#5D7FA5				00016428-0002-2.jpg	
42	1797606723_1511	2026-12-18 15:10:11	15:10:53	42	0	5.2	221	16 dirs x 5 EV	day, broken	0..6	#7E98B0	#6F8297	#6B8193	#111909	#7E95A8	#718293	#6C8191	8.6	7.8	1.38	0.96	-0.09	0.39	0.7	0.47	blue<0.35	#959C9E	#5C7FA8				41DEF69C-0004-2.jpg	
43	1797606762_1512	2026-12-18 15:11:16	15:12:02	46	0	5.1	222	16 dirs x 5 EV	day, broken	0..6	#7C98B5	#68859C	#6F8799	#131C0C	#768EA4	#657E91	#6B808F	8.5	7.8	1.35	1.04	-0.09	0.44	0.72	0.42	blue<0.35	#969C9D	#5D85B1				20DC2BE1-0005-2.jpg	
44	1797606855_1513	2026-12-18 15:12:27	15:13:27	60	0	4.9	222	16 dirs x 5 EV	day, broken	0..6	#7699B8	#6D84A2	#69829D	#151F0D	#6E8BA3	#667A92	#62788E	8.5	7.8	1.34	0.96	-0.09	0.48	0.73	0.39	blue<0.35	#9DA6A6	#5985B4				6DE357E5-0006-2.jpg	
45	1797607733_1514	2026-12-18 15:13:56	15:14:42	46	0	4.8	222	16 dirs x 5 EV	day, broken	0..6	#7599B7	#6B88A1	#688399	#131D0C	#6C8AA1	#637B90	#60788A	8.5	7.7	1.29	0.93	-0.12	0.45	0.73	0.42	blue<0.35	#A1A5A7	#5784B3				3BA07EC7-0006-2.jpg	
46	1797607735_1516	2026-12-18 15:15:33	15:16:11	38	0	4.6	223	16 dirs x 5 EV	day, broken	0..6	#7299BB	#5E7897	#527390	#101B0B	#6A8BA4	#596F89	#4E6A84	8.5	7.6	1.67	0.89	-0.08	0.51	0.73	0.4	blue<0.35	#969D9C	#5582B2				7E746249-0001-2.jpg	
47	1797608112_1535	2026-12-18 15:33:37	15:34:18	41	0	2.8	226	16 dirs x 5 EV	dusk, clear	0..6	#5C99D6	#4C84B3	#4F86C1	#102318	#315475	#284862	#29496A	7.4	6.3	1.4	1.05	0.47	0.73	0.8	0.05	blue<0.35	#809DA1	#5591CE				CDE219DB-0002-3.jpg	
48	1797608375_1536	2026-12-18 15:35:32	15:36:24	52	0	2.5	227	16 dirs x 5 EV	dusk, clear	0..6	#5E99D4	#467AA4	#487AA1	#13251A	#315373	#234259	#254258	7.2	6.2	1.66	0.99	0.41	0.71	0.79	0.09	blue<0.35	#375948	#578FCB				659FB684-0005-2.jpg	
49	1797610394_1556	2026-12-18 15:56:24	15:57:08	44	0	0.4	231	16 dirs x 5 EV	dusk, clear	0..6	#5E98D9	#4B7DAB	#5281AF	#142216	#1E354E	#162A3C	#192B3E	6.0	5.0	1.58	1.08	0.32	0.7	0.8	0.12	blue<0.35	#C4D1E7	#568CC6				2ED5F856-0000-3.jpg	
```
