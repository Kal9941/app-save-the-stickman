package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.game.GameKind
import com.kal9941.forca.shared.settings.MemoryStore
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeSourceTest {
    private fun source() = PracticeSource(
        PracticeDeck(
            PracticePack(1, listOf("GATO", "PATO").map { PracticeWord("Animal", it, Difficulty.Easy, listOf("a", "b", "c")) }),
            MemoryStore(),
            Random(1),
        ),
    )

    @Test
    fun startGivesFreshPracticeGame() = runTest {
        val src = source()
        val first = src.start()
        assertEquals(GameKind.Practice, first.kind)
        assertEquals("____", first.masked)
        assertTrue(src.start().gameId > first.gameId)
    }

    @Test
    fun guessAndHintAdvanceTheSameGame() = runTest {
        val src = source()
        val id = src.start().gameId
        val after = src.guess(id, 'A')
        assertEquals("_A__", after.masked)
        assertEquals(after, src.get(id))
        assertEquals(listOf("a"), src.hint(id).hintsShown)
        assertEquals(1, src.get(id).guessedLetters.size)
    }

    @Test
    fun hintIsFree() = runTest {
        val src = source()
        val s = src.hint(src.start().gameId)
        assertEquals(0, s.hintCost)
        assertEquals(5, s.errorsLeft)
    }

    @Test // the log and the Result know which language the word is in
    fun theGameCarriesTheLanguageOfItsPack() = runTest {
        val pack = PracticePack(1, listOf(PracticeWord("Animals", "CAT", Difficulty.Easy, listOf("a", "b", "c"))))
        val src = PracticeSource(PracticeDeck(pack, MemoryStore(), language = "en"))
        val id = src.start().gameId
        assertEquals("en", src.get(id).language)
        assertEquals("en", src.guess(id, 'C').language)
        assertEquals("pt", source().start().language)
    }
}
