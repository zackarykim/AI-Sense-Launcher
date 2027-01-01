# AI Sense Launcher v1.1

## What's new
- **In-launcher Software Update:** Open **Personalize > Updates** to check for new versions, read release notes, download the update APK, and install it without visiting GitHub.
- **Auto update check:** The launcher checks GitHub for updates on startup (once per 24 hours by default). You can turn this off in Updates settings. A green dot appears when an update is available.
- **Weather reliability fix:** Weather location lookup now times out and falls back to the manual/default city instead of staying stuck on "Loading...".
- **Clock layout fix:** The date line ("THU, DEC 31") now renders fully above the flip clock cards.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.1.apk` (or the GitHub Release asset) and install it.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install**. Android may ask you to allow installs from AI Sense Launcher.

## Notes
- The update APK must be signed with the same release key as the installed app. This release uses the repository release signing config (`signing/ai-sense-launcher-upload.jks`).
- Emulator cold-launch ANR under software GL is a documented environment limit (see `RUNTIME-VERIFICATION.md`); it is not part of this feature.
