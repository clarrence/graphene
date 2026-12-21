# 005: Suggestions (the one thing worth keeping from the stock home's big advert)

*3 Dec 2026. Status: wireframe built, **switched off**. Seen on the virtual telly only. Not on the stick.*

## The ask (Laurie)

"We can port only the hero ad banner but into graphene just as a text list of suggestions and make it default to off. Filter the suggestions into the kids mode and adult mode as appropriate."

## What is built

1. **A short text list**, to the right of the tiles: a heading with its date, then up to five titles.
2. **Two lists.** A child's shelf shows the children's list. A grown-up's shelf shows the grown-ups' list. The people screen shows none.
3. **Off by default.** `Apps.SUGGEST` is `false`, and the shrinker then leaves the feature out of the app completely. `SUGGEST=1 ./build.sh` builds the version with it in.
4. **The launcher never asks the internet for it.** `tools/suggest.py` runs on the Mac, asks Stremio's public catalogue (Cinemeta: no account, no key), and puts a file of about 300 bytes on the stick. The launcher only reads that file when a shelf opens.
5. **No file, no list.** Remove the file and the list is gone: `python3 tools/suggest.py 192.168.0.182:5555 off`.

## Why it is made this way (the code instance's call)

- One catalogue list is 133,000 to 565,000 bytes. The whole launcher is about 13,000. Fetching and reading that on the stick would cost more memory and heat than everything else the launcher does. So the Mac does the work and the stick reads the answer. This is engine rule 2.
- It is not an advert. Nobody pays to be on it. It is what people using Stremio are watching.
- The list is words only: no pictures, nothing to press, nothing that moves.

## Measured (virtual telly, 3 Dec 2026)

| Thing | Off (default) | On |
|---|---|---|
| APK | 13,152 bytes | 13,616 bytes (the feature weighs 464 bytes) |
| Drawings at rest, 8 s | 0 | 0 |
| File the Mac sends | none | 286 bytes |

Not measured: RAM and drawing time with the list on; anything on the stick, including whether ADB may write the file there.

## Honest limits

- **The catalogue has no age rating.** The children's list is films tagged Family or Animation, with the darker genres removed. That is "family films", not "checked for a five-year-old". A grown-up still decides, and a child cannot open Stremio alone anyway.
- **The date is the day the Mac made the list.** Nothing refreshes it unless the script is run again.
- **Layout is a placeholder.** The list sits where columns four and five would be. A shelf with more than three tiles in a row would run into it. Position and look are Laurie's.
- **Titles only.** The list cannot open anything. Linking a title into Stremio is unresearched.

## To switch it on, on the stick

1. `(cd app && SUGGEST=1 ./build.sh)` then `adb -s 192.168.0.182:5555 install -r app/build/gra-phene.apk`
2. `python3 tools/suggest.py 192.168.0.182:5555`
3. The budget is no longer in the way: on or off, the app is under 14 KB.
