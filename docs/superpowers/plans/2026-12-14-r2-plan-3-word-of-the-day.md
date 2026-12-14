# R2 Plan 3 — Word of the Day Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A signed-in player sees the word-of-the-day card on Home, plays the daily word (×2 points) on the existing Game screen, gets a daily Result with their position, and enters the daily ranking.

**Architecture:** `shared` gets `GameState.kind`, the daily multiplier in `Breakdown`, `JF011`/`JF015` in `GameError`, and a `daily` package (`DailyRepository` over `start_daily`/`daily_status`, `DailyCardState` mapping, `DailyGameSource` that plugs `start_daily` into the unchanged `GameController`). `HomeLoader.Ready` carries the card state. `androidApp` reuses `GameRoute`/`ResultRoute` (`GameRoute(daily)`), draws the card on Home, the ×2 badge on Game and the daily rows on Result.

**Tech Stack:** Kotlin Multiplatform `shared` + Compose `androidApp`, supabase-kt 3.9 (Postgrest RPC), Ktor `MockEngine`, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-13-r2-accounts-rankings-design.md` (§5 artboards 14/15/16, §6.4 b, §6.5, §10, §14 addendum) · db contract `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8 (`start_daily`, `daily_status`, `JF011`, `JF015`; `F-006`, `B-006`) · migrations `bd-jogo-forca/supabase/migrations/20261213233540_r2_daily.sql`, `20261213234454_r2_daily_unavailable.sql`.

## Global Constraints

- `start_daily()` (non-anonymous) → `GameState` + `kind: "daily"` + `resumed`; resumes the open daily game, returns the finished one, or creates it · `JF001`, `JF008`, `JF015`.
- `daily_status()` (non-anonymous) → `{state: available|unavailable|in_progress|done, gameId, errorsLeft, won, points, position, word}`; `word`/`won`/`points`/`position` only when `done`; `position` null without a nickname or when lost.
- Daily `breakdown` carries `dailyMultiplier` (from `game_rules`, ×2 today); `total` is already multiplied — the client never multiplies (D-16, `[R-SEC]`).
- `guess_letter`/`use_hint` on a past day's open daily game → `JF011`: notice "A palavra do dia acabou. Amanhã tem outra." and back to Home.
- Normal and daily games are independent: "Jogar" never opens the daily game, the card never opens the normal one.
- Guest: card locked; tap → existing `LoginDialog`. `daily_status` is never called for a guest (`JF015`).
- Card re-read on every Home resume (back from another screen **and** app back to foreground), so 00:00 BRT shows without a restart.
- Daily result: no "Próxima palavra"; primary "Ver ranking" (`RankingRoute("daily")`), secondary "Voltar ao início"; Signed without nickname → nickname dialog on arrival; level-up goes through Level up first.
- Tags `<screen>_<type>_<name>` (spec §10): `home_card_daily`, `home_button_daily`, `home_text_daily_state`, `game_text_daily_badge`, `result_text_daily_badge`, `result_text_daily_multiplier`, `result_text_daily_position`; inventory `PROJECT_CONTEXT.md` §10 in the same change (`[R-SELECTOR]`). Standard components only (`[R-UISTD]`); every user text in `strings.xml` + `docs/USER_MESSAGES.md`.
- Log: `ForcaLog.event("daily", "<state>")` on each card read; never the word.
- Version **0.3.0.1**, `versionCode` 3, `CHANGELOG.md` entry (`[R-VERSION]`). Flow exception 2026-12-14: install on the operator's phone and verify there; commit only with the operator's approval (`[R-COMMITOK]`).

## Review Focus

1. `daily_status` fails (offline/500) while the profile loaded → Home stays Ready, card shows a retry, never the Offline screen.
2. Daily game finished the same day, then the card tapped again → `start_daily` returns the finished state → straight to Result (no Game screen with a dead keyboard).
3. Lost daily game → Result lose variant with badge and "Você não pontuou hoje"; no nickname dialog (nothing to rank).
4. Offline during a daily game → Offline screen → "Tentar de novo" resumes the **daily** game, not a normal one.
5. Account change (sign-out in Settings) → Home shows the locked card at once; no stale `done` card from the previous account.

---

