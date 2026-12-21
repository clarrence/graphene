# Skies from real weather, rendered on the Shard (first test, 18 Dec 2026)

Laurie asked whether something like Unreal Engine should drive the weather. **Choice: Blender, not Unreal.** Blender 5.3 was already installed on the Shard, needs no account, renders from a script with no screen (`-b`), and uses the 4080 through OptiX. Unreal needs an Epic sign-in only Laurie can type, about 60 GB, and a desktop session to render in.

`sky_render.py` builds the scene each time: Blender's physical sky (multiple scattering) lit by the sun's height and direction; three cloud decks (low 0.9 to 2 km, mid 4 to 4.9 km, high 8 to 8.6 km) made of noise in a volume, each thresholded by that deck's cover from Open-Meteo (`cloud_cover_low`, `_mid`, `_high`), stretched along the wind; a dark field; a camera at eye height looking a little up.

Run on the Shard:

    "C:\Program Files\Blender Foundation\Blender 5.3\blender.exe" -b --factory-startup -P C:\Users\hello\sky\sky_render.py -- out.png <sun_elev> <sun_az> <low%> <mid%> <high%> <wind_dir> [w h samples seed exposure]

Measured: 960 x 540 at 128 samples takes 4.5 to 9.3 s per frame. First renders: `design/2026-12-18-shard-sky-first-renders.jpg` (broken cloud at dusk; fair with wisps at noon; Bristol's real layers at 19:00, 86/100/100%, lit as at 10:00).

Nothing here runs on the stick. The idea: the Mac asks for the day's forecast, the Shard renders a plate an hour, the Mac bakes them small, and the launcher shows the right one. Open questions: the Shard does not wake over the network (its power button), so renders must be made while it is on; plates would be a new kind of file to push to the stick; these are imagined clouds shaped by real numbers, so they must say so.
