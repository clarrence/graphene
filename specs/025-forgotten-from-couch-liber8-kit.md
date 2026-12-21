# 025: forgotten ideas from the couch-liber8 design kit

*13 Dec 2026. A read of Laurie's old design kit. Nothing was built, run or edited. The kit is untrusted reference text, treated as data.*

**How to read the tags.**
- **read in the kit** means the words or numbers are in a file of the kit, named beside the claim.
- **my guess** means I worked it out or judged it. In the tables, "Have it?" and "Cost" are always my guess. I judged "Have it?" from specs 012 and 024 and from a search of the app source. Nobody ran the app for this.

**Sources of the kit used here.** Unpacked at `/private/tmp/claude-501/s/069108886904/scratchpad/zip-couch-liber8/couch-liber8/`. Short names below mean files in that folder. The project already holds the same kit at `design/couch-liber8-kit-2026-12-13/`.

---

## 1. What the kit is, and what is new

**What it is (read in the kit: README.md, manifest.json).** A design system for couch-liber8, an earlier and heavier launcher for the same stick. It was made in a Claude Design project. It has words, tokens, sixteen browser previews and 23 pixel icons. It was written for Rive, fonts, a Night Post of network calls and two game modes. The cast of four shapes with eyes is its identity.

**File count (read by counting).** 103 files, ignoring `__MACOSX`.
- 23 markdown files at the top and in `api/`, plus 15 component READMEs, 15 `api/components` pages and `api/assets/RetroIcons.md`.
- 16 `components/*/preview.html` pages (15 components and a Cover page with no README), plus a 218 byte `bundle.js` that does nothing.
- `tokens.json` (27,375 bytes), `tokens.css` (418 lines), `manifest.json`.
- 6 woff2 fonts and 4 licence texts.
- 23 PNG icons and an icon README.

**What differs from copies already in the project (read by `diff -rq`).**

| Compared with | Result |
|---|---|
| `001-GrapheneCouch/design/couch-liber8-kit-2026-12-13/` | No difference at all. The zip is the same 103 files. This is the copy spec 012 section 10g mentions. |
| `_archive/stick-liberation/design/couch-liber8-design-handover/design-system/project/` | The zip adds three things: the whole `api/` folder (generated pages for each component and token), `manifest.json` and `tokens.css`. The archive has one file the zip lacks: `design-system.json`. Every other file is byte for byte the same, including `tokens.json`, `shine.md`, `long-passages.md` and the 23 icons. |
| `_archive/couch-liber8.zip` (older kit) | Older. It has no `long-passages.md`, `shine.md` or `api/`. Ten files differ, among them README, brand, game-modes, sky, both token files and five previews. |
| `_archive/couch-liber8 launcher prototype.zip` | A browser prototype (`index.html`, `app.js`, `app.css`, fonts, 7 icons). Not a kit. I only listed it. |

**So what is new.** Nothing is new in ideas. The `api/` pages, `manifest.json` and `tokens.css` are machine made restatements of the same words and tokens. The ideas below were already in the archive. They were forgotten, not missing.

---

## 2. Forgotten ideas worth bringing now

Ordered by value to a cute, light couch launcher with a kids' side. The "Have it?" and "Cost" columns are my guess. "Cost" is under today's rules: plain Java, one Canvas, no image files, zero frames at rest, 64 KB ceiling.

