# The Consoles screen as a video shop shelf

*From the design chat, 14 Dec 2026. Answers `2026-12-14-video-shop-brief.md`, and the line in the panel-signs brief: "bring back in the awesome retro console stuff". For the Consoles screen (the one in `v21-consoles-screen.png`). Laurie has seen the stickers; she has not yet seen this screen. Wait for her yes before building.*

## Pictures

| File | What it shows |
|---|---|
| `2026-12-14-consoles-shelf-as-it-is-now.png` | The screen in its true state today: eight machines, none set up, Arcade chosen |
| `2026-12-14-consoles-shelf-with-games.png` | An illustration with made-up game counts, 16-bit chosen, one staff pick |
| `2026-12-14-consoles-shelf-sofa-size.png` | The first picture at 640 px wide |

## The idea

Two shelf boards. Each machine is a case standing face-out on a board, with Laurie's pixel-art icon stuck on it as a sticker. Games you own stand beside their machine as spines. A bare stretch of board means no games: nothing pretends.

## Answers to the brief's three questions

**What does a case or a spine look like in flat, rigid shapes?**
- Case: one round-cornered rectangle, a darker strip down its left edge (the spine side), a band of the era's colour across the top. The sticker sits on the front and may overhang the edges.
- Spine: a thin upright rectangle with the era's colour as a small band near the top and a pale stripe where a title would be. Three widths, ten heights, so a row looks like stock and not a chart.

**Do staff picks have a hand?**
- Yes, but not handwriting (one typeface only). The hand is a cream card, tilted 4 degrees, clipped under the board, signed with the picker's own shape and eyes. It says whose pick it is.

**What is the one motion of walking along a shelf?**
- The chosen case comes forward: up 14 px, 1.05 times bigger, stickers straighten, 260 ms. The case you left drops back in the same time. Nothing else moves. Its name takes the pale pill.
- Moving past the end of a board: the whole board slides one place, rigid, 417 ms.

## Numbers (1920 x 1080)

| Thing | Value |
|---|---|
| Field | `#0A0620` |
| Title | "Consoles", bold 64 px, `#F1EEFA`, baseline y 112, x 96 |
| Line under it | 30 px, `#B4AFCF`, baseline y 164 |
| Boards | top edges at y 516 and y 924; x 64 to 1856; 12 px `#3B3466` with 6 px `#231E45` under |
| Case | 200 x 280, corner 10, body `#352D69`, left strip 26 px `#231D4B`, top band 14 px in the era's colour |
| Case places | left edge x = 114 + 432 x column (0 to 3); stands on its board |
| Stickers | pixel size 5 or 6 for the front one, 4 for one behind; white edge 2 pixels `#F8FAFC`; black outline drawn as navy `#0F173E`; tilt 4 to 9 degrees at rest |
| Name | bold 34 px `#F1EEFA`, baseline 56 px under the board's top edge |
| State line | 26 px `#B4AFCF`, 36 px under the name |
| Chosen | 6 px ring in the person's colour, 8 px outside the case, corner 16; name in a pale pill (the person's pale colour, navy text) |
| Spines | start 14 px right of the case; widths 18 to 24, 3 px apart; heights 198 to 242; colours `#3A3370`, `#4A3F86`, `#2F2A5E`, `#5A4FA0`, `#463C7E` |
| Staff pick card | 178 x 60, `#F3E9D2`, corner 4, tilt -4 degrees, text bold 26 px navy |

**Era colours** (taken from the build): Arcade `#FF5AC8`, 8-bit `#C9A45A`, 16-bit `#2F8FD0`, Handheld `#4FB89A`, 32-bit `#7A68D8`, 64-bit `#C0604F`, PC classics `#A9A0E0`, The Shard `#9AA3C7`.

**Which icons** (from `couch-liber8-kit-2026-12-13/assets/RetroIcons/`, back one first):

| Machine | Stickers |
|---|---|
| Arcade | MAME |
| 8-bit | SMS, NES |
| 16-bit | MD_GEN, SNES |
| Handheld | GBA, GBC in the colour of whoever is using the telly |
| 32-bit | SAT_2, PS1 |
| 64-bit | N64 |
| PC classics | `2026-12-14-pixel-PC.png` (mine) |
| The Shard | `2026-12-14-pixel-SHARD.png` (mine, after the build's splinter she liked) |

The four Game Boy colourways are `2026-12-14-pixel-GBC_gold.png`, `_orange`, `_lime`, `_blue`: the purple body moved to each person's colour, nothing else changed.

## States

- **Set up, has games:** spines beside the case; the state line says how many.
- **Not set up:** the case stands alone on bare board; the state line says so in words, as now.
- **Chosen:** as above.
- **Playing now:** not designed yet.

## What a small test found

One small-model viewer ("Moss"), told nothing:
- Named all eight machines correctly at 640 px wide, and found the chosen one.
- Guessed "console menu" first and "shop shelf" third.
- Read the first, thinner spines as a bar chart, and a card that said only "pick" as a button hint. Both changed since; not re-tested.

## What is a guess

- That the pixel pack may be used. There is no licence in the zip. Fine for a private stick; Laurie to confirm where it came from.
- My two pixel drawings (PC, Shard). They are the weakest things on the screen.
- That stickers read as "bring back the retro stuff" and not as a second style fighting the flat signs on the home screen.
- Size. The brief said to forget it for this round. Each icon is 32 x 32 in at most 16 flat colours, so about 150 to 350 bytes each if packed as runs (my estimate).
