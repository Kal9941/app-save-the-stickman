# R3-01 Offline practice — design

> Status: approved by the operator 2026-12-14 (decisions and mockups; artboards 25–28, page "R3 · treino offline" of the mockups canvas). Implements `ROADMAP.md` R3-01 / D-24.

## Intent
When the connection drops (subway, plane), the player keeps playing hangman instead of staring at "Sem conexão". Practice never touches the competition: no points, no level, no ranking, no server call. Success: from the Offline screen, one tap starts a word that plays exactly like the online game, and the player is pointed back to scored play once the internet returns.

- **Goals:** play locally from a bundled word pack; same feel as the online game (category, hangman, 5 errors, A–Z keyboard with accent folding, hints).
- **Non-goals:** scoring, stats, streaks, resuming an abandoned practice word, choosing difficulty, an entry on Home.
- **Anti-goals:** shipping online words in the APK (D-24: online answers would leak); practice looking like scored play (the player must never think a practice win counted).

## Operator decisions (2026-12-14)
| Topic | Decision |
|---|---|
| Entry | Only the Offline screen: "Treinar sem internet" under "Tentar de novo" |
| Hints | Free, up to 3 per word |
| Word pack | Built by `bd-jogo-forca` with its word tooling (`F-008`), ~150 words (50 easy · 50 medium · 50 hard), disjoint from the online pool |
| Next word | Mixed difficulties, no repeat until all 150 were played, then start over |
| App closed mid-word | The word is lost (not saved) |
| Internet back | Offered only on the practice Result ("A internet voltou" → "Jogar valendo pontos"); a word in progress is never interrupted |
| Mockups | Artboards 25 (Offline + practice), 26 (practice game, blue "Treino · sem pontos" badge, "Dica grátis"), 27 (practice Result: errors and hints instead of points, "Próxima palavra" / "Sair do treino"), 28 (Result with "A internet voltou") |

## Approaches considered
- **A — Local game source behind the existing controller and screens (chosen).** A pure `PracticeEngine` in `shared` reproduces the db's rules and produces the same `GameState`; a `PracticeSource : GameSource` plugs it into the unchanged `GameController`, so the Game screen, keyboard and hangman are reused. Costs one engine that must match the db's rules, pinned by unit tests.
- **B — Separate practice controller and screens.** Free to diverge, but duplicates the keyboard, hangman and pending-letter logic and drifts from the online game.
- **C — Cache online words while online.** Breaks D-24 (answers on the device) and fails on a first offline launch. Rejected.

## Design (approach A)
- **Pack:** `F-008`'s JSON copied to `androidApp/src/main/assets/practice/words.json` (`version` + words: `category`, `word`, `difficulty`, `hints[3]`); parsed in `shared` with `ConfigJson`.
- **Engine (`shared/practice`):** masking (`_` per hidden letter, space and hyphen always shown, accented letters revealed by their base letter: the db's `translate` table `ÁÀÂÃÄÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÇÑ → AAAAAEEEEIIIIOOOOOUUUUCN`), guess hit/miss, 5 errors (D-07; the cached `game_rules.max_errors` when the app has it, else 5), status won/lost, hints in order, free (`hintCost` 0). Output is a `GameState` with `kind = practice`, no `breakdown`, no `profile`.
- **Deck:** picks a random unplayed word across difficulties; the played list (word indexes + pack `version`) is kept on the device through the existing `SettingsStore` (SharedPreferences, `PrefsSettingsStore`); a new `version` or an exhausted pack starts over.
- **Controller:** `GameController` gains an offline start for practice (no session, no profile, no network). Free hints skip the confirm dialog (my call: the dialog exists to confirm a cost).
- **Screens:** Offline screen adds the practice button; Game shows "Treino" in the header and the "Treino · sem pontos" badge, hint button "Dica grátis"; a practice Result (no points card, no level footer, no LevelUp) with "Próxima palavra" / "Sair do treino", plus the "A internet voltou" card when connectivity is back (Android `ConnectivityManager` callback, read at Result time).
- **Navigation:** practice runs on the Game and Result routes with a practice flag; "Sair do treino" returns to the Offline screen; "Jogar valendo pontos" opens a normal game.
- **Testability:** new tags follow `[R-SELECTOR]` and go to `PROJECT_CONTEXT.md` §10; the suite can cut the network with `adb shell svc wifi disable` / `svc data disable`.

## Left to the builder
Tag names, string keys, the settings key, file split inside `shared/practice`, how the practice flag rides the routes. Version goes to **0.4.0.1** (a delivered feature, `[R-VERSION]`).

## Dependency
`F-008` (word pack) in `bd-jogo-forca`. Everything except the bundled file can be built and unit-tested with a small fixture pack before it arrives.
