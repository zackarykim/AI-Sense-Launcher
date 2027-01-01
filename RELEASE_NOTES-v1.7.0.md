# AI Sense Launcher v1.7.0

## What's new
- **App-widget action sheet & resize:** Long-pressing an Android app widget opens a Sense-styled action sheet (Move, Resize, App info, Remove). Resize uses grid-span controls with min/max and collision checks, persists the new size, and updates widget options.
- **Default home panel:** The launcher remembers your default home panel (default Screen 4 / panel 3), opens to it on startup, shows a HOME marker in Leap view, and lets you set the current page as home from Personalize > Settings.
- **Leap reduced motion:** Leap open/close is instant when system animator duration scale is 0; normal motion keeps the existing zoom/fade.

## Install / update
- Fresh install: download `releases/AI-Sense-Launcher-v1.7.0.apk`.
- Existing installs: use **Personalize > Updates > Check now** then **Download & install** after publish.

## Verification
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` pass.
- Release badging: package `com.aisense.launcher`, versionCode `16`, versionName `1.7.0`, app label `AI Sense Launcher`.
- Case-insensitive legacy-brand-name grep over tracked source/docs is clean.
