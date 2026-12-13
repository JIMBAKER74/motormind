# Motormind on Kotlin Multiplatform — plan and status

The decision and its alternatives are ADR 0009. This file is the working plan: what is
built, how to run it, and what comes next. Exploratory and demo-only, like the rest of
the repo.

## Why, in one paragraph

The Flutter app already builds for iOS; what has kept it off an iPhone is a device with
enough memory for the model. KMP is about sharing Kotlin between Android and iOS while
staying native to Android, with Motormind's core (finance math, the model's contracts)
shared and each platform's engine and UI native. The sibling lives in
`mobile/` and leaves the Flutter app untouched.

## Layout

| Module | Targets | What it holds |
|---|---|---|
| `core` | JVM, Android, iosArm64, iosSimulatorArm64 | The finance math, ported from `vehicle_finance` with its tests. Next: the `advisor_core` contracts (registry, present, guards, context record, pipeline) |
| `engine` | Android, iosArm64, iosSimulatorArm64 | `LlmEngine`: one conversation with the on-device model; `send` returns the reply's plain text. iOS: LiteRT-LM's C API through cinterop, linked against the same prebuilt v0.17.1 library the Flutter app caches. Android: Google's `com.google.ai.edge.litertlm:litertlm-android` 0.17.1, the same release as an AAR with a Kotlin API |
| `shared` | Android, iOS | Compose Multiplatform screens: an Android library for `androidApp`, and the static framework `Shared` for iOS |
| `iosApp` | iOS | A SwiftUI host generated with xcodegen (`project.yml`); embeds and signs the LiteRT-LM libraries |
| `androidApp` | Android (minSdk 26, arm64-v8a and x86_64) | One Activity hosting `MotormindScreen`, package `com.sirisdevelopment.motormind.kmp` |

Toolchain: Kotlin 2.3.21, AGP 9.4.1, Gradle 9.8.1, JDK 21, Compose Multiplatform 1.12.1,
litertlm-android 0.17.1, activity-compose 1.13.0. Android modules compile against SDK 37.

## Run it

```bash
cd mobile
./gradlew :core:jvmTest :core:testAndroidHostTest :core:iosSimulatorArm64Test
./gradlew :engine:iosSimulatorArm64Test :engine:testAndroidHostTest
./gradlew :androidApp:assembleDebug
cd iosApp && xcodegen generate   # then open iosApp.xcodeproj, or build with xcodebuild:
xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'generic/platform=iOS Simulator' -derivedDataPath build/dd build
```

In the simulator, launch with `SIMCTL_CHILD_MOTORMIND_MODEL=<path to the .litertlm> xcrun
simctl launch <device> com.sirisdevelopment.motormind.kmp`; on a device the app reads
`gemma-4-E2B-it.litertlm` from its Documents folder.

### Android

The app reads `gemma-4-E2B-it.litertlm` from its external files folder,
`/sdcard/Android/data/com.sirisdevelopment.motormind.kmp/files/`. Install first (the
folder belongs to the installed package), then push the model straight into it; there is
no in-app download yet.

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
D=emulator-5556   # or a device's serial from `adb devices`
P=com.sirisdevelopment.motormind.kmp
cd mobile && ./gradlew :androidApp:assembleDebug
adb -s $D install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s $D shell mkdir -p /sdcard/Android/data/$P/files
adb -s $D push ~/models/motormind/gemma-4-E2B-it.litertlm /sdcard/Android/data/$P/files/
adb -s $D shell am start -n $P/.MainActivity
```

The project's emulator is the `motormind_pixel8` AVD (API 37, arm64, 6 GB), started
headless on port 5556:

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$HOME/Library/Android/sdk/emulator:$PATH"
rm -f ~/.android/avd/motormind_pixel8.avd/*.lock
nohup emulator -avd motormind_pixel8 -port 5556 -no-window -no-audio -no-snapshot-load \
  -memory 6144 -cores 4 -gpu swiftshader_indirect -no-boot-anim > /tmp/emu5556.out 2>&1 &
adb -s emulator-5556 shell getprop sys.boot_completed   # 1 when booted
```

Its data partition is temporary, so the app and the model are gone after each boot:
install and push again. Read the screen with `adb -s emulator-5556 shell uiautomator dump`
and `adb -s emulator-5556 exec-out cat /sdcard/window_dump.xml`; stop it with
`adb -s emulator-5556 emu kill`.

