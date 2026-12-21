#!/usr/bin/env python3
"""The sentinel (Laurie, 14 Dec 2026: "putting things on the stick that actually monitor ... BozosCorp awfulness").
Reads the stick over adb and changes nothing. It answers two questions from the stick's own records:
  1. Which apps that were switched off on purpose are on again?
  2. Which BozosCorp apps sent or fetched data, and how much, in the last HOURS hours (default 24)?
Usage: stick/sentinel.py [device] [hours]     Prints a report; the last line is one short summary.
The record is the system's own count per app (dumpsys netstats), in two-hour buckets. It counts bytes that left
or arrived; it cannot say where they went, and a name blocked by DNS costs almost no bytes, so a quiet app here
is consistent with blocking working but does not prove it."""
import re, subprocess, sys, time
dev = sys.argv[1] if len(sys.argv) > 1 else "192.168.0.182:5555"
hours = float(sys.argv[2]) if len(sys.argv) > 2 else 24
def sh(cmd): return subprocess.run(["adb", "-s", dev, "shell", cmd], capture_output=True, text=True, timeout=60).stdout
WATCH = {"com.amazon.tahoe": "Kids", "com.amazon.spiderpork": "Luna", "com.amazon.vizzini": "the stock voice app",
         "com.amazon.ftv.profilepicker": "the profile picker"}
off = {l.split(":", 1)[1].strip() for l in sh("pm list packages -d").splitlines() if ":" in l}
names = {}
for l in sh("pm list packages -U").splitlines():
    m = re.match(r"package:(\S+)\s+uid:(\d+)", l)
    if m: names.setdefault(int(m.group(2)), []).append(m.group(1))
since = time.time() - hours * 3600; use = {}; uid = None; inside = False
for l in sh("dumpsys netstats detail").splitlines():
    if l.startswith("UID stats"): inside = True; continue
    if l.startswith("UID tag stats"): break
    if not inside: continue
    m = re.search(r"uid=(-?\d+) ", l)
    if m: uid = int(m.group(1)); continue
    m = re.search(r"st=(\d+) rb=(\d+) rp=\d+ tb=(\d+)", l)
    if m and uid is not None and int(m.group(1)) + 7200 >= since:
        a = use.setdefault(uid, [0, 0]); a[0] += int(m.group(2)); a[1] += int(m.group(3))
def kb(n): return "%.1f MB" % (n / 1048576) if n >= 1048576 else "%d KB" % round(n / 1024)
def who(u): return ", ".join(names.get(u, ["uid %d (system)" % u]))[:70]
def theirs(u): return any(p.startswith(("com.amazon.", "amazon.", "com.ivona.")) for p in names.get(u, []))
print("The sentinel, %s, last %g hours" % (time.strftime("%d %b %H:%M"), hours))
back = [n for p, n in WATCH.items() if p not in off]
print("\nSwitched off on purpose:")
for p, n in WATCH.items(): print("  %-22s %s" % (n, "off" if p in off else "ON AGAIN"))
rows = sorted(((sum(v), u, v) for u, v in use.items()), reverse=True)
tot = sum(r[0] for r in rows); t = [r for r in rows if theirs(r[1])]; tt = sum(r[0] for r in t)
print("\nBozosCorp apps that moved data (fetched / sent):")
for n, u, v in t[:14]: print("  %9s  %9s / %-9s %s" % (kb(n), kb(v[0]), kb(v[1]), who(u)))
if not t: print("  none")
print("\nEverything else, largest first:")
for n, u, v in [r for r in rows if not theirs(r[1])][:6]: print("  %9s  %s" % (kb(n), who(u)))
print("\n%s%d BozosCorp apps moved %s of %s in %g h" % (("ON AGAIN: " + ", ".join(back) + ". ") if back else "", len(t), kb(tt), kb(tot), hours))
