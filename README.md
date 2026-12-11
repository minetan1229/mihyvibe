<div align="center">

<img src="docs/assets/app-icon.png" width="96" height="96" alt="mihyvibe app icon" />

# mihyvibe

**Android 向け 連続・自動バイブレーションコントローラー**  
*Swiss-Minimal Soft Tactile Blush UI × 48目盛りダイヤル × フルゲイン駆動*  
<sub>crafted by <a href="https://github.com/minetan1229">minetan1229</a></sub>

[![CI](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml)
[![Release](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml)
[![Latest Release](https://img.shields.io/github/v/release/minetan1229/mihyvibe?color=C94A6A&label=Release)](https://github.com/minetan1229/mihyvibe/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-C94A6A?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Open in Visual Studio Code](https://img.shields.io/static/v1?logo=visualstudiocode&label=&message=Open%20in%20Visual%20Studio%20Code&labelColor=2c2c32&color=007acc&logoColor=007acc)](https://open.vscode.dev/minetan1229/mihyvibe)

<br />

<img src="docs/assets/hero-banner.jpg" width="100%" alt="mihyvibe Swiss-minimal 48-tick haptic dial hero banner by minetan1229" />

</div>

## 特徴

- **赤い糸のハート起動モーション**: アプリ起動時に画面両脇から2本の赤い糸が伸びて中央でハートを結び、`mihyvibe` のタイトルとともにメイン画面へシームレスに遷移します（タップでスキップ可能）。
- **フルゲイン駆動＆体感ガンマ補正**: API 33+ で `VibrationAttributes.USAGE_ALARM`、API 26–32 で `AudioAttributes.USAGE_ALARM` + `CONTENT_TYPE_SONIFICATION` を使用し、OS のメディア/タッチ減衰なしで駆動。`PERCEPTUAL_GAMMA = 0.55` により中〜高強度の体感を底上げしています。
- **Hallmark Floor 準拠の薄ピンク UI**: `Space Grotesk` + `Zen Kaku Gothic New` フォントを同梱し、純白・純黒を排除した薄ピンク系トーン、1dp の `HorizontalDivider`、スイス・インダストリアル調の 48目盛りダイヤルで構成しています。
- **途切れにくいバックグラウンド連続稼働**: `ForegroundService` (`specialUse`) + 有期限更新 `PARTIAL_WAKE_LOCK` + ハードウェアネイティブ無限ループ（`repeat = 0`）+ 20秒ウォッチドッグ再投入で連続稼働を維持します。

## 4つの振動モード

<div align="center">
<img src="docs/assets/modes-overview.jpg" width="100%" alt="mihyvibe 4 vibration modes overview: CONTINUOUS, PULSE, WAVE sin^2, RANDOM" />
</div>

| モード | 波形仕様 |
|---|---|
| **連続 (`CONTINUOUS`)** | 選択強度で一定出力を維持するハードウェア連続ループ（`repeatIndex = 0`）。 |
| **パルス (`PULSE`)** | `420ms` ON / `160ms` OFF × 4 サイクルのリズミカルな断続波形（テンポ連動）。 |
| **波 (`WAVE`)** | 40段階 × `50ms` の $\sin^2$ 呼吸カーブ（`0 -> 1.0 -> 0`）+ `120ms` 休止（計41セグメント）。UI の2重同心円リングも $\sin^2(\pi \cdot \text{phase})$ に同期。 |
| **ランダム (`RANDOM`)** | `200ms–480ms` 間隔、強度下限 `55%` 以上の有機的なランダムパルス。 |

## インストール

[GitHub Releases](https://github.com/minetan1229/mihyvibe/releases/latest) から最新の `mihyvibe-v*-debug.apk` をダウンロードして Android 端末にインストールしてください。

> **長時間連続稼働のヒント**: 端末の省電力機能でバックグラウンド停止される場合は、アプリ右上の **「停止防止」** から `mihyvibe` のバッテリー最適化を「制限なし」に設定してください。

## アーキテクチャ

```text
mihyvibe/
├── domain/     # Pure Kotlin (JVM) — 状態遷移・ガンマ補正・sin^2波形生成・タイマー（Android依存ゼロ）
├── app/        # Android (Kotlin + Jetpack Compose) — VibratorAdapter・ForegroundService・起動モーション・48目盛りダイヤルUI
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

<div align="right">
<sub>© minetan1229 · mihyvibe</sub>
</div>
