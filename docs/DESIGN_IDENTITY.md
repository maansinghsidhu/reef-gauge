# Design Identity — ReefGauge (`io.appfactory.reefgauge`)

## 1. Visual Archetype & Brand Mood
- **Archetype**: **Abyssal Glass Tank & Botanical Aquascape** (a fusion of *Tactile Instrument* precision and *Organic Calm* aquatic clarity).
- **Brand Mood**: Calm, scientific, luminous depth — like reading a calibrated laboratory refractometer beside a crystal-clear rimless aquascape. Zero generic purple templates, zero cluttered gaming dashboards.
- **Dark-First & Sunlit Light Parity**:
  - **Dark Mode (Abyssal Slate)**: Deep ocean slate `#091722` canvas with layered glass-water elevation (`#0E2232`, `#132C40`, `#193850`) so bioluminescent cyan, kelp emerald, and coral salmon readouts pop effortlessly in dim fish-room lighting.
  - **Light Mode (Sunlit Reef-Sand)**: Airy mineral reef-sand `#F2F8F9` canvas with crisp sea-glass containers (`#E5F2F5`, `#D6E9EE`) and deep abyssal ink `#0C202E` for high-contrast daylight legibility next to bright tank lights.

## 2. Color System (`ui/theme/Color.kt`)
- **Primary (Bioluminescent Cyan)**: Light `#0891B2` (`onPrimary #FFFFFF`, `primaryContainer #CFFAFE`, `onPrimaryContainer #083344`) | Dark `#22D3EE` (`onPrimary #042F3D`, `primaryContainer #0E4A5E`, `onPrimaryContainer #CFFAFE`).
- **Secondary (Kelp Emerald — Safe / Cycled / Planted)**: Light `#059669` (`onSecondary #FFFFFF`, `secondaryContainer #D1FAE5`, `onSecondaryContainer #064E3B`) | Dark `#34D399` (`onSecondary #022C22`, `secondaryContainer #065F46`, `onSecondaryContainer #D1FAE5`).
- **Tertiary / Alert (Coral-Reef Salmon — Ammonia/Nitrite Spike)**: Light `#E11D48` (`onTertiary #FFFFFF`, `tertiaryContainer #FFE4E6`, `onTertiaryContainer #881337`) | Dark `#FB7185` (`onTertiary #4C0519`, `tertiaryContainer #9F1239`, `onTertiaryContainer #FFE4E6`).
- **Warning Semantic (Reef Amber — Caution / Elevated Nitrate)**: Light `#D97706` | Dark `#FBBF24`.
- **Material You Dynamic Color**: Supported via an optional toggle in Settings, defaulting to `false` so ReefGauge's abyssal glass palette is unmistakable on first launch and in screenshots.

## 3. Typography Pairing (`ui/theme/Type.kt` + `res/font/`)
- **Display & UI Headings**: **Outfit** (SIL OFL, bundled static TTFs: `outfit_regular`, `outfit_medium`, `outfit_semibold`, `outfit_bold`) — clean geometric warmth with open counters.
- **Chemistry Readouts & Numeric Data**: **JetBrains Mono** (SIL OFL, bundled static TTFs: `jetbrains_mono_regular`, `jetbrains_mono_medium`) with `fontFeatureSettings = "tnum"` on every ppm, dKH, °C/°F, SG, mL, and gallon/liter metric so live updates never jitter horizontally.

## 4. Signature Interactive Canvas & Micro-Interactions
1. **Interactive Colorimetric Test-Strip & Safe-Zone Gauge (`ColorimetricSafeZoneGauge`)**:
   - Custom Jetpack Compose `Canvas` combining a 240° radial safe-zone arc gauge (green safe band, amber caution band, coral danger band) with a live colorimetric reagent test-strip spectrum below it.
   - Tapping parameter chips (`NH3`, `NO2`, `NO3`, `pH`, `KH`, `Temp`, and `Salinity`/`Ca`/`Alk`/`Mg` for reef tanks) animates the needle with spring physics (`animateFloatAsState`) and triggers crisp `HapticFeedbackType.TextHandleMove` feedback.
2. **Nitrogen Cycle 3-Curve Visualizer (`NitrogenCycleGraph`)**:
   - Custom `Canvas` plotting the classic NH3 (coral) → NO2 (amber) → NO3 (emerald) aquarium cycling curves with a glowing indicator showing the tank's real-time inferred cycling phase.
3. **Multi-Parameter Trend Sparkline (`WaterTrendChart`)**:
   - Smooth Canvas line chart with shaded safe-range band and red spike pins for historical water tests.

## 5. Native Android Superpowers
- **Jetpack Glance Home Screen Widget (`TankHealthWidget`)**: Resizable, theme-aware widget displaying active tank name, health score, latest NH3/NO2/NO3/pH summary, and next water-change due countdown.
- **Rich Maintenance Notifications with Inline Actions (`MaintenanceNotificationHelper`)**: Direct `'Mark Water Change Done'` and `'Snooze 1d'` notification actions that update Room DB and refresh the Glance widget without opening the app.
- **Static App Shortcuts (`res/xml/shortcuts.xml`)**: Long-press launcher shortcuts for `'Log Water Test'` and `'Dosing Calc'`.

## 6. Accessibility, Edge-to-Edge & Resilience
- `enableEdgeToEdge()` with proper `Scaffold` insets and `imePadding()` on modal sheets.
- Minimum `48.dp` touch targets on all icon buttons, chips, and segmented controls.
- Full support for `1.5x` system font scaling (`maxLines`, `TextOverflow.Ellipsis`, scrollable rows/columns, adaptive wrapping) and landscape/rotation state preservation via ViewModel `StateFlow` and `rememberSaveable`.
- Zero mandatory onboarding wall: ships with a clean, dismissible first-run welcome banner and a pre-seeded starter tank so the Safe-Zone Gauge and Cycle Tracker deliver instant value on second 1.
