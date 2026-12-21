# Stick handover, 12 Dec 2026 (for another chat)

Written 12 Dec 2026, about 21:12, from read-only checks (`dumpsys`, `pm list`, `service check`) and the notes. Nothing was installed, opened or changed on the stick.

Tags: **[M]** measured just now · **[R]** measured earlier, from `specs/RELEASES.md` or notes · **[D]** design intent, not measured · **[U]** unmeasured.

## 1. One-line state

gra-phene (package `tv.graphene`) is on the stick as release 5, "the look" (tag `on-stick-2026-12-12-5`, installed 21:00:43). Its Home helper is bound. The stick is busy: NTS is in front and the 1-minute load average is about 10 on four cores. Background memory read today is over budget.

## 2. What is on the stick now

| Item | Value | Tag |
|---|---|---|
| Device | AFTKM, Fire OS 8.1.8.6, 32-bit userspace; ADB `192.168.0.182:5555` | [R] |
| gra-phene | versionName `0.1-wireframe` (never bumped), versionCode 1, lastUpdateTime 2026-12-12 21:00:42 | [M] |
| Release on stick | `on-stick-2026-12-12-5`, APK 21,986 bytes (per RELEASES.md) | [R] |
| Install check | `service check package` answers "found" | [M] |
| Home helper | `tv.graphene/.HomeService` has a ServiceRecord (bound) | [M] |
| Front app | `nl.sanderjanssen.ntstv/.MainActivity` (NTS). gra-phene is not in front | [M] |
| Load | 1-min 10.49, 5-min 9.94, 15-min 9.72; uptime 1h22m | [M] |
| Disabled packages | 83 (`pm list packages -d`). Includes `com.amazon.tahoe` (Kids), `com.amazon.spiderpork` (Luna), `com.firestick.homeredirect` (old helper) | [M] |

Third-party packages installed (`pm list packages -3`):

| Package | App | Notes |
|---|---|---|
| `tv.graphene` | gra-phene | ours |
| `app.smarttube.fdroid` | SmartTube | YouTube, tile named YT-updater |
| `com.limelight` | Moonlight | own icon still pending (amendment 27) |
| `com.stremio.one` | Stremio 1.14.0 | |
| `com.bandcamp.android` | Bandcamp 3.3.6 | Uncle Lol's shelf only |
| `nl.sanderjanssen.ntstv` | NTS 1.2.0 (unofficial) | Uncle Lol's shelf only |
| `no.mwmai.usm2.debug` | USM 2 (community rebuild) | Sam's shelf only; law 3 asks if she owns USM 2 |
| `no.mwmai.pcleague.debug` | PC League (community rebuild) | Sam's shelf only |
| `com.firestick.homeredirect` | old helper | disabled, not used |

## 3. Memory and heat

**Memory** [M], `dumpsys meminfo tv.graphene`, read at about 21:12 with NTS in front:
- TOTAL PSS **17,151 KB (16.7 MB)**. RSS 35,986 KB. Swap PSS 6,648 KB.
- Budget in background: **10 MB**. This reading is **over it**.
- Earlier background reads on 12 Dec: 9.1 MB and 9.95 MB, both just after a restart [R].
- Cause not found. Re-read cold, with gra-phene not in front and after a restart, before deciding anything.
- On-screen budget is 24 MB. On-screen memory has **not** been measured on the stick since release 2 [U].

**Heat** [M], `dumpsys thermalservice`, about 21:12:

| Sensor | Cached | Current (HAL) |
|---|---|---|
| CPU | 49.6 °C | **60.0 °C** |
| GPU | 35.2 °C | 41.7 °C |
| Skin | 35.2 °C | 41.5 °C |
| Battery | 34.5 °C | 41.2 °C |

- This is **not a cold read**. It is under load (NTS playing, load about 10, after installs today).
- Laurie's 3 Dec idle reading was CPU 41.5 °C, a different condition. Do not compare the two as if they were the same test.
- One sample, room temperature not recorded [M].

## 4. Budgets

Source: `specs/constitution.md` and `specs/010-studio.md` §5.

| Budget | Limit | Last measured |
|---|---|---|
| APK size | 43,008 bytes (42 KB) | 21,986 on stick [R]; 22,990 on disk, not on stick (see §8) |
| RAM, on screen | 24 MB PSS | not measured on stick since release 2 [U] |
| RAM, background | 10 MB PSS | **16.7 MB today** [M] |
| Frame time | 16.7 ms worst | 5.6 / 13.0 / 53.9 ms on release 2 [R]; not measured since, on the stick [U] |
| Frames at rest | 0 (one drawing a minute for the clock) | 0 on the virtual telly [R] |

