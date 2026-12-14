# ROADMAP.md — Status, Release Plan, Backlog and Queues · app-jogo-forca

> **Updated:** 2026-12-14 · **How to read:** hot up to `<!-- end-hot -->` — §1 status, §3 backlog table (title + 1 line), §4 open decisions, §5 history pointer. Cold: §2 release plan (`[x]`/`[ ]`), §7 `Q-NNN` queue, §8 body of each item and the decision record `P0-01` (open with `Grep "#### R1-01 "`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **Current release:** R2 accounts and rankings — **closed 2026-12-14, 4 of 4 items** (R2-01..R2-04, plans 1–3, all on `dev`, D-33). R1 core closed 2026-12-13 (7 of 7; R1-08 moved into R5). `T-001` (guest scenarios) **passed** on the suite 2026-12-13.
- **Resume here:** R2 closed with plan 3 (word of the day), app version **0.3.0.1** (`[R-VERSION]`, `CHANGELOG.md`), committed `509a5fd` (2026-12-14). Next: R3 — first `R2-05` word-of-the-day polish, then R3-01 offline practice, after the operator asks. Suite: `T-007`/`T-008`/`T-009` passed 2026-12-14, nothing waiting. Flow exception in force (operator 2026-12-14): build, install on the operator's phone and verify there. Play publication only in R5.
- **8 screens · 207 `@Test`** — same source as `PROJECT_CONTEXT.md` §1. Active `[SKIP]`: none.
- **Queues** (open or unacknowledged only; closed requests in `LOGS.md` §1): `B-NNN` (§6) none · `Q-NNN` (§7) none · `F-NNN` (db §5) none · `T-NNN` (suite §6): `T-004` blocked on items 3–4 (Google link and D-34 stay manual: need a Google test user and a deterministic way to give a guest points) · `T-009` in triage (word of the day, APK `T-009_20261214-1436.apk`).
- **Repository:** branch `master`, last commit `509a5fd`, remote `origin` (GitHub); `[R-PUSH]` on approval only (`[R-COMMITOK]`).

---

## 3. Prioritized backlog
> One row per item. ID prefix = release (`P0` pre-code · `R1` core · `R2` accounts and rankings · `R3` offline practice · `R4` engagement · `R5` Play Store launch, last). Body in §8 (cold). A delivered item leaves this table, is `[x]` in §2 and becomes ≤ 3 lines in `LOGS.md` §2. Never write investigation notes here.

| ID | Item | Summary | Detail |
|---|---|---|---|
| P0-01 | Requirements record | All product and process decisions D-xx | §8 |
| P0-03 | Design spec + implementation plan | Written spec from P0-01/P0-02, then plan per release | §8 |
| R2-05 | Word-of-the-day polish | 11 minors from the plan 3 final review (none breaks a flow) | §8 |
| R3-01 | Offline practice mode | Local word pack, no score, no ranking | §8 |
| R4-01 | Engagement | Streak, weekly ranking; ads decision revisited | §8 |
| R5-01 | Production environment | `prod` Supabase (db), Google OAuth for the release key, `prod` flavor values | §8 |
| R5-02 | Release build and signing | Upload keystore, Play App Signing, R8, versioning, signed AAB | §8 |
| R5-03 | Play policy compliance | Account deletion (app + web), privacy policy, Data safety, content rating, target API | §8 |
| R5-04 | Store listing | Name (D-32), icon, feature graphic, screenshots, pt-BR + en-US text | §8 |
| R5-05 | Release tracks | Internal → closed testing (Play's tester rule) → production | §8 |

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
- Play internal testing (was `R1-08`) moved into R5, the last release (D-33, 2026-12-13)

### R2 — Accounts and rankings (dev only, D-33)
- [x] Google login (`R2-01`) — 2026-12-14: plan 1 delivered (QA login, Google link/switch, D-34, sign-out) + Settings screen; see `LOGS.md` §2
- [x] Nickname (`R2-02`) · Rankings (`R2-04`) — 2026-12-14: plan 2 delivered (nickname dialog in Settings/Home/Ranking, Ranking Diário/Geral, guest login dialog; `B-006` `set_nickname`/`get_ranking` adopted); see `LOGS.md` §2
- [x] Word of the day (`R2-03`) — 2026-12-14: plan 3 delivered (Home card, daily game with the ×2 badge, daily Result with position, `JF011` day turn; `B-006` done), version 0.3.0.1, checked on the operator's phone; see `LOGS.md` §2

### R3 — Offline practice
- [ ] Word-of-the-day polish (`R2-05`, carried from the R2 plan 3 review; first R3 block, operator 2026-12-14)
- [ ] Offline practice mode (`R3-01`)

### R4 — Engagement
- [ ] Streak, weekly ranking, ads decision (`R4-01`)

### R5 — Play Store launch (last release, D-33)
- [ ] Production environment (`R5-01`) · Release build and signing (`R5-02`) · Play policy compliance (`R5-03`) · Store listing (`R5-04`) · Release tracks: internal → closed → production (`R5-05`)

## 6. Queue of requests from the database (`bd-jogo-forca`) — prefix `B-NNN`
> Open entry for the db's session (`AGENTS.md` `[R-REQRECEIVED]`): new/changed contracts the app must adopt. Format in `AGENTS.md` §10. The db opens items `open`; this session triages and closes them; a closed item leaves after the db's `Ack` (`AGENTS.md` `[R-QUEUE]`).

### Requests
- (none open — closed requests: `LOGS.md` §1)

## 7. Queue of requests from the Appium suite (`appium-jogo-forca`) — prefix `Q-NNN`
> Open entry for the suite's session (`AGENTS.md` `[R-APPIUMREQ]`). Format in `AGENTS.md` §10. The suite opens items with status `open`; this session triages and closes them, citing the `T-NNN`; a closed item leaves after the suite's `Ack` (`[R-QUEUE]`).

### Requests
- (none open — closed requests: `LOGS.md` §1)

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
- D-12 **No monetization** in R1–R3; revisit in R4.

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

**Releases (D-25, reordered by D-33)** — each adds to the previous: R1 core · R2 accounts and rankings · R3 offline practice · R4 engagement · R5 Play Store launch (last; all earlier releases run on `dev` only).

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

#### R2-05 Word-of-the-day polish
- Origin: final review of R2 plan 3 (`509a5fd`, 2026-12-14); operator asked to keep them as pending. App only, no db change.
- (1) A finished daily game flashes its board on Game before Result: on start, emit `Finished` without showing the game (`GameController.start`).
- (2) Two `daily_status` calls on each Home return (`onShown` full load + `ON_RESUME` `refreshDaily`); also an older read may overwrite a newer one.
- (3) `HomeLoader.refreshDaily` only checks `!isGuest`: guard by account (a signed A → signed B change in the same VM would show A's card).
- (4) Home load is sequential: `daily_status` after the profile; fetch in parallel or publish Ready with a loading card.
- (5) Card "Tentar de novo" has no progress and each tap fires another `daily_status`.
- (6) Locked card dashed border is drawn behind the opaque Surface: only ~half the stroke shows (`drawWithContent` with a `w/2` inset); check on the phone as a guest.
- (7) Done card without a nickname shows the prompt text but no button (spec §6.4 asks for one); today the nickname is chosen on the Result.
- (8) ×2 badge sits under the Game header, spec says in the top bar.
- (9) `launchSingleTop` treats `GameRoute()` and `GameRoute(daily = true)` as one destination: a fast double tap (Jogar then the card) may reuse the wrong VM.
- (10) Result opened after 00:00 for a game won at 23:59 reads `available`: no position card, no nickname prompt (silent).
- (11) Raw `.dp` sizes in `DailyCard.kt` (`ActionWidth` 132, min height 64, icon 28, dash 6/4): move to theme dimensions.

#### R3-01 Offline practice mode
- D-24: bundled word pack separate from the online pool (online words are never shipped in the APK); no score, no ranking.

#### R4-01 Engagement
- Daily streak with bonus, weekly ranking; monetization decision (D-12) revisited — it must be settled before R5-03 (ads change the Data safety form and the content rating).

#### R5-01 Production environment
- Last release (D-33); starts only when R2–R4 are done. `F-NNN` to `bd-jogo-forca`: create `prod` (sa-east-1), apply every migration and the word seed, anonymous sign-ins on, `enable_manual_linking` as in `dev` (R2-01).
- Google OAuth client for the **Play app signing** certificate SHA-1 (not only the upload key); `forca.prod.*` values in git-ignored properties (operator); smoke run of the `prod` flavor on the phone.

#### R5-02 Release build and signing
- Operator: Play Console developer account (one-time fee, identity verification) and an upload keystore made with `keytool`, kept outside the repo with a backup. Play App Signing enrolled (Google holds the app signing key).
- App: `signingConfigs.release` from git-ignored properties (path, passwords, alias; never committed, `[R-IGNORE]`); release build type with R8 + keep rules for supabase-kt/serialization/Ktor, checked by a full game on the phone; `versionCode` bumped on every upload; `bundleProdRelease` AAB (was `R1-08`).

#### R5-03 Play policy compliance
- In-app account deletion plus a public web URL for deletion requests (Play policy for apps with accounts; RPC in the db via `F-NNN`).
- Privacy policy at a public URL; Data safety form (Supabase auth id, Google account email, game data; no ads unless R4 decided otherwise); content rating questionnaire; target API level at the Play minimum of the upload date.

#### R5-04 Store listing
- Title "Salve o Boneco – Jogo da Forca" (D-32), short and full description in pt-BR plus an en-US listing "Save the Stickman"; 512 px icon, 1024×500 feature graphic, phone screenshots from the `dev` build with no real personal data.

#### R5-05 Release tracks
- Internal testing (operator + agent devices) → closed testing → production. A new personal developer account must run a closed test with a minimum number of testers for a minimum period before production access: check the current numbers in the Play Console at R5 time (no fixed value recorded here).
- Each upload: `T-NNN` + APK for the suite on the release candidate (`[R-APKUPDATE]`); `prod` crash/ANR review in Play Console before widening the rollout.
