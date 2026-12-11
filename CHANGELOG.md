# Changelog

## v0.2.0 (2026-12-11)

- **Fix Restart Crash**: Injected `initialState` directly into `VibeEngine` and moved `promoteToForeground()` ahead of state updates in `VibeForegroundService`, fixing the crash when restarting the app with saved non-default settings.
- **Fix Continuous Cutoff**: Enabled hardware-level looping (`repeatIndex = 0`) for `CONTINUOUS`, `PULSE`, and `WAVE` modes combined with a 20-second seamless watchdog refresh, plus a header shortcut to Android battery optimization settings.
- **Visual Redesign & New Icon**: Added generated pale-pink silk background artwork, rose-quartz orb button, real-time mode/intensity/tempo-reactive Compose `Canvas` visualizer, frosted glass control panel, and new rose-quartz adaptive & mipmap launcher icons.
- **README Redesign**: Added centered app logo, hero banner artwork, and CI / Release / Kotlin / Android / Open in VS Code badges.

## v0.1.0 (2026-12-11)

- Initial release with continuous foreground vibration, intensity slider (`0..100%`), 4 modes, tempo scaling, auto-stop timer, UI lock, and GitHub Actions CI/Release.
