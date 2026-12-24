# Three Languages, Part 1: Texts, Formats and Switch — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The app reads fully in Portuguese, English or Spanish, and the player switches in Settings (`R6-09`, D-61, D-66).

**Architecture:** `values/` becomes English, `values-pt/` holds today's texts, `values-es/` is new. AppCompat's per-app language does the switching; a resource (`language_tag`) says which language is on screen, and dates, numbers and reset times follow it. The option stays off in `prod` until words exist in the three languages.

**Tech Stack:** Compose Material 3, `androidx.appcompat`, `java.time`, JUnit/`kotlin.test`.

**Spec:** `docs/superpowers/specs/2026-12-24-r6-languages-design.md` · Mockups 72–81 (canvas page "R6 · idiomas", approved 2026-12-24).

**Not here (part 2, after db `F-018`):** sending `p_language`, words and categories by language, reload after a switch, and practice packs. The sheet's note about an open game (mockup 73) also waits for part 2, when it becomes true. Pages in three languages (Privacy, Terms) and the store listing are stage 6; until then the links open the Portuguese pages.

## Global Constraints

- Portuguese on a phone in the Brasília time zone reads exactly as in 0.10.0.1.
- Languages: `pt`, `en`, `es`; any other phone language → English. US English; neutral Latin American Spanish with "tú", no regional terms.
- Names: "Salve o Boneco" · "Save the Stickman" · "Salva al Monigote" (`dev` keeps the " dev" suffix).
- `BuildConfig.LANGUAGES_ENABLED`: `dev` true, `prod` false. While false the app is pinned to Portuguese and shows no "Idioma" row, so a closed-test fix can still ship from `main`.
- Rankings, daily word and level still turn at 00:00 in Brasília; only the text changes to the player's local time.
- No user-facing text in Kotlin; standard components and theme tokens only (`[R-UISTD]`); touch targets ≥ 48 dp; both themes.
- `testTag`s never depend on the language; new ones enter `PROJECT_CONTEXT.md` §10 in the same change.
- One version bump: 0.11.0.1, code 32, with its `CHANGELOG.md` entry.
- No commit without the operator's approval (`[R-COMMITOK]`): one commit at the end.

> **Changed after the final review (2026-12-24):** the saved pin of Task 3 (`LanguagePin.kt`, `PinAction`) gave way to a hold that saves nothing (`LanguageHold.kt`, `heldLanguage`): the pin showed the phone's language in the first frame and in a reminder sent before the first open, and could erase a language chosen in the system screen. When `LANGUAGES_ENABLED` turns on in `prod`: restore the names in `src/prod/res/values{,-es}/app_name.xml` and delete `src/prod/res/xml/locales_config.xml` (`LanguageHoldTest` fails until both are done).

## Review Focus

