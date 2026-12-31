# Changelog

## v1.1 (2026-12-31) - versionCode 2

- Added in-launcher Software Update checker and self-update flow (Personalize > Updates).
- Checks GitHub `update.json` (primary) with GitHub Releases API fallback, compares installed version, and shows release notes.
- Auto-checks for updates on launch (throttled to once per 24 hours, toggleable; default on) and shows an update badge.
- Downloads update APK and launches the Android package installer via FileProvider (with unknown-app install permission guidance).
- Fixed weather location lookup hanging on "Loading..." by adding timeout + last-location/manual-city fallback.
- Fixed flip clock date line clipping by adjusting header spacing.
- Added release signing config, update manifest, release APK, and publishing documentation.

## v1.0 (2026-12-31) - versionCode 1

- Initial AI Sense Launcher release (HTC Sense 2.1 "Rosie" inspired).
- Rosie curved dock, 7-page workspace, Leap overview, app drawer.
- Sense flip clock/weather widget with Open-Meteo weather, unlock weather overlay.
- Sense widgets, Android AppWidget hosting, Scenes/Personalize, wallpapers.
