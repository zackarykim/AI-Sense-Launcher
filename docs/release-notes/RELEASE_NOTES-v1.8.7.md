# AI Sense Launcher v1.8.7

## What's new
- **P1 drag/drop follow-up:** Home icon drag gesture hardened with cancel-safe cleanup (prevents stuck drag state). Remove only triggers on an explicit moved drop over the Remove bar; invalid/cancel drops snap back.
- **Manual placement mode:** Adding an app shortcut (drawer/personalize) or Sense widget enters placement mode with highlighted free cells, page prev/next controls, tap-to-place, and Cancel (no placement). No default auto-place.
- **Folder contents management:** Folder popup supports member long-press actions (Remove from folder, App info, Uninstall when removable). Remove from folder returns the shortcut to the current page's first free cell (or shows "No free space" and keeps it). Arrange mode supports up/down reorder and persists order. Folder rename/close/empty-folder safety retained.
- **Quick Settings:** Real-state indicators and safe fallbacks verified (no layout change).

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `26`, versionName `1.8.7`, app label `AI Sense Launcher`.

## Known gaps / risk
- Android system-widget add still uses the existing picker flow (not the new manual placement overlay).
- No real-device touch smoke in this environment (drag/drop, placement mode, folder actions).
