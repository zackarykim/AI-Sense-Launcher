# AI Sense Launcher v1.8.49 (versionCode 68)

## Summary
v1.8.49 is a critical visual-parity pass focused on Rosie/Sense 2.1 home, dock, clock, and app drawer fidelity.

## Fixes
1. **App Drawer icons (P1)** - Drawer icons are keyed by full component (`packageName/activityName`) and loaded through a thread-safe icon cache that allocates a dedicated bitmap/canvas per icon. Grid items use stable component keys to prevent recycled/mismatched icons.
2. **Rosie dock arch + slider (P1)** - The dock uses a smooth 64-segment cosine dome (no sharp apex) with a faint curved smoked-glass track and a curved glowing white capsule indicator that tracks pager position across the arch. Tap/drag/page behavior is unchanged.
3. **Clock weather artwork (P1)** - The flip clock always renders weather artwork for supported conditions (clear, partly cloudy, overcast, rain/thunder, snow, fog) anchored at the lower-right of the minutes tile into the glass base plate near temperature.
4. **Drawer dock parity (P1)** - The app drawer bottom bar now uses the same curved Rosie dock component as home. Drawer mode shows a left "Close" action (downward triangle) while keeping the center Phone pill and right Personalize action.
5. **Sense gloss/icon polish (P1)** - Dock left emblem uses a crisp filled triangle above a 2x2 grid with soft shadow; Phone pill has a subtle upper-half glass reflection gradient. "Classic Icon Frames" remains toggleable (default on) with centered/padded adaptive icons.

## New (parity polish)
1. **Drawer icon/label spacing (P2)** - 6dp icon-label gap, 11sp white labels (lineHeight 12sp, max 2 lines, centered shadow), 2dp vertical cell padding.
2. **Dock label typography/placement (P2)** - 11sp medium #F0F2F5 labels with shadow, 4dp icon-label gap, labels 6dp above nav inset.
3. **Clock text micro-spacing (P2)** - Condition 12sp #D7DCE2 2dp under city, 14dp side paddings for city/temp blocks, H/L 11sp #D0D6DE with 6dp gap from temp.
4. **Drawer backdrop glass sheen (P2)** - Gradient #F214161A -> #F81B1E23 -> #FC101215 with top sheen and bottom vignette for smoked-glass depth.
5. **Phone pill center alignment (P2)** - Centered row content (22dp icon + 8dp gap + 16sp semibold label), 18dp horizontal padding, 156x50dp pill preserved.

## Validation
- Unit tests: `:app:testDebugUnitTest` (pass)
- Builds: `:app:assembleDebug` and `:app:assembleRelease` (pass)
- Forbidden legacy-brand string check (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches)

## Notes
- No push/tag/GitHub release performed before UAT >= 50% gate.
