# Design reply to the build side, 12 Dec 2026

*From the design chat. Answers the five asks in `HANDOVER_CLAUDE_DESIGN_2026-12-12.md`. Three pictures come with it: `gra-phene shelf after the pass.png`, `gra-phene moon phases.png`, `gra-phene sticker.png`.*

**How far to trust this**

- I read eight of your screenshots from `001-GrapheneCouch/design/` (five from 12 Dec, three older). Read only; I changed nothing in that folder.
- Colours are sampled from those screenshots and match `SKETCHPAD_BRIEF_v2`. Contrast figures are computed (WCAG formula).
- The three pictures are drawn with browser canvas calls only: flat fills, arcs, rounded rectangles, text in Roboto. No gradient, blur or image. They are a browser, not the stick.
- The Java in section 2 is translated from the canvas code I tested. It has not been compiled or run.

---

## 1. Tokens at 1080p

Almost all of this is what you already hardcode. I have named it, checked it, and changed three things (marked NEW).

### Colour

```java
// field and ink
static final int FIELD   = 0xFF0A0D12;
static final int PANEL   = 0xFF121722;  // tile at rest
static final int PANEL_2 = 0xFF1C2433;  // tile focused, moon's dark side
static final int INK     = 0xFFEEF1F6;
static final int MUTED   = 0xFFAEB8C9;  // labels, readings, "not installed"
static final int LINE    = 0xFF5D6B85;  // 2 px borders, sky line, clouds
static final int NAVY    = 0xFF0F173E;  // eyes on a lit shape, text on a pale pill
static final int SUN     = 0xFFF27332;
static final int MOON    = 0xFFFFD166;

// people: lit, pale
static final int DILLIAN = 0xFFFFB900, DILLIAN_PALE = 0xFFFFE999;  // triangle
static final int LEILANI = 0xFFEE5A22, LEILANI_PALE = 0xFFFCE3D6;  // circle
static final int SAM     = 0xFFAAEA49, SAM_PALE     = 0xFFDCF7B1;  // square
static final int LOL     = 0xFF2A85FF, LOL_PALE     = 0xFFD2E3FD;  // quarter-circle
```

Computed contrast:

| Pair | Ratio | Passes 7:1 |
|---|---|---|
| INK on FIELD / PANEL / PANEL_2 | 17.2 / 15.8 / 13.7 | yes |
| MUTED on FIELD / PANEL | 9.7 / 9.0 | yes |
| NAVY on each pale pill | 13.3 to 14.8 | yes |
| LINE on FIELD | 3.6 | no; lines only, never text |
| DILLIAN, SAM ring on FIELD | 11.3, 13.5 | yes |
| LEILANI, LOL ring on FIELD | 5.7, 5.5 | no; fine for a ring or shape (needs 3), **never use these two as text colours** |
| NAVY eyes on LEILANI, LOL | 5.0, 4.9 | shapes, fine |

### Type (the stick's built-in face)

```java
static final int T_CLOCK = 160;  // login clock, regular
static final int T_TITLE = 44;   // shelf clock, regular
static final int T_TILE  = 36;   // tile names, people's names, bold
static final int T_TEXT  = 28;   // readings and status lines, regular
static final int T_LABEL = 28;   // row labels: bold, capitals, +2 px tracking
```

Four sizes. Nothing under 28. (Your floor is 26; I see no use for 26 on these screens.)

### Grid and shape

```java
static final int SAFE_X = 96, SAFE_Y = 54;        // content 96..1824, 54..1026
static final int TILE_W = 320, TILE_H = 180, GAP = 32;   // 5 columns = 1728 exactly
static final int PAD = 24;                        // inside a tile
static final int RADIUS = 8;                      // NEW: was about 16
static final int BORDER = 2;
static final int RING_W = 6, RING_OUT = 9, RING_RADIUS = 17;  // ring rect = tile grown by 9
static final int ROW_LABEL_Y = 186;               // baseline
static final int ROW_1_Y = 226, ROW_PITCH = 304;
static final int STATUS_Y = 1000;                 // NEW: one baseline for every reading
```

Everything sits on multiples of 8 except the 2 px border and the 6 px ring.

---

## 2. The moon