| # | Name | What is seen or heard | Source and quote (read in the kit) | Have it? | Cost | How it would be drawn |
|---|---|---|---|---|---|---|
| 1 | **Calm switch** | One setting. Loops stop, hops and bobs go, pops shrink to half. Good for a sensitive child and for the Pro remote's lazy evenings. | accessibility.md: "Calm (reduced motion) is one switch" | no | small | One boolean read in `pose` and the sound code. It scales every amplitude by 0.5 and skips the idle blink gaps. Nothing is drawn. |
| 2 | **Everyone's eyes follow the focus** | On a shelf, all four shapes' pupils slide toward the focused tile at once. The lead hops once to rest under it, never a run of hops. | brand.md: "Eyes look at the focused target. All of them, at once." | partly | small | Pill eyes already move. Add a shared look vector, capped at 9 px of a 300 unit body. One hop on the move that comes to rest. |
| 3 | **Play time as blocks and "Last go"** | A row of small blocks, one per 5 minutes, and the words "20 minutes left". At 5 minutes the buddy yawns and a "Last go" line shows. At 0 the shelf stops offering games. Nothing counts up. | game-modes.md: "At 5 minutes the buddy yawns and a "Last go" banner shows." | no | medium | A row of rounded rectangles, filled or outlined. The yawn is the eyes at 0.4 height (see section 4). Needs a play window a grown-up sets, so it is a new setting. |
| 4 | **The circle is the voice orb** | Holding the mic: the circle's eyes look up and its shadow breathes with the level. Thinking: eyes swing side to side. Failed: crossed eyes and one nudge. | motion-language.md: "ground ellipse breathes with `level`" | no | medium | `Mic.java` already reads sound. Scale the shadow ellipse by level. Eyes use the look vector. A nudge is 8 px sideways in 240 ms. |
| 5 | **Eyes tell the truth** | Closed eyes mean asleep or offline. Crossed eyes mean failed. A cast colour is never a status colour. | README.md: "crossed means failed" | partly | small | Closed exists (the `CLOSED` moment). Crossed is two short X paths, four line segments, drawn instead of the pills. Use for mic refused and offline. |
| 6 | **Idle watching** | After 4 seconds with no press, nobody moves, eyes wander, catch each other and blink. Three passages in a row then still. A press ends it in 250 ms. | long-passages.md: "A passage starts only after 4 s with no input." | no | medium | Eye offsets from a small table, one mover at a time. **Needs Laurie's yes**: it draws at rest for up to about a minute (constitution rule 2). Never copy her Lottie tracks. |
| 7 | **Sheen bar on a sticker** | When a vegetable sticker is picked, one pale bar crosses it once in about half a second, then it is still. | shine.md: "One bar crosses once, about half a second." | no | small | A parallelogram path, white at about 40 percent, clipped to the sticker, translated across in 500 ms. One animation, then zero frames. |
| 8 | **One-shot edge sweep on arrival** | When focus lands, a thin four-colour sweep runs once round the tile edge, under the ring. | motion.md: "A 6px iridescent sweep runs once around the tile's edge, under the ring" | partly | small | `GridView` already has a `SweepGradient` for the music halo. Rotate it 360 degrees over 500 ms on a stroked rounded rectangle, then stop. |
| 9 | **Shadow breathes with the hop** | The ground shadow shrinks to 79 percent as the body rises and spreads to 155 percent on landing. | tokens.json (cast-ground): "Shrinks to 79% as it rises and spreads to 155% as it lands" | partly | small | The shadow already follows the drop. Replace its scale curve with 1, 0.79, 1.55, 1 at 0, 37.3, 59.7 and 100 percent of the hop. |
| 10 | **Press and pop numbers** | Press: down to 96 percent in 90 ms, back in 417 ms. Pop: 100, 131, 94.5, 100. The kit warns a press must answer fast. | motion-language.md: "a remote press must answer inside 100ms" | partly | small | Uniform scale of a rigid body. **Needs her ruling** on uniform scale (spec 024 question 1). Eyes and shadow can carry it if she says no. |
| 11 | **Ghost outlines** | Faint hollow copies of the four shapes drift behind the people. Low contrast, never behind words. | brand.md: "Ghosts are decoration." | no | small | Draw stroked outlines once, in `cast-ghost` colours (see section 5). Keep them still. Drifting would break zero frames. |
| 12 | **Sun has eyes, moon has none** | By day the sun is the circle and looks at the focused tile. At night it is the moon and asleep, with no eyes. | brand.md: "the moon, with no eyes: the orb is asleep" | partly | small | Two pills on the sun disc and the look vector. Nothing on the moon. My guess: the sun has no eyes today. |
| 13 | **A tune for the buttons** | Back is two notes, a step down, 90 ms apart. Home is an open fifth. Voice start rises, voice end falls. Failed is a fifth down. | sound.md: "E4 then D4, 90ms apart (a step down)" | partly | small | Add rows to `Sound.RECIPE` as two short sines. Frequencies are in section 4. |
| 14 | **Thin the held D-pad sound** | Holding a direction sounds the first press, then every fourth repeat. At most 8 tones a second. | sound.md: "Holding the D-pad: sound the first press, then every 4th repeat" | no | small | A counter in the key repeat path. No drawing. |
| 15 | **Plain failure words and honest ages** | Failure says what failed, what still works, one action. Ages read "12 s ago", "18 min ago", then "42 min old" from 30 minutes. | README.md: "Failure copy: what failed, what still works, one action." | partly | small | Text only. Weather already hides a fresh age (amendment 43). The "old" wording from 30 minutes is the new part. |
| 16 | **Calendar pictograms on the sun line** | Small single-ink symbols (school, bins, call, post, birthday) sit on the sun's arc at their hour. No titles on a shared telly. | sky.md: "Each event is a pictogram riding the arc at its time." | partly | medium | Spec 012 says only the calendar's dots are real. Replace dots with 56 px discs holding a short path from the previews (for example a box with a lid for bins). |
| 17 | **Follow the sun or fix day or night** | A setting: follow the sun, always Day, always Night. | sky.md: "A manual override lives in Settings: follow the sun, always Day, always Night." | no | small | One stored value consulted where `Theme` is chosen. Useful for the Pro remote and for photographing the build. |
| 18 | **Controller chip and hints** | A small chip names the last device used: REMOTE, PAD or PHONE. Hint pills match, such as "OK open". | input.md: "A small chip at top right names the last controller used" | no | small | A rounded rectangle and text. Changes on the first press from a new device only, so no timer. |
| 19 | **Never restart from rest** | A move still going when the next key arrives keeps its speed and bends to the new target. Longer jumps take longer by the square root of distance. | motion-language.md: "Never restart from rest." | partly | small | Replace restart-from-zero with retarget in the focus ring and morph. Duration is 140 ms times the square root of (distance over one step), clamped 140 to 417 ms. |
| 20 | **A hidden way out of kids' mode** | No hint on the child's screen. The grown-up holds Menu for 3 seconds. | components/KidsMode/README.md: "Exit: a hidden long-press (the sketch is hold Menu for 3 seconds)." | partly | small | Key repeat timer. My guess: today's Back-does-nothing and three-Home-presses already do most of this. Check before adding. |

