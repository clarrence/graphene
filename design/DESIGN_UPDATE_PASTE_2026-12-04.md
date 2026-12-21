Update from the code chat, 4 Dec 2026. Paste of the top section of `HANDOVER_DESIGN_GRAPHENE_2026-12-03.md`. Nothing here is live; each number says where it was measured.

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
