# Game modes

Two of them. They are the only place pixel type lives (Game mode type), and the only place iridescence sits at rest.

| | Game Mode: Kids | Game Mode: Grown-ups |
|---|---|---|
| Theme | `data-theme="arcade"` | `data-theme="retro"` |
| Feel | brighter, bigger pixels, playful | deeper, finer, restrained |
| Icons | 8x = 256px | 6x = 192px |
| Wordmark | `arcade-display` 110px | `retro-display` 88px |
| Shine | iridescent stickers, a sheen and a pixel glint on focus | the same, on smaller stickers (see Shine) |
| The cast | the players and the guides | absent from the shelf |

## Game Mode: Kids

- **In:** the Games target on KIDS. **Out:** Back, to KIDS. Leaving KIDS itself is still the hidden long-press.
- **1. "Who's playing?"** The four cast creatures are the players. Pick a buddy. A second pad joining adds a second buddy.
- **The buddy** sits bottom-left, looks at the focused game, hops when focus moves and pops when a game starts.
- **2. Three cartridges across:** 400px targets, `space-7` gaps, pixel icons at 8x, the label in `kid-label` (Atkinson).
- **Time is drawn and said.** A grown-up sets a play window. One block = 5 minutes, and the words say it too: "20 minutes left".
- **At 5 minutes** the buddy yawns and a "Last go" banner shows.
- **At 0** the launcher stops offering games. Whether it can interrupt a running game on Fire OS is unmeasured (flag 17), so nothing here promises it.
- **No scores, streaks, loot or rewards for playing longer.** Nothing counts up.
- **Shimmer is generous:** on focus the iridescent sweep crosses the whole sticker once (`dur-shimmer`). A pre-baked sprite with a UV scroll, no shader.

## Game Mode: Grown-ups

- **The shelf:** one pixel icon per system at 6x on an iridescent sticker tile. All 21 systems in the pack, six in view; the shelf slides to keep the focus in view and the next one peeks.
- **Carry on:** the last three games, each with its save's age printed ("saved 3 days ago"). Never the word "recent" without an age.
- **PC streaming tile:** says the host's real state in words: "asleep", or "awake, 14 ms, measured 12 s ago".
- **Pad strip:** which pad is connected and its battery, with the reading's age. No pad: it says so and shows the remote mapping.
- **An honest label on every system:** "runs well", "struggles" or "unmeasured". Only a measurement changes it. Until one exists, every system says "unmeasured".
- **Shiny, by request (2 Dec):** iridescent stickers at rest, a sheen and a pixel glint when focus lands, a glint that wanders the shelf while it waits. Levels and trims are in Shine. An optional pre-baked scanline tile at 8% (a sprite, not a shader).
- **Titles and tags are Atkinson.** The focused system's name is `retro-title`; system tags and counts are `retro-label`. Pixel type is the wordmark.
- **Your own dumps only.** No source links, no store.

## What both share

- One focus model (Input). A pad is first-class; the remote does everything a pad does.
- The sound palette, unchanged: one pentatonic note per button.
- Empty shelves hide by default. "No games found :(" is the empty state.
- Samples: every count, save age and reading in the previews is a sample. Replace them before anyone trusts a screenshot.