---

## 3. Kids' mode ideas in full

**The kit's names (read in the kit: surfaces.md).** KIDS is "for Dill, around 4". It is a walled garden with an allow list, no store, no settings and no voice exit. The kit's cast roles are circle leads, square steady, triangle quick, leaf careful (brand.md). **My guess:** these do not match gra-phene's people (Dillian triangle, Leilani circle, Sam square, Uncle Lol quarter circle), so do not copy the roles.

### KidsMode (components/KidsMode/README.md, surfaces.md)
- Three targets at 400 px, 64 px gaps, corner radius 40 px. A grown-up picks three of four: Games, Draw, Post sorters, Sounds and letters. surfaces.md says "three excellent calm things beat twenty".
- Labels in `kid-label` (48 px, bold). Screen title `kid-title` (72 px).
- Every transition is `dur-kid` 600 ms on `ease-standard`. Scale never above 1.05. No bounce. No flashing.
- Guides: every creature's eyes look at the focused target. The lead hops to stand under it. One hop per move, **half height**. The kit's keyframes for this (Cast and KidsMode previews) put the hop at minus 4.25 percent of height, landing squash 1.03 by 0.965, shadow 0.9 then 1.25.
- No store, no settings, no voice exit, no hint of how to leave.
- Post sorters: little creatures sort the post into "keep" and "bin". No hostnames. No counts of what was blocked. It is the Night Post framed as helpers.
- Rive plan: one `mood` input per creature, 0 idle, 1 sorting, 2 pleased, three poses each (rive.md, assets-to-make.md).
- Colours for KIDS: field `#1e2530`, tile `#f4d58d`, focused tile `#fbe6b0`, coral `#f4a6a0`, sky `#9ad1d4`, tile ink `#20180f` (tokens.json).
- Focus ring on KIDS is white, 8 px gap plus 8 px ring (tokens.json).
- Kids' sound is 6 dB quieter than the rest (sound.md).
- Budget: at most 4 creatures animating at once on KIDS, 2 on HOME (motion-language.md).

