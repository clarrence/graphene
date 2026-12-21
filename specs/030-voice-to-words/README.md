# 030 Voice to words (13 to 14 Dec 2026)

Goal: Laurie holds the mic button, says "open YouTube", and gra-phene shows what it heard.
Marks: **verified** = measured tonight. **likely** = reasoned, not run. **unknown** = nobody knows yet.

## What works tonight

- **Speech to text runs on Beefer with nothing new installed.** `whisper-cli` (whisper.cpp, Homebrew, uses the Mac's graphics chip) was already there. Only model files were downloaded, to `/Volumes/OWC-SSD/claude dumping/voice-models/` (base.en 148 MB, small.en 488 MB, medium.en-q5_0 539 MB). No pip, no venv, no brew install. (verified)
- **Six spoken commands, made with the Mac's `say` voice, turned into 16 kHz mono WAV.** Plus "who is on the couch" with pink noise mixed in. Time is the whole run, including loading the model.

| Model | Open YouTube | play | pause | films and TV | who is on the couch | open N T S | noisy couch | Time per clip |
|---|---|---|---|---|---|---|---|---|
| base.en | right | right | right | right | right | "Open NTS." right | right | 0.3 s |
| small.en, no hint | right | right | **"4s"** | right | right | right | right | 0.5 s (first 1.0 s) |
| small.en, with hint | all right | | | | | | | 0.5 s |
| medium.en (5-bit), no hint | **"or open YouTube."** | "Play!" | right | right | right | **"OpenNTS."** | right | 0.75 s (first 1.3 s) |
| medium.en (5-bit), with hint | all right | | | | | | | 0.75 s |

"Hint" means a short vocabulary sentence passed as `--prompt` ("Open YouTube, play, pause, films and TV, ..."). All verified, one run each.

- **Big warning on those numbers:** the voice is a clean computer voice, not a person across a room through a Bluetooth remote. Real accuracy is **unknown** until the live test below.
- **Model to use: small.en with the vocabulary hint.** It was right every time with the hint, at about half a second. Medium was slower and no better. Base was fine on clean sound but is the weakest on mumbling (likely). Change the model with one environment variable.
- **The service** is `hear_server.py` (standard library only). Tested on 127.0.0.1 and then stopped (verified): right key gave "Who is on the couch?" in 0.46 s; no key and wrong key gave 403; 16 seconds of sound gave 413; `/ping` gave "ok". It keeps no audio on disk under a name (one nameless temporary file, gone at once) and logs only time, size and seconds, never the sound or the words. Not left running.
- **Ollama on the Shard has no speech model** (verified from `/api/tags`: qwen3-coder, smollm2, llama3.2, gemma3, hermes3, mistral-nemo and similar). Ollama does not do speech to text anyway (likely).

## Can the Shard be reached tonight?

**Yes.** The notes said user `laurie` was refused, and that is true, but the user on the Shard is **`hello`**, and the key `~/.ssh/firestick_shard` works:

    ssh -i ~/.ssh/firestick_shard -o HostKeyAlias=192.168.0.85 hello@192.168.0.86

Verified at 23:5x on 13 Dec: it logged in without a password, `nvidia-smi -L` shows the RTX 4080 SUPER, Python 3.12 and ffmpeg are installed. No Whisper package is installed there (verified, `pip list`). I changed nothing on it.

## Moving it to the Shard's GPU later (likely)

1. Laurie needs to do nothing about logging in: the key already works.
2. Install `faster-whisper` into a private venv on the Shard (this changes the Shard, so it needs her yes) and download one model file.
3. The service would load the model once and keep it in the graphics card's memory. The card has 16 GB, which is shared with games and streaming; small.en uses about 1 GB (likely).
4. The Shard is often asleep or hibernating and does not wake over the network (BIOS). So the Mac is the better home for voice for now. The Shard only helps if it is already awake.
5. Gain: perhaps 0.1 s instead of 0.5 s. Not worth it for this size of clip (likely). A bigger model on the Shard is the only real reason.

## First command set (design, not built)

The launcher turns the words into one of these by simple word matching. No model, no guessing.

1. **Open a tile by name:** "open films and TV", "open YouTube", "open PC games", "open settings". On Uncle Lol's shelf also "open NTS", "open Bandcamp".
2. **Play / pause:** "play", "pause", "stop". Sent as media keys.
3. **Who is on the couch:** "who is on the couch". The launcher answers on screen with the name of the chosen person (no sound needed).

Anything else shows what was heard and does nothing.

## How a mis-hearing is shown and undone

- The screen always shows the words first: **heard: "open YouTube"**. Nothing happens for about 1.5 seconds. Back, or pressing the mic button again, cancels. After that the action runs.
- If the match is not exact, the launcher does not guess. It shows the words and says nothing more.
- "play" and "pause" are harmless to repeat. "Open X" only opens a tile and Back returns. No command deletes, buys, installs or changes a setting.
- Four honest states on screen: **listening**, **sent**, **heard: "..."**, **could not reach** (also "heard nothing", "could not hear"). If the Mac is off, it says "could not reach". It never pretends. (design intent)

## What voice must never do from a child's shelf

- Open Settings, open anything on the grown-up shelves, or change who is on the couch.
- Search the internet, buy, or start anything that plays by itself with unknown content.
- Keep or send sound or words anywhere but the home service. Nothing is stored (design intent; the service as written stores none, verified by reading and by the test).
- Send a child's voice off the home network. It stays on the LAN. (design intent; law 4.)
- Run while a grown-up code is needed and not entered (parental controls are currently OFF, so this is on Laurie before children use it).

## Safety notes on the service

- Key is a shared phrase in an environment variable. It travels in plain HTTP on the home network, so anyone on the Wi-Fi who watches the traffic could read it and the sound. Acceptable at home (likely); not acceptable to expose further.
- Bind only to the Mac's LAN address. Do not start it with `0.0.0.0`.
- Beefer's firewall may ask to allow incoming connections the first time. That is Laurie's click.
- The launcher's copy of the key and address is set at build and is never committed.

## The one test that needs Laurie

Mic.java.proposed is **not applied and not compiled**. To test it, someone applies it, builds, and sets the address and key at build. Then Laurie:

1. Starts the service on Beefer: `HEAR_KEY='...' python3 hear_server.py <Beefer LAN address>`.
2. Puts the launcher up, and the Mac sends key F12 as before.
3. **Holds the mic button, says "open YouTube", lets go.** The screen should read listening, sent, then heard.
4. Repeats it five times for each of the six commands, at the sofa, with the telly on.

Record how many are right. That decides small or medium, and whether the vocabulary hint is enough. The earlier finding stands: sound flows only while the button is held, and an app cannot wake the microphone itself. The stock voice app also reacts to the button at the same time (specs/014 sections 8 and 9); whether it draws over gra-phene is for her eyes. (unknown until the test)

## Files

- `hear_server.py` the service (not running)
- `Mic.java.proposed` the stick-side change (not applied)
- Test clips: `/private/tmp/claude-501/s/069108886904/scratchpad/voice/` (will be cleared on reboot)

## Applied and ready for the live test, 14 Dec 2026, about 12:40 (Laurie: "Yes, test voice")

- **Built into `Mic.java`** (not the `.proposed` file as written; changes below). F12 from the Mac listens for up to 30 s; sound is kept in memory only while the remote's mic button is held (up to 12 s); 0.8 s after it stops the clip goes once to the Mac; the Mac's line is drawn as **heard: "..."**. Other honest lines: "heard nothing", "could not reach", "could not hear", "sent nowhere (no Mac told)".
- **No address or phrase in the source.** The Mac tells the launcher over adb: `am broadcast -a tv.graphene.TELL --es hear "192.168.0.NN:8765|phrase"` (empty string forgets it). Only addresses starting 192.168. or 10. are accepted. The phrase for this run is in the session scratchpad, not in the project.
- **A plain socket, not Android's web client,** because Android refuses unencrypted web requests from an app unless the whole app opts in. The clip and phrase travel unencrypted on the home Wi-Fi, as the safety notes above already say.
- **No commands yet.** This build only shows the words. Opening tiles by voice is the next step, after the live numbers.
- **Test run helper:** `--ei ears N` makes it listen N more times in a row (3.5 s apart). In this test build the heard words are also written to the stick's own log (tag `graphene-mic`) so the Mac can count right and wrong; remove that line before children use it.
- **Verified:** Mac listener bound to its LAN address only (127.0.0.1 refused, wrong key 403, "Open YouTube." from a computer voice in 1.2 s first run). Virtual telly: F12, 12 s of the emulator's silent mic, clip sent, answer drawn (0.54 s). Stick: build installed (60,852 bytes), address told, the stick reaches the Mac's port (403 without the phrase).
- **Not yet done:** one real voice through the remote. Needs the launcher in front on the stick, then the Mac sends F12.
