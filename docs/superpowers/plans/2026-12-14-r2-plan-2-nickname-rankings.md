# R2 Plan 2 — Nickname + Rankings Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A signed-in player picks a public nickname and sees the daily and overall rankings with their own row pinned; guests are invited to sign in instead.

**Architecture:** `shared` gets nickname rules, a `NicknameEditor` (local check → `set_nickname` → error by code) and a `RankingRepository` + `RankingLoader` that turn `get_ranking` into display data (no strings). `androidApp` adds the nickname dialog (Settings row, Home footer, Ranking), the Login dialog for guests, and `RankingRoute(tab)` with Diário/Geral tabs.

**Tech Stack:** Kotlin Multiplatform `shared` + Compose `androidApp`, supabase-kt 3.9 (Postgrest RPC), Ktor `MockEngine` tests, `kotlin.time.Instant`.

**Spec:** `docs/superpowers/specs/2026-12-13-r2-accounts-rankings-design.md` (§5 artboards 12/17/18/19, §6.4, §6.6, §10) · db contract `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8 (`B-006`).

## Global Constraints

- Operator 2026-12-14: **"Trocar apelido" lives in Settings**, not Points (Settings is the only place for the account). Points stays points-only.
- Nickname (D-23, db): trimmed, `^[A-Za-z0-9._]{3,16}$`, unique ignoring case, profanity filter server-side. Client checks only length + charset for instant feedback; the server is authoritative.
- Google name/email never shown next to the nickname or in the ranking.
- Errors map by **code**, never message: `JF012` invalid · `JF013` taken · `JF014` not allowed · `JF015` login required (guest) · `JF016` invalid ranking argument; offline → offline notice.
- `get_ranking(p_kind 'daily'|'overall', p_limit 50)` → `{rows, me}`; daily row `{position, nickname, errors, hints, finishedAt}`, overall row `{position, nickname, totalPoints}`; `me` same shape, `position` + `nickname` null without a nickname or (daily) without a won game today.
- A signed-in player without a nickname is not listed and has no position (spec §6.4).
- Day boundary = BRT, fixed UTC−3 (Brazil has no DST): `finishedAt` shown as `HH:mm` BRT.
- Tags `<screen>_<type>_<name>`; new prefixes `nickname_`, `ranking_`, `login_` go into `SelectorInventoryTest` and `PROJECT_CONTEXT.md` §10 in the same change (`[R-SELECTOR]`). Standard components only (`[R-UISTD]`); every user text in `strings.xml` + `docs/USER_MESSAGES.md`.
- Log: `ForcaLog.event("nickname", …)` / `("ranking", …)`; never the Google name or email.
- Execution flow in force (operator exception 2026-12-14): after the gate is green, install on the operator's phone and verify there; T-NNN only if the operator asks.

## Review Focus

1. Nickname with surrounding spaces ("  ana_b ") → trimmed before both the local check and the RPC; a 17-char name after trimming is refused locally.
2. `me` daily with a nickname but no win today (`position` null, `errors` null) → "Você ainda não pontuou hoje", not "0 erros · 0 dicas".
3. Two daily rows with equal errors and hints → both show the finish time (the tie-breaker is visible); rows without a tie show no time.
4. Ranking opened as a guest after process death → `JF015` → back to Home, no error notice loop.
5. Saving a nickname from Ranking reloads the ranking (the player now appears with their position).

---

### Task 1: Nickname in `shared`

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/profile/Nickname.kt`
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/profile/Profile.kt`, `.../profile/ProfileRepository.kt`, `.../home/HomeLoader.kt` (Ready carries `nickname`), `.../home/AppSources.kt` if needed
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/profile/NicknameTest.kt`, `ProfileRepositoryTest.kt`, `home/HomeLoaderTest.kt`

**Interfaces:**
- Produces:
  - `Profile.nickname: String?` (`@SerialName("nickname")`, default null); `ProfileRepository.mine()` selects `nickname` too.
  - `enum class NicknameProblem { Length, Charset }`; `object NicknameRules { fun check(raw: String): NicknameProblem? }` (trims first).
  - `interface NicknameSource { suspend fun setNickname(name: String): Profile }`, implemented by `ProfileRepository` (`rpc set_nickname {p_nickname}`, body decoded as `{totalPoints, level, wordsSolved, nickname}` → `Profile`).
  - `sealed interface NicknameResult { data class Saved(val nickname: String); data class Invalid(val problem: NicknameProblem); data object Taken; data object NotAllowed; data object LoginRequired; data class Failed(val error: AppError) }`.
  - `class NicknameEditor(source: NicknameSource) { suspend fun save(raw: String): NicknameResult }` — local check first (no RPC when invalid), then the RPC; `JF012` → `Invalid(Charset)`, `JF013` → `Taken`, `JF014` → `NotAllowed`, `JF015` → `LoginRequired`, anything else → `Failed`. Logs `event nickname saved|taken|not_allowed|invalid|failed <code>` (never the nickname itself).
  - `HomeState.Ready(progress, isGuest, nickname: String? = null)`.

