# AI Sense Launcher v1.8.46 (versionCode 65)

## Summary
- Settings tab visual parity polish for toggle rows and Default Home / Home panel cards (Sense 2.1 chrome).

## Changes
- **Settings ToggleRow parity (`ui/personalize/PersonalizeSheet.kt`)**: row container updated to 10dp radius, #262A30 fill, 1dp #22FFFFFF border, 52dp min height, and 12dp horizontal / 10dp vertical padding (click-to-toggle behavior preserved). Label set to 14sp #F0F2F5 Medium with weight(1f). Switch colors set to checked thumb #F2F2F2 / checked track #7DBA2F / unchecked thumb #D0D4DA / unchecked track #4A4F57 / unchecked border #777D86 / checked border transparent. `onToggle`/`onCheckedChange` behavior unchanged.
- **Settings Default Home / Home panel card parity (`ui/personalize/PersonalizeSheet.kt`)**: both cards use 10dp radius, #262A30 fill, 1dp #22FFFFFF border, 12dp padding. "Default Home App" title is 14sp semibold white with 12sp status (#A6D84A when active, #FFB74D when not). Active state shows right-side check "?" (#A6D84A, 16sp semibold); inactive state shows Sense-style small "Set" action (bg #3A3F46, 1dp #7DBA2F border, #A6D84A 12sp, 32dp min height, 8dp radius). "Home panel" title is 14sp semibold white with 12sp #C2C8D0 subtitle ("Home: Page X ? Viewing: Page Y"); "Set as home" replaced by Sense-style small "Set current" action with same chrome. Existing callbacks/values unchanged.

## Verification
- Unit tests: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (JAVA_HOME=`C:\Program Files\Android\Android Studio1\jbr`, ANDROID_HOME=`C:\Users\zacka\AppData\Local\Android\Sdk`) ? BUILD SUCCESSFUL in 36s (96 actionable tasks: 18 executed, 78 up-to-date).
- aapt: `name='com.aisense.launcher' versionCode='65' versionName='1.8.46'`, `application-label:'AI Sense Launcher'`.
- Release APK: `releases/AI-Sense-Launcher-v1.8.46.apk` SHA256: `3e54e75353b3f63b91457cf15e280f4ef269c75172ebc141398c688bedb7ab26`.
- Legacy-brand string guard: clean (exit code 1, no matches; excluded release APK binaries only).

## UAT checklist (manual)
- Settings toggles (checked/unchecked): row chrome/radius/border/height/padding, label color/size, switch thumb/track/border colors; tap row and tap switch both toggle. Covers unlock weather, clock rollback, squircle, icon frames, haptics, auto-update check.
- Default Home card: active state shows "Active" + green check; inactive state shows warning status + "Set" Sense action; tap row/action invokes default-home request.
- Home panel card: subtitle shows home/viewing pages; "Set current" Sense action updates home panel to current page.
- Confirm no clipping/regression at 360dp width.
