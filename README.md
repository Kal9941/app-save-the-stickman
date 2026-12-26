# 🪢 Save the Stickman — casual hangman for Android

![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-RPC%20%2B%20RLS-3FCF8E?style=for-the-badge&logo=supabase&logoColor=white)
[![AI Governance](https://img.shields.io/badge/AI%20Governance-ACF-1B2A4A?style=for-the-badge)](#-ai-agent-governance-agents)
[![CI](https://img.shields.io/github/actions/workflow/status/Kal9941/app-save-the-stickman/ci.yml?branch=main&style=for-the-badge&label=CI)](https://github.com/Kal9941/app-save-the-stickman/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

> **545 tests** · Android (Kotlin Multiplatform `shared` + Compose `androidApp`) · a guest-first hangman whose word and score live in Postgres RPCs, never on the device. <!-- R-COUNT -->

[![Allure Report](https://img.shields.io/badge/Allure%20report-view%20live%20%E2%86%92-FF6A00?style=for-the-badge)](https://kal9941.github.io/app-save-the-stickman/)

> **Public pages (pt-BR):** [Privacy policy](https://kal9941.github.io/salve-o-boneco/privacidade/) · [Account and data deletion](https://kal9941.github.io/salve-o-boneco/excluir-conta/)

> **Language Note:** code, docs and commits are in English; the app's UI text is in Portuguese ("Salve o Boneco"), English ("Save the Stickman") and Spanish ("Salva al Monigote").

## ⚡ Executive Summary
| Capability | Implementation | Result |
|---|---|---|
| Untrusted client | Game state and scoring only through `security definer` RPCs ([`db-save-the-stickman`](https://github.com/Kal9941/db-save-the-stickman)); the app reads config and its own profile | no client write to any table |
| Guest-first session | Supabase anonymous sign-in, restored on relaunch; a rejected session is replaced once; an unreachable stored session never becomes a new guest | 25 unit tests (`GuestSessionTest`) |
| Error handling | Every Supabase failure mapped to `Offline` / `Unauthorized` / `Contract(code)` / `Unknown`; cancellation never swallowed | 9 unit tests (`ErrorClassifierTest`) |
| Level progress | Display-only progress from `level_config`; the db's level is authoritative | 7 unit tests (`LevelProgressTest`) |
| Accessible theme | Notebook palette from the approved mockups, light and dark | WCAG AA asserted in `ContrastTest` |
| Automatable UI | Every element tagged `<screen>_<type>_<name>`, exposed as `resource-id` | inventory in `.agents/PROJECT_CONTEXT.md` §10 |

## 🔍 Code Tour
| Path | What lives there |
|---|---|
| `shared/src/commonMain/.../core` | Supabase client factory, `AppError`, `classify`, `timed` + Logcat line per call |
| `shared/src/commonMain/.../auth` | `GuestSession` (anonymous sign-in, restore) |
| `shared/src/commonMain/.../config`, `profile`, `points`, `home` | models, repositories, progress and screen-state logic |
| `androidApp/src/main/.../ui/theme` | palette, fonts (Fredoka, Nunito), spacing, contrast helper |
| `androidApp/src/main/.../ui/components` | standard buttons, card, dialog, notices, loading, ruled paper, stickman |
| `androidApp/src/main/.../ui/screens` | Home, Points, Offline |
| `androidApp/src/main/.../navigation` | type-safe routes and the only screen transitions |

## 🏗️ Architecture
`androidApp` (Compose UI, thin ViewModels) → `shared` (state, repositories, `supabase-kt`) → Supabase ([`db-save-the-stickman`](https://github.com/Kal9941/db-save-the-stickman): schema, RLS, RPCs). The Appium suite ([`appium-save-the-stickman`](https://github.com/Kal9941/appium-save-the-stickman)) tests the app end to end from APKs this repo publishes.

## 🧪 Test Distribution
| Suite | Tests |
|---|---|
| `shared` — core (error classification, log lines) | 13 |
| `shared` — auth (guest session, account session, email account, QA commands, account info, session events, account deletion) | 94 |
| `shared` — config (parsing, scoring example, minimum version) | 19 |
| `shared` — profile (level progress, monthly level, nickname rules, repository) | 33 |
| `shared` — home loader | 25 |
| `shared` — points (rows, loader) | 7 |
| `shared` — platform | 1 |
| `shared` — settings (dark mode) | 4 |
| `shared` — ranking (repository, view, loader, periods, reports) | 48 |
| `shared` — game (parsing, repository, controller, keys, keyboard rows, result) | 65 |
| `shared` — offline practice (engine, deck, source) | 20 |
| `shared` — word of the day (card, repository) | 25 |
| `shared` — daily reminder | 15 |
| `shared` — guided first game (steps, screens, welcome bonus, taps) | 35 |
| `androidApp` — theme (contrast, font files, system bars) | 9 |
| `androidApp` — selector inventory contract | 6 |
| `androidApp` — guided first game (texts, examples) and Google sign-in state | 6 |
| `androidApp` — screen state and text (email form, code input, reminder time, notification row, nickname flow and messages, ranking text, player reports, scoring help, hint reveal, UI scale) | 63 |
| `androidApp` — languages (parity of the three languages, numbers, reset times, `prod` held in Portuguese) | 23 |
| `androidApp` — navigation (dialog actions, daily card tap, ranking tap, Home return, screen names, store links, privacy link, terms link, email login hidden) | 17 |
| `androidApp` — diagnostics and build (call failure, credential log, log history, crash line, Google nonce, version file, practice packs) | 17 |
| **Total** | **545** <!-- R-COUNT --> |

## ⚙️ Getting Started
1. JDK 21 and the Android SDK (platform 37.1); `ANDROID_HOME` set.
2. Copy `secrets.properties.example` to `secrets.properties` (git-ignored) and fill in `forca.dev.supabaseUrl` and `forca.dev.supabaseAnonKey` (the anon key only); for Google sign-in (R2) also `forca.dev.googleWebClientId` — steps in `docs/GOOGLE_SIGN_IN_SETUP.md`. Optional: `androidApp/google-services.json` (git-ignored) turns on Firebase Crashlytics — `docs/FIREBASE_CRASHLYTICS_SETUP.md`. `-P` or `~/.gradle/gradle.properties` values take precedence.
3. `./gradlew :shared:allTests :androidApp:testDevDebugUnitTest :androidApp:assembleDevDebug lint`
4. Install on a phone: `adb -s <serial> install -r androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk`; `ANDROID_SERIAL=<serial> scripts/listen-phone.sh` keeps the app log.

## 🔄 CI/CD
[GitHub Actions](.github/workflows/ci.yml) runs the unit tests (`:shared:allTests`, `:androidApp:testDevDebugUnitTest`) and `lintDevDebug` on every push to `main` and every pull request, with placeholder Supabase/Google values (the unit tests never reach the network). A push to `main` publishes the unit test results, with their history, as an [Allure report](https://kal9941.github.io/app-save-the-stickman/); a pull request keeps its report as an artifact for 14 days. The APK build and the phone validation stay local; the Appium suite covers the app end to end.

## 🤖 AI Agent Governance (`.agents/`)
Agent work follows the Agents Context Framework (ACF 2.1.0, DEV profile): rules, context, plan and history in four files, read hot/cold.

| File | Holds |
|---|---|
| `AGENTS.md` | operating rules and lessons |
| `PROJECT_CONTEXT.md` | stack, architecture, RPC routes, selector inventory |
| `ROADMAP.md` | status, release plan, backlog, request queues |
| `LOGS.md` | what was delivered and validated |

Skills: `init-project-context`, `update-context`, `pre-commit`, `request-monitor`. Docs lint: `node .agents/lint-agents.js`.

## 🔮 Roadmap

* [x] **P0 — Pre-code:** requirements (D-01…D-33), approved mockups, approved R1 design spec.
* [x] **R1 — Core:** three plans, each one shippable and testable on its own.
  * [x] **Plan 1 — Foundation & Home:** KMP + Compose project, `dev`/`prod` flavors, notebook theme, guest session, Home with real level and points, Points screen with solved words, Offline screen. *Validated on a phone against `dev`.*
  * [x] **Plan 2 — Game:** game repository over the database RPCs, A–Z keyboard with accents, paid hints, win/lose with points breakdown, level-up feedback, resume. *Validated on a phone against `dev`: win, loss, hint, resume.*
  * [x] **Plan 3 — Appium contract:** selector inventory guarded by a unit test, APK publish script, first test request (guest scenarios) + APK. *Guest scenarios passed on the suite (`T-001`); win, level-up and accent scenarios came with the R2 test login.*
* [x] **R2 — Accounts & rankings:** Google login (plus a dev-only test login for the suite), nickname, word of the day, daily and overall rankings.
  * [x] **Plan 1 — Accounts:** dev QA login, Google sign-in that keeps the guest progress, sign-out, Settings (dark mode, account).
  * [x] **Plan 2 — Nickname & rankings:** nickname dialog, Ranking Diário/Geral with the pinned own row, guest login dialog.
  * [x] **Plan 3 — Word of the day:** one shared word a day, double points, Home card, daily result.
* [x] **R3 — Offline practice:** practice mode without internet (no points).
  * [x] Plan 1 — practice from the "Sem conexão" screen, bundled word pack, free hints, "A internet voltou" on the Result with the db's 150-word pack (version 0.4.0.2)
* [x] **R4 — Engagement:** streak, weekly ranking, ads decision.
  * [x] Plan 1 — streak on the daily card and Result, weekly ranking tab; no ads at launch (version 0.5.0.1)
* [ ] **R5 — Improvements:** stronger nickname filter, 9:00 reminder for the word of the day (Settings toggle), email + password login with a 6-digit email code. *Email login hidden since 0.7.7.3 (D-56): the Gmail account used as Auth SMTP was cancelled; linking is Google only.*
* [ ] **R6 — Play Store launch (last):** production database, signed release build, Play policy items (account deletion, privacy policy, Data safety, rating), store listing, internal → closed → production tracks, minimum app version (forced update). *Started in parallel with R5 (D-55); Play Console app created, Play policy items done (rated "Livre", Data safety approved), signed build in Play testing (0.13.1.1); guided first game with a welcome bonus; texts, words and offline practice in three languages with a language option, off in production; next: the remaining English and Spanish words, closed test.*

---

## 👤 Author
**Klismam Monteiro** — QA Automation Engineer
* **LinkedIn:** [klismam-monteiro](https://www.linkedin.com/in/klismam-monteiro-17bb37201)
* **GitHub:** [@Kal9941](https://github.com/Kal9941)
* **Email:** [klismammonteiro1994@gmail.com](mailto:klismammonteiro1994@gmail.com)

**License:** distributed under the MIT License — see [LICENSE](LICENSE).
