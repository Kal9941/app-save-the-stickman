package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.settings.MemoryStore
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class PracticeDeckTest {
    private fun pack(version: Int = 1) = PracticePack(
        version,
        listOf("GATO", "PATO", "SAPO", "RATO").map { PracticeWord("Animal", it, Difficulty.Easy, listOf("a", "b", "c")) },
    )

    @Test
    fun noRepeatUntilExhausted() {
        val deck = PracticeDeck(pack(), MemoryStore(), Random(1))
        assertEquals(4, List(4) { deck.next().word }.toSet().size)
    }

    @Test
    fun startsOverWhenExhausted() {
        val store = MemoryStore()
        val deck = PracticeDeck(pack(), store, Random(2))
        repeat(5) { deck.next() }
        assertEquals(1, store.strings[PRACTICE_PLAYED_KEY]!!.substringAfter(':').split(',').size)
    }

    @Test
    fun newCycleNeverStartsWithTheLastWord() {
        for (seed in 0 until 60) {
            val deck = PracticeDeck(pack(), MemoryStore(), Random(seed))
            val cycle = List(4) { deck.next().word }
            assertNotEquals(cycle.last(), deck.next().word, "seed $seed")
        }
    }

    @Test
    fun playedListSurvivesANewDeck() {
        val store = MemoryStore()
        val first = PracticeDeck(pack(), store, Random(3)).let { d -> List(2) { d.next().word } }
        val second = PracticeDeck(pack(), store, Random(4)).let { d -> List(2) { d.next().word } }
        assertEquals(setOf("GATO", "PATO", "SAPO", "RATO"), (first + second).toSet())
    }

    @Test
    fun newPackVersionResetsPlayed() {
        val store = MemoryStore()
        PracticeDeck(pack(1), store, Random(5)).let { d -> repeat(3) { d.next() } }
        val d2 = PracticeDeck(pack(2), store, Random(6))
        assertEquals(4, List(4) { d2.next().word }.toSet().size)
        assertEquals("2:", store.strings[PRACTICE_PLAYED_KEY]!!.take(2))
    }

    @Test
    fun corruptStoredValueStartsOver() {
        val store = MemoryStore(strings = mutableMapOf(PRACTICE_PLAYED_KEY to "x:?"))
        val deck = PracticeDeck(pack(), store, Random(7))
        assertEquals(4, List(4) { deck.next().word }.toSet().size)
    }

    @Test // Portuguese keeps the key of the versions before the languages: an update never restarts it
    fun eachLanguageKeepsItsOwnList() {
        assertEquals("practice_played", practicePlayedKey("pt"))
        assertEquals("practice_played_en", practicePlayedKey("en"))
        val store = MemoryStore()
        PracticeDeck(pack(), store, Random(8), practicePlayedKey("pt")).next()
        val portuguese = store.strings[PRACTICE_PLAYED_KEY]
        PracticeDeck(pack(), store, Random(9), practicePlayedKey("en")).next()
        assertEquals(portuguese, store.strings[PRACTICE_PLAYED_KEY])
        assertEquals(setOf("practice_played", "practice_played_en"), store.strings.keys)
    }

    @Test
    fun parsesPackJson() {
        val json = """{"version":3,"words":[
            {"category":"Fruta","word":"CAJU","difficulty":"medium","hints":["a","b","c"]},
            {"category":"Fruta","word":"KIWI","difficulty":"easy","hints":["a","b","c"],"extra":1}]}"""
        val p = parsePracticePack(json)
        assertEquals(3, p.version)
        assertEquals(2, p.words.size)
        assertEquals(3, p.words[0].hints.size)
        assertEquals(Difficulty.Medium, p.words[0].difficulty)
    }
}
