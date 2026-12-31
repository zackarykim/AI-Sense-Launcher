# Changelog

## v1.2 (2026-12-31) - versionCode 3

- Rebranded app/package to AI Sense Launcher (com.aisense.launcher); removed legacy brand naming from tracked project files.
- Added default Home detection/prompt (RoleManager role request + fallback) and Default Home App status row in Personalize > Settings.
- Fixed flip clock spacing/overlap: metadata gap, compact weather graphic, readable condition label shadow, and 16dp bottom margin.
- Upgraded Quick Settings with real vector icons, Sense green LED indicators, and skeuomorphic container styling.
- Replaced phone dock icon with a proper angled handset and polished dock bevel details.
- Fixed Personalize mojibake/labels (Active bullet, readable wallpaper names) and polished header styling.
- Upgraded app drawer with search filter, A-Z fast-scroll rail, bottom dock close control, and optional Classic Sense Icon Frames.
- Refreshed Crimson Streaks and Sense Grass procedural wallpapers.
- Release note: v1.2 installs as a new package; uninstall the old pre-rebrand package build and set AI Sense Launcher as default Home.

## v1.1 (2026-12-31) - versionCode 2

- Added in-launcher Software Update checker and self-update flow (Personalize > Updates).
- Checks GitHub `update.json` (primary) with GitHub Releases API fallback, compares installed version, and shows release notes.
- Auto-checks for updates on launch (throttled to once per 24 hours, toggleable; default on) and shows an update badge.
- Downloads update APK and launches the Android package installer via FileProvider (with unknown-app install permission guidance).
- Fixed weather location lookup hanging on "Loading..." by adding timeout + last-location/manual-city fallback.
- Fixed flip clock date line clipping by adjusting header spacing.
- Added release signing config, update manifest, release APK, and publishing documentation.

## v1.0 (2026-12-31) - versionCode 1

- Initial AI Sense Launcher release (AI Sense 2.1 "Rosie" inspired).
- Rosie curved dock, 7-page workspace, Leap overview, app drawer.
- Sense flip clock/weather widget with Open-Meteo weather, unlock weather overlay.
- Sense widgets, Android AppWidget hosting, Scenes/Personalize, wallpapers.




