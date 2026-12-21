#!/usr/bin/env python3
"""gra-phene's game server on the Shard (spec 059). Laurie's own games, to the stick, on the home network only.

Laurie, 19 Dec 2026: "can we actually build this idea where the server computer serves the ROMs? Straight onto the
internal stick memory". And: "I'm only using games I own. I don't agree with piracy whatsoever."

    GET  /list                        the games the stick can play, from C:\\Roms (JSON)
    GET  /rom/<stick folder>/<file>   one game (Range works, so a broken fetch carries on)
    GET  /cover/<stick folder>/<file> the box picture that sits beside a game (19 Dec 2026)
    GET  /saves                       the saves kept here (JSON)
    GET  /save/<path>                 one save
    PUT  /save/<path>                 a save from the stick; the copy it replaces is kept as .prev

It also finds box pictures for new games by itself (19 Dec 2026, Laurie: "could there be a script on shard that finds and
downloads the correct artwork when new roms are dropped in?"): see ARTWORK below.

Every request needs the login in login.txt beside this file ("name:password", one line, never in git).
Anyone not on the home network is refused before the login is even read (law 4). Nothing is ever deleted here.
Standard library only, so the Shard needs nothing installed beyond Python.
"""
import base64, hmac, http.server, ipaddress, json, os, re, shutil, socketserver, sys, tempfile, threading, time, urllib.parse, urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
ROMS = os.environ.get("ROMS", r"C:\Roms")
SAVES = os.path.join(ROMS, "Saves from the stick")
PORT = int(os.environ.get("PORT", "8642"))
LOG = os.path.join(HERE, "romserver.log")

# The Shard's folder -> the stick's folder (Apps.FOLDERS): every machine that has a card and a core on the stick.
# N64, Dreamcast, PSP and MAME added 19 Dec 2026 (Laurie wants the cards; how well the stick plays them is unmeasured).
# Saturn, PS2, GameCube, Wii, Switch and the Xboxes have no card there: they play on the Shard itself, through Moonlight.
# BIOS is never served.
SERVE = {"PS1": "ps1", "N64": "n64", "Dreamcast": "dreamcast", "SNES": "snes", "NES": "nes", "GBA": "gba",
         "GB": "gameboy", "GBC": "gameboy", "MegaDrive": "megadrive", "Arcade-MAME": "mame", "PSP": "psp"}
# One file a game. A .cue or .gdi needs its tracks beside it, so discs come as CHD (chdman createcd / createcd for GD-ROM),
# which the stick reads as it is.
GAME = re.compile(r"(?i)\.(chd|pbp|iso|cso|sfc|smc|nes|fds|gba|gb|gbc|md|gen|smd|n64|z64|v64|zip|7z)$")
# A box picture beside a game: the game's own name, or the same letters before any bracket ("Crash Bash.png" for
# "Crash Bash (USA).chd"). The stick shrinks it and keeps it, so it is fetched once.
PICTURE = re.compile(r"(?i)\.(png|jpe?g|webp)$")
PICTURE_MAX = 16 << 20
PART = re.compile(r'^[^/\\:*?"<>|\x00-\x1f]{1,160}$')
SAVE_MAX = 32 << 20


def login():
    with open(os.path.join(HERE, "login.txt"), encoding="utf-8") as f:
        return f.read().strip()


def log(line):
    try:
        if os.path.exists(LOG) and os.path.getsize(LOG) > 1 << 20:
            os.replace(LOG, LOG + ".old")
        with open(LOG, "a", encoding="utf-8") as f:
            f.write(time.strftime("%Y-%m-%d %H:%M:%S ") + line + "\n")
    except OSError:
        pass


def safe(parts):
    """Path pieces from a request, or None if any could climb out of its folder."""
    return parts if parts and all(PART.match(p) and not p.startswith(".") for p in parts) else None


def plain(n):
    """The letters and figures of a name before any bracket, as the stick's Covers.plain() reads them."""
    n = re.split(r"[(\[]", os.path.splitext(n)[0], 1)[0]
    return re.sub(r"[^a-z0-9]", "", n.lower())


def games():
    out = []
    for shard, stick in SERVE.items():
        d = os.path.join(ROMS, shard)
        if not os.path.isdir(d):
            continue
        names = sorted(n for n in os.listdir(d) if not n.startswith(".") and os.path.isfile(os.path.join(d, n)))
        pics = {}
        for n in names:
            if PICTURE.search(n):
                pics.setdefault(os.path.splitext(n)[0], n)
                pics.setdefault(plain(n), n)
        for n in names:
            if GAME.search(n):
                s = os.stat(os.path.join(d, n))
                pic = pics.get(os.path.splitext(n)[0]) or pics.get(plain(n)) or ""
                out.append([stick, n, s.st_size, int(s.st_mtime), pic])
    return out


