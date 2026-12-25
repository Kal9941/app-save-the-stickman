package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Records every email call in order; a failure per call can be injected. */
private class EmailGateway : AuthGateway {
    val calls = mutableListOf<String>()
    val throws = mutableMapOf<String, Throwable>()

    private fun call(name: String) {
        calls += name
        throws[name]?.let { throw it }
    }

    override suspend fun awaitRestored() = true
    override suspend fun signInAnonymously() {}
    override suspend fun signOutLocally() {}
    override suspend fun signOut() {}
    override suspend fun isGuest() = true
    override suspend fun linkGoogle(token: GoogleToken) {}
    override suspend fun signInWithGoogle(token: GoogleToken) {}
    override suspend fun signInWithEmail(email: String, password: String) = call("signIn:$email")
    override suspend fun requestEmailLink(email: String) = call("link:$email")
    override suspend fun verifyEmailChange(email: String, code: String) = call("verify:$code")
    override suspend fun resendEmailChange(email: String) = call("resend")
    override suspend fun setPassword(password: String) = call("password")
    override suspend fun sendPasswordReset(email: String) = call("reset:$email")
    override suspend fun verifyRecovery(email: String, code: String) = call("recover:$code")
}

class EmailAccountTest {
    private val gateway = EmailGateway()
    private fun account(points: Int = 0, openGame: Boolean = false) =
        EmailAccount(gateway, GuestSession(gateway)) { Profile(totalPoints = points, level = 1, wordsSolved = if (points > 0) 1 else 0, hasOpenGame = openGame) }

    @Test
    fun shortPasswordFailsWithoutNetwork() = runTest {
        assertEquals(EmailOutcome.Failed(EmailError.WeakPassword), account().create("a@b.co", "1234567"))
        assertEquals(emptyList(), gateway.calls)
    }

    @Test
    fun invalidEmailFailsWithoutNetwork() = runTest {
        assertEquals(EmailOutcome.Failed(EmailError.InvalidEmail), account().create(" a b@c.co", "Senha#123"))
        assertEquals(EmailOutcome.Failed(EmailError.InvalidEmail), account().create("ab.c", "Senha#123"))
        assertEquals(EmailOutcome.Failed(EmailError.InvalidEmail), account().create("a@bc", "Senha#123"))
        assertEquals(emptyList(), gateway.calls)
    }

    @Test
    fun createSendsTheCodeToTheTrimmedEmail() = runTest {
        assertEquals(EmailOutcome.CodeSent("a@b.co"), account().create(" a@b.co ", "Senha#123"))
        assertEquals(listOf("link:a@b.co"), gateway.calls)
    }

    @Test
    fun takenEmailMapsToEmailTaken() = runTest {
        gateway.throws["link:a@b.co"] = AppError.Contract("email_exists")
        assertEquals(EmailOutcome.Failed(EmailError.EmailTaken), account().create("a@b.co", "Senha#123"))
    }

    // Q-006: Auth answers `unexpected_failure` (HTTP 500) when its SMTP cannot send the code
    @Test
    fun unsentCodeMapsToSendFailed() = runTest {
        val unsent = AppError.Contract("unexpected_failure")
        gateway.throws["link:a@b.co"] = unsent
        gateway.throws["resend"] = unsent
        gateway.throws["reset:a@b.co"] = unsent
        assertEquals(EmailOutcome.Failed(EmailError.SendFailed), account().create("a@b.co", "Senha#123"))
        assertEquals(EmailOutcome.Failed(EmailError.SendFailed), account().resendCode("a@b.co"))
        assertEquals(EmailOutcome.Failed(EmailError.SendFailed), account().startReset("a@b.co", confirmed = true))
    }

    @Test
    fun unexpectedFailureWithoutAnEmailToSendStaysGeneric() = runTest {
        gateway.throws["verify:481236"] = AppError.Contract("unexpected_failure")
        gateway.throws["signIn:a@b.co"] = AppError.Contract("unexpected_failure")
        assertEquals(EmailOutcome.Failed(EmailError.Generic), account().confirmCode("a@b.co", "481236", "Senha#123"))
        assertEquals(EmailOutcome.Failed(EmailError.Generic), account().signIn("a@b.co", "Senha#123", confirmed = true))
    }

