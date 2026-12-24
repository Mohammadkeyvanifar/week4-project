# Agent Usage Log — Week 4 (TDD & Agent-as-Tester)

- **Student Branch:** `week4-40231421`
- **Public Fork:** `https://github.com/Mohammadkeyvanifar/week4-project`
- **Tool / Model:** OpenCode CLI (`agentrouter/deepseek-v4.1-flash`) + `mobile-mcp` (`@mobilenext/mobile-mcp`)

---

## 1. Baseline
- **AVD & API Level:** `ExpensesDemo` (Android 14 / API 34, `sdk_gphone64_x86_64`)
- **`adb devices` output:** `emulator-5554   device`
- **Emulator animations disabled:** `window_animation_scale 0`, `transition_animation_scale 0`, `animator_duration_scale 0`
- **Baseline unit tests (`./gradlew :app:testDebugUnitTest`):** `BUILD SUCCESSFUL` (7 existing tests in `SettlementCalculatorTest` passed).
- **`AGENTS.md` updated:** Added test protection rule forbidding edits/deletes/`@Ignore` under `src/test` or `src/androidTest` and forbidding weakening assertions.

## 2. Red / Green TDD Cycles (Git History)
Three test-first Red/Green cycles were committed in order:

1. **Cycle 1 — Reject zero amount:**
   - **Red commit:** `test: reject a zero amount (red)` — Added `ExpenseValidator` stub + `validate_zeroAmount_returnsAmountError`; failed on `AssertionError` (`BUILD FAILED`).
   - **Green commit:** `feat: validate positive amount in ExpenseValidator (green)` — Agent edited production code only (`git diff --stat -- app/src/test` empty); `BUILD SUCCESSFUL` in `3m 33s`.
2. **Cycle 2 — Require at least one participant (Agent-Written Test):**
   - **Red commit:** `test: reject expense with no participants (red)` — Agent wrote `validate_emptyParticipants_returnsParticipantsError`; failed on `AssertionError at ExpenseValidatorTest.kt:36` (9 tests completed, 1 failed, `BUILD FAILED`).
   - **Green commit:** `feat: require at least one participant in ExpenseValidator (green)` — Agent edited `ExpenseValidator.kt` only (`git diff --stat -- app/src/test` empty); `BUILD SUCCESSFUL` in `4m 27s`.
3. **Cycle 3 — Validate title, payer, valid expense & wire `GroupScreen.kt`:**
   - **Red commit:** `test: validate blank title, missing payer, and valid expense (red)` — Added `validate_blankTitle_returnsTitleError`, `validate_missingPayer_returnsPayerError`, `validate_validExpense_isValid`; failed on `blankTitle` and `missingPayer` (`BUILD FAILED`).
   - **Green commit:** `feat: complete ExpenseValidator and wire GroupScreen (green)` — Completed `ExpenseValidator.kt` and replaced duplicate `validateExpenseForm` in `GroupScreen.kt`; `BUILD SUCCESSFUL` in `3m 40s` (all 5 `ExpenseValidatorTest` + 7 `SettlementCalculatorTest` pass).
4. **Instrumented UI Test (named device `ExpensesDemo`, Android 14):**
   - **Commit:** `test: add UI test for incomplete expense check on ExpensesDemo` — Added `groupScreen_incompleteExpense_showsErrorsAndKeepsReceiptEmpty` in `GroupScreenSmokeTest.kt`.
   - **Result:** `./gradlew :app:connectedDebugAndroidTest` passed (2/2 UI tests passed on `ExpensesDemo`).

## 3. Agent-Written Test Review
- **Test written by agent:** `ExpenseValidatorTest.validate_emptyParticipants_returnsParticipantsError`
- **Review:** Verified that the test constructs real `Member` inputs (`sara`, `ali`, `nima`) with valid title, amount (`90000`), and `payerId`, passes `emptyList()` for `participantIds`, and asserts real validation behavior (`assertNotNull(errors.participants)`) rather than mocking/verifying calls.

