# AI Sense Launcher v1.8.18 (versionCode 37)

## What's new
- **P1 Unread badges:** Sense-style unread badge/count for app icons (Phone/Messages at minimum) using NotificationListener data. Badge appears when an unread notification exists and clears when removed. Count is shown when available; dot fallback is supported. Missing notification access shows a safe CTA in Personalize > Settings (no crash). Badges do not break icon layout/label alignment/drag and work consistently on home and drawer icons.
- **P2 Show icon labels toggle:** Added "Show icon labels" in Personalize > Settings (default ON). Applies consistently to home icons, folders, and drawer icons. Persists across relaunch and keeps icon spacing/alignment clean when hidden.
- **Refinement:** No drag/drop logic changes (correctness preserved).

## QA / evidence
- Unit tests: `:app:testDebugUnitTest` PASS (4 tests, 0 failures, 0 errors) with `JAVA_HOME=C:\Program Files\Android\Android Studio1\jbr`, `ANDROID_HOME=C:\Users\zacka\AppData\Local\Android\Sdk`.
- Builds: `:app:assembleDebug` PASS, `:app:assembleRelease` PASS.
- Release APK: `releases/AI-Sense-Launcher-v1.8.18.apk`
- SHA256: `b4a17cca41a0abd520179b63680dae2e45deb4d596210b22237ff3412b5afd20`

## Notes
- Package/app name unchanged: `com.aisense.launcher` / "AI Sense Launcher".
- No TODOs/placeholders added.
