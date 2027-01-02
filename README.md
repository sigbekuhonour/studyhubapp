# StudyHub

An offline-first **Kotlin Multiplatform (KMP)** monorepo using **DDD + Clean Architecture + Shared MVVM/UDF**, native **Jetpack Compose** & **SwiftUI** UIs, and **Room KMP** local persistence.

## Architecture Overview

```mermaid
flowchart TD
    subgraph Platforms["Native UI Layers (Mirrored Structure)"]
        AndroidUI["androidApp: Jetpack Compose + Material 3"]
        IosUI["iosApp: SwiftUI + @Observable Stores"]
    end

    subgraph Bridges["DI & Platform Bridges"]
        AndroidDI["Koin 4.1.1 (koinViewModel)"]
        IosBridge["IosKoinBridge + IosViewModelOwner + SKIE 0.10.10"]
    end

    subgraph Shared["shared (:shared KMP Module)"]
        Presentation["presentation/ (Shared ViewModels + Immutable UiState)"]
        Domain["domain/ (DDD Models, Value Objects, Use Cases, Repository Interfaces)"]
        Data["data/ (Room KMP 2.8.4, DAOs, Entities, Mappers, Repositories)"]
    end

    SQLite["On-Device SQLite (BundledSQLiteDriver / studyhub_local.db)"]

    AndroidUI --> AndroidDI
    IosUI --> IosBridge
    AndroidDI --> Presentation
    IosBridge --> Presentation
    Presentation --> Domain
    Data --> Domain
    Data --> SQLite
```

## Module & Folder Map

```text
StudyHubApp/
├── shared/                                              # :shared KMP module (androidTarget, iosArm64, iosSimulatorArm64, iosX64)
│   ├── schemas/                                         # Exported Room KMP schemas
│   └── src/
│       ├── commonMain/kotlin/com/honoursigbeku/studyhubapp/
│       │   ├── domain/                                  # common, workspace, library, note, flashcard (entities, value objects, use cases, repo interfaces)
│       │   ├── data/                                    # database (StudyHubDatabase), dao, entity, mapper, repository
│       │   ├── presentation/                            # app, common, onboarding, folders, notes, flashcards (ViewModels + UiState)
│       │   └── di/                                      # KoinBootstrap, DatabaseModule, workspace/, library/, note/, flashcard/
│       ├── androidMain/                                 # DatabaseBuilder.android.kt, PlatformDatabaseModule.android.kt
│       ├── iosMain/                                     # DatabaseBuilder.ios.kt, PlatformDatabaseModule.ios.kt, IosKoinBridge.kt, IosViewModelOwner.kt
│       └── commonTest/                                  # Shared domain, repository, DI, and ViewModel unit tests
├── androidApp/                                          # :androidApp (com.honoursigbeku.studyhubapp, minSdk 31, targetSdk 36)
│   └── src/main/java/com/honoursigbeku/studyhubapp/
│       ├── MainActivity.kt & StudyHubApplication.kt     # Entry point & Koin initKoin bootstrap
│       ├── navigation/                                  # StudyHubApp.kt, StudyHubNavHost.kt, StudyHubRoutes.kt
│       └── ui/                                          # Mirrored UI layout
│           ├── components/                              # badge/, button/, dialog/, feedback/, search/, sheet/
│           ├── formatter/                               # TimestampFormatter.kt
│           ├── mapper/                                  # DomainErrorMapper.kt
│           ├── screen/                                  # onboarding/, folders/, notes/, flashcards/
│           └── theme/                                   # Color.kt, Dimensions.kt, FolderAccentPalette.kt, Theme.kt, Type.kt
└── iosApp/                                              # Native SwiftUI Xcode project (iosApp/StudyHub.xcodeproj, iOS 17+)
    └── StudyHub/
        ├── StudyHubApp.swift                            # Entry point
        ├── Bridge/                                      # SharedAppHost, ViewModelLifecycle, StoreScopedView, *Store.swift
        ├── Navigation/                                  # RootScreen, ReadyScreen, NavigationDestination, DestinationView
        ├── Assets.xcassets & Localizable.xcstrings      # Theme color sets, AppIcon, SplashScreen, localized strings
        └── UI/                                          # Mirrored UI layout
            ├── Components/                              # Badge/, Feedback/, Input/, Sheet/
            ├── Formatter/                               # FolderDisplayName.swift, TimestampFormatter.swift
            ├── Mapper/                                  # DomainErrorMapper.swift
            ├── Screen/                                  # Splash/, Onboarding/, Folders/, Notes/, Flashcards/
            └── Theme/                                   # Color.swift, Dimensions.swift, FolderAccentPalette.swift, SplashDimensions.swift, Theme.swift, Type.swift
```

