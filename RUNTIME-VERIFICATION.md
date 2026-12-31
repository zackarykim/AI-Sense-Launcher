# AI Sense Launcher - Runtime Verification

## Build
- `assembleDebug`: **BUILD SUCCESSFUL** (Gradle/AGP project build).
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Runtime-verified (with evidence)
Evidence paths below refer to files under `artifacts/` in the development worktree (artifacts are untracked/local and not committed).

- **D-06 (Phone pill -> dialer):** Phone pill opened the dialer resolver. Evidence: `artifacts/runtime3/05c-dialer-resolver.png` (resolver/top activity observed during runtime3).
- **H-09 (pinch-in Leap):** Pinch-in opened Leap view showing 3-1-3 layout, Screen 4 highlighted in lime green, and live previews. Evidence: `artifacts/runtime3/leap-after-tap.png`. Instrumented `LeapPinchTest` passed 1/1 on commit `a536c8e`. Note: the test was later revised (`a536c8e` -> `e216c96`) to strengthen waits/assertions and revert to the working pinch params, but it was not rerun to green because `connectedDebugAndroidTest` uninstalls the app/test APK and the emulator ANR blocked a clean sequence.
- **Q-11 (home posture/insets):** Home posture places the flip clock below the centered punch-hole, the Phone pill above the gesture pill, and the dock background reaches the bottom edge. Evidence: `artifacts/runtime4/04-home-clean.png` (note: an ANR dialog is visible in that frame; it is not a clean no-dialog capture).
- **Weather timeout/fallback + clock date-line spacing (1b84b39):** Weather loads (Ukiah 48°, H 51° L 40°) and the date line "THU, DEC 31" renders fully above the flip cards. Evidence: `artifacts/runtime4/04-home-clean.png`.
- **Earlier smoke:** App installs/launches as HOME, app drawer opens, Personalize opens, and Widgets tab opens (runtime smoke observations).

## Emulator-only ANR limit
- Environment: headless Pixel_9_Pro_XL emulator using `swiftshader_indirect` (software GPU).
- Observed: cold launch to first frame took ~5.7-5.9s (Displayed +5.743s at 12:27:14, +5.882s at 12:34:33), exceeding the 5s focus-event timeout. The system showed "the launcher app is not responding" on cold start at 12:07:56, 12:08:27, 12:25:04, 12:27:22, 12:34:38 with reason "Input dispatching timed out ... Waited 5001-5002ms for FocusEvent(hasFocus=true)".
- Captured main-thread stack (dropbox/ANR trace): `ViewRootImpl.performDraw` -> `HardwareRenderer.nSetStopped` (software-GL renderer path).
- Recovery: after tapping "Wait" the app recovered and then ran.
- Evidence: `artifacts/runtime5/lastanr.txt`, `artifacts/runtime5/01-anr-recurring.png`, `artifacts/runtime4/logcat.txt`, `artifacts/runtime4/anr-logcat.txt`.
- Assessment: this was observed under software-GPU emulator cold-launch load; it was not seen as an app-code crash and was **not verified on physical hardware**.

## Not runtime-verified (accepted as known limits)
Accepted by owner as known limits / not runtime-verified in this pass (covered by code/static review only where applicable):
- Weather overlay visual capture and toggle
- Widget hosting/place/render/remove/persistence
- Drag-reorder runtime
- Clock rollback frames
- Clean reboot persistence
- Haptic feel (not observable in emulator)

## Future-work prep (not executed)
Owner decision: no further AVD/GPU attempts or first-frame mitigation were executed. Prep notes only:
- Other AVD/GPU options available: `Pixel_10_Pro` AVD; relaunch commands (from Android SDK emulator dir) with `-gpu host` or `-gpu angle_indirect` (fallback `swiftshader_indirect`) for `Pixel_9_Pro_XL` / `Pixel_10_Pro`.
- Possible smallest app-side mitigation (not applied): render a lightweight placeholder first frame in `MainActivity.setContent` and defer full `LauncherScreen` composition until after the first frame (`LaunchedEffect` + `withFrameNanos`) so focus/first draw completes before heavy Compose/Canvas composition; verify with Displayed timing and no new `dumpsys activity lastanr` entry.


## v1.2 (build/tests/static verification)
- Rebrand/polish build: :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease **BUILD SUCCESSFUL**.
- Unit tests passed (including update manifest parsing/comparison).
- Release badging verified: package com.aisense.launcher, versionCode 3, versionName 1.2, application label AI Sense Launcher.
- Case-insensitive legacy-brand-name grep returns no matches in tracked source/docs; the release APK binary contains incidental dex/signature byte sequences that match the literal string but are not source/branding references.
- Emulator runtime smoke for v1.2 UI changes was not fully rerun in this pass due the documented software-GL cold-launch ANR limit; behavior validated by code/static inspection, build, tests, and badging.



