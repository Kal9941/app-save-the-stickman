# R5 Plan 1 — Nickname filter + release bookkeeping Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Open release R5 Improvements in the docs and get a stronger, leetspeak-aware nickname filter from the db, validated by the suite.

**Architecture:** The filter lives only in `bd-jogo-forca` (`set_nickname`, `private.blocked_terms`); the app already maps `JF014` to "Esse apelido não é permitido. Escolha outro." This repo opens the request (`F-010`), adopts the result and asks the suite to validate (`T-015`, no new APK).

**Tech Stack:** ACF docs (`.agents/`), Supabase/Postgres (db repo), WebdriverIO + Cucumber suite.

**Spec:** `docs/superpowers/specs/2026-12-17-r5-improvements-design.md` (part 1 and "Release bookkeeping").

## Global Constraints
- Docs in English, UTF-8 with LF; `node .agents/lint-agents.js` green after every docs edit.
- No commit or push without the operator's approval for that commit (`[R-COMMITOK]`); approval includes `git push origin master` (`[R-PUSH]`).
- `[R-DBREQ]`: the db request is opened without asking, in `bd-jogo-forca/.agents/ROADMAP.md` §5, next free ID `F-010`.
- No app code change in this plan → no version bump, no APK (`scripts/check-version.sh` must say "no APK change").
- Release IDs: R5 Improvements = `R5-01` nickname filter, `R5-02` daily reminder, `R5-03` email + password; the Play launch items become `R6-01`…`R6-06`.

## Review Focus
- A nickname that is an ordinary name containing a blocked substring (false hit) must still be accepted → `F-010` asks for a pgTAP list of ordinary names that pass.
- Digit/symbol variants (`p0rr4`, `c4r4lh0`) and repeated letters (`porrrra`) must be refused → `F-010` asks pgTAP per variant.
- Variants hidden by `.`/`_` (`p.o.r.r.a`) must stay refused (existing behavior) → kept in `F-010`'s pgTAP list.
- The app must show the same refusal notice for every refused variant → `T-015` scenario asserts `nickname_error_not_allowed` text for two variants.
- An already-saved nickname must keep working (no re-check) → `F-010` states it; `T-015` does not touch existing nicknames.

---

### Task 1: Release bookkeeping (R5 Improvements, Play → R6)

**Files:**
- Modify: `.agents/ROADMAP.md` (§1, §2, §3 table, §8 bodies, `P0-01` decisions)
- Modify: `README.md` (`🔮 Roadmap`)

- [ ] **Step 1:** In `ROADMAP.md` rename every Play item `R5-0N` → `R6-0N` (§2 block title "R6 — Play Store launch (last release, D-33)", §3 rows, §8 headings `#### R6-0N`, D-37/D-38 references). Check: `grep -n "R5-0[4-6]" .agents/ROADMAP.md` returns nothing.
- [ ] **Step 2:** Add §2 block "### R5 — Improvements (before the Play launch)" with `- [ ] Nickname filter (`R5-01`) · Daily reminder (`R5-02`) · Email + password (`R5-03`)`; add the three §3 rows (summaries from the spec's Goals) and §8 bodies of ≤ 3 lines each pointing to the spec.
- [ ] **Step 3:** Record in `P0-01`: D-39 nickname filter (db-only, leetspeak map, bigger list), D-40 daily reminder (9:00 WorkManager, logged-in only, skip when played, Settings toggle), D-41 email + password (linked to the guest, 6-digit code, two tabs, operator configures SMTP) — operator, 2026-12-17.
- [ ] **Step 4:** §1 "Current release" → R5 Improvements, 0 of 3; "Resume here" → plan 1 (`F-010`). README Roadmap: add `* [ ] **R5 — Improvements:** …` and rename the Play line to R6.
- [ ] **Step 5:** Run `node .agents/lint-agents.js` → `✅ docs:lint OK`; `grep -c 'Ã' .agents/ROADMAP.md README.md` unchanged from before (2 and 0).

### Task 2: Open `F-010` in the db

**Files:**
- Modify: `../bd-jogo-forca/.agents/ROADMAP.md` §5 (append the block; touch nothing else)
- Modify: `.agents/ROADMAP.md` §1 queues line (`F-010` open)

- [ ] **Step 1:** Append the block in the §5 format (`ID`, `Date / origin`, `Request`, `Status: open`):
  - origin: 2026-12-17 · app R5-01 (operator decision D-39, spec path above).
  - request: in `set_nickname`, after the existing normalization (lowercase, no accents, `.`/`_` removed) apply `0→o 1→i 3→e 4→a 5→s 7→t` and collapse runs of the same letter before matching `private.blocked_terms`; grow the list with pt-BR insults/sexual terms, slurs and prejudice terms (race, gender, sexuality, religion, disability) and common English profanity; length ≥ 4 stays the false-hit guard (shorter terms only as whole-nickname matches, db's call); existing nicknames are not re-checked; same `JF014`.
  - pgTAP: each variant refused (`p0rr4`, `porrrra`, `p.o.r.r.a`, one English term), a list of ordinary pt-BR names accepted; then close with the contract note (no app-visible change expected).
- [ ] **Step 2:** Update this repo's §1 queues line: `F-NNN` (db §5): `F-010` open (R5-01).
- [ ] **Step 3:** Lint green; ask the operator to approve the commit of Task 1 + Task 2 docs in this repo (the db file is committed by the db's session).

### Task 3: Adopt `F-010` and ask the suite (`T-015`)

Runs when the monitor reports `F-010:done`.

**Files:**
- Modify: `../bd-jogo-forca/.agents/ROADMAP.md` (only `- **Ack:** YYYY-MM-DD` on `F-010`)
- Modify: `../appium-jogo-forca/.agents/ROADMAP.md` §6 (append `T-015`)
- Modify: `.agents/ROADMAP.md`, `.agents/LOGS.md`, `README.md`

- [ ] **Step 1:** Read the `F-010` block and `bd-jogo-forca/.agents/PROJECT_CONTEXT.md` §8 `set_nickname`; confirm the error is still `JF014` (if it changed, stop: it becomes an app task with `[R-TDD]` and a version bump).
- [ ] **Step 2:** Append `T-015`: what changed (db filter, app unchanged, APK `T-014_20261215-0130.apk` 0.5.1.1 stays valid); validate: logged-in QA account opens the nickname dialog (Settings → `settings_button_nickname`), types `p0rr4` and then `porrrra` → each time the dialog stays open with the error "Esse apelido não é permitido. Escolha outro."; then an ordinary nickname is saved. Impact analysis: grep the suite's `tests/features` and `tests/steps` for `nickname_` and list the scenarios to re-run.
- [ ] **Step 3:** Add `- **Ack:**` to `F-010`; this repo's §1 queues: `F-010` done + acked, `T-015` open.
- [ ] **Step 4:** When `T-015` passes: `R5-01` leaves the §3 table, `[x]` in §2, ≤ 3 lines in `LOGS.md` §2; Ack on `T-015`; lint green; ask the operator to approve the commit.
