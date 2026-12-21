# Ideas jotted while building the world (18 Dec 2026, code chat). None built unless marked.

1. **Hold Up/Down to sweep the hours**, the terminator rolling smoothly like a time-lapse (now: one hour a press; repeats are ignored).
2. **Grandad's wand follows the chosen city**: the wand tip points at the city ring, so kids see "that's where we are".
3. **Each city gets its own sky colour behind the globe**: the real colour of the sky there now (dawn pink in Tokyo, night blue in New York), from the same sun maths. Cheap: one gradient.
4. **"Who's awake?"**: a quiet line under the city, e.g. "Most of Sydney is asleep", from the local hour. Honest, no data needed.
5. **Family members' eyes look up at the globe** when it locks (eyes act, bodies rigid). They are seen from behind now; a small head-tilt instead.
6. **Real coastlines** from Natural Earth 110 m (public domain, ~50 KB raw, ~6 KB simplified), baked on the Mac into a short array. Needs Laurie's OK for the download.
7. **Clouds on the globe** from NOAA's 1° model, baked by the Mac into a 72x36 grid (~2.6 KB), pushed with the TELL broadcast; drawn as soft white blobs that drift with the hours. Needs Laurie's yes (new data source).
8. **Surf**: wave height at a few beaches (Open-Meteo Marine) as tiny rings on the coast. New request: needs Laurie's yes.
9. **Bake the world sound smaller**: Opus at 16 kbps would make the 265 KB sound about 12 KB (research: specs/research-2026-12-18-small-and-feed.md); same for the other three WAVs, APK back to ~380 KB.
10. **A "postcard" for the city**: press OK on a city and the scene shows a one-line fact in our own words (time difference from home, distance, which way the sun is).
11. **Flight line**: when switching cities, a thin dotted arc flies from the old city to the new one across the globe (one Path, one second).
12. **Bedtime map**: after 19:00 the globe opens on night side first, with a gentle "everyone's going to sleep" pass of lights.
