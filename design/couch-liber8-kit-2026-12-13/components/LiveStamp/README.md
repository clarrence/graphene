A LiveStamp prints the age of a live value on its face and greys out past 30 minutes.

**You provide:** the time the value was last updated.

- Format: "12 s ago", "18 min ago", "42 min old", "1 h old". Always a unit in words.
- From 30 minutes use `ink-stale` and the word "old". It is the word that carries meaning, not the grey.
- No data at all: "No data yet".
- Never a "LIVE" badge or a pulsing dot. Use `data-age` in `mono`.
