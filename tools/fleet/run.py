# 16 scenarios over 8 virtual tellies, two rounds. Keys, screenshots, crash log, frame times. No judging here.
import subprocess, sys, time, random, json, os, threading
OUT = sys.argv[1]; APK = sys.argv[2]; PORTS = [5600 + 2 * i for i in range(4)]
U, D, L, R, OK, BACK, MENU, FF, RW = 19, 20, 21, 22, 23, 4, 82, 90, 89
def sh(port, *a, t=60):
    try: return subprocess.run(["adb", "-s", f"emulator-{port}", *a], capture_output=True, timeout=t).stdout
    except Exception as e: return b""
def run(port, name, steps):
    d = os.path.join(OUT, name); os.makedirs(d, exist_ok=True); log = []
    sh(port, "shell", "am", "force-stop", "tv.graphene"); sh(port, "logcat", "-c", "-b", "crash")
    sh(port, "shell", "am", "broadcast", "-a", "android.intent.action.CLOSE_SYSTEM_DIALOGS"); sh(port, "shell", "am", "start", "-n", "tv.graphene/.MainActivity"); time.sleep(7)
    sh(port, "shell", "dumpsys", "gfxinfo", "tv.graphene", "reset"); n = 0
    for s in steps:
        k = s[0]
        if k == "key":
            for c in s[1:]: sh(port, "shell", "input", "keyevent", str(c)); time.sleep(0.35)
        elif k == "hold": sh(port, "shell", "input", "keyevent", "--longpress", str(s[1]))
        elif k == "wait": time.sleep(s[1])
        elif k == "say": sh(port, "shell", f"am broadcast -a tv.graphene.TELL --es say '{s[1]}'")
        elif k == "shot":
            n += 1; f = os.path.join(d, f"{n:02d}-{s[1]}.png"); open(f, "wb").write(sh(port, "exec-out", "screencap", "-p"))
            foc = sh(port, "shell", "dumpsys", "window").decode(errors="ignore"); foc = [x for x in foc.splitlines() if "mCurrentFocus" in x][:1]
            log.append({"shot": os.path.basename(f), "focus": foc[0].split(" u0 ")[-1].strip("} ") if foc else "?"})
        elif k == "monkey":
            rnd = random.Random(7)
            for _ in range(s[1]): sh(port, "shell", "input", "keyevent", str(rnd.choice([U, D, L, R, OK, OK, BACK, MENU, R, L])))
    def draws():
        o = sh(port, "shell", "dumpsys", "activity", "tv.graphene").decode(errors="ignore"); i = o.find("draws=")
        return int(''.join(ch for ch in o[i + 6:i + 16] if ch.isdigit()) or 0) if i >= 0 else -1
    a = draws(); time.sleep(10); b = draws()
    g = sh(port, "shell", "dumpsys", "gfxinfo", "tv.graphene").decode(errors="ignore")
    fr = {x.split(":")[0].strip(): x.split(":")[1].strip() for x in g.splitlines() if any(w in x for w in ("Total frames rendered", "50th percentile", "90th percentile", "99th percentile"))}
    crash = sh(port, "logcat", "-d", "-b", "crash").decode(errors="ignore")
    res = {"valid": all("tv.graphene" in x["focus"] for x in log), "name": name, "port": port, "shots": log, "frames": fr, "draws_in_last_10s": b - a if a >= 0 else None,
           "crashes": crash.count("Process: tv.graphene"), "crash_head": [x for x in crash.splitlines() if "Exception" in x or "at tv.graphene" in x][:6]}
    json.dump(res, open(os.path.join(d, "result.json"), "w"), indent=1); print(name, "done", res["crashes"], "crashes", fr.get("50th percentile"), flush=True)
