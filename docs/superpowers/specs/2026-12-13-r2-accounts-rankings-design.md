# R2 app design — Accounts and rankings (Salve o Boneco)

> **Status:** approved by the operator (2026-12-13; builder check done) · **Date:** 2026-12-13 · **Item:** `P0-03` for R2 (`.agents/ROADMAP.md` §8)
> **Inputs:** decision record `P0-01` (D-05, D-19, D-20, D-22, D-23, D-33..D-36), approved R2 mockups (`P0-02`, canvas https://claude.ai/artifact/TwoWbQTac9YH4pf8jhGjMk, page "R2 · contas e rankings", artboards 11–21), R1 design (`2026-12-11-r1-app-design.md`, still binding where this file is silent), db contract `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8.
> **Release covered:** R2 — accounts and rankings, **`dev` only** (D-33: no Play publication before R5).

## 1. Intent

A guest who likes the game can keep their progress under a Google account, pick a public nickname, play one shared **word of the day** worth double points, and compare themselves on a **daily** and an **overall** ranking. R2 turns a solo game into a lightly social one without asking anything of a player who just wants to keep playing as a guest.

**Why this shape:** R1 proved the core loop as a guest. Login exists to protect progress and to give rankings a stable identity; the nickname exists so the ranking never shows a real name (D-23). The suite also needs a scripted, non-Google login to reach known words (D-36, `Q-001`), which R2 delivers first.

## 2. Goals, non-goals, anti-goals

**Goals (R2)**
- **QA login (D-36):** `dev` flavor only, intent extras `qa_email` / `qa_password` sign in with email/password; first deliverable, with `T-NNN` + APK.
- **Google login (D-05, D-19):** from Home and from any login-only entry; the guest becomes the Google account and keeps points, level, words solved and the open game.
- **Account already in use (D-34):** warn and switch, never merge.
- **Sign out:** back to a brand-new guest; progress stays on the Google account.
- **Nickname (D-23):** unique, 3–16 characters, profanity filtered by the server; asked the first time it is needed; changeable later.
- **Word of the day (D-20):** same medium word for everyone, one attempt per day, ×2 points counting toward level and overall ranking, turns at 00:00 America/Sao_Paulo, login only.
- **Rankings (D-22, D-35):** daily and overall, top 50 plus the player's own position, login only.
- Every new element automatable (`[R-SELECTOR]`), every update shipped to the suite as `T-NNN` + APK (`[R-APKUPDATE]`).

**Non-goals (later)**
- Account deletion and anything Play-facing (R5-03). Give-up flow. Streaks, weekly ranking (R4). Offline practice (R3). Other login providers. Avatars or profile photos.

**Anti-goals**
- The Google name, email or photo shown anywhere a player other than the owner can see it.
- Guest progress silently lost: any path that discards it goes through the D-34 warning.
- Ranking order, daily word choice or the ×2 computed on the client.
- A guest blocked from the normal game because they have not signed in.
- A test-only login reachable in a `prod` build.

## 3. Constraints

- Everything in R1 spec §3 still holds (KMP `shared` + `androidApp`, Compose M3, min SDK 26, `[R-UISTD]`, `[R-SEC]`, pt-BR strings in resources, English code/docs).
- Schema, RLS and RPCs live in `bd-jogo-forca`; the app asks with `F-NNN` (§7) and never assumes a contract before reading it there (`AGENTS.md` §10).
- `dev` only: the `prod` flavor keeps compiling but is not configured or tested in R2.
- Google sign-in needs operator setup outside the repo: a Google Cloud OAuth **Web** client (its id goes to the app and to Supabase) and an **Android** client for `com.kal9941.forca.dev` with the debug keystore SHA-1; Google provider enabled on the `dev` project.

## 4. Approaches (operator chose A, 2026-12-13)

- **A — Native account picker + link by ID token (chosen).** Credential Manager returns a Google ID token; the app calls supabase-kt `auth.linkIdentityWithIdToken(Google, idToken)` (present in 3.9.0). The anonymous user becomes the Google user: same `auth.uid()`, so every row stays put. If the Google identity already belongs to another user, linking fails; the app shows the D-34 warning and, on confirm, signs in with `signInWith(IDToken)`.
- **B — Browser OAuth via `linkIdentity` + deep link.** Same server result, leaves the app, needs redirect setup. Rejected: worse experience, no gain.
- **C — Sign in without linking + server copy of guest progress.** Rejected: D-34 already rules out merging; more db code and failure points.

The rest keeps R1's approach A (thin client over `security definer` RPCs).

## 5. Screens and navigation

Layout follows the approved R2 artboards; spacing and composition are the builder's within `[R-UISTD]`.

| Screen | Artboard | Change from R1 / content | Leaves to |
|---|---|---|---|
| Home — guest | 11 | R1 Home plus: locked **word-of-the-day card** (dashed, lock icon), "Ver ranking" and "Ver pontos" side by side, **"Entrar com Google"** (official Google button style), footer "Jogando como convidado" | Game, Login dialog, Points, Google flow |
| Login dialog | 12 | `StandardDialog`-style, stacked: "Entre para jogar a palavra do dia" · body · "Entrar com Google" / "Agora não". Opened by the locked card or "Ver ranking" as a guest | Google flow, back |
| Account in use | 13 | D-34: "Essa conta já tem progresso" · "Entrar nela descarta o progresso deste convidado (N pts)…" · stacked "Entrar e descartar" (danger) / "Cancelar" | Home (switched) or back |
| Home — signed in | 14 | Word-of-the-day card in one of its states (15), "Ver ranking" opens Ranking, footer "Jogando como <nickname>" (or "Escolha seu apelido" link when null); no Google button | Game, Daily game, Ranking, Points |
| Daily card states | 15 | guest locked · available "Jogar agora" · in progress "Continuar" + errors left · done: position, word, points, "Volta à meia-noite" | — |
| Daily game | (Game) | R1 Game screen with a "Palavra do dia · ×2" badge in the top bar; same keyboard, hints, rules | Daily result, Home |
| Daily result | 16 | R1 Result variant: badge, breakdown with a "Palavra do dia ×2" row, total, position card "Nº no ranking de hoje"; primary "Ver ranking", secondary "Voltar ao início". Lose variant: R1 lose layout + badge + position or "Você não pontuou hoje" | Ranking, Home |
| Ranking | 17, 18 | Back + "Ranking"; tabs **Diário / Geral**; one-line rule caption; list (`LazyColumn`) of up to 50 rows: position badge (top 3 accented), nickname, detail (daily: errors · hints [· time]; overall: points); pinned own row at the bottom, always visible | Home |
| Nickname dialog | 19 | Title, body (Google name never shown), field "Apelido" with support text and server error, "Agora não" / "Salvar" | back |
| Points and account | 20 | **Superseded 2026-12-14:** Points stays R1 (points only); the account, "Sair da conta" and the nickname row live in Settings (artboards 22–24, gear on Home) | — |
| Logout dialog | 21 | "Sair da conta?" · body · "Ficar" / "Sair" (danger) | Home as new guest |

**Navigation:** new routes `RankingRoute(tab)` and the daily variants of Game/Result reuse the existing routes with a `kind` argument *(builder may pick separate routes if cleaner)*; dialogs are state of the screen that opens them. Back from Daily result goes Home, as R1 Result.

## 6. Flows and state

### 6.1 Account state (`shared`)
`AccountState` = `Guest(profile)` | `Signed(profile, nickname?)`, derived from the current Supabase user: anonymous → Guest; any non-anonymous identity (Google, or the QA email account) → Signed. Exposed as a `StateFlow` by `AccountSession`; Home, Points, Ranking and the daily card read it. Every account change (link, switch, sign-out, QA login) reloads config-independent data (profile, daily status) and clears in-memory game holders.

### 6.2 Google sign-in
1. "Entrar com Google" → `GoogleIdTokenSource.request()` (Android: Credential Manager with `GetSignInWithGoogleOption`, server client id = Web client id from `BuildConfig.GOOGLE_WEB_CLIENT_ID`, a nonce when the supabase-kt call accepts one).
2. User cancels / no Google account on the device → no change; cancel is silent, "no account" shows `Notices.info` with the reason.
3. `linkIdentityWithIdToken` succeeds → `Signed`; Home updates in place, notice success "Conta conectada." If nickname is null, nothing is asked yet (asked on first need, §6.4).
4. Link fails because the identity belongs to another user (Supabase auth error code `identity_already_exists`, mapped by code, never by message) → if the guest has `totalPoints > 0` or an open game (`profiles.has_open_game`, F-004), open the D-34 dialog with the guest's points; else switch without asking *(agent's call: nothing to lose)*. Confirm → `signInWith(IDToken)` with the same token (request a fresh one if it expired) → `Signed` as that account. The abandoned anonymous user is left to the db (cleanup is its call).
5. Any other error → `Notices.error` "Não deu pra entrar: <motivo>."; offline → the offline notice (not the offline route: Home stays usable).

