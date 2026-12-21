# Toads in colour, and the friend scene (package 1c)

From the design chat, 18 Dec 2026, 13:xx.
- Laurie's ask: "the colour palette of the frogs themselves when overlaid, to be more saturated, vibrant, sexy, magic".
- Package 1c in `2026-12-18-ear-globe-imagined-brief.md`.

Boards: `2026-12-18-toads-palette.png`, `2026-12-18-runes.png`. Rune strokes: `2026-12-18-runes.json`.

## 1. Toad colours (for Laurie to pick)
**First, set `LIFT` to 0.** The lift toward warm pale `#FFF6D8` is what is washing them out. If they need to stand off the dark, give them light round them (the glow), not paler paint.

Three palettes, as `pal()` rows in `Bonk.java` (keys g body, d dark, l belly, y eyes). Rows: 0 grandad, 1 and 2 the other toads.

| | Row | g | d | l | y |
|---|---|---|---|---|---|
| **A Jewel** | 0 | `#22C55E` | `#0E6B3B` | `#F5E66B` | `#FFC21A` |
| | 1 | `#12C9A8` | `#08665E` | `#B8F5D8` | `#FFD93B` |
| | 2 | `#E0A21A` | `#8A4E0C` | `#FFE7A0` | `#FFF27A` |
| **B Moonlit (my pick)** | 0 | `#5BEA4B` | `#5A35B8` | `#E4FFB8` | `#FFD84A` |
| | 1 | `#3FE0C8` | `#3B2F9E` | `#D6FFF4` | `#FFE45C` |
| | 2 | `#C8E83A` | `#6A2FA0` | `#FBFFC8` | `#FFB43A` |
| **C Poison-dart** | 0 | `#7CFF2E` | `#1E7A18` | `#FFF06A` | `#FF4FA8` |
| | 1 | `#00D2FF` | `#0A4FA8` | `#FFF26B` | dark eyes |
| | 2 | `#FF8A1F` | `#9A2A0A` | `#FFE45C` | dark eyes |

- **Why B:** bright greens, with shadows that fall into violet instead of darker green. Against a violet-blue night sky that reads as moonlight and magic. It also carries a soft violet glow behind each toad (radius 0.85 of its width, 28%).
- **A** is the most like real toads, just jewel-bright.
- **C** is loudest; its pink and dark eyes change their faces, so it's the riskiest.
- Grandad's other keys: keep `s` `#E6ECFF` and `h` `#FF8A1F`.
- All three: still flat colour blocks. The boil's colour shift "a hair" stays, but shift lightness by at most 4%, so they don't fizz.

