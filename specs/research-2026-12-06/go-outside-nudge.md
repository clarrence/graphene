# Go-outside nudge for ages 5 to 10: research and six ideas

Date: 6 Dec 2026. Method: 10 web searches (standard mode). Sources are linked at the end. Tags: **[primary]** = the study or the product's own pages read directly; **[second-hand]** = a news piece or summary of a study; **[company]** = the maker's own claim, not checked.

## Six ideas (fit the rules: eyes only, one mover, starts from a key press, ends still in about a second, no readable text beyond a few words)

Shared rule for all six: the trigger is a key press on the remote (Home, or returning to the home screen). Nothing starts on a timer. Each moment is one blink or one glance, then still. No text. Optional sound is one soft sine tone of under 0.5 s, off by default.

### 1. Sun glance on return
- **Trigger:** the child presses Home and lands on the home screen, and the sun is up at the set place and time.
- **Eyes:** the nearest character's eyes slide up to the sun on the top shelf, hold about 500 ms, and slide back. Still by 900 ms.
- **Sound:** optional soft tone.
- **Data:** local clock and sun position (computed on the stick), plus the last weather reading, shown only if it is fresh. If the weather says rain or cold, the eyes look at the sun anyway, but the glance is skipped if the sun is down.
- **Honest:** if the weather is poor or stale, no glance at all. This reads as "daylight is here", not "go out now".

### 2. Dusk half-lid
- **Trigger:** the child presses Home after sunset (sunset time from the same sun calculation).
- **Eyes:** all four characters' lids drop to half and stay there. Still. No movement after that.
- **Sound:** none.
- **Data:** local clock and sunset time only. No internet needed.
- **Honest:** this is a mood, not a message. It matches the kids' sun-and-moon cycle that Laurie wants.

### 3. The door glance (parent-set)
- **Trigger:** the child presses Home once after a session, and the grown-up has set a "go outside" time today (set in the grown-up part of the launcher).
- **Eyes:** one character glances at a small door drawn on the shelf, then looks back at the child's last tile. Once per day. Never repeats.
- **Sound:** none.
- **Data:** a clock time the parent typed. The launcher does not guess.
- **Honest:** if the parent never sets it, the glance never happens. No streaks, no counting.