- [ ] **Step 1: Write the failing tests**

```kotlin
// NicknameTest
@Test fun trimsBeforeChecking() { assertNull(NicknameRules.check("  ana_b ")); assertEquals(NicknameProblem.Length, NicknameRules.check(" ab ")) }
@Test fun lengthAndCharset() {
    assertEquals(NicknameProblem.Length, NicknameRules.check("a".repeat(17)))
    assertEquals(NicknameProblem.Charset, NicknameRules.check("ana b"))
    assertEquals(NicknameProblem.Charset, NicknameRules.check("joão"))
    assertNull(NicknameRules.check("lia.m_22"))
}
@Test fun invalidNeverCallsServer() = runTest { val s = FakeNicknames(); assertEquals(NicknameResult.Invalid(NicknameProblem.Length), NicknameEditor(s).save("ab")); assertEquals(0, s.calls) }
@Test fun savesTrimmed() = runTest { val s = FakeNicknames(); assertEquals(NicknameResult.Saved("ana_b"), NicknameEditor(s).save(" ana_b ")); assertEquals("ana_b", s.last) }
@Test fun serverCodesMap() = runTest {
    assertEquals(NicknameResult.Taken, NicknameEditor(FakeNicknames(AppError.Contract("JF013"))).save("ana_b"))
    assertEquals(NicknameResult.NotAllowed, NicknameEditor(FakeNicknames(AppError.Contract("JF014"))).save("ana_b"))
    assertEquals(NicknameResult.Invalid(NicknameProblem.Charset), NicknameEditor(FakeNicknames(AppError.Contract("JF012"))).save("ana_b"))
    assertEquals(NicknameResult.LoginRequired, NicknameEditor(FakeNicknames(AppError.Contract("JF015"))).save("ana_b"))
    assertEquals(NicknameResult.Failed(AppError.Offline), NicknameEditor(FakeNicknames(AppError.Offline)).save("ana_b"))
}
// ProfileRepositoryTest
@Test fun selectsNickname()   // select columns include "nickname"; row with "nickname":"ana_b" → Profile.nickname == "ana_b"
@Test fun setNicknameCallsRpc() // POST /rest/v1/rpc/set_nickname, body {"p_nickname":"ana_b"}; response {"totalPoints":140,"level":2,"wordsSolved":3,"nickname":"ana_b"} → Profile(140, 2, 3, nickname = "ana_b")
@Test fun setNicknameTakenIsContract() // HTTP 400 {"code":"JF013","message":"…"} → AppError.Contract("JF013")
// HomeLoaderTest
@Test fun readyCarriesNickname() // profile with nickname "ana_b" → Ready.nickname == "ana_b"
```

- [ ] **Step 2: Run to verify they fail** — `./gradlew.bat :shared:testAndroidHostTest` → FAIL (unresolved `NicknameRules`, `nickname`).
- [ ] **Step 3: Implement** the Interfaces above. `set_nickname` returns camelCase keys while the select uses snake_case: decode the RPC body with a small `@Serializable` DTO and map to `Profile`.
- [ ] **Step 4: Run** — `./gradlew.bat :shared:testAndroidHostTest` → PASS.
- [ ] **Step 5: Commit** — `feat(nickname): add nickname rules, editor and set_nickname call`.

