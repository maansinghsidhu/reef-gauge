# 리프게이지 (ReefGauge) — 어항 수질 추적 및 투여량 계산기

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | **한국어** | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**리프게이지 (ReefGauge)** (`io.appfactory.reefgauge`)는 해수 리프 및 담수 수초 어항 사육자를 위한 오프라인 우선 Android 앱입니다. 구독 장벽과 개인정보 유출 없이 수질 측정값을 기록하고, 질소 순환을 추적하며, 비료 및 첨가제 투여량을 계산하세요.

## ✨ 주요 기능 및 아키텍처

### 무료 vs. Pro 티어 (설정에서 전환 테스트 가능)
- **무료 티어 (100% 오프라인, 광고 없음)**: 핵심 11개 항목 기록(NH3, NO2, NO3, pH, KH, GH, 수온, 염분비중, Ca, Alk, Mg), 비색 안전 구간 게이지, 물잡이(질소 순환) 추적기, 수량 및 환수 계산기, 84종 이상 생물 가이드.
- **Pro 티어 (설정에서 미리보기 전환)**: 다중 어항 대시보드, 수초 EI/PPS-Pro 및 리프 2-Part 투여량 계산기, 독성 유리 암모니아(NH3) & CO2 드롭체커, 생물 합사 매트릭스, AI 어드바이저, PDF/CSV 보고서 출력.

### AI 아쿠아스케이프 및 수질 화학 어드바이저
- Play 버전에서는 **Firebase AI Logic (Gemini)** 를, FOSS 버전에서는 결정론적 오프라인 휴리스틱 규칙을 사용합니다.

### 개인정보 보호 보장
| 항목 | 상태 |
| :--- | :--- |
| **클라우드 저장소** | FOSS 없음 / Play 선택적 동기화 |
| **추적기 / 분석 SDK** | 없음 |
| **필수 계정** | 없음 (즉시 오프라인 실행) |

자세한 내용은 [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)를 확인하세요.

### 빌드 명령어
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