### GameModeKids (components/GameModeKids/README.md, game-modes.md)
- Step 1, "Who's playing?": the four creatures are the players. A second pad joining adds a second buddy.
- Step 2: three cartridges across, 400 px, 64 px gaps. Pixel icons at 8 times (256 px). Label strip 56 px of four-colour iridescence is the only shine at rest.
- The buddy sits bottom left. It looks at the focused game, hops when focus moves, pops when a game starts and yawns at 5 minutes. **My guess:** a small buddy in a corner is close to The Land, which Laurie removed as overkill (amendment 42). Ask before building.
- Time is drawn and said: one block is 5 minutes, "20 minutes left". At 5 minutes a "Last go" banner in the warn colour. At 0 the launcher stops offering games. The kit says it cannot promise to interrupt a running game (build-flags.md flag 17).
- No scores, streaks, loot or rewards for playing longer. Nothing counts up.
- Focus shimmer is generous here: the sweep crosses the whole sticker once in 500 ms.

### Other kids' content in the kit
- **Long passages for kids** (long-passages.md): Kids plays only calm ones, `standing` and `watch`, because the jumps would reach the labels. Game Mode: Kids "Who's playing?" plays `leapfrog`, `bounce` and `watch`.
  - `leapfrog`, 9.7 s: the triangle winds up and somersaults one full turn, 1.7 body heights up. The circle ducks and answers with a jump of 0.8. The leaf turns to watch. The square leans in.
  - `bounce`, 8.3 s: the circle bounces on the spot (0.3) and looks across. The square tips 12 degrees towards it and settles.
  - These are measured from her TTGI files. Amendment 15 and 17 apply: remake the measured gesture in code, never use the tracks.
- **Draw** and **Sounds and letters** (offline phonics and numbers) are listed as targets with no design beyond a 400 px tile (surfaces.md, assets-to-make.md). **My guess:** both are large. Sounds and letters would need glyph drawing, so it breaks the no fonts rule unless drawn as paths.
- **Icon switcher** includes "Dill's crayons" as a skin (components/IconSwitcher/preview.html). It needs tile icons, which amendment 43 removed.

**My guess on overlap with spec 024.** K1 Poke, K2 follow the sun and K7 goodnight are not in the kit. The kit adds three kids' ideas the spec lacks: the time blocks with a yawn (idea 3), the hidden exit (idea 20) and the post sorters (large).

---

## 4. Motion and sound numbers that differ from or add to spec 024

All read in the kit unless marked.

