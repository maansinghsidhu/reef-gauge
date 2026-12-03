# リーフゲージ (ReefGauge) — アクアリウム水質記録・添加計算アプリ

> **言語:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **日本語** | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**リーフゲージ (ReefGauge)** (`io.appfactory.reefgauge`) は、海水サンゴ水槽や水草レイアウト水槽の飼育者向けに作られたオフラインファーストのAndroidアプリです。水質記録、窒素循環モニタリング、肥料・添加剤計算を完全なプライバシーと課金ウォールなしで利用できます。

## ✨ 主な機能とアーキテクチャ

### Free vs. Pro（設定画面のトグルで体験可能）
- **Freeプラン（100%オフライン・広告ゼロ）**: 11項目の水質記録（NH3, NO2, NO3, pH, KH, GH, 水温, 比重, Ca, Alk, Mg）、比色セーフゾーンゲージ、窒素循環トラッカー、水量・水換え計算機、84種以上の生体図鑑。
- **Proプラン（設定からプレビュー切替可能）**: 複数水槽ダッシュボード、水草EI/PPS-Pro＆リーフ2剤添加計算、遊離アンモニア(NH3)＆CO2計算、混泳相性マトリックス、AI水質アドバイザー、PDF/CSV出力。

### AI アクアスケープ・水質アドバイザー
- Play版では **Firebase AI Logic (Gemini)**、FOSS版ではオフライン推論ルールを使用し、水質傾向に応じた安全な水換え・添加策を提案します。

### プライバシー保証
| 項目 | 状態 |
| :--- | :--- |
| **クラウド保存** | FOSS版はなし / Play版は任意同期 |
| **トラッカー・解析** | なし |
| **必須アカウント** | なし（即座にオフライン起動） |

詳細は [PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md) をご覧ください。

### ビルドコマンド
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
