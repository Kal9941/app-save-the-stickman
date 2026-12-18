package com.kal9941.forca.shared.config

import kotlin.test.Test
import kotlin.test.assertEquals

/** R5-04 (D-43): the help screen's worked example follows the server's scoring rule (D-16). */
class ScoringExampleTest {
    private val config = ConfigFixtures.config

    @Test
    fun exampleWithTheDevRules() {
        // medium 20, 2 errors of 5 → 3 chances left × 3 = 9, 1 hint −5 → 24
        assertEquals(ScoringExample(base = 20, errors = 2, chancesLeft = 3, chanceBonus = 9, hints = 1, hintCost = 5, total = 24), scoringExample(config))
    }

    @Test
    fun bonusIsCapped() {
        val capped = config.copy(rules = config.rules.copy(maxErrorBonus = 6))
        val example = scoringExample(capped)
        assertEquals(6, example.chanceBonus)
        assertEquals(21, example.total)
    }

    @Test
    fun totalNeverBelowTheMinimum() {
        val tiny = config.copy(
            rules = config.rules.copy(errorBonus = 0),
            difficulty = listOf(DifficultyPoints("medium", 2)),
        )
        assertEquals(1, scoringExample(tiny).total)
    }

    @Test
    fun missingDifficultyCountsZero() {
        assertEquals(0, scoringExample(config.copy(difficulty = emptyList())).base)
    }

    @Test
    fun noChancesLeftWhenErrorsReachTheLimit() {
        val example = scoringExample(config, errors = 9, hints = 0)
        assertEquals(0, example.chancesLeft)
        assertEquals(0, example.chanceBonus)
    }

    @Test
    fun milestonesParseFromRows() {
        val rows = ConfigJson.decodeFromString<List<StreakMilestone>>("""[{"days":7,"bonus":25},{"days":3,"bonus":10}]""")
        assertEquals(listOf(StreakMilestone(3, 10), StreakMilestone(7, 25)), sortedMilestones(rows))
    }
}
