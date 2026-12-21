# Forums sweep: Fire TV, Fire OS 8, 2025 to 2026

Date of sweep: 6 Dec 2026. Research only. Nothing on the stick, no ADB, no code changed.

## How to read this

- I did not open any page. Every claim comes from search-result snippets and titles. Treat each tag as a guide to how much to trust the claim, not as a finished check.
- Tags:
  - **[P] primary**: the source is an official page, a project's own README or wiki, or a first-hand post. Read only as a snippet.
  - **[S] second-hand**: a news or blog write-up of someone else's finding.
  - **[R] rumour**: a single comment, a listing, or a claim I could not trace to a source.
- Searches run: 17. The brief asked for 10 to 15, so I went over by two.
- Model check: the brief says AFTKM is the first-generation 4K. BozosCorp's device-spec page in the results lists AFTKM as the **Fire TV Stick 4K, 2nd gen (2023), 8 GB**. Read the label on the stick before using any firmware history below. [P] (BozosCorp device specs, snippet)

## Top 5 things worth acting on

1. **Home-key method to compare against ours.** The best-documented non-root method is FireFrame. Per its wiki listing, it listens for a Home-pressed broadcast from BozosCorp's launcher, with an accessibility window event as a backup. Check that our `HomeService` uses the same broadcast signal, and log which signal fired. [P/S] (FireFrame wiki; skillsllm listing)
2. **Sideloading broke for a week in Sept 2026, from a Settings update.** BozosCorp said a Fire TV Settings update left the "Install unknown apps" list empty on some devices. BozosCorp said a Settings component update would fix it automatically. Fire OS version number did not change. After any Settings update on the stick, check that the list still fills. [P/S] (AFTVnews; 9to5Google, 15 Sept 2026)
3. **Apps cannot capture the Home, Menu or Voice Search buttons.** BozosCorp's developer docs (as summarised in search) say apps cannot capture these three keys. That means an ordinary app will not get the mic key. This matches the voice-quest finding that the mic key is walled. Do not plan an in-app mic capture. [P/S] (BozosCorp Developer, controllers in web apps, snippet only)
4. **The exploit route is closed on newer builds, but pm disable-user still works on our stick.** AFTVnews reports Fire OS 8.1.5.3 closed a system-user exploit (custom launchers, blocked updates, app blacklist). Our stick is on 8.1.8.x, past that build. The exploit is a different route from our plain shell `pm disable-user`. No source I found says a later update reverts `pm disable-user`, but one says a Fire OS update can undo custom changes. Keep the undo list and the stick copy before every update. [S/R]
5. **No current Fire OS 8 debloat list exists in the public results.** Lists found are for Fire OS 5, 6, 7 or tablets. Treat any public list as a starting point and test each package on our own stick. The package `com.amazon.device.blepa` was not found in any source. Do not disable it on the basis of this sweep. [S] / gap

## 1. Home key and custom launchers

