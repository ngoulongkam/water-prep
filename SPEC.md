# Water Prep – Spec

## Context
Personal, offline Android app (fresh Compose template, package `com.example.water_prep`, minSdk 31). It takes tank width/length/height (integer cm), computes water in gallons and litres, derives Biological Enhancer (Day 1/2/3) and Water Conditioner doses, and reminds the user at **8pm Europe/London** to dose Day 2 and Day 3. Design is deferred: plain Material 3 UI, logic kept separate so restyling later is easy.

## Formulas (ported exactly from the user's existing app; verified 100×50×40 cm → 52.76 gal / 239.85 L)
```
ft      = cm / 30.48                 (each of width, length, height)
cubicFt = w_ft * l_ft * h_ft
gallons = cubicFt * 7.47
litres  = gallons * 4.54609
day1    = litres / 40 * 25   (ml)
day2    = litres / 40 * 10   (ml)
day3    = litres / 40 * 10   (ml)
conditioner = litres * 0.125 (ml)    // 5 ml per 40 L
```
Display: two decimals; doses suffixed "ml". All constants live in one place (`Formulas.kt`) so they're easy to tweak. Note: the 7.47 gal/ft³ factor is the US figure but it's combined with the UK litre-per-gallon; we keep it as-is to match the existing app.

## Implementation
1. **Logic (pure Kotlin, )unit-testable** – `app/src/main/java/com/example/water_prep/logic/`
   - `WaterPrepCalculator.kt`: `calculate(widthCm: Int, lengthCm: Int, heightCm: Int): WaterPrepResult(gallons, litres, dayOneMl, dayTwoMl, dayThreeMl, conditionerMl)` plus the constants above.
2. **UI** – `ui/MainScreen.kt` + `ui/MainViewModel.kt` (adds `lifecycle-viewmodel-compose`): three numeric (integer) fields, Calculate button, results (gallons, litres, Enhancer Day 1/2/3, Conditioner), input validation (empty/zero), and a "I've added Day 1 – remind me" button with a status line ("Reminders set: Wed 20:00, Thu 20:00") and a cancel option. `MainActivity.kt` hosts it (replace the `Greeting` template).
   - **Persisted last submission:** `storage/LastSubmissionStore.kt` saves the last submitted width/length/height and the full `WaterPrepResult` (gallons, litres, day1–3, conditioner) to SharedPreferences (offline) when Calculate succeeds, overwriting the previous one (last submission only, no history). `MainViewModel` loads it on init, so on next launch the three fields are pre-filled and the results card is shown. Invalid input never overwrites stored data. Stored values are the originally calculated results (not recomputed) so they match what was shown.
3. **Reminders** – `reminder/ReminderScheduler.kt`, `reminder/ReminderWorker.kt`, `reminder/NotificationHelper.kt`
   - WorkManager (`work-runtime-ktx`) one-time work with an initial delay computed using `java.time.ZonedDateTime` in `ZoneId.of("Europe/London")` (DST-safe) for 20:00 tomorrow (Day 2) and 20:00 the day after (Day 3). Survives reboot, fully offline, no exact-alarm permission (may fire a few minutes late; acceptable).
   - Worker posts a notification, e.g. "Day 2: add 10.00 ml Biological Enhancer" (amount passed via work input data). Notification channel created on app start.
   - Manifest: `POST_NOTIFICATIONS`; request at runtime (Android 13+) when the user taps the reminder button.
   - **Scheduled reminders section:** `reminder/ReminderStore.kt` persists each scheduled reminder (`id`, label "Day 2"/"Day 3", fire time epoch ms, dose ml) in SharedPreferences (offline, no extra dependency) and exposes it as a `StateFlow`. `MainScreen` shows a "Scheduled reminders" list (label, formatted date/time in Europe/London, amount), an empty state ("No reminders set"), and a **Clear all reminders** button (with a confirm dialog) that calls `WorkManager.cancelAllWorkByTag("water_prep_reminder")` and empties the store. Past reminders are removed from the store by the worker once fired; stale entries are pruned on app start. Scheduling again replaces existing reminders rather than duplicating them (unique work names `reminder_day2` / `reminder_day3`, `ExistingWorkPolicy.REPLACE`).
4. **Gradle** – add `work-runtime-ktx` and `lifecycle-viewmodel-compose` to `gradle/libs.versions.toml` and `app/build.gradle.kts`.
5. **Tests** – a `LastSubmissionStore` round-trip test (save then load returns identical values; empty store returns null), `WaterPrepCalculatorTest` (100/50/40 → 52.76 gal, 239.85 L; doses derived from that; zero input) and a scheduler delay test (next-day 20:00 London incl. a BST/GMT changeover date).

## Critical files
- `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/example/water_prep/MainActivity.kt`
- New: `logic/*`, `storage/LastSubmissionStore.kt`, `ui/MainScreen.kt`, `ui/MainViewModel.kt`, `reminder/*`

## Verification
- `./gradlew testDebugUnitTest` passes; `./gradlew assembleDebug` builds.
- Persistence: calculate 100/50/40, force-stop and relaunch the app → fields and results are still shown; submit a different tank → relaunch shows the new one; invalid input doesn't wipe the stored values.
- On emulator/device: enter 100/50/40 → 52.76 gal, 239.85 L and the dose values match the existing app; tap reminder button, grant notification permission; confirm the two reminders appear in the "Scheduled reminders" list, that re-scheduling doesn't duplicate them, that "Clear all" empties the list and cancels the work (`adb shell dumpsys jobscheduler | grep water_prep`), confirm the two scheduled works exist and (using a temporarily shortened debug delay) that the notification appears with correct text.
