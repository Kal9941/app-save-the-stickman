# User messages catalog (pt-BR)

> Every notice and error text the app shows ([R-UISTD], `AGENTS.md` §9.1). A new action updates this table in the same commit. Errors follow "Não deu pra <ação>: <motivo>."

| Key | Text (pt-BR) | Kind | Where |
|---|---|---|---|
| `notice_offline` | Sem conexão. Tente de novo. | offline | any server call without network |
| `error_generic` | Não deu pra carregar: tente de novo. | error | Home, Points, Ranking load failure (not offline; Ranking `JF015` returns Home silently) |
| `error_session` | Não deu pra entrar: tente de novo. | error | guest sign-in failure (not offline) |
| `notice_account_linked` | Conta conectada. | success | Google link or switch done (Home, or Settings → fresh Home) |
| `notice_no_google_account` | Nenhuma conta Google neste aparelho. | info | Google sheet: no account on the device |
| `error_google` | Não deu pra entrar com Google: tente de novo. | error | Google sign-in failure (not offline, not cancelled) |
| `notice_logged_out` | Você saiu da conta. | success | sign-out done (Settings → Home as a new guest) |
| `notice_nickname_saved` | Apelido salvo. | success | nickname dialog saved (Settings, Home footer, Ranking) |
| `error_nickname` | Não deu pra salvar o apelido: tente de novo. | error | `set_nickname` failure (not offline, not a field error) |
| `nickname_error_invalid` | Use 3 a 16 caracteres: letras, números, ponto ou _. | field | nickname dialog: local check or `JF012` |
| `nickname_error_taken` | Esse apelido já está em uso. | field | nickname dialog: `JF013` |
| `nickname_error_not_allowed` | Esse apelido não é permitido. Escolha outro. | field | nickname dialog: `JF014` |
| `error_qa_login` | Não deu pra entrar na conta de teste: tente de novo. | error | `dev` QA login (D-36) failed; the app continues as a new guest |
| `notify_daily_title` / `notify_daily_text` | Palavra do dia / A palavra do dia já está esperando por você. | notification | 9:00 reminder (R5-02, D-41): logged-in account, daily not done; channel `notify_channel_daily` "Palavra do dia"; tap opens Home |
| `notice_resumed` | Partida retomada | info | Game opened on a game left in progress (`resumed`) |
| `error_letter` | Não deu pra enviar a letra: tente de novo. | error | `guess_letter` failure (not offline, after the quiet `JF007` retry) |
| `error_hint` | Não deu pra usar a dica: tente de novo. | error | `use_hint` failure, incl. `JF006` |
| `error_start` | Não deu pra começar a partida: tente de novo. | error | `start_or_resume_game` failure (not offline, not `JF008`) |
| `error_no_word` | Não deu pra começar: ainda não há palavras disponíveis. | error | `JF008` (no word in the pool) |
| `notice_daily_expired` | A palavra do dia acabou. Amanhã tem outra. | info | daily game move after 00:00 BRT (`JF011`): back to Home, the game counts as lost |
| `daily_failed_body` | Não deu pra carregar a palavra do dia. | card | Home word-of-the-day card when `daily_status` fails (Home stays loaded; "Tentar de novo" re-reads it) |