### Task 2: Ranking in `shared`

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/ranking/Ranking.kt` (models + DTO), `RankingRepository.kt`, `RankingView.kt` (display mapping), `RankingLoader.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/ranking/RankingRepositoryTest.kt`, `RankingViewTest.kt`, `RankingLoaderTest.kt`

**Interfaces:**
- Produces:
  - `enum class RankingKind(val arg: String) { Daily("daily"), Overall("overall") }`.
  - `data class RankingEntry(val position: Int?, val nickname: String?, val errors: Int? = null, val hints: Int? = null, val finishedAt: String? = null, val totalPoints: Int? = null)`; `data class Ranking(val rows: List<RankingEntry>, val me: RankingEntry)`.
  - `interface RankingSource { suspend fun ranking(kind: RankingKind, limit: Int = 50): Ranking }`; `class RankingRepository(client): RankingSource` → `rpc get_ranking {p_kind, p_limit}` via `timed("rpc", "get_ranking")`.
  - `fun brtTime(isoInstant: String): String` → `HH:mm` at UTC−3 (`kotlin.time.Instant.parse`).
  - `data class RowView(val position: Int, val nickname: String, val medal: Int?, val errors: Int?, val hints: Int?, val time: String?, val points: Int?)` — `medal` 1..3 for the top three, else null; `time` only when a neighbour row has the same `errors` and `hints`.
  - `sealed interface MeView { data class Ranked(val row: RowView); data object NeedsNickname; data object NotScoredToday }` — `NeedsNickname` when `me.nickname == null`; `NotScoredToday` when daily, nickname present, `position == null`.
  - `data class RankingView(val kind: RankingKind, val rows: List<RowView>, val me: MeView, val nickname: String?)`; `fun rankingView(kind: RankingKind, ranking: Ranking): RankingView`.
  - `sealed interface RankingState { Loading; data class Ready(val view: RankingView); data class Failed(val error: AppError) }`; `class RankingLoader(source: RankingSource, session: suspend () -> Unit)` with `state: StateFlow<RankingState>`, `events: ReceiveChannel<LoadEvent>` (same `toEvent()` as Points) and `suspend fun load(kind: RankingKind)`; keeps the last `Ready` per kind so switching tabs back shows it at once while reloading. Logs `event ranking <kind> rows=<n> me=<ranked|no_nickname|not_scored>`.

- [ ] **Step 1: Write the failing tests**

```kotlin
// RankingRepositoryTest (MockEngine)
@Test fun dailyRequestShapeAndParsing() // POST /rest/v1/rpc/get_ranking body {"p_kind":"daily","p_limit":50};
// response {"rows":[{"position":1,"nickname":"ana_b","errors":0,"hints":0,"finishedAt":"2026-12-14T10:12:00Z"}],"me":{"position":null,"nickname":null,"errors":null,"hints":null,"finishedAt":null}}
// → Ranking(rows=[RankingEntry(1,"ana_b",0,0,"2026-12-14T10:12:00Z")], me=RankingEntry(null,null))
@Test fun overallParsing() // rows [{"position":1,"nickname":"lia.m","totalPoints":4320}], me {"position":87,"nickname":"kal_9","totalPoints":140}
@Test fun guestIsLoginRequired() // HTTP 400 {"code":"JF015"} → AppError.Contract("JF015")
// RankingViewTest
@Test fun brtTimeIsUtcMinusThree() = assertEquals("07:12", brtTime("2026-12-14T10:12:00Z"))
@Test fun medalsForTopThree() // positions 1..4 → medal 1,2,3,null
@Test fun timeOnlyOnTies() // rows (0e,0h),(0e,0h),(0e,1h) → time set on rows 1–2, null on row 3
@Test fun meWithoutNicknameNeedsNickname() // me nickname null → MeView.NeedsNickname
@Test fun dailyNotScoredToday() // daily, me nickname "kal_9", position null → MeView.NotScoredToday (Review Focus 2)
@Test fun meRanked() // overall me (87, "kal_9", totalPoints 140) → Ranked(RowView(87,"kal_9",null,…,points=140))
// RankingLoaderTest
@Test fun loadsReady()             // fake source → Ready with view.kind == Daily
@Test fun offlineEmitsEvent()      // source throws AppError.Offline → Failed(Offline) + LoadEvent.Offline
@Test fun tabSwitchShowsCachedThenFresh() // load(Daily), load(Overall), load(Daily): the 3rd emits the cached Daily Ready before the new one
```

- [ ] **Step 2: Run** — `./gradlew.bat :shared:testAndroidHostTest` → FAIL (unresolved `ranking` package).
- [ ] **Step 3: Implement** the Interfaces above.
- [ ] **Step 4: Run** — PASS.
- [ ] **Step 5: Commit** — `feat(ranking): add get_ranking repository, display mapping and loader`.

### Task 3: Nickname dialog, Settings row and Home footer (`androidApp`)

**Files:**
- Create: `TextInput` in `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/Standards.kt` (the standard field AGENTS §9 names but R1 never needed: full width, label, support text, error text, tag on the field), `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/NicknameDialog.kt`, `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/nickname/NicknameFlow.kt` (state holder over `NicknameEditor`, like `GoogleFlow`)
- Modify: `AppContainer.kt` (`val nicknames = NicknameEditor(profile)`), `SettingsViewModel.kt`/`SettingsScreen.kt` (nickname row), `HomeScreen.kt`/`ForcaNavHost.kt` (footer), `strings.xml`, `docs/USER_MESSAGES.md`, `.agents/PROJECT_CONTEXT.md` §10, `SelectorInventoryTest.kt` (`nickname` prefix)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/NicknameMessagesTest.kt`

