# AI Sense Launcher v1.8.13

## What's new
- **Sense-style Agenda widget (P1):** New 4x2 Agenda widget reads upcoming calendar events (CalendarContract) and shows title/time/location grouped by day. Tap an event opens the event; tap header opens the calendar app. READ_CALENDAR permission is handled with a clear allow-access CTA and calendar fallback (no crash).
- **Sense-style Search bar widget (P2):** New 4x1 Search widget with Sense-style search field look. Tap opens global/web search safely (no always-on keyboard/focus on home).
- **Drag/drop feel polish (lower priority):** Minor polish only; existing drag/drop correctness, remove-only-on-explicit-target, and persistence behavior preserved.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `32`, versionName `1.8.13`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke to be recorded; adb input is not equivalent to real finger long-press+drag.
- Real-device finger touch confirmation for drag/drop remains required for full P1 closure.
