# S3 research: an app switcher on Fire OS 8 (draft, Sonnet helper, 12 Dec 2026)

Nothing tested on a stick. Confidence in brackets.

1. `getRunningTasks`, `getRecentTasks`, `getRunningServices` return only the caller's own since API 21/26. Dead for a launcher on API 30. https://developer.android.com/reference/android/app/ActivityManager [high]
2. `moveTaskToFront` needs a task id from those dead lists. Useless. [high]
3. `UsageStatsManager` needs the `PACKAGE_USAGE_STATS` app-op. `adb shell cmd appops set tv.graphene GET_USAGE_STATS allow` should work from the shell user; no Fire OS 8 report found, but the same pattern works on Fire OS 8 for MANAGE_EXTERNAL_STORAGE: https://www.aftvnews.com/how-to-grant-allow-all-the-time-full-file-storage-access-permission-for-any-app-in-fire-os-8-on-the-2nd-gen-fire-tv-stick-4k-4k-max/ [med]. Verify with `cmd appops get`.
4. `queryEvents` gives ACTIVITY_RESUMED / ACTIVITY_PAUSED history: what was in front, not what is alive. Can lag or return nothing (https://proandroiddev.com/why-usagestatsmanager-returned-no-foreground-app-on-a-real-android-phone-d98c58f9a98e). [med]
5. Open-source launchers: FLauncher has no recents (https://github.com/svrooij/flauncher); cleanyourtv mentions a "Recents tool" (https://raw.githubusercontent.com/Gathin23/cleanyourtv/main/SHOWCASE.md); Fox Launcher asks usage access for "last opened"; Open Launcher for GTV has a most-recent row (https://github.com/entertailion/Open-Launcher-for-GTV). No code read. [low]
6. Launching the package's launcher intent with NEW_TASK and no CLEAR_TASK resumes the existing task when the root activity matches; `getLaunchIntentForPackage` already sets NEW_TASK. [med]
7. Audio: `AudioManager.isMusicActive()` needs no permission but names no app [med]; `MediaSessionManager.getActiveSessions` throws SecurityException without a notification listener grant or MEDIA_CONTENT_CONTROL (https://developer.android.com/reference/android/media/session/MediaSessionManager) [high].

**Recommendation.** Keep gra-phene's own list of what it launched, shown as "opened", never "running". Optionally grant GET_USAGE_STATS once over adb and read `queryEvents` to catch apps opened from the stock home; test on the stick first (`dumpsys usagestats`). Resume with the plain launch intent. A "playing" mark comes from media sessions (S2), not from guesses. Never draw "running": no permission-free API can say it, and `killBackgroundProcesses` is already known not to work (amendment 31).
