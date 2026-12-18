# R5-04 Scoring help Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** a "?" on the Points screen opens "Como funciona a pontuação", a screen that explains scoring with a computed example and short sections (mockups 41 and 44).

**Architecture:** `shared` computes the example and carries the streak milestones in `GameConfig` (new read of `streak_milestones`, already readable by clients); the app adds `ScoringHelpRoute` with a thin ViewModel over the cached `ConfigRepository`, and the "?" in the Points header.

**Tech Stack:** Kotlin Multiplatform (`shared`), Jetpack Compose (`androidApp`), supabase-kt 3.9 Postgrest.

**Spec:** `docs/superpowers/specs/2026-12-18-r5b-points-nickname-ranking-design.md` part 1 (D-43).

## Global Constraints

- Every number on the screen comes from the server config (`game_rules`, `difficulty_points`, `level_config`, `streak_milestones`); none hard-coded.
- Copy in pt-BR, sentence case, only in `strings.xml`; tags documented in `PROJECT_CONTEXT.md` §10 (`SelectorInventoryTest`).
- UI only from `Standards.kt` (`ScreenHeader`, `StandardCard`, `LoadingSection`); theme tokens only.
- Version: 0.7.1.1 (FEATURE digit), versionCode 13.

## Review Focus

1. Config with a milestone list empty (table empty or not readable) → the Sequência section says the streak gives bonuses without listing milestones; the screen never crashes.
2. Example when `max_error_bonus` caps the bonus or `min_solved_points` lifts the total → the example follows the same rule as the server (`max(minSolved, base + min(left × bonus, maxBonus) − hintCost)`).
3. Opening the help after process death (cache empty) → loading, then the screen; offline → the retry button, not a crash.
4. Long texts at large font scale → the screen scrolls (one `LazyColumn`).
5. Back from the help returns to Points without reloading it.

---

### Task 1: shared — milestones in the config and the computed example

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/config/ConfigModels.kt`, `ConfigRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/kal9941/forca/shared/config/ScoringExample.kt`
- Test: `shared/src/commonTest/kotlin/com/kal9941/forca/shared/config/ScoringExampleTest.kt`

**Interfaces:**
- Produces: `@Serializable data class StreakMilestone(val days: Int, val bonus: Int)`; `GameConfig(levels, rules, difficulty, milestones: List<StreakMilestone> = emptyList())` (sorted by `days`); `data class ScoringExample(val base: Int, val errors: Int, val chancesLeft: Int, val chanceBonus: Int, val hints: Int, val hintCost: Int, val total: Int)`; `fun scoringExample(config: GameConfig, difficulty: String = "medium", errors: Int = 2, hints: Int = 1): ScoringExample`.

- [ ] **Step 1: failing tests** — `exampleWithDefaultRules` (maxErrors 6, errorBonus 3, maxErrorBonus 15, hintCost 5, minSolved 1, medium 20 → chancesLeft 4, chanceBonus 12, total 27); `bonusIsCapped` (maxErrorBonus 10 → chanceBonus 10, total 25); `totalNeverBelowMinimum` (medium 2, hintCost 5, errorBonus 0, minSolved 1 → total 1); `missingDifficultyCountsZero`; `milestonesParseFromRows` (`[{"days":7,"bonus":25},{"days":3,"bonus":10}]` decoded with `ConfigJson` → sorted 3, 7).
- [ ] **Step 2:** `./gradlew :shared:allTests` → FAIL (unresolved `scoringExample`).
- [ ] **Step 3:** implement; `ConfigRepository.load()` adds a fourth `async` read of `streak_milestones` (`timed("select", "streak_milestones")`), sorted by `days`.
- [ ] **Step 4:** `./gradlew :shared:allTests` → PASS.

### Task 2: app — "?" on Points and the help screen

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/screens/points/ScoringHelpScreen.kt`, `ScoringHelpViewModel.kt`
- Modify: `PointsScreen.kt` (header `trailing` = "?" button), `navigation/ForcaNavHost.kt` (`@Serializable data object ScoringHelpRoute`), `res/values/strings.xml`
- Docs: `PROJECT_CONTEXT.md` §10.2 + new §10.14 + §10.0 row + §1 count, `AGENTS.md` §13 if a new component, `CHANGELOG.md`, `version.properties`

**Interfaces:**
- Consumes: Task 1 `GameConfig.milestones`, `scoringExample(config)`.
- Produces: tags `points_button_help`; `help_button_back`, `help_text_title`, `help_card_example`, `help_text_example_title`, `help_text_example_base`, `help_text_example_chances`, `help_text_example_hint`, `help_text_example_total`, `help_card_<section>` + `help_text_<section>_title` / `help_text_<section>_body` for sections `word`, `chances`, `hints`, `daily`, `streak`, `lost`, `levels`, `rankings`, `practice`; `help_loading`, `help_button_retry`.

- [ ] **Step 1:** failing test `ScoringHelpTextTest` (app unit): `helpSections(config)` returns the 9 section ids in mockup order and the streak body args list the milestones "3 dias +10, 7 dias +25…" (formatted by a pure helper `milestoneText(milestones): String?`, null when empty).
- [ ] **Step 2:** run → FAIL.
- [ ] **Step 3:** implement the screen per mockup 44 (example card first, then one card per section, `LazyColumn`), the VM (`Loading` → `Ready(config)` / `Failed`; offline → `help_button_retry` + notice), the route and the "?" (`points_button_help`, 48 dp, `contentDescription` "Como funciona a pontuação"). Rankings section copy: Diário/Semanal/Mensal as in D-45 (shipped before R5-06 lands: say "Diário: pontos de hoje" only after R5-06; until then the current rules — Diário: palavra do dia; Semanal; Geral).
- [ ] **Step 4:** full gates `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug` green; docs lint.
- [ ] **Step 5:** phone (suite idle): Points → "?" → help shows the example "27 pontos" and the milestones; back → Points. T-NNN + APK for the suite.
