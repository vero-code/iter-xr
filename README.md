# IterXR — Spatial Castle Stays for PICO OS 6

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-SDK_35-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![PICO Spatial SDK](https://img.shields.io/badge/PICO_Spatial_SDK-6.3.4-222222)](https://developer.picoxr.com/)
[![Gemini API](https://img.shields.io/badge/Gemini_API-AI-4285F4?logo=googlegemini&logoColor=white)](https://ai.google.dev/)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?logo=gradle&logoColor=white)](https://gradle.org/)

> ***Iter*** *(Latin: journey, path, voyage)* — A spatial-native European castle discovery, 3D miniature architecture showcase, and Frontier AI Royal Concierge built for **PICO OS 6** (**Android Track — Kotlin / PICO Spatial SDK 6.3.4**).

Built for the **PICO Space Program: Build with AI** hackathon (**Best Android Track Submission**, **Best Use of Frontier Models**, and **Best Use of Agentic Workflow**).

[![Watch the IterXR demo](https://img.youtube.com/vi/0elQWuNM19E/hqdefault.jpg)](https://youtu.be/0elQWuNM19E)

---

## Highlights & Spatial Experience

Why book a historic castle on a flat 2D screen when you can float its 3D miniature right in your room?

1. **Multi-Container Spatial Architecture (`Planar` + Transparent `Form.Volumetric`)**
   - **Primary Planar Studio (`IterXRMainWindow`)**: Built 100% with **PICO SpatialUI** (`PicoTheme`, zero Material/Material3), featuring a native floating **`TabBar` ornament** (*Explore*, *AI Concierge*, *My Journeys*), `SearchField`, regional `ToggleableChip` filters, `SegmentControl` atmosphere lighting switcher, 3 selectable suites per castle, `NumberField` night/guest steppers, and instant **Royal Pass** checkout (`ITER-...`).
   - **Transparent 3D Volumetric Castle Showcase (`CastleVolume`)**: Opens directly beside the main window via `LocalSpatialNavigator` with `enableMaterialBackground = false`, floating a sculptural 3D castle diorama cleanly in passthrough air.
2. **4 Unique Procedural 3D Castle Dioramas in Spatial ECS (`CastleDioramaBuilder`)**
   - **Chateau de Valombre** *(Loire Valley, France)* — Cream Renaissance limestone walls, twin conical slate turrets with gold finials, reflection moat, and parterre gardens.
   - **Eilean Dorn Keep** *(Scottish Highlands, UK)* — Rugged highland granite fortress on a loch crag, multi-pier stone causeway bridge, crenellated battlements, and brass stargazing watchtower.
   - **Burg Falkenstein** *(Tyrolean Alps, Austria)* — Stepped alpine granite cliff flanked by snow-capped mountain peaks, red-roofed citadel, summit clocktower, and a glowing turquoise mineral thermal bath terrace.
   - **Castello di Solterra** *(Tuscany, Italy)* — Golden ochre hilltop cloister, terracotta tiled roofs, soaring Campanile bell tower, and slender cypress trees.
   - **Interactive 3D Suite Hotspots & Live Atmosphere Lighting**: Every castle features 3 clickable 3D glowing suite beacons (`CollisionComponent` + `InteractableComponent` + `HoverEffectComponent`) synced bidirectionally with *Explore*, drag-to-orbit rotation, smooth auto-turntable, zoom, a floating glassmorphic 3D **`AttachmentPanel`** HUD, and real-time **Morning / Sunset / Torchlit Night** PBR + emissive window lighting.
   - **Original Castle & Suite Concept Art**: The Explore studio now pairs each fictional destination's 3D diorama with a wide, original landscape illustration and a distinct miniature preview in each suite selector. Artwork is clearly labeled as concept art, not photography of real properties.
3. **Frontier AI Royal Concierge (Google Gemini API + Instant Offline Demo Mode)**
   - Powered by Google's **Gemini API** (`responseMimeType = "application/json"`) via a zero-dependency REST client (`GeminiConciergeClient.kt`) with dynamic latest-model discovery.
   - Instead of a plain chat box, the Frontier AI outputs **structured spatial actions** (`castleId`, `suiteId`, `recommendedMood`, `recommendedNights`, `recommendedGuests`, `rationale`, `spatialHighlightNote`, `itineraryDays`).
   - Clicking **Launch in 3D & Studio** switches the booking studio, launches the transparent 3D `CastleVolume` beside it, switches lighting/suite beacons to match Gemini's plan, and pins the AI's architectural **AI Tip** directly onto the 3D HUD panel.
   - **Zero-friction Judge Testing**: Works out-of-the-box in smart **Offline Demo Mode** (extracting nights, guests, mood, and family suite sizing from custom prompts), and also lets anyone paste a live Gemini API key directly inside the in-app **API Key** drawer (or at build time via `secrets.properties`).
4. **Procedural Royal Audio & Custom 2-Layer 3D Launcher Icon**
   - Zero-asset harmonic `AudioTrack` synthesizer (`RoyalAudioEngine.kt`) plays soft harp arpeggios for Royal Pass issuance, crystalline beacon pings, and Morning/Sunset/Night tonal cues (with an `Audio On / Muted` toggle).
   - Custom Display-P3 2-layer 3D launcher icon generated and integrated with `pico-cli project icon create`.

---

## Architecture

```text
app/src/main/java/com/iterxr/app/
├── Main.kt                       # SpatialAppScope: IterXRMainWindow (Planar) + CastleVolume (Volumetric)
├── platform/
│   ├── SpatialApplication.kt     # Application entry calling launch(::mainApp)
│   └── LaunchActivity.kt         # SpatialLaunchActivity
├── state/IterXRState.kt          # Shared @Stable app state synced across Planar & Volumetric windows
├── data/CastleData.kt            # 4 curated European castles × 3 suites, moods, itineraries, AI presets
├── ai/
│   ├── SimpleJson.kt             # Zero-dependency RFC-8259 JSON parser/serializer
│   └── GeminiConciergeClient.kt  # Live Gemini API structured JSON client + Offline Demo fallback
├── scene/CastleDioramaBuilder.kt # Procedural Spatial ECS 3D castle dioramas, PBR lights, 3D suite beacons
├── audio/RoyalAudioEngine.kt     # Procedural harmonic soundscape feedback engine
└── content/
    ├── IterXRShell.kt            # Native PICO SpatialUI TabBar ornament
    ├── ExploreCastlesPage.kt     # Discovery gallery, filters, mood switch, suite selector, checkout
    ├── ConciergePage.kt          # Frontier AI Royal Concierge + BYOK API Key drawer + 3D spatial trigger
    ├── MyJourneysPage.kt         # Issued Spatial Royal Passes (ITER-...) with Inspect-in-3D & Cancel
    └── CastleVolumePage.kt       # Transparent Form.Volumetric 3D showcase + floating AttachmentPanel HUD
```

---

## Build & Run Instructions (PICO Emulator)

### Prerequisites
- **Android SDK Platform 35** (`compileSdk = 35`, `minSdk = 35`, `targetSdk = 35`)
- **JDK 21** (required by Gradle 8.13; e.g., Primer's JDK 21 at `~/.pico/primer-cli/jdk/jdk-21.0.13.1+2`)
- **PICO CLI** (`@picoxr/pico-cli`) and **PICO Emulator `6.3.0`**

### 1. Clone & Build
```bash
git clone https://github.com/vero-code/iter-xr.git
cd iter-xr
./gradlew assembleDebug testDebugUnitTest
```

On Windows PowerShell (if your default JDK is 25, point `JAVA_HOME` to JDK 21):
```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.pico\primer-cli\jdk\jdk-21.0.13.1+2"
.\gradlew.bat assembleDebug testDebugUnitTest
```

The installable APK is written to:
`app/build/outputs/apk/debug/app-debug.apk`

### 2. Optional: Enable Live Gemini AI at Build Time or Runtime
- **At runtime (easiest for judges):** Open the **AI Concierge** tab → click **API Key** → paste a Google AI Studio Gemini key (`AIza...`) → click **Save Key**.
- **At build time:** Add `GEMINI_API_KEY=your_key_here` to a local `secrets.properties` (gitignored) before building.
- **No key needed:** Leave blank to test immediately in **Offline Demo Mode** with full spatial 3D actions and smart prompt parsing.

### 3. Install & Launch in Official PICO Emulator
```bash
pico-cli emulator start --avd IterXR_Dev
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace
pico-cli app launch com.iterxr.app --activity .platform.LaunchActivity
```

---

## Testing Guide for Judges (2-Minute Walkthrough)
1. **Explore & SpatialUI:** Browse the 4 European castles, filter by country chips (*France*, *Scotland*, *Austria*, *Italy*), switch suites, and adjust nights/guests with the native SpatialUI `NumberField` steppers.
2. **3D Volumetric Castle Showcase:** Click **Inspect in 3D** in the top-right header — a transparent 3D miniature of the selected castle floats to the right of the window. Drag to rotate, click **Morning / Sunset / Night** to watch PBR lighting and glowing castle windows shift live, or tap the floating **3D Suite Beacons** on the castle spires to switch suites bidirectionally.
3. **Frontier AI Royal Concierge:** Switch to the **AI Concierge** tab via the top floating `TabBar` ornament. Pick a quick request (or enter your own prompt, optionally with a live Gemini key via **API Key**), review the bespoke itinerary and **3D Spatial Spotlight**, and click **Launch in 3D & Studio** to watch the AI reconfigure both the Planar studio and the 3D castle diorama.
4. **Royal Pass Issuance:** Click **Issue Royal Pass** to hear the harmonic harp chime and inspect your saved `ITER-...` pass under **My Journeys**.

---

## How IterXR Was Built (Agentic Workflow)
IterXR was designed, implemented, tested, and verified end-to-end using an **Agentic Spatial Development Workflow**:
- **AI Coding Agent:** Google Antigravity + Gemini
- **PICO Agentic Toolchain:** `pico-cli` (`1.0.0`), `pico-general-agentic-tools`, `pico-spatial-agentic-tools`, live `pico-dev-knowledge` MCP graph (`Spatial 6.3`), `pico-project-icon`, and automated verification in **PICO Emulator `6.3.0`** via `pico-cli interact` and `pico-cli camera`.
- Every milestone (Scaffold → SpatialUI Booking Studio → Transparent 3D Volumetric Showcase → Frontier AI Royal Concierge → Audio, Custom 3D Icon & Accessibility Polish) was compiled, unit-tested, deployed to the emulator, visually inspected via captured frames, and verified crash-free.

---

## License
See [LICENSE](LICENSE).
