package com.kal9941.forca.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kal9941.forca.AppContainer
import com.kal9941.forca.auth.GoogleFlow
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import com.kal9941.forca.shared.auth.AccountInfo
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Settings (R2 artboards 23/24): dark mode, the Google account and sign-out live only here. */
class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    val darkMode: StateFlow<Boolean> = container.theme.darkMode

    private val _account = MutableStateFlow(SettingsAccount())
    val account = _account.asStateFlow()

    /** Linked/Switched here: the caller leaves to a fresh Home (it shows the new account's progress). */
    val google = GoogleFlow(viewModelScope, container.account) {
        container.lastResult = null
        container.syncReminder()
    }

    /** "Apelido" row: the saved name shows at once. */
    val nickname = NicknameFlow(viewModelScope, container.nicknames, onCount = { left -> _account.update { it.copy(changesLeft = left) } }) { name ->
        _account.update { it.copy(nickname = name, nicknameKnown = true) }
    }

    init { load() }

    fun setDarkMode(on: Boolean) = container.theme.setDarkMode(on)

    /** "Avisar da palavra do dia" (R5-02): the saved choice; the row also needs the system permission. */
    val reminderEnabled: StateFlow<Boolean> = container.reminder.enabled

    fun reminderAsked(): Boolean = container.reminder.permissionAsked()

    fun markReminderAsked() = container.reminder.markPermissionAsked()

    fun setReminder(on: Boolean) {
        container.reminder.setEnabled(on)
        syncReminder()
    }

    /** After a permission answer or a return from system settings: schedule or cancel to match. */
    fun syncReminder() {
        viewModelScope.launch { container.syncReminder() }
    }

    private fun load() {
        viewModelScope.launch {
            _account.value = try {
                container.session.ensure()
                if (container.session.isGuest()) SettingsAccount(loading = false)
                else {
                    // the row needs the current name; unreadable (offline) → row hidden, account still shown
                    val nick: Result<Profile> = try {
                        Result.success(container.profile.mine())
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                    SettingsAccount(
                        loading = false,
                        isGuest = false,
                        info = container.account.accountInfo(),
                        nickname = nick.getOrNull()?.nickname,
                        nicknameKnown = nick.isSuccess,
                        changesLeft = nick.getOrNull()?.nicknameChangesLeft ?: 1,
                    )
                }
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
            if (error == null) {
                container.lastResult = null
                container.reminderScheduler.sync(false) // a guest gets no reminder
            }
            _signingOut.value = false
            _signOutResults.trySend(error)
        }
    }

    private val _deleting = MutableStateFlow(false)
    val deleting = _deleting.asStateFlow()

    private val _deleteResults = Channel<DeleteResult>(Channel.BUFFERED)
    val deleteResults: ReceiveChannel<DeleteResult> = _deleteResults

    /** "Apagar conta" / "Apagar meus dados" (R6-03, D-50), after the dialog. */
    fun deleteAccount() {
        if (_deleting.value || _signingOut.value) return
        _deleting.value = true
        val wasGuest = _account.value.isGuest
        viewModelScope.launch {
            val error = container.account.deleteAccount()
            if (error == null) {
                container.lastResult = null
                container.reminderScheduler.sync(false) // a guest gets no reminder
            }
            _deleting.value = false
            _deleteResults.trySend(DeleteResult(wasGuest, error))
        }
    }
}

/** [error] null = deleted (a new guest follows); otherwise nothing changed. [wasGuest] picks the wording. */
data class DeleteResult(val wasGuest: Boolean, val error: AppError?)

/** The account section: [loading] until the session is known; [info] null when it cannot be read. */
data class SettingsAccount(
    val loading: Boolean = true,
    val isGuest: Boolean = true,
    val info: AccountInfo? = null,
    /** The public nickname, null until chosen; [nicknameKnown] false when it could not be read. */
    val nickname: String? = null,
    val nicknameKnown: Boolean = false,
    /** Free nickname changes left (D-44): 0 → the "Apelido" row opens the paid dialog. */
    val changesLeft: Int = 1,
)
