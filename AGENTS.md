# IterXR — Project Agent Guide

## What This Project Does
**IterXR** (*Iter* = Latin for journey) is a PICO OS 6 spatial application (Android Track — Kotlin / PICO Spatial SDK) for discovering historic European castles, exploring their 3D miniature architecture and suites, consulting an AI Royal Concierge, and reserving stays with a spatial Royal Pass.

See [DESIGN.md](DESIGN.md) for the full design record and roadmap.

## Architecture & Container Choice
- **Multi-Container Spatial Architecture:** Primary `planar` window (`IterXRMainWindow`, `DefaultWindowContainer` + `PicoTheme`) + secondary transparent `Form.Volumetric` 3D Castle Showcase (`CastleVolume`, `enableMaterialBackground = false`, `Placement.right`) opened via `LocalSpatialNavigator` and sharing a single `IterXRAppState`.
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
- `app/src/main/java/com/iterxr/app/Main.kt` — `SpatialAppScope` holding shared `IterXRAppState`, `DefaultWindowContainer` (`IterXRMainWindow`), and transparent `Form.Volumetric` `WindowContainer` (`CastleVolume`)
- `app/src/main/java/com/iterxr/app/state/IterXRState.kt` — Shared `@Stable` app state (filters, castle/suite/mood selection, nights/guests, 3D showcase state, reservations, concierge matching)
- `app/src/main/java/com/iterxr/app/data/CastleData.kt` — Curated European castle dataset (4 castles × 3 suites, lighting moods, amenities, itineraries, concierge presets)
- `app/src/main/java/com/iterxr/app/scene/CastleDioramaBuilder.kt` — Procedural Spatial ECS 3D diorama builder for all 4 European castles (PBR materials, dynamic Morning/Sunset/Night lighting & emissive windows, clickable 3D suite hotspot beacons with `CollisionComponent` + `InteractableComponent` + `HoverEffectComponent`)
- `app/src/main/java/com/iterxr/app/content/CastleVolumePage.kt` — `Form.Volumetric` 3D showcase with `SpatialView`, tap-to-select 3D suite beacons, drag-to-orbit rotation, smooth auto-turntable, zoom, and floating glassmorphic `AttachmentPanel` HUD
- `app/src/main/java/com/iterxr/app/content/IterXRShell.kt` — Native PICO SpatialUI `TabBar` ornament (*Explore*, *AI Concierge*, *My Journeys*)
- `app/src/main/java/com/iterxr/app/content/ExploreCastlesPage.kt` — SpatialUI booking studio (`SearchField`, regional `ToggleableChip`, `SegmentControl` lighting mood, suite selector, `NumberField` steppers, checkout)
- `app/src/main/java/com/iterxr/app/content/ConciergePage.kt` — AI Royal Concierge (interactive Demo Mode + bespoke 2-day itineraries, ready for Gemini API)
- `app/src/main/java/com/iterxr/app/content/MyJourneysPage.kt` — Confirmed Royal Pass cards (`ITER-...`) with inspect/cancel actions
- `app/src/main/AndroidManifest.xml` — Planar `WindowContainer` metadata (`IterXRMainWindow`, `1160x700dp`, material background enabled)
- `app/src/test/java/com/iterxr/app/IterXRStateTest.kt` — Unit tests for filters, pricing, Royal Passes, and concierge matching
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

## Verified Baseline (Milestone 3)
- `./gradlew.bat assembleDebug testDebugUnitTest` passed (all 4 unit tests in `IterXRStateTest` green).
- SpatialUI check passed across all 13 Gradle/Kotlin files (zero Material/Material3 imports or hardcoded UI hex colors).
- Verified end-to-end on `IterXR_Dev` (`emulator-5554`): `Inspect in 3D` opens transparent `CastleVolume` (`Form.Volumetric`) directly to the right of `IterXRMainWindow` with the floating 3D *Chateau de Valombre* diorama, glowing Sunset windows, floating 3D Suite Hotspot beacons, and glassmorphic `AttachmentPanel` HUD; zero crash-buffer entries.

## Natural Next Evolution Paths
1. **Milestone 4 — Frontier AI Royal Concierge:** Connect live Gemini API (structured JSON actions + BYOK/env key + existing offline Demo Mode fallback) to recommend castles, highlight suites in 3D, switch mood lighting, and build custom itineraries.
2. **Milestone 5 — Polish & Submission:** Spatial ambient audio, layered 3D launcher icon (`pico-project-icon`), `spatial-accessibility` project/runtime audits, `README.md`, GitHub Release APK, and <3 min emulator demo video.
