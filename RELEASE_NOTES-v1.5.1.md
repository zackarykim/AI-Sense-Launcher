# AI Sense Launcher v1.5.1

## What's new
- **Swipe-up drawer tracking:** Home swipe-up now tracks finger movement so the drawer follows the drag; release past threshold opens, small drag snaps back.
- **Drag/drop fixes:** Target-cell fill uses #338BC34A; app-on-app drop prompts for folder name; occupied-cell drops swap positions; invalid/cancel drop snaps back to origin.
- **Update detectability:** Bumped versionCode to 6 so in-app updater can detect this release over v1.5.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.1.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `6`, versionName `1.5.1`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
