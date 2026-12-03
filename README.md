# ReefGauge — Aquarium Water Parameter Tracker & Dosing Calculator

![ReefGauge Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="reef-gauge screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="reef-gauge screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="reef-gauge screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="reef-gauge screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> **Official App Page:** [ReefGauge on Northfield Software](https://maansinghsidhu.github.io/northfield-software-ltd/apps/reef-gauge.html) · **Downloads:** [GitHub Releases](https://github.com/maansinghsidhu/reef-gauge/releases)

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) is a high-craft, offline-first Android app designed for marine reef and freshwater planted tank keepers to track water parameters, monitor the aquarium nitrogen cycle, and calculate fertilizer dosing with absolute privacy and zero subscription paywalls.

## ✨ Features & Architecture

### Free vs. Pro Tiers (Testable via Runtime Toggle)
- **Free Tier (100% Offline, Zero Ads)**: Essential parameter logging (NH3, NO2, NO3, pH, KH, GH, Temp, Salinity, Ca, Alk, Mg), Safe-Zone Colorimetric Gauges, Nitrogen Cycle Progress Tracker, Tank Volume & Water-Change Calculator, and 84+ bundled species care cards.
- **Pro Tier (Runtime Preview Toggle in Settings)**: Multi-Tank Dashboard, Planted EI/PPS-Pro & Reef Two-Part Dosing Calculators, Toxic Free-Ammonia & CO2 Drop-Checker calculators, Livestock Compatibility Matrix, AI Aquascape & Water-Chemistry Advisor, and printable PDF/CSV reports.

### AI Aquascape & Water-Chemistry Advisor
- Powered by **Firebase AI Logic (Gemini)** in the Play flavor, and robust offline heuristic rules in the FOSS flavor. Interprets parameter trends and recommends safe water-change and dosing actions.

### Privacy Guarantee & Data Control
| Feature | Status |
| :--- | :--- |
| **Cloud Storage** | None in FOSS; Optional user-controlled cloud sync in Play |
| **Trackers / Analytics** | None |
| **Mandatory Account** | None (Instant Offline Cold Start) |

See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for full details.

### Dual-Flavor Build Structure
- `foss`: 100% open-source, zero analytics, zero GMS/Firebase. Ideal for F-Droid and GitHub Releases.
- `play`: Google Play release flavor supporting optional Google credential sign-in and cloud synchronization behind clean interfaces.

## 🚀 Quick Build Commands

```bash
# Build F-Droid / GitHub debug APK
./gradlew :apps:reef-gauge:assembleFossDebug

# Run unit and Robolectric tests
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```

## 📄 Open Source License
Distributed under open-source terms. See repository root for details.
