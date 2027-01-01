# AI Sense Launcher v1.7.1

## What's fixed
- **Default home panel startup:** the launcher now gates the first frame until the persisted default home panel is applied, so it opens directly on the selected panel with no visible page-3 jump.
- **Widget resize fidelity:** resizing shows a visible on-widget frame/corner handles and a bottom drag handle for vertical span. Widget height is rendered from span rows (100dp/row, granular) instead of 96/180 buckets. Resize apply updates AppWidget options and the host view refreshes via AndroidView update (`updateAppWidgetSize`).
- **Move UX:** Move is labeled "Move (long-press to drag)" and shows an explicit armed-drag hint.

## Limitation (documented)
- The workspace is a vertical-list layout (not a 2D free cell grid). Width/spanX is saved and sent to widget options but is not spatially placed on a 2D grid; collision/bounds checks are vertical/bounds-based. True 2D grid placement and full on-canvas 2D handles remain a follow-up.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `17`, versionName `1.7.1`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
