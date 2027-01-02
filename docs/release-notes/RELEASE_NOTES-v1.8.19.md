# AI Sense Launcher v1.8.19 (versionCode 38)

## What's new
- **P1 Weather unit toggle (F/C):** Added Temperature unit in Personalize > Settings with Fahrenheit/Celsius options (default Fahrenheit). The selection is persisted in DataStore, applies immediately (reactive), and is used consistently everywhere weather temperatures appear (clock/home weather display and forecast sheet current/high/low) through a single conversion/format path.
- **P1 Weather refresh status:** Forecast sheet shows last-updated time (localized short time, e.g. "Updated 3:42 PM") and an explicit Refresh action. Refresh shows visible state (idle/loading/success-updated timestamp/error). Refresh runs off the main thread; failed refresh keeps last known good data while showing a non-misleading error/status (timestamp not advanced on failure). Missing permission/location/network/malformed data is handled safely with no crash.
- **P2 Empty-page "Add to home" helper:** Empty home pages show a subtle centered Sense-styled hint card ("Tap + or long-press to add items") with an "Add to home" action that opens the existing add/personalize flow. The overlay is pass-through except the explicit action area, so it does not block drag/drop, swipe/pager, or widget touch. It hides automatically when items exist and works across page add/remove/reorder and restore.
- **P1 refinement (drag feel):** Added an 8dp movement dead-zone before drag visuals engage after long-press pickup to reduce jitter. Before threshold there is no drag offset and no remove-target highlighting/engagement; after threshold existing drag behavior is unchanged. Explicit Remove remains moved+released-over-Remove only; persistence/drop/grid mapping/cross-page logic unchanged.

## Build / tests
- Unit tests: `:app:testDebugUnitTest` PASS (BUILD SUCCESSFUL) with `JAVA_HOME=C:\Program Files\Android\Android Studio1\jbr`, `ANDROID_HOME=C:\Users\zacka\AppData\Local\Android\Sdk`.
- Builds: `:app:assembleDebug` PASS, `:app:assembleRelease` PASS.

## Release artifact
- APK: `releases/AI-Sense-Launcher-v1.8.19.apk`
- SHA256: `eedab4714316b5fb37c47a5393c02db7ddefc60d40393b13d1fbb34277635bdf`

## Manual verification notes (code-level; no emulator/device connected for on-device smoke)
- F/C toggle: `SettingsRepository` adds persisted `temp_unit` (default F) exposed as `settings.tempUnit`; Personalize > Settings shows Fahrenheit/Celsius options wired to DataStore; `SenseFlipClock` and forecast sheet render temps via `formatTemp/tempToUnit` (single conversion path). Unit change is reactive (settings flow) and does not trigger weather refetch.
- Refresh states: clock status shows Refreshing/Updated/Update failed/Unavailable states; forecast sheet has explicit Refresh with loading indicator and idle/loading/success/error status text. `loadWeather` runs on Dispatchers.IO; refresh keeps last known data on error (timestamp preserved) and shows safe messages.
- Empty-page hint: shown only when `items.isEmpty()` in `WidgetGridPage`; centered card is the only clickable area (overlay Box has no click handler) so pager/drag/long-press pass through outside card; action calls existing add/personalize flow.
- Drag dead-zone: `WidgetGrid` defers visual drag/overlay start until 8dp movement threshold after long-press pickup; no drag offset/remove-target engagement before threshold; cancel/end paths clear state.
- ADB/emulator smoke: `adb` not available on PATH/SDK platform-tools reported no connected devices (no emulator/device connected).

## Notes
- Package/app name unchanged: `com.aisense.launcher` / "AI Sense Launcher".
- No TODOs/placeholders added.
- Branding constraint: legacy-brand source/docs grep (excluding release APK binaries) is clean.

