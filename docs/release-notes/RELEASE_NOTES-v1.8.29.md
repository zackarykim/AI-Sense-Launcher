# AI Sense Launcher v1.8.29 (versionCode 48)

**Date:** 2027-01-01  
**Baseline:** origin/main v1.8.28 (`0ee1a2b`, versionCode 47)  
**Scope:** Post-v1.8.28 visual-parity nitpick batch (Personalize header/tabs + Leap View thumbnail chrome)

## Changes

### P1 - Personalize sheet Sense 2.1 header/tab chrome parity
- Header: fixed 56dp height with vertical gradient `#3A3E44 -> #25282D -> #1A1D21`.
- Title: "Personalize" (22sp, bold, white). Right action: "Done" (14sp, `#A6D84A`).
- Added 2dp Sense accent line (`#7DBA2F`) directly under the header.
- Tab rail: 44dp strip, background `#1F2328`, 1dp bottom divider `#33000000`.
- Selected tab: `#2A2E34` fill, white 12sp semibold label, 2dp `#7DBA2F` bottom indicator bar (full tab width).
- Unselected tab: `#BFC6CF` 12sp normal, no indicator.
- Tab order and all tab content/actions preserved (Scenes/Wallpaper/Widgets/Settings/Updates).
- Section labels: 12sp `#A6D84A` semibold (no extra decoration).
- List/setting row containers (where present): `#262A30` fill, 1dp `#22FFFFFF` border, 8dp radius, 12dp padding.
- No animation changes.

### P2 - Leap View panel thumbnail chrome parity
- Overlay background: `#D8101216`.
- Thumbnail frame: 8dp outer radius. Inactive border 1dp `#66FFFFFF`; active border 3dp `#A6D84A` (no "*" marker).
- Inner page preview content clipped to 6dp radius.
- Top label strip per thumbnail: 20dp `#66000000` across top; text "Panel {page+1}" (10sp semibold white, left padded 6dp).
- Home marker (default home page): bottom-left "Home" pill (9sp bold black text on `#A6D84A`, 6dp radius, 4dp horizontal / 2dp vertical padding). Existing default-home logic preserved.
- Footer hint: "Tap a panel to open. Press and hold, then drag to rearrange." (11sp `#99FFFFFF`, centered).
- Preserved behavior: tap select, long-press drag swap, default home badge logic, page content preview scale.
- No animation changes.

## Compliance / Constraints
- App name remains "AI Sense Launcher"; package remains `com.aisense.launcher`.
- No forbidden legacy-brand strings in source/strings/comments/docs (APK binary excluded).
- No TODOs/placeholders added.
- Visual parity only; no feature creep.

## Build / Test
- `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"`
- `ANDROID_HOME="C:\Users\zacka\AppData\Local\Android\Sdk"`
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` (see worker report for results)

## Manual verification checklist (UAT)
- Personalize header: 56dp, gradient, "Personalize" 22sp white, "Done" 14sp `#A6D84A`, 2dp green accent line.
- Personalize tabs: 44dp rail, selected = dark fill + white semibold + 2dp green indicator; unselected = `#BFC6CF` normal; no clipping at 360dp width.
- All Personalize tabs/actions work: Scenes apply/save/rename/delete, Wallpaper apply/pick/dim, Widgets add actions, Settings toggles/permissions/default-home/import-export/hidden apps, Updates check/download.
- Leap View: `#D8101216` overlay, 8dp frame radius, inactive/active borders, no "*" marker, top "Panel n" strip, bottom-left "Home" pill on default page, footer hint text.
- Leap behavior: tap selects page, long-press drag swaps pages, default home badge logic correct, 7-panel layout has no overlap/regression.
