# LORD CALCULATOR — Engineering Audit Report

## Verification environment (honest status)

- Available: Java runtime only.
- Not available: `kotlinc`, `javac`, Gradle, Android SDK, network access.
- **Consequence: the project has NOT been compiled and the unit tests have NOT been executed.** No build or test success is claimed.
- Checks actually performed:
  - Static delimiter balance (`{}`, `()`, `[]`) across all Kotlin and Kotlin DSL files after stripping strings and comments: 0 files unbalanced.
  - XML well-formedness of all 9 resource and manifest XML files.
  - Grep for stale references after refactoring (`reuse`, `onReuse`, removed dependency): none.
  - Manual review of every changed file against the Compose, Room, DataStore and lifecycle APIs used.

## Bugs found and fixed

| # | Area | Defect | Fix |
|---|------|--------|-----|
| 1 | Engine | `200 + 10%` evaluated to `200.1`; percentage was only `x/100`. | Parser treats a bare `<number>%` operand of `+`/`-` relative to the left side: `A ± B% = A ± A×B/100`. `×`/`÷` already matched the required results. |
| 2 | Memory | Memory lived only in ViewModel state and was lost on process death, contrary to the requirement. | New `MemoryRepository` backed by DataStore; ViewModel observes it; M+/M− use atomic `edit` transactions; MC removes the key. |
| 3 | History | Tapping an entry restored the numeric result, not the expression. | Entry tap now restores `expression` into the editor; `reuse(value)` replaced by `restoreExpression(expression)`. |
| 4 | Dependencies | `kotlinx-coroutines-test` declared but unused. | Removed. |
| 5 | Docs | README claimed memory was cleared on process kill; percent behaviour undocumented. | README updated. |

## Findings reviewed and left as-is (verified by reading, not by running)

- History persistence and limit: Room `insert` followed by `trim` keeps the newest 500 rows. DAO operations are `suspend`, so Room runs them off the main thread.
- Clear-all and per-entry delete are implemented through the DAO and confirmed by dialog.
- Settings use DataStore with validated enum parsing and clamped precision (6–15), so corrupt values fall back to defaults.
- Manifest: only `MAIN`/`LAUNCHER` activity; no `<uses-permission>` entries; `allowBackup="false"`. No network libraries are declared.
- Dependencies are limited to Compose BOM, Material 3, Activity, Lifecycle, Navigation, DataStore, Room and coroutines.

## Remaining known limitations

1. **Not compiled or tested in this environment.** The first action on the developer machine must be a Gradle sync, `testDebugUnitTest` and `assembleDebug`. Compile errors, if any, are most likely in Compose API signatures that changed between minor versions.
2. Percent rule is literal-only: `200 + (10)%` or `200 + 2×10%` use plain `x/100` semantics, not the relative rule.
3. ViewModel and repository behaviour (memory persistence across restart, history restore, settings writes) has no automated test. It needs Robolectric or an instrumented test on a device.
4. Compose UI has no automated tests (no screenshot or navigation tests).
5. Layout is designed for tablet and phone sizes but has not been checked on the Acer Iconia iM11 hardware or in every orientation.
6. Release build is unsigned; signing is the developer's step.
7. Memory uses floating-point arithmetic, so repeated M+ of non-representable decimals may accumulate tiny rounding differences.
