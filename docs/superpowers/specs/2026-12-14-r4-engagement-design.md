# R4-01 Engagement — design

> Status: approved by the operator 2026-12-14 (decisions and mockups; artboards 29–31, page "R4 · engajamento" of the mockups canvas). Implements `ROADMAP.md` R4-01. DB side: `bd-jogo-forca` `F-009`.

## Intent
Bring the player back every day and give everyone a race that restarts each week, so a late joiner still has a chance. Success: a logged-in player sees their streak on Home, earns a visible bonus at milestones, and finds a weekly ranking next to the daily and overall ones.

- **Goals:** daily streak of won words of the day with milestone bonuses; weekly ranking of points; settle ads (D-12) before R5.
- **Non-goals:** streak for guests, streak freezes, streak in the ranking rows, notifications/reminders, prizes for the weekly winner.
- **Anti-goals:** a streak the device can fake (clock change) — everything is computed on the server (D-08); a bonus so big it decides the overall ranking.

## Operator decisions (2026-12-14)
| Topic | Decision |
|---|---|
| Streak day | Winning the word of the day (login only); a lost or skipped day resets to 0 |
| Reward | Milestone bonus: 3 → +10 · 7 → +25 · 15 → +50 · 30 → +100, then +100 every 30 days; tunable config |
| Where shown | Home daily card ("Sequência de N dias", next bonus) and the daily Result (row "Sequência de N dias +25" at a milestone, next milestone line) |
| Weekly ranking | Points earned Monday 00:00 → Sunday 23:59 (BRT), resets Mondays; tabs Diário · Semanal · Geral |
| Ads (D-12) | **No ads at launch**; revisit after launch with real players (R5-03 Data safety stays ad-free) |

## Approaches considered
- **A — Server computes streak, bonus and weekly sums (chosen).** Streak updated when the daily ends; bonus added to that game's points after the ×2, shown as a breakdown row; weekly = a new `get_ranking` kind over `games.points`/`finished_at`. The app only renders. Fits D-08 and the existing breakdown/ranking contracts.
- **B — Streak on the device.** Fakeable by changing the clock and breaks D-08. Rejected.
- **C — Separate weekly points table.** Duplicates what `games` already holds. Rejected.

## Design (approach A)
- **DB (`F-009`):** streak + milestone config; `breakdown.streakDays`/`streakBonus`; `daily_status.streak`/`nextMilestone`/`nextBonus`; `get_ranking('weekly')`.
- **App:** models read the new fields (all optional, so older states still parse); Home daily card shows the streak line and the next bonus when `streak > 0` (or the "start" hint at 0 — builder's call on copy within the mockup's tone); daily Result adds the streak row when `streakBonus > 0` and the next-milestone line; Ranking gains the middle tab `weekly` with its caption; `RankingRoute(tab)` accepts `weekly`.
- **Order of points (my call):** the bonus is outside the ×2 and inside `total`, so level, overall and weekly need no extra rule.
- **Testability:** new tags per `[R-SELECTOR]`; the suite reads streak numbers from tags, and pgTAP covers day gaps in the db.

## Left to the builder
Tag names, string keys, copy for streak 0, flame icon (theme color), how the Result lays out the next-milestone line. Version **0.5.0.1** on delivery (`[R-VERSION]`).

## Dependency
`F-009` (db). App models and screens can be built and unit-tested against fixtures before it lands; the phone check waits for `dev`.
