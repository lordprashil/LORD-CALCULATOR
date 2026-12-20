# LORD CALCULATOR

Native Android calculator built with Kotlin and Jetpack Compose. Launcher name: **Calculator**. In-app branding: **LORD CALCULATOR** with the Σ mark.

Target: Android 15 (API 35). Minimum API 26. Phone and tablet, portrait and landscape.

## Features

- Expression editing with cursor movement, operator precedence, implicit multiplication and auto-closing parentheses.
- Live preview and error messages (division by zero, domain errors, overflow, syntax).
- Conventional percentages: `200 + 10% = 220`, `200 - 10% = 180`, `200 × 10% = 20`, `200 ÷ 10% = 2000`, `50% = 0.5`.
- Scientific panel: sin/cos/tan, inverse trig, hyperbolic, ln, log, √, `root(n,x)`, powers, factorial, abs, π, e, 10^x, x⁻¹.
- DEG / RAD mode for forward and inverse trig.
- Memory: MC, MR, M+, M−. Memory is stored in DataStore and survives restarts and process death.
- Copy result to clipboard.
- History (Room): stores expression and result. Tap an entry to restore its expression into the editor. Delete single entries or clear all. Capped at 500 entries. Can be disabled.
- Settings: theme (Dark default, Light, System), angle unit, scientific panel default, significant digits (6–15), scientific notation, thousands separators, haptics, button sound, history on/off, About.
- Fully offline: no network permission, no analytics, no ads, no accounts, no background services.

## Project layout

```
app/src/main/java/calculator/
├── calculator/  CalculatorEngine.kt  parser, evaluator, percent rules, formatter (no UI)
├── domain/      Models.kt            settings model, key actions
├── data/        SettingsRepository   DataStore preferences
│                MemoryRepository     DataStore memory register
│                HistoryDatabase.kt   Room entity, DAO, database
│                HistoryRepository.kt
├── theme/       Theme.kt             dark/light palettes, Material 3 scheme, status bar
├── ui/          CalculatorScreen, Keypad, HistoryScreen, SettingsScreen, SigmaLogo,
│                Common, CalculatorViewModel, HistoryViewModel, SettingsViewModel
├── navigation/  AppNavigation.kt
└── MainActivity.kt
app/src/test/java/calculator/calculator/CalculatorEngineTest.kt   JUnit 4 engine tests
```

## Build instructions

1. Install Android Studio (Ladybug / 2024.2 or newer) with the Android 15 (API 35) SDK.
2. Unzip and open the `LordCalculator` folder.
3. Let Gradle sync. If the Gradle wrapper jar is missing, run `gradle wrapper --gradle-version 8.9` once in the project folder.
4. Unit tests: `./gradlew :app:testDebugUnitTest`.
5. Debug APK: `./gradlew :app:assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
6. Release APK: `./gradlew :app:assembleRelease` (unsigned unless you add a signing config).
7. Install on the tablet: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

To make it the default calculator, set it in the tablet's Default apps settings.

## Notes

- Root: tap `ⁿ√`, then type index, comma and radicand, e.g. `root(3,27)`.
- Scientific notation uses `E`, e.g. `1.5E15`.
- Percent rule: `A ± B%` is applied relative to A only when the operand is a bare number followed by `%`. `200 + 2×10%` is treated as `200 + 0.2`.
- Memory clears only when MC is pressed.