### 4. Stillness as the nudge
- **Trigger:** the child returns to the home screen after a long app (the launcher's own foreground clock, not a guess at the whole day).
- **Eyes:** nothing moves for the first second. Then one blink, then the cast goes to rest.
- **Sound:** none.
- **Data:** time this launcher was in front. It cannot see other screens or the TV itself.
- **Honest:** this is the lowest-effort option and the one most in line with "the absence is the nudge". It is also the hardest to notice, so test it at ten feet on the sofa.

### 5. Look at the river (optional, cut if it feels wrong)
- **Trigger:** the child returns home in daylight.
- **Eyes:** one character looks at the river line on the shelf for 400 ms.
- **Data:** the stored river state from the Wessex Water feed, with its age printed. If the river is spilling, the eyes do nothing (no invitation to the water).
- **Honest:** this links "go outside" to a real local fact, but it could read as "go to the river". Recommend leaving it out unless Laurie wants it.

### 6. Walk-off on the shelf
- **Trigger:** the child picks the cast member's "go" tile (a grown-up-defined one, for example "walk" or "garden") from the home screen.
- **Eyes:** the picked character's eyes go to the tile, blink, and it stays still. The app does not open for one second after the blink, so the child can change their mind.
- **Sound:** none.
- **Data:** the grown-up's own list. No internet.
- **Honest:** this is a hand-off, not a block. Nothing locks.

**Recommendation:** build idea 2 (dusk half-lid) first, then idea 1 (sun glance). Both use only the sun position and the clock, need no internet, cost almost no code, and are easy to switch off. Idea 3 needs the grown-up part of the launcher, so it waits for that.

## What the evidence says

### 1. Products

- **Meevee** [company] - A claymation host called Mookee appears at session end, says goodbye, and leads the child to an off-screen activity. Parents can pick the activity (snack, going outside, reading). The app locks after the session until a grown-up opens it. The company says it is working with Tilburg University researchers on narrative endings. Sources: [Meevee FAQ](https://meevee.com/faq), [wind-down routine](https://meevee.com/help/how-sessions-end-with-the-wind-down-routine), [What is Meevee](https://meevee.com/what-is-meevee). Note: the lock is a design we do not want (rule: never locks).
- **Meevee blog** [company] - argues platforms should give a clear sense of closure. Source: [Can we design smoother transitions away from screens](https://meevee.com/blog/can-we-design-smoother-transitions-away-from-screens).
- **Nintendo Switch parental controls** [primary, Nintendo's own support pages] - an alarm and notification sounds as the daily limit nears. Optional "Suspend Software" closes games at the limit, and Nintendo warns this can lose unsaved progress. A bedtime alarm can be set. Parents can add time with a PIN. Sources: [Singapore settings page](https://www.nintendo.com/sg/parents/switch/time/hour.html), [Indonesia daily limits](https://www.nintendo.com/id/parents/switch/time/settings.html). Note: the warning comes with a time limit, which is a timer, not a natural end.
- **Yoto and Toniebox** [company and reviews] - screen-free audio players used at bedtime. Tonies' own blog says a screen-free routine signals wind-down. Reviews are mostly affiliate or sponsored. No independent sleep study found. Sources: [Tonies blog](https://us.tonies.com/blogs/beyond-the-box/screen-free-week-and-better-sleep), [TODAY comparison](https://www.today.com/shop/tonies-vs-yoto-rcna227026).
- **PBS Kids app endings** - I found no study or page on how the PBS Kids app ends a session. One summary I read says most PBS Kids episodes run about 11 minutes; I found no source for that line, so treat it as unverified. Source for the research approach: [ZERO TO THREE, PBS Kids approach](https://www.zerotothree.org/resource/journal/getting-the-most-out-of-screen-time-the-pbs-kids-approach-to-learning-through-media/).
- **Apple Screen Time downtime** - I could not find any study of the reminders. One parent in an Internet Matters piece says the reminder alarm did not work for them and they turned it off. Source: [Internet Matters](https://www.internetmatters.org/issues/screen-time/deal-with-it/) [second-hand, one anecdote].

### 2. Research on transitions off screens

- **Two-minute warnings backfire** [primary, university press release on a University of Washington study of families with children aged 1 to 5] - warnings from the parent made the child more upset when the screen went off. The lead researcher said the two-minute warning made it worse in every version they tried. Source: [UW News, 2016](https://www.washington.edu/news/2016/05/05/two-minute-warnings-make-kids-screen-time-tantrums-worse/). Confidence: medium (press release; the full paper was not read).
- **Technology-caused cut-offs go more smoothly** [same UW study, second-hand summary] - children accepted a video being unavailable (for example no Wi-Fi) more easily than a parent stopping it. The researchers asked whether a device warning would help; they did not test it. Source: same link.
- **Natural stopping points help** [same UW study] - transitions were easier when a show or game had a natural end, such as an episode or a level. Source: same link.
- **Mixed on warnings** [second-hand, a New Zealand follow-up with 14 parents] - recommended telling children in advance when screen time ends. This conflicts with the UW result. Source: [see the UW link above; the NZ study is in the same search results, no separate URL checked].
- **Post-play and autoplay** [primary, University of Washington "Coco's Videos" prototype with 24 families] - post-play (the next video starts by itself) made viewing longer, drew parent intervention, and made children seem less in charge. Source: [Coco's Videos PDF](https://faculty.washington.edu/alexisr/CocosVideos.pdf). Confidence: medium; this is a prototype, not a commercial app.
- **Autoplay on adults** [primary, arXiv preprint, University of Chicago] - turning autoplay off cut daily viewing by about 21 minutes (76 adults). It shows autoplay drives viewing, but it is adults only. Source: [arXiv 2412.16040](https://arxiv.org/html/2412.16040v1), [UChicago news](https://news.uchicago.edu/story/uchicago-scientists-study-hidden-cost-netflixs-autoplay).
- **Persuasive design and children** [second-hand, Michigan Medicine interview with Jenny Radesky] - the effect of habit-forming design on children is largely unknown. Streak links are correlational. Source: [Michigan Medicine](https://www.michiganmedicine.org/health-tech/persuasive-digital-design-appealing-to-adults-problematic-for-kids).
- **Soothing with screens may backfire** [second-hand, same interview] - screens may calm a preschooler briefly but cut practice at coping. Source: same link.
- **Autoplay as default** [second-hand, EU Better Internet for Kids] - the guidance describes autoplay and advises against it as a default. Source: [Persuasive design](https://better-internet-for-kids.europa.eu/en/learning-corners/teachers-and-educators/persuasive-design).

### 3. Calm technology principles

- **Peripheral attention** [second-hand, Wikipedia and blog summaries of Weiser and Brown, 1995] - technology should inform without demanding focus; a driver hears the engine without staring at it. Source: [Wikipedia: Calm technology](https://en.wikipedia.org/wiki/Calm_technology), [John Seely Brown calm tech page](https://www.johnseelybrown.com/calmtech).
- **Amber Case's three principles** [second-hand] - least possible attention; inform and create calm; use the periphery. Not hard rules. Same Wikipedia link.
- **Fit for the nudge** - a glance in the corner of the eye matches "use the periphery". Stillness after one second matches "least attention".

### 4. Weather- or daylight-linked nudges

- I found **no** children's product that says "it's nice out" from real conditions. Results were store pages for adult apps: **Should I Go Outside?** (yes, no or maybe per activity), **Outside Hour** (best hour for outdoor exercise from forecast), **OutsideWise**, **Chilly Weather** (family-pitched, gives an inspiration line) [primary, App Store pages; no evidence of children's alerts]. Sources: [Should I Go Outside](https://apps.apple.com/us/app/-/id6760564555), [Outside Hour](https://apps.apple.com/cz/app/outside-hour/id1511589529), [Chilly Weather](https://apps.apple.com/us/app/chilly-weather/id1143039557).

### 5. What backfires

- **Warnings from a parent** - more upset (UW 2016, above).
- **Autoplay and post-play** - longer viewing and less child control (Coco's Videos; Chicago adult study).
- **Reminder alarms** - easy to switch off and forget (Internet Matters, one parent).
- **Streaks and rewards** - correlation only (Radesky interview). Not proven in children.
- **Screen as the calmer** - may cut practice at coping (Radesky, one study).
- **Locks** - Meevee locks after a session. I found no study on locks and children. Treat as a risk, not a finding.

## What I could not find

- Any study of PBS Kids app endings, or of Sesame Workshop app endings.
- Any study of Nintendo's or Apple's play-time alarms and children's reactions.
- Any study of a product that uses real weather or daylight to suggest going out.
- Any independent evidence on Meevee's Mookee ending (the Tilburg study was claimed by the company, not found).
- The Pediatrics 2026 review (Reich, Madigan, Munzer) cited by a consumer blog: I could not verify it or its figures. Excluded.
- A direct test of a device-made warning versus a parent warning. The UW study named this gap.

## Sources

- [Meevee FAQ](https://meevee.com/faq) [company]
- [Meevee: How sessions end with the wind-down routine](https://meevee.com/help/how-sessions-end-with-the-wind-down-routine) [company]
- [Meevee: What is Meevee?](https://meevee.com/what-is-meevee) [company]
- [Meevee blog: Can we design smoother transitions away from screens](https://meevee.com/blog/can-we-design-smoother-transitions-away-from-screens) [company]
- [Nintendo Switch parental controls, Singapore: night-time restrictions](https://www.nintendo.com/sg/parents/switch/time/hour.html) [primary, company]
- [Nintendo Switch parental controls, Indonesia: daily time limits](https://www.nintendo.com/id/parents/switch/time/settings.html) [primary, company]
- [Tonies blog: Screen-free week and better sleep](https://us.tonies.com/blogs/beyond-the-box/screen-free-week-and-better-sleep) [company]
- [TODAY: Toniebox vs Yoto](https://www.today.com/shop/tonies-vs-yoto-rcna227026) [second-hand, review]
- [ZERO TO THREE: Getting the most out of screen time, the PBS Kids approach](https://www.zerotothree.org/resource/journal/getting-the-most-out-of-screen-time-the-pbs-kids-approach-to-learning-through-media/) [second-hand, journal]
- [Internet Matters: How to tackle too much screen time](https://www.internetmatters.org/issues/screen-time/deal-with-it/) [second-hand]
- [UW News, 2016: Two-minute warnings make kids' screen time tantrums worse](https://www.washington.edu/news/2016/05/05/two-minute-warnings-make-kids-screen-time-tantrums-worse/) [second-hand, press release on a primary study]
- [UW Coco's Videos (PDF)](https://faculty.washington.edu/alexisr/CocosVideos.pdf) [primary]
- [arXiv 2412.16040: An experimental study of Netflix use and the effects of autoplay](https://arxiv.org/html/2412.16040v1) [primary, preprint]
- [UChicago news: The hidden cost of Netflix's autoplay](https://news.uchicago.edu/story/uchicago-scientists-study-hidden-cost-netflixs-autoplay) [second-hand]
- [Michigan Medicine: Persuasive digital design, appealing to adults, problematic for kids?](https://www.michiganmedicine.org/health-tech/persuasive-digital-design-appealing-to-adults-problematic-for-kids) [second-hand, interview]
- [EU Better Internet for Kids: Persuasive design](https://better-internet-for-kids.europa.eu/en/learning-corners/teachers-and-educators/persuasive-design) [second-hand]
- [Wikipedia: Calm technology](https://en.wikipedia.org/wiki/Calm_technology) [second-hand]
- [John Seely Brown: Calm technology](https://www.johnseelybrown.com/calmtech) [second-hand]
- [Apple App Store: Should I Go Outside?](https://apps.apple.com/us/app/-/id6760564555) [primary, store listing]
- [Apple App Store: Outside Hour](https://apps.apple.com/cz/app/outside-hour/id1511589529) [primary, store listing]
- [Apple App Store: Chilly Weather](https://apps.apple.com/us/app/chilly-weather/id1143039557) [primary, store listing]
