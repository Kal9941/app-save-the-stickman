---
name: "monitor-pedidos"
description: "Watches in real time the requests to the app — from the database (B-NNN, .agents/ROADMAP.md §6) and from the Appium suite (Q-NNN, §7) — and the answers to the app's requests (F-NNN in the db, T-NNN results in the suite); handles on its own those that need no operator decision and renews every 30 min until the operator stops it"
---

> **Local skill** (adapted from `prime-visita-3`, 2026-12-11). Code/test rules, `[R-REQRECEIVED]`, `[R-APPIUMREQ]`, `[R-APK]`
> and the commit rule live in `.agents/AGENTS.md` — single source, not repeated here. This skill only describes the watch and the
> automatic handling. Sibling skills: `bd-jogo-forca/.claude/skills/monitor-pedidos` (`F`/`S`) and `appium-jogo-forca/.claude/skills/monitor-pedidos` (`T`).

Watches **four** queues and **handles on its own** what does not depend on an operator decision; **renews itself** until the operator says stop:

| Prefix | Direction | Where it lives | What the watch does |
|---|---|---|---|
| `B-NNN` | database → app | `.agents/ROADMAP.md` §6 | warns about a new `open`/`in triage` item |
| `Q-NNN` | Appium suite → app | `.agents/ROADMAP.md` §7 | warns about a new `open`/`in triage` item |
| `F-NNN` | app → database | `bd-jogo-forca/.agents/ROADMAP.md` §5 | warns when the db closes (`done`/`refused`) a request I opened |
| `T-NNN` | app → Appium suite | `appium-jogo-forca/.agents/ROADMAP.md` §6 | warns about the **result** (`passed`/`failed`/`blocked`) of a test I requested |

The Appium suite tests the app: I implement and check what the build proves (compiles, unit tests) and **request** live validation
with a `T-NNN` — I do not validate flows by hand on the emulator.

## 1. Arm the watch

If a request monitor is already active in this session, do not open another — say which task is running.
Otherwise call `Monitor` with **`timeout_ms: 1800000`** (30 min, the maximum) and this command (poll every **10 s**):

```bash
f="C:/Projetos/app-jogo-forca/.agents/ROADMAP.md"
g="C:/Projetos/appium-jogo-forca/.agents/ROADMAP.md"
d="C:/Projetos/bd-jogo-forca/.agents/ROADMAP.md"
opened() { awk '/^- \*\*ID:\*\* `[A-Z]-[0-9]+`/{match($0,/[A-Z]-[0-9]+/);id=substr($0,RSTART,RLENGTH)} /^- \*\*Status:\*\*[[:space:]]*(open|in triage)/{if(id~/^[BQ]-/)print id}' "$f" 2>/dev/null | sort -u; }
results() { { awk '/^- \*\*ID:\*\* `[A-Z]-[0-9]+`/{match($0,/[A-Z]-[0-9]+/);id=substr($0,RSTART,RLENGTH)} /^- \*\*Status:\*\*[[:space:]]*(passed|failed|blocked)/{s=$3; gsub(/[:,]/,"",s); if(s=="passed" && $4=="partially") s="passed-partially"; if(id~/^T-/)print id ":" s}' "$g" 2>/dev/null; awk '/^- \*\*ID:\*\* `[A-Z]-[0-9]+`/{match($0,/[A-Z]-[0-9]+/);id=substr($0,RSTART,RLENGTH)} /^- \*\*Status:\*\*[[:space:]]*(done|refused)/{s=$3; gsub(/[:,]/,"",s); if(id~/^F-/)print id ":" s}' "$d" 2>/dev/null; } | sort -u; }
prev=$(opened); prevr=$(results)
echo "WATCH ACTIVE — open/in triage now: ${prev:-none} | suite results: ${prevr:-none}" | tr '\n' ' '; echo
while true; do
  sleep 10
  cur=$(opened)
  new=$(comm -13 <(echo "$prev") <(echo "$cur") | grep -v '^$' | tr '\n' ' ')
  [ -n "$new" ] && echo "REQUEST TO THE APP OPENED: $new"
  [ -n "$cur" ] && prev=$cur   # empty read (file being rewritten by the other session) does not reset the base
  curr=$(results)
  newr=$(comm -13 <(echo "$prevr") <(echo "$curr") | grep -v '^$' | tr '\n' ' ')
  [ -n "$newr" ] && echo "SUITE RESULT: $newr"
  [ -n "$curr" ] && prevr=$curr
done
```

`description`: "Q requests to the app and T results from the suite (poll 10s)". The first line lists what is already open —
**it is work to triage now**, not just information (covers what arrived between two renewals).

