# PROJECT_CONTEXT.md — Master Architecture and Domain Context · app-save-the-stickman

> **Updated:** 2026-12-23 · Working rules: `AGENTS.md` · Status and backlog: `ROADMAP.md` · History: `LOGS.md`.
> **How to read:** hot up to `<!-- end-hot -->` (§1–§5) plus §10.0 `[HOT]`; the rest is cold, opened on demand through the **Map** below. Numbering preserved.

## Reading map (on demand)
> **Hot** = §1–§5 + §10.0 (index, `[HOT]`). **Cold** = §6–§9 and §10.1+; open with `Grep` (RPC, test tag, screen, table).

| Section (cold) | What it answers | Read when |
|---|---|---|
| §6 Business rules | game, scoring, levels, word of the day, ranking | the task touches that rule; before stating the expected behavior |
| §7 Permissions and access | RLS: who can read/write what | a task touches a table, policy or auth flow |
| §8 RPCs used by the app `[ROUTE]` | which RPC each repository calls (the contract itself lives in `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8) | before calling an RPC: `Grep` its name here and read the contract there (`AGENTS.md` §10) |
| §9 Supabase environments | which project each flavor points to, keys handling | the task touches flavor config |
| §10.1+ Selector inventory | every `testTag` per screen, with its role | creating/renaming/removing a tag (`[R-SELECTOR]`, same commit); writing a `T-NNN`; triaging a `Q-NNN` |

---

## 1. Overview and Canonical Count
Casual hangman game for Android (Play Store), UI in Portuguese, English and Spanish (R6-09; `prod` held in Portuguese while `LANGUAGES_ENABLED` is false). No own backend: the Kotlin app talks to Supabase directly; game logic and scoring run in Postgres RPCs (`ROADMAP.md` §8 `P0-01` D-08). Phase: R1–R4 closed (R1 2026-12-13, R2 2026-12-14, R3 and R4 2026-12-15); now R6, the Play Store launch (last release, D-33), in parallel with the end of R5 improvements (D-39, D-55). Releases: `ROADMAP.md` §2.

**Screens (12):** Home, Points, Offline, Game, Result, Level up (R1) · Settings, Ranking (R2) · Email, Scoring help (R5) · Update required, Guide (R6).

| Test type | Qty | Scope | Notes |
|---|---|---|---|
| unit | 539 | `shared/src/commonTest` 399 · `androidApp/src/test` 140 | static `@Test` count (`[R-COUNT]`) |
| **Total tests** | **539** | | E2E lives in `appium-save-the-stickman` <!-- R-COUNT --> |

Current state of exceptions (disabled, pending validation): see `ROADMAP.md` §1. History: `LOGS.md` §1.

---

## 2. Technology Stack
- Decided (`ROADMAP.md` `P0-01` D-02, D-26): Kotlin, Kotlin Multiplatform `shared` module (Android target only) + `androidApp`, Jetpack Compose (Material 3), min SDK 26, MVVM + `StateFlow`, `supabase-kt` (Auth, Postgrest), Credential Manager (Google sign-in), Gradle Kotlin DSL. Backend-as-a-service: Supabase (Postgres, Auth, RLS, RPC).
- Pinned (2026-12-11): Gradle wrapper 9.9.3 · AGP 9.5.3 (`com.android.application`, `com.android.kotlin.multiplatform.library`) · Kotlin 2.5.0 · Compose BOM 2026.12.00 · activity-compose 1.13.0 · lifecycle 2.11.1 · navigation-compose 2.10.2 · supabase-kt BOM 3.9.0 · Ktor 3.6.2 · kotlinx-serialization 1.13.0 · coroutines 1.11.0 · JUnit 4.13.2 · Turbine 1.2.1. compileSdk **37.1** (Compose BOM requires it), targetSdk 37, minSdk 26, JVM 21. Fonts: Fredoka + Nunito as **static** TTF instances per weight (OFL), cut from the Google Fonts variable files with `fontTools.varLib.instancer` — variable fonts lose their weight on Android 15+ (`FontFilesTest`). · R2 (2026-12-13): `androidx.credentials` 1.6.0 (+ `credentials-play-services-auth`) · `googleid` 1.2.1 · 2026-12-14: Firebase BoM 35.3.0 (Crashlytics 21.1.1) · google-services plugin 4.6.0 · Crashlytics plugin 3.0.8 (applied only with `androidApp/google-services.json`)
- Dev machine toolchain (installed 2026-12-11): JDK 21 (Temurin), Android Studio 2026.2.3, Android SDK in `%LOCALAPPDATA%/Android/Sdk` (`ANDROID_HOME`; platform-tools, platforms android-37.0 and 37.1, build-tools 37.0.0), Gradle 9.9.3 (wrapper generation only), Node (docs lint). No emulator: builds run on the operator's phone (`AGENTS.md` `[R-APK]`).

---

## 3. Directory Structure
```text
app-save-the-stickman/
├── .agents/      ACF memory (AGENTS, PROJECT_CONTEXT, ROADMAP, LOGS, lint, generic skills)
├── .agents/skills/request-monitor/  ACF queue watch (§6.4 of AGENTS.md)
├── shared/       (R1) KMP: models, Supabase repositories, game logic, tests
├── androidApp/   (R1) Compose UI, navigation, theme, ui/components
├── scripts/      (R1) publish-apk.sh, listen-phone.sh · allure-report.sh, publish-allure.sh (CI)
└── docs/         (R1) USER_MESSAGES.md, superpowers/specs, store/ (Play Store images)
```

---

## 4. Environment Variables and Configuration
- Planned: `SUPABASE_URL` and `SUPABASE_ANON_KEY` per flavor (`dev`, `prod`) as Gradle properties → `BuildConfig`; never committed. Service-role key never in this repository (`AGENTS.md` `[R-SEC]`).
- **QA login (D-36, R2 plan 1):** `BuildConfig.QA_LOGIN_ENABLED` is `true` in `dev`, `false` in `prod`. Launch extras (strings): `qa_email` + `qa_password` → sign out, then email/password sign-in with the allow-listed QA account (failure → notice `error_qa_login`, continues as a new guest); `qa_guest=true` → sign out, then a fresh anonymous guest (wins over the login extras). Works on a cold start and when the suite relaunches the running app (`MainActivity` is `singleTop`: the extras arrive in `onNewIntent`, which restarts the task; checked on the phone 2026-12-13). A QA command that fails offline is kept for the retry. Note: `adbd` itself logs the `am start` command line (with the extras) in the device log — a system line, not the app's. Credentials never logged: Logcat shows `auth qaLogin -> 200` or the error. Example: `adb shell am start -n com.kal9941.forca.dev/com.kal9941.forca.MainActivity --es qa_guest true`.

---

## 5. Architecture
- `androidApp` (Compose UI) → `shared` (view-state logic, repositories, `supabase-kt`) → Supabase. Client is untrusted: tables protected by RLS; game state, scoring and ranking writes only through `security definer` RPCs.

---

<!-- end-hot -->

# On-demand sections (cold) — open through the Map; §10.0 is the only hot block below this point

## 6. Business and Domain Rules
### Game
- Decision record with every rule: `ROADMAP.md` §8 `P0-01` (D-07 errors, D-13 keyboard/accents, D-14 category, D-15 hints, D-16 score, D-17 levels, D-18 resume, D-20 daily word, D-22 rankings, D-23 nickname). Rules move here, with measured contracts, as each item is implemented.

## 7. Permissions and Access
- (no records yet)

## 8. RPCs used by the app `[ROUTE]`
| `[ROUTE]` | Called from (repository) | db contract · `F-NNN` |
|---|---|---|
| `select level_config`, `game_rules` (single row), `difficulty_points` | `shared/config/ConfigRepository.load()` (cached per launch) | db `PROJECT_CONTEXT.md` §5/§7 · `B-001` |
| `select profiles` (`total_points`, `level`, `words_solved`; RLS = own row) | `shared/profile/ProfileRepository.mine()` | db §5/§7 · `B-001` · `B-004` |
| `select min_version_code from game_rules` (any role, never cached) | `ConfigRepository.minVersionCode()` → `shared/config/VersionGate` (every resume; failure = app opens) | db §8 · `F-014` · D-37/D-48 |
| `claim_welcome_bonus` (guest or account, once per player; again = `granted` false, no error) | `ProfileRepository.claimWelcomeBonus()` → `shared/guide/WelcomeBonus` (noted on the device until an answer comes; `HomeViewModel` sends what is left). Amount shown = `game_rules.welcome_bonus_points`; null (db without `F-020`, `prod` today) hides the whole guide | db §8 · `F-020` · `B-018` |
| `delete_my_account` (guest or account) | `ProfileRepository.deleteAccount()` → `AccountSession.deleteAccount()` (then local sign-out + new guest) | db §8 · `F-015` · D-50 |
| `start_or_resume_game(p_language)`, `guess_letter`, `use_hint`, `get_game` | `GameRepository` + `GameController` (plan 2; quiet retry on `JF007`, `get_game` recovery on `JF005`/`JF003`). `p_language` = the language on screen, read on every start (`Context.playLanguage`); `GameState.language` = that game's own (an open game keeps it); `JF008` no word in it, `JF026` unknown | db §8 · `F-001` done · `B-002` · `B-016` |
| `report_nickname(p_ref, p_nickname)`, `hide_player(p_ref)`, `show_player(p_ref)` (non-anonymous; `JF022` nickname changed or player gone, `JF023` own row, `JF024` daily limit, `JF027` weekly limit) and `get_ranking` rows `ref`/`status`, `me.nicknameRemoved` | `RankingRepository` (`ModerationSource`) → `shared/ranking/Moderator` → `PlayerActions` (`RankingViewModel.player`) | db §8 · `F-017` · `B-015` · D-60 |
| `start_daily(p_language)`, `daily_status(p_language)` (non-anonymous; `JF011` day turn, `JF015` guest) | `shared/daily/DailyRepository`; `DailyGameSource` (daily start, same moves through `GameController`), `HomeLoader` (card), `DailyResultViewModel` (position) | db §8 · `F-006` · `B-006` · `B-016` |

## 9. Supabase environments
- Database repo: `db-save-the-stickman` (schema, RLS, RPCs, seed, test data for the suite). Proposed (`ROADMAP.md` P-05): `dev` project (development + Appium) and `prod` project; flavor `dev` → dev, `prod` → prod.

## 10. Appium selectors (`testTag` → `resource-id`) — live inventory
> **How to use:** Grep by screen or tag — the §10.0 index says where it is; each §10.x subsection lists the tags of one screen (`<screen>_<type>_<name>`), its file and route. Updated in the same commit as any tag change (`AGENTS.md` `[R-SELECTOR]`). The Appium suite reads this section.

### 10.0 Index `[HOT]`
| Screen · file | Tag prefix | Tags | Release | RPCs |
|---|---|---|---|---|
| Home · `ui/screens/home/HomeScreen.kt` (§10.1) | `home_` | 29 | R1, R2, R4 | `select profiles`, config tables, `daily_status` (card) |
| Points · `ui/screens/points/PointsScreen.kt` (§10.2) | `points_` | 11 + 5 per level | R1 | same |
| Offline · `ui/screens/offline/OfflineScreen.kt` (§10.3) | `offline_` | 5 | R1, R3 | — |
| Game · `ui/screens/game/GameScreen.kt` (§10.5) | `game_`, `hint_` | 21 + 26 keys + 1 per hint | R1, R2, R3 | `start_or_resume_game` or `start_daily` (`GameRoute(daily)`), `guess_letter`, `use_hint`, `get_game` |
| Result · `ui/screens/result/ResultScreen.kt` (§10.6) | `result_` | 40 | R1, R2, R3, R4 | — (post-game state in memory); daily: `daily_status` (position), `set_nickname` |
| Level up · `ui/screens/levelup/LevelUpScreen.kt` (§10.7) | `levelup_` | 10 | R1 | — |
| Shared components (§10.4) | `notice_`, `<tag>_loading` | 4 | R1 | — |
| Account, logout and delete dialogs (§10.8) | `account_`, `logout_`, `delete_` | 5 + 5 + 6 | R2, R6 | Supabase Auth (`linkGoogle`, `signInGoogle`, `signOut`), `delete_my_account` |
| Settings · `ui/screens/settings/SettingsScreen.kt` (§10.9) | `settings_` | 32 | R2, R5, R6 | Supabase Auth (local session; `linkGoogle`, `signInGoogle`, `signOut`), `select profiles` (nickname) |
| Language sheet · `ui/screens/settings/LanguageSheet.kt` (§10.9) | `language_` | 7 | R6 | none (per-app language, AppCompat) |
| Nickname dialog · `ui/components/NicknameDialog.kt` (§10.10) | `nickname_` | 17 | R2, R5, R6 | `set_nickname`, `profiles.nickname_changes_left` |
| Ranking · `ui/screens/ranking/RankingScreen.kt` (§10.11) | `ranking_`, `history_`, `player_`, `report_` | 38 + 4 per row + 1 per history row | R2, R4, R5, R6 | `get_ranking`, `ranking_unseen_turns`, `mark_turns_seen`, `ranking_history`, `report_nickname`, `hide_player`, `show_player` |
| Login dialog · `ui/components/LoginDialog.kt` (§10.12) | `login_` | 6 | R2, R5 | Supabase Auth (`linkGoogle`, `signInGoogle`) |
| Email · `ui/screens/email/EmailScreen.kt` (§10.13) | `email_` | 34 | R5 | Supabase Auth (`updateUser` email/password, `verifyEmailOtp` email_change/recovery, `resendEmail`, `resetPasswordForEmail`, `signInWith(Email)`) |
| Scoring help · `ui/screens/points/ScoringHelpScreen.kt` (§10.14) | `help_` | 10 + 3 per section (9) | R5 | config tables + `streak_milestones` (cached `ConfigRepository`) |
| Update required · `ui/screens/update/UpdateRequiredScreen.kt` (§10.15) | `update_` | 6 | R6 | `select game_rules.min_version_code` (`VersionGate`) |
| Guide · `ui/screens/guide/`, over `GameScreen` and `RankingScreen` (§10.16) | `guide_` | 32 | R6 | `claim_welcome_bonus`, `select profiles`; with an account, `get_ranking` |

### 10.1 Home (route `HomeRoute`, start destination)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `home_loading_screen` | progress | first load (session + profile) |
| `home_image_hangman` | image | stickman, content description "Boneco com 5 partes restantes" |
| `home_text_title` | text | "Salve o Boneco" |
| `home_text_subtitle` | text | "Adivinhe a palavra antes que o boneco suma." |
| `home_card_progress` | container | progress card |
| `home_text_level` | text | "Nível N" (db `profiles.level`) |
| `home_text_points` | text | "N pts" (`profiles.total_points`) |
| `home_progress_level` | progress | bar to next level (0–1) |
| `home_text_missing` | text | "Faltam N pts para o nível M" or "Nível máximo alcançado" |
| `home_loading` | progress | card area loading after the first load |
| `home_button_retry` | button | shown instead of the card after a failed load |
| `home_button_play` | button | "Jogar" → Game (disabled only while Home failed to load) |
| `home_button_ranking` | button | "Ver ranking" (left half, beside `home_button_points`; R2) → signed in: Ranking (Diário); guest: `login_dialog` |
| `home_button_points` | button | "Ver pontos" (right half; was "Ver pontos e níveis" before R2) → Points |
| `home_text_guest` | text | "Jogando como convidado" (guest only; the Google account appears only in Settings) |
| `home_text_nickname` | text | signed in with a nickname: "Jogando como <apelido>" (public nickname, never the Google name) |
| `home_button_nickname` | button | signed in without a nickname: "Escolha seu apelido" → `nickname_dialog`; saved → footer shows the nickname |
| `home_button_login` | button | "Entrar" (guest only, after the first load; no Google mark; was `home_button_google` until 0.7.0.2) → login dialog (§10.12: Google · "Entrar com email" · "Agora não"); `home_button_login_loading` while a Google picker/server call runs. Google outcomes: notice "Conta conectada." · `account_dialog` (D-34) · info "Nenhuma conta Google neste aparelho." · error "Não deu pra entrar com Google: tente de novo." |
| `home_button_settings` | button | gear, top right (content description "Configurações") → Settings; ignored while Google sign-in runs |
| `home_card_daily` | card | word of the day (R2 plan 3, after the progress card); one clickable node · guest: dashed + lock → `login_dialog` · available/in progress/done → daily Game (`start_daily`; done opens its Result) · unavailable: not clickable · failed: retry |
| `home_text_daily_title` | text | "Palavra do dia · ×2" / "Palavra do dia · pontos em dobro" (guest) / "Palavra do dia feita" (done) |
| `home_text_daily_state` | text | state line: "Uma tentativa. Troca à meia-noite." · "N erros restantes. Vale até a meia-noite." · "<PALAVRA> · +N pts. Volta à meia-noite." (+ nickname prompt when won without one) · "<PALAVRA> · não pontuou. …" · "Sem palavra do dia hoje. …" · "Não deu pra carregar a palavra do dia." |
| `home_button_daily` | button | "Jogar agora" (available) / "Continuar" (in progress) → daily Game |
| `home_text_daily_position` | text | done with a position: "Nº" (today's daily ranking) |
| `home_button_daily_retry` | button | "Tentar de novo" when `daily_status` failed (Home itself stays loaded); while it reads, disabled with `home_button_daily_retry_loading` |
| `home_button_daily_retry_loading` | spinner | inside `home_button_daily_retry` while the retry reads `daily_status` (R2-05) |
| `home_button_daily_nickname` | button | done card, won without a nickname: "Escolher apelido" → `nickname_dialog`; saved → card shows "Nº" (R2-05) |
| `home_text_daily_streak` | text | R4-01: "Sequência de N dias" (flame) on the available, in-progress and won-done card, only when `daily_status.streak` > 0 |
| `home_text_daily_streak_next` | text | R4-01, available card only: "Acerte hoje e ganhe +B no Mº dia." (`nextBonus`/`nextMilestone`) |

### 10.2 Points (route `PointsRoute`)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `points_button_back` | button | back to Home |
| `points_text_title` | text | "Pontos e níveis" |
| `points_loading` / `points_button_retry` | progress / button | loading / retry after a non-offline error |
| `points_card_progress`, `points_text_level`, `points_text_points`, `points_progress_level`, `points_text_missing` | card | same as Home's card; `points_text_missing` ends with " · N palavras acertadas" (`profiles.words_solved`, `B-004`) |
| `points_text_total` | text | R5-07 (from `game_rules.monthly_level_from`): "1.240 pontos no total" (lifetime `total_points`) under the card; `points_text_points` then reads "N pts no mês" here and on Home |
| `points_row_level_1`..`_5` | row | level row (`LazyColumn`) |
| `points_text_badge_N`, `points_text_row_title_N`, `points_text_mix_N` | text | per row: badge "N", "Nível N · M pts", word mix ("Fáceis 80% · Médias 20%") |
| `points_text_state_1`..`_5` | text | "Concluído" / "Atual" / "Bloqueado" |
| `points_text_how_title` | text | "Como ganhar pontos" |
| `points_text_how` | text | "Como ganhar pontos" body built from `game_rules`/`difficulty_points` |
| `points_button_help` | button | "?" in the header (mockup 41, R5-04) → `ScoringHelpRoute` (§10.14); `contentDescription` "Como funciona a pontuação" |

### 10.3 Offline (route `OfflineRoute`)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `offline_image_icon` | image | warning icon |
| `offline_text_title` | text | "Sem conexão" |
| `offline_button_retry` | button | "Tentar de novo" → reopens the screen that failed (`OfflineRoute(from)`); Offline replaces that screen in the back stack |
| `offline_button_practice` | button | "Treinar sem internet" (R3-01) → practice Game (`GameRoute(practice = true)`) on top of Offline; no network call; absent while the language on screen has no practice pack (`en`, `es` until `F-018` delivers them) |
| `offline_text_footer` | text | "No treino as palavras não valem pontos nem entram no ranking."; absent together with `offline_button_practice` |

### 10.4 Shared components
| Tag | Type | What it is / state exposed |
|---|---|---|
| `notice_success` / `notice_info` / `notice_offline` / `notice_error` | text | notice strip at the top, below the status bar (3.5 s; covers the Home gear meanwhile) |
| `<button tag>_loading` | progress | spinner inside a `PrimaryButton` in progress |
| `<field tag>_toggle` | button | eye inside a password `TextInput` (`secret`): shows/hides the text, description "Mostrar senha"/"Ocultar senha" (R5-03); e.g. `email_field_password_toggle` |
| `<code tag>_error` | text | error under a 6-digit `CodeInput` (R5-03); e.g. `email_field_code_error` |

### 10.5 Game (route `GameRoute`)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `game_button_back` | button | back to Home (the game stays in progress on the server and resumes) |
| `game_text_title` | text | "Partida" |
| `game_text_level` | text | "Nível N · P pts" |
| `game_text_daily_badge` | text | daily game only (`GameRoute(daily = true)`, R2 plan 3): pill "Palavra do dia · ×2" under the header |
| `game_text_practice_badge` | text | practice only (`GameRoute(practice = true)`, R3-01): pill "Treino · sem pontos" under the header; the title reads "Treino", no `game_text_level`, `game_button_hint` reads "Dica grátis" and opens no `hint_dialog`; back → Offline |
| `game_loading` | progress | starting or resuming |
| `game_text_category` | text | "Categoria: X" |
| `game_image_hangman` | image | stickman, content description "Boneco com N partes restantes" (= errors left) |
| `game_lives` | row | errors left as dots |
| `game_text_errors_left` | text | "3 erros restantes" / "1 erro restante" |
| `game_text_word` | text | masked word; content description "Palavra: M A R A, 3 letras ocultas, Á" |
| `game_card_hint`, `game_text_hint_label` | card / text | "Dicas" or "Dica N de M" |
| `game_text_hint_empty` | text | "Peça uma dica se travar." (before the first hint) |
| `game_text_hint_0`..`_2` | text | hints shown, in order |
| `game_button_hint` / `game_text_hint_none` | button / text | "Usar dica −5" / "Sem mais dicas" |
| `game_key_a`..`game_key_z` | button | key; state description "certa" / "errada" / "enviando"; disabled while a request is in flight or after use |
| `hint_dialog`, `hint_text_title`, `hint_text_body`, `hint_button_confirm`, `hint_button_cancel` | dialog | "Usar uma dica por 5 pontos?" · body · "Usar dica" / "Agora não" (every `StandardDialog` exposes `<prefix>_text_title`/`_text_body`) |

### 10.6 Result (route `ResultRoute`)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `result_text_title` | text | "Acertou!" / "Não foi dessa vez" |
| `result_text_word_label` | text | "A palavra era" / "O boneco sumiu. A palavra era" |
| `result_text_word` | text | the word, accents and hyphen kept |
| `result_card_points` | card | score card |
| `result_text_base`, `result_text_bonus`, `result_text_hints` | text | win only: "+20", "+9", "−5" (`breakdown`); hints row only when hints were used |
| `result_text_total` | text | win "+24 pts"; lose "0" |
| `result_text_no_score` | text | anti-farm (db `B-013`): replaces `result_text_total` on a 0-point win: "Rápido demais! Vitórias em menos de 3 segundos não valem pontos." / "Você já acertou essa palavra antes: desta vez, sem pontos." / "Você chegou ao limite de 50 partidas com pontos hoje. Volte amanhã!" |
| `result_text_base_label`, `result_text_bonus_label`, `result_text_hints_label`, `result_text_total_label` | text | row labels: "Palavra fácil/média/difícil", "N erros sobrando", "N dica(s) usada(s)", "Total" / lose "Pontos desta palavra" |
| `result_text_level`, `result_text_next_level` | text | win only: "Nível N · P pts", "Nível X em Y" |
| `result_text_category`, `result_text_lose_note` | text | lose only |
| `result_button_next` | button | "Próxima palavra" / "Tentar outra palavra" → new Game |
| `result_button_home` | button | "Voltar ao início" |
| `result_text_daily_badge` | text | daily Result only: pill "Palavra do dia · ×2" above the title |
| `result_text_daily_multiplier` (+ `_label`) | text | daily win: row "Palavra do dia" · "×2" (`breakdown.dailyMultiplier`); the total is the server's, already multiplied |
| `result_text_daily_position` | text | daily: "Nº no ranking de hoje…" (with the number beside it) · "Escolha um apelido para entrar no ranking de hoje" · "Você não pontuou hoje…" (lost); hidden if `daily_status` fails |
| `result_text_daily_rank` | text | daily win with a position: "Nº" beside `result_text_daily_position` (today's daily ranking) |
| `result_button_nickname` | button | daily win without a nickname: "Escolher apelido" → `nickname_dialog` (also opened once on arrival); saved → the position appears |
| `result_button_ranking` | button | daily only, replaces `result_button_next`: "Ver ranking" → Ranking (Diário); back from there goes Home |
| `result_text_streak` (+ `_label`) | text | daily win at a streak milestone (R4-01): "Sequência de N dias" · "+B" (`breakdown.streakBonus`, outside ×2, already in the total) |
| `result_text_streak_next` | text | daily win while today's `daily_status` is this game: "Próximo bônus aos M dias: +B. Errar ou pular um dia zera a sequência." |
| `result_text_practice_badge` | text | practice Result only (R3-01): pill "Treino · sem pontos"; no `result_card_points`, no level, no Level up |
| `result_card_practice` | card | practice: errors and hints instead of points |
| `result_text_practice_errors` (+ `_label`) | text | "Erros" · "N de 5" |
| `result_text_practice_hints` (+ `_label`) | text | "Dicas usadas" · "N" |
| `result_text_practice_note` | text | "Treino não vale pontos. Com internet, a próxima vale." |
| `result_card_online`, `result_text_online_title` | card / text | practice, only when validated internet is back at that moment: "Conexão disponível" · "Quer voltar a jogar valendo pontos?" |
| `result_button_practice_next` | button | practice: "Próxima palavra" (offline) / "Continuar treinando" (online) → next practice word |
| `result_button_practice_exit` | button | practice, offline: "Sair do treino" → Offline (system back too) |
| `result_button_play_online` | button | practice, online: "Jogar valendo pontos" → normal Game; the practice leaves the back stack |

### 10.7 Level up (route `LevelUpRoute`, before Result when `leveledUp`)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `levelup_image_hangman` | image | whole stickman |
| `levelup_text_you` | text | "Você subiu para o" |
| `levelup_text_level` | text | "Nível N" |
| `levelup_text_body` | text | "A partir de agora aparecem mais palavras médias e difíceis." |
| `levelup_text_mix_title` | text | "Palavras neste nível" |
| `levelup_card_mix`, `levelup_text_mix_easy` / `_medium` / `_hard` | card / text | word mix of the new level (only non-zero) |
| `levelup_button_continue` | button | "Continuar jogando" → Result |

### 10.8 Account and logout dialogs (`StandardDialog`, R2 plan 1)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `account_dialog` | dialog | D-34 on Home or Settings ("Entrar com Google" as a guest): Google account already has progress and this guest has points or an open game |
| `account_text_title` / `account_text_body` | text | "Essa conta já tem progresso" / "Entrar nela descarta o progresso deste convidado (N pts). O progresso da conta continua como está." |
| `account_button_confirm` / `account_button_cancel` | button | "Entrar e descartar" (error color, stacked on top) → switch to the Google account / "Cancelar" |
| `logout_dialog` | dialog | on Settings after `settings_button_logout` |
| `logout_text_title` / `logout_text_body` | text | "Sair da conta?" / "Você volta a jogar como um convidado novo. Seu progresso continua salvo na sua conta." |
| `logout_button_confirm` / `logout_button_cancel` | button | "Sair" (error color) → Home as a fresh guest + notice "Você saiu da conta." (offline: notice, stays) / "Ficar" |
| `delete_dialog` | dialog | on Settings after `settings_button_delete` (R6-03) |
| `delete_text_title` / `delete_text_body` / `delete_text_warning` | text | account: "Apagar sua conta?" / "Seus pontos, apelido, partidas e histórico do ranking serão apagados para sempre. Você volta a jogar como um convidado novo."; guest: "Apagar seus dados?" / "Os pontos e as partidas deste convidado serão apagados para sempre. Você recomeça do zero."; both: "Não dá para desfazer." |
| `delete_button_confirm` / `delete_button_cancel` | button | "Apagar conta" or "Apagar dados" (error color) → everything deleted, Home as a fresh guest + notice "Conta apagada." / "Dados apagados." (offline or error: notice, stays) / "Manter" |

### 10.9 Settings (route `SettingsRoute`, from `home_button_settings`; R2 artboards 23/24)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `settings_button_back` / `settings_text_title` | button / text | back to Home (ignored while signing out or Google runs) / "Configurações" |
| `settings_text_section_look` / `settings_text_section_account` | text | "APARÊNCIA" / "CONTA" |
| `settings_row_dark` / `settings_text_dark` | row / text | whole row toggles and **carries the state** (`checkable="true"`, `checked` = dark theme; `Q-002`) / "Modo escuro" + "Deixa o app com fundo escuro" |
| `settings_switch_dark` | switch | visual only (always `checked="false"` in the UiAutomator2 dump: read the row); dark mode is off by default, saved on the device (`forca_settings`), the whole app follows it at once |
| `settings_button_language` / `settings_text_language` | button / text | row "Idioma", under "Modo escuro", guest and account: the language on screen in its own name ("Português", "English", "Español") → `language_sheet`; absent while `LANGUAGES_ENABLED` is false (`prod` until the words exist, R6-09) |
| `language_sheet` / `language_text_title` | sheet / text | "Idioma" (mockup 73) |
| `language_button_pt` / `_en` / `_es` | button | the three languages, names never translated; the current one has `checkable="true"` and `checked="true"` (`selected` is `"false"` on the three); another one closes the sheet and rebuilds Settings in that language |
| `language_text_note` | text | under the options: "Uma partida já começada continua no idioma dela. A próxima vem no novo." |
| `language_button_close` | button | closes without a change |
| `settings_button_howto` / `settings_text_howto` | button / text | row "Como jogar" · "Refaça a partida guiada", above Conta, guest and account → `GuideRoute` (§10.16); absent while the server has no welcome bonus (R6-10) |
| `settings_text_section_notify` | text | "NOTIFICAÇÕES", between Aparência and Conta; **logged-in accounts only** (absent for guests and while the account loads; R5-02, artboard 32) |
| `settings_row_notify` / `settings_text_notify` | row / text | whole row toggles and **carries the state** (`checked` = setting on **and** Android allows notifications) / "Avisar da palavra do dia" + "Todo dia às 9h, se você ainda não jogou" (on) or "Desligado" (off). Turning on without permission → Android 13+ prompt (once), later → the app's notification settings |
| `settings_text_dark_hint` / `settings_text_notify_hint` | text | each row's second line: "Deixa o app com fundo escuro" / "Todo dia às 9h, se você ainda não jogou" or "Desligado" (follows `checked`; `Q-004`) |
| `settings_switch_notify` | switch | visual only, like `settings_switch_dark`: read the row. On by default; saved on the device (`daily_reminder`); `qa_notify=true` (dev launch extra) runs the 9:00 check at once |
| `settings_loading_account` | progress | account section while the session is read |
| `settings_text_guest` | text | guest only: "Você está jogando como convidado. Entre com uma conta para guardar seu progresso." |
| `settings_button_google` | button | guest only: "Entrar com Google" (same Google outcomes as `home_button_login`; Linked/Switched → fresh Home + notice "Conta conectada.") |
| `settings_button_email` | button | guest only, under Google: "Entrar com email" → `EmailRoute` (§10.13, R5-03); **hidden since 0.7.7.3** (D-56, `EMAIL_LOGIN_ENABLED` false) |
| `settings_button_account` | button | signed in only: the account. Google: tap → Google sheet to pick another account (signs in as it; `settings_button_account_loading` while it runs) → fresh Home + notice. Email account (R5-03, artboard 40): the email as the name, no Google badge, no chevron, not clickable (`enabled=false`) |
| `settings_image_account` | image | avatar circle with the initial of the name (else email) |
| `settings_text_account_name` / `settings_text_account_email` | text | Google name (falls back to the email, then "Conta Google") / email (only when a name exists) |
| `settings_text_account_state` | text | "Conta Google conectada", or "Conta com email" for an email account (R5-03) |
| `settings_button_nickname` / `settings_text_nickname` | button / text | signed in only (hidden when the profile cannot be read): row "Apelido" with the nickname, or "Escolha seu apelido" when none → `nickname_dialog` ("Trocar apelido", pre-filled); saved → the row shows it |
| `settings_button_logout` | button | signed in only: "Sair da conta" (`settings_button_logout_loading` while signing out) → `logout_dialog` |
| `settings_button_delete` | button | last in the account section: "Apagar conta" (signed in) or "Apagar meus dados" (guest), `settings_button_delete_loading` while it runs → `delete_dialog` (R6-03, mockups 51–54) |
| `settings_button_privacy` | button | fixed footer above the version, guest and signed in: "Política de privacidade" + icon ("abre no navegador"); opens the public policy page in the browser, no browser → notice `error_privacy` (R6-03, artboards 61–63) |
| `settings_text_version` | text | "Salve o Boneco · versão 0.3.0.1" (`versionName`, 4 parts, from `version.properties`) |

### 10.10 Nickname dialog (`StandardDialog` + `TextInput`, R2 artboard 19; from Settings, Home footer and Ranking)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `nickname_dialog` | dialog | opened by `settings_button_nickname`, `home_button_nickname` or Ranking |
| `nickname_text_title` / `nickname_text_body` | text | "Escolha seu apelido" (no nickname yet) or "Trocar apelido" (pre-filled) / "É assim que você aparece no ranking. Seu nome do Google nunca aparece."; R6-08 (mockup 71), opened by Ranking once per visit when `me.nicknameRemoved`: "Seu apelido foi removido" / "Ele foi denunciado e não segue os Termos de uso. Escolha outro para voltar ao ranking: é grátis e seus pontos continuam." |
| `nickname_text_terms` / `nickname_button_terms` | text / button | R6-08 (D-60), under the field in every mode except paid: "Ao salvar, você aceita os Termos de uso. Apelidos ofensivos são removidos." / "Termos de uso" → the public page in the browser (`openTerms`; no browser: error notice) |
| `nickname_field_name` | field | "Apelido"; keyboard Done = save |
| `nickname_text_support` | text | "3 a 16 caracteres: letras, números, ponto ou _" (hidden while an error shows) |
| `nickname_text_error` | text | under the field, dialog stays open: invalid (local check, or `JF012`) "Use 3 a 16 caracteres: letras, números, ponto ou _." · `JF013` "Esse apelido já está em uso." · `JF014` "Esse apelido não é permitido. Escolha outro."; cleared when the field changes |
| `nickname_button_confirm` / `nickname_button_cancel` | button | "Salvar" (`nickname_button_confirm_loading` while saving; both disabled) → closes + notice "Apelido salvo." (offline: notice, stays open; other errors: notice "Não deu pra salvar o apelido: tente de novo.") / "Agora não" |
| `nickname_text_free_change` | text | R5-05 (D-44, mockup 42), under the field when the player has a nickname and 1 free change left: "Esta é sua troca grátis. Depois dela, trocar de apelido é pago." (the first choice and a change with 2+ left show no note) |
| `nickname_paid` (prefix) · `nickname_paid_dialog` · `nickname_paid_text_title` / `nickname_paid_text_body` · `nickname_paid_button_confirm` / `nickname_paid_button_cancel` | dialog · text · button | R5-05 (mockup 43, `StandardDialog`), instead of the field when no free change is left (`profiles.nickname_changes_left` 0, or `JF019` on save): "Trocar de apelido é pago" / "Você já usou sua troca grátis. Para trocar de novo, compre uma troca na loja do Google Play." / "Ver na loja" → closes + info notice "A troca paga chega com a versão da loja." (until R6-07) / "Agora não". No price anywhere in the app |

### 10.11 Ranking (route `RankingRoute(tab)`, `tab` = `daily` | `weekly` | `monthly`, old `overall` → Mensal; R5-06 mockups 45–48, D-45/D-46)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `ranking_button_back` / `ranking_text_title` | button / text | back to Home / "Ranking" |
| `ranking_tab_daily` / `ranking_tab_weekly` / `ranking_tab_monthly` | tab | "Diário" / "Semanal" / "Mensal" (`selected` = current tab); every tab is points (`get_ranking`, `B-011`); switching shows the tab's last list at once while it reloads |
| `ranking_text_caption` | text | daily "Pontos de todas as palavras de hoje, palavra do dia (×2) incluída. Zera à meia-noite, horário de Brasília (UTC−3)." · weekly "Pontos ganhos nesta semana, palavra do dia e bônus de sequência incluídos. Zera na segunda às 00:00, horário de Brasília (UTC−3)." · monthly "Pontos ganhos em <mês>, palavra do dia e bônus de sequência incluídos. Zera no dia 1º às 00:00, horário de Brasília (UTC−3)." |
| `ranking_list` | list | up to 50 rows (players with a nickname only; ties → who reached the total first, db) |
| `ranking_row_N` / `ranking_text_name_N` / `ranking_text_detail_N` | row / text | position N (1–3 accented badge) / nickname / "N pts" (pt-BR thousands "1.240 pts"); R6-08: a row hidden by the player reads "Jogador oculto", one under review (3 different reports) "Apelido em análise", both muted, with position and points kept |
| `ranking_button_more_N` | button | R6-08 (mockups 65–69): "⋮" of row N (`content-desc` "Opções de <apelido>" / "Opções do jogador oculto") → `player_sheet`; absent on the own row and on a row under review |
| `player_sheet` / `player_text_title` / `player_text_position` / `player_button_close` | sheet / text / button | the player's options / nickname or "Jogador oculto" / "3º no ranking de hoje" (· da semana · do mês) / close |
| `player_button_report` / `player_button_hide` / `player_button_show` | button | "Denunciar apelido" → `report_dialog` / "Ocultar jogador" (`player_button_hide_loading` while sending) → notice "Jogador ocultado." / hidden row only: "Mostrar jogador" → notice "O jogador voltou a aparecer."; the tab reloads in place |
| `report_dialog` / `report_text_title` / `report_text_body` / `report_button_confirm` / `report_button_cancel` | dialog / text / button | "Denunciar este apelido?" / "<apelido> vai para análise e fica oculto para você. O jogador não sabe quem denunciou." / "Denunciar" (`report_button_confirm_loading` while sending) → notice "Denúncia enviada. O jogador foi ocultado para você." / "Cancelar"; other outcomes in `docs/USER_MESSAGES.md` |
| `ranking_text_empty` | text | daily "Ninguém pontuou hoje ainda." · weekly "Ninguém pontuou nesta semana ainda." · monthly "Ninguém pontuou neste mês ainda." |
| `ranking_loading` / `ranking_button_retry` | progress / button | first load of a tab / "Tentar de novo" after a failure (offline: notice "Sem conexão. Tente de novo."; other: error notice; `JF015` guest: back to Home, no notice) |
| `ranking_row_me` | row | pinned below the list, always visible: ranked → `ranking_text_me_position`, `ranking_text_me_name` "<apelido> (você)", `ranking_text_me_detail` "N pts"; else only `ranking_text_me_detail` |
| `ranking_text_me_position` / `ranking_text_me_name` / `ranking_text_me_detail` | text | own position / "<apelido> (você)" / "N pts", or not scored: "Você ainda não pontuou hoje" · "Você ainda não pontuou nesta semana." · "Você ainda não pontuou neste mês.", or no nickname: "Escolha um apelido para entrar no ranking de hoje" (daily) / "Escolha um apelido para entrar no ranking" |
| `ranking_button_history` | button | "Meu histórico" under the own row (ranked or not scored; not without a nickname) → `history_sheet` for the current tab |
| `ranking_button_me_nickname` | button | no nickname: "Escolher apelido" → `nickname_dialog`; also opened once per visit on the first list without a nickname; saved → the tab reloads |
| `ranking_turn` (prefix) · `ranking_turn_dialog` / `ranking_turn_text_title` | dialog / text | turn card (D-46, mockup 47): after the first list loads, one per closed period the player was ranked in and has not seen (`ranking_unseen_turns`), oldest first; title "O dia 17/12 terminou" · "A semana de 07/12 a 13/12 terminou" · "Novembro terminou"; pops in (none when animations are off) |
| `ranking_turn_text_position` | text | the big "3º": decorative, hidden from the tree on purpose (`clearAndSetSemantics` on its circle, so TalkBack does not read the position twice); **not in the UI dump**, read `ranking_turn_text_place` (`Q-008`) |
| `ranking_turn_text_place` / `ranking_turn_text_body` / `ranking_turn_text_fresh` | text | "Você ficou em 3º lugar" / "No ranking mensal de novembro, com 1.240 pontos." (daily/weekly alike) / "Dezembro começou do zero: boa sorte!" · "Hoje começou do zero: boa sorte!" · "Uma nova semana começou do zero: boa sorte!" |
| `ranking_turn_text_level` | text | R5-07: monthly card only, when the month that began is under the monthly-level rule: "Seu nível voltou para o 1. Bora subir de novo!" |
| `ranking_turn_button_confirm` / `ranking_turn_button_history` | button | "Ver o ranking de dezembro" · "Ver o ranking de hoje" · "Ver o ranking desta semana" → card marked seen (`mark_turns_seen`), that tab opens, next card if any / "Meu histórico" → marked seen, `history_sheet` of that period's tab; outside tap or back = marked seen |
| `history_sheet` / `history_text_title` | sheet / text | bottom sheet (mockup 48) / "Meu histórico · Diário" (· Semanal · Mensal) |
| `history_loading` / `history_button_retry` | progress / button | loading `ranking_history` / "Tentar de novo" after a failure |
| `history_card_best` / `history_text_best` | card / text | best position (db `best`): big "2º", "Melhor posição", "2º em setembro · 1.410 pts"; absent when there is no history |
| `history_text_caption` | text | "Seus últimos 30 dias. Os dias em que você não jogou não aparecem." · "Suas últimas 12 semanas. …" · "Seus últimos 12 meses. …" |
| `history_list` / `history_row_N` | list / row | newest first, N = 1.. in display order; row "novembro · 1.240 pts · 3º" (`content-desc` "novembro, 3º, 1.240 pts"); labels "17/12" · "07/12 a 13/12" · "novembro" (+ " de 2026" in another year) |
| `history_text_empty` | text | no closed period yet: "Ainda não há histórico aqui. Ele começa na próxima virada do ranking." |

### 10.12 Login dialog (`StandardDialog`, R2 artboard 12)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `login_dialog` | dialog | guest taps `home_button_ranking` |
| `login_text_title` / `login_text_body` | text | "Entre para jogar a palavra do dia" / "Com uma conta seu progresso fica salvo e você entra no ranking com um apelido. Seu nome nunca aparece." |
| `login_button_confirm` / `login_button_cancel` | button | Google button "Entrar com Google" on top (closes the dialog; Google outcomes listed at `home_button_login`, spinner on `home_button_login`) / "Agora não" |
| `login_button_email` | button | "Entrar com email", between Google and "Agora não" (R5-03, artboard 35): closes the dialog and opens `EmailRoute` (§10.13); **hidden since 0.7.7.3** (D-56) |

### 10.13 Email (route `EmailRoute(tab)`, from `login_button_email` / `settings_button_email`; R5-03 artboards 36–39) — unreachable since 0.7.7.3 (D-56)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `email_button_back` / `email_text_title` | button / text | back: from the code or reset step to the form, else leaves; title "Entrar com email" (form), "Criar conta" (code), "Nova senha" (reset) |
| `email_tab_create` / `email_tab_signin` | tab | "Criar conta" / "Entrar" (`selected` = current tab); the route opens on Criar conta |
| `email_card_form` | card | the form: `email_field_address` + `email_field_password` |
| `email_field_address` | field | "Email"; error `email_address_text_error`: "Digite um email válido." / "Esse email já tem conta. Use a aba Entrar." |
| `email_field_password` (+ `email_field_password_toggle`) | field | "Senha", hidden; the eye shows it. Support `email_password_text_support` "Mínimo de 8, com maiúscula, minúscula, número e símbolo" (Criar conta only); error `email_password_text_error`: "Use 8 ou mais caracteres, com maiúscula, minúscula, número e símbolo (como ! @ #)." / "Email ou senha incorretos." |
| `email_text_create_info` / `email_button_create` | text / button | Criar conta: "Vamos mandar um código de 6 dígitos…" / "Criar conta" (spinner `email_button_create_loading`) → code step |
| `email_button_forgot` / `email_button_signin` / `email_text_signin_info` | button / button / text | Entrar: "Esqueci a senha" (→ reset step, D-34 dialog first if the guest has progress) / "Entrar" (D-34 dialog first; success → fresh Home + "Conta conectada.") / note under the card |
| `email_card_code` / `email_text_code_title` / `email_text_code_info` | card / text / text | code step: "Confira seu email" / "Mandamos um código de 6 dígitos para <email>. Ele vale por 1 hora." |
| `email_field_code` | field | six boxes, digits only (paste works); error `email_field_code_error` "Código errado ou vencido." |
| `email_button_confirm` | button | "Confirmar" → fresh Home + notice "Conta criada." (same user, progress kept; Settings shows "Conta com email") |
| `email_text_resend_wait` / `email_button_resend` | text / button | "Reenviar código em 0:59"… for 60 s, then "Reenviar código" (code and reset steps) |
| `email_button_change` / `email_text_spam` | button / text | "Trocar email" (back to the form) / "Não chegou? Veja a caixa de spam." |
| `email_card_reset` / `email_text_reset_info` | card / text | reset step: "Mandamos um código para <email>. Digite o código e a nova senha." (+ `email_field_code`) |
| `email_field_new_password` (+ `email_field_new_password_toggle`) | field | "Nova senha"; support `email_new_password_text_support`, error `email_new_password_text_error` |
| `email_button_save` | button | "Salvar e entrar" → fresh Home + "Conta conectada." |
| Notices | — | offline → `notice_offline`; rate limit → info "Muitas tentativas. Tente de novo em alguns minutos."; other → error "Não deu pra entrar com email: tente de novo."; D-34 dialog = §10.8 `account_*` with body "…O progresso da conta continua como está." |

### 10.14 Scoring help (route `ScoringHelpRoute`, from `points_button_help`; R5-04, mockups 41/44)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `help_button_back` / `help_text_title` | button / text | back to Points (`contentDescription` "Voltar para pontos") / "Como funciona a pontuação" (wraps to 2 lines; the header grows) |
| `help_loading` / `help_button_retry` | progress / button | config not cached yet (after process death) / "Tentar de novo" after a failure |
| `help_card_example` | card | worked example computed from the config (`scoringExample`): "Palavra média · erros: 2 · dicas: 1" |
| `help_text_example_title` / `help_text_example_base` / `help_text_example_chances` / `help_text_example_hint` / `help_text_example_total` | text | title / "Palavra média: +20" / "Chances que sobraram (3) × 3: +9" / "Dicas usadas (1): −5" / "Total de pontos: 24" (each line merged as `label: value`; dev rules) |
| `help_card_<id>` / `help_text_<id>_title` / `help_text_<id>_body` | card / text / text | one per section, `<id>` in order: `word`, `chances`, `hints`, `daily`, `streak`, `lost`, `levels`, `rankings`, `practice`; numbers from `game_rules`, `difficulty_points`, `level_config`, `streak_milestones` ("3 dias +10 · 7 dias +25 · 15 dias +50 · 30 dias +100") |

### 10.15 Update required (no route: replaces the navigation while the version is below the minimum; R6-06, mockups 49/50)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `update_image_hangman` | image | whole stickman |
| `update_text_title` / `update_text_body` | text | "Atualize o app" / "Esta versão ficou antiga e não funciona mais. Atualize pela Play Store para continuar jogando." |
| `update_text_points` | text | "Seus pontos continuam guardados." |
| `update_button_store` | button | "Atualizar" → this app's Play Store page (Play app, else the browser); neither → notice `error_store` |
| `update_text_version` | text | "Versão instalada: 0.8.0.1" |

Test it on `dev` with the launch extra `qa_min_version=<versionCode>` (string; cold start or running app): above the installed code → this screen; `1` or a force-stop → normal app. Log: `event app outdated 24 < 999`, `event screen UpdateRequired`.

### 10.16 Guide (route `GuideRoute`, from "Jogar" for who never played, or `settings_button_howto`; R6-10, mockups 82–94)
| Tag | Type | What it is / state exposed |
|---|---|---|
| `guide_loading_screen` | progress | rules being read |
| `guide_image_hangman`, `guide_text_title`, `guide_text_body` | image / text | step 1 "Oi! Eu sou o Boneco." · "Descubra a palavra antes que eu suma."; the win ("Você me salvou!", no body) and the sign-in ("Quer guardar seus pontos e entrar no ranking?") reuse them |
| `guide_button_start` | button | "Começar" |
| `guide_button_skip` | button | "Pular", steps 1 to 7 and after losing → a normal game, no bonus, guide seen on this device |
| `guide_text_step` / `guide_text_balloon` | text | "Passo N de 7" / what the stickman says, in the language on screen; the word is MAÇÃ, APPLE or ARAÑA |
| `guide_image_arrow` | image | arrow next to the only control that moves the step (steps 2 to 6); never catches touches |
| `guide_button_next` | button | "Entendi" (steps 3 and 5, and over both rankings) |
| `guide_button_retry` | button | "Tentar de novo" after losing: back to the start of step 7 |
| `guide_text_word`, `guide_loading_bonus` | text / progress | win: the word; bonus not answered yet (8 s at most) |
| `guide_card_bonus`, `guide_text_bonus`, `guide_text_bonus_label`, `guide_text_bonus_pending` | card / text | "+20 pts" · "Bônus de boas-vindas", or "Seus 20 pontos chegam quando a conexão voltar."; no card when this player had it before |
| `guide_card_rules`, `guide_text_rules`, `guide_text_rule_word`, `guide_text_rule_errors`, `guide_text_rule_hint` | card / text | "Nas próximas partidas" and its three values, from the server config (labels in `<tag>_label`) |
| `guide_text_rule_word_label`, `guide_text_rule_errors_label`, `guide_text_rule_hint_label` | text | the label of each value |
| `guide_button_continue` | button | "Continuar"; `guide_button_continue_loading` and disabled until the bonus is answered |
| `guide_button_google` / `guide_button_later` | button | optional sign-in (guests only): "Entrar com Google" (`_loading` while it runs) / "Agora não" → example ranking |
| `guide_text_example` | text | "Exemplo": invented rows (ranking without an account, history always) |
| `guide_button_back` | button | history example: back to Home |
| `guide_button_play` / `guide_button_home` | button | "Jogar valendo pontos" → a normal game / "Ir para o início" |

Steps 2 to 7 are the real game screen: `game_*` tags keep their names, title "Partida". Covered meanwhile, so out of the dump: the "Dicas" card in steps 2 to 5 and after losing, the keyboard in step 6. In step 6 `game_button_hint` takes the hint at once, without `hint_dialog`. The rankings are the real screen with `ranking_*` tags; the example has no `ranking_text_caption` nor `ranking_button_history`.

Launch extra `qa_guide` (`dev` only, string): `false` marks the guide as seen (use it on a clean start), `true` lets it open again for a new guest. A session started by `qa_guest` or the QA login skips it. For 400 ms after a step or screen changes the guide ignores taps (double tap): wait for the new control before tapping. Log: `event guide step <n>`, `skipped`, `finished`, `bonus granted|already|pending`.