### 6.3 Sign out
"Sair da conta" → Logout dialog → "Sair" → `auth.signOut()` → `GuestSession.ensure()` creates a new anonymous user → Home as a fresh guest (level 1, 0 pts). The previous Google account keeps everything and returns on the next Google sign-in (that sign-in, from a guest with progress, goes through §6.2 step 4).

### 6.4 Nickname
- Rules (D-23): 3–16 characters from letters, digits, `.` and `_`; unique ignoring case; basic profanity filter. The server is authoritative; the client checks length and charset for instant feedback only.
- Asked when a Signed player with a null nickname (a) opens Ranking, or (b) reaches the Daily result. "Agora não" closes it; the ranking still opens; asked again next time.
- Changeable from **Settings** (row "Apelido", operator 2026-12-14: the account lives only in Settings), same dialog pre-filled.
- A Signed player without a nickname **is not listed and has no position** (operator, 2026-12-13): they do not count in anyone else's position; their pinned row, the Daily result and the Home `done` card show "Escolha um apelido para entrar no ranking de hoje" with a button that opens the dialog. Saving a nickname the same day enters the ranking with the result already played.
- Errors from the RPC by code: invalid, taken, not allowed (profanity) → message under the field; network → notice.

### 6.5 Word of the day
- Home card state comes from `daily_status()` (§7): `locked` (guest), `available`, `in_progress` (with errors left), `done` (won/lost, points, position or null).
- "Jogar agora"/"Continuar" → `start_daily()` returns a `GameState` with `kind = daily`; the R1 `GameController` plays it unchanged through `guess_letter` / `use_hint` / `get_game`.
- Finished → Daily result; `breakdown` includes the daily multiplier as returned (×2 from `game_rules`, D-16); position comes from the finished state or `daily_status()`.
- **Independent of the normal game (operator, 2026-12-13):** a player may have one open normal game and one open daily game at the same time; "Jogar" resumes the normal one, the daily card resumes the daily one. `start_or_resume_game` never returns a daily game.
- One attempt per day: starting again the same day returns the finished state (card shows `done`).
- Day turns mid-game: the daily game left open **counts as lost (0 pts)** automatically; further moves are rejected with its own code; the app shows notice "A palavra do dia acabou. Amanhã tem outra." and returns Home. The card is re-read on every Home resume, so the turn at 00:00 BRT shows without restarting the app.
- Guest tapping the card → Login dialog.

