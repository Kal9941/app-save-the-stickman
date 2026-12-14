# R3-01 Offline Practice Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** From the "Sem conexão" screen the player plays hangman locally from a bundled word pack, with no points, no ranking and no server call, and is offered scored play again when the internet returns.

**Architecture:** A pure `PracticeEngine` in `shared/practice` reproduces the db's game rules and emits the same `GameState` (`kind = practice`); `PracticeSource : GameSource` plugs it into the existing `GameController` (new offline start), so the Game screen, keyboard and hangman are reused. A `PracticeDeck` picks unplayed words and keeps the played list in the existing `SettingsStore`. Android adds the Offline-screen entry, practice texts on Game, a practice Result and a connectivity watcher.

**Tech Stack:** Kotlin Multiplatform `shared` (kotlinx.serialization, coroutines, kotlin.test), Jetpack Compose `androidApp`, Navigation Compose typed routes, Android `ConnectivityManager`.

**Spec:** `docs/superpowers/specs/2026-12-14-r3-offline-practice-design.md` (mockups: artboards 25–28, page "R3 · treino offline").

## Global Constraints
- D-24: **no online word ever ships in the APK**; the practice pack is disjoint from `bd-jogo-forca/supabase/words/r1-words.json` (checked by script before every pack copy).
- D-07: 5 errors (`game_rules.max_errors` when cached, else 5). D-13: keyboard A–Z only. Accent folding table (db `translate`): `ÁÀÂÃÄÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÇÑ` → `AAAAAEEEEIIIIOOOOOUUUUCN`; space and hyphen always shown; `_` per hidden letter.
- Hints: up to 3 per word, in pack order, free (`hintCost = 0`), no confirm dialog.
- Practice makes **no network call** (no session, profile, config fetch or RPC).
- `[R-SELECTOR]`: every new tag in `PROJECT_CONTEXT.md` §10 in the same change (`SelectorInventoryTest`). `[R-UISTD]`: standard components, colors from `ui/theme`. `[R-VERSION]`: **0.4.0.1** (versionCode 5) + `CHANGELOG.md`. `[R-COUNT]`: static `@Test` count in `PROJECT_CONTEXT.md` §1, `ROADMAP.md` §1, README.
- `[R-COMMITOK]`/`[R-PUSH]`: on `master`, **no commit per task**; one commit at the end, only with the operator's approval, by path. `[R-SUITEHANDOFF]`: `T-NNN` + APK with impact analysis when green.
- UI copy (pt-BR, from the mockups): "Treinar sem internet" · "No treino as palavras não valem pontos nem entram no ranking." · "Treino" · "Treino · sem pontos" · "Dica grátis" · "Erros" "N de 5" · "Dicas usadas" · "Treino não vale pontos. Com internet, a próxima vale." · "Próxima palavra" · "Sair do treino" · "A internet voltou" · "Agora as palavras valem pontos de novo." · "Jogar valendo pontos" · "Continuar treinando" · loss title as online ("Não foi dessa vez").

## Review Focus
1. Accented and multi-word answers (`MARACUJÁ`, `PÃO DE MEL`, `GUARDA-CHUVA`): a base letter reveals every accented variant; space/hyphen never count as hidden letters; win only when every letter is revealed.
2. App killed mid-word: the word is lost (operator) but already counts as played (marked at start), so it does not come back first; the played list survives restarts and resets on a new pack `version` or when exhausted.
3. Back navigation: system back or the header arrow on a practice word and on the practice Result returns to the Offline screen, never to Home or a scored Result; "Jogar valendo pontos" leaves no practice entry underneath.
4. Internet returning mid-word changes nothing on the Game screen; the Result shows "A internet voltou" only when online at that moment.
5. Free hints: one tap reveals the next hint with no dialog; a double tap reveals one hint (the pending guard), and no hint after the third.

---

