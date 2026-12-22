The cast is liber8's identity: circle, square, triangle and leaf, each with two pill eyes on a ground ellipse.

**You provide:** which creature (`who`), its eye state, and the gesture to play. In Rive these are the inputs of the `cast` state machine (see Rive map).

- Colours: `cast-circle`, `cast-square`, `cast-tri`, `cast-leaf`, eyes `cast-eye`, shadow `cast-ground`, background shapes `cast-ghost`. Bodies are per theme: deeper by Day, the bright originals at Night, in Kids and in the game modes. Eyes are navy in every theme.
- **Guides.** In KIDS and Game Mode: Kids add the `guide` class and set `--lx` / `--ly` (up to 9px) so the eyes look at the focused target; the lead creature hops to stand under it, one hop per move (see KidsMode, GameModeKids).
- Embedding: the creature `svg` carries `overflow="visible"`, because a hop, a pop and the landing shadow all leave the 300-unit box. Never clip it.
- Gestures: press, pop, excite, hop, bob, wiggle, trace. Timings and curves in Motion language; all measured from your Lotties.
- Eyes tell the truth: open, look (listening or thinking), closed (asleep, offline), crossed (failed). Always with words too.
- Never a status colour, never on HOME tiles, game-mode stickers or in the Night Post field.
- Light: flat fills, no blend modes, no clipping, everything settles. At most 2 animating on HOME, 4 on KIDS, Game Mode: Kids and the front door. Under calm: no wiggle, bob or hop.