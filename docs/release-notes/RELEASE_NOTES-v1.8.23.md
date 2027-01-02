# AI Sense Launcher v1.8.23

## What's new
- **P1 Permissions & access panel (Personalize > Settings):** Added a "Permissions & access" section showing status rows for Location, Contacts, Calendar, and Notification access. Each row shows name, short description, current status (Granted / Not granted), and a single action button. Runtime permissions (Location/Contacts/Calendar) trigger the normal system permission prompt only on user tap when not granted; if already granted or permanently denied, the action opens app settings. Notification access opens the notification listener settings screen. Status refreshes when the sheet opens/resumes. No permission requests on app startup because of this panel; denied/missing permissions keep existing safe fallbacks.
- **P2 Leap page management clarity:** Leap shows a clear page label (Page 1, Page 2, ...) and a Home badge on the current default home page. A selected non-home page exposes an explicit "Set as home" action. Home selection updates immediately and persists via the existing default-home setting. Default-home index is normalized safely after page reorder/delete (including remove flow and page-count clamp); no crash on edge page counts. Existing page reorder/add/remove/tap-to-open behavior preserved.

## Verification
- `JAVA_HOME="C:\Program Files\Android\Android Studio1\jbr"` + `ANDROID_HOME` set: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` => BUILD SUCCESSFUL (96 tasks).
- Case-insensitive legacy-brand-string grep over source/docs excluding `releases/*.apk`: clean (no matches).
- Package `com.aisense.launcher`, versionCode `42`, versionName `1.8.23`, app label `AI Sense Launcher`.

## Artifacts
- Release APK: `releases/AI-Sense-Launcher-v1.8.23.apk`
- SHA256: `7a5870d2406a8c5212fa08d598335e389f9d111a7ec4248e40e4c9f09649075d`

## Manual verification notes / smoke
- Emulator/adb: no connected device/emulator detected (`adb devices` empty). No on-device smoke run in this environment.
- Expected manual checks (UAT): Personalize > Settings shows Permissions & access rows for Location/Contacts/Calendar/Notification access with correct status on open/resume; tap Grant prompts for runtime permission when not granted; after permanent denial or when granted, action opens app settings; Notification access opens listener settings; returning to app refreshes status. Leap shows Page labels + Home badge on default page; non-home selected page shows "Set as home" and updates badge/persistence immediately; reorder/delete keep default index valid; no crash on edge counts.
- Touch/gesture limitation: adb swipe is not equivalent to a real finger touch; no touch certification claimed.