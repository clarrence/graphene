# The world's names in the stargazing sky: short copy for design

22 Dec 2026. Full spec with every source: `specs/053-world-sky-names.md`. The table everything is made from: `specs/053-world-sky-names.tsv`.

## What it is

When a star's card arrives in stargazing, one extra line sits under the name: who calls it what, and what that means.

- `to the Boorong, Warepil: the wedge-tailed eagle` (Sirius)
- `in Belarus, the Pleiades, Kurki: the Hens` (Alcyone)
- `in Mongolia, the Plough, Doloon Burkhan: the Seven Buddhas`

**It is built and switched off** (`SkyNames.WORLD_NAMES = false`). Laurie switches it on. Not on the stick.

## What design needs to know

- **265 lines for 82 bodies** (stars, the six joined shapes, the Pleiades, the Moon and the five planets). 23 sources.
- **One line per visit.** Each time a card arrives it shows the next line in its list, then holds still. No motion, no flicker; the line changes only on arrival.
- **A star in a shape takes turns** between its own lines and the shape's (Deneb shows Deneb's, then the Swan's).
- **Size of a line:** at most two drawn lines of 46 letters, in the card's existing small type (26 px floor). A line breaks after the colon when both halves fit.
- **Depth:** at most four lines under a name. When a world line is present, the last lore line gives way.
- **The Western lore stays.** The world line is added, never swapped in.
- **Letters with marks** are in use (ā, ī, ṛ, ḥ, ǔ, é, õ, ‘). The first pass rendered correctly on a virtual telly; the second pass's new letters were not looked at.
- **Picture:** `specs/qa-world-names-2026-12-22/card-alcyone.jpg` (first pass).

## The wording rule

`to the [people], [name]: [meaning]`, or `in [country or language], ...` where the source names only a country or a language. Where a star sits inside a bigger figure the line says `part of` or `across`. No line claims an age or an origin.

## Stories that turn up in more than one place (good material for motion or copy)

- The Pleiades as girls or children (Boorong, Blackfoot), as a hen with chicks (Belarus, Macedonia, Romania), as a season marker (Swahili, Namaqua Khoikhoi).
- Orion's belt as three in a row: hunters, ski runners, zebras, pigs, mowers, saints, Marias.
- The Plough as seven people, a cart, a caribou, a fishing net, a snake.
- The Swan as a cross (Belarus, Romania, Sardinia) or a ford across the sky river (China, Korea).
- The Pole Star as the one that stays: nail, golden stake, sky support, never moves.

These are what the checked lines show side by side. Claims that they share one ancient root are scholars' hypotheses and are not printed.

## Limits

- Every name and meaning was found on its cited page by a script anyone can rerun; that proves the page says it, not that the page is right.
- Left out on purpose: sacred or restricted knowledge, files whose licence gives permission to one project only (Kamilaroi, the Arabic story files), sources that lump many peoples together (Siberian, Tupi-Guarani), anything found only on Wikipedia. Māori and Welsh are still missing for want of a good source.
- **Private stick only for now.** Several sources are share-alike or state no licence; credits and open questions are in the spec and must be settled before any of this is shown in public.