gaze = [("key", U), ("wait", 4), ("key", U), ("wait", 1), ("key", OK), ("wait", 6)]
person = lambda i: [("key", *([R] * i)), ("wait", 2), ("key", OK), ("wait", 5), ("shot", "shelf")] + sum([[("key", R), ("wait", 1.5), ("shot", f"right{j}")] for j in range(1, 5)], []) + [("key", D), ("wait", 1.5), ("shot", "down"), ("key", BACK), ("wait", 2), ("shot", "back-home")]
SC = [
 ("01-home-at-rest", [("shot", "home"), ("wait", 20), ("shot", "home-20s")]),
 ("02-home-walk", sum([[("key", k), ("wait", 0.3), ("shot", f"move{j}-early"), ("wait", 2.5), ("shot", f"move{j}-settled")] for j, k in enumerate([R, R, R, L, L, L])], [])),
 ("03-shelf-dillian", person(0)), ("04-shelf-leilani", person(1)), ("05-shelf-sam", person(2)), ("06-shelf-uncle-lol", person(3)),
 ("07-big-sky", [("key", U), ("wait", 5), ("shot", "sky"), ("key", R), ("wait", 3), ("shot", "later"), ("key", R), ("wait", 3), ("shot", "later2"), ("key", L, L), ("wait", 3), ("shot", "now"), ("key", D), ("wait", 3), ("shot", "down-again")]),
 ("08-stargazing-enter", [("key", U), ("wait", 4), ("shot", "after-up"), ("key", U), ("wait", 1), ("shot", "after-up-up"), ("key", OK), ("wait", 1), ("shot", "push-1s"), ("wait", 2), ("shot", "push-3s"), ("wait", 6), ("shot", "9s"), ("wait", 15), ("shot", "24s"), ("key", BACK), ("wait", 3), ("shot", "after-back")]),
 ("09-stargazing-names", gaze + sum([[("say", w), ("wait", 14), ("shot", f"{w}-flying"), ("wait", 18), ("shot", f"{w}-arrived")] for w in ("pollux", "betelgeuse", "sirius", "capella")], [])),
 ("10-stargazing-hand-flying", gaze + [("shot", "orbit"), ("key", OK), ("wait", 1), ("hold", R), ("hold", OK), ("wait", 1), ("shot", "free"), ("key", FF, FF, FF), ("wait", 0.5), ("shot", "fast-strip"), ("wait", 6), ("shot", "strip-gone"), ("key", RW, RW, RW), ("wait", 1), ("key", OK), ("wait", 10), ("shot", "caught"), ("wait", 20), ("shot", "later")]),
 ("11-stargazing-earth", gaze + [("key", MENU), ("wait", 6), ("shot", "earth"), ("wait", 8), ("shot", "earth-later"), ("key", MENU), ("wait", 6), ("shot", "stars-again"), ("key", BACK), ("wait", 3), ("shot", "after-back")]),
 ("12-friend-world", [("key", U, U, U, U), ("wait", 6), ("shot", "door"), ("key", OK), ("wait", 3), ("shot", "clue"), ("say", "friend"), ("wait", 4), ("shot", "arriving"), ("wait", 7), ("shot", "world"), ("key", R), ("wait", 3), ("shot", "next-city"), ("key", U), ("wait", 2), ("shot", "plus-hour"), ("key", BACK), ("wait", 4), ("shot", "after-back")]),
 ("13-sam-retro-ps1", [("key", R, R), ("wait", 2), ("key", OK), ("wait", 5), ("key", R, R, R, R), ("wait", 2), ("shot", "fifth-tile"), ("key", OK), ("wait", 4), ("shot", "retro-grid"), ("key", OK), ("wait", 4), ("shot", "first-console"), ("key", R), ("wait", 2), ("shot", "right"), ("key", OK), ("wait", 3), ("shot", "ok"), ("key", BACK), ("wait", 2), ("shot", "back1"), ("key", BACK), ("wait", 2), ("shot", "back2")]),
 ("14-retro-all-consoles", [("key", R, R), ("wait", 2), ("key", OK), ("wait", 5), ("key", R, R, R, R), ("wait", 1), ("key", OK), ("wait", 4)] + sum([[("key", R), ("wait", 1.5), ("shot", f"card{j}"), ("key", OK), ("wait", 3), ("shot", f"card{j}-open"), ("key", BACK), ("wait", 2)] for j in range(1, 6)], [])),
 ("15-random-keys", [("monkey", 220), ("wait", 3), ("shot", "after-220-keys"), ("key", BACK, BACK, BACK, BACK), ("wait", 3), ("shot", "after-backs")]),
 ("16-voice-words", sum([[("say", w), ("wait", 6), ("shot", w.replace(" ", "-"))] for w in ("moon", "saturn", "what is the weather", "play music", "blah blah nonsense", "friend", "home")], [])),
]
for rnd in range(4):
    th = [threading.Thread(target=run, args=(PORTS[i], *SC[rnd * 4 + i])) for i in range(4)]
    [t.start() for t in th]; [t.join() for t in th]
