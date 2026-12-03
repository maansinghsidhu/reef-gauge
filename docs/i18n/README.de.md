# ReefGauge — Aquarien-Wasserwerte-Tracker & Dosierrechner

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | **Deutsch** | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) ist eine Offline-First-Android-App für Meerwasser-Riff- und Süßwasser-Pflanzenaquarianer zur Erfassung von Wasserwerten, Überwachung des Stickstoffzyklus und Berechnung von Dünger- und Riffdosierungen ohne Abozwang.

## ✨ Funktionen & Architektur

### Free vs. Pro (per Schalter in Einstellungen testbar)
- **Free-Tarif (100% Offline, Werbefrei)**: Erfassung aller Kernwerte (NH3, NO2, NO3, pH, KH, GH, Temp, Salinität, Ca, Alk, Mg), Farbskalen-Anzeigen, Stickstoffzyklus-Tracker, Volumen- & Wasserwechselrechner und 84+ Arten-Steckbriefe.
- **Pro-Tarif (Vorschau-Schalter in Einstellungen)**: Multi-Becken-Dashboard, EI/PPS-Pro- & Riff-Two-Part-Dosierung, freies NH3 & CO2-Dauertest, Kompatibilitätsmatrix, KI-Chemieberater und druckbare PDF/CSV-Exporte.

### KI-Aquascape- & Wasserchemie-Berater
- Nutzt **Firebase AI Logic (Gemini)** in der Play-Variante und deterministische Offline-Regeln in der FOSS-Variante.

### Datenschutzgarantie
| Merkmal | Status |
| :--- | :--- |
| **Cloud-Speicher** | Keiner in FOSS; optionaler Cloud-Sync in Play |
| **Tracker / Analysen** | Keine |
| **Konto-Zwang** | Keiner (sofortiger Offline-Start) |

Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md) für Details.

### Build-Befehle
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
