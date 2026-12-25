package com.kal9941.forca.ui.screens.game

import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.components.GuideBalloon
import com.kal9941.forca.ui.components.GuideArrow
import com.kal9941.forca.ui.components.BalloonAction
import com.kal9941.forca.ui.components.ArrowPoint
import com.kal9941.forca.shared.guide.GuideTarget
import com.kal9941.forca.shared.guide.GuideStep
import com.kal9941.forca.shared.guide.GuideGame
import com.kal9941.forca.shared.guide.GUIDE_STEPS
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.gestures.detectTapGestures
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

/** What the guided first game adds over the real screen (R6-10); absent = today's game. */
data class GuideOverlay(
    val game: GuideGame,
    val text: String,
    val nudges: Int,
    val onNext: () -> Unit,
    val onRetry: () -> Unit,
    val onSkip: () -> Unit,
    /** A touch on anything that is not a control. */
    val onMiss: () -> Unit,
)

/** The game (P0-02 artboard `Game`); renders [GameViewState], never computes game rules. */
@Composable
fun GameScreen(
    view: GameViewState,
    onKey: (Char) -> Unit,
    onBack: () -> Unit,
    onHint: () -> Unit,
    onConfirmHint: () -> Unit,
    onDismissHint: () -> Unit,
    guide: GuideOverlay? = null,
) {
    BackHandler(onBack = onBack)
    // where this screen and the control of the guide's step are, both in the window's root
    var origin by remember { mutableStateOf(Offset.Zero) }
    val target = guide?.game?.target
    var bounds by remember(target) { mutableStateOf<Rect?>(null) }
    val measure: (GuideTarget) -> Modifier = { control ->
        if (target == control) Modifier.onGloballyPositioned { bounds = it.boundsInRoot() } else Modifier
    }
    val miss by rememberUpdatedState(guide?.onMiss)
    val touches = if (guide == null) {
        Modifier
    } else {
        Modifier.onGloballyPositioned { origin = it.positionInRoot() }.pointerInput(Unit) { detectTapGestures { miss?.invoke() } }
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).then(touches)) {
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
                GameBody(game, view, onKey, onHint, guide, measure)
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
        bounds?.takeIf { guide != null && target != null && !it.isEmpty }?.let {
            val point = when (target) {
                is GuideTarget.Key -> ArrowPoint.Down
                GuideTarget.TakeHint -> ArrowPoint.Up
                else -> ArrowPoint.Right
            }
            key(target) { GuideArrow(it.translate(-origin), point, guide?.nudges ?: 0, "guide_image_arrow") }
        }
    }
}

@Composable
private fun GameBody(
    game: GameState,
    view: GameViewState,
    onKey: (Char) -> Unit,
    onHint: () -> Unit,
    guide: GuideOverlay?,
    measure: (GuideTarget) -> Modifier,
) {
    val step = guide?.game?.step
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
        // the control of a guide step (balloon or hint button) is at the end of this part
        LaunchedEffect(step) {
            if (step == null || step == GuideStep.Free) return@LaunchedEffect
            withFrameNanos { }
            scroll.animateScrollTo(scroll.maxValue)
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
                if (guide?.game?.talking == true) GuideBalloon(guide.text)
                LivesRow(game.errorsLeft, game.maxErrors, "game_lives")
                Text(
                    pluralStringResource(R.plurals.errors_left, game.errorsLeft, game.errorsLeft),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("game_text_errors_left"),
                )
                if (step == GuideStep.Free) TextButtonStd(stringResource(R.string.guide_skip), guide.onSkip, "guide_button_skip")
            }
        }
        MaskedWord(game.masked, "game_text_word")
        if (step == null || step == GuideStep.Hint || step == GuideStep.Free) {
            HintCard(game, enabled = view.pendingLetter == null && !view.pendingHint, onHint, measure(GuideTarget.TakeHint))
        } else {
            StepBalloon(guide, measure)
        }
        }
        if (step == GuideStep.Hint) {
            // same height as the keyboard it covers: nothing jumps, and the arrow has room under the hint button
            Box(Modifier.fillMaxWidth().heightIn(min = GameDims.keyHeight * 4 + GameDims.keyGap * 3), contentAlignment = Alignment.BottomCenter) {
                StepBalloon(guide, measure)
            }
        } else {
            LetterKeyboard(keyStates(view), onKey) { measure(GuideTarget.Key(it)) }
        }
    }
}

/** The balloon of a guided step: over the "Dicas" card, or over the keyboard in the hint step. */
@Composable
private fun StepBalloon(guide: GuideOverlay, measure: (GuideTarget) -> Modifier) {
    val action = when {
        guide.game.target == GuideTarget.Next ->
            BalloonAction(stringResource(R.string.guide_got_it), "guide_button_next", measure(GuideTarget.Next), guide.onNext)
        guide.game.step == GuideStep.Lost -> BalloonAction(stringResource(R.string.retry), "guide_button_retry", onClick = guide.onRetry)
        else -> null
    }
    GuideBalloon(guide.text, step = guide.game.step.number, steps = GUIDE_STEPS, onSkip = guide.onSkip, action = action)
}

@Composable
private fun HintCard(game: GameState, enabled: Boolean, onHint: () -> Unit, buttonModifier: Modifier = Modifier) {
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
                modifier = buttonModifier,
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
