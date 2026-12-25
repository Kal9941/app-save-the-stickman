package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class AccountGateway(
    var linkThrows: Throwable? = null,
    var googleThrows: Throwable? = null,
    var signOutThrows: Throwable? = null,
) : AuthGateway {
    var links = 0
    var googleSignIns = 0
    var signOuts = 0
    var signIns = 0
    var lastGoogleToken: GoogleToken? = null
    val events = mutableListOf<String>()
    var anonDelayMs = 0L

    override suspend fun awaitRestored() = true
    override suspend fun signInAnonymously() { delay(anonDelayMs); signIns++; events += "anon" }
    var localSignOuts = 0
    override suspend fun signOutLocally() { localSignOuts++; events += "drop" }
    var signOutDelayMs = 0L
    override suspend fun signOut() { delay(signOutDelayMs); signOutThrows?.let { throw it }; signOuts++ }
    override suspend fun signInWithEmail(email: String, password: String) {}
    override suspend fun isGuest() = true
    override suspend fun linkGoogle(token: GoogleToken) { links++; linkThrows?.let { throw it } }
    override suspend fun signInWithGoogle(token: GoogleToken) {
        googleSignIns++
        lastGoogleToken = token
        events += "google"
        googleThrows?.let { throw it }
    }
}

/** Forwards to [inner]; override one call to inject a failure. */
private open class AuthGatewayDelegate(val inner: AccountGateway) : AuthGateway by inner

/** Hands out tokens in order; `null` = the user cancelled the picker; a Throwable is thrown. */
private class FakeTokenSource(vararg items: Any?) : GoogleIdTokenSource {
    private val queue = ArrayDeque(items.toList())
    var requests = 0
    override suspend fun request(): GoogleToken? {
        requests++
        return when (val next = queue.removeFirstOrNull()) {
            is Throwable -> throw next
            else -> next as GoogleToken?
        }
    }
}

class AccountSessionTest {
    private val t1 = GoogleToken("id-1", "n-1")
    private val t2 = GoogleToken("id-2", "n-2")

    private fun account(g: AccountGateway, profile: Profile = Profile(140, 2, wordsSolved = 7)) =
        AccountSession(g, GuestSession(g)) { profile }

    @Test
    fun switchGoogleSignsInWithoutLinking() = runTest {
        val g = AccountGateway()
        assertEquals(GoogleOutcome.Switched, account(g).switchGoogle(FakeTokenSource(t1)))
        assertEquals(0, g.links)
        assertEquals(t1, g.lastGoogleToken)
    }

    @Test
    fun switchGoogleCancelledKeepsAccount() = runTest {
        val g = AccountGateway()
        assertEquals(GoogleOutcome.Cancelled, account(g).switchGoogle(FakeTokenSource(null)))
        assertEquals(0, g.googleSignIns)
    }

    @Test
    fun linkSucceeds() = runTest {
        val g = AccountGateway()
        assertEquals(GoogleOutcome.Linked, account(g).startGoogle(FakeTokenSource(t1)))
        assertEquals(1, g.links)
    }

    @Test
    fun cancelledPickerChangesNothing() = runTest {
        val g = AccountGateway()
        assertEquals(GoogleOutcome.Cancelled, account(g).startGoogle(FakeTokenSource(null)))
        assertEquals(0, g.links)
    }

    @Test
    fun noGoogleAccountOnDevice() = runTest {
        assertEquals(GoogleOutcome.NoAccount, account(AccountGateway()).startGoogle(FakeTokenSource(NoGoogleAccount())))
    }

