package com.kal9941.forca.ui.screens.result

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.dailyResetText
import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.game.ResultSummary
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import com.kal9941.forca.shared.daily.DailyPlace
import com.kal9941.forca.shared.daily.Streak
import com.kal9941.forca.ui.components.DailyBadge
import com.kal9941.forca.ui.components.PracticeBadge
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons

/** Win and lose results (P0-02 artboards `Win`, `Lose`); numbers exactly as the server scored them. */
@Composable
fun ResultScreen(
    summary: ResultSummary,
    onNext: () -> Unit,
    onHome: () -> Unit,
    place: DailyPlace? = null,
    /** Daily won (R4 artboard 30): the next milestone line under the place card. */
    streak: Streak? = null,
    onRanking: () -> Unit = {},
    onNickname: () -> Unit = {},
    /** Practice only (R3 artboard 28): validated internet is back, offer scored play. */
    online: Boolean = false,
    onPlayOnline: () -> Unit = {},
) {
    BackHandler(onBack = onHome)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.lg).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Spacer(Modifier.height(Spacing.xl))
            if (summary.daily) DailyBadge("result_text_daily_badge", Modifier.align(Alignment.CenterHorizontally))
            if (summary.practice) PracticeBadge("result_text_practice_badge", Modifier.align(Alignment.CenterHorizontally))
            Text(
                stringResource(if (summary.won) R.string.result_win_title else R.string.result_lose_title),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.testTag("result_text_title"),
            )
            Text(
                stringResource(if (summary.won) R.string.result_word_was else R.string.result_lose_word_was),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("result_text_word_label"),
            )
            Text(summary.word, style = MaterialTheme.typography.displayMedium, modifier = Modifier.testTag("result_text_word"))
            if (summary.practice) {
                PracticeCard(summary)
                if (online) OnlineCard()
                Spacer(Modifier.weight(1f))
                PracticeButtons(online, onNext, onHome, onPlayOnline)
                return@Column
            }
            if (summary.won) WinCard(summary) else LoseCard(summary)
            if (summary.daily && place != null) PlaceCard(place, onNickname)
            if (summary.daily && summary.won) StreakNext(streak)
            Spacer(Modifier.weight(1f))
            if (summary.daily) {
                // one attempt per day: no "Próxima palavra"; the ranking of today is the next step (artboard 16)
                PrimaryButton(stringResource(R.string.home_ranking), onRanking, "result_button_ranking")
            } else {
                PrimaryButton(
                    stringResource(if (summary.won) R.string.result_next else R.string.result_retry),
                    onNext,
                    "result_button_next",
                )
            }
            SecondaryButton(stringResource(R.string.back_to_home), onHome, "result_button_home")
        }
    }
}

/** "Próximo bônus aos M dias: +B…" (R4 artboard 30); nothing without a next milestone. */
@Composable
private fun StreakNext(streak: Streak?) {
    val milestone = streak?.nextMilestone ?: return
    val bonus = streak.nextBonus ?: return
    Text(
        stringResource(R.string.result_streak_next, bonus, milestone),
        style = MaterialTheme.typography.bodySmall,
        color = ForcaThemeExt.colors.muted,
        modifier = Modifier.fillMaxWidth().testTag("result_text_streak_next"),
    )
}

/** Practice result (R3 artboard 27): errors and hints instead of points. */
@Composable
private fun PracticeCard(s: ResultSummary) {
    StandardCard(tag = "result_card_practice") {
        ScoreRow(
            stringResource(R.string.practice_errors),
            stringResource(R.string.practice_errors_value, s.errors, s.maxErrors),
            "result_text_practice_errors",
        )
        ScoreRow(stringResource(R.string.practice_hints_used), s.hintsUsed.toString(), "result_text_practice_hints")
        Text(
            stringResource(R.string.practice_note),
            style = MaterialTheme.typography.bodySmall,
            color = ForcaThemeExt.colors.muted,
            modifier = Modifier.testTag("result_text_practice_note"),
        )
    }
}

