# Changelog

## v0.4.0 (2026-12-12)

- **New `ACCENT` (`強調`) Mode**: Added a 5th hardware-looping 15-segment pattern featuring 7 overdrive emphasis strikes (`1.45x` clamped to `255`), crisp `45–110ms` zero-drops, and `30–40%` contrast valleys to eliminate sensory adaptation and maximize impact, paired with a dedicated multi-burst shockwave & radial spike visualizer.
- **Stronger Full-Gain Haptics**: Upgraded API 33+ output to `VibratorManager.vibrate(CombinedVibration.createParallel(effect), USAGE_ALARM)` for parallel multi-actuator drive, strengthened `PERCEPTUAL_GAMMA` from `0.55` to `0.40`, raised `PULSE` duty cycle to `460ms ON / 120ms OFF`, and lifted `RANDOM` amplitude floor to `0.65`.

## v0.3.7 (2026-12-11)

- **Sakura-Pink & Red-Thread Heart App Icon**: Replaced the near-white icon with a luminous sakura-to-rose pink gradient background and a classically proportioned, symmetrical red silk thread heart across the Adaptive Icon foreground, legacy mipmaps (`mdpi`–`xxxhdpi`), and README icon.

## v0.3.6 (2026-12-11)

- **Crisp Crimson Red-Thread Heart App Icon**: Replaced the icon palette with vivid crimson red (`#D91E41`) on luminous porcelain-blush (`#FFFDFD` → `#FCEEF2`), drawn as a smooth $C^1$-continuous single red thread flowing from left edge to right edge through a central heart.
- **English Documentation**: Added `README.en.md` and bilingual language switcher links at the top of `README.md` and `README.en.md`.

## v0.3.5 (2026-12-11)

- **Minimal Heart & Ripple App Icon**: Removed the clock-like dial ticks from the app icon in favor of a mathematically symmetric rose heart centered inside twin concentric blush ripple rings.

## v0.3.4 (2026-12-11)

- **Precision Swiss Dial App Icon**: Replaced the launcher and README icons with a mathematically aligned 24-tick Swiss-minimal blush dial icon featuring uniform stroke weights, exact radial alignment, and clean Adaptive Icon safe-zone spacing.

## v0.3.3 (2026-12-11)

- **Redesigned App Icon**: Replaced the thin-line dial launcher icon with a bold, sculpted rose-blush heart-wave icon sized cleanly for Android Adaptive Icon safe zones, legacy mipmaps, and README.

## v0.3.2 (2026-12-11)

- **Unified IBM Plex Sans JP Typography**: Replaced the mixed `Space Grotesk` + `Zen Kaku Gothic New` pairing with unified `IBM Plex Sans JP` (`Medium` / `SemiBold` / `Bold`) across all text tokens, applied `PlatformTextStyle(includeFontPadding = false)` and `LineHeightStyle(Center, Both)`, and fixed CJK fallback mismatches on mixed Japanese/numeric labels.
- **Dual Language APKs (`ja` & `en`)**: Externalized all UI and notification strings into Android resources and introduced `ja` (Japanese) and `en` (English-only) Gradle product flavors, publishing both `mihyvibe-v0.3.2-ja-debug.apk` and `mihyvibe-v0.3.2-en-debug.apk` via GitHub Actions Release.

## v0.3.1 (2026-12-11)

- **Red-Thread Heart Startup Motion**: Added `StartupMotionOverlay` where two crimson threads enter symmetrically from the left and right edges to weave a heart at the center, revealing the `mihyvibe` title and subtle `by minetan1229` credit before fading into the main dial (tap-to-skip supported).
- **Discreet Author Credits**: Added understated `by minetan1229` attribution across the startup overlay, main screen footer, foreground notification subtext, README, and generated artwork.
- **README Artwork Refresh**: Replaced `docs/assets/hero-banner.jpg` with a full-bleed Swiss-editorial hero banner without empty whitespace and added `docs/assets/modes-overview.jpg` illustrating all 4 vibration waveforms.

## v0.3.0 (2026-12-11)

- **Full-Gain Haptics & Perceptual Gamma**: Switched `AndroidVibratorAdapter` to `VibrationAttributes.USAGE_ALARM` (API 33+) and `AudioAttributes.USAGE_ALARM` + `CONTENT_TYPE_SONIFICATION` (API 26–32) to bypass OS media/touch attenuation. Applied `PERCEPTUAL_GAMMA = 0.55` in `AmplitudeMapper` with `.roundToInt()` scaling, and boosted `PULSE` (`420ms` ON / `160ms` OFF) and `RANDOM` (`200–480ms`, `0.55` amplitude floor, `MIN_SEGMENT_MS = 30ms`).
- **Smooth `sin^2` WAVE Mode & Synchronized Visualizer**: Replaced the 8-step staircase waveform in `PatternGenerator` with a 40-step × `50ms` `sin^2` breathing curve (`0 -> 1.0 -> 0`) plus a `120ms` rest (41 segments, `repeatIndex = 0`), and replaced the 6-petal wave path in `MainScreen` with dual concentric rings synchronized to `sin^2(pi * phase)`.
- **Hallmark Floor UI, Bundled Fonts & Guardrails**: Bundled `Space Grotesk SemiBold` and `Zen Kaku Gothic New Medium/Bold` in `res/font/`, centralized all `TextStyle` and color tokens in `DesignTokens.kt` without `#FFFFFF`/`#000000` (Gate 7a / 48), flattened the layout with `1dp` `HorizontalDivider`s and a Swiss-industrial 48-tick dial visualizer, removed middle-dot (`・`) meta strings and blur glows, and enforced Gate 7a and Gate 48 mechanically in `tools/guard.sh`.
- **Swiss-Minimal Pale-Pink Artwork Refresh**: Replaced background, orb, adaptive/mipmap launcher icons, README app icon, and hero banner with Swiss-minimal pale-pink assets.

## v0.2.0 (2026-12-11)

- **Fix Restart Crash**: Injected `initialState` directly into `VibeEngine` and moved `promoteToForeground()` ahead of state updates in `VibeForegroundService`, fixing the crash when restarting the app with saved non-default settings.
- **Fix Continuous Cutoff**: Enabled hardware-level looping (`repeatIndex = 0`) for `CONTINUOUS`, `PULSE`, and `WAVE` modes combined with a 20-second seamless watchdog refresh, plus a header shortcut to Android battery optimization settings.
- **Visual Redesign & New Icon**: Added generated pale-pink silk background artwork, rose-quartz orb button, real-time mode/intensity/tempo-reactive Compose `Canvas` visualizer, frosted glass control panel, and new rose-quartz adaptive & mipmap launcher icons.
- **README Redesign**: Added centered app logo, hero banner artwork, and CI / Release / Kotlin / Android / Open in VS Code badges.

## v0.1.0 (2026-12-11)

- Initial release with continuous foreground vibration, intensity slider (`0..100%`), 4 modes, tempo scaling, auto-stop timer, UI lock, and GitHub Actions CI/Release.
