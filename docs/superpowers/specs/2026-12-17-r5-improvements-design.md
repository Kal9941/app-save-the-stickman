# R5 Improvements — design

> Status: approved by the operator 2026-12-17 (decisions and design; mockups next). New release **R5 Improvements**, inserted before the Play Store launch, which becomes **R6** (D-33 still holds: Play is the last release). Mockups and plans follow approval.

## Intent
Three small improvements before the game opens to the public: bring logged-in players back every day (daily-word reminder), let players who do not use Google keep their progress (email + password), and keep the public rankings free of offensive nicknames (stronger filter).

- **Goals:** a 9:00 reminder for the word of the day that can be turned off in Settings; a nickname filter that also catches English terms and digit/symbol spellings; email + password accounts with a 6-digit email code, linked to the guest so progress is kept.
- **Non-goals:** server push (FCM); a reminder time the player chooses; reminders for guests; other reminders (streak at risk, ranking); an in-app (client-side) copy of the nickname filter; social logins other than Google; changing an account's email after creation; a guest → account progress merge.
- **Anti-goals:** a reminder that arrives after the day's word was already played (on that account); a filter that refuses ordinary names (false hits); an account that can sign in with an email it never proved it owns; losing guest progress when creating an account; anything that blocks the Play review (exact-alarm permission).

## Operator decisions (2026-12-17)
| Topic | Decision |
|---|---|
| Release | New release before the Play launch: R5 Improvements; Play launch becomes R6 |
| Order | Nickname filter → daily reminder → email + password |
| Reminder | Fixed time **9:00** (device local time), scheduled by the app, no server; **logged-in accounts only**; skipped when today's daily is already played; on/off in Settings |
| Reminder scheduling | WorkManager daily work (inexact, a few minutes late is fine) |
| Email verification | **6-digit code** typed in the app (no deep link) |
| Email account and guest | **Link to the existing guest** (same user, progress kept), like Google today |
| Nickname filter | Bigger pt-BR list (insults, slurs/prejudice), common English terms, digit/symbol variants; stays db-only |

## Approaches considered
- **Filter.** Only sensible path: extend `private.blocked_terms` and normalize leetspeak before matching, in `set_nickname` (db, `F-NNN`). A client-side copy was declined by the operator (duplicated list, bypassable).
- **Reminder — A, WorkManager daily work (chosen):** survives reboot, can check `daily_status` before notifying, no special permission. **B, exact alarm at 9:00:** needs `SCHEDULE_EXACT_ALARM`/`USE_EXACT_ALARM`, which Play restricts to alarm/calendar apps — review risk. **C, FCM push:** needs a scheduled backend and tokens; no gain for one daily message.
- **Email — A, link to the guest (chosen):** the anonymous user gets email + password (Supabase "convert anonymous user"), the code confirms the email; nothing to migrate; D-34 and D-19 hold. **B, new account + copy progress:** contradicts D-34 (no point merging) and needs a new db function.

## Design

