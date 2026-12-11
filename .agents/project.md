# Project Specification — mihyvibe (v0.3.0)

## 1. Product Goal

Android application that runs continuous or automated vibration patterns until explicitly stopped, with real-time intensity control and background persistence.

## 2. Functional Requirements

- **FR-1 One-Tap Start/Stop**: Launch in `IDLE`. One tap on the primary control transitions to `RUNNING` and continues indefinitely until stopped.
- **FR-2 Continuous Background Operation**: Keep running with screen off or app backgrounded via `ForegroundService` + `PARTIAL_WAKE_LOCK` + hardware looping with periodic watchdog refresh to avoid OS continuous-vibration cutoffs.
- **FR-3 Real-Time Intensity Control**: Slider `0%..100%` mapped to Android amplitude `0..255` via perceptual gamma correction (`PERCEPTUAL_GAMMA = 0.55`, minimum active amplitude `1` while `RUNNING` when intensity > 0%). Changes apply immediately to the active vibration.
- **FR-4 Modes (Live-Switchable)**:
  - `CONTINUOUS`: Constant vibration at selected intensity.
  - `PULSE`: Periodic ON/OFF rhythm (`420ms` ON / `160ms` OFF, 4 cycles) at selected intensity.
  - `WAVE`: Smooth 40-step × `50ms` `sin^2` breathing curve (`0 -> 1.0 -> 0`) plus `120ms` rest (41 segments, `repeatIndex = 0`).
  - `RANDOM`: Randomized interval (`200..480ms`) and boosted amplitude (`0.55..1.00`) bounded by selected intensity.
- **FR-5 Notification Stop Action**: Ongoing Foreground Service notification exposes a one-tap `Stop` action usable from the lock screen or notification shade.
- **FR-6 Amplitude Fallback Notice**: When `hasAmplitudeControl() == false`, display a clear in-app notice and fall back to ON/OFF vibration (`DEFAULT_AMPLITUDE`).

## 3. UI Design Specification (Hallmark Floor + Soft Tactile Blush)

- **Tone**: Soft Tactile Blush — matte pale-pink Swiss-industrial instrument with high-contrast deep plum-charcoal ink.
- **Color & Typography Tokens** (all declared exclusively in `app/src/main/java/com/minetan1229/mihyvibe/ui/theme/DesignTokens.kt`):
  - `Canvas`: `#FDF4F6` (matte pale pink background)
  - `Surface`: `#FFF7F9` (flat control surface)
  - `SurfaceMuted`: `#F5E3E8` (recessed surface)
  - `BorderHairline`: `#E6CBD2` (1dp structural hairline)
  - `InkPrimary`: `#2B1C22` (WCAG AAA contrast on `Canvas`)
  - `InkSecondary`: `#6E555E` (secondary labels)
  - `AccentRose`: `#C94A6A` (active state, primary running button, slider active track)
  - `AccentOnRose`: `#FFF7F9` (warm blush-white text/icon on `AccentRose`)
  - `WarningSurface`: `#FBEAE2` / `WarningInk`: `#7A341E` (unsupported-amplitude banner)
  - Bundled fonts in `app/src/main/res/font/`: `space_grotesk_semibold.ttf`, `zen_kaku_medium.ttf`, `zen_kaku_bold.ttf`
- **Hallmark Floor Constraints (Gate 1, 4, 7a, 29, 48, 63)**:
  - Zero `#FFFFFF` / `#000000` in `DesignTokens.kt` (Gate 7a).
  - Zero literal `Color(0x...)` or `fontSize =` outside `DesignTokens.kt` (Gate 48).
  - Flat hierarchy with `1dp` `HorizontalDivider`s, Swiss-industrial 48-tick dial visualizer, no nested cards, no blur glows, no middle-dot (`・`) meta strings, no emoji icons.
  - Single-screen layout with no vertical scrolling required on standard phone viewports.

## 4. Architecture (2-Module Separation)

- `:domain` (Pure Kotlin JVM module, zero Android SDK imports):
  - `VibeModels.kt`: `VibeMode`, `VibeState`, `VibeChunk`, `AmplitudeCapability`
  - `AmplitudeMapper.kt`: `0..100%` to `0..255` gamma-corrected mapping and capability normalization
  - `PatternGenerator.kt`: Deterministic chunk generation for all 4 modes (injected `Random`)
  - `VibeEngine.kt`: State transitions and chunk-refresh loop (injected `VibratorOutput` and `ChunkScheduler`)
- `:app` (Android Kotlin + Jetpack Compose, `minSdk = 26`, `targetSdk = 35`):
  - `platform/AndroidVibratorAdapter.kt`: `VibratorManager` (API 31+) / `Vibrator` (API 26-30) adapter with `USAGE_ALARM` full-gain attributes
  - `platform/VibeForegroundService.kt`: Foreground notification, `PARTIAL_WAKE_LOCK`, Stop action intent
  - `ui/theme/DesignTokens.kt` & `ui/MainScreen.kt`: Hallmark Soft Tactile Blush UI

## 5. Locked Verification Commands & Pass Criteria (Rule 3)

Do not relax these criteria after implementation starts:

| Gate | Command | Pass Criterion |
|---|---|---|
| Static Guard | `bash tools/guard.sh` | exit code `0`, `0` violations |
| Domain Unit Tests (fast) | `./gradlew :domain:test` | exit code `0`, 100% tests pass |
| Android Unit Tests | `./gradlew :app:testDebugUnitTest` | exit code `0`, 100% tests pass |
| Android Lint | `./gradlew :app:lintDebug` | exit code `0`, `0` fatal errors |
| Debug APK Build | `./gradlew :app:assembleDebug` | exit code `0`, APK file generated |
