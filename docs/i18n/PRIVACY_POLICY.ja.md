# リーフゲージ (ReefGauge) — プライバシーポリシー

**最終更新日:** 2026-12-03 · **パッケージID:** `io.appfactory.reefgauge`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | **日本語** | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. ローカルファースト設計
リーフゲージは水槽プロフィール、水質検査記録、メンテナンス予定、生体リストを端末内のRoomデータベースおよびDataStoreに **100%ローカル保存** します。

## 2. 広告ゼロ・トラッカーゼロ
広告SDK、行動解析、サードパーティのトラッキングライブラリを一切含みません。

## 3. オープンソース・オフラインモード（`foss`版）
`foss`ビルド（F-Droid、IzzyOnDroid、GitHub Releases配布）はFirebaseやGMS、クラウドアカウントに一切依存せず完全オフラインで動作します。

## 4. 任意クラウド同期（`play`版）
サインインは完全に任意です。Google Play版でGoogleまたはメールでサインインした場合のみ、隔離された専用Firestore（`reef-gauge`）へ水槽データが同期されます。**設定**からいつでもログアウトまたはアカウントの完全削除が可能です。

## 5. ローカル管理とデータポータビリティ
**設定**から全データのJSON書き出し・復元、PDF/CSVレポート出力、一時キャッシュ消去をいつでも実行できます。

## 6. アクアリウム管理に関する免責事項
計算機、立ち上げ判定、相性スコア、AI助言は参考情報です。添加前には必ず校正済みの試薬や比重計で数値を確認してください。
