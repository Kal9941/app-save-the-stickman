# R6-10 Guided first game: design

> Script, sequence, bonus and approach approved by the operator on 2026-12-25 (D-67 to D-71). This document and mockups 82–94 (canvas page "R6 · partida guiada", `ROADMAP.md` `P0-02`) approved the same day with two changes: an animated arrow on what to touch, and a guide that looks like the real game. Mockups 83–88 were redrawn for them and approved the same day. No code before that, and code comes after `R6-09` part 2.

## Intent
Someone who opens the game for the first time learns it by playing, in about a minute, without reading rules. Then they see what the points are for: ranking and history.

## Decisions
- **D-67 When:** on "Jogar", only for who never played, in place of the first game. Skippable at every step.
- **D-68 Script:** 7 steps on one fixed word, one deliberate mistake and one free hint included.
- **D-69 Welcome bonus:** 20 points, once per player, guests included, counted in total, level and rankings.
- **D-70 After the game:** bonus → optional Google sign-in → nickname → real ranking → example history. Who declines sees an example ranking instead.
- **D-71 Approach:** a guide layer over the real game screen, on the practice engine.

## Script (pt-BR source)
| Step | Text | Action |
|---|---|---|
| 1 | "Oi! Eu sou o Boneco. Descubra a palavra antes que eu suma." | "Começar" |
| 2 | "São 4 letras, e a categoria já ajuda. Toque no A." | taps A |
| 3 | "Boa! Uma letra abre todas as iguais, até com acento." | "Entendi" |
| 4 | "Agora vamos errar de propósito. Toque no E." | taps E |
| 5 | "Ai! Cada erro leva um pedaço de mim. No 5º, eu sumo." | "Entendi" |
| 6 | "Travou? Use uma dica. Ela custa 5 pontos, mas esta é por minha conta." | "Usar dica −5" |
| 7 | "Agora é com você. Me salve!" | plays freely |
| Win | "Você me salvou!" · +20 pts · how the next games score | "Continuar" |
| Sign-in | "Quer guardar seus pontos e entrar no ranking?" | "Entrar com Google" / "Agora não" |
| Ranking | account: "Este é você! …" · guest: example, labelled "Exemplo" | "Entendi" |
| History | always an example, labelled "Exemplo": a new player has no closed period yet | "Jogar valendo pontos" / "Ir para o início" |

### Word per language
| Language | Word | Guided letter | Deliberate mistake | First hint | Step 3 says |
|---|---|---|---|---|---|
| pt | MAÇÃ (Frutas) | A (opens A, Ã) | E | "Nasce em árvore e cabe na mão." | same letters open together, accents included |
| en | APPLE (Fruits) | P (opens both) | O | "Grows on a tree and fits in your hand." | same letters open together |
| es | ARAÑA (Animales) | A (opens three) | E | "Es pequeña y vive en los rincones." | same letters open together; N also opens Ñ |

Three hints per word, vaguest first, as in the real game; the other two are written with the plan (pt: the last one is "A bruxa deu uma para a Branca de Neve."). PIÑA was dropped: it is ANANÁ in part of Latin America (D-65). Letter counts and letters in the texts are placeholders, never fixed.

## Rules
1. **Who sees it:** no points, no solved word, no open game on the profile, and the guide not finished or skipped on this device. The word of the day never opens it.
2. **It looks like the real game:** same header ("Partida", level and points), category, figure, errors, word, "Dicas" card and keyboard, same sizes and labels. Only the balloon, the arrow and "Pular" are added; no control is recolored or shown as disabled.
   - **Animated arrow** (steps 2 to 6) on what to touch: the letter, "Entendi" or "Usar dica −5". It moves about 10 dp back and forth; still when the phone's animations are off.
   - Only that control reacts. Touching anything else makes the arrow jump once; the screen reader says what to touch.
   - Step 6 takes the hint at once, without the real game's confirmation; hints in the guide cost nothing.
   - In step 7 the arrow is gone and the short balloon beside the figure leaves on the first key.
