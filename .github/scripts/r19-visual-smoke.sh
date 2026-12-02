#!/usr/bin/env bash
set -euo pipefail
mkdir -p evidence
trap 'adb logcat -d -t 2000 > evidence/logcat.txt 2>&1 || true; adb shell dumpsys activity activities > evidence/activities.txt 2>&1 || true' EXIT
adb install apks/app-universal-debug.apk
test_apk="$(find tests -type f -name '*.apk' -print -quit)"
test -n "$test_apk"
adb install "$test_apk"
adb shell pm list instrumentation | tr -d '\r' | tee evidence/instrumentation.txt
runner="$(awk '/BlackoutInstrumentation/ {sub(/^instrumentation:/,"",$1); print $1; exit}' evidence/instrumentation.txt)"
test -n "$runner"
echo "Instrumentation: $runner"
adb shell am instrument -w -e phase visual "$runner" | tee evidence/visual-test.txt
adb pull /sdcard/Android/data/com.aistudio.tubedeck.kxmvd.preview218/files/r19-visual evidence/
grep -q VISUAL_SMOKE_PASSED evidence/visual-test.txt
test "$(find evidence/r19-visual -name '*.png' | wc -l)" -eq 48
adb pull /sdcard/Android/data/com.aistudio.tubedeck.kxmvd.preview218/files/r22-details evidence/
test "$(find evidence/r22-details -name '*.png' | wc -l)" -eq 68

adb shell am instrument -w -e phase watch-visual "$runner" | tee evidence/watch-visual-test.txt
grep -q WATCH_VISUAL_PASSED evidence/watch-visual-test.txt
adb pull /sdcard/Android/data/com.aistudio.tubedeck.kxmvd.preview218/files/r21-watch evidence/
test "$(find evidence/r21-watch -name '*.png' | wc -l)" -eq 34

python3 .github/scripts/r22-evidence-audit.py evidence
