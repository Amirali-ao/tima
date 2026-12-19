# Tima Development Roadmap

This roadmap is the source-of-truth checklist for the requested feature work. Implement each stage on a feature branch, keep `main` unchanged until reviewed, and do not mark a feature complete based only on placeholder UI or a successful compile.

## Non-regression rules

- Preserve the existing task CRUD, completion tracking, categories, settings, English/Persian localization, RTL behavior, app update flow, and all existing themes.
- Keep Kotlin, Jetpack Compose, Room, DataStore, and the existing package structure unless a documented technical reason requires a change.
- Use database migrations for every schema change after the first shipped schema; never use destructive migration in a user-data release.
- Keep user-visible strings in both `values/strings.xml` and `values-fa/strings.xml`.
- Implement real persistence and Android platform behavior; a screen or local-only demo is not completion.
- Build and test each stage before starting the next. Keep work on feature branches and open reviewable PRs; do not commit directly to `main`.

## Stage 0 — Foundation and baseline verification

- [ ] Confirm the current main-branch baseline and record the CI run used for verification.
- [ ] Confirm Room schema export is enabled and add migration tests before changing persisted entities.
- [ ] Keep all dates stored as Gregorian epoch days / instants; calendar display and selection must convert at the UI/domain boundary.
- [ ] Establish repository/use-case boundaries for tasks, events, alarms, reminders, and statistics.
- [ ] Add regression tests for task creation, editing, deletion, completion, category assignment, and date/time ordering.
- [ ] Confirm English and Persian resources remain complete and RTL layouts remain usable.

**Exit gate:** CI unit tests and debug/release builds pass; no existing task/settings behavior regresses.

## Stage 1 — Interactive Gregorian and Persian calendars

- [ ] Interactive month and date selection.
- [ ] Gregorian/Persian (Solar Hijri/Jalali) display toggle, persisted in settings.
- [ ] Accurate conversion and navigation across month/year boundaries, leap years, and Nowruz.
- [ ] Selected date drives the daily task list and date navigation.
- [ ] Localized weekday/month labels and correct RTL presentation.
- [ ] Tests for known conversion boundaries and date round-trips.

**Exit gate:** calendar selection consistently maps to the same underlying date in both calendar systems.

## Stage 2 — Advanced Monthly Planner

- [ ] Full month grid with previous/next month and today navigation.
- [ ] Show task, event, note, and plan markers on the correct dates.
- [ ] Create, view, edit, and delete events, notes, and plans.
- [ ] Support timed and all-day entries; define and test overlap/display rules.
- [ ] Keep entries attached to the same underlying date when switching calendar display.
- [ ] Persist all planner content in Room and cover it with repository/UI tests.

**Exit gate:** CRUD and date mapping work across both calendar systems without data loss.

## Stage 3 — Android alarms and custom sounds

- [ ] Alarm list and editor: create, edit, delete, enable/disable, label, date/time.
- [ ] Recurring alarms by weekday, with a documented repeat-mask convention.
- [ ] Task-specific alarms linked to task records; reschedule/cancel when tasks change or are deleted.
- [ ] Android AlarmManager scheduling with exact-alarm capability checks and a graceful fallback/explanation when exact scheduling is unavailable.
- [ ] Notification channel, alarm notification/ringing flow, foreground playback service, stop/snooze actions.
- [ ] Restore schedules after reboot and handle time/time-zone changes.
- [ ] Audio picker using Android's document picker/URI permissions; preview, persist selection, restore default sound.
- [ ] Use the selected sound for actual alarm playback, not just a preview.
- [ ] Request notification and exact-alarm permissions contextually; handle denial safely.
- [ ] Tests for repeat calculation, next occurrence, task association, cancellation, and rescheduling.

**Exit gate:** verify on physical Android devices, including background/closed app, reboot, permission denial, and sound URI persistence.

## Stage 4 — Personalized smart reminders

- [ ] Reminder preference toggle persisted in Settings.
- [ ] Schedule a reminder 10 minutes before each eligible timed activity.
- [ ] Personalize notification text with the configured user name when present; use neutral wording otherwise.
- [ ] Reschedule on activity time/date edits and cancel on deletion or disabling.
- [ ] Prevent duplicate pending reminders and reconcile schedules from Room.
- [ ] Work when the app is backgrounded or process is recreated, subject to Android notification/OS restrictions.
- [ ] Handle timezone/time changes and reboot recovery.
- [ ] Tests for lead time, duplicate prevention, cancellation, and rescheduling.

**Exit gate:** device tests confirm exactly one correctly timed notification for each eligible activity.

## Stage 5 — Productivity dashboard and progress statistics

- [ ] Derive counts and completion percentages from persisted task records, never hard-coded/demo values.
- [ ] Daily, weekly, and monthly summaries.
- [ ] Successful, unfinished, and partially completed goal states with clearly documented definitions.
- [ ] Historical records and charts with empty/loading/error states.
- [ ] Correct date-range boundaries and calendar-independent calculations.
- [ ] Tests for totals, percentages, empty periods, and historical aggregation.

**Exit gate:** dashboard numbers reconcile with underlying task data for tested date ranges.

## Stage 6 — Sakura theme and navigation polish

- [ ] Add Sakura as an additional theme; retain System, Light, and Dark.
- [ ] Soft white/pale pink surfaces, readable magenta accents, and pastel component states with accessible contrast.
- [ ] Subtle falling cherry-blossom petal animation; respect reduced-motion/accessibility preferences and avoid excessive battery use.
- [ ] Persist theme selection and apply consistently across all screens.
- [ ] Add horizontal swipe navigation between the agreed top-level sections, synchronized with bottom navigation.
- [ ] Prevent gesture conflicts with vertical scrolling, text fields, calendars, and nested horizontal controls.
- [ ] Add transition animations and test RTL gesture direction.

**Exit gate:** theme persists across restart and navigation gestures do not interfere with normal screen interaction.

## Stage 7 — Final integration and release readiness

- [ ] Run unit tests, migration tests, lint, debug build, and release build.
- [ ] Test task/planner/alarm/reminder interactions together, including edit/delete/reschedule cascades.
- [ ] Device matrix: supported minimum Android version and current Android version; test RTL and LTR.
- [ ] Verify accessibility labels, contrast, large text, and reduced motion.
- [ ] Review permissions, privacy, battery impact, and failure states.
- [ ] Update README and release notes with only verified functionality.
- [ ] Confirm permanent signing key is configured before publishing an update-capable release.

**Exit gate:** all required checks pass and known limitations are documented before merge/release.

## Current repository baseline (audited before implementation)

- Room schema is currently version 1 and already defines task, category, reminder, alarm, and event entities. The alarm/reminder/event tables are data scaffolding; their existence does not mean Android scheduling, notification delivery, or full planner UI is implemented.
- Tasks already store an epoch-day date and optional start/end minutes.
- `TimaDates` formats Gregorian and Persian dates using Android ICU; an interactive calendar and tested month-grid conversion are still required.
- Settings currently persist System/Light/Dark theme, calendar type, 24-hour preference, user name, and default priority. Sakura and reminder/sound preferences are not yet implemented.
- The existing CI workflow runs unit tests and assembles debug/release APKs. A successful CI build is not a substitute for device testing.
