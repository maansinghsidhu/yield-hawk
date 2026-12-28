# プライバシーポリシー — YieldHawk

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (英国バーミンガム クイーンズヘッドロード 89)  
**サポート連絡先:** maanindersinghsidhu@gmail.com  

## 1. ローカルファーストの分析データ
YieldHawkは、物件データ、リフォーム項目、設定をAndroid RoomおよびDataStoreを使用してデバイス上にローカル保存します。すべての計算やストレステストはオフラインで動作します。

## 2. オプションのクラウド同期 &amp; Googleサインイン
YieldHawk ProでGoogleサインインを選択した場合、Firebase Authenticationを通じて認証され、データはCloud Firestoreのプライベートなユーザー専用パスに同期されます。お客様の財務データを第三者に販売・共有することはありません。

## 3. オプションのGemini AIアナライザー
**物件情報を分析**を明示的にタップした場合、貼り付けられたテキストや見積書写真は、前提条件の抽出の目的でのみFirebase AI Logic (`gemini-2.5-flash`) を介して処理されます。

## 4. 権限 &amp; 広告
YieldHawkにはサードパーティの広告SDKは含まれておらず、機密性の高い権限は要求しません。

## 5. データ削除
アプリ内でいつでも個別の案件を削除したり、Androidの設定からアプリストレージをクリアしたりすることができます。
