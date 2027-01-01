# AI Sense Launcher v1.5.9

## What's new
- **Clock flip fix:** Reduced motion is now wired to clock flips (digits snap instantly when animator duration scale is 0). Flip timing is retuned to 130ms fold + 170ms eased settle (300ms per flip), with 3 visible unlock flips totaling ~750ms and real-time reconcile preserved.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.9.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `14`, versionName `1.5.9`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