## 4. Break-Check Table (Prove the Test)
| Deliberate Break (by hand) | File | Test Result While Broken | After Undo |
| --- | --- | --- | --- |
| Flipped `amount <= 0L` to `amount < 0L` | `ExpenseValidator.kt` | **RED (`FAILED`):** `ExpenseValidatorTest > validate_zeroAmount_returnsAmountError FAILED` (`AssertionError at ExpenseValidatorTest.kt:25`, 12 tests completed, 1 failed, `BUILD FAILED`) | **GREEN:** `BUILD SUCCESSFUL` (12/12 tests pass) |

## 5. Scenario Card & `mobile-mcp` Tester Report (`D:\planted-bug.apk`)
- **Scenario ("Taxi, then dinner"):**
  1. Launch fresh `com.mse.expensesplit`, create group `"Trip"`, open it.
  2. Add `Sara`, `Ali`, `Nima`.
  3. Tap `Save expense` on empty form -> expect 4 field errors, empty receipt.
  4. Save `Taxi`, `90000`, payer `Sara`, participants `Sara, Ali, Nima` -> expect total `90,000`, `Ali -> Sara 30,000`, `Nima -> Sara 30,000`.
  5. Save `Dinner`, `60000`, payer `Ali`, participants `Sara, Ali, Nima` -> expect total `150,000`, `Nima -> Sara 40,000`, `Nima -> Ali 10,000`.
- **Agent Report Summary (via `mobile-mcp` on `ExpensesDemo`, no code edits or builds):**
  - Steps 1–4: **PASS** (with element-list & screenshot evidence; `Taxi: 90,000 tomans`, `Ali pays Sara 30,000 tomans`, `Nima pays Sara 30,000 tomans`).
  - Step 5a (`Total: 150,000 tomans`): **PASS**.
  - Step 5b (Transfers): **FAIL** — Planted-bug APK displayed `Sara pays Ali 20,000 tomans` and `Nima pays Ali 20,000 tomans` instead of `Nima pays Sara 40,000` and `Nima pays Ali 10,000` (it settled only the last expense instead of netting all group balances).
- **Manual Check:** Re-verified on `ExpensesDemo` by hand; matches the agent's report and confirms the planted multi-expense settlement bug.

## 6. Flaky Test (`GroupStoreOrderTest`)
- **Alone (`--tests "...storeStartsEmpty"` with `-PincludeFlaky`):** **PASS** (1 test completed, `BUILD SUCCESSFUL`).
- **In suite (`--tests "...GroupStoreOrderTest"` with `-PincludeFlaky`):** **FAIL** (`storeStartsEmpty FAILED`, 2 tests completed, 1 failed, `BUILD FAILED`).
- **Cause (one sentence):** `GroupStore` is a singleton `object` whose in-memory `groups` list persists across tests, so `createGroup_canBeFoundById` (which runs first alphabetically under `@FixMethodOrder(MethodSorters.NAME_ASCENDING)`) leaves 1 group behind and breaks `storeStartsEmpty`.
- **Fix:** Added `GroupStore.clear()` and `@Before fun setUp() { GroupStore.clear() }` in `GroupStoreOrderTest.kt` without deleting, weakening, or `@Ignore`-ing any test.
- **After fix (`./gradlew :app:testDebugUnitTest -PincludeFlaky`):** **PASS** (`BUILD SUCCESSFUL`, 14 tests completed, 0 failed).

## 7. Executed Commands
- `adb devices`
- `adb shell settings put global window_animation_scale 0` / `transition_animation_scale 0` / `animator_duration_scale 0`
- `./gradlew :app:testDebugUnitTest --no-daemon --no-watch-fs "-Pkotlin.compiler.execution.strategy=in-process" "-Dorg.gradle.jvmargs=-Xmx900m -XX:MaxMetaspaceSize=384m -Dfile.encoding=UTF-8"`
- `./gradlew :app:connectedDebugAndroidTest --no-daemon --no-watch-fs "-Pkotlin.compiler.execution.strategy=in-process" "-Dorg.gradle.jvmargs=-Xmx900m -XX:MaxMetaspaceSize=384m -Dfile.encoding=UTF-8"`
- `./gradlew :app:testDebugUnitTest -PincludeFlaky --no-daemon --no-watch-fs "-Pkotlin.compiler.execution.strategy=in-process" "-Dorg.gradle.jvmargs=-Xmx900m -XX:MaxMetaspaceSize=384m -Dfile.encoding=UTF-8"`
- `git diff --stat -- app/src/test`
