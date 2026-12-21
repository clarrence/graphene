# 059: Games from the Shard (built 19 Dec 2026)

Laurie, 19 Dec 2026: "can we actually build this idea where the server computer serves the ROMs? Straight onto the internal stick memory, because it'll be a couple of days before my OTG powered adapter and thumb drive arrive." And: "I'm only using games I own. I don't agree with piracy whatsoever."

This replaces the watch folder (spec 058). Her words: "I'm just going to use the ... ROMs file tree that's already on the shard."

## How it works

- **The Shard** runs a small server (`shard/romserver/romserver.py`, copied to `C:\Users\hello\graphene-romserver\`). It serves `C:\Roms` on port 8642, to the home network only, behind a login.
- **The stick** shows the Shard's games on the Retro games shelves beside its own games. A Shard game has a small down arrow on its box.
- **OK on a Shard game** fetches it into `RetroArch/roms/<machine>/`. A bar fills along the bottom of the box, and the bottom line shows the percentage and the megabytes. When the game has arrived it opens straight away, if its box is still in front.
- **Room:** the stick always keeps 200 MB free. If a game doesn't fit, the fetched game played longest ago is removed first. If even removing every fetched game would not be enough, nothing is removed and the shelf says how much room the game needs. Only games gra-phene fetched are ever removed: Crash 1, copied over by hand on 16 Dec, is never touched.
- **Saves:** RetroArch keeps saves beside the games (`roms/ps1/PCSX-ReARMed/`). Each time gra-phene comes back to the front, saves that are newer on the stick are copied to the Shard. They go to `C:\Roms\Saves from the stick\`, and the copy they replace is kept as `.prev`. A save only the Shard has is copied to the stick. A save on the stick is never overwritten. Removing a game deletes only the game file; its saves stay.
- **What it says when things go wrong:**
  - The Shard is off: "The Shard is asleep. Wake it, then OK. Its list is from 2 hours ago."
  - The download stopped part-way: "The Shard went quiet part-way. OK carries on from 40 MB." (The download resumes where it stopped.)
  - The login is wrong: "The Shard did not know this stick."
  - No write permission: "The stick will not let me put games in its folder. The Mac can allow it."
  - Not enough room: "Not enough room on the stick: it needs 443 MB, 100 MB spare."

## Adding a game (Laurie's how-to)

1. Put the game in the right folder in `C:\Roms` on the Shard: `PS1`, `SNES`, `NES`, `GBA`, `GB`, `GBC` or `MegaDrive`.
2. PlayStation discs must be **one .chd file**. Turn a .cue/.bin rip into one on the Mac:

   ```bash
   chdman createcd -i "Game.cue" -o "Game.chd"
   ```

   (`chdman` comes from `brew install rom-tools`.)
3. On the stick, open Retro games. The new game is on the shelf, with the down arrow.

The stick asks the Shard for its list each time Retro games opens, at most every 20 seconds.

## Which machines

| Served to the stick | Not served: too heavy for the stick, play on the Shard through Moonlight |
|---|---|
| PS1, SNES, NES, GBA, GB, GBC, MegaDrive | N64, PSP, Dreamcast, Saturn, PS2, GameCube, Wii, Switch, Xbox 360, original Xbox |

`BIOS` is never served. `Arcade-MAME` isn't served yet: the stick's arcade core needs one particular MAME romset version, which hasn't been checked.

## The law

- **Law 3, owned games only.** On 19 Dec the Shard's `C:\Roms` held exactly four games, all in `PS1`: Crash Bandicoot 1, Crash 2, Crash Warped and Crash Bash, all her own discs. Every other folder was empty. The server serves only what is in those folders, so Laurie is the one who decides what goes in. Where the rips come from (Laurie, 19 Dec 2026): "I've been ripping the files on my dad's old iMac ... it's the only thing that still has an optical drive on the premises. The games are owned by myself, my father, and my brother." So the discs are hers, her dad's and Sam's, and she rips them on her dad's iMac. Don't put the MEGA "PSX CHD" folders from `WorkDrive/downlaods` there.
- **Law 4, nothing internet-exposed.** The firewall rule admits only the local subnet (`RemoteAddress LocalSubnet`). The server also refuses any address that isn't private, before it even reads the login. The router doesn't forward port 8642.
- **An honest limit:** the login travels as plain HTTP Basic auth. Anyone already on the home Wi-Fi with a packet sniffer could read it. It keeps out the casual and the accidental, not someone already inside the network. HTTPS would need a certificate on the stick: possible later if wanted.

## Measured, 19 Dec 2026

**On the stick, 13:51** (build `gra-phene-035b-shard-games-2026-12-19.apk` on OWC):
- The PlayStation 1 shelf showed 4 games: Crash 1 (already on the stick, with its box) and three Shard games, each with the down arrow.
- OK on Crash Bash filled the bar ("Coming from the Shard: 51%, 30 MB of 58 MB").
- Crash Bash was playing in RetroArch **16 s after OK**, including the launch, so about 4 MB a second.
- Its MD5 matches the Shard's copy.
- One small thing seen: the bar trails the percentage while it eases. That's cosmetic.

All measurements were on virtual telly emulator-5586, through the Mac. **Not yet measured on the stick itself.**

- Crash Bash (61,147,370 bytes) arrived complete and matched the Shard's file (MD5 `62a975ef…`).
  - The first fetch took 25 s, about 2.4 MB a second.
  - A later fetch took 150 s, while the network was busy.
- A save went up to the Shard, was deleted on the telly, and came back.
- With about 250 MB free, fetching Crash Warped removed Crash Bash first; Crash Bash's save stayed.
- A game too big for the room (Crash 1, 443 MB) removed nothing and gave an honest message.
- Every failure state tested gave its own message: Shard asleep, wrong login, no write permission.
- **A crash was found and fixed:** a missing games folder made the space check throw an error, which took gra-phene down. Fetch and save errors are now caught, so they can no longer crash the launcher.
- From the Mac: no login gets 401; trying to climb out of a folder gets 404; a Switch file gets 404; a resumed download fetches only the rest.

## Setting up the stick (once, from the Mac)

The login is in `shard/romserver/login.txt`. Git ignores this file; never paste it anywhere.

```bash
adb -s 192.168.0.182:5555 shell pm grant tv.graphene android.permission.WRITE_EXTERNAL_STORAGE
```

```bash
adb -s 192.168.0.182:5555 shell am broadcast -a tv.graphene.TELL --es shard "'192.168.0.86:8642|$(cat shard/romserver/login.txt)'"
```

## Undo

- **Stick, forget the Shard:**

  ```bash
  adb -s 192.168.0.182:5555 shell am broadcast -a tv.graphene.TELL --es shard "''"
  ```

  Then `pm revoke tv.graphene android.permission.WRITE_EXTERNAL_STORAGE`.
- **Shard, over SSH or in PowerShell:**

  ```powershell
  Unregister-ScheduledTask graphene-romserver -Confirm:$false
  Remove-NetFirewallRule -DisplayName "gra-phene game server (home network only)"
  ```

  Then delete `C:\Users\hello\graphene-romserver`. Copied saves stay in `C:\Roms\Saves from the stick`.

## Open

- **Not yet on the stick.** Install it only with Laurie's yes. Then measure the stick's own fetch speed, and the shelf drawing at rest (it should be 0 drawings once no fetch is running).
- **Covers** for Crash 2, Crash Warped and Crash Bash: the stick doesn't have them yet. `tools/get_covers.py` reads only the stick's folders. It would find them after a fetch, or it could be taught to read the Shard's list. This is a download from libretro-thumbnails (about 20 KB a box).
- **The Shard's address** is fixed at `192.168.0.86` in `res/xml/net.xml`, the only place the stick may use plain HTTP. If the router gives the Shard a new address, that file must change and the stick be told again. Better: reserve the address in the router.
- **Arcade-MAME:** check its romset version before serving it.
- **The test-only TELL keys** `list`, `fetch` and `saves` are in `Tell.java` for tellies without RetroArch.

## 19 Dec 2026, afternoon: box pictures, and four more folders

Laurie: "if I drop more CHDs and other ROMs into the various ROM folders on the Shard with the album artwork, will they
automatically be added to my retro games list, or is that something I have to ask you to do?"

**Both are automatic now.**

- **Games:** the stick asks the Shard for its list each time Retro games opens (at most every 20 s). A new game shows on its card
  with a down-arrow; OK fetches it.
- **Box pictures:** put the picture in the same folder as the game, named like the game: `Crash Bash (USA).png`, or just
  `Crash Bash.png` (only the letters before any bracket need match). PNG, JPG or WebP, any size up to 16 MB. The stick fetches it
  once, shrinks it to 240 px wide and keeps it in `graphene/covers`. A cover already on the stick is never replaced, so to change
  one, delete the stick's copy first.
- **Folders the stick reads on the Shard:** PS1, N64, Dreamcast, SNES, NES, GBA, GB, GBC, MegaDrive, Arcade-MAME, PSP.
  N64, Dreamcast, Arcade-MAME and PSP are new today. Saturn, PS2, GameCube, Wii, Switch and the Xboxes have no card on the stick:
  they play on the Shard itself, through Moonlight.
- **Discs come as one file:** CHD (or PBP/ISO/CSO). A .cue/.bin or .gdi set is several files and is not served; convert it with
  `chdman createcd`.
- **Unmeasured:** how well the stick plays N64 and Dreamcast games. Its four small cores may be too slow for some.

Measured on the stick, 15:42: with the stick's Crash Bash cover moved aside and her own cover copied beside the game on the
Shard, asking for the list brought it back as `Crash Bash (USA).webp`, 240 x 236, in about 6 s. Everything was then put back.

Server API: `/list` now gives a fifth field per game, the picture's file name or ""; `GET /cover/<stick folder>/<picture>`
serves it (same login and home-network check as everything else).

## 19 Dec 2026, evening: the Shard finds box pictures by itself

Laurie: "could there be a script on shard that finds and downloads the correct artwork when new roms are dropped in?"

**What happens when she drops a game in:**
- Within five minutes (sooner, if Retro games is opened on the stick), the Shard looks the game up in the libretro box-art
  library, and saves the picture beside it as `<game name>.png`.
- The next time Retro games opens, the stick fetches that picture with the game's card. Nothing to do by hand.

**How it matches (never a guess):**
- Exact name first, e.g. `Crash Bash (USA)`.
- Then the title alone, ignoring brackets, punctuation and "The".
- A name with a region uses only that region's picture. A name without one takes Europe, then USA, then World.
- Its own disc number (or Disc 1) is chosen; demos, betas and prototypes never are.
- No clear match: nothing is saved. The log says "artwork: no match for …", and it asks again only after a week.
- Arcade (MAME) games are not looked up: their short file names cannot be matched to titles safely.

**A wrong or missing cover:**
- Put her own picture beside the game on the Shard, named like the game (`.png`, `.jpg` or `.webp`). A picture already there is
  never replaced.
- If the stick already took the wrong one, delete it from `graphene/covers` on the stick too, and it fetches hers next time.

**Where things are on the Shard** (`C:\Users\hello\graphene-romserver\`):
- Log: `romserver.log`, lines starting `artwork:`.
- Each machine's list of pictures is kept for a week in `artwork\<machine>.json`; misses are kept in `artwork\misses.json`.
- Switch it off: set the environment variable `ARTWORK=0` for the task.

**Source:** github.com/libretro-thumbnails, one repository per machine, `Named_Boxarts`. The thumbnails.libretro.com site listed
nothing on 19 Dec 2026. GitHub allows 60 list requests an hour without a login; each machine needs 2 a week.

**Measured 16:50:** on restart it found and saved pictures for all four Crash games in 7 s. Crash 1, 2 and 3 have no region in
their names, so they got the European boxes; Crash Bash got the USA box. The stick kept Laurie's own covers, because a cover
already on the stick is never replaced.
