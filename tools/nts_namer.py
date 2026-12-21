#!/usr/bin/env python3
"""
Name the track NTS is playing (specs/037). Runs on the Mac. Laurie's yes, 14 Dec 2026: "yes build it".

What it does, each round:
  1. asks NTS's own public page which show is on (a fact);
  2. records 12 s of NTS's public stream with ffmpeg;
  3. asks a recogniser to name it (a GUESS). Only a fingerprint of that public radio leaves the house;
     nothing from the stick, nothing from the room;
  4. writes one line to the log, and, with --push, one small file onto the telly over adb. The telly itself
     asks the internet nothing.

Run it with the namer's own Python:
  "/Volumes/OWC-SSD/claude dumping/namer-venv/bin/python" tools/nts_namer.py --once
  ... tools/nts_namer.py --every 90 --push 192.168.0.182:5555
Stop it with Ctrl-C. The recogniser is the unofficial Shazam client `shazamio`: it can break without notice.
"""
import argparse, asyncio, html, json, os, subprocess, sys, tempfile, time, urllib.request

STREAM = {"1": "https://stream-relay-geo.ntslive.net/stream", "2": "https://stream-relay-geo.ntslive.net/stream2"}
LOG = os.path.join(os.path.dirname(os.path.abspath(__file__)), "heard", "nts-log.tsv")


def show(channel):
    """The show on now, from NTS's live page. A fact, with its own times."""
    try:
        with urllib.request.urlopen("https://www.nts.live/api/v2/live", timeout=10) as r:
            for c in json.load(r)["results"]:
                if c["channel_name"] == channel:
                    return html.unescape(c["now"]["broadcast_title"]).strip()
    except Exception as e:
        return "(show unknown: %s)" % type(e).__name__
    return "(show unknown)"


def record(channel, seconds, path):
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-t", str(seconds), "-i", STREAM[channel],
                    "-ac", "1", "-ar", "16000", path], check=True, timeout=seconds + 40)


async def name(path):
    from shazamio import Shazam
    out = await Shazam().recognize(path)
    t = out.get("track")
    return (t.get("subtitle", "").strip(), t.get("title", "").strip()) if t else None


def push(device, line):
    """Tell gra-phene one line with a broadcast only adb's shell may send. Nothing comes to the front."""
    import shlex
    r = subprocess.run(["adb", "-s", device, "shell", "am broadcast -a tv.graphene.TELL --es guess " + shlex.quote(line)],
                       timeout=15, capture_output=True, text=True)
    return r.returncode == 0 and "Broadcast completed" in r.stdout


def one(args):
    wav = os.path.join(tempfile.gettempdir(), "nts-namer-%s.wav" % args.channel)
    now = int(time.time())
    title = show(args.channel)
    try:
        record(args.channel, args.seconds, wav)
        got = asyncio.run(name(wav))
        guess = "%s - %s" % got if got else ""
        state = "guess" if got else "no match"
    except Exception as e:
        guess, state = "", "failed: %s" % type(e).__name__
    finally:
        if os.path.exists(wav):
            os.unlink(wav)                       # the sound is never kept
    os.makedirs(os.path.dirname(LOG), exist_ok=True)
    with open(LOG, "a") as f:
        f.write("\t".join([time.strftime("%Y-%m-%d %H:%M:%S", time.localtime(now)), "NTS " + args.channel, title, state, guess]) + "\n")
    line = "%d|NTS %s|%s|%s" % (now, args.channel, guess.replace("|", " "), title.replace("|", " "))
    sent = push(args.push, line) if args.push else None
    print("%s  NTS %s  [%s]  %s: %s%s" % (time.strftime("%H:%M:%S", time.localtime(now)), args.channel, title, state,
                                          guess or "-", "" if sent is None else "  (telly: %s)" % ("sent" if sent else "NOT sent")))
    sys.stdout.flush()


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--channel", default="1", choices=["1", "2"])
    p.add_argument("--seconds", type=int, default=12)
    p.add_argument("--once", action="store_true")
    p.add_argument("--every", type=int, default=90, help="seconds between rounds")
    p.add_argument("--push", metavar="DEVICE", help="adb device to write the guess onto")
    a = p.parse_args()
    while True:
        one(a)
        if a.once:
            break
        time.sleep(max(30, a.every))
