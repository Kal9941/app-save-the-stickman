package com.kal9941.forca.ui.screens.ranking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingLoader
import com.kal9941.forca.shared.ranking.RankingState
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Ranking (R2 artboard 17/18): Diário/Semanal/Geral tabs over [RankingLoader]; asks for a nickname once per visit. */
class RankingViewModel(container: AppContainer, initial: RankingKind, private val saved: SavedStateHandle) : ViewModel() {
    private val loader = RankingLoader(container.rankings) {
        val s = container.session.ensure()
        if (s is SessionState.Failed) throw s.error
    }
    val state: StateFlow<RankingState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    // the tab survives process death (saved state), not just rotation
    private val _tab = MutableStateFlow(RankingKind.entries.firstOrNull { it.arg == saved.get<String>(TAB_KEY) } ?: initial)
    val tab: StateFlow<RankingKind> = _tab.asStateFlow()

    /** Saved → reload the tab: the player now shows with a position. */
    val nickname = NicknameFlow(viewModelScope, container.nicknames) {
        loader.forget() // both lists changed: no stale tab after switching
        loader.load(_tab.value)
    }

    private var prompted = false

    init {
        reload()
        viewModelScope.launch {
            loader.state.collect { s ->
                if (s is RankingState.Ready && s.view.nickname == null && !prompted) {
                    prompted = true
                    nickname.open(null)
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
        viewModelScope.launch { loader.load(_tab.value) }
    }

    private companion object {
        const val TAB_KEY = "rankingTab" // saved-state key, not a test tag
    }
}
