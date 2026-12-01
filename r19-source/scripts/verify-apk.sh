#!/usr/bin/env bash
set -euo pipefail
variant=${1:?Specify arm64 or universal}
case "$variant" in
 arm64) expected='arm64-v8a'; label=ARM64 ;;
 universal) expected='arm64-v8a armeabi-v7a x86 x86_64'; label=Universal ;;
 *) exit 2 ;;
esac
sdk=${ANDROID_SDK_ROOT:-${ANDROID_HOME:?Android SDK not configured}}
tools="$sdk/build-tools/36.0.0"
apk="app/build/outputs/apk/$variant/debug/app-$variant-debug.apk"
[[ -s "$apk" ]]
mkdir -p dist
"$tools/apksigner" verify --min-sdk-version 24 --verbose --print-certs "$apk" > "dist/SIGNING-$label.txt"
"$tools/zipalign" -c -v 4 "$apk" > "dist/ALIGNMENT-$label.txt"
"$tools/aapt" dump badging "$apk" > "dist/APK-BADGING-$label.txt"
report="dist/APK-BADGING-$label.txt"
grep -F "package: name='com.aistudio.tubedeck.kxmvd.preview218'" "$report"
grep -F "versionCode='127'" "$report"
grep -F "versionName='2.1.8-r18'" "$report"
grep -Fx "sdkVersion:'24'" "$report"
grep -Fx "targetSdkVersion:'36'" "$report"
actual=$(sed -n "s/^native-code: //p" "$report" | tr -d "'" | xargs -n1 | sort | xargs)
[[ "$actual" == "$expected" ]] || { echo "ABI mismatch: $actual (expected $expected)" >&2; exit 1; }
cp "$apk" "dist/MyTube-v2.1.8-R18-$label.apk"
(cd dist && sha256sum "MyTube-v2.1.8-R18-$label.apk" > "SHA256-$label.txt")
