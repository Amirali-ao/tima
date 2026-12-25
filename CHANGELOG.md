# Changelog

## Unreleased: navigation update (first part of the UI redesign)
- Alarm removed from the bottom bar only. Alarms open from Home (Next alarm) and Settings (Alarm sounds); the screen has a back button.
- New flat bottom bar: six equal tabs, animated selection pill and icon.
- Full-width horizontal slide transitions, mirrored in RTL.
- Tab state is saved and restored when switching tabs.
- Fixed: swiping between tabs went the wrong way in Persian.

### Tests
Validated by GitHub Actions Build #464: unit tests, lint, release/debug builds, Android API 34 emulator tests, APK signature and installability checks all passed.

### Not done yet
Per-screen redesign (Home, Tasks, details, Calendar, Plan Line, Settings, History, Alarm, dialogs) and dialog/expand animations.
