**Status rule (21 Dec 2026).** Accepted so far: the jewel cases. Everything else new is a proposal until Laurie has seen it on the telly. Every new item below carries one of three marks: **ON THE STICK** (in the build), **ACCEPTED** (her yes), **PROPOSAL** (a design board or film, not agreed).

Read this first. gra-phene is a home screen for one Fire TV Stick 4K in one Bristol living room, read from a sofa three metres away and driven by a remote with arrows and OK. It is drawn in plain Java on one canvas, at 1920 x 1080. Everything here comes from the build on the stick (Release 001, 14 Dec 2026) and from Laurie's own words. Where something is a proposal or a guess, it says so.

## The mission

> A family's telly that knows what day it is outside: small, calm, cute, honest, and so light the stick stays cold.

Laurie accepted this on 13 Dec 2026 ("Yes, keep it"). Test every decision against it, and against her words behind it:

- "We're not just liberating the chips, but we're turning this from an awful endless slot machine into something that breathes and is in the world, is in nature."
- "We don't want it to feel like a casino where you can click anything and do anything."
- "It is in fact just a stick we found outside that has been, as with a mage, suddenly activated ... we hold it and we feel close to nature."
- "The aesthetic really isn't about how can we use gradients, it's how can we mimic the natural world."
- "We are making a cute couch launcher that is light as hell."
- "i want those chips on that firestick the coldest they have been since they were just grains on a beach."
- On the sky: "this needs to WOWwwwww magesty of the universe nature, mother earth."
- "The principles of animation DEFINE this brand."

**The stick's own story** (14 Dec): "This stick is silicon, but this stick is oak. This stick is the inalienable right to drive my pigs into the king's oak trees. The oaks are older than the king, and I will always drive my pigs." And the origin: a wizard whispered to the stick, the carbon became graphene, and the graphene became graphene aerogel. See Lore.

What sits under the mission:

1. **Of its place.** Sun, moon, weather, water and what is in season are real, local and current. The screen should make you feel the day you are actually in.
2. **Not a slot machine.** Few things on screen. No feeds, no posters, no ads. Nothing moves until someone asks.
3. **A cast, not a menu.** Four people are four shapes with eyes. The brand is how they move.
4. **Kids first.** Whatever a child finds is safe and fun for a five-year-old.
5. **Honest.** Old data shows its age. Failure is drawn as failure. Nothing fakes "live".
6. **Light.** Measured in bytes, memory and heat, not in slogans.

## Rules that changed on Laurie's word

Brief v2 (13 Dec) set hard limits. Some have moved since. Follow the right-hand column.

| Was | Now | Her word |
|---|---|---|
| 64 KB ceiling | Soft ceiling 42 MB. Release 001 is 91,765 bytes. RAM, frame time and heat on the stick are not yet measured for it. | "Maybe 42 megabytes is our true ceiling for now." (14 Dec) |
| No image files | Her six pixel console pictures ship (3,235 bytes), on a pale plate, hard edges. Nothing else is a picture. | Spec 039, on her word; the pack is for this private stick only. |
| No shipped fonts | The clock is Space Grotesk 500, trimmed to the digits, the colon and "now" (2,468 bytes). Everything else is the stick's Roboto. | She asked for "a slightly more interesting font" for the time. She is still looking at other faces. |
| Photographs of her sky | Tried, then taken out. Her ten skies are read as light, not shown. | "a bit of a misnomer to just slap on the horizon like that" |
| At rest, zero frames | Zero once idle life ends. For three minutes after the last key, one person blinks every 4 to 8 s (about one frame a second). | Built on her ask for idle animation. **To be confirmed by Laurie.** Heat not measured. |
| Shadows under the people | Off (`SHADOWS = false`). | The names and shadows were "interacting ... feeling a bit awkward". |
| A small moon beside the sun | By day the sun is alone. The moon takes the line once the sun is down. | "just have the sun as the focus" |
| Orange sun disc with rays | A Turner sun: a soft veil with a pale heart, no disc, no rays. | "the God rays feel a little bit cartoony" |

## The cast

Four people, four flat shapes, two eyes each. Use the shape's token name, never a child's name, in anything shared.

| Shape | Colour | Pale | Who |
|---|---|---|---|
| Triangle | `person-triangle` | `person-triangle-pale` | a child |
| Circle | `person-circle` | `person-circle-pale` | a child |
| Square | `person-square` | `person-square-pale` | the parent |
| Quarter-circle | `person-quarter` | `person-quarter-pale` | Uncle Lol (Laurie; in her original series, the teacher) |

