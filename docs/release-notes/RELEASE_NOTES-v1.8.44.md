# AI Sense Launcher v1.8.44 (versionCode 63)

## Summary
- P2 Sense widget frame header/body chrome parity (`ui/widgets/SenseWidgets.kt`, `SenseWidgetFrame`): outer frame radius 10dp, body bg #D81B1F24, border 1dp #55FFFFFF. Header 34dp min height, gradient #4A4F57 -> #262A30, bottom divider 1dp #66000000. Title 13sp semibold #F2F2F2. Replaced green dot with Sense green vertical accent bar (3dp w x 14dp h, radius 2dp, #A6D84A) with 8dp spacing left of title. Title/content API unchanged; child widget body padding remains owned by child widgets.
- P2 People widget contact avatar/empty-state visual parity (`ui/widgets/SenseWidgets.kt`, `SensePeopleWidget`): empty state shows "No favorite contacts" (12sp #D3D8DE) and "Allow Contacts permission in Settings" (11sp #9FA8B2), centered with 12dp padding. Avatar 44dp circle with gradient #6D737B -> #4A5058 and 1dp #66FFFFFF border; initial 16sp bold white. Name label 10sp #ECEEF1, max 1 line ellipsis, 4dp spacing under avatar. Row padding 10dp horizontal / 8dp vertical. 4 contacts max; click-to-open contact behavior unchanged.

## Build / Test
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`<JBR path>`, ANDROID_HOME=`<Android SDK path>`): PASS (BUILD SUCCESSFUL in 2m 36s, 96 actionable tasks: 96 executed)
- Unit tests (`app/build/test-results/testDebugUnitTest/TEST-com.aisense.launcher.data.update.UpdateLogicTest.xml`): 4 tests, 0 failures, 0 errors, 0 skipped (100% pass; UAT gate >=50% satisfied)

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Case-insensitive source/docs legacy-brand-string grep (excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Quick Settings widget: header shows green vertical accent bar (not dot), 13sp title, dark gradient header (#4A4F57 -> #262A30), 1dp bottom divider, and frame uses 10dp radius with #D81B1F24 body / 1dp #55FFFFFF border. Toggle actions (Wi-Fi/Bluetooth/Flashlight/Brightness/Volume) still work; no layout clipping.
- People widget (contacts permission granted, favorites present): up to 4 contacts shown in one row; each avatar is 44dp circle with gradient/border; initial/photo renders; name label below avatar (10sp #ECEEF1, ellipsis). Tap contact opens contact; long-press shows call/message action when phone exists. No crash.
- People widget (no favorites / permission missing): empty state shows "No favorite contacts" (12sp #D3D8DE) and "Allow Contacts permission in Settings" (11sp #9FA8B2) centered with 12dp padding; tapping opens Contacts/settings as appropriate; no crash.
- Friend Stream/Bookmarks widget: uses same Sense widget frame chrome with no layout/content regression; bookmark links still open.
- General: widgets render without overlap/regression on home screen; no animation changes.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.44.apk`
- SHA256: `679211c60c497750dee3c6c6a7a13256d6963960d6f6eabe764c27a92048fbdd`
