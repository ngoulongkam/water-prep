<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="Water Prep app icon">
</p>

<h1 align="center">Water Prep</h1>

A small Android app that works out how much **Biological Enhancer** and **Water Conditioner** to add to a water tank when preparing it for our turtles.

This is a personal project for my own offline use. It was built with [Claude Code](https://claude.com/claude-code), working through the features one at a time, so it is not intended as a polished or published app.

## What it does

1. **Calculates the water volume.** Enter the tank's width, length and height in centimetres. The app shows the amount of water in gallons and litres.
2. **Calculates the doses.** From the volume it works out:
   - Biological Enhancer for Day 1, Day 2 and Day 3
   - Water Conditioner
3. **Reminds me to dose.** After adding the Day 1 dose, one tap schedules notifications for Day 2 and Day 3 at 8pm UK time (Europe/London, including daylight saving).
4. **Shows and clears reminders.** A "Scheduled reminders" section lists what is coming up, with a button to clear them all.
5. **Remembers the last calculation.** The last inputs and results are saved on the device and shown again the next time the app is opened.

<p align="center">
  <img src="design/app-screenshot.png" width="300" alt="Water Prep main screen showing tank inputs, calculated doses and scheduled reminders">
</p>

Everything works offline. No account, no internet access and no data leaves the phone.

## The maths

```
litres  = width * length * height / 1000          (true volume, cm)
gallons = litres / 3.785411784                    (US gallons)

Enhancer Day 1 = litres / 40 * 25 ml
Enhancer Day 2 = litres / 40 * 10 ml
Enhancer Day 3 = litres / 40 * 10 ml
Conditioner    = litres / 40 * 5 ml
```

These follow the chemical instructions (per 40 litres of water). Example: 90 x 45 x 37 cm gives 149.85 L, 39.59 gal, Enhancer 93.66 / 37.46 / 37.46 ml and Conditioner 18.73 ml.

All the constants live in `app/src/main/java/com/example/water_prep/domain/Formulas.kt`.

## Tech

- Kotlin and Jetpack Compose (Material 3)
- MVVM with Hilt for dependency injection (see below)
- WorkManager for the scheduled reminders
- SharedPreferences for the saved calculation and reminder list
- Min Android version: 12 (API 31)

## Architecture

MVVM with a repository layer:

```
ui/main     MainScreen (stateless Compose) + MainViewModel + MainUiState
domain      pure Kotlin: models, WaterPrepCalculator, repository interfaces
data        repository implementations, SharedPreferences storage, WorkManager worker, notifications
di          Hilt modules
```

The ViewModel exposes a single immutable `StateFlow<MainUiState>`, depends only on the domain repository interfaces and has no Android `Context`, so it is unit tested with fake repositories.

## Build and run

Open the project in Android Studio and run the `app` configuration, or from the command line:

```
./gradlew testDebugUnitTest   # run unit tests
./gradlew assembleDebug       # build a debug APK
```

Notification permission is requested the first time reminders are scheduled (Android 13+).

## Project notes

- The feature plan is in [`SPEC.md`](SPEC.md).
- The visual design is intentionally plain for now; functionality came first.
