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
import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.game.ResultSummary
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Win and lose results (P0-02 artboards `Win`, `Lose`); numbers exactly as the server scored them. */
@Composable
fun ResultScreen(summary: ResultSummary, onNext: () -> Unit, onHome: () -> Unit) {
    BackHandler(onBack = onHome)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.lg).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Spacer(Modifier.height(Spacing.xl))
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
            if (summary.won) WinCard(summary) else LoseCard(summary)
            Spacer(Modifier.weight(1f))
            PrimaryButton(
                stringResource(if (summary.won) R.string.result_next else R.string.result_retry),
                onNext,
                "result_button_next",
            )
            SecondaryButton(stringResource(R.string.back_to_home), onHome, "result_button_home")
        }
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
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ScoreRow(stringResource(R.string.result_total), stringResource(R.string.points_plus, s.total), "result_text_total", strong = true)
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

@Composable
private fun ScoreRow(label: String, value: String, tag: String, strong: Boolean = false) {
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
