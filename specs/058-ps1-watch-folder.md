# 058: A watch folder for PlayStation rips (design, not built)

**Cancelled 19 Dec 2026, replaced by spec 059 (games from the Shard).** Laurie: "I'm just going to use the ... ROMs file tree that's already on the shard." Kept as a record.

Laurie, 19 Dec 2026: "I've got some more PlayStation rips that we can add ... maybe we could just do a sort of watch folder type situation."

## Recommendation: the OTG drive is the watch folder

Put a game on the drive, plug the drive into the stick, open Retro games: it is there.

Why this one:
- **It already half works.** Every time Retro games opens, gra-phene looks in `RetroArch/roms/ps1/` on the stick **and on every USB drive** (`Apps.scan`, the `getStorageVolumes()` loop). Files ending `.chd .cue .bin .iso .pbp` show up. No new code is needed for the games themselves. (Confidence high: read from the code. Not yet tried with a real drive on the stick.)
- **The stick stays light.** It has about 690 MB free; one PlayStation game is 300–600 MB as CHD. On the drive, space stops mattering.
- **No background job, no network, no ADB.** Nothing runs on the stick when nobody is looking; nothing is pushed while Laurie is watching.

## What has to be built

1. **Covers from the drive** (gra-phene, small). `Covers.find` looks only in the stick's own `graphene/covers/`. It should also look in `graphene/covers/` on the drive, so a game and its box travel together. About 10 lines in `Covers.java`.
2. **A Mac helper, `tools/ps1_inbox.py`** (run by hand when the drive is plugged into the Mac; no launchd, because launchd cannot reach the WorkDrive, see the memory note on launchd):
   - takes rips from an inbox folder with one sub-folder per owner: `inbox/Sam/`, `inbox/Laurie/`;
   - turns BIN+CUE into one CHD file (`chdman createcd`), then checks it (`chdman verify`);
   - copies it to `RetroArch/roms/ps1/` on the drive;
   - fetches the box from the same library as the Jaguar covers (`tools/get_covers.py` logic), 240 px WebP, into `graphene/covers/` on the drive;
   - writes one line per game into `RIPS.md` on the drive and on the Mac: title, whose disc, date added, CHD checksum.
3. **One test on the stick** before anything else: one game on the drive, check that RetroArch can open it from there (Android 11 limits what apps may read on USB drives; unknown until tried).

## Owned discs only (the law)

The helper cannot prove a disc is owned. So it makes ownership visible and refuses the obvious other cases:
- It reads **only** the inbox, never Downloads or any other folder.
- Every game must sit in an owner's folder; the owner's name goes in `RIPS.md`.
- It refuses anything that looks downloaded: `.mctemp` or MEGA in the path, Internet Archive files (`_meta.xml`, `_files.xml`) beside it, or more than 10 games in one go (a pack, not a shelf of discs).
- Refused files are left where they are and listed; nothing is deleted.
- The MEGA "PSX CHD" folders in `downlaods/` stay off limits whatever the helper says.

## Fallback, if RetroArch cannot read the drive

A Mac-only inbox that pushes each new CHD to the stick's own `RetroArch/roms/ps1/` over ADB, only when nothing is playing. It works today, but the stick fits only one or two games.

## Questions for Laurie

- What format is the new OTG drive? exFAT is best (the stick and the Mac both read it; FAT32 also works for PlayStation games, which are all under 4 GB).
- Which Mac does the ripping? `chdman` must be installed there (Homebrew `rom-tools`), so this needs a yes for that machine.
- Whose discs are the new rips? That name goes in `RIPS.md`.
