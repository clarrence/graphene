# Design brief: the vegetable stickers (13 Dec 2026)

For the design studio. Written by the code instance after Laurie said of the code-drawn vegetables: "painfully bad veggies.. handover to design?" The engineer stops drawing vegetables here. This is yours.

## What Laurie wants (her words, 13 Dec 2026)

- "a pile of really cute stickers in the bottom left-hand corner"
- "We don't need parsnips written on parsnips. We need to just find a better icon for it."
- "the words should only be visible when we navigate down to the vegetables, because ideally we'd see what they are without"
- "Maybe the pastel pill comes up when the name comes up and it animates in smoothly"
- Of the first tries: "pretty weird and anemic and boxed in". Of the recoloured line icons: "dont love the colourways at all but the lines are fine".
- The wider aim: "we're turning this from an awful endless slot machine into something that breathes and is in the world, is in nature."

## What is needed

**25 stickers**, one per item, each readable at ten feet with no word on it:

leeks, kale, parsnips, purple sprouting, rhubarb, watercress, asparagus, radishes, spring onions, broad beans, elderflower, strawberries, peas, raspberries, runner beans, courgettes, sweetcorn, blackberries, plums, apples, damsons, pears, squash, Brussels sprouts, quinces.

Three show at a time (the month's harvest; two in some months). December shows parsnips, kale and Brussels sprouts, so those three first.

## How a sticker reaches the stick (so you can design to it)

- Draw each as an SVG on a square artboard. Any size; it is scaled.
- Each sticker is **at most three flat colours**: a line colour, and one or two fills. No gradients, no strokes with width (outline your strokes), no text, no effects.
- Put the line shapes in one `<path>` filled `#333333`. Put each colour fill in its own `<path>` with its own fill colour. That is how the 25 SVG Repo icons Laurie picked are built, and `tools/veg_bake.py` already reads that form.
- The baker turns curves into short straight edges on an 86-step grid. Fine detail under about 1/40 of the width is lost. Bold shapes survive; hairlines and tiny dots do not.
- Cost: about 100 to 200 bytes a sticker as built today. The whole launcher must stay under 64 KB and is at 42 KB, so 25 stickers fit.
- The launcher adds the white die-cut edge, the soft shadow and the tilt itself. Do not draw those. If you want a different edge (thicker, coloured, none), say so in words.

## What exists today (a stand-in, not a direction)

- Laurie's 25 picked icons, untouched, with credit: `design/veg-icons/source/` (SVG Repo licence; `ATTRIBUTION.txt`).
- Recoloured in the launcher's palette, night and day: `design/veg-icons/night/`, `design/veg-icons/day/`, sheet `design/veg-icons/sheet.png`. She did not love the colourways.
- Eleven of them are baked in and worn by the nearest vegetable (a carrot stands in for a parsnip, a lettuce for a sprout). The other fourteen use a code drawing. That mismatch is most of why it reads badly.
- Pictures of the stand-in: `design/shots-2026-12-13/v7-sticker-crop.png` (pile, one chosen), `v5-life-crop.png` (the earlier pastel-pill rows she rejected).

## The colours you have

Night ink `#EEF1F6`, day ink `#0F1722`, navy `#0F173E` (the cast's eyes). The four people: gold `#FFB900`, orange `#EE5A22`, lime `#AAEA49`, blue `#2A85FF`. Audio violet `#A78BFF`. You may propose a vegetable palette of your own: the engineer's soft rose `#E8506A` was a guess.

## Behaviour already built (yours to change in words)

- The pile sits loose at bottom left of the life view, each sticker tilted (-12, 9, -5 degrees).
- Left and right walk along the stickers. The chosen one straightens, lifts 26 px, grows to 1.18, and its name opens above it on a pill of its own colour, over 260 ms.
- Nothing moves at rest.

## What to send back

1. The SVGs, one per vegetable, named by the list above.
2. One line each if the baker's rules cost you something you needed.
3. Anything about the pile itself: order, overlap, tilt, edge, whether the cards beside it (moon, water, list, calendar) should also lose their boxes. Laurie: "The widget approach of having everything in its own box is fine for now, but it's not how I'd imagine it."

Laurie is also collecting more icons from SVG Repo (emoticons, character expressions, cartoon food, animals) for the vegetables and for the children's side. Those arrive separately.
