# AI Sense Launcher v1.8.26

## What's new
- **P1 Flip clock visual micro-parity:** AM/PM badge anchored inside the hour card top-left corner (8dp inset), 10sp semi-bold `#D8DDE3` at 70% alpha, and hidden cleanly in 24-hour mode with no layout jump. Flip cards fixed to 92dp x 88dp (10dp radius, 8dp gap, colon-less centered layout) with 56sp bold centered numerals. Weather row tuned: left block baseline 12dp from plate bottom (city 15sp white with shadow, condition 12sp `#CFD4DC`, 2dp gap); right block baseline-aligned (date 11sp `#CFD4DC`, 4dp gap above temp; temp 28sp white bold; H/L 11sp `#D7DCE2` with 2dp gap and right-edge alignment). Weather icon is a fixed 28dp box placed 10dp left of the temp column and vertically centered to temp (tap target preserved). Existing clock/weather callbacks and refresh behavior unchanged; missing weather data keeps safe fallback.
- **P1 App drawer Evo 4G chrome parity:** Header bar fixed to 56dp with gradient `#4A4F57 -> #2A2E34 -> #1A1D21` and 1dp `#66000000` bottom divider. Title "All apps" 22sp bold white with shadow. Search field is a 34dp pill (18dp radius, `#22FFFFFF` fill, 1dp `#55FFFFFF` stroke) with "Search" hint 13sp `#BBDDE3E8` and white text/cursor. Replaced visible Pages/List text chrome with an icon-only grid/list toggle (32dp touch target, right-aligned, existing toggle behavior and accessibility contentDescription retained). Drawer body backdrop uses dark vertical gradient plus top inner highlight `#10FFFFFF` and bottom vignette `#33000000` (no new assets). Paginated dots footer is a 28dp strip with subtle `#22FFFFFF` top divider; active dot 8dp `#7DBA2F`, inactive 6dp `#66FFFFFF`. Search/filter and Pages/List behavior unchanged; no All/Frequent tabs added.
- **P2 Dock indicator + label micro-parity:** Page indicator uses 7 slots max as 8dp rotated diamonds centered on the arch curve, spaced 14dp center-to-center and positioned 10dp above the apex curve point. Active diamond fill `#A6D84A` with `#CCFFFFFF` 1dp stroke; inactive `#55FFFFFF` fill with `#22FFFFFF` stroke. Dock side labels ("All apps" / "Personalize", drawer state preserved) use 11sp medium white with shadow (`#99000000`, 1dp y, 2dp blur equivalent) and baseline placement 6dp above nav inset/safe area, centered under hit targets. Dock geometry, slots, and tap behavior unchanged.

## Verification
- Build/tests (worktree `angelfish-v1826-nitpick`, branch `work/v1.8.26-visual-nitpick` off `origin/main` / `1de08a4`):
  - `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"`
  - `ANDROID_HOME="C:\Users\zacka\AppData\Local\Android\Sdk"`
  - `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` -> **BUILD SUCCESSFUL** (96 actionable tasks)
- Case-insensitive source/docs legacy-brand-string grep (excluding `releases/*.apk`): `git grep -in htc -- ':!releases/*.apk'` -> **clean** (exit code 1, no matches).
- Package `com.aisense.launcher`, versionCode `45`, versionName `1.8.26`, app label `AI Sense Launcher`.

## Release artifact
- `releases/AI-Sense-Launcher-v1.8.26.apk`
- SHA256: `7be6fe243a5d81a8fc15b591cae14d6f6572c8149e166ec00df91f5945499d68`

## Manual verification checklist (UAT)
- Flip clock (360dp): 12-hour mode shows AM/PM badge inside hour card top-left (8dp inset), no overlap; 24-hour mode hides AM/PM with no gap/jump and stable card size. Cards 92x88, 8dp gap, numerals centered/legible. Clock tap opens alarm/clock; weather icon/temp/city/refresh taps still work; missing weather shows safe fallback.
- App drawer: 56dp header gradient/divider, "All apps" title, 34dp search pill, icon-only grid/list toggle (32dp target, a11y description) toggles Pages/List; search filters; paginated dots footer strip/divider/colors; no overlap with queued All/Frequent tabs area (none added).
- Dock: 7 diamond slots max on arch curve, active/inactive diamond styling, indicator state follows page; "All apps"/"Personalize" labels visible/positioned above nav inset; Phone/personalize/all-apps taps and long-press behaviors unchanged; no tap-target regression.
