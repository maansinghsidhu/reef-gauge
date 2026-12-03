# ReefGauge — Rastreador de Parâmetros de Aquário e Calculadora de Dosagem

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | **Português (Brasil)** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) é um aplicativo Android offline-first desenvolvido para aquaristas de recife marinho e aquários plantados de água doce acompanharem parâmetros da água, monitorarem o ciclo do nitrogênio e calcularem dosagens com privacidade absoluta e zero assinaturas obrigatórias.

## ✨ Recursos e Arquitetura

### Planos Free vs. Pro (Testável via Alternância em Ajustes)
- **Plano Free (100% Offline, Zero Anúncios)**: Registro essencial (NH3, NO2, NO3, pH, KH, GH, Temp, Salinidade, Ca, Alk, Mg), medidores colorimétricos de zona segura, rastreador do ciclo do nitrogênio, calculadora de volume/troca de água e 84+ fichas de espécies.
- **Plano Pro (Alternância em Ajustes)**: Painel multiaquário, calculadoras EI/PPS-Pro e Reef Two-Part, amônia livre tóxica (NH3) e CO2 Drop-Checker, matriz de compatibilidade, Consultor IA e relatórios PDF/CSV.

### Consultor IA de Aquapaisagismo e Química
- Usa **Firebase AI Logic (Gemini)** na variante Play e regras heurísticas offline na variante FOSS.

### Garantia de Privacidade
| Recurso | Status |
| :--- | :--- |
| **Armazenamento na nuvem** | Nenhum no FOSS; sincronização opcional no Play |
| **Rastreadores / Análises** | Nenhum |
| **Conta obrigatória** | Nenhuma (início offline instantâneo) |

Veja [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md) para detalhes completos.

### Comandos Rápidos de Build
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
