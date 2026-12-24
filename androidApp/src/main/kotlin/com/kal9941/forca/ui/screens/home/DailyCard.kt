package com.kal9941.forca.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.currentReset
import com.kal9941.forca.ui.language.dailyResetText
import com.kal9941.forca.ui.language.oneFinalDot
import com.kal9941.forca.ui.language.resetUntilPhrase
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.DailyDims
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing
import com.kal9941.forca.shared.daily.Streak
import com.kal9941.forca.ui.components.StreakLine

/**
 * Word-of-the-day card on Home (R2 artboard 15, spec §14). The whole card is one clickable node carrying
 * `home_card_daily` ([R-SELECTOR] §8: never a tagged child under a same-size clickable sibling); the state
 * line is `home_text_daily_state`. [onTap] follows [dailyTap]; [onRetry] only for [DailyCardState.Failed].
 */
@Composable
fun DailyCard(
    state: DailyCardState,
    onTap: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onNickname: () -> Unit = {},
) {
    when (state) {
        DailyCardState.Locked -> LockedCard(onTap, modifier)
        is DailyCardState.Available -> HighlightCard(onTap, modifier, dailyResetText(R.string.daily_available_body), state.streak, showNext = true) {
            SecondaryButton(stringResource(R.string.daily_play), onTap, "home_button_daily", Modifier.width(DailyDims.actionWidth))
        }
        is DailyCardState.InProgress -> HighlightCard(
            onTap, modifier,
            pluralStringResource(R.plurals.daily_in_progress_body, state.errorsLeft, state.errorsLeft, resetUntilPhrase(currentReset(RankingKind.Daily))).let(::oneFinalDot),
            state.streak,
        ) {
            SecondaryButton(stringResource(R.string.daily_continue), onTap, "home_button_daily", Modifier.width(DailyDims.actionWidth))
        }
        is DailyCardState.Done -> DoneCard(state, onTap, onNickname, modifier)
        DailyCardState.Unavailable -> PlainCard(null, modifier) {
            Lines(stringResource(R.string.daily_title), dailyResetText(R.string.daily_unavailable_body))
        }
        // Loading = the retry in flight: same card, spinner on the button (R2-05 (5))
        DailyCardState.Failed, DailyCardState.Loading -> PlainCard(null, modifier) {
            Column(Modifier.weight(1f)) {
                Lines(stringResource(R.string.daily_title), stringResource(R.string.daily_failed_body))
                TextButtonStd(
                    stringResource(R.string.retry), onRetry, "home_button_daily_retry",
                    loading = state == DailyCardState.Loading,
                )
            }
        }
    }
}

@Composable
private fun LockedCard(onTap: () -> Unit, modifier: Modifier) {
    val dash = ForcaThemeExt.colors.muted
    val shape = RoundedCornerShape(Buttons.cardRadius)
    Surface(
        onClick = onTap,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            // drawn over the Surface's opaque background, inset by half the stroke: the whole dash shows (R2-05 (6))
            .drawWithContent {
                drawContent()
                val w = Buttons.border.toPx()
                drawRoundRect(
                    color = dash,
                    topLeft = Offset(w / 2, w / 2),
                    size = Size(size.width - w, size.height - w),
                    cornerRadius = CornerRadius(Buttons.cardRadius.toPx() - w / 2),
                    style = Stroke(width = w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(DailyDims.dashOn.toPx(), DailyDims.dashOff.toPx()))),
                )
            }
            .testTag("home_card_daily"),
    ) {
        CardRow {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = dash, modifier = Modifier.size(DailyDims.icon))
            Lines(stringResource(R.string.daily_locked_title), stringResource(R.string.daily_locked_body))
        }
    }
}

@Composable
private fun HighlightCard(
    onTap: () -> Unit,
    modifier: Modifier,
    body: String,
    streak: Streak?,
    showNext: Boolean = false,
    action: @Composable () -> Unit,
) {
    Surface(
        onClick = onTap,
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = ForcaThemeExt.colors.dailyContainer,
        border = BorderStroke(Buttons.border, ForcaThemeExt.colors.points),
        modifier = modifier.fillMaxWidth().testTag("home_card_daily"),
    ) {
        CardRow {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Lines(stringResource(R.string.daily_title), body)
                StreakInfo(streak, showNext)
            }
            action()
        }
    }
}

@Composable
private fun DoneCard(state: DailyCardState.Done, onTap: () -> Unit, onNickname: () -> Unit, modifier: Modifier) {
    PlainCard(onTap, modifier) {
        if (state.position != null) {
            Text(
                stringResource(R.string.daily_position, state.position!!),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("home_text_daily_position"),
            )
        }
        val body = when {
            !state.won -> dailyResetText(R.string.daily_done_lost_body, state.word)
            state.position == null -> dailyResetText(R.string.daily_done_body, state.word, state.points) +
                "\n" + stringResource(R.string.daily_done_no_nickname)
            else -> dailyResetText(R.string.daily_done_body, state.word, state.points)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Lines(stringResource(R.string.daily_done_title), body)
            if (state.won) StreakInfo(state.streak, showNext = false)
            // won without a nickname: not listed today until one is chosen (spec §6.4, R2-05 (7))
            if (state.won && state.position == null) {
                SecondaryButton(stringResource(R.string.ranking_choose_nickname), onNickname, "home_button_daily_nickname")
            }
        }
    }
}

/** R4-01 (artboard 29): the streak when the db reports one; the next bonus only before today's word is played. */
@Composable
private fun StreakInfo(streak: Streak?, showNext: Boolean) {
    streak ?: return
    StreakLine(streak.days, "home_text_daily_streak")
    val milestone = streak.nextMilestone
    val bonus = streak.nextBonus
    if (showNext && milestone != null && bonus != null) {
        Text(
            stringResource(R.string.daily_streak_next, bonus, milestone),
            style = MaterialTheme.typography.bodySmall,
            color = ForcaThemeExt.colors.muted,
            modifier = Modifier.testTag("home_text_daily_streak_next"),
        )
    }
}

/** White card with a light border; clickable only when [onTap] is set. */
@Composable
private fun PlainCard(onTap: (() -> Unit)?, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(Buttons.cardRadius)
    val border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outlineVariant)
    val m = modifier.fillMaxWidth().testTag("home_card_daily")
    if (onTap != null) {
        Surface(onClick = onTap, shape = shape, color = MaterialTheme.colorScheme.surface, border = border, modifier = m) { CardRow(content) }
    } else {
        Surface(shape = shape, color = MaterialTheme.colorScheme.surface, border = border, modifier = m) { CardRow(content) }
    }
}

@Composable
private fun CardRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.heightIn(min = DailyDims.minHeight).padding(horizontal = Spacing.md, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        content = content,
    )
}

@Composable
private fun Lines(title: String, body: String, bodyColor: Color = ForcaThemeExt.colors.muted) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("home_text_daily_title"))
        Text(body, style = MaterialTheme.typography.bodySmall, color = bodyColor, modifier = Modifier.testTag("home_text_daily_state"))
    }
}