### 1. Nickname filter (db, `F-NNN`)
- `set_nickname` normalizes before matching: lowercase, accents removed (existing), `.`/`_` removed (existing), plus the map `0→o 1→i 3→e 4→a @→a 5→s $→s 7→t` and repeated letters collapsed (`porrrra` → `porra`). The nickname format (`^[A-Za-z0-9._]{3,16}$`) already excludes `@`/`$`; the map still applies to the digits.
- `private.blocked_terms` grows: pt-BR insults and sexual terms, slurs and prejudice terms (race, gender, sexuality, religion, disability), common English profanity. Term length ≥ 4 stays the false-hit guard; shorter terms only as whole-nickname matches if the db sees the need (db's call).
- The db owns the list (table, updatable without an app release) and its pgTAP cases (each variant refused; a list of ordinary names accepted).
- App: no code change; `JF014` already maps to "Esse apelido não é permitido. Escolha outro." Delivered when the db closes the `F-NNN`; the suite revalidates the nickname refusal scenario (`T-NNN`, no APK if the app did not change).
- Existing nicknames are not re-checked (my call: the ranking is still `dev`-only; `prod` starts empty).

### 2. Daily-word reminder (app only)
- **Who:** logged-in (non-anonymous) accounts. Guests never get the work scheduled; signing out cancels it; signing in schedules it when the setting is on.
- **When:** a unique periodic WorkManager work (24 h) aimed at 9:00 local time; the first run is delayed to the next 9:00. Re-armed on app start if missing. Network constraint not required.
- **Skip rule:** the worker calls `daily_status`; `in_progress` still notifies ("termine a palavra do dia"), `done` or `unavailable` → no notification. No network / error → notify anyway (better a reminder than silence). The worker never starts a game.
- **Notification:** one channel "Palavra do dia"; title "Palavra do dia" (Android already shows the app name above it; mockup 33, approved 2026-12-17), text "A palavra do dia já está esperando por você." (copy in `strings.xml` and `docs/USER_MESSAGES.md`); tap opens the app on Home (the daily card is there). Auto-cancel; one at a time (same id).
- **Permission (Android 13+ `POST_NOTIFICATIONS`):** asked once, in context, after the player's first finished word of the day (Result screen leaves to Home → system prompt). Denied → the setting shows off; turning it on later opens the system prompt or, after a permanent denial, the app's notification settings.
- **Settings:** new section "NOTIFICAÇÕES" with the row "Avisar da palavra do dia" (switch row like dark mode, the row carries the state, `Q-002` pattern); visible only to logged-in accounts; on by default once permission is granted; saved on the device.
- **Testability:** the suite cannot wait until 9:00. In `dev` only, a QA launch extra (like D-36's `qa_guest`) runs the worker immediately (`qa_notify=true`), so the suite checks the notification shade and the skip rule. Never in `prod`.

### 3. Email + password (app; Supabase Auth config by the operator)
- **Entry points:** the login dialog (R2 artboard 12) and the guest block in Settings gain a secondary button "Entrar com email" under "Entrar com Google".
- **Email screen (one new route), two tabs the player picks: "Criar conta" · "Entrar".** Supabase does not tell the client whether an email is registered (enumeration protection), so the app cannot branch on the email alone.
  1. **Criar conta**: email + password (min. 8 characters, show/hide) → links email + password to the current anonymous user → Supabase sends a 6-digit code. Email already registered → notice "Esse email já tem conta. Use a aba Entrar."
  2. **Code**: 6-digit field, "Reenviar código" after 60 s; correct code → account confirmed, same user, progress kept → back to Home with notice "Conta criada" (copy in `USER_MESSAGES.md`).
  3. **Entrar**: email + password → signs in as that account. If the guest has progress, the D-34 dialog applies first ("Essa conta já tem progresso. Entrar nela descarta o progresso deste convidado (N pts)").
  4. **Esqueci a senha** (link on the Entrar tab): email → code by email → new password → signed in.
- **Unverified email:** sign-in refused until the code is confirmed; the flow offers to resend the code.
- **Settings for an email account:** the account block shows the email and "Conta com email" (instead of "Conta Google conectada"); "Sair da conta" unchanged. Linking Google to an email account (or the reverse) stays out (non-goal).
- **Errors** map to notices (`[R-UISTD]`): wrong password, wrong/expired code, email already used by a Google account, rate limit ("Muitas tentativas, tente de novo em alguns minutos"), offline.
- **Operator prerequisites (before part 3 starts):** a custom SMTP provider in the Supabase `dev` project (the built-in sender only mails project members and is limited to a few emails per hour), and the email templates "Change email" / "Reset password" changed to show `{{ .Token }}` (6 digits) instead of the link; email confirmation on. The same setup is repeated on `prod` in R6-01.
- **Data safety (R6-03):** the account email is already declared for Google; email accounts add the same data type, no new category.

## Release bookkeeping (part of the first plan)
- `ROADMAP.md`: new §2 block and table rows `R5-01` nickname filter, `R5-02` daily reminder, `R5-03` email + password; the Play items become `R6-01`…`R6-06` (D-37 references updated); decisions D-39 (release) and D-40…D-42 (one per part) recorded in `P0-01`.
- README Roadmap: R5 Improvements `[ ]`, R6 Play Store launch `[ ]`.
- Each part ships its own `T-NNN` + APK and version bump (`[R-SUITEHANDOFF]`, `[R-VERSION]`): part 2 → 0.6.0.1, part 3 → 0.7.0.1 (part 1 has no APK change).

## Left to the builder
Tag names (`settings_row_notify`, `email_*` per `[R-SELECTOR]`), string keys, the exact WorkManager initial-delay math across DST-free BRT, how the email steps are laid out (within the mockups), the code field component (standard `TextInput` or a new standard component registered in `[R-UISTD]` §13), worker logging lines (`ForcaLog`, never the email).

## Next steps
1. Operator approves this design.
2. Mockups (canvas page "R5 · melhorias"): Settings with the notifications section, login dialog with "Entrar com email", email screen (Criar conta · Entrar tabs, code, forgot password), the notification itself.
3. Plans per part, in order; part 1 starts with the `F-NNN` to the db.
