package com.kal9941.forca.ui.screens.points

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.currentLanguage
import com.kal9941.forca.ui.language.resetDayText
import com.kal9941.forca.ui.language.resetHourText
import com.kal9941.forca.shared.ranking.RankingKind
import androidx.compose.ui.platform.LocalResources
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.config.scoringExample
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Spacing

/** "Como funciona a pontuação" (R5-04, D-43, mockup 44): a computed example, then one card per rule. */
@Composable
fun ScoringHelpScreen(state: HelpState, onBack: () -> Unit, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            ScreenHeader(
                stringResource(R.string.help_title), onBack, "help_button_back",
                titleTag = "help_text_title", backLabel = stringResource(R.string.back_to_points),
            )
            when (state) {
                HelpState.Loading -> LoadingSection("help_loading")
                HelpState.Failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "help_button_retry")
                is HelpState.Ready -> HelpContent(state.config)
            }
        }
    }
}

@Composable
private fun HelpContent(config: GameConfig) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm), contentPadding = PaddingValues(bottom = Spacing.lg)) {
        item { ExampleCard(config) }
        items(HelpSection.entries, key = { it.id }) { SectionCard(it, config) }
    }
}

@Composable
private fun ExampleCard(config: GameConfig) {
    val ex = scoringExample(config)
    StandardCard(tag = "help_card_example") {
        Text(
            stringResource(R.string.help_example_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            stringResource(R.string.help_example_title, ex.errors, ex.hints),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("help_text_example_title"),
        )
        ExampleLine(stringResource(R.string.help_example_base), "+${ex.base}", "help_text_example_base")
        ExampleLine(stringResource(R.string.help_example_chances, ex.chancesLeft, config.rules.errorBonus), "+${ex.chanceBonus}", "help_text_example_chances")
        ExampleLine(stringResource(R.string.help_example_hint, ex.hints), "−${ex.hints * ex.hintCost}", "help_text_example_hint", MaterialTheme.colorScheme.error)
        HorizontalDivider()
        ExampleLine(stringResource(R.string.help_example_total), "${ex.total}", "help_text_example_total", MaterialTheme.colorScheme.tertiary, strong = true)
    }
}

@Composable
private fun ExampleLine(label: String, value: String, tag: String, valueColor: Color = Color.Unspecified, strong: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().testTag(tag).clearAndSetSemantics { contentDescription = "$label: $value" },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = if (strong) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
        Text(value, style = if (strong) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall, color = valueColor)
    }
}

@Composable
private fun SectionCard(section: HelpSection, config: GameConfig) {
    val (mark, title, body) = sectionText(section, config)
    val (bg, fg) = when (section) {
        HelpSection.Hints -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        HelpSection.Daily, HelpSection.Streak -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        HelpSection.Lost, HelpSection.Practice -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    StandardCard(tag = "help_card_${section.id}") {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(
                Modifier.size(40.dp).background(bg, RoundedCornerShape(12.dp)).clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) { Text(mark, style = MaterialTheme.typography.titleSmall, color = fg) }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("help_text_${section.id}_title"))
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("help_text_${section.id}_body"),
                )
            }
        }
    }
}

/** (mark, title, body) of one section, every number from [config]. */
@Composable
private fun sectionText(section: HelpSection, config: GameConfig): Triple<String, String, String> {
    val rules = config.rules
    val resources = LocalResources.current
    fun base(d: String) = config.difficulty.firstOrNull { it.difficulty == d }?.basePoints ?: 0
    return when (section) {
        HelpSection.Word -> Triple(
            "${base("easy")}", stringResource(R.string.help_word_title),
            stringResource(R.string.help_word_body, base("easy"), base("medium"), base("hard")),
        )
        HelpSection.Chances -> Triple(
            "+${rules.errorBonus}", stringResource(R.string.help_chances_title),
            stringResource(R.string.help_chances_body, rules.maxErrors, rules.errorBonus, rules.maxErrorBonus),
        )
        HelpSection.Hints -> {
            val (limit, drop) = hintDrop(config.levels)
            val body = if (drop == null) {
                stringResource(R.string.help_hints_body, limit, rules.hintCost, rules.minSolvedPoints)
            } else {
                stringResource(R.string.help_hints_body_drop, limit, drop.first, drop.second, rules.hintCost, rules.minSolvedPoints)
            }
            Triple("−${rules.hintCost}", stringResource(R.string.help_hints_title), body)
        }
        HelpSection.Daily -> Triple(
            "×${rules.dailyMultiplier}", stringResource(R.string.help_daily_title),
            stringResource(R.string.help_daily_body, rules.dailyMultiplier),
        )
        HelpSection.Streak -> {
            val line = milestoneSummary(config.milestones) { days, bonus -> resources.getString(R.string.help_streak_milestone, days, bonus) }
            Triple(
                "${config.milestones.firstOrNull()?.days ?: "+"}", stringResource(R.string.help_streak_title),
                if (line == null) stringResource(R.string.help_streak_body_plain) else stringResource(R.string.help_streak_body, line),
            )
        }
        HelpSection.Lost -> Triple("0", stringResource(R.string.help_lost_title), stringResource(R.string.help_lost_body))
        HelpSection.Levels -> Triple(
            "${config.levels.size}", stringResource(R.string.help_levels_title),
            levelThresholds(config.levels, currentLanguage()) { first, last -> resources.getString(R.string.list_last_two, first, last) }.let { list ->
                if (com.kal9941.forca.shared.profile.monthlyLevel(config.rules, null)) {
                    resetDayText(RankingKind.Monthly, R.string.help_levels_body_monthly, R.string.help_levels_body_monthly_local, list)
                } else {
                    stringResource(R.string.help_levels_body, list)
                }
            },
        )
        HelpSection.Rankings -> Triple("#", stringResource(R.string.help_rankings_title), resetHourText(R.string.help_rankings_body, R.string.help_rankings_body_local))
        HelpSection.Practice -> Triple("T", stringResource(R.string.help_practice_title), stringResource(R.string.help_practice_body))
    }
}
