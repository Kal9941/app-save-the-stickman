package com.kal9941.forca.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.game.GameViewState
import com.kal9941.forca.shared.game.keyStates
import com.kal9941.forca.ui.components.HangmanFigure
import com.kal9941.forca.ui.components.LetterKeyboard
import com.kal9941.forca.ui.components.LivesRow
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.MaskedWord
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.components.StandardDialog
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.GameDims
import com.kal9941.forca.ui.theme.Spacing
import com.kal9941.forca.ui.components.DailyBadge
import com.kal9941.forca.ui.components.PracticeBadge

/** The game (P0-02 artboard `Game`); renders [GameViewState], never computes game rules. */
@Composable
fun GameScreen(
    view: GameViewState,
    onKey: (Char) -> Unit,
    onBack: () -> Unit,
    onHint: () -> Unit,
    onConfirmHint: () -> Unit,
    onDismissHint: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            val practice = view.game?.isPractice == true
            val title = if (practice) R.string.practice_title else R.string.game_title
            ScreenHeader(stringResource(title), onBack, "game_button_back", titleTag = "game_text_title") {
                view.profile?.let {
                    Text(
                        stringResource(R.string.game_header_level, it.level, it.totalPoints),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForcaThemeExt.colors.points,
                        modifier = Modifier.testTag("game_text_level"),
                    )
                }
            }
            val game = view.game
            if (game?.isDaily == true) DailyBadge("game_text_daily_badge", Modifier.align(Alignment.CenterHorizontally))
            if (practice) PracticeBadge("game_text_practice_badge", Modifier.align(Alignment.CenterHorizontally))
            if (game == null) {
                LoadingSection("game_loading")
            } else {
                GameBody(game, view, onKey, onHint)
            }
        }
        val game = view.game
        // a free hint (practice) is confirmed at once: no dialog
        if (view.hintDialog && game != null && game.hintCost > 0) {
            StandardDialog(
                tagPrefix = "hint",
                title = pluralStringResource(R.plurals.hint_dialog_title, game.hintCost, game.hintCost),
                body = pluralStringResource(R.plurals.hint_dialog_body, game.hintCost, game.hintCost),
                confirmText = stringResource(R.string.hint_confirm),
                cancelText = stringResource(R.string.hint_cancel),
                onConfirm = onConfirmHint,
                onDismiss = onDismissHint,
            )
        }
    }
}

@Composable
private fun GameBody(game: GameState, view: GameViewState, onKey: (Char) -> Unit, onHint: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        // Top part scrolls so the keyboard keeps its full height on short screens, landscape and large fonts
        val scroll = rememberScrollState()
        // a new hint opens at the card's end, below the fold on short screens: bring it into view (Q-003)
        var revealedHints by rememberSaveable { mutableStateOf<Int?>(null) }
        LaunchedEffect(game.hintsShown.size) {
            val shown = game.hintsShown.size
            if (revealHintCardEnd(revealedHints, shown)) {
                withFrameNanos { } // after the new hint is laid out, so maxValue includes it
                scroll.animateScrollTo(scroll.maxValue)
            }
            revealedHints = shown
        }
        Column(
            Modifier.weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
        Text(
            stringResource(R.string.game_category, game.category),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("game_text_category"),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            HangmanFigure(partsLeft = game.errorsLeft, size = GameDims.hangman, tag = "game_image_hangman")
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                LivesRow(game.errorsLeft, game.maxErrors, "game_lives")
                Text(
                    pluralStringResource(R.plurals.errors_left, game.errorsLeft, game.errorsLeft),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("game_text_errors_left"),
                )
            }
        }
        MaskedWord(game.masked, "game_text_word")
        HintCard(game, enabled = view.pendingLetter == null && !view.pendingHint, onHint)
        }
        LetterKeyboard(keyStates(view), onKey)
    }
}

@Composable
private fun HintCard(game: GameState, enabled: Boolean, onHint: () -> Unit) {
    StandardCard(tag = "game_card_hint") {
        val shown = game.hintsShown
        Text(
            if (shown.isEmpty()) stringResource(R.string.hints_title)
            else stringResource(R.string.hint_label, shown.size, shown.size + game.hintsAvailable),
            style = MaterialTheme.typography.labelSmall,
            color = ForcaThemeExt.colors.muted,
            modifier = Modifier.testTag("game_text_hint_label"),
        )
        if (shown.isEmpty()) {
            Text(stringResource(R.string.hint_empty), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("game_text_hint_empty"))
        }
        shown.forEachIndexed { i, hint ->
            Text(hint, style = MaterialTheme.typography.labelMedium, modifier = Modifier.testTag("game_text_hint_$i"))
        }
        if (game.hintsAvailable > 0) {
            SecondaryButton(
                if (game.hintCost > 0) stringResource(R.string.hint_button, game.hintCost) else stringResource(R.string.practice_hint_button),
                onClick = { if (enabled) onHint() },
                tag = "game_button_hint",
            )
        } else {
            Text(
                stringResource(R.string.hint_none),
                style = MaterialTheme.typography.bodySmall,
                color = ForcaThemeExt.colors.muted,
                modifier = Modifier.testTag("game_text_hint_none"),
            )
        }
    }
}

/** Scroll the game content to the hint card's end when more hints are shown than were revealed (Q-003). */
fun revealHintCardEnd(previous: Int?, shown: Int): Boolean = shown > (previous ?: 0)
