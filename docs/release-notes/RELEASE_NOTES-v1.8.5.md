# AI Sense Launcher v1.8.5

## What's new
- **Home panel management:** Add/remove panels from Leap view (1-7 total). Removal is blocked if the panel has items (no silent loss); when removed, higher pages shift down and home/current page are clamped safely.
- **Drawer app long-press menu:** Long-press an app in the drawer for Add to home, App info, Uninstall (when removable), or Cancel. Add to home places the app on the current page's first free cell and prevents duplicates with a message. Drag-to-home remains supported.
- **Quick Settings:** Real-state indicators and safe fallbacks verified.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `24`, versionName `1.8.5`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
