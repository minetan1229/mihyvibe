# Changelog

## v0.1.0 (2026-12-11)

- **Core**: Continuous background vibration via `ForegroundService` (`specialUse`) + `PARTIAL_WAKE_LOCK` + periodic chunk re-submission.
- **Intensity**: Real-time `0%..100%` slider (`0..255` Android amplitude) with `25% / 50% / 75% / 100%` presets and `hasAmplitudeControl() == false` fallback banner.
- **Modes & Tempo**: `CONTINUOUS`, `PULSE`, `WAVE`, and `RANDOM` modes with live tempo scaling (`SLOW` / `NORMAL` / `FAST`).
- **Safety & Comfort**: Default unlimited operation plus optional `15m / 30m / 60m` auto-stop timer, accidental-touch UI lock, notification Stop action, and `SharedPreferences` setting persistence.
- **UI**: Single-screen matte pale-pink (`Soft Tactile Blush`) Jetpack Compose UI following `Nutlope/hallmark` Floor constraints.
- **Governance & CI**: `AGENTS.md` (read-only), `.agents/` 4-split, `tools/guard.sh`, GitHub Actions CI (`ci.yml`), and tag-driven GitHub Release workflow (`release.yml`).
