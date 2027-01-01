# AI Sense Launcher v1.8.0

## What's new
- **True 2D workspace grid:** Home screen items now use real 2D cell placement (cellX/cellY) and sizing (spanX/spanY), with 2D drag/drop target mapping, collision checks, and width+height widget resize.
- **People widget:** Contact tiles show photos when available (initial fallback otherwise), open the contact on tap, and offer call/message on long-press when a phone number exists. Permission/empty states show clear contacts-access/add-favorites actions.
- **Bookmarks widget:** Replaces the dead Friend Stream placeholder with functional bookmark/shortcut targets (with safe fallbacks) and an Open Browser action. Existing `friend_stream` items migrate to the new widget.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass (JAVA_HOME JBR).
- Package `com.aisense.launcher`, versionCode `19`, versionName `1.8.0`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
