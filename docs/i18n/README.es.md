# ReefGauge — Seguimiento de Parámetros del Agua y Calculadora de Dosificación

> **Idiomas:** [English](../../README.md) | **Español** | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**ReefGauge** (`io.appfactory.reefgauge`) es una app Android de alta precisión y enfoque offline diseñada para acuaristas de arrecife marino y plantados de agua dulce, ideal para registrar parámetros del agua, vigilar el ciclo del nitrógeno y calcular dosificaciones con total privacidad y sin muros de pago.

## ✨ Funciones y Arquitectura

### Planes Free vs. Pro (Comprobable mediante selector en Ajustes)
- **Plan Free (100% sin conexión, cero anuncios)**: Registro de parámetros esenciales (NH3, NO2, NO3, pH, KH, GH, Temp, Salinidad, Ca, Alk, Mg), medidores colorimétricos de zona segura, seguimiento del ciclo del nitrógeno, calculadora de volumen y cambio de agua, y 84+ fichas de especies.
- **Plan Pro (Selector en tiempo real en Ajustes)**: Panel multiacuario, calculadoras de dosificación EI/PPS-Pro y Reef Two-Part, calculadoras de amoniaco libre tóxico y CO2, matriz de compatibilidad, Asesor IA de química e informes PDF/CSV imprimibles.

### Asesor IA de Acuario y Química del Agua
- Impulsado por **Firebase AI Logic (Gemini)** en la variante Play y por reglas heurísticas sin conexión en la variante FOSS. Interpreta tendencias y sugiere cambios de agua y dosis seguras.

### Garantía de Privacidad y Control de Datos
| Función | Estado |
| :--- | :--- |
| **Almacenamiento en la nube** | Ninguno en FOSS; sincronización opcional en Play |
| **Rastreadores / Analíticas** | Ninguno |
| **Cuenta obligatoria** | Ninguna (inicio instantáneo sin conexión) |

Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md) para más detalles.

### Estructura Dual-Flavor
- `foss`: 100% código abierto, cero analíticas, cero GMS/Firebase. Ideal para F-Droid y GitHub Releases.
- `play`: Variante para Google Play con inicio de sesión opcional con Google y sincronización en la nube tras interfaces limpias.

## 🚀 Comandos Rápidos de Compilación

```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
