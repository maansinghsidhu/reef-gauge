# ReefGauge — Aquarium Water Parameter Tracker & Dosing Calculator

**ReefGauge** is a high-craft, offline-first Android app designed for marine reef and freshwater planted tank keepers to track water parameters, monitor the aquarium nitrogen cycle, and calculate fertilizer dosing with absolute privacy and zero subscription paywalls.

## ✨ Features & Architecture

### Free vs. Pro Preview
- **Free Tier**: Essential parameter logging (pH, Temp, Salinity, Ammonia, Nitrite, Nitrate), basic nitrogen cycle monitoring, and local storage.
- **Pro Preview**: Advanced parameters (KH, Ca, Mg, Phosphate), planted tank fertilizer dosing calculator, multi-tank management, and CSV data export (testable via the runtime tier toggle in Settings).

### Privacy Guarantee
| Feature | Status |
| :--- | :--- |
| **Cloud Storage** | None (100% Local Room Database) |
| **Trackers / Analytics** | None |
| **Mandatory Account** | None (Instant Offline Cold Start) |

### Dual-Flavor Build Structure
- `foss`: 100% open-source, zero analytics, zero proprietary dependencies. Ideal for F-Droid and GitHub Releases.
- `play`: Google Play release flavor supporting optional Google credential sign-in and cloud synchronization behind clean interfaces.

## 🚀 Quick Build Commands

```bash
# Build F-Droid / GitHub debug APK
./gradlew :apps:reef-gauge:assembleFossDebug

# Run unit and Robolectric tests
./gradlew :apps:reef-gauge:testFossDebug
```

## 📄 Open Source License
Distributed under open-source terms. See repository root for details.
