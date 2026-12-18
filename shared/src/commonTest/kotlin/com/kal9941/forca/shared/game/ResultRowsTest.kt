package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.practice.PracticeGame
import com.kal9941.forca.shared.practice.PracticeWord
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ResultRowsTest {
    private fun state(json: String) = ConfigJson.decodeFromString(GameState.serializer(), json)
    private val levels = ConfigFixtures.config.levels

    @Test
    fun dailyMilestoneSummary() {
        val json = GameFixtures.dailyWon.replace("\"dailyMultiplier\":2,\"total\":52", "\"dailyMultiplier\":2,\"streakDays\":7,\"streakBonus\":25,\"total\":77")
        val s = resultSummary(state(json), levels)
        assertEquals(7, s.streakDays)
        assertEquals(25, s.streakBonus)
        assertEquals(77, s.total)
    }

    @Test
    fun lostDailyHasNoBonus() {
        val s = resultSummary(state(GameFixtures.dailyLost), levels)
        assertEquals(0, s.streakBonus)
        assertNull(s.streakDays)
    }

    @Test
    fun practiceSummaryHasNoPoints() {
        val word = PracticeWord("Animal", "GATO", Difficulty.Easy, listOf("a", "b", "c"))
        val won = "ZGATO".fold(PracticeGame(1, word).hint()) { g, c -> g.guess(c) }.toState()
        val s = resultSummary(won, levels)
        assertTrue(s.practice)
        assertTrue(s.won)
        assertEquals(0, s.total)
        assertNull(s.progress)
        assertFalse(s.leveledUp)
        assertEquals(1, s.errors)
        assertEquals(5, s.maxErrors)
        assertEquals(1, s.hintsUsed)
    }

    @Test
    fun onlineSummaryIsNotPractice() {
        assertFalse(resultSummary(state(GameFixtures.won), levels).practice)
    }

    @Test
    fun winSummaryFromBreakdown() {
        val s = resultSummary(state(GameFixtures.won), levels)
        assertTrue(s.won)
        assertEquals(Difficulty.Medium, s.difficulty)
        assertEquals(20, s.base); assertEquals(3, s.errorsLeft); assertEquals(9, s.errorBonus)
        assertEquals(1, s.hintsUsed); assertEquals(5, s.hintPenalty); assertEquals(24, s.total)
        assertEquals(164, s.progress?.points)
        assertEquals(300, s.progress?.nextMinPoints)
        assertFalse(s.leveledUp)
    }

    @Test
    fun loseSummaryIsZero() {
        val s = resultSummary(state(GameFixtures.lostWithHyphen), levels)
        assertFalse(s.won)
        assertEquals(0, s.total)
        assertEquals("GUARDA-CHUVA", s.word)
        assertEquals("Objeto", s.category)
    }

    @Test
    fun levelUpCarriesNewLevel() {
        val s = resultSummary(state(GameFixtures.leveledUp), levels)
        assertTrue(s.leveledUp)
        assertEquals(3, s.newLevel)
    }

    @Test
    fun missingProfileHasNoProgress() {
        val noProfile = state(GameFixtures.won.substringBefore(""","profile"""") + "}")
        assertNull(resultSummary(noProfile, levels).progress)
    }

    @Test
    fun dailyWinSummaryCarriesMultiplier() {
        val s = resultSummary(state(GameFixtures.dailyWon), levels)
        assertTrue(s.daily)
        assertEquals(2, s.multiplier)
        assertEquals(52, s.total) // as returned: never multiplied on the client
    }

    @Test
    fun normalSummaryHasNoMultiplier() {
        val s = resultSummary(state(GameFixtures.won), levels)
        assertFalse(s.daily)
        assertNull(s.multiplier)
    }

    @Test
    fun dailyLossSummary() {
        val s = resultSummary(state(GameFixtures.dailyLost), levels)
        assertTrue(s.daily)
        assertFalse(s.won)
        assertEquals(0, s.total)
        assertEquals(2, s.multiplier)
    }

    @Test // R5-07: after the start date the result bar follows the month's points
    fun monthlyResultUsesMonthPoints() {
        val g = state(GameFixtures.won).let { it.copy(profile = it.profile!!.copy(totalPoints = 1240, level = 1, monthPoints = 40)) }
        assertEquals(40, resultSummary(g, levels, monthly = true).progress?.points)
        assertEquals(1240, resultSummary(g, levels).progress?.points)
    }

    @Test // B-013 anti-farm: a 0-point win carries its reason to the result screen
    fun noScoreReasonReachesTheSummary() {
        val g = state(GameFixtures.won).let { it.copy(breakdown = it.breakdown!!.copy(total = 0, noScore = "too_fast")) }
        assertEquals("too_fast", resultSummary(g, levels).noScore)
        assertNull(resultSummary(state(GameFixtures.won), levels).noScore)
    }

    @Test
    fun breakdownParsesNoScore() {
        val b = ConfigJson.decodeFromString<Breakdown>("""{"base":0,"errorBonus":0,"hintPenalty":0,"total":0,"noScore":"repeat"}""")
        assertEquals("repeat", b.noScore)
    }
}
