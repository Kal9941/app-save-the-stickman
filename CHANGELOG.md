# Changelog

> One entry per app version (`version.properties`, AGENTS.md `[R-VERSION]`), newest first. `MAJOR.FEATURE.FIX.CHANGE`: the 4th number +1 for any change to the APK, the 3rd per bug fix, the 2nd per delivered feature/plan, 1.0.0.1 at the Play Store launch. Shown in Settings as "versão 0.2.0.1"; versionCode after "code".

## 0.13.1.1 · 2026-12-25 · code 35
- Offline practice in English and Spanish (`B-019`): 150 words in each language. A practice game reports the language of its word.
- Guide, fixes: after the Google sign-in the button stays busy until the next screen is ready; if Android closes the app after the win, the guide ends on Home instead of starting over; an expired session without connection no longer loses the bonus; the guide goes on in a network Android does not recognise as connected, as long as the server answered; going back before the bonus is confirmed no longer leaves the old points on Home.
- Home and Settings: the Google button also stays busy until the account is loaded.
- The word of the day card is never reused from another language.

## 0.13.0.1 · 2026-12-25 · code 34
- R6-10, guided first game (D-67..D-71): who never played learns by playing one fixed word on the real game screen, in seven steps, with a balloon and an arrow on what to touch. "Pular" is always there.
- Welcome bonus of 20 points (`B-018`), once per player, guests included; without connection it is kept and sent later.
- After the win: optional Google sign-in, the ranking (an example for who stays a guest) and an example of the history.
- Settings: row "Como jogar" plays the guide again.
- A guest whose only points are the bonus signs in into an existing account without the warning about losing progress.
- Shown wherever the server has the welcome bonus: `dev` and `prod` since 2026-12-25. In `prod` it is in Portuguese only, like the rest of the app.

## 0.12.0.1 · 2026-12-25 · code 33
- R6-09 part 2, words by language (`B-016`): a new game and the word of the day come in the language on screen, with their hints and category. A game already started keeps its own language after a switch; the language sheet says so.
- Offline practice by language, each with its own list of words already played. Until the English and Spanish practice words exist, "Sem conexão" shows no practice button in those languages; Portuguese does not change.
- Fix: going back while a game that cannot start is still loading no longer risks closing Home too.
- `dev` only for now: `prod` stays in Portuguese.

## 0.11.0.1 · 2026-12-24 · code 32
- R6-09 part 1, three languages (D-61, D-66): every text in Portuguese, English and Spanish, with numbers, dates and positions in each language's form; other phone languages read English.
- Settings › Aparência: row "Idioma" opens the choice between Português, English and Español. `dev` only for now: `prod` stays in Portuguese, without the row, until the English and Spanish words exist (part 2).
- Reset times in the player's own time: on a phone away from Brasília's time, the word of the day, rankings and scoring help say when they turn there. No change on a phone in Brasília's time.
- The 9:00 reminder and the app's name on the phone follow the language too.
- `Q-009`: a notice of its own for the weekly report limit (db `JF027`, 7 a week; the daily limit goes to 3).

## 0.10.0.1 · 2026-12-23 · code 31
- R6-08 report and hide nicknames (D-60, db `F-017`): "⋮" on the other players' ranking rows opens "Denunciar apelido" and "Ocultar jogador" ("Mostrar jogador" on a hidden one). A hidden player stays in the list as "Jogador oculto"; after 3 different reports everyone sees "Apelido em análise" until it is decided.
- A refused nickname: the ranking says "Seu apelido foi removido" and asks for another one, free, with the points kept.
- Terms of use: line and link in the nickname dialog.
- Dialogs: with the keyboard open or a large font the text scrolls and the buttons stay visible.

## 0.9.2.1 · 2026-12-22 · code 30
- Fix: the status bar icons (time, battery, signal) follow the app's dark mode, not the phone's; they were almost invisible with the phone dark and the app light, or the other way round.

