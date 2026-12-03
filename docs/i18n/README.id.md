# ReefGauge — Pelacak Parameter Air Akuarium & Kalkulator Dosis

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | **Bahasa Indonesia** | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) adalah aplikasi Android offline-first untuk penghobi terumbu karang laut dan aquascape air tawar guna mencatat parameter air, memantau siklus nitrogen, dan menghitung dosis pupuk dengan privasi penuh tanpa langganan wajib.

## ✨ Fitur & Arsitektur

### Gratis vs. Pro (Dapat diuji melalui Sakelar di Setelan)
- **Paket Gratis (100% Offline, Tanpa Iklan)**: Pencatatan 11 parameter (NH3, NO2, NO3, pH, KH, GH, Suhu, Salinitas, Ca, Alk, Mg), pengukur zona aman kolorimetri, pelacak siklus nitrogen, kalkulator volume & ganti air, serta 84+ kartu spesies.
- **Paket Pro (Pratinjau di Setelan)**: Dasbor multi-tank, kalkulator dosis EI/PPS-Pro & Reef Two-Part, amonia bebas (NH3) & CO2 Drop-Checker, matriks kecocokan fauna, Penasihat AI, dan ekspor PDF/CSV.

### Penasihat Kimia AI
- Didukung **Firebase AI Logic (Gemini)** pada varian Play dan aturan heuristik offline pada varian FOSS.

### Jaminan Privasi
| Fitur | Status |
| :--- | :--- |
| **Penyimpanan Cloud** | Tidak ada di FOSS; sinkronisasi opsional di Play |
| **Pelacak / Analitik** | Tidak ada |
| **Akun Wajib** | Tidak ada (mulai offline instan) |

Lihat [PRIVACY_POLICY.id.md](PRIVACY_POLICY.id.md) untuk detail lengkap.

### Perintah Build Cepat
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
