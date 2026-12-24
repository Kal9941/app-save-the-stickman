package com.kal9941.forca

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.config.StreakMilestone
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.screens.points.HelpSection
import com.kal9941.forca.ui.screens.points.hintDrop
import com.kal9941.forca.ui.screens.points.levelThresholds
import com.kal9941.forca.ui.screens.points.milestoneSummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** R5-04 (D-43, mockup 44): section order and the server-driven pieces of the help text. */
class ScoringHelpTextTest {
    @Test
    fun sectionsFollowTheMockup() {
        assertEquals(
            listOf("word", "chances", "hints", "daily", "streak", "lost", "levels", "rankings", "practice"),
            HelpSection.entries.map { it.id },
        )
    }

    @Test
    fun milestonesReadAsOneLine() {
        assertEquals("3 dias +10 · 7 dias +25 · 15 dias +50", milestoneSummary(listOf(StreakMilestone(3, 10), StreakMilestone(7, 25), StreakMilestone(15, 50))) { d, b -> "$d dias +$b" })
    }

    @Test
    fun noMilestonesNoLine() {
        assertNull(milestoneSummary(emptyList()) { _, _ -> "" })
    }

    @Test
    fun thresholdsFollowTheLanguage() {
        val levels = listOf(LevelConfig(1, 0, 80, 20, 0, 3), LevelConfig(2, 100, 50, 40, 10, 3), LevelConfig(5, 1500, 0, 40, 60, 2))
        assertEquals("0, 100 e 1.500", levelThresholds(levels, AppLanguage.Pt) { a, b -> "$a e $b" })
        assertEquals("0, 100 and 1,500", levelThresholds(levels, AppLanguage.En) { a, b -> "$a and $b" })
    }

    @Test
    fun hintLimitDropsAtLevelFour() {
        val levels = listOf(
            LevelConfig(1, 0, 80, 20, 0, 3), LevelConfig(2, 100, 50, 40, 10, 3), LevelConfig(3, 300, 30, 50, 20, 3),
            LevelConfig(4, 700, 10, 50, 40, 2), LevelConfig(5, 1500, 0, 40, 60, 2),
        )
        assertEquals(3 to (2 to 4), hintDrop(levels))
    }

    @Test
    fun sameHintLimitEverywhereHasNoDrop() {
        assertEquals(3 to null, hintDrop(listOf(LevelConfig(1, 0, 80, 20, 0, 3), LevelConfig(2, 100, 50, 40, 10, 3))))
    }
}
