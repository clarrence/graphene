#!/bin/zsh
# Write on a person's list from the Mac (specs/034). The telly has no keyboard yet.
#   tools/todo.sh Sam "feed the cat"     add one (four at most, 38 letters)
#   tools/todo.sh Sam -                  clear the ticked ones
#   tools/todo.sh Sam --                 clear the whole list
# It brings gra-phene to the front, so it is the same as pressing Home. DEV=emulator-5584 for the virtual telly.
DEV=${DEV:-192.168.0.182:5555}
[ $# -eq 2 ] || { sed -n 2,6p "$0"; exit 1; }
adb -s "$DEV" shell am start -n tv.graphene/.MainActivity --es todo "'$1|$2'" >/dev/null && echo "sent to $DEV: $1 | $2"
