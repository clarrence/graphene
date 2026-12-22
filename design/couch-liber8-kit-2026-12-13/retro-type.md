# Game mode type

**Pixel type lives in the two game modes and nowhere else.** Everywhere else, and for everything that is read rather than recognised, the voice is Atkinson Hyperlegible Next.

## The rule

- Pixelify Sans (`retro`) and Micro 5 (`tag`) appear only under `data-theme="arcade"` (Game Mode: Kids) and `data-theme="retro"` (Game Mode: Grown-ups).
- Even there, only two jobs: the mode wordmark and big numerals (digits only).
- Game titles, system tags, labels, hints, counts and sentences are Atkinson. A title is read, so it is never pixel type.
- **System tags failed the check.** Rendered at 66px on 2 Dec: in Micro 5 the N reads as Π and the C as a bracket; in both faces 0 and O are the same shape, and in Pixelify C and O are close. NES, N64, GBC and NGPC are all made of those letters, so tags moved to Atkinson Bold.
- Whole-pixel sizes only: both faces sit on an 11-unit grid, so sizes are multiples of 11px.
- Never under 66px (6px font pixels).
- **Look before it ships.** Every pixel title is checked in a render for clipping and for `I` / `l` / `1` and `0` / `O` being told apart. Both faces failed that test in running text, which is why they lost every title. The two wordmarks ("GAME MODE") passed: no clipping, and none of the confusable pairs appear in them.

## Sizes

| Style | Face | Size | Font pixel | Use |
|---|---|---|---|---|
| `arcade-display` | Pixelify Sans Bold | 110px | 10px | "GAME MODE" on Game Mode: Kids |
| `retro-display` | Pixelify Sans Bold | 88px | 8px | "GAME MODE" on Game Mode: Grown-ups |
| `retro-tag` | Micro 5 | 66px | 6px | big numerals only: 12, 20 |
| `retro-title` | Atkinson Bold | 56px | n/a | the focused system or game title |
| `retro-label` | Atkinson Bold | 40px | n/a | system tags, counts and labels under tiles |

The 4K upscale is the system's, so check sharpness on the telly (flag 5).

## Everything else: the Transport direction

- Headlines are heading for Transport (Kinneir and Calvert, the UK road-sign alphabet), which was drawn to be read at distance and at speed.
- The slot is reserved; the file is not shipped. Atkinson Hyperlegible Next Bold stands in.
- Do not add a Transport name to any font stack until the file is in `fonts/` (flag 18).

## The faces

Both pixel faces are SIL Open Font License, subset to Latin (6 to 8 KB each). Licences are in `licences/`.

## Also tried

| Face | Verdict |
|---|---|
| Jersey 15 | Most readable at 3 m; sporty. The fallback if Pixelify tires you. |
| Handjet | Truly variable pixel font (dot shape and grid axes). Thin at TV distance; keep for posters. |
| Jacquard 12 | Pixel blackletter. Gorgeous, too hard to read for UI. |
| Silkscreen | Caps only and wide. |
| Press Start 2P, Sixtyfour, Workbench, Doto, Bytesized | Monospaced: ruled out by your ask for variable width. |
