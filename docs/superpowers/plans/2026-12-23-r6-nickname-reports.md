# Report and Hide Nicknames Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A player reports or hides a nickname from the ranking, and meets the Terms of use before saving one (`R6-08`, D-60).

**Architecture:** `get_ranking` tells the state of each row; three new RPCs report, hide and show. `shared/ranking` turns them into row states and results; `androidApp` adds the "⋮", a sheet, a dialog and the terms line. The database side is `F-017` (db repository).

**Tech Stack:** Kotlin Multiplatform `shared`, Compose Material 3, `supabase-kt` Postgrest, JUnit/`kotlin.test`.

**Spec:** `docs/superpowers/specs/2026-12-23-r6-nickname-reports-design.md` · Mockups 65–71 (canvas page "R6 · apelidos").

## Global Constraints

- Task 1 starts only with `F-017` `done` on `dev`: read the real names, fields and error codes in `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 first. Names below (`ref`, `status`, `nicknameRemoved`, `report_nickname`, `hide_player`, `show_player`) follow the request; the db's answer wins.
- An older db (fields missing) shows the ranking as today, with no "⋮".
- Logs never carry a nickname or a `ref`.
- UI texts in pt-BR, only in `strings.xml`; standard components and theme tokens only (`[R-UISTD]`); touch targets ≥ 48 dp; light and dark theme.
- Every new `testTag` enters `PROJECT_CONTEXT.md` §10 in the same change (`SelectorInventoryTest`).
- One version bump for the whole feature: 0.10.0.1, code 31, with its `CHANGELOG.md` entry.
- No commit without the operator's approval (`[R-COMMITOK]`): the work stays in the tree and is committed once at the end.

## Review Focus

1. Double tap on "Denunciar" or "Ocultar jogador" → one call only (Task 2, `secondActionWhileBusyIsIgnored`).
2. Connection drops during a report → the row does not change and the notice says so (Task 2, `offlineKeepsTheList`).
3. The reported player renamed or left since the list loaded → reload and a clear notice (Task 2, `changedNicknameReloads`).
4. The caller's own row in the list → no "⋮" (Task 1, `ownRowHasNoActions`).
5. Two hidden rows in the same list → no duplicate list key (Task 1, `hiddenRowsKeepPositionAndPoints` checks two; the row key becomes the position).

---

### Task 1: Row states in `shared`

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/ranking/Ranking.kt`, `RankingView.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/ranking/RankingViewTest.kt`, `RankingRepositoryTest.kt`

**Interfaces:**
- Produces:
  - `RankingEntry(position, nickname, totalPoints, ref: String? = null, status: String? = null, nicknameRemoved: Boolean = false)`
  - `enum class RowStatus { Visible, Hidden, Review }`
  - `RowView(position: Int, nickname: String?, medal: Int?, points: Int?, status: RowStatus = RowStatus.Visible, ref: String? = null)`; `ref` is null when the row has no actions
  - `RankingView(…, nicknameRemoved: Boolean = false)`

- [ ] **Step 1: Write the failing tests** in `RankingViewTest`, building `Ranking` by hand:
  - `hiddenRowsKeepPositionAndPoints`: rows 1 and 2 with `nickname = null`, `status = "hidden"` → both kept, `RowStatus.Hidden`, own position, points and `ref`.
  - `reviewRowHasNoActions`: `status = "review"`, `nickname = null` → kept, `RowStatus.Review`, `ref == null`.
  - `ownRowHasNoActions`: row whose position equals `me.position` → `ref == null`.
  - `oldServerRowsAreVisibleWithoutActions`: no `ref`, no `status` → `Visible`, `ref == null`; a row with neither nickname nor status is still dropped.
  - `unknownStatusWithoutNicknameIsDropped`: `status = "other"`, `nickname = null` → dropped.
  - `removedNicknameIsReported`: `me.nicknameRemoved = true` → `view.nicknameRemoved` and `MeView.NeedsNickname`.
  - In `RankingRepositoryTest`, `decodesRowStates`: a JSON answer copied from the real `dev` response decodes `ref`, `status` and `nicknameRemoved`.
