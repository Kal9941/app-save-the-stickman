package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

private class FakePeriods(
    var turns: List<RankingTurn> = emptyList(),
    var turnsError: Throwable? = null,
    var markError: Throwable? = null,
    var historyError: Throwable? = null,
) : RankingPeriodsSource {
    val marked = mutableListOf<Pair<RankingKind, String>>()
    override suspend fun unseenTurns(): List<RankingTurn> { turnsError?.let { throw it }; return turns }
    override suspend fun markTurnsSeen(kind: RankingKind, periodStart: String) {
        marked += kind to periodStart
        markError?.let { throw it }
    }
    override suspend fun history(kind: RankingKind): RankingHistory {
        historyError?.let { throw it }
        return RankingHistory(listOf(HistoryRow("2026-11-01", 3, 1240, 120)), HistoryRow("2026-11-01", 3, 1240, 120))
    }
}

/** R5-06 (D-46): one turn card at a time, oldest first; history sheet per tab. */
class RankingPeriodsTest {
    private val day = RankingTurn("daily", "2026-12-17", 4, 64, 31)
    private val month = RankingTurn("monthly", "2026-11-01", 3, 1240, 120)

    @Test
    fun turnsShowOneAtATimeOldestFirst() = runTest {
        val src = FakePeriods(listOf(day, month))
        val q = TurnQueue(src)
        q.load()
        assertEquals(day, q.current.value)
        q.dismiss()
        assertEquals(listOf(RankingKind.Daily to "2026-12-17"), src.marked)
        assertEquals(month, q.current.value)
        q.dismiss()
        assertNull(q.current.value)
    }

    @Test
    fun turnsFailureShowsNothing() = runTest {
        val q = TurnQueue(FakePeriods(turnsError = AppError.Offline))
        q.load()
        assertNull(q.current.value)
    }

    @Test
    fun markFailureStillClosesTheCard() = runTest {
        val q = TurnQueue(FakePeriods(listOf(day), markError = AppError.Offline))
        q.load()
        q.dismiss()
        assertNull(q.current.value)
    }

    @Test
    fun loadOncePerVisit() = runTest {
        val src = FakePeriods(listOf(day))
        val q = TurnQueue(src)
        q.load()
        q.dismiss()
        q.load() // a tab switch must not bring the dismissed card back
        assertNull(q.current.value)
    }

    @Test
    fun turnKindFromPeriod() {
        assertEquals(RankingKind.Weekly, RankingTurn("weekly", "2026-12-07", 1, 10, 2).kind)
    }

    @Test
    fun historyOpensReadyAndCloses() = runTest {
        val h = HistoryLoader(FakePeriods())
        assertEquals(HistoryState.Closed, h.state.value)
        h.open(RankingKind.Monthly)
        val ready = assertIs<HistoryState.Ready>(h.state.value)
        assertEquals(RankingKind.Monthly, ready.kind)
        assertEquals(3, ready.history.best?.position)
        h.close()
        assertEquals(HistoryState.Closed, h.state.value)
    }

    @Test
    fun historyFailureCanRetry() = runTest {
        val src = FakePeriods(historyError = AppError.Offline)
        val h = HistoryLoader(src)
        h.open(RankingKind.Daily)
        assertEquals(HistoryState.Failed(RankingKind.Daily), h.state.value)
        src.historyError = null
        h.open(RankingKind.Daily)
        assertIs<HistoryState.Ready>(h.state.value)
    }
}
