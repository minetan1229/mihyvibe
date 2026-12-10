# mihyvibe (v0.1.0)

Android 向け連続・自動バイブレーションコントローラー（強さリアルタイム変更・バックグラウンド常駐対応）。

## 主な機能

- **ワンタップ開始／停止**: 起動時は停止状態。中央の大型ボタンで稼働を開始し、明示停止（または自動停止タイマー到達）まで継続します。
- **バックグラウンド継続**: Foreground Service + `PARTIAL_WAKE_LOCK` + 定期チャンク再投入により、画面オフや他アプリ操作中も稼働を維持します。常駐通知から1タップで停止可能です。
- **リアルタイム強度調整**: `0%〜100%`（Android `0..255`）スライダーと `25% / 50% / 75% / 100%` プリセット。非対応端末では自動で警告表示＋ON/OFF動作へフォールバックします。
- **4モード × 3段階テンポ**: 連続（`CONTINUOUS`）・パルス（`PULSE`）・波（`WAVE`）・ランダム（`RANDOM`）と、`遅 / 標準 / 速` のリズム速度切替。
- **自動停止タイマー＆誤操作ロック**: デフォルト無制限のまま、`15m / 30m / 60m` の安全タイマー、ヘッダーの誤操作ロック、前回設定の自動記憶を搭載。
- **UI**: `Nutlope/hallmark` の Floor 原則に沿った薄ピンク（Soft Tactile Blush）の1画面完結 UI。

## 検証・リリース

```bash
bash tools/guard.sh
./gradlew :domain:test
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

`v0.1.0` タグを push すると `.github/workflows/release.yml` が検証を通過した APK と `SHA256SUMS.txt` を GitHub Releases へ自動公開します。

```bash
git push -u origin main
git push origin v0.1.0
```
