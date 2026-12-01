# ReefGauge (`io.appfactory.reefgauge`) — Product & Engineering Spec

- **Slug**: `reef-gauge`
- **Cluster**: Aquaculture, Pets & Water Chemistry
- **Tagline**: Offline aquarium water parameter log, nitrogen-cycle tracker, stocking guide & dosing calculator with zero subscriptions.
- **Primary ASO Keyword**: `aquarium water parameter tracker offline`
- **Secondary ASO Keywords**: `fish tank log no subscription android`, `aquarium nitrogen cycle tracker`, `planted tank fertilizer dosing calculator`, `reef tank kh ca mg logbook`

## Design Archetype & Visual Identity
Abyssal Glass Tank & Botanical Aquascape — deep ocean slate (#091722) / sunlit reef-sand (#F2F8F9) surfaces, bioluminescent cyan (#0891B2), coral-reef salmon (#F43F5E) & kelp-emerald (#10B981), Outfit headings + JetBrains Mono ppm/dKH chemistry readouts, and an interactive Canvas Colorimetric Test-Strip & Safe-Zone Gauge.

## Native Android Superpower
Glance Widget ('Tank Health Status & Next Water Change') + Notification Actions ('Mark Water Change Done' / 'Snooze 1d') + App Shortcuts ('Log Water Test', 'Dosing Calc').

## Core Hardware / Algorithmic Engine
Pure-Kotlin Aquarium Chemistry Engine (tank volume calculator for rectangular/bowfront/cylinder minus substrate displacement, NH3 toxic un-ionized ammonia fraction from pH + Temp, EI/PPS-Pro planted fertilizer & reef Ca/Alk/Mg dosing calculator, nitrogen-cycle stage classifier, freshwater/marine species compatibility matrix), Room DB (exportSchema = true) with 80+ bundled species profiles.

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Unlimited offline water parameter logging (NH3, NO2, NO3, pH, KH, GH, Temp, Salinity, Ca, Alk, Mg) with zero subscriptions
- Interactive Safe-Zone Gauge & multi-parameter trend graphs flagging ammonia/nitrite spikes immediately
- Nitrogen Cycle Progress Tracker for new tanks plus recurring water-change & filter maintenance reminders
- Tank Volume (gal/L) & Water-Change Percentage Calculator with 80+ bundled freshwater/marine species care cards
- JSON backup & restore stored 100% locally

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- Multi-Tank Dashboard (manage unlimited freshwater, planted, shrimp & reef tanks with custom target ranges per tank)
- Planted Tank EI/PPS-Pro Fertilizer & Reef Two-Part Ca/Alk/Mg Dosing Calculator with weekly schedule
- Toxic Free-Ammonia (NH3) & CO2 Drop-Checker (pH/KH table) Advanced Chemistry Calculators
- Livestock Compatibility Matrix + Printable Tank Care & Water-History PDF/CSV Report
- AI Aquascape & Water-Chemistry Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): interprets NH3/NO2/NO3/pH/KH trends and recommends safe water-change and dosing actions.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Aquascape & Water-Chemistry Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): interprets NH3/NO2/NO3/pH/KH trends and recommends safe water-change and dosing actions.

## Required Maestro E2E Flows
- `.maestro/launch-and-log-parameters.yaml`
- `.maestro/nitrogen-cycle-and-volume-calc.yaml`
- `.maestro/pro-preview-and-dosing-calc.yaml`
