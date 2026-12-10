# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Personal, offline Android app (Kotlin, Jetpack Compose, single `:app` module, package `com.example.water_prep`) that turns tank width/length/height (integer cm) into water volume (gallons, litres) and Biological Enhancer (Day 1/2/3) and Water Conditioner doses, then schedules Day 2/Day 3 notifications at 20:00 Europe/London. `SPEC.md` holds the feature spec; `README.md` the overview.

The UI is intentionally plain for now: functionality came first, and the visual design will be done together with the owner later, so don't restyle unprompted.

## Commands

```
./gradlew testDebugUnitTest                                   # all unit tests (JVM, no device needed)
./gradlew testDebugUnitTest --tests "*.MainViewModelTest"     # one test class (add .methodName for one test)
./gradlew assembleDebug                                       # build debug APK
```

There is no lint or formatter configured. UI and notification behaviour can only be checked on a device/emulator; unit tests cover domain logic, codecs and the ViewModel.

## Architecture

MVVM with a repository layer and Hilt. Data flows one way: Compose View → `MainViewModel` → repository **interfaces** (`domain/repository`) ← implementations (`data/repository`).

- `ui/main/` – `MainRoute` (collects `MainViewModel.uiState`, owns the notification-permission launcher) wraps the stateless `MainScreen(state, callbacks)`. All screen state is one immutable `MainUiState`; `resultIsCurrent` (typed fields still match `calculatedFor`) gates the reminder button and scheduling.
- `domain/` – pure Kotlin, **no Android imports** (keep it that way; the ViewModel must also stay `Context`-free so it can be unit tested with fakes). Calculation constants live only in `Formulas.kt`; `ReminderSchedule` holds the 20:00 Europe/London logic.
- `data/` – SharedPreferences storages, repository implementations, `ReminderWorker` (`@HiltWorker`) and `NotificationHelper`.
- `di/` – Hilt modules. `WaterPrepApp` is the `@HiltAndroidApp` and implements `Configuration.Provider` to give WorkManager the `HiltWorkerFactory`; the default WorkManager initializer is removed in `AndroidManifest.xml`, so don't re-add it.

Reminder flow worth knowing across files: `ReminderRepositoryImpl.scheduleDayTwoAndThree` enqueues unique WorkManager work (`reminder_day2` / `reminder_day3`, REPLACE) **and** writes the same reminders to `ReminderStorage`, which backs the UI list; `ReminderWorker` posts the notification then calls `markFired` to remove its entry.

## Things that are easy to get wrong

- **Saved-data compatibility:** `SubmissionCodec` and `ReminderCodec` (comma / pipe separated text) plus the SharedPreferences names/keys (`last_submission`/`last`, `reminders`/`items`) must stay unchanged, or data already saved on the owner's phone stops loading. `CodecTest` includes a check against the older format.
- **Formulas:** litres are the true volume (cm³ ÷ 1000), gallons are US gallons (90×45×37 cm → 149.85 L / 39.59 gal). Doses follow the chemical labels, per 40 L of that true volume: Enhancer 25 / 10 / 10 ml (Day 1/2/3), Conditioner 5 ml. These replaced the owner's original app, whose litres were ~20% too high (it mixed US gallons with the UK litres-per-gallon figure); the owner confirmed the labels and approved the lower doses. The saved last submission stores its results and restores them as-is on launch (the owner fresh-installed after the formula change, so no migration is needed; if formulas change again on a device with saved data, results would need recalculating from the dimensions).
- **Dependency pins:** `core-ktx` 1.15.0 and `activity-compose` 1.10.1 are pinned because only Android SDK 35 is installed (newer versions need compileSdk 36). Hilt 2.52 and KSP 2.0.21-1.0.28 are tied to Kotlin 2.0.21.
- Reminders use WorkManager (inexact, may arrive a few minutes late) rather than exact alarms, intentionally.
- Known, accepted review findings left unfixed by choice: worker deletes a reminder if notification permission was revoked after scheduling; restored last submission can overwrite fast typing; the "notifications blocked" message isn't cleared on recalculation.
