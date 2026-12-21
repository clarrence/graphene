# Stargazing on the real stick, 21 Dec 2026, about 20:50

- `stargazing.mp4`: take 2, 211 s, 960 x 540, about 18 frames a second (30 was asked for; see below). Build 046d.
- `actions.log`: what the script pressed or said, in seconds from the start of the video (within about 1 s).
- `sheets/sheet_NNN.jpg`: one frame a second, six to a sheet, read left to right, top then bottom. Sheet N covers seconds 6(N-1) to 6(N-1)+5.
- `gfxinfo.txt`: the app's own frame times over the run.
- `take1-5fps-cut-short.mp4`: the first take, 1920 x 1080, 5 frames a second, cut off before the script ended.

Why not 30 frames a second: the stick has no hardware video encoder. Any mirroring or recording is encoded in software and takes about 1.5 of 4 processor cores (measured with `top`: `media.swcodec` at 151 %). A mirror window was open on the Mac during both takes, so two encoders ran. The frame times here are therefore worse than with no mirroring.
