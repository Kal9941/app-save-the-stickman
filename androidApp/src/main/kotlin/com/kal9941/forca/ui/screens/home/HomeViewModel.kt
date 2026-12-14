package com.kal9941.forca.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.shared.auth.GoogleIdTokenSource
import com.kal9941.forca.shared.auth.GoogleOutcome
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.kal9941.forca.shared.home.HomeLoader
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.home.RepositoryAppSources
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Thin: exposes [HomeLoader] state and one-shot events, forwards reloads; logic lives in `shared`. */
class HomeViewModel(private val container: AppContainer) : ViewModel() {
    private val loader = HomeLoader(RepositoryAppSources(container.session, container.config, container.profile))
    val state: StateFlow<HomeState> = loader.state
    val events: ReceiveChannel<LoadEvent> = loader.events

    init { reload() }

    /** The failure of a `dev` QA login (D-36), returned once for one notice. */
    fun takeQaError() = container.session.takeQaError()

    fun reload() {
        viewModelScope.launch { loader.load() }
    }

    private val _google = MutableStateFlow(GoogleUi())
    val google = _google.asStateFlow()

    private val _googleEvents = Channel<GoogleOutcome>(Channel.BUFFERED)
    val googleEvents: ReceiveChannel<GoogleOutcome> = _googleEvents

    /** "Entrar com Google" (spec §6.2); taps while a request is in flight are ignored. */
    fun startGoogle(source: GoogleIdTokenSource) = runGoogle { container.account.startGoogle(source) }

    /** D-34 dialog confirmed: switch to the existing Google account, discarding this guest. */
    fun confirmSwitch(source: GoogleIdTokenSource) {
        _google.update { it.copy(confirmPoints = null) }
        runGoogle { container.account.confirmSwitch(source) }
    }

    fun dismissSwitch() = _google.update { it.copy(confirmPoints = null) }

    private fun runGoogle(block: suspend () -> GoogleOutcome) {
        if (_google.value.busy) return
        _google.update { it.copy(busy = true) }
        viewModelScope.launch {
            val outcome = block()
            _google.update { GoogleUi(confirmPoints = (outcome as? GoogleOutcome.NeedsConfirm)?.guestPoints) }
            if (outcome == GoogleOutcome.Linked || outcome == GoogleOutcome.Switched) {
                container.lastResult = null
                loader.load()
            }
            _googleEvents.trySend(outcome)
        }
    }
}

/** Google sign-in UI state: [busy] while the picker/server call runs; [confirmPoints] opens the D-34 dialog. */
data class GoogleUi(val busy: Boolean = false, val confirmPoints: Int? = null)