**What is wrong with the placeholder:** it is a disc with an offset disc on top. That gives a plausible crescent and a wrong shape past half. It is also parked beside the sky line instead of on it.

**The redesign:** one filled path, made of a half circle (the lit edge) and a half ellipse (the shadow line). It is correct at every phase and costs one path. See `gra-phene moon phases.png`.

- **Colours:** lit `MOON`, dark side `PANEL_2`, 2 px outline `LINE` so a new moon still reads as a moon.
- **Sizes:** radius 48 on the login screen, radius 22 on a shelf.
- **No motion.** It redraws with the minute tick, like the clock.
- **Place:** if you compute the moon's height in the sky, it rides the sky line like the sun does and is not drawn when it is below the horizon. If you only compute the phase, keep it parked at the right end, centred on the line. I don't know which you have.
- **Not included:** tilting the lit edge toward the sun. Waxing is lit on the right, waning on the left, which is right for Bristol to the eye.

```java
// phase: 0 = new, 0.5 = full, 1 = new again  (moon age / 29.530588853)
void moon(Canvas c, float cx, float cy, float r, float phase, Paint p) {
    p.setStyle(Paint.Style.FILL);
    p.setColor(PANEL_2); c.drawCircle(cx, cy, r, p);

    float k = (float) Math.cos(2 * Math.PI * phase);   // 1 new, 0 half, -1 full
    boolean wax = phase < 0.5f;
    float ex = Math.abs(k) * r;
    Path path = new Path();
    path.arcTo(new RectF(cx - r, cy - r, cx + r, cy + r), -90, wax ? 180 : -180);  // lit edge, top to bottom
    if (ex < 0.5f) path.lineTo(cx, cy - r);                                         // exactly half
    else {
        boolean throughRight = wax ? (k > 0) : (k < 0);
        path.arcTo(new RectF(cx - ex, cy - r, cx + ex, cy + r), 90, throughRight ? -180 : 180);
    }
    path.close();
    p.setColor(MOON); c.drawPath(path, p);

    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(LINE);
    c.drawCircle(cx, cy, r - 1, p);
}
```

Check it against the picture at phases 0.12, 0.25, 0.38, 0.5, 0.62, 0.75, 0.88 before trusting it.

---

## 3. One sticker, fully specified

See `gra-phene sticker.png`. Everything in it is a flat fill. The "iridescence" is four hard-edged stripes, which is how real 90s holographic stickers were printed anyway.

### Geometry (sticker centre is 0,0; values in px)

| Part | Shape | Colour |
|---|---|---|
| Hard shadow | rounded rect 256 x 256, radius 22, offset +5,+5 | `#07050C` |
| Die-cut edge | rounded rect 256 x 256, radius 22 | `#FFFFFF` |
| Base | rounded rect 240 x 240, radius 14 | `#E9E4F7` |
| Band | 4 stripes, each 16 wide, at 45 degrees, clipped to the base, crossing the top-left corner | `#8DF5DC`, `#B79CFF`, `#FF9FCB`, `#FFE38F` |
| Peel, cut | right triangle, 30 px legs, at the bottom-right corner of the die-cut edge | shelf field `#15111F` |
| Peel, underside | same triangle, mirrored inward | `#C9C2DD` |
| Mark | 16 x 16 dots at 8 px a dot = 128 x 128, top-left at -64,-84 | `#1A1429` |
| System tag | bottom-left at -100,+98 (baseline). Bold 28, capitals, +2 px tracking. **Max width 168** so it clears the peel | `#1A1429` |
| Count | top-right, right edge at +100, baseline -74. Bold 28 | `#1A1429` |

- **Tilt:** the shadow, edge, base, band and peel rotate together about the centre. Angle by position in the row, repeating: -1.2, +0.6, -0.6, +1.2 degrees.
- **The mark and both texts never rotate.** They are drawn after the rotation is undone, so pixels stay square.
- **Shelf colours:** field `#15111F`, text `#F5F1FF` (16.7 on field), quiet text `#BDB4DA` (9.5), focus ring `#FFE38F` (14.7). Sticker text on base: 14.4.

### The mark

