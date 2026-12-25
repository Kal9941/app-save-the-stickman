package com.kal9941.forca.ui.screens.guide

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.shared.guide.GuideGame
import com.kal9941.forca.shared.guide.GuideStep
import com.kal9941.forca.shared.ranking.MeView

/** What the stickman says in each step; null on the win, which has its own screen. */
@StringRes
fun guideText(step: GuideStep): Int? = when (step) {
    GuideStep.Intro -> R.string.guide_intro_body
    GuideStep.FirstLetter -> R.string.guide_first_letter
    GuideStep.LetterDone -> R.string.guide_letter_done
    GuideStep.Mistake -> R.string.guide_mistake
    GuideStep.MistakeDone -> R.string.guide_mistake_done
    GuideStep.Hint -> R.string.guide_hint
    GuideStep.Free -> R.string.guide_free
    GuideStep.Lost -> R.string.guide_lost
    GuideStep.Won -> null
}

/** [guideText] with this word's letters and the server's numbers. */
@Composable
fun guideStepText(game: GuideGame): String {
    val text = guideText(game.step) ?: return ""
    return when (game.step) {
        GuideStep.FirstLetter -> stringResource(text, game.script.word.word.length, game.script.letter.toString())
        GuideStep.Mistake -> stringResource(text, game.script.mistake.toString())
        GuideStep.MistakeDone -> stringResource(text, game.maxErrors)
        GuideStep.Hint -> stringResource(text, game.hintCost)
        else -> stringResource(text)
    }
}

/** Over the real ranking; [me] null while it loads. "Este é você" only when the player's own row is on screen. */
@StringRes
fun guideRankingText(me: MeView?): Int = when (me) {
    MeView.NeedsNickname -> R.string.guide_ranking_nickname
    is MeView.Ranked -> R.string.guide_ranking_me
    MeView.NotScored, null -> R.string.guide_ranking_plain
}
