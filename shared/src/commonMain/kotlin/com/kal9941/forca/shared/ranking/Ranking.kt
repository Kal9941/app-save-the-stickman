package com.kal9941.forca.shared.ranking

import kotlinx.serialization.Serializable

/** Tabs in display order (R5-06, D-45: Diário · Semanal · Mensal). */
enum class RankingKind(val arg: String) {
    Daily("daily"), Weekly("weekly"), Monthly("monthly");

    companion object {
        /** The tab a `RankingRoute(tab)` opens on; the old `overall` → Mensal; unknown or missing → Diário. */
        fun fromArg(arg: String?): RankingKind =
            if (arg == "overall") Monthly else entries.firstOrNull { it.arg == arg } ?: Daily
    }
}

/**
 * One `get_ranking` row (`B-011`, `B-015`): `{position, nickname, totalPoints, ref, status}`; [ref] = opaque player id,
 * [status] `visible` | `hidden` | `review`, [nickname] null unless visible. `me` has no ref or status, carries
 * [nicknameRemoved], and has `position`/`nickname` null when not ranked.
 */
@Serializable
data class RankingEntry(
    val position: Int?,
    val nickname: String?,
    val totalPoints: Int? = null,
    val ref: String? = null,
    val status: String? = null,
    val nicknameRemoved: Boolean = false,
)

@Serializable
data class Ranking(val rows: List<RankingEntry>, val me: RankingEntry)

/** A closed period the caller was ranked in and has not seen (`ranking_unseen_turns`, D-46). */
@Serializable
data class RankingTurn(val period: String, val periodStart: String, val position: Int, val points: Int, val players: Int) {
    val kind: RankingKind get() = RankingKind.fromArg(period)
}

/** One closed period of the caller (`ranking_history`). */
@Serializable
data class HistoryRow(val periodStart: String, val position: Int, val points: Int, val players: Int)

/** Newest first (30 days / 12 weeks / 12 months); [best] = best position, earliest on ties, from the db. */
@Serializable
data class RankingHistory(val rows: List<HistoryRow>, val best: HistoryRow? = null)
