package com.kal9941.forca.shared.ranking

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** A listed row ready for display; [medal] 1..3 for the podium, [time] only when it breaks a tie. */
data class RowView(
    val position: Int,
    val nickname: String,
    val medal: Int?,
    val errors: Int?,
    val hints: Int?,
    val time: String?,
    val points: Int?,
)

sealed interface MeView {
    data class Ranked(val row: RowView) : MeView
    /** No nickname: not listed, no position (spec §6.4). */
    data object NeedsNickname : MeView
    /** Daily, has a nickname, no won daily game today. */
    data object NotScoredToday : MeView
    /** Overall, has a nickname but no position yet (only in a race with `set_nickname`). */
    data object NotRanked : MeView
    /** Weekly (R4-01), has a nickname, no finished game since Monday 00:00 BRT. */
    data object NotScoredThisWeek : MeView
}

data class RankingView(val kind: RankingKind, val rows: List<RowView>, val me: MeView, val nickname: String?)

private const val BRT_OFFSET_SECONDS = -3 * 3600 // Brazil has no DST since 2019

/** `HH:mm` of an ISO instant in BRT (UTC−3). */
@OptIn(ExperimentalTime::class)
fun brtTime(isoInstant: String): String {
    val seconds = Instant.parse(isoInstant).epochSeconds + BRT_OFFSET_SECONDS
    val minuteOfDay = ((seconds.mod(86_400L)) / 60).toInt()
    return "${(minuteOfDay / 60).toString().padStart(2, '0')}:${(minuteOfDay % 60).toString().padStart(2, '0')}"
}

fun rankingView(kind: RankingKind, ranking: Ranking): RankingView {
    val rows = ranking.rows.filter { it.position != null && it.nickname != null }
    fun tied(i: Int, j: Int) = j in rows.indices && rows[i].errors == rows[j].errors && rows[i].hints == rows[j].hints
    val views = rows.mapIndexed { i, e ->
        val showTime = kind == RankingKind.Daily && (tied(i, i - 1) || tied(i, i + 1))
        rowView(e, time = if (showTime) e.finishedAt?.let(::brtTime) else null)
    }
    val me = ranking.me
    val meView = when {
        me.nickname == null -> MeView.NeedsNickname
        me.position == null -> when (kind) {
            RankingKind.Daily -> MeView.NotScoredToday
            RankingKind.Weekly -> MeView.NotScoredThisWeek
            RankingKind.Overall -> MeView.NotRanked
        }
        // the own row always shows its finish time: the player may be tied with someone outside the list
        else -> MeView.Ranked(rowView(me, time = if (kind == RankingKind.Daily) me.finishedAt?.let(::brtTime) else null))
    }
    return RankingView(kind, views, meView, me.nickname)
}

private fun rowView(e: RankingEntry, time: String?) = RowView(
    position = e.position!!,
    nickname = e.nickname!!,
    medal = e.position.takeIf { it in 1..3 },
    errors = e.errors,
    hints = e.hints,
    time = time,
    points = e.totalPoints,
)
