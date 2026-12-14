package com.kal9941.forca.shared.ranking

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RankingViewTest {
    private fun daily(pos: Int, e: Int, h: Int, at: String = "2026-12-14T1$pos:00:00Z") = RankingEntry(pos, "p$pos", e, h, at)

    @Test
    fun brtTimeIsUtcMinusThree() {
        assertEquals("07:12", brtTime("2026-12-14T10:12:00Z"))
        assertEquals("21:05", brtTime("2026-12-15T00:05:30.123+00:00"))
    }

    @Test
    fun medalsForTopThree() {
        val view = rankingView(RankingKind.Daily, Ranking((1..4).map { daily(it, it, 0) }, RankingEntry(null, null)))
        assertEquals(listOf(1, 2, 3, null), view.rows.map { it.medal })
    }

    @Test
    fun timeOnlyOnTies() {
        val view = rankingView(RankingKind.Daily, Ranking(listOf(daily(1, 0, 0), daily(2, 0, 0), daily(3, 0, 1)), RankingEntry(null, null)))
        assertEquals("08:00", view.rows[0].time)
        assertEquals("09:00", view.rows[1].time)
        assertNull(view.rows[2].time)
    }

    @Test
    fun meWithoutNicknameNeedsNickname() {
        val view = rankingView(RankingKind.Overall, Ranking(emptyList(), RankingEntry(null, null, totalPoints = 140)))
        assertEquals(MeView.NeedsNickname, view.me)
        assertNull(view.nickname)
    }

    @Test
    fun dailyNotScoredToday() {
        val view = rankingView(RankingKind.Daily, Ranking(emptyList(), RankingEntry(null, "kal_9")))
        assertEquals(MeView.NotScoredToday, view.me)
        assertEquals("kal_9", view.nickname)
    }

    @Test
    fun meRanked() {
        val view = rankingView(RankingKind.Overall, Ranking(emptyList(), RankingEntry(87, "kal_9", totalPoints = 140)))
        assertEquals(MeView.Ranked(RowView(87, "kal_9", null, null, null, null, 140)), view.me)
    }
}