- [ ] **Step 2:** Run `./gradlew :shared:allTests --tests '*RankingViewTest*' --tests '*RankingRepositoryTest*'` → fails to compile on the new names.
- [ ] **Step 3:** Implement the types and `rankingView`. `MeView.Ranked` keeps a non-null nickname.
- [ ] **Step 4:** Same command → PASS.

### Task 2: Report, hide and show in `shared`

**Files:**
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/ranking/Moderation.kt`
- Modify: `RankingRepository.kt` (implements the seam with `timed("rpc", …)`)
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/ranking/ModerationTest.kt`

**Interfaces:**
- Consumes: `RowView.ref`, `RowView.nickname`.
- Produces:
  - `interface ModerationSource { suspend fun report(ref: String, nickname: String); suspend fun hide(ref: String); suspend fun show(ref: String) }`
  - `sealed interface ModerationResult { Reported; Hidden; Shown; Changed; DailyLimit; Failed(error: AppError) }`
  - `class Moderator(source: ModerationSource, reload: suspend () -> Unit)` with `suspend fun report(row: RowView): ModerationResult?`, `hide(row)`, `show(row)` (null = ignored)

- [ ] **Step 1: Write the failing tests** with a fake source that records calls:
  - `reportSendsTheNicknameSeen`: `("r1", "nome_feio")` sent, result `Reported`, one reload.
  - `hideAndShowReload`: results `Hidden` and `Shown`, one reload each.
  - `changedNicknameReloads`: the db's "changed or gone" code → `Changed`, one reload.
  - `dailyLimitDoesNotReload`: the db's limit code → `DailyLimit`, no reload.
  - `offlineKeepsTheList`: `AppError.Offline` → `Failed(AppError.Offline)`, no reload.
  - `secondActionWhileBusyIsIgnored`: a call while another waits → null, one source call.
  - `rowWithoutRefIsIgnored`: `ref = null` → null, no source call.
  - `logsNeverCarryNicknameOrRef`: captured `ForcaLog` lines contain neither value.
- [ ] **Step 2:** Run `./gradlew :shared:allTests --tests '*ModerationTest*'` → fails to compile.
- [ ] **Step 3:** Implement `Moderation.kt` and the repository methods; errors go through `classify` (it rethrows cancellation).
- [ ] **Step 4:** Same command → PASS.

### Task 3: Ranking screen

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/ranking/PlayerSheet.kt` (sheet + report dialog)
- Modify: `RankingScreen.kt`, `RankingText.kt`, `RankingViewModel.kt`, `navigation/ForcaNavHost.kt`, `res/values/strings.xml`, `docs/USER_MESSAGES.md`, `.agents/PROJECT_CONTEXT.md` §8, §10
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/RankingTextTest.kt`

**Interfaces:**
- Consumes: `Moderator`, `RowStatus`.
- Produces: `RankingViewModel.moderation: ReceiveChannel<ModerationResult>`, `openPlayer(row)`, `closePlayer()`, `askReport()`, `report()`, `hide()`, `show()`; `@StringRes fun moderationNoticeRes(result: ModerationResult): Int`.

Copy and tags:

| Element | Tag | Text |
|---|---|---|
| Row "⋮" | `ranking_button_more_N` | content description "Opções de <apelido>" / "Opções do jogador oculto" |
| Row texts | `ranking_text_name_N` | "Jogador oculto" · "Apelido em análise" |
| Sheet | `player_sheet`, `player_text_title`, `player_button_close` | nickname or "Jogador oculto" |
| Sheet actions | `player_button_report`, `player_button_hide`, `player_button_show` | "Denunciar apelido" / "Para apelido ofensivo ou impróprio" · "Ocultar jogador" / "Só você deixa de ver o apelido" · "Mostrar jogador" / "O apelido volta a aparecer para você" |
| Dialog | `report_dialog` (prefix `report`) | "Denunciar este apelido?" / "<apelido> vai para análise e fica oculto para você. O jogador não sabe quem denunciou." / "Cancelar" · "Denunciar" (danger) |
| Notices | — | "Denúncia enviada. O jogador foi ocultado para você." · "Jogador ocultado." · "O jogador voltou a aparecer." · "Esse apelido mudou. Lista atualizada." · "Você já fez muitas denúncias hoje. Tente amanhã." · offline: the existing notice · other: "Não deu pra concluir: tente de novo." |

