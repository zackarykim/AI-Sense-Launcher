# AI Sense Launcher v1.8.10

## What's new
- **P1 finger-tracking fix (owner real-device report):** Fixed home app/widget drag not tracking finger. Drag start/end positions now use the dragged item's root position plus accumulated drag delta (instead of page top-left plus item-local coordinates), so the floating icon and drop hit-test follow the finger and remain stable during edge page auto-advance.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `29`, versionName `1.8.10`, app label `AI Sense Launcher`.

## Touch smoke evidence (emulator)
- Emulator: Pixel_9_Pro_XL AVD (1344x2992, emulator-5554), debug APK installed and `com.aisense.launcher/.MainActivity` launched.
- ADB swipe smoke executed; no crash/logcat fatal observed.
- Limitation: adb swipe is not equivalent to real finger long-press+drag touch; owner real-device touch confirmation still required.