- Draw each body as one flat fill: the person's colour when chosen, `body-resting` when someone else is.
- Draw the eyes as tall ovals, `eye-width` x `eye-height`, `eye-gap` apart, in `eye` on a lit body and `ink-muted` on a resting one. Never round dots: "the eyes never match the original" was her complaint until 14 Dec.
- The triangle is half the square, cut corner to corner. It sits on a short side when not chosen and tips up onto its point, right angle uppermost, when chosen (`triangle-tip`). Its eyes sit high and lean about 9 degrees.
- Bodies never squash or stretch. They move, turn and scale evenly. Eyes and shadow act.
- **The truth for the cast is the build and her own films**, never a redrawn sheet (her note, 19 Dec: a drawn cast sheet had eyes "too big and in the wrong place"; it was withdrawn). Flat, never shaded, eyes navy `#0F173E`.
- Eye numbers, from the build, as shares of the 150 px body box: each eye 0.073 wide x 0.180 tall, the pair 0.187 apart. Her films measure the same eye size (0.073 x 0.184). One difference, flagged for her: the circle's eyes sit 0.22 apart in her films against 0.187 in the build.
- **At the fire (ON THE STICK):** seen from behind, flat `#05070B`, no eyes, about 312 to 327 px tall, x centres 175, 505, 1415, 1745, cut by the foot of the screen; the fire at x 960. Picture: `fire-from-behind-night.png` in Screens, a real still from the stick.
- Put each person's name under them in `name`; the chosen one's in a pill of their pale colour with `eye` text.

## Colour

- Lay `field` under everything. The sky's light (see Sky) is drawn over it, never a flat gradient of your own.
- Set all text in `ink`, second lines in `ink-muted`. Both hold 6.6:1 or more on `field` and every panel, in both themes.
- Use a person's colour only for that person: their body, their ring, their tile borders, their pill. A person's colour is never a status colour.
- Use `audio` for music and nothing else.
- Keep `eye` navy in every theme. Light eyes were tried and withdrawn.
- Night is the face. Day exists in code but is off; do not design for it without asking.
- Known weak pair, kept exact from the build: resting eyes (`ink-muted` on `body-resting`) are 2.7:1, under 3:1.

## Type

- **DM Sans for the clock and the UI (ACCEPTED, 19 Dec).** Until it is built, the stick shows Roboto and the clock Space Grotesk; design new work in DM Sans.
- Floor 26 px and 7:1 contrast for anything read from the sofa.
- **Names in the sky: one system, still to be drawn.** Her words: "I never quite managed the magical beautifulness of the text that I was hoping for"; the text is "leaving a lot to be desired". Today there are two (small serif names, a big sans name with an underline and leader). Names must not keep disappearing: a name stays until three more things have been orbited (ON THE STICK). No "at most five names" rule.
- **Star panel (PROPOSAL, spec 049):** DM Sans, name 48 px `#EEF1F6`, four lines at 30 px `#AEB8C9`, panel `#121722` at 92%, at x 1370 to 1830, y 340 to 670.
- Set the time alone in `clock`, as glass (see the Clock card).
- Sizes: `clock` 160, `title` 64, `date` 38, `name` 36, `line` 34, `shelf-line` 28, `label` 28 caps spaced 1.5 px, and nothing under `floor` 26. All at 1920 x 1080.
- Keep text at least `edge` (48 px) from a screen edge. Text never sits on text, a cloud, the sun, the moon or a person (spec 040).

## Words

- Say what is true, short and plain. A five-year-old should follow it read aloud.
- Ages in words: "3 hours ago", never "3 h". Only say an age you know: the switcher's chips count from when the app was opened from gra-phene, because that is all the launcher can know.
- Name the thing, never the company. On screen the stick's maker is never named; in conversation it is BozosCorp.
- Real lines from the build: "back to PC games · 3 hours ago", "Sun up in 15 hours · Moon growing, full in 9 days", "for this stick: not set up", "Not in season. Back in June.", "Shiny ones are in season now.", "December: sprouts, parsnips and leeks. Plant garlic."
- Every lore line comes from one of four wells and can name it (see Lore). Words that wound are changed ("the ashen bundle", on her word).

## Light and the sky

The day line is the sky. A Turner sun, her field's light, the moon in its true phase, clouds, the hours. Read Sky before you touch any of it. Short version:

- The sky is light, not a picture. Her ten skies are read into colours; nothing photographic is shown.
- The sun is the palest place in a warm veil (`sun-low`, `sun-mid`, `sun-high`, `sun-heart`). No disc, no rays, no orange.
- Light answers the weather: thinner under cloud, her overcast sky above 85% cover, none at all on a moonless night, rain on the lens when it is really raining.
- Nothing in the sky moves at rest.

