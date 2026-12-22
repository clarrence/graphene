# Accessibility

Written for a telly across the room and a remote in one hand. Lines marked **unverified** describe Fire OS behaviour I have not tested on your stick.

## Size

Sizes are 1080p px. The UI is laid out at 960x540dp, so 2px = 1sp.

| Use | Style | px | sp |
|---|---|---|---|
| Any sentence | `body` | 36 | 18. The floor for sentences. |
| Overlay captions | `body-lg` | 40 | 20 |
| Labels, hints | `label` | 28 | 14 |
| The smallest thing anyone must read | `caption`, `data-name`, `data-age` | 28 | 14. The absolute floor. |

- `caption` and `data-name` were 26px. They were raised to 28px on 2 Dec so nothing sits under 14sp. `body` went from 32 to 36 and `body-lg` from 36 to 40.
- Set text in sp in the app, not px, so the system font scale can enlarge it. How far Fire OS scales, and whether it reflows your layouts, is **unverified**.
- These floors are working numbers from the 2px = 1sp sum, not a quoted standard (flag 21).

## Contrast

- Text 7:1 on its ground, status text 4.5:1, rings, borders, particles, orbs and cast bodies 3:1, in all five themes. The table is in the README.
- No status is colour alone: each has a word or a shape. Success is blue, failure rose-red.
- No text is ever drawn on the land or the sky, so their colours never sit behind words.
- Pixel type is kept off anything that is read (Game mode type).

## VoiceView (the Fire TV screen reader)

- Every focusable gets a `contentDescription` that says what it is and its state: "Network. 412 calls, 387 caught. Counted 12 seconds ago."
- Ages are spoken in whole words: "42 minutes old", never "42 m".
- The cast is decoration unless it carries state. Then the state is in the description: "Voice server, asleep."
- Calendar symbols on the sky speak their time, and their title only after OK.
- Game Mode: Kids time blocks are one element: "20 minutes left."
- The Night Post canvas is one element with a summary ("12 calls drifting, 3 caught in the last minute"), not 64 elements.
- Focus order follows the D-pad order exactly. Nothing is reachable by VoiceView that the D-pad cannot reach, and the other way round.
- How VoiceView announces a custom Canvas or Rive view is **unverified**: test the orb first.

## Screen Magnifier

- Nothing that matters sits outside the safe area (`safe-x`, `safe-y`).
- The focus ring is 12px of ring and gap (16px on KIDS and Game Mode: Kids), so it survives magnification and stays visible at the edge of a magnified view.
- Whether the magnifier follows liber8's sliding ring sprite or needs real view focus is **unverified**. Move real focus as well as the sprite.

## Text Banner

- Text Banner shows the focused item's text in a fixed box for people with a narrow field of vision. It reads from the focused view's text and description, so the `contentDescription` above serves it too. **Unverified** on your stick.

## Motion and sound

- Calm (reduced motion) is one switch: the field freezes, stars stop, the land cuts to place, no wiggle, bob or hop, pops at half size. Previews honour `prefers-reduced-motion`.
- Nothing flashes faster than 3 times a second. The land waits for focus to rest before it moves.
- Every sound has a visible twin. A master mute and quiet hours are in Settings.

## Input

- Everything works from the D-pad alone: no pointer, no stick, no long text, no voice needed.
- No timed presses on grown-up surfaces. The one long-press (leaving KIDS) is hidden on purpose and has no time pressure.
- The controller chip and hints name the device in use, in words.
