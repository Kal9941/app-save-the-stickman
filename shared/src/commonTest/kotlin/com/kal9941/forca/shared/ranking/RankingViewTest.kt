package com.kal9941.forca.shared.ranking

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** R5-06 (D-45, `B-011`): every tab is points; Mensal replaces Geral. */
class RankingViewTest {
    private fun row(pos: Int, pts: Int) = RankingEntry(pos, "p$pos", totalPoints = pts)

    @Test
    fun kindsInTabOrder() {
        assertEquals(listOf(RankingKind.Daily, RankingKind.Weekly, RankingKind.Monthly), RankingKind.entries)
        assertEquals(listOf("daily", "weekly", "monthly"), RankingKind.entries.map { it.arg })
    }

    @Test
    fun routeArgOpensItsTab() {
        assertEquals(RankingKind.Weekly, RankingKind.fromArg("weekly"))
        assertEquals(RankingKind.Monthly, RankingKind.fromArg("monthly"))
        assertEquals(RankingKind.Monthly, RankingKind.fromArg("overall")) // older saved state / route
        assertEquals(RankingKind.Daily, RankingKind.fromArg(null))
        assertEquals(RankingKind.Daily, RankingKind.fromArg("x"))
    }

    @Test
    fun dailyRowsArePoints() {
        val view = rankingView(RankingKind.Daily, Ranking(listOf(row(1, 64), row(2, 58)), RankingEntry(null, "kal_9")))
        assertEquals(listOf(64, 58), view.rows.map { it.points })
    }

    @Test
    fun medalsForTopThree() {
        val view = rankingView(RankingKind.Monthly, Ranking((1..4).map { row(it, 100 - it) }, RankingEntry(null, null)))
        assertEquals(listOf(1, 2, 3, null), view.rows.map { it.medal })
    }

    @Test
    fun meWithoutNicknameNeedsNickname() {
        val view = rankingView(RankingKind.Monthly, Ranking(emptyList(), RankingEntry(null, null, totalPoints = 140)))
        assertEquals(MeView.NeedsNickname, view.me)
        assertNull(view.nickname)
    }

    @Test
    fun nicknameWithoutPositionIsNotScored() {
        for (kind in RankingKind.entries) {
            val view = rankingView(kind, Ranking(emptyList(), RankingEntry(null, "kal_9")))
            assertEquals(MeView.NotScored, view.me, kind.name)
            assertEquals("kal_9", view.nickname)
        }
    }

    @Test
    fun meRanked() {
        val view = rankingView(RankingKind.Daily, Ranking(emptyList(), RankingEntry(12, "kal_9", totalPoints = 64)))
        assertEquals(MeView.Ranked(RowView(12, "kal_9", null, 64)), view.me)
    }

    @Test
    fun rowsWithoutPositionOrNameAreDropped() {
        val view = rankingView(RankingKind.Daily, Ranking(listOf(row(1, 10), RankingEntry(null, "x", totalPoints = 5)), RankingEntry(null, null)))
        assertEquals(1, view.rows.size)
    }

    private val me = RankingEntry(12, "kal_9", totalPoints = 64)
    private fun state(pos: Int, status: String, nickname: String? = null) =
        RankingEntry(pos, nickname, totalPoints = 100 - pos, ref = "r$pos", status = status)

    @Test // R6-08: the row stays, without the nickname
    fun hiddenRowsKeepPositionAndPoints() {
        val rows = rankingView(RankingKind.Daily, Ranking(listOf(state(1, "hidden"), state(2, "hidden")), me)).rows
        assertEquals(
            listOf(
                RowView(1, null, 1, 99, RowStatus.Hidden, "r1"),
                RowView(2, null, 2, 98, RowStatus.Hidden, "r2"),
            ),
            rows,
        )
    }

    @Test
    fun visibleRowKeepsItsRef() {
        val rows = rankingView(RankingKind.Daily, Ranking(listOf(state(3, "visible", "ana_b")), me)).rows
        assertEquals(listOf(RowView(3, "ana_b", 3, 97, RowStatus.Visible, "r3")), rows)
    }

    @Test
    fun reviewRowHasNoActions() {
        val row = rankingView(RankingKind.Daily, Ranking(listOf(state(5, "review")), me)).rows.single()
        assertEquals(RowView(5, null, null, 95, RowStatus.Review, null), row)
    }

    @Test
    fun ownRowHasNoActions() {
        val row = rankingView(RankingKind.Daily, Ranking(listOf(state(12, "visible", "kal_9")), me)).rows.single()
        assertNull(row.ref)
        assertEquals("kal_9", row.nickname)
    }

    @Test // a db without F-017
    fun oldServerRowsAreVisibleWithoutActions() {
        val old = listOf(row(1, 64), RankingEntry(2, null, totalPoints = 50))
        val rows = rankingView(RankingKind.Daily, Ranking(old, me)).rows
        assertEquals(listOf(RowView(1, "p1", 1, 64, RowStatus.Visible, null)), rows)
    }

    @Test
    fun unknownStatusWithoutNicknameIsDropped() {
        assertEquals(emptyList(), rankingView(RankingKind.Daily, Ranking(listOf(state(1, "other")), me)).rows)
    }

    @Test
    fun removedNicknameIsReported() {
        val view = rankingView(RankingKind.Daily, Ranking(emptyList(), RankingEntry(null, null, nicknameRemoved = true)))
        assertEquals(true, view.nicknameRemoved)
        assertEquals(MeView.NeedsNickname, view.me)
        assertEquals(false, rankingView(RankingKind.Daily, Ranking(emptyList(), me)).nicknameRemoved)
    }
}
