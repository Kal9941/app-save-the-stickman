package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile

sealed interface SessionState {
    data object Loading : SessionState
    data object Ready : SessionState
    data class Failed(val error: AppError) : SessionState
}

/**
 * Guarantees a Supabase session before any screen loads data (D-19): restores the stored one or
 * signs in anonymously. An invalid stored session (refresh rejected) also falls back to a new
 * anonymous sign-in. Concurrent callers share one attempt.
 */
class GuestSession(private val gateway: AuthGateway) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    @Volatile private var pending: QaCommand? = null
    @Volatile private var qaError: AppError? = null
    @Volatile private var freshGuest = false

    /**
     * Number of the current session; grows each time another one takes its place, always after the change, so a
     * request never carries a newer number than the session it was sent with.
     */
    @Volatile var generation = 0
        private set

    /** After a sign-out: the next [ensure] creates a new anonymous guest without trying to restore. */
    fun resetToGuest() {
        freshGuest = true
    }

    /**
     * Runs a sign-in that replaces the session (Google switch, D-34) under the session lock, so a guest
     * sign-in still in flight cannot overwrite it afterwards.
     */
    suspend fun switchTo(signIn: suspend () -> Unit) = mutex.withLock {
        signIn()
        generation++
        freshGuest = false
        _state.value = SessionState.Ready
    }

    /** Runs [signOut] under the session lock; on success the next [ensure] creates a brand-new guest. */
    suspend fun signOutToGuest(signOut: suspend () -> Unit) = mutex.withLock {
        signOut()
        generation++
        freshGuest = true
        _state.value = SessionState.Loading
    }

    suspend fun isGuest(): Boolean = gateway.isGuest()

    /**
     * What the saved session is, for background work (the 9:00 reminder). Never signs in. No stored session,
     * or one the server rejected, is a [StoredAccount.Guest]. Offline with an expired token there is no
     * current user yet, so the session saved on the device decides; anything else is [StoredAccount.Unknown].
     */
    suspend fun storedAccount(): StoredAccount = mutex.withLock {
        val restored = try {
            gateway.awaitRestored()
        } catch (t: Throwable) {
            if (classify(t) != AppError.Offline) return@withLock StoredAccount.Unknown // rethrows cancellation
            return@withLock when (gateway.storedIsAnonymous()) {
                true -> StoredAccount.Guest
                false -> StoredAccount.Account
                null -> StoredAccount.Unknown
            }
        }
        if (restored && !gateway.isGuest()) StoredAccount.Account else StoredAccount.Guest
    }

    /**
     * Queues a QA command (D-36) applied by the next [ensure], even when a session is already ready.
     * Never blocks: the Activity calls it on the main thread while an [ensure] may be on the network.
     */
    fun request(command: QaCommand) {
        pending = command
    }

    /** The failure of the last QA login, returned once (the UI shows one notice), then cleared. */
    fun takeQaError(): AppError? = qaError.also { qaError = null }

    suspend fun ensure(): SessionState = mutex.withLock {
        if (_state.value == SessionState.Ready && pending == null && !freshGuest) return@withLock SessionState.Ready
        _state.value = SessionState.Loading
        val command = pending.also { pending = null }
        val result = try {
            if (command != null) {
                applyQa(command)
                generation++
                _state.value = SessionState.Ready
                return@withLock SessionState.Ready
            }
            if (freshGuest) {
                gateway.signInAnonymously()
                generation++
                ForcaLog.event("session", "new_guest", "after sign-out")
                freshGuest = false
                _state.value = SessionState.Ready
                return@withLock SessionState.Ready
            }
            val restored = try {
                gateway.awaitRestored()
            } catch (t: Throwable) {
                val error = classify(t) // rethrows cancellation
                if (error == AppError.Offline) throw error
                ForcaLog.event("session", "stored_unusable", error.message)
                false // stored session unusable: start over as a new guest
            }
            if (restored) {
                ForcaLog.event("session", "restored")
            } else {
                gateway.signInAnonymously()
                generation++
                ForcaLog.event("session", "new_guest")
            }
            SessionState.Ready
        } catch (t: Throwable) {
            if (command != null && pending == null) pending = command // keep the QA command for the retry
            val error = classify(t)
            ForcaLog.event("session", "failed", error.message)
            SessionState.Failed(error)
        }
        _state.value = result
        result
    }

    private suspend fun applyQa(command: QaCommand) {
        gateway.signOut()
        when (command) {
            QaCommand.Guest -> {
                gateway.signInAnonymously()
                ForcaLog.event("session", "qa_guest")
            }
            is QaCommand.Login -> try {
                gateway.signInWithEmail(command.email, command.password)
                ForcaLog.event("session", "qa_login")
            } catch (t: Throwable) {
                qaError = classify(t) // rethrows cancellation; `timed` already logged `auth qaLogin -> <error>`
                gateway.signInAnonymously() // fall back to the normal guest flow
                ForcaLog.event("session", "qa_login_failed", "continues as a new guest")
            }
        }
    }

    /**
     * The server rejected session number [of] (401 or no profile): forget it so the next [ensure] signs in
     * again. A late rejection of a session already replaced is ignored (`Q-007`).
     */
    suspend fun invalidate(of: Int) = mutex.withLock {
        if (of != generation) {
            ForcaLog.event("session", "stale_rejection", "ignored")
            return@withLock
        }
        ForcaLog.event("session", "invalidated")
        gateway.signOutLocally()
        generation++
        _state.value = SessionState.Loading
    }
}

/** The saved session as background work sees it: only a certain [Guest] cancels the reminder. */
enum class StoredAccount { Account, Guest, Unknown }
