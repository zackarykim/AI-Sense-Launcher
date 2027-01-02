# AI Sense Launcher v1.8.27 (versionCode 46)

**Date:** 2027-01-01  
**Baseline:** origin/main @ 947ed1b (v1.8.26 / versionCode 45)  
**Branch:** work/v1.8.27-dock-clock-iconcache

## Scope

Owner-directed post-v1.8.26 ultra-verbose visual parity fix pass (Evo 4G / Sense 2.1 look and functionality priority over animations).

## Changes

### P1 — Dock rebuild (`ui/dock/RosieDock.kt`)
- Rebuilt dock as a 100% width glossy piano-black curved glass tray extending behind nav bar to physical bottom.
- Arch curve: left/right edges start 76dp above nav padding; smooth cubic dome rises to center apex 114dp above nav padding; >=12dp dark glass preserved above side icons.
- Surface: deep piano-black/obsidian vertical gradient `#23262B` (top crest) -> `#0E1013` (mid) -> `#050607` (bottom).
- Upper-half curved glass reflection band `#14FFFFFF` fading to transparent.
- Top rim: 1.5dp metallic silver-white bevel (`#33FFFFFF` edges -> `#99FFFFFF` center peak) plus soft dark drop shadow above curve.
- Left "All apps": NO box/border. Floating 3D silver-white upward chevron above 2x2 mini grid icon (24dp total, `#F2F4F7`, subtle dark drop shadow) + "All apps" label (11sp medium `#E4E7EC`). Pressed state only: soft circular radial glow `#26FFFFFF`.
- Center "Phone": wide raised stadium pill (156dp x 50dp, RoundedCornerShape 50) centered at highest arch crest. Fill glossy dark smoked-charcoal `#32363D` top -> `#17191D` bottom, subtle inner top glass sheen `#26FFFFFF`, crisp 1dp outer silver-chrome rim (vertical gradient `#80FFFFFF` -> `#26FFFFFF`) + 6dp elevation shadow. Inside: left glossy lime-green 45-degree handset icon (22dp, gradient `#9CCC65` -> `#558B2F` with thin white gloss highlight on upper curve), 8dp spacing, bold white "Phone" (16sp SemiBold). Not a green pill body.
- Right "Personalize": NO box/border. Floating 3D silver-white `+` emblem (24dp `#F2F4F7` drop shadow) above "Personalize" (11sp medium `#E4E7EC`).
- Kept curved white/silver arc page indicator 7dp above top edge of arch, tracking `pagerState` proportionally across full curve width.
- Preserved tap targets/behavior/long-press and custom dock app assignment.

### P1 — Flip clock proportions (`ui/clock/SenseFlipClock.kt`)
- Tiles: hour-minute gap 6dp; each white card ~144dp wide x 124dp tall, 10dp corner radius, dark metallic outer bezel 1.5dp `#2B2F36`.
- Numerals: condensed bold `FontWeight.Black` 86sp with `scaleX 0.86f`, centered, spanning ~80% of white card height.
- Hinge: removed large rounded gray dots inside cards. Razor-sharp 2dp horizontal split line `#23262B` edge-to-edge across center slicing through digits, flanked only on outside left/right bezel edges by slim rectangular metallic hinge tabs (3dp wide x 10dp tall).
- Base plate: removed extra "Updated / tap to refresh" subtitle line. Trimmed to height 132dp starting 38dp below top of flip cards so "Krum / Clear" (bottom-left) and "Fri, Jan 1 / 59° H 74° L 50°" (bottom-right) sit snugly with 10dp bottom margin (no wasted black bar).
- Weather illustration: ~92dp wide x 68dp tall, anchored overlapping lower-right corner of Minutes tile and extending down into dark glass plate directly left of temperature (59°).
- Kept existing tap/refresh callbacks; 12h/24h AM/PM behavior correct; no overlap at 360dp; safe missing-weather fallback.

### P1 — Duplicate app icon bitmap bug (`AppIconCache.kt` + `WidgetGrid.kt` + `SenseAppDrawer.kt`)
- Created thread-safe `object AppIconCache` backed by `ConcurrentHashMap<String, ImageBitmap>()` keyed strictly by `"$packageName/$activityName"` (component key).
- API: `getCached` / `put` / `getOrLoad` (+ `loadIconBitmap` / `drawableToDedicatedBitmap`).
- Icon loading uses `context.packageManager.getActivityIcon(componentName)` with fallback to `getApplicationIcon(packageName)`.
- Each icon is rendered into a brand-new dedicated `android.graphics.Bitmap` (`Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)`) and a fresh `android.graphics.Canvas(bitmap)` for every single app — never reusing a shared Bitmap or Canvas buffer across calls.
- `WidgetGrid.kt` and `SenseAppDrawer.kt` wrap icon lookup in `produceState<ImageBitmap?>(initialValue = AppIconCache.getCached(item.componentKey), key1 = item.componentKey)` so Compose binds each slot to unique component key.
- Lazy/grid loops pass explicit unique keys (`key = { item.id }` / component key) so Compose does not recycle state across different app shortcuts.

## Build / Test

- `:app:testDebugUnitTest` — PASS (BUILD SUCCESSFUL; unit test task completed in Gradle run)
- `:app:assembleDebug` — PASS
- `:app:assembleRelease` — PASS

## Compliance

- Case-insensitive source/docs legacy-brand-string grep (excluding `releases/*.apk`): clean (no matches)
- App name remains "AI Sense Launcher" (`com.aisense.launcher`).

## Artifacts

- `releases/AI-Sense-Launcher-v1.8.27.apk` — present
- SHA256: `fd843569aa8da0ab38f0d8b8cdbd3c751aa9885a32e097b741a48ca211bc44a8`

## Manual verification checklist (UAT)

- [ ] Dock full width, extends behind nav bar, correct curve (76dp edge / 114dp apex above nav inset), >=12dp dark glass above side icons.
- [ ] Dock surface is dark obsidian (no pale gray/greenish tints), has glass reflection band and silver-white bevel rim.
- [ ] Left All apps: no box/border, chevron + 2x2 grid + label; pressed glow only.
- [ ] Center Phone: dark smoked-charcoal stadium pill (not green body), lime-green handset icon, white "Phone" label.
- [ ] Right Personalize: no box/border, + emblem + label.
- [ ] Page indicator is curved arc 7dp above arch, tracks pager proportionally.
- [ ] Dock taps/long-press work (All apps toggle, Phone tap/long-press, Personalize).
- [ ] Clock: 144x124 cards, 6dp gap, 86sp condensed numerals, 2dp razor hinge line with only outer bezel tabs.
- [ ] Clock base plate trimmed (132dp, starts 38dp below cards), no "Updated / tap to refresh" subtitle line, snug 10dp bottom margins.
- [ ] Weather illustration ~92x68 overlaps lower-right minutes corner and extends into plate left of temp.
- [ ] 12h/24h AM/PM correct; clock taps/refresh callbacks work; missing-weather fallback safe.
- [ ] No overlap at 360dp width.
- [ ] Home screen shows distinct icons for different apps (e.g. Calendar + Credit Karma) — no duplicate bitmap.
- [ ] Drawer shows distinct icons per app.
- [ ] Icon distinctness preserved after scroll/relaunch.
