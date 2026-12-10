# Technical Reference (`WHY:` Decisions)

## 1. Pure Kotlin `:domain` Module Separation
- **WHY**: Separating `:domain` as a pure JVM module enforces Rule 1 (I/O separation) at compile time and satisfies Rule 11 (fast feedback) because `./gradlew :domain:test` runs in seconds without Android SDK or emulator overhead.

## 2. Periodic Chunk Re-Submission for Endless Vibration
- **WHY**: Several Android OEMs (Samsung, Xiaomi, Pixel power policies) terminate single indefinite `createWaveform(..., repeat = 0)` calls after a few minutes or during Doze. Re-submitting 2–3 second chunks from `VibeForegroundService` with a `PARTIAL_WAKE_LOCK` prevents silent cutoffs and lets live intensity/mode updates take effect immediately.

## 3. API 26–35 Vibrator Compatibility
- **WHY**: `Context.VIBRATOR_SERVICE` is deprecated in API 31 in favor of `VibratorManager`. Encapsulating the branch inside `AndroidVibratorAdapter` keeps callers version-agnostic (Rule 13).
- **WHY**: API 33+ requires `POST_NOTIFICATIONS` runtime permission to display Foreground Service notifications. The app degrades safely without crashing if denied and prompts the user clearly.

## 4. Amplitude Mapping (`0..100%` -> `0..255`)
- **WHY**: Android `VibrationEffect` treats `0` as off and `1..255` as active amplitude. Mapping `percent == 0` to `0` and `percent in 1..100` to `((percent * 255) / 100).coerceIn(1, 255)` guarantees `1%` never silently turns off the motor.

## 5. Hallmark Floor Applied to Jetpack Compose
- **WHY**: Centralizing all palette tokens in `DesignTokens.kt` prevents ad-hoc color drift and allows `tools/guard.sh` to mechanically reject inline `Color(0x...)` literals across UI code. Soft Tactile Blush (`#FDF4F6` canvas with `#2B1C22` ink) achieves >13:1 contrast ratio while keeping the pale-pink identity tactile and calm.
