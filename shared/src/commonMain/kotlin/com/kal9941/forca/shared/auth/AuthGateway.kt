package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

/** The Auth operations the guest flow needs; a seam so [GuestSession] is testable without a server. */
interface AuthGateway {
    /**
     * Waits for the stored session to load; true when a usable session exists.
     * Throws [AppError.Offline] when a stored session exists but cannot be refreshed for lack of
     * network — the caller must not replace it with a new guest (that would orphan its progress).
     */
    suspend fun awaitRestored(): Boolean

    /** Creates an anonymous user (D-19); the db trigger creates its `profiles` row. */
    suspend fun signInAnonymously()

    /** Drops the local session without calling the server (it was rejected or has no profile). */
    suspend fun signOutLocally()
}

class SupabaseAuthGateway(private val client: SupabaseClient) : AuthGateway {
    override suspend fun awaitRestored(): Boolean {
        client.auth.awaitInitialization()
        return when (client.auth.sessionStatus.value) {
            is SessionStatus.Authenticated -> true
            // Expired token whose background refresh failed (often offline at launch): retry now, and
            // surface Offline instead of reporting "no session".
            is SessionStatus.RefreshFailure -> {
                val stored = client.auth.sessionManager.loadSessionOrNull() ?: return false
                try {
                    val fresh = timed("auth", "refreshSession") { client.auth.refreshSession(stored.refreshToken) }
                    client.auth.importSession(fresh)
                    true
                } catch (t: Throwable) {
                    val error = classify(t) // rethrows cancellation
                    if (error == AppError.Offline) throw error
                    false // refresh token rejected: start over as a new guest
                }
            }
            else -> false
        }
    }

    override suspend fun signInAnonymously() = timed("auth", "signInAnonymously") {
        client.auth.signInAnonymously()
    }

    override suspend fun signOutLocally() {
        client.auth.clearSession()
    }
}
