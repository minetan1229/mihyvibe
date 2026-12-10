# mihyvibe

Android 向け連続・自動バイブレーションコントローラー（強さリアルタイム変更・バックグラウンド常駐対応）。

## 主な機能

- **ワンタップ開始／停止**: 起動時は停止状態。中央の大型ボタンで稼働を開始し、停止するまで継続します。
- **バックグラウンド継続**: Foreground Service + `PARTIAL_WAKE_LOCK` + 定期チャンク再投入により、画面オフや他アプリ操作中も稼働を維持します。常駐通知から1タップで停止可能です。
- **リアルタイム強度調整**: `0%〜100%`（Android `0..255`）を稼働中に即時反映。非対応端末では自動で警告表示＋ON/OFF動作へフォールバックします。
- **4つの自動パターン**: 連続（`CONTINUOUS`）・パルス（`PULSE`）・波（`WAVE`）・ランダム（`RANDOM`）。
- **UI**: `Nutlope/hallmark` の Floor 原則に沿った薄ピンク（Soft Tactile Blush）の1画面完結 UI。

## 検証コマンド

```bash
bash tools/guard.sh
./gradlew :domain:test
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

詳細は `AGENTS.md` および `.agents/` 配下を参照してください。