### 6.6 Rankings
- `get_ranking(kind, limit = 50)` returns ordered rows plus the caller's own row (position or null, same fields).
- Daily order (D-35): solved → fewer errors → fewer hints → earlier finish. Only today's (BRT) daily games, finished; lost games are not listed.
- Overall order: total points desc; ties → more words solved, then earlier account creation *(agent's call, db may refine)*.
- Login only: a guest opening Ranking gets the Login dialog instead.
- Loading/error as R1 (`LoadingSection`, retry, offline notice). Pull-to-refresh is not required; reopening the tab reloads.

### 6.7 QA login (D-36)
- `MainActivity` reads extras `qa_email` / `qa_password` **only when `BuildConfig.QA_LOGIN_ENABLED`** (true in `dev`, false in `prod`). With both present: sign out whatever session exists, `signInWith(Email)`, then load Home as usual. Failure → notice error, falls back to the normal guest flow.
- The credentials are never logged; the Logcat line says `QA login -> ok` / the exception class.
- The QA account counts as `Signed` (non-anonymous), so daily and ranking work for the suite.
- Back to a guest *(agent's call)*: extra `qa_guest=true` (same `dev` gate) signs out and creates a fresh anonymous guest before Home loads, so the suite can run guest scenarios after a QA login without clearing app data (it runs with `noReset`).

## 7. Database contract the app needs — `F-NNN` to open in `bd-jogo-forca` after approval

Field names below are proposals; the db's delivered contract wins (as with `F-001`).
- **F-004 Auth for R2:** Google provider on `dev` with the operator's Web client id (and the Android client accepted as audience); manual identity linking enabled; anonymous sign-ins stay on; linking an identity owned by another user returns the standard `identity_already_exists` error; read-only `profiles.has_open_game` (normal game in progress) in the own-row select, for the D-34 rule *(agent's call)*.
- **F-005 Nickname:** `profiles.nickname` (null by default, unique ignoring case) readable in the own-row select; `set_nickname(p_nickname)` for non-anonymous callers only → updated profile; distinct `errcode`s for invalid format, taken, refused by the filter, anonymous caller.
- **F-006 Word of the day:** one medium word per BRT date, same for everyone; one open game **per kind** (normal and daily independent; `start_or_resume_game` ignores daily games); `start_daily()` (non-anonymous only) → `GameState` + `kind`, resumes or returns the finished state; `daily_status()` → state, errors left, points, position (null without a nickname); ×2 applied at finish; a daily game still open after the day turns is finished as lost (0 pts) and further moves are rejected with a distinct `errcode`; `qa_reset_player` also resets the QA account's daily attempt (suite).
- **F-007 Rankings:** `get_ranking(p_kind, p_limit)` → rows `{position, nickname, errors, hints, finishedAt}` (daily) or `{position, nickname, totalPoints}` (overall) plus `me` (same shape, position and nickname null without a nickname); only players with a nickname are listed **and counted** in positions; orders as §6.6.

## 8. Architecture

- `shared/auth/`: `AccountSession` (state, `linkGoogle(token)`, `switchToGoogle(token)`, `signOut()`, `qaLogin(email, password)`), `GoogleIdTokenSource` (interface; Android implementation in `androidApp` because Credential Manager needs an Activity context).
- `shared/profile/`: nickname rules (`NicknameRules.check`) and `set_nickname` call in `ProfileRepository`.
- `shared/daily/`: `DailyRepository` (`start_daily`, `daily_status`), `DailyCardState` mapping.
- `shared/ranking/`: `RankingRepository`, `RankingRows` (display mapping, pinned row).
- `shared/game/`: `GameState` gains `kind`; `GameController` unchanged apart from passing it through.
- `androidApp`: Credential Manager dependency, new screens/dialogs, Home and Points variants, `RankingRoute`, QA-login hook in `MainActivity`.
- Errors keep R1's `AppError` mapping by code; new codes from §7 map to pt-BR notices listed in `docs/USER_MESSAGES.md`.

## 9. Build, flavors, tooling

- New per-flavor property `forca.<flavor>.googleWebClientId` in `secrets.properties` → `BuildConfig.GOOGLE_WEB_CLIENT_ID` (missing → that flavor fails with a clear message, as Supabase keys do).
- `BuildConfig.QA_LOGIN_ENABLED`: `true` for `dev`, `false` for `prod`.
- Dependencies: `androidx.credentials`, `credentials-play-services-auth`, `com.google.android.libraries.identity.googleid`, pinned in the version catalog at plan time and recorded in `PROJECT_CONTEXT.md` §2.

## 10. Testability (`[R-SELECTOR]`)

- New tag prefixes: `login_`, `account_`, `nickname_`, `ranking_`, `logout_`, `daily_` — each added to `SelectorInventoryTest`'s screen list and to `PROJECT_CONTEXT.md` §10 with the code.
- Minimum tags: `home_button_google`, `home_card_daily`, `home_button_daily`, `home_text_daily_state`, `home_button_ranking`, `home_text_account`; `login_dialog` (+ `_button_confirm`/`_button_cancel`); `account_dialog` (+ `_text_body`, buttons); `nickname_dialog`, `nickname_field_name`, `nickname_text_error`; `ranking_tab_daily`, `ranking_tab_overall`, `ranking_row_<n>`, `ranking_row_me`, `ranking_text_caption`; `game_text_daily_badge`; `result_text_daily_badge`, `result_text_daily_multiplier`, `result_text_daily_position`; `points_card_account`, `points_button_nickname`, `points_button_logout`; `logout_dialog`.
- The suite drives login with the QA extras (§6.7); Google sign-in itself is validated by hand on the operator's phone (the account picker is not automated).

## 11. Testing

- **Unit (`shared`):** `AccountSession` branches (link ok, identity exists with/without guest progress, cancel, error, sign-out creates a new guest, QA login); nickname rules; daily status mapping and expired-day handling; ranking parsing, pinned row and "Sem apelido" row; `GameState.kind` parsing — JSON samples copied from the db contract once delivered.
- **Repository:** Ktor `MockEngine` for request shape and error codes; live behavior against `dev` (`[R-REALAPI]`).
- **E2E:** suite through `T-NNN` + APK after each plan (`[R-APKUPDATE]`): QA login, daily play and result, ranking tabs and own row, nickname errors, sign-out.

## 12. Delivery order (input to the plans)

1. **Plan 1 — QA login + accounts:** D-36 hook first (own `T-NNN` + APK, unblocks `Q-001`); then `AccountState`, Google sign-in with linking and D-34, sign-out, Home/Points variants — after `F-004` and the operator's Google setup.
2. **Plan 2 — Nickname + rankings:** after `F-005` and `F-007`.
3. **Plan 3 — Word of the day:** after `F-006`.
Open `F-004`..`F-007` right after this spec is approved, so the db can work in parallel.

## 13. Open items

- **Operator:** Google Cloud OAuth Web client + Android client (`com.kal9941.forca.dev`, debug SHA-1); Google provider and its client id on Supabase `dev`; fill `forca.dev.googleWebClientId` in `secrets.properties`.
- **Db:** cleanup policy for abandoned anonymous users after a D-34 switch (its call).

## 14. Plan 3 addendum — word of the day (approved by the operator, 2026-12-14)

- **Approaches considered:** (a) reuse `GameRoute`/`ResultRoute` with a `daily` argument and let `GameState.kind` drive the variant — **chosen**: one game screen, one result screen, no duplicated controller; (b) separate `DailyGameRoute`/`DailyResultRoute` — duplicates screens for a badge and two rows; (c) a daily-only controller — contradicts §6.5 ("the R1 `GameController` plays it unchanged").
- **Fifth card state `unavailable`** (db `daily_status`, not in §5): card disabled with "Sem palavra do dia hoje" *(agent's call)*.
- **Daily result:** no "Próxima palavra"; primary "Ver ranking", secondary "Voltar ao início"; a Signed player without a nickname gets the nickname dialog on arrival (§6.4 b); a level-up goes through Level up first, as R1.
- **Day turn (`JF011`):** notice "A palavra do dia acabou. Amanhã tem outra." and back to Home; the card is re-read on every Home resume.
- **Delivery:** version 0.3.0.1 (`[R-VERSION]`, new feature); installed and checked on the operator's phone (flow exception 2026-12-14); commit only with the operator's approval (`[R-COMMITOK]`).

### 14.1 R2-05 polish decisions (operator, 2026-12-14)
- Done card, won without a nickname: keeps the prompt line and gains "Escolher apelido" (`home_button_daily_nickname`), which opens the same nickname dialog as the Home footer (§6.4 as written).
- Daily Game: the "Palavra do dia · ×2" badge stays on its own line under the header, not in the top bar (the bar already holds "Jogar" and the level); this replaces "in the top bar" in §6.5.
- The daily Result decides its position with the game itself: a read after 00:00 BRT (new day) or a failed read still shows "Você não pontuou hoje" for a lost game; a won game whose day turned shows no position card.