3. **Step 7** follows the normal rules with the 4 errors left. Losing shows "Tentar de novo", which restarts step 7; no bonus until the word is solved.
4. **"Pular"** marks the guide as seen and opens a normal game. No bonus; finishing it later through Settings › "Como jogar" still gives it.
5. **Back** asks nothing and goes Home; the guide starts over on the next "Jogar". The same after the app is killed, except after the win: then it ends on Home.
6. **Bonus:** requested when the word is solved. The number shown comes from the server config. Already received: the win screen shows no bonus card, not even without connection. "Continuar" waits for the answer, 8 seconds at most; after that the claim is kept as in rule 7.
7. **No connection:** the guide opens from Home, which needs a connection, but does not need one after that. If it drops, the claim is kept for that same player and sent later ("Seus 20 pontos chegam quando a conexão voltar"), and sign-in, ranking and history are skipped.
8. **Sign-in into an account that already has progress:** a guest whose only progress is the bonus does not get the D-34 warning; there is nothing of theirs to lose. Any played game keeps the warning.
9. **Signed in already** (guide replayed from Settings): the sign-in step is skipped.
10. **Ranking without a nickname:** the own row keeps today's "Escolha um apelido…" and the balloon says the same. "Este é você!" only when the own row is there; without points today the balloon only presents the three rankings.
11. **Suite:** a session started by `qa_guest` or the QA login skips the guide. `qa_guide` (`dev` only): `false` marks it as seen, `true` lets it open again. The suite starts clean without extras, so its start adds `qa_guide=false` (changed 2026-12-25, with the plan).
12. **Server without the bonus** (`F-020`; both environments have it since 2026-12-25): the guide and "Como jogar" stay hidden.
13. **Double tap:** for 400 ms after a step or screen changes, taps are ignored, so the second one never presses the next control.

## Approaches
| Option | Trade-off |
|---|---|
| **Guide layer over the real game screen (chosen)** | Teaches the screen the player will use and follows its changes; needs care to keep guide logic out of `GameController` |
| Separate screen | Isolated, but duplicates keyboard, figure and hints, and drifts from the game |
| Picture slides | Cheapest, but nobody learns by doing; against the intent |

## App
- `shared/guide/`: a state machine (step, expected action, text key), pure and tested; `PracticeGame` with the fixed word as the engine. `GameController` does not learn about the guide.
- `GameScreen` gains optional inputs: the control that reacts, the arrow target and the balloon. Absent = today's screen.
- **The balloon covers what the step does not use:** the "Dicas" card in steps 2 to 5, the keyboard in step 6. While covered, those elements are out of the UI dump (`AGENTS.md` §8, overlap): never the control of that step. The arrow follows the measured position of its target, brought into view first on short screens, and never catches touches.
- New standard components `GuideBalloon` and `GuideArrow` in `ui/components/`, with their `[R-UISTD]` rows; the arrow color joins the palette in `ui/theme/Color.kt`, both themes.
- Example ranking and history: fixed rows from resources, invented names, no request.
- Settings gains "Como jogar" (guest and account).
- Tags with prefix `guide_`, listed in `PROJECT_CONTEXT.md` §10 in the same commit; texts in the three languages.
- Screen reader: each balloon is announced when its step opens; what to touch is said in the text, never by the arrow alone.
- Log: `event guide step <n>`, `skipped`, `finished`, `bonus <granted|already|pending>`.

## Database (request `F-020`, owned by `db-save-the-stickman`)
- One idempotent RPC that grants the bonus once per player, guests included; the amount lives in `game_rules`.
- Counted in `total_points`, `month_points`, level and the daily, weekly and monthly rankings, snapshots included.
- The app can read whether the player already received it.
- The server cannot prove the guide was played: accepted, since it is worth 20 points once. A new account or guest can receive it again; also accepted.

## Out of scope
Google Play Games, guests in the real ranking, explaining levels, streak or word of the day, a guide for the other screens.

## Done when
- A new guest finishes the guide in each language, gets 20 points once and reaches a normal game by every path: account, "Agora não", "Pular".
- With an account and a nickname, the own row shows the bonus in the ranking.
- Who already played never sees it; replaying it gives nothing more.
- Losing the connection midway keeps the bonus for later.
- The suite's existing scenarios pass with `qa_guide=false` on the clean start.

## Risks
- **Too long:** 12 screens before the first real game. "Pular" is always there, and the log shows where people leave.
- **Rankings of quiet days** fill with 20-point players. The amount is a config value.
