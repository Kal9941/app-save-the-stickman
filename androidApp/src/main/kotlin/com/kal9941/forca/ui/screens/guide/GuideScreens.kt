package com.kal9941.forca.ui.screens.guide

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.kal9941.forca.R
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.guide.BonusOutcome
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.components.GoogleButton
import com.kal9941.forca.ui.components.GuideBalloon
import com.kal9941.forca.ui.components.HangmanFigure
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.screens.ranking.BestCard
import com.kal9941.forca.ui.screens.ranking.HistoryRowItem
import com.kal9941.forca.ui.screens.ranking.todayInBrasilia
import com.kal9941.forca.ui.screens.result.ScoreRow
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.GuideDims
import com.kal9941.forca.ui.theme.Spacing

/** Content that scrolls when it does not fit, over actions that are always visible. */
@Composable
private fun GuidePage(
    onBack: () -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
    actions: @Composable ColumnScope.() -> Unit,
    /** Under a screen title the content starts at the top; the talking screens are centred. */
    align: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            header()
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg, align),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content,
            )
            actions()
        }
    }
}

@Composable
private fun GuideTitle(text: String) = Text(
    text,
    style = MaterialTheme.typography.headlineLarge,
    textAlign = TextAlign.Center,
    modifier = Modifier.testTag("guide_text_title"),
)

/** Step 1 (mockup 82). */
@Composable
fun GuideIntroScreen(onStart: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) = GuidePage(
    onBack,
    header = { TextButtonStd(stringResource(R.string.guide_skip), onSkip, "guide_button_skip", Modifier.align(Alignment.End)) },
    actions = { PrimaryButton(stringResource(R.string.guide_start), onStart, "guide_button_start") },
) {
    HangmanFigure(partsLeft = 5, size = GuideDims.introFigure, tag = "guide_image_hangman")
    GuideTitle(stringResource(R.string.guide_intro_title))
    Text(
        stringResource(R.string.guide_intro_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("guide_text_body"),
    )
}

/** The word solved, the welcome bonus and what the next games are worth (mockup 89). [bonus] null = no answer yet. */
@Composable
fun GuideWinScreen(word: String, errorsLeft: Int, bonus: BonusOutcome?, config: GameConfig, onContinue: () -> Unit, onBack: () -> Unit) = GuidePage(
    onBack,
    actions = { PrimaryButton(stringResource(R.string.guide_continue), onContinue, "guide_button_continue", loading = bonus == null) },
) {
    HangmanFigure(partsLeft = errorsLeft, size = GuideDims.smallFigure, tag = "guide_image_hangman")
    GuideTitle(stringResource(R.string.guide_win_title))
    Text(word, style = MaterialTheme.typography.displayMedium, modifier = Modifier.testTag("guide_text_word"))
    BonusCard(bonus, config.rules.welcomeBonusPoints ?: 0)
    StandardCard(tag = "guide_card_rules") {
        Text(stringResource(R.string.guide_rules_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("guide_text_rules"))
        val base = config.difficulty.map { it.basePoints }.sorted()
        if (base.size == 3) {
            ScoreRow(stringResource(R.string.guide_rule_word), stringResource(R.string.guide_rule_word_value, base[0], base[1], base[2]), "guide_text_rule_word")
        }
        ScoreRow(stringResource(R.string.guide_rule_errors), stringResource(R.string.value_plus, config.rules.errorBonus), "guide_text_rule_errors")
        ScoreRow(stringResource(R.string.guide_rule_hint), stringResource(R.string.value_minus, config.rules.hintCost), "guide_text_rule_hint")
    }
}

/** Nothing for who had it before; a promise while the server cannot be reached. */
@Composable
private fun BonusCard(bonus: BonusOutcome?, expected: Int) {
    if (bonus == null) return LoadingSection("guide_loading_bonus")
    if (bonus == BonusOutcome.Already) return
    val colors = ForcaThemeExt.colors
    val shape = RoundedCornerShape(Buttons.cardRadius)
    Column(
        Modifier.fillMaxWidth().background(colors.dailyContainer, shape).border(Buttons.border, colors.points, shape)
            .padding(Spacing.lg).testTag("guide_card_bonus"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (bonus is BonusOutcome.Granted) {
            Text(
                stringResource(R.string.guide_bonus_points, bonus.points),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.points,
                modifier = Modifier.testTag("guide_text_bonus"),
            )
            Text(stringResource(R.string.guide_bonus_label), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("guide_text_bonus_label"))
        } else {
            Text(
                stringResource(R.string.guide_bonus_pending, expected),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("guide_text_bonus_pending"),
            )
        }
    }
}

/** Optional sign-in (mockup 90). */
@Composable
fun GuideSignInScreen(busy: Boolean, onGoogle: () -> Unit, onLater: () -> Unit, onBack: () -> Unit) = GuidePage(
    // stay until Google answers: leaving would cancel the sign-in half-way
    onBack = { if (!busy) onBack() },
    actions = {
        GoogleButton(stringResource(R.string.home_google), onGoogle, "guide_button_google", loading = busy)
        SecondaryButton(stringResource(R.string.login_cancel), { if (!busy) onLater() }, "guide_button_later")
    },
) {
    HangmanFigure(partsLeft = 5, size = GuideDims.smallFigure, tag = "guide_image_hangman")
    GuideTitle(stringResource(R.string.guide_signin_title))
    Text(
        stringResource(R.string.guide_signin_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("guide_text_body"),
    )
}

/** Always an example: a new player has no closed period yet (mockup 93). */
@Composable
fun GuideHistoryScreen(onPlay: () -> Unit, onHome: () -> Unit) = GuidePage(
    onBack = onHome,
    header = {
        ScreenHeader(stringResource(R.string.guide_history_title), onHome, "guide_button_back", titleTag = "guide_text_title") { ExampleBadge() }
    },
    actions = {
        PrimaryButton(stringResource(R.string.practice_play_online), onPlay, "guide_button_play")
        SecondaryButton(stringResource(R.string.guide_home), onHome, "guide_button_home")
    },
    align = Alignment.Top,
) {
    val today = todayInBrasilia()
    val history = exampleHistory(today)
    history.best?.let { BestCard(it, RankingKind.Daily, today) }
    Column {
        history.rows.forEachIndexed { i, row -> HistoryRowItem(row, RankingKind.Daily, today, i + 1) }
    }
    GuideBalloon(stringResource(R.string.guide_history_body))
}

/** "Exemplo": these rows are invented. */
@Composable
fun ExampleBadge() {
    val colors = ForcaThemeExt.colors
    val shape = RoundedCornerShape(percent = 50)
    Text(
        stringResource(R.string.guide_example),
        style = MaterialTheme.typography.labelSmall,
        color = colors.points,
        modifier = Modifier.background(colors.dailyContainer, shape).border(Buttons.border, colors.points, shape)
            .padding(horizontal = Spacing.md, vertical = Spacing.xs).testTag("guide_text_example"),
    )
}
