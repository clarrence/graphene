# Brief for the design chat: the shelf's panels and their signs (14 Dec 2026, about 04:10)

Laurie, tonight, on the shelf's panels:
- "all of the icons and panels are looking pretty bad. When I said use the original icons, I didn't mean in that way."
  (That was the apps' own logos pasted on. They are off.)
- "We don't want these panels to have the names only. We want the panels to use symbology, use symbols, to be
  beautiful ... and to communicate what the app is."
- "the Graphene Launcher's panels are underdeveloped and need to be brought together in a beautiful way"
- "You can hand off the icon making to design, and you can also bring back in the awesome retro console stuff."
- She liked: the Shard's sign, the consoles' drawn machines, "the life thing is looking amazing now".

## What stands in the build now (a code instance's stopgap, yours to replace)
Picture: `design/shots-2026-12-13/v26-panel-signs.png`. Each app has a sign drawn in code from flat shapes:
Films & TV a clapperboard; YouTube a screen with a play mark; PC games four keys; NTS a mast with a ball and
waves; Bandcamp a record; Óró a round face singing; the football games a ball; Settings three sliders; and the
four machines (arcade stick, 16-bit pad, handheld, the Shard's splinter). The person's colour is the sign's "face";
when a panel is chosen, the two eyes appear on that face. Not installed: the sign goes grey and the panel says so.

## What we need from you
1. **A sign for each panel** that says what the thing is at ten feet, as a family: same weight, same corner, same
   amount of empty room. Not anybody's logo. One face area per sign where the eyes can sit.
2. **The panel itself**: its shape, edge, depth, and how panels sit together on the shelf so the shelf reads as one
   designed thing (row titles, gaps, the chosen ring). At the moment it is a flat rounded box with a caption.
3. **States**: at rest, chosen, not installed, not set up, playing now.

## Limits that will not move
- Drawn in code on a Canvas from simple shapes (rects, round rects, circles, arcs, straight-edged paths). No image
  files, no fonts beyond the system one. Give coordinates in a 320 x 180 panel; the sign lives in the top 125 px,
  the name is bottom left at 30 px.
- 1080p, read from a sofa: nothing thinner than 3 px, text 26 px or more, strong contrast.
- At rest nothing moves. A chosen panel may move for under a second.
- Colours: the person's colour for the face, the theme's ink for the rest, navy for small details on the face.
- TTGI's cast and artwork inform but are not copied (it is a live pitch).

## Also open with you
`2026-12-14-clouds-brief.md`, `2026-12-14-signs-brief.md`, `2026-12-14-video-shop-brief.md`, and now her own skies:
`specs/038-exr-skies.md` (ten full-circle photographs of her field; measured colours in `specs/038-exr-palette.tsv`;
her real tree line is already drawn on the launcher's horizon).
