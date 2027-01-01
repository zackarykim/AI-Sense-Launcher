# AI Sense Launcher v1.5.2

## What's new
- **Long-press drag guard:** Home icon drag starts only after an explicit 350ms hold with <10dp movement slop (movement before 350ms cancels).
- **Drawer-to-home drag parity:** Dragging from drawer onto an app prompts for folder name; dropping onto a folder adds the app; dropping onto an occupied non-folder target makes room/swaps instead of dead-end snap-back.
- **Includes v1.5.1 fixes:** Swipe-up drawer finger tracking, #338BC34A target fill, home-drag folder prompt/swap/snap-back, and updater-detectable version bump.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.2.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `7`, versionName `1.5.2`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
