# StudyHub

StudyHub is an offline-first, cross-platform study application built with **Kotlin Multiplatform (KMP)**, **Jetpack Compose** on Android, and **native SwiftUI** on iOS. All data is stored locally on-device with zero cloud services, zero authentication, and zero network permissions.

## Architecture & Modules

| Module | Description |
| --- | --- |
| `shared/` | Kotlin Multiplatform shared module (`androidTarget`, `iosArm64`, `iosSimulatorArm64`, `iosX64`). Uses **Room KMP 2.8.4** with **`BundledSQLiteDriver`** (`studyhub_local.db`, exported schemas in `shared/schemas/`), **Kotlin Coroutines**, **kotlinx-datetime**, **AndroidX Lifecycle ViewModel (KMP)**, and **Touchlab SKIE 0.10.10** to expose idiomatic Swift `async`/`await` APIs via a static `Shared.framework`. |
| `androidApp/` | Native Android application (`com.honoursigbeku.studyhubapp`, minSdk 31, targetSdk 36) built with Jetpack Compose and Material 3, consuming `:shared`. |
| `iosApp/` | Native SwiftUI Xcode project (`iosApp/StudyHub.xcodeproj`, iOS 17+, `com.honoursigbeku.studyhubapp`). Compiles and embeds `Shared.framework` automatically through a Run Script build phase (`:shared:embedAndSignAppleFrameworkForXcode`). |

## Prerequisites

- **JDK 21** (Gradle 8.13 supports up to JDK 24; e.g. `brew install openjdk@21` on macOS, or auto-provisioned via `gradle/gradle-daemon-jvm.properties`).
- **Android SDK** (API 36) for building `:androidApp`.
- **Xcode** with an iOS 17+ SDK (macOS only) for building `iosApp/`.

No API keys, `.env` files, or external backend configuration are required.

## Building & Testing

If your default system JDK is newer than 24, prefix Gradle commands with `JAVA_HOME`:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

### Unit Tests (`:shared` & `:androidApp`)

```bash
./gradlew :shared:testDebugUnitTest :androidApp:testDebugUnitTest
```

### Android Debug Build & Lint

```bash
./gradlew :androidApp:assembleDebug :androidApp:lint
```

### Shared KMP iOS Framework

```bash
./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:linkDebugFrameworkIosSimulatorArm64
```

### iOS Simulator Build

```bash
xcodebuild \
  -project iosApp/StudyHub.xcodeproj \
  -scheme StudyHub \
  -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  build
```
