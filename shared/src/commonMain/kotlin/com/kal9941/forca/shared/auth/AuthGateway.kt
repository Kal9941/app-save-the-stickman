package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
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

    /** Id of the current user (guest or account), only to tell players apart on this device; null without a session. */
    suspend fun userId(): String? = null

    /** Id in the session saved on the device, read without the network; null when there is none. */
    suspend fun storedUserId(): String? = null

    /** [userId], also when the token expired and could not be renewed without connection. */
    suspend fun playerId(): String? = userId() ?: storedUserId()

    /** Drops the local session without calling the server (it was rejected or has no profile). */
    suspend fun signOutLocally()

    /**
     * Signs out on the server. Offline → throws [AppError.Offline] and keeps the session (the player stays
     * signed in); any other failure still drops the local session.
     */
    suspend fun signOut()

    /** True when there is no session or the current user is anonymous (a guest). */
    suspend fun isGuest(): Boolean

    /** Whether the session saved on the device is anonymous, read without the network; null when there is none. */
    suspend fun storedIsAnonymous(): Boolean? = null

    /** Turns the anonymous user into the Google user (same id). Throws `AppError.Contract(IDENTITY_IN_USE)` when that Google identity has its own user. */
    suspend fun linkGoogle(token: GoogleToken)

    /** Signs in as the Google user, replacing the current session (D-34 switch). */
    suspend fun signInWithGoogle(token: GoogleToken)

    /** Email/password sign-in, used only by the `dev` QA login (D-36). */
    suspend fun signInWithEmail(email: String, password: String)

    /** Name and email of a signed-in (non-guest) user; null for a guest. */
    suspend fun accountInfo(): AccountInfo? = null

    // Email + password accounts (R5-03, D-42). Defaults keep test fakes that do not need them compiling.

    /** Attaches [email] to the current (anonymous) user; Supabase mails a 6-digit code ("Change email address"). */
    suspend fun requestEmailLink(email: String): Unit = throw AppError.Unknown("unsupported")

    /** Confirms the [code] mailed by [requestEmailLink]; the user becomes permanent (same id). */
    suspend fun verifyEmailChange(email: String, code: String): Unit = throw AppError.Unknown("unsupported")

    suspend fun resendEmailChange(email: String): Unit = throw AppError.Unknown("unsupported")

    /** Sets the signed-in user's password (only after the email is confirmed). */
    suspend fun setPassword(password: String): Unit = throw AppError.Unknown("unsupported")

    /** Mails a 6-digit recovery code ("Reset password"). */
    suspend fun sendPasswordReset(email: String): Unit = throw AppError.Unknown("unsupported")

    /** Signs in with the recovery [code], replacing the current session. */
    suspend fun verifyRecovery(email: String, code: String): Unit = throw AppError.Unknown("unsupported")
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

    override suspend fun signOut() {
        try {
            timed("auth", "signOut") { client.auth.signOut() }
        } catch (t: Throwable) {
            if (classify(t) == AppError.Offline) throw AppError.Offline // rethrows cancellation too
            client.auth.clearSession()
        }
    }

    override suspend fun isGuest(): Boolean = client.auth.currentUserOrNull()?.isAnonymous ?: true

    override suspend fun userId(): String? = client.auth.currentUserOrNull()?.id

    override suspend fun storedUserId(): String? = client.auth.sessionManager.loadSessionOrNull()?.user?.id

    override suspend fun storedIsAnonymous(): Boolean? =
        client.auth.sessionManager.loadSessionOrNull()?.user?.let { it.isAnonymous ?: false }

    override suspend fun accountInfo(): AccountInfo? {
        val user = client.auth.currentUserOrNull()?.takeUnless { it.isAnonymous ?: true } ?: return null
        return accountInfoOf(user.userMetadata, user.email, user.identities?.map { it.provider }.orEmpty())
    }

    override suspend fun requestEmailLink(email: String) {
        timed("auth", "requestEmailLink") { client.auth.updateUser { this.email = email } }
    }

    override suspend fun verifyEmailChange(email: String, code: String) {
        timed("auth", "verifyEmailChange") { client.auth.verifyEmailOtp(type = OtpType.Email.EMAIL_CHANGE, email = email, token = code) }
    }

    override suspend fun resendEmailChange(email: String) = timed("auth", "resendEmailChange") {
        client.auth.resendEmail(OtpType.Email.EMAIL_CHANGE, email)
    }

    override suspend fun setPassword(password: String) {
        timed("auth", "setPassword") { client.auth.updateUser { this.password = password } }
    }

    override suspend fun sendPasswordReset(email: String) = timed("auth", "sendPasswordReset") {
        client.auth.resetPasswordForEmail(email)
    }

    override suspend fun verifyRecovery(email: String, code: String) {
        timed("auth", "verifyRecovery") { client.auth.verifyEmailOtp(type = OtpType.Email.RECOVERY, email = email, token = code) }
    }

    override suspend fun linkGoogle(token: GoogleToken) = timed("auth", "linkGoogle") {
        client.auth.linkIdentityWithIdToken(Google, token.idToken) { nonce = token.rawNonce }
    }

    override suspend fun signInWithGoogle(token: GoogleToken) = timed("auth", "signInGoogle") {
        client.auth.signInWith(IDToken) {
            idToken = token.idToken
            provider = Google
            nonce = token.rawNonce
        }
    }

    override suspend fun signInWithEmail(email: String, password: String) = timed("auth", "qaLogin") {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }
}
