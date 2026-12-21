# 011: sideloaded app banners — the graphene edge

*13 Dec 2026. First build. **Tried on the stick for NTS and Bandcamp and it did not work: the stock home showed no new pictures, cause unknown.** NTS was put back to the original; Bandcamp is still the re-signed build. Current state and next steps: `012-plan-and-design-handover-2026-12-13.md`, which wins over anything below. The claim below that `com.amazon.cloud9` is the video player is a guess from its name, not checked.*

## What this is

The stock BozosCorp launcher shows a 320×180 banner for each sideloaded app in its app row. Most of ours look boring or broken: Bandcamp has no banner at all (gets stretched icon), NTS reuses its square icon, and the others have their stock branding. Laurie asked for all of them to have "a graphene edge and some snazzy vibezzz."

## What was built

Five banners, one per sideloaded app, all sharing the graphene night-sky language:

| App | Package | Symbol | Accent | Has banner already? |
|---|---|---|---|---|
| Moonlight | `com.limelight` | WASD keys (Laurie's pick, amendment 33) | `#2A85FF` blue | Yes (`atv_banner.png`) |
| SmartTube / YT-updater | `app.smarttube.fdroid` | Download arrow (amendment 33) | `#FF4444` red | Yes (`app_banner.png`) |
| Stremio | `com.stremio.one` | Clapperboard + play triangle | `#8B5CF6` purple | Yes (`ic_banner.png` + XML) |
| NTS | `nl.sanderjanssen.ntstv` | Broadcast waves | `#FF6B2B` orange | No (reuses icon) |
| Bandcamp | `com.bandcamp.android` | Vinyl record | `#1DA0C3` teal | No |

**Design language (all five):** dark gradient sky (`#141B2D` → `#0A0D12`), stars at two opacities, horizon line at y=120, Montserrat ExtraBold, app name + subtitle in `#EEF1F6` / `#5D6B85`.

**Bandcamp extras:** added `android:banner` attribute, `LEANBACK_LAUNCHER` category and `uses-feature android:software.leanback` (not required) so it appears properly in the Fire TV app row. This is the "widescreen" fix Laurie asked for — the app's main activity already allows landscape, so it should render widescreen on Fire TV with these manifest changes.

## How it was done

1. Pulled APKs from stick via ADB
2. Decompiled with `apktool d` (installed via Homebrew, 3.0.3)
3. Created 320×180 PNG banners with ImageMagick (`magick`)
4. Replaced/added banner in each decompiled APK's resources
5. Rebuilt with `apktool b`
6. Signed with `graphene-debug.keystore` (RSA 2048, alias `graphene`, pass `graphene`)

**Tools installed this session:** `apktool` (Homebrew, 3.0.3).

## Where the files are

- Banners (PNG, 320×180): `design/banners-2026-12-13/` (in this repo)
- Signed APKs + keystore: `/Volumes/OWC-SSD/claude dumping/graphene-apks-2026-12-13/`
- Decompiled trees: scratchpad (session-only; re-decompile from pulled APKs if needed)

## Re-signing consequences

Re-signing with a different key means Android requires uninstall before reinstall. Data lost per app:

| App | What's lost | Recovery |
|---|---|---|
| NTS | Login | Re-login |
| Bandcamp | Login | Re-login |
| SmartTube | Settings, recommendations | Reconfigure |
| Stremio | Addons, settings, watch history | Reinstall addons, reconfigure |
| Moonlight | **Shard pairing** | Needs Sunshine running on Shard, re-pair |

**Recommendation:** do NTS + Bandcamp first (cheap). Do SmartTube + Stremio next (moderate setup). Leave Moonlight until the Shard is awake and ready.

## Install commands (not run — awaiting QA + Laurie's approval)

```bash
# NTS
adb -s 192.168.0.182:5555 uninstall nl.sanderjanssen.ntstv
adb -s 192.168.0.182:5555 install /private/tmp/claude-501/s/069108886904/scratchpad/apk-work/ntstv-graphene-aligned.apk

# Bandcamp
adb -s 192.168.0.182:5555 uninstall com.bandcamp.android
adb -s 192.168.0.182:5555 install /private/tmp/claude-501/s/069108886904/scratchpad/apk-work/bandcamp-graphene-aligned.apk

# SmartTube
adb -s 192.168.0.182:5555 uninstall app.smarttube.fdroid
adb -s 192.168.0.182:5555 install /private/tmp/claude-501/s/069108886904/scratchpad/apk-work/smarttube-graphene-aligned.apk

# Stremio
adb -s 192.168.0.182:5555 uninstall com.stremio.one
adb -s 192.168.0.182:5555 install /private/tmp/claude-501/s/069108886904/scratchpad/apk-work/stremio-graphene-aligned.apk

# Moonlight (last — loses Shard pairing)
adb -s 192.168.0.182:5555 uninstall com.limelight
adb -s 192.168.0.182:5555 install /private/tmp/claude-501/s/069108886904/scratchpad/apk-work/moonlight-graphene-aligned.apk
```

Undo any: reinstall the original APK from `apk-shelf/` or the pulled copy.

## Office Space (separate from banners)

Laurie wants Office Space back — a film she owns on BozosCorp's video service. The video player (`com.amazon.cloud9`) was disabled in the debloat. Re-enable:

```bash
adb -s 192.168.0.182:5555 shell pm enable com.amazon.cloud9
```

May also need the media player runtime:
```bash
adb -s 192.168.0.182:5555 shell pm enable com.amazon.alexamediaplayer.runtime.ftv
```

**Tradeoff:** this is BozosCorp's own app, it phones home. Undo:
```bash
adb -s 192.168.0.182:5555 shell pm disable-user --user 0 com.amazon.cloud9
adb -s 192.168.0.182:5555 shell pm disable-user --user 0 com.amazon.alexamediaplayer.runtime.ftv
```

## Open decisions for Laurie

1. **Are these banners the right design direction?** They're code-generated (ImageMagick), not hand-drawn. The graphene sky unifies them, but they're geometric, not characterful. Laurie may want to draw her own or add cast members.
2. **Which apps to install first?** Recommendation: NTS + Bandcamp (safest), then the rest.
3. **Moonlight: is the Shard pairing worth the risk?** Could save Moonlight for a session when the Shard is running.
4. **Office Space: re-enable cloud9?** It phones home. The alternative is buying Office Space elsewhere (iTunes, Google Play) and playing it through a different app.
5. **Should gra-phene show Office Space as a tile?** Could add it to the shelf as a launcher shortcut if cloud9 is re-enabled.
6. **Football games** (`no.mwmai.usm2.debug`, `no.mwmai.pcleague.debug`): also need banners if the full set is wanted. Skipped because they're on Sam's shelf only.

## QA checklist (studio rules, spec 010)

This is a first build — four eyes before it ships:

- [ ] **Visual:** do the banners read at 10 feet? Contrast ratio against the dark background?
- [ ] **Motion:** N/A (static banners, no animation)
- [ ] **Copy:** are the sublabels right? ("GAME STREAM", "SMARTTUBE", "FILMS & TV", "LIVE RADIO", "MUSIC")
- [ ] **Technical:** do the rebuilt APKs launch? Do they crash on the stick's 32-bit runtime?
- [ ] **Amends pass:** Laurie's feedback incorporated
