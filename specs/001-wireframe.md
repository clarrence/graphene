# Spec 001: the wireframe

**What it is.** One screen. Laurie's apps as text tiles, grouped under headings the launcher picks itself. The D-pad moves a focus mark. OK opens the app. Back leaves.

**Who it is for.** Laurie on the sofa with the Fire TV remote.

## It is done when

1. It opens on the telly from the stick's app list.
2. It shows Stremio and Moonlight, in the order written in `Apps.java`.
3. Each sits under a heading chosen from what Android says the app is (game, video, other).
4. Left, right, up, down move the focus. The focused tile is unmistakable from the sofa.
5. OK opens the focused app. Back from that app returns here.
6. An app in the list that is not installed shows as a dimmed tile marked "not installed".
7. RAM, frame count at idle and CPU temperature are measured and written down beside the stock home's.

## Not in this spec

Icons, pictures, the cast, any motion, themes, voice, kids mode, taking over the Home button, settings.

## Open questions

- What Android reports as the category for Stremio and Moonlight. Unknown until first run; if both come back "undefined" the headings fall back to one heading, "Apps", and we add a hand-written hint list.
- Colours and sizes are placeholders taken from the Thinking Games teachers page, scaled up for ten feet. The design chat's token table replaces them.
