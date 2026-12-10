# Command Reference (Rule 9)

- `bash tools/guard.sh` — Run static mechanical guard (stubs, markers, absolute paths, OS assumptions, inline UI colors, AGENTS.md protection).
- `bash tools/protect-agents-md.sh <path>` — PreToolUse hook check that exits non-zero if `<path>` targets `AGENTS.md`.
- `./gradlew :domain:test` — Run fast pure-Kotlin JVM unit tests for vibration domain logic.
- `./gradlew :app:testDebugUnitTest` — Run Android app module unit tests.
- `./gradlew :app:lintDebug` — Run Android Lint static checks.
- `./gradlew :app:assembleDebug` — Build debug APK (`app/build/outputs/apk/debug/app-debug.apk`).
