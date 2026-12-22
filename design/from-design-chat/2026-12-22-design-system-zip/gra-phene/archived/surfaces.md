# The surfaces

All wireframes are 1920x1080 and use sample numbers and sample hostnames. Replace them with real data before anyone trusts a screenshot.

## 1. HOME (Day and Night)

One surface, two themes: `data-theme="day"` from sunrise, `data-theme="home"` (Night) from sunset. The Night Post is the wallpaper in both. Five tiles (320x180, 32px gaps) sit in the lower third: Game Mode, Kids, Apps, Network, Voice server. The orb docks top right at 160px. A ticker line under the tiles prints the last caught call and its age. Nothing here may claim a state it has not measured.

- Tile text: `title` plus one honest line in `label` (a count, or an age).
- Every live value prints its age and greys past 30 minutes (LiveStamp).
- Focus: ring plus 1.08 scale. No other chrome.
- The sky: the sun on its real arc by day, the moon and at most 40 stars at night, calendar symbols on the arc (Sky, SkyPath).
- The land answers the focused app (Sky, AppAmbient).

## 2. GAME MODE: GROWN-UPS

`data-theme="retro"`. The console shelf, grown up. See Game modes.

- Systems shelf: one icon per system from the 21-system pack, 6x on a 256px sticker, six per row. Two rows plus a peek of the third so it is clear it scrolls.
- Carry on: the last three games, each with its save's age printed.
- A PC streaming tile that says the host's real state in words.
- A pad strip: which pad, its battery, and the reading's age.
- Focus: ring, scale 1.08, bloom sprite.
- A shelf with no games: hide it by default. Show it under "All systems" with the icon at `ghost` opacity and the label "No games".
- Your own dumps only. No source links, no store, no scraping.

## 3. KIDS mode (for Dill, around 4)

`data-theme="kids"`. A walled garden: allow-list only, no store, no settings, no voice exit.

**Three targets, and resist the pile** (three excellent calm things beat twenty). A grown-up picks which three show, from four:
1. **Games** (opens Game Mode: Kids).
2. **Draw** (one creative thing).
3. **Post sorters** (the kid-safe data toy: little creatures sorting the post into "keep" and "bin"). It is the Night Post for children, framed as helpers, not surveillance. No hostnames on screen.
4. **Sounds and letters** (offline phonics and numbers).

Three 400px targets, 64px gaps, `kid-label` under each, `dur-kid` motion. The cast are the guides: every creature's eyes look at the focused target and the lead creature hops to stand under it, one hop per move.

**Leaving:** a hidden long-press, never voice and no PIN (your handover v2). The sketch is hold Menu for 3 seconds. There is no hint on the child's screen; the key is shown in the grown-up Settings only.

## 4. GAME MODE: KIDS

`data-theme="arcade"`. In from the Games target on KIDS, out with Back to KIDS. See Game modes.

- "Who's playing?": the four cast creatures are the players.
- Three cartridges across (400px targets, 64px gaps), pixel icons at 8x, labels in `kid-label`.
- Play time drawn as blocks (one block = 5 minutes) and printed in words.
- No scores, streaks, loot or rewards for playing longer.

## 5. ICON SWITCHER

A creative toy, not a setting. Pick a skin and every liber8 tile re-skins at once: iridescent, hand-drawn, 1-bit, Dill's crayon set. Skins are packs you draw (six icons each: Game Mode, Kids, Apps, Network, Voice, Settings).

**Honest limit, drawn on the screen:** it re-skins liber8's own grid only. Other launchers' icons and Amazon's Home are not ours, and the screen says so.
