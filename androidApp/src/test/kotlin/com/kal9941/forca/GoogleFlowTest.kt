package com.kal9941.forca

import com.kal9941.forca.auth.GoogleFlow
import com.kal9941.forca.shared.auth.AccountSession
import com.kal9941.forca.shared.auth.AuthGateway
import com.kal9941.forca.shared.auth.GoogleIdTokenSource
import com.kal9941.forca.shared.auth.GoogleOutcome
import com.kal9941.forca.shared.auth.GoogleToken
import com.kal9941.forca.shared.auth.GuestSession
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GoogleFlowTest {
    private class Gateway : AuthGateway {
        override suspend fun awaitRestored() = true
        override suspend fun signInAnonymously() = Unit
        override suspend fun signOutLocally() = Unit
        override suspend fun signOut() = Unit
        override suspend fun isGuest() = true
        override suspend fun linkGoogle(token: GoogleToken) = Unit
        override suspend fun signInWithGoogle(token: GoogleToken) = Unit
        override suspend fun signInWithEmail(email: String, password: String) = Unit
    }

    private class Tokens : GoogleIdTokenSource {
        var requests = 0
        override suspend fun request(): GoogleToken { requests++; return GoogleToken("id", "nonce") }
    }

    private val gateway = Gateway()
    private val account = AccountSession(gateway, GuestSession(gateway)) { Profile(0, 1) }

    @Test // signed in, but the screen is still reloading: the button must not offer the picker again
    fun busyUntilTheScreenIsReady() = runTest(UnconfinedTestDispatcher()) {
        val reload = CompletableDeferred<Unit>()
        val tokens = Tokens()
        val flow = GoogleFlow(this, account) { reload.await() }
        flow.start(tokens)
        assertTrue(flow.ui.value.busy)
        flow.start(tokens)
        assertEquals(1, tokens.requests)
        reload.complete(Unit)
        assertFalse(flow.ui.value.busy)
        assertEquals(GoogleOutcome.Linked, flow.events.tryReceive().getOrNull())
    }
}
