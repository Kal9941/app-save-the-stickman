package com.kal9941.forca.ui.screens.ranking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.ranking.HistoryLoader
import com.kal9941.forca.shared.ranking.HistoryState
import com.kal9941.forca.shared.ranking.Moderator
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingLoader
import com.kal9941.forca.shared.ranking.RankingState
import com.kal9941.forca.shared.ranking.RankingTurn
import com.kal9941.forca.shared.ranking.TurnQueue
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Ranking (R5-06): Diário/Semanal/Mensal over [RankingLoader], the turn cards and "Meu histórico"; asks for a nickname once per visit. */
class RankingViewModel(container: AppContainer, initial: RankingKind, private val saved: SavedStateHandle) : ViewModel() {
    private val loader = RankingLoader(container.rankings) {
        val s = container.session.ensure()
        if (s is SessionState.Failed) throw s.error
    }
    val state: StateFlow<RankingState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    private val turns = TurnQueue(container.rankings)
    /** The turn card on screen (D-46), oldest unseen first. */
    val turn: StateFlow<RankingTurn?> = turns.current

    private val historyLoader = HistoryLoader(container.rankings)
    val history: StateFlow<HistoryState> = historyLoader.state

    // the tab survives process death (saved state), not just rotation
    private val _tab = MutableStateFlow(RankingKind.fromArg(saved.get<String>(TAB_KEY) ?: initial.arg))
    val tab: StateFlow<RankingKind> = _tab.asStateFlow()

    /** Saved → reload the tab: the player now shows with a position. */
    val nickname = NicknameFlow(viewModelScope, container.nicknames) {
        loader.forget() // every list changed: no stale tab after switching
        loader.load(_tab.value)
    }

    /** Report, hide and show from a row's "⋮" (R6-08). */
    val player = PlayerActions(viewModelScope, Moderator(container.rankings) { loader.refresh(_tab.value) })

    private var prompted = false

    init {
        reload()
        viewModelScope.launch {
            loader.state.collect { s ->
                if (s is RankingState.Ready && s.view.nickname == null && !prompted) {
                    prompted = true
                    if (s.view.nicknameRemoved) nickname.openRemoved() else nickname.open(null)
                }
            }
        }
    }

    fun select(kind: RankingKind) {
        if (kind == _tab.value) return
        _tab.value = kind
        saved[TAB_KEY] = kind.arg
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            loader.load(_tab.value)
            // once per visit, after the session is known good (a guest never gets here: JF015 leaves)
            if (loader.state.value is RankingState.Ready) turns.load()
        }
    }

    /** "Ver o ranking de …": the card closes (marked seen) and that tab opens. */
    fun turnGo() {
        val t = turn.value ?: return
        viewModelScope.launch { turns.dismiss() }
        select(t.kind)
    }

    /** "Meu histórico" on the card: closes it and opens the history of that period's tab. */
    fun turnHistory() {
        val t = turn.value ?: return
        viewModelScope.launch { turns.dismiss() }
        openHistory(t.kind)
    }

    fun turnDismiss() {
        viewModelScope.launch { turns.dismiss() }
    }

    fun openHistory(kind: RankingKind = _tab.value) {
        viewModelScope.launch { historyLoader.open(kind) }
    }

    fun closeHistory() = historyLoader.close()

    private companion object {
        const val TAB_KEY = "rankingTab" // saved-state key, not a test tag
    }
}
