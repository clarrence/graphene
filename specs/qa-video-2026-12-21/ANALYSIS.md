# What four analysts saw in the stargazing video (build 046d, 21 Dec 2026)

Four Claude subagents read `stargazing.mp4` (controls, voice commands, type and labels, navigation and feel). The coordinator checked items 1 and 2 by eye on frames from 131 to 151 s. Everything else is the analysts' reading, mostly from one frame a second at half size.

## Faults, most serious first
1. **The comet leaves the screen.** At 333 % with the joystick held full (thrust three times held OK), the comet is off the right edge from about 143 to 149 s; only its trail crosses the frame. Checked by eye. The camera does not keep up.
2. **The wordless strip stays on.** Visible from about 119 s to at least 151 s; it should hide 4 s after a pace change or a release. Checked by eye. Cause not found (the timing code reads right).
3. **Empty sky for about 55 s** (124 to 182 s) after letting go at 333 %: no names, only an edge arrow and "very far". The comet stayed free about 38 s before a star near Sirius caught it. At about 50 % it stayed free about 9 s.
4. **Voice: two of six worked** ("the moon", "jupiter"). "pollux" gave a big "Saturn" name instead (a catch-a-star tap 12 s earlier may still have been flying to Saturn). "saturn" and "sirius", said when the comet was very far out, never arrived. "betelgeuse", said 7 s after returning from the Earth, showed nothing. The words were sent as text, not spoken.
5. **The big name card sits on small names**: "Jupiter" and "The Moon" over "the Plough" and "Dubhe".
6. **Dim names are about 20 px**, under the 26 px floor: Schedar, Regulus, Altair, Dubhe. The Earth sign's word overlaps its dots and its chevron is clipped by the screen edge.
7. **The aim arrow is rarely seen** after single arrow taps; joystick-up did not turn it from right to up (low to medium confidence).
8. **Menu back from the Earth** goes through the day-line view before the stars. Entry has a near-hard cut at about 14 s.
9. **The Moon's big name lasted about 5 s**, not 10 (medium).

## What works
- No hard flicker found: every name change seen was a fade of about 2 s. Other names stay during a named capture (the 046c fix).
- The first labelled sky, the curved rainbow trail on letting go at about 50 %, the big-name cards fading in, the Earth reveal.
- Menu on the Earth returns to the stars. The Earth's edge sign shows "far" then "very far" with two then three dots.

## Not settled
- Frame times (median 44 ms, 98 % late) were taken with two software video encoders running. The app's own speed with no mirroring is not measured.
- Whether held OK showed exhaust, and whether each tap let go: not visible at this frame rate.
