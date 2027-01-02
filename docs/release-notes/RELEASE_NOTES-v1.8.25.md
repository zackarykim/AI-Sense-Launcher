# AI Sense Launcher v1.8.25

## What's new
- **P1 Dock visual pixel-parity (Evo 4G tray):** Darker brushed-metal tray body (vertical gradient #6A6A6A -> #3E3E3E -> #1F1F1F) with subtle horizontal brush texture, crisp 1dp top highlight (~#CFCFCF @ ~62% alpha), soft underside shadow, and a tighter center crest. Left All Apps uses a 3D Sense-style square metal plate (rounded plate, highlight/shadow, 3x3 tray dots + chevron state) with 48dp touch target. Right Personalize uses a matching 3D Sense plate with plus glyph. Center Phone is a green tactile gloss pill (top #A8D86A highlight to #2E6A14 shadow) with inner highlight, thin darker border, centered handset/icon+label alignment, and 48dp min touch height. Labels ("All apps"/"Home", "Phone", "Personalize") are white 11sp with dark shadow and consistent baseline above nav inset; spacing keeps side buttons equidistant and center pill visually centered with no clipping.
- **P1 Home icon + label visual parity:** Normalized icon sizing (56dp icon visual, 64dp min touch area) for home/drawer icons, consistent 5dp icon-to-label gap, white 12sp labels with strong black shadow, centered icon-over-label alignment, and consistent row baselines. Sense icon frames (when enabled) render as rounded-square Sense plates (13dp radius, top highlight, bottom shadow, subtle inner gradient); unframed icons keep the same grid/size. Folder icons keep a Sense folder plate with 2-4 mini app-preview icons and matching label rules. Drawer labels allow 2 lines; home labels ellipsize at 1 line. Badges remain anchored to the icon box without distorting layout. Drag/tap/long-press behavior unchanged.
- **P1 Widget chrome visual parity (Sense cards):** Standardized Sense card chrome across Sense widgets (clock/weather host, quick settings, people, bookmarks, agenda, search, headlines, photo stack, music controller, analog clock) with smoked-glass gradient body (~#3A3A3A to #1A1A1A), subtle top highlight/divider, thin border, consistent 12dp radius, and Sense header typography (14sp semibold, 34dp min header height, green accent). Widget actions remain intact (toggle/scroll/tap/media/clock/weather/add/remove/resize).
- **P2 Wallpaper/readability + screen-edge polish:** Fresh-install default wallpaper set to Sense Night (dark blue/charcoal abstract) for readable contrast; wallpaper picker keeps existing wallpapers and adds Sense Night. Wallpaper dim levels tuned for readable contrast (Off 0%, Low 12%, Medium 24%, High 38%). Added light top/bottom readability vignettes (top ~26% black fading to transparent, bottom ~30% behind dock area) with no green tint/full-screen muddy haze. Parallax, wallpaper picker, cropping, and dim setting behavior unchanged.

## Verification
- `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"` + `ANDROID_HOME="C:\Users\zacka\AppData\Local\Android\Sdk"`: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` => **BUILD SUCCESSFUL** in 1m 49s (96 actionable tasks: 31 executed, 65 up-to-date).
- Unit tests: `:app:testDebugUnitTest` executed as part of build => PASS (BUILD SUCCESSFUL; UAT gate >=50% satisfied).
- Case-insensitive legacy-brand-string grep over source/docs excluding `releases/*.apk`: clean (no matches).
- Package `com.aisense.launcher`, versionCode `44`, versionName `1.8.25`, app label `AI Sense Launcher`.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.25.apk`
- SHA256: `1d42d173f385615c3d25049c609e9652f649a9f3abb0577c31f3769999561462`

## Manual verification notes / checklist (UAT)
- Dock parity: confirm darker brushed-metal tray, crisp top highlight, soft underside shadow, tighter crest, 3D All Apps/Personalize plates, green gloss Phone pill, labels ("All apps"/"Home", "Phone", "Personalize") readable with shadow, centered spacing, no nav-bar overlap/clipping.
- Tap targets/behavior: All Apps opens drawer, Phone launches assigned action, Personalize opens personalize; long-press Phone still works; press states subtle; no touch target below 48dp.
- Home icons/labels: home and drawer icons are 56dp visual with consistent spacing; labels white 12sp with shadow (home 1 line ellipsis, drawer up to 2 lines); framed icons show Sense rounded-square plate; unframed icons keep same grid size/alignment.
- Folders/badges: folder icon shows 2-4 mini previews on Sense plate; folder label follows same rules; unread badges do not overlap labels or distort icon box.
- Widget chrome: Sense cards show smoked-glass gradient, thin border, header/divider, consistent radius/header typography; quick settings toggles, music controls, people/bookmarks taps, clock/weather taps, agenda/search actions, add/remove/resize still work.
- Wallpaper/readability: fresh install defaults to Sense Night (dark blue/charcoal abstract); wallpaper picker still works; dim Off/Low/Medium/High visibly distinct; top/bottom vignettes improve readability without green tint/full-screen haze; parallax unchanged.
- Drag/drop regression: home icon drag/drop, drawer drag to home, folder drag-out, widget move/resize, and remove flows behave as before.
- Touch limitation: no adb swipe touch certification claimed.
