# Long passages

Until now the launcher used one-second gestures. These are long stretches of Laurie's own choreography, baked out of her Lottie files and played on the launcher's own cast.

## The four passages

| id | Name | Source file | Frames (24fps) | Length | What happens |
|---|---|---|---|---|---|
| `leapfrog` | Leapfrog | Teachers_Masthead_v5.json | 108 to 340 | 9.7 s | The triangle winds up and somersaults (one full turn, 1.7 body-heights up). The circle ducks, then answers with a jump (0.8). The leaf turns to watch. The square leans in. |
| `standing` | Standing about | Teachers_Masthead_v5.json | 384 to 864 | 20.0 s | All four shift their weight, sway a few degrees and blink, each on its own clock. |
| `watch` | Keeping watch | Kids_Masthead_v4.json | 456 to 936 | 20.0 s | Nobody moves. Eyes wander, catch each other and blink. |
| `bounce` | Bounce and lean | Parents_Masthead_v5.json | 144 to 344 | 8.3 s | The circle bounces on the spot (0.3) and looks across. The square tips 12 degrees towards it and settles. Circle and square only. |

## Where they play

| Screen | Order | Who |
|---|---|---|
| Front door | leapfrog, watch, standing | Square, leaf, triangle; the Guest outline dances the circle's part; the sun borrows the circle's eyes only |
| Game Mode: Kids, "Who's playing?" | leapfrog, bounce, watch | All four |
| Kids | standing, watch | The line-up of four (calm passages only: the jumps would reach the labels) |
| Game Mode: Kids shelf | standing, watch | The one buddy |
| HOME, Game Mode: Grown-ups | none | |

## Rules

- **They wait.** A passage starts only after 4 s with no input. Then 6 s of rest, then the next. At most three in a row, then everything settles and nothing is drawn until somebody presses something.
- **Input always wins.** Any press hands the eyes back at once and brings the bodies home inside 250ms (measured: gone within 290ms including the test's own wait). A press never waits for a passage. A somersault cut short finishes the short way round.
- **Calm turns them off.** So does the system's reduced-motion setting (that path is written, not exercised in the tests).
- **The one-second gestures stay** for direct feedback: hop, pop, excite, eyes to the focus.
- **Nobody covers text or the focus mark or leaves the safe area.** Checked pose by pose, see below.
- **A floor.** Her comps have no floor; the launcher does. Nobody sinks more than 6 units (4px on a 200px creature) below their own feet.
- Eyes stay navy. No new colours. Transform only.

## How it was baked

1. Bake: lottie-web renders the file in headless Chrome (SVG renderer); for every frame it reads each layer's matrix in comp space and its local bounding box. No hand-copied keys.
2. Derive: per creature, per frame: centre, turn, scale, shadow scale, where the eyes sit on the face, how open they are. Lengths are in units of the square's side (237), so they scale to any size.
3. Cut and thin: cuts the passages, makes every value relative to the pose at the passage's first frame, then drops every sample a straight line already explains (tolerance under 1px, 0.4 degrees). The result is one small tracks file.
4. Contact sheets were made: the contact sheets the passages were chosen from.

The launcher gets motion only: time, travel, turn, shadow, eyes. None of her artwork and no Lottie player is in it.

## Size

- Tracks file: 14.7 KB for 58 seconds of motion (three passages for four creatures, one for two).
- Player and hooks: 8.3 KB added to the prototype. Total added: about 23 KB.

## Checked

- Pose scan: 2,497 poses (every passage on every screen that plays it, 12 a second, plus the door at midsummer and at night, and Kids with the lead at the far left). Against the shapes' real outlines: 0 px outside the safe area, 0 px over any text, 0 px over the focus ring, 0 px of one creature over another. On the door and the pick screen the focus mark is the pill round the name; the scan counts the name's box, and the floor rule leaves 20px clear above the pill's outline.
- Real-time test: starts after 4 s idle; moves in real time; a key press mid-somersault ends it with no transform left; three play, then it settles; Calm stops it; HOME never plays one. No console errors.
- Looked at mid-passage screenshots on the door (day and night), the pick screen and Kids.

## Not carried over, and why

- **The circle's roll.** In her file its eyes orbit off the face behind a matte. Here they close as they reach the edge instead.
- **Eye shapes beyond a blink** (the squint lines, the tilt) and the leaf's own outline change.
- **Tumble in and build the tower, Into the slots** (Kids masthead, 0 to 18 s) and **The triangle takes the stairs** (Kids steps): each travels three to five body-heights to particular places. There is no room for that on a telly screen full of labels. They need their own scene.
- Her Teachers triangle is drawn 18% larger than the launcher's; travel is measured against the square, so the launcher's triangle jumps the same distance, not 18% further.

## Not verified

- Cost on the stick. This is a browser prototype; on the stick these would be Rive timelines. Unmeasured.
- How a 10-second passage reads from the couch.
- Ownership: the source files sit in a folder that looks like a client job (`2026-TTGI`, also under `WaterMelon_Laurie/26051_Carina_TTGI_Laurie`). Laurie should confirm the choreography is hers to reuse before this is shown or published.
