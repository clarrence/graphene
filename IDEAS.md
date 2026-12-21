# gra-phene: ideas

Kept here so they are not lost and not built by accident.

## 1. Icons that respond to the remote and to the person (the one we work towards)

Laurie, 3 Dec 2026: "custom icons with effects driven by sensors on the remote and the users movements".

**What the stick can actually sense, measured 3 Dec 2026:**

| Source | Is it there? | What it gives |
|---|---|---|
| Motion sensors in the stick | No. The stick reports "No Sensors on the device". | nothing |
| Motion sensors in the Fire TV remote | None reach apps. The remote shows up as keys only. | which key, how long it is held, the rhythm of presses |
| The remote's microphone | Yes, seen streaming on 1 Dec. Opening it from our own app is untested. | loudness of the room, a clap, a voice |
| Switch Pro Controller sticks | Yes. Four analogue axes reach apps (X, Y, Z, RZ). | smooth two-dimensional movement, twice over |
| Switch Pro Controller tilt (gyro) | Unknown. The controller has one; whether this Android version passes it to apps is untested. | tilt and shake, if it works |
| The clock | Yes. | sun height, moon phase, time since the last key |

So "the user's movements" has three honest routes today: the rhythm of the remote's keys, the controller's
sticks, and the time of day. Tilt and sound are the two to test next.

**Graphene rule for effects:** an effect is a few flat shapes moving for under a second after an input, then
stillness. Bake anything richer on the Mac.

## 2. Parked, not in scope

- A "Recently" row as an app switcher.
- A diary the Mac pulls from the stick; the launcher never sends.
- Showing the stick's own telemetry count on screen.
- The geodesic-dome rule: every part the same simple kind, nothing heavy, anchored to sun and moon.
- Voice, kids mode, sun-and-moon teaching beyond the strip.

## 3. Added 3 Dec 2026, evening

- **Kids mode in the look of the TTGI rebrand**, "when we can". Note from Laurie: that rebrand is a pitch "we are pitching but might not get". So the cast, palette and copy voice stay private to this stick until the pitch is settled, and the launcher must not depend on them.
- **Nearby swimming spots and their water quality**, "to come later". Would be a second small request beside the weather. Source not chosen or checked yet.
- **Weather is now in the wireframe** (clouds, rain, one line of text with its age). The drawing is a placeholder for Laurie's design.
- **Stars** twinkle on each key press and are still at rest. A true idle twinkle would break "at rest, zero frames"; Laurie decides.

## People and kids first (3 Dec 2026, wireframe built: see `specs/004-people.md`)

- A Stremio tailored to each person (Sam, Uncle Lol, Dillian, Leilani). Long term. Needs research into what Stremio allows.
- Each child chooses the sections on their own shelf.
- Grown-ups stay unlocked for a few minutes instead of locking on every exit.

## From the abandoned Couchy rebuild (surveyed 3 Dec 2026, nothing brought in)

A cheap helper read `_archive/couch-liber8`. The rebuild's own work never ran on the stick; the working parts were Couchy's own. Verdicts are the code instance's, on merit.

- **Offline note:** already here. The weather line says "weather: offline" or "offline, last 20:33".
- **App info on a long press** (the system page for one app: force stop, clear data). Two framework calls. The only one worth having. Costs about 120 bytes (a guess, not measured). The size steps are gone, so that is its whole cost. Grown-up shelves only.
- **Close a running app when you come back to the launcher.** Could mean cooler chips. Measure first: it also means the app starts cold next time.
  - **Measured by hand, 3 Dec 2026, 21:50** (stock home on screen, `am kill` from ADB on 16 idle packages, safe list Stremio, Moonlight, SmartTube, gra-phene): free memory 445 MB to 534 MB (+89 MB) and still 534 MB six minutes later. Nine packages went and stayed gone. Four refused ("Cannot kill protected package": the app store, `adep`, `whisperlink`, `tv.settings.v2`). Two were never idle enough to drop (`devicecontrol`, `whisperjoin`).
  - **Heat: no evidence.** None of the 16 was in the six busiest processes (one 4 s sample). CPU read 46.4 then 44.6 °C, but the screen mirror was running and it is one run, so that is drift, not a result.
  - **Built and tested, 3 Dec 2026, 21:52: does nothing.** Fire OS ignores `killBackgroundProcesses` from an ordinary app (9 asked, 0 closed, no error). Taken out. Details in `specs/003-home-and-back.md`.
- **No:** finding apps automatically (a child's shelf must stay hand-picked), video wallpapers (internet, and frames at rest), hide and reorder screens (the list is hand-written), the kids stub (three buttons that went nowhere), a Shard tile (a second internet request), voice.
