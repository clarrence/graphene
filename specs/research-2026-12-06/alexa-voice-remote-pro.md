# Alexa Voice Remote Pro: research for a custom launcher (6 Dec 2026)

Research only. 12 web searches (standard mode). Nothing tested on hardware, no adb run, no code touched.

Tags: **[P]** primary source (BozosCorp help page, spec or filing), **[S]** second-hand (review or retailer), **[R]** rumour or inference. Confidence where it matters: high / med / low.

## Bottom line

- Not worth buying for the motion goal. Nothing found shows the remote's motion sensor reaching Android apps, and nobody has published that it does.
- The one open question worth a test is the two customisable buttons. If their presses reach apps as ordinary key codes, the remote adds two inputs for about 23 to 35 pounds. Nobody has published key codes for them, so this is unknown.

## 1. What it is

- Backlit buttons, a Remote Finder speaker, two customisable buttons labelled 1 and 2, and four app shortcuts (Prime Video, Netflix, Disney+, Hulu) [S] Reviewed, https://reviewed.com/home-theater/content/amazon-alexa-voice-remote-pro-review
- Two "Earphones" buttons for Bluetooth pairing and a headphone button [S] Cordbusters, https://cordbusters.co.uk/fire-tv-alexa-voice-remote-pro-review. No headphone jack [S] Tom's Guide, https://www.tomsguide.com/reviews/alexa-voice-remote-pro
- Battery: 2 x AAA. Size 38 x 148 x 18 mm [S] Reviewed (as above). Battery life: not found.
- Backlight is motion-activated, per a retailer listing [S]. The search summary did not name the page; I believe it was Lowe's, https://www.lowes.com/pd/Amazon-Alexa-Voice-Remote-Pro-includes-remote-finder-TV-controls-Backlit-buttons-Requires-Compatible-Fire-TV-device/5014069347, but I did not open it (med).
- Release: introduced November 2022 [S] (third-party compatibility site, https://iospirit.com/products/remotebuddy/hardware/amazon-alexa-voice-remote-pro). No newer Pro revision found (med). Do not confuse it with the 2024 plain Alexa Voice Remote, a different product.
- Price: UK list £34.99 [S] Tech Advisor, https://www.techadvisor.com/article/1971568/test-telecommande-vocale-alexa-pro-amazon.html. Reported cut to £22.99 and £24.99 [S] GB News, https://www.gbnews.com/tech/upgrade-fire-tv-stick-pro-remote. Those reports are undated and I could not confirm current prices. US list $34.99 [S] Techlicious, https://www.techlicious.com/review/amazon-alexa-voice-remote-pro-is-loaded-with-convenience-features/

## 2. Compatibility with the first-generation Fire TV Stick 4K

- Official status: unclear (med-low).
- BozosCorp's compatibility page lists the Fire TV Stick 4K (1st gen) for the 2024 Alexa Voice Remote, not explicitly the Pro [P] https://digprjsurvey.amazon.co.uk/csad/help/node/GGJEXBX2A8S5UMZA
- AFTVNews says the Pro works with the Stick 4K, 4K Max, Cube and the 1st and 2nd gen Fire TV Stick [S] https://www.aftvnews.com/fire-tv-alexa-voice-remote-pro-review-everything-there-is-to-know-about-the-best-fire-tv-remote/
- A Best Buy listing says the Pro is not compatible with the Fire TV Stick (1st gen). That is the non-4K stick, so it does not settle the 4K case [S] https://www.bestbuy.com/site/6522378.p
- Reviewed says some older models are not compatible, including the first-gen Fire TV Stick [S] (Reviewed, above). The wording does not separate the 4K from the non-4K.
- Setup quirk on a 4K Max: the bundled remote had to be paired before the Pro would be accepted [S] https://www.androidauthority.com/amazon-fire-tv-voice-remote-pro-3242341
- Features lost on older sticks: no source found. I did not find any statement that the Pro's buttons, finder or backlight are missing on the first-gen 4K.

## 3. The two customisable buttons

- Set in Fire TV settings: Controllers, then Amazon Fire TV Remotes, then Alexa Voice Remote PRO [S] (search summary of BozosCorp's help text; med). Help pages: https://digprjsurvey.amazon.co.uk/csad/help/node/G73ADFYTCFNU83Y5 and troubleshooting at https://digprjsurvey.amazon.co.uk/csad/help/node/T9cflOKJqwrD7ehM1H (the survey subdomain is odd, but it is BozosCorp's help text as returned).
- Options: launch an app from a list, run an Alexa command, or trigger a saved action [P help page, S reviews].
- Sideloaded apps: one reviewer says they cannot be chosen from the list. A workaround was reported, with no detail [S] (AFTVNews, above). Unverified.
- Spoken-command workaround: a button can repeat a spoken command such as "Turn captions on", reported as clunky but working [S] Digital Trends, https://www.digitaltrends.com/?p=3407073
- Key codes: **not found**. Nobody has published what buttons 1 and 2 send.
- Whether third-party apps receive their presses: **not found**. My inference [R], not sourced: they likely run as a Fire TV action rather than a plain key, the way the stick's branded buttons are intercepted (per the project's own notes). That needs the test in section 7.

