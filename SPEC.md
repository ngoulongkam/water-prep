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

## Architecture (MVVM + Hilt)
```
View (Compose) --events--> ViewModel --> Repository interfaces (domain) <-- implementations (data)
      ^                        |                                              |
      +---- StateFlow<UiState> +                               SharedPreferences, WorkManager
```
- **View** – `ui/main/MainScreen.kt` is stateless (state in, callbacks out). `MainRoute` in the same file collects `MainViewModel.uiState` and owns the notification-permission prompt.
- **ViewModel** – `ui/main/MainViewModel.kt` (`@HiltViewModel`, plain `ViewModel`, no Context). Exposes one immutable `MainUiState` (`ui/main/MainUiState.kt`) as a `StateFlow`.
- **Domain (pure Kotlin)** – `domain/`: models (`TankDimensions`, `WaterPrepResult`, `LastSubmission`, `Reminder`), `WaterPrepCalculator` + `Formulas`, `ReminderSchedule` (20:00 Europe/London logic), and the repository interfaces `SubmissionRepository` and `ReminderRepository`.
- **Data** – `data/`: `SubmissionStorage` / `ReminderStorage` (SharedPreferences; text formats unchanged so existing saved data loads), `SubmissionRepositoryImpl` / `ReminderRepositoryImpl` (WorkManager scheduling, IO dispatcher, injected `Clock`), `ReminderWorker` (`@HiltWorker`) and `NotificationHelper`.
- **DI** – `di/AppModule.kt` (prefs, `WorkManager`, `Clock`, IO dispatcher) and `di/RepositoryModule.kt` (`@Binds`). `WaterPrepApp` is the `@HiltAndroidApp` and supplies the `HiltWorkerFactory` to WorkManager (default initializer removed in the manifest).

## Behaviour
1. **Calculate** – three integer cm fields (with hints 33 / 48 / 8 cm), Calculate button (dismisses the keyboard), validation (empty/zero), results card (gallons, litres, Enhancer Day 1/2/3, Conditioner).
2. **Saved last submission** – the last successful calculation (inputs + results) is saved and restored on launch. Invalid input never overwrites it.
3. **Reminders** – "I've added Day 1 – remind me" schedules notifications for Day 2 and Day 3 at 20:00 Europe/London (DST-safe) via WorkManager (survives reboot, offline, may arrive a few minutes late). Notification permission is requested first; if denied nothing is scheduled and a message explains how to enable it.
4. **Stale results guard** – if a field is edited after calculating, the remind button is replaced by a "Press Calculate…" message and scheduling is blocked, so reminders never carry doses for different dimensions.
5. **Scheduled reminders list** – shows each reminder (label, UK date/time, dose) or "No reminders set", with a confirm-protected **Clear all reminders** button. Re-scheduling replaces existing reminders (unique work names `reminder_day2` / `reminder_day3`).

## Tests (`./gradlew testDebugUnitTest`)
- `domain/WaterPrepCalculatorTest` (100/50/40 → 52.76 gal, 239.85 L; dose formulas), `domain/ReminderScheduleTest` (next-day 20:00 London, BST change).
- `data/CodecTest` (save/load round trips, corrupt input, format saved by earlier versions).
- `ui/MainViewModelTest` with fake repositories: loading, validation, saving, stale-result guard, permission denied, scheduling, clearing.

## Build notes
- `core-ktx` 1.15.0 and `activity-compose` 1.10.1 are pinned because SDK 36 isn't installed (compileSdk 35).
- Hilt 2.52 + KSP 2.0.21-1.0.28 (Kotlin 2.0.21, AGP 8.10).

## Verification on a device
- Enter 100/50/40 → 52.76 gal, 239.85 L; relaunch restores inputs and results.
- Editing a field hides the remind button; denying notifications shows the message; scheduling lists Day 2/Day 3; Clear all empties the list; a shortened-delay debug run shows the notification and removes the entry.
