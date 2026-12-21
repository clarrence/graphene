# Research, 12 Dec 2026 (studio batch 1)

Five Sonnet helpers, one narrow brief each, web only, nothing touched. **Every file here is a draft until the checker's verdict in `QA-2026-12-12.md`.** Confidence is the helper's own; "measured" lines were added by the code instance from the stick the same evening.

| File | Strand | Headline |
|---|---|---|
| `switcher.md` | S3 | No permission-free API says an app is running; UsageStats over an adb app-op is the only honest "recent"; the launch intent already resumes a task |
| `music.md` | S2 | Listener grant via `cmd notification allow_listener` (exists on Fire OS 8, measured); NTS has a Media3 session (measured playing, state 3); SmartTube session measured earlier; Bandcamp unproven |
| `remote.md` | S7 | Buttons 1 and 2 never reach a running app; mic closed; ordinary keys incl. Play/Pause, Rewind, FF, Menu do reach apps (Amazon doc); Pro controller gyro unlikely on Android 11 |
| `place.md` | S8 | Open-Meteo marine gives Severn-scale tides keyless (~1 KB); soil temp at 6 cm is the honest "sow now"; veg/birds must be hand-written and baked; aurora Kp from NOAA as a rare moment |
| `look.md` | S5 | TV numbers (5% safe area, 26 px floor stands); token roles; kids warm/saturated vs grown-up cool/desaturated; TE principle = one idea per screen, fixed control-to-meaning |

Measured on the stick, 12 Dec, read-only:
- `dumpsys media_session`: `app.smarttube.fdroid` session, state 3, 16:4x; `nl.sanderjanssen.ntstv` session, state 3, 17:1x. Both carry position and actions.
- `cmd notification` subcommands exist on this Fire OS 8.
- `cmd appops get tv.graphene GET_USAGE_STATS` → "No operations" (not yet granted; command works).
- `com.bandcamp.android` declares two `android.intent.action.VIEW` filters. `nl.sanderjanssen.ntstv` declares none.
- `enabled_notification_listeners` is empty.
