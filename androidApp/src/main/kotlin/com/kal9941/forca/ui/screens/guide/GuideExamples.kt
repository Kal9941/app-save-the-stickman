package com.kal9941.forca.ui.screens.guide

import com.kal9941.forca.shared.ranking.HistoryRow
import com.kal9941.forca.shared.ranking.MeView
import com.kal9941.forca.shared.ranking.RankingHistory
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingView
import com.kal9941.forca.shared.ranking.RowView
import java.time.LocalDate

/** Invented rows above the player's [points] (mockup 92): no request, no real nickname. */
fun exampleRanking(points: Int, player: (Int) -> String, me: String): RankingView {
    val rows = listOf(70, 55, 40, 25, 10).mapIndexed { i, ahead ->
        val position = i + 1
        RowView(position, player(position), medal = position.takeIf { it <= 3 }, points = points + ahead)
    }
    return RankingView(RankingKind.Daily, rows, MeView.Ranked(RowView(rows.size + 1, me, medal = null, points = points)), nickname = me)
}

/** Three closed days before [today] (mockup 93). */
fun exampleHistory(today: LocalDate): RankingHistory {
    val rows = listOf(4 to 52, 2 to 74, 9 to 31).mapIndexed { i, (position, points) ->
        HistoryRow(today.minusDays(i + 1L).toString(), position, points, players = 20)
    }
    return RankingHistory(rows, best = rows.minBy { it.position })
}
