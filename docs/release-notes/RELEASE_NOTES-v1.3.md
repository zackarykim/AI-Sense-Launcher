# AI Sense Launcher v1.3

## What's new
- **Fixed 7-screen swiping:** The home workspace now uses a two-finger-only pinch detector for Leap view, so single-finger horizontal swipes move smoothly across all 7 home screens.
- **Fixed drawer drag-and-drop:** Long-pressing an app in the app drawer now lifts the app, dismisses the drawer, shows a floating icon, highlights the target grid cell, auto-advances near screen edges, and drops the shortcut onto the active home screen.
- **Hidden apps moved:** App hiding is now a dedicated multi-select list in Personalize > Settings > Hidden Apps (drawer long-press no longer hides apps).
- **Home icon drag improvements:** Long-pressing a home-screen icon supports drag placement and a top Remove bar with red highlight.
- **Sense clock/weather overhaul:** Added clear top spacing, machined split-flap card styling, stronger mechanical hinge/brackets, richer dimensional weather art, and a readable condition label.
- **Wallpaper and chrome refresh:** Upgraded Crimson Streaks and Sense Grass procedural wallpapers and polished skeuomorphic quick settings/personalize chrome.
- **Text/encoding cleanup:** Replaced corrupted text artifacts and ensured wallpaper names display as readable labels.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.3.apk` (or the GitHub Release asset after publish).
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after the release is published.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `4`, versionName `1.3`, app label `AI Sense Launcher`.
