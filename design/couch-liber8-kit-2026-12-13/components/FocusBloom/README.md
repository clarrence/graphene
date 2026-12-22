FocusBloom is the focus behaviour: a ring that slides and a tile that grows.

**You provide:** the focused tile.

- Ring slides one tile step in `dur-focus-move` 140ms on `ease-snap`. A longer jump takes 140ms x the square root of (distance / one step), capped at `dur-beat` 417ms.
- Tile grows in `dur-bloom-in` 200ms, `ease-settle`. Scale 1.08 (1.05 on KIDS, 600ms).
- The game modes add a bloom sprite, never a blur. Game Mode: Kids sweeps the whole sticker.
- By Day the ring is navy; at Night yellow; white and thicker on KIDS and Game Mode: Kids.
- D-pad repeat must retarget mid-flight, never queue, and keep the ring's speed.
- A 6px iridescent edge sweep plays once under the ring when focus arrives (`dur-shimmer` 500ms). Never behind text.
- Rive inputs when rebuilt: Boolean `focused`, Boolean `pressed`, Trigger `shimmer`.
