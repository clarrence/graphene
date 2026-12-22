# 051 · Flash games on the stick

21 Dec 2026, flash-games chat. Laurie: "put in some of my favorite Flash games, like the dolphin game where you dive in and
out of the water and you fly up into space."

Status: **Ruffle downloaded and built in; it plays Ruffle's own test files on the virtual telly. No game yet, nothing on the stick.**
Waiting on Laurie for: the game's name confirmed and the rest of his list. Waiting on the coordinating chat for: a stick install
from a clean copy (`bash flash/build.sh` makes `flash/build/gra-phene-flash.apk`, 5,157,393 bytes), then speed and heat.

## 1. In one paragraph

A small helper app of our own, `tv.graphene.flash`, plays one Flash file with **Ruffle** (the open-source Flash player) inside
the stick's own web engine. gra-phene only lists the files and hands one over, exactly as it does with RetroArch. Flash games
sit in a folder, `RetroArch/roms/flash/`, and show on the **Arcade** card of the Retro games screen. The launcher grew by four
lines; the player is not built into it.

## 2. The player: what was weighed

| Option | Verdict | Why |
|---|---|---|
| **Our helper + Ruffle's web build** | **Chosen** | We own the buttons: remote and controller become keyboard and mouse. No internet permission at all. The stick's web engine is Chromium 152 (measured on the stick, 21 Dec), far newer than Ruffle needs. |
| Ruffle's own Android app | Fallback | Has a 32-bit build (per its README), but its own to-do list says controller input is "not yet supported" and it calls itself "very early stage". Whether a remote's arrows reach a game is unverified. |
| Adobe's old Flash Player for Android | No | Abandoned in 2012, known security holes, not licensed for use, does not run on Android 11. |
| A RetroArch Flash core | None found | Not researched further; no known 32-bit Android core. |

Ruffle's coverage by its own count (ruffle.rs/compatibility, undated): ActionScript 1 and 2 language 99 %, API 82 %;
ActionScript 3 language 90 %, API 82 %. Games from about 2004 to 2009 are mostly ActionScript 2 and are the good bet.
**Speed on the stick's four small cores is unmeasured**: that is the main risk, and only a real game on the real stick answers it.

## 3. The games: where each stands

The law: games he owns, or freeware. No cracked, repacked or lock-stripped files.

**Dolphin Olympics 2** (Alan Rawkins, about 2007). Name still to be confirmed by Laurie.

- Verified on the maker's own site (high): rawkins.com is alive and still lists both Dolphin Olympics games as free Flash
  games, "should still work if you have Flash installed". He also sells a newer remake, **Dolphin Up** (Steam, phones).
- Not found (high that it is absent from the pages read): any licence, or any word on keeping a copy or playing offline.
- So its standing is: **free to play in a browser; keeping a copy is unstated.** Not "freeware with permission". Laurie's call.
- Three honest routes, best first:
  1. **Ask him.** One short email from Laurie to the address on his site: may I keep a copy to play at home on my telly?
     A yes makes it clear.
  2. **Play it from his own page.** The helper could fetch the file from rawkins.com each time, as a browser would, and keep
     no copy. Needs the internet for that one game and a small addition to the helper. Not built.
  3. **Buy Dolphin Up** for a phone or the Shard. A different game, but his, and it pays him.
- Controls: arrow keys (medium confidence, from portal descriptions). Suits the remote. Whether its menu needs a mouse click is
  unknown; the helper's pointer covers that. ActionScript version, size, any site lock: unknown until the file is seen.