## 4. Motion sensors

- No teardown of the Pro found (the search returned iFixit and others for other devices). Its accelerometer or gyro: **unknown**.
- The Astro teardown lists an ICM-20689 6-axis sensor, but that is a robot, not this remote: https://www.ifixit.com/Guide/Amazon+Astro+Chip+ID/156233
- The backlight is motion-activated [S], so something in the remote senses movement. The sensor is not named.
- Exposed to Android apps? **Not found.** Stock Fire TV input is keys and pointer events. A remote's motion sensor is normally kept inside the remote's firmware. My inference [R]: no app-facing motion data. Treat as no until a test says otherwise.

## 5. Remote Finder

- Consumer triggers only: "Find my remote" by voice, the Alexa app, or the Fire TV app's Remote tab (a Remote Finder button, after entering the code on the TV). Remote must be within 30 ft of its paired device [S] https://www.aftvnews.com/how-to-trigger-the-remote-finder-alarm-on-the-fire-tv-alexa-voice-remote-pro/ and [P] help page https://digprjsurvey.amazon.co.uk/csad/help/node/GZMYHMC8FCJDP368
- Speaker: a small speaker, loud enough to hear through a sofa cushion in a quiet room [S] Tom's Guide and Techlicious (above).
- Third-party app trigger: **no developer API found.** The Fire TV developer pages I saw covered voice and media features, not the finder [P] https://developer.amazon.com/docs/fire-tv/voice-enable-your-app-and-content . Treat as no (med). Checking the current docs would settle it.

## 6. Connection

- Bluetooth Low Energy: [P] BozosCorp compliance page lists Bluetooth LE power data, https://digprjsurvey.amazon.com/csad/help/node/TBUMyZm7oUMiUJVC17 . Model G25NBL [S] (iospirit, above). Model numbers PA38CA and PA2M36 appear on that compliance page, but the page does not say which remote they belong to.
- FCC ID: **not confirmed.**
- Input device name, event node, HID descriptor: **not found.** No input event dumps published.
- Fire TV's remote input docs cover remotes and gamepads, including the Bluetooth HID gamepad profile [P] https://developer.amazon.com/docs/fire-tv/remote-input

## 7. Cheaper or better alternatives

A Bluetooth gamepad that the stick already accepts gives button presses, and some controllers carry motion sensors. The stick's Switch Pro Controller is already paired (per the project's notes), so the same kind of test costs nothing. Whether Fire OS exposes any gamepad's gyro to apps is unverified. Air-mouse remotes with a gyro are common, and they usually appear as a pointer rather than as motion data. I did not verify any air-mouse's behaviour on this stick (searches found only [makeuseof list](https://www.makeuseof.com/tag/best-amazon-fire-stick-fire-tv-remote/)). BozosCorp's Fire TV Game Controller is said to have a touchpad and mouse features [S], unverified here.

## Could not find

- Button key codes, or whether apps receive those presses.
- Any teardown, FCC ID, or input dump for the Pro.
- Any app-facing access to the motion sensor.
- Any developer API for the Remote Finder.
- A UK-specific compatibility statement for the first-gen 4K.
- Battery life, and current UK prices.
- Headline of a 2023 9to5toys article about "location tracking" on this remote (not opened, so unverified): https://9to5toys.com/2023/05/05/amazon-backlit-voice-remote-pro-location-tracking/

"Nobody has published this" is the honest answer for sections 3 (key codes), 4 (sensor access) and 6 (input dumps).

## Verdict

Do not buy it for the motion goal: nothing found suggests the launcher can read its movement, and the remote's sensor is the only route to "reacts to the person's movement". The buttons are the only real reason, and only if they arrive at the launcher as keys (med-low that they do). If she wants to try anyway, the single test in the first ten minutes is: pair the remote, set button 1 to a sideloaded or unlisted action, then run read-only `adb shell getevent -lt` (it does not open a screen) while pressing button 1, then button 2, then letting it sit and picking it up. If button presses appear as key codes or on a new input device, the remote is worth keeping. If they show nothing, or only a Fire TV action, return it and use the Pro Controller already paired for button work. Check with Laurie before any adb command that opens a screen.
