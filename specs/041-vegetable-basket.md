# 041: the vegetable basket (life mode)

Status: built as `app/src/tv/graphene/Veg.java`, **not wired in** (the lead engineer wires it into `GridView`).
Seen on the virtual telly through a throwaway test app (`tools/veg_sheet.sh`). Not on the stick.

## What

In life mode a small woven basket sits minimised, with the tops of three vegetables that are in season now
peeping out. Pressed, it opens into a panel: every vegetable in a grid, the ones in season drawn glossy (full
colour, a wet white sheen, a soft glow behind), the rest the same shape in dull, darker colours. The remote moves
a ring over the grid; for the chosen one the panel says its name, which of "Eat now / Sow now (or Plant now) /
Pick now" is true this month (or "Not in season. Back in June."), and one plain tip. One line for the month is
also offered for anywhere else that wants it ("December: sprouts, parsnips and leeks. Plant garlic.").

## Why (Laurie, 14 Dec 2026)

> "in life mode, [we] have somehow forgotten our in-season vegetables. Please go back to the drawing board with
> that, because your choice of icons was bad. Perhaps you could just show all the vegetables and have a glossy,
> wonderful highlight on the ones that are in season. And that's a part of life mode, which starts sort of
> minimized as a vegetable basket, but when you click on it, it pops open and shows a full fleshed out in-season
> veg, what to plant, what to harvest, general tips. And yeah, did you know that there is an entire Commons
> bookshelf that you can lean on to infuse this launcher with knowledge?"

Place: Bristol, south-west England (mild, wet, outdoor growing). Audience: one family with a five-year-old, so
plain words, no Latin, no variety names.

## Acceptance checks

1. 18 to 20 vegetables and fruits a UK family knows, each with three 12-bit month masks (bit 0 = January):
   EAT (in season in the UK, fresh or from store), SOW (sow or plant), PICK (harvest), and a tip under 60 characters.
2. API: `count()`, `name(v)`, `eat(v, m)`, `sow(v, m)`, `pick(v, m)`, `tip(v)`, `columns()`, `line(m)`,
   `draw(...)`, `basket(...)`, `open(...)`.
3. Every drawing is a different silhouette, recognisable at 96 px from three metres, checked by eye on the
   virtual telly at 96 px and 192 px, glossy and muted, on the launcher's dark background `#15191D`.
4. No allocation inside the draw methods (static Paint, Path, RectF only; `line()` builds each month once and caches it).
5. `open()`: text never under 26 px, nothing overlaps, nothing leaves the given rectangle (clipped as a backstop).
6. `line(m)` is at most 70 characters for all twelve months.
7. Mask sanity, read from a printed table: nothing sown outdoors in December except garlic (and bare-root trees
   and crowns, which are planted while dormant); nothing picked in winter that is a summer crop.
8. Compiles against `android.jar` (API 35) with `-source 8 -target 8`.

## Plan

- One self-contained class `Veg` (package-private, final, static). No other launcher class used, so the lead can
  wire it in with three calls: `Veg.basket` on the life screen, `Veg.open` when pressed, `Veg.columns()` for the
  remote's left/right/up/down.
- Drawings are flat shapes in a unit box (0..1) under `save / translate / scale / restore`. A `col()` filter turns
  every colour into its muted twin when not glossy, so each vegetable is drawn by one piece of code.
- Glossy = full colour + a curved white sheen (alpha 110) upper-left + one bright dot. In the panel a faint glow
  disc sits behind each glossy one ("wonderful highlight").
- The panel is side-by-side (grid left, words right) when wide, stacked when tall.

## Tasks

- [x] T1 Read the bookshelf, `Season.java`, `Lore.java`; pick the twenty.
- [x] T2 Write this spec, with a source for each fact.
- [x] T3 Write `Veg.java`.
- [x] T4 Compile against `android.jar`.
- [x] T5 Test app `tv.vegsheet` on the virtual telly, screenshots read by eye, drawings fixed until distinct.
- [x] T6 Print the month table and read it for nonsense.
- [x] T7 Save sheets: `design/shots-2026-12-13/v42-vegetables-sheet.png`, `v43-vegetable-panel.png`.
- [ ] T8 (lead engineer) Wire into `GridView` life mode; remote moves `chosen` by 1 and by `columns()`.

