package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.game.GameKind
import com.kal9941.forca.shared.game.GameStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PracticeEngineTest {
    private fun word(w: String, d: Difficulty = Difficulty.Medium) =
        PracticeWord(category = "Fruta", word = w, difficulty = d, hints = listOf("vaga", "média", "clara"))

    private fun PracticeGame.play(letters: String) = letters.fold(this) { g, c -> g.guess(c) }

    @Test
    fun masksLettersAndKeepsSpaceAndHyphen() {
        assertEquals("___ __ ___", PracticeGame(1, word("PÃO DE MEL")).toState().masked)
        assertEquals("______-_____", PracticeGame(1, word("GUARDA-CHUVA")).toState().masked)
    }

    @Test
    fun baseLetterRevealsAccentedVariants() {
        val s = PracticeGame(1, word("MARACUJÁ")).guess('A').toState()
        assertEquals("_A_A___Á", s.masked)
        assertEquals(true, s.guessedLetters.single().hit)
    }

    @Test
    fun missCountsAnErrorAndLosesAtMax() {
        val s = PracticeGame(1, word("MARACUJÁ")).play("EIOTZ").toState()
        assertEquals(GameStatus.Lost, s.status)
        assertEquals(0, s.errorsLeft)
        assertEquals("MARACUJÁ", s.word)
    }

    @Test
    fun winsWhenEveryLetterRevealed() {
        val s = PracticeGame(1, word("PÃO DE MEL")).play("PAODEML").toState()
        assertEquals(GameStatus.Won, s.status)
        assertEquals("PÃO DE MEL", s.word)
        assertEquals("PÃO DE MEL", s.masked)
        assertNull(s.breakdown)
        assertNull(s.profile)
    }

    @Test
    fun repeatedOrNonLetterGuessChangesNothing() {
        val once = PracticeGame(1, word("MARACUJÁ")).guess('E')
        assertEquals(once, once.guess('E'))
        assertEquals(once, once.guess('1'))
        assertEquals(4, once.toState().errorsLeft)
    }

    @Test
    fun hintsInOrderFreeUpToThree() {
        val three = PracticeGame(1, word("MARACUJÁ")).hint().hint().hint()
        val s = three.toState()
        assertEquals(listOf("vaga", "média", "clara"), s.hintsShown)
        assertEquals(0, s.hintsAvailable)
        assertEquals(0, s.hintCost)
        assertEquals(5, s.errorsLeft)
        assertEquals(three, three.hint())
    }

    @Test
    fun stateIsPracticeKind() {
        val s = PracticeGame(7, word("MARACUJÁ", Difficulty.Hard)).toState()
        assertEquals(GameKind.Practice, s.kind)
        assertTrue(s.isPractice)
        assertEquals(7, s.gameId)
        assertEquals(5, s.maxErrors)
        assertEquals(3, s.hintsAvailable)
        assertEquals("Fruta", s.category)
        assertEquals(Difficulty.Hard, s.difficulty)
        assertEquals(GameStatus.InProgress, s.status)
        assertNull(s.word)
    }

    @Test
    fun noMoveAfterFinished() {
        val lost = PracticeGame(1, word("MARACUJÁ")).play("EIOTZ")
        assertEquals(lost, lost.guess('M'))
        assertEquals(lost, lost.hint())
        val won = PracticeGame(1, word("PÃO DE MEL")).play("PAODEML")
        assertEquals(won, won.guess('Z'))
    }
}
