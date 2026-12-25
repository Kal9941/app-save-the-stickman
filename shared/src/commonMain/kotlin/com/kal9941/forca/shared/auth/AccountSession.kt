package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.hasProgress
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/** What happened after "Entrar com Google" (spec §6.2). */
sealed interface GoogleOutcome {
    /** The guest became the Google user: same id, progress kept. */
    data object Linked : GoogleOutcome

    /** Signed in as the Google account that already existed; the guest was left behind. */
    data object Switched : GoogleOutcome

    data object Cancelled : GoogleOutcome
    data object NoAccount : GoogleOutcome

    /** D-34: the account is in use and the guest has progress; ask before discarding [guestPoints]. */
    data class NeedsConfirm(val guestPoints: Int) : GoogleOutcome

    data class Failed(val error: AppError) : GoogleOutcome
}

/** Google link, account switch (D-34), sign-out and account deletion (R6-03) over [AuthGateway]; [GuestSession] keeps a session alive. */
class AccountSession(
    private val gateway: AuthGateway,
    private val session: GuestSession,
    /** Deletes the signed-in user and everything of theirs on the server (`delete_my_account`). */
    private val delete: suspend () -> Unit = { throw AppError.Unknown("unsupported") },
    private val profile: suspend () -> Profile,
) {
    suspend fun startGoogle(source: GoogleIdTokenSource): GoogleOutcome = attempt("google") {
        val token = source.request() ?: return@attempt GoogleOutcome.Cancelled
        try {
            gateway.linkGoogle(token)
            GoogleOutcome.Linked
        } catch (e: AppError.Contract) {
            if (e.code != IDENTITY_IN_USE) throw e
            val guest = profile()
            if (guest.hasProgress) GoogleOutcome.NeedsConfirm(guest.totalPoints)
            else switchReusing(token, source)
        }
    }

    /** The player confirmed the D-34 warning. Always asks for a new token: the first may have expired. */
    suspend fun confirmSwitch(source: GoogleIdTokenSource): GoogleOutcome = attempt("confirm_switch") { switchWithFreshToken(source) }

    /**
     * Signed in already: the account button in Settings picks another Google account and signs in
     * as it (no linking; the current account keeps its progress on the server).
     */
    suspend fun switchGoogle(source: GoogleIdTokenSource): GoogleOutcome = attempt("switch_account") { switchWithFreshToken(source) }

    /** The signed-in account for Settings; null for a guest or when it cannot be read. */
    suspend fun accountInfo(): AccountInfo? = gateway.accountInfo()

    /** Signs out and starts a brand-new guest. Returns the error only when the sign-out did not happen (e.g. offline). */
    suspend fun signOut(): AppError? = withContext(NonCancellable) {
        // Runs to the end even if the screen that asked goes away: a half sign-out would leave
        // the old Home showing the account while the session is already gone.
        try {
            session.signOutToGuest { gateway.signOut() }
        } catch (t: Throwable) {
            return@withContext classify(t).also { ForcaLog.event("account", "sign_out", "kept: ${it.message}") }
        }
        ForcaLog.event("account", "sign_out", "done")
        session.ensure() // a failure here is Home's to show (offline/retry); the sign-out itself is done
        null
    }

    /**
     * D-50: deletes the account (or the guest) for good, then starts a brand-new guest. Returns the error only
     * when nothing was deleted. Runs to the end even if the screen that asked goes away.
     */
    suspend fun deleteAccount(): AppError? = withContext(NonCancellable) {
        try {
            (session.ensure() as? SessionState.Failed)?.let { throw it.error }
            session.signOutToGuest {
                delete()
                gateway.signOutLocally() // the server session went away with the user
            }
        } catch (t: Throwable) {
            return@withContext classify(t).also { ForcaLog.event("account", "delete", "kept: ${it.message}") }
        }
        ForcaLog.event("account", "delete", "done")
        session.ensure() // a failure here is Home's to show (offline/retry); the account is already gone
        null
    }

    /**
     * Nothing to confirm: sign in with the token the link attempt just used (seconds old), so the
     * player picks the account once. If the server rejects it (not offline), fall back to a fresh one.
     */
    private suspend fun switchReusing(token: GoogleToken, source: GoogleIdTokenSource): GoogleOutcome {
        try {
            session.switchTo { gateway.signInWithGoogle(token) }
        } catch (e: AppError.Contract) {
            ForcaLog.event("account", "token_reuse_rejected", e.code)
            return switchWithFreshToken(source)
        }
        return GoogleOutcome.Switched
    }

    private suspend fun switchWithFreshToken(source: GoogleIdTokenSource): GoogleOutcome {
        val token = source.request() ?: return GoogleOutcome.Cancelled
        session.switchTo { gateway.signInWithGoogle(token) }
        return GoogleOutcome.Switched
    }

    private inline fun attempt(op: String, block: () -> GoogleOutcome): GoogleOutcome {
        val outcome = try {
            block()
        } catch (e: NoGoogleAccount) {
            GoogleOutcome.NoAccount
        } catch (t: Throwable) {
            GoogleOutcome.Failed(classify(t)) // rethrows cancellation
        }
        ForcaLog.event("account", op, outcomeName(outcome))
        return outcome
    }

    private fun outcomeName(o: GoogleOutcome) = when (o) {
        is GoogleOutcome.NeedsConfirm -> "NeedsConfirm" // the guest's points stay out of the log
        is GoogleOutcome.Failed -> "Failed ${o.error.message}"
        else -> o::class.simpleName ?: "?"
    }
}
