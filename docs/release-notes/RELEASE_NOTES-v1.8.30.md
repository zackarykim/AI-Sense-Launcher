# AI Sense Launcher v1.8.30 (versionCode 49)

**Date:** 2027-01-02  
**Baseline:** origin/main v1.8.29 (`01f75f0`, versionCode 48)  
**Scope:** Post-v1.8.29 visual-parity nitpick batch (Add-to-home quick menu + drawer A-Z rail/scrub bubble)

## Changes

### P1 - Long-press "Add to home" quick menu Sense 2.1 dialog parity
- Panel: 16dp radius, smoked-glass fill `#EE2B2F36 -> #F2181B20 -> #F2101215`, 1dp `#66FFFFFF` border, inner top highlight `#22FFFFFF`; width 82% (max 360dp), centered.
- Header: "Add to home" (20sp bold white), 2dp `#7DBA2F` accent underline (96dp) 4dp below title; subtitle "Personalize your home screen" (12sp `#B8BDC5`).
- Rows (Widgets/Wallpaper/Scene/Settings): 52dp min height, 12dp horizontal padding, full-width press overlay `#14FFFFFF`.
  - Leading icon plate: 34dp rounded square (8dp radius), gradient `#5A5F66 -> #2F343A`, 1dp `#44FFFFFF` border.
  - Icon glyph per row: Widgets=grid, Wallpaper=image, Scene=layers, Settings=gear (white `#F2F4F7`, 18dp).
  - Label 15sp semibold white; subtitle 11sp `#B0B6BE`; green dot bullet removed.
  - 1dp divider `#22FFFFFF` between rows (not after last).
- Footer: "Cancel" text action right-aligned (12sp `#D8DDE3`) closes menu; backdrop tap still closes.
- Existing actions/tab routing unchanged (Widgets->tab2, Wallpaper->tab1, Scene->tab0, Settings->tab3).

### P2 - Drawer A-Z index rail + scrub bubble Sense styling
- Rail: 18dp width, 4dp right padding; letters 9sp medium.
- Matched letters `#A6D84A`, unmatched `#88FFFFFF`; active scrubbed letter temporarily `#FFFFFF`.
- Touch behavior unchanged (scrub to scroll, haptic tick on letter change, bubble hide delay).
- Scrub bubble: 64dp, rounded 14dp, background `#E61A1D21`, border 1dp `#77A6D84A`, centered; letter 32sp bold `#A6D84A` with subtle shadow `#99000000`.
- Rail remains hidden in paginated mode when query is blank (existing condition) and shown in list/search mode.

## Compliance / Constraints
- App name remains "AI Sense Launcher"; package remains `com.aisense.launcher`.
- No forbidden legacy-brand strings in source/strings/comments/docs (APK binary excluded).
- No TODOs/placeholders added.
- Visual parity only; no feature creep; no animations added.

## Build / Test
- `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"`
- `ANDROID_HOME="C:\Users\zacka\AppData\Local\Android\Sdk"`
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease`

## Manual verification checklist (UAT)
- Add-to-home dialog: long-press empty home area opens dialog; panel radius/fill/border/top highlight match spec; header/title/accent/subtitle match.
- Rows: 4 rows (Widgets/Wallpaper/Scene/Settings) with icon plates/glyphs/labels/subtitles/dividers; 52dp min height; press overlay visible; no overlap at 360dp width.
- Actions/routing: Widgets opens Personalize tab2, Wallpaper tab1, Scene tab0, Settings tab3; Cancel closes; backdrop tap closes; back closes.
- Drawer A-Z rail: visible in list/search mode, hidden in paginated mode with blank query; 18dp rail / 4dp right padding; letter colors match (matched/ unmatched/active).
- Scrub behavior: scrub scrolls to letter, haptic tick on letter change, bubble appears centered (64dp, 14dp radius, border/shadow) and hides after delay; no overlap with drawer icons/content at 360dp width; no regression to drawer scroll/tap/drag.
