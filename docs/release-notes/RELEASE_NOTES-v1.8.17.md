# AI Sense Launcher v1.8.17

## What's new
- **Home layout backup/export and restore (P1):** Export/import launcher layout (workspace items, scenes/scene items, dock settings, key prefs) as JSON via Storage Access Framework. Restore validates schema/version and shows preview/confirmation before overwrite; invalid files fail safely with no data loss.
- **Gesture toggles (P2):** Personalize toggles for Swipe up to open drawer, Swipe down for notifications, and Pinch for Leap view. Settings persist across relaunch; defaults preserve current behavior.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `36`, versionName `1.8.17`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke; no fatal crash observed.
- Real-device touch confirmation for drag/drop still required for full closure.
