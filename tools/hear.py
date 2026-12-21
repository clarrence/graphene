#!/usr/bin/env python3
"""Hear the launcher's sounds on the Mac without a telly.
Reads the RECIPE table in Sound.java, does the same sums, writes WAV files to tools/heard/.
  python3 tools/hear.py            write the files and print the table
  python3 tools/hear.py --play     also play them (afplay), MOVE once for each of the four characters
First draft by qwen3:14b on the Shard (job 033); pattern, pitch versions and playing order fixed by hand."""
import math, os, re, struct, subprocess, sys, time, wave

here = os.path.dirname(os.path.abspath(__file__))
src = open(os.path.join(here, "../app/src/tv/graphene/Sound.java")).read()
rows = re.findall(r"\{(\d+), (\d+), (\d+), (\d+)\},\s*//\s*([A-Z]+)", src)
if not rows: sys.exit("no RECIPE rows found in Sound.java")
RATE = 22050
NOTE = [RATE, RATE * 9 // 8, RATE * 5 // 4, RATE * 3 // 2]   # the same four notes as Sound.NOTE
out = os.path.join(here, "heard"); os.makedirs(out, exist_ok=True)
made = []
for k, (a, b, ms, loud, name) in enumerate(rows):
    a, b, ms, loud = int(a), int(b), int(ms), int(loud)
    n = RATE * ms // 1000
    phase, pcm = 0.0, b""
    for i in range(n):
        p = i / n
        phase += 2 * math.pi * (a + (b - a) * p) / RATE
        pcm += struct.pack("<h", int(math.sin(phase) * min(1, i / 44) * (1 - p) ** 2 * loud * 327))
    print(f"{name:7} {a:4} Hz to {b:4} Hz  {ms:4} ms  loudness {loud}")
    # The launcher plays MOVE's same samples faster for each character; a WAV does that with its rate.
    for who, rate in enumerate(NOTE if name == "MOVE" else [RATE]):
        path = os.path.join(out, f"{k}-{name}{'-' + str(who) if name == 'MOVE' else ''}.wav")
        with wave.open(path, "wb") as w:
            w.setnchannels(1); w.setsampwidth(2); w.setframerate(rate); w.writeframes(pcm)
        made.append(path)
if "--play" in sys.argv:
    for path in made:
        subprocess.run(["afplay", path]); time.sleep(0.4)