## The clock

The time is the one place glass is used: four flat passes of the same glyphs in `clock` (`clock-shadow`, the five `glass-*` stops at `glass-body`, `glass-upper`, `glass-rim`). Choosing the time shows the word "now". Her word for glass is "sparingly". Do not use it anywhere else without asking. See the Clock card.

## Motion

"The principles of animation DEFINE this brand." Read Motion. The laws:

- Bodies never squash or stretch.
- One mover at a time. The others watch.
- Long stillness. A person starts every motion and it ends in stillness.
- Each shape moves as itself, and wakes as itself.
- Blink 208 ms. Common beat 417 ms. Easing `cubic-bezier(0.7, 0, 0.3, 1)`.
- Fast up, float, drop. Eyes shut, then a dip, before every jump.
- Measured characters: the triangle tries hardest, the circle rehearses, the square saves its effort for one big jump, the quarter-circle barely turns. See the Motion card.

## Signs, tiles and icons

- A tile says what the app is with a sign drawn in code from flat shapes, never the app's own logo. "Empire of Signs": one gesture, in this family's hand.
- What stands now is a stopgap: clapperboard, play screen, four keys, radio mast, record, singing face, ball, sliders. Laurie: "underdeveloped". She likes how the eyes pop onto a chosen sign; she wants icon and tile married into one object, with some depth from one highlight and one shade, at most three fills. Open with design.
- Never put an icon in a tile's corner ("laughable"), and never paste a logo in the middle with the name under it.
- A tile for something absent goes grey and says "not installed" or "not set up". Never pretend.

## Consoles

The one screen with pictures: Laurie's 32 x 32 pixel console icons (`RetroIcons`). See the Consoles card.

- Draw a picture only at 6x (192 px), hard edges, on a pale plate: the era colour (`era-*`) blended 72% toward white, `radius-plate`.
- One card per machine on `consoles-card`, `radius-card`, names in `consoles-ink`, states in `consoles-dim` or the era colour.
- PC classics and The Shard keep drawn signs.
- The pack is for this private stick. Who drew it is not recorded. Never publish it.

## Life: the vegetable basket

In life mode a small woven basket shows the tops of three vegetables in season. Opened, it shows twenty vegetables and fruits a Bristol family knows: those in season glossy (full colour, a white sheen, a soft glow behind), the rest the same shape dull and dark. The panel says the name, which of "Eat now", "Sow now" or "Pick now" is true this month, and one plain tip. Built (`Veg.java`, spec 041). The basket replaced the sticker pile; the design chat's six stickers are not in the build.

## Iconography

- Signs on tiles: drawn in code, flat, stopgap (above).
- Consoles: her pixel pack, six of 23 in use.
- Vegetables: twenty drawings in code, each a different silhouette, glossy or dull.
- Lens drops, the sun, the moon, clouds: drawn in code (see Sky).
- No emoji anywhere.

## Refused, in her words. Never send these back

- Engineer-drawn vegetables: "painfully bad veggies"; vegetables in rows with names and pastel pills.
- Clouds, five times: many see-through circles; "annoying little blobby underhanging bits"; "The Toy Story clouds are getting a bit dull"; eyes on clouds: "a bit lazy"; three rigid pieces: "horrendous". Today: "The clouds still feel a bit uniform compared to reality."
- Tiny icons in a tile's corner: "laughable". Logos in the middle with the name underneath: "you might have missed the idea". Panels with names only.
- Her sky as a photograph on the horizon: "a bit of a misnomer".
- A scene of land with the cast in it: "overkill".
- The moon as plain semicircles: "Semicircles are dull".
- Everything in its own box.
- Her Lottie animations copied in: they inform, they are never built in.
- Eyes that do not match her originals.
- Design work shown before it has been reviewed several times.

## Liked

- The glow left round a chosen play button. The shaped wipes ("they are cooool"). The warm haze on the day line. The chosen person vanishing from their own shelf. The lunar cycle. The landing jump cut. The eyes popping in on a chosen sign. "The life thing is looking amazing now" (14 Dec, before the basket). The Shard's sign. The consoles' drawn machines.

## Since 14 December

What the build and the design chat have added, newest first. Status: **built** (on the stick), **proposed** (a design chat board, waiting on Laurie), **refused**.

