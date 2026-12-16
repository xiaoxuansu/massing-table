# Massing Table

Entry for the [Pico Space Program: Build with AI](https://pico-space-program.devpost.com/) hackathon,
Android / Kotlin track (PICO Spatial SDK, emulator-only).

A tabletop massing-negotiation tool for architects: a fictional site sits on the coffee table,
you push building volumes up and out, and the trade-offs between floor area, setbacks and height
show up on the geometry itself. Violations turn red; two scheme slots sit side by side with their
metrics attached to the buildings, not to a spreadsheet.

Status and history live in `docs/STATUS.md`.

## Stack

- PICO Spatial SDK 6.3.4, `volumetric` template, Kotlin + Compose + Spatial ECS
- Built with Claude Code; independent review passes by Codex
- Emulator: PICO Emulator 6.3.1 (see the toolchain notes in the sibling repo `pico-space-program`)

## Build

```bash
export JAVA_HOME=~/.pico/primer-cli/jdk/jdk-21.0.13.1+2/Contents/Home
export ANDROID_HOME=~/Library/Android/sdk ANDROID_SDK_ROOT=~/Library/Android/sdk PICO_HOME=~/Library/PICO/sdk
./gradlew assembleDebug
pico-cli app install -d emulator-5554 app/build/outputs/apk/debug/app-debug.apk
pico-cli app launch -d emulator-5554 com.xiaoxuansu.massingtable
```
