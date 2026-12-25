package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.hasProgress
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/** Spec part 3 (R5-03, D-42): password length, code length and the wait before "Reenviar código". */
const val MIN_PASSWORD = 8
const val CODE_LENGTH = 6
const val RESEND_SECONDS = 60

/** Auth's code when it could not send the email (SMTP failure, Q-006). */
private const val UNSENT_EMAIL = "unexpected_failure"

/** What the email screen tells apart: a field error, a notice, or the generic error. */
enum class EmailError { InvalidEmail, WeakPassword, EmailTaken, WrongCredentials, EmailNotConfirmed, WrongCode, RateLimited, SendFailed, Offline, Generic }

sealed interface EmailOutcome {
    /** A 6-digit code went to [email] (create, resend or password reset). */
    data class CodeSent(val email: String) : EmailOutcome

    /** The guest became an email account (same user, progress kept). */
    data object AccountCreated : EmailOutcome

    /** Signed in as another account (sign-in or password reset). */
    data object SignedIn : EmailOutcome

    /**
     * The code was accepted (account created, or signed in by the recovery code) but the password was not
     * saved (refused or offline): the player goes on and is told to use "Esqueci a senha".
     */
    data class PasswordNotSet(val created: Boolean) : EmailOutcome

    /** D-34: the guest has progress that signing in would discard; ask before going on. */
    data class NeedsConfirm(val guestPoints: Int) : EmailOutcome

    data class Failed(val error: EmailError) : EmailOutcome
}

/** Supabase Auth error codes (kept by [classify] as `AppError.Contract`) → what the screen shows. */
fun emailErrorOf(e: AppError): EmailError = when (e) {
    AppError.Offline -> EmailError.Offline
    is AppError.Contract -> when (e.code) {
        "email_address_invalid", "validation_failed" -> EmailError.InvalidEmail
        "weak_password" -> EmailError.WeakPassword
        "email_exists", "user_already_exists", "identity_already_exists" -> EmailError.EmailTaken
        "invalid_credentials" -> EmailError.WrongCredentials
        "email_not_confirmed" -> EmailError.EmailNotConfirmed
        "otp_expired" -> EmailError.WrongCode
        "over_email_send_rate_limit", "over_request_rate_limit" -> EmailError.RateLimited
        else -> EmailError.Generic
    }
    else -> EmailError.Generic
}

/** Trimmed; one `@`, a `.` in the part after it, no spaces. */
fun validateEmail(email: String): EmailError? {
    val e = email.trim()
    val at = e.indexOf('@')
    val ok = at > 0 && at == e.lastIndexOf('@') && e.none { it.isWhitespace() } &&
        e.substring(at + 1).let { d -> d.contains('.') && !d.startsWith('.') && !d.endsWith('.') }
    return if (ok) null else EmailError.InvalidEmail
}

/** Symbols the Auth rule counts (Supabase "lower_upper_letters_digits_symbols"); letters are ASCII only. */
const val PASSWORD_SYMBOLS = "!@#$%^&*()_+-=[]{};':\"|<>?,./`~"

/** B-010: 8+ with a lowercase, an uppercase, a digit and a symbol, as `dev`/`prod` Auth checks after the code. */
fun validatePassword(password: String): EmailError? {
    val strong = password.length >= MIN_PASSWORD &&
        password.any { it in 'a'..'z' } && password.any { it in 'A'..'Z' } &&
        password.any { it in '0'..'9' } && password.any { it in PASSWORD_SYMBOLS }
    return if (strong) null else EmailError.WeakPassword
}

/** Digits only, at most [CODE_LENGTH] (a pasted "481-236" or "481 236" works). */
fun codeDigits(input: String): String = input.filter { it.isDigit() }.take(CODE_LENGTH)

/**
 * The email + password flows. Creating links the email to the current guest (same id, progress kept);
 * signing in or resetting a password replaces the guest, so a guest with progress is asked first (D-34).
 */
