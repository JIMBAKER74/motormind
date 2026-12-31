# ADR 0009 — A Kotlin Multiplatform sibling of the app, sharing its core

**Status:** accepted, 2026-12-13 (proposed 2026-11-15; the owner chose KMP for Android too)
**Relates to:** ADR 0002 (the model never does arithmetic), ADR 0005 (repository shape),
`docs/KMP.md` (the plan and its status)

## Context

The owner asked whether Motormind could use Kotlin Multiplatform so it can be tested on
an iOS device. Two facts shape the answer:

1. The Flutter app already builds for iOS, and its engine (LiteRT-LM through
   `flutter_edge_ai_litertlm`) supports iOS: Metal on a device, CPU in the simulator.
   What has kept it off an iPhone so far is a device with enough memory for Gemma 4 E2B
   (a 2.6 GB file) and the device build of the native library, not the framework.
2. KMP is still worth doing for its own reasons. Unlike older cross-platform frameworks it
   is native to at least one platform (Android), and Motormind's core is already separated
   from its UI (the two pure-Dart packages), which is exactly the part KMP shares best.
   On 2026-12-13 the owner chose it for the Android app as well: the Flutter app is to be
   replaced, not kept beside it.

## Options

- **A. A KMP sibling app** in `mobile/` (first `apps/motormind_kmp`): a shared Kotlin core (the finance
  math, then the model contracts and pipeline), an engine module per platform (LiteRT-LM's
  Kotlin library on Android, its C API through cinterop on iOS), and a Compose
  Multiplatform UI hosted by a small SwiftUI app on iOS. The Flutter app stays as it is until the sibling can do what it does.
- **B. KMP under the Flutter app**: the core in Kotlin, called from Dart through platform
  channels. It adds a channel to every calculation, duplicates the Dart packages it
  replaces, and changes nothing about how the app reaches iOS.
- **C. Replace the Flutter app with KMP now.** The Flutter app is the working demo; a
  rewrite would stop the dynamic-design work for weeks.

## Decision (proposed)

Option A, built in the order that proves the risky parts first: the shared core with its
tests on JVM, Android and the iOS simulator; the engine through cinterop in the
simulator; then the core contracts and pipeline; then the UI; then a device. The same
rules hold in Kotlin: numbers come from tools (ADR 0002), the core imports no UI and no
engine, and the two apps' finance math must agree to the cent (the Kotlin port carries
the Dart package's tests).

## Consequences

- Two implementations of the core exist while the sibling grows. Each port carries the
  Dart tests, so drift shows up as a failing test rather than as a different number.
- The iOS engine links the prebuilt LiteRT-LM library the Flutter app already caches;
  the device build (`ios_arm64`) must be fetched from the same release.
- Option B stays possible later: the KMP core can be exported as an iOS framework and an
  Android library if the Flutter app ever wants it.