## 2. The runes
Nine glyphs of our own on a 48 grid, for the 15 letters of "pedo mellon a minno":
- Consonants are a stem with a pointed leaf (p, d), a tall stem with a curl (l), or bowls hung from a beam (m with two, n with one). Each beam ends in a small curl.
- Vowels are small low marks: e a wave, o a loop with a tail, a a chevron, i a tick.
- Not traced from the Moria door. They avoid the shapes of any published script that I know of (low confidence: I can't search every script).
- **Format** (`runes.json`): `line x1 y1 x2 y2`; `arc cx cy r from to`, in degrees clockwise from 3 o'clock.
- **On the arch:** 67 px tall (scale 1.4), each centred on the band's middle radius and turned to face out, along 130° of arc. Stroke 3.2 px `#BFD6FF`, under a 12 px glow at 18%.

## 3. The door
- **Shape:** keep the round-topped arch. Two lines, 3 px outer and 2.5 px inner, about 100 px apart, with the runes between them. The legs stop at the ground: no sill.
- **Star:** one five-point star above the keystone, 24 px, `#EAF2FF`. It breathes 6% over 4 s (E5), only until the word is said.
- **On the word "friend":**
  1. The runes light one by one, left to right, 60 ms apart (D). Each goes from 18% to 100% glow over 300 ms (E1).
  2. When the last one lights, the space inside the arch fills from the bottom up with pale moonlight (`#DDE8FF`, rising to 60%), 900 ms, E2.
  3. Hold 300 ms. Then the arch's lines thin and fade, 600 ms, E3, while the globe rises in the opening and grows to its own size, 1,200 ms, E1.
- **Cost:** about 40 short strokes and one clipped gradient. No full-screen layer.

## 4. Grandad's majesty
- **Rays:** 7, not 11. Each a thin wedge 3° wide, `#FFF4D6`, 22% at the root fading to 0 by 760 px. They turn as one, 1° every 2 s (D): slow enough to feel, not watch. Lighter, because there are fewer of them and they are thinner.
- **Halo:** keep, one soft disc, radius 300, 33% at the centre.
- **Rainbow:** cut the two rings of tinted copies; at ten feet they read as a blurred, misregistered edge.
  - Instead, a pixel rainbow: a one-grandad-pixel border round his outline, each block a hue, the hues stepping one block round on his 8 fps beat for 1.5 s, then fading out over 500 ms.
  - It's crisp, it belongs to his pixel world, and it ends still.
- **Wand tap:** the star goes white for one frame, then back through gold, 250 ms.

## 5. The boil
- 3 drawings shown 4 times a second (every 2 frames of his 8). Nudge only the outer edge blocks, by a quarter of a block at most. Never the eyes, never the belly.
- That reads as breathing at ten feet. At 3 a second it may look stuck; above 6 it fizzes. G: check on the stick.

## 6. The clues
Each under 60 characters; each more revealing than the last.
1. Hrrm. Some doors open to a word, not a hand.
2. Push it all you like. It is waiting to be spoken to.
3. The writing on the arch is an invitation, not a lock.
4. Read it slowly: the door tells you what to say.
5. You carry the listening button. The door needs it.
6. Pedo mellon a minno. Old words, kind ones.
7. Pedo means speak. Minno means enter. And mellon?
8. Mellon is what you call someone you are glad to see.
9. Not a stranger. Not a foe. The other one.
10. It is not a question to answer. It is a word to say.
11. A word that sounds like summer fruit in the old tongue.
12. Any tongue will do: amigo, ami, ffrind, rafiki.
13. Speak the second word on the arch, in your own words.
14. Hold the button, and greet the door as a pal.
15. Hold the microphone button, and say: friend.

- Clue 6 quotes the phrase as the brief already does.
- Clue 11's "summer fruit" points at "mellon"; it's the same idea as your clue 9, so cut it if it feels too close.

## 7. Sounds
In words, for the Shard to make.
- **The door appears:** a low sine pad on D, rising a fifth over 2.3 s with the push-in, plus faint glass harmonics as each rune catches. Very quiet.
- **A clue:** three plucked notes, rising, a soft harp or Dexed bell, 180 ms apart, ending on a fifth. A different starting note for each clue, climbing a scale over the 15.
- **The rainbow:** a quick upward shimmer, eight notes in 1.5 s on his 8 fps beat (one per hue step), a pentatonic run, with the last note ringing.
- **The door opening:** each rune a tiny bell on its 60 ms; the fill a widening, airy chord (Surge, slow attack, D major add 9) over 900 ms; the globe arriving on one low warm note that decays over 3 s.
- **After all of it:** silence.

## Not done
- Nothing seen moving or heard. I could not read `Friend.java`'s drawing code in full, only the clues and colours.

## 8. The arch, redone (13:20)
Board: `2026-12-18-arch-redo.png`. This replaces section 3's shape; the timings there stand.

**Shape: a gently pointed arch, not a round one**
- Each side is an arc whose centre sits K = 0.25 of the half-width across the middle. Radius (1 + K) x half-width. The two arcs meet at the middle.
- Outer half-width 230, inner 166 (band 64). Spring line y 600 (was 560), ground y 1004, middle x 960.
- Apex: y = 600 − 1.2247 x 230 = 318.
- In code: left arc centred (960 + 57.5, 600), radius 287.5, from 180° to 258.5°; right arc centred (960 − 57.5, 600), from 281.5° to 360°. Inner arch the same with 166.

**Lines**
- Outer 3 px at 90%, inner 2.5 px at 75%, both `#CCDDFF`, each over a 16 px glow at 16%.
- A capital at each springer: an 18 px tick outward on the outer line, a 14 px tick inward on the inner.
- A ground line 2 px at 55%, 26 px past each leg.

**Runes**
- Along the band's middle curve (half-width 198), spaced by arc length with 6% margins at each end.
- 46 px tall (scale 0.95), each turned to the curve.
- Unlit: 3 px stroke at 60% over a 9 px glow at 18%. Lit: 100% over a 9 px glow at 48%.

**Star:** 22 px, 54 px above the apex. It grows to 26 px as the runes light.

**The sequence:** runes light (60 ms apart, 300 ms each, E1), moonlight rises inside (900 ms, E2), hold 300 ms, lines fade (600 ms, E3) as the globe rises in the opening (1,200 ms, E1).

**What I didn't change:** grandad, the rays, the bubble. The old arch is painted out of the plate by its own geometry, so a faint smear of its legs may show on the board.

## 9. Grandad's rainbow, redone (13:50)
This replaces section 4's rainbow. Board: `2026-12-18-rainbow-redo.png`. Laurie: the tinted-copy halo "is bad". Cut it.

**Pick A: a real rainbow behind him.**
- Seven bands, red `#FF4D4D`, orange `#FF9A2E`, yellow `#FFE23A`, green `#5BEA4B`, blue `#38C8FF`, indigo `#5A6BFF`, violet `#B35CFF`.
- Each band is half a grandad-pixel deep, drawn as whole blocks snapped to his grid.
- Inner radius 7 grandad-pixels, centred on his middle, 5 pixels down from his top. Nothing below the centre line.
- **Grows:** from both ends at once, one block a frame on his 8 fps beat; the ends meet over his head after about 1 s.
- **Holds:** 1.5 s (D).
- **Goes:** band by band from the inside out, one band a frame (875 ms), violet last. Then still.
- It sits behind him and behind his speech bubble.

**B, sparkle ring:** seven plus-shaped pixel sparkles, one per hue, pop in an arc over him one a frame, then wink out in the same order.

**C, colour wave:** the hues pass up through his own pixels, one row a frame, then his colours return. Risk: a body changing colour.
