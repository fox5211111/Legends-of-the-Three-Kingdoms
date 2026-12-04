# 三国殺 — 非公式 Android WebView クライアント

**Kotlin と Jetpack Compose で開発した、三国殺の公式ブラウザーゲーム向け Android WebView ラッパーです。** 横画面・没入型表示での個人利用と学習を目的としています。

> **非公式プロジェクトです。** ゲームの運営会社・権利者との提携、承認、協力関係はありません。ゲームサーバーやオフライン版を提供するものではありません。

**ドキュメント：** [English](../../README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko-KR.md) · [Español](README.es-ES.md) · [Français](README.fr-FR.md)

## APK のダウンロード

[GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal) の **Assets** 欄から、個人利用向けプレリリースの APK をダウンロードできます。

## プロジェクト概要

| 項目 | 内容 |
| --- | --- |
| アプリ名 | 三国殺（SanGuoSha） |
| 種別 | 非公式 Android WebView ラッパー |
| 技術 | Kotlin、Jetpack Compose、Material 3 |
| Web エンジン | Android System WebView |
| 公式サイト | [www.sanguosha.com](https://www.sanguosha.com/) |
| 対応最小バージョン | Android 7.0（API 24） |
| 現在のバージョン設定 | `versionName = "1.0"`、`versionCode = 1` |
| アプリ ID | `com.aistudio.sanguosha.webapp` |

## 主な機能

- **公式 Web ゲームへのアクセス：** WebView で公式サイトを開き、外部リンクは必要に応じて Android に渡します。
- **横画面・全画面表示：** ゲーム用の没入型画面。
- **Fox 起動画面：** 動画と再生失敗時のフォールバック表示。
- **免責事項と設定：** 初回表示および「次回から表示しない」のローカル保存。
- **セッション補助：** Cookie、DOM Storage、標準キャッシュに対応。ただしログイン維持はサイト側の動作にも依存します。
- **ライフサイクル管理：** バックグラウンド移行時の WebView タイマーと HTML `<audio>` / `<video>` の一時停止・再開を試みます。Web Audio や iframe 内のすべての音声を制御する保証はありません。
- **エラー処理：** ネットワーク、SSL 証明書、Renderer プロセス終了を区別。
- **Renderer 復旧：** 対応 Android で無効になった WebView を破棄し、ユーザーの「再読み込み」操作で新しいセッションを作成。
- **戻る操作：** WebView 履歴への移動と、ルート画面での 2 回押しによる終了確認。

**注意：** Renderer の異常終了後に再読み込みすると、未保存の対局状態が失われる場合があります。

## 実装構成

単一の `MainActivity`、Compose の画面遷移、`AndroidView` 内の `WebView` を使用します。`WebViewLifecycleCoordinator` がライフサイクルと JS コールバックを管理し、`GameWebViewSessionManager` がセッション ID とエラー・復旧状態を管理します。JUnit と Robolectric によるテストがあり、Roborazzi も導入されています。

主要ファイル：`MainActivity.kt`、`ui/screens/GameScreen.kt`、`FoxStartupScreen.kt`、`DisclaimerScreen.kt`、`ui/components/ErrorOverlay.kt`、`WebViewLifecycleCoordinatorTest.kt`。

## ビルドと実行

1. Android Studio と互換性のある Android SDK、JDK、Gradle を用意します。
2. リポジトリを取得します。

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. Android Studio で開いて Gradle を同期します。
4. ローカル Debug 署名設定を確認します。
5. USB デバッグを有効にした Android 7.0 以降の端末で **Debug** 版を実行します。公式サイトへのインターネット接続が必要です。

macOS/Linux または対応するシェル：

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows：** 現在のリポジトリには `gradlew` がありますが `gradlew.bat` はありません。Android Studio の Gradle タスクなどをご利用ください。

**署名：** Debug ビルドはリポジトリ直下の `debug.keystore` を参照しますが、鍵ファイルは Git に含まれていません。新しい環境ではローカル設定が必要な場合があります。同じアプリに上書きインストールするには、アプリ ID と署名証明書を維持してください。鍵やパスワードをコミットしないでください。

本リポジトリは主に個人利用向けの **Debug ビルド**を対象としています。

## 開発履歴と制限

| 段階 | 内容 |
| --- | --- |
| 1 | WebView ライフサイクル、音声、リソース解放 |
| 2 | 未使用の Gradle 依存関係を削減 |
| 3A | OPPO K13 Turbo での実機動作とメモリ観測 |
| 3B | Renderer 異常終了への対応、セッション分離、再試行 |

フェーズ 2 のローカル比較では Debug APK が約 **21.72 MiB → 16.04 MiB**（約 **26.12%** 減）でした。環境ごとのファイルサイズを保証するものではありません。実機試験は単一端末での結果です。

確認した基準コミット：[`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa)。

公式サイト、ネットワーク、Android System WebView に依存します。`onRenderProcessGone()` は API 26 以降の機能であり、API 24–25 では同じ復旧処理を利用できません。

**言語切り替えは GitHub ドキュメントのみを対象とし、Android アプリの UI 自体を多言語化したものではありません。**

**免責事項：** 本プロジェクトは三国殺の公式アプリではなく、権利者・運営者とは無関係です。ゲームの商標・画像・Web コンテンツ等の権利は各権利者に帰属します。公式サイトの利用条件および適用法令を守ってください。現時点でリポジトリに `LICENSE` はなく、公開ソースであることは再配布許諾を意味しません。
