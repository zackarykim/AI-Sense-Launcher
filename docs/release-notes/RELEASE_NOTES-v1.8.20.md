# AI Sense Launcher v1.8.20 (versionCode 39)

## What's new
- **B1 fix (UAT blocker, drag dead-zone regression):** Stationary home icon long-press now opens the existing context menu for app/folder/shortcut items even when movement stays within the 8dp dead-zone. Tiny jitter before the dead-zone still does not start drag visuals or remove-target highlighting/engagement and does not trigger accidental remove. After the dead-zone, existing drag behavior is unchanged. Widget long-press behavior is intact, explicit Remove remains moved+released-over-Remove only, and drag/drop/cross-page/cancel cleanup paths remain safe.
- **B2 fix (constraint):** Removed the forbidden legacy-brand string from the v1.8.19 release-note compliance line so the source/docs branding grep (excluding release APK binaries) is clean.

## Included from v1.8.19
- Temperature unit toggle (F/C, default F) persisted and applied consistently across clock/home weather and forecast current/high/low via a single conversion/format path.
- Forecast sheet last-updated time and explicit Refresh with visible idle/loading/success/error state; refresh runs off main thread and keeps last known good data on failure with non-misleading status.
- Empty-page pass-through "Add to home" hint card opening existing add/personalize flow.
- 8dp drag dead-zone before drag visuals engage after long-press pickup.

## Build / tests
- Unit tests: `:app:testDebugUnitTest` PASS (BUILD SUCCESSFUL) with `JAVA_HOME=C:\Program Files\Android\Android Studio1\jbr`, `ANDROID_HOME=C:\Users\zacka\AppData\Local\Android\Sdk`.
- Builds: `:app:assembleDebug` PASS, `:app:assembleRelease` PASS.

## Release artifact
- APK: `releases/AI-Sense-Launcher-v1.8.20.apk`
- SHA256: `7ace5d607544d5b2cf7ed35758741438e40851d30c166d1ffaa28fc3c73b1cb9`

## Manual verification notes (code-level; no emulator/device connected for on-device smoke)
- B1: `WidgetGrid` defers visual drag until 8dp movement threshold but now calls `onHomeLongPressTap` on drag-end when not engaged; `LauncherScreen` wires it to `contextMenuItem = item` (same existing menu path). Cancel does not open menu. Widget long-press returns early before drag-start engagement.
- B2: `docs/release-notes/RELEASE_NOTES-v1.8.19.md` compliance line rewritten without the forbidden brand string; source/docs branding grep clean.
- ADB/emulator smoke: no connected devices.

## Notes
- Package/app name unchanged: `com.aisense.launcher` / "AI Sense Launcher".
- No TODOs/placeholders added.
