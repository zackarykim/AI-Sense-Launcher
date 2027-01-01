# AI Sense Launcher v1.5.3

## What's new
- **Drag/drop glide-back:** Invalid drop/cancel now glides the floating icon back to its origin (~240ms ease-out; instant return when reduced motion) before clearing drag state. The origin icon stays hidden until landing, and valid drop paths (place, folder create/add, swap/make-room, remove/app info) are unchanged.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.3.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `8`, versionName `1.5.3`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
