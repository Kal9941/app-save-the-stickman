# User messages catalog (pt-BR)

> Every notice and error text the app shows ([R-UISTD], `AGENTS.md` §9.1). A new action updates this table in the same commit. Errors follow "Não deu pra <ação>: <motivo>." The table shows the Portuguese text (`values-pt`); the same key has its English (`values`) and Spanish (`values-es`) text, "Couldn’t <action>: <reason>." and "No se pudo <acción>: <motivo>." (R6-09).

| Key | Text (pt-BR) | Kind | Where |
|---|---|---|---|
| `notice_offline` | Sem conexão. Tente de novo. | offline | any server call without network |
| `error_generic` | Não deu pra carregar: tente de novo. | error | Home, Points, Ranking load failure (not offline; Ranking `JF015` returns Home silently) |
| `notice_account_deleted` / `notice_data_deleted` | Conta apagada. / Dados apagados. | success | deletion done, signed in / guest (Settings → Home as a new guest, R6-03) |
| `error_delete_account` / `error_delete_data` | Não deu pra apagar a conta: tente de novo. / Não deu pra apagar os dados: tente de novo. | error | `delete_my_account` failure (not offline); nothing was deleted |
| `error_store` | Não deu pra abrir a Play Store: procure por Salve o Boneco na loja. | error | "Atualizar" on the forced-update screen with no store app or browser (R6-06) |
| `error_privacy` | Não deu pra abrir a política: nenhum navegador encontrado. | error | "Política de privacidade" in Settings with no app to open the page (R6-03) |
| `error_session` | Não deu pra entrar: tente de novo. | error | guest sign-in failure (not offline) |
| `notice_account_linked` | Conta conectada. | success | Google link or switch done (Home, or Settings → fresh Home); email sign-in or new password saved (R5-03 → fresh Home) |
| `notice_account_created` | Conta criada. | success | email code confirmed: the guest became an email account (R5-03 → fresh Home) |
| `notice_password_not_set` | A senha não foi salva. Use Esqueci a senha para criar uma. | info | email code accepted (account created, or signed in by a recovery code) but the password was refused or offline (R5-03 → fresh Home) |
| `notice_rate_limited` | Muitas tentativas. Tente de novo em alguns minutos. | info | email screen: Supabase `over_email_send_rate_limit` / `over_request_rate_limit` |
| `error_email_unsent` | Não deu pra enviar o código agora: tente de novo mais tarde. | error | email screen: Auth could not send the code (`unexpected_failure` on create, resend or password reset; SMTP failure, Q-006) |
| `error_email` | Não deu pra entrar com email: tente de novo. | error | email screen, any other failure (not offline, not a field error) |
| `email_error_invalid` | Digite um email válido. | field | email screen: local check or `email_address_invalid` |
| `email_error_weak` | Use 8 ou mais caracteres, com maiúscula, minúscula, número e símbolo (como ! @ #). | field | email screen: local check (8 + lower, upper, digit, symbol; B-010) or `weak_password` |
| `email_error_taken` | Esse email já tem conta. Use a aba Entrar. | field | Criar conta: `email_exists` / `user_already_exists` (also a Google account's email) |
| `email_error_credentials` | Email ou senha incorretos. | field | Entrar: `invalid_credentials` |
| `email_error_code` | Código errado ou vencido. | field | code / reset step: incomplete code or `otp_expired` |
| `email_error_not_confirmed` | Confirme seu email com o código que mandamos. | info | Entrar: `email_not_confirmed` |
| `notice_no_google_account` | Nenhuma conta Google neste aparelho. | info | Google sheet: no account on the device |
| `error_google` | Não deu pra entrar com Google: tente de novo. | error | Google sign-in failure (not offline, not cancelled) |
| `notice_logged_out` | Você saiu da conta. | success | sign-out done (Settings → Home as a new guest) |
| `notice_nickname_saved` | Apelido salvo. | success | nickname dialog saved (Settings, Home footer, Ranking) |
| `error_nickname` | Não deu pra salvar o apelido: tente de novo. | error | `set_nickname` failure (not offline, not a field error) |
| `error_terms` | Não deu pra abrir os termos: nenhum navegador encontrado. | error | "Termos de uso" in the nickname dialog with no app to open the page (R6-08) |
| `notice_reported` | Denúncia enviada. O jogador foi ocultado para você. | success | Ranking: `report_nickname` done (R6-08) |
| `notice_player_hidden` / `notice_player_shown` | Jogador ocultado. / O jogador voltou a aparecer. | success | Ranking: `hide_player` / `show_player` done |
| `notice_nickname_changed` | Esse apelido mudou. Lista atualizada. | info | Ranking: `JF022` on report, hide or show (nickname changed or player gone); the list reloads |
| `notice_report_limit` | Você já fez muitas denúncias hoje. Tente amanhã. | info | Ranking: `JF024`; nothing was hidden |
| `notice_report_limit_week` | Você já fez muitas denúncias nesta semana. Tente na próxima. | info | Ranking: `JF027`; nothing was hidden |
| `error_moderation` | Não deu pra concluir: tente de novo. | error | Ranking: report, hide or show failure (not offline) |
| `nickname_error_invalid` | Use 3 a 16 caracteres: letras, números, ponto ou _. | field | nickname dialog: local check or `JF012` |
| `nickname_error_taken` | Esse apelido já está em uso. | field | nickname dialog: `JF013` |
| `nickname_error_not_allowed` | Esse apelido não é permitido. Escolha outro. | field | nickname dialog: `JF014` |
| `error_qa_login` | Não deu pra entrar na conta de teste: tente de novo. | error | `dev` QA login (D-36) failed; the app continues as a new guest |
| `notify_daily_title` / `notify_daily_text` | Palavra do dia / A palavra do dia já está esperando por você. | notification | 9:00 reminder (R5-02, D-41): logged-in account, daily not done; channel `notify_channel_daily` "Palavra do dia"; tap opens Home |
| `notice_resumed` | Partida retomada | info | Game opened on a game left in progress (`resumed`) |
| `error_letter` | Não deu pra enviar a letra: tente de novo. | error | `guess_letter` failure (not offline, after the quiet `JF007` retry) |
| `error_hint` | Não deu pra usar a dica: tente de novo. | error | `use_hint` failure, incl. `JF006` |
| `error_start` | Não deu pra começar a partida: tente de novo. | error | `start_or_resume_game` failure (not offline, not `JF008`) |
| `error_no_word` | Não deu pra começar: ainda não há palavras disponíveis. | error | `JF008` (no word in the pool of the language on screen) |
| `notice_daily_expired` | A palavra do dia acabou. Amanhã tem outra. | info | daily game move after 00:00 BRT (`JF011`): back to Home, the game counts as lost |
| `daily_failed_body` | Não deu pra carregar a palavra do dia. | card | Home word-of-the-day card when `daily_status` fails (Home stays loaded; "Tentar de novo" re-reads it) |
| `notice_bonus_arrived` | Seus 20 pontos de boas-vindas chegaram! | success | Home, when a welcome bonus left without an answer is confirmed (R6-10); the amount comes from the server |
