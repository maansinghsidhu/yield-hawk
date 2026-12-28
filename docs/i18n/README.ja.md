# YieldHawk — 収益不動産・BRRRR分析ターミナル

**YieldHawk** (`com.northfield.yieldhawk`) は、Jetpack ComposeとMaterial 3で構築されたオフラインファーストのAndroid向け不動産投資分析ターミナルです。圏外の地下室での物件内覧時でも、キャップレート、Cash-on-Cash利回り、BRRRR借換キャッシュアウト、DSCR比率をその場でストレステストできます。

## 主な機能
- **金利 vs 買付価格 2D感応度マトリクス:** 安全（`>= 1.25x` DSCR）、要注意（`1.00–1.24x`）、危険（`< 1.00x`）の各ゾーンを色分け表示するインタラクティブなCanvasマトリクス。
- **完全なBRRRR &amp; 債務エンジン:** NOI、キャップレート、Cash-on-Cash利回り、DSCR、借換キャッシュアウト（`ARV * LTV - (購入 + リフォーム + 保持費用)`）、物件に残る自己資金、5年返済スケジュールを計算。
- **オフラインリフォーム見積もり:** 屋根、HVAC、キッチン、バスルーム、床材などの工事項目をオフラインで管理。
- **ネイティブAndroidスーパーパワー:** 共有インテント（`ACTION_SEND`）による物件情報の取り込み、上位3件を表示するGlanceホーム画面ウィジェット。
- **YieldHawk Pro (Google Play Billing v8):** Gemini 2.5 FlashによるAI抽出、PDF投資メモ作成、4物件比較、クラウド同期をアンロック。

## プライバシー &amp; オフラインファースト保証
すべての計算、ストレステスト、リフォーム見積もり、およびローカルRoomストレージは、広告や強制ログインなしで100%オフラインで動作します。

## ソースコードからのビルド
```bash
./gradlew assembleDebug testDebugUnitTest
```
