# R1 app design — Salve o Boneco (Save the Stickman)

> **Status:** approved by the operator (2026-12-11) · **Date:** 2026-12-11 · **Item:** `P0-03` (`.agents/ROADMAP.md` §8)
> **Inputs:** decision record `P0-01` (D-01..D-32), approved mockups `P0-02` (canvas https://claude.ai/artifact/TwoWbQTac9YH4pf8jhGjMk), db schema `bd-jogo-forca` R1-02 (`B-001`).
> **Release covered:** R1 core — Play internal testing. R2–R4 appear only where R1 must leave room for them.

## 1. Intent

A casual hangman game for Android, pt-BR UI, played as a guest from the first open. The look is the approved "school notebook": ruled paper, ink-blue text, a pencil-drawn stickman that is **erased** one part per wrong guess. R1 proves the core loop end to end — start or resume a game, guess letters, buy hints, win or lose, earn points, level up — against the real Supabase `dev` project, on the operator's phone, and ships it to the Play internal testing track.

**Why this shape:** no own backend (D-03, cost), so Supabase is the server; the client is untrusted (D-08), so the word and the score live in Postgres RPCs and the app only renders what they return. The app must be automatable by the Appium suite from the first composable (D-09, `[R-SELECTOR]`).

## 2. Goals, non-goals, anti-goals

**Goals (R1)**
- Guest session on first open, persisted across launches (D-19).
- Game screen: alphabetical A–Z keyboard, category always visible, masked word with accents and pre-revealed hyphen/space, 5-part stickman erased per error, up to 3 paid hints (2 from level 4), resume of an abandoned game (D-07, D-13..D-18).
- Result screens with the score breakdown; level-up screen; points-and-levels screen (D-16, D-17).
- No-connection screen with retry for anything that needs the server (D-24, R1 part).
- Every interactive or asserted element carries a stable automation id (`[R-SELECTOR]`), inventoried in `.agents/PROJECT_CONTEXT.md` §10.
- Signed AAB on the internal testing track (`R1-08`).

**Non-goals (later releases)**
- Google login, nickname, word of the day, rankings, account deletion (R2).
- Offline practice mode with a local word pack (R3).
- Streaks, weekly ranking, ads (R4). English UI (D-32: only the name has an English form).

**Anti-goals (would be a failure even if it "works")**
- The word, the unrevealed letters or the score computed or stored on the client.
- A screen that writes raw colors/sizes, a one-off button or dialog outside `ui/components/` (`[R-UISTD]`).
- An exception that closes the app, or an error shown without a pt-BR notice.
- A tap that feels dead: every key reacts immediately even while the server answers.

## 3. Constraints

- Kotlin; Gradle Kotlin DSL with a version catalog; modules `shared` (Kotlin Multiplatform, Android target only) and `androidApp` (D-26).
- Jetpack Compose, Material 3, light and dark following the system; min SDK 26; compile/target SDK 37 (installed platform, `PROJECT_CONTEXT.md` §2).
- `applicationId` and root package `com.kal9941.forca` (D-32). Launcher/store name "Salve o Boneco".
- Supabase via `supabase-kt` (Auth + Postgrest). Only the anon key in the APK; URL and key per flavor from Gradle properties, never committed (`[R-SEC]`).
- Schema, RLS and RPCs live in `bd-jogo-forca`; anything missing becomes an `F-NNN` there (`[R-DBREQ]`). This repo never runs migrations.
- Builds install only on the operator's phone; no emulator (`[R-APK]`). Live flow validation is requested from the suite with a `T-NNN`.
- UI strings pt-BR in resources; code, comments, docs and commits in English (D-27).

## 4. Approaches

- **A — Thin client over the game RPCs (picked).** Every guess and hint is one RPC; the response carries the whole visible game state; the client keeps only view state (pending key, dialogs). Matches D-08 (word never on the client) and D-26 (logic in `shared`). Cost accepted in D-08: ~100–300 ms per letter, masked by disabling the key at once.
- **B — Client-side game with server verification at the end.** Rejected: the client would need the word (or a hash that is brute-forced in seconds for a ~300-word pool), against D-08.
- **C — Logic inside Android ViewModels, `shared` only for models.** Rejected: against D-26; the game state machine would not be unit-testable without Android and a later iOS/desktop target would start over.

The operator approved approach A and the summary design on 2026-12-11; the parts below marked *(agent's call)* are choices made inside it.

## 5. Screens and navigation

Screens follow the approved canvas; layout details (spacing, exact composition) are the builder's, within `[R-UISTD]` and the theme tokens.

| Screen | Route | Content | Leaves to |
|---|---|---|---|
| Home | `home` | app name, level badge, total points, progress bar to next level, primary button "Jogar", secondary "Pontos e níveis" | Game, Points |
| Game | `game` | category chip, difficulty, stickman (5 parts, erased parts as dashed ghost), masked word, errors left, hint card(s) shown so far, "Usar dica" button with cost and remaining count, 7-column A–Z keyboard (keys ≥ 48 dp, 50 dp per mockup), back arrow | Result, Level up, Home |
| Hint dialog | (dialog over Game) | `StandardDialog` "Usar uma dica por 5 pontos?" — Usar dica / Agora não | Game |
| Back arrow | (on Game) | leaves to Home; the game stays open and resumes later (D-18). **No give-up in R1** (operator, 2026-12-11): a stuck player leaves a word by losing it; a "Desistir da palavra?" flow may come in R2 | Home |
| Result — win | `result` | "Você salvou o boneco!", the full word, breakdown: base by difficulty, +bonus per error left, −hints, total; total points; "Próxima palavra" (primary), "Início" | Game, Home, Level up |
| Result — lose | `result` | "O boneco sumiu…", the full word, 0 points, "Tentar outra" (primary), "Início" | Game, Home |
| Level up | `levelup` | new level, celebration in the notebook style, "Continuar" | Result |
| Points and levels | `points` | current points and level, the 5 levels with thresholds from `level_config`, how scoring works (values from `game_rules`/`difficulty_points`) | Home |
| No connection | `offline` | illustration, "Sem conexão", "Tentar de novo" | the screen that failed |

**Navigation** *(agent's call)*: Navigation Compose with type-safe `@Serializable` routes; all transitions from `navigation/Transitions.kt` (`[R-UISTD]`); `result` and `levelup` replace `game` in the back stack so back from a result goes Home, never into a finished game. The start route is a `LoadingScreen` while the guest session restores, then `home`.

**Level up ordering:** when a win also levels up, show `levelup` first, then `result` *(agent's call: the celebration is the bigger moment; the breakdown follows)*.

## 6. Game flow and state

### 6.1 State owned by the server (from each RPC response)
`GameState`: `gameId`, `status` (`in_progress` | `won` | `lost`), `masked` (string; hidden letters as `_`, revealed letters with their accents, hyphen and space always shown), `category`, `difficulty`, `errorsLeft`, `maxErrors`, `guessedLetters` (A–Z already tried, each with hit/miss), `hintsShown` (texts revealed so far, in order), `hintsAvailable` (how many more can be bought at this level), `hintCost`; when finished: `word`, `breakdown` (`base`, `errorBonus`, `hintPenalty`, `total`), and `profile` after the game (`totalPoints`, `level`, `leveledUp`).

### 6.2 View state owned by the client (`shared`)
`GameViewState` = last `GameState` + `pendingLetter` (key tapped, waiting for the server) + `pendingHint` + `dialog` (none | hint) + `notice` (one-shot). A pure reducer in `shared` (`GameStateMachine`) turns intents into effects and responses into states; the Android ViewModel only collects its `StateFlow` and forwards intents.

### 6.3 One guess
1. Tap key `A` → reducer marks `pendingLetter = A`: the key shows disabled at once; taps on other keys are ignored until the answer arrives *(agent's call: one guess in flight at a time keeps server order trivial; the latency is short)*.
2. `GameRepository.guessLetter(gameId, 'A')` → RPC `guess_letter`.
3. Success → new `GameState`; revealed letters appear (all accented variants, D-13) or one stickman part is erased; key ends in hit or miss style.
4. Failure → `pendingLetter` cleared, key enabled again, notice "Não deu pra enviar a letra: <motivo>." or the offline screen when there is no network.
5. `status` becomes `won`/`lost` → navigate to `levelup` (if `leveledUp`) then `result`.

### 6.4 Hints
"Usar dica" opens the hint dialog only when `hintsAvailable > 0` and the game is in progress (button disabled otherwise, with the reason in its supporting text). Confirm → RPC `use_hint` → the new hint text is appended to `hintsShown`. The server enforces the limit and the cost; the client never computes the penalty, it only displays `hintCost` and the final breakdown.

### 6.5 Start or resume
"Jogar" → RPC `start_or_resume_game`: returns the open game if one exists (D-18), otherwise picks a word by the player's level mix (D-17) and creates it. Home always shows "Jogar" *(agent's call)*: knowing whether a game is open would need an extra call, or creating one just to label the button; instead the Game screen shows the notice "Partida retomada" when `resumed` is true.

### 6.6 Profile and config
- `ProfileRepository` reads the caller's `profiles` row (`total_points`, `level`) via Postgrest select (`B-001`); refreshed on Home and after each finished game (the RPC response already carries the post-game values; Home re-reads to stay correct after resume on another launch).
- `ConfigRepository` reads `level_config`, `game_rules`, `difficulty_points` once per launch and caches in memory (`B-001`); used only for display (progress bar, Points screen, hint cost label before the first RPC).

## 7. Database contract the app needs — `F-001`

The RPCs are not specified yet in `bd-jogo-forca` (its R1-04). The app's needs go to `bd-jogo-forca/.agents/ROADMAP.md` §5 as **`F-001`**; field names below are the app's proposal and the db's final contract (its `PROJECT_CONTEXT.md` §8 + `B-NNN`) wins. The app writes its `@Serializable` models only after that contract exists.

| RPC | Params | Returns | Errors the app maps |
|---|---|---|---|
| `start_or_resume_game()` | — (caller from JWT) | `GameState` (§6.1), plus `resumed: boolean` | not authenticated (when the pool is exhausted, D-17 allows repeats, so no error) |
| `guess_letter(p_game_id bigint, p_letter text)` | one letter `A`–`Z` | `GameState`; finished fields when the game ends | game not found / not the caller's; game finished; letter invalid; letter already tried; rate limited |
| `use_hint(p_game_id bigint)` | — | `GameState` with the new hint appended | no hint left at this level; game finished; not the caller's |

Also needed: distinct `errcode`s (or a stable `code` field) per error above so the app maps them to pt-BR notices without parsing messages; the masked word never contains an unrevealed letter; `guessedLetters` carries hit/miss per letter.

## 8. Architecture

```
androidApp  (Compose UI, navigation, theme, ViewModels, Android services)
   └─ shared (KMP, Android target)
        ├─ game/      GameState models, GameStateMachine (reducer), GameRepository
        ├─ profile/   Profile model, ProfileRepository, level progress math (display only)
        ├─ config/    GameRules, LevelConfig, DifficultyPoints models, ConfigRepository
        ├─ auth/      GuestSession (anonymous sign-in, restore)
        └─ core/      SupabaseClient factory, error classification → AppError, Logger (tag Forca)
```

- **DI** *(agent's call)*: a manual `AppContainer` created in `Application.onCreate` and passed to the navigation root; no DI framework for 4 repositories.
- **Errors**: every repository call returns a result or throws `AppError` (`Offline`, `Unauthorized`, `Contract(code)`, `Unknown`); `CancellationException` is always rethrown (`AGENTS.md` §8). The UI turns `AppError` into a `Notices.error` text from `docs/USER_MESSAGES.md` or into the `offline` route.
- **Logging**: one Logcat line per Supabase call, tag `Forca`, `RPC guess_letter -> 200 (115 ms)`; never body, token, key or word.
- **Session**: `supabase-kt` Auth with its default persistent session storage; `GuestSession.ensure()` restores or signs in anonymously before Home loads. Anonymous sign-in must be enabled on the `dev` project (db R1-01; checked live before coding, `[R-REALAPI]`).

## 9. Build, flavors, tooling

- Version catalog `gradle/libs.versions.toml`; Gradle wrapper generated with the installed Gradle; AGP, Kotlin, Compose BOM and `supabase-kt` pinned to the newest mutually compatible stable versions at bootstrap time and recorded in `PROJECT_CONTEXT.md` §2.
- Flavors `dev` and `prod`; `BuildConfig.SUPABASE_URL` / `SUPABASE_ANON_KEY` from Gradle properties `forca.<flavor>.supabaseUrl` / `forca.<flavor>.supabaseAnonKey` (operator's `~/.gradle/gradle.properties` or `-P`; the agent never writes that file). Missing values fail the build of that flavor with a clear message.
- `dev` app id suffix `.dev` so both flavors can live on the phone *(agent's call)*.
- Scripts: `scripts/publish-apk.sh` (`[R-APK]`), `scripts/listen-phone.sh` (logcat `Forca` to `logs-phone/phone.log`).
- Release signing for the AAB from a keystore outside the repo, path and passwords from Gradle properties (`R1-08`).

## 10. Testability (`[R-SELECTOR]`)

- `testTagsAsResourceId = true` at the root of `setContent` and on every dialog's content root.
- Tag naming `<screen>_<type>_<name>`; first inventory (final list written into `PROJECT_CONTEXT.md` §10 with the code): `home_button_play`, `home_text_points`, `home_text_level`, `home_progress_level`, `home_button_points`; `game_text_category`, `game_text_word`, `game_text_errors_left`, `game_image_hangman` (state in its content description, e.g. "partes restantes: 3"), `game_key_a`..`game_key_z` (enabled/selected state = used, hit/miss in `stateDescription`), `game_button_hint`, `game_text_hint_0..2`, `game_button_back`; `hint_dialog` + `_button_confirm` / `_button_cancel`; `result_text_title`, `result_text_word`, `result_text_base`, `result_text_bonus`, `result_text_hints`, `result_text_total`, `result_button_next`, `result_button_home`; `levelup_text_level`, `levelup_button_continue`; `points_row_level_1..5`; `offline_button_retry`.
- Deterministic words for the suite in `dev` are the db's job (`S-NNN` from the suite); the app adds nothing test-only in R1.

## 11. Testing

- **Unit (`shared`, `commonTest`/`androidUnitTest`)**: `GameStateMachine` (pending key, success, failure rollback, finish → navigation effect, hint availability), error classification (including `CancellationException` rethrow), level progress math, model parsing against JSON samples copied from the db contract.
- **Repository**: tested with Ktor `MockEngine` for request shape and error mapping; real behavior validated against `dev` (`[R-REALAPI]`).
- **UI/E2E**: by the Appium suite through `T-NNN` requests with an APK (`[R-APPIUMREQ]`); the agent checks build + unit tests + a manual smoke install on the operator's phone.
- Canonical count = static `@Test` functions (`[R-COUNT]`), synced in `PROJECT_CONTEXT.md` §1, `ROADMAP.md` §1 and the README.

## 12. Delivery order (input to the plan)

1. `R1-01` bootstrap (modules, flavors, theme, standard components, transitions, scripts, README) — builds and installs an empty Home on the phone.
2. `R1-02` open `F-001` (this §7) — done when this spec is approved.
3. `R1-04` guest session + `R1-03` config/profile repositories (`B-001`, available now) → Home and Points with real data.
4. `R1-03` game repository + `R1-05` game screen — once `F-001` is delivered (`B-NNN` from the db). Until then the reducer and UI are built against JSON samples, with the `F-001` cited (`[R-DBREQ]`).
5. `R1-06` result, level up, points polish.
6. `R1-07` selector inventory + first `T-NNN` + APK when the operator asks.
7. `R1-08` signed AAB on internal testing.

## 13. Open items

- **Q-01** (category list and word count for the seed) blocks the db seed, not the app.
- **Play Console account and signing keystore** (operator) — needed only at `R1-08`.
- **Supabase `dev` URL and anon key** as Gradle properties on this machine (operator) — needed from step 3.
