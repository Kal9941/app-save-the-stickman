package com.kal9941.forca.shared.ranking

import kotlinx.serialization.Serializable

/** Tabs in display order (R4: Diário · Semanal · Geral). */
enum class RankingKind(val arg: String) {
    Daily("daily"), Weekly("weekly"), Overall("overall");

    companion object {
        /** The tab a `RankingRoute(tab)` opens on; unknown or missing → Diário. */
        fun fromArg(arg: String?): RankingKind = entries.firstOrNull { it.arg == arg } ?: Daily
    }
}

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
