# Changelog

## v1.8.50 (2027-01-02) - versionCode 69

- FIX 1 (P1, Dock side-button press/idle visual): `ui/dock/RosieDock.kt` - left/right dock controls use 64dp(w)x56dp(h) touch targets with centered icon+label stack and 4dp gap. Pressed state draws a soft radial glow (#2AFFFFFF, 28dp radius) behind the icon only (no box/border); idle has no background. Close/All apps/Personalize labels and tap actions unchanged.
- FIX 2 (P1, Clock weather block alignment): `ui/clock/SenseFlipClock.kt` - left (city/condition) and right (date/temp/H-L) weather columns pinned to the same 12dp bottom baseline above the dark plate. Spacing set to city->condition 2dp, date->temp 4dp, temp->H/L 2dp. Temp and H/L right-aligned to the same 14dp inset; weather icon vertically centered to the temp row and 10dp left of temp text. Taps unchanged.
- FIX 3 (P1, Drawer adaptive icon padding/frame): `ui/drawer/SenseAppDrawer.kt` - framed drawer icons render at 40dp inside the 56dp plate (8dp inner padding, centered); unframed icons render at 48dp. Icon rendering uses FIT_CENTER alignment for consistent non-adaptive drawable handling without clipping.
- FIX 4 (P1, Folder popup action-row spacing): `ui/LauncherScreen.kt` - folder popup title row min height 44dp; Arrange/Rename/Close actions use 44dp min tap height with 12dp horizontal padding. Per-item "Remove" link uses 32dp min tap height with 4dp top spacing below label. Rename/remove/close callbacks unchanged.
- FIX 5 (P1, Drawer paged grid padding): `ui/drawer/SenseAppDrawer.kt` - paged grid contentPadding set to 12dp start/top/end and 12dp bottom with 16dp vertical spacing; 28dp footer strip above dock preserved. List mode keeps existing padding with bottom set to 12dp for breathing room.
- NEW 1 (P2, Personalize sheet drag handle): `ui/personalize/PersonalizeSheet.kt` - added centered drag handle (36dp x 4dp, 2dp radius, #66FFFFFF) 8dp below top edge and 8dp above title row; header gradient and accent line unchanged.
- NEW 2 (P2, Drawer header app-count subtitle): `ui/drawer/SenseAppDrawer.kt` - "All apps" header shows subtitle count ("N apps"/"1 app", or "N results"/"1 result" while searching) in 11sp #B8C0C8; updates with loaded apps/filter without overlapping search field.
- NEW 3 (P2, Leap view panel index badge): `ui/workspace/LeapWorkspace.kt` - each panel thumbnail shows a bottom-right page index badge ("n/7", 9sp #EAF0F5 on #66000000, 6dp radius, 4dp horizontal padding). Home badge remains bottom-left; active/home states and drag/select behavior unchanged.
- NEW 4 (P2, Widget frame title divider consistency): `ui/widgets/SenseWidgets.kt` - Sense widget frame adds 1dp top highlight #22FFFFFF above the header gradient, keeps bottom divider #66000000, and adds 2dp body top spacing for cleaner header/content separation.
- NEW 5 (P2, Dock center pill pressed-state gloss): `ui/dock/RosieDock.kt` - Phone pill press darkens fill by 8% (#14000000 overlay) and slightly reduces top gloss alpha; idle gloss/shape/colors unchanged. Tap and long-press behavior unchanged.


## v1.8.49 (2027-01-02) - versionCode 68

- FIX 1 (P1, App Drawer icons): `ui/drawer/SenseAppDrawer.kt` + `ui/icons/AppIconCache.kt` - drawer grid keys/binds icons by strict component key (`packageName/activityName`) via thread-safe `AppIconCache`. Icon loads use `getActivityIcon` with `getApplicationIcon` fallback and allocate a brand-new `Bitmap` + fresh `Canvas` per drawable; grid items use `componentKey` for stable identity.
- FIX 2 (P1, Rosie dock arch/indicator): `ui/dock/RosieDock.kt` - dock top edge rebuilt as a smooth 64-segment cosine dome (`pow(1.35)`) with horizontal tangents (no sharp apex). Added faint smoked-glass curved track (`#33FFFFFF`, 2dp) and a curved glowing white capsule indicator (`5dp`, round caps) sized by page count and tracking pager position across the arch.
- FIX 3 (P1, Clock weather artwork): `ui/clock/SenseFlipClock.kt` + `ui/weather/WeatherCanvasIcons.kt` - always renders `WeatherCanvasIcon(conditionCode, isDay)` anchored bottom-end offset (-68dp, -20dp), 96dp x 68dp, bridging minutes tile into the glass base plate. WMO mapping renders clear sun/moon, partly cloudy, rich overcast cumulus, rain/thunder, snow, and fog with safe fallback for unknown states.
- FIX 4 (P1, Drawer dock parity): `ui/drawer/SenseAppDrawer.kt` - replaced flat bottom bar with the same curved `RosieDock` component. Drawer mode uses left "Close" (downward triangle) action that closes the drawer; center Phone pill and right Personalize action remain wired.
- FIX 5 (P1, Sense gloss/icon polish): `ui/dock/RosieDock.kt`, `ui/personalize/PersonalizeSheet.kt` (existing setting), `data/persistence/*` defaults - dock left emblem is a crisp filled triangle above a 2x2 grid with soft shadow; Phone pill has subtle upper-half glass reflection gradient. "Classic Icon Frames" remains toggleable (default true) and icon frames are centered with crisp padding.
- NEW 1 (P2, Drawer spacing): `ui/drawer/SenseAppDrawer.kt` - icon-label gap 6dp, label 11sp #FFFFFFFF lineHeight 12sp max 2 lines centered with shadow (#CC000000, 1,1 blur 3), grid cell vertical padding 2dp.
- NEW 2 (P2, Dock label parity): `ui/dock/RosieDock.kt` - All apps/Close/Personalize labels 11sp medium #F0F2F5 with shadow #AA000000 (0,1,2), 4dp icon-label gap, labels 6dp above nav inset.
- NEW 3 (P2, Clock text spacing): `ui/clock/SenseFlipClock.kt` - condition line 12sp #D7DCE2 2dp under city; city/condition left padding 14dp; temp block right padding 14dp; H/L 11sp #D0D6DE with 6dp gap from temp.
- NEW 4 (P2, Drawer backdrop): `ui/drawer/SenseAppDrawer.kt` - backdrop gradient #F214161A -> #F81B1E23 -> #FC101215 with top sheen (#14FFFFFF -> transparent, top 20%) and bottom vignette (#33000000, bottom 25%).
- NEW 5 (P2, Phone pill alignment): `ui/dock/RosieDock.kt` - Phone pill content centered row (22dp handset icon + 8dp gap + 16sp semibold label), 18dp horizontal padding, 156dp x 50dp pill preserved.

## v1.8.48 (2027-01-02) - versionCode 67

- P2 Wallpaper tab system-wallpaper row Sense 2.1 parity (`ui/personalize/PersonalizeSheet.kt`, `WallpaperTab`): system wallpaper row uses the same Sense card chrome as procedural wallpaper rows (10dp radius, #262A30 fill, 1dp #22FFFFFF border; selected when wallpaper type is "system" => 2dp #7DBA2F border + 10dp #A6D84A check dot). Row shows "System wallpaper" label with subtitle "Current gallery wallpaper" (selected) / "Gallery image" (not selected) (11sp, #B8BDC0). Thumbnail is a 44dp rounded 8dp frame; shows system wallpaper preview when a system URI is present, otherwise a neutral #3A3F46 placeholder with "S". Tapping the row opens the existing system wallpaper picker; "Choose from gallery" remains below as a secondary action. Procedural wallpaper selection callbacks unchanged; no crash when system URI is missing/unreadable; no layout regression at 360dp width; no animation.
- P2 Carbon Fiber wallpaper contrast/texture micro-parity (`ui/personalize/ProceduralWallpapers.kt`, `CarbonFiberWallpaper` only): base set to #121416; weave cells tuned to dark #1B1E22 / light #101214 with existing 18f step/pattern/offset logic unchanged. Vignette tuned to Transparent -> #B0000000, center (w/2f, h*0.45f), radius w*0.85f. Added subtle top sheen (#10FFFFFF -> Transparent over top 18% height). No change to other wallpapers; no performance regression; no animation.

## v1.8.47 (2027-01-02) - versionCode 66

- P2 Crimson Streaks default wallpaper palette micro-parity (`ui/personalize/ProceduralWallpapers.kt`, `CrimsonStreaksWallpaper` only): base background set to #060607. Center glow radial set to #44E53935 -> #14000000 -> Transparent, radius w*0.9 at (w*0.56f, h*0.44f). Ribbon color tuning: deep base #7A0000 (alpha 0.85/0.75), mid #EF3A36 (0.80/0.72/0.50), highlight #FF9A90 (0.72/0.62), core #FFFFFF (0.36/0.30). Existing ribbon positions/thicknesses/paths and blend mode unchanged. No change to Carbon Fiber/Sense Grass/System wallpaper handling. No performance regression. No animation.
- P2 Sense Grass wallpaper highlight/bokeh micro-parity (`ui/personalize/ProceduralWallpapers.kt`, `SenseGrassWallpaper` only): sunbeam radial center at (w*0.68f, h*0.12f) set to #22FFF6B8 -> Transparent, radius w*0.58f. Bokeh alpha values set to 0.18/0.13/0.11/0.10/0.11/0.07 (same positions/sizes). Bright blade palette set to #8FD14A, #AEE06A, #D2EE8A (dark/mid layers unchanged). Hill shapes/blade counts/layers unchanged. No performance regression. No animation.


## v1.8.47 (2027-01-02) - versionCode 66

- P2 Crimson Streaks wallpaper palette micro-parity (`ui/personalize/ProceduralWallpapers.kt`, `CrimsonStreaksWallpaper`): base background deepened to #060607. Center glow radial tuned to #44E53935 -> #14000000 -> Transparent, radius w*0.9 at (w*0.56f, h*0.44f). Ribbon palette tuned: deep base #7A0000 (alpha 0.85/0.75), mid #EF3A36 (0.80/0.72/0.50), highlight #FF9A90 (0.72/0.62), core #FFFFFF (0.36/0.30); extra depth ribbons follow same base/mid palette. Ribbon positions, thicknesses, paths, and blend mode unchanged; no behavior/animation change.
- P2 Sense Grass wallpaper highlight/bokeh micro-parity (`ui/personalize/ProceduralWallpapers.kt`, `SenseGrassWallpaper`): sunbeam radial tuned to #22FFF6B8 -> Transparent, radius w*0.58f at (w*0.68f, h*0.12f). Bokeh alpha values tuned to 0.18/0.13/0.11/0.10/0.11/0.07 (positions/sizes unchanged). Bright blade palette tuned to #8FD14A, #AEE06A, #D2EE8A (dark/mid layers unchanged). Hill shapes, blade counts, and layers unchanged; no behavior/animation change.

## v1.8.46 (2027-01-02) - versionCode 65

- P2 Settings ToggleRow Sense 2.1 row/switch parity (`ui/personalize/PersonalizeSheet.kt`, `ToggleRow`): row container set to 10dp radius, #262A30 fill, 1dp #22FFFFFF border, 52dp min height, and 12dp horizontal / 10dp vertical padding (click-to-toggle preserved). Label set to 14sp #F0F2F5 Medium with weight(1f). Switch colors set to checkedThumb #F2F2F2, checkedTrack #7DBA2F, uncheckedThumb #D0D4DA, uncheckedTrack #4A4F57, uncheckedBorder #777D86, checkedBorder transparent. onToggle/onCheckedChange behavior unchanged; no behavior regression; no animation.
- P2 Settings Default Home / Home panel card Sense 2.1 chrome parity (`ui/personalize/PersonalizeSheet.kt`, `SettingsTab`): both cards use 10dp radius, #262A30 fill, 1dp #22FFFFFF border, 12dp padding. "Default Home App" title 14sp semibold white; status 12sp (#A6D84A active, #FFB74D not active). Active shows "✓" #A6D84A 16sp semibold; inactive shows Sense-style small "Set" action (bg #3A3F46, 1dp #7DBA2F border, #A6D84A 12sp, 32dp min height, 8dp radius). "Home panel" title 14sp semibold white; subtitle 12sp #C2C8D0 ("Home: Page X • Viewing: Page Y"). "Set as home" replaced by Sense-style small "Set current" action with same chrome. Existing callbacks/values unchanged; no clipping/regression at 360dp width; no animation.

## v1.8.45 (2027-01-02) - versionCode 64

- P2 Friend Stream widget feed card parity (`ui/widgets/SenseWidgets.kt`, `SenseFriendStreamWidget`): verified/aligned widget body padding 8dp and row spacing 6dp. Each feed card uses 8dp radius, #2A2F35 background, 1dp #33FFFFFF border, and 8dp padding. Source row shows source (11sp bold #A6D84A, left) and time (10sp #AAB2BC, right). Message text is 12sp #EDF0F2, maxLines 2, ellipsis, lineHeight 15sp. 1dp #1AFFFFFF divider sits below source row with 2dp top / 4dp bottom spacing for Sense list feel. Placeholder items/content and no-click behavior unchanged; no functional/layout/animation changes.
- P2 Weather unlock overlay visual tone parity (`ui/weather/WeatherUnlockOverlay.kt`): static color-constant-only tuning with no timing/animation/behavior changes. Rain wash darkened to #1A001018 (cooler); rain streak base color set to #66A8D4FF with existing fade alpha retained. Sunny wash set to #14FFD36A (subtle golden); sun ray/glow palette aligned to warm clock-icon tones (#FFF3A3/#FFC233/#FF8A00 range). Cloudy/Fog neutral wash set to #120F141A. Snow cool wash set to #10202A33. Wiper/rain/snow behavior, durations, easing, and non-blocking touch passthrough unchanged.

## v1.8.44 (2027-01-02) - versionCode 63

- P2 Sense widget frame header/body chrome parity (`ui/widgets/SenseWidgets.kt`, `SenseWidgetFrame`): outer frame set to 10dp radius, body background #D81B1F24, border 1dp #55FFFFFF. Header uses 34dp min height with gradient #4A4F57 -> #262A30 and bottom divider 1dp #66000000; title text set to 13sp semibold #F2F2F2. Replaced green dot with a small Sense green vertical accent bar (3dp width x 14dp height, 2dp radius, #A6D84A) left of title with 8dp spacing. Child widget body padding and title/content API unchanged. Quick Settings, People, and Bookmarks (Friend Stream) widgets share the same frame treatment with no functional regression.
- P2 People widget contact avatar/empty-state visual parity (`ui/widgets/SenseWidgets.kt`, `SensePeopleWidget`): empty state shows "No favorite contacts" (12sp, #D3D8DE) and "Allow Contacts permission in Settings" (11sp, #9FA8B2) centered with 12dp padding. Contact avatars are 44dp circles with gradient #6D737B -> #4A5058 and 1dp #66FFFFFF border; initials render 16sp bold white. Name label renders below avatar as 10sp #ECEEF1, max 1 line ellipsis, with 4dp spacing. Row padding set to 10dp horizontal / 8dp vertical; 4-contact max and click-to-open contact behavior unchanged. No crash when permission is missing.

## v1.8.43 (2027-01-02) - versionCode 62

- P2 Photo Stack widget Sense 2.1 polaroid frame parity (`ui/widgets/PhotoStackWidget.kt`): outer container set to smoked-glass frame radius 10dp, bg #4422252A, border 1dp #44FFFFFF, padding 8dp. Back polaroid frames use white fills #F1F1F1/#FAFAFA, border 1dp #D8D8D8, radius 3dp (sharper corners), shadow 6dp, rotations -7deg/+5deg, sizes 84%/87%. Front photo card uses white #FFFFFF, radius 3dp, border 1dp #DDDDDD, shadow 10dp, padding 8dp top/side + 18dp bottom for polaroid lip feel. Empty state uses "Photo Stack" 15sp semibold white, hint 12sp #D6DADD, and Sense-style "Select photos" action (bg #3A3F46, border 1dp #7DBA2F, text #A6D84A, 34dp height, 8dp radius). Existing photo picker, persist/load, tap-open behavior, Prev/Next/Replace/Remove actions, and rotation/offset animation unchanged. No crash on empty/missing photos; no behavior regression.
- P2 Headlines widget ticker strip Sense 2.1 chrome parity (`ui/widgets/HeadlinesWidget.kt`): outer container keeps radius 10dp with bg #5522252A and border 1dp #44FFFFFF. Ticker strip is 44dp with gradient #4A4F57 -> #23272D -> #14171B, top border 1dp #88FFFFFF, bottom border 1dp #33000000, horizontal padding 8dp. Arrow buttons are 28dp square, radius 7dp, bg #2F343A, border 1dp #55FFFFFF; arrow text #A6D84A 14sp bold. Label "TOP STORIES" 8sp bold #A6D84A letterSpacing 1sp; headline text 11sp #F2F2F2 max 1 line ellipsis. Existing fetch/rotate/click behavior and clock/weather area unchanged. Loading/unavailable states remain safe; no behavior regression; no animation.

## v1.8.42 (2027-01-02) - versionCode 61

- P2 Quick Settings widget toggle control fidelity (ui/widgets/SenseWidgets.kt, SenseQuickSettingsWidget + QuickToggle): toggle tile set to 44dp x 44dp, radius 9dp. Idle gradient #5C6168 -> #35393F -> #24282D; active gradient #6A7078 -> #3D4249 -> #2A2F35. Border 1dp #77FFFFFF (top) -> #18FFFFFF (bottom). Icon 20dp white #F5F5F5 centered. Green LED bar 24dp(w) x 3dp(h), radius 2dp, bottom padding 5dp; off #2C3035, on #8BC34A with subtle glow (shadow/ambient #998BC34A). Label 9sp #E6E6E6 medium, max 1 line, 4dp above-to-label spacing. Row padding horizontal 6dp/vertical 8dp; existing spaced arrangement unchanged. Existing tap actions/intents/flashlight behavior unchanged. No clipping at 4x1 widget width. No behavior regression. No animation.
- P2 Music controller widget Sense 2.1 control/layout fidelity (ui/widgets/MusicWidget.kt): outer frame rounded 10dp, smoked glass gradient #D82A2E34 -> #EE14171B, border 1dp #55FFFFFF, padding 10dp. Album art 60dp rounded 8dp, bg #343940, border 1dp #66FFFFFF; placeholder note glyph 22sp #D8DDE3. Title 13sp semibold #FFFFFF, artist 11sp #C2C8D0, 2dp gap, maxLines 1 ellipsis. Transport buttons 34dp rounded 9dp. Prev/Next idle gradient #5A5F66 -> #34383E -> #23272D white symbol. Play/Pause highlighted gradient #6A7078 -> #3D4249 -> #2A2F35 with symbol #A6D84A. Border 1dp #77FFFFFF->#18FFFFFF. Notification access prompt/behavior and media control actions unchanged. No text overlap in 4x1 size. No behavior regression. No animation.

## v1.8.41 (2027-01-02) - versionCode 60

- P1 Home folder icon mini-preview Sense 2.1 parity (WidgetGrid FolderShortcut): kept 56dp SenseIconPlate frame and centered the 2x2 preview with 6dp inner padding. Preview uses 2dp spacing and 19dp mini cells (5dp radius) with #2AFFFFFF fill and 0.5dp #33FFFFFF border. Existing app icon renders at 16dp centered (FIT_CENTER); empty slots remain subtle with no letter fallback. Folder label below remains unchanged. Folder open/long-press/drag behavior and member decoding unchanged; no clipping; no animation.
- P2 Drawer paged-mode page dots footer spacing/alignment parity (SenseAppDrawer): paginated footer is a full-width 28dp strip with 1dp #22FFFFFF top divider and #14000000 background, sitting directly above the bottom Home dock bar with no extra gap. Dots are centered with 4dp horizontal gap; active dot is 8dp #A6D84A with 1dp #55FFFFFF stroke, inactive dot is 6dp #66FFFFFF. Pager behavior and page count logic unchanged; no overlap at 360dp width; no animation.

## v1.8.40 (2027-01-02) - versionCode 59

- P1 "Create folder" dialog Sense 2.1 chrome parity (LauncherScreen): replaced the default Material3 AlertDialog with a custom Sense-styled centered dialog. Full-screen dim backdrop #99000000 (tap dismiss = cancel), panel 16dp radius smoked-glass fill #EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF border, #22FFFFFF inner top highlight, 24dp outer margin. Title "Create folder" 20sp bold white with 96dp 2dp #7DBA2F accent underline. Body text 13sp #C8CDD4. Folder name OutlinedTextField keeps white/green focus colors with 10dp radius and "Folder name" label. Actions row right-aligned: "Cancel" (#D8DDE3, 14sp semibold) and "Create" (#A6D84A, 14sp semibold), 44dp min tap height. Existing create/cancel behavior and folder-member encoding unchanged; no clipping at 360dp width; keyboard/input behavior remains usable; no animation.
- P2 Drawer search field leading icon + clear action parity (SenseAppDrawer): added leading 16dp search icon (tint #BBDDE3E8) with 8dp start padding and 8dp gap to text, plus trailing 16dp clear "X" button (tint #D8DDE3, 32dp touch target) shown only when query is non-empty; tap clears query with harmless focus behavior. Kept existing 34dp pill (fill #22FFFFFF, 1dp #55FFFFFF stroke), hint "Search" 13sp #BBDDE3E8, white text/cursor, and weight(1f) layout. No layout overlap with title or grid/list toggle at 360dp width; no search filtering regression; no animation.

## v1.8.39 (2027-01-02) - versionCode 58

- P2 Drawer bottom Home pill icon glyph parity (SenseAppDrawer): replaced text chevron "^" with a crisp 16dp white #F0F2F5 home glyph (roof + base canvas path). Pill content is now a horizontal Row (16dp icon + 6dp spacer + "Home" 13sp SemiBold #F0F2F5) centered inside the existing 132dp x 40dp pill. Kept existing onClose behavior, gradient/border/sheens, and pressed overlay; no layout overlap or animation.
- P2 App drawer empty/loading state Sense 2.1 typography parity (SenseAppDrawer): "Loading apps..." / "No apps found" now render as 16sp Medium #D8DDE3 centered with subtle shadow (#AA000000, 1f/1f, 2f blur). When no apps match a non-empty query, a secondary "Try a different search" hint (12sp #9AA1AA) is shown below "No apps found". Existing empty/filter conditions and layout unchanged; no app loading/filtering behavior change; no animation.

## v1.8.38 (2027-01-02) - versionCode 57

- P1 Home drop-target placement highlight parity (WidgetGrid): active drag landing cell highlight uses 10dp radius with fill #1A8BC34A and 2dp #A6D84A border, plus a 3dp-inset 1dp #55D7FF9A inner glow for a soft Sense green landing-zone feel. Existing cell math/positioning/6dp outer padding preserved; highlight shown only when dragTargetCell is non-null. No drag/drop behavior or target calculation changes.
- P1 Dragged icon ghost visual parity (LauncherScreen drawer/home drag): floating drag ghost is 72dp rounded 14dp with dark smoked plate background #CC2A2E34, 1dp #99A6D84A border, shadowElevation 14dp, scale 1.08x, alpha 0.96. Icon remains centered at 58dp; missing-icon fallback shows white bold label initial. Label chip removed (icon-only ghost). Existing drag position, glide-back, remove/app-info interactions unchanged; no new animation (existing glide-back remains).
## v1.8.37 (2027-01-02) - versionCode 56

- P1 Flip-clock card face/hinge micro-parity (SenseFlipClock): top half face gradient #FFFFFF -> #F1F3F6 with top gloss strip increased to #66FFFFFF -> transparent over top 16dp and added bottom seam shadow #00000000 -> #12000000 over bottom 8dp. Bottom half face gradient set to #ECEFF3 -> #D7DBE1 with top seam shadow kept at #18000000 over 10dp. Numeral color set to #1A1C1F with crisp shadowless rendering. Hinge pins redrawn as round metallic pins (outer ring #2A2D31 radius 4.5dp, metal fill gradient #AAB0B8 -> #5A6068 -> #3A3F45 radius 3.5dp, specular dot #88FFFFFF radius 1.2dp at -1dp/-1.2dp) while keeping center seam line treatment unchanged. AM/PM label on hour card set to #5A5F66 11sp bold at existing position. No flip timing/behavior, 12h/24h logic, tap callback, layout/size, or animation changes.
- P2 Weather canvas icon Sense palette/clarity micro-parity (WeatherCanvasIcons): sun glow #77FFE57A/#22FFC94A, rays #FFD86A (even) / #FFCC4A (odd) at 2.5dp/1.8dp stroke, body radial #FFF3A3 -> #FFC233 -> #FF8A00, highlight #66FFFFFF. Cloud colors updated (normal base #FFFFFF/mid #DCE3EA/shadow #AEBBC7; dark base #D7DEE5/mid #AAB6C2/shadow #7F8D99) with shadow oval alpha reduced ~10% for cleaner look; puff layout unchanged. Rain drops #A9D7FF at 2.2dp stroke. Thunder bolt fill #FFF59A stroke #FFD86A. Moon body #F4F4E6 -> #DADACC -> #BEBEAE, crescent cut #1A2030 kept, glow #2AFFFFEE. Fog lines #AFC2CFD8 at 3.5dp. Weather kind mapping/sizing/positioning and tap/refresh behavior unchanged; no animation.

## v1.8.36 (2027-01-02) - versionCode 55

- P1 SenseIconPlate framed material parity (drawer/home): framed plate gradient updated to #78F4F6F8 -> #2E3A3F47 (45%) -> #6630343A with 56dp default size and 14dp radius. Border updated to 1dp gradient #CCFFFFFF -> #55FFFFFF -> #33000000. Top gloss overlay is #66FFFFFF -> #00FFFFFF over the top 42%. Bottom inner shadow is #00000000 (65%) -> #44000000 (100%). Added subtle 1dp inner bottom rim (#22000000) for depth with no blur API. Unframed translucent backing remains unchanged. No icon size/alignment change and no animation.
- P1 Drawer/home icon label shadow + typography consistency: drawer app labels use #FFFFFFFF, 11sp, 2 lines, ellipsis, centered, 13sp line height, and Shadow(#CC000000, 1f/1f, 3f blur). Home app/folder/shortcut labels use 11sp white single-line labels with the same shadow and 4dp label spacer. Label text content and launch/drag behavior unchanged.

## v1.8.35 (2027-01-02) - versionCode 54

- P1 Personalize Settings tab Sense 2.1 chrome parity: grid size selector replaced with Sense-style segmented chips (40dp min height, 8dp radius). Selected state uses #3A3F46 fill, 1dp #7DBA2F border, #A6D84A semibold text; unselected uses #2A2E34 fill, 1dp #44FFFFFF border, white text. Options and grid-selection callback remain unchanged (4x5, 4x6, 5x5). Weather location actions restyled: "Use city" is a primary Sense-style action (44dp min height, 8dp radius, #3A3F46 bg, 1dp #7DBA2F border, #A6D84A semibold text); "Use device location" is secondary (44dp min height, 8dp radius, #2F343A bg, 1dp #44FFFFFF border, white text). Manual city OutlinedTextField keeps existing colors/behavior with 10dp outline radius. Hidden apps rows use 10dp radius cards (#262A30 fill, 1dp #22FFFFFF border, 44dp min height), 14sp white label, and right-aligned state text ("Hidden" #FFB74D / "Visible" #A6D84A, 12sp semibold). Tap-to-toggle hide/unhide behavior unchanged. No 360dp clipping and no animation.
- P2 Personalize Updates tab Sense 2.1 chrome parity: status card uses 10dp radius #262A30 fill, 1dp #22FFFFFF border, 12dp padding with existing version/status/last-checked fields preserved. "Check now" is a Sense-style primary action (44dp min height, 8dp radius, #3A3F46 bg, 1dp #7DBA2F border, #A6D84A semibold text; disabled state uses muted #666666 text/border). "Download & install" (when update available) is a secondary/positive action (#2F3A2A bg, 1dp #7DBA2F border, #CFE8A8 semibold text, same min height) with existing download/install gating. Progress bar keeps LinearProgressIndicator with 6dp rounded track (#3A3F46) and #7DBA2F progress; percentage text remains. "What's new" notes box uses matching card chrome (#262A30, 1dp #22FFFFFF, 10dp radius). Update check/download/install callbacks, gating, and status text behavior unchanged; no 360dp layout regressions; no animation.

## v1.8.34 (2027-01-02) - versionCode 53

- P1 Personalize Scenes tab Sense 2.1 chrome parity: "Save current as..." row keeps OutlinedTextField with 10dp radius; Save is a Sense-style compact action (40dp min height, 8dp radius, #3A3F46 bg, 1dp #7DBA2F border, #A6D84A 13sp semibold) instead of filled Material Button. Scene cards use 10dp radius, #262A30 fill, 1dp #22FFFFFF border; active scene uses 2dp #7DBA2F border plus small "Active" badge (9sp bold black on #A6D84A pill, 6dp radius). Title 14sp semibold white; subtitle 11sp #B8BDC0. Apply is a Sense-style text action (#A6D84A 12sp semibold); Delete is shown only for deletable non-default scenes (#FF8A80 12sp); actions use 44dp min tap height with no default TextButton chrome mismatch. Save/apply/delete/rename behavior and default-scene protection unchanged; no 360dp clipping; no animation.
- P2 Personalize Wallpaper tab selection rows Sense 2.1 chrome parity: wallpaper rows use 10dp radius, #262A30 fill, 1dp #22FFFFFF border; selected row uses 2dp #7DBA2F border and right-side green check dot (10dp #A6D84A) instead of ACTIVE badge text. Preview thumbnail is 44dp with 8dp radius and 1dp #44FFFFFF frame. Label is 14sp semibold white and stays white when selected. System wallpaper action is a Sense-style secondary action ("Choose from gallery", 44dp min height, 8dp radius, #2F343A bg, 1dp #44FFFFFF border, white 13sp text) instead of default Material Button. Helper text "Uses the system wallpaper picker." remains 11sp #999999. Wallpaper selection/picker callbacks unchanged; no 360dp clipping/regression; no animation.

## v1.8.33 (2027-01-02) - versionCode 52

- P1 Home app/folder long-press context menu Sense 2.1 chrome parity: both menu panels use 16dp radius smoked-glass fill (#EE2B2F36 -> #F2181B20 -> #F2101215), 1dp #66FFFFFF border, #22FFFFFF inner top highlight, and 24dp outer margin. Titles (app name / "Folder") use 20sp bold white with 2dp #7DBA2F accent underline (84dp) 4dp below title. Actions use ActionSheetRow-style rows (48dp min height, 12dp horizontal padding, 14sp medium white, #14FFFFFF pressed overlay, 1dp #22FFFFFF dividers). App menu keeps shortcut order then App Info, Uninstall, Remove (danger #FF8A80), Cancel. Folder menu keeps rename field (existing behavior/colors, 10dp outline radius) plus Save (#A6D84A), Remove (#FF8A80), Cancel (#D8DDE3) actions. Backdrop dismiss and existing callbacks unchanged; no 360dp clipping; no animation.
- P2 Personalize Widgets tab add-cards/list rows Sense 2.1 chrome parity: widget add cards use 10dp radius #262A30 fill, 1dp #22FFFFFF border, 12dp padding, 14sp semibold white title, 11sp #B8BDC0 subtitle, and compact Sense-style Add action (34dp min height, 8dp radius, #3A3F46 bg, 1dp #7DBA2F border, #A6D84A 12sp semibold). Android widget/shortcut pick and Add app shortcut controls use Sense-style secondary action treatment (#2F343A bg, 1dp #44FFFFFF border, white text, 44dp min height). Expanded app shortcut rows use card-like #262A30 rows with 1dp #22FFFFFF border, 8dp radius, 44dp min height, white 14sp label, trailing #A6D84A 12sp Add, and 6dp spacing. Existing add-widget/add-app/show-hide callbacks unchanged; no default Material filled buttons remain in targeted tab controls; no animation.

## v1.8.32 (2027-01-02) - versionCode 51

- P1 Weather forecast sheet fix + Sense 2.1 chrome parity: Now tab uses the loaded current weather as source of truth for temp/condition/high/low and shows null-safe fallbacks ("--") instead of fake 0-degree/lone-degree placeholders when data is missing. Hourly/daily render real temps/high/low values from forecast data. Sheet panel restyled to 18dp top-radius smoked-glass chrome (#EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF border, #22FFFFFF inner top highlight, handle-free). Header uses city 20sp bold white, condition 12sp #CCCCCC, and Refresh/Close actions 13sp (#A6D84A / #D8DDE3). Tabs are 36dp rows with selected #2A2E34 + 2dp #7DBA2F bottom indicator (white 12sp semibold) and unselected #BFC6CF 12sp (no filled green pill). Info/forecast rows use #262A30 fill + 1dp #22FFFFFF border. Refresh/close/tabs and last-updated/error behavior preserved; no animation.
- P2 City picker dialog Sense 2.1 chrome parity: 16dp-radius smoked-glass panel (#EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF border, #22FFFFFF inner top highlight). "Location" title 20sp bold white with 2dp #7DBA2F accent underline (72dp). Status line keeps SenseGreen. City field keeps existing colors/behavior with 10dp outline radius. "Use City" is dark metal/green-accent action (#3A3F46 bg, 1dp #7DBA2F border, white text); "Device Location" is secondary (#2A2E34 bg, 1dp #44FFFFFF border); both 44dp min height, 10dp radius. Cancel is right-aligned 12sp #D8DDE3. Manual-city/device-location callbacks and behavior unchanged; no keyboard/overlay clipping at 360dp width; no animation.

## v1.8.31 (2027-01-02) - versionCode 50

- P1 Drawer bottom Home dock bar Sense 2.1 chrome parity: dock bar raised to 76dp full-width brushed-metal gradient #3C4047 -> #23272D -> #15181C with 1dp #88FFFFFF top highlight and 1dp #44000000 top shadow line. Center control is a raised pill (132dp x 40dp, 20dp radius, #4A4F57 -> #262A30 gradient, 1dp #66FFFFFF border, #18FFFFFF inner top sheen) containing SenseGreen "^" (14sp bold) above "Home" (11sp medium #F0F2F5). Whole pill is clickable (closes drawer) with pressed darken overlay #14000000. Existing close behavior and navigationBarsPadding layout preserved; no animation.
- P1 Widget options / resize dialogs Sense 2.1 action-sheet chrome parity: both dialogs use 16dp-radius smoked-glass panel (#EE2B2F36 -> #F2181B20 -> #F2101215), 1dp #66FFFFFF border, #22FFFFFF inner top highlight, and 24dp outer margin. Titles ("Widget options" / "Resize widget") use 20sp bold white with 2dp #7DBA2F accent underline (84dp). Action rows use 48dp min height, 12dp horizontal padding, 14sp medium white labels (danger #FF8A80), #14FFFFFF pressed overlay, and 1dp #22FFFFFF dividers between rows. Resize dialog keeps +/-/Apply/Cancel behavior with Apply styled #A6D84A and Cancel #D8DDE3; helper text remains 11sp #B8D7B8. Backdrop tap dismiss and widget move/resize/app-info/remove/cancel/apply/bounds behavior unchanged; no animation.
## v1.8.30 (2027-01-02) - versionCode 49

- P1 Long-press "Add to home" quick menu Sense 2.1 dialog parity: panel rebuilt with 16dp radius smoked-glass gradient #EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF border, #22FFFFFF inner top highlight, 82% width (max 360dp). Header uses "Add to home" (20sp bold white), 2dp #7DBA2F accent underline (96dp), and subtitle "Personalize your home screen" (12sp #B8BDC5). Rows (Widgets/Wallpaper/Scene/Settings) use 52dp min height, 12dp horizontal padding, full-width #14FFFFFF press overlay, 34dp icon plates (#5A5F66 -> #2F343A, 8dp radius, 1dp #44FFFFFF border), white #F2F4F7 glyphs (grid/image/layers/gear), 15sp semibold labels, 11sp #B0B6BE subtitles, and 1dp #22FFFFFF dividers (no green dot bullets). Footer adds right-aligned "Cancel" (12sp #D8DDE3); backdrop tap still closes. Existing actions/tab routing unchanged (Widgets->2, Wallpaper->1, Scene->0, Settings->3).
- P2 Drawer A-Z index rail + scrub bubble Sense styling: rail tuned to 18dp width / 4dp right padding with 9sp medium letters (matched #A6D84A, unmatched #88FFFFFF, active scrubbed #FFFFFF). Scrub-to-scroll, haptic tick on letter change, and bubble hide delays unchanged. Scrub bubble restyled to 64dp / 14dp radius / #E61A1D21 fill / 1dp #77A6D84A border with centered 32sp bold #A6D84A letter and subtle #99000000 shadow. Rail remains hidden in paginated mode when query is blank and shown in list/search mode.

## v1.8.29 (2027-01-01) - versionCode 48

- P1 Personalize sheet Sense 2.1 header/tab chrome parity: header is fixed 56dp with gradient #3A3E44 -> #25282D -> #1A1D21, "Personalize" title (22sp bold white), and right "Done" action (14sp #A6D84A). Added 2dp #7DBA2F accent line directly under header. Tab rail is 44dp #1F2328 with 1dp #33000000 bottom divider. Selected tab uses #2A2E34 fill, white 12sp semibold label, and 2dp #7DBA2F full-width bottom indicator; unselected tabs use #BFC6CF 12sp normal with no indicator. Tab order/content/actions unchanged. Section labels use 12sp #A6D84A semibold; setting/list row containers use #262A30 fill, 1dp #22FFFFFF border, 8dp radius, 12dp padding where present. No animation.
- P2 Leap View panel thumbnail chrome parity: overlay background #D8101216. Thumbnail frames use 8dp outer radius, 1dp #66FFFFFF inactive border, and 3dp #A6D84A active border (no "*" marker). Inner page preview content is clipped to 6dp radius. Top label strip is 20dp #66000000 with "Panel {n}" (10sp semibold white, 6dp left padding). Default home marker is a bottom-left "Home" pill (9sp bold black on #A6D84A, 6dp radius, 4dp horizontal / 2dp vertical padding). Footer hint updated to "Tap a panel to open. Press and hold, then drag to rearrange." (11sp #99FFFFFF). Tap select, long-press drag swap, default-home badge logic, and page preview scale preserved; no animation.

## v1.8.28 (2027-01-01) - versionCode 47

- P1 Home drag action bar visual parity (Remove / App info): while dragging a home/drawer/folder item, the top action bar uses 72dp content height under the status bar with brushed metal vertical gradient #4A4D52 -> #2A2D32 -> #17191D and a 1dp #88000000 bottom divider. Actions are split 50/50 with a 1dp #55FFFFFF center divider. Remove shows a red trash glyph (#E35B5B, 20dp) above "Remove" (13sp bold #F2F2F2); active remove hover uses #CC7A1E1E background, #88FF6B6B glow border, white glyph/label, and "Release to remove". App info shows a blue info glyph (#7FC0FF, 20dp) above "App info"; active hover uses #CC1A3F66 background, #8864B5F6 border, white glyph/label, and "App info / Uninstall". Existing hit-test, remove/app-info/uninstall behavior, and drawer-drag cancel behavior unchanged; immediate state changes (no animation).
- P1 Folder popup window visual parity: folder window uses 14dp radius smoked-glass gradient #EE2B2F36 -> #F2181B20 -> #F2101215, 1dp #66FFFFFF outer border, inner top highlight #22FFFFFF, and #99000000 dim backdrop. Title row shows folder name (20sp bold white) with 2dp #7DBA2F accent underline (max 120dp, 4dp below title) and a small Sense-style "Rename" text action (12sp #A6D84A). Folder contents render as a 4-column grid with 52dp rounded-12dp icon plates (#22FFFFFF fill, 1dp #33FFFFFF border), 42dp icons, 11sp #F0F0F0 labels (1 line, shadow), and a compact muted "Remove" text link (10sp #FF9A9A) below each label (same remove behavior). Footer adds right-aligned "Close" text action (12sp #D8DDE3). Existing open/rename/remove-member/auto-delete-empty/backdrop-close behaviors preserved; no layout regression at 360dp width.

## v1.8.27 (2027-01-01) - versionCode 46

- P1 Dock rebuilt (classic Sense 2.1 / Evo 4G visual parity): full-width glossy piano-black curved glass tray extends behind nav bar to physical bottom. Arch curve starts 76dp above nav padding at edges and rises to a smooth cubic dome apex 114dp above nav padding (>=12dp dark glass above side icons). Surface uses deep obsidian vertical gradient #23262B -> #0E1013 -> #050607 with upper-half curved glass reflection band (#14FFFFFF fading to transparent). Top rim is a 1.5dp metallic silver-white bevel (#33FFFFFF edges -> #99FFFFFF center peak) with soft dark drop shadow above the curve. Left All apps is floating icon+label only (no box/border): 3D silver-white upward chevron above 2x2 mini grid (24dp, #F2F4F7 with subtle dark drop shadow) + "All apps" (11sp medium #E4E7EC); pressed state is soft circular radial glow #26FFFFFF only. Center Phone is a wide raised stadium pill (156dp x 50dp, radius 50) centered at arch crest: dark smoked-charcoal fill #32363D -> #17191D, subtle inner top glass sheen #26FFFFFF, crisp 1dp silver-chrome rim (#80FFFFFF -> #26FFFFFF), 6dp elevation shadow. Inside: glossy lime-green 45-degree handset icon (22dp, #9CCC65 -> #558B2F with white gloss highlight) + 8dp spacing + bold white "Phone" (16sp SemiBold). No green pill body. Right Personalize is floating silver-white + emblem (24dp, #F2F4F7 drop shadow) + "Personalize" label (11sp medium #E4E7EC), no box/border. Curved white/silver arc page indicator kept 7dp above arch top edge, tracking pagerState proportionally across full curve width. Tap targets/behavior/long-press preserved (including custom dock app assignment).
- P1 Flip clock proportions (classic Sense 2.1): tiles use 6dp hour-minute gap; each white card is 144dp x 124dp with 10dp corner radius and 1.5dp dark metallic outer bezel #2B2F36. Numerals are condensed bold FontWeight.Black 86sp with scaleX 0.86f, centered and spanning ~80% of card height. Hinge is a razor-sharp 2dp horizontal split line #23262B edge-to-edge across center (slicing through digits), flanked only on outside left/right bezel edges by slim rectangular metallic hinge tabs (3dp wide x 10dp tall); no inner rounded dots. Base plate trimmed to 132dp starting 38dp below top of flip cards so "Krum / Clear" (bottom-left) and "Fri, Jan 1 / 59Ã‚Â° H 74Ã‚Â° L 50Ã‚Â°" (bottom-right) sit snugly with 10dp bottom margin; extra "Updated / tap to refresh" subtitle line removed. Weather illustration enlarged to ~92dp x 68dp, anchored overlapping lower-right corner of Minutes tile and extending down into dark glass plate directly left of temperature. Existing tap/refresh callbacks preserved; 12h/24h AM/PM behavior correct; no overlap at 360dp; safe missing-weather fallback.
- P1 Duplicate app icon bitmap fix: added thread-safe AppIconCache (ConcurrentHashMap<String, ImageBitmap>) keyed strictly by "/" (component key) with getCached/put/getOrLoad API. Icon loading uses PackageManager.getActivityIcon(componentName) with fallback to getApplicationIcon(packageName), then allocates a brand-new dedicated android.graphics.Bitmap (ARGB_8888) and a fresh Canvas for every single app (no shared Bitmap/Canvas buffer reuse across calls). WidgetGrid and SenseAppDrawer wrap icon lookup in produceState(initialValue = AppIconCache.getCached(componentKey), key1 = componentKey) so each slot binds to its unique component key. Item rendering uses explicit unique key = { item.id } in grid loops to prevent Compose state recycling across different app shortcuts.
## v1.8.26 (2027-01-01) - versionCode 45

- P1 Flip clock visual micro-parity: hour AM/PM badge moved inside the hour card top-left corner (8dp inset), 10sp semi-bold #D8DDE3 at 70% alpha, and hidden cleanly in 24-hour mode with no layout jump. Flip cards fixed to 92dp x 88dp (10dp radius, 8dp gap, colon-less centered layout) with 56sp bold centered numerals. Weather row tuned: left block (city 15sp white shadow, condition 12sp #CFD4DC, 2dp gap) baseline 12dp from plate bottom; right block baseline-aligned with date 11sp #CFD4DC (4dp gap), temp 28sp white bold, H/L 11sp #D7DCE2 with 2dp spacing and right edge alignment. Weather icon fixed to 28dp box placed 10dp left of temp column and vertically centered to temp (tap target preserved). Existing clock/weather callbacks and refresh behavior unchanged; missing weather data keeps safe fallback.
- P1 App drawer Evo 4G chrome parity: header fixed to 56dp with gradient #4A4F57 -> #2A2E34 -> #1A1D21 and 1dp #66000000 bottom divider. Title "All apps" 22sp bold white with shadow. Search field 34dp pill (18dp radius, #22FFFFFF fill, 1dp #55FFFFFF stroke) with "Search" hint 13sp #BBDDE3E8 and white text/cursor. Replaced visible Pages/List text button with icon-only grid/list toggle (32dp touch target, right-aligned, preserved toggle behavior and accessibility contentDescription). Drawer body backdrop uses dark vertical gradient plus top inner highlight #10FFFFFF and bottom vignette #33000000 (no new assets). Paginated dots footer is a 28dp strip with subtle #22FFFFFF top divider; active dot 8dp #7DBA2F, inactive 6dp #66FFFFFF. Search/filter and Pages/List behavior unchanged; no tabs added.
- P2 Dock indicator/label micro-parity: page indicator uses 7 slots max as 8dp rotated-diamond slots centered on the arch curve (14dp center spacing, 10dp above apex curve point). Active diamond #A6D84A fill with #CCFFFFFF 1dp stroke; inactive #55FFFFFF fill with #22FFFFFF stroke. Dock side labels keep "All apps"/"Personalize" behavior with 11sp medium white shadow (#99000000, 1dp y, 2dp blur) and lowered baseline placement 6dp above nav inset/safe area; centered under hit targets. Dock geometry, slots, and tap behavior unchanged.

## v1.8.25 (2027-01-01) - versionCode 44

- P1 Dock visual pixel-parity (Evo 4G tray): darker brushed-metal tray body (vertical gradient #6A6A6A -> #3E3E3E -> #1F1F1F) with subtle horizontal brush texture, crisp 1dp top highlight (~#CFCFCF @ ~62%), soft underside shadow, and tighter center crest. All Apps is a 3D Sense-style square tray plate with 3x3 dot glyph and chevron state; Personalize is a matching 3D Sense plate with plus glyph. Center Phone is a green tactile gloss pill (#A8D86A highlight to #2E6A14 shadow) with inner highlight, thin dark border, centered handset/icon+label alignment, and 48dp min touch height. Labels ("All apps"/"Home", "Phone", "Personalize") use white 11sp text with dark shadow and consistent baseline above nav inset; side buttons are equidistant with centered phone pill and no clipping/tap-target regression.
- P1 Home icon + label visual parity: normalized home/drawer icon sizing (56dp icon visual, 64dp min touch area), consistent 5dp label gap, white 12sp labels with strong black shadow, centered icon/label alignment. Sense icon frames render as rounded-square Sense plates (13dp radius, top highlight, bottom shadow, subtle inner gradient); unframed icons keep same grid/size. Folder icon keeps Sense folder plate with 2-4 mini app-preview icons and matching label rules. Drawer labels support 2 lines; home labels ellipsize at 1 line. Badges remain anchored without distorting icon box. Drag/tap/long-press behavior unchanged.
- P1 Widget chrome visual parity (Sense cards): standardized Sense card chrome for widget frame/headered widgets (clock-weather, music, headlines, photo stack, analog clock, quick settings, people, bookmarks, agenda, search) with smoked-glass gradient body (~#3A3A3A to #1A1A1A), subtle top highlight/divider, thin border, consistent 12dp radius, and Sense header typography (14sp semibold, 34dp min header height, green accent). Widget actions/layout behavior preserved (toggle/scroll/tap/media/clock/weather/add/remove/resize).
- P2 Wallpaper/readability + screen-edge polish: fresh-install default wallpaper changed to Sense Night (dark blue/charcoal abstract) for readable contrast; wallpaper picker keeps existing options and adds Sense Night. Wallpaper dim levels tuned (Low 12%, Medium 24%, High 38%, Off unchanged). Added light top/bottom readability vignettes (top ~26% black fading to transparent, bottom ~30% behind dock area) with no green tint/full-screen muddy haze. Parallax, wallpaper picker, cropping, and dim setting behavior unchanged.
## v1.8.24 (2027-01-01) - versionCode 43

- P1 Folder member drag-out to home: long-press drag on a folder member starts a home-placement drag; the folder popup minimizes while the drag is handed off to the home grid. Dropping on a valid home cell places the app using existing grid placement rules (snap, occupied-cell handling, bounds). The app is removed from folder storage only on successful drop (atomic Room transaction), preserving package/component/label identity with no duplicate/lost item. Cancel (invalid drop/back/cancel) keeps the folder unchanged. If the source folder becomes empty after a successful move-out it is removed; non-empty folders remain intact. Drag overlay/target cleanup runs on end/cancel.
- P2 Sense-style Analog Clock widget: added "Analog Clock" option in Personalize > Widgets with a readable Sense-style dial (hour/minute hands, clear markers, high contrast) that shows current time and updates on minute boundaries (low battery impact, no per-frame work). Widget is add/move/resize/remove like other widgets (2x2 default). Tap opens clock/alarm using the existing clock intent.

## v1.8.23 (2027-01-01) - versionCode 42

- P1 Permissions & access panel (Personalize > Settings): shows status rows for Location, Contacts, Calendar, and Notification access with short Sense-styled descriptions, current status (Granted/Not granted), and a single action button per row. Runtime permissions (Location/Contacts/Calendar) prompt only on user tap when not granted; if already granted or permanently denied, the action opens app settings. Notification access opens the notification listener settings screen. Status refreshes when the sheet opens/resumes. No permission prompts on app startup because of this panel; missing/denied permissions keep existing safe fallbacks.
- P2 Leap page management clarity: each Leap page shows a clear Page label and a Home badge on the current default home page. A selected non-home page exposes an explicit Set as home action. Home selection updates immediately and persists, and default-home index is normalized safely after page reorder/delete (no crash on edge page counts). Page reorder/add/remove/tap-to-open behavior unchanged.
## v1.8.22 (2027-01-01) - versionCode 41

- P1 Auto-clean home items on uninstall: manifest-registered receiver listens for ACTION_PACKAGE_REMOVED (ignores EXTRA_REPLACING updates/replacements and malformed/missing package data), then removes matching app/shortcut workspace items and matching folder members for that package across active workspace and scene snapshots. Empty folders are removed safely; remaining folders keep layout/members. Cleanup is idempotent and runs off the main thread via goAsync + IO coroutine (no ANR/crash). Home state refreshes via existing Room Flow observation.
- P2 Dock custom-app icon: when Phone dock slot is assigned to a custom app, the dock renders that app icon and label (ellipsis if constrained) while preserving dock geometry/hit targets; tap/long-press behaviors unchanged. Default Phone slot keeps existing handset look. Reserved All Apps/+Personalize unchanged. Missing/unavailable icons fall back to a generic icon without crash; dock setting is not auto-reset on uninstall.

## v1.8.21 (2027-01-01) - versionCode 40

- P1 Wallpaper dim: added Personalize > Wallpaper dim setting (Off/Low/Medium/High, default Off) persisted in DataStore and applied immediately as a single dark scrim above wallpaper only (below icons/widgets/dock/overlays); Off matches previous look, no wallpaper/crop/parallax change.
- P2 Dock Phone quick-actions: long-press Phone slot opens Sense-styled menu (launch assigned action, Change dock app reusing existing assignment chooser, App info for app targets, Remove/reset to default). Tap launch unchanged; dock drag-assign/reserved slots/other dock buttons preserved; menu dismisses on outside tap/back.

## v1.8.20 (2027-01-01) - versionCode 39

- B1 fix (UAT blocker): stationary home icon long-press now opens the existing context menu for app/folder/shortcut items even when movement stays within the 8dp dead-zone (no drag visuals/remove-target engagement before threshold; no accidental remove). Widget long-press, moved+released-over-Remove, and drag/drop/cross-page/cancel cleanup behavior unchanged.
- B2 fix (constraint): removed forbidden legacy-brand string from v1.8.19 release-note compliance line so source/docs branding grep (excluding release APK binaries) is clean.

## v1.8.19 (2027-01-01) - versionCode 38

- P1 Weather unit toggle: added Temperature unit (F/C, default F) in Personalize > Settings, persisted in DataStore and applied immediately across clock/home weather and forecast current/high/low using one conversion/format path.
- P1 Weather refresh reliability: forecast sheet shows last-updated time and an explicit Refresh action with visible idle/loading/success/error state; refresh runs off the main thread, preserves last known good data on failure, and handles missing permission/location/network/malformed data without crash or misleading timestamp.
- P2 Empty-page helper: empty home pages show a subtle pass-through Sense-styled "Add to home" hint card ("Tap + or long-press to add items"); action opens existing add/personalize flow and does not block drag/swipe/pager/widget touches.
- Refinement: 8dp movement dead-zone before drag visuals engage after long-press pickup to reduce jitter (no remove-target highlight before threshold); drop/remove/persistence rules unchanged.

## v1.8.18 (2027-01-01) - versionCode 37

- P1 Unread badges: Sense-style unread badge/count for app icons (Phone/Messages at minimum) using NotificationListener data. Count shown when available, dot fallback supported; badges clear when notifications are removed and update on notification changes.
- P1 Notification access CTA: Personalize > Settings shows notification-access status and a safe CTA to open notification access settings when missing (no crash).
- P2 Icon labels toggle: "Show icon labels" in Personalize > Settings (default ON) applies consistently to home icons, folders, and drawer icons; spacing/alignment preserved when hidden.
- Refinement: no drag/drop logic change (correctness preserved).

## v1.8.17 (2027-01-01) - versionCode 36

- P1 Layout backup/restore: export/import home layout (workspace items, scenes/scene items, dock, key prefs) as JSON via SAF. Import validates schema/version and shows preview/confirmation before overwrite; invalid files fail safely.
- P2 Gesture toggles: Swipe up to open drawer, Swipe down for notifications, Pinch for Leap view (persisted; defaults keep current behavior).
- Refinement: no drag/drop logic change (correctness preserved).

## v1.8.16 (2027-01-01) - versionCode 35

- P1 Photo widget: gallery picker with persisted URI grants, stacked photo view with prev/next, tap to open viewer, remove/replace actions, and safe missing/empty handling.
- P2 Drawer: added Hide app quick action to drawer long-press menu (toast feedback); hidden apps remain manageable in Personalize.
- Refinement: no drag/drop logic change (correctness preserved).

## v1.8.15 (2027-01-01) - versionCode 34

- P1 Music widget parity: tap artwork/title opens active music app (safe fallback), clearer no-session state while keeping play/pause/next/prev and notification-access CTA.
- P1 Weather/clock reliability: manual refresh affordance with last-updated/error status; failed refresh preserves stale data and gives manual-city/location fallback guidance; existing tap zones preserved.
- Refinement: small drag/drop edge auto-advance feel polish (44dp/350ms) with no correctness regression.

## v1.8.14 (2027-01-01) - versionCode 33

- B1 fix (UAT): Agenda widget formats non-all-day event start/end times correctly (all-day label unchanged).
- Includes v1.8.13: Sense-style Agenda widget and Search bar widget.

## v1.8.13 (2027-01-01) - versionCode 32

- New (P1): Sense-style Agenda widget (2x4/4x2) showing upcoming calendar events grouped by day (title/time/location). Tap event opens event; tap header opens calendar. READ_CALENDAR permission handled with clear CTA/fallback (no crash).
- New (P2): Sense-style Search bar widget (4x1) with search icon/field look. Tap opens global/web search intent safely; no always-on keyboard/focus on home.
- Refinement: small drag/drop feel polish while preserving pickup/drop/cancel/remove correctness.

## v1.8.12 (2027-01-01) - versionCode 31

- B1 fix (UAT): locked-home long-press now shows feedback only; drag-end/cancel callbacks are gated on `dragStarted` so no phantom home-drag end/cancel state is emitted.
- Includes v1.8.11: P1 app-icon drag/drop gesture conflict fix, Lock home screen toggle, and Add-to-home Folder/Android Shortcut categories.

## v1.8.11 (2027-01-01) - versionCode 30

- P1 (owner real-device follow-up): fixed app icon drag/drop gesture conflict. App/folder icons no longer use inner long-press remove handlers that competed with drag; outer long-press drag owns pickup so icons follow finger, drop to intended cell/page, and remove only via explicit moved+released-over-Remove target.
- New: Lock home screen toggle (Personalize > Settings). When locked, drag/rearrange/remove/resize/placement edits are blocked with clear feedback; tap-to-launch, open folder, swipe pages, open drawer, and normal widget tap actions still work. Unlock restores editing. Persists across relaunch.
- New: Add-to-home supports Folder and Android Shortcut categories (alongside app/widget). Folder creates a named folder placed via placement mode; Shortcut uses the Android shortcut picker where supported and places via placement mode. Cancel adds nothing; shortcut/folder items persist safely.

## v1.8.10 (2027-01-01) - versionCode 29

- P1 (owner real-device report): fixed home app/widget drag not tracking finger. Root cause was coordinate mismatch (page top-left + item-local pointer coords). Drag now uses item root position + accumulated drag delta from drag start, so overlay/hit-test follow the finger and remain stable during page auto-advance.

## v1.8.9 (2026-12-31) - versionCode 28

- P1 (owner escalation): hardened home app/widget drag-and-drop for real touch by switching WidgetGrid drag to detectDragGesturesAfterLongPress with cancel-safe end/cancel handling; retained moved-only Remove gating and snap-back.

## v1.8.8 (2026-12-31) - versionCode 27

- Fix B1: Back cancels manual placement mode (no placement) and cleans up pending Android widget IDs.
- Fix B2: Android system-widget add routes through manual placement mode after pick/config; cancel/back does not place widget.
- Fix B3: Occupied/out-of-bounds placement cells show explicit rejection feedback.
- Keeps v1.8.7 P1 drag/drop hardening, manual placement for apps/Sense widgets, and folder contents management.

## v1.8.7 (2026-12-31) - versionCode 26

- P1 follow-up (drag/drop): hardened home icon drag gesture with cancel-safe cleanup to avoid stuck/failed drags; keeps moved-only Remove/App-info gating and snap-back for invalid/cancel drops.
- Manual placement mode: drawer/personalize app and Sense-widget adds enter placement mode (highlighted free cells, page prev/next, tap cell to place, cancel places nothing; no auto-place default).
- Folder contents management: member long-press menu (Remove from folder moves shortcut back to current page first free cell or shows "No free space", App info, Uninstall when removable), reorder up/down persists, rename/empty-folder behavior kept safe.
- Quick Settings real-state/fallback behavior verified.

## v1.8.6 (2026-12-31) - versionCode 25

- P1 fix: long-press home app enters move mode without accidental removal; remove happens only on explicit moved drop onto Remove bar, and invalid/cancel drops snap back.
- Dock: drag an app shortcut (workspace or drawer) onto the Phone dock slot to assign it; persisted with safe fallback for missing/uninstalled apps; All Apps/+Personalize remain reserved.
- Widget picker: Sense widgets shown as styled cards with name, description, size hint, and preview thumbnail; Sense/Android widgets grouped clearly; add flow unchanged.
- Quick Settings: real-state/fallback behavior verified (no layout change).

## v1.8.5 (2026-12-31) - versionCode 24

- Home panel management: persisted page count (1-7), Leap add/remove controls, safe remove (blocked when panel has items; pages above removed panel shift down) and default/current page clamping.
- Drawer app long-press menu: Add to home (first free cell on current page, duplicate prevented with message), App info, Uninstall (removable apps), Cancel; drag-to-home preserved.
- Quick Settings: real-state indicators/fallbacks verified.

## v1.8.4 (2026-12-31) - versionCode 23

- Personalize: full-screen Sense-style menu/panel (not bottom sheet) with preserved Scenes/Wallpaper/Widgets/Settings/Updates actions and deep-link tabs.
- Fresh install: seeds Sense-like starter layout on empty DB (clock/weather + quick settings on page 3 and common app shortcuts) without overwriting existing layouts.
- Quick Settings: verified real-state indicators and safe panel fallbacks.

## v1.8.3 (2026-12-31) - versionCode 22

- Fix: wire dock Phone pill long-press to chooser handler (Phone/Contacts/Messages).

## v1.8.2 (2026-12-31) - versionCode 21

- Dock Phone pill: long-press chooser (Phone/Contacts/Messages), persisted selection, tap launches selected target with safe dialer fallback.
- Wallpaper tab: current wallpaper label, selected preview cards/badge, and clearer apply/pick-system actions.
- Quick Settings: real status for Wi-Fi/Bluetooth/ringer/brightness/flashlight with receiver/lifecycle refresh; no fake toggles for system panels.

## v1.8.1 (2026-12-31) - versionCode 20

- Folder icons: 2x2 member preview with app icon or initial fallback; label/icon-frame parity preserved.
- Scenes: active badge/highlight, wallpaper swatch, rename action, and delete confirmation (cannot delete last/active scene unsafely).
- Drag/drop: home-drag and drawer-drop use span-overlap occupancy checks for multi-span collision parity.
- People widget: long-press contact with phone number offers Call or Message; safe fallback when unavailable.

## v1.8.0 (2026-12-31) - versionCode 19

- True 2D workspace grid: items render by cellX/cellY with spanX/spanY sizing, 2D drag target mapping, and width+height resize with collision/bounds checks and AppWidget option updates.
- People widget: Sense-style contact tiles with photo thumbnails or initial fallback, readable name overlay, tap-to-open contact, long-press call/message (or safe fallback), and permission/empty CTA.
- Bookmarks widget: replaces dead Friend Stream stub with functional bookmark/shortcut targets and Open Browser action; existing `friend_stream` items render as Bookmarks.

## v1.7.2 (2026-12-31) - versionCode 18

- Dock: symmetrical convex arch at 100% width (104dp edge / 136dp apex above nav bar) with specular silver highlight and upward shadow; All Apps/Phone/Add placed fully inside with >=14dp dock material above controls.
- Page indicator: curved arc path (5dp stroke) mirroring dock curvature, 7dp above highlight, dynamic span by page count, 92% width travel mapped by pager progress.
- Clock/weather: weather artwork 104x76dp anchored bottom-end (offset -64dp, -22dp) overlapping minutes-tile quadrant without blocking digits; flip tiles use 1.5dp charcoal bezel, brighter specular gradients, 1.5dp edge-to-edge hinge line, compact 5x10dp metallic pins.
- Quick Settings: container min height 58dp with 6dp vertical padding; 5 weighted 46dp tactile buttons (8dp radius, dark-metal gradient, top specular edge) with centered 20dp icons and 22x3.5dp LED bars (active #8BC34A / inactive #2C3035).
- Wallpaper/pager: disabled HorizontalPager overscroll tint to remove green edge haze; carbon weave remains pure dark charcoal edge-to-edge and Leap view unchanged.

## v1.7.1 (2026-12-31) - versionCode 17

- Default home panel: startup uses a loading gate so the persisted home panel opens without a visible page-3 jump (clamped 0-6).
- Widget resize fidelity: visible on-widget resize frame/corner handles and bottom drag handle for vertical span; granular span-based height (100dp/row) instead of 96/180 buckets; AndroidView update block calls updateAppWidgetSize and resize apply updates AppWidget options.
- Move UX: action labeled "Move (long-press to drag)" with explicit armed-drag hint (same-gesture handoff not feasible in current overlay/list gesture model).
- Limitation (documented): workspace is a vertical list, so spanX is persisted/options-updated but not spatially placed in a 2D grid; collision/bounds checks are vertical/bounds-based.

## v1.7.0 (2026-12-31) - versionCode 16

- App-widget long-press action sheet: Remove (deletes widget host id), Resize (grid-span dialog with min/max/collision checks, persists and updates AppWidget options), App info, and Move (arms drag).
- Default home panel: persisted DEFAULT_HOME_PAGE (0-6, default 3), startup opens selected panel, Leap shows HOME marker, Personalize Settings can set current page as home.
- Leap reduced motion: open/close is instant when animator duration scale is 0; normal zoom/fade retained.

## v1.6.0 (2026-12-31) - versionCode 15

- App launch scale-up animation: home and drawer app launches use ActivityOptions scale-up from icon bounds (fallback to plain launch when bounds unavailable).
- Leap workspace: open/close uses scale+fade zoom animation; page reorder uses explicit 350ms hold + <10dp slop guard before drag.
- Drawer A-Z rail: vertical scrub maps touch Y to letter with transient bubble overlay and haptic tick on letter change (list/search mode).

## v1.5.9 (2026-12-31) - versionCode 14

- Clock flip fix: pass reduced-motion flag to hour/minute FlipCard calls (instant snap when animator duration scale is 0). Retune to 130ms fold + 170ms eased settle (300ms/flip) with 3 visible unlock flips spaced 0/150/450ms for ~750ms total and real-time reconcile.

## v1.5.8 (2026-12-31) - versionCode 13

- Add-to-Home quick menu: long-press empty home area (and dock plus) opens a Sense-styled quick menu with Widgets/Wallpaper/Scene/Settings actions that open Personalize on the matching tab.
- Clock flip follow-up: settle adjusted to 170ms eased (fold 80ms, 250ms/flip, 3-flip unlock ~750ms total) and reduced-motion mode snaps digits instantly with no flip animation.

## v1.5.7 (2026-12-31) - versionCode 12

- Home icon frame parity: shared Sense-style icon plate used for drawer and home app/folder icons; show-icon-frames toggle applies to both.
- Clock flip refinement: fold 140ms + eased settle 110ms, deeper fold/fall shadows, unlock sequence 3 visible flips (~750ms total) with animation/conflict guard and real-time reconciliation; tap zones unchanged.

## v1.5.6 (2026-12-31) - versionCode 11

- Folder popup polish: Sense-styled smoked-glass folder panel with animated open/close (180ms in / 140ms out), title row rename affordance, adaptive 2-4 column app grid, per-member remove, and empty-folder auto-close/removal.

## v1.5.5 (2026-12-31) - versionCode 10

- Wallpaper parallax: wallpaper shifts subtly with pager swipe (frame-by-frame, ~8% total travel across 7 pages) with overscan to prevent edge gutters; static when reduced motion is enabled.

## v1.5.4 (2026-12-31) - versionCode 9

- Drag/drop glide-back fix: drawer-drag dropped on the Remove bar now glides back to origin (240ms ease-out; instant when reduced motion) instead of clearing immediately; home-item Remove still commits removal.

## v1.5.3 (2026-12-31) - versionCode 8

- Drag/drop glide-back: invalid drop/cancel animates floating icon back to origin (~240ms ease-out cubic; instant return when reduced motion) then clears state; origin stays hidden until landing; valid drop paths unchanged.

## v1.5.2 (2026-12-31) - versionCode 7

- Home-icon drag long-press uses explicit 350ms hold with <10dp movement slop guard (no platform-default timeout/slop).
- Drawer->home drag parity: app-on-app shows folder-name prompt; folder target adds member; occupied non-folder target makes room/swaps instead of dead-end snap-back.

## v1.5.1 (2026-12-31) - versionCode 6

- Swipe-up home gesture now tracks finger so drawer follows drag; release past threshold opens, small drag snaps back.
- Drag/drop: target-cell fill uses #338BC34A; app-on-app drop prompts for folder name; occupied-cell drop swaps positions; invalid/cancel drop snaps back.
- Bumped versionCode/versionName for updater detection (v1.5 used same code as v1.4).

## v1.5 (2026-12-31) - versionCode 5

- Rebuilt 4x2 clock/weather widget to exact 3-layer Sense geometry: dark smoked-glass base plate, two stepped white split-flap tiles (136x112, 10dp gap) protruding above base, metallic hinge pins/2dp split line, and weather art/text inside base plate.
- Clock tap zones: digits open alarms, weather icon replays unlock weather overlay, temperature opens forecast, city opens location settings.
- Raised Rosie dock arch (86dp edge / 124dp apex) so controls sit inside the metallic curve; slider is proportional/full-span (trackSpan/totalPages clamped 36-84dp, 5.5dp height, 24dp margins) and follows arch tangent.
- Vertical gesture routing: home swipe up opens drawer; home swipe down expands notification shade (StatusBarManager reflection with settings-panel fallback); drawer swipe down at top closes drawer.
- Drag-and-drop polish: 36dp edge-hold 450ms page turn, floating icon 1.15x/0.92 alpha/18dp shadow, origin icon hidden while dragging, lime-green target cell highlight.

## v1.4 (2026-12-31) - versionCode 4

- Interactive flip clock tap zones: clock digits open alarms, weather icon replays unlock weather animation, temperature/high-low opens 4-day forecast sheet (Now/Hourly/4-Day via Open-Meteo), city opens location picker.
- Authentic unlock double-flip: hour flips once and minute flips twice in sequence (~670ms) with sweeping flap shadow gradient and spring bounce.
- Fixed clock header spacing (10dp bottom padding above cards) and kept 16dp bottom margin before widgets below.
- Added classic AI Sense widgets: Flip Clock + Headlines (NPR RSS ticker), Analog Photo Stack (gallery Polaroid stack), Sense Music Controller (MediaSession/notification-listener based).
- Dock page indicator now follows the dock arch curve with tangent rotation; removed green side-edge overscroll glow.
- Swipe-up gesture on home screen opens app drawer without blocking horizontal pager swipes.
- Drag-and-drop polish: 1.12x floating icon, lime-green cell highlight, 32dp/400ms edge auto-advance, top action bar with Remove and App Info/Uninstall drop zones.
- Sense folders: drop app onto app to create folder (dark glass 2x2 mini icons), folder popup, rename/remove.
- Long-press app icon without drag opens context menu with LauncherApps shortcuts, App Info, Uninstall, Remove.

## v1.3 (2026-12-31) - versionCode 4

- Fixed broken 7-screen horizontal swiping by making the workspace pinch detector consume only two-finger gestures, so single-finger drags reach the home pager.
- Fixed app drawer long-press drag-and-drop: long-press now lifts the app, dismisses the drawer, shows a floating icon, highlights grid drop targets, supports edge auto-advance, and places the shortcut on the active home screen.
- Moved hide-app management to Personalize > Settings > Hidden Apps (multi-select list) and removed drawer long-press hiding.
- Added top remove bar for home-screen icon drags and improved home icon move placement.
- Rebuilt the Sense flip clock with clearer top spacing, machined split-flap card styling, stronger hinge/brackets, and richer dimensional weather art with readable condition label.
- Refreshed Crimson Streaks and Sense Grass wallpapers and upgraded skeuomorphic chrome (dock/quick settings/personalize panels).
- Cleaned corrupted text/encoding artifacts and replaced raw wallpaper keys with readable names.

## v1.2 (2026-12-31) - versionCode 3

- Rebranded app/package to AI Sense Launcher (com.aisense.launcher); removed legacy brand naming from tracked project files.
- Added default Home detection/prompt (RoleManager role request + fallback) and Default Home App status row in Personalize > Settings.
- Fixed flip clock spacing/overlap: metadata gap, compact weather graphic, readable condition label shadow, and 16dp bottom margin.
- Upgraded Quick Settings with real vector icons, Sense green LED indicators, and skeuomorphic container styling.
- Replaced phone dock icon with a proper angled handset and polished dock bevel details.
- Fixed Personalize mojibake/labels (Active bullet, readable wallpaper names) and polished header styling.
- Upgraded app drawer with search filter, A-Z fast-scroll rail, bottom dock close control, and optional Classic Sense Icon Frames.
- Refreshed Crimson Streaks and Sense Grass procedural wallpapers.
- Release note: v1.2 installs as a new package; uninstall the old pre-rebrand package build and set AI Sense Launcher as default Home.

## v1.1 (2026-12-31) - versionCode 2

- Added in-launcher Software Update checker and self-update flow (Personalize > Updates).
- Checks GitHub `update.json` (primary) with GitHub Releases API fallback, compares installed version, and shows release notes.
- Auto-checks for updates on launch (throttled to once per 24 hours, toggleable; default on) and shows an update badge.
- Downloads update APK and launches the Android package installer via FileProvider (with unknown-app install permission guidance).
- Fixed weather location lookup hanging on "Loading..." by adding timeout + last-location/manual-city fallback.
- Fixed flip clock date line clipping by adjusting header spacing.
- Added release signing config, update manifest, release APK, and publishing documentation.

## v1.0 (2026-12-31) - versionCode 1

- Initial AI Sense Launcher release (AI Sense 2.1 "Rosie" inspired).
- Rosie curved dock, 7-page workspace, Leap overview, app drawer.
- Sense flip clock/weather widget with Open-Meteo weather, unlock weather overlay.
- Sense widgets, Android AppWidget hosting, Scenes/Personalize, wallpapers.







