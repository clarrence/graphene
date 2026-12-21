# December's three stickers: parsnips, kale, Brussels sprouts

*From the design chat, 13 Dec 2026. Answers Package 1 of brief v2 (the in-season stickers), December first. For the life view. Three of the 25; the other 22 are not drawn.*

## Files

| File | What it is |
|---|---|
| `2026-12-13-sticker-parsnips.svg`, `-kale.svg`, `-brussels-sprouts.svg` | The three stickers, built to the sticker brief's file rules |
| `2026-12-13-december-stickers-on-screen.png` | The pile on the real life view (plate: `v7-stickers.png`, with the old three painted out) |
| `2026-12-13-december-stickers-before-after-small.png` | The build's pile and this one side by side at a third of the size, roughly what the sofa sees |
| `2026-12-13-december-stickers-sheet.png` | Each sticker as drawn (left) and as a dot-to-dot baker reduces it (right), on night and day fields |

## What changed, in plain words

- **Line.** Same family as Laurie's picked icons (one even line, round ends), but heavier: 1/20 of the sticker's width instead of about 1/31, so it holds at three metres and survives the 86-step grid.
- **Colour.** Each sticker is a navy line and two flat fills. The fills are filled in, so nothing is a pale outline on a white edge.
- **Shapes.** The kale is one curly leaf with a broad pale rib, not a tree. The sprouts are a heap of three tiny cabbages, not one lettuce. The parsnip is fat at the shoulder and cream, so it is not a carrot.
- **Size.** About 1.6 times bigger than the build's, and they overlap.

## Colours

| Sticker | Line | Fill 1 | Fill 2 |
|---|---|---|---|
| Parsnips | `#333333` in the file (the launcher draws it navy `#0F173E`) | body `#F3E3B3` | leaves `#6FB04A` |
| Kale | same | leaf `#2F7D4F` | rib, veins and stub `#9BD67F` |
| Brussels sprouts | same | sprouts `#A9DA82` | outer leaves `#6FB04A` |

Five fill colours across the three. `#6FB04A` is shared on purpose, so the set holds together.

## File rules, as asked

- Square artboard, `viewBox="0 0 200 200"`. Each drawing is scaled to sit 8 units inside the edge.
- One `<path>` filled `#333333` holds every line, already outlined (no stroke widths). Each fill is its own `<path>`. Fills come first, the line path last.
- No gradients, text, effects or strokes.
- No die-cut edge, shadow or tilt in the files.

## The pile on screen (1920 x 1080)

Back to front. "Size" is the sticker's own artboard on screen, before the launcher adds its edge.

| Order | Sticker | Centre x, y | Size | Tilt |
|---|---|---|---|---|
| Back | Kale | 226, 736 | 191 px | -9 degrees |
| Middle | Brussels sprouts | 334, 836 | 164 px | +9 degrees |
| Front | Parsnips | 162, 852 | 189 px | -4 degrees |

- White edge: 9 units on the 200 artboard (about 9 px at this size), colour `#F8FAFC`. A little thinner than the build's.
- Shadow in the picture: the edge shape again, 5 px right and 9 px down, `#05070A` at 55%. Flat, no blur. The launcher's own shadow is fine instead.
- The pile stays left of x = 430, so it never touches the moon card.
- Chosen behaviour is unchanged: straighten, lift, grow to 1.18, name on its pill.

## For the baker

- **Simplify before snapping to the grid.** Snapping every point of my curves gave about 500 corners a sticker and a crumbly edge. Simplifying first (tolerance 1.4 units on the 200 artboard, about 0.6 of a grid step) gives 90 corners for the parsnips, 143 for the kale and 142 for the sprouts, with a clean cut-paper edge. The right half of the sheet shows that result.
- **Cost, as an estimate:** at two bytes a corner that is roughly 180 to 290 bytes a sticker. That is above the 100 to 200 the brief quotes. Unmeasured; the engineer's baker will give the real figure.
- **What the outline rule costs:** more than half of those corners are the two sides of the line. If the baker could take a centre line with one width, each sticker would need about half as many.

## Rules for the other 22, so they are one family

1. Line weight 10 on a 200 artboard, round ends and joins, one weight throughout. Small inner marks may drop to 8.
2. A navy line and two flat fills. Fill the shapes in.
3. The vegetable fills the artboard. No circle, badge or frame behind it.
4. One telling detail each, drawn big. Leave out seeds, shine and fine veins.
5. Nothing narrower than 6 units, or the grid eats it.
6. Tilt belongs to the pile, not the drawing, except long things (parsnip, leek, asparagus), which lie on a diagonal.

## How it was checked

- Six rounds. Thrown away: a kale that read as a tree; three sprouts arranged like a cartoon mouse's head; one large sprout that read as a cabbage; sprouts on a stalk, twice, which read as grapes and then as a pineapple.
- Looked at as drawn, as baked, on the real screen, and at a third of the size.
- Against brief v2's ten lines: it passes 1 to 9. On line 10 (would I put it in my portfolio): yes for the parsnips and the kale. The sprouts are the least sure of the three.

## What is a guess

- That a five-year-old names them. Nobody has been asked. I expect "leaf" for the kale and "green balls" for the sprouts.
- The byte cost.
- How they look on the real telly, and in the day theme. Only the night plate was used.
- That the launcher's edge and shadow will look like the ones in the picture.
