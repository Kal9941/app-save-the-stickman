#!/usr/bin/env bash
# Keeps the app's Logcat (tag Forca) recording to logs-phone/phone.log, reconnecting when the phone drops.
# Usage: ANDROID_SERIAL=<serial or ip:5555> scripts/listen-phone.sh
set -u
serial="${ANDROID_SERIAL:?set ANDROID_SERIAL to the phone serial or ip:5555}"
adb="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}/platform-tools/adb"
root="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$root/logs-phone"
log="$root/logs-phone/phone.log"
while true; do
  case "$serial" in *:*) "$adb" connect "$serial" >/dev/null 2>&1 ;; esac
  echo "--- $(date '+%Y-%m-%d %H:%M:%S') listening on $serial" >> "$log"
  "$adb" -s "$serial" logcat -v time -s Forca:V AndroidRuntime:E >> "$log" 2>&1
  sleep 5
done