**Likely others** (a helper's survey, mostly from memory, low to medium confidence; check each before use):

| Standing | Games |
|---|---|
| Maker sells it now: buy it, do not copy the old one | Line Rider, Fancy Pants, Alien Hominid, Learn to Fly, Motherload, Interactive Buddy, Stick RPG |
| Uses someone else's property: no | Super Mario 63, Pingu throw, Club Penguin |
| Free in a browser, copies unstated: Laurie's call, ask the maker | N, QWOP, The World's Hardest Game, Canabalt, Yeti Sports, Helicopter Game, Bowman, Desktop Tower Defense, Crush the Castle, Kitten Cannon |
| Released free by the maker | Ninja Kiwi's old games, but only inside their Steam app for Windows: no use on the stick, fine on the Shard |

The big archives (Flashpoint, the Internet Archive's Flash library) are preservation projects **without** blanket permission
from makers; Flashpoint removes games when makers ask (Nitrome did). They are not a licence. Not used here unless Laurie decides
otherwise for a named game.

## 4. Controls

The helper turns buttons into keys. Tested on the virtual telly (section 7).

| Button | Becomes |
|---|---|
| Arrows, the controller's stick and cross | Arrow keys |
| OK, A | Space |
| B / X / Y | Shift / Z / X |
| Play | Enter |
| Menu, or Start | The pointer on or off: arrows move it (a held arrow speeds up), OK is the mouse button, hold OK and move to drag |
| Back, or Select | Out |

A game can have its own buttons: a text file beside it with the same name ending `.keys`, lines like `A=UP` or `OK=ENTER`.

Fit by kind: **keyboard games** (the dolphin, N, QWOP, Hardest Game) suit the remote. **Mouse-aim games** (Bowman, Crush the
Castle) are playable with the pointer but slow. **Fast mouse games** (tower defence, Line Rider drawing) are a poor fit.

## 5. Size on the stick

- The stick has 536 MB free (measured 21 Dec).
- The helper without Ruffle: 16,612 bytes.
- The helper with Ruffle inside: **5,157,393 bytes** (measured). Ruffle's one needed `.wasm` is 14 MB and packs to about 5.
  The second `.wasm`, for old web engines, is left out. The web engine will also keep a compiled copy in the helper's cache;
  how big is unmeasured (guess: 15 to 30 MB).
- Flash games are small: usually 1 to 10 MB each.
- gra-phene itself: unchanged at 1,442,625 bytes (the four lines round away).

## 6. Downloads that need Laurie's yes (one list)

| # | What | From | Size | For |
|---|---|---|---|---|
| 1 | **Done** (Laurie, 21 Dec, by way of the coordinating chat: "Yes, it's fine to download Ruffle Player, Ruffle's GitHub."). Ruffle web build, nightly 2026-12-21, `ruffle-nightly-2026_12_21-web-selfhosted.zip` | github.com/ruffle-rs/ruffle/releases | 10,476,266 bytes; SHA-256 `ae5ce755…431036` matched GitHub's | Unpacked in `/Volumes/OWC-SSD/_unsorted/claude dumping/ruffle-web/`; the zip in `ruffle-download-2026-12-21/`. Licences MIT and Apache 2.0, both copied into the app. |
| 2 | **Done.** Two of Ruffle's own test files: `example.swf` (640 bytes), `frames.swf` (1,032 bytes) | github.com/ruffle-rs/ruffle (`web/packages/selfhosted/test_assets/`, `exporter/integration_tests/`) | 1,672 bytes | In `ruffle-download-2026-12-21/tests/`. They draw plain shapes; neither takes keys. |
| 3 | Dolphin Olympics 2 | **Not yet.** Depends on section 3: the maker's yes, or Laurie's decision. | unknown, likely under 5 MB | The game. |

Nothing is installed on the stick by this chat. The coordinating chat owns installs.

## 7. What was built, and what was tested

Built (21 Dec 2026):

- `flash/` : the helper. `AndroidManifest.xml`, `src/tv/graphene/flash/Play.java`, `build.sh`. Plain Java, one screen, signed
  with gra-phene's key. **No internet permission**; the page inside may only ask for our own files and the one game file,
  everything else is answered "not found". Without Ruffle in the build it says so plainly and shows each key it is sent.
- `app/src/tv/graphene/Apps.java`: a `flash` folder (`.swf`) on the Arcade card; `FLASH`, the helper's name.
- `app/src/tv/graphene/GridView.java`: `shelfGame` sends a `.swf` to the helper instead of RetroArch; "back to" remembers it;
  if the helper is missing the shelf says "The Flash player is not on this telly yet."

Tested on the virtual telly (`graphene`, Android 15, 64-bit, web engine 159; **not** the stick's Android 11, 32-bit, engine 152),
with a 49-byte stand-in file that is not a game. Pictures in `specs/qa-flash-2026-12-21/`.

| Check | Result |
|---|---|
| Helper builds and installs | Pass |
| Left arrow reaches the page as ArrowLeft (37) | Pass |
| Controller A reaches the page as Space (32) | Pass |
| Menu shows the pointer; arrows move it; the page sees the mouse move | Pass |
| OK with the pointer makes a click on the page | Pass (after a fix: a made-up mouse press was ignored, a made-up finger tap works) |
| Back leaves the helper | Pass |
| Arcade card counts the file ("1 game"); its shelf shows it | Pass |
| OK on the shelf opens the helper; Back returns to gra-phene; "back to" names the game | Pass |
| Helper removed: shelf says the player is not on this telly; no crash | Pass |
| `bash app/build.sh`, `zsh tools/voice_test.sh` | Pass |

Second round, same evening, with Ruffle built in (pictures 6 and 7):

| Check | Result |
|---|---|
| Ruffle starts inside the helper with no internet permission | Pass |
| `example.swf` and `frames.swf` draw, letterboxed to the screen | Pass |

**Not tested:** keys or pointer reaching a real Flash game (the test files take no input); any game playing; sound; speed and
heat on the stick; the stick's 32-bit web engine; the controller's stick as arrows (the virtual telly has no controller); the
`.keys` file; dragging.

## 8. Risks

1. **Speed.** Ruffle on four Cortex-A55 cores is unmeasured. A 2007 game is likely fine; a heavy 2011 one may crawl.
2. **Ruffle gaps.** Some games do not run right in Ruffle. Known only per game.
3. **Site locks.** Some Flash games refuse to run away from their home site. We do not strip locks; such a game needs route 2
   (play from the maker's page) or the maker's help.
4. **Permission.** The helper needs "read the games folder" granted from the Mac, as gra-phene did.
5. **The look.** Flash games sit under Arcade with no card of their own. A Flash card would need a pixel picture in the
   pack's manner and Laurie's eye first (amendment 46 f), so it is not built.

## 9. Next steps, in order

1. Laurie: confirm the game, give the list, say yes or no to downloads 1 and 2.
2. ~~Download Ruffle, build, play a Ruffle test file on the virtual telly.~~ Done.
3. Coordinating chat: install the helper on the stick, grant the folder, measure speed and temperature with a test file.
4. Per game: settle its standing (section 3), then put the file in `RetroArch/roms/flash/`.