class EmailAccount(
    private val gateway: AuthGateway,
    private val session: GuestSession,
    private val profile: suspend () -> Profile,
) {
    suspend fun create(email: String, password: String): EmailOutcome = attempt("create", sendsEmail = true) {
        val address = email.trim()
        (validateEmail(address) ?: validatePassword(password))?.let { return@attempt EmailOutcome.Failed(it) }
        gateway.requestEmailLink(address)
        EmailOutcome.CodeSent(address)
    }

    /**
     * Confirms the code, then sets the password. Supabase only takes the password after the email is
     * confirmed; if that second call fails the account still exists (ruling 2026-12-17: "Esqueci a senha").
     */
    suspend fun confirmCode(email: String, code: String, password: String): EmailOutcome = attempt("confirm") {
        val digits = codeDigits(code)
        if (digits.length != CODE_LENGTH) return@attempt EmailOutcome.Failed(EmailError.WrongCode)
        gateway.verifyEmailChange(email.trim(), digits)
        if (savePassword(password)) EmailOutcome.AccountCreated else EmailOutcome.PasswordNotSet(created = true)
    }

    suspend fun resendCode(email: String): EmailOutcome = attempt("resend", sendsEmail = true) {
        gateway.resendEmailChange(email.trim())
        EmailOutcome.CodeSent(email.trim())
    }

    suspend fun signIn(email: String, password: String, confirmed: Boolean): EmailOutcome = attempt("sign_in") {
        val address = email.trim()
        validateEmail(address)?.let { return@attempt EmailOutcome.Failed(it) }
        if (!confirmed) guestProgress()?.let { return@attempt it }
        // a half-done switch (screen left mid-call) would leave Home on the old guest, as for sign-out
        withContext(NonCancellable) { session.switchTo { gateway.signInWithEmail(address, password) } }
        EmailOutcome.SignedIn
    }

    suspend fun startReset(email: String, confirmed: Boolean): EmailOutcome = attempt("reset_start", sendsEmail = true) {
        val address = email.trim()
        validateEmail(address)?.let { return@attempt EmailOutcome.Failed(it) }
        if (!confirmed) guestProgress()?.let { return@attempt it }
        gateway.sendPasswordReset(address)
        EmailOutcome.CodeSent(address)
    }

    suspend fun finishReset(email: String, code: String, newPassword: String): EmailOutcome = attempt("reset_finish") {
        val digits = codeDigits(code)
        if (digits.length != CODE_LENGTH) return@attempt EmailOutcome.Failed(EmailError.WrongCode)
        validatePassword(newPassword)?.let { return@attempt EmailOutcome.Failed(it) }
        // the recovery code signs in by itself: a refused password must not leave the screen on a used code
        withContext(NonCancellable) { session.switchTo { gateway.verifyRecovery(email.trim(), digits) } }
        if (savePassword(newPassword)) EmailOutcome.SignedIn else EmailOutcome.PasswordNotSet(created = false)
    }

    /** False when the server refused the password or could not be reached (logged with its code only). */
    private suspend fun savePassword(password: String): Boolean = try {
        gateway.setPassword(password)
        true
    } catch (t: Throwable) {
        ForcaLog.event("email", "password_set_failed", classify(t).message ?: "?") // rethrows cancellation
        false
    }

    /** D-34: points or an open game would be discarded by a sign-in. */
    private suspend fun guestProgress(): EmailOutcome.NeedsConfirm? {
        val guest = profile()
        return if (guest.hasProgress) EmailOutcome.NeedsConfirm(guest.totalPoints) else null
    }

    /**
     * [sendsEmail]: the call makes Auth send a code. Auth answers `unexpected_failure` (HTTP 500,
     * "Error sending … email") when its SMTP fails, so there it becomes [EmailError.SendFailed] (Q-006).
     */
    private inline fun attempt(op: String, sendsEmail: Boolean = false, block: () -> EmailOutcome): EmailOutcome {
        var cause: AppError? = null
        val outcome = try {
            block()
        } catch (t: Throwable) {
            val error = classify(t) // rethrows cancellation
            cause = error
            val unsent = sendsEmail && error == AppError.Contract(UNSENT_EMAIL)
            EmailOutcome.Failed(if (unsent) EmailError.SendFailed else emailErrorOf(error))
        }
        // never the email, password or code; an unmapped server code is logged (e.g. email_address_not_authorized)
        val name = when (outcome) {
            is EmailOutcome.Failed -> "Failed ${outcome.error}" +
                if (outcome.error == EmailError.Generic || outcome.error == EmailError.SendFailed) " (${cause?.message})" else ""
            else -> outcome::class.simpleName ?: "?"
        }
        ForcaLog.event("email", op, name)
        return outcome
    }
}
