# AI Sense Launcher v1.8.21 (versionCode 40)

## What's new
- **Wallpaper dim (P1):** Added "Wallpaper dim" in Personalize > Wallpaper with levels Off / Low / Medium / High (default Off). Selection persists in DataStore, applies immediately, and uses a single dark scrim overlay above the wallpaper layer only (below icons/widgets/dock/overlays) for readability. Off is identical to the previous look (no scrim drawn). Low/Medium/High use visually distinct alpha levels (~15%/30%/45%).
- **Dock Phone quick-actions (P2):** Long-pressing the Phone dock slot now opens a small Sense-styled quick-actions menu with: launch current assigned action, Change dock app (reuses existing dock assignment chooser flow), App info (shown only when assigned target is an app; opens app details), and Remove/reset to default (restores default Phone action and persists). Tap still launches the assigned action unchanged. Menu dismisses on outside tap or Back.

## Behavior / safety notes
- Wallpaper dim does not alter wallpaper image, crop, or parallax behavior and does not dim dialogs/sheets (scrim is in wallpaper draw stack only).
- Dock assignment persistence and reserved slot rules preserved; dock drag-assign and other dock buttons unchanged.
- No TODOs/placeholders added. No animation added (immediate apply/menu).

## Build / tests
- Unit tests: `:app:testDebugUnitTest` PASS (BUILD SUCCESSFUL) with `JAVA_HOME=C:\Program Files\Android\Android Studio1\jbr`, `ANDROID_HOME=C:\Users\zacka\AppData\Local\Android\Sdk`.
- Builds: `:app:assembleDebug` PASS, `:app:assembleRelease` PASS (BUILD SUCCESSFUL).

## Release artifact
- APK: `releases/AI-Sense-Launcher-v1.8.21.apk`
- SHA256: `76225d9615221897da6baef31e74418cb1d1929b4a2cb0393f6674e1488f12ec`

## Manual verification notes (code-level; no emulator/device connected for ADB smoke)
- Wallpaper dim: `SettingsRepository` stores `wallpaper_dim` (off/low/medium/high, default off) via DataStore; `PersonalizeSheet` Wallpaper tab exposes 4 options and calls `setWallpaperDim`; `LauncherScreen` draws a single `Color.Black` alpha scrim (0/0.15/0.30/0.45) immediately after `ProceduralWallpaper` and before workspace/content/overlays, so it affects wallpaper readability only. Off draws no scrim. No wallpaper image/crop/parallax code changed.
- Phone long-press menu: `RosieDock` long-press callback unchanged; `LauncherScreen` opens `dockPhoneMenuOpen` menu (outside tap/back dismiss via BackHandler). Actions: launch current assignment (`launchDockPhoneAction`), Change dock app (opens existing chooser dialog), App info (guarded to app-assigned target with package, opens `ACTION_APPLICATION_DETAILS_SETTINGS`), Reset to default (`setDockPhoneAction("phone")`). Tap path unchanged. Existing drag-to-assign and chooser flows preserved.
- ADB/emulator smoke: `adb devices` showed no connected devices; no on-device swipe/touch smoke run.

## Notes
- Package/app name unchanged: `com.aisense.launcher` / "AI Sense Launcher".
- Source/docs branding grep (excluding `releases/*.apk`) clean for forbidden legacy-brand string.