- 16 x 16, one colour plus holes. That is 32 bytes a console as rows of bits, the way your tile marks are stored. 21 systems = 672 bytes.
- The picture uses one made-up controller as a stand-in on every sticker. **The 21 marks are not drawn yet.** That is the next piece of design work, and I would redraw them from scratch at 16 x 16 instead of shrinking the old 32 x 32 pack.

### Focus

| Property | At rest | Focused | Time | Curve |
|---|---|---|---|---|
| Tilt | its own angle | 0 degrees | 250 ms | `(0.7, 0, 0.3, 1)` |
| Lift | 0 | 8 px up | 250 ms | same |
| Shadow offset | 5 | 12 | 250 ms | same |
| Peel legs | 30 | 44 | 250 ms | same |
| Ring | none | 6 px, `#FFE38F`, die-cut edge grown by 9, radius 31 | appears at 0 ms | hard cut |
| Band sweep | band sits still | a second copy of the band leaves the first and crosses the base to the bottom-right, 340 px, then is gone | 417 ms, once | `(0.7, 0, 0.3, 1)` |

- Losing focus: all values return in 167 ms. No sweep.
- Nothing moves at rest. The sweep is one-shot and a key press cancels it.
- Cost of the sweep: four clipped stripes over 240 x 240 for about 25 frames. I have not measured it.

---

## 4. The Teenage Engineering / Elektron pass

`gra-phene shelf after the pass.png` shows Uncle Lol's shelf with these applied. The dashed line is the safe area, not design.

**Remove**

1. **The `gra-phene` wordmark on shelves.** The row label already says whose shelf it is. Keep the wordmark on the login screen only.
2. **The focused tile's own border.** Focus is now three lines deep (ring, gap, border, inner edge). Ring only.
3. **Stars behind tiles and labels.** In `music-stopped` a star sits against the L of LISTEN. Keep stars above the sky line.
4. **Package names.** `com.stremio.o…` is the loudest thing on screen. A tile that is not installed shows its human name in `MUTED` with "not installed" under it, and no mark.

**Align**

5. **One status row.** Now-playing on the left, weather and river on the right, all on one baseline at y 1000. Today the weather and river are two right-aligned lines that land on the same line as the row labels.
6. **Marks in one box.** Each mark sits in a 36 x 36 box, 24 px from the tile's right and bottom edges. Today the WASD mark is bigger than the others and touches the text line.
7. **Tile name on one baseline** (y + 102 in a 180 px tile) whether or not there is a second line.
8. **Login screen footer.** Three blocks on two baselines today. Put the wordmark, the sun and moon sentence, and the readings on one baseline.

**Quieten**

9. **Corner radius 16 to 8.** Closer to a machined edge; this is the single change that most moves the feel.
10. **Clouds as 6 px dashes** on the sky line instead of fat pills. Two of the pills overlap today.
11. **The sky line moves inside the safe area** (y 104) with the moon riding on it.

**Keep exactly as it is**

- The eyes on the focused tile. This is the brand.
- The person's colour as the ring colour.
- Capitals with tracking for row labels.
- The name pill on the login screen.
- Ages printed on every reading.

**Where I disagree with the brief, a little:** "the chosen person disappears rather than being highlighted" is right for the shapes, but the ring colour is then the only thing saying who is on, and Leilani's and Uncle Lol's are the two weakest colours on this field. The name in the row label has to stay.

---

## 5. Motion, as numbers

Nothing here changes the law in section 1b. These are the only new moves.

| Move | Value |
|---|---|
| Sticker focus in | 250 ms, `cubic-bezier(0.7, 0, 0.3, 1)`: tilt to 0, lift 8 px, shadow 5 to 12, peel 30 to 44 |
| Sticker band sweep | 417 ms, same curve, 340 px, once |
| Sticker focus out | 167 ms, same curve |
| Ring between stickers | as tiles: `clamp(9 x sqrt(distance in px), 140, 417)` ms |
| Moon | none |

---

## Not done, and not checked

- The 21 console marks.
- The rest of the retro shelf: carry-on saves, the pad strip, the "runs well / struggles / unmeasured" line.
- The login screen redrawn after the pass (only the shelf is drawn).
- Anything on the stick or on Laurie's telly. Radius 8 and the 6 px clouds in particular need looking at from the sofa.
- The old couch-liber8 design system artifact has not been updated to match any of this.