## 0.9.1.4 · 2026-12-22 · code 29
- R6-03: "Política de privacidade" link at the bottom of Settings, above the version, for guests and accounts; opens the public page in the browser.

## 0.9.1.3 · 2026-12-22 · code 28
- New build number for the Play Console upload (code 27 was already used there); no app change.

## 0.9.1.2 · 2026-12-21 · code 27
- R6-02 release build: R8 code and resource shrinking (APK 23.6 MB → 4.1 MB) and signing with the upload key from `secrets.properties`. The debug build does not change.

## 0.9.1.1 · 2026-12-21 · code 26
- Fix (`Q-007`): a late "unauthorized" answer to a request of the previous session no longer drops the session that replaced it (QA login, Google switch, sign-out); before, the player silently became a new guest.

## 0.9.0.1 · 2026-12-21 · code 25
- R6-03 account deletion in the app (D-50, D-58, db `F-015`): Settings has "Apagar conta" (signed in) or "Apagar meus dados" (guest); after one warning everything is deleted on the server at once and the app returns to Home as a new guest. Offline or an error: nothing changes.
- Dialog buttons: a 12-letter label side by side is no longer cut; with a larger system font the buttons stack.

## 0.8.0.1 · 2026-12-21 · code 24
- R6-06 minimum app version (D-37/D-48, db `F-014`): on start and on every return the app reads `game_rules.min_version_code`; an installed `versionCode` below it gets the blocking "Atualize o app" screen with the Play Store button. No network or a server error: the app opens normally. `dev` only: launch extra `qa_min_version` stands in for the server value.

## 0.7.7.3 · 2026-12-20 · code 23
- D-56 (db `B-014`): email + password login hidden — the Gmail account used as Auth SMTP was cancelled. Settings and the login dialog show only Google; the email screen and its code stay behind `BuildConfig.EMAIL_LOGIN_ENABLED` (false) for an own-domain sender later.

## 0.7.7.2 · 2026-12-20 · code 22
- Crashlytics (operator, 2026-12-20): every app log line goes as a breadcrumb and every failed Supabase call (except no network) as a non-fatal issue, one per call and status (e.g. `auth requestEmailLink -> contract unexpected_failure`), with the flavor as a custom key. Only with `google-services.json`; no email, password, code, token or word.

## 0.7.7.1 · 2026-12-20 · code 21
- Email account (suite `Q-006`): when Auth cannot send the code (`unexpected_failure`, SMTP down) on create, resend or password reset, the notice says "Não deu pra enviar o código agora: tente de novo mais tarde." instead of the generic email error; the log keeps the server code.

## 0.7.6.1 · 2026-12-18 · code 20
- Anti-farm (db `B-013`): a won game that scored 0 shows why instead of "+0": too fast (< 3 s), word already won, or 50 scored games today.

## 0.7.5.1 · 2026-12-18 · code 19
- D-54: the UI scales to the screen like a fitted picture (base 1220×2712 px at 520 dpi), so elements keep their size and place on every phone; system font followed up to 130%.

## 0.7.4.2 · 2026-12-18 · code 18
- Home: the content and the guest/nickname line are two groups split by the free space, so no spacing is wasted around an empty spacer; with the 3-line "Palavra do dia feita" card the Home no longer scrolls on a 2712 px phone.
- Game keyboard: the last row is centred (V under P, Z under T).
- Portrait only (D-53): `MainActivity` locked to portrait.

## 0.7.4.1 · 2026-12-18 · code 17
- R5-07 monthly level (D-52, db `F-013`): from 2027-01-01 (`game_rules.monthly_level_from`) the level card shows the month's points ("N pts no mês"), Points adds the lifetime total, the scoring help explains the day-1 reset and the monthly turn card adds "Seu nível voltou para o 1. Bora subir de novo!". Before that date nothing changes.

