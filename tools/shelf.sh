#!/usr/bin/env bash
# The game shelf: heavy apps live on the Shard, not on the stick. See specs/013-game-shelf.md.
#
#   tools/shelf.sh list                  what is on the shelf, what is on the stick, room left
#   tools/shelf.sh add <file.apk>        put one of your own installers on the shelf
#   tools/shelf.sh install <match>       stream it from the Shard onto the stick
#   tools/shelf.sh remove <match>        take it off the stick    (REFUSES: see "the save" below)
#
# The save. Android has a flag, `pm uninstall -k`, that is meant to keep an app's saved data when
# the app goes. It exists on this stick. Whether it really keeps the data on Fire OS has NOT been
# tested, and the stick will not let anything read a save to check. So `remove` refuses to run
# until `tools/shelf_probe.sh` has proved it with a throwaway app. Nobody is risking Dillian's
# Minecraft world on a flag nobody has watched work.
#
# This never downloads anything. It moves files Laurie already owns. (Law 3.)
set -euo pipefail

STICK="${STICK:-192.168.0.182:5555}"
SHARD="${SHARD:-shard.local}"
SHARD_KEY="${SHARD_KEY:-$HOME/.ssh/firestick_shard}"
SHARD_ALIAS="${SHARD_ALIAS:-192.168.0.85}"   # the host key was recorded under the Shard's old address
SHELF="${SHELF:-C:/shelf/apks}"              # on the Shard, deliberately outside Dropbox
PROOF="${PROOF:-$HOME/.graphene-shelf-save-proven}"
BUILD_TOOLS="${BUILD_TOOLS:-$HOME/Library/Android/sdk/build-tools/35.0.0}"

# Never take these off the stick: the launcher itself, and the apps the launcher is for.
KEEP="tv.graphene com.limelight com.stremio.one com.firestick.homeredirect"

REPO="$(cd "$(dirname "$0")/.." && pwd)"
say()  { printf '%s\n' "$*"; }
die()  { printf 'shelf: %s\n' "$*" >&2; exit 1; }

SSH_OPTS=(-i "$SHARD_KEY" -o ConnectTimeout=8 -o BatchMode=yes
          -o HostKeyAlias="$SHARD_ALIAS" -o StrictHostKeyChecking=yes)
# PowerShell is sent base64-encoded so no quoting has to survive two shells. (The hand-quoted
# version silently returned nothing, which made a working shelf look empty. Law 7: fail loudly.)
ps_run() {
    local b64; b64=$(printf '%s' "$1" | iconv -t UTF-16LE | base64 | tr -d '\n')
    ssh "${SSH_OPTS[@]}" "hello@$SHARD" "powershell -NoProfile -EncodedCommand $b64"
}
sh_scp() { scp "${SSH_OPTS[@]}" "$@"; }
dev()    { adb -s "$STICK" "$@"; }
quiet()  { grep -viE 'post-quantum|store now, decrypt|openssh\.com/pq|may be vulnerable|server may need' || true; }

wake_stick() { adb connect "$STICK" >/dev/null 2>&1 || true
               dev get-state >/dev/null 2>&1 || die "the stick did not answer at $STICK"; }
wake_shard() { local err
               err=$(ps_run '"ok"' 2>&1 >/dev/null) || die "the Shard did not answer at $SHARD.
  It may be asleep — its power button is the only way to wake it. ssh said:
$(printf '%s' "$err" | quiet | sed 's/^/      /')"; }

# Shelf files are named <package>_<versionCode>.apk, the way F-Droid names them, so the package
# is readable from the filename and no catalogue can drift out of step with the files.
pkg_of() { printf '%s' "${1##*/}" | sed 's/_[0-9][0-9]*\.apk$//'; }
valid()  { case "$1" in *[!A-Za-z0-9._]*|''|.*) return 1 ;; *) return 0 ;; esac; }

# One name per line, size on the next. Fails loudly: an unreachable Shard is not an empty shelf.
shelf_ls() {
    local out
    out=$(ps_run "if (Test-Path '$SHELF') { Get-ChildItem '$SHELF' -Filter *.apk |
                  ForEach-Object { '{0}|{1}' -f \$_.Name, \$_.Length } }" 2>/dev/null) \
        || die "could not read the shelf on the Shard. Is it awake?"
    printf '%s' "$out" | tr -d '\r' | grep . || true
}