## 2. Automatic renewal (mandatory)

Every monitor expires in 30 min. When `Monitor expired after 30m` arrives, **re-arm immediately, without asking**, with the same
command and `timeout_ms`, and say in one line that it was renewed. **Stop renewing** only when the operator asks ("encerra a escuta",
"para o monitor") — then `TaskStop` the current task and confirm. **Stopping is always manual**; never stop on my own, not for
inactivity, not after finishing a request.

## 3. Handle each request (on each event and on each initial line with open items)

Read the `B-NNN` (§6) or `Q-NNN` (§7) block in `.agents/ROADMAP.md` and decide. An `F-NNN` answered `done` → adopt it in the app (same steps); `refused` → read the reason and ask the operator if it changes scope:

**Handles on its own** (triage → implement → close, in the same turn) when **all** conditions hold:
- it is a screen adjustment, a missing/wrong `testTag`, adopting a contract the db already delivered, a revalidation or a confirmation the app can
  do with its own code and migrations;
- it does not contradict a decision already taken (`ROADMAP.md` §8 `P0-01`) — if it does, it is `refused` with the reason, also automatic;
- a `Q-NNN` that asks for something **already planned** and not yet delivered (`ROADMAP.md` §2/§3) is not handled: `refused: already planned in <ID> (ROADMAP.md §2)`, also automatic (`AGENTS.md` §10 `[R-APPIUMREQ]` (6));
- it needs no product/UX decision nor a choice between alternatives with different costs;
- it does not depend on a credential, account, store/publication or external action that does not exist yet.

Steps: (1) mark `in triage` with the plan; (2) read the real contract in `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8 before touching anything (never from
memory); if the app needs something from the db, open an `F-NNN` on the spot (`[R-DBREQ]`) and leave the `Q` `in progress (awaits F-NNN)`; (3) implement with the project's tests; (4) run the gates in `.agents/AGENTS.md` (build and tests) until green; (5) update
`ROADMAP.md` (item in the right release with the `Q-NNN` reference, request → `done` pointing to the `LOGS.md` §2 entry),
`PROJECT_CONTEXT.md` (§10 if a `testTag` changed, §8 if an RPC changed) and whatever else the commit rule requires; (6) **open the
test request** `T-NNN` in `appium-jogo-forca/.agents/ROADMAP.md` §6 (its format) asking to revalidate what changed, publish the APK
(`[R-APK]`) and cite it in the item (`Q-NNN` only becomes `done` with the `T-NNN` beside it); (7) summarize what was done and what
could **not** be validated.

**`T-NNN` result** (`SUITE RESULT: T-…:passed|passed-partially|failed|blocked`; only plain `passed` is green — otherwise read the block
and handle what is left): read the block in `appium-jogo-forca/.agents/ROADMAP.md` §6. `passed` → note it on the originating
`Q-NNN`/`LOGS.md` §2 entry ("validated by the suite on YYYY-MM-DD"). `failed` → the `A-NNN` cited there is my work: triage it as a new
`Q-NNN` (open one referencing the `A-NNN` if the suite has not). `blocked` → read the reason and unblock what belongs to the app
(e.g. missing `testTag`, missing APK).
Once a closed `T`/`F` result is handled, add `- **Ack:** YYYY-MM-DD` to its block in the other repository (`[R-QUEUE]`): that is what lets its owner archive it. My own closed `B`/`Q` items with an `Ack` leave §6/§7 for 1 line in `LOGS.md` §1.

**Does not handle — stops and asks the operator** (`AskUserQuestion`, objective options, my recommendation first) when any condition
above fails: product/UX decision, conflict with a decision the operator has not reviewed, real ambiguity, or a change that can only be
validated on a device not at hand and whose error would be expensive. Leave the item `in triage` with **the question recorded in the
block itself** and keep watching — the request never sits in silence.

## 4. Limits that always apply (even in automatic mode)

- **Never** `git commit`/`push`/branch/PR on my own: commit only when the operator asks — work stays in the working tree and the
  summary says what is ready to commit. Edit only the files the request requires; never revert, reformat or "clean" what is not mine.
- Never edit the status of an item the other session already triaged; comment on it. In `appium-jogo-forca` I only write the `T-NNN`
  **I** open (and read the rest), always additive and pinpoint.
- Never print or commit a secret (Supabase keys included).
- Report faithfully: a red gate, a validation that could not be done (no emulator/device, Supabase unreachable) or a skipped step goes
  in the summary, never omitted — `done` in the roadmap says "validated only up to X" when that is the case.
- Requests arriving together: handle in ID order, one at a time, each with its gates.
