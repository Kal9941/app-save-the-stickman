package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.classify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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

    suspend fun ensure(): SessionState = mutex.withLock {
        if (_state.value == SessionState.Ready) return@withLock SessionState.Ready
        _state.value = SessionState.Loading
        val result = try {
            val restored = try {
                gateway.awaitRestored()
            } catch (t: Throwable) {
                val error = classify(t) // rethrows cancellation
                if (error == AppError.Offline) throw error
                false // stored session unusable: start over as a new guest
            }
            if (!restored) gateway.signInAnonymously()
            SessionState.Ready
        } catch (t: Throwable) {
            SessionState.Failed(classify(t))
        }
        _state.value = result
        result
    }

    /** The server rejected the session (401 or no profile): forget it so the next [ensure] signs in again. */
    suspend fun invalidate() = mutex.withLock {
        gateway.signOutLocally()
        _state.value = SessionState.Loading
    }
}
