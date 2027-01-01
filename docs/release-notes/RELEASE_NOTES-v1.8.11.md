# AI Sense Launcher v1.8.11

## What's new
- **P1 app icon drag/drop fix (owner real-device follow-up):** Removed inner long-press remove handlers from home app/folder icon composables that conflicted with the outer long-press drag gesture. The outer drag gesture now owns pickup for app icons, so icons follow finger, can be dropped to the intended cell/page, and are removed only via explicit moved+released-over-Remove.
- **Lock home screen:** New Personalize > Settings toggle (`Lock home screen`). When locked, drag/rearrange/remove/resize/placement edits are blocked with clear "Home screen is locked" feedback; tap-to-launch, open folder, swipe pages, open drawer, and normal widget tap actions still work. Unlock restores editing. Persists across relaunch.
- **Add-to-home Shortcuts & Folder:** Personalize > Widgets now includes Folder and Android Shortcut categories. Folder creates a named empty folder and places it via placement mode. Android Shortcut uses the system shortcut picker where supported and places the selected shortcut via placement mode. Cancel adds nothing; shortcut/folder items persist safely (DB migration v2).

## Verification
- `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:assembleDebug`, `:app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `30`, versionName `1.8.11`, app label `AI Sense Launcher`.

## Evidence / limitations
- Automated: unit tests pass; debug/release APKs build.
- Emulator smoke (Pixel_9_Pro_XL AVD, emulator-5554): debug APK installed, `com.aisense.launcher/.MainActivity` launched (cold launch OK), adb swipe gestures executed, no fatal crash/logcat exception observed.
- Limitation: adb swipe is not equivalent to real finger long-press+drag touch. Real-device finger touch confirmation for app-icon drag/drop is still required (owner-reported P1).
