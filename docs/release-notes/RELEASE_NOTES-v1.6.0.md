# AI Sense Launcher v1.6.0

## What's new
- **App launch scale-up animation:** Home and drawer app launches animate from the tapped icon bounds (with safe fallback when bounds are unavailable).
- **Leap view polish:** Leap opens/closes with a scale+fade zoom transition. Page reorder now requires an explicit 350ms hold with <10dp movement before drag.
- **Drawer A-Z scrubber:** Dragging the A-Z rail scrubs to sections, shows a transient letter bubble, and gives a light haptic tick when the selected letter changes.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.6.0.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `15`, versionName `1.6.0`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