## 0.7.3.2 · 2026-12-18 · code 16
- Home: "Jogar" sits the same distance below the daily card as the cards between themselves; the free space now goes below the buttons (the guest/nickname line stays at the bottom).

## 0.7.3.1 · 2026-12-18 · code 15
- Rankings Diário · Semanal · Mensal (R5-06, D-45/D-46, db `F-012`/`B-011`): Diário now sums the points of every word of the day (rows "N pts"), Mensal replaces Geral, each tab says when it resets (00:00, horário de Brasília, UTC−3); ties go to who reached the total first (db).
- Turn card: on the first Ranking visit after a day, week or month closes in which the player was ranked, a card pops in ("Novembro terminou · 3º · Você ficou em 3º lugar"), one per turn, oldest first; "Ver o ranking de …" or "Meu histórico". No pop when system animations are off.
- "Meu histórico" under the own row opens a bottom sheet with the best position and the last 30 days / 12 weeks / 12 months of the current tab.
- Scoring help: the Rankings section describes the new tabs.

## 0.7.2.1 · 2026-12-18 · code 14
- Nickname limit (R5-05, D-44, db `F-011`/`B-011`): the first nickname is free and every player has one free change. Changing with the free change left shows "Esta é sua troca grátis. Depois dela, trocar de apelido é pago."; with none left the "Apelido" row opens "Trocar de apelido é pago" ("Ver na loja" / "Agora não"). No price in the app: the Play Store shows it; until the store version (R6-07) "Ver na loja" says "A troca paga chega com a versão da loja.". A stale count on the phone is corrected by the server's `JF019`.

## 0.7.1.1 · 2026-12-18 · code 13
- Scoring help (R5-04, D-43): a "?" on Points opens "Como funciona a pontuação": a worked example computed from the server rules (medium word, 2 errors, 1 hint), then one card per rule (word points, chances left, hints, word of the day, streak milestones, lost word, levels, rankings, practice). The streak milestones are now read from `streak_milestones`.

## 0.7.0.2 · 2026-12-18 · code 12
- Email accounts: the password is checked on the phone with the server rule (8+ with a lowercase, an uppercase, a digit and a symbol) before the code is sent, so a weak password no longer leaves a new account without one (B-010). New hint and error copy.
- Login without a Google bias: the guest Home button is now "Entrar" (`home_button_login`, was `home_button_google`) and opens the login dialog (Google or email); invitation and account texts say "conta" instead of "conta Google" (locked daily card, Settings guest, sign-out, D-34 discard).

## 0.7.0.1 · 2026-12-17 · code 11
- Email + password accounts (R5-03, D-42): "Entrar com email" in the login dialog and in the guest block of Settings opens a new email screen with Criar conta · Entrar tabs. Criar conta links the email to the current guest (same user, progress kept) and confirms it with a 6-digit code (resend after 60 s); Entrar signs in to an email account (D-34 discard warning first when the guest has progress); "Esqueci a senha" sends a code, then a new password signs in. Settings shows an email account as "Conta com email". New standard components: password `TextInput` (show/hide), `CodeInput`, a dialog's extra action.

## 0.6.1.1 · 2026-12-17 · code 10
- Game (Q-003): opening a hint scrolls the game content to the end of the hint card, so the new hint and, after the last one, "Sem mais dicas" are visible on short screens (Samsung A25) without a gesture; also when a game resumes with hints open.

## 0.6.0.1 · 2026-12-17 · code 9
- Daily-word reminder (R5-02, D-41): a 9:00 notification "Palavra do dia" for logged-in accounts whose word of the day is not played yet (WorkManager one-time work re-aimed at 9:00 after each run; skipped when done; offline still reminds, an expired token offline still counts as the account); Settings section "Notificações" with "Avisar da palavra do dia" (accounts only); Android 13+ asks a logged-in account for the permission once, back on Home after the first finished daily; dev-only launch extra `qa_notify=true` runs the check at once.

