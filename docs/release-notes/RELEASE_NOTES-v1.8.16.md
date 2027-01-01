# AI Sense Launcher v1.8.16

## What's new
- **Photo widget real gallery behavior (P1):** Pick photos from device gallery with persisted URI grants. Stacked photo view supports previous/next, tap opens viewer/gallery, and remove/replace actions update persisted state. Missing/revoked URIs and empty state handled safely.
- **Drawer Hide app action (P2):** Drawer long-press Sense action menu now includes Hide app with feedback. App info/Uninstall/Add to home remain; hidden apps can be unhidden in Personalize.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `35`, versionName `1.8.16`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke; no fatal crash observed.
- Real-device touch confirmation for drag/drop remains required for full closure.
