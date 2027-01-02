# AI Sense Launcher v1.8.41 (versionCode 60)

## Summary
- P1 Home folder icon mini-preview Sense 2.1 parity (`ui/workspace/WidgetGrid.kt`, FolderShortcut): kept 56dp SenseIconPlate frame and centered the 2x2 preview with 6dp inner padding. Preview uses 2dp spacing and 19dp mini cells (5dp radius) with #2AFFFFFF fill and 0.5dp #33FFFFFF border. Existing app icon renders at 16dp centered (FIT_CENTER); empty slots remain subtle with no letter fallback. Folder label below remains unchanged. Folder open/long-press/drag behavior and member decoding unchanged; no clipping; no animation.
- P2 Drawer paged-mode page dots footer spacing/alignment parity (`ui/drawer/SenseAppDrawer.kt`): paginated footer is a full-width 28dp strip with 1dp #22FFFFFF top divider and #14000000 background, sitting directly above the bottom Home dock bar with no extra gap. Dots are centered with 4dp horizontal gap; active dot is 8dp #A6D84A with 1dp #55FFFFFF stroke, inactive dot is 6dp #66FFFFFF. Pager behavior and page count logic unchanged; no overlap at 360dp width; no animation.

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR>`, ANDROID_HOME=`<ANDROID_SDK>`): PASS (BUILD SUCCESSFUL)
- Unit tests: 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches) - verified.
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Home folder icon: create/open a home folder with 1-4 apps; folder icon shows 56dp plate with centered 2x2 mini-preview (2dp spacing, 19dp cells, 5dp radius).
- Mini cells: each cell shows #2AFFFFFF background with 0.5dp #33FFFFFF border; app icons render at 16dp centered (FIT_CENTER); missing/empty slots are subtle and empty (no letter fallback).
- Folder icon has 6dp inner padding and preview is centered with no clipping.
- Folder label below icon remains unchanged.
- Behavior: tap folder opens folder; long-press/drag folder behavior unchanged; member decoding unchanged.
- Drawer paged mode: open app drawer in paged mode (no search query) with multiple pages.
- Footer strip: full width, 28dp height, 1dp #22FFFFFF top divider, #14000000 background; sits directly above bottom Home dock bar with no extra padding gap.
- Dots: centered with 4dp horizontal gap; active page dot 8dp #A6D84A with 1dp #55FFFFFF stroke; inactive dots 6dp #66FFFFFF.
- Pager behavior: swipe pages and confirm dot tracking updates correctly; page count logic unchanged.
- Layout: no overlap between footer dots and bottom Home dock bar at 360dp width.
- No animation regressions observed.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.41.apk`
- SHA256: `0337dc26cb3fee78e9fcf0172222e7730f02f9633e9a0ba112866e3e1e96123e`
