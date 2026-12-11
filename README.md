<div align="center">

<img src="docs/assets/app-icon.png" width="112" height="112" alt="mihyvibe app icon" />

# mihyvibe

**Android 向け 連続・自動バイブレーションコントローラー**
*Soft Tactile Blush UI × リアルタイム波紋ビジュアライザー × バックグラウンド常駐*

[![CI](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml)
[![Release](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml)
[![Latest Release](https://img.shields.io/github/v/release/minetan1229/mihyvibe?color=C94A6A&label=Release)](https://github.com/minetan1229/mihyvibe/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-C94A6A?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Open in Visual Studio Code](https://img.shields.io/static/v1?logo=visualstudiocode&label=&message=Open%20in%20Visual%20Studio%20Code&labelColor=2c2c32&color=007acc&logoColor=007acc)](https://open.vscode.dev/minetan1229/mihyvibe)

<br />

<img src="docs/assets/hero-banner.jpg" width="100%" alt="mihyvibe rose-quartz haptic ripple banner" />

</div>

---

## 特徴

- **見て楽しいインタラクティブ UI**: 薄ピンクのシルクアート背景と中央のローズクォーツ球オーブが、強度・パターン・テンポに合わせてリアルタイムに脈動し、波紋・衝撃波・オーロラ波・スパークル粒子を描画します。
- **途切れにくい連続バックグラウンド稼働**: `ForegroundService` (`specialUse`) + 有期限更新 `PARTIAL_WAKE_LOCK` + ハードウェアネイティブ無限ループ（`repeat = 0`）+ 20秒ウォッチドッグ再投入により、画面オフや連続使用時の自動打ち切りを防ぎます。
- **リアルタイム強度＆パターン制御**: `0%〜100%`（Android `0..255`）のスライダー＆プリセット（`25% / 50% / 75% / 100%`）、4モード（`連続` / `パルス` / `波` / `ランダム`）、3段階テンポ（`遅` / `標準` / `速`）を稼働中に即時反映します。
- **安全・快適機能**: デフォルト無制限のまま `15m / 30m / 60m` 自動停止タイマー、画面回転でも外れない誤操作ロック、常駐通知からのワンタップ停止、端末のバッテリー最適化設定へのショートカット、前回設定の自動記憶を搭載。

## インストール

[GitHub Releases](https://github.com/minetan1229/mihyvibe/releases/latest) から最新の `mihyvibe-v*-debug.apk` をダウンロードして Android 端末にインストールしてください。

> **長時間連続稼働のヒント**: 端末の省電力機能でバックグラウンド停止される場合は、アプリ右上の **「停止防止」** から `mihyvibe` のバッテリー最適化を「制限なし」に設定してください。

## アーキテクチャ

```text
mihyvibe/
├── domain/     # Pure Kotlin (JVM) — 状態遷移・強度マッピング・波形生成・タイマー（Android依存ゼロ）
├── app/        # Android (Kotlin + Jetpack Compose) — VibratorManager・ForegroundService・ビジュアライザーUI
├── tools/      # 機械検知ガード (guard.sh) および AGENTS.md 保護フック
└── .agents/    # 設計ルール・要件・設計根拠・コマンドリファレンス
```

## ローカル検証・ビルド

```bash
bash tools/guard.sh
./gradlew :domain:test
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```
