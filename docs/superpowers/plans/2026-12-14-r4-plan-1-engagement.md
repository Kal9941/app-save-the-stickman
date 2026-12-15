# R4-01 Engagement Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A logged-in player sees a streak of won words of the day on Home, a milestone bonus row on the daily Result, and a weekly ranking tab; everything is computed by the db (`F-009`), the app only renders.

**Architecture:** New optional fields on the existing models (`Breakdown`, `DailyStatus`, `DailyCardState.*`, `ResultSummary`) carried to the screens; `RankingKind.Weekly` reuses the overall row shape and loader. No new screen, no new RPC call site.

**Tech Stack:** Kotlin Multiplatform `shared` (kotlinx.serialization, kotlin.test), Compose `androidApp`.

**Spec:** `docs/superpowers/specs/2026-12-14-r4-engagement-design.md` (mockups: artboards 29–31, page "R4 · engajamento").

## Global Constraints
- D-08: the app never computes a streak, a bonus or a weekly sum; it shows the db's numbers. Every new field is optional (default null/0) so states without it still parse.
- Contract (from `F-009`, confirm against the db's `B-NNN` before Task 5): `breakdown.streakDays`, `breakdown.streakBonus` (inside `total`, outside ×2); `daily_status.streak`, `nextMilestone`, `nextBonus`; `get_ranking('weekly')` rows `{position, nickname, totalPoints}`.
- Copy (pt-BR, mockups): "Sequência de N dias" (1: "Sequência de 1 dia") · "Acerte hoje e ganhe +B no Mº dia." · Result row "Sequência de N dias" · "+B" · "Próximo bônus aos M dias: +B. Errar ou pular um dia zera a sequência." · tab "Semanal" · caption "Pontos ganhos nesta semana, palavra do dia e bônus de sequência incluídos. Termina domingo às 23:59 e zera na segunda."
- `[R-SELECTOR]` tags in `PROJECT_CONTEXT.md` §10; `[R-UISTD]` colors from the theme (flame = `ForcaThemeExt.colors.points`); `[R-VERSION]` **0.5.0.1**; `[R-COUNT]`; `[R-COMMITOK]`/`[R-PUSH]` one commit at the end on approval; `[R-SUITEHANDOFF]` `T-NNN` + APK.

## Review Focus
1. Streak 0 or missing field (old state, guest, broken streak): no streak line, no crash, no "Sequência de 0 dias".
2. A lost daily: Result shows no bonus row and no next-milestone line claiming a bonus; Home card done-lost shows no streak.
3. Plurals: 1 dia / N dias in every streak text.
4. Weekly tab survives rotation and process restore (`RankingRoute(tab = "weekly")`, saved tab), and its "me" states match overall's (no nickname, not ranked).
5. `nextMilestone`/`nextBonus` null while `streak > 0`: show the count, hide the hint.

---

### Task 1: Models
**Files:** Modify `shared/.../game/GameModels.kt` (`Breakdown`), `shared/.../daily/Daily.kt` (`DailyStatus`, `DailyCardState`, `toCard`), `shared/.../ranking/Ranking.kt` (`RankingKind`). Test: `shared/src/commonTest/.../daily/DailyCardTest.kt`, `shared/src/commonTest/.../game/GameStateParsingTest.kt` (or the existing parsing test file), `shared/src/commonTest/.../ranking/RankingViewTest.kt`.

**Interfaces — Produces:** `Breakdown.streakDays: Int? = null`, `Breakdown.streakBonus: Int = 0`; `DailyStatus.streak: Int = 0`, `nextMilestone: Int? = null`, `nextBonus: Int? = null`; `data class Streak(val days: Int, val nextMilestone: Int?, val nextBonus: Int?)` with `DailyStatus.streak()` → `Streak?` (null when `streak <= 0`); `DailyCardState.Available(streak: Streak? = null)` and `Done(..., streak: Streak? = null)` (Available becomes a data class; `Locked`, `Unavailable`, `Failed`, `Loading` unchanged; `InProgress(errorsLeft, streak: Streak? = null)`); `RankingKind.Weekly("weekly")` declared between Daily and Overall.

- [ ] **Step 1: failing tests** — `streakParsedFromDailyStatus` (JSON with `streak` 6, `nextMilestone` 7, `nextBonus` 25 → `Available(Streak(6, 7, 25))`); `zeroStreakIsNull` (`streak` 0 / absent → `Available(null)`); `doneCarriesStreak`; `breakdownParsesStreakBonus` (`streakDays` 7, `streakBonus` 25; absent → null/0); `weeklyKindArg` (`RankingKind.Weekly.arg == "weekly"`, entries order Daily, Weekly, Overall); `weeklyViewLikeOverall` (`rankingView(Weekly, …)` rows with points, no time; `me` without position → `MeView.NotRanked`).
- [ ] **Step 2:** `./gradlew.bat :shared:testAndroidHostTest --tests "*DailyCardTest*" --tests "*RankingViewTest*" --tests "*Parsing*"` — Expected: FAIL (unresolved).
- [ ] **Step 3:** implement; `rankingView` treats Weekly as Overall (no time, `NotRanked`); fix the compile of every `DailyCardState.Available` use (`HomeLoader`, `DailyCard.kt`, tests).
- [ ] **Step 4:** same command — Expected: PASS; then `:shared:allTests` — Expected: PASS.

### Task 2: Result summary
**Files:** Modify `shared/.../game/ResultRows.kt`. Test: `ResultRowsTest.kt`.
**Interfaces — Produces:** `ResultSummary.streakDays: Int?`, `streakBonus: Int` (from `breakdown`); next milestone comes from `DailyStatus` on the Result (Task 4), not from the game.

- [ ] **Step 1:** `dailyMilestoneSummary` (fixture daily won with `streakDays` 7, `streakBonus` 25, `total` 73 → summary carries 7/25, `total` 73); `lostDailyHasNoBonus` (`streakBonus` 0).
- [ ] **Step 2:** run `--tests "*ResultRowsTest*"` — Expected: FAIL. **Step 3:** implement. **Step 4:** PASS.

### Task 3: Home card
**Files:** Modify `androidApp/.../ui/screens/home/DailyCard.kt`, `res/values/strings.xml` (+ plurals), `PROJECT_CONTEXT.md` §10.1.
**Tags:** `home_text_daily_streak`, `home_text_daily_streak_next`.

- [ ] **Step 1:** Available/InProgress/Done-won with a `Streak`: flame + `pluralStringResource(daily_streak, days)` and, when `nextMilestone`/`nextBonus` are set and the card is Available, "Acerte hoje e ganhe +B no Mº dia." (artboard 29). Nothing when `streak` is null.
- [ ] **Step 2:** `./gradlew.bat :androidApp:testDevDebugUnitTest` — Expected: PASS (`SelectorInventoryTest` green with the §10.1 rows and count).

### Task 4: Daily Result
**Files:** Modify `androidApp/.../ui/screens/result/ResultScreen.kt`, `DailyResultViewModel.kt` (expose the `DailyStatus` streak), `ForcaNavHost.kt` (pass it), strings, §10.6.
**Tags:** `result_text_streak` (+ `_label`), `result_text_streak_next`.

- [ ] **Step 1:** WinCard adds the row "Sequência de N dias" · "+B" (`ScoreRow`) after the ×2 row when `streakBonus > 0`; under the place card the line "Próximo bônus aos M dias: +B. Errar ou pular um dia zera a sequência." when won and the status gives `nextMilestone`/`nextBonus` (artboard 30). Lost: neither.
- [ ] **Step 2:** `:androidApp:testDevDebugUnitTest` — Expected: PASS.

### Task 5: Weekly tab
**Files:** Modify `androidApp/.../ui/screens/ranking/RankingScreen.kt`, `RankingText.kt` if the detail text branches on kind, strings, §10.11. (Repository/loader take `RankingKind` and pass `arg`: no change expected — confirm.)
**Tags:** `ranking_tab_weekly`.

- [ ] **Step 1:** three tabs Diário · Semanal · Geral (artboard 31); Weekly caption and empty text; rows and own row like Overall (points).
- [ ] **Step 2:** full gate `./gradlew.bat :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug` — Expected: exit 0.

### Task 6: Docs, version, phone, hand-off
- [ ] **Step 1:** 0.5.0.1 (code 7), CHANGELOG, README (counts, R4 nested item), `PROJECT_CONTEXT` §1, ROADMAP (§1, R4-01 `[x]`, table/§8 out), LOGS §2; `check-version`, docs lint — Expected: OK.
- [ ] **Step 2:** final review (fresh reviewer, most capable model), fixes RED→GREEN.
- [ ] **Step 3:** after the db's `B-NNN` is on `dev`: `[R-SUITECHECK]`, install, check on the phone (card streak line, weekly tab; a milestone only if the QA account reaches one — else from tests); `T-NNN` + APK with impact analysis (suite steps reading the ranking tabs and the daily card).
- [ ] **Step 4:** ask the operator to approve the commit (by path) and push.
