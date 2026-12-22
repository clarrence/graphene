# Clock and date: numbers for Claude Code

22 Dec 2026, from the design chat. Board: `2026-12-22-clock-and-date.png`. **A proposal. It changes a look on the stick, so it stays off until Laurie has seen the picture.** Drawn over two virtual-telly stills (`specs/qa-cloud-layer/telly-1-clear.jpg`, `telly-4-night.jpg`) with the old clock painted out. Names are cropped off.

## The idea
The clock is a thin piece of glass. White on top, one hairline of the comet's rainbow under each digit, one cut across it. Flat: no glow, no blur, no disc. Date above, in spaced capitals. Rule under the clock, as long as the clock, like the rule under a star's name.

## Layout (1920 × 1080, clock centred on x 960)
| Part | Numbers |
|---|---|
| Date | DM Sans 500, 30 px, capitals, 4.2 px between letters, two spaces between words (`TUESDAY  22  DECEMBER`), `#F5EFDA`, centred, baseline y 100 |
| Digits | DM Sans 300, 176 px, `#F5F5FA`, baseline y 264. Each digit centred in a fixed 117 px cell; the colon in a 40 px cell. Clock width 508 px (x 706 to 1214). No seconds. |
| Prism hairline | The same digit drawn first, 2 px right and 2 px down, at 95 %, with a left-to-right gradient of `FLIGHT_RAINBOW` (FF5D65 FFB84A FFE76A 72E6A2 70C8FF C99BFF) from x 686 to 1234. White digit on top. |
| The cut | Pixels of the digits where `(y − 202) + tan 35° · (x − 1078) > 0` take `#D4DBEC`. It crosses the last two digits only; the colon stays whole. One clip and one more text draw. |
| Rule | 3 px, `#F5F5FA`, y 298 to 300, x 700 to 1220 (clock width + 12). At rest its last 140 px (x 1080 to 1220) show the same six colours. |

Cost at rest: nothing. Per minute: three text draws for the digits, one for the date, two rectangles.

## When the minute changes (480 ms, then still)
Ease for all three parts: the house ease 0.7, 0, 0.3, 1. Only digits that changed move. Nothing scales.
| Time | What |
|---|---|
| 0 to 180 ms | Old digit rises 18 px and fades 100 % to 0 |
| 180 to 480 ms | New digit rises from 18 px below into place and fades 0 to 100 % |
| 0 to 480 ms | The 140 px colour piece on the rule cuts to the left end and travels to the right end, where it rests |

About 29 drawings at 60 a second, once a minute. This replaces "one drawing a minute" with a half-second of drawing a minute: Laurie's call (amendment 39 allowed only the one).

## Contrast, measured in code against the plate behind each part
Ratio to 1; "worst" is against the brightest 1 % of pixels near the text. All need 7.
| Part | Day, mean | Day, worst | Night, mean | Night, worst |
|---|---|---|---|---|
| Digits `#F5F5FA` | 13.1 | 10.1 | 14.3 | 11.4 |
| Digits below the cut `#D4DBEC` | 10.3 | 7.9 | 11.2 | 8.9 |
| Date | 13.9 | 13.4 | 15.2 | 14.1 |
| Rule | 10.0 | 9.5 | 11.1 | 9.9 |

The date first sat under the clock and failed by day (2.1 worst, in the sun's glow), so it moved above.

## Turned down
- Outline-only digits: 3 px lines vanish at ten feet.
- Digits filled with the rainbow: loud, and the red measures 3.9 to 1.

## Not tested
- On the stick or on the telly. Measured on two stills only: no dawn, no bright cloud sheet, no storm sky. The cooler tone (7.9 worst) is the first thing to fail on a brighter sky; if it does, drop the cut.
- Whether cloud's keep-clear oval (`CloudLayer`) still covers the date at its new height (y 78 to 100).
- The weather's age line is untouched and stays in the bottom line.