## 5. Home, Back and the helper

- Home returns to gra-phene in about 270 ms. Three Home presses in a row reach the stock home (the escape hatch) [R, spec 003].
- **Every reinstall clears the helper's switch.** Run the switch-on lines again after every `adb install -r` [R, spec 003, corrected 12 Dec].
- The 4 Dec "Home dead at 02:10" fault: cause not found. A reinstall that night may be the reason [R].
- 12 Dec fix (release 4): gra-phene ignores the stock home re-announcing itself while gra-phene is in front; it leaves Settings alone for 4 s. Cause was the stock home sitting on a DNS error page and churning [R].
- Stock home still shows "Home is Currently Unavailable" for DNS-blocked names. Laurie asked whether that can be the main state of the "other home" for now [R, amendment 40]. Not changed.
- Two-step switch-on (the helper, not the stock home):

```bash
adb -s 192.168.0.182:5555 shell settings put secure enabled_accessibility_services tv.graphene/tv.graphene.HomeService
adb -s 192.168.0.182:5555 shell settings put secure accessibility_enabled 1
```

- Closing idle apps from inside gra-phene does not work (Fire OS ignores it). Only `adb shell am kill` works. Do not try again [R, amendment 31].

## 6. Kids, Luna and the debloat

- Kids (`com.amazon.tahoe`) and Luna (`com.amazon.spiderpork`) are disabled [M].
- Unverified: whether the parental PIN still asks with Kids off. If the PIN stops asking, undo Kids:

```bash
adb -s 192.168.0.182:5555 shell pm enable com.amazon.tahoe
```

- Hardcore debloat (`001-GrapheneCouch/stick/hardcore_debloat.sh`) is written and **not run**. It needs Laurie's yes. Dry run by default; `APPLY=1` switches things off; writes its own undo. Fresh copy first: `/Volumes/OWC-SSD/claude dumping/stick-copy-2026-12-03-before-debloat/`.
- The 83 disabled packages were not diffed against a baseline in this check [U].

## 7. Music and the listener

- Ear (`tv.graphene.Ear`) is granted notification listener access. Grant set from the Mac with `cmd notification allow_listener` [R, release 2].
- NTS now-playing line and Play/Pause work in the virtual telly against the real NTS app (6 presses of 6) [R].
- **Play/Pause on the stick itself: not seen yet** [U]. Needs Laurie's remote.
- Undo the listener:

```bash
adb -s 192.168.0.182:5555 shell cmd notification disallow_listener tv.graphene/tv.graphene.Ear
```

## 8. Git and build state (read this before any install)

- This checkout is **shared by several chats**. Current branch: `alive`.
- Other branches: `login-and-moments`, `master`, and `sky` (worktree `/Volumes/OWC-SSD/claude-dumping-worktrees/graphene-sky`, the 6 Dec big-sky work, parked until Laurie has seen a fake-day build).
- Uncommitted now [M]:
  - `app/src/tv/graphene/GridView.java`: 65 lines added since the release-5 commit. **Not on the stick.**
  - `specs/RELEASES.md` modified.
  - Untracked: `design/SKETCHPAD_BRIEF_2026-12-06.md`, `design/SKETCHPAD_BRIEF_v2_2026-12-06.md`, `design/shelf-unclelol-moonlight-emulator-2026-12-12.png`, `specs/009-in-tune-with-nature.md`, `specs/017-carry-on.md`, `specs/USM_PLAN.md`, `specs/research-2026-12-06/`.
- `app/build/gra-phene.apk` on disk: **22,990 bytes**, built 21:10, `.gitignore`d. This is **not** the stick's build.
- Tags on the repo: `on-stick-2026-12-04`, `on-stick-2026-12-12-1` … `-5`.
- Before any `git checkout <commit> -- app` in this shared tree, run `git status` and ask whether the 65 lines in `GridView.java` are someone else's.

Undo to release 4 (commit `ab712d7`), per RELEASES.md:

```bash
cd /Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch
git checkout ab712d7 -- app && app/build.sh
adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk
```

Then run the two switch-on lines in §5.

## 9. Open items

