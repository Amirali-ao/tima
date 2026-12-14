# TIMA – Smart Daily Planner & Calendar

Native Android app (Kotlin · Jetpack Compose · Material 3 · Room).

## Install on your phone

1. On your phone open this repository's **Releases** page and pick the latest release.
2. Under **Assets** tap `tima-<version>.apk` to download it.
3. Open the downloaded file. If Android asks, allow **Install unknown apps** for your browser or
   file manager, then tap **Install**.
4. Open **TIMA**. Requires Android 8.0 or newer.

### Updating

Open **Settings → App Updates → Check for Updates**. If a newer published release exists, TIMA shows its
version and notes; **Update Now** downloads the APK from this repository's GitHub Release, shows progress,
verifies it (checksum, same app id, higher version, same signing certificate) and then opens Android's
installer, where you confirm. Android will ask once to allow TIMA to install apps. Your data is kept.

**Important:** Android only installs an update signed with the *same key* as the installed app. So every
release must be built with the permanent signing key below. Builds made with the temporary fallback key
cannot update each other (uninstall first, which deletes the app's data).

## Publish a new release (maintainer)

The in-app updater only looks at **published GitHub Releases** (never Actions artifacts or drafts or
pre-releases), and only accepts APKs hosted under `github.com/Amirali-ao/tima/releases/download/`.

1. Push your changes to GitHub (run the git commands from *inside* the `TIMA` folder, so that `.github/` and `settings.gradle.kts` sit at the repository root).
2. *Releases → Draft a new release*, create a tag such as `v0.2.0` (this becomes the app version; it must be
   higher than the previous tag), write a short description (shown to users in the app), and press
   **Publish release**.
3. The **Build APK** workflow (Actions tab) builds the app and attaches `tima-v0.2.0.apk` and its
   `.sha256` file to that release in about 5–10 minutes. Users can update once the APK appears. If it fails, open the run log; the error text shows what to fix.

Every push to `main` also runs the tests and builds an APK, kept as a build artifact (for testing only; it is
not visible to the in-app updater). You can also run *Actions → Build APK → Run workflow* by hand.

### Permanent signing key (recommended)

Create a key once, on your computer:

```
keytool -genkeypair -v -keystore tima-release.jks -alias tima -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 tima-release.jks      # macOS: base64 -i tima-release.jks
```

Then add four **repository secrets** (*Settings → Secrets and variables → Actions*):
`KEYSTORE_BASE64` (the base64 output), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (`tima`), `KEY_PASSWORD`.
Never commit the `.jks` file or the passwords; `.gitignore` already excludes them.

## Development status

> This project has **not been compiled on the author's side yet** (no Android SDK was available while
> writing it). The first GitHub Actions run is its first real build; if it reports a compile error, fix
> or report that error text.

| Stage | Contents | Status |
|---|---|---|
| 1 | Design system, light/dark, T logo + adaptive icon, splash, navigation, English/Persian RTL, dashboard shell, settings | Done |
| 2 | Room-backed task management, daily overview, date navigation, completion tracking, category filters, task editing and deletion | **Implemented on branch:** `stage-2-tasks-timeline`; needs CI/device verification |
| 3 | Persian/Gregorian calendars and holidays | Planned |
| 4 | Real alarms | Planned |
| 5 | Alarm sounds, smart reminders | Planned |
| 6 | Statistics, settings, backup/restore | Planned |
| 7 | Integration, tests, final release | Planned |

Screens whose stage has not arrived are routed and show which stage delivers them.

## Open the project

1. Install **Android Studio** (a recent stable release; Koala Feature Drop or newer) with JDK 17 (bundled).
2. *File → Open* and choose the **TIMA** folder (the one containing `settings.gradle.kts`).
3. Let Gradle sync finish (first sync downloads dependencies, internet required). Accept the SDK
   Platform 35 install prompt if shown. If Studio offers to upgrade the Android Gradle Plugin, you may accept.
4. Pick a device (phone or emulator, Android 8.0+) and press **Run ▶**.

## Build the APK

**Debug (quick test):** *Build → Build Bundle(s)/APK(s) → Build APK(s)*. Output:
`app/build/outputs/apk/debug/app-debug.apk`

**Release:** *Build → Generate Signed App Bundle / APK → APK*, or from a terminal after a one-time
`gradle wrapper --gradle-version 8.9`:

```
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`.
Without a keystore the release build is signed with the debug key so it installs for personal use. For real
distribution create `keystore.properties` in the project root:

```
storeFile=/path/to/tima.jks
storePassword=...
keyAlias=tima
keyPassword=...
```

Install on a phone: copy the APK over, open it, and allow "install unknown apps" for your file manager.

Run unit tests: `./gradlew test` (or right-click `app/src/test` → Run).

## Permissions (declared now, requested with explanations in Stage 4)

| Permission | Why |
|---|---|
| `POST_NOTIFICATIONS` (Android 13+) | Show task reminders and alarm notifications |
| `SCHEDULE_EXACT_ALARM` (Android 12+) | Fire alarms at the exact minute even in Doze mode |
| `RECEIVE_BOOT_COMPLETED` | Re-schedule alarms after a restart |
| `VIBRATE`, `WAKE_LOCK` | Vibrate and wake the screen when an alarm rings |
| `USE_FULL_SCREEN_INTENT` | Show the ringing-alarm screen over the lock screen |
| `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE` (≤ API 32) | Let you pick your own alarm tone |

## How alarm scheduling will work (Stage 4 design)

Alarms are stored in Room. An `AlarmScheduler` registers each one with `AlarmManager.setAlarmClock()` /
`setExactAndAllowWhileIdle()`; a `BroadcastReceiver` rings the alarm through a foreground service. A boot
receiver plus `TIME_SET` / `TIMEZONE_CHANGED` receivers rebuild every schedule from the database. On
Android 12+ the app checks `canScheduleExactAlarms()` and explains the permission before sending you to
the system screen. **This is not implemented yet.**

## Project structure

```
app/src/main/java/com/tima/app/
  TimaApp.kt, MainActivity.kt
  core/       LanguageManager (per-app locale), TimaDates (ICU Persian/Gregorian formatting)
  data/       DataStore settings now; Room database & repositories in Stage 2
  domain/     models and pure logic (unit-tested)
  ui/
    theme/       Color, Type, Shape, Theme (TimaBlue palette, light/dark, extras for priorities)
    components/  logo, progress ring, bottom bar, shared widgets
    navigation/  Routes (all 18 screens) and TimaNavHost
    splash/ home/ settings/ planned/
  (alarm/ and notification/ packages arrive in Stage 4)
```

## Modify the app

* **Colours:** `ui/theme/Color.kt` (`TimaBlue`, `LightScheme`, `DarkScheme`, `TimaExtras`).
* **Radii / type:** `ui/theme/Shape.kt`, `ui/theme/Type.kt`. To use Vazirmatn for Persian, add the font files
  to `res/font/` and point `Family` in `Type.kt` at them.
* **Logo:** `ui/components/TimaLogo.kt` (in-app) and `res/drawable/ic_launcher_*.xml` (launcher icon).
* **Strings / translations:** `res/values/strings.xml` and `res/values-fa/strings.xml`.
* **New screen:** add a route in `Routes.kt` and a `composable(...)` in `TimaNavHost.kt`.

## Calendar accuracy

Solar Hijri dates come from Android's built-in ICU `persian` calendar (`android.icu`), a maintained
library, not hand-written conversion.
