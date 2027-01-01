# AI Sense Launcher v1.8.2

## What's new
- **Dock Phone slot:** Long-press the Phone pill to choose Phone, Contacts, or Messages. Selection persists; tap launches the selected target with safe dialer fallback.
- **Wallpaper tab:** Clear current-wallpaper label, Sense-style preview cards with selected state, and immediate apply/pick-system actions.
- **Quick Settings:** Indicators reflect real Wi-Fi/Bluetooth/ringer/brightness/flashlight state and refresh on resume/receiver updates. Unsupported direct toggles open the relevant system panel.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `21`, versionName `1.8.2`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
