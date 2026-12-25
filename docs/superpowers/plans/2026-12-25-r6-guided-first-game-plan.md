# Guided First Game Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Who never played learns the game by playing one fixed word, gets 20 points once, and is shown the ranking and the history (`R6-10`, `B-018`).

**Architecture:** `shared/guide/` holds an immutable `GuideGame` (step + `PracticeGame` board) and `WelcomeBonus` (claim, kept for later when it fails). The real `GameScreen` receives an optional `GuideOverlay`; without it nothing changes. One `GuideRoute` draws every stage, so back and process death have a single rule: the guide starts over.

**Tech Stack:** Kotlin Multiplatform `shared`, Compose, supabase-kt, `kotlin.test`, Ktor `MockEngine`.

**Spec:** `docs/superpowers/specs/2026-12-25-r6-guided-first-game-design.md` · mockups 82–94 · contract: `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 (`claim_welcome_bonus`).

## What the code showed (changes to the design)
1. **The suite clears the app and opens it without extras**, so every guest scenario would meet the guide. New extra `qa_guide=false` (`dev` only) marks the guide as seen; the suite adds it to its clean start, in one place (`tests/support/appLifecycle.js`). `qa_guest` and the QA login also mark it. The design said the suite would not change.
2. **MAÇÃ and APPLE are in the online pool** (`r1-words`, `en-words`): the player could get the same word right after the guide, and D-24 forbids online words in the APK. Request to the db: take both out of the draw, on `dev`, and on `prod` with `F-020`. ARAÑA is free.
3. **`prod` has no `F-020` yet.** The guide only opens when `game_rules.welcome_bonus_points` exists, so a store build works before and after that migration. `profiles.welcome_bonus` is never selected: the column is missing on `prod`, and the claim's answer is enough.

## Global Constraints
- Shown on "Jogar" only when: 0 points, 0 solved words, no open game, guide not seen on this device, `welcomeBonusPoints` not null. Never from the word of the day.
- Script, words, letters and hints exactly as in the spec; numbers and letters in texts are placeholders; maximum errors, hint cost and bonus come from the server config.
- `GameController` and `PracticeGame` do not learn about the guide.
- The three languages in the same change; the word and hints are per-language content in code, not string resources.
- Tags with prefix `guide_`, in `PROJECT_CONTEXT.md` §10 in the same commit. While the guide is open the game's own tags keep their names.
- Log `event guide step <n>|skipped|finished|bonus granted|already|pending`; never the word.
- Version 0.13.0.1, code 34. One commit at the end, with the operator's approval.

## Review Focus
1. Double tap or a tap on the wrong control → the step never advances twice or by accident (Task 1, `onlyTheExpectedMoveAdvances`).
2. The claim's answer is lost → the next try gets `granted: false`, and the player still sees the points (Task 2, `lostAnswerStillCounts`).
3. A pending claim and another player signs in → never claimed for them (Task 2, `pendingBelongsToItsPlayer`).
4. "Jogar" tapped before Home reloads, after the guide was finished or skipped → a normal game (Task 3, `seenWinsOverAStaleHome`).
5. Short screen, 130% font or phone animations off → the control of the step is visible and the arrow points at it (Task 5, phone).

---

### Task 1: The guide's rules

**Files:**
- Create: `shared/.../guide/GuideScript.kt`, `guide/GuideGame.kt`, `guide/GuideFlow.kt`
- Test: `GuideGameTest.kt`, `GuideFlowTest.kt`

**Interfaces:**
- Consumes: `PracticeWord`, `PracticeGame`, `GameState`.
- Produces: `data class GuideScript(val word: PracticeWord, val letter: Char, val mistake: Char)`; `fun guideScript(language: String): GuideScript` (unknown → `en`).
- Produces: `enum class GuideStep { Intro, FirstLetter, LetterDone, Mistake, MistakeDone, Hint, Free, Lost, Won }`; `sealed interface GuideTarget { Next; TakeHint; data class Key(val letter: Char) }`.
- Produces: `data class GuideGame(script, maxErrors: Int, hintCost: Int, step, board)` with `val target: GuideTarget?`, `fun next()`, `fun guess(letter: Char)`, `fun hint()`, `fun retry()`, each returning a `GuideGame`, and `fun toState(): GameState` (kind `Normal`, `hintCost` of the rules).
- Produces: `enum class GuideStage { Play, Win, SignIn, Ranking, RankingExample, History, Done }`; `fun stageAfter(stage: GuideStage, isGuest: Boolean, online: Boolean): GuideStage`; `fun opensGuide(profile: Profile, rules: GameRules, seen: Boolean): Boolean`.

Hints (first one from the spec):

| | 2 | 3 |
|---|---|---|
| MAÇÃ | "Pode ser vermelha ou verde." | "A bruxa deu uma para a Branca de Neve." |
| APPLE | "It can be red or green." | "They say one a day keeps the doctor away." |
| ARAÑA | "Tiene ocho patas." | "Teje una tela para atrapar su comida." |

- [ ] **Step 1: Write the failing tests**
  - `scriptReachesFreePlay`: for each language, `next`, letter, `next`, mistake, `next`, hint → `Free`, 4 errors left, 1 hint shown, the letter open and the mistake missed.
  - `onlyTheExpectedMoveAdvances`: in every guided step, any other key, `hint()` or `next()` returns the same object.
  - `freePlayFollowsTheRules`: solving → `Won`; 4 more misses → `Lost`; a hint in `Free` costs no step.
  - `retryRestartsFreePlay`: after `Lost`, `retry()` equals the state on entering `Free`.
  - `looksLikeANormalGame`: `toState()` has kind `Normal` and the `hintCost` given; `word` is null until the end.
  - `everyScriptFitsTheKeyboard`: 3 hints, the letter is in the word, the mistake is not, every letter folds to A–Z.
  - `stagesByPlayer`: guest online Win → SignIn; account Win → Ranking; SignIn as guest → RankingExample, as account → Ranking; both → History → Done; offline Win → Done.
  - `opensOnlyForANewPlayer`: one case per condition of the Global Constraints.
- [ ] **Step 2: Run** `./gradlew :shared:allTests` → fails to compile.
- [ ] **Step 3: Implement**, then run again → all pass.

### Task 2: The welcome bonus

**Files:**
- Create: `shared/.../guide/WelcomeBonus.kt`
- Modify: `config/ConfigModels.kt`, `profile/ProfileRepository.kt`, `auth/AuthGateway.kt`, `auth/AccountSession.kt`
- Test: `WelcomeBonusTest.kt`, `ProfileRepositoryTest.kt`, `ConfigParsingTest.kt`, `AccountSessionTest.kt`

**Interfaces:**
- Produces: `GameRules.welcomeBonusPoints: Int? = null` (`welcome_bonus_points`); `data class BonusClaim(val granted: Boolean, val amount: Int)`; `ProfileRepository.claimWelcomeBonus(): BonusClaim`; `AuthGateway.userId(): String?`.
- Produces: `class WelcomeBonus(store: SettingsStore, userId: suspend () -> String?, claim: suspend () -> BonusClaim)` with `suspend fun claim(): BonusOutcome` and `suspend fun flush(): Int?` (points that arrived now); `sealed interface BonusOutcome { data class Granted(val points: Int); data object Already; data object Pending }`.
- Key `guide_bonus_pending` = the player's id, written before the call and removed by any answer.

- [ ] **Step 1: Write the failing tests**
  - `grantedOnce`: granted → `Granted(20)`, nothing pending; claiming again → `Already`.
  - `offlineKeepsIt`: `AppError.Offline` → `Pending`; `flush()` later → 20, and a second `flush()` → null without a call.
  - `lostAnswerStillCounts`: pending from an earlier try and `granted: false` → the amount, not `Already`.
  - `pendingBelongsToItsPlayer`: `flush()` with another id → no call, pending removed.
  - `anyFailureKeepsIt`: a server error is `Pending` too, never a crash.
  - Repository: posts to `/rpc/claim_welcome_bonus`, no parameters. Config without the column → null.
  - `bonusAloneNeedsNoWarning` (D-34): `Profile(20, 1, wordsSolved = 0)` → switches without `NeedsConfirm`; a solved word or an open game keeps the warning. The existing case `Profile(140, 2)` gains `wordsSolved = 7`.
- [ ] **Step 2: Run** → fails to compile. **Step 3: Implement.** The warning's condition becomes `wordsSolved > 0 || hasOpenGame`: points only come from solved words or from the bonus.
- [ ] **Step 4: Run** `./gradlew :shared:allTests` → all pass.

### Task 3: The guided game on the real screen

**Files:**
- Create: `ui/components/GuideBalloon.kt`, `ui/components/GuideArrow.kt`, `ui/screens/guide/GuideViewModel.kt`, `ui/screens/guide/GuideIntroScreen.kt`, `shared/.../guide/GuideSeen.kt`
- Modify: `ui/screens/game/GameScreen.kt`, `ui/components/Keyboard.kt`, `ui/theme/Color.kt`, `HomeLoader.kt`, `ForcaNavHost.kt`, `AppContainer.kt`, the three `strings.xml`
- Test: `HomeLoaderTest.kt`, `GuideSeenTest.kt`, `GuideTextTest.kt` (androidApp), theme contrast test

**Interfaces:**
- Consumes: Tasks 1 and 2.
- Produces: `data class GuideOverlay(val target: GuideTarget?, val text: String, val beside: Boolean, val onNext: (() -> Unit)?, val onSkip: () -> Unit)`; `GameScreen(…, guide: GuideOverlay? = null)`.
- Produces: `class GuideSeen(store)` with `val seen: Boolean`, `fun mark()`, `fun clear()` (key `guide_seen`); `HomeState.Ready.newPlayer: Boolean`.
- Tags: `guide_text_balloon`, `guide_button_next`, `guide_button_skip`, `guide_button_start`, `guide_image_arrow`, `guide_text_title`.

- [ ] **Step 1: Write the failing tests:** `newPlayerComesFromProfileAndRules`; `seenWinsOverAStaleHome` (`newPlayer` true and seen → normal game); `everyStepHasItsText` (each step 1–7 maps to a text resource, step 3 has its own per language); the arrow color passes the contrast test in both themes.
- [ ] **Step 2: Run** → fails to compile.
- [ ] **Step 3: `GameScreen`.** With `guide`: "Pular" at the end of the header; the balloon takes the "Dicas" card's place in steps 2–5, the keyboard's in step 6, and sits beside the figure in step 7 until the first key. Keys and hint button keep today's look; a tap on anything but the target makes the arrow jump once. The arrow is placed from the target's measured bounds (`onGloballyPositioned`), moves 10 dp, is still when the animator scale is 0 (reuse `reducedMotion()`), and has no pointer input.
- [ ] **Step 4: Screen reader.** The balloon is a polite live region and takes the focus when its step opens.
- [ ] **Step 5: Entry.** `onPlay` opens `GuideRoute` when `newPlayer && !seen`; "Pular" marks it as seen and opens a normal game in its place; back goes Home and marks nothing.
- [ ] **Step 6: Run** both modules' tests → all pass.

### Task 4: After the game, Settings and the suite's extra

**Files:**
- Create: `ui/screens/guide/GuideWinScreen.kt`, `GuideSignInScreen.kt`, `GuideHistoryScreen.kt`, `GuideExamples.kt`
- Modify: `RankingScreen.kt`, `RankingHistorySheet.kt` (rows `internal`), `SettingsScreen.kt`, `HomeViewModel.kt`, `QaCommand.kt`, `MainActivity.kt`, `ForcaNavHost.kt`, the three `strings.xml`
- Test: `QaCommandTest.kt`, `GuideExamplesTest.kt`, `SelectorInventoryTest.kt`, `StringsParityTest.kt`

**Interfaces:**
- Produces: `RankingScreen(…, guide: (@Composable () -> Unit)? = null, example: Boolean = false)`; `const val QA_EXTRA_GUIDE = "qa_guide"`; `fun parseQaGuide(extras, enabled): Boolean?` (`true` opens it again, `false` marks it as seen, null = no extra); `SettingsScreen(…, onHowTo: () -> Unit)`.
- Tags: `guide_text_word`, `guide_card_bonus`, `guide_button_continue`, `guide_button_retry`, `guide_button_google`, `guide_button_later`, `guide_text_example`, `guide_button_play`, `guide_button_home`, `settings_button_howto`.

- [ ] **Step 1: Write the failing tests:** `parseQaGuide` for the three values and always null in `prod`; the example ranking has the player last and no real nickname; the example history has 3 closed days and a best position among them.
- [ ] **Step 2: Win** (mockup 89): the word, the bonus card (`Granted`), "Seus 20 pontos chegam quando a conexão voltar" (`Pending`), no card (`Already`); "Nas próximas partidas" with the base points, error bonus and hint cost of the config. Losing shows "Tentar de novo".
- [ ] **Step 3: Sign-in** (90): `GoogleFlow` and `AccountInUseDialog` as in Home; then the nickname dialog, once. Cancelling Google stays on the screen; closing the nickname goes on.
- [ ] **Step 4: Ranking** (91, 92): with an account, `RankingViewModel` on the day's tab, turn card suppressed; the example uses fixed rows, inert tabs and the "Exemplo" label. Failing to load goes on to the history.
- [ ] **Step 5: History** (93): always the example. "Jogar valendo pontos" → Home + a normal game; "Ir para o início" → a fresh Home. Reaching the win marks the guide as seen.
- [ ] **Step 6: Pending bonus:** Home calls `flush()` after it loads; when points arrive, it reloads quietly and shows the notice "Seus 20 pontos de boas-vindas chegaram!" (`docs/USER_MESSAGES.md`).
- [ ] **Step 7: Settings** (94): row "Como jogar" / "Refaça a partida guiada", guest and account; absent without `welcomeBonusPoints`. An account skips the sign-in.
- [ ] **Step 8: Run** both modules' tests → all pass.

### Task 5: Check on `dev`, documents and delivery

- [ ] **Step 1: Contract on `dev`:** a guest claims twice → 20 then `granted: false`, `total_points` 20.
- [ ] **Step 2: Documents:** `PROJECT_CONTEXT.md` (§1, §8, §10), `AGENTS.md` (`[R-UISTD]` rows, log line, `qa_guide`), `docs/USER_MESSAGES.md`, the design (the three changes above), `README.md`, `CHANGELOG.md`, `version.properties`, `ROADMAP.md`; `B-018` done.
- [ ] **Step 3: Gates:** `./gradlew --parallel :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug`, docs lint, `scripts/check-version.sh`.
- [ ] **Step 4: Phone** (POCO over Wi-Fi, `[R-SUITECHECK]` first, the operator's session kept aside): the three languages to the end; "Pular"; back in the middle; losing and trying again; connection cut before the last letter; replay from Settings; light and dark, 130% font, animations off, a small screen size.
- [ ] **Step 5: Final review** by a fresh reviewer, then the operator's approval to commit. After the merge, `T-042` with the APK, telling the suite to add `qa_guide=false` to its clean start **before** using this APK.

## Left after this plan
- `prod`: `F-020` and the word change on the db, only when the operator asks. Until then the guide stays hidden there.
- Next, in the order the operator chose: the minor fixes of part 2 together with the English and Spanish practice packs (`B-019`).
