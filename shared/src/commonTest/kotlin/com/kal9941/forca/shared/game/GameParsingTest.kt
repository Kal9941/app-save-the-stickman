package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.ConfigJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameParsingTest {
    private fun parse(json: String) = ConfigJson.decodeFromString(GameState.serializer(), json)

    @Test
    fun inProgressHasNoWordNorScore() {
        val g = parse(GameFixtures.inProgress())
        assertNull(g.word); assertNull(g.breakdown); assertNull(g.profile)
        assertEquals(GuessedLetter("E", false), g.guessedLetters[3])
        assertEquals(1, g.hintsShown.size)
        assertEquals(Difficulty.Medium, g.difficulty)
        assertFalse(g.finished)
    }

    @Test
    fun wonCarriesBreakdownAndProfile() {
        val g = parse(GameFixtures.won)
        assertEquals(Breakdown(20, 9, 5, 24), g.breakdown)
        assertEquals(PostGameProfile(164, 2, false, 23), g.profile)
        assertEquals("MARACUJÁ", g.word)
        assertEquals(GameStatus.Won, g.status)
        assertTrue(g.finished)
    }

    @Test
    fun resumedFlagDefaultsFalseAndParsesTrue() {
        assertTrue(parse(GameFixtures.inProgress(resumed = true)).resumed)
        assertFalse(parse(GameFixtures.inProgress()).resumed)
        assertFalse(parse(GameFixtures.won).resumed)
    }

    @Test
    fun unknownKeysIgnored() {
        val g = parse(GameFixtures.inProgress().replace("{\"gameId\"", "{\"futureField\":1,\"gameId\""))
        assertEquals(7L, g.gameId)
    }
}
