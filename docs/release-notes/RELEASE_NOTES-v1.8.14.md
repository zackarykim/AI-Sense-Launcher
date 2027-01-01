# AI Sense Launcher v1.8.14

## What's new
- **B1 fix (UAT):** Agenda widget now formats non-all-day event start/end times correctly (all-day events still show "All day").
- **Includes v1.8.13:** Sense-style Agenda widget (calendar events grouped by day, permission CTA/fallback) and Sense-style Search bar widget (safe search intent, no home keyboard focus).

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `33`, versionName `1.8.14`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke; adb input is not equivalent to real finger long-press+drag.
