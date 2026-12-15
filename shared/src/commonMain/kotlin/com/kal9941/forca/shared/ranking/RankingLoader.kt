package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.toEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RankingState {
    data object Loading : RankingState
    data class Ready(val view: RankingView) : RankingState
    data class Failed(val error: AppError) : RankingState
}

/**
 * Loads one tab behind a guaranteed session ([session] throws when it cannot be had). The last Ready of
 * each tab is shown at once when switching back, while the fresh one loads.
 */
class RankingLoader(private val source: RankingSource, private val session: suspend () -> Unit) {
    private val _state = MutableStateFlow<RankingState>(RankingState.Loading)
    val state: StateFlow<RankingState> = _state.asStateFlow()

    private val _events = Channel<LoadEvent>(Channel.BUFFERED)
    val events: ReceiveChannel<LoadEvent> = _events

    private val cache = mutableMapOf<RankingKind, RankingState.Ready>()

    /** Drops every cached tab (a nickname was saved: the lists changed). */
    fun forget() = cache.clear()

    /** Only the latest [load] may publish: a slower older one (other tab) is dropped, result and event. */
    private var generation = 0

    suspend fun load(kind: RankingKind) {
        val mine = ++generation
        _state.value = cache[kind] ?: RankingState.Loading
        val next = try {
            session()
            val view = rankingView(kind, source.ranking(kind))
            ForcaLog.event("ranking", kind.arg, "rows=${view.rows.size} me=${meName(view.me)}")
            RankingState.Ready(view).also { cache[kind] = it }
        } catch (t: Throwable) {
            val error = classify(t) // rethrows cancellation
            if (mine == generation) _events.trySend(error.toEvent())
            RankingState.Failed(error)
        }
        if (mine == generation) _state.value = next
    }

    private fun meName(me: MeView) = when (me) {
        is MeView.Ranked -> "ranked"
        MeView.NeedsNickname -> "no_nickname"
        MeView.NotScoredToday -> "not_scored"
        MeView.NotRanked -> "not_ranked"
        MeView.NotScoredThisWeek -> "not_scored_week"
    }
}
