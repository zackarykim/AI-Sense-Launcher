# AI Sense Launcher v1.5.8

## What's new
- **Add-to-Home quick menu:** Long-pressing an empty home area (or tapping dock plus) opens a Sense-styled quick menu with Widgets, Wallpaper, Scene, and Settings actions that jump to the matching Personalize tab.
- **Clock flip follow-up:** Flip settle is tuned to 170ms eased (80ms fold, 250ms per flip, 3-flip unlock ~750ms total). When reduced motion is enabled, clock digits snap instantly with no flip animation.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.8.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `13`, versionName `1.5.8`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
