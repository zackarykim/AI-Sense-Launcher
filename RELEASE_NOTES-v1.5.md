# AI Sense Launcher v1.5

## What's new
- **Clock/weather rebuild (exact Sense geometry):** Rebuilt the 4x2 clock widget as a 3-layer stack with a dark smoked-glass base plate, two stepped white split-flap tiles protruding above the base, metallic hinge pins/center split, and weather art/text anchored inside the dark base. Tap zones: digits open alarms, weather icon replays the weather overlay, temperature opens forecast, city opens location settings.
- **Dock arch + slider:** Raised the Rosie dock arch (86dp edge / 124dp apex) so controls sit inside the metallic curve, and made the page slider proportional/full-span across the arch with tangent rotation.
- **Gesture routing:** Home swipe up opens the app drawer; home swipe down expands the notification shade (StatusBarManager reflection). Drawer swipe down at the top closes the drawer.
- **Drag-and-drop fixes:** Edge-hold page turn uses 36dp / 450ms, floating dragged icon uses 1.15x scale / 0.92 alpha / 18dp shadow, origin icon hides while dragging, and target cell highlight uses Sense green.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.5.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `5`, versionName `1.5`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
