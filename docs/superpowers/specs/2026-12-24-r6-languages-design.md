# R6-09 Portuguese, English and Spanish: design

> Approved by the operator on 2026-12-24 (decisions D-61 to D-66). Replaces D-51 (Brazil only, pt-BR listing only). Mockups come before any UI code (D-21).

## Intent
The game launches worldwide. A player reads the app and guesses words in their own language, and can switch language in Settings at any time.

## Decisions
- **D-61 One language option:** Settings › "Idioma" with Português, English, Español. It changes texts, words, hints and categories together. First open follows the phone; any other language → English.
- **D-62 One world ranking:** points, level, streak and rankings add up in any language.
- **D-63 `Ñ`:** the keyboard stays A–Z in every language and `N` reveals `Ñ` (D-13). Words where N instead of Ñ gives another meaning (AÑO / ANO) stay out of the Spanish list.
- **D-64 Worldwide launch, Europe included,** with the three languages ready: production waits for them. The closed test (`R6-05`) goes on in Portuguese meanwhile.
- **D-65 Words:** 900 online + 150 practice per new language before the launch (1,800 + 300 in total).
- **D-66 Names and variants:** "Salve o Boneco" · "Save the Stickman" · "Salva al Monigote"; US English, neutral Latin American Spanish ("tú"). Availability of the names not checked yet.

## How the word language works
1. **Native lists, never translations.** Each language has its own words, hints, categories and difficulty.
2. **The app sends the language when a game starts.** No language sent (older versions) = Portuguese.
3. **An open game ends in the language it started in.** The new language counts from the next game. The game says its language, so the category and hints stay consistent with the word.
4. **Word of the day:** one per language and day, one attempt per player and day in total. After it starts, switching language shows that same attempt, never a second one.
5. **Repetition** (D-17): no repeated word until the pool of that language runs out.
6. **Offline practice:** one 150-word pack per language inside the app; each language keeps its own progress in the pack.

## Approaches
| Part | Chosen | Set aside |
|---|---|---|
| Words in the db | `language` on `categories`, `words`, `daily_words`; same draw functions | One table per language: rules and tests three times |
| Switching | Android per-app language (AppCompat `setApplicationLocales`; also in the system settings from Android 13) | Own preference + context wrapper: more code, notifications and dates may use the wrong language |
| Content | Written natively, same blind evaluation as the current words | Translating the list: hints and difficulty do not carry over |

## Database (request `F-018`, owned by `db-save-the-stickman`)
- `language` (`pt` / `en` / `es`, default `pt`): category name and word unique per language (HOTEL exists in all three); `daily_words` keyed by day + language.
- `start_or_resume_game`, `start_daily`, `daily_status` take an optional `p_language`, default `pt`; one function each, not an overload, so old calls stay valid (D-38). The game state returns `language`.
- An open game is returned as it is, whatever the language asked. The one-daily-per-day rule stays per player.
- An unknown language is refused with its own error code.
- Nickname filter: Spanish terms, more English terms (D-40).
- Test players' words are looked up by language too.
- The request for the words states the no-regional-terms rule (see Content) as an acceptance criterion.
- Pools checked per language by pgTAP: 30 words per category × difficulty, hints never contain the word.

## App
- `values/` becomes English (fallback for every other language), `values-pt/` gets the current texts unchanged, `values-es/` is new. A test compares the keys and placeholders of the three.
- Out of the code and into resources or the locale: month names, dates, thousands, ordinals ("3º" → "#3" in English), week ranges.
- `MainActivity` moves to `AppCompatActivity`. Language splits are turned off in the bundle: Play would otherwise install only the phone's language.
- Settings › Aparência gets the row "Idioma" (current language) → sheet with the three names, each in its own language. No restart by the player.
- Home and the word-of-the-day card reload after a switch. The 9:00 reminder uses the language set at that moment.
- Privacy and Terms links open the page in the app's language.
- Rankings, daily word and level still turn at 00:00 in Brasília for everyone; the captions show the player's local time.
- Layout check with the longest texts, both themes, font at 130%.

## Content
- 10 categories × 3 difficulties × 30 words per language, in 3 batches of 300 (the first one already allows testing), plus the 150-word practice pack, separate from the online pool.
- **No regional terms, same rule as the Portuguese words** (operator, 2026-12-24): word, hints and category must be understood in every country of that language. Spanish: nothing that changes name between countries (e.g. PALTA / AGUACATE, AUTOBÚS / CAMIÓN / GUAGUA). English: nothing that differs between the USA and the other countries (e.g. SOCCER / FOOTBALL, COLOR / COLOUR). Hints do not depend on local culture either. The blind evaluation gets this as a rejection reason.
- Left out: brands, offensive or ambiguous words, and the `Ñ` cases of D-63.
- Each word passes the blind evaluation. Online words stay out of public git, as today.
- A native reader should check a sample in each language. **Open:** who.

## Pages, store and privacy
- Privacy policy, Terms, deletion page and home of `salve-o-boneco` in the three languages, with a language link.
- Store listing, 4 screenshots and feature graphic per language; content rating and Data safety reviewed for the new countries.
- **Europe (GDPR / UK GDPR): needs a professional's confirmation before the production launch.** To ask: whether a representative in the EU and in the UK is required, legal basis for the crash reports, minimum age per country, transfer of data to Brazil and the USA, and retention.
- Nicknames and reports now come in three languages; the operator's review (D-60) covers them.

## Out of scope
Separate app and word languages, ranking per language, other languages, European Portuguese and European Spanish, a day turn per time zone, choosing the word's difficulty.

## Stages
| # | Stage | Depends on |
|---|---|---|
| 1 | Mockups: Settings row, language sheet, Home, Game and Ranking in English and Spanish | this design |
| 2 | Db `F-018`: language in words, draws and daily word | this design |
| 3 | App: texts in three languages, switch, formats | 1 |
| 4 | App: words by language, daily word, practice packs | 2, 3 |
| 5 | Words: 3 batches per language + practice packs | 2 (format) |
| 6 | Pages, store listing, GDPR confirmation | names checked |
| 7 | Suite `T-NNN`: switch, game in each language, open game across a switch, daily word once, old behavior in Portuguese | 4, first batch |
| 8 | `prod`: migration and words, new AAB, closed test with the languages, countries opened | 5, 6, 7 |

## Done when
- Each language: play, use hints, win, lose, daily word, practice and ranking with no text in another language.
- Switching mid-game keeps the open game; a second daily attempt is impossible in any language.
- Version 0.10.0.1 still plays in Portuguese against the new database.
- 900 words per language online on `prod`, practice packs in the app, pages live, GDPR points confirmed.

## Risks
- **Words are the largest part**, and a weak list hurts the game more than a missing language; the batches allow stopping to correct.
- **GDPR can delay the launch.** Fallback: open the other countries first and Europe later.
- The review of nicknames by one person may not keep up with a worldwide audience.
