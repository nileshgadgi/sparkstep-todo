#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK_DIR="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
EMULATOR="$SDK_DIR/emulator/emulator"
ADB="$SDK_DIR/platform-tools/adb"
AVD_NAME="Medium_Phone_API_36.1"
RELEASE_APK="$SCRIPT_DIR/app/build/outputs/apk/release/app-release.apk"

if [ ! -f "$RELEASE_APK" ]; then
  echo "Building signed release APK..."
  (cd "$SCRIPT_DIR" && ./gradlew assembleRelease)
fi

if ! "$ADB" devices | grep -q "emulator-"; then
  echo "Starting Android 16 emulator ($AVD_NAME)..."
  "$EMULATOR" -avd "$AVD_NAME" -no-audio >/tmp/sparkstep-emulator.log 2>&1 &
fi

echo "Waiting for emulator to boot..."
"$ADB" wait-for-device
until [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  sleep 2
done

echo "Installing signed release build ($RELEASE_APK)..."
"$ADB" install -r "$RELEASE_APK"
"$ADB" shell am start -n com.nileshgadgi.sparkstep/.MainActivity
echo "SparkStep is open on $AVD_NAME!"

