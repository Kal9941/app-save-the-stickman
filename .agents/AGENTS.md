# AGENTS.md — Agent Operating Rules · app-save-the-stickman

> **Updated:** 2026-12-23 · **ACF template:** v2.11.0, DEV profile, with the operating rules adopted from `prime-visita-3` (operator's decision, 2026-12-11) · **Stable anchors:** `[R-*]` = rule, `[F-*]` = flow — cite the anchor, never "item N". · **Always-check list:** §0 `[R-CHECK]`.
> **One home per fact:** rules and lessons → this file · system, contracts and selector inventory → `PROJECT_CONTEXT.md` · status, release plan, backlog, decisions and the `Q-NNN` queue → `ROADMAP.md` · what already happened → `LOGS.md`.
> **How to read:** hot up to `<!-- end-hot -->` (the `init-project-context` skill reads only that); the rest is cold, opened on demand through the **Map** below. Section numbering is preserved on both sides.
> **DEV profile:** this is the app repository. The Appium suite `appium-save-the-stickman` is who tests the app end to end (`[R-APPIUMREQ]`); this repo owns testability (`[R-SELECTOR]`).

## Reading map (on demand)
> **Hot** = everything above `<!-- end-hot -->`. **Cold** = sections below the marker, original numbering; open with `Grep '^#+ <no.>'` → `Read` from that line to the next heading. The "Read when" column is the trigger: no trigger, no read.

| Section (cold) | What it answers | Read when |
|---|---|---|
| §1.2.1 Diagnostic techniques | how to measure before assuming (Logcat, Supabase logs, network) | when opening any investigation; `[F-FAIL]` |
| §1.7 `[R-TOOLS]` | inspection tools and project scripts | before choosing a command/tool in a new area |
| §2.3 Failure signatures | what each recurring message/symptom means | `[F-FAIL]`, with the failure log at hand |
| §3.7 `[R-ARCH]` | architecture lessons per layer (KMP `shared` × `androidApp`, Supabase client) | before creating a module/screen/repository/RPC; when reviewing a change |
| §4.x `[R-UI]` | how each screen really behaves on the device | the task touches that screen; before assuming behavior |
| §5 `[R-ERR]` | Gradle reports, Logcat, Supabase logs, the suite's evidence for an `A-NNN` | reading a build, test or runtime failure; an `A-NNN` arrives |
| §7.1 `[R-CHECKLIST]` | fixed format of the status board and where each status is read from | the operator asks for "checklist", "status", "what is left", "how are we" |
| §8 Testability and implementation lessons | `testTag`/`testTagsAsResourceId` (dialogs included), node overlap, keyboard/IME, app log, emulator under load, `adb input`, `CancellationException`, `LazyColumn`, `FlowRow` | creating/changing a screen, component, field, dialog or `testTag` (`[R-SELECTOR]`); touching network, keyboard or lists; before concluding anything from an emulator/dump/`input text` |
| §9 / §9.1 Design decoupling and standard components | theme without raw color/font/spacing, logic only in `shared`; `Standards.kt`, `Notices`, loading indicators | new screen or component; redesign; success/error/offline notice; loading indicator |
| §10 Integration with the database and the Appium suite | read the db contract before the model; `[R-DBREQ]` (`F-NNN`), `[R-REQRECEIVED]` (`B`/`Q`), `[R-APPIUMREQ]` (`T-NNN`); `[R-APK]` (`scripts/publish-apk.sh`, builds only on the operator's phone) | `@Serializable` model or repository; RPC/RLS change; a `Q` request arrived; about to open a `T-NNN`, publish an APK or install a build |
| §11 `[R-README]` (status) | what to check in the README "Project status" section | before **every** `git commit` (`pre-commit` skill) |
| §12 Editing `.agents`/README/docs by tool | UTF-8 with LF, PowerShell/`perl`/`autocrlf` pitfalls, mojibake and `rm` checks | editing `.agents/*.md`, `README.md` or `docs/*.md` by script; after any automated edit |
| §13 `[R-UISTD]` | UI standard table: transitions, dialogs, buttons and their pt-BR labels, notices, loading, cards, fields, colors, errors, dark theme, touch target | **any** UI element created or changed; before declaring UI work done |
| §7 `[R-README]` (public standard) | public README standard: title, badges, section order, author, license | before editing `README.md`; a test count, tool version or CI change |
| `PROJECT_CONTEXT.md` §6+ | business rules, RLS, RPC contracts, selector inventory | see that file's Map |
| `ROADMAP.md` §2 Release plan | what each release delivered and what is left (`[x]`/`[ ]`) | picking work from a release; marking an item `[x]`; building the `[R-CHECKLIST]` board |
| `ROADMAP.md` §6 `B-NNN` / §7 `Q-NNN` queues | requests from the database (`db-save-the-stickman`) and from the Appium suite to this app, with status | session start and whenever the monitor warns: `Grep "Status:\*\* open\|in triage\|in progress"`; request cited by the operator → `Grep` its ID |
| `ROADMAP.md` §8 | full body of each item in table §3 and the decision record `P0-01` | when picking an item from the table (`Grep "#### <ID> "`) |
| §6.2–§6.4 `[R-SKILL]` | project specifics of `update-context`, `pre-commit` and `request-monitor` | when that skill runs (it opens its own subsection with `Grep '^### 6.2'`, `'^### 6.3'`, `'^### 6.4'`) |
| `LOGS.md` (Grep by date, `Q-`/`T-NNN`, release, screen) | what was already done and validated, how, with what caveat; what was discarded on purpose | (1) operator cites something "already done"/"already validated" → check before acting; (2) doubt whether a behavior was decided or is an accident; (3) `update-context` before writing; (4) a "validated" item is breaking → when/how it was validated |

---

## 0. Core Guidelines — always check `[R-CHECK]`
Operational discipline checklist, valid for **every** turn, whatever was asked.

| When | Check |
|---|---|
| Session start | read only the hot part (`[R-SKILL]` §6.1); measure the real state (`git status`, `@Ignore` marks, queues) instead of trusting the docs alone |
| Start of an answer about an issue/task | `[R-ISSUE]`: state the identifier the operator gave in chat; no identifier → ask before acting |
| Before coding | `[R-EVID]`: evidence first (log, error, real code), never guess; `[R-CRIT]`: assess the operator's suggestion before implementing |
| Before changing architecture | `[R-PLAN]`: plan approved by the operator before implementing; product decisions live in `ROADMAP.md` §8 `P0-01` |
| Any doubt, choice or confirmation that depends on the operator (scope, ambiguity, product/UX decision, "which one?", "may I go on?") | `[R-ASK]` (operator's rule, adopted 2026-12-11): always ask through the question tool (`AskUserQuestion`), never as a loose list in text. Objective options, the recommended one first with "(Recomendada)"; the last option is always free text (the tool's "Other"). Up to 4 questions per call, grouping related ones; never ask what I can answer by reading code, docs or disk. |
| The app needs **anything** from the database (new RPC, field, policy, seed, fix) or sees a db error/contract mismatch — in any turn | `[R-DBREQ]` (`[R-REQOUT]`, detail in §10): open an `F-NNN` in `db-save-the-stickman/.agents/ROADMAP.md` §5 **on the spot, without asking** (pre-authorized, like prime-visita-3's `[R-PEDIDOBACK]`); never a loose `TODO`, never a workaround without the request. Then cite the `F-NNN` in the turn summary. |
| Reading or updating a request queue (here or in a sibling repository) | `[R-QUEUE]`: `Grep` the open statuses only (`Status:\*\* (open\|in triage\|in progress\|blocked)`), never read a whole queue; when you handle the closing result of a request **you** opened, add `- **Ack:** YYYY-MM-DD` to its block (never on `blocked`, which is still pending); a closed **and** acknowledged request in **this** repository's queue leaves `ROADMAP.md` and becomes 1 line in `LOGS.md` §1 |
| Session start, and whenever `init-project-context`/`update-context` runs | `[R-REQRECEIVED]` (detail in §10), `[R-QUEUE]`: `Grep` the open items of `ROADMAP.md` §6 (`B-NNN` from the database) and §7 (`Q-NNN` from the Appium suite), the status of my `F-NNN` in `db-save-the-stickman/.agents/ROADMAP.md` §5 and the `T-NNN` results in `appium-save-the-stickman/.agents/ROADMAP.md` §6 — every `open` item is triaged in this session, never left waiting for the operator to notice. |
| A `Q-NNN` appears in `ROADMAP.md` §7 | `[R-APPIUMREQ]` (detail in §10): triage it now (asks for something already planned → `refused`, rule (6)); when it is fixed, close it **and open the test request `T-NNN`** in `appium-save-the-stickman/.agents/ROADMAP.md` §6. **APK and `T-NNN` are born from a request** (`Q`), when the operator asks, and for every app change I make (`[R-SUITECHECK]`, 2026-12-14). I check only what the build proves (compiles, unit tests); live flow validation is requested from the suite, not done by hand on the emulator. |
| **Any** app change delivered (feature, fix, screen, text, tag, flow) — **also under the operator's flow exception** (build and check on the phone myself) | `[R-SUITEHANDOFF]` (`[R-HANDOFF]`; operator's rule, 2026-12-14, after R2 plan 3 went out without one): in the same turn the change is green, open a `T-NNN` in `appium-save-the-stickman/.agents/ROADMAP.md` §6 and publish its APK (`scripts/publish-apk.sh`, `[R-APK]`). The block carries (1) **what changed** with every new/changed `testTag` and text; (2) an **impact analysis on the suite's existing scenarios**: grep its `tests/features` and `tests/steps` for the tags, texts and screens touched and list which scenarios likely break (with the reason and the fix hint, e.g. `scrollUntilVisible`) and which should not move, asking to re-run them; (3) **new scenarios to validate**. My own phone check never replaces it. |
| Operator asks for a **checklist**/status | `[R-CHECKLIST]` (detail in §7.1): render the board in its **fixed format**, re-reading the queues on disk first (`ROADMAP.md` §2, §7 and the suite's §6); never answer from conversation memory. |
| Any `git commit` (and its push) | `[R-COMMITOK]` (operator's rule, 2026-12-14): commit **only with the operator's express approval** for that commit. I may recommend a commit or ask for it (`[R-ASK]`, with the suggested message), but the operator authorizes; "implement", "go ahead", a green gate, a plan or a skill step is **not** approval. Without approval the work stays in the working tree and the turn summary says what is ready to commit. This overrides any skill or flow that commits on its own. |
| Operator approves a **commit** ("pode commitar", "comita"…) | `[R-PUSH]`: commit on a branch, push, open the PR and merge by the policy of §6.3 in the same turn, without waiting for a separate "push". Stop only if the request says so, if the policy asks for the operator or if something fails (report, never force). |
| Creating or touching a file that holds a secret or local config (`secrets.properties`, `.env`, keystore, `local.properties`, logs/dumps) **and** before every `git add`/`git commit` | `[R-IGNORE]` (`[R-PRIVATE]`; operator's rule, adopted 2026-12-12 — leak prevention): confirm it is ignored with `git check-ignore -v <file>` (must print the `.gitignore` line); `git status --short` must not list it; `git diff --cached` must not carry a key (`grep -rnE "service_role\|sb_secret_\|eyJ[A-Za-z0-9_-]{20,}"` on staged files is empty). Not ignored → add the pattern to `.gitignore` **before anything else**, re-check, and report the finding to the operator in the turn summary. Only the `*.example` template is committed; real values are never printed. |
| Before **every** `git commit` | `[R-README]` (status, §11): re-read the README `🔮 Roadmap` section and check it against `ROADMAP.md` §1–§2 and §7 — every release/plan finished in the block is `[x]`, every new blocker the operator must see is named? |
| Running or committing tests | `[R-ONLY]`: never commit a temporary `@Ignore`; `[R-COUNT]`: canonical count = static `@Test` functions only, every type included |
| Writing or changing a test count anywhere | `[R-COUNT]` §1.8: the line ends with `<!-- R-COUNT -->`; after a change, `Grep 'R-COUNT'` and update every anchored line in the same turn |
| Reporting a test or gate run | `[R-RESULT]`: command + passed / failed / skipped / flaky / not run. Zero tests executed, or fewer than expected, is not a pass |
| Changing, skipping or deleting an existing test | `[R-TESTGUARD]`: only when the requirement changed or the test itself is proven wrong (`[R-CAUSE]`); name the test and the reason in the summary. Never delete, loosen, skip or special-case one to go green; if test and spec conflict, stop and ask |
| Before a destructive or irreversible operation (drop, `reset --hard`, force-push, bulk delete, resource destroy) | `[R-DESTRUCT]`: the operator's OK for that exact target, in **any** environment; look at what will be lost first. An OK for one target does not cover the next. No need to ask when nothing is lost: temporary folders, build output, throwaways this session created, a local database rebuilt from migrations and seed |
| Before writing a function, component, page object, step or helper | `[R-REUSE]`: search for an existing one and extend it; a replacement removes what it replaces in the same change |
| Adding a dependency | `[R-DEPS]`: only if the current stack cannot do it; confirm the exact name in the official registry, pin it, commit the lockfile, name it in the summary |
| Fixing a failure | `[R-DIAG]`: 2 attempts on the same cause or 3 fixes on the same target → stop and ask; `[R-CAUSE]`: real bug × test/environment error |
| Closing the turn | `[R-SYNC]`: docs synced in the same turn; summary of what was touched (`[R-TOUCHED]`) |
| Writing a comment, commit or doc | `[R-COMMENT]`: English (UI strings via resources, in the three languages); `[R-COMMIT]`: Conventional Commits in English, no AI attribution |
| First action of every session | `[R-START]`: run `init-project-context` before reading an issue, investigating or editing, even when the operator opens with a direct request |
| Any mention of `update-context` or `pre-commit` | `[R-SKILL-MANUAL]`: they run only when the operator asks; never invoke or offer them on your own (`request-monitor` is armed at session start, §6.4) |
| Reading an issue or PR | `[R-READ]`: the body **and every comment**, plus linked PRs; decisions often live in the comments |
| Any turn that touches a `ROADMAP.md` item | `[R-BACKLOG]`: keep it true in the same turn: a delivered item leaves the table for `LOGS.md` §2, an obsolete one is removed with the reason |
| Closing a turn that changed a status, a session row or a file copied from ACF | `[R-FRESH]`: no fact outlives its source. (1) `ROADMAP.md` §1 and the backlog text match what `LOGS.md` just received, then the `Updated` date changes; (2) §1 queue lines keep only what is open or unacknowledged; (3) linter, skills and the ACF version in this header change together. The docs lint blocks on each of them |

### 0.1 Maintaining this knowledge base `[R-DOC]`
- **Single source of truth = `.agents/`.** Other agent rule files (`CLAUDE.md`, `.cursorrules`…) are not project policy; on conflict, `.agents/` wins.
- A new operational discipline rule is born in §0 with a new stable `[R-XXX]` anchor; its full detail lives only in its owning section. A rule from §1 onwards that must be checked on **every** turn gets a row in the §0 table.
- **Hot × cold:** each file has the `<!-- end-hot -->` marker. Above it, only what changes the next turn's action for any task; below it, lookup via Map/Grep, numbering preserved. A new lesson goes **into the cold section of its topic**, never into the hot part. Backlog item = 1 row in the `ROADMAP.md` §3 table + body in §8. History goes to `LOGS.md`. Every numbered cold section has its row in the Map, with a "Read when": write or delete both together.
- New lesson = 1 line in the owning section (symptom → cause → rule), dated `YYYY-MM-DD`, with `Q`/`T`/item ID. A superseded rule is rewritten in place; never stack "Update (date)" entries.
- **Short lines:** the agent reads line by line. `node .agents/lint-agents.js` (called by the `pre-commit` skill) fails on a line over the ceiling, hot part over the per-file ceiling, missing marker, duplicated section numbering, or an unfilled placeholder. Never work around it at commit time: move the section below the marker and point to it from the Map.
- Generic tool names (Grep, Read, Bash, `node`), never those of a specific IDE.
- **Profiles (ACF 2.2.0):** §0 holds the rules of every turn; the `<!-- QA -->` blocks (§0.2, §3.3–§3.6) are for test suites, the `<!-- DEV -->` blocks (§0.3, §3.7) for code that ships. This project is DEV.
- **`LOGS.md`:** §1 = one dated line per event (validation, sign-off, closed request, fix or rule change outside the backlog); §2 = only delivered backlog items, ≤ 3 lines each; §3 = undated or pre-ACF history. Newest first; the lint checks dates, order, size and that a delivered item left the backlog table.

<!-- DEV -->
### 0.3 DEV profile — always check `[R-CHECK-DEV]`
| When | Check |
|---|---|
| Creating, renaming or removing a `testTag` on any screen/component (`androidApp/`, `shared/`) | `[R-SELECTOR]` (full detail in §8, last items): the element carries the automation id, convention `<screen>_<type>_<name>` — **and**, in the same commit, the matching subsection of `PROJECT_CONTEXT.md` §10 (live Appium selector inventory) is updated. Never a separate commit, never "later". |
| Creating or changing **any** UI element: screen, dialog, button, field, list, notice, loading indicator, transition | `[R-UISTD]` (detail in §13): use the standard component from `ui/components/` and the transitions from `navigation/Transitions.kt`; never a one-off variation. Colors come from the brand palette in `ui/theme/` only. A missing component is created **in the standard** and registered in §13. |
| Validating any flow against data | `[R-REALAPI]` (`[R-REALENV]`): validate against the **real Supabase `dev` project**, never a mock or assumption. Fall back to a mock only when the project is confirmedly unreachable (check it, `curl` the REST endpoint, not session memory). |
| Touching data access (repositories, RPC calls) | `[R-SEC]`: the client is untrusted; game state and scoring only through RPC; never ship a service-role key (detail in §1.1). Schema, RLS and RPCs live in `db-save-the-stickman`, never in this repo. |
| Before changing the app in a way that needs validation **and** before installing, validating or testing anything on a device | `[R-SUITECHECK]` (`[R-QACHECK]`; operator's rule, 2026-12-14): first check whether the Appium suite is testing — `adb -s <a25-serial> shell "ps -A | grep -i uiautomator"` empty **and** no `T-NNN` `in progress` in `appium-save-the-stickman/.agents/ROADMAP.md` §6. Suite testing → do not install or touch the device; tell the operator and wait. Not testing → go ahead. **Every** app change or update I make (code, UI, behavior, version) is then announced to the suite: open a `T-NNN` (what changed + how to validate) and publish its APK (`[R-APK]`) once the change is committed (`[R-COMMITOK]`) — this widens `[R-APPIUMREQ]`'s "only from a request". |
| The app gains a feature or permission requested by the Appium suite (`Q-NNN`) or by the operator | `[R-APKUPDATE]` (operator, 2026-12-13; detail in §10): in the same turn the change is green, open a `T-NNN` and publish its APK (`scripts/publish-apk.sh`, `[R-APK]`); the suite installs that APK on its device and validates. Never leave a requested update without an APK. |
| **Any** change to what goes into the APK (code, resource, text, tag, log, build file), however small | `[R-VERSION]` (operator's rule, 2026-12-14): bump `version.properties` in the same change. `versionName` = `MAJOR.FEATURE.FIX.CHANGE`: the 4th +1 for any change, however small; the 3rd +1 per bug fix (4th back to 1); the 2nd +1 per delivered feature/plan (3rd 0, 4th 1); MAJOR 1 at the Play Store launch. `versionCode` +1 always (Android-internal, not shown). Docs-only changes keep the version. Add the `## <version> · <date> · code <N>` entry to `CHANGELOG.md`. `scripts/check-version.sh` (blocking before every commit) fails when the APK changed and the version did not go up. Shown in Settings as "versão 0.2.0.1", in the `app start` log and in the suite's `MANIFEST.md` block (the APK file name keeps `T-NNN_YYYYMMDD-HHmm.apk`: the suite's `apk.js` parses it). |
| Implementing a feature or a fix | `[R-TDD]`: a fix carries a test **seen failing** before it; a feature has tests for its acceptance criteria and one error path; an authorization change also tests the **denied** path. Run the tests that cover the touched code, not only the new one |
| Writing or changing error handling | `[R-ERRPATH]`: never swallow an error or return a default, mock or placeholder in its place unless the contract says so; a changed handler has a test of its error path |
| Before declaring done or proposing a commit | `[R-GATES]`: unit tests, `./gradlew lint` and `assembleDevDebug` green **on the final diff**, reported as `[R-RESULT]` (§1.3); a red gate is reported, never hidden |
<!-- /DEV -->

---

## 1. Agent governance

### 1.1 Conduct `[R-GOV]`
| Anchor | Rule |
|---|---|
| `R-EVID` | Before coding: logs, real error, real code. Never guess. Missing input → ask the operator (`[R-ASK]`). |
| `R-CRIT` | Critically assess every technical suggestion from the operator; if there is a more robust approach, raise it before implementing. |
| `R-PLAN` | Architecture changes only with explicit approval. Pre-authorized without asking: syncing docs after a change (`[R-SYNC]`). |
| `R-DELTA` | A fix = the smallest delta; refactoring is a separate proposal, never in the same diff as the fix. |
| `R-CAUSE` | Separate app defects from test/environment defects; never force green. |
| `R-ISSUE` | The issue/task identifier is the one the operator states in chat, never inferred from pasted text. |
| `R-COMMIT` | Conventional Commits (`feat`/`fix`/`refactor`/`chore`/`docs`/`test`) in English: concise header + imperative technical bullets; single quotes inside the message. **Never** an AI attribution (`Co-Authored-By: Claude …`, "Generated with Claude Code"). |
| `R-COMMENT` | Code comments, docs and commits in English. User-facing text only in string resources (no hard-coded UI strings), always in the three languages in the same change: `values-pt` (source), `values` (US English, the fallback) and `values-es` (neutral Latin American, "tú"); `StringsParityTest` guards names, placeholders and plurals (R6-09). |
| `R-INCR` | Discovered a behavior, contract or fragility → record it in `.agents/` in the same turn, in the `[R-DOC]` format. |
| `R-TOUCHED` | Every turn summary lists what was created/changed (file, identifier), without waiting to be asked. |
| `R-SEC` | No own backend: the app talks to Supabase directly, so the client is untrusted; the enforcement lives in `db-save-the-stickman` (its `[R-SEC]`). The word in play, scoring and ranking writes happen only inside Postgres RPC functions (`security definer`); tables are RLS-on with no direct client write to game/score tables. Only the anon key ships in the APK; the service-role key never enters this repository. |

### 1.2 Diagnostic budget `[R-DIAG]`
| Trigger | Limit | Action when reached |
|---|---|---|
| Same presumed root cause | 2 attempts in a row | stop and escalate |
| Fix attempts on the same target | 3, even with new evidence | ask the operator: continue, rescope or declare unfeasible |
| Expensive investigation (device/emulator, repeated builds) | state an estimate when starting | proactive check-in when exceeded |
| Reading/searching without a formed hypothesis | 5 to 8 calls per turn | stop, report the executive diagnosis and align |
- Measurement and diagnostic techniques: **§1.2.1**, on demand. Evidence order for a failure: Logcat (tag `Forca`) → Supabase logs → UI dump → screenshot.

### 1.3 Execution `[R-RUN]`
- Unit tests `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest`; static checks `./gradlew lint`; build `./gradlew :androidApp:assembleDevDebug` (Windows: `gradlew.bat`). The database (migrations, RPCs, seed) is `db-save-the-stickman`'s job: this repo never runs `supabase db push`.
- Never edit the operator's configuration files (`local.properties`, `~/.gradle/gradle.properties`); Supabase keys live in the git-ignored `secrets.properties` at the repo root (template `secrets.properties.example`, operator fills it), never printed.
- My builds go **only to the operator's phone** (`[R-APK]`, §10); never `installDebug` without `-s`/`ANDROID_SERIAL`, never on the suite's emulator.

### 1.4 Multi-session `[R-MULTI]`
- Not applicable: single session, no locks, no session table (`ROADMAP.md` §4 is "Open decisions"). Before committing, `git status`/`git diff` only.

### 1.5 Documentation sync `[R-SYNC]`
- In this repository `[R-SYNC]` = `[R-SELECTOR]` (inventory `PROJECT_CONTEXT.md` §10 in the same commit) + `[R-README]` (status section before every commit, §11) + delivery/validation recorded in `LOGS.md` in the same turn.
- Created/changed/removed a screen → `PROJECT_CONTEXT.md` §1 (counts) and §10 (selectors); `ROADMAP.md` §1–§2.
- Added/removed a test → recount; `PROJECT_CONTEXT.md` §1, then every line `Grep 'R-COUNT'` finds (`[R-COUNT]`).
- Created/changed an RPC contract → `PROJECT_CONTEXT.md` §8 in the same turn.
- Delivered backlog item → leaves `ROADMAP.md` §3/§8, is `[x]` in §2 and becomes ≤ 3 lines in `LOGS.md` §2.
- Closed request (`[R-QUEUE]`) → stays in the queue until the requester adds `- **Ack:** YYYY-MM-DD` (its monitor must see the closing status); then it leaves `ROADMAP.md` as 1 line in `LOGS.md` §1 (`<ID> (<origin>) · <status>: <result>`). `ROADMAP.md` §1 lists only open or unacknowledged requests.
- Change to a skill, hook or agent tool → README (agents section) in the same turn.

### 1.6 Isolation and skip lifecycle `[R-ONLY]`
- Isolation marks in this project: none (JUnit has no `.only`; isolate with `--tests '<Class>'`); skip marks: `@Ignore`.
- A skip needs a reason and a re-enable condition, recorded as `[SKIP]` in `ROADMAP.md` §1. Never skip to force green (`[R-CAUSE]`).

### 1.8 Canonical count `[R-COUNT]`
- Canonical count = static `@Test` functions in `shared` and `androidApp` test source sets. Never parameterized runtime counts.
- **Scope:** every automated test of this repository, with one row per type (today: unit only; E2E is in the suite's repository). What is not a test (screens) stays out of the counts table.
- **Source:** the Total row of `PROJECT_CONTEXT.md` §1. `ROADMAP.md` §1 and the README state the same number.
- **Anchors:** every line that states the total, in any `.md`, ends with `<!-- R-COUNT -->` (in a table, inside the last cell); one that states the count of a type, with `<!-- R-COUNT: <type> -->` (`<type>` = the row label in that table). New mention = its anchor in the same edit; the docs lint compares them. Never write the count in a code block or diagram. `LOGS.md` keeps the number of its day, with no anchor.
- Recount by Grep whenever a test is created, changed or removed (`[R-SYNC]`); the lint does not count the code.

---

## 2. Canonical flows

### 2.1 Create or change a screen `[F-CREATE]`
0. **Check the Map** and open the topic's cold sections (§8, §9, §13) before any step.
1. **Does it already exist?** Grep `PROJECT_CONTEXT.md` §10 and `LOGS.md` (something removed/discarded on purpose is not recreated).
2. **Contract** → read it in `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 (and the migration) and measure it on the `dev` project before writing (`[R-REALAPI]`); missing → `F-NNN` (`[R-DBREQ]`).
3. **Write** with standard components (`[R-UISTD]`) and test tags (`[R-SELECTOR]`); logic in `shared`.
4. **Validate** (`./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint`) → docs `[R-SYNC]`; live flow validation only through a `T-NNN` when there is a request (`[R-APPIUMREQ]`).

### 2.2 Fix a failure `[F-FAIL]`
0. Read the evidence (Logcat, Gradle output, Supabase logs, the suite's `A-NNN` evidence). Open the cold sections the Map associates with the symptom before proposing a fix.
1. Classify: environment/infra · contract (RPC/RLS) · logic · test. First step for each category in §2.3.
2. Minimal fix `[R-DELTA]` → validate only the target → report `[R-REPORT]`.

### 2.4 Failure report to the operator `[R-REPORT]`
Required: (1) category; (2) evidence; (3) probable root cause (1 to 3 ranked hypotheses); (4) proposed action; (5) collateral impact. "It seems that…" is forbidden.

---

## 3. Writing standards

### 3.1 Structure `[R-POM]`
- Two Gradle modules (`ROADMAP.md` `P0-01` D-26): `shared` (Kotlin Multiplatform, Android target only for now) holds models, Supabase repositories, game rules, view-state logic and its tests; `androidApp` holds Compose UI, navigation, theme and Android services only. Packages by feature (`game`, `daily`, `ranking`, `auth`, `profile`). Screens orchestrate local state and call `shared`; never business rules inline (§9).

---

## 6. Project specifics for the skills `[R-SKILL]`
> The `init-project-context`, `update-context` and `pre-commit` skills (`.agents/skills/`, same as the global ones) are generic and read this section before acting. `request-monitor` (`.agents/skills/request-monitor/`) watches the queues (§6.4).
> **Anchors the generic skills cite, translated here:** `[R-SYNC]` = §1.5 · `[R-DOC]` = §0.1 · `[R-MULTI]` not applicable (single session).

**ROADMAP map:** backlog table §3 · item details §8 · session rows: none (single session; §4 = open decisions) · queues §6 (`B`), §7 (`Q`) · release plan §2.

### 6.1 `init-project-context`
1. **Single session:** no tab label, no `sessions.json`/`locks.json`, no session table.
2. Besides the hot part of the 3 files, read `PROJECT_CONTEXT.md` §10.0 (selector index, `[HOT]`). Never read at startup: `LOGS.md`, `ROADMAP.md` §2/§7/§8 in full, `PROJECT_CONTEXT.md` §10.x.
3. **Queues, re-read on disk (`[R-REQRECEIVED]`, `[R-DBREQ]`, `[R-APPIUMREQ]`):** `Grep "Status:\*\* open\|in triage\|in progress"` in `ROADMAP.md` §6 (`B-NNN`) and §7 (`Q-NNN`) — every `open` item is triaged in this session (skill `request-monitor`); `db-save-the-stickman/.agents/ROADMAP.md` §5 (`F-NNN` I opened; the status is the db's); `appium-save-the-stickman/.agents/ROADMAP.md` §6 (`T-NNN` I requested; `failed`/`blocked` is my work). Check whether the `request-monitor` watch is armed; if not, arm it.
4. **Phone via `adb`, check only:** `adb devices -l` (public repo since 2026-12-20: serials and IPs stay out of it — `<a25-serial>` is the row with `model:SM_A256E`, `<poco-serial>` the one with `model:2412DPC0AG`); the operator's phone is the target of `[R-APK]` installs (since 2026-12-17 a Samsung Galaxy A25 (SM-A256E), Android 17, USB serial `<a25-serial>`, Wi-Fi `adb connect <phone-ip>:5555` after `adb tcpip 5555` over USB — mode resets on reboot; Samsung Auto Blocker off; shared with the suite, so `[R-SUITECHECK]` first. Was a POCO X7 Pro `<poco-serial>` until 2026-12-17). On failure, diagnose in one line and say what the operator must do (cable + `adb tcpip 5555`, or wireless debugging). Never install an APK or touch the device at this step; ignore the suite's emulator.
5. **Supabase `dev`, check only:** `curl -m 5 <SUPABASE_URL>/rest/v1/` with the anon key from Gradle properties (200/401 = reachable). Never print the key. Unreachable → say it; never change config.
6. **Compact report:** ✅ files and ranges read · 📌 current release (`ROADMAP.md` §1) and what is left in it · 🚨 titles of the `ROADMAP.md` §3 table (P0 first) · 📬 queues: `B`/`Q` open (triaged now), `F`/`T` pending, `failed` or `blocked`, monitor armed? · 📱 phone (serial, USB/Wi-Fi, or the reason and what to do) · 🌐 Supabase `dev` reachable? Close with *"Full context loaded and operating rules active. Ready for the next command."*
- §6.2–§6.4 live in the cold part: only their skill reads them.

---

<!-- end-hot -->

# On-demand sections (cold) — open through the Map; original numbering preserved

### 6.2 `update-context` (cold: read by the skill itself)
- **Residues of this project:** loose build logs in the root, UI dumps (`_dump*.xml`), ad hoc screenshots, `*.tmp`/`*.bak`/`*~`. Orphan processes (emulator, Gradle daemon started by me) count as residue.
- **`ROADMAP.md`:** `[x]` on a release item only with build + validation actually confirmed in the session; new item = row in table §3 + body in §8, stating which release (§2) it fits; `Q-NNN` handled becomes `done on YYYY-MM-DD — test requested: T-NNN` (archived to `LOGS.md` §1 after the suite's `Ack`, `[R-QUEUE]`); §1 updated if the current release changed.
- **`LOGS.md` §2:** one dated entry per session/block (root cause and final fix, no step by step). Before writing, `Grep` by date and IDs: complete the existing entry, never duplicate.
- **`AGENTS.md`:** a reusable technical lesson goes to the cold section of its topic (§8, §9.1, §10, §12, §13); only a rule that changes **every** turn enters §0. Trivial learning: discard.
- **`PROJECT_CONTEXT.md`:** only real structural changes (pinned dependency/version, new RPC, new screen in §10 with its row in the §10.0 index).
- Before closing: `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint` (once the Android project exists); `node .agents/lint-agents.js` green.

### 6.3 `pre-commit` (cold: read by the skill itself)
- **No multi-session coordination:** from the skill's step 1 only `git status`/`git diff` apply. If `git status` fails with "not a git repository", stop and ask.
- **Environment flags:** none fixed at commit time. Supabase URL/anon key come from the git-ignored `secrets.properties` (the operator fills it; `[R-IGNORE]` check before staging); `build/`, `.gradle/` never enter (`git add` by named file, never `git add -A`/`git add .`). No secret in the diff (`grep -rn "service_role\|sb_secret_"`).
- **Docs, besides the lint (`node .agents/lint-agents.js`, blocking):** `[R-README]` status (§11) on every commit; coherent queues — no `Q-NNN` `done` without its `T-NNN`, every app change announced with a `T-NNN` + APK (`[R-SUITECHECK]`); `PROJECT_CONTEXT.md` §10 in the same commit as any `testTag` change (`[R-SELECTOR]`).
- **Message:** `[R-COMMIT]`.
- **Branches:** the main branch is `main` and changes only through a pull request. A large feature (several items or sessions) gets one feature branch that collects the work; everything else is a short branch and its PR at once. Names: `<type>/<short-name>`.
- **Merge policy:** `auto-on-green` (operator, 2026-12-22): the agent merges when CI is green; a PR with no CI check waits for the operator.
- **Merge:** squash, with the PR title as the commit title, and the branch is deleted. Never merge a red PR, one in conflict or one with a pending review or question.
- **Approval:** commit **only with the operator's express approval** (`[R-COMMITOK]`): invoking this skill counts as approval for the commit it prepares, push, PR and merge included (`[R-PUSH]`).
- **Blocking checks:** `bash scripts/check-version.sh` OK (`[R-VERSION]`); docs lint green; `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest lint` green (once the Android project exists).

### 1.2.1 Measurement and diagnostic techniques `[R-DIAG]` (cold)
- (no lessons recorded yet — 1 line per lesson: symptom → cause → rule, date, `Q`/`T`/item ID)

### 1.7 Inspection tools `[R-TOOLS]`
| Tool | Use |
|---|---|
| `adb logcat -s Forca` | app log on the phone (Supabase calls + events, never body/token) |
| `adb shell run-as com.kal9941.forca.dev cat files/forca.log` | `dev` history file of the same lines, survives Logcat rotation |
| `scripts/listen-phone.sh` (R1) | keeps the filtered logcat recording to `logs-phone/phone.log`, reconnecting |
| `scripts/publish-apk.sh [--allow-dirty] [--release] T-NNN [T-MMM …]` (R1-07, 2026-12-13) | builds `devDebug` (`--release`: `devRelease` reduced by R8, debug key), copies it to the suite's `docs/apk/` (immutable name, range label for 3+ consecutive ids) and appends commit, changes and SHA-256 to `MANIFEST.md`; refuses unknown `T-NNN`, dirty tree, existing file; never calls `adb` (`[R-APK]`) |
| Supabase dashboard (dev) | RPC logs, auth users (schema and migrations: `db-save-the-stickman`) |
| Firebase MCP `crashlytics_*` (2026-12-14) | read/close crashes by app id (`dev` `1:623808745381:android:ae522151d4af8dd5e7a24c`); no key, uses the Firebase login; needs the Crashlytics API enabled (403 otherwise). Since 0.7.7.2 failed calls arrive as non-fatals, one issue per call and status: `crashlytics_get_report` `topIssues` with `issueErrorTypes: [NON_FATAL]` (read the `firebase://guides/crashlytics/reports` guide first); they upload on the next app start |
| Android Studio Layout Inspector · Appium Inspector · `uiautomator dump` | Compose tree; confirm a tag is visible as resource-id |
| `adb shell cmd locale set-app-locales <pkg> --user 0 --locales en` (2026-12-24, R6-09) | sets the app's language (Android 13+; `''` clears it). Without `--user 0` it did nothing; set right after an install, before the first open, it can be lost |
| `adb shell cmd alarm set-timezone <zone>` with `settings put global auto_time_zone 0` (2026-12-24) | checks local reset times; restore the zone and `auto_time_zone 1` |
| `adb shell cmd connectivity set-chain3-enabled true` + `set-package-networking-enabled false <pkg>` (2026-12-25) | cuts the network of one app only, so `adb` over Wi-Fi stays up; the app sees no network change, so what waits for the connection to return needs `svc wifi`/`svc data` over USB. Undo both after |
| `adb shell run-as <dev pkg> kill -9 <pid>` with the app in background (2026-12-25) | process death with the saved state kept, reopened by the launcher; `am kill` was ignored on the POCO. `am force-stop` drops the saved state |
| `run-as <dev pkg> cp -a shared_prefs prefs_backup` (2026-12-25) | keeps the phone's session before a check as a new guest; at the end force-stop, copy back, compare, delete. A check that skips the new guest acts on the account already signed in |
| Git Bash + `adb shell … /sdcard/…` (2026-12-14) | Git Bash rewrites `/sdcard/x` into a Windows path: the dump comes out empty. Prefix `export MSYS_NO_PATHCONV=1` (or run from PowerShell) |

### 2.3 Failure signatures (Grep the log/error)
| Symptom | Probable cause |
|---|---|
| (no signatures recorded yet) | |

### 3.7 Architecture and implementation lessons `[R-ARCH]`
| Layer / topic | Rule | Why |
|---|---|---|
| Compose slot parameters (`StandardDialog`) | the `content` slot stays the **last** parameter and callers pass slots by name; a new optional slot goes before it | 2026-12-14: `confirmSlot` added after `content` made the nickname dialog's trailing lambda (the field) replace the confirm button — "Salvar" vanished, no unit test caught it (operator report) |
| Controls swapped in place, without navigation (guide stages) | a guard on the old control is not enough: ignore taps for a moment after the swap (`TapGate`, 400 ms) | 2026-12-25 (R6-10): the second tap of a double tap pressed the next screen's button in the same spot |
| Claim noted on the device until the server answers (`WelcomeBonus`) | remember also who was already answered, retry when the connection returns, and cancel the call when its screen is left | 2026-12-25 (R6-10): the bonus was promised twice, came late, or came without a notice |
| Selector inventory (`SelectorInventoryTest`) | any string literal shaped `x_y` in `src/main` is read as a test tag: name non-tag keys without `_` (e.g. saved-state `rankingTab`) | 2026-12-14: key `"ranking_tab"` failed `everySourceTagIsInventoried` |
| Play Store links (`storeLinks`) | open `market://` with `setPackage("com.android.vending")`, web page as fallback | 2026-12-21 (R6-06): a bare `market://` opened Xiaomi's own store chooser (`com.xiaomi.mipicks`) on the POCO |
| Holding the app in one language (`LanguageHold.kt`) | override the configuration in `attachBaseContext` and in the worker's context; never save a per-app language to force it | 2026-12-24 (R6-09): a saved one comes after the first frame, misses a reminder sent before the first open and can erase the player's choice |
| Texts outside the activity (worker, notification) | `Context.inAppLanguage(...)`, never `applicationContext.getString` | 2026-12-24 (R6-09): before Android 13 the application context keeps the phone's language |
| New or changed text | the three `strings.xml` in the same change; `values` is English, `values-pt` the source | 2026-12-24 (R6-09): `StringsParityTest` fails on a missing name, placeholder or plural |
| Phone shared with the suite's session | tell that session before installing and when the phone is free; if texts or version look wrong, read `versionName` first | 2026-12-24: the suite reinstalled 0.10.0.1 in the middle of a check and the screens looked like a language bug |
| Phone checks after a suite run | the suite leaves the app signed in to its QA account (email/password, `qa_reset_player` points): read Settings before trusting what the phone shows, and restore the operator's Google account at the end | 2026-12-14: Ranking showed "Klismam" 99 pts (QA) beside kal_9 — read as a duplicate of the operator's account |

## 4. System heuristics `[R-UI]`
### 4.1 Game screen
- (no heuristics recorded yet)

## 5. Reports, build and diagnostics `[R-ERR]`
- CI: JUnit XML of the unit tests in the artifact `junit` (90 days) and as an Allure report on GitHub Pages (`scripts/allure-report.sh`, `scripts/publish-allure.sh`; branch `gh-pages`, never delete it: it holds the trend).
- Gradle reports in `*/build/reports/` (tests, lint); Logcat (tag `Forca`) for runtime; Supabase logs for RPC/RLS errors; the suite's evidence folder for `A-NNN`.

---

### 6.4 `request-monitor` (cold: read by the skill itself)
| Label | Direction | File (`ROADMAP.md` of…) | Prefixes | Statuses watched |
|---|---|---|---|---|
| incoming | db → here | `.agents/ROADMAP.md` §6 | `B` | `open,in-triage,acked` |
| incoming | suite → here | `.agents/ROADMAP.md` §7 | `Q` | `open,in-triage,acked` |
| results | here → db | `../db-save-the-stickman/.agents/ROADMAP.md` §5 | `F` | `done,refused` |
| results | here → suite | `../appium-save-the-stickman/.agents/ROADMAP.md` §6 | `T` | `passed,passed-partially,failed,blocked` |
- Specs: `"incoming|.agents/ROADMAP.md|B,Q|open,in-triage,acked" "results|../db-save-the-stickman/.agents/ROADMAP.md|F|done,refused" "results|../appium-save-the-stickman/.agents/ROADMAP.md|T|passed,passed-partially,failed,blocked"`.
- Handled on its own: a screen adjustment, a missing/wrong `testTag`, adopting a contract the db already delivered, a revalidation the app can do with its own code. Steps: `in triage` → read the real contract in `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 (needs the db → open an `F-NNN`, `[R-DBREQ]`, and leave the `Q` `in progress (awaits F-NNN)`) → implement with tests → gates green (`[R-GATES]`) → `[R-VERSION]` → `ROADMAP.md`/`PROJECT_CONTEXT.md` (§10 on a `testTag`, §8 on an RPC) → open the `T-NNN` and publish its APK (`[R-SUITEHANDOFF]`; a `Q` is `done` only with its `T` beside it).
- A `Q` that asks for something already planned → `refused: already planned in <ID> (ROADMAP.md §2)` (`[R-APPIUMREQ]` (6)); a conflict with `P0-01` → `refused` with the reason.
- `T` results: `passed` → note "validated by the suite on YYYY-MM-DD" on the originating item; `failed` → the cited `A-NNN` becomes a `Q-NNN` to triage; `blocked` → unblock what belongs to the app (tag, APK). `F` answered `done` → adopt it with the same steps.
- Always asks the operator: product/UX decision, conflict with a decision not reviewed, real ambiguity, or a change only a device not at hand can validate.
- Before installing on the device: `[R-SUITECHECK]`.

## 7. Public README standard `[R-README]`
> One standard for every repository of Kal9941 that uses ACF. Changing it means changing it in all of them in the same round, never in one alone. Delete this section only if the project has no public README. The "Project status" sync rule for this repository is §11.

- **Language:** English. A codebase in another language gets a one-line "Language Note" right after the summary line (here: UI text in pt-BR).
- **Title:** `# <emoji> <Project name> — <one-line scope>`. No version in the title: versions live in the Roadmap.
- **Badges** (`style=for-the-badge`, one per line, in this order): (1) live CI status, only when CI runs on hosted runners — never a static badge that looks like a status; (2) main tool with the version from the manifest; (3) language or runtime; (4) at most 2 differentiators (one with a test count has its `[R-COUNT]` anchor); (5) `AI Governance-ACF` last, linking to `#-ai-agent-governance-agents`.
- **Summary line** under the badges: `> **<N> tests** · <targets> · <one sentence of scope>`. N = canonical count (`PROJECT_CONTEXT.md` §1, `[R-COUNT]`); this line and the Test Distribution total carry the anchor (§1.8). Never "CI green" in text.
- **Sections, fixed order** (optional ones may be absent, never reordered): `⚡ Executive Summary` → `🔍 Code Tour` → `🏗️ Architecture` → `🧪 Test Distribution` → `🩺 Failure Diagnostics` (optional) → `⚙️ Getting Started` → `🔄 CI/CD` → `🤖 AI Agent Governance (`.agents/`)` → `🔮 Roadmap` (here: holds the "Project status" of §11) → `👤 Author`.
- **Executive Summary:** table `| Capability | Implementation | Result |`, 5 to 8 rows. Result = a measured fact whose source is in `.agents/` or in CI.
- **Tone:** facts over adjectives. Never "production-grade", "enterprise-grade", "state-of-the-art", "world-class", "comprehensive", "zero <x>", "self-healing", "ROI".
- **Author:** the same block, character for character, as the other repositories (copy from `playwright-e2e-suite/.agents/AGENTS.md` §7), then one license line matching `LICENSE`.
- **Privacy:** no real URL, host, credential or personal data, no screenshot with real data. Never the Supabase project URL or keys.

### 7.1 Status board `[R-CHECKLIST]`
When the operator asks for a "checklist", answer with **a single monospaced code block** in this format — two plain-text columns, done on the left and pending on the right, one line per release. No Markdown table (breaks in the terminal), no prose before the block.

**Sources, read on the spot (never from memory):** releases and items in `ROADMAP.md` §2; `Q-NNN` and their status in `ROADMAP.md` §7 (status belongs to this session); `T-NNN` in **`appium-save-the-stickman/.agents/ROADMAP.md` §6** (the suite gives the result); repository via `git status`/`git log`.

**Blocks, in this order:** `RELEASES` · `REQUESTS TO THE DB (F)` (status from `db-save-the-stickman/.agents/ROADMAP.md` §5) · `REQUESTS FROM THE DB (B)` · `REQUESTS FROM THE SUITE (Q)` · `TESTS REQUESTED FROM THE SUITE (T)` · `REPOSITORY`. Request blocks have two lines (`✅` done, `⏳` pending); in `T`, `✅` = `passed`, `⏳` = open, `failed`, `blocked` (with a short reason).

**Wording:** title `CHECKLIST · YYYY-MM-DD`; every release appears (finished ones included), items by name, comma-separated; empty column = `—`; blocker in parentheses `(awaits Q-003)`, `(operator decision)`; in `REPOSITORY`: `✅ committed up to <hash>` and `⏳ uncommitted: <what>` with file count; each item in up to three words; the whole board fits one screen.

```
CHECKLIST · 2026-12-11

RELEASES
                     ✅ DONE                                    ⏳ PENDING
 P0 Pre-code         requirements                               mockups, spec, plan
 R1 Core             —                                          bootstrap, schema, RPCs, game screen
 R2 Launch           —                                          login, daily word, rankings

REQUESTS FROM THE SUITE (Q)
 ✅ —
 ⏳ —

TESTS REQUESTED FROM THE SUITE (T)
 ✅ —
 ⏳ —

REPOSITORY
 ✅ committed up to —
 ⏳ uncommitted: .agents (8 files)
```

## 8. Mandatory app testability (implementation rule) `[R-SELECTOR]`
> Inherited from `prime-visita-3` (lessons measured there, 2026-10): the app is born automatable from the first Composable.

- **Every interactive or test-relevant element** (button, key, field, list row, tab, clickable icon, error/validation message, empty state, notice, the hangman figure state) **carries a stable automation id**, defined when the element is written — never added later on demand.
- **Naming:** `snake_case`, `<screen>_<type>_<name>` — e.g. `game_key_a`, `game_button_hint`, `game_text_word`, `game_text_errors_left`, `game_image_hangman`, `ranking_row_0`, `login_button_google`. The same entity on different screens never reuses an id — the screen prefix always distinguishes.
- **Compose:** `Modifier.testTag` alone does **not** reach the UiAutomator tree Appium reads; enable `semantics { testTagsAsResourceId = true }` at the root of `setContent {}`.
- **`clearAndSetSemantics {}` on a parent removes the tags of its children from the dump** (2026-12-21, `Q-008`): use it only on decorative content, and mark the tag as not in the dump in §10.
- **Every dialog/popup/bottom sheet needs its own `testTagsAsResourceId`**: `ModalBottomSheet`, `Dialog`, `Popup` render in a separate window and do not inherit it (real bug in prime-visita-3, 2026-10-10). Every new composable built on them applies it on its own content root.
- **Never overlay a tagged element with a same-size clickable sibling** (`Box(Modifier.matchParentSize().clickable {})`): the top node without a tag wins in the dump and the tag disappears. A "read-only, clickable" field is one single clickable node (`Surface(onClick = …)`) carrying the tag.
- **Game state for assertions:** errors left, revealed letters, used keys (enabled/disabled), score and level are exposed as tagged text/semantics nodes, never only as drawing.
- **Keyboard:** `adjustResize` on the Activity; IME handled once at the `NavHost` (`padding(padding).consumeWindowInsets(padding).imePadding()`); a text field inside a separate window (dialog/sheet) applies its own `.imePadding()` (nickname dialog in R2).
- **App log (`ForcaLog`, tag `Forca`):** one line per Supabase call (`rpc guess_letter -> 200 (115 ms)` or the error) and one per event: `event screen <Name>`, `event session restored|new_guest|qa_guest|qa_login|qa_login_failed|stored_unusable|failed|invalidated|stale_rejection` (a late 401 of a replaced session, ignored), `event account google|switch_account|confirm_switch <Outcome>`, `event account sign_out done|kept: <error>`, `event notice <kind> <text>`, `event settings dark_mode on|off`, `event guide step <n>|skipped|finished`, `event guide bonus granted|already|pending` (R6-10), `event game language pt|en|es` (each game started or resumed: the language of its word), `event app start <flavor> <version>`, `event app previous_crash <crash line>`; the Google sheet logs `google credential -> <kind> (<type>): <message>`. Unknown errors carry the class chain (`A < B`), never a message. **Never** body, token, key or the word.
  - `dev` also keeps every line in `files/forca.log` (+ `forca.log.1`, 256 KB each): `adb shell run-as com.kal9941.forca.dev cat files/forca.log`; an uncaught crash writes `crash <chain> at <app frame>` there and to `files/last_crash.txt`.
  - Firebase Crashlytics (project `salve-o-boneco`, active only when the git-ignored `androidApp/google-services.json` exists; `docs/FIREBASE_CRASHLYTICS_SETUP.md`) uploads it on the next start. Since 0.7.7.2 (`diagnostics/CrashlyticsReporter.kt`) every line is also a breadcrumb and every failed call except `offline` a non-fatal `CallFailure` (frame `supabase.<op>.<name>(<status>)`, custom key `flavor`). "Error on the phone" → read `logs-phone/phone.log` before guessing.
- **`catch` never swallows `CancellationException`**: every place that classifies an exception rethrows it first (prime-visita-3 `Q-003`).
- **One request in flight is guarded before any suspension** (2026-12-12, plan 2): the controller writes the pending state synchronously; `viewModelScope` (Main.immediate) runs a tap's `launch` up to that write, so a second tap hits the guard. Navigation to a screen that starts work uses `launchSingleTop` (double tap stacked two Games).
- **A screen leaves through its own entry only** (2026-12-14, R2 plan 3 review): an event that pops (`DailyExpired`, `LoginRequired`, Ranking `JF015`) can fire twice during the exit animation; pop only `if (nav.currentBackStackEntry?.id == entry.id)` and make the controller state terminal so a second tap sends nothing.
- **Static texts get ids too** (2026-12-12): titles, labels, row parts, dialog title/body (`StandardDialog` → `<prefix>_text_title`/`_text_body`). Audit: `uiautomator dump`, list nodes with `text`/`content-desc` and empty `resource-id`; the text inside a tagged button/key is fine.
- **Phone checks** (2026-12-12): empty dump or focus `NotificationShade` = screen locked/dozing → ask the operator to unlock; `svc power stayon true` while checking, `false` after. USB gone (`device not found`) → `adb connect <phone-ip>:5555` (POCO `<poco-serial>` was `<phone-ip>` on 2026-12-20; read it with `adb shell ip -f inet addr show wlan0`). Wi-Fi mode resets on reboot: cable + `adb -s <serial> tcpip 5555` + `adb connect`.
- **Lists that grow are `LazyColumn`**, never `Column` + `verticalScroll` (ranking). A row tag below the fold exists in the tree only after scrolling.
- **Chips in a `Row` wrap with `FlowRow`** (used keys, categories).
- **Auto-scroll is per event, not per key**: `bringIntoView` fired by a flag set by the event, never by `LaunchedEffect(key)` on first composition.
- **Emulator under load lies** (ANR with an idle main thread): poll with long sleeps and one dump, never dumps in a loop; check `loadavg` before blaming the app. **`adb shell input text` drops characters** in Compose fields: check the field value in the dump before concluding "truncated".
- **Emulator boots with timezone and DNS**: `emulator -avd <name> -timezone America/Sao_Paulo -dns-server 8.8.8.8,1.1.1.1` — the word of the day turns at 00:00 BRT. With phone and emulator connected, export `ANDROID_SERIAL` before any helper calling `adb` without `-s`.
- **Validation:** before declaring a new tag done, it must appear in a `getPageSource()`/`uiautomator dump` (or Appium Inspector) — through the suite's `T-NNN` when live validation is needed.
- **Live inventory:** `PROJECT_CONTEXT.md` §10 catalogs every tag by screen. Every tag written, renamed or removed updates it **in the same commit**. New screen = new §10 subsection + row in §10.0.
- **Inventory guard** (2026-12-13, plan 3): `SelectorInventoryTest` fails when a tag literal (known screen prefix, or a `<type>` second segment — list in the test) or a templated suffix (`"${prefix}_dialog"`, `"${tag}_label"`) is missing from §10. A new tag type (e.g. `field`) not in that list must be added there; a new screen prefix goes into its `screens` list.

## 9. Design decoupling (implementation rule)
> The mockups (`ROADMAP.md` `P0-02`) define the first look; a later redesign must stay cheap, so logic never depends on how a screen looks.

- **No screen writes raw color, font or spacing.** Always `MaterialTheme.colorScheme.*`/`MaterialTheme.typography.*` (raw `Color(0x…)` only in `ui/theme/Color.kt`) and `Spacing.*` (`ui/theme/Spacing.kt`, never raw `.dp` for margin/padding).
- **Business logic never lives in the UI layer.** Validation, Supabase calls, models, game rules — all in `shared`; `ui/screens/*.kt` only orchestrates local state.
- **Layout is the only level that changes with a redesign**, contained in the screen's composable.

### 9.1 Standard UI components
- Every screen uses `ui/components/Standards.kt`: `PrimaryButton` (one main action per screen, filled, full width, spinner), `SecondaryButton` (outline), `DangerButton` (outline + red text; destructive is never filled), `StandardDialog` (every yes/no; tags `<prefix>_dialog`/`_button_confirm`/`_button_cancel`; `confirmDanger` fills a destructive confirm with the error color; long labels stack through `stackDialogActions`), `GoogleButton` (outline + Google "G" mark; `googleMark = false` = the same button without the mark for the Home "Entrar" that opens the login dialog, the only sign-in button, R2), `TextInput` (full width, support text), plus the game-specific `LetterKey`, `HangmanFigure`, `HintCard`. Settings (R2) keeps its two rows private (`DarkModeRow` over a Material `Switch`, `AccountButton`): they exist only there.
- **Confirmations and notices:** every action that changes state ends with one friendly notice (`Notices.success/info/offline/error`, `ui/components/Notices.kt`), coming from the app root. Error always "Não deu pra <ação>: <motivo>."; no internet, the offline notice. **Catalog of every user message in `docs/USER_MESSAGES.md`** — a new action updates it in the same commit.
- **Loading indicator:** never a loose `CircularProgressIndicator` — `LoadingScreen(tag)` (drawn by the navigation root at one fixed point), `LoadingSection(tag)`, `LoadingButton(tag)`.
- Forbidden: a loose `AlertDialog`/`Dialog`/`Button` with an invented tag when a standard component covers the case.

## 10. Integration with the database and the Appium suite (implementation rule)
- **Never assume a contract — read `db-save-the-stickman/.agents/PROJECT_CONTEXT.md` §8 and the migration in `db-save-the-stickman/supabase/migrations/` before writing the `@Serializable` model or repository** (field names, types, enum values, `errcode`s exactly). The db repo is the source of truth; this repo's `PROJECT_CONTEXT.md` §8 only records which RPCs the app calls and where.
- **`[R-DBREQ]` — everything the app needs from the database becomes an `F-NNN` in `db-save-the-stickman/.agents/ROADMAP.md` §5** (format there: ID, date/origin with the screen, type, request with the RPC/table, status `open`), opened immediately without asking. The db's session triages and closes it; I never edit the status of an item it triaged — I comment. While the request is `open`, the app may use a mock **only** with the `F-NNN` cited in the mock's comment (removal condition = request `done`). A "missing field" request is only opened after confirming the field really does not exist.
- **Queue pairs (prefix = origin → receiver, queue in the receiver):** `F-NNN` app → db (db §5) · `B-NNN` db → app (`ROADMAP.md` §6 here) · `Q-NNN` suite → app (§7 here) · `T-NNN` app → suite (suite §6) · `S-NNN` suite → db (db §6, test data — not this repo).
- **`[R-REQRECEIVED]`** — requests the database opens in `ROADMAP.md` §6 (`B-NNN`) and the Appium suite opens in §7 (`Q-NNN`) are triaged by this session at the start of any session/turn: every `open` item gets a status. What is accepted becomes an item in the right release (`ROADMAP.md` §2) referencing the `B`/`Q-NNN`; when implemented, it becomes `done` pointing to `LOGS.md` §2. A request contradicting a decision already taken (`ROADMAP.md` `P0-01`) is `refused` with the reason.
- **`[R-APPIUMREQ]` — the Appium suite tests the app.** Two queues, each **in the receiver**: `Q-NNN` = suite → app, lives in `ROADMAP.md` §7; `T-NNN` = app → suite ("test request"), lives in `appium-save-the-stickman/.agents/ROADMAP.md` §6. `A-NNN` is a suite finding, not a request. Rules:
  - (1) an `open` `Q-NNN` is triaged on the spot; what the app solves is implemented, closed and becomes a `T-NNN`.
  - (2) Every closed `Q-NNN` cites its `T-NNN`; `T-NNN` + APK are only born from a request (`Q`) or when the operator asks. **`[R-APKUPDATE]`** (operator, 2026-12-13): every update that adds a feature or permission at the suite's or the operator's request **always** ships a published APK with its `T-NNN`, and the suite installs it (`adb install -r -d`) before validating; the suite was told in `T-002`.
  - (3) `T-NNN` format (there): ID, date/origin (`Q-NNN`/commit), what changed, **what to validate** (screen, tags from `PROJECT_CONTEXT.md` §10, expected scenario), status `open` → `running` → `passed`/`failed (A-NNN)`/`blocked: reason` — the status belongs to the suite; I never edit a `T-NNN` it has triaged.
  - (4) A `failed` `T-NNN` with `A-NNN` is app work: it becomes a `Q-NNN` (if the suite has not opened one) and follows the flow.
  - (5) I only check what the build proves (compiles, unit tests); I do **not** validate end-to-end flows by hand on the emulator — I request them with a `T-NNN`. In `appium-save-the-stickman` I only write the `T-NNN` I open, always additive.
  - (6) **A `Q-NNN` asking for something already planned is not handled** (operator, 2026-12-12): a feature/screen/item that exists in `ROADMAP.md` §2/§3 not yet delivered (e.g. login, ranking, word of the day) becomes `refused: already planned in <ID> (ROADMAP.md §2)` — it arrives with its release, never pulled forward by the suite. Only defects/testability of what is already delivered are handled.
- **`[R-APK]` test APK:** every `T-NNN` that asks to validate a build ships with an APK published by `scripts/publish-apk.sh T-NNN[+T-MMM|T-AAA..T-ZZZ]` into **`appium-save-the-stickman/docs/apk/`** (the suite's folder; the `.apk` never enters git) as `T-NNN_YYYYMMDD-HHmm.apk` — **immutable**, `devDebug` signed like the installed app (the suite installs over it with `adb install -r -d`), citing only `T-NNN` that **already exist** (open the `T-NNN` before publishing); 3+ consecutive requests are compacted into a range; the trail (commit, changes, SHA-256) goes to `docs/apk/MANIFEST.md` there. The suite reads only that folder, never Gradle's `build/outputs`. **My Gradle builds go only to the operator's phone** (`adb -s <serial> install -r …`) — the phone is a Samsung Galaxy A25 (Android 17), USB serial `<a25-serial>`, also on Wi-Fi as `<phone-ip>:5555` (since 2026-12-17; the POCO X7 Pro before), never to the suite's emulator: installing there mid-scenario breaks its test.
- **Reduced build for the suite** (2026-12-21, `T-035`): only on the operator's request, `scripts/publish-apk.sh --release T-NNN`. The suite installs the newest APK by default, so publish a `devDebug` one right after; `run-as` (and `files/forca.log`) does not work on it.
- **Stop the daemons after a build round** (2026-12-20, `Q-005`): the PC is shared with the suite; after publishing an APK (or the last build of the turn) run `./gradlew --stop` (stops Gradle + Kotlin daemons), or build with `--no-daemon` when only one APK is expected. No idle `java.exe` of mine left behind.
- **Local APK for the operator** (2026-12-12): asked "an APK of the current version" with no `T-NNN` → `assembleDevDebug` copied to this repo's `docs/apk/forca-dev_<commit>_<YYYYMMDD-HHmm>.apk` (git-ignored by `*.apk`), no `T-NNN`, no install.
- **Queue entry format (§7 here, §6 there):** `- **ID:** \`Q-001\`` · `- **Date / origin:**` · `- **Request:**` (or `**What changed:**`) · `- **Validate:**` (T only) · `- **Status:** open | in triage | in progress | done on YYYY-MM-DD (… ) | refused: reason` (T: `passed | failed (A-NNN) | blocked: reason`) · `- **Ack:** YYYY-MM-DD` (by the requester, `[R-QUEUE]`). The `request-monitor` skill parses these lines.

## 11. `README.md` — project status sync `[R-README]` (status)
The README `🔮 Roadmap` section lists every release as a checkbox (`* [x]`/`* [ ]` **Rn — Name:** one line of scope), with the current release broken into its plans as nested checkboxes (playwright-e2e-suite format, operator 2026-12-12), summarized from `ROADMAP.md` §1–§2 — **without** selector detail, test counts or history; a blocker goes in italics after the item. **Checked before every commit (§0):** read the whole block and cross it with what the block of work finished (release items `[x]`, `Q-NNN` `done`). A finished release/plan cannot stay `[ ]`; a new blocker the operator must see (open decision, external dependency) is named on its item. Never depend on the operator asking "update the readme first".

## 12. Editing `.agents/*.md`, `README.md` and `docs/*.md` by tool (operational rule)
- Files are UTF-8 **with LF**. Never edit with `perl -0pi` reading an insertion block via `open(..., "<:encoding(UTF-8)")` (double-encodes accents into mojibake). Byte-wise `perl -0pi` with literal pattern/replacement is safe.
- Large insertion in PowerShell: `[IO.File]::ReadAllText/WriteAllText` with `New-Object System.Text.UTF8Encoding($false)`, normalizing `\r\n` → `\n` before matching the anchor, never writing empty text (check `IsNullOrEmpty`). Anchors/text containing a backtick only in **single quotes**. Do not name a function `R` (alias of `Invoke-History`).
- After any automated edit: `grep -c 'Ã'` on the touched files (legit only in uppercase pt-BR words like "NÃO") and `git diff --stat` with a plausible line count — a diff the size of the file = corruption, restore and redo.
- `rm` in shell never with a raw `"$VAR"/...`: use `"${VAR:?}"` or a literal absolute path.
- `git checkout --` on a file with `autocrlf` brings CRLF back: normalize to LF when re-editing.

## 13. UI standard `[R-UISTD]`
> Every screen, dialog, button and transition is born in this standard — check **before** declaring the work done. Values marked (P0-02) are fixed by the approved mockups.

| Element | Standard |
|---|---|
| Screen transition | Only `navigation/Transitions.kt` (via `NavHost`): open = slide from the right (150 ms, `FastOutSlowInEasing`) with the previous one receding 1/4 and fading; back = exact inverse. No route defines its own transition. The screen is born already with its data when it has it, never empty waiting for a `LaunchedEffect`. |
| Yes/no decision, one-button notice | `StandardDialog` (`showCancel = false` for "OK" only); text scrolls and the actions stay above the keyboard (0.10.0.1). |
| Buttons — types and heights | Only those in `Standards.kt`: `PrimaryButton` (full width, `Buttons.height` 54 dp, never a loose Material `Button`), `SecondaryButton`, `DangerButton`, `CompactButton` (48 dp), `TextButtonStd` (`loading`: spinner `<tag>_loading`, taps ignored — R2-05; `externalLabel`: underlined with the "opens outside" icon, for a link that leaves the app through `openUrl`, R6-03) (inline action), `DialogActions` (dialog pills, 48 dp; side by side only with labels up to 12 characters × system font scale, otherwise STACKED full width, main action on top). Heights only through `Buttons.*`. Label always `labelLarge`. |
| Button labels (pt-BR) | **Sentence case in the source** ("Jogar agora", never "Jogar Agora"); **infinitive verb**, no final period or article; verb + object when the screen has more than one action ("Usar dica", "Ver ranking"), verb only when obvious in a dialog ("Sair", "Apagar"). **In progress** = gerund + "…" (one character) on the button itself ("Entrando…"). Destructive confirm repeats the verb of the button that opened it ("Apagar conta"), never "Confirmar …". Decision dialogs: question title + pair, safe button on the left in outline — "Desistir da palavra?" Desistir/Continuar · "Apagar sua conta?" Apagar conta/Manter · "Usar uma dica por 5 pontos?" Usar dica/Agora não · informative only "OK". |
| Action confirmation (success, error, offline, info) | `Notices` (colored strip at the top, below the status bar), text in `docs/USER_MESSAGES.md`. |
| Loading | `LoadingScreen`/`LoadingSection`/`LoadingButton`, immediate (no 1 s delay); a screen with data in memory is born with it. |
| Cards and list items | `StandardCard` and `CardItem`; never a loose `Card`. Ranking rows in `LazyColumn`. |
| Screen size and orientation (D-53, D-54) | Portrait only. `ui/theme/UiScale.kt` fits the whole UI to the screen (base 1220×2712 px at 520 dpi = operator's Xiaomi); write layouts in plain dp for that screen, never per-device sizes. Check new screens with `adb shell wm size` / `wm density` (e.g. 720x1520@320, 1080x1920@420) and reset both after; long screens may scroll. |
| Colors and text | Theme tokens only (`MaterialTheme.colorScheme`, brand colors in `ui/theme/Color.kt`) and `MaterialTheme.typography`; no `Color(0x…)`, `fontSize` or `FontWeight` loose in screens. Only the styles defined in `ForcaTypography`: any other one (`headlineMedium`, `titleSmall`) falls back to Roboto (2026-12-25). Destructive = brand red. Text never in a color under 4.5:1 contrast on its background. |
| Errors (server, network or app) | Every error **becomes a notice** (`Notices.error`) and is logged (Logcat `Forca`, never token/word). No exception closes the app. |
| Light and dark theme | Follows the app's "Modo escuro" setting, never the phone's, status bar icons included (`applySystemBars`, 0.9.2.1); every new element is checked in both themes (P0-02 palette). |
| Touch target | Every clickable ≥ 48 dp, keyboard keys included; a repeated button in a list carries the item name in its `contentDescription`. |
| Automation id | `[R-SELECTOR]` (§8). |
| Word of the day (R2 plan 3) | `DailyBadge(tag)` (`ui/components/DailyBadge.kt`): the "Palavra do dia · ×2" pill on the daily Game and Result; Home card in `ui/screens/home/DailyCard.kt` (one clickable `Surface` per state, dashed + lock for guests); warm tint only via `ForcaThemeExt.colors.dailyContainer` (text on it: `points`). |
| Offline practice (R3-01) | `PracticeBadge(tag)` (`ui/components/PracticeBadge.kt`): the "Treino · sem pontos" pill on the practice Game and Result (`currentTint` fill, `primary` border); the practice Result reuses `StandardCard`/`ScoreRow` and an `OnlineCard` like the daily `PlaceCard` |
| Game elements (plan 2) | `LetterKeyboard` (7-column A–Z, `GameDims.keyHeight` 50 dp, hit/miss colors from `ForcaColors.key*`, miss struck through), `MaskedWord` (slots sized to fit, underline per hidden letter, screen-reader text "Palavra: …"), `LivesRow` (errors left as dots), `HangmanFigure`. |
| Text fields (R5-03) | `TextInput` only: `secret = true` for passwords (hidden, eye button `<tag>_toggle` "Mostrar senha"/"Ocultar senha"); `keyboardType` for email; `messagePrefix` when one screen has several fields (`email_password` → `email_password_text_error`). 6-digit codes: `CodeInput` (`ui/components/CodeInput.kt`, six 44×56 dp boxes over one numeric field, digits only, paste works, error `<tag>_error`). |
| A second dialog action (R5-03) | `StandardDialog(extraSlot = …)`: between confirm and cancel, actions stacked (login dialog "Entrar com email"). |
| Options of a list item (R6-08) | "⋮" `IconButton` at the end of the row (48 dp, own semantics node, item name in the `contentDescription`) → bottom sheet with one bordered action per option (`PlayerAction` in `PlayerSheet.kt`: icon, title, one-line detail; destructive = `error` color); a destructive one asks in a `StandardDialog`. |
| Guided first game (R6-10) | `GuideBalloon` (what the stickman says: `currentTint` fill, `primary` border, ink shadow; a pane for the screen reader; optional step, "Pular" and one button) and `GuideArrow` (48 dp, `ForcaColors.guideArrow`, swings 10 dp, still when `reducedMotion()`, never catches touches), placed by measuring the control. `GameScreen(guide = …)` and `RankingScreen(guide = …)` take them; absent = the normal screen. |
| Two-tab switch inside a screen (R5-03) | The pill tabs of `EmailScreen` (`selectable` with `Role.Tab`, selected = filled `onSurface`); reuse it before inventing another. |

When an element fits no row above: create the standard component in `ui/components/` and add the row here, in the same commit.
