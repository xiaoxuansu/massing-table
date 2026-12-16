#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-$HOME/.pico/primer-cli/jdk/jdk-21.0.13.1+2/Contents/Home}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PICO_HOME="${PICO_HOME:-$HOME/Library/PICO/sdk}"
DEVICE="${DEVICE:-emulator-5554}"
PKG=com.xiaoxuansu.massingtable
./gradlew assembleDebug -q
pico-cli app install -d "$DEVICE" app/build/outputs/apk/debug/app-debug.apk
pico-cli app launch -d "$DEVICE" "$PKG"
sleep 6
mkdir -p evidence
pico-cli capture screenshot -d "$DEVICE" --spatial --size 1920x1080 -o "evidence/$(date +%Y%m%d-%H%M%S).png"
