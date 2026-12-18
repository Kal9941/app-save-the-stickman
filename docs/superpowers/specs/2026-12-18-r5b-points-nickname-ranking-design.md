# R5 part B — scoring help, nickname limit, monthly ranking (design)

Date: 2026-12-18 · Operator decisions D-43 to D-46 (`.agents/ROADMAP.md` §8 P0-01) · Items `R5-04`, `R5-05`, `R5-06`, `R6-07`.

## Intent

Three small improvements before the Play launch, asked by the operator on 2026-12-18:

1. Players do not understand how points work: a "?" on the Points screen opens a detailed, intuitive explanation.
2. The daily ranking should reward everything played today (not only the word of the day) and the all-time ranking becomes a monthly one, so new players can compete. Every reset is explained (Brasília time, UTC−3), the player sees where they finished when a period turns, and can look back at their own history.
3. Nickname changes are limited: after the first choice, one free change; further changes are paid (Play Store item; the price is only shown by the Play Store).

Order of delivery (operator): 1 → 2 (limit only) → 3 (ranking). The purchase itself ships with the Play launch.

## Non-goals / anti-goals

- No price written anywhere in the app (the Play Store shows it).
- Levels do not change: they keep using lifetime points (D-17).
- No new ranking rules for guests: rankings still need an account (D-19).
- No real purchase before the app is on a Play track (Play Billing only works there).

## Part 1 — "Como funciona a pontuação" (R5-04, D-43) — app only

- Points screen header gets a "?" icon button (`points_button_help`) → new route `ScoringHelpRoute` (screen "Como funciona a pontuação", back arrow).
- Opens with a worked example card: "Palavra média, 2 erros, 1 dica → 20 + 12 (4 chances que sobraram × 3) − 5 = 27 pontos" (values from `difficulty_points` / `game_rules`; the example is computed, never hard-coded numbers).
- Short sections with icons, in this order: Pontos por palavra (base by difficulty) · Erros que sobraram (+3 each, max) · Dicas (−5 each, up to 3) · Palavra do dia (×2) · Sequência (streak bonus, from R4 rules) · Partida perdida (0, never negative) · Níveis (thresholds, never go down) · Rankings (what each tab counts and when it resets, Brasília time UTC−3) · Treino (no points).
- All numbers come from the server config already loaded for Points; offline → the screen uses the last loaded config or shows the Offline route like Points.

## Part 2 — Nickname limit (R5-05, D-44) — db + app; purchase R6-07

- Rule: the first nickname is free; then exactly one free change; after that a change needs a purchase.
- Existing players: the counter starts now — everyone who already has a nickname still has the free change.
- db (`F-NNN` to `bd-jogo-forca`): profile gains `nickname_changes_left` (or equivalent); `set_nickname` refuses a change with none left (new `JF0xx`); a read of the remaining changes for the app; a server-side credit function used later by the purchase verification (R6-07).
- App, nickname dialog in change mode:
  - free change left → note "Esta é sua troca grátis. Depois dela, trocar de apelido é pago." before confirming;
  - none left → Settings row reads "Trocar apelido" (no price); tapping opens a short dialog "Trocar de apelido é pago" with "Ver na loja" → Play purchase flow (R6-07). Until the store exists, "Ver na loja" shows notice "A troca paga chega com a versão da loja.".
- R6-07 (Play launch): Play Billing one-time consumable product, server verification (Supabase Edge Function + Play Developer API) that credits one change; product created by the operator in Play Console (price R$ 4,99 set there).

## Part 3 — Rankings Diário · Semanal · Mensal (R5-06, D-45, D-46) — db + app

- Tabs: **Diário** · **Semanal** · **Mensal** (Mensal replaces Geral).
- Diário: sum of points of every ranked word finished today (word of the day ×2 and streak bonus included); rows show "N pts"; tie → who reached that score first. Resets 00:00 America/Sao_Paulo.
- Semanal: unchanged (Monday 00:00 → Sunday 23:59 BRT).
- Mensal: points earned in the calendar month; tie → who reached it first; resets 00:00 of day 1 BRT.
- Each tab caption says what it counts and when it resets, "horário de Brasília (UTC−3)".
- Period snapshot (db): at each turn, the final standings of the closed period are stored per player (position, points, period). Feeds:
  - **Turn animation** (D-46): on the first Ranking visit after any turn (daily, weekly, monthly) in which the player was ranked, a short animated card "Você ficou em Nº no Diário de ontem / na semana passada / em <mês>" (one per turn, oldest first if several; dismiss with a tap). Shown once per turn (server marks it seen or the app keeps the last seen period per tab).
  - **Meu histórico**: button on the pinned "você" row → bottom sheet with the current tab's finished periods: Diário last 30 days, Semanal last 12 weeks, Mensal last 12 months; each row "Nº · N pts · <period>", best position highlighted.
- db (`F-NNN`): `get_ranking` for daily-by-points and monthly; snapshot table filled at the turn (pg_cron at 00:00 BRT, or lazily on first read of a closed period); RPCs for "unseen turns" and "my history". Levels unchanged.

## Approaches considered

- Ranking tabs: Diário · Mensal (fewer tabs) / Diário · Semanal · Mensal (chosen by the operator) / keep an all-time Geral.
- History: button on the "você" row with a bottom sheet (chosen) / a fourth tab / sheet with a chart.
- Help: own screen with an example (chosen) / bottom sheet.
- Nickname purchase: limit now, purchase with the Play launch (chosen) / everything at launch / limit without purchase.

## Left to the builder

- Exact icons and copy polish inside the approved mockups; tag names following `[R-SELECTOR]`.
- Snapshot mechanism (cron vs lazy) is the db session's call, as long as the turn time is 00:00 BRT and history is stable.
