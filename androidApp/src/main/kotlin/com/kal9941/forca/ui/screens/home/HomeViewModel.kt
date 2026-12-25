package com.kal9941.forca.ui.screens.home

import kotlinx.coroutines.channels.Channel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import com.kal9941.forca.auth.GoogleFlow
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.home.HomeLoader
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.RepositoryAppSources
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Thin: exposes [HomeLoader] state and one-shot events, forwards reloads; logic lives in `shared`. */
class HomeViewModel(private val container: AppContainer) : ViewModel() {
    private val loader = HomeLoader(RepositoryAppSources(container.session, container.config, container.profile, container.daily) { container.playLanguage().tag })
    val state: StateFlow<HomeState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    /** "Entrar com Google" for a guest; a new account also drops the last result (spec §6.1). */
    val google = GoogleFlow(viewModelScope, container.account) {
        container.lastResult = null
        container.syncReminder() // a linked or switched account may now get the 9:00 reminder
        loader.load()
    }

    /** Footer "Escolha seu apelido": a saved nickname reloads Home ("Jogando como …"). */
    val nickname = NicknameFlow(viewModelScope, container.nicknames) { loader.load(quiet = true) }

    private val _bonusArrived = Channel<Int>(Channel.BUFFERED)
    /** Points of a welcome bonus the server could not confirm before (R6-10). */
    val bonusArrived: ReceiveChannel<Int> = _bonusArrived

    init {
        reload()
        // the player waits on Home and the connection comes back
        viewModelScope.launch {
            container.bonus.arrivals(container.connectivity.online).collect(::announceBonus)
        }
    }

    /** The failure of a `dev` QA login (D-36), returned once for one notice. */
    fun takeQaError() = container.session.takeQaError()

    fun reload() {
        viewModelScope.launch { loader.load(); flushBonus() }
    }

    private val returns = ReturnGate()

    /** Home left for another screen (not a configuration change). */
    fun onLeft() = returns.left()

    /** Home shown again (back from Settings/Points/Ranking): refresh quietly; Ready stays on screen meanwhile. */
    fun onShown() {
        if (returns.shown()) viewModelScope.launch { loader.load(quiet = true); flushBonus() }
    }

    private suspend fun flushBonus() {
        if (state.value !is HomeState.Ready) return
        container.bonus.flush()?.let { announceBonus(it) }
    }

    private suspend fun announceBonus(points: Int) {
        loader.load(quiet = true)
        _bonusArrived.trySend(points)
    }

    /** App back to the foreground: re-reads only the daily card (00:00 BRT). */
    fun refreshDaily() {
        viewModelScope.launch { loader.refreshDaily() }
    }

    /** The card's "Tentar de novo": spinner while reading, further taps ignored. */
    fun retryDaily() {
        viewModelScope.launch { loader.retryDaily() }
    }
}

/** What a tap on the word-of-the-day card does (spec §6.5): login for a guest, the daily game when it can open. */
enum class DailyTap { Login, Play, None }

fun dailyTap(state: HomeState): DailyTap = when {
    state !is HomeState.Ready -> DailyTap.None
    state.isGuest -> DailyTap.Login
    state.daily is DailyCardState.Available || state.daily is DailyCardState.InProgress || state.daily is DailyCardState.Done -> DailyTap.Play
    else -> DailyTap.None
}

/** What "Ver ranking" does: only a known session decides (a failed Home offers nothing). */
enum class RankingTap { Open, Login, None }

fun rankingTap(state: HomeState): RankingTap = when {
    state !is HomeState.Ready -> RankingTap.None
    state.isGuest -> RankingTap.Login
    else -> RankingTap.Open
}

/** True only when Home is shown after the player [left] it for another screen (not first showing, not rotation). */
class ReturnGate {
    private var away = false

    fun left() { away = true }

    fun shown(): Boolean = away.also { away = false }
}
