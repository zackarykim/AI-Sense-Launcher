# AI Sense Launcher v1.8.9

## What's new
- **P1 drag/drop (owner escalation):** Home app/widget drag-and-drop gesture handoff switched to Compose `detectDragGesturesAfterLongPress` for real-touch reliability, with cancel-safe end/cancel handling. Remove remains moved-only (explicit moved+released-over-Remove); invalid/cancel drops snap back.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `28`, versionName `1.8.9`, app label `AI Sense Launcher`.

## Touch smoke evidence (emulator)
- Emulator: Pixel_9_Pro_XL AVD (1344x2992), adb installed debug APK (`com.aisense.launcher/.MainActivity` launched).
- Automated adb swipe attempts performed (`adb shell input swipe ...`) and screenshots captured before/after; no crash/fatal in logcat during smoke.
- Limitation: adb swipe is not equivalent to a true human long-press+drag gesture; real finger touch confirmation still required. Drag code path was hardened for real touch but this environment cannot fully certify touch pickup/drop behavior.
