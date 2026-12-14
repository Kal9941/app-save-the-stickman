package com.kal9941.forca.shared.auth

import com.kal9941.forca.shared.core.captureLog
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

private class EventsGateway(private val restored: Boolean) : AuthGateway {
    override suspend fun awaitRestored() = restored
    override suspend fun signInAnonymously() {}
    override suspend fun signOutLocally() {}
    override suspend fun signOut() {}
    override suspend fun isGuest() = true
    override suspend fun linkGoogle(token: GoogleToken) {}
    override suspend fun signInWithGoogle(token: GoogleToken) {}
    override suspend fun signInWithEmail(email: String, password: String) {}
}

class SessionEventsTest {
    @Test
    fun logsRestoredSession() = runTest {
        val lines = captureLog { GuestSession(EventsGateway(restored = true)).ensure() }
        assertTrue("event session restored" in lines, lines.toString())
    }

    @Test
    fun logsNewGuestWhenNothingStored() = runTest {
        val lines = captureLog { GuestSession(EventsGateway(restored = false)).ensure() }
        assertTrue("event session new_guest" in lines, lines.toString())
    }

    @Test
    fun logsQaGuest() = runTest {
        val lines = captureLog {
            val s = GuestSession(EventsGateway(restored = true))
            s.request(QaCommand.Guest)
            s.ensure()
        }
        assertTrue("event session qa_guest" in lines, lines.toString())
    }

    @Test
    fun logsGoogleOutcome() = runTest {
        val g = EventsGateway(restored = true)
        val lines = captureLog {
            AccountSession(g, GuestSession(g)) { error("unused") }.startGoogle(object : GoogleIdTokenSource {
                override suspend fun request(): GoogleToken? = null
            })
        }
        assertTrue("event account google Cancelled" in lines, lines.toString())
    }
}
