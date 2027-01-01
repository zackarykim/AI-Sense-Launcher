# AI Sense Launcher v1.8.4

## What's new
- **Personalize full-screen menu:** Personalize now opens as a full-screen Sense-styled screen with header and tabbed sections, keeping existing scenes/wallpaper/widgets/settings/update actions and quick-menu deep links.
- **Fresh-install starter layout:** First-run/empty DB setups seed a Sense-like home layout (clock/weather and quick settings on page 3 plus common app shortcuts when available). Existing user layouts are not overwritten.
- **Quick Settings:** Real-state indicators and safe fallbacks retained/verified.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `23`, versionName `1.8.4`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
