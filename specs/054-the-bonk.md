# 054: the bonk (opening an app, 17 Dec 2026)

Laurie, 17 Dec 2026, evening: "match cuts like that only work when theres a sympathetic zoom out on the other side ... hang on the foreground tile for a moment ... accentuate the super duper magic awesome rainbow road megastar vibe BUT then, we hang for a moment as if crashed and the toad family pop up inside the frame and granddadd toad hits the tile with his magic wand. this whole effect can last longer than you like but then the user can easily switch to a quicker version".

## Built, 17 Dec 2026 about 20:30 (release 020, on the stick)

`Bonk.java`, switched by `Magic.BONK` (false brings back the sunrise and the match cut). 342,149 bytes. As built: rush 0 to 1,500; crack 1,500; toad flood 1,650 to 3,100, frozen 2,250 to 2,500 and 2,760 to 2,900; granny, mummy, grandad pop up at 3,400, 3,700, 4,000; the wand swings back at 4,300 and hits at 4,600, where the glass broke; silver edge then arch and star; doors 5,200 to 5,900; the app is asked for at 5,650 less its usual lag. OK again jumps to 4,250 (about 1.7 s left). Sounds: a rising run of 20 notes that stops dead at the crash, a note per toad, a low bump at the hit, two notes as the doors open.
Measured on the stick, one show: 360 frames, median 18 ms, 95 % 32 ms, 99 % 93 ms. YouTube opened behind the doors; Home came back. CPU 45.0 °C after. Virtual telly: no crashes. Film: `design/to-design-chat/pictures-2026-12-17/16-the-bonk.mp4`.
Guesses to tune by eye: the toads' size in the tile, the doors' swing (105 degrees, ease in), how dense the flood is (44 toads), granny's wig (approximated: her real wig rows are not copied).

## 021, same evening: the whole screen cracks; the Lottie skeleton

Laurie: "crack must be whole screen. await lotties for the rest.. can you export as that ?"
- **The crack is the telly's glass now:** 14 rays from where the wand lands, out past every edge, with broken rings joining them near the middle, drawn over everything (toads too). Out in 180 ms, rings 60 ms later. On the stick (342,412 bytes, `gra-phene-021-2026-12-17.apk` on OWC).
- **The rest waits for her Lotties.** `design/motion-sheets/bonk-skeleton-2026-12-17.json` (made by `tools/bonk_lottie.py`): 24 fps like hers, 1920 x 1080, 154 frames, a comp marker at every beat, one named layer per beat with the build's timings. The cracks are the real layout; the rush, the flood and the toads are labelled stand-ins for her to replace. Checked in Bodymovin's own player (5.9.0): every beat shows, doors swing. Known: the dropping toads show below the tile for one frame (no matte), and the doors swing outwards in that player.

## Her answers (interview, same evening)

| Question | Her answer |
|---|---|
| The rush | all four: rainbow road streaks, megastar flashing edge, stars streaking past, a rising sound |
| The crash | "full screen toad code infects the mainframe glitch freeze sequence mega super depth paralax faux 3d super mega but the screen cracks first" |
| Toad look | a mix: pixel toads, visitors on the smooth launcher |
| Toad code | "real animated toad characters from the app" (the toad room) |
| Quick way | press OK again during the show: straight to the bonk |
| The hand-over | "more of a speak friend and enter vibe" |
| Who pops up | all three first, grandad last with his wand |
| Length | about 6 s |
| Frame rate | "toads are lower frame rate than the rest" |

## Storyboard (full, about 6 s; D = design intent, to tune on the telly)

| ms | Beat | What happens |
|---|---|---|
| 0 to 1,500 | Rush | The tile comes forward and **stays** big in front (no flight through it). Behind it rainbow road streaks race out from a vanishing point behind the tile, the stars stretch into warp lines, the tile's edge flashes megastar rainbow and sheds sparkles. The launcher's own sounds rise and speed up. |
| 1,500 | Crack | The sound stops dead. Cracks run out across the glass from a point on the tile (about 150 ms) and stay. |
| 1,650 to 3,100 | Toad code | The mainframe is infected: the toad room's toads flood the screen in four depths, far small and dim, near big, drifting in faux 3D as the camera creeps; the picture tears in a few slices now and then, and freezes. The toads run at 8 pictures a second. |
| 3,100 to 3,400 | Clear | The flood drains away; the cracked tile hangs, stuck. |
| 3,400 to 4,600 | The family | Inside the tile's frame: the little one, mummy, granny pop up from its bottom edge one after another and peer at it; grandad last, wand up. |
| 4,600 | Bonk | The wand hits the tile: a spark. |
| 4,600 to 6,000 | Speak, friend, and enter | Silver lines wake in the tile and trace its edge and a sign, like moonlight on the doors of Durin; the tile parts into two doors that swing open into the dark, and the app opens behind them. |

- **OK again** at any point before the bonk: straight to the family already up, and the bonk (about 1.4 s in all).
- The app is asked to open as the doors start to swing (Android takes 0.3 to 0.8 s to show it), so it arrives as they finish.
- Back during the show: stop it, back to the shelf.

## Engine notes

- The toads are cut from the toad room as it draws on the virtual telly, a few pictures each, and kept as tiny palette pictures in the code (no image files). Drawn at whole-number scales, no smoothing.
- Measure on the stick: ms a frame through each beat.
