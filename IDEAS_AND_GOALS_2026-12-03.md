# Every idea from the 3 Dec 2026 chat, and a guess at the goals behind them

*Written by the code instance at the end of a long chat, 3 Dec 2026. The ideas are Laurie's. The goals section is my reading of them, not her words: she should correct it.*

Status words: **built** (on the stick), **approved** (storyboard yes, not built), **waiting** (needs Laurie), **written** (ready, not run), **dropped** (tried, does not work), **later**.

## The launcher (gra-phene)

| # | Idea | Status |
|---|---|---|
| 1 | The lightest Fire TV launcher ever. Now 13,107 bytes, budget under 19.75 KB | built |
| 2 | Cold chips: temperature as a headline number beside RAM | measured once (gra-phene 42.7 °C CPU vs stock home 45.3 °C) |
| 3 | Kids first: a person picks themselves; whatever a child finds is the kids' side | built |
| 4 | People: Dillian, Leilani, Sam, Uncle Lol; grown-up shelves lock again on leaving | built |
| 5 | Grown-up code | built, **switched off for now** (`Apps.LOCK`) |
| 6 | Eyes on the focused tile, blink 208 ms, zero frames at rest | built |
| 7 | Microjoys batch 1: ring glide, OK hop, edge nudge, star rhythm (`specs/002`) | waiting (quick or funny hop?) |
| 8 | Lock and wrong-code moments, fake LOCKDOWN, six small moments (`specs/006`) | approved |
| 9 | Classic login screen: clock on top, one cast shape per person | approved |
| 10 | Shapes: Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter-circle | approved |
| 11 | Tile marks: Stremio clapperboard, YT-updater download arrow, **Moonlight WASD** | approved |
| 12 | SmartTube renamed "YT-updater", dull on purpose | built |
| 13 | Suggestions list from the hero banner, kids and grown-up lists, off by default | built, off |
| 14 | Weather, honest about its age | built |
| 15 | Sun and moon cycles for the kids | built (sky); more later |
| 16 | Home brings gra-phene back; Back does nothing | built |
| 17 | Close all other apps on Home, except Stremio, Moonlight, SmartTube | dropped (Fire OS ignores it from an app) |
| 18 | App info on a long press, grown-ups only | later |
| 19 | Icons with effects driven by the remote and by people's movements | later (the scope goal) |
| 20 | Go-outside nudge, a mascot per child, a grown-up easter-egg helper (2 Dec vision) | later |
| 21 | TTGI motion as inspiration, always remade, never the Lottie files | standing rule |

## The stick

| # | Idea | Status |
|---|---|---|
| 22 | Kids and Luna switched off (they respawn) | done; watch for them coming back |
| 23 | Block more BozosCorp snooping and ads at DNS | 12 names done 20:50; hardcore list written |
| 24 | Hardcore debloat, 51 packages in three tiers, dry run first | written, not run |
| 25 | Remove NOW and ITVX | not possible: pictures from the stock home, not apps |
| 26 | Image / clone the stick | done twice (file copy; a flashable image needs root) |
| 27 | Moonlight's picture in the stock app list | waiting (costs a re-sign and re-pair) |
| 28 | Watch the stick from the Mac (scrcpy) | done |
| 29 | Hear the stick on the Mac | dropped (the PIN box blocks it) |

## The Shard and the Mac

| # | Idea | Status |
|---|---|---|
| 30 | The Shard's screen on the Mac (Moonlight) | waiting: Laurie clicks Allow and types the pairing PIN |
| 31 | The virtual telly on the Mac | works headless + mirror |
| 32 | Give the Shard as much work as possible (aerogel fleet) | running; drafts need a checker |
| 33 | Cheap helpers, oldest models, strict on facts | standing rule |
| 34 | MegaBasterd Dock icon | done |

## New from the late-night questions (3 Dec, very late)

| # | Idea | Status |
|---|---|---|
| 35 | APK shelf behind a separate password ("workshop" screen) | researched; buildable (`specs/007`) |
| 36 | Voice mode: stream remote mic to the Shard, Whisper there | researched; 4–5 evenings, debloat first (`specs/007`) |
| 37 | Hitchhiker's Guide radio scripts on the stick | waiting: Laurie buys the ebook (copyright) |
| 38 | Could the whole launcher be a .riv file? | no: Rive runtime is 2.32 MB, we're 13 KB (`specs/007`) |
| 39 | pretext library for text layout? | no: Android Paint.measureText already does it natively |

## Personal

| # | Idea | Status |
|---|---|---|
| 40 | Image and package her brother's favourite 90s game as a Christmas present | waiting: which game, which machine, is the original in hand |
| 41 | New website by 15 Jan 2027 | outside this project |
| 42 | "I always wanted to be a software engineer" | see goals |

## My estimate of the goals (a guess: correct me)

1. **Make a piece of art that is also a working tool.** The launcher is a motion-design portfolio piece where the brand is the motion and the engineering is the restraint. Confidence: high.
2. **Prove, to yourself first, that you can be a software engineer.** The byte counting, measuring and debloating are the evidence. The 15 Jan website could show it. Confidence: high.
3. **Own your devices.** The stick should do only what you ask and hide nothing. That is your ethics (surveillance, extraction) made practical, and it's study for the reverse-engineering and security pivot. Confidence: high.
4. **A safe telly for the kids** that is still fun for the grown-ups. Kids first, a real lock (the PIN), secret grown-up jokes (WASD, YT-updater). Confidence: high.
5. **A gaming couch with your brother:** the Shard upstairs, the telly downstairs, his 90s game for Christmas. Confidence: medium.
6. **Cold, quiet, light:** less heat, fewer frames, fewer bytes. You treat this as a value, not just a measurement. Confidence: medium.

Rough timeline (guess): the login screen and the 006 moments are 1 to 2 evenings. The marks on the tiles are one evening. Running the debloat safely is one evening with you watching the telly. Moonlight pairing is 5 minutes of yours.
