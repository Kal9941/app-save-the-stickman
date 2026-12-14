package com.kal9941.forca.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.daily.DailyGameSource
import com.kal9941.forca.shared.game.GameController
import com.kal9941.forca.shared.game.GameEvent
import com.kal9941.forca.shared.game.GameViewState
import com.kal9941.forca.shared.home.RepositoryAppSources
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Thin: forwards intents to [GameController] (logic in `shared`). Main.immediate keeps a tap's guard synchronous. */
class GameViewModel(container: AppContainer, daily: Boolean = false) : ViewModel() {
    private val controller = GameController(
        RepositoryAppSources(container.session, container.config, container.profile),
        // the daily game differs only in how it starts (`start_daily`); moves use the same RPCs
        if (daily) DailyGameSource(container.games, container.daily) else container.games,
    )
    val state: StateFlow<GameViewState> = controller.state
    val events: ReceiveChannel<GameEvent> = controller.events

    init { start() }

    fun start() { viewModelScope.launch { controller.start() } }
    fun guess(key: Char) { viewModelScope.launch { controller.guess(key) } }
    fun requestHint() = controller.requestHint()
    fun dismissHint() = controller.dismissHint()
    fun confirmHint() { viewModelScope.launch { controller.confirmHint() } }
}
