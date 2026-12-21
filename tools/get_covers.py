#!/usr/bin/env python3
"""Finds box covers for the games on the stick and puts them there.

    python3 tools/get_covers.py            look, fetch what is missing, put it on the stick
    python3 tools/get_covers.py --look     only say what is missing

It reads the game folders on the stick (RetroArch/roms/...), looks each game up by name in the open cover library that RetroArch
itself uses (github.com/libretro-thumbnails), shrinks the picture to 240 wide and copies it to graphene/covers.
It fetches pictures only, never games. The only thing sent out is the name of the picture asked for.
"""
import json, os, re, subprocess, sys, tempfile, urllib.parse, urllib.request
STICK = os.environ.get("STICK", "192.168.0.182:5555")
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "covers")
LIB = {"ps1": "Sony_-_PlayStation", "jaguar": "Atari_-_Jaguar", "snes": "Nintendo_-_Super_Nintendo_Entertainment_System",
       "nes": "Nintendo_-_Nintendo_Entertainment_System", "gba": "Nintendo_-_Game_Boy_Advance"}
GAME = r"\.(chd|cue|iso|pbp|j64|jag|sfc|smc|nes|gba|zip|7z)$"
UA = {"User-Agent": "curl/8"}

def adb(*a): return subprocess.run(["adb", "-s", STICK, *a], capture_output=True, text=True).stdout
def plain(n): return re.sub(r"[^a-z0-9]", "", re.split(r"[(\[]", n, maxsplit=1)[0].lower())
def same(a, b): return a == b or a == b + "1" or b == a + "1"
def fetch(u): return urllib.request.urlopen(urllib.request.Request(u, headers=UA), timeout=60).read(60_000_000)

def library(repo):
    t = json.loads(fetch(f"https://api.github.com/repos/libretro-thumbnails/{repo}/git/trees/master?recursive=1"))
    if t.get("truncated"):          # a big library: ask for the covers folder alone
        sha = next(x["sha"] for x in json.loads(fetch(f"https://api.github.com/repos/libretro-thumbnails/{repo}/git/trees/master"))["tree"] if x["path"] == "Named_Boxarts")
        return [x["path"][:-4] for x in json.loads(fetch(f"https://api.github.com/repos/libretro-thumbnails/{repo}/git/trees/{sha}"))["tree"] if x["path"].endswith(".png")]
    return [x["path"][14:-4] for x in t["tree"] if x["path"].startswith("Named_Boxarts/") and x["path"].endswith(".png")]

def picture(repo, name, hop=0):
    d = fetch(f"https://raw.githubusercontent.com/libretro-thumbnails/{repo}/master/Named_Boxarts/" + urllib.parse.quote(name + ".png"))
    if d[:4] != b"\x89PNG" and len(d) < 300 and hop < 3: return picture(repo, os.path.basename(d.decode().strip())[:-4], hop + 1)   # a pointer to another name
    return d if d[:4] == b"\x89PNG" else None

def best(game, names):
    """The same game, the European box first, then the American one; demos and betas last."""
    g = plain(game); hit = [n for n in names if same(plain(n), g)]
    rank = lambda n: (bool(re.search(r"Beta|Demo|Proto|Sample|\[a", n, re.I)), not "Europe" in n and not "World" in n, not "USA" in n, len(n))
    return sorted(hit, key=rank)[0] if hit else None

def main():
    look = "--look" in sys.argv
    have = [plain(x[:-5]) for x in adb("shell", "ls /sdcard/graphene/covers").splitlines() if x.endswith(".webp")]
    lost = 0
    for folder, repo in LIB.items():
        games = [re.sub(GAME, "", g.strip(), flags=re.I) for g in adb("shell", f"ls /sdcard/RetroArch/roms/{folder}").splitlines() if re.search(GAME, g.strip(), re.I)]
        need = [g for g in games if not any(same(plain(g), h) for h in have)]
        print(f"{folder}: {len(games)} games, {len(need)} without a cover")
        if not need or look:
            for g in need: print("   missing:", g)
            continue
        names = library(repo)
        for g in need:
            n = best(g, names); d = picture(repo, n) if n else None
            if not d: print("   not found:", g); lost += 1; continue
            out = os.path.join(HERE, g + ".webp")
            with tempfile.NamedTemporaryFile(suffix=".png") as t:
                t.write(d); t.flush()
                subprocess.run(["magick", "png:" + t.name, "-background", "black", "-alpha", "remove", "-resize", "240x", "-quality", "80", out], check=True)
            adb("push", out, "/sdcard/graphene/covers/")
            print("   found:", g, "<-", n)
    if lost: print(lost, "to find by hand: save the picture as covers/<game name>.webp, 240 wide, then adb push it to /sdcard/graphene/covers/")
main()