- [ ] **Step 1: Write the failing test** `moderationNotices` in `RankingTextTest`: each `ModerationResult` maps to its string resource.
- [ ] **Step 2:** Run `./gradlew :androidApp:testDevDebugUnitTest --tests '*RankingTextTest*'` → fails to compile.
- [ ] **Step 3:** Implement. The row keeps one merged description and the "⋮" stays a separate node; the `LazyColumn` key becomes the position; the reload goes through `loader.forget()` so no tab keeps an old row.
- [ ] **Step 4:** Update §8 and §10, then run `./gradlew :androidApp:testDevDebugUnitTest` → PASS, `SelectorInventoryTest` included.

### Task 4: Terms line, removed nickname and delivery

**Files:**
- Modify: `ui/components/NicknameDialog.kt` (and its host), `ui/screens/nickname/NicknameFlow.kt`, `RankingViewModel.kt`, `ui/components/ExternalLinks.kt`, `strings.xml`, `version.properties`, `CHANGELOG.md`, `docs/USER_MESSAGES.md`, `docs/store/PLAY_CONSOLE_ANSWERS.md`, `.agents/PROJECT_CONTEXT.md`
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/NicknameFlowTest.kt`, `TermsLinkTest.kt` (new, modeled on `PrivacyPolicyTest.kt`)

**Interfaces:**
- Consumes: `RankingView.nicknameRemoved`.
- Produces: `NicknameUi.removed: Boolean = false`; `NicknameFlow.openRemoved()`; `fun openTerms(open: (String) -> Boolean, onError: () -> Unit)` with `https://kal9941.github.io/salve-o-boneco/termos/`.

Copy: terms line `nickname_text_terms` "Ao salvar, você aceita os Termos de uso. Apelidos ofensivos são removidos.", link `nickname_button_terms` "Termos de uso"; removed title "Seu apelido foi removido", body "Ele foi denunciado e não segue os Termos de uso. Escolha outro para voltar ao ranking: é grátis e seus pontos continuam."; no browser: "Não deu pra abrir os termos: nenhum navegador encontrado."

- [ ] **Step 1: Write the failing tests:**
  - `openRemovedStartsEmptyAndFree`: `open`, `removed`, `initial == null`, no `paid`, no `freeChangeNote`.
  - `savingARemovedNicknameCloses`: after a save the UI is `NicknameUi()` with the `Saved` notice.
  - `failedSaveKeepsTheRemovedText`: offline → still `open` and `removed`.
  - `TermsLinkTest`: opens the exact URL; no browser → `onError`.
- [ ] **Step 2:** Run `./gradlew :androidApp:testDevDebugUnitTest --tests '*NicknameFlowTest*' --tests '*TermsLinkTest*'` → fails to compile.
- [ ] **Step 3:** Implement. The ranking opens `openRemoved()` instead of `open(null)` when `nicknameRemoved`, once per visit. The terms line shows in every mode except `paid`.
- [ ] **Step 4:** Bump the version, write the `CHANGELOG.md` entry, recount `@Test` and update every `R-COUNT` line.
- [ ] **Step 5:** Run the gates: `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug`, `node .agents/lint-agents.js`, `bash scripts/check-version.sh` → all green, 0 skipped.
- [ ] **Step 6:** Check the suite is idle (`[R-SUITECHECK]`), install on the operator's phone and check against `dev`: report, hide, show, offline, terms link, removed dialog, light and dark theme.
- [ ] **Step 7:** Ask for the commit; after the merge open the `T-NNN` with the impact on existing scenarios and publish its APK (`[R-SUITEHANDOFF]`). The review state needs 3 accounts: the suite asks the db for test data if it lacks them.

## After the plan (operator's word needed for each)

1. Publish the terms page and the privacy policy line.
2. `F-017` migration on `prod`.
3. AAB 0.10.0.1 (31): internal track, then the closed test.
