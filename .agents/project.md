# Project Specification — mihyvibe (MVP v1.1)

## 1. Product Goal

Android application that runs continuous or automated vibration patterns until explicitly stopped, with real-time intensity control and background persistence.

## 2. Functional Requirements

- **FR-1 One-Tap Start/Stop**: Launch in `IDLE`. One tap on the primary control transitions to `RUNNING` and continues indefinitely until stopped.
- **FR-2 Continuous Background Operation**: Keep running with screen off or app backgrounded via `ForegroundService` + `PARTIAL_WAKE_LOCK` + periodic chunk re-submission to avoid OS continuous-vibration cutoffs.
- **FR-3 Real-Time Intensity Control**: Slider `0%..100%` mapped to Android amplitude `0..255` (minimum active amplitude `1` while `RUNNING` when intensity > 0%). Changes apply immediately to the active vibration.
- **FR-4 Modes (Live-Switchable)**:
  - `CONTINUOUS`: Constant vibration at selected intensity.
  - `PULSE`: Periodic ON/OFF rhythm at selected intensity.
  - `WAVE`: Smooth triangular rise/fall up to selected intensity.
  - `RANDOM`: Randomized interval and amplitude bounded by selected intensity.
- **FR-5 Notification Stop Action**: Ongoing Foreground Service notification exposes a one-tap `Stop` action usable from the lock screen or notification shade.
- **FR-6 Amplitude Fallback Notice**: When `hasAmplitudeControl() == false`, display a clear in-app notice and fall back to ON/OFF vibration (`DEFAULT_AMPLITUDE`).

## 3. UI Design Specification (Hallmark Floor + Soft Tactile Blush)

- **Tone**: Soft Tactile Blush — matte pale-pink instrument with high-contrast deep plum-charcoal ink.
- **Color Tokens** (all declared exclusively in `app/src/main/java/com/minetan1229/mihyvibe/ui/theme/DesignTokens.kt`):
  - `Canvas`: `#FDF4F6` (matte pale pink background)
  - `SurfaceMuted`: `#F5E3E8` (recessed control surface)
  - `BorderHairline`: `#E6CBD2` (1dp structural hairline)
  - `InkPrimary`: `#2B1C22` (WCAG AAA contrast on `Canvas`)
  - `InkSecondary`: `#6E555E` (secondary labels)
  - `AccentRose`: `#C94A6A` (active state, primary running button, slider active track)
  - `AccentOnRose`: `#FFFFFF` (text/icon on `AccentRose`)
  - `WarningSurface`: `#FBEAE2` / `WarningInk`: `#7A341E` (unsupported-amplitude banner)
- **Hallmark Floor Constraints**:
  - Zero literal `Color(0x...)` outside `DesignTokens.kt`.
  - No purple-to-blue gradients, no nested cards, no emoji icons, no decorative eyebrows, no decorative status dots, no fake metrics.
  - Single-screen layout with no vertical scrolling required on standard phone viewports.
  - Respect system reduced-motion settings.

## 4. Architecture (2-Module Separation)

- `:domain` (Pure Kotlin JVM module, zero Android SDK imports):
  - `VibeModels.kt`: `VibeMode`, `VibeState`, `VibeChunk`, `AmplitudeCapability`
  - `AmplitudeMapper.kt`: `0..100%` to `0..255` mapping and capability normalization
  - `PatternGenerator.kt`: Deterministic chunk generation for all 4 modes (injected `Random`)
  - `VibeEngine.kt`: State transitions and chunk-refresh loop (injected `VibratorOutput` and `ChunkScheduler`)
- `:app` (Android Kotlin + Jetpack Compose, `minSdk = 26`, `targetSdk = 35`):
  - `platform/AndroidVibratorAdapter.kt`: `VibratorManager` (API 31+) / `Vibrator` (API 26-30) adapter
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
