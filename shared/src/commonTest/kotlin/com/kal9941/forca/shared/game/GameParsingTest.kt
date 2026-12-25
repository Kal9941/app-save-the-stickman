package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.core.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameParsingTest {
    private fun parse(json: String) = ConfigJson.decodeFromString(GameState.serializer(), json)

    @Test
    fun breakdownParsesStreakBonus() {
        val withStreak = parse(GameFixtures.dailyWon.replace("\"dailyMultiplier\":2,", "\"dailyMultiplier\":2,\"streakDays\":7,\"streakBonus\":25,"))
        assertEquals(7, withStreak.breakdown?.streakDays)
        assertEquals(25, withStreak.breakdown?.streakBonus)
        val without = parse(GameFixtures.dailyWon)
        assertNull(without.breakdown?.streakDays)
        assertNull(without.breakdown?.streakBonus)
    }

    @Test
    fun explicitNullStreakBonusParses() {
        val g = parse(GameFixtures.dailyWon.replace("\"dailyMultiplier\":2,", "\"dailyMultiplier\":2,\"streakDays\":null,\"streakBonus\":null,"))
        assertEquals(0, resultSummary(g, emptyList()).streakBonus)
    }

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

    @Test // a game started in another language says so; a server without the field is Portuguese
    fun keepsTheLanguageOfTheGame() {
        val english = parse(GameFixtures.inProgress(resumed = true).replace("{\"gameId\"", "{\"language\":\"en\",\"gameId\""))
        assertEquals("en", english.language)
        assertEquals("pt", parse(GameFixtures.inProgress()).language)
    }

    @Test
    fun unknownKeysIgnored() {
        val g = parse(GameFixtures.inProgress().replace("{\"gameId\"", "{\"futureField\":1,\"gameId\""))
        assertEquals(7L, g.gameId)
    }

    @Test
    fun dailyStateParsesKindAndMultiplier() {
        val g = parse(GameFixtures.dailyWon)
        assertEquals(GameKind.Daily, g.kind)
        assertTrue(g.isDaily)
        assertEquals(2, g.breakdown?.dailyMultiplier)
        assertEquals(52, g.breakdown?.total)
    }

    @Test
    fun normalStateDefaultsToNormalKind() {
        val g = parse(GameFixtures.won)
        assertEquals(GameKind.Normal, g.kind)
        assertFalse(g.isDaily)
        assertNull(g.breakdown?.dailyMultiplier)
    }

    @Test
    fun jf011AndJf015MapByCode() {
        assertEquals(GameError.DailyExpired, AppError.Contract("JF011").gameError())
        assertEquals(GameError.LoginRequired, AppError.Contract("JF015").gameError())
        assertEquals(GameError.NotAuthenticated, AppError.Contract("JF001").gameError())
        assertEquals(GameError.NoWord, AppError.Contract("JF008").gameError())
        assertNull(AppError.Contract("JF009").gameError())
    }
}