### Task 1: Practice engine

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/practice/PracticeEngine.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/GameModels.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/practice/PracticeEngineTest.kt`

**Interfaces:**
- Produces: `GameKind.Practice` (`@SerialName("practice")`), `val GameState.isPractice: Boolean`; `@Serializable data class PracticeWord(val category: String, val word: String, val difficulty: Difficulty, val hints: List<String>)`; `fun foldLetter(ch: Char): Char`; `data class PracticeGame(val id: Long, val word: PracticeWord, val guessed: List<GuessedLetter> = emptyList(), val hintsShown: Int = 0, val maxErrors: Int = 5)` with `fun guess(letter: Char): PracticeGame`, `fun hint(): PracticeGame`, `val status: GameStatus`, `fun toState(): GameState`.

- [ ] **Step 1: Write the failing tests** — `PracticeEngineTest`:
  - `masksLettersAndKeepsSpaceAndHyphen`: `PÃO DE MEL` → masked `___ __ ___`; `GUARDA-CHUVA` → `______-_____`.
  - `baseLetterRevealsAccentedVariants`: `MARACUJÁ`, guess `A` → masked `_A_A___Á`, hit true.
  - `missCountsAnErrorAndLosesAtMax`: 5 misses → `status == Lost`, `errorsLeft == 0`, `toState().word == "MARACUJÁ"`.
  - `winsWhenEveryLetterRevealed`: guessing all base letters of `PÃO DE MEL` → `Won`, `word` set; `breakdown` and `profile` null.
  - `repeatedOrNonLetterGuessChangesNothing`: same letter twice or `'1'` → state unchanged.
  - `hintsInOrderFreeUpToThree`: three `hint()` → `hintsShown` = the 3 hints in order, `hintsAvailable` 0, `hintCost` 0; a 4th changes nothing; `errorsLeft` unchanged.
  - `stateIsPracticeKind`: `toState().kind == GameKind.Practice`, `isPractice`, `maxErrors == 5`, `category`/`difficulty` from the word.
  - `noMoveAfterFinished`: guess/hint on a won or lost game return it unchanged.
- [ ] **Step 2: Run** `./gradlew.bat :shared:testAndroidHostTest --tests "*PracticeEngineTest*"` — Expected: FAIL (unresolved `PracticeGame`).
- [ ] **Step 3: Implement** the types above. `foldLetter` uses the Global Constraints table; a letter is hidden while `foldLetter(ch)` is not among the guessed letters; space and `-` always shown.
- [ ] **Step 4: Run** the same command — Expected: PASS (8 tests).

### Task 2: Deck and played list

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/practice/PracticeDeck.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/settings/ThemeSettings.kt` (`SettingsStore`), `androidApp/src/main/kotlin/com/kal9941/forca/auth/PrefsSettingsStore.kt`, `shared/src/commonTest/kotlin/com/kal9941/forca/shared/settings/ThemeSettingsTest.kt` (its `MemoryStore`)
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/practice/PracticeDeckTest.kt`

**Interfaces:**
- Consumes: `PracticeWord` (Task 1).
- Produces: `SettingsStore.getString(key: String, default: String?): String?` and `putString(key: String, value: String)`; `@Serializable data class PracticePack(val version: Int, val words: List<PracticeWord>)`; `fun parsePracticePack(json: String): PracticePack` (`ConfigJson`); `class PracticeDeck(pack: PracticePack, store: SettingsStore, random: Random = Random.Default)` with `fun next(): PracticeWord` (marks it played immediately); key `PRACTICE_PLAYED_KEY = "practice_played"`, value `"<version>:<i>,<i>,…"`.

- [ ] **Step 1: Write the failing tests** — `PracticeDeckTest` (fixture pack of 4 words, seeded `Random`):
  - `noRepeatUntilExhausted`: 4 `next()` return 4 distinct words.
  - `startsOverWhenExhausted`: the 5th `next()` succeeds and the played list then holds 1 index.
  - `playedListSurvivesANewDeck`: 2 `next()`, a new `PracticeDeck` on the same store → the next 2 are the other two words.
  - `newPackVersionResetsPlayed`: played under version 1, deck with version 2 → all 4 available again.
  - `corruptStoredValueStartsOver`: stored `"x:?"` → no crash, full pack available.
  - `parsesPackJson`: `parsePracticePack` of a 2-word JSON with `version` 3 → 2 words, hints size 3, `Difficulty.Medium`.
- [ ] **Step 2: Run** `./gradlew.bat :shared:testAndroidHostTest --tests "*PracticeDeckTest*"` — Expected: FAIL (unresolved).
- [ ] **Step 3: Implement** the deck and the two `SettingsStore` methods (Prefs: `getString`/`putString` on the same `forca_settings` file; test `MemoryStore` gains a string map).
- [ ] **Step 4: Run** the same command, then `--tests "*ThemeSettingsTest*"` — Expected: PASS.

### Task 3: Practice source and offline start in the controller

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/practice/PracticeSource.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/GameController.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/practice/PracticeSourceTest.kt`, `shared/src/commonTest/kotlin/com/kal9941/forca/shared/game/GameControllerTest.kt`

**Interfaces:**
- Consumes: `PracticeGame`, `PracticeDeck`.
- Produces: `class PracticeSource(deck: PracticeDeck, maxErrors: () -> Int = { 5 }) : GameSource` (ids from 1 upward, current game kept in memory only); `GameController(sources, games, retryDelayMs = 300, offline: Boolean = false)` — `offline` start calls only `games.start()` (no `withSession`, no `profile()`); `fun requestHint(): Boolean` returns `false` when the hint is free (`hintCost == 0`): the caller confirms at once and no dialog is shown.

