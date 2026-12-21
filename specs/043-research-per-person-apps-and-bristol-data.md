# 043 Research: per-person apps and Bristol data

Date: 14 Dec 2026. Tags: "read on the page" = I opened the page. "search snippet" = I saw only a search summary. "my inference" = my reasoning, not sourced.

## Question 1: per-person app state without root

### SmartTube (app.smarttube.fdroid)
- The README has no accounts or profiles section. It covers sign-in, which changes recommendations, and TV-code linking. Read on the page. https://github.com/yuliskov/SmartTube
- Issue 3697 asked for local profiles, each with its own watch history, subscriptions and playlists. No maintainer replied. It closed "not planned" on 24 Feb 2026 in an automatic bulk close. Read on the page. https://github.com/yuliskov/SmartTube/issues/3697
- Open issues 6359 and 4384 (removed profiles reappear; SponsorBlock settings shared across profiles) suggest profile code exists in some builds. Titles read on the page. https://github.com/yuliskov/SmartTube/issues/6359 and https://github.com/yuliskov/SmartTube/issues/4384
- I found no way to pick a profile from outside the app (no intent, deep link or activity). Not found. I did not read the wiki.

### Stremio
- One account syncs library, watch progress and add-ons across devices. Search snippet, third-party guide only. https://stremio-docs.pages.dev/using-stremio/sync-and-multiple-devices
- I found no built-in profiles. Stremio's official help was not read. Not confirmed.
- A third-party add-on, PEZZHUB Profile Manager, claims up to 12 profiles and keeps library snapshots on its server. Search snippet only. https://stremio-addons.net/addons/pezzhub-profile-manager. Privacy cost: data leaves the stick. Not recommended.

### Fire OS and Android options
- Fire TV Profiles: six per device, up to four Kids. Each has its own home screen and viewing history. Subscriptions are shared. The 1st-generation Stick lacks them. Search snippet. https://www.tomsguide.com/how-to/how-to-add-fire-tv-profiles and https://support.tcl.com/what-are-fire-tv-profiles. Confidence medium: I did not confirm the 4K on Amazon's own page. Not found: whether the launcher can switch profiles.
- Android TV's own multi-user is weak. YouTube allows one signed-in user at a time. Read on the page (2020). https://www.androidpolice.com/2020/04/11/6-years-after-launch-android-tv-still-lacks-multiple-user-profiles/
- Second copy under another package name: re-signing gives a new signature. Store updates of the original would not reach it, and sign-in or signature checks may break. My inference; not researched.
- adb backup: the manifest page says allowBackup defaults to true, and "false" blocks even full adb backup. Read on the page. https://developer.android.com/guide/topics/manifest/application-element#allowbackup. Not found: adb backup status on Android 11. The adb page was too long to read.
- run-as: needs a debuggable app. Store builds fail with "not debuggable". Search snippet. https://docs.talsec.app/appsec-articles/articles/breaking-the-android-sandbox-and-how-to-defend-against-it
- pm clear wipes an app's data for that user, which signs everyone out of that app. My inference.

### Recommendation
Use Fire TV's own profiles, if the 4K has them, for separate home screens and history. Let each person sign into their own YouTube or Stremio account on the stick. The launcher picks the shelf and the app, not the account. Do not clone apps: re-signing is the most work and breaks updates. Honest limit: I found no outside way to switch SmartTube or Stremio accounts, so per-person data inside those apps stays shared on the stick.

## Question 2: Bristol data

Ranked for a family telly. All need no key and one GET. Example point: Bristol centre, 51.45, -2.59.

1. **Flood warnings (Environment Agency).** https://environment.data.gov.uk/flood-monitoring/id/floods?lat=51.45&long=-2.59&dist=10. The lat/long filter is read on the page; the exact URL is my inference. Licence: Open Government Licence v3.0 (read on the page). Attribution: "this uses Environment Agency flood and river level data from the real-time data API (Beta)" (read on the page). Line: "No flood warnings near you today." Safety first, so top. Show its age.
2. **Tide (Environment Agency tide gauges).** Station list: https://environment.data.gov.uk/flood-monitoring/id/stations?type=TideGauge. Pick the Avonmouth/Portbury station; sources disagree on its ID, so check. No key, OGL v3.0, readings about every 15 minutes (read on https://api.gov.uk/ea/tide-gauge/). Attribution: "This uses Environment Agency tide gauge data from the real-time data API (Beta)". Line: "The tide is coming in, high at 14:10."
3. **Air quality and grass pollen (Open-Meteo).** https://air-quality-api.open-meteo.com/v1/air-quality?latitude=51.45&longitude=-2.59&hourly=pm2_5,european_aqi,grass_pollen. No key for non-commercial use; model updates every 12 to 24 hours (read on https://open-meteo.com/en/docs/air-quality-api). Pollen is Europe-only, in season. Attribution to CAMS and Open-Meteo required (read on the page). Line: "Air is clean. Grass pollen is high today." It is a model, not a measurement.
4. **Grid carbon intensity, South West.** https://api.carbonintensity.org.uk/regional/regionid/11. Region 11 is South West England (read on the live response). Licence CC BY 4.0 (read on https://carbonintensity.org.uk/), so attribution is needed. Forecast updates every 30 minutes (methodology, read on the page). No key was stated on the page; not confirmed. Line: "Power is cleaner now. Good time for the washing machine."
5. **Recent wildlife sightings (iNaturalist).** https://api.inaturalist.org/v1/observations?lat=51.45&lng=-2.59&radius=10&d1=2026-12-01. Parameters come from secondary sources; the official docs did not load. Anonymous reads allowed (search snippet). Rate limit unclear: 60 to 100 requests a minute reported, unverified. Photo licences vary per record (my inference). Line: "Robins were seen near you this week." Can be empty.
6. **Space weather (NOAA SWPC).** https://services.swpc.noaa.gov/json/planetary_k_index_1m.json. File exists in the directory listing (search snippet). Fields and licence not checked. Line: "Northern lights are unlikely tonight." Low value for a family.

Not found: a Bristol council events or library feed with a stable URL. The council says its open data is OGL 3.0 (search snippet, https://www.bristol.gov.uk/council/data-protection-and-foi/open-data). The 2019 API address is probably out of date, and some datasets carry Ordnance Survey terms. Met Office feeds were not checked.

Sources used are listed inline above.
