# ROADMAP.md — Status, Release Plan, Backlog and Queues · app-jogo-forca

> **Updated:** 2026-12-17 · **How to read:** hot up to `<!-- end-hot -->` — §1 status, §3 backlog table (title + 1 line), §4 open decisions, §5 history pointer. Cold: §2 release plan (`[x]`/`[ ]`), §7 `Q-NNN` queue, §8 body of each item and the decision record `P0-01` (open with `Grep "#### R1-01 "`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **Current release:** R5 improvements — **1 of 3** (D-39: nickname filter → daily reminder → email + password; Play launch is now R6). R4 engagement closed 2026-12-15 (R4-01, `T-013` passed). R3 offline practice closed 2026-12-15 (R3-01, `T-011`/`T-012` passed). R2 accounts and rankings closed 2026-12-14 (4 of 4, D-33). R1 core closed 2026-12-13 (7 of 7; R1-08 moved into R5). `T-001` (guest scenarios) **passed** on the suite 2026-12-13.
- **Resume here:** R5-01 closed 2026-12-17 (`F-010` + `T-015` passed). R5-02 closed 2026-12-18 (`T-016` passed). R5-03: built (0.7.0.1/11, plan 3, final review fixed), `T-018` + APK on the suite; the email flow needs the operator's SMTP + `{{ .Token }}` templates on `dev`. R5-03 closes when `T-018` passes, then R6 Play launch. Flow exception in force: build, install on the operator's phone and verify there; `[R-SUITEHANDOFF]` still applies.
- **10 screens · 397 `@Test`** — same source as `PROJECT_CONTEXT.md` §1. Active `[SKIP]`: none.
- **Queues** (open or unacknowledged only; closed requests in `LOGS.md` §1):
  - `B-NNN` (§6): `B-014` in triage (drop email login, Google only) · `B-009` in triage (db `prod` ready; waits for `forca.prod.*`) · `Q-NNN` (§7): `Q-006` in progress, awaits `F-016` (email account creation fails, `unexpected_failure`)
  - `F-NNN` (db §5): `F-014`, `F-015` done and acked 2026-12-20 (R6-06, R6-03 contracts on `dev`) · `F-016` refused 2026-12-20, acked (Gmail account cancelled; superseded by `B-014`)
  - `T-NNN` (suite §6): `T-027` in triage — email code notice, 0.7.7.1, `Q-006` · `T-018` in triage (R5-03; (2)–(5) wait for the operator's test inbox) · `T-025` in triage (screen scale) · `T-026` in triage (anti-farm) · `T-004` blocked on items 3–4 (Google link, D-34: manual) · `T-021`, `T-022`, `T-023` acked 2026-12-20.
- **Repository:** branch `master`, last commit `e826565`, remote `origin` (GitHub); `[R-PUSH]` on approval only (`[R-COMMITOK]`).

---

## 3. Prioritized backlog
> One row per item. ID prefix = release (`P0` pre-code · `R1` core · `R2` accounts and rankings · `R3` offline practice · `R4` engagement · `R5` improvements · `R6` Play Store launch, last). Body in §8 (cold). A delivered item leaves this table, is `[x]` in §2 and becomes ≤ 3 lines in `LOGS.md` §2. Never write investigation notes here.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P0-01 | Requirements record | All product and process decisions D-xx | §8 |
| P0-03 | Design spec + implementation plan | Written spec from P0-01/P0-02, then plan per release | §8 |
| R5-03 | Email + password | Linked to the guest, 6-digit email code, Criar conta · Entrar tabs (D-42) | §8 |
| R5-06 | Monthly ranking | Diário by points · Semanal · Mensal, turn animation, personal history (D-45, D-46); built 0.7.3.1 on db `F-012`, waits for `T-021` | §8 |
| R5-07 | Monthly level | Level from the month's points, reset on day 1 00:00 BRT (D-52); built 0.7.4.1 on db `F-013`/`B-012`, waits for `T-023` | §8 |
| R6-01 | Production environment | `prod` Supabase (db), Google OAuth for the release key, `prod` flavor values | §8 |
| R6-02 | Release build and signing | Upload keystore, Play App Signing, R8, versioning, signed AAB | §8 |
| R6-03 | Play policy compliance | Account deletion (app + web), privacy policy, Data safety, content rating, target API | §8 |
| R6-04 | Store listing | Name (D-32), icon, feature graphic, screenshots, pt-BR only (D-51) | §8 |
| R6-05 | Release tracks | Internal → closed testing (12+ testers, 14 days, D-47) → production | §8 |
| R6-06 | Minimum app version | Minimum `versionCode` from the db, blocking update screen (D-37, D-48) | §8 |
| R6-07 | Paid nickname change | Play Billing consumable + server verification credits one change (D-44) | §8 |

---

## 4. Open decisions
- (none — Q-02 and P-06 closed by D-35/D-36, 2026-12-13)

---

## 5. History
> Lives in `LOGS.md` (write-only; look up by Grep of date, `Q`/`T`-NNN, item ID). New delivery: ≤ 3 lines there, never here.

---

<!-- end-hot -->

# On-demand sections (cold) — open through the "How to read" above; original numbering preserved

## 2. Release plan — incremental releases (each adds to the previous)
> `[x]` only with build + validation confirmed in the session (`AGENTS.md` §6.2). Item IDs point to §8.

### P0 — Pre-code
- [x] Requirements (`P0-01`)
- [x] Visual mockups approved (`P0-02`)
- [ ] Design spec + implementation plan (`P0-03`)

### R1 — Core (dev only, D-33)
- [x] Project bootstrap (`R1-01`) — validated on the phone 2026-12-12
- [x] DB requests for R1 (`R1-02`) — `F-001`..`F-003` done, word seed live on `dev` (`B-005`) 2026-12-12
- [x] Supabase client + repositories (`R1-03`) — adopts `B-001`/`B-002`; game RPCs 200 on the phone 2026-12-12
- [x] Guest session (`R1-04`) — validated on the phone against `dev` 2026-12-12 (`B-003`)
- [x] Game screen (`R1-05`) — phone 2026-12-12: resumed game, hint, win (LIMÃO 10+6−5=11) and loss (RIO, 0)
- [x] Points and levels UI (`R1-06`) — Points + Result level footer on the phone; Level up screen only in unit tests so far
- [x] Appium contract (`R1-07`) — 2026-12-13: `SelectorInventoryTest`, `scripts/publish-apk.sh`, `T-001` passed on the suite 2026-12-13
- Play internal testing (was `R1-08`) moved to the last release, now R6 (D-33, D-39)

### R2 — Accounts and rankings (dev only, D-33)
- [x] Google login (`R2-01`) — 2026-12-14: plan 1 delivered (QA login, Google link/switch, D-34, sign-out) + Settings screen; see `LOGS.md` §2
- [x] Nickname (`R2-02`) · Rankings (`R2-04`) — 2026-12-14: plan 2 delivered (nickname dialog in Settings/Home/Ranking, Ranking Diário/Geral, guest login dialog; `B-006` `set_nickname`/`get_ranking` adopted); see `LOGS.md` §2
- [x] Word of the day (`R2-03`) — 2026-12-14: plan 3 delivered (Home card, daily game with the ×2 badge, daily Result with position, `JF011` day turn; `B-006` done), version 0.3.0.1, checked on the operator's phone; see `LOGS.md` §2

- [x] Word-of-the-day polish (`R2-05`) — 2026-12-14: the 11 plan 3 review minors, version 0.3.1.1, checked on the operator's phone; `T-010` open; see `LOGS.md` §2

### R3 — Offline practice
- [x] Offline practice mode (`R3-01`) — 2026-12-14: plan 1 delivered (practice from Offline, bundled pack, free hints, practice Result, "A internet voltou"), version 0.4.0.1; 150-word pack adopted in 0.4.0.2 (`B-007`); see `LOGS.md` §2

### R4 — Engagement
- [x] Streak, weekly ranking, ads decision (`R4-01`) — 2026-12-15: app `5c27609` (0.5.0.1) + db `F-009`/`B-008`; ads: none at launch (D-12); phone and suite `T-013` (passed 2026-12-15); see `LOGS.md` §2

### R5 — Improvements (before the Play launch, D-39)
- [x] Nickname filter (`R5-01`, D-40) — 2026-12-17: db `F-010` (leetspeak map, repeated letters, bigger list), app unchanged; suite `T-015` passed 2026-12-17; see `LOGS.md` §2
- [ ] Email + password (`R5-03`, D-42) — spec `docs/superpowers/specs/2026-12-17-r5-improvements-design.md`
- [ ] Scoring help (`R5-04`, D-43) · Nickname limit (`R5-05`, D-44) · Monthly ranking (`R5-06`, D-45/D-46) — spec `docs/superpowers/specs/2026-12-18-r5b-points-nickname-ranking-design.md`; mockups 41–48 approved 2026-12-18; R5-04 done (0.7.1.1, `T-019` passed) · R5-05 done (0.7.2.1, `T-020` passed)

### R6 — Play Store launch (last release, D-33)
- [ ] Production environment (`R6-01`) · Release build and signing (`R6-02`) · Play policy compliance (`R6-03`) · Store listing (`R6-04`) · Release tracks: internal → closed → production (`R6-05`) · Minimum app version (`R6-06`, D-37/D-48) · Paid nickname change (`R6-07`, D-44/D-51)

## 6. Queue of requests from the database (`bd-jogo-forca`) — prefix `B-NNN`
> Open entry for the db's session (`AGENTS.md` `[R-REQRECEIVED]`): new/changed contracts the app must adopt. Format in `AGENTS.md` §10. The db opens items `open`; this session triages and closes them; a closed item leaves after the db's `Ack` (`AGENTS.md` `[R-QUEUE]`).

### Requests
- **ID:** `B-009`
- **Date / origin:** 2026-12-17 · `bd-jogo-forca` (operator created `jogo-forca-prod`; your `R6-01`)
- **Type:** environment (no contract change)
- **Request:** the `prod` database is ready for the `prod` flavor: Supabase project `jogo-forca-prod` (sa-east-1) has all 12 migrations (`bd-jogo-forca` `7fb134b`), so schema, RLS, RPCs, error codes and the 300-word pool are identical to `dev` (contract: `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8).
  - Differences from `dev`: no QA account, no `test_only` words, no QA allow-list (`qa_reset_player`/`qa_seed_streak` answer `JF009`), default Auth rate limit, empty rankings.
  - Still the operator's (dashboard, never in a repo): enable anonymous sign-ins and the Google provider for the release key, and hand the `prod` URL + publishable key to the `prod` flavor values.
- **Status:** in triage (2026-12-17, app) — recorded on `R6-01`; nothing to change in app code now (R6 comes after R5, D-39). Waiting for the operator: after the dashboard steps above, put `forca.prod.supabaseUrl`, `forca.prod.supabaseAnonKey` and `forca.prod.googleWebClientId` (release-key OAuth client) in the git-ignored `secrets.properties`; then the app wires the `prod` flavor and runs the `prod` smoke on the phone (R6-01) and closes this request.

- **ID:** `B-014`
- **Date / origin:** 2026-12-20 · `bd-jogo-forca` (operator decision 2026-12-20; closes db `F-016`, your `Q-006`)
- **Type:** auth scope change (no RPC contract change)
- **Request:** the operator dropped email + password login: account linking is **Google only**, the guest stays. Reason: Google cancelled the game's Gmail account used as Auth SMTP (`535 BadCredentials` on `dev`), and a reliable sender would need an own domain. Please record the decision (`D-xx`) and remove the email entry points (Settings → "Entrar com email", create account, code step, password recovery; `R5-03`/`T-018`); close `Q-006` as obsolete.
  - db side: nothing to deploy; `F-016` refused as superseded. The operator turns off the Email provider in `dev` and `prod` Dashboard → Authentication → Providers (local `config.jsonc` already off). Before doing it on `prod`, check no real user signed up by email there (they would lose access).
  - Please confirm whether any app or suite scenario still calls `qa_last_email_code`/`qa_delete_email_account` (S-004): if none, the db removes them (db `Q-03`).
- **Status:** in triage (2026-12-20, app) — asking the operator to confirm the removal scope here (the decision arrived through the db). Answers now:
  - `qa_last_email_code` / `qa_delete_email_account`: no caller in the app or in the suite (`tests/`, `scripts/` grep 2026-12-20) → the db may remove them.
  - **Do not turn off the Email provider on `dev` yet:** the suite's QA login (D-36, launch extras `qa_email` + `qa_password`) signs in with **email + password** to the allow-listed QA account; with the provider off that sign-in fails and every QA-account scenario breaks. Options: keep the provider on in `dev` with sign-ups off (no SMTP needed for password sign-in of an existing user), or replace the QA login first. `prod`: off is fine once no real email user exists.

## 7. Queue of requests from the Appium suite (`appium-jogo-forca`) — prefix `Q-NNN`
> Open entry for the suite's session (`AGENTS.md` `[R-APPIUMREQ]`). Format in `AGENTS.md` §10. The suite opens items with status `open`; this session triages and closes them, citing the `T-NNN`; a closed item leaves after the suite's `Ack` (`[R-QUEUE]`).

### Requests
- **ID:** `Q-006`
- **Date / origin:** 2026-12-20 · suite, finding `A-005` (operator tried it by hand on the POCO, APK 0.7.6.1 (20), `T-026`).
- **Request:** a guest creating an email account fails every time. Settings → "Entrar com email" → Criar conta with a new Gmail address and a valid password → notice "Não deu pra entrar com email: tente de novo.", no code step.
  - App log (`files/forca.log`, POCO): `22:32:22.941 auth requestEmailLink -> contract unexpected_failure (1947 ms)` → `event email create Failed Generic (contract unexpected_failure)`; same at `22:38:52.499` (1385 ms). `requestEmailLink` is `auth.updateUser { email }` on the anonymous user, so `dev` Auth answered `unexpected_failure` (HTTP 500) while sending the "Change Email Address" code.
  - Please read the `dev` Auth logs at those times (UTC-3) and fix the cause; the first hypothesis is the custom SMTP failing to send (Gmail app password / sender), and `prod` uses the same SMTP account. If the fix is Supabase config, forward it to the db (`B-NNN`). If the generic notice hides a known server reason, consider a clearer one.
- **Validate:** the same flow on `dev` reaches the code step and the code arrives in the inbox; then `T-018` (2)–(5) can run once the operator puts the QA inbox in the suite's `env.local.json`. Send a `T-NNN` if the app changes; a config-only fix just needs `done` here.
- **Status:** in progress (awaits `F-016`) — 2026-12-20, priority by the operator. Reproduced by REST on `dev`: a fresh guest's `PUT /auth/v1/user {email}` → `500 unexpected_failure` "Error sending email change email" (`error_id` `01a29649-…`): the Auth SMTP send fails, not app code. Sent to the db as `F-016` (dev + prod SMTP).
  - App side (operator, 2026-12-20): 0.7.7.1 maps `unexpected_failure` on create/resend/reset to `EmailError.SendFailed` → notice `error_email_unsent` "Não deu pra enviar o código agora: tente de novo mais tarde." (gates green, 393 `@Test`); `T-NNN` + APK after the commit. Closes when `F-016` fixes the SMTP.

## 8. Backlog item details (cold — full body of each ID in table §3)
> Open with `Grep "#### <ID> "`. When updating an item: the body changes here; the §3 table row only if the title/summary changes.

#### P0-01 Requirements record
All decided by the operator on 2026-12-11 (D-01 to D-10 by chat; D-11 onwards via question rounds, agent's recommendation accepted unless noted).

**Product and platform**
- D-01 Casual hangman game, **Android only**, published on the **Play Store**.
- D-02 Language **Kotlin**; UI **Jetpack Compose**, Material 3, light/dark (D-21 may refine the look); **min SDK 26** (Android 8.0).
- D-03 **No own backend** (cost): the app talks to **Supabase** directly.
- D-08 **Game runs in the database**: Postgres `security definer` RPCs pick the word, receive each letter, compute score and level; the client never receives the word before the game ends. Accepted: ranked play needs internet, ~100–300 ms per letter.
- D-09 QA from day one: E2E via **Appium** in `appium-jogo-forca`; this repo owns testability (`AGENTS.md` `[R-SELECTOR]`).
- D-10 Agent governance with **ACF**, DEV profile.
- D-11 Database modeled in Supabase from R1 (operator's words); schema via **Supabase CLI migrations** and words via **versioned seed** in the repo (`supabase/migrations`, `supabase/seed.sql`, in `bd-jogo-forca` since D-30); new words = new migration; same content in `dev` and `prod`.
- D-12 **No monetization** in R1–R4 and **no ads at launch** (operator 2026-12-14, R4-01); revisit after launch with real players. R6-03 Data safety stays ad-free.

**Game rules**
- D-07 **5 wrong guesses**; the hangman starts whole and loses one part per error; gone on the 5th.
- D-13 Keyboard **A–Z only**; a key reveals its accented variants (C → Ç; A → Á/Ã/Â/À; etc.); word shown with accents; hyphen and space pre-revealed.
- D-14 **Category always visible** for free (Animal, Fruit…).
- D-15 **Hints cost points**: up to 3 per word, ordered vaguest → clearest; each costs 5 points.
- D-16 **Score** = base by difficulty (easy 10 · medium 20 · hard 30) + 3 per error left (max +15) − 5 per hint; a solved word is worth at least 1. A lost game scores 0 (never negative). Word of the day: × 2. Values live in a config table (tunable without an app release).
- D-17 **5 levels** by accumulated points (thresholds 0 · 100 · 300 · 700 · 1500, config table); never go down. Difficulty mix easy/medium/hard: L1 80/20/0 · L2 50/40/10 · L3 30/50/20 · L4 10/50/40 · L5 0/40/60. No repeated word for a player until the pool is exhausted. From L4, hints are the vaguest set.
- D-18 **Abandoned game resumes**: one open game per player, kept server-side; reopening continues it. Daily attempt valid only until the day turns.

**Accounts, daily word and ranking**
- D-05 **Google login**.
- D-19 **Guest first**: anonymous Supabase session on first open; Google login links the account and keeps progress. Word of the day and rankings require login.
- D-04 / D-20 **Word of the day**: same word for everyone, medium difficulty, one attempt per day, turns at **00:00 America/Sao_Paulo**, double points counting toward level and overall ranking.
- D-22 **Rankings: daily + overall**. Daily = solved word of the day, fewer errors, earlier finish. Overall = accumulated points.
- D-23 **Nickname** chosen on entering the ranking: unique, 3–16 chars, basic profanity filter; the Google name is never shown.

**Offline and visuals**
- D-24 **Offline**: a "no connection" screen with retry for ranked play, plus an **offline practice mode** (local word pack, no score/ranking) — scheduled for R3.
- D-21 **Visual identity and screens are created as artifacts (mockups) before any code** (operator's instruction).

**Releases (D-25, reordered by D-33)** — each adds to the previous: R1 core · R2 accounts and rankings · R3 offline practice · R4 engagement · R5 improvements (D-39) · R6 Play Store launch (last; all earlier releases run on `dev` only).

**Process and architecture (adopted from `prime-visita-3`, 2026-12-11)**
- D-26 **Two modules like prime-visita-3**: `shared` (Kotlin Multiplatform, Android target only for now; models, Supabase, game logic, tests) + `androidApp` (Compose UI only).
- D-27 Operating rules of `prime-visita-3` adopted (`[R-ASK]`, `[R-SELECTOR]`, `[R-UISTD]`, `[R-REALAPI]`, `[R-CHECKLIST]`, `[R-README]` status, editing rules), but **docs, comments and commits stay in English** without AI attribution (operator's choice); UI text in pt-BR.
- D-28 **Git:** only `master`; commit only when the operator asks, with `git push origin master` in the same turn (`[R-PUSH]`); no branches or PRs.
- D-30 **Database in its own repository** `bd-jogo-forca` (operator, 2026-12-11): Supabase CLI migrations + pgTAP tests; queues `F-NNN` (app → db, db §5) and `B-NNN` (db → app, §6 here), like prime-visita-3's backend pair. Suite `appium-jogo-forca`: WebdriverIO + Cucumber; asks test data directly from the db with `S-NNN` (db §6). All three repos: English, `master` + push, ACF 2.1.0.
- D-31 **P-05 accepted** (operator, 2026-12-11, recorded in `bd-jogo-forca`): two Supabase projects, `dev` (development + Appium) and `prod`.
- D-29 **Appium queues like prime-visita-3:** `Q-NNN` (suite → app, §7 here), `T-NNN` (app → suite, its §6), APK published by script into the suite's `docs/apk/`, local skill `monitor-pedidos` (superseded in part by D-30: `B`/`F` queues now exist with the db repo).
- D-32 **Name and id** (operator, 2026-12-11, closes Q-03): app name **"Salve o Boneco"** (pt-BR, store and launcher), English name **"Save the Stickman"** (README/docs and an en-US store listing name; UI stays pt-BR); store title may add "– Jogo da Forca"; `applicationId` and Kotlin root package **`com.kal9941.forca`** (permanent once on Play).
- D-33 **No Play publication until the very last stage** (operator, 2026-12-13): everything runs on `dev`; `R1-08` (signed AAB, internal track) leaves R1; Play publication becomes R5, the last release, after R4 (operator: "the last of the last stage"). Keystore and Play Console account are created then (operator), not before.
- D-34 **Google account already in use** (operator, 2026-12-13): when a guest with progress signs in with a Google account that already has progress, the app warns "Essa conta já tem progresso. Entrar nela descarta o progresso deste convidado (N pts)" with Entrar/Cancelar; no merge of points (no farming through guests).
- D-35 **Daily ranking order** (operator, 2026-12-13, closes Q-02): solved the word of the day → fewer errors → fewer hints → earlier finish.
- D-36 **QA login for the suite** (operator, 2026-12-13, accepts P-06): `dev` flavor only, intent extras `qa_email` / `qa_password` replace the guest session with an email/password sign-in (ignored in `prod`); first deliverable of R2-01, with `T-NNN` + APK (unblocks `Q-001` scenarios).
- D-37 **Minimum app version** (operator, 2026-12-17): the first production build already ships a forced-update gate (`R6-06`), so a contract break that cannot stay compatible can block old installs; without it no installed version can be made to update.
- D-38 **Backward-compatible `prod` contract** (operator, 2026-12-17): from the first production upload on, RPC/table changes on `prod` are additive only (new optional params, new fields, new RPCs); rename/remove only after a transition in which every supported app version no longer uses it, or behind the D-37 gate. Users keep old versions installed. Sent to the db with the `R6-01` `F-NNN`.
- D-39 **R5 Improvements before the Play launch** (operator, 2026-12-17): nickname filter → daily reminder → email + password; the Play launch becomes R6 (D-33 holds: Play is last). Spec `docs/superpowers/specs/2026-12-17-r5-improvements-design.md`.
- D-40 **Nickname filter** (operator, 2026-12-17): stays db-only (no client copy); bigger pt-BR list (insults, slurs/prejudice), common English terms, digit/symbol variants and repeated letters normalized; existing nicknames not re-checked.
- D-41 **Daily reminder** (operator, 2026-12-17): fixed 9:00 local, WorkManager daily work (no exact alarm, no FCM), logged-in accounts only, skipped when today's daily is done; Settings row "Avisar da palavra do dia".
- D-42 **Email + password** (operator, 2026-12-17): linked to the existing guest (same user, progress kept, D-34 on sign-in), 6-digit email code (no deep link), tabs Criar conta · Entrar, "Esqueci a senha"; operator configures custom SMTP first.
- D-43 **Scoring help** (operator, 2026-12-18): "?" on Points opens its own screen "Como funciona a pontuação" with a worked example first, then short sections (word points, errors left, hints, word of the day, streak, lost game, levels, rankings and reset times in Brasília UTC−3, practice); numbers from the server config.
- D-44 **Nickname limit** (operator, 2026-12-18): first choice + one free change (counter starts now for everyone); further changes are a paid Play Store item; the app never shows the price (the Play Store does); the purchase ships with the Play launch (`R6-07`).
- D-45 **Rankings Diário · Semanal · Mensal** (operator, 2026-12-18): Diário = points of every ranked word today (×2 and streak included, shows "N pts"); Semanal unchanged; Mensal replaces Geral (month points, resets 00:00 of day 1); ties → who reached the score first; captions explain the reset in Brasília time (UTC−3); levels keep lifetime points.
- D-46 **Ranking turns** (operator, 2026-12-18): on the first Ranking visit after any turn (day, week, month) in which the player was ranked, an animation shows the final position, once per turn; "Meu histórico" on the "você" row opens a sheet with the tab's finished periods (30 days, 12 weeks, 12 months), best highlighted.
- D-47 **Play account** (operator, 2026-12-18): a new personal developer account; production access needs the closed test (12+ testers for 14 days, Play rule at this date) → R6-05 plans the closed test with friends and family; the agent writes the invitation.
- D-48 **Forced update** (operator, 2026-12-18): a minimum `versionCode` in the db, read at app start; below it a blocking "Atualize o app" screen with the Play link (R6-06). No Play In-App Updates.
- D-49 **Public pages** (operator, 2026-12-18): privacy policy and the account-deletion request page on GitHub Pages (a public repo with only those pages); public contact = the game's dedicated Gmail (store listing, policy, OAuth consent).
- D-50 **Account deletion** (operator, 2026-12-18): deletes everything at once (auth user, profile, nickname, games, ranking snapshots, history); the app returns as a new guest. In app (Settings) and by request on the web page (R6-03).
- D-51 **Distribution** (operator, 2026-12-18): Brazil only, store listing pt-BR only (the en-US listing of R6-04 is dropped). The paid nickname change ships in this release (D-44, R6-07).
- D-52 **Monthly level** (operator, 2026-12-18): the level is the band of the points earned in the current month (same sum as the Mensal ranking, same thresholds 0 · 100 · 300 · 700 · 1500); lifetime `total_points` is kept as a statistic; the monthly turn card says "Seu nível voltou para o 1"; first reset 2027-01-01 00:00 BRT. Replaces "você nunca desce de nível" (D-17 stays: the db computes it).
- D-53 **Portrait only** (operator, 2026-12-18): `MainActivity` `screenOrientation=portrait` (lint `LockedOrientationActivity`/`DiscouragedApi` accepted in the manifest). Android 16+ ignores it on large screens (sw ≥ 600dp), so tablets/unfolded foldables may still rotate; phones stay portrait. Keyboard last row centred (V under P, Z under T) in the same change.
- D-54 **Same layout on every phone** (operator, 2026-12-18): the whole UI scales like a picture fitted to the screen (`ui/theme/UiScale.kt`, base = the operator's Xiaomi 1220×2712 px at 520 dpi, smaller of width/height scale, clamped 80–130%); system font followed up to 130%. Audit on simulated screens: same proportions, no scroll on 20:9 and 16:9; a 720×1520 phone scrolls ~10 px (system bars are not scaled); a big font may scroll.
- D-55 **R6 starts in parallel with R5** (operator, 2026-12-20, Play Console account approved): R6 work (release signing, R8, minimum version, policy items) starts now beside R5-03, so the closed test's 14-day clock (D-47) runs while R5 finishes; D-39 still holds for the order of the production launch (R5 shipped before production).

#### P0-02 Visual mockups (artifacts)
- 2026-12-11: R1 canvas published and **approved by the operator** (same day) — https://claude.ai/artifact/TwoWbQTac9YH4pf8jhGjMk. Look "school notebook": paper #F6F3EA with ruled lines, ink #1B2A4A, primary #2F5BD3, points #A2480A, success #1E7B4C, error #B3261E; Fredoka (titles, letters) + Nunito (text); alphabetical 7-column keyboard, keys 50 dp; hangman drawn in pencil, erased parts stay as a dashed ghost. Screens: home, game, hint dialog, win (score breakdown), lose, level up, points and levels, no connection, game dark theme, 6 hangman states.
- 2026-12-13: **R2 mockups approved by the operator** — same canvas, page "R2 · contas e rankings", artboards 11–21 (guest and signed-in Home, login dialog, account in use D-34, daily card states, daily result, daily and overall ranking, nickname dialog, points and account, sign-out dialog).
- Screens: home (guest), game (keyboard, category, hints, hangman 5 states, win/lose), level-up, profile/points; R2: login, nickname, word of the day, rankings.
- Visual identity: palette, typography, hangman style; light and dark. Approved mockups fix the `[R-UISTD]` values and feed the `[R-SELECTOR]` tag names.

#### P0-03 Design spec + implementation plan
- Spec in `docs/superpowers/specs/`, then plan per release; approved before R1-01.
- 2026-12-11: R1 spec written (`2026-12-11-r1-app-design.md`): approach A thin client over game RPCs (operator approved the summary), no give-up in R1 (operator); `F-001` opened in the db with the RPC contract the app needs.
- 2026-12-11: spec approved; R1 split into 3 plans — plan 1 written (`docs/superpowers/plans/2026-12-11-r1-plan-1-bootstrap-home.md`: bootstrap, guest session, Home, Points, Offline); plan 2 game (after `F-001`), plan 3 results polish + Appium contract + AAB.
- 2026-12-13: R2 spec approved (`2026-12-13-r2-accounts-rankings-design.md`): approach A (native Google picker + link by ID token), daily game independent of the normal game, no rank without a nickname; 3 plans (QA login + accounts · nickname + rankings · word of the day); `F-004`..`F-007` opened in the db.

#### R5-03 Email + password
- D-42, spec part 3. Needs the operator's SMTP + `{{ .Token }}` templates on `dev` first. Email route with Criar conta · Entrar tabs, code step, "Esqueci a senha"; Settings shows "Conta com email". Mockups first.
- 2026-12-17: mockups 35–40 approved; built per plan 3 (0.7.0.1, versionCode 11). Final review fixed: a refused password after the code goes on with notice `notice_password_not_set` (recovery code already signed in), account switches run `NonCancellable`, `CodeInput` keeps the real text field (long-press paste), email account card is not a button. `T-018` open. **Done when:** `T-018` passes.

#### R5-04 Scoring help
- D-43, spec part B §1. App only: `points_button_help` → `ScoringHelpRoute`; example computed from `difficulty_points`/`game_rules`. Mockups first.

#### R5-05 Nickname limit
- D-44, spec part B §2. `F-NNN` to the db (changes left, `set_nickname` refusal, credit function for R6-07); app: free-change note, "Trocar apelido" without price → "Ver na loja" (notice until the store exists). Mockups first.

#### R5-06 Monthly ranking
- D-45/D-46, spec part B §3. `F-NNN` to the db (daily by points, monthly, period snapshots at 00:00 BRT, unseen turns, my history); app: tabs, captions, turn animation, "Meu histórico" sheet. Mockups first.

#### R5-07 Monthly level
- D-52. db `F-013`: `profiles.level` from the month's points from 2027-01-01, `month_points` in the profile select; lifetime `total_points` kept.
- App: Home and Points show the month's points for the level bar ("N pts este mês") and the lifetime total as a statistic; scoring help Níveis copy ("O nível recomeça todo dia 1º…"); the monthly turn card adds "Seu nível voltou para o 1. Bora subir de novo!". Copy shown to the operator before code.

#### R6-01 Production environment
- Last release (D-33); starts in parallel with R5 (D-55, 2026-12-20; Play Console account approved). Db side done: `prod` created (sa-east-1) with migrations, word seed, anonymous sign-ins and `enable_manual_linking` (`B-009`, 2026-12-17).
- The same `F-NNN` carries D-38 (additive-only `prod` contract) so the db records it as its own rule for `prod` migrations.
- Google OAuth client for the **Play app signing** certificate SHA-1 (not only the upload key); `forca.prod.*` values in git-ignored properties (operator); smoke run of the `prod` flavor on the phone.

#### R6-02 Release build and signing
- Operator: Play Console developer account (one-time fee, identity verification) and an upload keystore made with `keytool`, kept outside the repo with a backup. Play App Signing enrolled (Google holds the app signing key).
- App: `signingConfigs.release` from git-ignored properties (path, passwords, alias; never committed, `[R-IGNORE]`); release build type with R8 + keep rules for supabase-kt/serialization/Ktor, checked by a full game on the phone; `versionCode` bumped on every upload; `bundleProdRelease` AAB (was `R1-08`).

#### R6-03 Play policy compliance
- In-app account deletion (Settings) plus a public web URL for deletion requests (Play policy for apps with accounts; RPC in the db via `F-NNN`). D-50: deletes everything at once (auth user, profile, nickname, games, ranking snapshots, history); the app returns as a new guest.
- db `F-015` done 2026-12-20 (acked): `delete_my_account()` → `boolean` (`false` = already gone), `JF001`; everything cascades from `auth.users`; manual web/email procedure for `prod` in db `PROJECT_CONTEXT.md` §9. On `dev`; app must check the session after the delete.
- Privacy policy at a public URL; Data safety form (Supabase auth id, Google account email, game data; crash logs and diagnostics via Crashlytics, incl. non-fatal call failures since 0.7.7.2; no ads, D-12); content rating questionnaire; target API level at the Play minimum of the upload date.

#### R6-04 Store listing
- Title "Salve o Boneco – Jogo da Forca" (D-32), short and full description in pt-BR only (Brazil only, D-51; the en-US listing was dropped); 512 px icon, 1024×500 feature graphic, phone screenshots from the `dev` build with no real personal data.

#### R6-05 Release tracks
- Internal testing (operator + agent devices) → closed testing → production. A new personal developer account (D-47) must run a closed test with 12+ testers for 14 days before production access (Play rule on 2026-12-18; re-check in the Play Console when starting): friends and family, invitation written by the agent.
- Each upload: `T-NNN` + APK for the suite on the release candidate (`[R-APKUPDATE]`); `prod` crash/ANR review in Play Console before widening the rollout.

#### R6-06 Minimum app version
- D-37: the first production build already carries a forced-update gate; added later it would not reach the versions already installed.
- Mechanism (D-48): a minimum `versionCode` in the db, read at app start (needs an `F-NNN`, `[R-DBREQ]`); below it a blocking screen "Atualize o app" with the Play link. No Play In-App Updates.
- db `F-014` done 2026-12-20 (acked): `game_rules.min_version_code` (integer, default 1), read with the existing `select`; on `dev`, not on `prod` yet. Contract: `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8.
- Pairs with D-38: the gate is the exit when a `prod` contract change cannot stay backward compatible.

#### R6-07 Paid nickname change
- D-44. Play Billing one-time consumable (price R$ 4,99 set by the operator in Play Console; never shown by the app); Supabase Edge Function verifies the purchase with the Play Developer API and credits one change (db function from R5-05); tested on the internal track.
