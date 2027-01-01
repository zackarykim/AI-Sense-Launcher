# AI Sense Launcher v1.8.15

## What's new
- **Music widget parity (P1):** Tap artwork/title opens the active music app (safe fallback). Keeps play/pause/next/previous controls, metadata/art display, no-session idle state, and notification-access CTA.
- **Weather/clock reliability (P1):** Added manual refresh affordance with last-updated/error status. Failed refresh preserves stale weather and gives manual-city/location fallback guidance. Existing clock/weather/forecast/city tap zones preserved.
- **Drag/drop feel polish (lower priority):** Small edge auto-advance tuning (44dp/350ms) without changing drop/cancel/remove correctness.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `34`, versionName `1.8.15`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke; no fatal crash observed.
- Real-device finger touch confirmation for drag/drop still required for full closure.