### Tests

The engine test loads `~/models/motormind/gemma-4-E2B-it.litertlm` (override with
`-Pmotormind.model=<path>`); without a model file it prints that it skipped. The native
library comes from `~/Library/Caches/flutter_gemma/native/ios_sim_arm64`, which the
Flutter app's build fills; override with `-Plitertlm.iosSimulatorArm64.dir=<dir>`.

## Status

| Step | State | Evidence |
|---|---|---|
| 1. Shared core: finance math | done | 55 tests pass on JVM, Android host and the iOS simulator (2026-11-15) |
| 2. Engine on iOS through cinterop | done in the simulator | Gemma 4 E2B loaded in 3.7 s and replied in 0.7 s from Kotlin/Native, CPU, on the Mac's simulator (2026-11-15) |
| 3. Core contracts and pipeline (`advisor_core`, ~5,200 lines, ~3,200 of tests) | not started | |
| 4. Engine on Android (`litertlm-android`) | done in the emulator | `androidApp` on the motormind_pixel8 emulator (API 37, arm64, CPU): Gemma 4 E2B loaded in 3.2 s (3.5 s on a relaunch) and answered the default question in 1.5 s (1.4 s) in the persona's two sentences, no price; read back with uiautomator and a screenshot (2026-12-13). Not yet on a phone |
| 5. UI: conversation, cards, choice, filters (Compose Multiplatform) | first screen, on iOS and Android | One question, the model's reply, and a payment card computed by the shared core ($516.66, the same as the Dart package); in the iPhone 17 Pro simulator Gemma loaded in 3.6 s cold, 0.3 s warm, and replied in 0.8 s (2026-11-15) |
| 6. iOS host app, model download, the library embedded and signed | host and embedding done; no model download yet | The build copies libLiteRtLm and its companions into Frameworks and signs them; the device library (`ios_arm64`) still has to be fetched |
| 7. On an iPhone | blocked on a device | Gemma 4 E2B needs a phone with about 6 GB or more; the 8th-gen iPad (3 GB) will not hold it |

## Things learned

- Kotlin rounds halves to even and Dart rounds them away from zero; the port has its own
  helper so both apps produce the same cents (`core/.../Money.kt`, `MoneyTest`).
- The full `engine.h` in `packages/flutter_edge_ai_litertlm/native` is older than the
  library it ships with (`conversation_config_create` lost its arguments in v0.14), so the
  Kotlin side declares the functions it calls in its own small header, from the library's
  generated Dart bindings.
- Opaque C structs reach Kotlin under `cnames.structs`, not under the interop package.
- The system instruction is passed as plain text, as the Flutter app does; wrapped in a
  JSON message it was ignored and the model answered without its persona.
- The simulator reads host paths, so the test can load the model from the Mac's disk; a
  device build must embed the library and download the model.
- litertlm-android 0.17.1 is a different API from the C one: `Engine(EngineConfig(...))`
  then `initialize()`, `createConversation(ConversationConfig(systemInstruction =
  Contents.of(text)))`, and `sendMessage(text)` returns a typed `Message`, not JSON. Read
  from the AAR's classes with `javap` (the AAR is in the Gradle cache under
  `modules-2/files-2.1/com.google.ai.edge.litertlm`). The library sends the instruction as
  the conversation's first system message; the persona held on Android.
- The AAR is compiled with Kotlin 2.4 (metadata 2.4.0) and pulls kotlin-stdlib 2.4.0 into
  the Android build; Kotlin 2.3.21 reads metadata one version ahead, so it compiles. A
  later litertlm-android built with Kotlin 2.5 would need the Kotlin plugin raised first.
- litertlm-android ships native code for arm64-v8a and x86_64 only (about 22 MB and 26 MB
  of `liblitertlm_jni.so`), so `androidApp` filters to those ABIs; 32-bit devices are
  not built.
- `adb push` writes into an installed app's `Android/data/<package>/files` folder, so
  the 2.6 GB model takes one copy (8 s to the emulator) instead of a push to
  `/data/local/tmp` and a second copy through `run-as`.
- A `generic/platform=iOS Simulator` build asks for x86_64 too, which the Kotlin target
  and the arm64-only simulator library do not have; `project.yml` excludes x86_64 for the
  simulator SDK.
