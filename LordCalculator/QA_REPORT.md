# LORD CALCULATOR — Final QA Round: Change Log

## Environment (honest status)
- Available: Java runtime. Not available: kotlinc, javac, Gradle, Android SDK, network.
- **Not compiled. Unit tests not executed. No build success claimed.**
- Checks performed: delimiter balance on all Kotlin/Gradle sources; XML well-formedness; manual review against Compose, Room, DataStore and lifecycle APIs.

## Bugs found and fixed in this round
1. **Chained negative result lost its sign binding.** After `-5 =`, typing `^2` produced `-25`. Now the stored value is wrapped in parentheses when chaining: `(-5.0)^2 = 25`.
2. **`tan` at undefined points returned huge numbers** (`tan(90)` ≈ 1.6×10¹⁶). It now returns an undefined-value error when `|cos|` is effectively zero, in DEG and RAD.
3. **Precision slider wrote to DataStore on every drag frame.** It now keeps local state while dragging and writes once on release.
4. **Keys were unlabelled for screen readers** (glyphs such as ⌫, √, x⁻¹ read poorly). Every key now has a spoken description via `spokenName`.

## Verified by reading (no change needed)
- Percentage rules: 200+10%=220, 200−10%=180, 200×10%=20, 200÷10%=2000, 50%=0.5 remain as before.
- Equals then operator chains from the result; equals then digit starts a new expression.
- Error state clears on the next key press; backspace and clear reset error state.
- Memory operations serialise through DataStore transactions.
- Navigation keeps the ViewModel at activity scope, so calculator state survives navigation and rotation.

## Modified files
- `app/src/main/java/calculator/calculator/CalculatorEngine.kt` — tan domain check
- `app/src/main/java/calculator/ui/CalculatorViewModel.kt` — negative result chaining
- `app/src/main/java/calculator/ui/SettingsScreen.kt` — precision slider local state
- `app/src/main/java/calculator/ui/Keypad.kt` — key descriptions and semantics
- `app/src/test/java/calculator/calculator/CalculatorEngineTest.kt` — 30 regression tests added

## Tests
- Added tests cover: unary minus vs power, parenthesised negative bases, negative exponents, scientific input with negative exponent, double factorial, implicit multiplication with spaces and parentheses, tan/atanh/ln/log domain errors, inverse trig boundaries, percentages with negative and fractional operands, and formatter threshold and sign behaviour.
- **Executed: none.** They must be run with `./gradlew :app:testDebugUnitTest`.

## Known remaining limitations
1. Not compiled or run. First step on a developer machine: Gradle sync, unit tests, debug build.
2. Settings screen can flash the default dark theme for a moment at launch before the saved theme loads, because DataStore is read asynchronously.
3. Font scaling: key labels shrink to fit height but use `maxLines = 1`; very large system font sizes may still clip on the smallest keys. Not tested on device.
4. No hardware keyboard mapping; the calculator is touch-only.
5. ViewModel, repository and Compose behaviour (memory across restart, history restore, settings) has no automated tests yet; these need Robolectric or instrumented tests.
6. Percent literal rule applies only to a bare number followed by %. `200 + (10)%` and `200 + 2×10%` use plain x/100.

## Round 3 — CI failure fix
- **Failing test:** `CalculatorEngineTest > formatRespectsPrecision` (expected `0.33333`).
- **Root cause:** `ResultFormatter.format` clamped `significantDigits` to 6..15. That is a settings-UI policy, already enforced in `SettingsRepository`, but the formatter applied it too. Requesting 5 digits produced 6 (`0.333333`).
- **Fix:** the formatter now honours 1..15 (`CalculatorEngine.kt`). The user-facing range is still 6..15 in `SettingsRepository`.
- **Tests added:** 6 precision tests (5, 1, 2, 15 digits, out-of-range clamp, small values). Expected values were cross-checked with an independent exact-decimal computation outside Kotlin. The Kotlin tests themselves have **not** been executed in this environment.
- **Files changed:** `CalculatorEngine.kt`, `CalculatorEngineTest.kt`, `QA_REPORT.md`.
