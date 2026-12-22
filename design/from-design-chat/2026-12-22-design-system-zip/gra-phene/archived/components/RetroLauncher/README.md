Game Mode: Grown-ups is the console shelf, grown up: carry on, the host's real state, the pad strip, and one pixel icon per system on an iridescent sticker tile.

**You provide:** the system list with a game count each, the last three saves with their times, the streaming host's state and when it was read, the connected pad and its battery, and the 32x32 icons from the RetroIcons group.

- Wrap in `data-theme="retro"` (the id is unchanged; the name is Game Mode: Grown-ups).
- Carry on: three saves, each with its age printed ("saved 3 days ago"). Never "recent" without an age.
- PC streaming tile: the host's state in words ("asleep", or "awake, 14 ms") and the reading's age.
- Pad strip, top right: the controller chip (REMOTE, PAD, PHONE), the pad's name and battery with the reading's age, and hint pills that match the device. No pad: say so and show the remote mapping.
- Shelf: sticker tile 256px, icon at 6x (192px), nearest-neighbour, centred. The sticker may tilt up to 1.2 degrees. The icon never rotates and is never smoothed.
- Each system carries "runs well", "struggles" or "unmeasured". Only a measurement changes it.
- Focus: ring, scale 1.08, bloom sprite. The focused system's full name shows once above the shelf in `retro-title`.
- Type: the wordmark in `retro-display` is the only pixel type. System tags and counts are `retro-label`, titles `retro-title`, all Atkinson. See Game mode type.
- Hide shelves with no games by default. Under "All systems" show the icon at `ghost` opacity and the label "No games".
- Your own dumps only: no source links, no store.
