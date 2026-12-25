package com.kal9941.forca.auth

import com.kal9941.forca.shared.auth.AccountSession
import com.kal9941.forca.shared.auth.GoogleIdTokenSource
import com.kal9941.forca.shared.auth.GoogleOutcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Google sign-in UI shared by Home and Settings (spec §6.2): one request at a time, the D-34
 * confirmation, and [onAccountChanged] after Linked/Switched (the caller reloads or leaves).
 */
class GoogleFlow(
    private val scope: CoroutineScope,
    private val account: AccountSession,
    private val onAccountChanged: suspend () -> Unit,
) {
    private val _ui = MutableStateFlow(GoogleUi())
    val ui: StateFlow<GoogleUi> = _ui.asStateFlow()

    private val _events = Channel<GoogleOutcome>(Channel.BUFFERED)
    val events: ReceiveChannel<GoogleOutcome> = _events

    /** Guest: "Entrar com Google" (link, or D-34 when the account already has a user). */
    fun start(source: GoogleIdTokenSource) = run { account.startGoogle(source) }

    /** Signed in: the account button picks another Google account. */
    fun switchAccount(source: GoogleIdTokenSource) = run { account.switchGoogle(source) }

    /** D-34 dialog confirmed: switch to the existing Google account, discarding this guest. */
    fun confirm(source: GoogleIdTokenSource) {
        _ui.update { it.copy(confirmPoints = null) }
        run { account.confirmSwitch(source) }
    }

    fun dismiss() = _ui.update { it.copy(confirmPoints = null) }

    private fun run(block: suspend () -> GoogleOutcome) {
        if (_ui.value.busy) return
        _ui.update { it.copy(busy = true) }
        scope.launch {
            val outcome = block()
            try {
                // still busy: the screen shows the old account until this ends
                if (outcome == GoogleOutcome.Linked || outcome == GoogleOutcome.Switched) onAccountChanged()
            } finally {
                _ui.update { GoogleUi(confirmPoints = (outcome as? GoogleOutcome.NeedsConfirm)?.guestPoints) }
            }
            _events.trySend(outcome)
        }
    }
}

/** Google sign-in UI state: [busy] while the picker, the server call and the reload after it run; [confirmPoints] opens the D-34 dialog. */
data class GoogleUi(val busy: Boolean = false, val confirmPoints: Int? = null)
