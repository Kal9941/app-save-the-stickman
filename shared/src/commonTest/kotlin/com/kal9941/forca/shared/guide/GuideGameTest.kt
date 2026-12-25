package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.game.GameKind
import com.kal9941.forca.shared.game.GameStatus
import com.kal9941.forca.shared.practice.foldLetter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class GuideGameTest {
    private val languages = listOf("pt", "en", "es")

    private fun start(language: String = "pt") = GuideGame(guideScript(language), maxErrors = 5, hintCost = 5)

    /** Follows the script to the step where the player plays alone. */
    private fun free(language: String = "pt"): GuideGame {
        val s = guideScript(language)
        return start(language).next().guess(s.letter).next().guess(s.mistake).next().hint()
    }

    private fun GuideGame.lettersLeft() =
        script.word.word.map(::foldLetter).distinct().filter { l -> board.guessed.none { it.letter == l.toString() } }

    @Test
    fun scriptReachesFreePlay() = languages.forEach { lang ->
        val g = free(lang)
        assertEquals(GuideStep.Free, g.step, lang)
        assertNull(g.target, lang)
        val s = g.toState()
        assertEquals(4, s.errorsLeft, lang)
        assertEquals(1, s.hintsShown.size, lang)
        assertEquals(listOf(g.script.letter.toString() to true, g.script.mistake.toString() to false), s.guessedLetters.map { it.letter to it.hit })
    }

    @Test // a double tap or the wrong control changes nothing, not even the board
    fun onlyTheExpectedMoveAdvances() = languages.forEach { lang ->
        val s = guideScript(lang)
        val steps = generateSequence(start(lang)) { g ->
            when (val t = g.target) {
                GuideTarget.Next -> g.next()
                GuideTarget.TakeHint -> g.hint()
                is GuideTarget.Key -> g.guess(t.letter)
                null -> null
            }
        }.takeWhile { it.step != GuideStep.Free }.toList()
        assertEquals(
            listOf(GuideStep.Intro, GuideStep.FirstLetter, GuideStep.LetterDone, GuideStep.Mistake, GuideStep.MistakeDone, GuideStep.Hint),
            steps.map { it.step },
        )
        steps.forEach { g ->
            if (g.target != GuideTarget.Next) assertSame(g, g.next(), "${g.step} next")
            if (g.target != GuideTarget.TakeHint) assertSame(g, g.hint(), "${g.step} hint")
            ('A'..'Z').filter { GuideTarget.Key(it) != g.target }.forEach { assertSame(g, g.guess(it), "${g.step} $it") }
        }
        assertEquals(GuideTarget.Key(s.letter), steps[1].target)
        assertEquals(GuideTarget.Key(s.mistake), steps[3].target)
    }

    @Test
    fun freePlayCanBeWon() = languages.forEach { lang ->
        val g = free(lang).let { f -> f.lettersLeft().fold(f) { acc, l -> acc.guess(l) } }
        assertEquals(GuideStep.Won, g.step, lang)
        assertEquals(GameStatus.Won, g.toState().status)
        assertEquals(g.script.word.word, g.toState().word)
    }

    @Test
    fun fourMoreMissesLoseAndAHintDoesNot() {
        val hinted = free().hint()
        assertEquals(GuideStep.Free, hinted.step)
        assertEquals(2, hinted.toState().hintsShown.size)
        val lost = "XWZK".fold(hinted) { g, l -> g.guess(l) }
        assertEquals(GuideStep.Lost, lost.step)
        assertEquals(GameStatus.Lost, lost.toState().status)
    }

    @Test
    fun retryRestartsFreePlay() {
        val lost = "XWZK".fold(free()) { g, l -> g.guess(l) }
        assertEquals(free(), lost.retry())
        assertSame(free().step, lost.retry().step)
        val playing = free()
        assertSame(playing, playing.retry())
    }

    @Test // the real screen draws it as a normal game: title, level and "Usar dica −5"
    fun looksLikeANormalGame() {
        val s = free().toState()
        assertEquals(GameKind.Normal, s.kind)
        assertEquals(5, s.hintCost)
        assertNull(s.word)
        assertFalse(s.finished)
    }

    @Test
    fun everyScriptFitsTheKeyboard() = languages.forEach { lang ->
        val s = guideScript(lang)
        val letters = s.word.word.map(::foldLetter)
        assertTrue(letters.all { it in 'A'..'Z' }, lang)
        assertTrue(letters.count { it == s.letter } >= 2, "$lang: the first letter opens more than one")
        assertFalse(s.mistake in letters, lang)
        assertEquals(3, s.word.hints.toSet().size, lang)
    }

    @Test // the short balloon beside the figure leaves on the first key
    fun talksUntilTheFirstKeyOfFreePlay() {
        val f = free()
        assertTrue(f.talking)
        assertTrue(f.hint().talking)
        assertFalse(f.guess('X').talking)
        assertFalse(f.retry().guess('M').talking)
        assertFalse(start().next().talking)
    }

    @Test
    fun stepsAreNumberedOneToSeven() {
        assertEquals((1..7).toList(), GuideStep.entries.mapNotNull { it.number })
        assertEquals(GUIDE_STEPS, GuideStep.Free.number)
        assertNull(GuideStep.Won.number)
    }

    @Test
    fun unknownLanguageIsEnglish() = assertEquals(guideScript("en"), guideScript("fr"))
}
