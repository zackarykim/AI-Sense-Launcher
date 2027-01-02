# AI Sense Launcher v1.8.22 (versionCode 41)

## What's new
- **Auto-clean home items on uninstall (P1):** Added a manifest-registered PackageRemovedReceiver for ACTION_PACKAGE_REMOVED (package scheme). It ignores update/replace events (Intent.EXTRA_REPLACING=true) and malformed/missing package names. On real uninstall it removes matching workspace app/shortcut items and matching folder members for that package across active workspace items and all scene snapshots. If a folder becomes empty after cleanup it is removed; folders with remaining members are kept with remaining members preserved. Cleanup is idempotent and runs off the main thread (goAsync() + IO coroutine). Visible home state refreshes automatically via existing Room Flow observation.
- **Dock custom-app icon (P2):** When the Phone dock slot is assigned to a custom app, the dock now renders that app's icon and label (single-line, ellipsis when constrained) while preserving dock geometry and hit targets. Default Phone action keeps the existing Phone handset look. Reserved All Apps and +Personalize visuals remain unchanged. Tap/long-press behaviors are unchanged. Missing/unavailable app icons fall back to a generic icon safely (no crash).

## Behavior / safety notes
- Uninstall cleanup does not affect unrelated items, widgets, or shortcuts not tied to the removed package. Dock assignment setting is not auto-reset on uninstall (explicitly out of scope unless tied); icon rendering falls back gracefully if the assigned app becomes unavailable.
- No TODOs/placeholders added. No animation added.

## Build / tests
- Unit tests: :app:testDebugUnitTest PASS (BUILD SUCCESSFUL) with JAVA_HOME=C:\Program Files\Android\Android Studio1\jbr, ANDROID_HOME=C:\Users\zacka\AppData\Local\Android\Sdk.
- Builds: :app:assembleDebug PASS, :app:assembleRelease PASS (BUILD SUCCESSFUL).

## Release artifact
- APK: eleases/AI-Sense-Launcher-v1.8.22.apk
- SHA256: 69117d829f39d25f18d8322fbb1a10e907535a0cf03b03c295934ec246976854

## Manual verification notes (code-level; no emulator/device connected for ADB smoke)
- Uninstall cleanup: PackageRemovedReceiver registered in manifest for ACTION_PACKAGE_REMOVED + package scheme. Receiver returns early for non-matching action, EXTRA_REPLACING=true, or empty package name. Cleanup (cleanupPackageFromWorkspace) deletes app/shortcut workspace rows by package, rewrites folder member JSON to remove matching package members, deletes folder rows when empty, and applies same logic to scene_items. Room Flow (observeItems()) drives UI refresh.
- Update/replace safety: EXTRA_REPLACING=true guard prevents cleanup during app updates.
- Dock custom icon: RosieDock/PhonePillButton accept custom app icon/label; LauncherScreen resolves label/icon from PackageManager with try/catch fallbacks. Default Phone action still renders handset + "Phone". No geometry/hit-target changes; tap calls launchDockPhoneAction, long-press opens existing menu.
- ADB/emulator smoke: db devices showed no connected devices; no on-device swipe/touch smoke run.

## Notes
- Package/app name unchanged: com.aisense.launcher / "AI Sense Launcher".
- Source/docs branding grep (excluding eleases/*.apk) clean for forbidden legacy-brand string.

