package com.kal9941.forca.ui.screens.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.daily.DailyGameSource
import com.kal9941.forca.shared.game.GameController
import com.kal9941.forca.shared.game.GameEvent
import com.kal9941.forca.shared.game.GameViewState
import com.kal9941.forca.shared.game.HintRequest
import com.kal9941.forca.shared.home.RepositoryAppSources
import com.kal9941.forca.shared.practice.PracticeSource
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Practice needs the pack of the language on screen; it may be gone after a switch (a screen the system restored). */
fun canOpenGame(practice: Boolean, hasPack: Boolean): Boolean = !practice || hasPack

/** Thin: forwards intents to [GameController] (logic in `shared`). Main.immediate keeps a tap's guard synchronous. */
class GameViewModel(container: AppContainer, daily: Boolean = false, practice: Boolean = false) : ViewModel() {
    private val controller = GameController(
        RepositoryAppSources(container.session, container.config, container.profile),
        when {
            // offline practice (R3-01): played on the device, never touches the session or the network
            practice -> PracticeSource(checkNotNull(container.practice()) { "practice opened without a pack" }) // [canOpenGame]
            // the daily game differs only in how it starts (`start_daily`); moves use the same RPCs
            daily -> DailyGameSource(container.games, container.daily)
            else -> container.games
        },
        offline = practice,
    )
    val state: StateFlow<GameViewState> = controller.state
    val events: ReceiveChannel<GameEvent> = controller.events

    init { start() }

    fun start() { viewModelScope.launch { controller.start() } }
    fun guess(key: Char) { viewModelScope.launch { controller.guess(key) } }
    /** A free hint (practice) needs no confirmation: it is taken at once. */
    fun requestHint() { if (controller.requestHint() == HintRequest.Free) confirmHint() }
    fun dismissHint() = controller.dismissHint()
    fun confirmHint() { viewModelScope.launch { controller.confirmHint() } }
}