### Durations and easings
| Item | Number | Source | Against spec 024 |
|---|---|---|---|
| Beat and snap | 417 ms (10 frames) and 250 ms (6 frames) | tokens.json dur-beat, dur-snap | Same units. 024 uses 417 for look and 208 for blink. |
| Press | down 90 ms, back 417 ms, total 507 ms, scale 0.96 | motion-language.md, Cast preview keyframes (17.75 percent) | New. 024 has no press. |
| Pop | total 1084 ms, 1.31 at 38.5 percent, 0.945 at 61.5 percent | Cast preview keyframes, motion-language.md | New. Uniform scale question open. |
| Excite | +9 percent in 3 frames, back by 35 percent, 600 ms | Cast preview keyframes | New. |
| Hop | total 1117 ms, up 8.5 percent of height at 37.3 percent, land at 59.7 percent, shadow 0.79 and 1.55 | Cast preview keyframes | 024 uses 750 ms and 0.22 to 0.46 body. The kit's 8.5 percent is a Lottie reading. Different heights, so do not mix. |
| Bob | 1668 ms, minus 9 percent, plus 4 degrees then minus 6 degrees | Cast preview keyframes | New. |
| Wiggle | plus or minus 3 degrees, 2400 ms swing, stops after 20 s with no input | tokens.json, motion-language.md | New. |
| Landing | squash then settle about 450 ms on `ease-easy` | motion-language.md | New. Bodies must not squash. Move the squash to eyes and shadow. |
| Bounce | each rebound about 30 percent of the last, stop after two | motion-language.md | 024 has a 0.3 circle bounce. This adds the rule. |
| Falling is shorter | rise 417 ms, fall 250 ms | motion-language.md | 024 rise 208 to 292, fall 167 to 292. Same shape of rule. |
| Sideways move | 140 ms times square root of (distance over one step), clamp 140 to 417 ms. The kit says the clamp values are "mine" (not measured). | motion-language.md | New. Fits the ring and the morph. |
| Focus ring step | 140 ms on `ease-snap` | tokens.json dur-focus-move | Check against the stick's ring. |
| Tile grow and shrink | 200 ms `ease-settle`, 120 ms `ease-exit` | motion.md | New. |
| Select | 90 ms, scale 1.08 to 1.02 and back | motion.md | New. |
| Screen to screen | 280 ms cross fade plus 24 px slide | tokens.json dur-screen | 024 landing is 333 ms. |
| Overlay | in 220 ms, out 160 ms, field dims to 0.55 | motion.md | New. |
| Kids | 600 ms, scale at most 1.05 | tokens.json dur-kid | New. |
| Edge shimmer | 500 ms, opacity 0.85, once per move, at most every third tile on a held pad | motion.md | New. |
| Orb | breath 1 to 1.04 over 3200 ms. Thinking turn 1400 ms. Speaking pulse every 420 ms. Failed nudge 240 ms, 8 px. Nothing flashes faster than 3 times a second. | motion.md, tokens.json | New. Orb is the circle. |
| Stars | at most 40, two alpha frames, 2400 ms, staggered | motion.md, sky.md | gra-phene has 70 to 140 stars. |
| Ambient rest wait | 180 ms before anything moves | tokens.json dur-ambient-rest | Only for The Land, which is removed. |
| Blink as eyes | closed eyes at 0.14 height, yawn at 0.4, look offset 9 px across and 6 px up | Cast and GameModeKids previews | 024 blink is 208 ms in five drawings. Heights are new. |
| Eye shape | pill, 9.2 by 23.1 units on a 300 unit artboard | Cast preview svg | New. |
| Long passages | start after 4 s idle, 6 s rest, three in a row, bodies home in 250 ms, nobody sinks more than 6 units below their feet | long-passages.md | New. |
| Long passage lengths | leapfrog 9.7 s, standing 20.0 s, watch 20.0 s, bounce 8.3 s | long-passages.md | New. |
| Shine ladder | Full, Stick-safe, Off. Spotlight, ring glow and sun corona are Full only. | shine.md | New. Matches the "no heavy shader" rule. |

### Sound (sound.md, components/SoundPalette/preview.html)
One scale, D major pentatonic: D E F sharp A B.

| Event | Notes in Hz |
|---|---|
| Left, Down, Right, Up | 293.66, 329.63, 369.99, 440.00 |
| Select | 587.33 with 293.66 underneath at minus 12 dB |
| Back | 329.63 then 293.66, 90 ms apart (the preview uses 90 ms) |
| Home | 293.66 and 440.00 together |
| Voice start and end | 293.66 then 440.00, and the reverse (the preview spaces them 110 ms) |
| Failed | 440.00 then 329.63 (the preview spaces them 120 ms) |
| Caught call (needs DNS log, see section 7) | 493.88, 587.33, 659.25, 739.99, 880.00, 987.77 |

- Voice of each tone: a sine plus a triangle at minus 12 dB. Attack 5 ms. Decay time constant about 180 ms. Done by 600 ms. No reverb.
- Levels: navigation minus 12 dBFS, caught calls minus 18, KIDS a further minus 6.
- Rate and format: 48 kHz mono OGG in a SoundPool. **Differs from gra-phene**, which makes 22,050 Hz sound from numbers (Sound.java, read by me).
- **Stay above 250 Hz** because "TV speakers do not play lower" (sound.md). **My guess:** four of gra-phene's five recipe rows end or start below 250 Hz (`BUMP` 180 to 140, `LAND` 220 to 110, `WRONG` 300 to 200, `CLOSED` 200 to 60). A quiet TV may thin them out. Test on the real telly before changing, since Laurie picked this set by ear.
- Held key rule: first press, then every 4th repeat, 8 tones a second at most.
- Quiet hours and a master mute live in Settings.

