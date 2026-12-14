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

    suspend fun load(kind: RankingKind) {
        _state.value = cache[kind] ?: RankingState.Loading
        _state.value = try {
            session()
            val view = rankingView(kind, source.ranking(kind))
            ForcaLog.event("ranking", kind.arg, "rows=${view.rows.size} me=${meName(view.me)}")
            RankingState.Ready(view).also { cache[kind] = it }
        } catch (t: Throwable) {
            val error = classify(t) // rethrows cancellation
            _events.trySend(error.toEvent())
            RankingState.Failed(error)
        }
    }

    private fun meName(me: MeView) = when (me) {
        is MeView.Ranked -> "ranked"
        MeView.NeedsNickname -> "no_nickname"
        MeView.NotScoredToday -> "not_scored"
    }
}
