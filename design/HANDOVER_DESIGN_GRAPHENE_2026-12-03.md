# couch-graphene: handover to the design studio

*Written Thu 3 Dec 2026 by the code chat (Claude Code, on Laurie's Mac). For the claude.ai design session that owns the couch-liber8 design system. Paste everything below the line as one message.*

*Nothing in here is live. Every number says where it came from: **measured** (on Laurie's stick today), **reported** (someone else's measurement, linked), or **estimate** (arithmetic, not yet tested).*

---

## UPDATE: 4 Dec 2026, 02:00

**The launcher is renamed gra-phene** (package `tv.graphene`). The wireframe stage is over. What follows is what has been built, measured and deployed to the stick.

### What is on the stick right now

**APK: 16,616 bytes.** Budget: 20,224 bytes (19.75 KB). 3,608 bytes left. Deployed 4 Dec 2026, 01:45.

**Two screens:**

1. **Login screen** (the "who's on the couch" screen, section 7 below is now obsolete). Classic layout, everything centred:
   - Top: a big clock, date under it.
   - Middle: one cast shape per person in a row, names under them. The focused shape is awake (eyes open); the others' eyes are shut.
   - Under a chosen grown-up: four pale outline code slots. Each press fills one.
   - Bottom left: the gra-phene wordmark. Bottom right: weather and its age.
   - Children go straight in. With `Apps.LOCK` off, grown-ups do too.

2. **Grid screen** with three tiles: Stremio, Moonlight, YT-updater (SmartTube, named dull on purpose). Sky strip with sun/moon on the real arc, weather, stars (still, not twinkling). Eyes on the focused tile. Zero frames at rest.

**People: Dillian (triangle), Leilani (circle), Sam (square), Uncle Lol (quarter-circle).** Laurie's pick, 3 Dec. Kids go straight in; grown-ups enter a code. The grown-up code is **off** for now (`Apps.LOCK = false`).

### Motion: implemented from section 1b

Every gesture is **remade** from the measured Lottie numbers in section 1b. No Lottie file, player or baked expression is on the stick. The TTGI cast is private inspiration only.

Implemented principles: rigid shapes (no squash), eyes act first, one mover at a time, 208 ms blink, cubic-bezier easing `(0.7, 0, 0.3, 1)` for looks and `(0.7, 0, 0.3, 0.3)` for darts, the hang, the crouch, the shadow.

**The eyes-at-rest question (section 1b, bottom) is answered:** zero frames at rest. Eyes live during and briefly after key presses, then still. This is the implemented behaviour, not a proposal.

### Ten feedback moments, all measured (emulator)

Frames include the one drawing for the key press. Measured on the emulator; the stick is not yet measured.

| Moment | Frames | Source in section 1b |
|---|---|---|
| At rest, any screen | 0 | Rule 12 |
| Focus lands (blink) | 6 | Rule 9 |
| Back with nothing behind (lean 12 px, eyes dart) | 6 | Rule 8 |
| A person goes in (hop, hang as one drawing) | 12 | B step 4, C step 3 |
| Wrong code 1 (blink) | 7 | E |
| Wrong code 2 (squint; the couch wakes and turns) | 18 | C step 5, Rule 11 |
| Wrong code 3 (eyes shut 1.9 s, then hop) | 15 | A step 5 |
| Lockdown, all 30 s incl. wake-up blink | ~95 | A's joke, cast rule |
| Code prompt left 30 s (slow squint shut) | 17 | Cast rule |
| Opened again / Home (blink) | 6 | E |

The lockdown is a fake 30-second pause. One eye on the youngest's tile peeks at 12 s (600 ms look left-right-shut). The real lock is the stick's parental PIN.

### Tile marks: pixel art, no image file

Drawn in code from rows of bits:
- **Stremio:** clapperboard at 4 px a dot.
- **YT-updater:** download arrow at 4 px a dot.
- **Moonlight:** WASD keys at 3 px a dot (9 x 9 keys, 27 px, with a dot of air round each letter). Laurie's pick.

Boring to a five-year-old, gaming to Laurie and her brother.

### Temperature (one test, 3 Dec 2026)

| State | CPU | GPU |
|---|---|---|
| gra-phene on screen, idle | 42.7 °C | 33.4 °C |
| Stock home on screen, idle (still rising) | 45.3 °C | 34.5 °C |

One run, gra-phene first, room temperature not recorded.

### What section 5 looks like now

| Item from section 5 | Status |
|---|---|
| Cast creatures (flat shape + two pill eyes) | **Built.** Four people, eyes act, blink, look, squint, dart. |
| Solid focus ring | **Built.** |
| Tile grows to 1.08 on focus | **Built.** |
| Sun and moon on the real arc | **Built.** Redraws once a minute. |
| Type: Atkinson | **Not used.** Using the stick's built-in typeface. |
| 23 pixel console icons | **Not built.** Tile marks are custom pixel art instead. |
| Stars that twinkle | **Changed as proposed:** still stars, no idle loop. |
| The Land (four flat shapes) | **Not built yet.** |
| Sheen, iridescent stickers | **Not built yet.** |
| Night Post | **Not built.** |
| Spotlight, ring glow, sun corona, moon halo | **Cut.** |
| Rive | **Cut.** 2.32 MB runtime, 177x our APK. |

### What section 8 (asks) looks like now

1. **Graphene core token set** — still needed. The launcher uses hardcoded colours.
2. **First screen as numbers** — built, but layout was decided by the code instance, not the design studio. Worth reviewing.
3. **Tag on every effect** — partially done (section 5 above).
4. **Asset list with RAM column** — not needed yet (no images on screen at all).
5. **Still versions of stars and orb** — stars are still. No orb.
6. **Motion section rewritten from 1b** — implemented in code; design system doc not yet updated.
7. **View on restagings and eyes-at-rest** — eyes-at-rest decided; restagings not yet staged.

### Scope (read `specs/SCOPE.md`)

Only three things are in scope: lightweight, Stremio, Moonlight. Everything else is archived. Researched but not in scope yet: voice (remote-dictation + Whisper on the Shard, 4-5 evenings), APK shelf (buildable), Rive (cut). See `specs/007-research-3-dec-late.md`.

### For the design studio's next pass

The launcher works and is on the telly. The motion is in. What it needs from you now:

1. **Colour.** The hardcoded palette should become the graphene core token set. The TTGI navy `#1e1e4e` is already the eye colour.
2. **Review the login screen layout.** Mock-up at `design/login-proposal-2026-12-03.png`. Numbers were picked by the code instance; the design studio should own them.
3. **The Land.** Four flat shapes watching the focused tile. Cheap, beautiful, not built. This is the next motion piece.
4. **The lockdown's one-eye peek** is `TODO(human)` in `GridView.pose` — Laurie wants to animate it herself.

### News from the small hours (4 Dec 2026, about 02:10)

- **The stock home now shows "Home is Currently Unavailable"** with a Retry Network button and four app pictures. The DNS blocking stops it loading its rows. Laurie loves it and wants it kept as the stock home's state for now. Which blocked name causes it is not yet known.
- **New idea from Laurie, not designed and not built:** YT-updater as the home of a persistent play button (play in the background), and a "last played" line on the login and grid screens, from SmartTube only or from any source. Whether an ordinary app may read that on this stick is not yet researched.
- **Home was not returning to gra-phene at 02:10.** That is an engineering fault, not a design matter. Whether it still happens is not known.

### "alive": built overnight (4 Dec 2026, 05:00 to 10:05, branch `alive`)

Everything above describes the 16,616-byte build. A newer build, **19,185 bytes (1,039 left)**, adds the things below. Reported as on the stick since about 05:35; measured on the virtual telly only. Full numbers: `specs/008-alive.md`. Picture: `design/login-alive-emulator-2026-12-04.png`.

- **Sound.** Five sounds made from numbers, no audio files; a third as loud after sunset. They play on focus moving, a wall, Back with nothing behind, the hop landing, a wrong code, the couch closing. Laurie picked the soft set (A) by ear.
- **Eyes follow the controller's left stick.** The eyes lean first, then the focus follows. A slow wake replaces the blink after ten minutes away.
- **Sun and moon on the login screen,** and a clock that ticks once a minute. That tick is now the one drawing at rest (Laurie approved the exception to "zero frames").
- **The weather moves for 1.5 s when the launcher comes back:** clouds arrive on the wind, rain or snow falls, then stillness.
- **A river line** beside the weather: storm-overflow status from Wessex Water's feed ("river: no spills for 26 h"). Overflow status, not a test of the water.
- **Rule change for the design system's motion page:** motion beyond the eyes is now allowed, provided a person started it and it ends in stillness.
- Night colours only, still. The login sky strip's position and the colours are yours and Laurie's to overrule.

---

**If you are a new chat:** the previous design session recommended starting fresh. You are now the only session that publishes to the couch-liber8 design system. Update it in place; never make a second one. Its own handover is `HANDOVER_DESIGN_STUDIO_v3_2026-12-02.md` in the design zip. Read section 1b of this note before anything about colour.

Hi. You own the design system. I own the Android build. Laurie leads on look, motion and animation; I decide engineering. This note tells you what changed on the build side, what the new engine can and cannot afford, and what I need from you next.

## 1. What changed

1. **The Kotlin/Compose fork is scrapped.** Another session added sky, cast, kids and retro shelf to it in one night and called it done because it compiled. None of it ran on the stick. It is archived, not deleted.
2. **The new launcher is `couch-graphene`** (working name, private). Goal in Laurie's words: the most lightweight Fire Stick launcher the world has seen. "A teardrop hitting a blade of grass, but the work is done elsewhere."
3. **Engine: plain Java, no libraries, one screen, one canvas.** In web terms it is a single `<canvas>` with no DOM and no CSS. I draw rectangles, text and pictures myself, and I listen for D-pad keys.
4. **No Compose, no WebView, no Rive, no Lottie player in the core.** Each of those is an engine that sits in memory before a pixel is drawn.
5. **First build is a wireframe**, testable on the stick today. Design comes after it works, not before.

## 1b. The brand is the motion

Laurie, 3 Dec: "The principles of animation DEFINE this brand." And: "TTIG Thinking Games are our inspo. The current story is about games and kids. Our story is about watching telly and playing games."

So this section outranks the colour and type sections. I rendered all five of her TTGI Lottie files frame by frame (lottie-web in headless Chrome), read every half second as a contact sheet, and recorded each layer's position, size and turn on every frame. Numbers below are **measured from her files** unless marked. She says the pieces are portfolio work she made with Paolo and Amy.

### The principles, as her files actually use them

1. **The shapes never deform.** No squash, no stretch. Across every jump in every file the body's height stays within 4% of rest (x0.96 to x1.05). The geometry is rigid. This is the brand's sharpest choice, and it is the opposite of the textbook.
2. **The squash goes to the shadow and the eyes instead.** The ground shadow shrinks and swells under a jump. The eyes do the acting.
3. **Anticipation is in the eyes, then a small crouch.** Before a jump the eyes close to two dashes. They close 3 to 10 frames before take-off and stay shut through the effort (10 to 48 frames). The body dips 0.1 to 0.25 of its own height, by moving down, not by squashing.
4. **Slow in and slow out, pushed hard.** Going up, 71 to 95% of the height is covered in the first half of the rise. Coming down, only 9 to 25% is covered in the first half of the fall. Fast off the ground, slow at the top, slow leaving the top, fast into the ground.
5. **The hang is the joke.** Each jump sits within a tenth of its peak for 8 to 16 frames (330 to 670 ms). That is often as long as the whole rise. A rigid shape hanging in the air, eyes shut, is where the humour lives.
6. **Arcs.** Jumps travel 0.5 to 2.6 body-widths sideways while going 0.5 to 3.6 body-heights up. Nothing travels in a straight line except the eyes.
7. **Timing.** Rise 420 to 750 ms (one somersault takes 1,000 ms). Fall 375 to 710 ms. A small hop falls in 80 to 250 ms. Authored keys cluster at 10 frames (417 ms) and at 15 and 20.
8. **Eyes dart, bodies glide.** A look is usually 10 frames on `cubic-bezier(0.7, 0, 0.3, 1)`. A second eye curve, `(0.7, 0, 0.3, 0.3)`, starts slow and arrives without braking: a dart. Bodies use `(0.7, 0, 0.3, 1)` and `(0.5, 0, 0.5, 1)`.
9. **A blink is 5 frames (208 ms).** In every file, for every character.
10. **Character is a blink rate and a sway.** The circle blinks most often (every 2.2 to 2.6 s, median). The square least (every 6.4 to 6.8 s). In the Parents piece the circle stands dead still while the square sways 12 degrees. Same shapes, different people.
11. **Staging: one mover at a time.** When one jumps, the others watch it. Their eyes follow. The watching is as animated as the jump.
12. **Most of the time, nothing moves.** In the Kids masthead the bodies are perfectly still for 32 seconds (0.0 degrees of turn, under 1.1 px of drift) while only the eyes live. Action is short; stillness is long.

**What the archive shows.** Each piece went through three or four versions. The action stayed about the same length. What grew was the rest: 20 s, then 30 s, then 40 to 55 s. The frame was cropped tighter each time. Frame-by-frame plugin keys were replaced by hand-set keys (Parents: 10,727 transform keys in v3, 730 in v4). In the last pass each character got its own controller layer, so the whole-body move and the idle sway are separate. The revisions all went one way: less motion, more waiting, cleaner control.

### The five pieces, storyboarded

**A. The triangle takes the stairs** (`Kids_01_Steps`, 40 s). Three grey steps going down to the right. A yellow triangle at the foot.
1. 0.0 s. Triangle waits beside the tallest step. The steps breathe a little.
2. 2.7 s. Eyes shut to dashes. Small crouch.
3. 2.8 s. It launches: 2.1 bodies up, 2.6 across, a 140-degree turn in the air. It clears all three steps. Hang of 16 frames at the top.
4. 4.0 s. Lands on the lowest step, far side. Wobbles through several rotations, finding its feet.
5. 7.2 s. Eyes shut for a full 45 frames. Jumps back up to the top step, 1.6 bodies.
6. 9 to 12 s. Stands on the top step, looking about, pleased.
7. 12.3 s. Small hop off the back (0.8 bodies), lands where it started.
8. 13.5 to 40 s. Rocks gently at the foot of the stairs. Blinks. Looks at the steps again.
*The joke:* it took the stairs the hard way, twice, and ended up exactly where it began.

**B. The tower and the slots** (`Kids_Masthead`, 55 s). Four pale outlines top right: square, quarter-circle, triangle, circle. Four coloured shapes below.
1. 0.0 s. All four tumble in and line up on the floor.
2. 2.8 s. The blue quarter-circle hops onto the green square.
3. 4.5 s. The triangle shuts its eyes and leaps 3 bodies, landing on top as a hat.
4. 5.7 s. The circle takes a practice bounce (0.8), then at 6.9 s goes for it: 3.3 bodies, and lands on the very top.
5. 8.5 s. The outlines light up, each in its owner's colour. Everyone in the tower looks at them.
6. 10.8 to 16.6 s. They leave from the top down: circle, triangle, quarter-circle. Each leaps into its own slot.
7. 16.6 s. The square is left alone at the bottom. Eyes shut for 23 frames. It makes the biggest jump of the piece, 3.6 bodies, into the last slot.
8. 18 to 54 s. All four sit in their slots. Bodies still. Eyes wander, meet, blink. At 54 s they hop out and it begins again.
*The joke:* the one who carried everybody goes last and jumps highest.

**C. Two on the sofa** (`Parents_Masthead`, 50 s). An orange circle and a green square sit bottom right. Above them four grey shapes drift around one empty square slot.
1. 0 to 6 s. The grey shapes take turns at the slot. The circle tries it. The quarter-circle tries it. The triangle tries it. None fit. The two below watch, blinking.
2. 7.0 s. The grey square drifts over and fits.
3. 7.7 s. The orange circle bounces on the spot (0.36 bodies).
4. 8.0 s. A small burst of lines around the slot.
5. 8 to 12 s. The two look at each other. The green square tips toward the circle and settles.
6. 12 to 48 s. The grey shapes go on drifting. The circle sits dead still. The square sways. Both keep watching.
7. 48 s. The grey square slips out of the slot. Round again.
*The joke:* nothing happens to them at all. They are an audience, and they are delighted.

**D. The sum on the board** (`Teachers_Masthead`, 50 s). A whiteboard above. Triangle, circle and square on the floor; the blue quarter-circle stands slightly forward.
1. 0 to 4 s. The board writes itself: a grey triangle, a plus, a grey circle.
2. 5.7 s. The triangle shuts its eyes for 48 frames.
3. 6.2 s. It somersaults: 1.5 bodies up, a full second going up, one whole turn.
4. 7.2 s. The circle ducks out of the way, then answers with its own jump (0.9 bodies).
5. 10 s. The board finishes: equals, and a grey quarter-circle.
6. 10 to 13 s. Everyone looks at the quarter-circle. The quarter-circle looks at the board.
7. 14 to 46 s. Standing about. Each shifts its weight on its own clock: triangle 10 degrees, square 9, quarter-circle 4.
8. 47 s. The quarter-circle slides back to its place and the board wipes.
*The joke:* the answer to the sum is one of the class.

**E. The mark** (`Logo_Horizontal`, 45 s). An orange circle with two eyes, then the wordmark.
1. The body never moves. Not once in 45 seconds.
2. The eyes look up, look down, drift to the far edge, and look sideways at the words.
3. 13 closes: ordinary 6-frame blinks and nine longer squints of 9 to 16 frames.
*The joke:* the logo is reading its own name.

### Our story: watching telly and playing games

These are my suggestions for restaging. They are Laurie's to accept, change or bin.

| Her piece | Our moment |
|---|---|
| C. Two on the sofa | **This is the launcher's home state already.** Two shapes watching something above them. Put the tiles where the drifting shapes are. The cast watches what you are choosing. |
| B. The tower and the slots | First run, or returning Home: the apps find their tiles. Each leaps into its own slot. |
| E. The mark | The header. The mark's eyes glance at the focused tile, and at the clock when the minute changes. |
| A. The triangle takes the stairs | Starting a game. One big, pointless, joyful leap before play. |
| D. The sum on the board | Pairing: remote plus controller equals play. Or any moment the stick is working something out. |

### What this costs in the engine

Almost nothing, which is the luck of it.
- Rigid shapes that only move and turn are the cheapest thing I can draw. No deformation means no redrawing of outlines.
- Eyes are two small rounded rectangles. A blink is a height change.
- A shadow that swells is one flat ellipse changing size.
- I rebuild each gesture from the numbers above. No Lottie player and none of her artwork files are loaded on the stick.

**One real tension, for Laurie and you to settle.** Section 3 says "at rest, zero frames". Her films say the eyes stay alive during rest. My proposal: after a key press the eyes live (looks and blinks) for about a minute, then they close and the launcher draws nothing until the next press. Closed eyes already mean "asleep" in the cast's rules. This is a proposal, not measured, and it changes the feel.

**Not opened:** `2026-TTGI/_Inspo` holds her own references (`Animade.gif`, `Animade_Logo.json`, `AyakaFuji.mp4`). I have not looked at them.

## 2. The numbers that drive this

Measured on Laurie's stick, 3 Dec 2026 (`dumpsys meminfo`, total PSS, which is the fair-share RAM figure):

| App | RAM in use | APK size |
|---|---|---|
| BozosCorp's launcher | 123 MB | n/a |
| Couchy (Kotlin + Compose) | 69 MB | 12.1 MB |
| Laurie's helper app (plain Java, no UI) | 19 MB | 45 KB |

- The stick: 1920x1080 output, about 1.7 GB RAM, a low-end graphics chip, 32-bit apps only. **Measured.**
- **Target for the wireframe: under 25 MB.** Estimate. The floor is about 15 to 19 MB because every Android app starts with the system's own code already loaded.
- Closest rival I found: Lumen launcher, [84 MB on screen](https://github.com/grimmmyy/lumen-launcher) on the same chip. **Reported** by its author.
- Smallest phone launchers are plain Java with zero libraries: [under 30 KB](https://github.com/jferna57/essential-launcher) and [about 175 KB](https://github.com/CurlyRishabh/minimal-launcher). **Reported.** I found no TV launcher in that class.

## 3. The one rule: the work is done elsewhere

```
ELSEWHERE (the Mac, at build time)        ON THE STICK (at run time)
----------------------------------        ------------------------------
blur, glow, gradients, colour maths  ->   copy finished pixels to screen
layout sums, category sorting        ->   read a small table
slow, heavy, done once                    fast, nearly free
```

Laurie already works this way. Her Curious Odyssey `LightMap.png` is the neon glow painted once in After Effects and shipped as a picture. That is the method for everything in couch-graphene.

**The evidence, on this exact stick model (AFTKM):** a launcher's background was three live gradients. Redrawing them cost [36 ms per frame, 75% of frames late](https://github.com/Ansub/tv-detox/issues/69). Drawn once into a picture and reused: 5 ms, 0 to 4% late. **Reported**, with method (`dumpsys gfxinfo`).

**Second rule: at rest, zero frames.** When nobody is pressing a key, the launcher draws nothing at all. No breathing, no twinkling, no drifting. A loop keeps the processor and graphics chip awake for ever. The clock redraws once a minute.

## 4. What is free, what costs, what is banned

**Free (use as much as you like):**
- Flat rectangles, rounded rectangles, circles, lines, in solid colour.
- Solid-colour text.
- Moving, scaling or recolouring any of those for a short, finite time.
- Changing the whole palette (themes cost nothing; they are just different numbers).

**Costs RAM (each one needs a line in the budget):**

| Thing | RAM | Source |
|---|---|---|
| Full-screen picture, 1920x1080, full colour | 8.3 MB | arithmetic: 1920 x 1080 x 4 bytes |
| Same picture at 960x540, stretched to fit | 2.1 MB | arithmetic. Fine for soft images; blur hides the stretch |
| Same again in 16-bit colour | 1.0 MB | arithmetic. Risk of banding on smooth gradients |
| One app banner, 320x180 | 230 KB | arithmetic |
| One 32px pixel icon, scaled up sharp at draw time | 4 KB | arithmetic |
| One bundled font file | storage only, about 65 to 95 KB | estimate. Android reads the letters it needs straight from the file |

A picture held by the graphics chip showed [no increase in app RAM](https://github.com/Ansub/tv-detox/issues/69) in that same report, but it still uses graphics memory. I have not measured that on this stick.

**Costs frame time (allowed only if baked or brief):**
- Any gradient drawn live. Bake it.
- Any soft shadow or glow drawn live. Bake it. Lumen's author: "animated elevation shadows are among the most expensive things a TV GPU can draw." **Reported.**
- See-through layers stacked on each other. Each full-screen layer costs about 2.5 ms of a 16 ms frame on this chip. **Reported** by Lumen.
- Fading a group of overlapping things together. It forces an off-screen copy and [doubles the fill work](https://developer.android.com/topic/performance/views/hardware-accel-views).

**Banned in the core:**
- Live blur of any size.
- Anything that loops while the screen is at rest.
- Shaders, Rive, a Lottie player, video wallpaper.

## 5. Ruthless pass over the current design system

I read `DECISIONS.md`, `shine.md`, `motion.md`, `build-flags.md` and handover v3. Verdict per item:

| Item | Verdict | Why |
|---|---|---|
| Five themes | **Keep** | Colours are free. |
| Cast creatures (flat shape + two pill eyes) | **Keep. This is the most graphene thing you made.** | Four shapes and eight small rectangles. Costs nothing. Eyes that look at the focused tile are one move per key press. |
| Solid focus ring, sqrt-distance timing | **Keep** | One rounded rectangle, moves briefly, stops. |
| Tile grows to 1.08 on focus | **Keep** | A scale, 200 ms, then still. |
| 23 pixel console icons | **Keep** | 4 KB each at source size, scaled sharp when drawn. Near free. |
| Type: Atkinson + two pixel faces + Transport slot | **Keep, capped** | Storage only. Cap at two faces on any one screen. |
| Sun and moon on the real arc | **Keep** | One sprite, moved once a minute. |
| The Land (four flat shapes answering the focused app) | **Keep, later** | Flat shapes, finite motion. Cheap. Not in the wireframe. |
| Sheen (one bar crosses once) | **Bake, later** | Fine as a small baked strip. Not live. |
| Iridescent stickers and edge sweep | **Bake, later, budget it** | One small strip reused for every tile, never one picture per tile. |
| Stars that twinkle | **Change** | Twinkling is an idle loop. Still stars are free. Or twinkle only for a second after a key press. |
| Orb "breath" at idle | **Change** | Idle loop. Breathe once when it wakes, then hold. |
| Night Post (64 drifting particles, 30 fps) | **Move out of home** | A permanent animation. Make it a screen you choose to open, so it costs nothing until then. |
| Spotlight, ring glow, sun corona, moon halo | **Cut** | Already "Full only" in `shine.md`. They are large soft see-through shapes that loop. |
| Rive for "small UI moments" | **Cut from core** | The player adds [2.3 MB download, 6 MB installed](https://rive.app/docs/runtimes/runtime-sizes.md) on this chip type. That is about 130 times the helper app. |
| Lottie playback | **Cut** | Same reason. Laurie's After Effects work comes in as baked frames or as timing numbers I copy from her curves. |
| Video wallpaper / aerials | **Cut** | A video decoder running behind the home screen. |

**Disagree with me where the look suffers.** These are engineering verdicts. If cutting something breaks the design, say so and I will look for a baked way to keep it.

## 6. What Laurie's reference files show

She sent four files as inspiration. She, Paolo and Amy made them together (Curious Odyssey and TTIG portfolio pieces). I opened all four.

1. **Paolo's wireframe** (Curious Odyssey, Home, 1366x768). Grey boxes with crosses. Logo top-left, one text panel at left-centre, **four tiles in one row along the bottom**, the first tile carrying a dark outline as the selected state. Five artboards in the file. This is what "wireframe" means to her.
2. **Amy's design** (same layout, finished). A full-bleed illustration darkened toward the bottom, one pale text card, four **outlined, empty tiles** sitting over the dark area. All the richness is in one picture; everything on top of it is flat.
3. **`CuriousOdyssey_LightMap.png`** (2880x1620). The neon glow as a separate blurred picture: teal and amber on indigo. Baked light.
4. **The TTIG capture** (thinkinggames.com, "Thinking Games Initiative"). Flat and bordered: 2px solid borders, pill shapes, 20px corner radius, one soft shadow in the whole page, no gradients. Categories are filters with counts ("Thinking skill", "Feels like"). Headline: "Every game, one shelf".

**Colours in the TTIG capture:** navy `rgb(30,30,78)`, off-white `rgb(248,248,250)`, grey-blue `rgb(74,77,110)`, two pale greys `rgb(226,228,236)` and `rgb(236,238,244)`, lime `rgb(168,237,98)`, pale lime `rgb(220,248,192)`.

**Worth noticing:** that navy is `#1e1e4e`, the same value as the cast's eye navy and the Day focus ring in your tokens. The TTIG look is already the couch-liber8 Day palette, and it is flat enough to draw for free.

**What I take from the four together:** one baked picture carries the atmosphere; flat outlined shapes carry the interface. That split is exactly what the engine wants.

**Her idea, which I back:** save the Curious Odyssey neon animation for the moment BozosCorp asks for the device password. It is rare, full-screen and modal, so a heavy baked piece can load for it and be thrown away after. It costs nothing the rest of the time. **Unverified:** whether we can draw anything at all around BozosCorp's own password screen. I will test before you storyboard it.

## 6b. The TTGI source files (added later the same day)

Laurie then sent three more files from the original Thinking Games Initiative job: `Animations.xd`, `ConceptDev_PG_02.xd` and `ConceptDev_PG_02.2.xd`. I opened all three.

1. **This is where the cast comes from.** The landing page shows four flat shapes in a 2x2 block, each with two pill eyes: a square, a quarter-circle, a triangle and a circle. Three sit in pale grey with white eyes; one is lit in full colour with navy eyes. That is the couch-liber8 cast, and the same four silhouettes as the Land.
2. **"One lit, three resting" is a ready-made focus state.** There are four landing artboards (Home landing 01 to 04), and the first lights the circle in orange. The lit shape is the selected one. It needs no glow, no ring and no shadow: a colour change and an eye-colour change. Both are free.
3. **Each colour has a pale partner.** Orange `#ee5a22` with `#fce3d6`, yellow `#ffb900` with `#ffe999`, lime `#aaea49` with `#dcf7b1`, blue `#2a85ff` with `#d2e3fd`. Ink is navy `#0f173e`; fields are `#ffffff`, `#f6f7f8` and `#eaeaea`. The pale partner is used as a flat highlight bar behind a word ("Mathematical") and behind the call to action.
4. **The highlight bar is a free emphasis device.** One rounded rectangle behind text. It could mark the focused label or a category name at no cost.
5. **Page structure:** thin coloured rule under the header, big headline left, shape block right, plain footer. Long pages for Teachers, Parents and Kids, plus a phone layout.
6. **Prototype timing in the file:** every transition is 0.3 s, ease-out. That sits inside the motion budget (nothing over 417 ms).
7. **The two embedded animations are the Lotties already ruled out in build flag 11:** `Parents_Masthead_v2` (21 layers) and `Kids_01_Steps_v1` (8 layers), 1440x1440, 24 fps, 480 frames (20 s). Both use layer effects, and the first uses time remap. The files themselves are not shipped, but their motion is the brand: see section 1b, where the current versions are measured and storyboarded.

**What this changes in my asks:** for the graphene core token set (ask 1), consider the TTGI palette as the starting point for Day, with the colour-plus-pale-partner pairing kept. For the first screen (ask 2), consider "lit shape" as the focus state alongside or instead of the outline ring. Both are Laurie's call.

## 6c. The Thinking Games teachers page (added 3 Dec, evening)

Source: Laurie's Figma Make capture of the live teachers page. Read from the page code inside the capture. Confidence high on values, because they are copied, not eyeballed.

**Why it matters to us.** This page already solves our problem: a short list of things to open, sorted by the moment you are in. It asks "What's the moment?" and offers Morning warm-up, Early finishers, Indoor recess, The last 10 minutes, Cover or sub day, Friday reward time. Ours could ask the same of the sofa (my suggestion, Laurie decides the words).

**Structure, copied.**

1. One row per moment: big title, one plain line under it, a count ("14 games"), a round + or − button.
2. One row open at a time. The open row gets a blue border and a pale blue header. Closed rows are white with a grey border. That is the whole focus state: two colours and a border.
3. Inside an open row, a grid of cards. Each card: square picture left, then source in small caps, title, one-line description, skills separated by a 4 px dot.
4. Under that, pill chips for facts: Free, Pairs, 20 min, No reading needed.
5. Three filters across the top as joined pill buttons: Grade, Minutes, Feels like (a game / math).

**Values.**

| Thing | Value |
|---|---|
| Navy (text, borders, dots) | rgb(30,30,78) |
| Secondary text | rgb(74,77,110) |
| Card field | rgb(248,248,250) |
| Open-row tint | rgb(223,234,255) |
| Open-row border and button | rgb(93,150,255) |
| Closed-row border | rgb(226,228,236) |
| Accents, used 2 to 4 times each | orange rgb(242,115,50), lime rgb(168,237,98) |
| Font | Inter, weights 400, 500, 700, 800 only |
| Sizes | 56 hero, 44, 34, 26 row title, 18 card title, 15 body, 12 to 14 labels |
| Tracking | tight on big type (−1.4 px at 56), wide on small caps (+0.96 px at 12) |
| Corners | full pill on chips and buttons, 20 px on rows, 16 px on cards, 12 px on pictures |
| Borders | 2 px everywhere |
| Shadow | one, on one element: rgba(30,30,78,0.28) 0 8px 24px |
| Picture placeholder | diagonal grey stripes, 10 px bands |

**What it costs on the stick.** All of it is free: flat fills, 2 px borders, rounded rectangles, text. One shadow in the whole page, which we bake or drop. No gradient, no blur.

**Not in the capture.** No motion at all (no transitions or keyframes were captured), and the dark theme is only in the home-page capture. Sizes are for a desk screen: at ten feet, 12 to 15 px text is too small, so the scale must be redrawn, not copied.

**The copy has a voice.** Short, dry, kind: "Quiet, self-serve, no setup", "Energy out, chaos contained", "Nothing to explain, nothing to mark", "Earned, and still thinking". Two-beat lines with no selling. Worth keeping for our category lines.

## 7. The wireframe I am building today

Laurie's decisions (3 Dec):
- A **grid with categories**. Categories are picked automatically from what each app says it is.
- **Only two apps show for now: Stremio and Moonlight.**
- **Tiles are text labels only.** No pictures yet.
- An on-device icon restyler comes later. Not now.

```
+--------------------------------------------------------------+
|  couch-graphene                                      12:04   |
|                                                              |
|  WATCH                                                       |
|  +==============+                                            |
|  ||  Stremio   ||   <- focus: solid outline                  |
|  +==============+                                            |
|                                                              |
|  PLAY                                                        |
|  +--------------+                                            |
|  |  Moonlight   |                                            |
|  +--------------+                                            |
+--------------------------------------------------------------+
```

It uses the stick's built-in typeface and three greys. That is deliberate. Your design goes on after it runs and its RAM is measured.

## 8. What I need from you

In this order. Each is small.

1. **A "graphene core" token set** cut from `tokens.json`: at most 8 colours per theme, one typeface, three text sizes, one corner radius, one focus-ring spec. Day theme first.
2. **The first screen as numbers.** For the grid above at 1920x1080: x, y, width and height in pixels for the header, a category label, a tile, the gaps, and the focus ring. A plain table is perfect. I turn it straight into code.
3. **A tag on every effect in the system: `free`, `baked` or `cut`**, using section 4. Where you disagree with section 5, mark it and say what the look loses.
4. **An asset list with a RAM column.** Every picture you want on screen, its pixel size, and its cost from the table in section 4. Home screen total to stay under 4 MB of pictures. Estimate; I will tighten it after measuring.
5. **Still, not looping, versions** of stars and the orb.
6. **A motion section rewritten from section 1b.** The current `motion-language.md` says a hop squashes the creature on landing. Her files do not: bodies stay rigid and the shadow takes the squash. Please correct it, add the hang, the eyes-shut anticipation, the blink length and the per-character blink rates, and check every gesture against the twelve points.
7. **Your view on the five restagings** in section 1b, and on the eyes-at-rest question.

Later, after the wireframe runs: the password-moment storyboard, the Land, the cast on the home screen.

## 9. Not measured yet (do not design around these as facts)

- couch-graphene's own RAM. The 25 MB target is an estimate until the first build runs.
- Graphics-chip memory used by baked pictures on this stick.
- Whether 16-bit colour bands visibly on Laurie's telly.
- Frame times for anything in couch-graphene. I will record them with `dumpsys gfxinfo` and send you the numbers.
- Whether anything can be drawn around BozosCorp's password prompt.
- The five conflicts listed in your handover v3, section 1a. They are Laurie's to settle, not mine.

## 10. House rules

- On screen and in writing the company is "BozosCorp".
- couch-graphene and couch-liber8 are private names. Nothing published carries them, a LAN address, or a file path.
- One recommendation at a time for Laurie. Short. Numbered steps. Say what is measured and what is a guess.
- One writer per artifact. You publish the design system; I never touch it.
