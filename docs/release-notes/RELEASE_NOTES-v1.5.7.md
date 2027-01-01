# AI Sense Launcher v1.5.7

## What's new
- **Home icon frame parity:** Drawer and home app/folder icons now share the same Sense-style framed plate (top highlight, bottom shadow, light border, consistent padding). The icon-frame toggle updates both immediately.
- **Clock flip refinement:** Flip animation uses a clearer fold (140ms) and eased settle (110ms) with deeper flap shadows. Unlock keeps 3 visible flips (~750ms total), lands on real device time, and guards minute/unlock conflicts. Clock tap zones are unchanged.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.7.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `12`, versionName `1.5.7`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
