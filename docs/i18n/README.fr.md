# ReefGauge — Suivi des Paramètres d'Eau & Calculateur de Dosage

> **Langues :** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | **Français** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) est une application Android hors ligne conçue pour les aquariophiles récifaux et d'eau douce plantée afin de suivre les paramètres d'eau, surveiller le cycle de l'azote et calculer le dosage d'engrais en toute confidentialité.

## ✨ Fonctionnalités & Architecture

### Offres Free vs Pro (Testable via Réglages)
- **Offre Free (100% hors ligne, sans pub)** : Suivi des paramètres essentiels (NH3, NO2, NO3, pH, KH, GH, Temp, Salinité, Ca, Alk, Mg), jauges colorimétriques, suivi du cycle de l'azote, calculateur de volume et 84+ fiches espèces.
- **Offre Pro (Aperçu dans Réglages)** : Multi-bacs, calculateurs EI/PPS-Pro et Reef Two-Part, ammoniaque libre (NH3) & CO2 Drop-Checker, matrice de compatibilité, Conseiller IA et exports PDF/CSV.

### Conseiller IA Aquascaping & Chimie
- Propulsé par **Firebase AI Logic (Gemini)** dans la variante Play, et par des règles heuristiques locales dans la variante FOSS.

### Garantie de Confidentialité
| Fonction | Statut |
| :--- | :--- |
| **Stockage Cloud** | Aucun en FOSS ; synchro optionnelle en Play |
| **Traceurs / Analytique** | Aucun |
| **Compte obligatoire** | Aucun (démarrage instantané hors ligne) |

Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md) pour tous les détails.

### Commandes de compilation
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