- **The friend scene** (built, release 024; dressing proposed 18 Dec). Up three times pushes into the real night sky; a moonlit arch with runes; grandad toad asks "Speak, friend, and enter" and answers by voice, in any language. Proposed: a gently pointed arch, our own nine runes on a 48 grid, 7 slow rays, and a real pixel rainbow behind him in place of the tinted copies (`from-design-chat/2026-12-18-arch-redo.png`, `-rainbow-redo.png`, `-runes.json`).
- **Toads in colour** (proposed). Laurie: "more saturated, vibrant, sexy, magic". Stop lifting them toward pale; three palettes, Moonlit picked: bright greens with shadows that fall into violet (`2026-12-18-toads-palette.png`).
- **The wait** (proposed). While the stick listens and thinks, it shows it, honestly: grandad's bubble shows the sound as pixel columns, then dots, then what he heard; over other apps a navy strip says "listening", "working it out", the words, or "didn't catch that".
- **The globe** (built; look proposed). Lines only, the edge of day from today's sun, 15 cities. Proposed: day side warm and night side cool in the lines themselves, cities a gold dot by day and a blue ring by night; Up opens a list.
- **Imagined skies** (proposed). Skies made between two of her photographs are marked: a filled dot by the time for her photograph, a hollow dot for an imagined one, and a small line saying which. Never "live".
- **The family from behind** (built: two each side, release 022). Black shapes `#05070B`, no eyes; a thin edge of lit air parts overlapping shapes.
- **Sun mode** (built). Up from the people: they become silhouettes the colour of the ground, and after sunset they doze one by one, the square first and the circle last; they wake in the opposite order.
- **The motion system** (written by the code chat, 17 Dec, `design/MOTION_SYSTEM.md`). Seven rules, five curves (E1 strong ease, E2 launch, E3 land, E4 dip, E5 drift) and tokens measured from her TTGI films. Every new motion names its tokens.
- **True days** (next to build). Solstice, meteor nights, the Christmas Eve full moon, the first frost: one glance each, only when the real world says so.
- **Refused since 14 Dec:** iridescent people, the rainbow clock, raindrops on glass, many bokehs, moving bokeh when the view is still, shading the people, the pixel-toad flood on opening an app, the lens light ("just distracting").
- **Hands off:** new moves for the triangle, the square and the quarter-circle. Laurie is animating them herself.

## Since 19 December

Newest first. Read Stargazing for the numbers.

- **Jewel cases (ACCEPTED, 21 Dec).** Games of one series stack as 90s jewel cases and fan out. The one new thing she has said yes to.
- **The games shelf as a room (PROPOSAL).** An illustrated late-90s den with the machines in it. Her ruling: the room's telly shows "a preview of whatever console or game was selected", never a film. The stick has no video player, so previews are pictures for now.
- **Home (direction, hers):** "a bit more 90s in the vibes, like late 90s". Not drawn yet.
- **The comet (ON THE STICK).** Her wispy rainbow comet stays. Add to it, never replace it. A flat green comet was built on 21 Dec and she rejected it on sight; a plain white one in a design film was wrong too.
- **The family on the comet's tail (PROPOSAL).** Tiny beads, no eyes, rainbow light running through them.
- **The unlock (PROPOSAL, direction only).** Her words: "prisms and fractals through broken glasses ... the cracks in the screen are in fact the constellations", "God rays light the distance between the stars". No colour-spiral wash. No toads for now. How the characters animate in is the next thing to work on.
- **The strip (PROPOSAL, liked).** Wordless strip for remote and controller. Next: make fast and slow clearer, a little more retro, a touch of prism.
- **The triangle's scene and letters that move (PROPOSALS, liked).** Boards in `from-design-chat/`, 22 Dec.
- **One spring (ON THE STICK, build 050).** Measured twice from her films. See Motion.
- **The crack is thin lines**, white over a dark shadow with colour running along them. The square pixel rainbow is the toad's rim, a different effect. Do not call one the other.
- **Once per session:** no session flag exists yet; a first-time-only moment needs one. **Cost on the stick is not yet measured** for any of the stargazing proposals; the code chat will measure a mock before anything is built on them.

## Where to read more

- The sections after this one: Lore, Motion, Open questions, Sky, Stargazing.
- The build's own record: `specs/RELEASES.md` (Release 001), `specs/039-look-14-dec-night.md`, `specs/040` to `044`, `specs/LORE_ORIGIN.md`, in the project folder.
- The couch-liber8 kit this system used to hold (Night Post, five themes, Rive, game modes) is kept whole under `archived/`. Spec 025 lists the ideas in it worth bringing back. Do not build from it: it breaks today's rules in the ways spec 025 section 7 names.
