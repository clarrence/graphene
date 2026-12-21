#!/bin/bash
# Starts the word engine on this Mac, for the launcher's voice orders (specs/048). Home network only. Ctrl-C stops it.
# Usage: tools/hear_up.sh            run the engine
#        tools/hear_up.sh tell       give the stick this Mac's address and the key (the key is never printed)
# The key is kept outside the project, in a file only this user can read.
F="$HOME/Library/Application Support/gra-phene/hearkey"; PORT=8765; STICK="${STICK:-192.168.0.182:5555}"
IP=$(route -n get default 2>/dev/null | awk '/interface:/{print $2}' | xargs ipconfig getifaddr)
[ -n "$IP" ] || { echo "this Mac has no home network address"; exit 1; }
[ -s "$F" ] || { mkdir -p -m 700 "$(dirname "$F")"; (umask 077; openssl rand -hex 16 > "$F"); }
if [ "$1" = tell ]; then
  adb -s "$STICK" shell "am broadcast -a tv.graphene.TELL --es hear '$IP:$PORT|$(cat "$F")'" >/dev/null && echo "told the stick: $IP:$PORT"; exit
fi
export HEAR_KEY="$(cat "$F")"
export HEAR_PROMPT="Open YouTube. Watch Paddington. Play Jake Thackray on YouTube. Show me tomorrow's sunset. Films and TV. Open NTS. Bandcamp. Óró. Dillian, Leilani, Sam, Uncle Lol. Do a backflip. Good night. How many sleeps till Christmas?"
echo "word engine at $IP:$PORT"
exec python3 "$(dirname "$0")/../specs/030-voice-to-words/hear_server.py" "$IP" "$PORT"
