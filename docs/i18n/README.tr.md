# ReefGauge — Akvaryum Su Parametresi Takip ve Dozaj Hesaplayıcı

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | **Türkçe** | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`), deniz resif ve tatlı su bitkili akvaryum sahipleri için su parametrelerini takip etmek, azot döngüsünü izlemek ve gübre/resif dozajını tam gizlilikle hesaplamak üzere geliştirilmiş çevrimdışı öncelikli bir Android uygulamasıdır.

## ✨ Özellikler ve Mimari

### Ücretsiz vs. Pro (Ayarlar'daki Anahtar ile Test Edilebilir)
- **Ücretsiz Plan (%100 Çevrimdışı, Sıfır Reklam)**: 11 temel parametre kaydı (NH3, NO2, NO3, pH, KH, GH, Sıcaklık, Tuzluluk, Ca, Alk, Mg), renk skalalı güvenli bölge göstergeleri, azot döngüsü takipçisi, hacim/su değişimi hesaplayıcı ve 84+ tür kartı.
- **Pro Plan (Ayarlar'da Önizleme Anahtarı)**: Çoklu tank paneli, bitkili EI/PPS-Pro ve resif Two-Part dozaj hesaplayıcıları, serbest amonyak (NH3) & CO2 Drop-Checker, canlı uyumluluk matrisi, AI Danışman ve PDF/CSV raporları.

### AI Aquascape ve Su Kimyası Danışmanı
- Play sürümünde **Firebase AI Logic (Gemini)**, FOSS sürümünde ise çevrimdışı akıllı sezgisel kurallar kullanır.

### Gizlilik Garantisi
| Özellik | Durum |
| :--- | :--- |
| **Bulut Depolama** | FOSS'ta yok; Play'de isteğe bağlı eşitleme |
| **İzleyiciler / Analitik** | Yok |
| **Zorunlu Hesap** | Yok (Anında çevrimdışı açılış) |

Ayrıntılar için [PRIVACY_POLICY.tr.md](PRIVACY_POLICY.tr.md) dosyasına bakın.

### Hızlı Derleme Komutları
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