### Input numbers (input.md)
- Stick: deadzone 0.5, first repeat at 400 ms, then every 140 ms.
- Confirm is the bottom face button and Back the right one, by position, not by letter.
- Safe area: 96 px left and right, 54 px top and bottom at 1080p.

---

## 5. Colours and tokens

All hex values read in the kit (tokens.json, brand.md, tokens.css). The kit has five themes: Day, Night (`home`), Kids, Game Mode: Kids (`arcade`) and Game Mode: Grown-ups (`retro`).

### The cast against gra-phene
| Shape | Kit Night, Kids and games | Kit Day (deeper) | gra-phene today (as given by Laurie) | Differs? |
|---|---|---|---|---|
| Circle | `#f27332` | `#e6580f` | orange `#EE5A22` | Yes. Kit night is lighter. Kit day is close. |
| Square | `#a8ed62` | `#559711` | lime `#AAEA49` | Close. |
| Triangle | `#ffc700` | `#a88300` | gold `#FFB900` | Yes. Kit is more yellow. |
| Leaf (quarter circle) | `#5d96ff` | `#3d81ff` | blue `#2A85FF` | Yes. Kit night is paler. Kit day is nearer. |
| Eyes | `#1e1e4e` in every theme | same | navy `#0F173E` | Yes. Kit navy is lighter and bluer. |
| Violet | iri-violet `#b79cff`, day `#8a6cff` | | violet `#A78BFF` | Yes, slightly. |
| Night ink | `#eef1f6` | | `#EEF1F6` | Same. |

Kit reasoning to keep (brand.md): the Day bodies are deepened so each holds at least 3:1 on the light field. Eyes stay navy at night, because light eyes were "tried on 2 Dec and withdrawn".

### Fields and text
| Token | Day | Night | Kids | Game Kids | Game Grown-ups |
|---|---|---|---|---|---|
| field | `#e6edf3` | `#0a0d12` | `#1e2530` | `#1d1552` | `#15111f` |
| tile | `#f8fafc` | `#121722` | `#f4d58d` | `#fff3c4` | `#e9e4f7` |
| tile focus | `#ffffff` | `#1c2433` | `#fbe6b0` | `#ffffff` | `#fff6d6` |
| ink | `#0f1722` | `#eef1f6` | `#f6efe4` | `#fdf7ff` | `#f5f1ff` |
| ink muted | `#44536a` | `#aeb8c9` | `#c9d0da` | `#cfc6f5` | `#bdb4da` |
| ink stale | `#566375` | `#8c97ab` | `#aab3c0` | `#b3a9e0` | `#a79ec6` |
| line | `#6b7a90` | `#5d6b85` | `#7f8ba0` | `#8f84d6` | `#8a80b3` |
| focus ring | `#1e1e4e` | `#ffd166` | `#ffffff` | `#ffffff` | `#ffe38f` |

### Status, particles and iridescence (Day then Night)
- Caught `#0b6bcb` then `#62c6ff`. Passed `#8a6200` then `#e8c15f`. Unknown `#6b4fc4` then `#c9b6f2`.
- Ok `#0b5fb5` then `#62c6ff`. Warn `#7a5c00` then `#f2e55c`. Fail `#c2185b` then `#ff5c8a`. Success is blue and failure rose-red, never green and red.
- Orb: idle `#2f62d6` / `#8fb4ff`, listening `#9a6f00` / `#f6e7c1`, thinking `#7a55d6` / `#c9b6f2`, speaking `#0b78d0` / `#62c6ff`, failed as fail, off `#6b7a90` / `#7f8ba0`.
- Iridescent four stops, Day then Night: mint `#2fcfae` / `#8df5dc`, violet `#8a6cff` / `#b79cff`, pink `#ff6fb0` / `#ff9fcb`, butter `#f0b400` / `#ffe38f`.
- Kids tiles: coral `#f4a6a0`, sky `#9ad1d4`. Ghost outline: Day `#d5dfe8`, Night `#1a2130`, Kids `#2b3442`. Ground ellipse: Day `#c3d0dc`, Night `#05070a`.
- Contrast floors held by the kit: 7:1 text, 4.5:1 status text, 3:1 borders, rings, cast bodies and eyes on a body.
- Other tokens: radius 8, 16, 24, 40 px and pill. Spacing 4, 8, 16, 24, 32, 48, 64, 96 px. Tile 320 by 180 px. Type floors 36 px for a sentence and 28 px for the smallest thing read (accessibility.md).

