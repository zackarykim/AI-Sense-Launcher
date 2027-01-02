# AI Sense Launcher v1.8.43 (versionCode 62)

## Summary
- P2 Photo Stack widget Sense 2.1 polaroid frame parity (`ui/widgets/PhotoStackWidget.kt`): outer container kept as smoked-glass 10dp radius frame, bg #4422252A, 1dp #44FFFFFF border, 8dp padding. Back frames are layered polaroid cards with white fills #F1F1F1 and #FAFAFA, 1dp #D8D8D8 border, 3dp radius, 6dp shadow, rotations -7deg/+5deg, sizes 84%/87%. Front photo card uses white #FFFFFF, 3dp radius, 1dp #DDDDDD border, 10dp shadow, inner padding 8dp (top/sides) + 18dp bottom lip for polaroid feel. Empty state: title 15sp semibold white, hint 12sp #D6DADD, Sense-style "Select photos" button (bg #3A3F46, 1dp #7DBA2F border, #A6D84A text, 34dp height, 8dp radius). Existing photo picker, persist/load, tap-next/advance, and rotation/offset animation unchanged.
- P2 Headlines widget ticker strip Sense 2.1 chrome parity (`ui/widgets/HeadlinesWidget.kt`): outer container keeps 10dp radius with bg #5522252A and 1dp #44FFFFFF border. Ticker strip is 44dp height with gradient #4A4F57 -> #23272D -> #14171B, 1dp #88FFFFFF top border, 1dp #33000000 bottom border, 8dp horizontal padding. Arrow buttons are 28dp square, 7dp radius, bg #2F343A, 1dp #55FFFFFF border; arrow text #A6D84A 14sp bold. Label "TOP STORIES" 8sp bold #A6D84A with letterSpacing 1sp; headline text 11sp #F2F2F2, max 1 line ellipsis. Existing fetch/rotate/click behavior and clock/weather area unchanged.

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR path>`, ANDROID_HOME=`<Android SDK path>`): PASS (BUILD SUCCESSFUL in 27s, 96 actionable tasks: 18 executed, 78 up-to-date)
- Unit tests (`app/build/test-results/testDebugUnitTest/TEST-com.aisense.launcher.data.update.UpdateLogicTest.xml`): 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Case-insensitive source/docs legacy-brand-string grep (excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Photo Stack empty state: place widget and confirm title "Photo Stack" (15sp semibold white), hint (12sp #D6DADD), and Sense-style "Select photos" button (bg #3A3F46, 1dp #7DBA2F border, #A6D84A text, 34dp height, 8dp radius).
- Photo Stack with photos: select multiple photos and confirm layered polaroid look (back frames 84%/-7deg #F1F1F1 and 87%/+5deg #FAFAFA, 1dp #D8D8D8 border, 3dp radius, 6dp shadow; front card white #FFFFFF, 3dp radius, 1dp #DDDDDD border, 10dp shadow, 8dp top/side padding + 18dp bottom lip).
- Photo Stack behavior: photo picker opens and grants persistable URI; selected photos persist after relaunch; tap front photo opens viewer; Prev/Next advance photos with existing rotation/offset animation; Replace/Remove work as before. No clipping/crash.
- Headlines ticker strip: confirm dark metal news bar (44dp height, gradient #4A4F57 -> #23272D -> #14171B, 1dp #88FFFFFF top border, 1dp #33000000 bottom border, 8dp horizontal padding) with green accent.
- Headlines arrows/labels: prev/next buttons 28dp square, 7dp radius, #2F343A bg, 1dp #55FFFFFF border, #A6D84A 14sp bold arrows; "TOP STORIES" 8sp bold #A6D84A letterSpacing 1sp; headline 11sp #F2F2F2 single-line ellipsis.
- Headlines behavior: prev/next taps cycle headlines; loading/unavailable states unchanged; headline fetch/rotate behavior unchanged.
- Clock/weather area above ticker unchanged (layout/taps/refresh behavior unaffected). No overlap/regression.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.43.apk`
- SHA256: `95fb8c9545f8f6bd298ae3435a61930777ab27ef47b052249bac4b28ad0ad322`