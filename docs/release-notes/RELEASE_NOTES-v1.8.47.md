# AI Sense Launcher v1.8.47 (versionCode 66)

## Summary
- Crimson Streaks and Sense Grass default wallpaper palette micro-parity polish (visual-only).

## Changes
- **Crimson Streaks wallpaper (`ui/personalize/ProceduralWallpapers.kt`, `CrimsonStreaksWallpaper` only)**: base background set to #060607. Center glow radial set to #44E53935 -> #14000000 -> Transparent, radius w*0.9 at (w*0.56f, h*0.44f). Ribbon color tuning: deep base #7A0000 (alpha 0.85/0.75), mid #EF3A36 (0.80/0.72/0.50), highlight #FF9A90 (0.72/0.62), core #FFFFFF (0.36/0.30). Existing ribbon positions/thicknesses/paths and blend mode unchanged. No change to Carbon Fiber/Sense Grass/System wallpaper handling. No performance regression. No animation.
- **Sense Grass wallpaper (`ui/personalize/ProceduralWallpapers.kt`, `SenseGrassWallpaper` only)**: sunbeam radial center at (w*0.68f, h*0.12f) set to #22FFF6B8 -> Transparent, radius w*0.58f. Bokeh alpha values set to 0.18/0.13/0.11/0.10/0.11/0.07 (same positions/sizes). Bright blade palette set to #8FD14A, #AEE06A, #D2EE8A (dark/mid layers unchanged). Hill shapes/blade counts/layers unchanged. No performance regression. No animation.

## Verification
- Unit tests + builds: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`C:\Program Files\Android\Android Studio1\jbr`, ANDROID_HOME=`C:\Users\zacka\AppData\Local\Android\Sdk`) -> BUILD SUCCESSFUL in 1m 59s (96 actionable tasks: 4 executed, 92 up-to-date). UAT gate: tests passed (>=50% gate satisfied).
- aapt: `name='com.aisense.launcher' versionCode='66' versionName='1.8.47'`, `application-label:'AI Sense Launcher'`.
- Release APK: `releases/AI-Sense-Launcher-v1.8.47.apk` SHA256: `8a41d5207b3efc9f8eb81a8a9b45959929305cdbfe487262bd0ec1b4493084c0`.
- Legacy-brand string guard: `git grep -in htc -- :!releases/*.apk` -> clean (exit code 1, no matches; excluded release APK binaries only).

## Manual verification notes / checklist
- Home screen: select Crimson Streaks wallpaper; confirm deeper black base, slightly tighter/warmer center glow, and tuned red ribbon palette (deeper base, brighter mid, softer highlight/core) with unchanged ribbon positions/thicknesses/paths and no animation/jank.
- Home screen: select Sense Grass wallpaper; confirm slightly stronger warm sunbeam and bokeh presence, and brighter foreground blade palette with unchanged hill shapes/blade counts/layers and no animation/jank.
- Wallpaper selection/switching: switch among Crimson Streaks, Sense Grass, Carbon Fiber, Sense Night, and System wallpaper; confirm no regressions, no crashes, and System wallpaper handling unchanged.
- Performance: scroll home/drawer and open Personalize sheet; confirm no visible jank/regression.
