# Technical Reference (`WHY:` Decisions)

## 1. Pure Kotlin `:domain` Module Separation
- **WHY**: Separating `:domain` as a pure JVM module enforces Rule 1 (I/O separation) at compile time and satisfies Rule 11 (fast feedback) because `./gradlew :domain:test` runs in seconds without Android SDK or emulator overhead.

## 2. Periodic Chunk Re-Submission for Endless Vibration
- **WHY**: Several Android OEMs (Samsung, Xiaomi, Pixel power policies) terminate single indefinite `createWaveform(..., repeat = 0)` calls after a few minutes or during Doze. Re-submitting chunks via a 20-second watchdog refresh from `VibeForegroundService` with a `PARTIAL_WAKE_LOCK` prevents silent cutoffs and lets live intensity/mode updates take effect immediately.

## 3. API 26–35 Vibrator Compatibility & Full-Gain Attributes
- **WHY**: `Context.VIBRATOR_SERVICE` is deprecated in API 31 in favor of `VibratorManager`. Encapsulating the branch inside `AndroidVibratorAdapter` keeps callers version-agnostic (Rule 13).
- **WHY**: Using `VibrationAttributes.USAGE_ALARM` (API 33+) and `AudioAttributes.USAGE_ALARM` + `CONTENT_TYPE_SONIFICATION` (API 26–32) bypasses OS media/touch haptic attenuation and drives the motor at full hardware gain.
- **WHY**: API 33+ requires `POST_NOTIFICATIONS` runtime permission to display Foreground Service notifications. The app degrades safely without crashing if denied and prompts the user clearly.

## 4. Perceptual Gamma Amplitude Mapping (`0..100%` -> `0..255`)
- **WHY**: Linear amplitude mapping feels weak in the 30%–80% range on linear resonant actuators (LRAs). Applying `PERCEPTUAL_GAMMA = 0.55` (`(clamped / 100.0).pow(0.55) * 255`) with `.roundToInt()` boosts perceived mid-to-high strength while preserving `0 -> 0`, `100 -> 255`, and `1..99 -> 1..255`.

## 5. Smooth `sin^2` Breathing Wave (`40 × 50ms + 120ms rest`)
- **WHY**: Coarse 8-step (`250ms`) waveforms produce audible/tactile staircase jumps. Sampling `sin^2(pi * (index + 0.5) / 40.0)` at `50ms` intervals with a `120ms` rest creates a smooth, natural breathing envelope, and lowering `MIN_SEGMENT_MS` to `30ms` preserves smooth resolution even in `FAST` tempo (`33ms`).

## 6. Hallmark Floor Applied to Jetpack Compose (Gate 1, 4, 7a, 29, 48, 63)
- **WHY**: Centralizing all palette tokens, bundled font families (`Space Grotesk`, `Zen Kaku Gothic New`), and `TextStyle`s in `DesignTokens.kt` prevents ad-hoc color/type drift and lets `tools/guard.sh` mechanically reject `#FFFFFF`/`#000000` in `DesignTokens.kt` (Gate 7a) as well as inline `Color(0x...)` and `fontSize =` across UI files (Gate 48). Flat `HorizontalDivider` hierarchy with a 48-tick Swiss-industrial dial eliminates nested cards, blur glows, and middle-dot meta strings.