### Task 1: Daily fields in the game models

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/GameModels.kt`, `.../game/GameError.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/game/GameParsingTest.kt`, `.../game/GameFixtures.kt`

**Interfaces:**
- Produces: `enum class GameKind { @SerialName("normal") Normal, @SerialName("daily") Daily }`; `GameState.kind: GameKind = GameKind.Normal`; `GameState.isDaily: Boolean`; `Breakdown.dailyMultiplier: Int? = null`; `GameError.DailyExpired` (`JF011`), `GameError.LoginRequired` (`JF015`).

- [ ] **Step 1: Failing tests** — `dailyStateParsesKindAndMultiplier` (fixture copied from `private.game_state` with `"kind":"daily"`, finished, `breakdown {base 20, errorBonus 6, hintPenalty 0, dailyMultiplier 2, total 52}` → `kind == Daily`, `breakdown.dailyMultiplier == 2`, `total == 52`); `normalStateDefaultsToNormalKind` (R1 fixture without `kind` → `Normal`, `dailyMultiplier == null`); `jf011AndJf015MapByCode` (`AppError.Contract("JF011").gameError() == DailyExpired`, `"JF015"` → `LoginRequired`, `"JF001"` still `NotAuthenticated`).
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests '*GameParsingTest*'` → FAIL (unresolved `GameKind`).
- [ ] **Step 3:** Add the fields above. `GameError` mapping: replace the index-based map with an explicit `code → error` map (`JF001`..`JF008` as today, plus `JF011`, `JF015`).
- [ ] **Step 4:** Same command → PASS; whole `:shared:allTests` green.

### Task 2: `DailyRepository` and the card state

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/daily/Daily.kt` (models + mapping), `.../daily/DailyRepository.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/daily/DailyRepositoryTest.kt`, `.../daily/DailyCardTest.kt`

**Interfaces:**
- Consumes: `GameState` (Task 1), `timed`, `ConfigJson`.
- Produces:
  - `@Serializable data class DailyStatus(val state: String, val gameId: Long? = null, val errorsLeft: Int? = null, val won: Boolean? = null, val points: Int? = null, val position: Int? = null, val word: String? = null)`
  - `interface DailySource { suspend fun start(): GameState; suspend fun status(): DailyStatus }`; `class DailyRepository(client: SupabaseClient) : DailySource` (RPCs `start_daily`, `daily_status`, empty params, `timed("rpc", name)`).
  - `sealed interface DailyCardState { Locked; Available; Unavailable; data class InProgress(val errorsLeft: Int); data class Done(val won: Boolean, val word: String, val points: Int, val position: Int?); Failed }`
  - `fun DailyStatus.toCard(): DailyCardState` (unknown `state` → `Unavailable`).

- [ ] **Step 1: Failing tests** — `DailyRepositoryTest` (MockEngine, pattern of `RankingRepositoryTest`): `startCallsStartDaily` (POST `/rpc/start_daily`, body `{}`, returns `kind == Daily`); `statusParsesDone` (`{"state":"done","gameId":7,"errorsLeft":4,"won":true,"points":52,"position":3,"word":"LIMÃO"}`); `guestGetsJf015` (400 `{"code":"JF015"}` → throws `AppError.Contract("JF015")`). `DailyCardTest`: each of `available`, `unavailable`, `in_progress` (errorsLeft 3), `done` won with position, `done` lost (position null, points 0), unknown `"later"` → `Unavailable`.
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests '*Daily*'` → FAIL.
- [ ] **Step 3:** Implement as in Interfaces.
- [ ] **Step 4:** Same command → PASS.

