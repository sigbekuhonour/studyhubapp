---
name: verify-studyhub
description: "Verify StudyHub's real user-facing behavior on Android (primary, via android CLI + adb on Pixel_10_Pro emulator) and iOS (secondary, via xcodebuild + simctl on iPhone 17 Simulator). Use after UI, navigation, ViewModel, or Room DB changes to launch the app, drive mapped features from the user's POV, and capture surviving proof artifacts."
---

# Verify StudyHub

This skill drives the real StudyHub mobile app the way a user does and captures proof artifacts (UI hierarchy dumps, screenshots, and persistence checks).

- **Primary surface:** Android Jetpack Compose app (`:androidApp`, package `com.honoursigbeku.studyhubapp`, activity `.MainActivity`) on Android Emulator (`Pixel_10_Pro`), driven with `android` CLI + `adb` via [`scripts/verify-studyhub.sh`](./scripts/verify-studyhub.sh).
- **Secondary surface:** iOS SwiftUI app (`iosApp/StudyHub.xcodeproj`, bundle ID `com.honoursigbeku.studyhubapp`) on iOS Simulator (`iPhone 17`), built with `xcodebuild` and verified via `xcrun simctl`.
- **Isolation:** An emulator holds one instance of `com.honoursigbeku.studyhubapp`. Do not double-drive the same device concurrently. `verify-studyhub.sh` uses a lockfile (`/tmp/studyhub-verify.lock`) and refuses to start a second run on an already-locked device. Fresh-install journeys reset the local Room DB (`studyhub_local.db`) via `adb shell pm clear com.honoursigbeku.studyhubapp`.
- **JDK requirement:** Gradle `8.13` requires JDK 21 (`/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`). The helper script sets `JAVA_HOME` automatically.

## Launch

Start a clean verification run from the repository root:

```bash
RUN_ID="run-$(date +%Y%m%d-%H%M%S)"
.agents/skills/verify-studyhub/scripts/verify-studyhub.sh launch --run-id "$RUN_ID" --fresh
```

What `launch` does:
1. Acquires `/tmp/studyhub-verify.lock` and records whether this run booted the AVD (`Pixel_10_Pro`) in `/tmp/studyhub-verify-state/$RUN_ID.env`.
2. Builds `:androidApp:assembleDebug` with JDK 21 (skip with `--skip-build` if the APK is already current).
3. Boots `Pixel_10_Pro` via `android emulator start Pixel_10_Pro` if no emulator is running, and waits for `sys.boot_completed=1`.
4. Installs `androidApp/build/outputs/apk/debug/androidApp-debug.apk` with `android install`.
5. With `--fresh`, runs `pm clear com.honoursigbeku.studyhubapp` so `studyhub_local.db` starts empty and triggers Onboarding.
6. Launches `com.honoursigbeku.studyhubapp/.MainActivity` and polls `android layout` until the UI settles on Onboarding (`A quiet desk for deep study.`) or Workspace (`Workspace`).

Readiness means usable UI is rendered in `android layout`, not just that the process started.

## Doctor

Run this read-only check before driving any feature (and whenever anything looks off):

```bash
.agents/skills/verify-studyhub/scripts/verify-studyhub.sh doctor --run-id "$RUN_ID"
```

`doctor` verifies without mutating state:
- `android` CLI and SDK `adb` (`$(android info sdk)/platform-tools/adb`) are reachable.
- JDK 21 exists at `/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`.
- Target emulator serial is online (`device` state).
- `com.honoursigbeku.studyhubapp` is installed (prints `versionName` and `versionCode`).
- `com.honoursigbeku.studyhubapp/.MainActivity` is the resumed foreground activity.
- `android layout` returns a non-empty JSON tree.

If any check fails, stop and fix the environment before driving features.

## Drive

Read [`features/README.md`](./features/README.md) first, then follow the recipe for the changed feature(s):
- [`features/onboarding.md`](./features/onboarding.md)
- [`features/folders.md`](./features/folders.md)
- [`features/notes.md`](./features/notes.md)
- [`features/flashcards.md`](./features/flashcards.md)

Use `verify-studyhub.sh` subcommands rather than hardcoded pixel coordinates:
- `layout <out.json>` — captures the live accessibility/UI tree via `android layout --pretty`.
- `tap-text "<exact text>"` — finds the element with matching `text` in `android layout` and taps its center via `adb shell input tap`.
- `tap-desc "<contentDesc>"` — finds the element with matching `contentDesc` and taps its center.
- `type "<text>"` — enters text into the currently focused field (encodes spaces as `%s`).
- `back` — sends `KEYCODE_BACK`.
- `restart` — force-stops and relaunches `MainActivity` without clearing data (proves Room DB persistence across cold restarts).
- `screenshot <out.png>` — captures the device screen via `android screen capture`.
- `db-check` — inspects `databases/studyhub_local.db` existence and size inside the app sandbox via `run-as com.honoursigbeku.studyhubapp`.

## Evidence

All proof artifacts are written under `/tmp/studyhub-verify-evidence/<run-id>/<feature-id>/` and **survive cleanup**.

Proof standards:
- Exercise the real user path through UI taps and text entry (never internal setters or test-only hooks).
- Capture both the action state and the resulting state (before/after layout JSON + PNG screenshot).
- Verify persistence for every mutation: cold-restart the app (`restart`) and reopen the mutated folder/note/flashcard, plus confirm `studyhub_local.db` via `db-check`.
- Visually inspect every captured PNG before claiming a feature passed.
- Report any skipped or unreachable entry point explicitly with the attempted command and unmet precondition.

## Cleanup

Always run cleanup at the end of a run (and after failed attempts):

```bash
.agents/skills/verify-studyhub/scripts/verify-studyhub.sh cleanup --run-id "$RUN_ID"
```

What `cleanup` does:
- Releases `/tmp/studyhub-verify.lock` if owned by `$RUN_ID`.
- Force-stops `com.honoursigbeku.studyhubapp`.
- Stops `Pixel_10_Pro` via `android emulator stop Pixel_10_Pro` **only** if this `$RUN_ID` started it (never kills arbitrary processes by name).
- Removes `/tmp/studyhub-verify-state/$RUN_ID.env`.
- **Never deletes** `/tmp/studyhub-verify-evidence/$RUN_ID/`.

## Helpers

- [`scripts/verify-studyhub.sh`](./scripts/verify-studyhub.sh) — executable verification harness. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh --help` for all subcommands and flags.

## Secondary Surface (iOS Simulator)

When verifying iOS SwiftUI changes, use the `ios-smoke` subcommand to build `StudyHub.xcodeproj`, boot `iPhone 17`, install, launch, capture a screenshot to `/tmp/studyhub-verify-evidence/<run-id>/ios/`, and shut down the simulator if this run booted it:

```bash
.agents/skills/verify-studyhub/scripts/verify-studyhub.sh ios-smoke --run-id "$RUN_ID"
```
