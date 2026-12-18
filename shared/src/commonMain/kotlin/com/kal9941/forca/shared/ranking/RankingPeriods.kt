package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Turns and history (`B-011`, R5-06): non-anonymous only, caller's own data. */
interface RankingPeriodsSource {
    suspend fun unseenTurns(): List<RankingTurn>
    suspend fun markTurnsSeen(kind: RankingKind, periodStart: String)
    suspend fun history(kind: RankingKind): RankingHistory
}

/**
 * The turn cards of one Ranking visit (D-46): loaded once, shown one at a time oldest first; each is marked
 * seen when dismissed. Failures never block the list: no card, or the card closes anyway (it may return next visit).
 */
class TurnQueue(private val source: RankingPeriodsSource) {
    private val _current = MutableStateFlow<RankingTurn?>(null)
    val current: StateFlow<RankingTurn?> = _current.asStateFlow()

    private val pending = ArrayDeque<RankingTurn>()
    private var loaded = false

    suspend fun load() {
        if (loaded) return
        loaded = true
        val turns = try {
            source.unseenTurns()
        } catch (t: Throwable) {
            ForcaLog.event("ranking", "turns_failed", classify(t).message) // rethrows cancellation
            emptyList()
        }
        ForcaLog.event("ranking", "turns", "n=${turns.size}")
        pending.addAll(turns)
        _current.value = pending.removeFirstOrNull()
    }

    suspend fun dismiss() {
        val turn = _current.value ?: return
        _current.value = null
        try {
            source.markTurnsSeen(turn.kind, turn.periodStart)
        } catch (t: Throwable) {
            ForcaLog.event("ranking", "turn_mark_failed", classify(t).message)
        }
        _current.value = pending.removeFirstOrNull()
    }
}

sealed interface HistoryState {
    data object Closed : HistoryState
    data class Loading(val kind: RankingKind) : HistoryState
    data class Ready(val kind: RankingKind, val history: RankingHistory) : HistoryState
    data class Failed(val kind: RankingKind) : HistoryState
}

/** "Meu histórico" bottom sheet (mockup 48) for one tab. */
class HistoryLoader(private val source: RankingPeriodsSource) {
    private val _state = MutableStateFlow<HistoryState>(HistoryState.Closed)
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    suspend fun open(kind: RankingKind) {
        _state.value = HistoryState.Loading(kind)
        val next = try {
            HistoryState.Ready(kind, source.history(kind)).also {
                ForcaLog.event("ranking", "history", "${kind.arg} rows=${it.history.rows.size}")
            }
        } catch (t: Throwable) {
            ForcaLog.event("ranking", "history_failed", classify(t).message) // rethrows cancellation
            HistoryState.Failed(kind)
        }
        if (_state.value == HistoryState.Loading(kind)) _state.value = next // closed meanwhile: stay closed
    }

    fun close() {
        _state.value = HistoryState.Closed
    }
}
