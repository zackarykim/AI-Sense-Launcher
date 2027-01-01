# AI Sense Launcher v1.5.5

## What's new
- **Wallpaper parallax:** The wallpaper shifts subtly with pager swipe (frame-by-frame, ~8% total travel across 7 pages) with overscan to prevent edge gutters. When reduced motion is enabled (animator duration scale 0), the wallpaper stays static.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.5.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `10`, versionName `1.5.5`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
