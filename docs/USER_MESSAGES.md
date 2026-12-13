# User messages catalog (pt-BR)

> Every notice and error text the app shows ([R-UISTD], `AGENTS.md` §9.1). A new action updates this table in the same commit. Errors follow "Não deu pra <ação>: <motivo>."

| Key | Text (pt-BR) | Kind | Where |
|---|---|---|---|
| `notice_offline` | Sem conexão. Tente de novo. | offline | any server call without network |
| `error_generic` | Não deu pra carregar: tente de novo. | error | Home, Points load failure (not offline) |
| `error_session` | Não deu pra entrar: tente de novo. | error | guest sign-in failure (not offline) |
| `error_qa_login` | Não deu pra entrar na conta de teste: tente de novo. | error | `dev` QA login (D-36) failed; the app continues as a new guest |
| `notice_resumed` | Partida retomada | info | Game opened on a game left in progress (`resumed`) |
| `error_letter` | Não deu pra enviar a letra: tente de novo. | error | `guess_letter` failure (not offline, after the quiet `JF007` retry) |
| `error_hint` | Não deu pra usar a dica: tente de novo. | error | `use_hint` failure, incl. `JF006` |
| `error_start` | Não deu pra começar a partida: tente de novo. | error | `start_or_resume_game` failure (not offline, not `JF008`) |
| `error_no_word` | Não deu pra começar: ainda não há palavras disponíveis. | error | `JF008` (no word in the pool) |