# ---- Box pictures, found by themselves -------------------------------------------------------------------------------
# For a game with no picture beside it, the libretro thumbnail library (box scans, named like Redump and No-Intro name the
# games) is searched, and a match is saved beside the game as "<game>.png". The stick then picks it up like any picture.
#   - A picture already there is never replaced, and none is written over: Laurie's own always wins.
#   - Exact name first, then an exact title and matching non-region tags. Ambiguous choices are left unresolved.
#     A game with no clear match is logged and asked again only after a week.
#   - The library's list for each machine is kept for a week; two seconds between downloads.
# ARTWORK=0 in the environment switches it off.
ARTWORK = os.environ.get("ARTWORK", "1") == "1"
LIBRARY = {"PS1": "Sony_-_PlayStation", "N64": "Nintendo_-_Nintendo_64", "Dreamcast": "Sega_-_Dreamcast",
           "SNES": "Nintendo_-_Super_Nintendo_Entertainment_System", "NES": "Nintendo_-_Nintendo_Entertainment_System",
           "GBA": "Nintendo_-_Game_Boy_Advance", "GB": "Nintendo_-_Game_Boy", "GBC": "Nintendo_-_Game_Boy_Color",
           "MegaDrive": "Sega_-_Mega_Drive_-_Genesis", "PSP": "Sony_-_PlayStation_Portable"}
# (Arcade-MAME has none: its files are short set names like "sf2.zip", which cannot be matched to titles safely.)
# Where a game's name gives no region: a family in Bristol, so Europe first. Japan-only pictures are never chosen for it.
REGIONS = ("Europe", "USA", "World")
NOT_THE_GAME = re.compile(r"(?i)\((?:[^)]*\b(?:demo|beta|proto|prototype|sample|kiosk|trial|taikenban|otameshi|preview|promo)\b[^)]*)\)")
ART = os.path.join(HERE, "artwork")
WEEK = 7 * 24 * 3600
MATCHER_VERSION = 2
wake = threading.Event()

# Explicit library spelling substitutions; never infer a sequel or an edition.
TITLE_ALIASES = {
    "command & conquer": "command _ conquer",
    "command & conquer - red alert": "command _ conquer - red alert",
    "command & conquer - red alert - retaliation": "command _ conquer - red alert - retaliation",
}


def tags(name):
    return re.findall(r"\(([^)]*)\)", name)


def fetch(url, limit):
    req = urllib.request.Request(url, headers={"User-Agent": "graphene-romserver/1 (home box art)"})
    with urllib.request.urlopen(req, timeout=60) as r:
        b = r.read(limit + 1)
    if len(b) > limit:
        raise IOError("too big")
    return b


def library_list(repo):
    """The names of the box pictures for one machine, kept a week in artwork/<repo>.json."""
    os.makedirs(ART, exist_ok=True)
    keep = os.path.join(ART, repo + ".json")
    if os.path.exists(keep) and time.time() - os.path.getmtime(keep) < WEEK:
        with open(keep, encoding="utf-8") as f:
            return json.load(f)
    api = "https://api.github.com/repos/libretro-thumbnails/" + repo
    top = json.loads(fetch(api + "/git/trees/master", 8 << 20))
    sha = [t["sha"] for t in top["tree"] if t["path"] == "Named_Boxarts"][0]
    names = [t["path"][:-4] for t in json.loads(fetch(api + "/git/trees/" + sha, 64 << 20))["tree"] if t["path"].endswith(".png")]
    with open(keep, "w", encoding="utf-8") as f:
        json.dump(names, f)
    log(f"artwork: list for {repo}, {len(names)} pictures")
    return names


def match_parts(name):
    """Split a title from its complete, trailing parenthesized tags."""
    m = re.fullmatch(r"([^()\[\]]+?)\s*((?:\s*\([^()]*\))*)", name)
    if not m:
        return None
    title = " ".join(m.group(1).casefold().split())
    return title, tuple(" ".join(t.casefold().split()) for t in tags(m.group(2)))


def choose_details(game, names):
    """Return a unique safe choice and same-title candidates for reporting."""
    base = os.path.splitext(game)[0]
    if base in names:
        return base, [base]
    parts = match_parts(base)
    if not parts:
        return None, []
    title, mine_tags = parts
    title = TITLE_ALIASES.get(title, title)
    same = []
    compatible = []
    mine = regions(base)
    mine_other = tuple(t for t in mine_tags if not region_tag(t))
    for n in names:
        candidate = match_parts(n)
        if not candidate or candidate[0] != title:
            continue
        same.append(n)
        other = tuple(t for t in candidate[1] if not region_tag(t))
        if other == mine_other and (not NOT_THE_GAME.search(n) or NOT_THE_GAME.search(base)):
            compatible.append(n)
    for region_set in ([mine] if mine else [{r} for r in REGIONS]):
        hit = [n for n in compatible if regions(n) == region_set]
        if hit:
            return (hit[0] if len(hit) == 1 else None), sorted(same)
    return None, sorted(same)


