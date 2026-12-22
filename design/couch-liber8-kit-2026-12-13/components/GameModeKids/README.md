Game Mode: Kids is the children's game shelf: pick a buddy, three cartridges, and play time that is drawn and said.

**You provide:** the allowed games (three show at once), the play window a grown-up set, the minutes left, and which pads are connected.

- Wrap in `data-theme="arcade"`. In from the Games target on KIDS; Back returns to KIDS.
- Step 1, "Who's playing?": the four cast creatures. A second pad joining adds a second buddy.
- Step 2: three cartridges across, 400px (`kid-tile`), `space-7` gaps, `radius-kid`, pack icons at 8x = 256px, nearest-neighbour. Labels in `kid-label`.
- The buddy sits bottom-left with the `guide` class: eyes follow the focused game, one hop per move, a pop when a game starts, a yawn at 5 minutes.
- Time: one block = 5 minutes, plus the words ("20 minutes left"). At 5 minutes a "Last go" banner in `warn`. At 0 no game can be started.
- Do not promise to interrupt a running game: that needs an overlay permission and is unmeasured (flag 17).
- Pixel type: the wordmark in `arcade-display` only. Everything else is Atkinson.
- Shimmer: on focus the sweep crosses the whole sticker once (`dur-shimmer`). The cartridge's label strip is the only iridescence at rest.
- No scores, streaks, loot or rewards for playing longer.