- [ ] **Step 1: Write the failing tests**
  - `PracticeSourceTest`: `startGivesFreshPracticeGame` (kind practice, all hidden, ids increase on each start); `guessAndHintAdvanceTheSameGame` (`guess(id,'A')` then `get(id)` equals the returned state); `hintIsFree` (`hintCost` 0, `errorsLeft` unchanged).
  - `GameControllerTest`: `offlineStartNeverTouchesTheSession` (a `Sources` whose `ensureSession`/`profile` throw; `offline = true` → state has the game, `profile` null, no event); `freeHintSkipsTheDialog` (`requestHint()` returns false, then `confirmHint()` shows hint 1, `hintDialog` false throughout the screen's view: `hintDialog && hintCost > 0` never true); `paidHintStillAsks` (online fixture → `requestHint()` true, `hintDialog` true).
- [ ] **Step 2: Run** `./gradlew.bat :shared:testAndroidHostTest --tests "*PracticeSourceTest*" --tests "*GameControllerTest*"` — Expected: FAIL.
- [ ] **Step 3: Implement.** `requestHint` keeps today's guards; for a free hint it sets `hintDialog = true` (so `confirmHint` runs) and returns false.
- [ ] **Step 4: Run** the same command — Expected: PASS, existing controller tests unchanged.

### Task 4: Practice result summary

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/ResultRows.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/game/ResultRowsTest.kt`

**Interfaces:**
- Produces: `ResultSummary.practice: Boolean = false`, `ResultSummary.errors: Int` (= `maxErrors - errorsLeft`), `ResultSummary.maxErrors: Int`.

- [ ] **Step 1: Write the failing tests** — `practiceSummaryHasNoPoints` (a won practice state from `PracticeGame` → `practice` true, `total` 0, `progress` null, `leveledUp` false, `errors` 1, `maxErrors` 5, `hintsUsed` 1); `onlineSummaryIsNotPractice` (existing won fixture → `practice` false).
- [ ] **Step 2: Run** `./gradlew.bat :shared:testAndroidHostTest --tests "*ResultRowsTest*"` — Expected: FAIL.
- [ ] **Step 3: Implement** the fields in `resultSummary`.
- [ ] **Step 4: Run** — Expected: PASS.

### Task 5: Pack asset, container and connectivity

**Files:**
- Create: `androidApp/src/main/assets/practice/words.json`, `scripts/check-practice-pack.sh`, `androidApp/src/main/kotlin/com/kal9941/forca/net/ConnectivityWatcher.kt`
- Modify: `androidApp/src/main/kotlin/com/kal9941/forca/AppContainer.kt`, `androidApp/src/main/AndroidManifest.xml` (only if `ACCESS_NETWORK_STATE` is missing)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/PracticePackAssetTest.kt`

**Interfaces:**
- Produces: `AppContainer.practice: PracticeDeck` (lazy, pack parsed from the asset), `AppContainer.connectivity: ConnectivityWatcher` with `val online: StateFlow<Boolean>` (registered default-network callback, initial value from the active network's `NET_CAPABILITY_VALIDATED`).

- [ ] **Step 1: Write the failing test** — `PracticePackAssetTest` reads `src/main/assets/practice/words.json` from disk: parses with `parsePracticePack`; `version` ≥ 1; every word has 3 non-blank hints, uppercase letters/space/hyphen only; no duplicate words.
- [ ] **Step 2: Run** `./gradlew.bat :androidApp:testDevDebugUnitTest --tests "*PracticePackAssetTest*"` — Expected: FAIL (file missing).
- [ ] **Step 3: Add the pack.** `F-008` done → copy `bd-jogo-forca`'s file. Not yet done → a temporary pack of 9 words I author (3 per difficulty, `version` 1) — ledger the ruling; `F-008` replaces it before the commit if it lands in time, else as its own change. `scripts/check-practice-pack.sh` fails when any pack word is in `../bd-jogo-forca/supabase/words/r1-words.json`; run it.
- [ ] **Step 4: Run** the test and `bash scripts/check-practice-pack.sh` — Expected: PASS / "practice pack disjoint: OK".
- [ ] **Step 5:** wire `practice` and `connectivity` in `AppContainer`; `./gradlew.bat :androidApp:assembleDevDebug` — Expected: BUILD SUCCESSFUL.

### Task 6: Screens

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/PracticeBadge.kt`
- Modify: `ui/screens/offline/OfflineScreen.kt`, `ui/screens/game/GameScreen.kt`, `ui/screens/result/ResultScreen.kt`, `res/values/strings.xml`, `.agents/PROJECT_CONTEXT.md` §10, `.agents/AGENTS.md` §13, `docs/USER_MESSAGES.md`

**Interfaces:**
- Consumes: `GameState.isPractice`, `ResultSummary.practice/errors/maxErrors`.
- Produces: `OfflineScreen(onRetry, retrying, onPractice: () -> Unit)`; `ResultScreen(…, online: Boolean = false, onPlayOnline: () -> Unit = {})` — practice reuses `onNext` ("Próxima palavra") and `onHome` ("Sair do treino"); `PracticeBadge(tag, modifier)` (primary-container pill, colors from the theme).
- Tags: `offline_button_practice` (new); `offline_text_footer` keeps its tag with the practice note as its text (the suite's 7.x step reads it: impact); `game_text_practice_badge`; `result_text_practice_badge`, `result_text_practice_errors`, `result_text_practice_hints`, `result_text_practice_note`, `result_button_practice_next`, `result_button_practice_exit`, `result_card_online`, `result_button_play_online`.

- [ ] **Step 1:** Offline screen: `SecondaryButton` "Treinar sem internet" under "Tentar de novo"; `offline_text_footer` text becomes the practice note (artboard 25).
- [ ] **Step 2:** Game screen: practice header title "Treino", no level text, `PracticeBadge` under the header, hint button label "Dica grátis" when `hintCost == 0`; the hint dialog only when `view.hintDialog && game.hintCost > 0` (artboard 26).
- [ ] **Step 3:** Result screen practice variant: badge, title and word as online; a `StandardCard` with "Erros N de 5", "Dicas usadas N" and the note; no points card, no level footer, no daily parts; `result_card_online` when `online`; buttons per artboards 27/28 ("Jogar valendo pontos" primary when online, else "Próxima palavra" primary).
- [ ] **Step 4:** strings, §10 rows (tag counts in §10.0), §13 row for `PracticeBadge`, USER_MESSAGES rows; `./gradlew.bat :androidApp:testDevDebugUnitTest` — Expected: PASS (`SelectorInventoryTest` green).

### Task 7: Navigation and view model

**Files:**
- Modify: `androidApp/src/main/kotlin/com/kal9941/forca/navigation/ForcaNavHost.kt`, `ui/screens/game/GameViewModel.kt`

**Interfaces:**
- Consumes: Tasks 3, 5, 6.
- Produces: `GameRoute(val daily: Boolean = false, val practice: Boolean = false)`; `GameViewModel(container, daily, practice)` — practice builds `GameController(sources, PracticeSource(container.practice, maxErrors = { cached max or 5 }), offline = true)`; `fun requestHint() { if (!controller.requestHint()) confirmHint() }`.

- [ ] **Step 1:** Offline screen `onPractice` → `GameRoute(practice = true)` pushed on top of `OfflineRoute`.
- [ ] **Step 2:** practice `Finished` → `ResultRoute` with `popUpTo<GameRoute> { inclusive = true }` (never LevelUp); practice Result: `onNext` → `GameRoute(practice = true)` `popUpTo<ResultRoute> { inclusive = true }`; `onHome`/system back → `popBackStack()` to Offline; `onPlayOnline` → `GameRoute()` `popUpTo<OfflineRoute> { inclusive = true }`; `online` from `container.connectivity.online` collected with lifecycle.
- [ ] **Step 3:** Game header back and system back on a practice word → Offline (pop).
- [ ] **Step 4: Run** the full gate `./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug` — Expected: exit 0.

### Task 8: Docs, version and hand-off

**Files:**
- Modify: `version.properties` (0.4.0.1 / 5), `CHANGELOG.md`, `README.md` (counts, Roadmap R3), `.agents/PROJECT_CONTEXT.md` §1, `.agents/ROADMAP.md` (§1, §2 R3-01 `[x]`, §3/§8 R3-01 out), `.agents/LOGS.md` §2

- [ ] **Step 1:** counts by `grep -rc '@Test'`, docs as listed; `bash scripts/check-version.sh` — Expected: OK 0.3.1.1 (4) → 0.4.0.1 (5); `node .agents/lint-agents.js` — Expected: OK.
- [ ] **Step 2:** final review (fresh reviewer) per the executing skill; fixes RED→GREEN; gate green.
- [ ] **Step 3:** `[R-SUITECHECK]`, install on the operator's phone; check practice with Wi-Fi and data off **only after asking the operator** (it cuts the phone's connection), then restore; open `T-NNN` with impact analysis and publish the APK.
- [ ] **Step 4:** ask the operator to approve the commit (by path) and push.
