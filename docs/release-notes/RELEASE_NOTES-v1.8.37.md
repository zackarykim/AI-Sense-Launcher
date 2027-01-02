# AI Sense Launcher v1.8.37 (versionCode 56)

## Summary
- P1 Flip-clock card face/hinge micro-parity (`ui/clock/SenseFlipClock.kt`): top half gradient #FFFFFF -> #F1F3F6, top gloss strip increased to #66FFFFFF -> transparent over top 16dp, and added subtle bottom seam shadow #00000000 -> #12000000 over bottom 8dp of top half. Bottom half gradient #ECEFF3 -> #D7DBE1 with top seam shadow kept at #18000000 over 10dp. Numeral color #1A1C1F with crisp shadowless rendering. Hinge pins redrawn as round metallic pins (outer ring #2A2D31 radius 4.5dp, metal fill #AAB0B8 -> #5A6068 -> #3A3F45 radius 3.5dp, specular dot #88FFFFFF radius 1.2dp at -1dp/-1.2dp). Center seam line treatment unchanged. AM/PM label (hour card) #5A5F66 11sp bold at existing position. No flip timing/behavior, 12h/24h logic, tap callbacks, layout/size change, or animation.
- P2 Weather canvas icon Sense palette/clarity micro-parity (`ui/weather/WeatherCanvasIcons.kt`): sun glow #77FFE57A/#22FFC94A, rays #FFD86A (even) / #FFCC4A (odd) at 2.5dp/1.8dp stroke, body radial #FFF3A3 -> #FFC233 -> #FF8A00, highlight #66FFFFFF. Cloud colors tuned (normal #FFFFFF/#DCE3EA/#AEBBC7, dark #D7DEE5/#AAB6C2/#7F8D99) with shadow oval alpha reduced ~10%; puff layout kept. Rain drops #A9D7FF at 2.2dp stroke. Thunder bolt fill #FFF59A stroke #FFD86A. Moon body #F4F4E6 -> #DADACC -> #BEBEAE, crescent cut #1A2030 kept, glow #2AFFFFEE. Fog lines #AFC2CFD8 at 3.5dp. Kind mapping/sizing/positioning and tap/refresh behavior unchanged; no animation.

## Build / Test
- `:app:testDebugUnitTest` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS
- `:app:assembleDebug` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS
- `:app:assembleRelease` (JAVA_HOME=<JBR>, ANDROID_HOME=<ANDROID_SDK>): PASS

## Compliance
- App name remains "AI Sense Launcher" (com.aisense.launcher).
- Forbidden legacy-brand string grep (source/strings/comments/docs, excluding `releases/*.apk`): clean (no matches).
- No TODOs/placeholders added in changed source.
- No absolute worktree paths embedded in docs/release notes.

## Manual verification checklist (UAT)
- Flip clock close-up (12h mode): AM/PM label visible on hour card (#5A5F66, 11sp bold, top-left) and readable.
- Flip clock close-up (24h mode): AM/PM label hidden; no layout jump.
- Flip clock face: top gloss/seam shadow visible; bottom card seam shadow visible; numerals crisp (#1A1C1F, no blur shadow); round hinge pins visible at center seam edges.
- Flip behavior: minute/hour flip timing unchanged; unlock double-flip sequence still lands on real time.
- Tap callbacks: clock tile opens alarm, weather icon/city/temp open weather sheet, refresh action still works.
- Weather icons (clock + overlay where available): sunny/partly cloudy, clear night/moon, cloudy, rain, thunder, snow, fog all render and remain recognizable at clock size.
- Weather mapping/refresh: condition/code mapping unchanged; refresh updates display; missing data fallback remains safe.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.37.apk`
- SHA256: `216792206f21083eef5fe53e3966c900fdb475df4c9faaf718d3eb192a2c77ca`