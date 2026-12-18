package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.config.GameRules
import com.kal9941.forca.shared.core.brtDate
import com.kal9941.forca.shared.game.PostGameProfile
import com.kal9941.forca.shared.home.progressFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** R5-07 (D-52, db `F-013`/`B-012`): from `monthly_level_from` the level bar follows the month's points. */
class MonthlyLevelTest {
    private val levels = ConfigFixtures.levels
    private val rules = ConfigFixtures.rules.copy(monthlyLevelFrom = "2027-01-01")

    @Test
    fun rulesParseTheStartDate() {
        val r = ConfigJson.decodeFromString<List<GameRules>>(
            """[{"max_errors":5,"error_bonus":3,"max_error_bonus":15,"hint_cost":5,"min_solved_points":1,"daily_multiplier":2,"monthly_level_from":"2027-01-01"}]""",
        ).single()
        assertEquals("2027-01-01", r.monthlyLevelFrom)
        assertNull(ConfigFixtures.rules.monthlyLevelFrom)
    }

    @Test
    fun profileParsesMonthFields() {
        val p = ConfigJson.decodeFromString<List<Profile>>(
            """[{"total_points":1240,"level":2,"month_points":99,"month_start":"2027-01-01"}]""",
        ).single()
        assertEquals(99, p.monthPoints)
        assertEquals("2027-01-01", p.monthStart)
    }

    @Test
    fun postGameProfileParsesMonthPoints() {
        val p = ConfigJson.decodeFromString<PostGameProfile>("""{"totalPoints":1240,"level":1,"monthPoints":40}""")
        assertEquals(40, p.monthPoints)
    }

    @Test
    fun activeFromTheStartMonth() {
        assertFalse(monthlyLevel(rules, "2026-12-01"))
        assertTrue(monthlyLevel(rules, "2027-01-01"))
        assertTrue(monthlyLevel(rules, "2027-02-01"))
        assertFalse(monthlyLevel(ConfigFixtures.rules, "2027-02-01")) // db without the column: old rule
    }

    @Test
    fun brtDateIsUtcMinusThree() {
        // 2027-01-01T02:59:59Z is still 2026-12-31 in Brasília; 03:00Z is day 1
        assertEquals("2026-12-31", brtDate(1_798_772_399L))
        assertEquals("2027-01-01", brtDate(1_798_772_400L))
        assertEquals("2024-02-29", brtDate(1_709_218_800L)) // leap day, 12:00 BRT
    }

    @Test
    fun monthlyBarUsesMonthPoints() {
        val p = Profile(totalPoints = 1240, level = 1, monthPoints = 40, monthStart = "2027-01-01")
        val progress = progressFor(p, levels, monthly = true)
        assertEquals(1, progress.level)
        assertEquals(40, progress.points)
        assertEquals(60, progress.missing)
        assertTrue(progress.monthly)
        assertEquals(1240, progress.total)
    }

    @Test
    fun oldRuleUsesTotalPoints() {
        val p = Profile(totalPoints = 140, level = 2, monthPoints = 40)
        val progress = progressFor(p, levels)
        assertEquals(140, progress.points)
        assertFalse(progress.monthly)
    }
}
