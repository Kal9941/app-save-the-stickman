package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.home.LoadEvent
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class FakeRankings(var error: Throwable? = null) : RankingSource {
    val calls = mutableListOf<RankingKind>()
    override suspend fun ranking(kind: RankingKind, limit: Int): Ranking {
        calls += kind
        error?.let { throw it }
        val me = if (kind == RankingKind.Daily) RankingEntry(null, "kal_9") else RankingEntry(87, "kal_9", totalPoints = 140)
        return Ranking(emptyList(), me)
    }
}

class RankingLoaderTest {
    @Test
    fun loadsReady() = runTest {
        val loader = RankingLoader(FakeRankings()) {}
        loader.load(RankingKind.Daily)
        assertEquals(RankingKind.Daily, assertIs<RankingState.Ready>(loader.state.value).view.kind)
    }

    @Test
    fun offlineEmitsEvent() = runTest {
        val loader = RankingLoader(FakeRankings(AppError.Offline)) {}
        loader.load(RankingKind.Daily)
        assertEquals(RankingState.Failed(AppError.Offline), loader.state.value)
        assertEquals(LoadEvent.Offline, loader.events.tryReceive().getOrNull())
    }

    @Test
    fun tabSwitchShowsCachedThenFresh() = runTest(UnconfinedTestDispatcher()) {
        val loader = RankingLoader(FakeRankings()) {}
        loader.load(RankingKind.Daily)
        loader.load(RankingKind.Monthly)
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Daily)
        job.cancel()
        // collector sees the Overall Ready, then the cached Daily Ready (no Loading in between)
        assertEquals(listOf(RankingKind.Monthly, RankingKind.Daily), seen.map { assertIs<RankingState.Ready>(it).view.kind })
    }

    @Test // final review: a slow old-tab response must not overwrite the current tab
    fun staleLoadIsIgnored() = runTest(UnconfinedTestDispatcher()) {
        val slowDaily = kotlinx.coroutines.CompletableDeferred<Ranking>()
        val source = object : RankingSource {
            override suspend fun ranking(kind: RankingKind, limit: Int): Ranking =
                if (kind == RankingKind.Daily) slowDaily.await() else Ranking(emptyList(), RankingEntry(87, "kal_9", totalPoints = 140))
        }
        val loader = RankingLoader(source) {}
        val daily = launch { loader.load(RankingKind.Daily) }
        loader.load(RankingKind.Monthly)
        slowDaily.completeExceptionally(AppError.Offline)
        daily.join()
        assertEquals(RankingKind.Monthly, assertIs<RankingState.Ready>(loader.state.value).view.kind)
        assertEquals(null, loader.events.tryReceive().getOrNull())
    }

    @Test // review minor: after a nickname is saved the other tab's cached list is not shown again
    fun forgetDropsCachedTabs() = runTest(UnconfinedTestDispatcher()) {
        val loader = RankingLoader(FakeRankings()) {}
        loader.load(RankingKind.Monthly)
        loader.load(RankingKind.Daily)
        loader.forget()
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Monthly)
        job.cancel()
        assertEquals(RankingState.Loading, seen[1])
    }

    @Test // R6-08: after a report the open tab reloads in place, the other tabs start fresh
    fun refreshKeepsTheTabOnScreenAndForgetsTheOthers() = runTest(UnconfinedTestDispatcher()) {
        val loader = RankingLoader(FakeRankings()) {}
        loader.load(RankingKind.Monthly)
        loader.load(RankingKind.Daily)
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.refresh(RankingKind.Daily)
        assertTrue(seen.none { it is RankingState.Loading })
        loader.load(RankingKind.Monthly)
        job.cancel()
        assertTrue(seen.any { it is RankingState.Loading })
    }

    @Test // review: the list from before a report never comes back from the cache
    fun failedRefreshDropsTheOldList() = runTest(UnconfinedTestDispatcher()) {
        val source = FakeRankings()
        val loader = RankingLoader(source) {}
        loader.load(RankingKind.Daily)
        source.error = AppError.Offline
        loader.refresh(RankingKind.Daily)
        assertEquals(RankingState.Failed(AppError.Offline), loader.state.value)
        source.error = null
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Daily)
        job.cancel()
        assertEquals(RankingState.Loading, seen[1])
    }

    @Test // review: a slow load started before the report does not put the old list back in the cache
    fun outdatedLoadIsNotCached() = runTest(UnconfinedTestDispatcher()) {
        val slow = kotlinx.coroutines.CompletableDeferred<Unit>()
        var calls = 0
        val source = object : RankingSource {
            override suspend fun ranking(kind: RankingKind, limit: Int): Ranking {
                val points = ++calls
                if (points == 1) slow.await()
                return Ranking(emptyList(), RankingEntry(87, "kal_9", totalPoints = points))
            }
        }
        val loader = RankingLoader(source) {}
        val old = launch { loader.load(RankingKind.Daily) }
        loader.refresh(RankingKind.Daily)
        slow.complete(Unit)
        old.join()
        val seen = mutableListOf<RankingState>()
        loader.load(RankingKind.Monthly)
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Daily)
        job.cancel()
        val points = seen.filterIsInstance<RankingState.Ready>().filter { it.view.kind == RankingKind.Daily }
            .map { assertIs<MeView.Ranked>(it.view.me).row.points }
        assertTrue(1 !in points, points.toString())
    }
}
