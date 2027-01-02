# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

StudyHub is an offline-first **Kotlin Multiplatform (KMP)** monorepo for note folders, notes, and active-recall flashcards:

- `:shared` — KMP module (`androidTarget`, `iosArm64`, `iosSimulatorArm64`, `iosX64`) containing DDD domain models/use cases, Room KMP 2.8.4 + `BundledSQLiteDriver` persistence (`studyhub_local.db`), Koin 4.1.1 DI, and shared `androidx.lifecycle.ViewModel`s exported to iOS as a static `Shared.framework` with Touchlab SKIE 0.10.10.
- `:androidApp` — Native Android app (`com.honoursigbeku.studyhubapp`, minSdk 31, targetSdk 36, Jetpack Compose + Material 3).
- `iosApp/` — Native SwiftUI Xcode project (`iosApp/StudyHub.xcodeproj`, iOS 17+, `com.honoursigbeku.studyhubapp`).

All data is 100% local on-device SQLite. There is no cloud backend, authentication, or network layer.

## Commands

Gradle `8.13` requires **JDK 21**. Point `JAVA_HOME` to your local JDK 21 installation before invoking `./gradlew` (example for Apple Silicon macOS with Homebrew):

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home

# Unit tests (shared Android + iOS simulator + androidApp)
./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test :androidApp:testDebugUnitTest

# Android lint and builds
./gradlew :androidApp:lint
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:bundleRelease

# iOS Simulator builds (automatically invokes :shared:embedAndSignAppleFrameworkForXcode)
xcodebuild -project iosApp/StudyHub.xcodeproj -scheme StudyHub -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17' build
xcodebuild -project iosApp/StudyHub.xcodeproj -scheme StudyHub -configuration Release -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build
```

## Architecture (`:shared`)

Follows **DDD + Clean Architecture + Shared MVVM/UDF** under `shared/src/commonMain/kotlin/com/honoursigbeku/studyhubapp/`:

- `domain/` — Bounded contexts (`common`, `workspace`, `library`, `note`, `flashcard`) with immutable entities, value objects (`FolderId`, `FolderName`, `NoteId`, `FlashcardId`, etc.), `DomainError`, repository interfaces, and single-purpose `*UseCase` classes. System folders are identified via `domain/workspace/SystemFolderIds.kt` (never by mutable display strings).
- `data/` — `StudyHubDatabase` (Room KMP 2.8.4, exported schemas in `shared/schemas/`), DAOs (`data/dao/`), Room entities (`data/entity/`), entity↔domain mappers (`data/mapper/`), and repository implementations (`data/repository/`). Platform database builders live in `androidMain/` and `iosMain/`.
- `presentation/` — Feature packages (`app`, `common`, `onboarding`, `folders`, `notes`, `flashcards`) with shared `ViewModel`s exposing immutable `StateFlow<*UiState>`.
- `di/` — Koin 4.1.1 modules (`KoinBootstrap.kt`, `DatabaseModule.kt`, and per-context modules `workspace/`, `library/`, `note/`, `flashcard/`).
  - Android initializes Koin in `StudyHubApplication.onCreate()` via `initKoin { androidContext(...) }` and resolves ViewModels with `koinViewModel()`.
  - iOS initializes Koin via `IosKoinBridge` (`shared/src/iosMain/.../di/IosKoinBridge.kt`), wraps each shared ViewModel in `IosViewModelOwner` (managing its `ViewModelStore`), and bridges it into SwiftUI `@Observable` stores under `iosApp/StudyHub/Bridge/` with `ViewModelLifecycle` cleanup on disappearance.

When adding a new entity or field, update the domain model/use cases, Room entity, DAO, mapper, repository, Koin bindings (if needed), and Room schema export.

## Mirrored Android & iOS UI Rules

- **Mirrored directory structure:** Keep `androidApp/src/main/java/com/honoursigbeku/studyhubapp/{navigation,ui/{components,formatter,mapper,screen,theme}}` and `iosApp/StudyHub/{Navigation,UI/{Components,Formatter,Mapper,Screen,Theme}}` aligned in structure and naming.
- **No hardcoded UI literals:** Never hardcode user-facing strings, colors, sizes, or fonts.
  - Android: use `StudyHubTheme.dimensions`, `MaterialTheme.colorScheme`, `MaterialTheme.typography`, `FolderAccentPalette`, and `res/values/strings.xml`.
  - iOS: use `StudyHubTheme`, `Assets.xcassets/Theme` color sets, `Dimensions.swift`, `Type.swift`, `FolderAccentPalette.swift`, and `Localizable.xcstrings`.
- **iOS Xcode project hygiene:** Keep `iosApp/StudyHub.xcodeproj/project.pbxproj` organized with nested `PBXGroup`s matching the filesystem (no flat paths), avoid force unwraps (`!`), and ensure every SwiftUI store clears its `IosViewModelOwner` cleanly via `ViewModelLifecycle`.

## Verification (`verify-studyhub`)

After UI, navigation, ViewModel, or Room DB changes, run the repo's verification skill at `.agents/skills/verify-studyhub/SKILL.md`:

- **Android (primary):** Drives `com.honoursigbeku.studyhubapp` on the `Pixel_10_Pro` emulator via `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh` (`launch --fresh`, `doctor`, feature recipes in `.agents/skills/verify-studyhub/features/`, `restart`, `db-check`, `cleanup`).
- **iOS (secondary):** Builds and verifies `iosApp/StudyHub.xcodeproj` on the `iPhone 17` Simulator via `verify-studyhub.sh ios-smoke` and `xcrun simctl`.
