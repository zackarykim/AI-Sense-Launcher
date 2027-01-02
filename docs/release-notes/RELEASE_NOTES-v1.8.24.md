# AI Sense Launcher v1.8.24

## What's new
- **P1 Drag app out of folder back to home:** Long-press drag on a folder member starts a drag and the folder popup minimizes while the drag is handed off to home grid placement. Dropping on a chosen home cell places the app using existing drag/placement rules (snap, occupied-cell handling, page/cell bounds). The app is removed from folder storage only on successful drop (Room `withTransaction`), preserving package/component/label identity with no duplicate/lost item. Cancel (invalid drop, release outside valid drop, back/gesture cancel) leaves the folder unchanged. If the source folder becomes empty after a successful move-out it is removed; non-empty folders remain intact. Drag overlay/target cleanup runs on end/cancel.
- **P2 Sense-style Analog Clock widget:** Added a clear "Analog Clock" option in Personalize > Widgets. The widget renders a readable Sense-style analog dial (hour/minute hands, hour/minute markers, high-contrast face) showing current time and updating on minute boundaries (no per-frame work). It can be added, moved, resized, and removed like other widgets (default 2x2). Tap opens clock/alarm using the existing clock intent.

## Verification
- `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"` + `ANDROID_HOME="C:\Users\zacka\AppData\Local\Android\Sdk"`: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` => **BUILD SUCCESSFUL** in 1m 52s (96 tasks: 96 executed).
- Unit tests: `:app:testDebugUnitTest` => 1 test class, 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied).
- Case-insensitive legacy-brand-string grep over source/docs excluding `releases/*.apk`: clean (no matches).
- Package `com.aisense.launcher`, versionCode `43`, versionName `1.8.24`, app label `AI Sense Launcher`.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.24.apk`
- SHA256: `1555d9331cfa9f934b953825f1a8f38e0a641d9fdd5acde27acdd5bd6635eae5`

## Manual verification notes / smoke
- Emulator/adb: `adb devices` returned no connected devices/emulators in this environment, so no on-device smoke run was executed. No touch certification claimed.
- Expected manual checks (UAT): long-press drag a folder member; popup minimizes and app can be placed on a chosen home cell; on successful drop app exists once on home and is removed from folder; cancel/invalid drop leaves folder unchanged; if folder becomes empty after move-out folder is removed safely; non-empty folder keeps remaining members. Add Analog Clock from Personalize > Widgets (2x2 default), confirm readable dial/time updates across minute boundary, tap opens clock/alarm, resize/move/remove works. No drag overlay stuck after cancel.
- Touch/gesture limitation: adb swipe is not equivalent to a real finger touch; no touch certification claimed.
