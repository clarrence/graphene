# Sound

One scale for everything: **D major pentatonic** (D E F# A B). Nothing can clash, so any sequence of presses is a tune.

| Event | Notes | Hz |
|---|---|---|
| D-pad Left | D4 | 293.66 |
| D-pad Down | E4 | 329.63 |
| D-pad Right | F#4 | 369.99 |
| D-pad Up | A4 | 440.00 |
| Select | D5, with D4 under it at -12 dB | 587.33 / 293.66 |
| Back | E4 then D4, 90ms apart (a step down) | 329.63, 293.66 |
| Home | D4 + A4 together (open fifth) | 293.66 + 440.00 |
| Voice start | D4 then A4 (rising) | 293.66, 440.00 |
| Voice end | A4 then D4 (falling) | 440.00, 293.66 |
| Failed | A4 then E4 (fifth down), once | 440.00, 329.63 |
| Caught call | one of B4 D5 E5 F#5 A5 B5, picked by hash of the hostname | 493.88 587.33 659.25 739.99 880.00 987.77 |

## Voice of the tones

- Sine plus a triangle at -12 dB. Attack 5ms, exponential decay (time constant about 180ms), done by 600ms. No reverb.
- Peak level -12 dBFS for navigation, -18 dBFS for caught calls, KIDS a further -6 dB.
- Stay above 250 Hz: TV speakers do not play lower. That is why there is no D3.
- Holding the D-pad: sound the first press, then every 4th repeat, 8 tones per second at most.
- Caught calls snap to a 250ms grid and are capped at 3 per second. The rest still dissolve, silently. A flood becomes a tune, not noise.
- Quiet hours and a master mute live in Settings. KIDS plays 6 dB quieter than the rest.

Build the 16 files yourself (Assets to make). Pre-render to short 48 kHz mono OGG and load them in a `SoundPool` for low latency. Try the palette in SoundPalette.
