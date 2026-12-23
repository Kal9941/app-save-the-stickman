# R6-08 — Report and hide nicknames, Terms of use (design)

Date: 2026-12-23 · Operator decision D-60 (`.agents/ROADMAP.md` §8 P0-01) · Mockups 65–71 approved 2026-12-23 (canvas page "R6 · apelidos").

## Intent

Nicknames typed by players are shown to every other player in the ranking. Google Play's user-generated content policy (https://support.google.com/googleplay/android-developer/answer/9876937) asks for accepted terms, in-app reporting, in-app blocking and ongoing moderation. It does not name nicknames; reading them as covered is our interpretation, taken to remove the risk before asking for production access.

## Goals

1. A player reports an offensive nickname, or hides a player, from the ranking.
2. A nickname reported by 3 different players disappears for everyone until the operator decides.
3. A refused nickname is erased and blocked; the player picks another one for free and keeps the points.
4. Nobody saves a nickname without being shown the Terms of use.

## Non-goals / anti-goals

- No admin screen, no chat, no report reasons, no appeal flow in the app.
- No penalty on points, level or history. No automatic erasing: only the operator erases.
- A report never reveals who sent it, to the reported player or to anyone in the app.
- No change for guests: the ranking already needs an account (D-19).

## Constraints

- `prod` contract changes are additive (D-38): 0.9.2.1 is installed and must keep working.
- Data access only through RPCs (`[R-SEC]`); schema and RPCs belong to `db-save-the-stickman` (one `F-NNN`).
- The closed test starts with 0.9.2.1 (30) without waiting for this.

## Approaches

| | What | Trade-off |
|---|---|---|
| **A (chosen by the operator)** | Free nickname + report, hide, terms, review | Meets each point of the policy; needs db work and the operator reviewing |
| B | Nicknames assembled from fixed words | Nothing to moderate; loses the free choice, weakens the paid change (R6-07), converts existing names |
| C | Email link to report | Cheapest; covers neither blocking nor terms |

## Behavior

- **Ranking row:** "⋮" at the end of every row except the caller's own. Opens a bottom sheet: "Denunciar apelido", "Ocultar jogador".
- **Report:** confirmation dialog → "Denúncia enviada. O jogador foi ocultado para você." It also hides the player. One report per player and nickname; a repeat answers as success and counts nothing.
- **Hide:** only for the caller, stored in the account. The row keeps position and points and reads "Jogador oculto"; its "⋮" offers "Mostrar jogador".
- **Under review (3 different reporters):** the row reads "Apelido em análise" for everyone else, with no "⋮". A row the caller hid keeps reading "Jogador oculto". The owner still sees the own nickname and is not told about the review.
- **Operator approves:** back to normal; that nickname can no longer go under review by reports. **Operator refuses:** nickname erased and added to the blocked names; on the next visit to the ranking the owner gets "Seu apelido foi removido" (mockup 71) and picks another one, spending no change.
- **The player changes the nickname during a review:** the new one shows normally. Refusing the old one then only blocks that name.
- **Terms:** the nickname dialog, in every free mode (choose, change, removed), shows "Ao salvar, você aceita os Termos de uso. Apelidos ofensivos são removidos." with a link that opens the page in the browser.
- **Errors:** offline or server failure → notice, the row does not change. Nickname changed or account deleted since the list was loaded → the list reloads with "Esse apelido mudou. Lista atualizada."

## Database contract (request `F-017`; names and SQL are the db's call)

- `get_ranking` rows gain `ref` (opaque random id of the player, never the auth user id) and `status` `visible` | `hidden` | `review`. `nickname` is `null` when not `visible`: 0.9.2.1 already skips rows without a nickname, so it never shows a hidden one.
- `me` gains `nicknameRemoved` (true from the refusal until a new nickname is saved).
- `report_nickname(ref, nickname)`: hides + reports; the nickname seen is sent so the report is about that name; an error of its own when it changed; own row refused; at most 20 new reports per account per day.
- `hide_player(ref)`, `show_player(ref)`: idempotent; own row refused.
- All three: account only (`JF001`, `JF015`), RLS on every new table, no direct client access, denied paths tested.
- Operator side (SQL editor, never callable by clients): a list of reported nicknames with the number of reporters and dates, plus approve and refuse functions.
- Deleting an account deletes its hides, the reports it sent and the reports about it; a review already open for another player stays open.

## App

- `shared/ranking`: `RankingEntry` and `RowView` carry `ref` and `status` (missing → `visible`, no "⋮": an older db just shows no menu). A new class behind a `ModerationSource` seam runs report, hide and show, then reloads the tab. `rankingView` keeps the hidden and review rows it now receives.
- `androidApp`: "⋮" and the texts in `RankRow`; a player sheet; report dialog through `StandardDialog`; terms line in `NicknameDialog`; removed variant of the same dialog, opened in place of the first-choice prompt. Every new element has a `testTag`, checked in light and dark theme, touch targets 48 dp.
- Log events never carry the nickname or the `ref`.
- Version: 0.10.0.1 (code 31), a feature bump (`[R-VERSION]`).

## Outside the app

- **Terms page** at `https://kal9941.github.io/salve-o-boneco/termos/`: what the game is, nickname rules, what is forbidden, what happens after a report, contact. Text approved by the operator before publishing.
- **Privacy policy:** a line on reports and hidden players.
- **Play Console:** `docs/store/PLAY_CONSOLE_ANSWERS.md` §3 changes the "no report button" answer; the content rating questionnaire is sent again only if it asked that.

## Order

1. `F-017` on `dev`, terms page draft. 2. App on `dev`, tests, `T-NNN` + APK for the suite. 3. Operator approves the terms and the migration on `prod`. 4. AAB 31 to the internal track, then to the closed test.

## Done when

- Unit tests cover the row states, report, hide, show, the changed-nickname error, a failure path and the removed dialog.
- The suite passes report, hide, undo, review with 3 accounts and the removed nickname on `dev`.
- On the Play-installed build: the terms link opens and a report reaches the operator's list on `prod`.

## Calls made here, open to correction

- The owner is not told while the nickname is under review.
- Players who already have a nickname meet the terms on their next change; today they are test accounts.
- The acceptance is not stored: the dialog cannot be saved without showing it.
- Nothing warns the operator of a new report: the list is checked weekly, and the automatic hiding covers the wait.
