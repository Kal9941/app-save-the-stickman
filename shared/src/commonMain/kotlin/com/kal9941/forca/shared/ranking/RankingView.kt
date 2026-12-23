package com.kal9941.forca.shared.ranking

/** [Hidden] by the caller only; [Review] = reported by several players, hidden from everyone until decided (D-60). */
enum class RowStatus { Visible, Hidden, Review }

/**
 * A listed row ready for display; [medal] 1..3 for the podium; [nickname] null unless [RowStatus.Visible].
 * [ref] identifies the player for report/hide/show; null = no actions (own row, under review, older db).
 */
data class RowView(
    val position: Int,
    val nickname: String?,
    val medal: Int?,
    val points: Int?,
    val status: RowStatus = RowStatus.Visible,
    val ref: String? = null,
)

sealed interface MeView {
    data class Ranked(val row: RowView) : MeView
    /** No nickname: not listed, no position (spec §6.4). */
    data object NeedsNickname : MeView
    /** Has a nickname, no points in this tab's period yet. */
    data object NotScored : MeView
}

data class RankingView(val kind: RankingKind, val rows: List<RowView>, val me: MeView, val nickname: String?, val nicknameRemoved: Boolean = false)

fun rankingView(kind: RankingKind, ranking: Ranking): RankingView {
    val me = ranking.me
    val rows = ranking.rows.mapNotNull { rowView(it, own = me.position != null && it.position == me.position) }
    val meView = when {
        me.nickname == null -> MeView.NeedsNickname
        else -> rowView(me, own = true)?.let { MeView.Ranked(it) } ?: MeView.NotScored
    }
    return RankingView(kind, rows, meView, me.nickname, me.nicknameRemoved)
}

/** Null = not listed: no position, or no nickname without a known reason. */
private fun rowView(e: RankingEntry, own: Boolean): RowView? {
    val position = e.position ?: return null
    val status = when {
        e.nickname != null -> RowStatus.Visible
        e.status == "hidden" -> RowStatus.Hidden
        e.status == "review" -> RowStatus.Review
        else -> return null
    }
    return RowView(
        position = position,
        nickname = e.nickname,
        medal = position.takeIf { it in 1..3 },
        points = e.totalPoints,
        status = status,
        ref = e.ref.takeUnless { own || status == RowStatus.Review },
    )
}
