# Cloud tweening, first test (18 Dec 2026, Mac only, nothing downloaded)

Question: can the in-between skies be made by morphing Laurie's photos (optical flow)?

Test: Top Field, 17 Dec, 11:47 and 11:51 (four minutes apart), same direction, middle exposure.
Camera shake removed with one homography (156 of 400 feature matches kept), then dense flow (OpenCV DIS) both ways.
Script: tween_flow_test.py. Film and strip: scratchpad only (her field and neighbours' houses: private).

Result (measured): the ground and trees line up; the clouds do not. In four minutes the cumulus had re-formed,
so the flow found no true match (sky motion median 139 px of 960, i.e. noise). The middle frame is a ghosted cross-fade.

Conclusion:
- Photo morphing only works for frames seconds apart (a time-lapse). Our captures are minutes to days apart. Not the route.
- The route: tween the launcher's own cloud numbers between dated skies (cover c, SHADE, SUN, softness, which texture,
  base-sky rows), keyed to the real capture times in exr-skies/when-taken.txt. Cheap, runs on the stick, no new files.
- Correction (checked EXIF): the five exposures of one direction share the same second, so they cannot show motion.
  Directions are about 3 s apart and overlap at their edges: flow across that overlap can give cloud speed.
- What each zip holds (2,866 photos in all): 16 directions x 5 exposures. Daytime brackets span 1/66,000 s to 1/330 s
  (about 7.6 stops: true HDR per direction); night brackets stop at 1/15 s, so they add little. No compass heading found.
- The Shard is not needed for any of this yet (no torch; numpy, scipy, ffmpeg only; it cannot pull models).
