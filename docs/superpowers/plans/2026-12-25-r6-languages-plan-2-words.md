# Three Languages, Part 2: Words by Language Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Who plays in English or Spanish guesses words, hints and categories in that language, in normal games, the word of the day and offline practice (`R6-09`, `B-016`).

**Architecture:** One function, `playLanguage()`, tells the language on screen at the moment of each call. The repositories send it as `p_language`; the server decides the rest (an open game keeps its language). Practice gets one pack and one played list per language.

**Tech Stack:** Kotlin Multiplatform `shared`, supabase-kt, AppCompat per-app language, `kotlin.test`, Ktor `MockEngine`.

**Spec:** `docs/superpowers/specs/2026-12-24-r6-languages-design.md` ("How the word language works", stage 4) · contract: `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 · mockup 73 (note in the language sheet).

**Not here:** the remaining word batches and the practice packs (db `F-018`), pages and store listing (stage 6), turning the languages on in `prod`, the guided first game (`R6-10`).

## Global Constraints

- Languages `pt`, `en`, `es`; the value sent is the resource `language_tag`, never the phone's language.
- `LANGUAGES_ENABLED` stays `true` in `dev` and `false` in `prod`: while false the app always sends `pt`.
- `p_language` goes only on `start_or_resume_game`, `start_daily` and `daily_status`.
- An open game and today's attempt keep their own language; the app never discards one because of a switch.
- No practice word from another language, and no online word in a practice pack (D-24).
- The Portuguese played list keeps its key `practice_played`: an update does not restart it.
- Texts in the three languages in the same change (`StringsParityTest`); tags never depend on the language.
- One version bump: 0.12.0.1, code 33, with its `CHANGELOG.md` entry.
- No commit without the operator's approval (`[R-COMMITOK]`): one commit at the end.

## Review Focus

1. Language switched with the app open → the very next start uses the new one, without reopening the app (Task 1, `readsTheLanguageOnEveryCall`).
2. A game started in another language → it is resumed with its own word, category and hints (Task 1, `keepsTheLanguageOfTheGame`).
3. Offline in a language with no pack yet → no practice button, and never Portuguese words (Task 2, `noPackNoPractice`).
4. Practice screen restored by the system after a switch to a language with no pack → back to the previous screen, no crash (Task 2, `practiceNeedsAPack`).
5. The language has no word left or none yet (`JF008`) → today's notice and back to Home (existing `noWordEmitsNoWord`; the QA account in English on the phone, Task 3).

---

### Task 1: Send the language

**Files:**
- Modify: `shared/.../game/GameRepository.kt`, `game/GameModels.kt`, `game/GameError.kt`, `game/GameController.kt`, `daily/DailyRepository.kt`; `androidApp/.../AppContainer.kt`, `ui/language/LanguageHold.kt`
- Test: `GameRepositoryTest.kt`, `DailyRepositoryTest.kt`, `GameParsingTest.kt`, `GameControllerTest.kt`

**Interfaces:**
- Produces: `class GameRepository(client: SupabaseClient, language: () -> String)`, `class DailyRepository(client: SupabaseClient, language: () -> String)`; no default value, so no caller can forget it.
- Produces: `GameState.language: String = "pt"` (last field); `GameError.UnknownLanguage` for `JF026`, appended at the end of the enum (a test reads the order).
- Produces: `fun Context.playLanguage(enabled: Boolean): AppLanguage` in `LanguageHold.kt` = `AppLanguage.of(inAppLanguage(enabled).getString(R.string.language_tag))`.

- [ ] **Step 1: Write the failing tests**

```kotlin
// GameRepositoryTest (DailyRepositoryTest: the same for start_daily and daily_status)
@Test fun startSendsTheLanguage() = runTest {
    repo(ok(), language = { "es" }).start()
    assertEquals("""{"p_language":"es"}""", bodyOf(requests.single()).toString())
}
@Test fun readsTheLanguageOnEveryCall() = runTest {
    var lang = "pt"
    val r = repo(ok(), language = { lang })
    r.start(); lang = "en"; r.start()
    assertEquals(listOf("pt", "en"), requests.map { bodyOf(it)["p_language"]!!.jsonPrimitive.content })
}
@Test fun movesDoNotSendTheLanguage() = runTest {
    val r = repo(ok(), language = { "en" }); r.guess(7, 'A'); r.hint(7); r.get(7)
    assertTrue(requests.none { "p_language" in bodyOf(it) })
}
// GameParsingTest: "language":"en" in the JSON → "en"; field absent → "pt"
@Test fun keepsTheLanguageOfTheGame()
@Test fun unknownLanguageCode() = assertEquals(GameError.UnknownLanguage, AppError.Contract("JF026").gameError())
// GameControllerTest
@Test fun unknownLanguageFailsTheStart() // JF026 on start → GameEvent.Failed(GameAction.Start)
```

`startCallsStartDaily` now expects `{"p_language":"pt"}` instead of `{}`: the contract changed (`B-016`).

- [ ] **Step 2: Run them.** `./gradlew :shared:allTests` → fails to compile (`language` missing).
- [ ] **Step 3: Implement.** `AppContainer` passes `{ context.playLanguage(BuildConfig.LANGUAGES_ENABLED).tag }` to both. The 9:00 reminder needs nothing: it already calls `container.daily.status()`.
- [ ] **Step 4: Log the language of the game.** `GameController.start()` logs `ForcaLog.event("game", "language", game.language)` once per started or resumed game, never the word. This is what the suite reads.
- [ ] **Step 5: Run** `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest` → all pass.

### Task 2: Practice by language and the sheet's note

**Files:**
- Create: `androidApp/.../practice/PracticePacks.kt`
- Modify: `shared/.../practice/PracticeDeck.kt`, `AppContainer.kt`, `GameViewModel.kt`, `OfflineScreen.kt`, `ForcaNavHost.kt`, `LanguageSheet.kt`, the three `strings.xml`, `scripts/check-practice-pack.sh`
- Test: `PracticeDeckTest.kt`, `PracticePackAssetTest.kt`, `PracticePacksTest.kt` (new), `SelectorInventoryTest.kt`

**Interfaces:**
- Consumes: `playLanguage()` (Task 1).
- Produces: `fun practicePlayedKey(language: String): String` → `practice_played` for `pt`, `practice_played_<tag>` for the others; `PracticeDeck(pack, store, random, playedKey: String = PRACTICE_PLAYED_KEY)`.
- Produces: `fun practiceAsset(lang: AppLanguage): String` → `practice/words.json` for `pt`, `practice/words-<tag>.json` for the others; `class PracticePacks(store: SettingsStore, open: (String) -> String?)` with `fun deck(lang: AppLanguage): PracticeDeck?` (null = no such file; each deck is built once). `AppContainer.practice` becomes `fun practice(): PracticeDeck?` for the language on screen.
- Produces: `OfflineScreen(onRetry, retrying, onPractice: (() -> Unit)?)`: null hides `offline_button_practice` and `offline_text_footer`.
- Tag: `language_text_note`.

- [ ] **Step 1: Write the failing tests**

```kotlin
// PracticePacksTest
@Test fun eachLanguageHasItsFile() {
    assertEquals("practice/words.json", practiceAsset(Pt)); assertEquals("practice/words-es.json", practiceAsset(Es))
}
@Test fun noPackNoPractice() = assertNull(PracticePacks(MemoryStore()) { null }.deck(En))
@Test fun brokenPackIsNotHidden() // a file that does not parse throws; only a missing one is null
// PracticeDeckTest
@Test fun eachLanguageKeepsItsOwnList() { // same store: dealing from "en" leaves the "pt" list as it was
    assertEquals("practice_played", practicePlayedKey("pt")); assertEquals("practice_played_en", practicePlayedKey("en"))
}
```

`PracticePackAssetTest` runs its checks on every `practice/words*.json` present and requires the Portuguese one.

- [ ] **Step 2: Run them** → fail to compile.
- [ ] **Step 3: Implement.** Only `FileNotFoundException` from `context.assets.open` becomes null.
- [ ] **Step 4: Game screen without a pack** (`practiceNeedsAPack`): `fun canOpenGame(practice: Boolean, hasPack: Boolean): Boolean` in `GameViewModel.kt`, tested for the four combinations; when false, `GameRoute` leaves through its own entry only (`AGENTS.md` §8) and creates no `GameViewModel`.
- [ ] **Step 5: Note at the end of the language sheet** (mockup 73, `bodySmall`, `language_note`):

| Language | Text |
|---|---|
| pt | "Uma partida já começada continua no idioma dela. A próxima vem no novo." |
| en | "A game you already started stays in its language. The next one comes in the new one." |
| es | "Una partida ya empezada sigue en su idioma. La próxima viene en el nuevo." |

- [ ] **Step 6: Script.** `check-practice-pack.sh` compares each pack present with the online file of its language (`r1-words.json` and `batch2-words.json` for `pt`, `en-words.json`, `es-words.json`) and fails when that file is missing. Run it → `OK` for `pt`. A clash with `batch2` is a finding to report, not to hide.
- [ ] **Step 7: Run** `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest` → all pass.

### Task 3: Check on `dev`, documents and delivery

- [ ] **Step 1: Contract against the real `dev`** (`[R-REALAPI]`): as a guest, `start_or_resume_game` with `en` and `es` returns `language` equal to the one asked. Never print the word or the key.
- [ ] **Step 2: Documents:** `PROJECT_CONTEXT.md` (§1 counts, §8 parameters and `JF026`, §10 `language_text_note` and the practice button's condition), `docs/USER_MESSAGES.md`, `README.md`, `CHANGELOG.md`, `version.properties`, `ROADMAP.md`; `B-016` done with its `T-NNN`.
- [ ] **Step 3: Gates:** `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint :androidApp:assembleDevDebug`, `node .agents/lint-agents.js`, `bash scripts/check-version.sh` → all pass.
- [ ] **Step 4: Phone** (`[R-SUITECHECK]` first; needs the A25 connected):
  - guest: a game in each language, won and lost, with hints; `Ñ` revealed by N in Spanish;
  - switch in the middle of a game → same word on return; the next one in the new language;
  - signed in: word of the day started in one language, switched → same attempt, never a second one;
  - QA account in English → notice of no words, back to Home;
  - offline: Portuguese practices as before; English and Spanish show no practice button.
- [ ] **Step 5: Final review** of the whole change, then the operator's approval to commit. After the merge, open the `T-NNN` with the APK and the impact on the suite's scenarios (`[R-SUITEHANDOFF]`): the QA account has only Portuguese words, so English and Spanish are validated as a guest.

## Left after this plan
- Practice in English and Spanish: when `F-018` delivers the packs, add the two files; the tests and the script pick them up.
- 600 more online words per language, a native reader, and `prod` (`R6-09` stages 5 to 8).
