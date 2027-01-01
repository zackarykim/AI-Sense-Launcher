# AI Sense Launcher v1.8.8

## What's new
- **Placement mode fixes (UAT blockers):** Back cancels placement mode with no placement. Android system widgets now route through manual placement mode after pick/config (cancel/back cleans up the widget ID). Occupied/out-of-bounds cells show explicit rejection feedback.
- **P1 drag/drop follow-up:** Home icon drag gesture hardened with cancel-safe cleanup; moved-only Remove gating; invalid/cancel drops snap back.
- **Manual placement mode:** Drawer/personalize app and Sense-widget adds enter placement mode (free-cell highlights, page prev/next, tap to place, Cancel/no-place).
- **Folder contents management:** Member long-press actions (Remove from folder returns shortcut to current page first free cell or shows "No free space"), reorder up/down persists, App info/Uninstall, rename/empty-folder safety.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `27`, versionName `1.8.8`, app label `AI Sense Launcher`.

## Known risk
- No real-device touch smoke in this environment (P1 drag/drop, placement mode, Android widget placement cancel/cleanup, folder actions).
