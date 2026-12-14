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
        loader.load(RankingKind.Overall)
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Daily)
        job.cancel()
        // collector sees the Overall Ready, then the cached Daily Ready (no Loading in between)
        assertEquals(listOf(RankingKind.Overall, RankingKind.Daily), seen.map { assertIs<RankingState.Ready>(it).view.kind })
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
        loader.load(RankingKind.Overall)
        slowDaily.completeExceptionally(AppError.Offline)
        daily.join()
        assertEquals(RankingKind.Overall, assertIs<RankingState.Ready>(loader.state.value).view.kind)
        assertEquals(null, loader.events.tryReceive().getOrNull())
    }

    @Test // review minor: after a nickname is saved the other tab's cached list is not shown again
    fun forgetDropsCachedTabs() = runTest(UnconfinedTestDispatcher()) {
        val loader = RankingLoader(FakeRankings()) {}
        loader.load(RankingKind.Overall)
        loader.load(RankingKind.Daily)
        loader.forget()
        val seen = mutableListOf<RankingState>()
        val job = launch { loader.state.collect { seen += it } }
        loader.load(RankingKind.Overall)
        job.cancel()
        assertEquals(RankingState.Loading, seen[1])
    }
}
