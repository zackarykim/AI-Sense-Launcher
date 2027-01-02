# AI Sense Launcher v1.8.39 (versionCode 58)

## Summary
- P2 Drawer bottom Home pill icon glyph parity (`ui/drawer/SenseAppDrawer.kt`): replaced the text chevron "^" with a crisp 16dp white #F0F2F5 home glyph (roof + base canvas path). Pill content is now a horizontal Row (16dp icon + 6dp spacer + "Home" 13sp SemiBold #F0F2F5) centered inside the existing 132dp x 40dp pill. Kept existing onClose behavior, gradient/border/sheens, and pressed overlay. No layout overlap, no tap-target/behavior change, no animation.
- P2 App drawer empty/loading state Sense 2.1 typography parity (`ui/drawer/SenseAppDrawer.kt`): "Loading apps..." / "No apps found" render as 16sp Medium #D8DDE3 centered with subtle shadow (Color(0xAA000000), Offset(1f,1f), 2f blur). When apps exist but the current query matches none, a secondary "Try a different search" hint (12sp #9AA1AA) is shown below "No apps found". Existing empty/filter conditions and layout unchanged; no app loading/filtering behavior change; no animation.

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR>`, ANDROID_HOME=`<ANDROID_SDK>`): PASS (BUILD SUCCESSFUL)
- Unit tests: 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Drawer bottom Home pill: open app drawer and confirm bottom pill shows a white house icon (roof+base) to the left of "Home" (13sp semibold white), centered horizontally in the 132dp x 40dp pill; no chevron "^" text.
- Pill styling/behavior: confirm pill gradient/border/top sheen remain intact; press shows subtle darken overlay; tap pill closes drawer (same as before).
- Loading state: on a fresh/slow load where apps are empty, confirm "Loading apps..." shows centered as 16sp medium #D8DDE3 with subtle shadow.
- No-results state (non-empty query): type a query that matches no apps and confirm "No apps found" shows (16sp medium #D8DDE3, subtle shadow) with secondary "Try a different search" (12sp #9AA1AA) below it.
- No-results hint condition: clear the query so filtered is empty only due to actual empty app list (if reproducible) or confirm hint does NOT appear for the loading-apps case; hint appears only when query is non-empty and apps exist.
- Regression: search filtering, app tap launch, long-press drag, paged/list toggle, A-Z scrub, and drawer close swipe behavior unchanged.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.39.apk`
- SHA256: `9a3e1315a49576482ae51d425e0a491db59e8dc572a1af2646f75116317d7fad`