## Key Architectural Choices

- **100% Local SQLite Persistence:** Powered by **Room KMP 2.8.4** (`StudyHubDatabase`, exported schemas in `shared/schemas/`) and **`BundledSQLiteDriver`** (`androidx.sqlite:sqlite-bundled:2.6.2`) writing to `studyhub_local.db`. Zero cloud services, zero authentication, and zero network permissions.
- **Koin 4.1.1 DI & Native iOS Bridge:** Shared feature modules are wired via `initKoin()` (`shared/src/commonMain/kotlin/com/honoursigbeku/studyhubapp/di/KoinBootstrap.kt`). Android consumes ViewModels via `koin-compose-viewmodel`; iOS consumes the static `Shared.framework` through `IosKoinBridge` + `IosViewModelOwner` (with `ViewModelStore` lifecycle cleanup) and **Touchlab SKIE 0.10.10** for idiomatic Swift `async`/`await` and `AsyncSequence` bridging.
- **Mirrored Native Platform Structure:** `:androidApp` (`ui/`) and `iosApp/` (`UI/`) mirror the same `Theme`, `Components`, `Formatter`, `Mapper`, `Screen`, and `Navigation` hierarchy with strict token/resource usage (no hardcoded UI strings, colors, sizes, or fonts).
- **Tooling & Core Versions:** Kotlin `2.2.21`, AGP `8.13.1`, Gradle `8.13`, KSP `2.2.21-2.0.5`, AndroidX Lifecycle `2.10.0`, Coroutines `1.10.2`, `kotlinx-datetime` `0.7.1`, Compose BOM `2025.12.01`.

## Prerequisites

- **JDK 21** (Gradle 8.13 requires JDK 21; e.g. `brew install openjdk@21` on macOS, or auto-provisioned via `gradle/gradle-daemon-jvm.properties`).
- **Android SDK** (compileSdk / targetSdk 36) for `:androidApp`.
- **Xcode** with an iOS 17+ SDK (macOS only) for `iosApp/StudyHub.xcodeproj` (compiles and embeds `Shared.framework` automatically via `:shared:embedAndSignAppleFrameworkForXcode`).

No API keys, `.env` files, or external backend configuration are required.

## Building & Testing

Always run Gradle with JDK 21 by pointing `JAVA_HOME` to your local JDK 21 installation (for example, on Apple Silicon macOS with Homebrew):

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

### Shared & Android Tests, Lint, and Builds

```bash
./gradlew :shared:testDebugUnitTest :shared:iosSimulatorArm64Test :androidApp:testDebugUnitTest
./gradlew :androidApp:lint :androidApp:assembleDebug :androidApp:bundleRelease
```

### iOS Simulator Builds

```bash
xcodebuild \
  -project iosApp/StudyHub.xcodeproj \
  -scheme StudyHub \
  -configuration Debug \
  -destination 'platform=iOS Simulator,name=iPhone 17' \
  build

xcodebuild \
  -project iosApp/StudyHub.xcodeproj \
  -scheme StudyHub \
  -configuration Release \
  -destination 'generic/platform=iOS Simulator' \
  CODE_SIGNING_ALLOWED=NO \
  build
```

## Post-Cutover Note (Legacy Backend Cleanup)

StudyHub has completed its cutover to a 100% offline-first KMP architecture. All legacy Supabase and Firebase code, credentials, and `google-services.json` files have been removed from the repository. If you still maintain legacy **Firebase** or **Supabase** projects from earlier releases, revoke their API keys/OAuth credentials and delete or archive those cloud projects in their respective consoles.
