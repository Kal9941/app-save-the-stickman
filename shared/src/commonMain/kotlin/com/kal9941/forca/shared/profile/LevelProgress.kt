package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.config.LevelConfig

/** Display-only progress toward the next level (Home and Points screens). */
data class LevelProgress(
    val level: Int,
    val points: Int,
    val nextLevel: Int?,
    val nextMinPoints: Int?,
    val missing: Int,
    val fraction: Float,
    /** R5-07: [points] are the month's points ("pts no mês"); [total] is the lifetime total. */
    val monthly: Boolean = false,
    val total: Int = points,
)

/**
 * R5-07 (D-52): the level follows the month's points once [monthStart] (the profile's BRT month, or today when
 * unknown) reaches `game_rules.monthly_level_from`. ISO dates compare as strings.
 */
fun monthlyLevel(rules: com.kal9941.forca.shared.config.GameRules, monthStart: String?): Boolean {
    val from = rules.monthlyLevelFrom ?: return false
    return (monthStart ?: com.kal9941.forca.shared.core.brtDate()) >= from
}

/**
 * Derives the level band of [points] from the `level_config` thresholds (any order).
 * At the top level there is no next level and the bar is full; with no config, level 1.
 */
fun levelProgress(points: Int, levels: List<LevelConfig>): LevelProgress {
    val sorted = levels.sortedBy { it.minPoints }
    val currentIndex = sorted.indexOfLast { points >= it.minPoints }
    if (currentIndex < 0) return LevelProgress(1, points, null, null, 0, 0f)
    val current = sorted[currentIndex]
    val next = sorted.getOrNull(currentIndex + 1)
        ?: return LevelProgress(current.level, points, null, null, 0, 1f)
    val span = (next.minPoints - current.minPoints).coerceAtLeast(1)
    return LevelProgress(
        level = current.level,
        points = points,
        nextLevel = next.level,
        nextMinPoints = next.minPoints,
        missing = next.minPoints - points,
        fraction = (points - current.minPoints).toFloat() / span,
    )
}
