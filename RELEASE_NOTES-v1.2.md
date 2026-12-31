# AI Sense Launcher v1.2

## What's new
- **Complete rebrand:** The app is now **AI Sense Launcher** (`com.aisense.launcher`). Legacy brand naming has been removed from the app/package/resources.
- **Default Home prompt:** On launch/resume, AI Sense Launcher checks whether it is the default Home app and shows a Sense-styled prompt with **Set Default** (system role/home picker) and **Later**. Personalize > Settings also shows Default Home App status.
- **Flip clock polish:** Fixed metadata spacing above the flip cards, tucked the weather graphic compactly so it no longer overlaps digits, moved the condition label below the card with readable shadow, and enforced bottom spacing before Quick Settings.
- **Quick Settings upgrade:** Replaced letter placeholders with real vector icons (Wi-Fi, Bluetooth, Flashlight, Brightness, Volume) and added Sense green LED indicators plus skeuomorphic container styling.
- **Dock polish:** Replaced the phone icon with a proper angled handset and kept the crisp dock specular bevel.
- **Personalize fixes:** Fixed active-scene bullet mojibake (`Active • ...`), added readable wallpaper names (Crimson Streaks, Sense Grass, Brushed Carbon), and polished the header.
- **App drawer upgrade:** Added search filter, A-Z fast-scroll rail, bottom dock close control, and optional Classic Sense Icon Frames.
- **Wallpaper refresh:** Upgraded Crimson Streaks and Sense Grass procedural wallpapers.

## Important install note
v1.2 uses a new Android package (`com.aisense.launcher`), so it installs alongside older pre-rebrand package builds. Install v1.2, set it as default Home, then uninstall the old app if desired. Future in-app updates work within the same package/signing key.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.2.apk` (or the GitHub Release asset).
- Existing v1.2 installs: use **Personalize > Updates > Check now** then **Download & install**.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` BUILD SUCCESSFUL.
- Release badging: `com.aisense.launcher` versionCode 3 versionName 1.2, label "AI Sense Launcher".
- Case-insensitive legacy-brand-name grep returns no tracked source/doc matches.


