# Artwork matcher — briefing for Copilot (20 Dec 2026)

**Stop.** The artwork matcher is already built, tested and deployed. It runs inside `romserver.py` as a background thread (`artwork_loop`). There is no separate `get_covers.py` — that file does not exist.

## What exists

- **Source:** `shard/romserver/romserver.py`, lines 93–295.
- **Tests:** `shard/romserver/test_artwork.py` (7 tests, all pass).
- **Deployed:** the Shard runs `romserver.py` as a systemd service. The artwork thread starts automatically with the server.
- **Tested on the stick:** 19 Dec 2026, all four Crash games got box art within 7 seconds.

## How it works

1. Every 5 minutes (or when the stick opens Retro games), `artwork_once()` scans each ROM folder.
2. For games with no picture beside them, it searches the libretro-thumbnails GitHub repos (cached weekly).
3. Matching: exact name first, then exact title with matching non-region tags. Europe preferred (Bristol family). Ambiguous = skip.
4. Downloads the PNG, validates the magic bytes, writes it beside the game. Never replaces an existing picture.
5. Misses are logged and retried after a week. `MATCHER_VERSION = 2` clears old misses on upgrade.
6. `ARTWORK=0` in the environment switches it off.

## What Copilot should NOT do

- Do not create a separate artwork script. It's all in `romserver.py`.
- Do not attempt to verify the running version on the Shard remotely — the Shard does not wake over the network (BIOS; its power button is step 0).
- Do not rerun the matcher from outside the Shard. It runs itself.

## What Copilot could do (if asked)

- The `TITLE_ALIASES` dict (line 115) handles the `&` → `_` quirk in C&C titles. If more titles fail to match, add them there.
- The 99 unmatched ROMs from the dry run are mostly Japan-only or have no libretro thumbnail at all. That's expected.
- Arcade games (MAME short names like `sf2.zip`) are deliberately skipped — no safe title mapping exists.

## The Shard's only outside request

The artwork thread is the Shard's only internet request (GitHub API + raw.githubusercontent.com), with a 2-second pause between downloads. The ROM server itself is LAN-only with HTTP Basic auth (`login.txt`). Law 4 is respected.