1. Phone in French → English, not Portuguese (Task 2, `defaultFolderIsEnglish`).
2. Local time that is not a full hour, or a reset that falls on the previous day (St. John's, Los Angeles) → right day and time (Task 1, `resetFallsOnThePreviousDay`, `halfHourZone`).
3. A `prod` install pinned to Portuguese, updated to a version with the option on → follows the phone again, and a language the player chose is never overwritten (Task 3, `unpinsOnce`, `keepsThePlayersChoice`).
4. A placeholder lost or swapped in a translation → crash at runtime (Task 2, `samePlaceholders`).
5. The 9:00 reminder on Android 12 or older, where the application context ignores the app's language (Task 3, phone check on the older system or emulator; reported as not validated if none is available).

---

### Task 1: Dates, numbers and reset times by language

**Files:**
- Create: `androidApp/src/main/kotlin/com/kal9941/forca/ui/language/AppLanguage.kt`, `ResetTime.kt`
- Modify: `ui/screens/ranking/RankingText.kt`, `RankingScreen.kt`, `RankingTurnCard.kt`, `RankingHistorySheet.kt`, `ui/screens/points/ScoringHelpModel.kt`, `ScoringHelpScreen.kt`, `PointsScreen.kt`, the daily card and Result, `res/values/strings.xml`
- Test: `AppLanguageTest.kt`, `ResetTimeTest.kt` (new), `RankingTextTest.kt`, `ScoringHelpTextTest.kt`

**Interfaces:**
- Produces: `enum class AppLanguage(val tag: String) { Pt("pt"), En("en"), Es("es") }` with `companion fun of(tag: String): AppLanguage` (unknown → `En`) and `val locale: Locale` (`pt-BR`, `en-US`, `es-419`); `@Composable fun currentLanguage(): AppLanguage`, read from `R.string.language_tag`.
- Produces: `fun number(n: Int, lang: AppLanguage): String` (replaces `points` and `ptNumber`); `periodLabel`, `nextPeriodLabel`, `monthName` gain a last parameter `lang: AppLanguage`.
- Produces: `fun nextReset(kind: RankingKind, now: Instant, zone: ZoneId): ZonedDateTime`; `fun isBrasiliaTime(reset: ZonedDateTime): Boolean` (offset −03:00); `@Composable fun resetPhrase(reset: ZonedDateTime): String`.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun numbers() {
    assertEquals("1.240", number(1240, Pt)); assertEquals("1,240", number(1240, En))
}
@Test fun periods() { // today = 2026-12-24
    assertEquals("17/12", periodLabel(Daily, "2026-12-17", today, Pt))
    assertEquals("Dec 17", periodLabel(Daily, "2026-12-17", today, En))
    assertEquals("07/12 a 13/12", periodLabel(Weekly, "2026-12-07", today, Pt))
    assertEquals("Dec 7 – Dec 13", periodLabel(Weekly, "2026-12-07", today, En))
    assertEquals("07/12 al 13/12", periodLabel(Weekly, "2026-12-07", today, Es))
    assertEquals("novembro de 2025", periodLabel(Monthly, "2025-11-01", today, Pt))
    assertEquals("November 2025", periodLabel(Monthly, "2025-11-01", today, En))
    assertEquals("noviembre de 2025", periodLabel(Monthly, "2025-11-01", today, Es))
}
@Test fun unknownTagIsEnglish() = assertEquals(En, AppLanguage.of("fr"))
// now = 2026-12-24T15:00Z (a Thursday)
@Test fun resetFallsOnThePreviousDay() {
    assertEquals("2026-12-24T19:00", nextReset(Daily, now, LOS_ANGELES).toLocalDateTime().toString())
    assertEquals(DayOfWeek.SUNDAY, nextReset(Weekly, now, LOS_ANGELES).dayOfWeek)
    assertEquals("2026-12-31T19:00", nextReset(Monthly, now, LOS_ANGELES).toLocalDateTime().toString())
}
@Test fun halfHourZone() = assertEquals("2026-12-24T23:30", nextReset(Daily, now, ST_JOHNS).toLocalDateTime().toString())
@Test fun brasiliaKeepsMidnight() = assertTrue(isBrasiliaTime(nextReset(Daily, now, BRASILIA)))
```

- [ ] **Step 2: Run them.** `./gradlew :androidApp:testDevDebugUnitTest --tests '*AppLanguageTest' --tests '*ResetTimeTest' --tests '*RankingTextTest'` → fails to compile (names missing).
- [ ] **Step 3: Implement.** Month names from `Month.getDisplayName(TextStyle.FULL_STANDALONE, locale)`; the hand-written list goes away. `milestoneSummary` and `levelThresholds` receive their words ("dias", " e ") as parameters from resources.
- [ ] **Step 4: Move the reset texts to resources.**
  - `language_tag`; `reset_at_midnight` ("à meia-noite"); plural `reset_at_time` by the displayed hour ("à %1$s" / "às %1$s"), 12 h or 24 h as the phone is set.
  - `daily_available_body`, `daily_in_progress_body`, `daily_done_body`, `daily_done_lost_body`, `daily_unavailable_body`, `result_daily_position`, `result_daily_not_scored` receive the phrase in place of "à meia-noite".
  - `ranking_caption_daily/weekly/monthly`, `help_levels_body_monthly`, `help_rankings_body` stay as they are for a Brasília-time phone; each gains a `_local` version with the local weekday or date and time ("no seu horário").
  - The spoken "Nº" of `RankingScreen` uses a new `ranking_row_description`.
- [ ] **Step 5: Run the androidApp unit tests** → all pass.

### Task 2: Texts in three languages

**Files:**
- Move: `res/values/strings.xml` → `res/values-pt/strings.xml`
- Create: `res/values/strings.xml` (English), `res/values-es/strings.xml`, `src/{dev,prod}/res/values{,-pt,-es}/app_name.xml`
- Modify: `androidApp/build.gradle.kts` (drop both `resValue("string", "app_name", …)`; `bundle { language { enableSplit = false } }`)
- Test: `androidApp/src/test/kotlin/com/kal9941/forca/StringsParityTest.kt`

**Interfaces:**
- Consumes: every string of Task 1. Produces: the same resource names in the three folders.

- [ ] **Step 1: Write the failing test**, parsing the three XML files:
  - `sameNames`: the sets of `string` and `plurals` names are equal in the three.
  - `samePlaceholders`: for each name, the set of `%n$x` is equal in the three; for plurals, in each `other`.
  - `pluralsHaveOneAndOther`: in the three; `pt` and `es` also have `many` (lint `MissingQuantity`), equal to `other`.
  - `defaultFolderIsEnglish`: `language_tag` is `en` / `pt` / `es` and `app_name` (`prod`) matches the Global Constraints.
  - `noPortugueseLeft`: no English or Spanish text contains `ã`, `õ`, `ç` or "você".
- [ ] **Step 2: Run it** → fails (folders missing).
- [ ] **Step 3: Write the texts.** Mockups 74–81 fix the wording they show. Fixed terms, the same everywhere:

| pt | en | es |
|---|---|---|
| Palavra do dia | Word of the day | Palabra del día |
| Dica | Hint | Pista |
| Partida | Game | Partida |
| Treino | Practice | Práctica |
| Sequência | Streak | Racha |
| Apelido | Nickname | Apodo |
| Nível · pts | Level · pts | Nivel · pts |
| Convidado | Guest | Invitado |
| boneco | stickman | monigote |
| Nº (posição) | #N | N.º |
| Denunciar · Ocultar | Report · Hide | Denunciar · Ocultar |

- [ ] **Step 4: Run the test and `./gradlew :androidApp:lintDevDebug`** → pass, no `MissingTranslation`, `ExtraTranslation` or `MissingQuantity`.

### Task 3: The switch

**Files:**
- Create: `ui/language/LanguagePin.kt`, `ui/screens/settings/LanguageSheet.kt`, `res/xml/locales_config.xml`
- Modify: `gradle/libs.versions.toml`, `androidApp/build.gradle.kts`, `AndroidManifest.xml`, `themes.xml`, `MainActivity.kt`, `SettingsScreen.kt`, `ForcaNavHost.kt`, `reminder/DailyReminderWorker.kt`, Home title
- Test: `LanguagePinTest.kt`, `SelectorInventoryTest.kt`

**Interfaces:**
- Consumes: `AppLanguage`, `currentLanguage()`.
- Produces: `sealed interface PinAction { None; PinPortuguese; FollowPhone }` and `fun pinAction(enabled: Boolean, pinned: Boolean): PinAction`; `@Composable fun LanguageSheet(current: AppLanguage, onChoose: (AppLanguage) -> Unit, onClose: () -> Unit)`; `SettingsScreen(…, language: AppLanguage?, onLanguage: () -> Unit)` (null = no row).
- Tags: `settings_button_language`, `language_sheet`, `language_button_pt|en|es`, `language_button_close`.

- [ ] **Step 1: Write the failing tests**

```kotlin
@Test fun offPinsPortuguese() = assertEquals(PinPortuguese, pinAction(enabled = false, pinned = false))
@Test fun offStaysPinned() = assertEquals(None, pinAction(enabled = false, pinned = true))
@Test fun unpinsOnce() = assertEquals(FollowPhone, pinAction(enabled = true, pinned = true))
@Test fun keepsThePlayersChoice() = assertEquals(None, pinAction(enabled = true, pinned = false))
```

- [ ] **Step 2: Run them** → fail to compile.
- [ ] **Step 3: Platform.** `androidx.appcompat:appcompat` 1.8.0; `MainActivity : AppCompatActivity`; `Theme.Forca` parent `Theme.AppCompat.Light.NoActionBar`; `AppLocalesMetadataHolderService` with `autoStoreLocales` = true; `android:localeConfig` with `en`, `pt`, `es`; `LANGUAGES_ENABLED` per flavor. `pinAction` runs in `MainActivity.onCreate`, its flag in the existing preferences (`language_pinned`).
- [ ] **Step 4: Screens (mockups 72, 73).** Row "Idioma" under "Modo escuro" with the current name; sheet with Português, English, Español (names never translated, the same in the three files), the current one marked and announced as selected; choosing calls `AppCompatDelegate.setApplicationLocales` and closes the sheet; choosing the current one only closes it. The player stays in Settings.
- [ ] **Step 5: Reminder.** Texts and channel name come from `ContextCompat.getContextForLanguage(applicationContext)`; the channel is created again on each notification, so its name follows the language.
- [ ] **Step 6: Home title** in one line: automatic size between 28 and 40 sp.
- [ ] **Step 7: Run the androidApp unit tests** → all pass, selector inventory included.

### Task 4: Fit, documents and delivery

- [ ] **Step 1: Documents:** `PROJECT_CONTEXT.md` (§1 counts, §10 tags, language section), `AGENTS.md` `[R-COMMENT]` (UI text in three languages, parity test), `docs/USER_MESSAGES.md` (the source is `values-pt`), `README.md`, `CHANGELOG.md`, `version.properties`, `ROADMAP.md`.
- [ ] **Step 2: Gates:** `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug`, `node .agents/lint-agents.js`, `bash scripts/check-version.sh` → all pass. Also `:androidApp:assembleProdRelease`: the shrinker must keep the three languages (`aapt2 dump configurations`).
- [ ] **Step 3: Phone** (`[R-SUITECHECK]` first; connected device, `dev`): the three languages on every screen, light and dark, font at 130%, with no cut text; switch during an open game and return to it; phone in French → English; time zone of Los Angeles; reminder text. Restore the phone's settings afterwards.
- [ ] **Step 4: Final review** of the whole change, then the operator's approval to commit; after the merge, `T-040` to the suite with the APK (switch, texts by tag, Portuguese unchanged).
