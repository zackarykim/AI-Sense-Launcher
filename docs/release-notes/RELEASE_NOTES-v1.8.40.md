# AI Sense Launcher v1.8.40 (versionCode 59)

## Summary
- P1 "Create folder" dialog Sense 2.1 chrome parity (`ui/LauncherScreen.kt`): replaced the default Material3 AlertDialog with a custom Sense-styled centered dialog. Full-screen dim backdrop #99000000 (tap dismiss = cancel), panel 16dp radius smoked-glass fill #EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF border, #22FFFFFF inner top highlight, 24dp outer margin. Title "Create folder" 20sp bold white with 96dp 2dp #7DBA2F accent underline. Body text 13sp #C8CDD4 ("Name the folder for ..."). Folder name OutlinedTextField keeps white/green focus colors with 10dp radius and "Folder name" label. Actions row right-aligned: "Cancel" (#D8DDE3, 14sp semibold) and "Create" (#A6D84A, 14sp semibold), 44dp min tap height. Existing create/cancel behavior and folder-member encoding unchanged. No clipping at 360dp width; keyboard/input behavior remains usable; no animation.
- P2 Drawer search field leading icon + clear action parity (`ui/drawer/SenseAppDrawer.kt`): added leading 16dp search icon (tint #BBDDE3E8) with 8dp start padding before icon and 8dp gap to text. Added trailing 16dp clear "X" button (tint #D8DDE3, 32dp touch target) shown only when query is non-empty; tap clears query with harmless focus behavior. Kept existing 34dp pill, fill #22FFFFFF, stroke 1dp #55FFFFFF, hint "Search" 13sp #BBDDE3E8, white text/cursor, and weight(1f) layout. No layout overlap with title or grid/list toggle at 360dp width; no search filtering regression; no animation.

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR>`, ANDROID_HOME=`<ANDROID_SDK>`): PASS (BUILD SUCCESSFUL)
- Unit tests: 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Create folder dialog (trigger by dropping one app onto another on home): dialog appears centered with #99000000 dim backdrop; panel uses smoked-glass gradient, 16dp radius, 1dp border, top highlight, 24dp outer margin.
- Title "Create folder" is 20sp bold white with 96dp #7DBA2F accent underline; body text is 13sp #C8CDD4.
- Folder name field shows "Folder name" label, 10dp radius, white text/cursor, green focus border/label.
- Actions: "Cancel" (#D8DDE3, 14sp semibold) and "Create" (#A6D84A, 14sp semibold) right-aligned, 44dp min tap height.
- Behavior: tap backdrop dismisses (cancel, no folder created); tap Cancel dismisses; tap Create creates folder with entered name (or "Folder" when blank) and removes dragged item; existing folder-member encoding unchanged.
- Keyboard: tapping name field opens keyboard; input remains usable; no clipping at 360dp width.
- Drawer search empty: open app drawer, search pill shows leading magnifier icon (16dp, #BBDDE3E8) at left, "Search" hint (13sp #BBDDE3E8), no clear X.
- Drawer search with query: type a query; leading icon remains; trailing X appears (16dp, #D8DDE3, 32dp touch target); filtering works as before.
- Clear action: tap X clears query text and shows full app list again; no crash; focus behavior harmless.
- Layout: no overlap between "All apps" title, search pill (icons/text/cursor), and grid/list toggle at 360dp width; 34dp pill styling unchanged.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.40.apk`
- SHA256: `a94d094a61fe10688b04664a1b98b99d5ed5ff1d76480a8c1bf7e6976dcb4c9e`
