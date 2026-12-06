# IterXR — Project Agent Guide

## What This Project Does
**IterXR** (*Iter* = Latin for journey) is a PICO OS 6 spatial application (Android Track — Kotlin / PICO Spatial SDK) for discovering historic European castles, exploring their 3D miniature architecture and suites, consulting an AI Royal Concierge, and reserving stays with a spatial Royal Pass.

## Architecture & Container Choice
- **Template:** `planar` (`DefaultWindowContainer` + `PicoTheme`), ready to open a secondary `Form.Volumetric` 3D Castle Showcase window (`CastleVolume`) via `LocalSpatialNavigator`.
- **Package / Application ID:** `com.iterxr.app`
- **Launch Activity:** `.platform.LaunchActivity` (`SpatialLaunchActivity`)
- **Spatial SDK BOM:** `com.pico.spatial:bom:6.3.4` (`gradle/libs.versions.toml`), aligned with `Knowledge: 6.3`.

## SpatialUI-Only Rule (Mandatory)
- **All 2D UI must use PICO SpatialUI** (`com.pico.spatial.ui.design.*`) wrapped in `PicoTheme { ... }`.
- Use `PicoTheme.colorScheme.*` and `PicoTheme.typography.*` roles (or named Display-P3 tokens in `AppColors.kt` only when explicitly designed).
- **Material / Material3 is forbidden** (`androidx.compose.material`, `material3`, `MaterialTheme`, `Scaffold`).

## Key Files
- `app/src/main/java/com/iterxr/app/platform/SpatialApplication.kt` — `Application` calling `launch(::mainApp)`
- `app/src/main/java/com/iterxr/app/platform/LaunchActivity.kt` — `SpatialLaunchActivity` entry
- `app/src/main/java/com/iterxr/app/Main.kt` — `SpatialAppScope` declaring `DefaultWindowContainer { PicoTheme { HomePage() } }`
- `app/src/main/java/com/iterxr/app/content/HomePage.kt` — IterXR SpatialUI workspace (curated castle gallery, spotlight details, instant reservation state)
- `app/src/main/java/com/iterxr/app/data/CastleData.kt` — Curated European castle dataset (`CastleCatalog`)
- `app/src/main/AndroidManifest.xml` — Planar `WindowContainer` metadata (`IterXRMainWindow`, `1080x640dp`, material background enabled)
- `app/build.gradle.kts` & `gradle/libs.versions.toml` — Gradle config (`compileSdk/minSdk/targetSdk = 35`, Spatial BOM `6.3.4`, `arm64-v8a`)

## Build, Install, and Run (Windows PowerShell)
- **PowerShell note:** Use `pico-cli.cmd` and `npm.cmd` (`.ps1` execution is disabled).
- **JDK note:** Android Studio 2026.2.2 JBR is JDK 25 (incompatible with Gradle 8.13). Always build with Primer's JDK 21:
  ```powershell
  $env:JAVA_HOME = '$env:USERPROFILE\.pico\primer-cli\jdk\jdk-21.0.13.1+2'
  .\gradlew.bat assembleDebug
  ```
- **Emulator AVD:** `IterXR_Dev` (PICO Emulator `6.3.0`, `emulator-5554`):
  ```powershell
  pico-cli.cmd emulator start --avd IterXR_Dev --format json
  pico-cli.cmd app install app\build\outputs\apk\debug\app-debug.apk --replace --device emulator-5554 --format json
  pico-cli.cmd app launch com.iterxr.app --activity .platform.LaunchActivity --device emulator-5554 --format json
  pico-cli.cmd capture screenshot --device emulator-5554 --out <path>.png --replace --format json
  pico-cli.cmd emulator stop --adb-device emulator-5554 --format json
  ```

## Verified Baseline (Milestone 1)
- `./gradlew.bat assembleDebug` passed (`app/build/outputs/apk/debug/app-debug.apk`).
- SpatialUI check passed across all Gradle/Kotlin files (zero Material/Material3 imports).
- Installed and launched on `IterXR_Dev` (`emulator-5554`) with zero crash-buffer entries and verified glassmorphic SpatialUI render.

## Natural Next Evolution Paths
1. **Milestone 2 — Full SpatialUI Booking Studio:** Add `TabBar` (*Explore*, *AI Concierge*, *My Journeys*), regional/atmosphere filters, suite selector, date & guest picker, and saved Royal Pass cards.
2. **Milestone 3 — 3D Volumetric Castle Showcase (`CastleVolume`):** Add `Form.Volumetric` container opened via `LocalSpatialNavigator` with interactive 3D castle miniatures (PICO Spatial Editor / 3D assets), 360° rotation, clickable 3D room hotspots, and Morning/Sunset/Night lighting.
3. **Milestone 4 — Frontier AI Royal Concierge:** Connect Gemini API (structured JSON actions + offline Demo Mode fallback) to recommend castles, highlight suites, switch mood lighting, and build spatial itineraries.
4. **Milestone 5 — Polish & Submission:** Spatial ambient audio, layered launcher icon (`pico-project-icon`), `spatial-accessibility` project/runtime audits, GitHub Release APK, and <3 min emulator demo video.
