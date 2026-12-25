# ROADMAP.md — Status, Release Plan, Backlog and Queues · app-save-the-stickman

> **Updated:** 2026-12-25 · **How to read:** hot up to `<!-- end-hot -->` — §1 status, §3 backlog table (title + 1 line), §4 open decisions, §5 history pointer. Cold: §2 release plan (`[x]`/`[ ]`), §7 `Q-NNN` queue, §8 body of each item and the decision record `P0-01` (open with `Grep "#### R1-01 "`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **Current release:** R6 Play Store launch — **3 of 10** (`R6-03`, `R6-06`, `R6-08` done), in parallel with the end of R5 (D-55). R5: `R5-01`, `R5-02`, `R5-04`, `R5-05` done; `R5-06`, `R5-07` built, partially validated; `R5-03` hidden (D-56). R4 engagement closed 2026-12-15 (R4-01, `T-013` passed). R3 offline practice closed 2026-12-15 (R3-01, `T-011`/`T-012` passed). R2 accounts and rankings closed 2026-12-14 (4 of 4, D-33). R1 core closed 2026-12-13 (7 of 7; R1-08 moved into R5). `T-001` (guest scenarios) **passed** on the suite 2026-12-13.
- **Resume here:** `R6-09` part 2 (words by language, `B-016`): the first 300 English and 300 Spanish words are on `dev`; plan 2 (`docs/superpowers/plans/2026-12-25-r6-languages-plan-2-words.md`) approved and built 2026-12-25 on branch `feat/r6-languages-words` (0.12.0.1), checked on the POCO the same day; left: commit approval, suite request. Part 1 is merged (`73cbcdd`, 0.11.0.1).
  - `R6-10` (guided first game): design and mockups 82–94 approved 2026-12-25; plan and code after `R6-09` part 2.
  - `R6-01`: Google sign-in on `prod` works on the Play-installed app, consent screen in production; left: sign-in on Android 16 or lower. `R6-04`: images ready, pt-BR.
  - Flow exception in force: build, install on the operator's phone and verify there; `[R-SUITEHANDOFF]` still applies.
- **Last upload:** AAB 0.11.0.1 (32), built and signed 2026-12-24, copy in `docs/apk/` (git-ignored), uploaded by the operator to Play testing the same day; not yet checked on a phone from the store; it carries `R6-08` too, so 31 is no longer needed. The languages stay off in `prod`. The privacy policy covers nickname reports since 2026-12-23.
- **11 screens · 495 `@Test`** — same source as `PROJECT_CONTEXT.md` §1. Active `[SKIP]`: none. <!-- R-COUNT -->
- **Queues** (open or unacknowledged only; closed requests in `LOGS.md` §1):
  - `B-NNN` (§6): `B-016` in progress (language in the contract, R6-09 part 2) · `B-018` in triage (welcome bonus, R6-10) · `Q-NNN` (§7): none
  - `F-NNN` (db §5): `F-018` in progress 2026-12-24 (three languages, R6-09; contract on `dev` and `prod`, first 300 words per language on `dev`)
  - `T-NNN` (suite §6): none
- **Repository:** branch `main`, remote `origin` (GitHub); `[R-PUSH]` on approval only (`[R-COMMITOK]`).

---

## 3. Prioritized backlog
> One row per item. ID prefix = release (`P0` pre-code · `R1` core · `R2` accounts and rankings · `R3` offline practice · `R4` engagement · `R5` improvements · `R6` Play Store launch, last). Body in §8 (cold). A delivered item leaves this table, is `[x]` in §2 and becomes ≤ 3 lines in `LOGS.md` §2. Never write investigation notes here.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P0-01 | Requirements record | All product and process decisions D-xx | §8 |
| R5-03 | Email + password | Built, **hidden since 0.7.7.3** (D-56: Auth SMTP gone); returns with an own-domain sender | §8 |
| R5-06 | Monthly ranking | Diário by points · Semanal · Mensal, turn animation, personal history (D-45, D-46); built 0.7.3.1 on db `F-012`; `T-021` passed partially, daily and weekly turn card passed in `T-034`; left: monthly card, from 2027-01-01 | §8 |
| R5-07 | Monthly level | Level from the month's points, reset on day 1 00:00 BRT (D-52); built 0.7.4.1 on db `F-013`/`B-012`; `T-023` passed partially, left: (2)–(3), from 2027-01-01 | §8 |
| R6-01 | Production environment | `prod` Supabase (db), Google OAuth for the release key, `prod` flavor values | §8 |
| R6-02 | Release build and signing | 0.11.0.1 (32) uploaded to Play testing 2026-12-24, 0.9.2.1 (30) last one checked from Play; left: key backup | §8 |
| R6-04 | Store listing | Name (D-32), icon, feature graphic, screenshots, in the three languages (D-64/D-66) | §8 |
| R6-05 | Release tracks | Internal → closed testing (12+ testers, 14 days, D-47) → production | §8 |
| R6-07 | Paid nickname change | Play Billing consumable + server verification credits one change (D-44) | §8 |
| R6-09 | Portuguese, English, Spanish | Language option, words per language, worldwide launch (D-61..D-66); design and mockups 72–81 approved 2026-12-24, plan 1 (texts, switch) built in 0.11.0.1, off in `prod`; plan 2 (words) built in 0.12.0.1, not merged, first batch on `dev` (db `F-018`); production waits for it | §8 |
| R6-10 | Guided first game | First game teaches how to play, 20-point welcome bonus, then sign-in, ranking and history (D-67..D-71); design and mockups 82–94 approved 2026-12-25; db `F-020`; after `R6-09` part 2 | §8 |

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
- [x] Design spec + implementation plan (`P0-03`) — closed 2026-12-21; see `LOGS.md` §2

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
- [ ] Email + password (`R5-03`, D-42) — hidden 2026-12-20 (D-56), not counted for closing R5; spec `docs/superpowers/specs/2026-12-17-r5-improvements-design.md`
- [ ] Scoring help (`R5-04`, D-43) · Nickname limit (`R5-05`, D-44) · Monthly ranking (`R5-06`, D-45/D-46) — spec `docs/superpowers/specs/2026-12-18-r5b-points-nickname-ranking-design.md`; mockups 41–48 approved 2026-12-18; R5-04 done (0.7.1.1, `T-019` passed) · R5-05 done (0.7.2.1, `T-020` passed)

### R6 — Play Store launch (last release, D-33)
- [x] Play policy compliance (`R6-03`, D-50/D-59) — 2026-12-23: content rating "Livre" (Brazil) and Data safety approved (operator); see `LOGS.md` §2
- [x] Minimum app version (`R6-06`, D-37/D-48/D-57) — 2026-12-21: 0.8.0.1 (`e4a67d0`), suite `T-030` passed
- [x] Report and hide nicknames (`R6-08`, D-60) — 2026-12-23: 0.10.0.1 (`0c9eb61`), suite `T-039` passed; see `LOGS.md` §2
- [ ] Production environment (`R6-01`) · Release build and signing (`R6-02`) · Store listing (`R6-04`) · Release tracks: internal → closed → production (`R6-05`) · Paid nickname change (`R6-07`, D-44/D-51) · Three languages (`R6-09`, D-61..D-66) · Guided first game (`R6-10`, D-67..D-71)

## 6. Queue of requests from the database (`db-save-the-stickman`) — prefix `B-NNN`
> Open entry for the db's session (`AGENTS.md` `[R-REQRECEIVED]`): new/changed contracts the app must adopt. Format in `AGENTS.md` §10. The db opens items `open`; this session triages and closes them; a closed item leaves after the db's `Ack` (`AGENTS.md` `[R-QUEUE]`).

### Requests

#### B-016 Language in the contract: ready on dev
- **ID:** `B-016`
- **Date / origin:** 2026-12-24 · db `F-018` delivery 1 (app `R6-09`, D-61..D-66) · migration `20261224182724_f018_languages.sql` on `dev`, not on `prod`.
- **Type:** contract, additive. `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 rows `start_or_resume_game`, `start_daily`, `daily_status`, `GameState`.
- **Request:**
  - Send `p_language` (`pt` / `en` / `es`) on the three RPCs; without it, Portuguese. `GameState` returns `language`, the language of that game's word: use it for an open game or today's attempt, which keep their own language.
  - Map `JF026` (unknown language).
  - Until the English and Spanish words arrive (delivery 2), those languages answer `JF008` on a start and `unavailable` in `daily_status`.
- **Comment (db, 2026-12-24):** the first 300 English and 300 Spanish words are on `dev`: both languages now start games and have a word of the day there. Not on `prod`. The QA account still has only Portuguese words (`JF008` in the others).
- **Status:** in progress (2026-12-25) — built in 0.12.0.1, not merged. Checked against `dev` as a guest: `en` and `es` start in their language, an open game keeps its own after a switch, `fr` → `JF026`. Checked on the POCO (Android 17): games won in English and lost in Spanish, an open game and the word of the day kept after a switch, `JF008` with the QA account → notice and Home, no practice button in Spanish. Not validated: `prod` build, Android 12 or older, large font, the 9:00 reminder

#### B-018 Welcome bonus: ready on dev
- **ID:** `B-018`
- **Date / origin:** 2026-12-25 · db `F-020` (app `R6-10`, D-69) · migration `20261225191017_f020_welcome_bonus.sql` on `dev`, not on `prod`.
- **Type:** contract, additive. `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 rows `claim_welcome_bonus`, `get_ranking`, `qa_reset_player`.
- **Request:**
  - Call `claim_welcome_bonus()` (no parameters, guests included) when the guide's word is solved → `{granted, amount, totalPoints, level, monthPoints}`. Safe to send again after a lost answer: `granted` is then false, without an error. So false with a pending claim may mean the first call worked.
  - Amount to show before the claim: `game_rules.welcome_bonus_points`. Already received: own `profiles.welcome_bonus` (points, null = not received).
  - Error: `JF001` only. The rankings, turn cards and history already count it, no change there.
- **Status:** in triage (2026-12-25) — plan: adopted with the guided first game (`R6-10`), whose code comes after `R6-09` part 2

## 7. Queue of requests from the Appium suite (`appium-save-the-stickman`) — prefix `Q-NNN`
> Open entry for the suite's session (`AGENTS.md` `[R-APPIUMREQ]`). Format in `AGENTS.md` §10. The suite opens items with status `open`; this session triages and closes them, citing the `T-NNN`; a closed item leaves after the suite's `Ack` (`[R-QUEUE]`).

### Requests
None open.

## 8. Backlog item details (cold — full body of each ID in table §3)
> Open with `Grep "#### <ID> "`. When updating an item: the body changes here; the §3 table row only if the title/summary changes.

#### P0-01 Requirements record
All decided by the operator on 2026-12-11 (D-01 to D-10 by chat; D-11 onwards via question rounds, agent's recommendation accepted unless noted).

**Product and platform**
- D-01 Casual hangman game, **Android only**, published on the **Play Store**.
- D-02 Language **Kotlin**; UI **Jetpack Compose**, Material 3, light/dark (D-21 may refine the look); **min SDK 26** (Android 8.0).
- D-03 **No own backend** (cost): the app talks to **Supabase** directly.
- D-08 **Game runs in the database**: Postgres `security definer` RPCs pick the word, receive each letter, compute score and level; the client never receives the word before the game ends. Accepted: ranked play needs internet, ~100–300 ms per letter.
- D-09 QA from day one: E2E via **Appium** in `appium-save-the-stickman`; this repo owns testability (`AGENTS.md` `[R-SELECTOR]`).
- D-10 Agent governance with **ACF**, DEV profile.
- D-11 Database modeled in Supabase from R1 (operator's words); schema via **Supabase CLI migrations** and words via **versioned seed** in the repo (`supabase/migrations`, `supabase/seed.sql`, in `db-save-the-stickman` since D-30); new words = new migration; same content in `dev` and `prod`.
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
- D-28 **Git** (revised by the operator, 2026-12-22): `main` changes only through a PR, squash merge when CI is green; commit only when the operator asks (`AGENTS.md` §6.3).
- D-30 **Database in its own repository** `db-save-the-stickman` (operator, 2026-12-11): Supabase CLI migrations + pgTAP tests; queues `F-NNN` (app → db, db §5) and `B-NNN` (db → app, §6 here), like prime-visita-3's backend pair. Suite `appium-save-the-stickman`: WebdriverIO + Cucumber; asks test data directly from the db with `S-NNN` (db §6). All three repos: English, `main` + push, ACF 2.1.0.
- D-31 **P-05 accepted** (operator, 2026-12-11, recorded in `db-save-the-stickman`): two Supabase projects, `dev` (development + Appium) and `prod`.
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
- D-67 **Guided first game** (operator, 2026-12-25): on "Jogar", only for who never played, skippable; replay in Settings › "Como jogar".
- D-68 **Guide script** (operator, 2026-12-25): 7 steps on a fixed word (MAÇÃ in Portuguese), with a deliberate mistake and a free hint.
- D-69 **Welcome bonus** (operator, 2026-12-25): 20 points once per player, guests included, counted in total, level and rankings.
- D-70 **After the guide** (operator, 2026-12-25): bonus, optional Google sign-in, nickname, ranking, example history; who declines the sign-in sees an example ranking.
- D-71 **Guide approach** (operator, 2026-12-25): a layer over the real game screen on the practice engine; code after `R6-09` part 2.
- D-61 **One language option** (operator, 2026-12-24): Português, English, Español in Settings; texts, words, hints and categories change together; other phone languages → English.
- D-62 **One world ranking** (operator, 2026-12-24): points, level and rankings add up in any language.
- D-63 **`Ñ`** (operator, 2026-12-24): keyboard A–Z everywhere, `N` reveals `Ñ` (D-13); ambiguous words (AÑO / ANO) left out.
- D-64 **Worldwide launch, Europe included** (operator, 2026-12-24; replaces D-51's Brazil only): production waits for the three languages; the closed test goes on in Portuguese.
- D-65 **Words** (operator, 2026-12-24): 900 online + 150 practice in English and in Spanish before the launch, written natively, never translated; no regional terms in words or hints, same rule as in Portuguese: the db request must say so.
- D-66 **Names and variants** (operator, 2026-12-24): "Save the Stickman", "Salva al Monigote" (availability not checked); US English, neutral Latin American Spanish.
- D-60 **Report and hide nicknames** (operator, 2026-12-23; mockups 65–71 approved): free nickname kept, "⋮" on ranking rows to report or hide; 3 different reporters hide it for everyone until the operator decides; refused = erased and blocked, a new one is free, points kept; Terms of use shown before saving a nickname.
- D-59 **Privacy policy link** (operator, 2026-12-22; mockup option A approved, artboards 61–63): fixed link above the version in Settings, guest and account, opens the public page in the browser.
- D-58 **Account deletion, UI** (operator, 2026-12-21; mockups 51–54 approved): red link last in Settings › Conta, one dialog, no typed confirmation; guests can delete their data too ("Apagar meus dados").
- D-57 **Forced update, behavior** (operator, 2026-12-21; mockups 49/50 approved): checked on start and on every return from the background; when the minimum cannot be read (offline, server error) the app opens normally.
- D-48 **Forced update** (operator, 2026-12-18): a minimum `versionCode` in the db, read at app start; below it a blocking "Atualize o app" screen with the Play link (R6-06). No Play In-App Updates.
- D-49 **Public pages** (operator, 2026-12-18): privacy policy and the account-deletion request page on GitHub Pages (a public repo with only those pages); public contact = the game's dedicated Gmail (store listing, policy, OAuth consent).
- D-50 **Account deletion** (operator, 2026-12-18): deletes everything at once (auth user, profile, nickname, games, ranking snapshots, history); the app returns as a new guest. In app (Settings) and by request on the web page (R6-03).
- D-51 **Distribution** (operator, 2026-12-18; countries and listing languages replaced by D-64/D-66): Brazil only, store listing pt-BR only (the en-US listing of R6-04 is dropped). The paid nickname change ships in this release (D-44, R6-07).
- D-52 **Monthly level** (operator, 2026-12-18): the level is the band of the points earned in the current month (same sum as the Mensal ranking, same thresholds 0 · 100 · 300 · 700 · 1500); lifetime `total_points` is kept as a statistic; the monthly turn card says "Seu nível voltou para o 1"; first reset 2027-01-01 00:00 BRT. Replaces "você nunca desce de nível" (D-17 stays: the db computes it).
- D-53 **Portrait only** (operator, 2026-12-18): `MainActivity` `screenOrientation=portrait` (lint `LockedOrientationActivity`/`DiscouragedApi` accepted in the manifest). Android 16+ ignores it on large screens (sw ≥ 600dp), so tablets/unfolded foldables may still rotate; phones stay portrait. Keyboard last row centred (V under P, Z under T) in the same change.
- D-54 **Same layout on every phone** (operator, 2026-12-18): the whole UI scales like a picture fitted to the screen (`ui/theme/UiScale.kt`, base = the operator's Xiaomi 1220×2712 px at 520 dpi, smaller of width/height scale, clamped 80–130%); system font followed up to 130%. Audit on simulated screens: same proportions, no scroll on 20:9 and 16:9; a 720×1520 phone scrolls ~10 px (system bars are not scaled); a big font may scroll.
- D-55 **R6 starts in parallel with R5** (operator, 2026-12-20, Play Console account approved): R6 work (release signing, R8, minimum version, policy items) starts now beside R5-03, so the closed test's 14-day clock (D-47) runs while R5 finishes; D-39 still holds for the order of the production launch (R5 shipped before production).
- D-56 **Email login hidden** (operator, 2026-12-20, db `B-014`): Google cancelled the Gmail account used as Auth SMTP, and a reliable sender needs an own domain. Linking is Google only; email + password (`R5-03`) is hidden, not removed (`BuildConfig.EMAIL_LOGIN_ENABLED` = false, 0.7.7.3). `dev` keeps the Email provider on with sign-ups off for the suite's QA login (D-36); `prod` turns it off.

#### P0-02 Visual mockups (artifacts)
- 2026-12-11: R1 canvas published and **approved by the operator** (same day) — https://claude.ai/artifact/TwoWbQTac9YH4pf8jhGjMk. Look "school notebook": paper #F6F3EA with ruled lines, ink #1B2A4A, primary #2F5BD3, points #A2480A, success #1E7B4C, error #B3261E; Fredoka (titles, letters) + Nunito (text); alphabetical 7-column keyboard, keys 50 dp; hangman drawn in pencil, erased parts stay as a dashed ghost. Screens: home, game, hint dialog, win (score breakdown), lose, level up, points and levels, no connection, game dark theme, 6 hangman states.
- 2026-12-13: **R2 mockups approved by the operator** — same canvas, page "R2 · contas e rankings", artboards 11–21 (guest and signed-in Home, login dialog, account in use D-34, daily card states, daily result, daily and overall ranking, nickname dialog, points and account, sign-out dialog).
- Screens: home (guest), game (keyboard, category, hints, hangman 5 states, win/lose), level-up, profile/points; R2: login, nickname, word of the day, rankings.
- Visual identity: palette, typography, hangman style; light and dark. Approved mockups fix the `[R-UISTD]` values and feed the `[R-SELECTOR]` tag names.

#### R5-03 Email + password
- **D-56 (2026-12-20):** hidden behind `BuildConfig.EMAIL_LOGIN_ENABLED` = false (0.7.7.3): Settings and the login dialog show Google only; `EmailScreen`, `EmailAccount` and their tests stay. To bring it back: an own-domain SMTP sender on `dev`/`prod`, the flag on, `T-018` re-run.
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
- 2026-12-21: `prod` smoke green as a guest (`prodDebug` 0.9.0.1 on the POCO; `B-009` in `LOGS.md`). **Left:** Google sign-in on `prod`: Android OAuth client for `com.kal9941.forca` with the Play app signing SHA-1.
- 2026-12-22: the OAuth clients live in a Google Cloud project **different** from the Firebase one (`salve-o-boneco`): a SHA-1 added in Firebase (or by its MCP) does nothing for the sign-in. The client is created by hand in the Google Cloud console; the SHA-1 can be read from the Play-installed APK (`adb pull` + `apksigner verify --print-certs`).
- 2026-12-22: the Play-installed APK (POCO, Android 17) carries 3 app signing certificates: classical (v3.0, up to Android 16) and the hybrid pair of v3.2 (new classical + post-quantum, Android 17+). Each SHA-1 needs its own Android OAuth client for `com.kal9941.forca`. Read them with `apksigner verify --print-certs`; the "Source Stamp" one is not used.
- 2026-12-22: OAuth clients created by the operator; on the Play-installed 0.9.1.2 (POCO, Android 17) `linkGoogle` -> 200, "Conta conectada.", `prod` Home loads. Then the Google account was deleted in the app (`delete done`, new guest), the new guest won a word and linked the same account: 9 pts kept.
- 2026-12-22: discard dialog (D-34) on the same app: shown for an account with progress (`NeedsConfirm`), "Cancelar" keeps the guest and the points (operator); "Entrar e descartar" goes back to the account (`confirm_switch Switched`). **Left:** sign-in on Android 16 or lower (other certificate); the POCO and the A25 are both on Android 17 (API 37, read 2026-12-22), so it needs another phone, e.g. a tester's.
- 2026-12-22: OAuth consent screen "In production" (operator); sign-in with an account outside the test list not checked yet. Brand verification (name on the Google sheet, optional) refused for site ownership: the operator verified `https://kal9941.github.io/salve-o-boneco/` in Search Console (`google09341a2fb8972bae.html` in the site repository, must stay there); ask again from 2026-12-23.

#### R6-02 Release build and signing
- Operator: Play Console developer account (one-time fee, identity verification) and an upload keystore made with `keytool`, kept outside the repo with a backup. Play App Signing enrolled (Google holds the app signing key).
- App: `signingConfigs.release` from git-ignored properties (path, passwords, alias; never committed, `[R-IGNORE]`); release build type with R8 + keep rules for supabase-kt/serialization/Ktor, checked by a full game on the phone; `versionCode` bumped on every upload; `bundleProdRelease` AAB (was `R1-08`).
- 2026-12-21: app side built in 0.9.1.2 (code 27): R8 + resource shrinking (`androidApp/proguard-rules.pro`: only class names kept, libraries bring their rules), `signingConfigs.release` from `forca.release.*` (unsigned without it). `devRelease` signed with the debug key on the POCO: full game with hint, Points, scoring help, Ranking, Settings, 9:00 reminder, no crash; 23.6 MB → 4.1 MB. `bundleProdRelease` signed with a throwaway key (deleted). Not checked on the reduced build: Google sign-in, offline practice, account deletion.
- 2026-12-21: suite `T-033` passed (1.1, 2.1, 8.1 once each on the A25, `devDebug` APK, not the reduced build). `T-035` passed on the reduced build (`devRelease`): 7.3–7.7, 8.7–8.10 and the smoke, 12/12 once each; 5.x not run on it; Google sign-in on it passed in `T-036` on the POCO (4.9, 4.11, 8.3 once each, session kept after a restart).
- 2026-12-22: upload key created by the operator (outside the repo, `forca.release.*` filled); first signed AAB built: 0.9.1.2 (code 27), 9 MB, signature verified, mapping sent to Crashlytics. Copy in `docs/apk/` (git-ignored).
- 2026-12-22: the Play Console accepted the AAB with two non-blocking warnings: no testers yet, and no native debug symbols (native code should come from libraries, not checked; including the symbols in a later build is optional).
- 2026-12-22: the AAB uploaded to Internal testing is 0.9.1.3 (code 28, confirmed by the operator); only the build number changed from 27.
- 2026-12-22: signed AAB 0.9.1.4 (code 29, with the policy link) built from `44a36df` code, same upload certificate as 28; copy in `docs/apk/` (git-ignored). Uploaded by the operator the same day; the POCO updated from 27 through the Play Store and kept the session and the 9 pts.
- 2026-12-22: signed AAB 0.9.2.1 (code 30) built from `1900633`, uploaded by the operator and installed from Play on the POCO: status bar icons follow the app in light and dark, session and 9 pts kept. Candidate for the closed test.
- **Left:** backup of the key (operator); publish to Internal testing and add testers (`docs/R6_OPERATOR_SETUP.md` B1); install from the Play Store (the `prod` release was not run on a phone yet).

#### R6-04 Store listing
- App created in the Play Console by the operator 2026-12-21 with the title "Salve o Boneco" (without "– Jogo da Forca", optional in D-32; editable in the listing). Short and full description in pt-BR only (Brazil only, D-51; the en-US listing was dropped); 512 px icon, 1024×500 feature graphic, phone screenshots from the `dev` build with no real personal data.
- 2026-12-22: images ready in `docs/store/` (icon 512×512, feature graphic 1024×500, 4 phone screenshots 1080×1920; RGB PNG, no alpha), drawn on the design canvas page "R6 · loja" (artboards 55–60). Screenshots 1–3 are real screens of 0.9.1.2 (`dev`, guest); 4 (ranking) is redrawn from the app's measures with invented nicknames, because the real list shows players. Still open: upload in the Play Console (operator).

#### R6-05 Release tracks
- Internal testing (operator + agent devices) → closed testing → production. A new personal developer account (D-47) must run a closed test with 12+ testers for 14 days before production access (Play rule on 2026-12-18; re-check in the Play Console when starting): friends and family, invitation written by the agent.
- Each upload: `T-NNN` + APK for the suite on the release candidate (`[R-APKUPDATE]`); `prod` crash/ANR review in Play Console before widening the rollout.

#### R6-06 Minimum app version
- D-37: the first production build already carries a forced-update gate; added later it would not reach the versions already installed.
- Mechanism (D-48): a minimum `versionCode` in the db, read at app start (needs an `F-NNN`, `[R-DBREQ]`); below it a blocking screen "Atualize o app" with the Play link. No Play In-App Updates.
- 2026-12-21: built in 0.8.0.1 (code 24): `VersionGate` (`shared/config`), `UpdateRequiredScreen`, `dev` extra `qa_min_version`; 410 tests, lint green. Checked on the POCO (light theme): real value read, blocked cold and warm, back from the store still blocked, minimum = installed opens, button opens the Play Store. Not checked on a device: dark theme, offline. **Done** 2026-12-21: `T-030` passed (offline start and dark theme included).
- db `F-014` done 2026-12-20 (acked): `game_rules.min_version_code` (integer, default 1); on `dev` and, since 2026-12-21, `prod`. Contract: `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8.
- Pairs with D-38: the gate is the exit when a `prod` contract change cannot stay backward compatible.

#### R6-07 Paid nickname change
- Policy work it brings (from R6-03): purchase paragraph in the privacy policy, Data safety "Histórico de compras", content rating questionnaire again with digital purchases = yes (`docs/store/PLAY_CONSOLE_ANSWERS.md` §6).
- D-44. Play Billing one-time consumable (price R$ 4,99 set by the operator in Play Console; never shown by the app); Supabase Edge Function verifies the purchase with the Play Developer API and credits one change (db function from R5-05); tested on the internal track.

#### R6-09 Portuguese, English and Spanish
- Design `docs/superpowers/specs/2026-12-24-r6-languages-design.md` (stages, risks), approved by the operator 2026-12-24; db request `F-018` opened the same day (language in the contract, words without regional terms). Mockups 72–81 approved 2026-12-24 (canvas page "R6 · idiomas"): reset times in the player's local time.
- Plan 1 (texts, formats, switch; needs nothing from the db): `docs/superpowers/plans/2026-12-24-r6-languages-plan-1-ui.md`. Plan 2 (words by language) after `F-018`. Open: who reads the word samples; GDPR confirmed by a professional; names checked in the store.
- 2026-12-24: part 1 merged (`73cbcdd`, PR #16, 0.11.0.1); validated by the suite on 2026-12-24 (`T-040`; gaps in `LOGS.md`). Off in `prod` through `LANGUAGES_ENABLED`: to turn it on, change the flag, restore the names in `src/prod/res/values{,-es}/app_name.xml` and delete `src/prod/res/xml/locales_config.xml` (`LanguageHoldTest` fails until all three agree).
- Not validated in part 1: phone with no Portuguese in its language list, Android 12 or older, `prod` build on a phone.
- 2026-12-25: part 2 built (0.12.0.1): `p_language` on the three calls, `GameState.language`, practice pack and played list per language, no practice button without a pack, note in the language sheet. When `F-018` delivers the practice packs: add `assets/practice/words-en.json` and `words-es.json`, run `scripts/check-practice-pack.sh`, and make a practice game carry its language (`PracticeGame.toState()` always says `pt` in the log).
- 2026-12-25 phone check: the QA account was left with today's word of the day in progress, in English (the suite's reset clears it).
- `F-018` still owes 2 batches of 300 words and 150 practice words per language; the QA account has only Portuguese words, so it answers `JF008` in the other two.

#### R6-10 Guided first game
- Design `docs/superpowers/specs/2026-12-25-r6-guided-first-game-design.md` and mockups 82–94 (canvas page "R6 · partida guiada"), both of 2026-12-25: approved with two changes (animated arrow, same look as the real game). Mockups 83–88 redrawn and approved the same day. Idea from a friend of the operator.
- Db request `F-020` (welcome bonus) done on `dev` 2026-12-25; the app adopts it through `B-018`. Next: `R6-09` part 2 → plan → code.
