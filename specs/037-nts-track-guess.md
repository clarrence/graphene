# 037: naming the track on NTS, as a guess (Laurie, 14 Dec 2026: "yes build it")

**State: the Mac side works (measured). The launcher line works on the virtual telly by its own report
(`dumpsys`), picture still to take. NOT on the stick.**

## How it works
1. `tools/nts_namer.py` runs on the Mac. Each round it asks NTS's public page which show is on (a fact),
   records 12 s of NTS's public stream with `ffmpeg`, and asks a recogniser to name it (a guess).
2. It appends a line to `tools/heard/nts-log.tsv` and, with `--push`, writes one small file into gra-phene's own
   folder on the telly over adb (`/sdcard/Android/data/tv.graphene/files/guess.txt`). The sound is deleted.
3. gra-phene reads that file when it looks at what is playing. If NTS is playing and the guess is under five
   minutes old, the now-playing line ends "· guess (NTS 1): Artist - Title, 2 min ago". Older: nothing shown.

## What leaves the house
A fingerprint of 12 s of public radio, from the Mac, to the recogniser. Nothing from the stick, the room or
the microphone. **The stick asks the internet nothing new** and needs no new permission.

## The recogniser
`shazamio`, an unofficial Python client for Shazam, installed in its own folder
(`/Volumes/OWC-SSD/claude dumping/namer-venv`, Python 3.12). No account, no cost. **It is unofficial: it can
break without notice and is outside that service's published terms.** If Laurie would rather a paid, official
one (AudD: 300 free, then about $5 a month), only the `name()` function changes.

## Measured, 14 Dec 2026, about 02:55 (Mac)
| Round | Channel | Show (fact) | Guess |
|---|---|---|---|
| 1 | NTS 1 | Honest Jon's Records | Duke Ellington and His Orchestra - Blood Count (Remastered) |
| 2 | NTS 2 | Milk Radio w/ Keiyaa | Angel Bat Dawid & Tha Brothahood - Hell |
| 3 | NTS 1 | Honest Jon's Records | Maki Asakawa - Blue Spirit Blues (three rounds running) |

Five rounds, five answers. **Not checked: whether the answers are right** (nobody listened along). A round takes
about 20 s. Launcher's own report on the virtual telly:
`NTS: Channel 1 · playing · NTS 1 guess: Maki Asakawa - Blue Spirit Blues, just now`.

## Honest limits
- The Mac cannot tell which NTS channel the telly is on; the line names the channel the Mac heard.
- The Mac must be awake and the script running; otherwise the guess ages out and the line shows nothing.
- Mixes and talk will often give no match or a wrong one. It always says "guess".
- On the people screen the sun-and-moon line steps aside when the now-playing line is long.

## To run
    "/Volumes/OWC-SSD/claude dumping/namer-venv/bin/python" tools/nts_namer.py --every 90 --push 192.168.0.182:5555

## Not built
Starting and stopping the script by itself when NTS plays; channel 2 and the mixtapes together; a "name this"
press with the remote's microphone; remembering what was heard ("heard this on Tuesday").

## 14 Dec 2026, about 04:00: the route to the stick changed
The real stick refuses the Mac entry to our own folder (measured: "Permission denied"), so `guess.txt` could never
arrive there. Now the Mac sends a broadcast, `tv.graphene.TELL`, that only a sender holding DUMP may send (adb's
shell has it; an ordinary app cannot). `Tell.java` keeps the last line; `Music.guess` reads it. Nothing comes to
the front and the launcher still asks nothing. `tools/nts_namer.py --push <device>` uses it. The same message
carries the bookshelf's numbers for the toad room (`--es toad`).