## 0.5.1.1 · 2026-12-15 · code 8
- Deferred review minors: Ranking opened with `tab=weekly` lands on Semanal; a new practice cycle never starts with the word that closed the last one; a second free hint within 1 s is ignored (accidental double tap); practice Result card "Conexão disponível · Quer voltar a jogar valendo pontos?" (was "A internet voltou", wrong when only the server was down).

## 0.5.0.1 · 2026-12-14 · code 7
- R4-01 engagement, app side: "Sequência de N dias" (flame) on the word-of-the-day card with "Acerte hoje e ganhe +B no Mº dia."; daily Result row "Sequência de N dias +B" at a milestone and the next-milestone line; Ranking tab "Semanal" between Diário and Geral. Numbers come from the db (`F-009`); until it lands the Semanal tab shows the load error (`get_ranking` rejects `weekly` with `JF016`), so this build is not handed off before the db's `B-NNN`. No ads at launch (D-12).

## 0.4.0.2 · 2026-12-14 · code 6
- Offline practice uses the db's pack (`F-008`/`B-007`): 150 words, 50 easy · 50 medium · 50 hard, the 10 categories of the online game, none of its words (replaces the temporary 9).

## 0.4.0.1 · 2026-12-14 · code 5
- R3-01 offline practice: "Treinar sem internet" on the "Sem conexão" screen; words from a pack bundled in the app (never an online word, D-24), mixed difficulties, no repeat until the pack is played; the Game shows "Treino" and the "Treino · sem pontos" badge, hints are free ("Dica grátis", no dialog); a practice Result with errors and hints instead of points, "Próxima palavra" / "Sair do treino", and "A internet voltou" → "Jogar valendo pontos" when the connection is back. No server call while practicing. Temporary 9-word pack until `F-008`.

## 0.3.1.1 · 2026-12-14 · code 4
- R2-05 word-of-the-day polish: a finished daily opens its Result without flashing the board; one `daily_status` when Home comes back (no duplicate) and the card is read alongside the profile; a card read for a previous account is dropped; "Tentar de novo" shows a spinner and ignores taps meanwhile; the locked card's dashed border shows whole; the done card offers "Escolher apelido" after a win without a nickname; a double tap (Jogar then the card) cannot open the wrong game; the daily Result keeps "Você não pontuou hoje" after 00:00; card sizes come from the theme.

## 0.3.0.1 · 2026-12-14 · code 3
- R2 plan 3: word of the day — Home card (locked for guests, play, continue, done with position, unavailable, retry), the daily game on the Game screen with the "Palavra do dia · ×2" badge, daily Result with the ×2 row, today's position and "Ver ranking", nickname prompt on a win without one, "A palavra do dia acabou" at the day turn; the card is re-read when Home comes back.

## 0.2.0.1 · 2026-12-14 · code 2
- R2 plan 1: dev QA login, Google sign-in (link keeps the guest progress, D-34 switch), sign-out, Settings screen with dark mode and the account.
- R2 plan 2: nickname (Settings row, Home footer, Ranking), Ranking Diário/Geral with the pinned own row, guest login dialog; Home "Ver ranking" beside "Ver pontos".
- Diagnostics: app events, dev history file, crash recorder, Firebase Crashlytics; notices at the top of the screen.
- Version numbering: `version.properties`, Settings footer "versão 0.2.0.1", `scripts/check-version.sh`.
- Fix: the nickname dialog had no "Salvar" button since the Ranking task (the field was drawn in its place: trailing lambda bound to the new confirm slot).
- Plan 2 review fixes: one back step on a guest ranking error, "Apelido salvo." at once, own daily row shows its time, no Home reload on rotation, Ranking keeps its tab, fresh lists after a nickname save.

## 0.1.0 · 2026-12-13 · code 1 (before the 4-part scheme)
- R1 core: guest game against Postgres RPCs, hints, levels and points, result and level-up screens, offline screen.