**Interfaces:**
- Consumes: `NicknameEditor.save`, `NicknameResult`, `HomeState.Ready.nickname`, `Profile.nickname` (Task 1).
- Produces:
  - `@StringRes fun nicknameErrorRes(result: NicknameResult): Int?` — field error text for `Invalid(Length|Charset)`, `Taken`, `NotAllowed`; null otherwise (unit-tested).
  - `class NicknameFlow(scope, editor, onSaved: suspend (String) -> Unit)` with `ui: StateFlow<NicknameUi(open, initial, saving, error: NicknameResult?)>`, `open(current: String?)`, `save(raw)`, `dismiss()`; `Failed(Offline)` → notice offline, other `Failed`/`LoginRequired` → error notice (one-shot channel), dialog stays open on field errors.
  - `NicknameDialog(ui, onSave, onDismiss)` — tags `nickname_dialog`, `nickname_text_title`, `nickname_text_body`, `nickname_field_name`, `nickname_text_support`, `nickname_text_error`, `nickname_button_confirm` (`_loading`), `nickname_button_cancel`. Uses `StandardDialog` structure + the new `TextInput(value, onValueChange, label, tag, support, error)` (`[R-UISTD]`); `StandardDialog` gains a `content` slot if it has none.
- Copy (pt-BR, exact): title "Escolha seu apelido" (changing: "Trocar apelido") · body "É assim que você aparece no ranking. Seu nome do Google nunca aparece." · label "Apelido" · support "3 a 16 caracteres: letras, números, ponto ou _" · errors: Length/Charset "Use 3 a 16 caracteres: letras, números, ponto ou _." · Taken "Esse apelido já está em uso." · NotAllowed "Esse apelido não é permitido. Escolha outro." · buttons "Salvar" / "Agora não" · notice success "Apelido salvo." · notice error `error_nickname` "Não deu pra salvar o apelido: tente de novo."
- Settings (signed in, between the account button and "Sair da conta"): row `settings_button_nickname` with label "Apelido" and value `settings_text_nickname` (nickname, or "Escolha seu apelido" when null) → `NicknameFlow.open(current)`; saved → value updates.
- Home footer (signed in): "Jogando como <apelido>" `home_text_nickname`; null → text button "Escolha seu apelido" `home_button_nickname` (opens the dialog); guests keep `home_text_guest`.

- [ ] **Step 1: Write the failing test** — `NicknameMessagesTest`: `Taken` → `R.string.nickname_error_taken`; `Invalid(Length)` and `Invalid(Charset)` → `R.string.nickname_error_invalid`; `NotAllowed` → `R.string.nickname_error_not_allowed`; `Saved("x")`, `LoginRequired`, `Failed(Offline)` → null.
- [ ] **Step 2: Run** — `./gradlew.bat :androidApp:testDevDebugUnitTest` → FAIL.
- [ ] **Step 3: Implement** dialog, flow, Settings row, Home footer, strings, USER_MESSAGES rows, §10 tags (§10.1 Home, §10.9 Settings, new §10.10 Nickname dialog), inventory prefix.
- [ ] **Step 4: Run the gate** — `./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest :androidApp:assembleDevDebug :androidApp:lintDevDebug` → BUILD SUCCESSFUL.
- [ ] **Step 5: Phone check** — install; Settings → Apelido → try "ab" (local error), a taken name if one exists, then a valid one → "Apelido salvo.", Settings and Home footer show it; Logcat `event nickname saved`, `rpc set_nickname -> 200`.
- [ ] **Step 6: Commit** — `feat(nickname): add nickname dialog in Settings and Home footer`.

### Task 4: Ranking screen, Login dialog and Home buttons (`androidApp`)

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/ranking/RankingScreen.kt`, `RankingViewModel.kt`, `androidApp/src/main/kotlin/com/kal9941/forca/ui/components/LoginDialog.kt`
- Modify: `AppContainer.kt` (`val rankings = RankingRepository(supabase)`), `HomeScreen.kt` ("Ver ranking" + "Ver pontos" side by side), `ForcaNavHost.kt` (`RankingRoute(tab: String = "daily")`, login dialog on Home), `strings.xml`, `docs/USER_MESSAGES.md`, `.agents/PROJECT_CONTEXT.md` §10, `SelectorInventoryTest.kt` (`ranking`, `login` prefixes)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/RankingTextTest.kt`

