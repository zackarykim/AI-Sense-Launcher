# AI Sense Launcher v1.8.38 (versionCode 57)

## Summary
- P1 Home drop-target placement highlight parity (`ui/workspace/WidgetGrid.kt`): drag landing cell highlight uses 10dp radius, fill #1A8BC34A, and 2dp #A6D84A border, plus a 3dp-inset 1dp #55D7FF9A inner glow for the soft Sense green landing-zone feel. Existing cell math/positioning/padding (6dp outer padding) preserved; highlight renders only while `dragTargetCell` is non-null. No drag/drop behavior or target calculation changes.
- P1 Dragged icon ghost visual parity (`ui/LauncherScreen.kt`): floating drag ghost is a 72dp rounded 14dp container with dark smoked plate background #CC2A2E34, 1dp #99A6D84A border, shadowElevation 14dp, scale 1.08x, alpha 0.96. Icon drawable remains centered at 58dp; when no icon is available, a white bold label initial is shown. No label chip below icon (icon-only ghost). Existing drag position, glide-back, remove/app-info interactions unchanged; no new animation added (existing glide-back remains).

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR>`, ANDROID_HOME=`<ANDROID_SDK>`): PASS (BUILD SUCCESSFUL)
- Unit tests: 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Home drag target highlight: drag an app/widget on the home grid and confirm the landing cell shows a 10dp green highlight (#1A8BC34A fill, #A6D84A 2dp border) with subtle inner inset glow (#55D7FF9A).
- Highlight visibility: confirm highlight appears only over the active target cell during drag and disappears immediately on drop/cancel.
- Dragged icon ghost (drawer): long-press/drag an app from drawer and confirm icon-only ghost (72dp dark smoked plate, 14dp radius, 1dp #99A6D84A border, no label chip), centered 58dp icon, 1.08x scale.
- Dragged icon ghost (home): long-press/drag a home icon and confirm same ghost treatment; initial-letter fallback renders white/bold when icon missing.
- Drag/drop placement: drop onto valid home cell places item as before; no target-calculation regression.
- Cancel/glide-back: release over invalid area/cancel path and confirm existing glide-back animation returns ghost cleanly with no stuck overlay/artifact.
- Remove/App info drag targets: drag to Remove and to App info targets; confirm existing behaviors unchanged and no ghost/highlight residue remains.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.38.apk`
- SHA256: `e4c30461066902b8fdce9c00e69f8bd1b54ecc6727c9d80ab1b4f06d9e7f014f`
