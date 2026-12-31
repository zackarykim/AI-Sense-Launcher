# AI Sense Launcher

AI Sense Launcher is a Sense 2.1 ("Rosie")-inspired Android launcher built with Kotlin + Jetpack Compose. It targets the Pixel 9 Pro XL form factor (portrait) and recreates the classic Sense home experience with modern Android launcher plumbing.

## Features
- **Rosie home:** curved Sense-style dock, 7-page workspace, and Leap (pinch overview) 3-1-3 screen management.
- **Sense clock/weather:** split-flap flip clock with live weather (Open-Meteo), unlock weather overlay, and clock rollback on unlock.
- **Widgets:** native Sense widgets (Clock/Weather, Quick Settings, People, Friend Stream) plus Android AppWidget hosting.
- **App drawer:** Sense-style drawer with search, A-Z fast scroll, bottom dock close control, and optional Classic Sense Icon Frames.
- **Personalize/Scenes:** scenes, wallpaper picker (procedural/system), grid/settings toggles, default-home status.
- **Default Home:** launch/resume default-home check with one-tap system role/home picker prompt.
- **Software Update:** in-launcher updater checks GitHub for new releases, shows release notes, downloads the APK, and launches the installer.

## Requirements
- Android Studio / Android SDK (compileSdk 35, minSdk 26, targetSdk 35)
- JDK 17 (Android Studio JBR works)
- Windows PowerShell build commands shown below

## Build
```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio1\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

APK outputs:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release (signed): `app/build/outputs/apk/release/app-release.apk`
- Published update APK: `releases/AI-Sense-Launcher-v1.2.apk`

## In-launcher updates
- Open **Personalize > Updates**.
- **Check now** fetches `update.json` from this repo's `main` branch (primary) and falls back to the GitHub Releases API.
- If a newer `versionCode` is available, the launcher shows release notes and a **Download & install** action.
- The APK is downloaded over HTTPS, verified against SHA-256 when provided, then installed via Android's package installer (FileProvider). Android may prompt to allow installs from this app.

## Release docs
- [CHANGELOG.md](CHANGELOG.md)
- [RELEASE_NOTES-v1.2.md](RELEASE_NOTES-v1.2.md)
- [RELEASING.md](RELEASING.md)
- [RUNTIME-VERIFICATION.md](RUNTIME-VERIFICATION.md)

## Signing note
In-place updates require the installed app and update APK to be signed with the same key. Releases use the stable release keystore configured in `app/build.gradle.kts` (`signing/ai-sense-launcher-upload.jks`). Debug builds are not the update channel.

## v1.2 package note
v1.2 uses package `com.aisense.launcher` (clean rebrand). It installs alongside older pre-rebrand packages; set AI Sense Launcher as default Home and uninstall the old package if desired.

## Repo
https://github.com/zackarykim/AI-Sense-Launcher
