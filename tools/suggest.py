#!/usr/bin/env python3
"""Bake the suggestions list for gra-phene. Runs on the Mac, never on the stick.

It asks Stremio's public catalogue (Cinemeta: no account, no key) what people are watching,
keeps two short lists, and writes suggest.txt:

    # Suggested, as of 3 Dec        <- heading, carries the date so the screen never fakes "live"
    K Home Alone (1990)             <- for children
    G The Odyssey (2026)            <- for grown-ups

Usage:  python3 tools/suggest.py            make build/suggest.txt and print it
        python3 tools/suggest.py DEVICE     also put it on that adb device
        python3 tools/suggest.py DEVICE off remove it from that device (the list disappears)

Honest limit: the catalogue has genres but NO age rating. The children's list is "family films",
picked by genre, with the darker genres taken out. A grown-up still decides.
"""
import datetime, json, os, subprocess, sys, urllib.request

BASE = "https://v3-cinemeta.strem.io/catalog/"
KIDS_NEED = {"Family", "Animation"}
KIDS_NEVER = {"Horror", "Thriller", "Crime", "War", "Romance", "Documentary", "Biography", "History", "Mystery", "Western", "Reality-TV", "Talk-Show", "News"}
HOW_MANY = 5
WHERE = "/sdcard/Android/data/tv.graphene/files/suggest.txt"


def fetch(path):
    # A plain, generic client name: the catalogue refuses Python's default one, and it needs to know nothing about us.
    ask = urllib.request.Request(BASE + path, headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(ask, timeout=20) as r:
        return json.load(r)["metas"]


def title(m):
    name = " ".join(str(m.get("name", "")).split())
    if len(name) > 34:
        name = name[:33].rstrip() + "…"
    year = str(m.get("year") or m.get("releaseInfo") or "")[:4]
    return f"{name} ({year})" if year.isdigit() else name


def pick(metas, ok):
    out = []
    for m in metas:
        genres = set(m.get("genres") or m.get("genre") or [])
        if ok(genres) and m.get("name") and title(m) not in out:
            out.append(title(m))
    return out


def main():
    device = sys.argv[1] if len(sys.argv) > 1 else None
    if device and len(sys.argv) > 2 and sys.argv[2] == "off":
        subprocess.run(["adb", "-s", device, "shell", "rm", "-f", WHERE], check=True)
        print("removed from", device)
        return
    kids_ok = lambda g: bool(g & KIDS_NEED) and not (g & KIDS_NEVER)
    kids = pick(fetch("movie/top/genre=Family.json"), kids_ok)[:HOW_MANY]
    grown = pick(fetch("movie/top.json"), lambda g: True)[:HOW_MANY]
    today = datetime.date.today()
    lines = [f"# Suggested, as of {today.day} {today.strftime('%b')}"]
    lines += ["K " + t for t in kids] + ["G " + t for t in grown]
    here = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "build")
    os.makedirs(here, exist_ok=True)
    path = os.path.join(here, "suggest.txt")
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print(open(path, encoding="utf-8").read(), end="")
    print(f"({os.path.getsize(path)} bytes)")
    if device:
        subprocess.run(["adb", "-s", device, "shell", "mkdir", "-p", os.path.dirname(WHERE)], check=True)
        subprocess.run(["adb", "-s", device, "push", path, WHERE], check=True)


if __name__ == "__main__":
    main()