def choose(game, names):
    return choose_details(game, names)[0]


KNOWN_REGIONS = {"europe", "usa", "japan", "world", "australia", "asia", "korea", "brazil", "france", "germany", "spain",
                 "italy", "uk", "canada", "netherlands", "sweden", "china", "taiwan", "hong kong", "russia", "scandinavia"}


def region_tag(tag):
    parts = [r.strip().lower() for r in tag.split(",")]
    return bool(parts) and all(r in KNOWN_REGIONS for r in parts)


def regions(name):
    """The regions a name's brackets give, in title case: "(Europe, Australia) (En,Fr)" is {"Europe", "Australia"}."""
    out = set()
    for t in tags(name):
        parts = [r.strip() for r in t.split(",")]
        if region_tag(t):
            out |= {r.title() if r.lower() != "usa" and r.lower() != "uk" else r.upper() for r in parts}
    return out


def has_picture(d, game, names_here):
    base = os.path.splitext(game)[0]
    game_disc = re.search(r"(?i)\(disc\s+(\d+)\)", base)
    for n in names_here:
        if not PICTURE.search(n):
            continue
        picture_base = os.path.splitext(n)[0]
        if picture_base == base:
            return True
        picture_disc = re.search(r"(?i)\(disc\s+(\d+)\)", picture_base)
        if game_disc and picture_disc and game_disc.group(1) != picture_disc.group(1):
            continue
        if plain(n) == plain(game):
            return True
    return False


def artwork_once():
    misses_file = os.path.join(ART, "misses.json")
    try:
        with open(misses_file, encoding="utf-8") as f:
            misses = json.load(f)
    except (OSError, ValueError):
        misses = {}
    if misses.get("__matcher_version__") != MATCHER_VERSION:
        misses = {"__matcher_version__": MATCHER_VERSION}
    for shard, repo in LIBRARY.items():
        d = os.path.join(ROMS, shard)
        if not os.path.isdir(d):
            continue
        here = [n for n in os.listdir(d) if not n.startswith(".")]
        wanted = [n for n in here if GAME.search(n) and not has_picture(d, n, here)
                  and time.time() - misses.get(shard + "/" + n, 0) > WEEK]
        if not wanted:
            continue
        try:
            names = set(library_list(repo))
        except Exception as e:
            log(f"artwork: could not read the list for {repo}: {e}")
            continue
        for game in wanted:
            pick, candidates = choose_details(game, names)
            if not pick:
                misses[shard + "/" + game] = int(time.time())
                log(f"artwork: no match for {shard}/{game}: {len(candidates)} same-title candidates: {candidates[:10]}")
                continue
            to = os.path.join(d, os.path.splitext(game)[0] + ".png")
            if os.path.exists(to):
                continue
            try:
                url = ("https://raw.githubusercontent.com/libretro-thumbnails/" + repo + "/master/Named_Boxarts/"
                       + urllib.parse.quote(pick + ".png"))
                b = fetch(url, PICTURE_MAX)
                if not b.startswith(b"\x89PNG\r\n\x1a\n"):
                    raise IOError("not a picture")
                tmp = None
                try:
                    with tempfile.NamedTemporaryFile(prefix=".artwork-", suffix=".part", dir=d, delete=False) as f:
                        tmp = f.name
                        f.write(b)
                    if has_picture(d, game, os.listdir(d)):
                        continue
                    os.link(tmp, to)
                finally:
                    if tmp is not None:
                        os.unlink(tmp)
                log(f"artwork: {shard}/{game} <- {url} ({len(b)} bytes)")
            except Exception as e:
                log(f"artwork: could not fetch {pick} for {shard}/{game}: {e}")
            time.sleep(2)
    os.makedirs(ART, exist_ok=True)
    with open(misses_file, "w", encoding="utf-8") as f:
        json.dump(misses, f)


def artwork_loop():
    while True:
        try:
            artwork_once()
        except Exception as e:
            log(f"artwork: {e}")
        wake.wait(300)      # every five minutes, or at once when the stick asks for the list
        wake.clear()


def picture_path(stick, name):
    for shard, s in SERVE.items():
        p = os.path.join(ROMS, shard, name)
        if s == stick and PICTURE.search(name) and os.path.isfile(p) and os.path.getsize(p) <= PICTURE_MAX:
            return p
    return None


def rom_path(stick, name):
    for shard, s in SERVE.items():
        p = os.path.join(ROMS, shard, name)
        if s == stick and GAME.search(name) and os.path.isfile(p):
            return p
    return None


