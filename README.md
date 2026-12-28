# Knot — KnotReminders

Knot is a native Android reminder app (Kotlin, package `com.example.knot`),
written in 2020 and revived in 2026 to build and run on current Android
tooling. The UI is in Portuguese, as originally written.

Each reminder has a title, a short summary (*resumo*), a description, a
creation date, a first alert date/time, and a frequency:

| Frequency (UI) | Behaviour |
| --- | --- |
| Nunca | Saved, never notifies |
| Única vez | One notification at the alert date/time (exact alarm when allowed) |
| Hora em hora | Repeats every hour |
| Diário | Repeats every day |
| Semanal | Repeats every 7 days |
| Mensal | Repeats every 30 days |

Reminders are stored locally in a Room database and delivered as
notifications through `AlarmManager`. Alarms are re-armed after a reboot.

## Building

Requirements:

- JDK 17
- Android SDK with platform 35 and build-tools 35.0.0
  (Android Studio Ladybug / 2024.2 or newer bundles everything needed)

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK: app/build/outputs/apk/debug/
./gradlew lintDebug           # Android lint
```

Or open the project in Android Studio and run the `app` configuration.

- `compileSdk` / `targetSdk`: 35
- `minSdk`: 21
- Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21 (Room via KSP)

## Architecture

Single-module app, same shape as the original:

- `MainActivity` — reminder list (RecyclerView cards); requests the
  Android 13+ notification permission.
- `ReminderActivity` — create / view / edit / delete a reminder, with date
  and time pickers.
- `SplashActivity` — 2-second splash screen.
- `adapter/CardAdapter` — renders the reminder list; clicks report the
  reminder id.
- `db/` + `repository/` — Room database (`reminder` table, schema version 1,
  unchanged from 2020 so existing installs keep their data) behind a
  synchronous repository that must be called off the main thread.
- `tasks/Background` — small executor replacing the deprecated `AsyncTask`
  classes.
- `tasks/alarm/` — `AlarmScheduler` (one PendingIntent per reminder),
  `ScheduleMath` (pure, unit-tested trigger/interval computation),
  `AlarmReceiver`, `NotificationHelper` (single "Lembretes" channel), and
  `BootReceiver` (reschedules alarms after reboot).

## Revival notes (2026)

Toolchain:

- AGP 3.4.0 → 8.7.3, Gradle 5.1.1 → 8.9, Kotlin 1.3.61 → 2.0.21.
- `jcenter()` (shut down) replaced with `google()` + `mavenCentral()`.
- `compileSdk`/`targetSdk` 29 → 35; `minSdk` 15 → 21 (required by current
  AndroidX/Material).
- Room 2.2.5 → 2.6.1, generated with KSP instead of kapt.
- Removed `kotlin-android-extensions` (no synthetics were used), the legacy
  `com.android.support:support-compat`, Gson, and the unused Room
  ktx/rxjava2/guava artifacts.
- `namespace` moved into Gradle; Java/Kotlin target 17.

Functional fixes (behaviour the original got wrong):

- New reminders scheduled their alarm before the database insert ran, so
  every new reminder shared id 0, request code 1, notification channel "0"
  and notification id 1 — reminders overwrote each other's alarms and
  notifications. Alarms are now scheduled after insert, with a per-reminder
  PendingIntent, a single notification channel, and per-reminder
  notification ids.
- Alarms were lost on reboot; a `BOOT_COMPLETED` receiver now reschedules
  them (skipping one-time reminders whose time already passed).
- The reminder list polled the database from an endless thread and bound
  cards asynchronously (recycled cards could show the wrong reminder, and
  taps opened by list position). The adapter now renders a loaded list and
  taps open by reminder id.
- An unparsable date silently became "now" (immediate alert); it now shows
  an error and does not save. Empty titles are rejected the same way.
- Repeating reminders whose first alert is in the past now advance to the
  next future occurrence instead of firing immediately.

Modern Android compliance:

- `android:exported` declared where required (Android 12+).
- `PendingIntent.FLAG_IMMUTABLE` everywhere (Android 12+).
- `POST_NOTIFICATIONS` runtime permission (Android 13+).
- Exact alarms use `SCHEDULE_EXACT_ALARM` with a `canScheduleExactAlarms()`
  check, an inexact fallback, and a prompt to open Settings (Android 12+).
- Deprecated `IntentService`/`AsyncTask` replaced with a direct scheduler
  call and a small executor.

## Known limitations

- "Mensal" repeats every 30 days (the original approximation), not on the
  same calendar day each month.
- Repeating alarms are inexact (`setInexactRepeating`), so they can drift
  by a few minutes under Doze — same as the original.
- No backup/sync; reminders live only in the local Room database.
- The committed `.idea/` folder from 2020 is left as-is; Android Studio will
  regenerate what it needs.
- Launcher icon: API 26+ uses a real adaptive icon (pink background sampled
  from the artwork, hand inset into the safe zone); older versions keep the
  original square/round artwork. The density `mipmap-*` PNGs are still the
  untouched Android Studio template and are not referenced by the manifest.
