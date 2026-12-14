package com.kal9941.forca.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.auth.GoogleFlow
import com.kal9941.forca.shared.auth.AccountInfo
import com.kal9941.forca.shared.core.AppError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Settings (R2 artboards 23/24): dark mode, the Google account and sign-out live only here. */
class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    val darkMode: StateFlow<Boolean> = container.theme.darkMode

    private val _account = MutableStateFlow(SettingsAccount())
    val account = _account.asStateFlow()

    /** Linked/Switched here: the caller leaves to a fresh Home (it shows the new account's progress). */
    val google = GoogleFlow(viewModelScope, container.account) { container.lastResult = null }

    init { load() }

    fun setDarkMode(on: Boolean) = container.theme.setDarkMode(on)

    private fun load() {
        viewModelScope.launch {
            _account.value = try {
                container.session.ensure()
                if (container.session.isGuest()) SettingsAccount(loading = false)
                else SettingsAccount(loading = false, isGuest = false, info = container.account.accountInfo())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SettingsAccount(loading = false) // no session yet: offer sign-in as for a guest
            }
        }
    }

    private val _signingOut = MutableStateFlow(false)
    val signingOut = _signingOut.asStateFlow()

    /** null = signed out (a new guest follows); an error = nothing changed (e.g. offline). */
    private val _signOutResults = Channel<AppError?>(Channel.BUFFERED)
    val signOutResults: ReceiveChannel<AppError?> = _signOutResults

    fun signOut() {
        if (_signingOut.value) return
        _signingOut.value = true
        viewModelScope.launch {
            val error = container.account.signOut()
            if (error == null) container.lastResult = null
            _signingOut.value = false
            _signOutResults.trySend(error)
        }
    }
}

/** The account section: [loading] until the session is known; [info] null when it cannot be read. */
data class SettingsAccount(val loading: Boolean = true, val isGuest: Boolean = true, val info: AccountInfo? = null)
