# IterXR — Spatial Castle Booking (Design & Architecture)

> **Iter** *(Latin: journey, path, voyage)* — A spatial-native historic castle discovery, 3D miniature exploration, and AI-curated booking experience built for **PICO OS 6** (Android Track — PICO Spatial SDK / Kotlin / SpatialUI).

## 1. Hackathon Alignment
- **Primary Track:** Best Android Track Submission (Kotlin / PICO Spatial SDK)
- **Target Award Categories:**
  - **Best Use of Frontier Models** — Embedded *AI Royal Concierge* (Gemini structured output) that dynamically selects castles, highlights recommended 3D suites, adjusts lighting mood, and generates personalized spatial itineraries (with full offline Demo Mode fallback for instant judge testing).
  - **Best Use of Agentic Workflow** — Designed, scaffolded, built, and verified with Antigravity + PICO CLI + PICO Spatial Agentic Tools + PICO Spatial Editor.
  - **Most Viral on Social** — Visually striking 3D glowing castles floating in passthrough with Morning/Sunset/Night lighting and a 3D Wax-Sealed Royal Pass.
- **Target Runtime:** Official **PICO Emulator** (`IterXR_Dev`, PICO OS 6 v6.3).

## 2. Frame Design Record
```text
Frame Design Record
├─ User task: Discover curated European castles, inspect 3D miniature
│             architecture and suite locations, consult an AI Royal Concierge
│             for bespoke stays, and book a suite with a spatial Royal Pass.
├─ Spatial value: Rotate and inspect 3D castle miniatures in a dedicated
│                 Volumetric showcase with interactive room hotspots and
│                 Day/Sunset/Night mood lighting alongside multi-window SpatialUI.
├─ Content form: Mixed 2D/3D (primarily 2D SpatialUI browsing/booking +
│                dedicated 3D Volumetric castle showcase)
├─ Containers: Primary Planar WindowContainer (Discovery, Details, Concierge,
│              Bookings) + Secondary Volumetric WindowContainer (CastleVolume)
└─ Rationale: Browsing, filtering, itineraries, and booking forms fit glassmorphic
              SpatialUI pages, while 3D castle miniatures with 360° inspection
              and clickable wing pins need a dedicated Volumetric display region.
```

## 3. Curated Castle Collection (MVP Dataset)
1. **Château de Valombre** — Loire Valley, France (15th c.) · Renaissance limestone chateau, moat gardens, Grand Fireplace Hall.
2. **Eilean Dorn Keep** — Scottish Highlands, UK (13th c.) · Dramatic lochside fortress, mist & aurora skies, Stargazing Turret Suite.
3. **Burg Falkenstein** — Tyrolean Alps, Austria (14th c.) · Cliffside alpine stronghold, snow peaks, Eagle's Nest Suite & thermal bath.
4. **Castello di Solterra** — Tuscany, Italy (12th c.) · Sun-drenched hilltop citadel, cypress courtyard, Underground Wine Vault.

Each fictional destination has original landscape concept art in the Explore detail view, with suite-specific illustrated previews in the suite selectors. These are explicitly presented as concept art rather than photographs of real properties.

## 4. Incremental Delivery Roadmap
1. **Milestone 1 — Runnable Foundation:** Scaffold `com.iterxr.app` (`--template planar`), verify SpatialUI-only (`PicoTheme`, zero Material), build APK, install & launch in `IterXR_Dev`.
2. **Milestone 2 — SpatialUI Discovery & Booking Studio:** `TabBar` navigation (*Explore*, *AI Concierge*, *My Journeys*), filterable castle gallery, detailed suite inspector, interactive booking flow, and saved Royal Passes.
3. **Milestone 3 — 3D Volumetric Castle Showcase (`CastleVolume`):** Dedicated `Form.Volumetric` container opened via `LocalSpatialNavigator`, 3D castle dioramas (PICO Spatial Editor / 3D assets), 360° rotation, 3D room hotspots synced with Planar UI, and Morning / Sunset / Torchlit Night lighting.
4. **Milestone 4 — Frontier AI Royal Concierge:** Live Gemini API integration (BYOK / endpoint) + instant offline Demo Mode with structured spatial actions (switch castle, highlight suite, set mood, build 2–3 day itinerary).
5. **Milestone 5 — Polish & Submission:** Spatial ambient audio, custom layered launcher icon (`pico-project-icon`), `spatial-accessibility` audit, README, GitHub Release APK, and <3 min YouTube demo recorded in PICO Emulator.
