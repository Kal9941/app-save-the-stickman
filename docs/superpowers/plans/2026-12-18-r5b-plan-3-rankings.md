# R5-06 Rankings Diário · Semanal · Mensal Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps use checkbox (`- [ ]`) syntax.

**Goal:** the Ranking screen shows Diário (points of today) · Semanal · Mensal, says when each resets (Brasília, UTC−3), shows a turn card for each closed period the player was ranked in, and a "Meu histórico" sheet (mockups 45–48).

**Architecture:** `shared/ranking` adopts the db contract of `B-011` (rows `{position, nickname, totalPoints}`, kinds `daily`/`weekly`/`monthly`, `ranking_unseen_turns`, `mark_turns_seen`, `ranking_history`) behind `RankingSource`; two small state holders (`TurnQueue`, `HistoryLoader`) keep the logic testable; the app adds the turn card and the bottom sheet, with period labels from `java.time` in America/Sao_Paulo.

**Tech Stack:** Kotlin Multiplatform, Compose Material 3 (`ModalBottomSheet`), supabase-kt 3.9.

**Spec:** `docs/superpowers/specs/2026-12-18-r5b-points-nickname-ranking-design.md` part 3 (D-45, D-46); contract `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8 via `B-011`.

## Global Constraints

- Every reset is 00:00 America/Sao_Paulo; captions say "horário de Brasília (UTC−3)".
- No ranking logic in the app: positions, points, ties, snapshots, `best` come from the db.
- A failed turns/history call never blocks the list (turns: silently none; history: retry in the sheet).
- Reduced motion (animator scale 0) → the turn card appears without the pop.
- Tags documented in `PROJECT_CONTEXT.md` §10.11; copy only in `strings.xml`.
- Version 0.7.3.1 (code 15).

## Review Focus

1. Several unseen turns at once (day + week + month on a Monday the 1st) → one card at a time, oldest first, each marked seen when dismissed.
2. `mark_turns_seen` fails (offline) → the card still closes; it may come back next visit (no crash, no loop in the same visit).
3. History empty (no closed period yet) → a clear empty text, no "best" card.
4. Old route arg `overall` (saved state, older deep link) → opens Mensal.
5. Month name and year in labels: a turn of December seen in January says "dezembro de 2026" only when the year differs.

---

### Task 1: shared contract + state holders

**Files:** `shared/.../ranking/Ranking.kt`, `RankingView.kt`, `RankingRepository.kt`, new `RankingPeriods.kt`; tests `RankingViewTest.kt`, `RankingRepositoryTest.kt`, new `RankingPeriodsTest.kt`.

**Produces:**
- `enum class RankingKind(arg) { Daily("daily"), Weekly("weekly"), Monthly("monthly") }`; `fromArg("overall") == Monthly`, unknown/null → Daily.
- `RankingEntry(position: Int?, nickname: String?, totalPoints: Int? = null)`; `RowView(position, nickname, medal, points)`; `MeView { Ranked(row), NeedsNickname, NotScored }`.
- `@Serializable RankingTurn(period: String, periodStart: String, position: Int, points: Int, players: Int)` with `val kind: RankingKind`; `@Serializable HistoryRow(periodStart, position, points, players)`; `@Serializable RankingHistory(rows: List<HistoryRow>, best: HistoryRow? = null)`.
- `RankingSource`: `unseenTurns(): List<RankingTurn>`, `markTurnsSeen(kind, periodStart)`, `history(kind): RankingHistory`.
- `class TurnQueue(source)`: `current: StateFlow<RankingTurn?>`; `suspend fun load()` (failure → none, logged); `suspend fun dismiss()` (marks the current one seen, failure logged and ignored, then the next).
- `class HistoryLoader(source)`: `state: StateFlow<HistoryState>` (`Closed`, `Loading(kind)`, `Ready(kind, history)`, `Failed(kind)`); `suspend fun open(kind)`, `fun close()`.

- [ ] Tests first: kinds/fromArg; view points + medals + `NotScored`; repository request shapes (`ranking_unseen_turns` POST no params; `mark_turns_seen` `{"p_period","p_period_start"}`; `ranking_history` `{"p_period"}`) and parsing; queue order/dismiss/mark failure; history open/fail/close.
- [ ] Implement; `./gradlew :shared:allTests` green.

### Task 2: app screen, turn card, history sheet

**Files:** `ui/screens/ranking/RankingScreen.kt`, `RankingText.kt`, `RankingViewModel.kt`, new `RankingTurnCard.kt`, `RankingHistorySheet.kt`; `strings.xml`; test `RankingTextTest.kt`; scoring help rankings copy (`help_rankings_body`).

- [ ] Tests first (`RankingTextTest`): `monthName(12) == "dezembro"`; `periodLabel(Monthly, "2026-11-01", today 2026-12-18) == "novembro"`, year added when it differs (`"dezembro de 2026"` seen in 2027); `periodLabel(Weekly, "2026-12-07") == "07/12 a 13/12"`; `periodLabel(Daily, "2026-12-17") == "17/12"`.
- [ ] Tabs Diário · Semanal · Mensal (`ranking_tab_monthly` replaces `ranking_tab_overall`), captions per mockups 45/46, rows "N pts", "Meu histórico" (`ranking_button_history`) on the pinned row (ranked and not scored).
- [ ] Turn card (`ranking_turn_*`): title, big position, "Você ficou em Nº lugar", body with points, "começou do zero" line, "Ver o ranking de …" (dismiss + select that tab) and "Meu histórico" (dismiss + open the sheet for that kind); pop animation unless animator scale is 0.
- [ ] History sheet (`history_*`): title "Meu histórico · <tab>", best card, caption per kind, rows newest first, empty text, loading, retry.
- [ ] Gates green; phone check when unlocked and the suite idle; `T-021` + APK.
