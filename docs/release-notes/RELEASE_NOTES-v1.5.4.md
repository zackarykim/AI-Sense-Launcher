# AI Sense Launcher v1.5.4

## What's new
- **Drag/drop glide-back fix:** Drawer-drag dropped on the Remove bar now glides back to its drawer origin (~240ms ease-out; instant return when reduced motion) instead of clearing immediately. Home-item Remove still commits removal as before.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.4.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `9`, versionName `1.5.4`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