/** "A internet voltou" (R3 artboard 28): shown on the practice Result only, never during a word. */
@Composable
private fun OnlineCard() {
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = ForcaThemeExt.colors.currentTint,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().testTag("result_card_online"),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                stringResource(R.string.practice_online_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("result_text_online_title"),
            )
            Text(stringResource(R.string.practice_online_body), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PracticeButtons(online: Boolean, onNext: () -> Unit, onExit: () -> Unit, onPlayOnline: () -> Unit) {
    if (online) {
        PrimaryButton(stringResource(R.string.practice_play_online), onPlayOnline, "result_button_play_online")
        SecondaryButton(stringResource(R.string.practice_continue), onNext, "result_button_practice_next")
    } else {
        PrimaryButton(stringResource(R.string.result_next), onNext, "result_button_practice_next")
        SecondaryButton(stringResource(R.string.practice_exit), onExit, "result_button_practice_exit")
    }
}

@Composable
private fun WinCard(s: ResultSummary) {
    StandardCard(tag = "result_card_points") {
        val difficulty = when (s.difficulty) {
            Difficulty.Easy -> R.string.difficulty_word_easy
            Difficulty.Medium -> R.string.difficulty_word_medium
            Difficulty.Hard -> R.string.difficulty_word_hard
        }
        ScoreRow(stringResource(difficulty), stringResource(R.string.value_plus, s.base), "result_text_base")
        ScoreRow(
            pluralStringResource(R.plurals.errors_spare, s.errorsLeft, s.errorsLeft),
            stringResource(R.string.value_plus, s.errorBonus),
            "result_text_bonus",
        )
        if (s.hintsUsed > 0) {
            ScoreRow(
                pluralStringResource(R.plurals.hints_used, s.hintsUsed, s.hintsUsed),
                stringResource(R.string.value_minus, s.hintPenalty),
                "result_text_hints",
            )
        }
        s.multiplier?.let { m ->
            ScoreRow(
                stringResource(R.string.result_daily_multiplier),
                stringResource(R.string.result_daily_multiplier_value, m),
                "result_text_daily_multiplier",
            )
        }
        // R4-01: milestone bonus, outside the ×2 and already in the total
        val streakDays = s.streakDays
        if (streakDays != null && s.streakBonus > 0) {
            ScoreRow(
                pluralStringResource(R.plurals.streak_days, streakDays, streakDays),
                stringResource(R.string.value_plus, s.streakBonus),
                "result_text_streak",
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        val noScore = when (s.noScore) {
            null -> null
            "too_fast" -> stringResource(R.string.result_no_score_too_fast)
            "repeat" -> stringResource(R.string.result_no_score_repeat)
            "daily_cap" -> stringResource(R.string.result_no_score_daily_cap)
            else -> stringResource(R.string.result_no_score_other)
        }
        if (noScore == null) {
            ScoreRow(stringResource(R.string.result_total), stringResource(R.string.points_plus, s.total), "result_text_total", strong = true)
        } else {
            // anti-farm (B-013): the reason instead of "+0"
            Text(noScore, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("result_text_no_score"))
        }
        s.progress?.let { p ->
            Text(
                stringResource(R.string.game_header_level, p.level, p.points),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("result_text_level"),
            )
            if (p.nextLevel != null && p.nextMinPoints != null) {
                Text(
                    stringResource(R.string.result_next_level, p.nextLevel!!, p.nextMinPoints!!),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForcaThemeExt.colors.muted,
                    modifier = Modifier.testTag("result_text_next_level"),
                )
            }
        }
    }
}

@Composable
private fun LoseCard(s: ResultSummary) {
    StandardCard(tag = "result_card_points") {
        Text(
            stringResource(R.string.game_category, s.category),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag("result_text_category"),
        )
        ScoreRow(stringResource(R.string.result_points_word), s.total.toString(), "result_text_total", strong = true)
        Text(
            stringResource(R.string.result_lose_note),
            style = MaterialTheme.typography.bodySmall,
            color = ForcaThemeExt.colors.muted,
            modifier = Modifier.testTag("result_text_lose_note"),
        )
    }
}

/** Today's position (artboard 16): "Nº no ranking de hoje", the nickname prompt, or "não pontuou". */
@Composable
private fun PlaceCard(place: DailyPlace, onNickname: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = ForcaThemeExt.colors.currentTint,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            when (place) {
                is DailyPlace.Ranked -> {
                    Text(
                        stringResource(R.string.daily_position, place.position),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("result_text_daily_rank"),
                    )
                    PlaceText(dailyResetText(R.string.result_daily_position))
                }
                DailyPlace.NotScored -> PlaceText(dailyResetText(R.string.result_daily_not_scored))
                DailyPlace.NeedsNickname -> Column(Modifier.weight(1f)) {
                    PlaceText(stringResource(R.string.ranking_me_needs_nickname_daily))
                    TextButtonStd(stringResource(R.string.ranking_choose_nickname), onNickname, "result_button_nickname")
                }
            }
        }
    }
}

@Composable
private fun PlaceText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("result_text_daily_position"))
}

@Composable
internal fun ScoreRow(label: String, value: String, tag: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag("${tag}_label"),
        )
        Text(
            value,
            style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
            color = ForcaThemeExt.colors.points,
            modifier = Modifier.testTag(tag),
        )
    }
}
