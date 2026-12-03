# ReefGauge — Monitoraggio Parametri Acquario e Calcolatore Dosaggio

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Italiano** | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) è un'app Android offline-first per acquariofili di barriera marina e dolce piantumato per tracciare i parametri dell'acqua, seguire il ciclo dell'azoto e calcolare i dosaggi con privacy totale.

## ✨ Funzionalità e Architettura

### Free vs. Pro (Testabile dalle Impostazioni)
- **Piano Free (100% Offline, Zero Pubblicità)**: Registrazione parametri essenziali (NH3, NO2, NO3, pH, KH, GH, Temp, Salinità, Ca, Alk, Mg), indicatori colorimetrici di zona sicura, tracker del ciclo dell'azoto, calcolatore volume/cambi d'acqua e 84+ schede specie.
- **Piano Pro (Selettore Anteprima in Impostazioni)**: Dashboard multi-vasca, calcolatori EI/PPS-Pro e Reef Two-Part, ammoniaca libera (NH3) & CO2 Drop-Checker, matrice compatibilità, Consulente IA e report PDF/CSV.

### Consulente IA Acquario e Chimica
- Alimentato da **Firebase AI Logic (Gemini)** nella variante Play e da regole euristiche offline nella variante FOSS.

### Garanzia di Privacy
| Funzione | Stato |
| :--- | :--- |
| **Archiviazione Cloud** | Nessuna in FOSS; sync opzionale in Play |
| **Tracker / Analisi** | Nessuno |
| **Account obbligatorio** | Nessuno (avvio offline istantaneo) |

Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md) per i dettagli completi.

### Comandi di build
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
