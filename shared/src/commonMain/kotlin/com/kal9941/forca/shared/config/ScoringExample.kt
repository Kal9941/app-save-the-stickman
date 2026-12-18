package com.kal9941.forca.shared.config

/** The worked example on "Como funciona a pontuação" (R5-04, D-43); every number from the server config. */
data class ScoringExample(
    val base: Int,
    val errors: Int,
    val chancesLeft: Int,
    val chanceBonus: Int,
    val hints: Int,
    val hintCost: Int,
    val total: Int,
)

/** Same rule as the server (D-16): max(minSolved, base + min(chancesLeft × errorBonus, maxErrorBonus) − hints × hintCost). */
fun scoringExample(config: GameConfig, difficulty: String = "medium", errors: Int = 2, hints: Int = 1): ScoringExample {
    val rules = config.rules
    val base = config.difficulty.firstOrNull { it.difficulty == difficulty }?.basePoints ?: 0
    val left = (rules.maxErrors - errors).coerceAtLeast(0)
    val bonus = minOf(left * rules.errorBonus, rules.maxErrorBonus)
    val total = maxOf(rules.minSolvedPoints, base + bonus - hints * rules.hintCost)
    return ScoringExample(base, errors, left, bonus, hints, rules.hintCost, total)
}

/** Milestones in day order, whatever order the table returns. */
fun sortedMilestones(rows: List<StreakMilestone>): List<StreakMilestone> = rows.sortedBy { it.days }
