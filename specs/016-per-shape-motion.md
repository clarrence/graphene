# 016 — per-shape motion (S6)

*13 Dec 2026. Bronze batch: storyboard numbers, then code, two reviewers.*

## Storyboard

The four cast shapes already have their own colours and eye positions. Now each moves
differently: a different blink rate, a different wall response, and a different hop weight.

### Blink rates (from the measured Lottie medians, spec 010 §7)

| Person | Shape | Blink interval | Character |
|---|---|---|---|
| Dillian | triangle | ~5.0 s | alert, curious |
| Leilani | circle | ~2.4 s | lively, quick |
| Sam | square | ~6.6 s | steady, calm |
| Uncle Lol | quarter-circle | ~5.8 s | watchful |

**Rule:** after the focus-move blink ends, one idle blink is scheduled at the shape's rate.
If a key arrives before it fires, the timer cancels — the new moment replaces it. If the
idle blink fires, it plays the 208 ms blink and schedules no further one. Zero draws at rest:
the worst case is one extra 208 ms blink (5 frames) after the last key, then silence.

### Hop height (the person is picked, or they carry on)

| Shape | Height factor | Character |
|---|---|---|
| triangle | 0.42 × body | light, lifts easily |
| circle | 0.36 × body | the current default, bouncy |
| square | 0.28 × body | heavy, grounded |
| quarter-circle | 0.33 × body | solid but willing |

### Wall bump (focus hits the edge)

| Shape | Lean px (login) / lookX px (shelf) | Character |
|---|---|---|
| triangle | 10 / LOOK | tips a little further |
| circle | 8 / LOOK | the current default |
| square | 5 / LOOK×0.6 | barely registers |
| quarter-circle | 7 / LOOK×0.8 | nudges |

### Nope (the app would not open)

Each shape's crouch depth varies:
- triangle: 22 px (deeper, the point dips)
- circle: 18 px (default)
- square: 14 px (doesn't bend much)
- quarter-circle: 16 px

## QA checklist

- [ ] Each shape blinks at its own rate after focus arrives (count on the virtual telly)
- [ ] At rest 20 s after the last idle blink: 0 drawings
- [ ] Telly test 10/10
- [ ] Hop heights visibly differ on the login screen
- [ ] Wall bump on the login screen: triangle tips more, square barely moves
- [ ] APK size delta recorded
- [ ] No allocation in onDraw (code read)