    @Test
    fun confirmVerifiesThenSetsThePassword() = runTest {
        assertEquals(EmailOutcome.AccountCreated, account().confirmCode("a@b.co", "481236", "Senha#123"))
        assertEquals(listOf("verify:481236", "password"), gateway.calls)
    }

    // ruling 2026-12-17: the email is confirmed; a missing password is recovered with "Esqueci a senha",
    // and the player is told so (final review)
    @Test
    fun passwordFailureAfterCodeStillCreatesTheAccount() = runTest {
        gateway.throws["password"] = AppError.Offline
        assertEquals(EmailOutcome.PasswordNotSet(created = true), account().confirmCode("a@b.co", "481236", "Senha#123"))
    }

    @Test
    fun wrongCodeMapsToWrongCode() = runTest {
        gateway.throws["verify:481236"] = AppError.Contract("otp_expired")
        assertEquals(EmailOutcome.Failed(EmailError.WrongCode), account().confirmCode("a@b.co", "481236", "Senha#123"))
        assertEquals(listOf("verify:481236"), gateway.calls)
    }

    @Test
    fun incompleteCodeFailsWithoutNetwork() = runTest {
        assertEquals(EmailOutcome.Failed(EmailError.WrongCode), account().confirmCode("a@b.co", "12 3", "Senha#123"))
        assertEquals(emptyList(), gateway.calls)
    }

    @Test
    fun pastedCodeWithDashIsAccepted() = runTest {
        assertEquals(EmailOutcome.AccountCreated, account().confirmCode("a@b.co", "481-236", "Senha#123"))
        assertEquals("verify:481236", gateway.calls.first())
    }

    @Test
    fun signInWithGuestProgressAsksFirst() = runTest {
        assertEquals(EmailOutcome.NeedsConfirm(140), account(points = 140).signIn("a@b.co", "Senha#123", confirmed = false))
        assertEquals(EmailOutcome.NeedsConfirm(0), account(openGame = true).signIn("a@b.co", "Senha#123", confirmed = false))
        assertEquals(emptyList(), gateway.calls)
    }

    @Test
    fun signInConfirmedSwitchesTheSession() = runTest {
        assertEquals(EmailOutcome.SignedIn, account(points = 140).signIn(" a@b.co", "Senha#123", confirmed = true))
        assertEquals(listOf("signIn:a@b.co"), gateway.calls)
    }

    @Test
    fun signInWithoutProgressNeedsNoConfirm() = runTest {
        assertEquals(EmailOutcome.SignedIn, account().signIn("a@b.co", "Senha#123", confirmed = false))
    }

    @Test
    fun wrongPasswordMapsToWrongCredentials() = runTest {
        gateway.throws["signIn:a@b.co"] = AppError.Contract("invalid_credentials")
        assertEquals(EmailOutcome.Failed(EmailError.WrongCredentials), account().signIn("a@b.co", "Senha#123", confirmed = true))
    }

    @Test
    fun resetWithGuestProgressAsksFirst() = runTest {
        assertEquals(EmailOutcome.NeedsConfirm(140), account(points = 140).startReset("a@b.co", confirmed = false))
        assertEquals(emptyList(), gateway.calls)
        assertEquals(EmailOutcome.CodeSent("a@b.co"), account(points = 140).startReset("a@b.co", confirmed = true))
        assertEquals(listOf("reset:a@b.co"), gateway.calls)
    }

    @Test
    fun finishResetVerifiesAndSetsThePassword() = runTest {
        assertEquals(EmailOutcome.SignedIn, account().finishReset("a@b.co", "481236", "Nova#senha1"))
        assertEquals(listOf("recover:481236", "password"), gateway.calls)
    }

    // the recovery code already signed in: a refused password (same as the old one, offline) must not
    // leave the screen on an error with a used code
    @Test
    fun finishResetPasswordFailureStillSignsIn() = runTest {
        gateway.throws["password"] = AppError.Contract("same_password")
        assertEquals(EmailOutcome.PasswordNotSet(created = false), account().finishReset("a@b.co", "481236", "Nova#senha1"))
        assertEquals(listOf("recover:481236", "password"), gateway.calls)
    }

