package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.game.GameKind
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.game.GameStatus
import com.kal9941.forca.shared.practice.PracticeGame

/** The steps of the guided game, in order; [Lost] can only come from [Free]. */
enum class GuideStep {
    Intro, FirstLetter, LetterDone, Mistake, MistakeDone, Hint, Free, Lost, Won;

    /** "Passo N de 7"; null after the last step. */
    val number: Int? get() = (ordinal + 1).takeIf { it <= GUIDE_STEPS }
}

const val GUIDE_STEPS = 7

/** The only control that moves the current step on. */
sealed interface GuideTarget {
    /** The balloon's own button ("Começar", "Entendi"). */
    data object Next : GuideTarget
    data object TakeHint : GuideTarget
    data class Key(val letter: Char) : GuideTarget
}

/**
 * The guided first game (R6-10): the practice engine on a fixed word, plus the step. Immutable: a move that the
 * step does not expect returns the same game. In [GuideStep.Free] the normal rules apply and hints cost nothing.
 */
data class GuideGame(
    val script: GuideScript,
    val maxErrors: Int,
    val hintCost: Int,
    val step: GuideStep = GuideStep.Intro,
    val board: PracticeGame = PracticeGame(id = 0, word = script.word, maxErrors = maxErrors),
) {
    /** Null when nothing is asked: the player plays alone, or the game ended. */
    val target: GuideTarget?
        get() = when (step) {
            GuideStep.Intro, GuideStep.LetterDone, GuideStep.MistakeDone -> GuideTarget.Next
            GuideStep.FirstLetter -> GuideTarget.Key(script.letter)
            GuideStep.Mistake -> GuideTarget.Key(script.mistake)
            GuideStep.Hint -> GuideTarget.TakeHint
            GuideStep.Free, GuideStep.Lost, GuideStep.Won -> null
        }

    /** The short balloon of [GuideStep.Free]: only the two letters of the script were played so far. */
    val talking: Boolean get() = step == GuideStep.Free && board.guessed.size == 2

    fun next(): GuideGame = if (target == GuideTarget.Next) copy(step = following()) else this

    fun guess(letter: Char): GuideGame = when {
        target == GuideTarget.Key(letter) -> copy(step = following(), board = board.guess(letter))
        step == GuideStep.Free -> board.guess(letter).let { if (it == board) this else copy(board = it, step = stepOf(it)) }
        else -> this
    }

    fun hint(): GuideGame = when {
        target == GuideTarget.TakeHint -> copy(step = following(), board = board.hint())
        step == GuideStep.Free -> board.hint().let { if (it == board) this else copy(board = it) }
        else -> this
    }

    /** "Tentar de novo" after losing: back to the start of [GuideStep.Free]. */
    fun retry(): GuideGame = if (step != GuideStep.Lost) this else copy(
        step = GuideStep.Free,
        board = PracticeGame(board.id, script.word, maxErrors = maxErrors).guess(script.letter).guess(script.mistake).hint(),
    )

    /** As the real game screen draws it: a normal game, with the hint's real price on the button. */
    fun toState(): GameState = board.toState().copy(kind = GameKind.Normal, hintCost = hintCost)

    private fun following() = GuideStep.entries[step.ordinal + 1]

    private fun stepOf(board: PracticeGame) = when (board.status) {
        GameStatus.Won -> GuideStep.Won
        GameStatus.Lost -> GuideStep.Lost
        GameStatus.InProgress -> GuideStep.Free
    }
}
