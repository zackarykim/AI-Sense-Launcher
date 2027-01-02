# AI Sense Launcher v1.8.50 (versionCode 69)

## Summary
v1.8.50 is a 10-change alignment/parity pass (5 fixes + 5 new) focused on Rosie/Sense 2.1 visual polish for dock controls, clock weather layout, drawer icons/grid, folder popup actions, personalize chrome, leap view, and widget frames.

## Fixes
1. **Dock side-button press/idle visual (P1)** - Left/right dock controls use 64dp(w)x56dp(h) touch targets with centered icon+label stack and 4dp gap. Pressed state shows only a soft radial glow (#2AFFFFFF, 28dp radius) behind the icon; idle shows no background. Labels/actions unchanged.
2. **Clock weather block alignment (P1)** - City/condition and date/temp/H-L columns share the same 12dp bottom baseline above the dark plate. Gaps: city->condition 2dp, date->temp 4dp, temp->H/L 2dp. Temp and H/L align to the same 14dp right inset; weather icon is vertically centered to the temp row and 10dp left of temp text.
3. **Drawer adaptive icon padding/frame (P1)** - Framed drawer icons render at 40dp inside a 56dp plate (8dp inner padding, centered). Unframed icons render at 48dp. Non-adaptive drawables render with FIT_CENTER alignment (no clipping).
4. **Folder popup action-row spacing (P1)** - Folder title row min height 44dp. Rename/Close (and Arrange) actions use 44dp min tap height with 12dp horizontal padding. Per-item Remove link uses 32dp min tap height with 4dp top spacing. Callbacks unchanged.
5. **Drawer paged grid padding (P1)** - Paged grid content padding is 12dp start/top/end/bottom with 16dp vertical spacing; 28dp footer strip above dock remains. List mode keeps existing padding with 12dp bottom.

## New
1. **Personalize sheet drag handle (P2)** - Centered drag handle (36dp x 4dp, 2dp radius, #66FFFFFF) 8dp below top edge and 8dp above title row; header gradient/accent line unchanged.
2. **Drawer header app-count subtitle (P2)** - "All apps" shows "N apps"/"1 app" (or "N results"/"1 result" while searching) in 11sp #B8C0C8, updating with loaded apps/filter.
3. **Leap view panel index badge (P2)** - Each panel thumbnail shows a bottom-right "n/7" index badge (9sp #EAF0F5 on #66000000, 6dp radius, 4dp horizontal padding). Home badge stays bottom-left; drag/select unchanged.
4. **Widget frame title divider consistency (P2)** - Sense widget frames add a 1dp top highlight #22FFFFFF above the header gradient, keep the #66000000 bottom divider, and add 2dp body top spacing.
5. **Dock center pill pressed-state gloss (P2)** - Phone pill press darkens fill by 8% (#14000000 overlay) and slightly reduces top gloss alpha; idle state unchanged. Tap/long-press unchanged.

## Validation
- Unit tests: `:app:testDebugUnitTest` (pass)
- Builds: `:app:assembleDebug` and `:app:assembleRelease` (pass)
- Forbidden legacy-brand string check (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches)

## Notes
- No push/tag/GitHub release performed before UAT >= 50% gate.
