# Graphene core: asks 1 and 2

*From the design chat, Thu 3 Dec 2026. Answers asks 1 and 2 of `HANDOVER_DESIGN_GRAPHENE_2026-12-03.md`. All pixel values are for a 1920x1080 canvas. Two pictures come with this note; they are a browser render of these numbers, not the stick.*

**Status of each number:** colours are copied from the design system's `tokens.json`. Contrast ratios are computed (WCAG formula). Layout numbers are new, drawn once in a browser and looked at. Nothing here has been on the stick.

## Ask 1: the core token set

### Colours (8 per theme)

| Token | Day | Night | Used for |
|---|---|---|---|
| `field` | `#e6edf3` | `#0a0d12` | Whole-screen background |
| `tile` | `#f8fafc` | `#121722` | Tile fill at rest |
| `tile_focus` | `#ffffff` | `#1c2433` | Tile fill when focused |
| `ink` | `#0f1722` | `#eef1f6` | All main text |
| `ink_muted` | `#44536a` | `#aeb8c9` | Category labels |
| `line` | `#6b7a90` | `#5d6b85` | 2 px tile border at rest |
| `focus` | `#1e1e4e` | `#ffd166` | Focus ring, and the focused tile's border |
| `accent` | `#e6580f` | `#f27332` | One accent (the circle's orange). Shapes only, never text |

Computed contrast:

| Pair | Day | Night |
|---|---|---|
| ink on field | 15.2 | 17.2 |
| ink on tile | 17.2 | 15.8 |
| ink on tile_focus | 18.0 | 13.7 |
| ink_muted on field | 6.6 | 9.7 |
| line on field | 3.7 | 3.6 |
| focus on field | 13.2 | 13.5 |
| accent on field | 3.1 | 6.7 |

`accent` by Day is 3.1, enough for a shape and not for text. That is why it is shapes only.

### Type

- **One typeface:** Atkinson Hyperlegible Next, Regular (400) and Bold (700). Two files, both OFL, in the design zip under `design-system/project/fonts/`. The wireframe can stay on the stick's built-in face; these sizes still apply.
- **Three sizes:**

| Name | Size / line height | Weight | Used for |
|---|---|---|---|
| `title` | 44 / 56 | 700 (clock: 400) | App name, clock |
| `tile` | 36 / 50 | 700 | Tile label |
| `label` | 28 / 36 | 700, capitals, +1.5 px tracking | Category label |

28 px is the floor. Nothing smaller goes on screen.

### Shape

- **One corner radius:** 16 px (tiles).
- **Border:** 2 px, `line` at rest, `focus` when focused.

### Focus ring

- One rounded-rectangle **stroke**, colour `focus`, width 6 px.
- Its rectangle is the tile's rectangle grown by 9 px on every side, corner radius 25 px.
- That leaves a 6 px gap of field between tile and ring. The gap is not drawn; the field shows through.
- Move time between tiles: `clamp(9 x sqrt(distance in px), 140, 417)` ms, curve `cubic-bezier(0.7, 0, 0.3, 1)`. One tile sideways (352 px) is 169 ms. One row down (304 px) is 157 ms.
- **Recommendation for the wireframe: ring only, no 1.08 tile scale.** With the scale, the ring on a first-column tile reaches 25 px outside the safe area. Add the scale later, after it is seen on Laurie's telly.

## Ask 2: the first screen as numbers

Safe area: x 96 to 1824, y 54 to 1026 (the inner 90%).

| Element | x | y | Width | Height | Notes |
|---|---|---|---|---|---|
| App name | 96 | 54 | text | 56 | `title` 700, left aligned |
| Clock | right edge at 1824 | 54 | text | 56 | `title` 400, right aligned |
| Category label, row 1 | 96 | 158 | text | 36 | `label`, colour `ink_muted` |
| Tile, row 1, column 1 | 96 | 226 | 320 | 180 | radius 16, 2 px border |
| Tile label | tile x + 24 | centred in tile height | max 272 | 50 | `tile`; cut with "…" past 272 px |
| Focus ring | tile x - 12 | tile y - 12 | 344 | 204 | outer edge of the 6 px stroke |

| Spacing | Value |
|---|---|
| Header bottom to first category label | 48 |
| Category label bottom to its tiles | 32 |
| Tile to tile, sideways | 32 (column pitch 352) |
| Tile bottom to next category label | 56 |
| Row pitch (label top to next label top) | 304 |
| Columns | 5 (5 x 320 + 4 x 32 = 1728, the safe width exactly) |

Row positions that follow from this:

| Row | Label y | Tile y | Tile bottom |
|---|---|---|---|
| 1 | 158 | 226 | 406 |
| 2 | 462 | 530 | 710 |
| 3 | 766 | 834 | 1014 |

Three rows fit. The ring on row 3 ends at y 1026, exactly the safe edge.

**Label fit, measured in a browser at 36 px Bold:** "Stremio" 131 px, "Moonlight" 170, "Prime Video" 207, "Disney+ Hotstar" 270. So about 15 ordinary characters fit in 272 px. Measure again on the stick with the real font call before trusting it.

## Tiles on the first screen (Laurie, 3 Dec, 18:13)

Three tiles, one per row. Nothing else shows for now.

| Row | Tile | Opens |
|---|---|---|
| WATCH | Stremio | Stremio |
| PLAY | Moonlight | Moonlight |
| MORE | Settings | BozosCorp's own system settings screen, not a settings screen of ours |

- **Settings target is unverified.** The standard Android way is the intent action `android.settings.SETTINGS`. Whether this stick honours it, or needs BozosCorp's own settings activity named directly, needs one test over ADB.
- **Later, not now:** something that automatically removes BozosCorp apps when they respawn. No screen is designed for it yet.

## What I checked, and what I did not

- **Checked:** rendered Day and Night at 1920x1080 and looked at both. The ring clears the category label above it by 20 px. Nothing overlaps.
- **Not checked:** the stick, the stick's built-in typeface, overscan on Laurie's telly, the app name (shown as "GrapheneCouch" as a placeholder until Laurie settles it).

## Design opinions, for Laurie

- **Keep the ring, even if "lit shape" focus comes in later.** A colour change alone is a weak signal across a room.
- **The TTGI palette as the Day starting point** is not folded in here. These are the existing design-system colours, which already share its navy. That swap waits on the ownership question.