## The bookshelf: what was there

The bookshelf's books are at `/Volumes/WorkDrive-2TB/Dropbox/Documents/The Commons Bookshelf/` (the folder named in
the brief, `/Volumes/OWC-SSD/claude dumping/commons-bookshelf/`, holds the download scripts and URL lists that point
there). Read only. Many growing titles are **empty placeholder files (0 bytes)**, so could not be read:
`Food/seasonal_food_guide.pdf`, `Food/Growing-Year-Round.pdf`, `Food/getting_started_on_your_allotment.pdf`,
`Food/Organic/Organic_Vegetable_Gardening-*.pdf`, `Food/Urban-Salad-Tipsheet.pdf`. The best seasonal source would
have been `seasonal_food_guide.pdf`; worth fetching again.

Readable and used:
- `https:/library.uniteddiversity.coop:80/Food/Food_Facts/Carrot Fashion - Food Facts.pdf` (Sustain/SAFE, 1999):
  carrots "can be sown from February maturing from June onwards ... as late as August"; maincrop "harvested around
  October-November"; against carrot fly, "Delay sowing until early June."
- `.../Food/Food_Facts/Salad Days - Food Facts.pdf` (Sustain, 1999): UK lettuce growing table April to September;
  imports dominate "between November and May"; cut-and-come-again lettuces "can then be harvested repeatedly".
- `.../Food/Food_Facts/How Green are our Apples - Food Facts.pdf` (SAFE, 1999): Bramleys are stored "up until the
  next picking season begins in July/August".
- `.../Food/Organic/Organic_Fruit_Growing.pdf`: apple cultivars ripen from the end of July to early October.
- `Permaculture/CompanionPlantingGuide.doc`, `Permaculture/Companion_Planting_Chart.pdf`: read; nothing about months,
  not used in the data.
- `.../Food/Food_Production_and_Processing/cold_storage_fruits_vegetables.pdf`: storage temperatures only; supports
  "from store" for apples, cabbage, carrots, potatoes in principle; no months.

Everything else is ordinary southern-England kitchen-garden knowledge (the kind on any seed packet or allotment
calendar), marked "general knowledge". Where I was unsure I left a month out rather than add it.

## The twenty, with sources

Months: J F M A M J J A S O N D. "Sow" includes planting (sets, tubers, cloves, crowns, trees, plants out).

