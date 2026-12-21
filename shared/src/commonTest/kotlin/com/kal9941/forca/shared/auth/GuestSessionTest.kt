package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeGateway(
    private val restored: Boolean = false,
    private val restoreThrows: AppError? = null,
    private val signInThrows: AppError? = null,
    private val delayMs: Long = 0,
    private val emailThrows: AppError? = null,
    var signOutThrows: AppError? = null,
    private val guest: Boolean = true,
    private val storedAnonymous: Boolean? = null,
) : AuthGateway {
    var emailSignIns = 0
        private set
    var signIns = 0
        private set
    var signOuts = 0
        private set

    override suspend fun signOutLocally() { signOuts++ }

    override suspend fun signOut() { signOutThrows?.let { throw it }; signOuts++ }

    override suspend fun isGuest() = guest
    override suspend fun storedIsAnonymous() = storedAnonymous
    override suspend fun linkGoogle(token: GoogleToken) {}
    override suspend fun signInWithGoogle(token: GoogleToken) {}

    override suspend fun signInWithEmail(email: String, password: String) {
        emailSignIns++
        emailThrows?.let { throw it }
    }

    override suspend fun awaitRestored(): Boolean {
        restoreThrows?.let { throw it }
        return restored
    }

    override suspend fun signInAnonymously() {
        delay(delayMs)
        signIns++
        signInThrows?.let { throw it }
    }
}

class GuestSessionTest {
    @Test
    fun storedAccountNeverSignsInAnonymously() = runTest {
        val g = FakeGateway(restored = false)
        assertEquals(StoredAccount.Guest, GuestSession(g).storedAccount())
        assertEquals(0, g.signIns)
    }

    @Test
    fun storedAccountForRestoredNonAnonymous() = runTest {
        assertEquals(StoredAccount.Account, GuestSession(FakeGateway(restored = true, guest = false)).storedAccount())
    }

    @Test
    fun storedAccountGuestForRestoredAnonymous() = runTest {
        assertEquals(StoredAccount.Guest, GuestSession(FakeGateway(restored = true)).storedAccount())
    }

    // offline with an expired token there is no current user yet (isGuest() says true): the saved session decides
    @Test
    fun offlineExpiredAccountIsStillAnAccount() = runTest {
        val g = FakeGateway(restoreThrows = AppError.Offline, guest = true, storedAnonymous = false)
        assertEquals(StoredAccount.Account, GuestSession(g).storedAccount())
        assertEquals(0, g.signIns)
    }

    @Test
    fun offlineSavedGuestIsAGuest() = runTest {
        assertEquals(StoredAccount.Guest, GuestSession(FakeGateway(restoreThrows = AppError.Offline, storedAnonymous = true)).storedAccount())
    }

    @Test
    fun offlineWithoutSavedUserIsUnknown() = runTest {
        assertEquals(StoredAccount.Unknown, GuestSession(FakeGateway(restoreThrows = AppError.Offline)).storedAccount())
    }

    @Test
    fun otherRestoreErrorIsUnknownNotGuest() = runTest {
        assertEquals(StoredAccount.Unknown, GuestSession(FakeGateway(restoreThrows = AppError.Unknown("503"), guest = false)).storedAccount())
    }

    @Test
    fun restoredSessionDoesNotSignIn() = runTest {
        val g = FakeGateway(restored = true)
        assertEquals(SessionState.Ready, GuestSession(g).ensure())
        assertEquals(0, g.signIns)
    }

    @Test
    fun noSessionSignsInAnonymously() = runTest {
        val g = FakeGateway(restored = false)
        assertEquals(SessionState.Ready, GuestSession(g).ensure())
        assertEquals(1, g.signIns)
    }

    @Test
    fun invalidStoredSessionSignsInAgain() = runTest {
        val g = FakeGateway(restoreThrows = AppError.Unauthorized)
        assertEquals(SessionState.Ready, GuestSession(g).ensure())
        assertEquals(1, g.signIns)
    }

    @Test
    fun ensureOfflineGivesOfflineState() = runTest {
        val g = FakeGateway(restored = false, signInThrows = AppError.Offline)
        assertEquals(SessionState.Failed(AppError.Offline), GuestSession(g).ensure())
    }

    @Test
    fun concurrentEnsureSignsInOnce() = runTest {
        val g = FakeGateway(restored = false, delayMs = 50)
        val s = GuestSession(g)
        awaitAll(async { s.ensure() }, async { s.ensure() })
        assertEquals(1, g.signIns)
    }

    @Test
    fun readyAfterFailureRetries() = runTest {
        val g = FakeGateway(restored = false, signInThrows = AppError.Offline)
        val s = GuestSession(g)
        s.ensure()
        s.ensure()
        assertEquals(2, g.signIns)
    }

