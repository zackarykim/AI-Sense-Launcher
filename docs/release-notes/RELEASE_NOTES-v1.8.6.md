# AI Sense Launcher v1.8.6

## What's new
- **P1 fix (home drag):** Long-pressing a home app enters move mode without accidental removal. Removal happens only when the user explicitly drags over the Remove bar and releases there. Invalid/cancel/outside drops snap back (no delete). Cross-page drag/persist retained.
- **Dock shortcut assignment:** Drag an app shortcut from the workspace or drawer onto the Phone dock slot to assign it. The mapping persists, launches the assigned app/component, and falls back safely to the default Phone action if the app is missing/uninstalled. All Apps and +Personalize remain reserved. Long-press Phone offers change/reset.
- **Widget picker cards:** Sense widgets are shown as styled cards with name, description, size hint (4x2/4x1 etc.), and a small preview thumbnail. Sense widgets and Android widgets are grouped clearly; add flow unchanged.
- **Quick Settings:** Real-state indicators and safe fallbacks verified (no layout change).

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR, ANDROID_HOME set).
- Case-insensitive legacy-brand-string grep over tracked source/docs (excluding `releases/*.apk`) clean.
- Package `com.aisense.launcher`, versionCode `25`, versionName `1.8.6`, app label `AI Sense Launcher`.
