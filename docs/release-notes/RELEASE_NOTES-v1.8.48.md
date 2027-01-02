# AI Sense Launcher v1.8.48 (versionCode 67)

## Summary
- Wallpaper tab System wallpaper row parity polish and Carbon Fiber wallpaper texture/contrast micro-parity (visual-only).

## Changes
- **Wallpaper tab System wallpaper row (`ui/personalize/PersonalizeSheet.kt`, `WallpaperTab`)**: added/updated the System wallpaper row to use the same Sense card chrome as procedural wallpaper rows (10dp radius, #262A30 fill, 1dp #22FFFFFF border; selected when wallpaper type is `system` => 2dp #7DBA2F border + 10dp #A6D84A check dot). Row label is "System wallpaper" with subtitle "Current gallery wallpaper" (selected) / "Gallery image" (not selected) (11sp, #B8BDC0). Thumbnail is a 44dp rounded 8dp frame; shows the system wallpaper preview when a system URI is present, otherwise a neutral #3A3F46 placeholder with "S". Tapping the row opens the existing system wallpaper picker. "Choose from gallery" remains below as a secondary action. Procedural wallpaper selection callbacks unchanged; missing/unreadable system URI falls back to the safe placeholder.
- **Carbon Fiber wallpaper (`ui/personalize/ProceduralWallpapers.kt`, `CarbonFiberWallpaper` only)**: base color set to #121416; weave cells tuned to dark #1B1E22 / light #101214 with existing 18f step/pattern/offset logic unchanged. Vignette tuned to Transparent -> #B0000000, center (w/2f, h*0.45f), radius w*0.85f. Added subtle top sheen (#10FFFFFF -> Transparent over top 18% height). No change to other wallpapers.

## Verification
- Unit tests + builds: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`C:\Program Files\Android\Android Studio1\jbr`, ANDROID_HOME=`C:\Users\zacka\AppData\Local\Android\Sdk`) -> BUILD SUCCESSFUL in 1m 12s (96 actionable tasks: 18 executed, 78 up-to-date). UAT gate: tests passed (>=50% gate satisfied).
- aapt: `name='com.aisense.launcher' versionCode='67' versionName='1.8.48'`, `application-label:'AI Sense Launcher'`.
- Release APK: `releases/AI-Sense-Launcher-v1.8.48.apk` SHA256: `68fb837ddf29c56db0681720bab08d993b0b2d5af223f3d29756a9be5acdc1da`.
- Legacy-brand string guard: clean (no matches outside release APK binaries).

## Manual verification notes / checklist
- Wallpaper tab (system wallpaper active): open Personalize > Wallpaper with a system wallpaper selected; confirm "System wallpaper" row shows green 2dp border and 10dp #A6D84A selected dot, label/subtitle are readable, and thumbnail shows system preview (or #3A3F46 "S" placeholder when URI unavailable).
- Wallpaper tab (row tap): tap the System wallpaper row; confirm it opens the system wallpaper picker. Tap "Choose from gallery" secondary button below; confirm it also opens the system wallpaper picker.
- Procedural selection: tap Sense Night / Crimson Streaks / Brushed Carbon / Sense Grass; confirm selection moves correctly and system row deselects.
- Wallpaper switching: switch between a procedural wallpaper and system wallpaper; confirm home screen updates with no crash/regression.
- Carbon Fiber: select Brushed Carbon; confirm weave texture is visible with gentle vignette depth and subtle top sheen, no obvious banding/jank, and other wallpapers unchanged.
- Screenshots: capture on-device during UAT (Wallpaper tab with system wallpaper selected; Carbon Fiber wallpaper on home). Not captured in this headless build environment.