pick() {
    local want="${1:-}" hits
    [ -n "$want" ] || die "say which one. Try: tools/shelf.sh list"
    hits=$(shelf_ls | cut -d'|' -f1 | grep -iF -- "$want" || true)
    [ -z "$hits" ] && die "nothing on the shelf matches '$want'. Try: tools/shelf.sh list"
    [ "$(printf '%s\n' "$hits" | wc -l | tr -d ' ')" -ne 1 ] \
        && die "'$want' matches more than one. Be more exact:"$'\n'"$(printf '%s\n' "$hits" | sed 's/^/      /')"
    printf '%s' "$hits"
}

size_of() { shelf_ls | awk -F'|' -v n="$1" '$1 == n { print $2 }'; }

# Free kilobytes on /data, parsed here rather than on the stick (its toybox may have no awk).
free_kb() {
    local line k
    line=$(dev shell 'df /data' 2>/dev/null | tr -d '\r' | tail -1)
    k=$(set -- $line; echo "${4:-}")
    case "$k" in ''|*[!0-9]*) die "could not read the free space on the stick (df said: $line)" ;; esac
    printf '%s' "$k"
}
room() { say "ON THE STICK: $(( $(free_kb) / 1024 )) MB free"; }

installed() { dev shell 'pm list packages -3' 2>/dev/null | tr -d '\r' | sed 's/^package://'; }

cmd_list() {
    wake_stick; wake_shard
    local on shelf; on=$(installed); shelf=$(shelf_ls)
    say "ON THE SHELF (the Shard, $SHELF)"
    if [ -z "$shelf" ]; then
        say "      (empty — put something on it with: tools/shelf.sh add <file.apk>)"
    else
        local name size p mark
        while IFS='|' read -r name size; do
            [ -n "$name" ] || continue
            p=$(pkg_of "$name"); mark="  "
            printf '%s\n' "$on" | grep -qxF "$p" && mark="on"
            printf '  %-2s %-46s %5s MB\n' "$mark" "$name" "$((size / 1048576))"
        done <<< "$shelf"
        say ""
        say "  'on' means it is installed on the stick right now."
    fi
    room
    # Packages the system still has a record of, with no app installed. That is what -k leaves
    # behind. It does NOT prove any saved data survived: nothing on this stick can read a save.
    local kept
    kept=$(comm -23 <(dev shell 'pm list packages -u -3' 2>/dev/null | tr -d '\r' | sed 's/^package://' | sort) \
                    <(printf '%s\n' "$on" | sort) || true)
    if [ -n "$kept" ]; then
        say ""
        say "PACKAGE RECORDS HELD for apps that are not installed:"
        printf '%s\n' "$kept" | sed 's/^/      /'
        say "  (that is the record, not proof the saved data survived — see specs/013 §6)"
    fi
}

cmd_add() {
    local f="${1:-}"
    [ -n "$f" ] || die "usage: tools/shelf.sh add <file.apk>"
    [ -f "$f" ] || die "no such file: $f"
    f=$(cd "$(dirname "$f")" && printf '%s/%s' "$(pwd)" "$(basename "$f")")
    case "$f" in *.apkm|*.xapk|*.apks) die "'$(basename "$f")' is a zip holding several files, not one app.
  Split bundles are not handled yet (specs/013 §6). Unzip it and install the parts with
  'adb install-multiple' for now." ;; esac
    local aapt="$BUILD_TOOLS/aapt2"
    [ -x "$aapt" ] || die "cannot read the app's name: no aapt2 at $aapt"
    local p v abi
    p=$("$aapt" dump packagename "$f" 2>/dev/null | tr -d '\r') || true
    [ -n "$p" ] || die "'$(basename "$f")' does not look like an Android app"
    valid "$p" || die "that app's name has characters this tool does not handle: $p"
    local badging; badging=$("$aapt" dump badging "$f" 2>/dev/null || true)
    v=$(printf '%s' "$badging" | sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" | head -1); : "${v:=0}"
    abi=$(printf '%s' "$badging" | sed -n "s/^native-code: //p" | head -1)
    # The stick is 32-bit (armeabi-v7a). An arm64-only app installs and then will not start.
    if [ -n "$abi" ] && ! printf '%s' "$abi" | grep -q "armeabi"; then
        say "WARNING: this app's code is for $abi."
        say "         The stick is 32-bit (armeabi-v7a) and will not run it. Adding it anyway."
    fi
    wake_shard
    ps_run "New-Item -ItemType Directory -Force -Path '$SHELF' | Out-Null" >/dev/null
    say "putting $p (version $v, $(( $(wc -c < "$f") / 1048576 )) MB) on the shelf…"
    sh_scp -- "$f" "hello@$SHARD:$SHELF/${p}_${v}.apk" 2>&1 | quiet
    say "done: ${p}_${v}.apk"
}

fifo_dir=""
cleanup() { [ -n "$fifo_dir" ] && rm -rf "$fifo_dir"; }
trap cleanup EXIT

