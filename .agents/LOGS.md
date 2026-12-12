# LOGS.md — Validation and Delivery Changelog · app-jogo-forca

> **Write-only:** never read at session start; look up by `Grep` of issue, PR, identifier (`P0-01`, `start_game`, `game_key_a`) or date. Writing rules in `AGENTS.md` §0.1 `[R-DOC]` and §6.2.
> **Read triggers (`AGENTS.md` Map):** (1) operator cited an issue/PR → `Grep` the number before acting: already validated? partially covered? (2) `[F-CREATE]` step 1 → something removed/discarded on purpose is not recreated; (3) an item documented as validated is breaking → on what date and how it was validated, with what caveat; (4) question about what was done in an issue/session; (5) `update-context` before writing → complete the existing entry, do not duplicate it.

## 1. Validations and increments
> One line per event, most recent first: `- <YYYY-MM-DD> (<session>) · <file/identifiers> · Issue/PR · result`.
- 2026-12-12 (setup) · phone validation on POCO X7 Pro (Android 16) against `dev` · — · guest sign-in, Home, Points, session restore, offline (Wi-Fi + data off) → Offline, back exits, retry reloads; fixes: static font instances (variable weights dropped on Android 15+), root LocalContentColor (black text in dark theme), visible dark progress track; `secrets.properties` (git-ignored) + `[R-IGNORE]`; `F-002`/`F-003` opened and done; `B-003`, `B-004` (words solved on Points) done; 54 `@Test` green. R1-01, R1-04 done.
- 2026-12-11 (setup) · R1 plan 1 (`shared` core/auth/config/profile/home/points, `androidApp` theme/components/Home/Points/Offline, `scripts/listen-phone.sh`, README) · — · final review fixes (Offline back-loop, session re-sign-in on 401/missing profile, no new guest when the stored session is unreachable offline, Points behind the session, Offline retry to the failing screen, Points error notice); 50 `@Test` green, `assembleDevDebug` + lint (0 errors) green with placeholder `-P` values; not yet installed: phone refuses USB installs (POCO "Instalar via USB" off) and `forca.dev.*` unset. compileSdk 37.1 required by Compose BOM 2026.12.00.
- 2026-12-11 (setup) · `docs/superpowers/specs/2026-12-11-r1-app-design.md`, `bd-jogo-forca` `F-001` · — · R1 spec drafted (approach A, no give-up in R1); D-32 name "Salve o Boneco" / "Save the Stickman", id `com.kal9941.forca`; phone POCO X7 Pro on adb over Wi-Fi; `B-001` accepted into R1-03.
- 2026-12-11 (setup) · `ROADMAP.md` `P0-02` · — · R1 mockups approved by the operator; dev toolchain install started (Android Studio, SDK, Gradle; no emulator — builds and tests on the operator's phone).
- 2026-12-11 (setup) · `.agents/*`, `.claude/skills/monitor-pedidos` · — · database moved to `bd-jogo-forca` and suite set up in `appium-jogo-forca` (D-30): queues `F`/`B` with the db, `[R-DBREQ]` added, R1-02/R1-03 rescoped, monitor watches `B`/`Q`/`F`/`T`.
- 2026-12-11 (setup) · `.agents/*`, `.claude/skills/monitor-pedidos` · — · operating rules of `prime-visita-3` adopted (D-26 to D-29): `[R-ASK]`, `[R-SELECTOR]`, `[R-UISTD]`, `[R-REALAPI]`, `[R-PUSH]`, `[R-CHECKLIST]`, Q/T queues, `[R-APK]`; English kept; branch renamed to `master`; ROADMAP restructured (§2 release plan, §4 open decisions, §7 Q queue, §8 details).
- 2026-12-11 (setup) · `ROADMAP.md` `P0-01` · — · requirements rounds closed: D-11 to D-25 recorded, backlog split into releases R1–R4.
- 2026-12-11 (setup) · `.agents/` · — · ACF 2.1.0 installed from GitHub (`Kal9941/agents-context-framework@5bb61a7`), DEV profile: QA block §3.3–§3.6 removed, `[R-SEC]` and `[R-TESTID]` (later replaced by `[R-SELECTOR]`) added; decision record started in `ROADMAP.md` `P0-01`.

## 2. Executive Delivery Log (most recent first)
> A delivered backlog item becomes ≤ 3 lines here (date, PR, result, what it covers) — `AGENTS.md` `[R-SYNC]`.
- 2026-12-12 · `B-005` word seed live · phone (dev, guest): resumed game, hint, win LIMÃO +11 (10+6−5), loss RIO 0; all game RPCs 200. Closes R1-02/03/05/06 and `B-001`/`B-002`. Missing ids on static texts added (§10) and dialog cancel no longer wraps.
- 2026-12-12 · R1 plan 2 (game) · Game, hint dialog, Result, Level up over `start_or_resume_game`/`guess_letter`/`use_hint`/`get_game` (`B-002`); 85 `@Test` green, fresh final review (3 Important fixed). Phone (POCO X7 Pro, dev): "Jogar" → `rpc start_or_resume_game -> JF008` → notice "ainda não há palavras" and back to Home; live play waits for the word seed (`Q-01`).
- 2026-12-11 · `P0-02` Visual mockups · R1 canvas approved by the operator; fixes palette, type and hangman style for `[R-UISTD]`.

## 3. Historical notes