**Interfaces:**
- Consumes: `RankingLoader`, `RankingView`, `RowView`, `MeView`, `RankingKind` (Task 2); `NicknameFlow`, `NicknameDialog` (Task 3); `GoogleFlow` (existing).
- Produces:
  - `fun dailyDetail(errors: Int, hints: Int, time: String?): String` and pt-BR plurals with the B-004 rule (singular only for exactly 1): "0 erros · 0 dicas · 07:12", "1 erro · 1 dica" — pure, unit-tested; overall detail uses `R.string.points_n`.
  - `RankingScreen(state, tab, onTab, onBack, onRetry, onChooseNickname)` — tags `ranking_button_back`, `ranking_text_title` "Ranking", `ranking_tab_daily` "Diário", `ranking_tab_overall` "Geral", `ranking_text_caption`, `ranking_list`, `ranking_row_<position>` (+ `ranking_text_name_<position>`, `ranking_text_detail_<position>`), `ranking_text_empty`, `ranking_loading`, `ranking_button_retry`, pinned `ranking_row_me` (+ `ranking_text_me_position`, `ranking_text_me_name` "<apelido> (você)", `ranking_text_me_detail`, `ranking_button_me_nickname`).
  - `LoginDialog(onGoogle, onDismiss, googleBusy)` — `StandardDialog`, tag prefix `login`, stacked: title "Entre para jogar a palavra do dia", body "Com a conta Google seu progresso fica salvo e você entra no ranking com um apelido. Seu nome nunca aparece.", confirm = Google button "Entrar com Google", cancel "Agora não".
- Copy (exact): captions — daily "Palavra de hoje: quem acertou, depois menos erros, menos dicas e quem terminou antes. Zera à meia-noite." · overall "Pontos acumulados de todas as partidas, palavra do dia incluída." · empty daily "Ninguém acertou a palavra de hoje ainda." · me `NeedsNickname`: daily "Escolha um apelido para entrar no ranking de hoje", overall "Escolha um apelido para entrar no ranking", button "Escolher apelido" · me `NotScoredToday` "Você ainda não pontuou hoje".
- Behaviour: Home "Ver ranking" (`home_button_ranking`) — signed in → `RankingRoute()`, guest → Login dialog (Google outcome as on Home). Ranking first Ready with `nickname == null` opens the nickname dialog once per visit ("Agora não" keeps the ranking open). Saved → reload the current tab (Review Focus 5). `Failed(Contract("JF015"))` → pop back Home without a notice (Review Focus 4); `Offline` → offline notice + retry; other → error notice + retry. Top three badges accented (`medal`), the rest neutral; the own row is pinned below the list and always visible.

- [ ] **Step 1: Write the failing test** — `RankingTextTest`: `dailyDetail(0,0,"07:12") == "0 erros · 0 dicas · 07:12"`, `dailyDetail(1,1,null) == "1 erro · 1 dica"`, `dailyDetail(2,0,null) == "2 erros · 0 dicas"` (pure Kotlin, strings passed in or built without `Context`).
- [ ] **Step 2: Run** — FAIL.
- [ ] **Step 3: Implement** screen, ViewModel (`RankingLoader` + `NicknameFlow`), Login dialog, Home buttons, route, strings, USER_MESSAGES, §10 (§10.1 Home, new §10.11 Ranking, §10.12 Login dialog), inventory prefixes.
- [ ] **Step 4: Run the gate** — BUILD SUCCESSFUL.
- [ ] **Step 5: Phone check** — signed in: Ver ranking → Diário (empty or rows, own row pinned), Geral (own position and points); without nickname the dialog opens once; after saving the row shows the position. Guest (sign out): Ver ranking → Login dialog. Logcat: `rpc get_ranking -> 200`, `event ranking daily rows=… me=…`, `event screen Ranking`.
- [ ] **Step 6: Commit** — `feat(ranking): add ranking screen with daily and overall tabs and login dialog`.

### Task 5: Close the plan

**Files:** `.agents/ROADMAP.md` (R2-02 and R2-04 `[x]` in §2, out of §3; `B-006` note: nickname + ranking adopted), `.agents/LOGS.md` §2, `.agents/PROJECT_CONTEXT.md` §1 count, `README.md` counts.

- [ ] **Step 1:** `node .agents/lint-agents.js` → `docs:lint OK`; full gate → BUILD SUCCESSFUL; static `@Test` count recorded (`[R-COUNT]`).
- [ ] **Step 2:** Final whole-plan review (fresh reviewer), fixes RED→GREEN.
- [ ] **Step 3: Commit + push** — `docs(roadmap): close R2 nickname and rankings`.