cmd_install() {
    wake_stick; wake_shard
    local name size p
    name=$(pick "${1:-}"); size=$(size_of "$name"); p=$(pkg_of "$name")
    case "$size" in ''|*[!0-9]*) die "could not read the size of $name on the shelf" ;; esac
    say "$name — $((size / 1048576)) MB"
    # The installer stages the app on /data before it unpacks it, so the peak is more than the
    # file itself. How much more has NOT been measured on this stick; 2.2x plus 300 MB is a guess
    # with a margin, not a measurement. See specs/013 §6.
    local need=$(( size / 1024 * 22 / 10 + 307200 )) free; free=$(free_kb)
    if [ "$free" -lt "$need" ]; then
        die "probably not enough room: the stick has $((free / 1024)) MB free and this needs
  roughly $((need / 1024)) MB while it installs (the installer keeps a second copy).
  Free some up first, or try it anyway with: FORCE=1 tools/shelf.sh install $1"
    fi
    say "streaming it in from the Shard…"
    fifo_dir=$(mktemp -d /tmp/shelf.XXXXXX); local fifo="$fifo_dir/apk"; mkfifo "$fifo"
    local scp_rc=0
    ( sh_scp -O -- "hello@$SHARD:$SHELF/$name" "$fifo" >/dev/null 2>"$fifo_dir/err" ) & local scp_pid=$!
    local out; out=$(dev shell "pm install -r -S $size -" < "$fifo" 2>&1 | tr -d '\r') || true
    wait "$scp_pid" || scp_rc=$?
    if [ "$scp_rc" -ne 0 ]; then
        die "the Shard stopped sending partway through. Nothing was installed. It said:
$(quiet < "$fifo_dir/err" | sed 's/^/      /')"
    fi
    case "$out" in
        *Success*) say "installed. $p is on the stick."; room ;;
        *INSTALL_FAILED_UPDATE_INCOMPATIBLE*)
            die "refused: the stick is holding a record for $p from a copy signed with a different
  key. Put that original installer on the shelf instead. The other way out is to clear the
  record with 'adb -s $STICK shell pm uninstall $p', which DELETES any saved data for good." ;;
        *INSTALL_FAILED_VERSION_DOWNGRADE*)
            die "refused: the stick's held record is from a newer version than this installer." ;;
        *INSTALL_FAILED_NO_MATCHING_ABIS*)
            die "refused: this app has no 32-bit code, and the stick is 32-bit only." ;;
        *INSTALL_FAILED_INSUFFICIENT_STORAGE*)
            die "refused: the stick ran out of room partway through. Nothing was installed.
  Take something else off first." ;;
        *) die "install failed: ${out:-the stick said nothing}" ;;
    esac
}

cmd_remove() {
    [ -f "$PROOF" ] || die "refusing, on purpose.
  'remove' uses Android's -k flag, which is meant to keep an app's saved data. Nobody has
  watched that work on this stick, and the stick will not let anything read a save to check.
  Until it is proved, removing a game may quietly destroy a save.
  Prove it first:   tools/shelf_probe.sh
  That writes $PROOF when it passes, and this verb starts working."
    wake_stick; wake_shard
    local name p; name=$(pick "${1:-}"); p=$(pkg_of "$name")
    valid "$p" || die "that app's name has characters this tool does not handle: $p"
    case " $KEEP " in *" $p "*) die "$p is one of the apps the telly is for. Not removing it." ;; esac
    installed | grep -qxF "$p" || die "$p is not installed on the stick"
    say "About to take $p off the stick."
    say "Its installer stays on the shelf, so it can come back with: tools/shelf.sh install $name"
    printf 'Type yes to go ahead: '
    local answer; read -r answer
    [ "$answer" = yes ] || die "left alone."
    local out; out=$(dev shell "pm uninstall -k --user 0 $p" 2>&1 | tr -d '\r')
    case "$out" in
        *Success*) ;;
        *) die "could not remove it: $out" ;;
    esac
    # Say what is true, not what we hope. A held record is not a save.
    if dev shell 'pm list packages -u -3' 2>/dev/null | tr -d '\r' | grep -qxF "package:$p"; then
        say "gone. The stick is still holding a record for $p, which is what keeping data looks like."
    else
        say "gone — and the stick kept NO record of it, so its saved data is almost certainly gone too."
    fi
    room
}

case "${1:-}" in
    list)    cmd_list ;;
    add)     shift; cmd_add "$@" ;;
    install) shift; cmd_install "$@" ;;
    remove)  shift; cmd_remove "$@" ;;
    *) sed -n '2,15p' "$REPO/tools/shelf.sh" | sed 's/^# \{0,1\}//' ;;
esac
