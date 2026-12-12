# Tweaks for Xed

Small file-tree tweaks for [Xed-Editor](https://github.com/Xed-Editor/Xed-Editor).

- **Paste in the header.** After you copy or cut something, long-press a folder: *Paste* now shows as a button in the
  selection header next to the other actions instead of hiding in the ⋮ menu. (It replaces Xed's built-in Paste with an
  identical copy that ranks higher; disabling the plugin brings the original back.)
- **Select all / Deselect all.** Long-press a folder or a `.zip`: a *Select all* button selects everything directly
  inside it, so you can copy / cut / delete it all at once. Once everything is selected the button becomes
  *Deselect all*. With several items selected in the same folder it selects the rest of that folder. For a zip that
  has a single wrapper folder (`project-main/…`) it selects the contents of that wrapper.

## Build

Same as the GitHub plugin: CI downloads Xed's `sdk.jar` into `libs/` and builds `tweaks-plugin.xed`
(`.github/workflows/build.yml`). Locally, put `sdk.jar` in `libs/` and run `./gradlew assembleDebug`, then zip
`manifest.json` + the APK into a `.xed` file.

## Notes

- Requires Xed 3.5.2 (versionCode 115) or newer (`minAppVersion` in `manifest.json`).
- Disabling the plugin restores Xed's Paste, but it is re-added at the end of the actions list, so in the ⋮ menu it
  moves to the bottom (Xed has no API to insert at a position).
