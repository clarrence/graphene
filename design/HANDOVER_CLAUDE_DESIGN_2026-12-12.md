# Handover to the Claude Design project — 12 Dec 2026

From the build side (Claude Code, the gra-phene studio) to the design side (the Claude Design
artifact Laurie started as **couch-liber8**). Paste this whole file into that project. It brings
you from where you left off (2 Dec, the couch-liber8 design system) to today.

## 1. What happened to couch-liber8

The Compose fork is dead and archived. The launcher is now **gra-phene**: plain Java, one Activity,
one Canvas view, **21.6 KB** on a 42 KB budget, on the stick and in daily use. Everything is drawn
in code — there are **no image files, no fonts, no Rive, no Lottie player** in the APK. Zero frames
at rest (one drawing a minute for the clock). Your design system was not wasted: its sensibilities
run through everything below, and its retro work is wanted back (see §5).

## 2. What is built and real (on the stick today)

- **People first.** One screen: WHO'S ON THE COUCH — Dillian (triangle), Leilani (circle),
  Sam (square), Uncle Lol (quarter-circle). Pick a person, get their shelf. The chosen person
  **vanishes from the shelf**; the shelf's colourway says who is on. Laurie: this minimalism is good.
- **Shelves per person.** Rows: WATCH, PLAY, LISTEN, MORE. Tiles are typographic — a word, a drawn
  mark (Stremio clapperboard, YT-updater arrow, Moonlight WASD), no app icons. NTS and Bandcamp
  sit on Uncle Lol's shelf only; the football games on Sam's only.
- **A now-playing line.** "NTS: Channel 1 · playing", age printed when stopped. Play/Pause on the
  remote reaches the playing app. Honest states only — the data's age is always printed.
- **The sky.** Sun and moon on the login screen, weather (Open-Meteo) and river line
  (Wessex Water storm overflows) — "of its place" data, Bristol.
- **Feedback moments** (your storyboard 006, approved): lock, wrong-code, fake lockdown,
  classic login. Eyes act; shapes never squash; hard cut on a jump; one mover at a time;
  long stillness. 208 ms blink. The measured Lottie gestures are the source, never the files.

## 3. The new reference points (Laurie, 12 Dec)

**Teenage Engineering. Elektron. Minimalism. Uncluttered.**

Read for us: instrument, not interface. Every element earns its place or goes. Type does the work
of chrome. A strict grid, generous stillness, one accent at a time. Printed-label confidence —
small caps, exact alignment, no decoration that isn't information. The launcher should feel like
a well-made object you'd find on a shelf next to an OP-1 and a Digitakt: calm, dense with care,
nothing extra. This sits naturally with what's built: the tiles are already words, the brand is
already the motion, the chosen person already disappears rather than being highlighted.

## 4. Hard constraints (every design decision must pass these)

- 1080p fixed, 10-foot room: 26 px minimum text, 7:1 contrast by choice.
- Drawn in framework Java on a Canvas: flat fills, simple geometry, text. Cheap. Large soft
  alpha/blur/glow: dear (your own shine.md "spotlight" warning was right — we draw CPU-only now).
- No asset files. A shape is code. Pixel art could be baked as bytes, but 23 icon PNGs ≈ 13 KB
  would eat two-thirds of the headroom — so retro icons must be *drawn or heavily reduced*.
- Zero frames at rest. Motion is one-shot, never a loop. Input always wins.
- No "Amazon" in on-screen copy. Never fake "live" — print the age of every reading.

## 5. The retro work — found, kept, wanted

Your RetroLauncher strand survives in the archive, intact:

- `_archive/stick-liberation/design/couch-liber8-design-handover/design-system/project/components/RetroLauncher/`
  — spec + preview.html: the console shelf, iridescent **sticker tiles** (light base, hard-edged
  colour band, tilt ≤ 1.2°, icon never rotates), carry-on saves with ages, pad strip,
  "runs well / struggles / unmeasured" per system.
- `…/assets/RetroIcons/` — **23 pixel consoles**, 32×32 RGBA, 1 px black outline, integer scaling
  only (4x/6x/8x), nearest-neighbour, never tinted.
- `…/shine.md` — the three shine levels and the one-shot rules (sticker drift, sheen, glint).

Laurie wants this **reimagined inside gra-phene**: a dazzling 90s peeled-sticker games shelf,
launchable on the stick. The build side is currently specifying the plumbing (spec 013: ROMs and
heavy APKs live on the Shard, fetched on demand, saves protected). Design's half is the shelf
itself, under §4's constraints — which likely means stickers drawn in code (band + outline + a
reduced mark), not the PNG pack as-is. The sticker aesthetic is the point; the pixels are
negotiable.

## 6. What we'd like from the design side next

1. **Tokens at 1080p** — colour (per-person colourways + field + ink), type scale, spacing grid —
   as plain numbers we can hardcode. No CSS variables; a Java constant each.
2. **The moon redesign** (Laurie's ask; the current moon is a placeholder circle-phase drawing).
3. **The retro sticker direction** under §4: one sticker, fully specified (geometry, band stops,
   type, tilt, focus behaviour), that a Canvas can draw.
4. **The TE/Elektron pass**: critique the current screens (screenshots in `001-GrapheneCouch/design/`)
   against §3 — what to remove, align, or quieten.
5. Keep the measured motion rules as law: rigid bodies, eyes act, hard cut on jump, one mover,
   long stillness. Motion specs as numbers (ms, px, easing as a curve we can code), never as files.

## 7. Where the truth lives

- Charter and strands: `001-GrapheneCouch/specs/010-studio.md` · releases: `specs/RELEASES.md`
- Motion law: `design/HANDOVER_DESIGN_GRAPHENE_2026-12-03.md` §1b · moments: `specs/006-feedback-moments.md`
- Budgets: `specs/constitution.md` (42 KB, 0 frames at rest)
- Your old system (archived, mine for sensibility, never ported wholesale):
  `_archive/stick-liberation/design/couch-liber8-design-handover/design-system/project/`
