# 017 — carry on: the one-press switcher

Status: **built and measured on the emulator, 12 Dec 2026 night: hold opens NTS directly, empty hold is a NOPE, the line survives a cold restart, telly 10/10 with 0 at rest, APK 22,990 bytes. Not on the stick.** Picture: `design/carry-on-emulator-2026-12-12.png`.
Laurie's brief (010): "a real app switcher". This is the smallest true one.

## 1. What already existed

Most of a switcher was built by specs 011/012 without the name: Home from an app opens the
shelf of whoever is on, focused on the tile they left, so app → other app is Home · OK plus
travel. What was still slow: getting back into the *last* app from the people screen, and any
switch that starts at the couch.

## 2. The rule

**Hold OK on a person: carry on where they left off.** Their last app opens directly — one
press, no shelf. Under the lit person's name, one muted line says what the press would do and
how old the memory is: `Hold OK: Stremio · 2 h ago`. No line, nothing held, hold does a NOPE.

- Per person, honestly aged, from gra-phene's own launch records only (no UsageStats, no new
  permission): every launch from a shelf writes person · app name · package · time to a small
  prefs file. Survives restarts.
- A tap is a tap: short OK still opens the shelf. The hold is the shortcut, not a replacement.
- Kids first: if the grown-up code is on (`Apps.LOCK`), a locked person's hold asks the code
  as a tap would — carry on never slips round the lock.
- Before launching, the person becomes `wasOn`, so Home from the carried-on app comes back to
  their shelf exactly as spec 012 promises.
- The memory forgets nothing by itself; a missing or uninstallable package makes the hold a
  NOPE with `would not open`, same honesty as a dead tile.

## 3. Costs

One prefs file (framework `SharedPreferences`), written only at launch time, read only in
`build()`. No drawing at rest changes. No new internet. Text only; no new motion beyond the
existing NOPE.

## 14 Dec 2026: the hold fixed (Laurie: "fix the app switcher")

- **What was wrong:** the hold only began on the remote's own repeat signal (about half a second in), then needed
  667 ms more, and letting go before that turned it back into a tap. So about 1.1 s of holding, and a slightly
  short hold opened the shelf instead. The words under the name that explained it were removed on 14 Dec too.
- **Now:** gra-phene times it. OK still down after 400 ms is a hold, and a hold is kept even if you let go.
  A tap (under 400 ms) opens the shelf as before.
- **Measured, virtual telly:** OK held 0.9 s on Uncle Lol: he grows, Óró opens (pictures taken at 0.7 s, 1.5 s,
  4.5 s). Telly test 10 of 10. **Not tried on the stick** (a film was on).
- **Still open:** nothing on screen says "hold OK" except the person's eyes glancing down. Hers to decide.
