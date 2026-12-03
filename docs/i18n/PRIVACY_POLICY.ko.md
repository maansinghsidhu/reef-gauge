# 리프게이지 (ReefGauge) — 개인정보 처리방침

**최종 업데이트:** 2026-12-03 · **패키지 ID:** `io.appfactory.reefgauge`

> **언어:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | **한국어** | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 로컬 우선 설계
리프게이지는 어항 프로필, 수질 검사 기록, 관리 일정 및 생물 목록을 기기 내 Room 데이터베이스와 DataStore에 **100% 로컬 저장**합니다.

## 2. 광고 및 추적기 제로
광고 SDK, 행동 분석 도구 또는 제3자 추적 라이브러리를 전혀 포함하지 않습니다.

## 3. 오픈소스 오프라인 모드 (`foss` 빌드)
`foss` 빌드(F-Droid, IzzyOnDroid, GitHub Releases 배포)는 Firebase, GMS, 클라우드 계정 없이 엄격히 오프라인으로 동작합니다.

## 4. 선택적 클라우드 동기화 (`play` 빌드)
로그인은 전적으로 선택 사항입니다. Google Play 버전에서 로그인하면 격리된 전용 Firestore(`reef-gauge`)에만 어항 데이터가 동기화됩니다. **설정**에서 언제든 로그아웃하거나 계정을 영구 삭제할 수 있습니다.

## 5. 로컬 제어 및 데이터 이동성
**설정**에서 전체 DB를 JSON으로 내보내기/복원하고, PDF/CSV 보고서를 로컬로 생성하며, 캐시를 한 번에 비울 수 있습니다.

## 6. 면책 조항
계산기, 물잡이 판정, 호환성 점수, AI 조언은 참고용 정보입니다. 투여 전 반드시 보정된 시약 키트나 비중계로 확인하세요.
