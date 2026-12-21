#!/usr/bin/env python3
"""hear_server.py: sound in, one line of text out. LAN only. Standard library only.

    HEAR_KEY='a long made-up phrase' python3 hear_server.py 192.168.0.NN [port]

POST /hear      body = raw 16-bit little-endian 16 kHz mono samples (no WAV header)
                header  X-Key: <the shared phrase>
                reply   one line of plain text (empty line = nothing heard)
GET  /ping      header X-Key; replies "ok" (lets the launcher say "could not reach" truthfully)

Rules kept here (specs/030-voice-to-words/README.md):
  - binds to the one address given on the command line; never 0.0.0.0, never 127.0.0.1 by accident
  - refuses without the key (403), refuses over 15 seconds of sound (413), one request at a time
  - the sound lives in memory and in one nameless temporary file (made, then unlinked at once, so it
    never has a name on disk); the text is not logged; nothing is logged but the time, the size and the seconds taken
  - the speech engine is whisper.cpp's `whisper-cli` (already installed through Homebrew on Beefer)
Settings by environment: HEAR_KEY (required), HEAR_MODEL (path to a ggml model file),
HEAR_CLI (default whisper-cli), HEAR_PROMPT (vocabulary hint).
"""
import hmac, os, struct, subprocess, sys, tempfile, threading, time
from http.server import BaseHTTPRequestHandler, HTTPServer

RATE = 16000
MAX_SECONDS = 15
MAX_BYTES = RATE * 2 * MAX_SECONDS
MODEL = os.environ.get("HEAR_MODEL", "/Volumes/OWC-SSD/claude dumping/voice-models/ggml-small.en.bin")
CLI = os.environ.get("HEAR_CLI", "whisper-cli")
PROMPT = os.environ.get("HEAR_PROMPT", "Open YouTube, play, pause, films and TV, who is on the couch, open NTS, Bandcamp, PC games, Settings.")
KEY = os.environ.get("HEAR_KEY", "")
ONE_AT_A_TIME = threading.Lock()


def wav(pcm):
    """Wrap raw samples in a 44-byte WAV header (the engine wants a file)."""
    n = len(pcm)
    return (b"RIFF" + struct.pack("<I", 36 + n) + b"WAVEfmt " + struct.pack("<IHHIIHH", 16, 1, 1, RATE, RATE * 2, 2, 16)
            + b"data" + struct.pack("<I", n) + pcm)


def transcribe(pcm):
    with tempfile.TemporaryFile() as f:          # unlinked at creation: no name on disk
        f.write(wav(pcm)); f.flush(); f.seek(0)
        out = subprocess.run([CLI, "-m", MODEL, "-f", "/dev/stdin", "-nt", "-np", "-l", "en", "--prompt", PROMPT],
                             stdin=f, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, timeout=60)
    return " ".join(out.stdout.decode("utf-8", "replace").split())


class H(BaseHTTPRequestHandler):
    server_version = "hear"
    sys_version = ""

    def log_message(self, *a):          # silence the default log (it would print addresses and paths)
        pass

    def reply(self, code, text=""):
        b = (text + "\n").encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "text/plain; charset=utf-8")
        self.send_header("Content-Length", str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def keyed(self):
        return bool(KEY) and hmac.compare_digest(self.headers.get("X-Key", ""), KEY)

    def do_GET(self):
        if not self.keyed(): return self.reply(403, "no")
        self.reply(200, "ok") if self.path == "/ping" else self.reply(404, "no")

    def do_POST(self):
        if not self.keyed(): return self.reply(403, "no")
        if self.path != "/hear": return self.reply(404, "no")
        try: n = int(self.headers.get("Content-Length", ""))
        except ValueError: return self.reply(411, "length needed")
        if n > MAX_BYTES: return self.reply(413, "too long")
        if n < RATE // 5 * 2: return self.reply(200, "")          # under 0.2 s: nothing to hear
        pcm = self.rfile.read(n - (n % 2))
        if not ONE_AT_A_TIME.acquire(timeout=20): return self.reply(503, "busy")
        t = time.time()
        try:
            text = transcribe(pcm)
            code = 200
        except Exception:
            text, code = "", 500
        finally:
            ONE_AT_A_TIME.release()
        sys.stderr.write("%s %d bytes %.2f s status %d\n" % (time.strftime("%H:%M:%S"), n, time.time() - t, code))
        self.reply(code, text if code == 200 else "failed")


def main():
    if len(sys.argv) < 2 or sys.argv[1] in ("0.0.0.0", ""):
        sys.exit("give the LAN address to bind to, e.g. 192.168.0.NN (never 0.0.0.0)")
    if not KEY or len(KEY) < 12:
        sys.exit("set HEAR_KEY (at least 12 characters) in the environment")
    port = int(sys.argv[2]) if len(sys.argv) > 2 else 8765
    HTTPServer((sys.argv[1], port), H).serve_forever()


if __name__ == "__main__":
    main()