    @Test
    fun finishResetWrongCodeIsAFieldError() = runTest {
        gateway.throws["recover:481236"] = AppError.Contract("otp_expired")
        assertEquals(EmailOutcome.Failed(EmailError.WrongCode), account().finishReset("a@b.co", "481236", "Nova#senha1"))
        assertEquals(listOf("recover:481236"), gateway.calls)
    }

    @Test
    fun finishResetChecksThePasswordFirst() = runTest {
        assertEquals(EmailOutcome.Failed(EmailError.WeakPassword), account().finishReset("a@b.co", "481236", "curta"))
        assertEquals(emptyList(), gateway.calls)
    }

    @Test
    fun resendCodeAsksTheServer() = runTest {
        assertEquals(EmailOutcome.CodeSent("a@b.co"), account().resendCode("a@b.co"))
        assertEquals(listOf("resend"), gateway.calls)
    }

    @Test
    fun rateLimitAndOfflineAreKept() = runTest {
        assertEquals(EmailError.RateLimited, emailErrorOf(AppError.Contract("over_email_send_rate_limit")))
        assertEquals(EmailError.RateLimited, emailErrorOf(AppError.Contract("over_request_rate_limit")))
        assertEquals(EmailError.Offline, emailErrorOf(AppError.Offline))
        gateway.throws["link:a@b.co"] = AppError.Offline
        assertEquals(EmailOutcome.Failed(EmailError.Offline), account().create("a@b.co", "Senha#123"))
    }

    @Test
    fun errorCodesMapToTheirFields() {
        assertEquals(EmailError.EmailTaken, emailErrorOf(AppError.Contract("user_already_exists")))
        assertEquals(EmailError.EmailTaken, emailErrorOf(AppError.Contract("identity_already_exists")))
        assertEquals(EmailError.InvalidEmail, emailErrorOf(AppError.Contract("email_address_invalid")))
        assertEquals(EmailError.WeakPassword, emailErrorOf(AppError.Contract("weak_password")))
        assertEquals(EmailError.EmailNotConfirmed, emailErrorOf(AppError.Contract("email_not_confirmed")))
        assertEquals(EmailError.Generic, emailErrorOf(AppError.Unknown("x")))
        assertEquals(EmailError.Generic, emailErrorOf(AppError.Unauthorized))
    }

    @Test
    fun codeDigitsKeepsSixDigits() {
        assertEquals("123456", codeDigits("12-34 567"))
        assertEquals("", codeDigits("ab"))
    }
}

/** B-010: the `dev`/`prod` Auth rule is 8+ with lower, upper, digit and symbol; checked before the code is sent. */
class StrongPasswordTest {
    @Test
    fun acceptsAllFourClasses() {
        assertNull(validatePassword("Senha#123"))
        assertNull(validatePassword("aB3!aaaa"))
    }

    @Test
    fun rejectsEachMissingClass() {
        for (weak in listOf("senha#123", "SENHA#123", "Senha#abc", "Senha1234", "Se#1")) {
            assertEquals(EmailError.WeakPassword, validatePassword(weak), weak)
        }
    }

    // the server counts only its own symbol list and ASCII letters: a space or "ç" is not a symbol there
    @Test
    fun onlyTheServersSymbolsCount() {
        assertEquals(EmailError.WeakPassword, validatePassword("Senha 123"))
        assertEquals(EmailError.WeakPassword, validatePassword("Senhaç123"))
    }

    @Test
    fun createRefusesAWeakPasswordWithoutCallingTheServer() = runTest {
        val gateway = EmailGateway()
        val outcome = EmailAccount(gateway, GuestSession(gateway)) { Profile(totalPoints = 0, level = 1, hasOpenGame = false) }.create("a@b.co", "senhafraca1")
        assertEquals(EmailOutcome.Failed(EmailError.WeakPassword), outcome)
        assertEquals(emptyList(), gateway.calls)
    }
}
