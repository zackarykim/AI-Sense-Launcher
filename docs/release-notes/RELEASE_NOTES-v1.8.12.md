# AI Sense Launcher v1.8.12

## What's new
- **B1 fix (UAT blocker):** Locked-home long-press now shows "Home screen is locked" feedback only. `onDragEnd`/`onDragCancel` home-drag callbacks are gated on `dragStarted`, preventing phantom drag-end/cancel state mutations after a blocked drag.
- **Includes v1.8.11:** P1 app-icon drag/drop gesture conflict fix (outer long-press drag owns pickup), Lock home screen toggle, and Add-to-home Folder/Android Shortcut categories.

## Verification
- `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:assembleDebug`, `:app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `31`, versionName `1.8.12`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK install/launch smoke planned for this build; adb swipe is not equivalent to real finger long-press+drag.
- Real-device finger touch confirmation for app-icon drag/drop remains required (owner-reported P1).
