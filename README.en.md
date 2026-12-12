<div align="center">

<img src="docs/assets/app-icon.png" width="96" height="96" alt="mihyvibe app icon" />

# mihyvibe

**Continuous & Automated Android Vibration Controller**  
*Swiss-Minimal Soft Tactile Blush UI × 48-Tick Dial × Full-Gain Haptics*  
<sub>crafted by <a href="https://github.com/minetan1229">minetan1229</a></sub>

[日本語](README.md) | **English**

[![CI](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/ci.yml)
[![Release](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml/badge.svg)](https://github.com/minetan1229/mihyvibe/actions/workflows/release.yml)
[![Latest Release](https://img.shields.io/github/v/release/minetan1229/mihyvibe?color=C94A6A&label=Release)](https://github.com/minetan1229/mihyvibe/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-C94A6A?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Open in Visual Studio Code](https://img.shields.io/static/v1?logo=visualstudiocode&label=&message=Open%20in%20Visual%20Studio%20Code&labelColor=2c2c32&color=007acc&logoColor=007acc)](https://open.vscode.dev/minetan1229/mihyvibe)

<br />

<img src="docs/assets/hero-banner.jpg" width="100%" alt="mihyvibe sakura-pink red-thread heart hero banner by minetan1229" />

</div>

## Features

- **Red-Thread Heart Startup Motion**: On launch, two crimson threads glide symmetrically from the left and right edges to weave a heart at the center, revealing the `mihyvibe` title before fading smoothly into the main dial (tap anywhere to skip).
- **Full-Gain Haptics & Perceptual Gamma**: Uses `VibratorManager` + `CombinedVibration.createParallel` + `VibrationAttributes.USAGE_ALARM` on API 33+ and `AudioAttributes.USAGE_ALARM` + `CONTENT_TYPE_SONIFICATION` on API 26–32 to drive all available actuators at full alarm gain. Applies `PERCEPTUAL_GAMMA = 0.40` to further boost mid-to-high perceived strength.
- **Hallmark Floor Soft Tactile Blush UI**: Unified `IBM Plex Sans JP` typography with `includeFontPadding = false`, zero `#FFFFFF`/`#000000` extremes, `1dp` `HorizontalDivider` hierarchy, and a Swiss-industrial 48-tick dial visualizer.
- **Dual Language APKs (`ja` & `en`)**: Distributed as two independent APKs — Japanese edition (`-ja`) and English-only edition (`-en`).
- **Uninterrupted Background Persistence**: Combines `ForegroundService` (`specialUse`), bounded renewable `PARTIAL_WAKE_LOCK`, hardware-native waveform looping (`repeatIndex = 0`), and a 20-second watchdog refresh.

## Four Vibration Modes

<div align="center">
<img src="docs/assets/modes-overview.jpg" width="100%" alt="mihyvibe 4 vibration modes overview: CONTINUOUS, PULSE, WAVE sin^2, RANDOM" />
</div>

| Mode | Waveform Specification |
|---|---|
| **Steady (`CONTINUOUS`)** | Constant full-gain hardware loop (`repeatIndex = 0`) at the selected intensity. |
| **Pulse (`PULSE`)** | High-duty `460ms` ON / `120ms` OFF × 4 cycles, scaled live by tempo (`Slow` / `Mid` / `Fast`). |
| **Wave (`WAVE`)** | 40-step × `50ms` $\sin^2$ breathing curve (`0 -> 1.0 -> 0`) plus a `120ms` rest (41 segments). Synchronized with dual concentric $\sin^2(\pi \cdot \text{phase})$ UI rings. |
| **Random (`RANDOM`)** | High-output `200ms–480ms` intervals with a `65%` minimum amplitude floor. |
| **Accent (`ACCENT`)** | 15-segment hardware loop packing 7 overdrive (`1.45x` → `255`) emphasis strikes separated by crisp zero-drops and contrast valleys to prevent sensory adaptation. |

## Installation

Download your preferred APK from [GitHub Releases](https://github.com/minetan1229/mihyvibe/releases/latest):

- **English Edition**: `mihyvibe-v*-en-debug.apk`
- **Japanese Edition**: `mihyvibe-v*-ja-debug.apk`

> **Tip for Long Sessions**: If your device's power manager stops background vibration, tap **Keep Alive** in the top-right corner and set `mihyvibe` battery optimization to **Unrestricted**.

## Architecture

```text
mihyvibe/
├── domain/     # Pure Kotlin (JVM) — state engine, gamma mapping, sin^2 wave generator, timer (zero Android deps)
├── app/        # Android (Kotlin + Jetpack Compose) — ja/en flavors, VibratorAdapter, ForegroundService, startup motion, 48-tick dial UI
├── tools/      # Mechanical static guard (guard.sh) and AGENTS.md protection hook
└── .agents/    # Engineering rules, specification, technical WHY reference, command catalog
```

## Local Verification & Build

```bash
bash tools/guard.sh
./gradlew :domain:test
./gradlew :app:testJaDebugUnitTest :app:testEnDebugUnitTest
./gradlew :app:lintJaDebug :app:lintEnDebug
./gradlew :app:assembleJaDebug :app:assembleEnDebug
```

<div align="right">
<sub>© minetan1229 · mihyvibe</sub>
</div>
