package com.kal9941.forca.shared.ranking

import kotlinx.serialization.Serializable

enum class RankingKind(val arg: String) { Daily("daily"), Overall("overall") }

/**
 * One `get_ranking` row (`B-006`): daily `{position, nickname, errors, hints, finishedAt}`, overall
 * `{position, nickname, totalPoints}`. `me` has the same shape; `position`/`nickname` null when not ranked.
 */
@Serializable
data class RankingEntry(
    val position: Int?,
    val nickname: String?,
    val errors: Int? = null,
    val hints: Int? = null,
    val finishedAt: String? = null,
    val totalPoints: Int? = null,
)

@Serializable
data class Ranking(val rows: List<RankingEntry>, val me: RankingEntry)
