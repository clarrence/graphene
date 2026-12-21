#!/usr/bin/env bash
# Hardcore BozosCorp debloat for the stick. Written 3 Dec 2026. NOT YET RUN.
#
#   bash hardcore_debloat.sh            dry run: checks every name on the stick, changes nothing
#   APPLY=1 bash hardcore_debloat.sh    switches them off (only with Laurie's yes)
#   bash undo_<time>.sh                 written by an APPLY run: switches back on exactly what it switched off
#
# Reversible only: pm disable-user --user 0. Never uninstall. Never root.
# Before any APPLY run: a fresh copy of the stick exists in
#   /Volumes/OWC-SSD/claude dumping/stick-copy-2026-12-03-before-debloat/  (state/packages_*.txt is the "before")
#
# Confidence on what each one does: H = read in our own decompiled notes or the stick's log,
# M = clear from the name and its neighbours, L = guess. Every L is in tier 3, which is off unless TIER=3.
set -u
DEV="${DEV:-192.168.0.182:5555}"
TIER="${TIER:-2}"
a(){ adb -s "$DEV" "$@" </dev/null; }

# Never switched off, whatever a list below says. The law, the kids' lock, the remote, and the three apps.
NEVER=" com.amazon.tv.launcher com.amazon.firehomestarter com.amazon.tv.parentalcontrols
 com.amazon.dcp com.amazon.identity.auth.device.authorization
 com.amazon.tv.ime com.amazon.tv.settings.v2 com.amazon.tv.settings.core com.amazon.tv.quicksettings.ui
 com.amazon.device.bluetoothpa com.amazon.device.blepa com.amazon.autopairservice com.amazon.fireinputdevices
 com.amazon.device.bluetoothkeymaplib com.amazon.accessoryconfigservice com.amazon.tv.keypolicymanager
 com.amazon.webview.chromium com.android.systemui com.android.bluetooth com.android.packageinstaller
 com.android.permissioncontroller com.android.providers.settings com.android.shell com.mediatek.tvinput
 com.amazon.kindleautomatictimezone com.amazon.tiramisubootsupport com.amazon.tv.routing com.amazon.tv.intentsupport
 com.stremio.one com.limelight app.smarttube.fdroid tv.graphene "
NEVER=" $(echo $NEVER) "   # one space between names: the checks below need it (a checker caught the newlines)