**Sofa tests owed from Laurie** (only she can press these):
1. Release 5: open gra-phene once from the app list. Judge radius 8, the dash clouds, the smaller WASD keys [R, spec 014 §3].
2. Release 4: Settings opens from the stock home; Home brings gra-phene back; "The stick" tile opens the settings app.
3. Release 2: Play/Pause on the stick's remote stops and starts NTS.
4. Release 2: with NTS playing, press Home. The line should appear within a minute. Tell what it said.

**Measurements owed** (after Laurie has opened gra-phene once, and after the stick has cooled):
- On-screen PSS (budget 24 MB) and background PSS (budget 10 MB, read cold after a restart).
- Frame time on the stick (budget 16.7 ms) with `dumpsys gfxinfo tv.graphene framestats` or the existing dump.
- Temperature, cold, for the "coldest since grains on a beach" headline.

**Decisions for Laurie** (`specs/010-studio.md` §9):
1. Sign-off default: QA-passed builds go to the stick without her look; look changes sit behind a flag until she has seen them. Tighter or looser?
2. Pro remote: owned, paired? The key test is ten minutes with her at the telly.
3. USM 2 and PC League are debug builds of community rebuilds. Does she own USM 2? (law 3)
4. First strands this fortnight: S1+S4 (shelves) and S2 (music), S3 when research lands. Or lead with look (S5/S6)?

**Known issues:**
- Background PSS 16.7 MB, over the 10 MB budget [M]. Cause unknown.
- Load about 10 on four cores with NTS in front [M]. Cause not checked.
- `system_server` restarted twice today with `SIGBUS` in the PackageInstaller thread, during a 63 MB install from another session [R, release 2]. Before any install: `adb shell service check package` must answer "found" (it does now [M]).
- Moonlight's picture is still the stock one. Changing it means re-signing Moonlight, uninstalling once and re-pairing with the Shard. Waiting on Laurie's artwork [R, amendment 27].
- Office Space (Laurie owns it on BozosCorp's video service) cannot be reached: no video package found enabled [R, amendment 40].
- Shard (`192.168.0.86`) hibernates and does not wake over the network (BIOS). Its power button is step 0 of any Shard batch [R, spec 010 §2].

## 10. Standing rules that bind the stick

- Reversible only: `pm disable-user --user 0`. Never uninstall a system package. Never touch `com.amazon.tv.launcher` or `com.amazon.firehomestarter`.
- Never open a screen on the stick over ADB (`am start`, `monkey`) without asking Laurie first. Read-only `dumpsys`, `pm list` and `settings get` are fine.
- Never read or print `helper-apk/src/.../Secrets.java`.
- Nothing internet-exposed. The launcher's two internet requests (weather, and Wessex Water storm overflow), twice an hour each. A third needs Laurie's yes.
- No "Amazon" on screen. Say "BozosCorp" in conversation, never the company name.
- No piracy. Games and media she owns only.
- Measure, don't trust self-reports. Keep verified, design-intent and unmeasured apart.
- Zero frames at rest. Never fake "live".

## 11. Read-only checks that are safe to run

```bash
adb -s 192.168.0.182:5555 shell dumpsys package tv.graphene | grep -E "versionName|lastUpdateTime"
adb -s 192.168.0.182:5555 shell service check package
adb -s 192.168.0.182:5555 shell dumpsys thermalservice | grep Temperature
adb -s 192.168.0.182:5555 shell dumpsys meminfo tv.graphene | grep TOTAL
adb -s 192.168.0.182:5555 shell dumpsys activity activities | grep -m2 mResumedActivity
adb -s 192.168.0.182:5555 shell pm list packages -d
```

Note: macOS has no `timeout` command. Use `perl -e 'alarm 12; exec @ARGV' adb ...` to cap a call.

## 12. Where to read more

- `001-GrapheneCouch/specs/RELEASES.md`: every release, with measures and undo lines (newest first).
- `001-GrapheneCouch/specs/010-studio.md`: the studio pipeline, gates, QA lists, strands and the decisions list.
- `001-GrapheneCouch/specs/003-home-and-back.md`: Home, the helper, switch-on and undo.
- `001-GrapheneCouch/specs/011-music.md`, `012-home-back-and-people.md`, `013-game-shelf.md`, `014-the-look.md`.
- `001-GrapheneCouch/specs/constitution.md`: budgets and rules.
- `CLAUDE.md` in the project root: the law, the amendments, the cast.
