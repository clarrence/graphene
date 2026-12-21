# S5 research: the finished-feel look (draft, Sonnet helper, 12 Dec 2026)

Thinner than briefed; "(memory)" lines have no URL and are medium-to-low confidence.

**Teenage Engineering.** Only secondary source read: https://blakecrosley.com/guides/design/teenage-engineering (an author's reconstruction, not TE's own). It describes: each mode takes the whole screen, no persistent nav; four parameters always on screen, one per knob; anything two presses away, no nested menus; monospaced all-caps type; grid cells with 1 px gaps and square corners; one orange accent on black, white and aluminium. Primary interviews to read next: SFMOMA with Kouthoofd (https://www.sfmoma.org/read/stay-curious-stay-naive-an-interview-with-teenage-engineering-jesper-kouthoofd/), Highsnobiety (https://www.highsnobiety.com/p/teenage-engineering-interview/), https://read.cv/jdsimcoe/inside-design-at-teenage-engineering. OP-1 (memory): hard pixel glyphs; each mode has a characterful animated scene. **Usable principle: one idea per screen; a fixed mapping from control to meaning; playful motion only where it carries state.**

**Other restraint.** Nothing's Ndot: dot type works for a few big words, not body (https://nothing.community/d/15941-nothing-os-30-dont-remove-the-dot-font?page=6). Playdate (memory): 1-bit, card tiles, focused tile animates. Swiss railway clock (memory): the second hand pauses at the top before the minute jumps, a pause that means something. Braun/Rams, Olivetti, Muji (memory): one accent, few sizes, ticks not numerals.

**Moon phases.** No source found. By construction (memory): a disc plus a second disc or ellipse in the field colour, offset to carve the phase; straight-edged terminator; 4 to 8 phases, not 29; Bruna-style one warm flat colour, no outline.

**Child and adult spaces.** BBC iPlayer Kids (Moving Brands, 2016): bright, bold, distinct from adult iPlayer, eight monster avatars as guides, about four sections, "adult-free zone", UI dialled back so content leads (https://www.designweek.co.uk/issues/11-17-july-2016/moving-brands-creates-visual-identity-bbc-iplayer-kids-app/, https://www.itsnicethat.com/news/moving-brands-iplayer-kids-identity-190716). Entry on smart TVs is a monster-shaped button: a character is the doorway (https://www.pocket-lint.com/apps/news/bbc/151546-bbc-iplayer-for-kids-what-you-need-to-know-about-the-safe-version-of-iplayer-for-children). Drawbacks: horizontal lists hard to scan, not sized for small hands (https://www.stuff.tv/app-reviews/iplayer-kids/review). Nothing found for CBeebies, YouTube Kids, Switch: colour temperature, shape and sound are our own calls.

**TV numbers (verified).** Design at 960×540 dp, assets at 1080p; 5% overscan margin (48 dp sides, 24–27 dp top/bottom; the page contradicts itself), 12 columns of 52 dp with 20 dp gutters, backgrounds bleed (https://developer.android.com/design/ui/tv/guides/styles/layouts). Fire TV: focused item and text inside the inner 90% (https://developer.amazon.com/docs/fire-tv/design-and-user-experience-guidelines.html). Type: no official minimum; "prefer large, avoid thin strokes" (https://developer.android.com/design/ui/tv/guides/styles/typography); our 26 px floor stands. No official focus-ring figure.

**Tokens to propose (all proposals; hex is Laurie's):**
1. Colour roles: `ground`, `ink`, `accent` (one), `eyes` (navy), `sky-day`, `sky-night`, plus the four person colours.
2. Kids' side warm and saturated; grown-up side cool and desaturated; same shapes.
3. Type: one system sans, three sizes only: 26 (floor), 40 (title), 96 (time and big numerals).
4. No light weights.
5. Safe margin 5% (96 px at 1080p); sky and field bleed.
6. 8 px grid; tile gap 24.
7. Focus ring 6 px solid accent, 12 px gap, square corners.
8. Blink 208 ms. 9. Look 10 frames on cubic-bezier(0.7, 0, 0.3, 1). 10. One mover at a time; at least 2 s of hang before anything else moves; the Swiss-clock pause as the model for a meaningful hold.
