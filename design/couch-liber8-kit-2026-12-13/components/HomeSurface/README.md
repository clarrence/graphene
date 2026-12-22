HOME is one surface in two themes, Day and Night: the Night Post as wallpaper with five honest tiles and the orb docked top right.

**You provide:** the live call stream (hostname, class, size), tile counts, and the age of every live value.

- `data-theme="day"` from sunrise, `data-theme="home"` (Night, with stars) from sunset. One `dur-screen` cross-fade, never mid-press.
- Five 320x180 tiles, 32px gaps, left edge at `safe-x`. Tile text is `tile-ink`.
- Focus is the `focus-ring` plus scale 1.08. Nothing else.
- Every live value prints its age (see LiveStamp). Past 30 minutes it is `ink-stale` and says "old".
- Do not add badges, banners or iridescent stickers here. Stickers belong to the game modes.
- The sky (SkyPath) and the land that answers the focused app (AppAmbient) live above the horizon. No text is drawn on either.
- Rive inputs when rebuilt: tile `focused`, `pressed`, `stale`.