| # | Name | Eat | Sow / plant | Pick | Tip | Source |
|---|---|---|---|---|---|---|
| 0 | Carrot | Jun-Mar | Mar-Jul | Jun-Nov | Sow in early June to dodge the carrot fly. | bookshelf: Carrot Fashion (sow Feb-Aug, harvest from June, maincrop Oct-Nov, tip); outdoor Mar-Jul and winter eating from store: general knowledge |
| 1 | Parsnip | Oct-Mar | Mar-May | Oct-Mar | Sweeter after a frost. Slow to sprout: be patient. | general knowledge |
| 2 | Beetroot | Jun-Jan | Apr-Jul | Jun-Oct | Pick them small for the sweetest taste. | general knowledge |
| 3 | Potato | Jun-Mar | Mar-Apr | Jun-Oct | Sprout seed potatoes on a light sill first. | general knowledge; cold_storage (stores cold) |
| 4 | Onion | Jul-Mar | Mar-Apr, Sep-Oct | Jun-Sep | Dry them in the sun before you store them. | general knowledge |
| 5 | Garlic | Jun-Jan | Oct-Dec, Feb | Jun-Aug | Needs a cold winter to split into cloves. | general knowledge |
| 6 | Leek | Sep-Mar | Mar-Jun (sow, then plant out) | Sep-Mar | Plant in deep holes for long white stems. | general knowledge |
| 7 | Cabbage | all year | Mar-Aug | all year | Net them, or caterpillars eat the leaves. | general knowledge (spring, summer, autumn and winter kinds) |
| 8 | Brussels sprout | Oct-Feb | Mar-Apr | Oct-Feb | Pick from the bottom of the stalk up. | general knowledge |
| 9 | Lettuce | May-Oct | Mar-Aug | May-Oct | Cut-and-come-again kinds grow back after picking. | bookshelf: Salad Days (UK season, tip); exact months general knowledge |
| 10 | Pea | Jun-Aug | Mar-Jun | Jun-Aug | Eat them straight from the pod! | general knowledge |
| 11 | Broad bean | Jun-Jul | Feb-Apr, Oct-Nov | Jun-Jul | Pinch out the tips to keep blackfly away. | general knowledge |
| 12 | Courgette | Jul-Oct | Apr-Jun (indoors, then out) | Jul-Oct | Pick them small and often, or they turn to marrows. | general knowledge |
| 13 | Squash | Sep-Jan | Apr-Jun (indoors, then out) | Sep-Oct | Harden the skin in the sun, then it keeps for months. | general knowledge |
| 14 | Tomato | Jul-Oct | Feb-May (indoors, then out) | Jul-Oct | Pinch out the side shoots on tall kinds. | general knowledge |
| 15 | Sweetcorn | Aug-Sep | Apr-Jun | Aug-Sep | Plant in a block, not a row, so wind spreads pollen. | general knowledge |
| 16 | Apple | Aug-Mar | Nov-Mar (bare-root trees) | Aug-Oct | Ripe when it comes away with a gentle twist. | bookshelf: Organic_Fruit_Growing (ripening end July to early October), How Green are our Apples (stored apples); home storage to March: general knowledge |
| 17 | Strawberry | Jun-Aug | Mar-Apr, Aug-Sep (plants) | Jun-Aug | Straw under the berries keeps them clean and dry. | general knowledge |
| 18 | Rhubarb | Feb-Jul | Nov-Mar (crowns) | Apr-Jul | Eat the stalks, never the leaves: they are poisonous. | general knowledge (Feb-Mar is forced rhubarb; `Season.java` already lists it in February) |
| 19 | Blackberry | Aug-Sep | (not sown: found in hedges) | Aug-Sep | Pick the dark shiny ones; red ones are not ripe. | general knowledge; a foraged fruit |

Kale is left out on purpose: next to cabbage, sprouts and lettuce it would be a fourth round green leafy shape,
and the brief asks that none look like another. Runner beans are left out for the same reason (a fourth long
green pod beside pea, broad bean and courgette); sweetcorn and blackberry take their places.

## Checked by the test (14 Dec 2026)

- Compiles: `javac -source 8 -target 8` against `platforms/android-35/android.jar`, then d8; `Veg.class` 18.5 KB
  unshrunk (R8 will cut it). Source 34.9 KB.
- Seen on the virtual telly (1920 x 1032 usable), software drawing as on the stick: every vegetable glossy and muted
  at 96 px and 192 px, baskets for December and June at 96/192/300 px, the panel side-by-side (December, sprouts;
  June, strawberry) and stacked (December, strawberry: "Not in season. Back in June."). Sheets:
  `design/shots-2026-12-13/v42-vegetables-sheet.png`, `v43-vegetable-panel.png`.
- Fixed after looking: the apple was green with a hard red oval that read as a cut (now a plain green eating apple,
  clearly not the tomato); rhubarb's leaf was a cluster of balls that read as broccoli (now one crinkly fan on long
  pink stalks); the month line said "Plant apples" (now "Plant apple trees", "Plant onion sets", "rhubarb crowns").
- Month table read by eye: December sowing is garlic only, plus dormant apple trees and rhubarb crowns; no summer
  crop is picked in winter. All twelve lines 44 to 64 characters. All tips 31 to 53 characters.
- Lines: Jan "sprouts, parsnips and leeks. Plant apple trees." ... Jun "broad beans, garlic and peas. Sow courgettes."
  ... Dec "sprouts, parsnips and leeks. Plant garlic."

Least happy: rhubarb muted still reads a little like a small tree; courgette is small in its cell (long thin shape
on a slant); the panel's glow disc is plain, not yet "wonderful". Unverified: anything on the stick (not run there);
how 26 px text reads at three metres on the real telly.
