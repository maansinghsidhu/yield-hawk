#!/usr/bin/env bash
set -euo pipefail

export PATH="$HOME/.maestro/bin:$PATH"
mkdir -p maestro-artifacts/raw

if ! command -v maestro >/dev/null 2>&1; then
  curl -Ls "https://get.maestro.mobile.dev" | bash
fi

APP_ID="com.northfield.yieldhawk"
APK=$(find app/build/outputs/apk/debug -name "*.apk" | head -n 1)
adb install -r "$APK"

adb shell settings put secure show_first_crash_dialog 0 || true
adb shell settings put global anr_show_background 0 || true
adb shell am start -W -n "$APP_ID/.MainActivity" || true
sleep 4
adb shell uiautomator dump /sdcard/uidump.xml >/dev/null 2>&1 || true
if adb shell cat /sdcard/uidump.xml 2>/dev/null | grep -qi "isn't responding"; then
  COORDS=$(adb shell cat /sdcard/uidump.xml | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"text=\"Close app\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", xml)
if m:
    x1, y1, x2, y2 = map(int, m.groups())
    print(f"{(x1+x2)//2} {(y1+y2)//2}")
' || true)
  if [ -n "$COORDS" ]; then
    adb shell input tap $COORDS
    sleep 2
  fi
fi

adb logcat -c
MAESTRO_EXIT=0
maestro test .maestro/ \
  --format junit \
  --output maestro-artifacts/maestro-report.xml \
  --test-output-dir maestro-artifacts/raw || MAESTRO_EXIT=$?

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb logcat -d > maestro-artifacts/logcat.txt || true

CRASH_HITS=$(grep -E "FATAL EXCEPTION|Process: $APP_ID|ANR in $APP_ID" maestro-artifacts/logcat.txt || true)
if echo "$CRASH_HITS" | grep -q "$APP_ID"; then
  echo "::error::Logcat 0-crash assertion FAILED for $APP_ID!"
  grep -A 25 -E "FATAL EXCEPTION|ANR in $APP_ID" maestro-artifacts/logcat.txt | head -n 80
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for $APP_ID."
exit "$MAESTRO_EXIT"