    @Test // D-34: never discard guest progress without asking
    fun identityInUseWithPointsAsksToConfirm() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))
        assertEquals(GoogleOutcome.NeedsConfirm(140), account(g).startGoogle(FakeTokenSource(t1)))
        assertEquals(0, g.googleSignIns)
    }

    @Test // Review Focus 5
    fun openGameWithZeroPointsAsksToConfirm() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))
        val a = account(g, Profile(0, 1, hasOpenGame = true))
        assertEquals(GoogleOutcome.NeedsConfirm(0), a.startGoogle(FakeTokenSource(t1)))
    }

    @Test // R6-10: points without a solved word are only the welcome bonus, nothing of the player's to lose
    fun bonusAloneNeedsNoWarning() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))
        assertEquals(GoogleOutcome.Switched, account(g, Profile(20, 1)).startGoogle(FakeTokenSource(t1)))
        assertEquals(GoogleOutcome.NeedsConfirm(30), account(g, Profile(30, 1, wordsSolved = 1)).startGoogle(FakeTokenSource(t1)))
    }

    @Test
    fun identityInUseWithoutProgressSwitches() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))
        val source = FakeTokenSource(t1, t2)
        assertEquals(GoogleOutcome.Switched, account(g, Profile(0, 1)).startGoogle(source))
        assertEquals(1, g.googleSignIns)
        // operator 2026-12-14: one account picker, not two — the token from the link attempt is seconds old
        assertEquals(1, source.requests)
        assertEquals(t1, g.lastGoogleToken)
    }

    @Test
    fun rejectedReusedTokenFallsBackToFreshOne() = runTest {
        val g = object : AuthGatewayDelegate(AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))) {
            var calls = 0
            override suspend fun signInWithGoogle(token: GoogleToken) {
                calls++
                if (calls == 1) throw AppError.Contract("bad_jwt")
                inner.signInWithGoogle(token)
            }
        }
        val source = FakeTokenSource(t1, t2)
        assertEquals(GoogleOutcome.Switched, AccountSession(g, GuestSession(g)) { Profile(0, 1) }.startGoogle(source))
        assertEquals(2, source.requests)
        assertEquals(t2, g.inner.lastGoogleToken)
    }

    @Test // Review Focus 3: the token may expire while the dialog is open
    fun confirmSwitchRequestsFreshToken() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE))
        val a = account(g)
        val source = FakeTokenSource(t1, t2)
        assertEquals(GoogleOutcome.NeedsConfirm(140), a.startGoogle(source))
        assertEquals(GoogleOutcome.Switched, a.confirmSwitch(source))
        assertEquals(2, source.requests)
        assertEquals(t2, g.lastGoogleToken)
    }

    @Test
    fun otherLinkErrorFails() = runTest {
        val g = AccountGateway(linkThrows = AppError.Unknown("boom"))
        assertEquals(GoogleOutcome.Failed(AppError.Unknown("boom")), account(g).startGoogle(FakeTokenSource(t1)))
    }

    @Test
    fun signOutCreatesFreshGuest() = runTest {
        val g = AccountGateway()
        assertNull(account(g).signOut())
        assertEquals(1, g.signOuts)
        assertEquals(1, g.signIns)
    }

    @Test // Review Focus 4: never left without a session
    fun signOutOfflineKeepsAccount() = runTest {
        val g = AccountGateway(signOutThrows = AppError.Offline)
        assertEquals(AppError.Offline, account(g).signOut())
        assertEquals(0, g.signIns)
    }

    @Test // final review I3: a slow new-guest sign-in must not overwrite a Google switch that finished first
    fun switchWaitsForPendingGuestSignIn() = runTest {
        val g = AccountGateway(linkThrows = AppError.Contract(IDENTITY_IN_USE)).apply { anonDelayMs = 100 }
        val session = GuestSession(g)
        val a = AccountSession(g, session) { Profile(0, 1) }
        session.resetToGuest()
        val guest = async { session.ensure() }
        val switch = async { a.startGoogle(FakeTokenSource(t1, t2)) }
        guest.await()
        assertEquals(GoogleOutcome.Switched, switch.await())
        assertEquals("google", g.events.last())
    }

    @Test // review of Task 3: leaving Points mid sign-out must not stop it halfway
    fun signOutSurvivesCallerCancellation() = runTest {
        val g = AccountGateway().apply { signOutDelayMs = 100; anonDelayMs = 100 }
        val a = account(g)
        val job = launch { a.signOut() }
        delay(50)
        job.cancel()
        advanceUntilIdle()
        assertEquals(1, g.signOuts)
        assertEquals(1, g.signIns)
    }

    private fun deleting(g: AccountGateway, delete: suspend () -> Unit) =
        AccountSession(g, GuestSession(g), delete = delete) { Profile(0, 1) }

    @Test // R6-03: server first, then the local session, then a brand-new guest
    fun deleteAccountDropsTheSessionAndCreatesFreshGuest() = runTest {
        val g = AccountGateway()
        assertNull(deleting(g) { g.events += "delete" }.deleteAccount())
        assertEquals(listOf("delete", "drop", "anon"), g.events)
        assertEquals(0, g.signOuts) // the server session went away with the user
    }

    @Test
    fun failedDeleteKeepsTheAccount() = runTest {
        for (error in listOf(AppError.Offline, AppError.Contract("JF001"), AppError.Unknown("HTTP 500"))) {
            val g = AccountGateway()
            assertEquals(error, deleting(g) { throw error }.deleteAccount())
            assertEquals(emptyList(), g.events)
        }
    }

    @Test // the account is gone: being offline right after is Home's to show, not a failed delete
    fun deleteSucceedsEvenWhenTheNewGuestFails() = runTest {
        val inner = AccountGateway()
        val g = object : AuthGatewayDelegate(inner) {
            override suspend fun signInAnonymously() = throw AppError.Offline
        }
        assertNull(AccountSession(g, GuestSession(g), delete = {}) { Profile(0, 1) }.deleteAccount())
        assertEquals(1, inner.localSignOuts)
    }

    @Test
    fun deleteNeedsASession() = runTest {
        val inner = AccountGateway()
        val g = object : AuthGatewayDelegate(inner) {
            override suspend fun awaitRestored() = throw AppError.Offline
        }
        var deletes = 0
        assertEquals(AppError.Offline, AccountSession(g, GuestSession(g), delete = { deletes++ }) { Profile(0, 1) }.deleteAccount())
        assertEquals(0, deletes)
    }

    @Test
    fun deleteSurvivesCallerCancellation() = runTest {
        val g = AccountGateway().apply { anonDelayMs = 100 }
        val a = deleting(g) { delay(100); g.events += "delete" }
        val job = launch { a.deleteAccount() }
        delay(50)
        job.cancel()
        advanceUntilIdle()
        assertEquals(listOf("delete", "drop", "anon"), g.events)
    }

    @Test // expired token, no connection: the saved session still says who is playing
    fun playerIdFallsBackToTheSavedSession() = runTest {
        class Ids(val current: String?, val stored: String?) : AuthGateway by AccountGateway() {
            override suspend fun userId() = current
            override suspend fun storedUserId() = stored
            override suspend fun playerId() = super<AuthGateway>.playerId()
        }
        assertEquals("now", Ids("now", "saved").playerId())
        assertEquals("saved", Ids(null, "saved").playerId())
        assertNull(Ids(null, null).playerId())
    }
}
