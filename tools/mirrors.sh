#!/bin/zsh
# Open both mirror windows: the stick and the virtual telly. Starts the virtual telly first if it is not running.
# Safe to run twice: it skips whatever is already up. It only mirrors; it opens nothing on the stick.
SDK="$HOME/Library/Android/sdk"
adb connect 192.168.0.182:5555 >/dev/null 2>&1
if ! adb devices | grep -q "^emulator-5584"; then
  echo "starting the virtual telly (about a minute)"
  nohup "$SDK/emulator/emulator" -avd graphene -port 5584 -no-window -no-audio -no-boot-anim >/dev/null 2>&1 &
  adb -s emulator-5584 wait-for-device
  until [ "$(adb -s emulator-5584 shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 2; done
fi
pgrep -f "window-title the virtual telly" >/dev/null || nohup scrcpy -s emulator-5584 --no-audio --max-size 1280 --window-title "the virtual telly" >/dev/null 2>&1 &
if adb devices | grep -q "^192.168.0.182:5555.*device"; then
  pgrep -f "window-title the stick" >/dev/null || nohup scrcpy -s 192.168.0.182:5555 --no-audio --max-size 1280 --window-title "the stick" >/dev/null 2>&1 &
else
  echo "the stick did not answer; its mirror was not opened"
fi
echo "mirrors asked for"
