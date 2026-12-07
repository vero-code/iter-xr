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
- `app/src/main/java/com/iterxr/app/ai/SimpleJson.kt` — Zero-dependency RFC-8259 JSON parser/serializer shared by Android runtime and JVM unit tests
- `app/src/main/java/com/iterxr/app/ai/GeminiConciergeClient.kt` — Live Gemini API REST client (`responseMimeType = "application/json"`, dynamic model discovery) producing structured castle/suite/mood/itinerary/3D-highlight actions + smart offline Demo Mode fallback
- `app/src/main/java/com/iterxr/app/state/IterXRState.kt` — Shared `@Stable` app state (filters, castle/suite/mood selection, nights/guests, 3D showcase state, BYOK Gemini API key persisted in `SharedPreferences`, reservations, live/offline AI concierge)
- `app/src/main/java/com/iterxr/app/data/CastleData.kt` — Curated European castle dataset (4 castles × 3 suites, lighting moods, amenities, itineraries, concierge presets with 3D highlight notes)
- `app/src/main/java/com/iterxr/app/scene/CastleDioramaBuilder.kt` — Procedural Spatial ECS 3D diorama builder for all 4 European castles (PBR materials, dynamic Morning/Sunset/Night lighting & emissive windows, clickable 3D suite hotspot beacons with `CollisionComponent` + `InteractableComponent` + `HoverEffectComponent`)
- `app/src/main/java/com/iterxr/app/content/CastleVolumePage.kt` — `Form.Volumetric` 3D showcase with `SpatialView`, tap-to-select 3D suite beacons, drag-to-orbit rotation, smooth auto-turntable, zoom, and floating glassmorphic `AttachmentPanel` HUD showing live AI architectural tips
- `app/src/main/java/com/iterxr/app/content/IterXRShell.kt` — Native PICO SpatialUI `TabBar` ornament (*Explore*, *AI Concierge*, *My Journeys*)
- `app/src/main/java/com/iterxr/app/content/ExploreCastlesPage.kt` — SpatialUI booking studio (`SearchField`, regional `ToggleableChip`, `SegmentControl` lighting mood, suite selector, `NumberField` steppers, checkout, *Inspect in 3D*)
- `app/src/main/java/com/iterxr/app/content/ConciergePage.kt` — Frontier AI Royal Concierge (Live Gemini API via `BuildConfig.GEMINI_API_KEY` or in-app BYOK `API Key` drawer + instant Offline Demo Mode + *Launch in 3D & Studio* spatial trigger)
- `app/src/main/java/com/iterxr/app/content/MyJourneysPage.kt` — Confirmed Royal Pass cards (`ITER-...`) with inspect-in-3D/cancel actions
- `app/src/main/java/com/iterxr/app/audio/RoyalAudioEngine.kt` — Zero-asset procedural harmonic `AudioTrack` synthesizer (harp Royal Pass chime, crystalline 3D beacon ping, Morning/Sunset/Night cues)
- `app/src/main/res/values/drawables_3d.xml` — Custom Display-P3 2-layer 3D launcher icon & SDF resources generated via `pico-cli project icon create`
- `app/src/main/AndroidManifest.xml` — `INTERNET` permission + Planar `WindowContainer` metadata (`IterXRMainWindow`, `1160x700dp`, material background enabled)
- `README.md` — Judge-facing English documentation (features, architecture, PICO Emulator build/run steps, Gemini BYOK / Offline Demo Mode walkthrough, Agentic Workflow summary)
- `app/src/test/java/com/iterxr/app/IterXRStateTest.kt` & `GeminiConciergeClientTest.kt` — 8 JVM unit tests for filters, pricing, Royal Passes, Gemini JSON envelope/fence parsing, value clamping, and smart offline intent extraction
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

## Verified Baseline (Milestone 5 — Submission Ready)
- `./gradlew.bat assembleDebug testDebugUnitTest` passed (all 8 unit tests across `IterXRStateTest` and `GeminiConciergeClientTest` green).
- SpatialUI check passed across all 16 Gradle/Kotlin files (zero Material/Material3 imports or hardcoded UI hex colors).
- Custom Display-P3 2-layer 3D launcher icon passed `check_icon_quality.py` (`PASS`) and `pico-cli project icon create` (`SUCCESS`).
- Spatial Accessibility passed BOTH `pico-cli accessibility project-audit` (`0` errors, `0` warnings, `2/2` contracted) AND `pico-cli accessibility runtime-audit` on `IterXR_Dev` (`177` nodes, `4` windows, `2/2` required components discovered, `0` errors, `0` warnings).
- Verified end-to-end on `IterXR_Dev` (`emulator-5554`): custom 3D castle launcher icon visible in dock, *Audio On* toggle & *RoyalAudioEngine* chime on *Issue Royal Pass*, transparent 3D `CastleVolume` showcase, and zero crash-buffer entries.

## Remaining Submission Deliverables
1. Attach `app/build/outputs/apk/debug/app-debug.apk` to a GitHub Release on `vero-code/iter-xr`.
2. Record a <3 min YouTube demo video directly from PICO Emulator (`IterXR_Dev`) showcasing all 4 castles, 3D volumetric inspection, Frontier AI Royal Concierge, and the Agentic Workflow.
3. Submit on Devpost (and optional social post tagging `@PICOXR` + `#PICOSpaceProgram` for *Most Viral on Social*).
