# Motormind on Kotlin Multiplatform — plan and status

The decision and its alternatives are ADR 0009. This file is the working plan: what is
built, how to run it, and what comes next. Exploratory and demo-only, like the rest of
the repo.

## Why, in one paragraph

The Flutter app already builds for iOS; what has kept it off an iPhone is a device with
enough memory for the model. KMP is about sharing Kotlin between Android and iOS the way
the owner's Texting with Santa does, with Motormind's core (finance math, the model's
contracts) shared and each platform's engine and UI native. The sibling lives in
`apps/motormind_kmp` and leaves the Flutter app untouched.

## Layout

| Module | Targets | What it holds |
|---|---|---|
| `core` | JVM, Android, iosArm64, iosSimulatorArm64 | The finance math, ported from `vehicle_finance` with its tests. Next: the `advisor_core` contracts (registry, present, guards, context record, pipeline) |
| `engine` | iosArm64, iosSimulatorArm64 (Android next) | `LlmEngine`: one conversation with the on-device model. iOS: LiteRT-LM's C API through cinterop, linked against the same prebuilt v0.17.1 library the Flutter app caches |
| `shared-ui` (next) | Android, iOS | Compose Multiplatform screens |
| `iosApp` (next) | iOS | A SwiftUI host, generated with xcodegen as in Texting with Santa |
| `androidApp` (next) | Android | The Android host |

Toolchain: Kotlin 2.3.21, AGP 9.4.1, Gradle 9.8.1, JDK 21, matching Texting with Santa.

## Run it

```bash
cd apps/motormind_kmp
./gradlew :core:jvmTest :core:testAndroidHostTest :core:iosSimulatorArm64Test
./gradlew :engine:iosSimulatorArm64Test
```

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
| 4. Engine on Android (`litertlm-android`) | not started | |
| 5. UI: conversation, cards, choice, filters (Compose Multiplatform) | not started | |
| 6. iOS host app, model download, the library embedded and signed | not started | |
| 7. On an iPhone | blocked on a device | Gemma 4 E2B needs a phone with about 6 GB or more; the 8th-gen iPad (3 GB) will not hold it |

## Things learned

- Kotlin rounds halves to even and Dart rounds them away from zero; the port has its own
  helper so both apps produce the same cents (`core/.../Money.kt`, `MoneyTest`).
- The full `engine.h` in `packages/flutter_edge_ai_litertlm/native` is older than the
  library it ships with (`conversation_config_create` lost its arguments in v0.14), so the
  Kotlin side declares the functions it calls in its own small header, from the library's
  generated Dart bindings.
- Opaque C structs reach Kotlin under `cnames.structs`, not under the interop package.
- The simulator reads host paths, so the test can load the model from the Mac's disk; a
  device build must embed the library and download the model.
