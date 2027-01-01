# AI Sense Launcher v1.8.3

## What's fixed
- **Dock Phone long-press wiring:** `PhonePillButton` now receives the long-press handler so long-press opens the Phone/Contacts/Messages chooser; tap still launches the selected action.

## Included from v1.8.2
- Dock Phone slot chooser (Phone/Contacts/Messages) with persisted selection and dialer fallback.
- Wallpaper tab current-selection previews and apply/pick actions.
- Quick Settings real-state indicators with safe panel fallbacks.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `22`, versionName `1.8.3`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