    @Test
    fun stateFlowFollowsEnsure() = runTest {
        val s = GuestSession(FakeGateway(restored = true))
        assertEquals(SessionState.Loading, s.state.value)
        s.ensure()
        assertEquals(SessionState.Ready, s.state.value)
    }

    @Test // review item 2: invalidate drops the local session so the next ensure signs in again
    fun invalidateForcesNewSignIn() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.ensure()
        s.invalidate(s.generation)
        assertEquals(SessionState.Loading, s.state.value)
        assertEquals(1, g.signOuts)
        s.ensure() // gateway still reports a restored session in the fake; a real one is gone after sign-out
    }

    @Test // Q-007: a 401 of the guest arrives after the QA login replaced it
    fun lateRejectionKeepsTheQaLogin() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.ensure()
        val old = s.generation
        s.request(QaCommand.Login("a@b.c", "x"))
        s.ensure()
        val signOuts = g.signOuts
        s.invalidate(old)
        assertEquals(SessionState.Ready, s.state.value)
        assertEquals(signOuts, g.signOuts)
    }

    @Test // Q-007: the same race on a Google switch
    fun lateRejectionKeepsTheSwitchedAccount() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.ensure()
        val old = s.generation
        s.switchTo {}
        s.invalidate(old)
        assertEquals(SessionState.Ready, s.state.value)
        assertEquals(0, g.signOuts)
    }

    @Test // Q-007: two rejected requests of one session: the second must not drop the new guest
    fun secondRejectionKeepsTheNewGuest() = runTest {
        val g = FakeGateway(restored = false)
        val s = GuestSession(g)
        s.ensure()
        val old = s.generation
        s.invalidate(old)
        s.ensure()
        s.invalidate(old)
        assertEquals(SessionState.Ready, s.state.value)
        assertEquals(1, g.signOuts)
        assertEquals(2, g.signIns)
    }

    @Test // Q-007: a 401 of the old account arrives after a sign-out
    fun lateRejectionKeepsTheGuestAfterSignOut() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.ensure()
        val old = s.generation
        s.signOutToGuest {}
        s.ensure()
        s.invalidate(old)
        assertEquals(SessionState.Ready, s.state.value)
        assertEquals(0, g.signOuts)
    }

    @Test // review item 3: stored session that cannot refresh offline never becomes a new guest
    fun storedSessionUnreachableStaysOffline() = runTest {
        val g = FakeGateway(restoreThrows = AppError.Offline)
        assertEquals(SessionState.Failed(AppError.Offline), GuestSession(g).ensure())
        assertEquals(0, g.signIns)
    }

    @Test // D-36: QA login replaces whatever session is stored
    fun qaLoginReplacesStoredSession() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.request(QaCommand.Login("qa@x.y", "pw"))
        assertEquals(SessionState.Ready, s.ensure())
        assertEquals(1, g.signOuts)
        assertEquals(1, g.emailSignIns)
        assertEquals(0, g.signIns)
    }

    @Test
    fun qaGuestCreatesFreshGuest() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.request(QaCommand.Guest)
        assertEquals(SessionState.Ready, s.ensure())
        assertEquals(1, g.signOuts)
        assertEquals(1, g.signIns)
    }

    @Test // Review Focus 1: the suite relaunches a running app with new extras
    fun qaCommandAppliesWhenAlreadyReady() = runTest {
        val g = FakeGateway(restored = true)
        val s = GuestSession(g)
        s.ensure()
        s.request(QaCommand.Login("qa@x.y", "pw"))
        s.ensure()
        assertEquals(1, g.emailSignIns)
    }

    @Test
    fun qaLoginFailureFallsBackToGuest() = runTest {
        val g = FakeGateway(restored = true, emailThrows = AppError.Unknown("boom"))
        val s = GuestSession(g)
        s.request(QaCommand.Login("qa@x.y", "pw"))
        assertEquals(SessionState.Ready, s.ensure())
        assertEquals(1, g.signIns)
        assertEquals(AppError.Unknown("boom"), s.takeQaError())
        assertEquals(null, s.takeQaError())
    }

    @Test // final review I1: a QA command that fails before signing in is kept for the retry
    fun qaCommandSurvivesOfflineFailure() = runTest {
        val g = FakeGateway(restored = true).apply { signOutThrows = AppError.Offline }
        val s = GuestSession(g)
        s.request(QaCommand.Login("qa@x.y", "pw"))
        assertEquals(SessionState.Failed(AppError.Offline), s.ensure())
        g.signOutThrows = null
        assertEquals(SessionState.Ready, s.ensure())
        assertEquals(1, g.emailSignIns)
    }
}
