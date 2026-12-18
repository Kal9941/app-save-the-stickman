package com.kal9941.forca.shared.ranking

/** A listed row ready for display; [medal] 1..3 for the podium. */
data class RowView(
    val position: Int,
    val nickname: String,
    val medal: Int?,
    val points: Int?,
)

sealed interface MeView {
    data class Ranked(val row: RowView) : MeView
    /** No nickname: not listed, no position (spec §6.4). */
    data object NeedsNickname : MeView
    /** Has a nickname, no points in this tab's period yet. */
    data object NotScored : MeView
}

data class RankingView(val kind: RankingKind, val rows: List<RowView>, val me: MeView, val nickname: String?)

fun rankingView(kind: RankingKind, ranking: Ranking): RankingView {
    val rows = ranking.rows.filter { it.position != null && it.nickname != null }.map(::rowView)
    val me = ranking.me
    val meView = when {
        me.nickname == null -> MeView.NeedsNickname
        me.position == null -> MeView.NotScored
        else -> MeView.Ranked(rowView(me))
    }
    return RankingView(kind, rows, meView, me.nickname)
}

private fun rowView(e: RankingEntry) = RowView(
    position = e.position!!,
    nickname = e.nickname!!,
    medal = e.position.takeIf { it in 1..3 },
    points = e.totalPoints,
)
