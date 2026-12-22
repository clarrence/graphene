SoundPalette plays the sound palette: D major pentatonic, one note per button.

**You provide:** the event and, for a caught call, the hostname.

- Navigation peaks at -12 dBFS, caught calls at -18 dBFS, KIDS a further -6 dB.
- Stay above 250 Hz. Caught tone is picked by a hash of the hostname, so a host always sounds the same.
- Caught calls snap to a 250ms grid, 3 per second at most; the rest dissolve silently.
- Preview uses Web Audio. The shipped files are short pre-rendered OGG played from a SoundPool.