# Tier 1: ads, tracking, telemetry. Nothing you use should notice.
T1=(
  com.fireos.usagestats.proxy            # M: sends app-usage statistics out
  com.fireos.arcus.proxy                 # M: Arcus = remote config; arcus-uswest is already DNS-blocked
  com.amazon.ftvads.deeplinking          # M: ads. May refuse as protected (the protected set is not mapped)
  com.amazon.adep                        # H: refused am kill as "protected package" on 3 Dec (measured). Expect a refusal
  com.amazon.device.crashmanager         # M: telemetry, from the name. May refuse as protected
  com.amazon.device.logmanager           # M: telemetry, from the name. May refuse as protected
  com.amazon.device.metrics              # M: telemetry, from the name. May refuse as protected
  com.amazon.ale                         # M: the old guardian.sh kept it on for the voice quest (now history)
  com.amazon.spotify.mediabrowserservice # M: Spotify shelf for the stock home
  com.amazon.firetv.androidskillconnectioncapability  # M: Alexa skills link
  com.amazon.tv.legalresources           # M: legal pages
)
# Tier 2: whole features you said are out of scope (voice, casting, smart home, live TV, purchases).
T2=(
  com.amazon.vizzini                     # M: Alexa/voice (search key goes to it); 28 MB always running, measured 3 Dec. Voice stops.
  com.amazon.alexa.datastore.app         # M: Alexa. Kept on by the old guardian.sh for the voice quest. Switched off 25 Nov, came back 1 Dec by itself
  com.amazon.alexadirectivebrokerservice # M: Alexa. Same history: came back by itself on 1 Dec
  com.amazon.alexamediaplayer.runtime.ftv  # M: Alexa media player
  com.amazon.whad                        # M: whole-home audio, 13 MB always running
  com.amazon.whasettings                 # M: its settings
  com.amazon.tv.matter                   # M: smart-home (Matter)
  com.amazon.tv.mattercohost             # M: smart-home (Matter)
  com.amazon.whisperjoin.middleware.v2.np  # M: sets up other BozosCorp gadgets on your Wi-Fi
  com.amazon.cast.sink                   # M: receive casts. Casting from phones stops
  com.amazon.awvflingreceiver            # M: "fling" from BozosCorp phone apps
  com.amazon.dialservice                 # M: DIAL, how phone apps find the telly. Casting stops
  com.amazon.tv.livetv                   # H: the Live tab and guide (54 MB cached, measured 3 Dec). No tuner here
  com.amazon.franktvinput                # M: channels for the Live tab
  com.amazon.iap.core                    # M: in-app purchases for BozosCorp store apps
  com.amazon.device.sync                 # M: syncs reading/watch positions to the cloud
  com.amazon.ods.kindleconnect           # L/M: remote help screen
  com.ivona.orchestrator                 # M: speech voice for the screen reader
  com.ivona.tts.oem                      # M: speech voice
  com.svox.pico                          # M: older speech voice
  com.android.printservice.recommendation com.android.bookmarkprovider com.android.providers.partnerbookmarks
  com.android.calllogbackup com.android.smspush com.android.mms.service com.android.protips
  com.android.dreams.basic com.android.traceur com.android.bluetoothmidiservice com.android.wallpaperbackup
)
# Tier 3: probably fine, but we do not know what they do. Only with TIER=3, one at a time, watching the telly.
T3=(
  com.amazon.tcomm com.amazon.tcomm.client   # L: BozosCorp's always-on cloud link (17 MB). May stop OTA, sign-in or the PIN
  com.amazon.imp                         # L: 13 MB always running, purpose unknown
  com.amazon.device.messaging            # L: push messages to apps. Some apps may stop getting updates
  com.amazon.whisperlink.core.android    # H: refused am kill as "protected package" on 3 Dec. Phone remote app stops
  com.amazon.providers.contentsupport    # L: may blank the stock home's rows (only seen after 3 Home presses)
  com.amazon.securitysyncclient          # L: unknown
  com.amazon.alta.h2clientservice        # L: unknown
  com.amazon.ace.sensorsd.service        # L: unknown
)
# Deliberately left out: OTA (com.amazon.device.software.ota*). Stopping updates is a firmware change:
# the law wants a written undo and Laurie's own yes, asked on its own.

LIST=("${T1[@]}" "${T2[@]}")
[ "$TIER" = 3 ] && LIST+=("${T3[@]}")
[ "$TIER" = 1 ] && LIST=("${T1[@]}")

a get-state >/dev/null 2>&1 || { echo "stick not reachable at $DEV"; exit 1; }
ENABLED=" $(a shell pm list packages -e | cut -d: -f2 | tr -d '\r' | tr '\n' ' ') "
STAMP=$(date +%Y%m%d_%H%M%S); UNDO="undo_$STAMP.sh"; LOG="debloat_$STAMP.log"
[ "${APPLY:-0}" = 1 ] && { echo "#!/usr/bin/env bash" > "$UNDO"; echo "# undo for the run at $STAMP" >> "$UNDO"; }
off=0; skip=0; refused=0
for p in "${LIST[@]}"; do
  case "$NEVER" in *" $p "*) echo "NEVER   $p (on the never list: not touched)"; skip=$((skip+1)); continue;; esac
  case "$ENABLED" in *" $p "*) ;; *) echo "skip    $p (not installed, or already off)"; skip=$((skip+1)); continue;; esac
  if [ "${APPLY:-0}" != 1 ]; then echo "would   pm disable-user --user 0 $p"; off=$((off+1)); continue; fi
  out=$(a shell pm disable-user --user 0 "$p" 2>&1 | tr -d '\r')
  echo "$p: $out" >> "$LOG"
  case "$out" in
    *"disabled-user"*) echo "off     $p"; echo "adb -s $DEV shell pm enable $p" >> "$UNDO"; off=$((off+1));;
    *) echo "REFUSED $p: $out"; refused=$((refused+1));;
  esac
done
echo
if [ "${APPLY:-0}" = 1 ]; then echo "switched off $off, refused $refused, skipped $skip. Undo: bash $UNDO"
else echo "DRY RUN: would switch off $off, skipped $skip (tier $TIER). Nothing changed."; fi