### Task 3: Daily game through the unchanged controller

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/GameController.kt` (new event only), create `.../daily/DailyGameSource.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/game/GameControllerTest.kt`

**Interfaces:**
- Consumes: `GameSource`, `DailySource` (Task 2), `GameError.DailyExpired`/`LoginRequired` (Task 1).
- Produces: `class DailyGameSource(games: GameSource, daily: DailySource) : GameSource by games { override suspend fun start() = daily.start() }`; `GameEvent.DailyExpired` (data object); `GameEvent.LoginRequired` (data object).

- [ ] **Step 1: Failing tests** — `dailyStartUsesStartDaily` (controller over `DailyGameSource` with fakes → the daily fake's `start` called, `games.start` not called); `guessOnExpiredDailyEmitsDailyExpired` (guess throws `Contract("JF011")` → event `DailyExpired`, no `get_game` recovery, no retry); `hintOnExpiredDailyEmitsDailyExpired`; `startAsGuestEmitsLoginRequired` (start throws `Contract("JF015")` → `LoginRequired`); `finishedDailyOnStartEmitsFinished` (start returns a finished daily state → `Finished(game)` right after the state is set — Review Focus 2).
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests '*GameControllerTest*'` → FAIL.
- [ ] **Step 3:** In `act`, before the existing `when`: `DailyExpired` → emit and return null. In `start()`: `LoginRequired` → emit `LoginRequired`; a started game already `finished` → emit `Finished(game)` (R1's `start_or_resume_game` never returns a finished game, so R1 behavior is unchanged).
- [ ] **Step 4:** Same command → PASS; `:shared:allTests` green.

### Task 4: Card state in Home

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/home/HomeLoader.kt`, `.../home/AppSources.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/home/HomeLoaderTest.kt`

**Interfaces:**
- Consumes: `DailySource`, `DailyCardState`, `toCard()` (Task 2).
- Produces: `AppSources.dailyStatus(): DailyStatus` (default throws `UnsupportedOperationException`, `RepositoryAppSources` gains a `daily: DailySource` constructor param); `HomeState.Ready.daily: DailyCardState = DailyCardState.Locked`; `HomeLoader.refreshDaily()` (re-reads only the card, keeps Ready; no-op unless Ready and not guest).

- [ ] **Step 1: Failing tests** — `guestGetsLockedCardWithoutCallingDailyStatus`; `signedGetsCardFromDailyStatus` (`done` → `Done(...)`); `dailyFailureKeepsHomeReadyWithFailedCard` (profile ok, `dailyStatus` throws `AppError.Offline` → `Ready(daily = Failed)`, **no** `LoadEvent` — Review Focus 1); `refreshDailyUpdatesOnlyTheCard`; `refreshDailyAsGuestDoesNothing`.
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests '*HomeLoaderTest*'` → FAIL.
- [ ] **Step 3:** Inside `withSession`, after config/profile/isGuest: guest → `Locked`; else `runCatching`-style call to `dailyStatus()` classified with `classify` (rethrows cancellation) → `toCard()` or `Failed`. Log `ForcaLog.event("daily", status.state)`.
- [ ] **Step 4:** Same command → PASS.

### Task 5: Home card and daily navigation (androidApp)

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/home/DailyCard.kt`
- Modify: `.../ui/screens/home/HomeScreen.kt`, `.../ui/screens/home/HomeViewModel.kt`, `.../ui/screens/game/GameViewModel.kt`, `.../navigation/ForcaNavHost.kt`, `.../AppContainer.kt`, `androidApp/src/main/res/values/strings.xml`, `docs/USER_MESSAGES.md`
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/SelectorInventoryTest.kt` (existing guard), new `DailyTapTest.kt`

**Interfaces:**
- Consumes: `HomeState.Ready.daily`, `HomeLoader.refreshDaily()` (Task 4), `DailyGameSource`, `DailyRepository`, `GameEvent.DailyExpired`/`LoginRequired` (Tasks 2–3).
- Produces: `AppContainer.daily: DailyRepository`; `@Serializable data class GameRoute(val daily: Boolean = false)` (replaces the data object; every `GameRoute` call site → `GameRoute()`); `const val FROM_DAILY = "daily"` for `OfflineRoute`; `enum class DailyTap { Login, Play, None }` + `fun dailyTap(state: HomeState): DailyTap` in `HomeViewModel.kt`.

- [ ] **Step 1: Failing test** `DailyTapTest`: guest Ready → `Login`; signed `Available`/`InProgress`/`Done` → `Play` (Done opens the finished result through `start_daily`, Review Focus 2); `Unavailable`/`Failed`/not Ready → `None`.
- [ ] **Step 2:** `./gradlew.bat :androidApp:testDevDebugUnitTest --tests '*DailyTapTest*'` → FAIL.
- [ ] **Step 3:** Read artboards 14/15 (R2 canvas, `ROADMAP.md` `P0-02`) and build `DailyCard(state, onTap, onRetry)` on `StandardCard` (tag `home_card_daily`): Locked = dashed border + lock icon + "Palavra do dia" + "Entre para jogar" (whole card one clickable `Surface`, `[R-SELECTOR]` §8); Available = "Jogar agora" `SecondaryButton` (`home_button_daily`); InProgress = "Continuar" + "N erros restantes"; Done = word, points ("+52 pts" or "Não pontuou"), position ("Nº 3 hoje" / "Escolha um apelido para entrar no ranking de hoje" when won and null), "Volta à meia-noite"; Unavailable = disabled "Sem palavra do dia hoje"; Failed = `TextButtonStd` "Tentar de novo" → `onRetry`. State text tag `home_text_daily_state`. Place it between the progress card and the buttons. All strings pt-BR in `strings.xml` (sentence case, `[R-UISTD]`) and catalogued in `USER_MESSAGES.md`.
- [ ] **Step 4:** Wire it: `HomeViewModel` builds `RepositoryAppSources(..., container.daily)`; `onShown()` also calls `refreshDaily()`; Home observes `Lifecycle.Event.ON_RESUME` (`LifecycleEventEffect`) → `vm.refreshDaily()`. Card tap via `dailyTap` → `Login` opens the existing `LoginDialog`, `Play` → `nav.navigate(GameRoute(daily = true)) { launchSingleTop = true }`. `GameViewModel(container, daily: Boolean)` uses `DailyGameSource(container.games, container.daily)` when daily. `ConsumeGameEvents`: `DailyExpired` → `notices.info(R.string.notice_daily_expired)` ("A palavra do dia acabou. Amanhã tem outra.") + `popBackStack()`; `LoginRequired` → `popBackStack()`; `Offline` from a daily game → `OfflineRoute(FROM_DAILY)`, whose retry navigates to `GameRoute(daily = true)` (Review Focus 4).
- [ ] **Step 5:** `./gradlew.bat :androidApp:testDevDebugUnitTest` → PASS (including `SelectorInventoryTest`; add `daily` to its `types` only if a tag's second segment requires it — the new tags use existing types `card`, `button`, `text`).

### Task 6: Daily badge on Game and the daily Result

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/game/ResultRows.kt`, `androidApp/.../ui/screens/game/GameScreen.kt`, `.../ui/screens/result/ResultScreen.kt`, `.../navigation/ForcaNavHost.kt`, `strings.xml`, `docs/USER_MESSAGES.md`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/game/ResultRowsTest.kt`

**Interfaces:**
- Consumes: `GameState.isDaily`, `Breakdown.dailyMultiplier` (Task 1), `DailySource.status()` (Task 2), existing `NicknameFlow`/`NicknameDialogHost`.
- Produces: `ResultSummary.daily: Boolean`, `ResultSummary.multiplier: Int?`.

- [ ] **Step 1: Failing tests** — `dailyWinSummaryCarriesMultiplier` (daily won fixture → `daily == true`, `multiplier == 2`, `total == 52` as returned); `normalSummaryHasNoMultiplier`; `dailyLossSummary` (`total == 0`, `multiplier == 2`).
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests '*ResultRowsTest*'` → FAIL.
- [ ] **Step 3:** Add the two fields in `resultSummary`.
- [ ] **Step 4:** Game: when `view.game?.isDaily`, a "Palavra do dia · ×2" badge in the top bar (`game_text_daily_badge`). Result (artboard 16): when `summary.daily` — badge (`result_text_daily_badge`); row "Palavra do dia ×N" (`result_text_daily_multiplier`) before the total; position card from `container.daily.status().position` read with `produceState` ("Nº N no ranking de hoje", or "Escolha um apelido para entrar no ranking de hoje" + button opening the nickname dialog when won and null, or "Você não pontuou hoje" when lost — `result_text_daily_position`); buttons "Ver ranking" (`result_button_ranking`, → `RankingRoute("daily")`, popping Result) and "Voltar ao início". Signed, won, nickname null (from `container.profile.mine()`) → open the nickname dialog on arrival; a saved nickname re-reads the status (position appears). Lost → no dialog (Review Focus 3).
- [ ] **Step 5:** `./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest` → PASS.

### Task 7: Version, docs, gates and the phone

**Files:**
- Modify: `version.properties` (0.3.0.1 / 3), `CHANGELOG.md`, `.agents/PROJECT_CONTEXT.md` (§1 count, §8 RPC routes `start_daily`/`daily_status`, §10 Home/Game/Result tags + §10.0), `.agents/ROADMAP.md` (§1, §2 `R2-03` `[x]`, §3/§8 row removed, `B-006` done), `.agents/LOGS.md` §2, `README.md` (`🔮 Roadmap` R2 `[x]`, test count).

- [ ] **Step 1:** Bump version + changelog entry `## 0.3.0.1 · 2026-12-14 · code 3`.
- [ ] **Step 2:** Gates: `./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest lint` green; `bash scripts/check-version.sh` OK; `node .agents/lint-agents.js` green; recount `@Test` by Grep and sync the three places (`[R-COUNT]`).
- [ ] **Step 3:** Suite check (`[R-SUITECHECK]`), then `./gradlew.bat :androidApp:assembleDevDebug` and `adb -s FQ9TZPT86H8DZ5Z5 install -r -d androidApp/build/outputs/apk/dev/debug/*.apk`.
- [ ] **Step 4:** On the phone (operator's Google account, `Forca` log): Home card state matches `daily_status`; play the daily word to the end; Result shows badge, ×2 row and position; Ranking Diário lists the player; Home card shows `done`; light and dark theme. Report what was seen; anything not checkable (day turn at 00:00) stated as not validated.
- [ ] **Step 5:** Summary for the operator with what is ready to commit (no commit without approval).
