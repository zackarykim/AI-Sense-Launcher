# AI Sense Launcher v1.8.28 (versionCode 47)

## Summary
Visual-parity nitpick batch for the home drag action bar and folder popup window. No feature creep; existing behaviors preserved.

## Changes
- **Home drag action bar (Remove / App info):** 72dp brushed-metal action bar under status bar during drag. Split 50/50 with center divider. Remove side shows red trash glyph + "Remove" (idle) and red active state with "Release to remove" on hover. App info side shows blue info glyph + "App info" (idle) and blue active state with "App info / Uninstall" on hover. Hit-test/behavior unchanged (remove, app info, uninstall, drawer-drag cancel).
- **Folder popup window:** Smoked-glass 14dp window with Sense-style border/highlight and dim backdrop. Title row includes folder name with green accent underline and small "Rename" action. Folder members render as a 4-column grid (52dp icon plate, 42dp icon, 11sp label, compact "Remove" link). Footer includes right-aligned "Close" action. Open/rename/remove/auto-delete-empty/backdrop-close behaviors preserved.

## Compatibility / constraints
- Package: com.aisense.launcher
- App name: AI Sense Launcher
- Min SDK 26 / Target SDK 35
- No forbidden legacy-brand token in source/strings/comments/docs (release APK binaries excluded by filename policy only)

## Manual verification checklist
- Drag action bar idle: brushed metal bar appears during drag, trash glyph + "Remove" left, info glyph + "App info" right, 50/50 split, bottom divider visible.
- Drag action bar remove-hover: left side turns red (#CC7A1E1E), border glow visible, label becomes "Release to remove", release removes item.
- Drag action bar app-info-hover: right side turns blue (#CC1A3F66), border glow visible, label becomes "App info / Uninstall", release opens app info / uninstall flow as before.
- Drag cancel: dropping outside targets cancels without remove/uninstall side effects; drawer-drag cancel behavior unchanged.
- Folder popup 2-column case: folder with 2 items shows 2 tiles in first row, no layout break.
- Folder popup 3-column case: folder with 3 items shows 3 tiles in one row.
- Folder popup 4-column case: folder with 4+ items fills 4-column grid rows; 5th item wraps to next row.
- Folder popup open app: tap app tile launches app and closes popup.
- Folder popup rename: Rename action opens existing rename flow.
- Folder popup remove: compact "Remove" link removes member (moves shortcut back to home when space exists) and keeps popup state correct.
- Folder popup close: Close action closes popup.
- Folder popup backdrop: tapping backdrop closes popup.
- Folder popup empty-folder cleanup: removing last member deletes empty folder entry.
- 360dp width: popup fits without horizontal overflow/clipping.

## Evidence
- Version: 1.8.28 (47)
- Baseline: origin/main v1.8.27 (838ee50, versionCode 46)
- Worktree: C:\Users\zacka\orca\workspaces\HTC Sense Launcher\glassfish