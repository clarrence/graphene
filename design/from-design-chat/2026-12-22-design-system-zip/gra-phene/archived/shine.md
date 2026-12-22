# Shine

Laurie, 2 Dec: "iridescence shimmers and spotlights on all prototype now and trim back for the firestick later." So the prototype is generous on purpose, and every effect below is tagged with the level that keeps it. The prototype's bar has a **Shine** button that steps through the three levels.

## The three levels

| Level | What it is for | What it keeps |
|---|---|---|
| **Full** | The browser prototype, demos, the deck. | Everything below. |
| **Stick-safe** | The first build on the Fire TV Stick. | Only sprites, UV scrolls and one-shot sweeps: rung 1 of the GPU ladder. |
| **Off** | Calm households, and the fallback if frame times fail. | Flat tiles, the solid focus ring, nothing else. |

Nothing here has been measured on the stick. "Stick-safe" is the design's best guess from the ladder, not a result.

## Every effect, and where it is trimmed

| Effect | Where | Full | Stick-safe | How it is built |
|---|---|---|---|---|
| Iridescent stickers | Both game modes | yes | yes | The four `iri-*` stops as one pre-baked band. At rest it is still. |
| Sticker drift | The focused sticker | yes | yes | The band slides once across the sticker (a UV scroll), 2.4 s, then stops. |
| Sheen | Whatever takes focus: stickers, home tiles, Kids targets, Carry on cards | yes | yes | One bar crosses once, about half a second. |
| Pixel glint | The controller itself | yes | yes | A diagonal band, white then mint then pink, cut to the icon's own outline and moved in whole art pixels. A second small sprite per icon. |
| Pad bob | The focused controller | yes | yes | Two frames, one art pixel up and back, twice. Never smoothed. |
| Shelf sparkle | Game shelves while idle | yes | yes | One glint at a time wanders the visible stickers. Six, then the shelf is still until the next press. |
| Wordmark glint | GAME MODE, as the screen opens | yes | yes | One pass of three flat stripes, then plain ink again. |
| Land sheen | Home, as the land rearranges | yes | yes | A sheen crosses each shape once as it settles. |
| Spotlight | Every screen, behind the focus | yes | **no** | A soft pool of light that travels with the focus. A large soft alpha quad: the dear thing on this GPU. |
| Ring glow | Every screen | yes | **no** | Outside the solid ring, a glow turns through the four stops. A blurred shadow, and it loops. |
| Sun corona | Home and front door by day | yes | **no** | A thin iridescent ring turning slowly round the sun. It loops. |
| Moon halo, coloured stars | Night | yes | **no** | A ring that changes stop; some stars take the four stops. |

## Rules that hold at every level

- **The focus ring stays solid.** The gap of field colour and the solid band never animate; glow only ever sits outside them.
- **The spotlight lives behind everything**: behind the land, the sky and every word. It never sits on top of text.
- **Text contrast on the spotlight's brightest point** (computed, not eyeballed): main text 7.6:1 or better, secondary text 5.5:1 or better, in every theme. The stale-data grey would fall to 3.9:1 there, so stale readings are not placed under the focus.
- **Pixel art stays on its grid.** Glints and bobs move in whole art pixels (6px at 6x, 8px at 8x).
- **Input always wins, Calm wins over shine.** Calm stops every loop and every sweep. The system's reduced-motion setting does the same.
- **Honest still.** Shine is decoration. No reading, state or label is carried by a shimmer.

## What this replaces

- "Iridescence never sits behind text" and "restrained on the grown-ups' shelf" were the rules until 2 Dec. They remain the rule for **Stick-safe**; **Full** relaxes them as above.
- The sticker gradient is not the blurred colour wash that was torn out of version 1: it is a hard-edged band on a small tile, and it only slides.
