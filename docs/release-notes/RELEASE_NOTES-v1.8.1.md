# AI Sense Launcher v1.8.1

## What's new
- **Folder icon parity:** Home folder icons show a Sense-style 2x2 member preview (real app icons or initial fallback) with readable labels.
- **Scenes clarity:** Scenes list shows active badge/highlight and wallpaper swatch, supports rename, and confirms delete (last/active scene protected).
- **Drag collision parity:** Home-drag/drawer-drop placement uses span-overlap occupancy checks for multi-span items.
- **People actions:** Long-pressing a contact with a phone number offers Call or Message.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `20`, versionName `1.8.1`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
