# Releasing AI Sense Launcher

This project publishes updates through GitHub plus an in-app updater.

## Update channel (how the app finds updates)
- **Primary:** `https://raw.githubusercontent.com/zackarykim/AI-Sense-Launcher/main/update.json` (cache-busted by the app).
- **Fallback:** GitHub Releases API (`/repos/zackarykim/AI-Sense-Launcher/releases?per_page=10`), first non-draft/non-prerelease release containing an `.apk` asset.
- The app compares `BuildConfig.VERSION_CODE` (installed) with manifest `versionCode`.
- `update.json` must point to a stable HTTPS APK URL (raw repo file under `releases/` or a GitHub Release asset URL).

## Signing (required for in-place updates)
- Android only accepts an update when the new APK is signed with the **same key** as the installed app.
- Release signing config uses `signing/ai-sense-launcher-upload.jks` (keystore password `aisense123`, alias `aisense`, key password `aisense123`). Keep this key stable for future releases.
- Debug builds are signed with the local debug key and are **not** the published update channel.

## Release steps (vNext)
1. Bump versions in `app/build.gradle.kts`: increment `versionCode` (monotonic integer) and set `versionName`.
2. Update `CHANGELOG.md` and `RELEASE_NOTES-vX.Y.md` with user-facing notes.
3. Build and test:
   - `.\gradlew.bat :app:testDebugUnitTest`
   - `.\gradlew.bat :app:assembleDebug :app:assembleRelease`
4. Copy the signed release APK to `releases/AI-Sense-Launcher-vX.Y.apk` (commit only this published APK; do not commit debug APKs).
5. Compute SHA-256 and update `update.json`:
   - `Get-FileHash releases\AI-Sense-Launcher-vX.Y.apk -Algorithm SHA256`
   - Set `versionCode`, `versionName`, `apkUrl`, `sha256`, `publishedAt`, `notes`.
6. Commit on master (or merge a branch to master) with the code + docs + `update.json` + `releases/AI-Sense-Launcher-vX.Y.apk`.
7. Tag and push:
   - `git tag -a vX.Y -m "AI Sense Launcher vX.Y"`
   - `git push origin master:main`
   - `git push origin vX.Y`
8. (Optional, when `gh` is available) create GitHub Release `vX.Y` with `RELEASE_NOTES-vX.Y.md` and upload the same APK asset.

## Verification checklist
- `update.json` is valid JSON and versionCode is greater than previous release.
- APK URL is HTTPS and reachable after push.
- APK SHA-256 matches `update.json`.
- Installed older build sees "Update available" and can download/install the new APK.
