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
)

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
