# AI Sense Launcher v1.5.6

## What's new
- **Folder popup polish:** Folder open uses a Sense-styled smoked-glass panel with animated open/close (scale+fade, 180ms in / 140ms out). The popup shows a title row with rename affordance, an adaptive 2-4 column app grid, app launch on tap, per-member remove, and auto-close/removal when a folder becomes empty.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.6.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `11`, versionName `1.5.6`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
