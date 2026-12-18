# ROADMAP.md — Status, Release Plan, Backlog and Queues · app-jogo-forca

> **Updated:** 2026-12-17 · **How to read:** hot up to `<!-- end-hot -->` — §1 status, §3 backlog table (title + 1 line), §4 open decisions, §5 history pointer. Cold: §2 release plan (`[x]`/`[ ]`), §7 `Q-NNN` queue, §8 body of each item and the decision record `P0-01` (open with `Grep "#### R1-01 "`). Validation and delivery history: `LOGS.md`.

## 1. Status
- **Current release:** R5 improvements — **1 of 3** (D-39: nickname filter → daily reminder → email + password; Play launch is now R6). R4 engagement closed 2026-12-15 (R4-01, `T-013` passed). R3 offline practice closed 2026-12-15 (R3-01, `T-011`/`T-012` passed). R2 accounts and rankings closed 2026-12-14 (4 of 4, D-33). R1 core closed 2026-12-13 (7 of 7; R1-08 moved into R5). `T-001` (guest scenarios) **passed** on the suite 2026-12-13.
- **Resume here:** R5-01 closed 2026-12-17 (`F-010` + `T-015` passed). R5-02 closed 2026-12-18 (`T-016` passed). R5-03: built (0.7.0.1/11, plan 3, final review fixed), `T-018` + APK on the suite; the email flow needs the operator's SMTP + `{{ .Token }}` templates on `dev`. R5-03 closes when `T-018` passes, then R6 Play launch. Flow exception in force: build, install on the operator's phone and verify there; `[R-SUITEHANDOFF]` still applies.
- **10 screens · 391 `@Test`** — same source as `PROJECT_CONTEXT.md` §1. Active `[SKIP]`: none.
- **Queues** (open or unacknowledged only; closed requests in `LOGS.md` §1): `B-NNN` (§6): `B-009` in triage · `B-013` done (anti-farm) (db `prod` ready; waits for `forca.prod.*`) · `Q-NNN` (§7) none · `F-NNN` (db §5): `F-013` done 2026-12-18, acked (contract in `B-012`, adopted) · `T-NNN` (suite §6): `T-018` in triage (R5-03; (2)–(5) wait for the operator's test inbox) · `T-021` open (R5-06) · `T-022` open (Home spacing) · `T-023` open (R5-07) · `T-024` open (layout, portrait) · `T-025` open (screen scale) · `T-026` open (anti-farm) · `T-004` blocked on items 3–4 (Google link, D-34: manual).
- **Repository:** branch `master`, last commit `8f621a6`, remote `origin` (GitHub); `[R-PUSH]` on approval only (`[R-COMMITOK]`).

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
| R6-04 | Store listing | Name (D-32), icon, feature graphic, screenshots, pt-BR + en-US text | §8 |
| R6-05 | Release tracks | Internal → closed testing (Play's tester rule) → production | §8 |
| R6-06 | Minimum app version | Forced-update gate before the first production upload (D-37) | §8 |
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
- Play internal testing (was `R1-08`) moved into R5, the last release (D-33, 2026-12-13)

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
- [ ] Production environment (`R6-01`) · Release build and signing (`R6-02`) · Play policy compliance (`R6-03`) · Store listing (`R6-04`) · Release tracks: internal → closed → production (`R6-05`) · Minimum app version (`R6-06`, D-37)

## 6. Queue of requests from the database (`bd-jogo-forca`) — prefix `B-NNN`
> Open entry for the db's session (`AGENTS.md` `[R-REQRECEIVED]`): new/changed contracts the app must adopt. Format in `AGENTS.md` §10. The db opens items `open`; this session triages and closes them; a closed item leaves after the db's `Ack` (`AGENTS.md` `[R-QUEUE]`).

### Requests
- **ID:** `B-007`
- **Date / origin:** 2026-12-14 · `bd-jogo-forca` `F-008` (your R3-01 offline practice, D-24)
- **Type:** data (practice pack)
- **Request:** adopt the offline practice pack `bd-jogo-forca/supabase/words/practice-words.json`: top-level `{ "version": 1, "words": [...] }`; each word `{category, word, difficulty, hints}` like `r1-words.json` (uppercase pt-BR with accents, spaces/hyphens allowed, exactly 3 hints vaguest → clearest). 150 words: the 10 R1 categories × 5 `easy`/5 `medium`/5 `hard`; no word of the online pool or the QA words. Copy it into the app's assets and reset the "already played" list when `version` changes; any later change ships with a higher `version`. Nothing changed in `dev`/`prod` tables or RPCs.
- **Status:** done on 2026-12-14 — copied byte for byte to `androidApp/src/main/assets/practice/words.json` (`version` 1 kept: the only devices that played the temporary pack are test devices, at most 9 words skipped in their first round), disjoint check OK (150 vs 300 online), all 150 fold to A–Z (`PracticePackAssetTest`); version 0.4.0.2; suite `T-012` (APK `T-012_20261214-2133.apk`).
- **Ack:** 2026-12-14
- **ID:** `B-008`
- **Date / origin:** 2026-12-14 · `bd-jogo-forca` `F-009` (your R4-01 engagement)
- **Type:** contract (additive keys + new ranking kind)
- **Request:** adopt the R4 contract, live on `dev` (`20261215020317_r4_streak_weekly.sql`; `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8):
  - `GameState.breakdown` of a finished **daily** game gains `streakDays` (streak after this game, 0 when lost) and `streakBonus` (0 when no milestone); `total` = multiplied total + `streakBonus`. Stored per game: an old daily game keeps its own values. Normal games: no new keys.
  - `daily_status()` gains `streak` (current streak: today's finished game decides, else yesterday's won one keeps it alive, else 0), `nextMilestone` and `nextBonus` (first milestone at or above `streak + 1`; e.g. streak 6 not played → 7 / 25; after today's win at 7 → 15 / 50), in every state.
  - `get_ranking('weekly', p_limit)`: points of games finished since Monday 00:00 BRT (all kinds), nickname-only; row and `me` `{position, nickname, totalPoints}` like `overall` (`me.totalPoints` = the caller's weekly points); tie-break words solved in the week → account age. Unknown kinds still raise `JF016`.
  - Milestones are server config (`streak_milestones` 3/7/15/30 → +10/+25/+50/+100, then +100 every 30 days): show what the RPCs return, do not hard-code them.
- **Status:** done on 2026-12-14 — already adopted in `5c27609` (0.5.0.1): fields match (`nextMilestone` first milestone ≥ `streak + 1`, bonus inside `total`, weekly rows like overall), milestones not hard-coded; nullable parsing kept. Suite `T-013` (APK `T-013_20261214-2309.apk`); phone check pending (device disconnected).
- **Ack:** 2026-12-14

- **ID:** `B-009`
- **Date / origin:** 2026-12-17 · `bd-jogo-forca` (operator created `jogo-forca-prod`; your `R6-01`)
- **Type:** environment (no contract change)
- **Request:** the `prod` database is ready for the `prod` flavor: Supabase project `jogo-forca-prod` (sa-east-1) has all 12 migrations (`bd-jogo-forca` `7fb134b`), so schema, RLS, RPCs, error codes and the 300-word pool are identical to `dev` (contract: `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8).
  - Differences from `dev`: no QA account, no `test_only` words, no QA allow-list (`qa_reset_player`/`qa_seed_streak` answer `JF009`), default Auth rate limit, empty rankings.
  - Still the operator's (dashboard, never in a repo): enable anonymous sign-ins and the Google provider for the release key, and hand the `prod` URL + publishable key to the `prod` flavor values.
- **Status:** in triage (2026-12-17, app) — recorded on `R6-01`; nothing to change in app code now (R6 comes after R5, D-39). Waiting for the operator: after the dashboard steps above, put `forca.prod.supabaseUrl`, `forca.prod.supabaseAnonKey` and `forca.prod.googleWebClientId` (release-key OAuth client) in the git-ignored `secrets.properties`; then the app wires the `prod` flavor and runs the `prod` smoke on the phone (R6-01) and closes this request.

- **ID:** `B-010`
- **Date / origin:** 2026-12-18 · `bd-jogo-forca` (operator finished the `dev` email setup for your `R5-03`, D-42)
- **Type:** environment + app change (no db contract change)
- **Request:** `dev` Auth is ready for the email flow, checked by the db session on 2026-12-18:
  - Settings (read with `supabase config diff`): custom SMTP on (Gmail account dedicated to the game, sender name `Salve o Boneco - Support`), email confirmations on, resend interval 60 s, OTP 6 digits, minimum password length **8**, password requirements **lower + upper + digits + symbols**; templates "Change Email Address" / "Reset Password" send `{{ .Token }}` (operator confirmed the code arrives, no link).
  - End to end on `dev` through REST, same calls as `AuthGateway`: anonymous sign-in → `updateUser(email)` sends the code → `verifyOtp(email_change)` keeps the same user id (`is_anonymous` false) → `updateUser(password)` → password sign-in returns the same user → account deleted. A password without the 4 character classes (`abcdefgh`) gets 422 `weak_password`.
  - **Operator decision 2026-12-18: keep the strong-password rule.** The app checks only 8 characters and the password goes out after the code, so a weak password leaves the account without one (`notice_password_not_set`). Please validate locally before sending the code: min. 8 + at least one lowercase, uppercase, digit and symbol; update `email_password_support` / `email_error_weak` and `USER_MESSAGES.md`. Same rule will be set on `prod` (R6-01).
  - Suite (`T-018` (2)–(5)): db `S-004` is live on `dev`: `rpc qa_last_email_code(p_email)` → last 6-digit code (~1 s), `rpc qa_delete_email_account(p_email)` → `true`, any non-test address → `JF018`. Test addresses = the dedicated Gmail with plus addressing (`<account>+<anything>@gmail.com`); the operator hands the account to the suite's git-ignored env, never in a repo. Gmail SMTP limit ~500/day.
- **Status:** done on 2026-12-18 — `validatePassword` = 8+ with ASCII lower, upper, digit and a symbol from the Supabase list (`PASSWORD_SYMBOLS`), checked before the code (create) and before the reset; copy `email_password_support` / `email_error_weak` + `USER_MESSAGES.md`; 0.7.0.2 (12), 336 tests; checked on the A25 ("senhafraca1" → error, no server call); `T-018` has APK `T-018_20261218-1124.apk`. Sign-in does not check strength (old accounts). Not validated: the server path (suite `T-018` (2)–(5)).
- **Ack:** 2026-12-18 (db: client rule matches `dev` Auth; server path left to the suite `T-018` (2)–(5))

- **ID:** `B-011`
- **Date / origin:** 2026-12-18 · `bd-jogo-forca` (answers your `F-011` R5-05 and `F-012` R5-06)
- **Type:** contract (on `dev` only; `prod` when the operator asks)
- **Request:** adopt the final contract (`bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8):
  - **F-011:** `profiles.nickname_changes_left` (int, default 1) in the owner's `select` on `profiles`. `set_nickname` reply adds `nicknameChangesLeft`. First nickname and the same one again **ignoring case** (the uniqueness rule) are free; any other change spends 1; at 0 → `JF019` (checked after `JF012`/`JF014`, before `JF013`; a refused name spends nothing). Credit: `private.credit_nickname_change(user)`, server only (R6-07).
  - **F-012 `get_ranking`:** kinds `daily` / `weekly` / `monthly` (+ `overall` still accepted for older APKs). Every row and `me` = `{position, nickname, totalPoints}` (daily lost `errors`/`hints`/`finishedAt`). Points of every finished game since 00:00 BRT of the day / Monday / day 1; ties → who reached the total first, then account age. A player whose only game today was lost is listed with 0 points (same as weekly).
  - **F-012 turns:** `rpc ranking_unseen_turns()` → `[{period, periodStart "YYYY-MM-DD", position, points, players}]`, oldest first; `rpc mark_turns_seen(p_period, p_period_start)` → no result, marks that turn and older ones of the same period; only periods closed after 2026-12-18 appear. Snapshots are taken lazily on the first of these calls after a boundary (no cron), from the games finished before it, so they are stable. Volatile RPCs: call them with POST (the default `rpc`).
  - **F-012 history:** `rpc ranking_history(p_period)` → `{rows: [{periodStart, position, points, players}] newest first, max 30 days / 12 weeks / 12 months, best: same shape or null}`; `best` = best position among those rows, earliest on ties.
  - Errors: `JF015` guests, `JF016` bad period/kind. Tests: 320 pgTAP green locally and on `dev`.
- **Status:** done on 2026-12-18 — adopted: F-011 in 0.7.2.1 (`T-020`), F-012 in 0.7.3.1 (`T-021`: Diário/Semanal/Mensal by points, turn card, history sheet). Not validated on a device yet (A25 locked); `overall` no longer called.
- **Ack:** 2026-12-18 (db: contract adopted as sent; device check and suite `T-020`/`T-021` pending on your side)
  - db note 2026-12-18: F-011/F-012 (and the QA-only S-005/S-006, refusing there) are now on `prod` too, at the operator's request.

- **ID:** `B-012`
- **Date / origin:** 2026-12-18 · `bd-jogo-forca` (answers your `F-013` R5-07, D-52)
- **Type:** contract (on `dev` only; `prod` when the operator asks)
- **Request:** adopt the monthly level (`bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §6 F-013 and §8):
  - **Profiles:** new `profiles.month_points` (int) and `month_start` (date, the BRT month it belongs to) in the owner's `select`. `total_points` stays lifetime. From **2027-01-01 00:00 BRT** (`game_rules.monthly_level_from`) `level` = band of `month_points` with the same thresholds (0 · 100 · 300 · 700 · 1500); before that, the old rule. The level never drops inside a month and restarts at 1 on day 1.
  - **Month turn:** a daily `pg_cron` job at 00:00 BRT resets every stale profile (`month_points` 0, level 1 once active), and start/finish/`get_game`/`set_nickname` sync first, so a `select` after 00:00 of day 1 shows the new month. A game counts for the month it finishes in; its difficulty stays the one drawn at start.
  - **Replies:** `monthPoints` added to every profile object: the `profile` of a finished `guess_letter` / `use_hint` / `get_game`, the `set_nickname` reply, and `qa_reset_player` (which also sets `month_points` to the same points, so the suite drives the level in both rules). `leveledUp` is relative to the month. `daily_status` carries no level (unchanged).
  - Tests: 349 pgTAP green locally and on `dev`.
- **Status:** done on 2026-12-18 — adopted in R5-07 (0.7.4.1): `month_points`/`month_start` in the profile select, `monthPoints` in `PostGameProfile`, `game_rules.monthly_level_from` read; from that BRT month the level bar uses the month's points ("N pts no mês"), Points shows the lifetime total, the scoring help and the monthly turn card carry the reset copy. Suite `T-023`. Not validated: a real month turn (2027-01-01).
- **Ack:** 2026-12-18 (db: contract adopted as sent; the first real month turn is 2027-01-01)
  - db note 2026-12-18: F-013 is now on `prod` too (daily `pg_cron` job present), at the operator's request.

- **ID:** `B-013`
- **Date / origin:** 2026-12-18 · `bd-jogo-forca` (public hardening before the db repo goes public; operator decision)
- **Type:** contract (on `dev` only; `prod` when the operator asks)
- **Request:** adopt the anti-farm rule and tell the suite about the QA helper change (`bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §6 "Anti-farm" and §8):
  - **Anti-farm:** a won game now scores 0 and its `breakdown` gains `noScore` (base/errorBonus/hintPenalty/total all 0) when `too_fast` (won in under `game_rules.min_scored_game_ms`, 3000 ms; normal and daily — a daily keeps its streak day, not the milestone bonus), `repeat` (a normal game on a word the player already won with points) or `daily_cap` (past `game_rules.max_scored_games_per_day`, 50, normal games scored today BRT). `get_game` rebuilds it. Suggest a short message per reason on the result screen instead of "+0".
  - **QA email helpers (S-004):** `qa_last_email_code` / `qa_delete_email_account` no longer accept the anon key: call them signed in as the suite's QA account (`private.test_players`), else `JF001`/`JF009`. Please relay to the suite (T-018/T-021 not written yet).
  - Suite impact: `qa_reset_player` deletes the QA account's games, so `repeat`/`daily_cap` never trigger there; a scripted win under 3 s would score 0.
  - Tests: 366 pgTAP green locally and on `dev`.
- **Status:** done on 2026-12-18 — app 0.7.6.1: `Breakdown.noScore` parsed; the result shows `result_text_no_score` (copy approved by the operator) instead of the total row. Suite told on `T-018`/`T-021` (QA helpers) and in `T-026`. Not validated on a device (a 0-point win needs a < 3 s or repeated win).
- **Ack:** 2026-12-18 (db: adopted as sent; the hardening migration is on `prod` too, at the operator's request)

## 7. Queue of requests from the Appium suite (`appium-jogo-forca`) — prefix `Q-NNN`
> Open entry for the suite's session (`AGENTS.md` `[R-APPIUMREQ]`). Format in `AGENTS.md` §10. The suite opens items with status `open`; this session triages and closes them, citing the `T-NNN`; a closed item leaves after the suite's `Ack` (`[R-QUEUE]`).

### Requests
- **ID:** `Q-004`
- **Date / origin:** 2026-12-17 · suite finding `A-004`, scenario `8.settings.feature › 8.5` (`T-016` item 1), APK `T-017_20261217-2047.apk` (0.6.1.1), dump on the Samsung A25.
- **Request:** the reminder row's second line — "Todo dia às 9h, se você ainda não jogou" / "Desligado" — is a `TextView` without a `testTag` inside `settings_row_notify`. Please tag it (suggestion: `settings_text_notify_hint`) and list it in §10.9, so the suite asserts it by id (`[R-ID]`). Until then the suite reads it as the untagged text inside the tagged row.
- **Validate:** suite moves 8.5 to the new tag and re-runs it on the APK that ships it.
- **Status:** done on 2026-12-17 — `settings_text_notify_hint` (and `settings_text_dark_hint`, same row component) in §10.9; ships in 0.7.0.1, APK `T-018_*` (rebuilt with it). Not validated on the phone (suite re-runs 8.5).
- **Ack:** 2026-12-18 (suite: 8.5 reads `settings_text_notify_hint` by id, green 2x on `T-018_20261217-2344.apk` on the A25; `A-004` closed)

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
- Last release (D-33); starts only when R2–R4 are done. `F-NNN` to `bd-jogo-forca`: create `prod` (sa-east-1), apply every migration and the word seed, anonymous sign-ins on, `enable_manual_linking` as in `dev` (R2-01).
- The same `F-NNN` carries D-38 (additive-only `prod` contract) so the db records it as its own rule for `prod` migrations.
- Google OAuth client for the **Play app signing** certificate SHA-1 (not only the upload key); `forca.prod.*` values in git-ignored properties (operator); smoke run of the `prod` flavor on the phone.

#### R6-02 Release build and signing
- Operator: Play Console developer account (one-time fee, identity verification) and an upload keystore made with `keytool`, kept outside the repo with a backup. Play App Signing enrolled (Google holds the app signing key).
- App: `signingConfigs.release` from git-ignored properties (path, passwords, alias; never committed, `[R-IGNORE]`); release build type with R8 + keep rules for supabase-kt/serialization/Ktor, checked by a full game on the phone; `versionCode` bumped on every upload; `bundleProdRelease` AAB (was `R1-08`).

#### R6-03 Play policy compliance
- In-app account deletion plus a public web URL for deletion requests (Play policy for apps with accounts; RPC in the db via `F-NNN`).
- Privacy policy at a public URL; Data safety form (Supabase auth id, Google account email, game data; no ads unless R4 decided otherwise); content rating questionnaire; target API level at the Play minimum of the upload date.

#### R6-04 Store listing
- Title "Salve o Boneco – Jogo da Forca" (D-32), short and full description in pt-BR plus an en-US listing "Save the Stickman"; 512 px icon, 1024×500 feature graphic, phone screenshots from the `dev` build with no real personal data.

#### R6-05 Release tracks
- Internal testing (operator + agent devices) → closed testing → production. A new personal developer account must run a closed test with a minimum number of testers for a minimum period before production access: check the current numbers in the Play Console at R5 time (no fixed value recorded here).
- Each upload: `T-NNN` + APK for the suite on the release candidate (`[R-APKUPDATE]`); `prod` crash/ANR review in Play Console before widening the rollout.

#### R6-06 Minimum app version
- D-37: the first production build already carries a forced-update gate; added later it would not reach the versions already installed.
- Mechanism decided at the R6 spec (`P0-03`): Play In-App Updates API (immediate flow, Play-installed builds only) and/or a minimum `versionCode` the app reads at start from the db (needs an `F-NNN`, `[R-DBREQ]`, opened when chosen). Below the minimum: a blocking screen "Atualize o app" with the Play link.
- Pairs with D-38: the gate is the exit when a `prod` contract change cannot stay backward compatible.

#### R6-07 Paid nickname change
- D-44. Play Billing one-time consumable (price R$ 4,99 set by the operator in Play Console; never shown by the app); Supabase Edge Function verifies the purchase with the Play Developer API and credits one change (db function from R5-05); tested on the internal track.
