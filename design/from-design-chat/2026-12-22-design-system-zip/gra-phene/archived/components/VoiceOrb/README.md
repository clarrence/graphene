The voice orb has six states, each with its own colour, motion and a caption in words.

**You provide:** the state, and the mic level if available.

- Idle is docked at 160px top right. The overlay is a 960x580 panel with a 240px orb and a `body-lg` caption.
- Never show colour alone: every state has a caption. Failed and offline never animate beyond the single nudge.
- Offline is a hollow dashed ring. Mic refused is a slashed ring with the word "off".
- Nothing flashes faster than 3 times a second.
- Rive inputs when rebuilt: Number `state` 0 to 5, Number `level` 0 to 100, Boolean `calm`, Trigger `shimmer` (one sweep on state change).
