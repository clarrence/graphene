#!/usr/bin/env bash
# undo for the run at 20261217_170159
adb -s 192.168.0.182:5555 shell pm enable com.amazon.spotify.mediabrowserservice
adb -s 192.168.0.182:5555 shell pm enable com.amazon.firetv.androidskillconnectioncapability
adb -s 192.168.0.182:5555 shell pm enable com.amazon.tv.legalresources
adb -s 192.168.0.182:5555 shell pm enable com.amazon.tv.livetv
adb -s 192.168.0.182:5555 shell pm enable com.amazon.franktvinput
adb -s 192.168.0.182:5555 shell pm enable com.amazon.tv.matter
adb -s 192.168.0.182:5555 shell pm enable com.amazon.tv.mattercohost
adb -s 192.168.0.182:5555 shell pm enable --user 10 com.amazon.tv.devicecontrol