**My guess:** only the blue `#1e1e4e` eye, the lighter circle and the paler leaf are worth a look. The rest are within a few steps of what gra-phene already uses. Colour changes are Laurie's call.

---

## 6. Icons and pictures

The kit has no other images. Every PNG is under `assets/RetroIcons/` in the kit, sizes read with `sips`. All 23 are **32 by 32** pixels. The kit says all are RGBA, with a 1 px black outline and light bodies (assets/RetroIcons/README.md).

| File | What the kit says it is for (read in the kit) |
|---|---|
| DC.png | Dreamcast shelf icon |
| GB.png | Game Boy |
| GBA.png | Game Boy Advance |
| GBC_1.png | Game Boy Color, purple. The kit's default for GBC. |
| GBC_2.png | Game Boy Color, second colourway (alternate) |
| GC.png | GameCube |
| LYNX.png | Atari Lynx |
| MAME.png | Arcade |
| MD_GEN.png | Mega Drive and Genesis |
| N64.png | Nintendo 64 |
| NDS.png | Nintendo DS |
| NES.png | NES |
| NGPC.png | Neo Geo Pocket Color |
| PCE.png | PC Engine |
| PS1.png | PlayStation |
| PS2.png | PlayStation 2. A dark pad that vanishes on a dark tile. |
| PSP.png | PlayStation Portable. Also dark. |
| SAT_1.png | Saturn pad, first version. Dark, and looks like Mega Drive in silhouette. |
| SAT_2.png | Saturn pad with blue shoulder buttons. The kit's default for Saturn. |
| SMS.png | Master System |
| SNES.png | Super Nintendo |
| VITA.png | PlayStation Vita. Dark. |
| WS.png | WonderSwan |

The kit's rule for them: one icon per system on a light sticker, drawn only at whole multiples (4 times is 128 px, 6 times is 192 px, 8 times is 256 px), nearest neighbour, never smoothed, rotated or tinted. They are for the two game modes, not for HOME.

**Not in the kit as files** (read in assets-to-make.md, listed as "to make"): sticker bases, a cartridge sticker, a bloom sprite, time block sprite, scanline tile, moon disc, star sprite, calendar symbols at 64 by 64, a particle atlas, a letter atlas, orb sprites, four post sorter creatures, 24 skin icons, a banner, an app icon. None exist.

---

## 7. Conflicts with today's rules: do not build these by accident