def saves():
    out = []
    for root, _, files in os.walk(SAVES):
        for n in files:
            if n.endswith(".prev"):
                continue
            p = os.path.join(root, n)
            s = os.stat(p)
            out.append([os.path.relpath(p, SAVES).replace(os.sep, "/"), s.st_size, int(s.st_mtime)])
    return out


class Handler(http.server.BaseHTTPRequestHandler):
    server_version = "graphene-romserver/1"
    protocol_version = "HTTP/1.1"

    def log_message(self, *a):
        pass

    def allowed(self):
        ip = ipaddress.ip_address(self.client_address[0].split("%")[0])
        if getattr(ip, "ipv4_mapped", None):
            ip = ip.ipv4_mapped
        if not (ip.is_private or ip.is_loopback) or ip.is_global:
            log(f"refused {ip}: not the home network")
            self.send_error(403)
            return False
        given = self.headers.get("Authorization", "")
        want = "Basic " + base64.b64encode(login().encode()).decode()
        if not hmac.compare_digest(given.encode(), want.encode()):
            log(f"refused {ip}: wrong or no login")
            self.send_response(401)
            self.send_header("WWW-Authenticate", 'Basic realm="the Shard"')
            self.send_header("Content-Length", "0")
            self.end_headers()
            return False
        return True

    def parts(self):
        return [urllib.parse.unquote(p) for p in urllib.parse.urlsplit(self.path).path.split("/") if p]

    def json(self, obj):
        b = json.dumps(obj, ensure_ascii=False).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def file(self, p):
        size = os.path.getsize(p)
        start, m = 0, re.match(r"bytes=(\d+)-$", self.headers.get("Range", ""))
        if m and int(m.group(1)) < size:
            start = int(m.group(1))
            self.send_response(206)
            self.send_header("Content-Range", f"bytes {start}-{size - 1}/{size}")
        else:
            self.send_response(200)
        self.send_header("Content-Type", "application/octet-stream")
        self.send_header("Content-Length", str(size - start))
        self.send_header("X-Mtime", str(int(os.path.getmtime(p))))
        self.end_headers()
        with open(p, "rb") as f:
            f.seek(start)
            shutil.copyfileobj(f, self.wfile, 1 << 20)

    def do_GET(self):
        if not self.allowed():
            return
        p = self.parts()
        try:
            if p == ["list"]:
                wake.set()      # a new game may be waiting for its picture
                return self.json({"made": int(time.time()), "games": games()})
            if p == ["saves"]:
                return self.json({"saves": saves()})
            if len(p) == 3 and p[0] == "rom" and safe(p[1:]):
                path = rom_path(p[1], p[2])
                if path:
                    log(f"{self.client_address[0]} fetches {p[1]}/{p[2]} from {self.headers.get('Range', 'the start')}")
                    return self.file(path)
            if len(p) == 3 and p[0] == "cover" and safe(p[1:]):
                path = picture_path(p[1], p[2])
                if path:
                    return self.file(path)
            if len(p) >= 2 and p[0] == "save" and safe(p[1:]):
                path = os.path.join(SAVES, *p[1:])
                if os.path.isfile(path):
                    return self.file(path)
            self.send_error(404)
        except (ConnectionError, BrokenPipeError):
            log(f"{self.client_address[0]} went away mid-way")

    def do_PUT(self):
        if not self.allowed():
            return
        p = self.parts()
        n = int(self.headers.get("Content-Length", "-1"))
        if len(p) < 3 or p[0] != "save" or not safe(p[1:]) or not 0 <= n <= SAVE_MAX:
            return self.send_error(400)
        path = os.path.join(SAVES, *p[1:])
        os.makedirs(os.path.dirname(path), exist_ok=True)
        tmp = path + ".new"
        with open(tmp, "wb") as f:
            left = n
            while left:
                b = self.rfile.read(min(left, 1 << 16))
                if not b:
                    break
                f.write(b)
                left -= len(b)
        if left:
            os.remove(tmp)
            return self.send_error(400)
        if os.path.exists(path):
            os.replace(path, path + ".prev")
        os.replace(tmp, path)
        mt = self.headers.get("X-Mtime", "")
        if mt.isdigit():
            os.utime(path, (int(mt), int(mt)))
        log(f"{self.client_address[0]} saved {'/'.join(p[1:])} ({n} bytes)")
        self.send_response(204)
        self.send_header("Content-Length", "0")
        self.end_headers()


class Server(socketserver.ThreadingMixIn, http.server.HTTPServer):
    daemon_threads = True
    allow_reuse_address = True


if __name__ == "__main__":
    login()      # no login file, no server
    os.makedirs(SAVES, exist_ok=True)
    log(f"listening on port {PORT}, serving {ROMS}")
    if ARTWORK:
        threading.Thread(target=artwork_loop, name="artwork", daemon=True).start()
    Server(("0.0.0.0", PORT), Handler).serve_forever()
