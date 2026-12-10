# Water Prep – Spec

## Context
Personal, offline Android app (fresh Compose template, package `com.example.water_prep`, minSdk 31). It takes tank width/length/height (integer cm), computes water in gallons and litres, derives Biological Enhancer (Day 1/2/3) and Water Conditioner doses, and reminds the user at **8pm Europe/London** to dose Day 2 and Day 3. Design is deferred: plain Material 3 UI, logic kept separate so restyling later is easy.

## Formulas (true volume; doses follow the chemical labels)
```
litres  = width * length * height / 1000     (cm)
gallons = litres / 3.785411784               (US gallons)
day1    = litres / 40 * 25   (ml)   Biological Enhancer, Day 1
day2    = litres / 40 * 10   (ml)   Biological Enhancer, Day 2
day3    = litres / 40 * 10   (ml)   Biological Enhancer, Day 3
conditioner = litres / 40 * 5 (ml)  Water Conditioner
```
Checked against 90×45×37 cm → 149.85 L / 39.59 US gal (reference ≈ 150 L / 40 gal); doses 93.66 / 37.46 / 37.46 ml and 18.73 ml. 100×50×40 cm → 200.00 L / 52.83 gal. Display: two decimals; doses suffixed "ml". All constants live in `Formulas.kt`.
The original app mixed US gallons with the UK litres-per-gallon figure, so its litres (and therefore doses) were ~20% too high; this was corrected once the label instructions were confirmed.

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
2. **Saved last submission** – the last successful calculation is saved and restored on launch. Invalid input never overwrites it.
3. **Reminders** – "I've added Day 1 – remind me" schedules notifications for Day 2 and Day 3 at 20:00 Europe/London (DST-safe) via WorkManager (survives reboot, offline, may arrive a few minutes late). Notification permission is requested first; if denied nothing is scheduled and a message explains how to enable it.
4. **Stale results guard** – if a field is edited after calculating, the remind button is replaced by a "Press Calculate…" message and scheduling is blocked, so reminders never carry doses for different dimensions.
5. **Scheduled reminders list** – shows each reminder (label, UK date/time, dose) or "No reminders set", with a confirm-protected **Clear all reminders** button. Re-scheduling replaces existing reminders (unique work names `reminder_day2` / `reminder_day3`).

## Tests (`./gradlew testDebugUnitTest`)
- `domain/WaterPrepCalculatorTest` (100/50/40 → 200.00 L, 52.83 gal; 90/45/37 → 149.85 L, 39.59 gal; dose values), `domain/ReminderScheduleTest` (next-day 20:00 London, BST change).
- `data/CodecTest` (save/load round trips, corrupt input, format saved by earlier versions).
- `ui/MainViewModelTest` with fake repositories: loading, validation, saving, stale-result guard, permission denied, scheduling, clearing.

## Build notes
- `core-ktx` 1.15.0 and `activity-compose` 1.10.1 are pinned because SDK 36 isn't installed (compileSdk 35).
- Hilt 2.52 + KSP 2.0.21-1.0.28 (Kotlin 2.0.21, AGP 8.10).

## Verification on a device
- Enter 90/45/37 → 149.85 L, 39.59 gal, Enhancer 93.66 / 37.46 / 37.46 ml, Conditioner 18.73 ml; relaunch restores inputs and results.
- Editing a field hides the remind button; denying notifications shows the message; scheduling lists Day 2/Day 3; Clear all empties the list; a shortened-delay debug run shows the notification and removes the entry.