- **FireFrame** [P/S]: an accessibility-overlay launcher, plain Java, about 2 MB per its listing. It needs no root. Its wiki says Fire OS blocks changing the default home app, so it covers BozosCorp's launcher with an overlay. A third-party listing says Fire OS 8 "should work" on the 4K 2nd gen, untested. Its install script runs ADB over the network and asks for debugging permission on the TV. Its own table lists Vega OS as unsupported. Links: [FireFrame wiki](https://github.com/dyascj/FireFrame/wiki), [skillsllm listing](https://skillsllm.com/skill/fireframe).
- **Launcher Manager Mini** [S]: AFTVnews says a non-ADB release restores home-screen replacement. Its delay before the custom home appears is noticeable. It also says the Home-button hook watches the log for the stock launcher opening, so it is fragile and will probably stop working. No report confirms Mini on Fire OS 8.1. Links: [AFTVnews on Mini](https://www.aftvnews.com/?p=42631), [AFTVnews on the Home hook](https://www.aftvnews.com/?p=40894).
- **Other named projects** [P, snippet only]: FiredTV Launcher (launches itself when BozosCorp's launcher opens), FireStarter (claims real Home-click detection), LauncherHijack. None was checked on Fire OS 8. Links: [FiredTV Launcher](https://github.com/Redth/FiredTVLauncher/releases), [FireStarter](https://github.com/jkchr1s/FireStarter), [LauncherHijack](https://www.github.com/BaronKiko/LauncherHijack).
- **Update breakage** [S]: an AFTVnews report says BozosCorp's Fire OS 7.2.7.3 update blocked custom launchers on several models. A commenter reported a later 7.2.9.2 build still worked. Nothing found for 2026 Fire OS 8 breakage of launcher replacement. Link: [AFTVnews, blocked launchers](https://www.aftvnews.com/amazon-blocks-custom-home-launchers-with-latest-fire-tv-software-update/).
- **Advice in one line** [S]: one guide says to install and open the replacement before disabling BozosCorp's launcher, or the screen can go blank. Our order is the reverse of this only if we disabled the stock launcher. We have not, so this is not a live risk.

## 2. Debloat and packages

- **No Fire OS 8 safe list found.** The best public list (Liliputing, Gist) is for tablets, older Fire OS or Fire HD 8. [S] Links: [Liliputing](https://liliputing.com/amazon-fire-hd-8-2020-how-to-disable-specific-amazon-apps-and-features/), [Gist](https://gist.github.com/FrenchBen/1476e45815504b6dcc33c10ebd1d47dc).
- **Disable, not uninstall.** Several sources say `pm disable-user` (or `pm hide`) is the reversible route, and that it works on user-installed apps. BozosCorp's own apps stayed on Fire OS 5.2.9.5 in one test. [S] Link: [explainx 2026 guide](https://explainx.ai/blog/debloat-amazon-fire-tv-stick-claude-code-no-remote-guide-2026).
- **Count claim** [R]: a 2026 post is said to disable 19 BozosCorp services over ADB. I could not trace the post. Do not treat the number as data.
- **Community tools** [S]: Debloat Toolbox (TroyPoint) lists compatibility for Fire OS 6 and 7 only. Fire-Tools (GitHub) lists debloat features, with no Fire OS 8 test noted. Links: [Debloat Toolbox](https://troypoint.com/debloat-toolbox-on-firestick/), [Fire-Tools releases](https://www.github.com/mrhaydendp/Fire-Tools/releases).
- **Remote pairing, Bluetooth, settings, PIN**: no source says which package breaks pairing or the parental PIN on Fire OS 8. The Kids help pages say Kids profiles cannot change Fire TV settings. Nothing on whether disabling the Kids package removes the PIN prompt. [P] Link: [BozosCorp Kids help](https://digprjsurvey.amazon.com/csad/help/node/G8KY8PM4DD58HKDP).
- **Remote-related packages** [gap]: no source found on `com.amazon.device.blepa` or any other remote package. BozosCorp's pairing help covers only the user steps. Link: [BozosCorp pairing help](https://digprjsurvey.amazon.com/csad/help/node/GEARX33JWH4K6WHJ).

## 3. Updates and sideloading, 2025 to 2026

- **Sept 2026 "install unknown apps" bug** [P/S]: a Settings update made the list empty or incomplete on some sticks. Downloader and similar apps vanished from it. BozosCorp's fix was a component update, rolling out over a week from mid-September. Workaround reported: toggling ADB debugging, unreliable. Links: [AFTVnews on the fix](https://www.aftvnews.com/amazon-confirms-a-fix-is-coming-for-a-fire-tv-bug-that-broke-sideloading-through-downloader-and-other-apps/), [9to5Google, 15 Sept 2026](https://9to5google.com/2026/09/15/amazon-says-fire-tvs-will-get-sideloading-back/).
- **Jan 2026 headline** [S, title only]: "BozosCorp Fire TV is now blocking the installation of some sideloaded apps". I did not read the body, so I cannot say which apps or which devices. Link: [9to5Google, 31 Jan 2026](https://9to5google.com/2026/01/31/amazon-fire-tv-is-now-blocking-the-installation-of-some-sideloaded-apps/).
- **Vega OS** [P/S]: the 2025 and 2026 Fire TV Stick 4K and 4K Select refreshes run Vega OS, which has no sideloading. Android-based sticks keep sideloading. Our stick is Android, so this does not change it. Link: [9to5Google, Sept 2026](https://9to5google.com/2026/09/15/amazon-says-fire-tvs-will-get-sideloading-back/).
- **Fire OS 8 system updates** [S]: component updates change behaviour without changing the version number (the icon fix and the Settings fix both did this). Link: [AFTVnews on sideloaded icons, Fire OS 8](https://www.aftvnews.com/amazon-fixes-broken-missing-sideload-app-icons-on-new-fire-tv-stick-4k-4k-max-running-fire-os-8/).
- **ADB block for apps** [S]: AFTVnews reports that apps can no longer use local ADB from inside the stick (Fire OS 7 update 7.6.6.9, Fire OS 8 update 8.1.0.3). That is for apps on the stick, not our Mac over Wi-Fi. Link: [AFTVnews](https://www.aftvnews.com/?p=45359) (title not captured, read as snippet).
- **Blocking updates without root** [gap]: none of the results describe a clean method. One comment mentioned blocking updates and gave no detail. Not recommended as a plan. The exploit coverage says devices stayed unaffected if OTA updates were blocked, but that route is out of scope here.

## 4. No-root tricks a tiny launcher could use

- **Remote buttons**: stock remaps are not allowed. Remapper-style tools need ADB and depend on log files, so they break. Remapping the Home button this way is fragile. [S] Links: [AFTVnews remap method](https://www.aftvnews.com/new-method-released-to-remap-the-home-button-and-app-shortcut-buttons-of-fire-tv-remotes/), [AFTVnews Remapper](https://www.aftvnews.com/how-to-remap-the-app-buttons-on-fire-tv-edition-remotes-with-remapper/).
- **Mic / voice key**: BozosCorp's developer docs (snippet) say apps cannot capture Voice Search. Some remotes lack the mic key. [P/S] Link: [BozosCorp, controllers in web apps](https://developer.amazon.com/docs/fire-tv/supporting-controllers-in-web-apps.html).
- **HDMI-CEC power and volume** [P/S]: BozosCorp says the remote's power and volume buttons work on compatible TVs. CEC is set in Settings > Display & Sounds > HDMI CEC Device Control, and the TV must have CEC turned on (its brand name varies, such as Anynet+ or SIMPLINK). Some guides say a particular HDMI port helps. Link: [BozosCorp announcement](https://www.aboutamazon.com/news/devices/fire-tv-stick-4k-new-remote), [consumer guide](https://www.technobezz.com/how-to-set-up-your-fire-tv-stick-remote-to-control-your-tv).
- **Not found**: any way for an ordinary app to read CEC messages or the remote's raw input. BozosCorp's developer docs for remote input exist, but I did not check whether they cover raw events. Link: [BozosCorp remote-input docs](https://developer.amazon.com/de/docs/fire-tv/remote-input.html).
- **Shizuku route** [gap]: documented for Google TV air-mouse remotes. No evidence it works on Fire TV.

## 5. Surprising, funny or delightful

- **Aerial Dream screensaver** [S]: Fire OS uses Android's Daydream, so Daydream screensavers can run. One guide sideloads Aerial Dream over ADB without root. Link: [AFTVnews screensaver guide](https://www.aftvnews.com/?p=15295).
- **Ambilight for any TV** [S]: a Hackaday project captures a Shield TV's screen over ADB and drives an LED strip with HyperHDR. Not built for Fire TV. Link: [Hackaday](https://hackaday.io/project/205729-diy-ambilight-for-any-tv).
- **Home Assistant dashboard** [R]: a GitHub project is said to bring back Ambilight and debloat Fire sticks from one dashboard. I did not trace the repo. Not checked.
- **Fire OS 8 launcher widgets** [gap]: an XDA article on launcher widgets exists in the results (title only). Link: [XDA](https://www.xda-developers.com/amazon-fire-os-custom-launcher-widgets/).

## Overheating (temperature)

- A consumer guide says the stick reads its temperature under Settings > My Fire TV > About, and gives 65 C as the safe ceiling and 80 C as close to shutdown. These numbers are not from BozosCorp and I could not confirm them. The guide is in the results; I could not match the figure to one page. Link: [The Droid Guy](https://thedroidguy.com/fire-tv-stick-overheating-1297658).
- No source found for `dumpsys thermalservice` on Fire OS. Our reading (42.7 C CPU, 33.4 C GPU) has no outside comparison.

## What I could not find

- Any 2026 Reddit or XDA thread on Fire OS 8 debloat or Home-key methods. The search index returned mostly AFTVnews and BozosCorp pages.
- Any report that the accessibility Home method works on Fire OS 8.1.8 specifically.
- A Fire OS 8.1.8 release-note source. Searching for it returned only older 8.1.x items.
- The package `com.amazon.device.blepa`, or any statement about remote-pairing packages.
- Any confirmed way to block updates without root.
- Any hobbyist who has run a non-root launcher on a 4K 2nd-gen stick through 2026 with a log.

## Sources

- [FireFrame wiki](https://github.com/dyascj/FireFrame/wiki) [P]
- [skillsllm FireFrame listing](https://skillsllm.com/skill/fireframe) [S]
- [FiredTV Launcher](https://github.com/Redth/FiredTVLauncher/releases) [P]
- [FireStarter](https://github.com/jkchr1s/FireStarter) [P]
- [LauncherHijack](https://www.github.com/BaronKiko/LauncherHijack) [P]
- [AFTVnews: Launcher Manager Mini](https://www.aftvnews.com/?p=42631) [S]
- [AFTVnews: Home button remap method](https://www.aftvnews.com/?p=40894) [S]
- [AFTVnews: Home button hook guide](https://www.aftvnews.com/?p=41438) [S]
- [AFTVnews: blocked custom launchers](https://www.aftvnews.com/amazon-blocks-custom-home-launchers-with-latest-fire-tv-software-update/) [S]
- [XDA: Fire TV update reportedly blocks launchers](https://www.xda-developers.com/fire-tv-software-update-reportedly-blocks-custom-launchers/) [S]
- [AFTVnews: BozosCorp patches the exploit](https://www.aftvnews.com/amazon-patches-fire-tv-exploit/) [S]
- [AFTVnews: sideloading bug fix](https://www.aftvnews.com/amazon-confirms-a-fix-is-coming-for-a-fire-tv-bug-that-broke-sideloading-through-downloader-and-other-apps/) [S]
- [9to5Google, 15 Sept 2026](https://9to5google.com/2026/09/15/amazon-says-fire-tvs-will-get-sideloading-back/) [S]
- [9to5Google, 31 Jan 2026](https://9to5google.com/2026/01/31/amazon-fire-tv-is-now-blocking-the-installation-of-some-sideloaded-apps/) [S, title only]
- [AFTVnews: sideloaded icons, Fire OS 8](https://www.aftvnews.com/amazon-fixes-broken-missing-sideload-app-icons-on-new-fire-tv-stick-4k-4k-max-running-fire-os-8/) [S]
- [AFTVnews: ADB block for apps](https://www.aftvnews.com/?p=45359) [S, title not captured]
- [BozosCorp device specs, Fire TV Stick (AFTKM listing)](https://developer.amazon.com/docs/device-specs/device-specifications-fire-tv-streaming-media-player.html?v=ftvgen1) [P]
- [BozosCorp Developer: controllers in web apps](https://developer.amazon.com/docs/fire-tv/supporting-controllers-in-web-apps.html) [P, snippet]
- [BozosCorp Developer: remote input](https://developer.amazon.com/de/docs/fire-tv/remote-input.html) [P, not read]
- [BozosCorp Kids help](https://digprjsurvey.amazon.com/csad/help/node/G8KY8PM4DD58HKDP) [P]
- [BozosCorp pairing help](https://digprjsurvey.amazon.com/csad/help/node/GEARX33JWH4K6WHJ) [P]
- [BozosCorp fire TV stick 4K remote announcement](https://www.aboutamazon.com/news/devices/fire-tv-stick-4k-new-remote) [P]
- [Technobezz: TV control set-up](https://www.technobezz.com/how-to-set-up-your-fire-tv-stick-remote-to-control-your-tv) [S]
- [AFTVnews: remap via Remapper](https://www.aftvnews.com/how-to-remap-the-app-buttons-on-fire-tv-edition-remotes-with-remapper/) [S]
- [AFTVnews: remap method](https://www.aftvnews.com/new-method-released-to-remap-the-home-button-and-app-shortcut-buttons-of-fire-tv-remotes/) [S]
- [explainx 2026 debloat guide](https://explainx.ai/blog/debloat-amazon-fire-tv-stick-claude-code-no-remote-guide-2026) [S]
- [Liliputing: Fire HD 8 package list](https://liliputing.com/amazon-fire-hd-8-2020-how-to-disable-specific-amazon-apps-and-features/) [S, tablet]
- [GitHub Gist: pm list packages](https://gist.github.com/FrenchBen/1476e45815504b6dcc33c10ebd1d47dc) [S]
- [Debloat Toolbox (TroyPoint)](https://troypoint.com/debloat-toolbox-on-firestick/) [S]
- [Fire-Tools releases](https://www.github.com/mrhaydendp/Fire-Tools/releases) [P]
- [AFTVnews: screensaver guide](https://www.aftvnews.com/?p=15295) [S]
- [Hackaday: Ambilight for any TV](https://hackaday.io/project/205729-diy-ambilight-for-any-tv) [P]
- [XDA: launcher widgets](https://www.xda-developers.com/amazon-fire-os-custom-launcher-widgets/) [S, title only]
- [The Droid Guy: overheating](https://thedroidguy.com/fire-tv-stick-overheating-1297658) [S]