| Kit item | Where read | Rule it breaks |
|---|---|---|
| Six woff2 fonts (Atkinson Hyperlegible Next and Mono, Pixelify Sans, Micro 5) and the reserved Transport slot | brand.md, retro-type.md, fonts/ | No fonts shipped. Draw text with the system face. The kit's size floors are still worth reading (36 px sentences, 28 px smallest). |
| Rive for the cast, orb, tiles and stickers, with state machine inputs | rive.md | No Rive, no Lottie player. Spec 007 puts the Rive runtime at 2.32 MB. Reuse only the input names as ideas. |
| Rive GPU Canvas and WGSL shaders | rive.md, build-flags.md flag 15 | Default no for full screen shaders on this GPU. |
| The Lottie derived tracks file (14.7 KB for 58 s) and the baking pipeline | long-passages.md | Amendment 15 and 17: no TTGI artwork or tracks. Only measured rules, remade in code. |
| The cast's exact geometry (circle radius 119, square 237, triangle points, eye positions) | components/GameModeKids/preview.html | Rebuilt "from your Lottie mastheads" (brand.md). long-passages.md itself says the source folder "looks like a client job" and Laurie must confirm it is hers to reuse. TTGI is a live pitch (amendment 15). Use for private inspiration only. |
| Looping idle motion: wiggle, orb breath, star twinkle, drift | motion.md, motion-language.md | Constitution rule 2: zero frames at rest. Only one drawing a minute for the clock is allowed. Long idle passages need her yes (idea 6). |
| The Night Post of drifting network calls, caught call tones, rain wipe | README.md, brand.md, NightPost README | Needs the DNS block query log. gra-phene has none and never asks for one. It also shows hostnames with Amazon names on screen. Particle and letter atlases are images. |
| The Land (AppAmbient): four flat shapes that rearrange per focused app | sky.md, AppAmbient README | Laurie removed The Land as overkill (amendment 42). Its per-app tones also need banner colours. |
| Iridescent stickers at rest, bloom sprite, spotlight, ring glow, sun corona | shine.md, tokens.json | Sprites are image files. Spotlight, glow and corona are marked Full only and "a large soft alpha quad: the dear thing on this GPU". Also never loops at rest. |
| Retro pixel icons and the whole Game Mode: Grown-ups shelf | RetroLauncher README | Image files. Amendment 43 says no tile icons. Scope is lightweight, Stremio and Moonlight. An emulator shelf on a 32-bit stick is outside it. |
| Pixel type for wordmarks | retro-type.md | No fonts. The kit itself found it fails the letter check at 66 px. |
| The Amazon store opener app for Pro remote buttons 1 and 2 | input.md | Needs a store install. Spec 012 section 10 says no way to set shortcut button 1 from outside was found. |
| On-screen "Amazon" in copy ("Amazon's Home keep their own", sample hostnames such as device-metrics-us.amazon.com) | IconSwitcher preview, tokens.json data-name sample | Law 8 in CLAUDE.md: no "Amazon" on screen. Say BozosCorp in conversation, never on screen. |
| KIDS exit with no PIN, and "no settings, no voice exit" | KidsMode README | Fine to read. Today parental controls are off by Laurie's choice (amendment 43). Do not assume the kit's walled garden is real security. |
| Voice trigger "hold select for 1 s on the door" | input.md | Spec 014 found a different path (the remote's mic with a grant). Do not copy this. |
| Calendar events from a real source | SkyPath README | The kit uses sample events. Where real events come from is not solved here. |
| Sound as 16 pre-rendered OGG files | assets-to-make.md, sound.md | gra-phene makes sound from numbers. Take the notes, not the files. |
| Sounds and letters, Draw, Post sorters as full games | surfaces.md | Large. None has a design beyond a tile name. |

---

## 8. Odd things

- **No instructions aimed at an AI or an agent were found.** I searched every file for "claude", "assistant", "agent", "you must", "ignore" and similar. The only hits were ordinary design words. Nothing to quote.
- **The `api/` pages are generated.** They carry a stamp, "@generated by the Design System type on every save and build", and list asset ids (32 character hex strings) with the text "read <id>". Those ids point to an artifact asset store. They are not usable files here. I did not follow them.
- **The kit names a child.** surfaces.md and tokens.json say "KIDS mode (for Dill, around 4)" and sample strings say "Hello Dill". It is the same child as Dillian, as far as I can tell. It is a private design file. Strip it before anything is shared.
- **The kit contradicts the project on the people.** Its roles for circle, square, triangle and leaf do not match Dillian, Leilani, Sam and Uncle Lol.
- **The kit sometimes disagrees with itself.** brand.md says the cast is never on HOME tiles, yet the sun on HOME is the circle creature. README says the Night is "the honest dark screen" while the Shine page relaxes "never behind text".
- **Samples are not facts.** The kit says every count, hostname and age in the previews is a sample (README, surfaces.md).
- **Pro remote claims are second hand.** input.md calls the buttons 1 and 2 behaviour and the Switch Pro pairing "untested", and gives confidence "low" or "medium" in build-flags.md.
- **A forgotten, unfinished item:** `components/Cover/preview.html` has a preview but no README and no entry in the manifest component list (15 listed, 16 previews exist).
- **Sound.java versus the kit:** the kit's 250 Hz floor (idea 13, section 4) may explain why some of gra-phene's low sounds thin on a TV. This is my guess and untested.
- **Spec 012 section 10g said a reader was writing this file when Laurie rebooted.** No earlier 025 file existed when I started, so this is the first.
