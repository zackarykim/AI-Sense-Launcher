# AI Sense Launcher v1.8.36 (versionCode 55)

## Summary
- P1 SenseIconPlate framed material parity for drawer/home icons: framed background gradient #78F4F6F8 -> #2E3A3F47 (45%) -> #6630343A, 56dp default, 14dp radius.
- P1 Framed plate treatment: 1dp border gradient #CCFFFFFF -> #55FFFFFF -> #33000000, top gloss #66FFFFFF -> #00FFFFFF over top 42%, bottom inner shadow #00000000 (65%) -> #44000000 (100%), and subtle 1dp inner bottom rim #22000000 (no blur API).
- P1 Drawer/home icon label consistency: drawer labels #FFFFFFFF / 11sp / 2 lines / ellipsis / centered / 13sp lineHeight / Shadow(#CC000000, 1f,1f, 3f). Home app/folder/shortcut labels 11sp white single-line with same shadow and 4dp spacer.
- Unframed icon backing unchanged. No icon size/alignment change. No launch/drag/menu behavior change. No animation.

## Build / Test
- `:app:testDebugUnitTest` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS
- `:app:assembleDebug` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS
- `:app:assembleRelease` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean.
- No TODOs/placeholders added in changed source.

## Manual verification checklist
- Framed icons (home + drawer): gloss/depth/border visible over light and dark wallpapers.
- Unframed mode: translucent backing unchanged.
- Drawer labels: white, readable, 2-line ellipsis, no overlap/cutoff in 4-column grid.
- Home app/folder labels: white, readable, single-line, consistent shadow, 4dp spacer.
- Tap/long-press/drag: app launch, drawer drag-to-home, home move, folder open/long-press menu unchanged.
- Drawer scroll, folder icon rendering unchanged.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.36.apk`
- SHA256: `80d0b3fab54ef686dd1a7521f8a22ea12564aaf81bb1475dd622665a82e55fd7`
