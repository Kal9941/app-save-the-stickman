package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.settings.MemoryStore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WelcomeBonusTest {
    private val store = MemoryStore()
    private var calls = 0
    private var player: String? = "p1"

    /** Each call takes the next answer: a [BonusClaim] or a failure. */
    private fun bonus(vararg answers: Any): WelcomeBonus {
        val queue = ArrayDeque(answers.toList())
        return WelcomeBonus(store, userId = { player }) {
            calls++
            when (val a = queue.removeFirst()) {
                is Throwable -> throw a
                else -> a as BonusClaim
            }
        }
    }

    @Test
    fun grantedOnce() = runTest {
        val b = bonus(BonusClaim(true, 20), BonusClaim(false, 20))
        assertEquals(BonusOutcome.Granted(20), b.claim())
        assertNull(b.flush())
        assertEquals(BonusOutcome.Already(answered = true), b.claim())
        assertEquals(2, calls)
    }

    @Test
    fun offlineKeepsIt() = runTest {
        val b = bonus(AppError.Offline, BonusClaim(true, 20))
        assertEquals(BonusOutcome.Pending, b.claim())
        assertEquals(20, b.flush())
        assertNull(b.flush())
        assertEquals(2, calls)
    }

    @Test // the server gave it, the answer was lost: the player must still be told about the points
    fun lostAnswerStillCounts() = runTest {
        val b = bonus(AppError.Offline, BonusClaim(false, 20))
        b.claim()
        assertEquals(20, b.flush())
    }

    @Test
    fun lostAnswerCountsOnAnotherWinToo() = runTest {
        val b = bonus(AppError.Offline, BonusClaim(false, 20))
        b.claim()
        assertEquals(BonusOutcome.Granted(20), b.claim())
    }

    @Test // replayed from Settings without connection: no promise and no notice for points it will not add
    fun whoHasItIsNeverPromisedItAgain() = runTest {
        val b = bonus(BonusClaim(true, 20), AppError.Offline, BonusClaim(false, 20))
        b.claim()
        assertEquals(BonusOutcome.Already(answered = false), b.claim())
        assertNull(b.flush())
        assertEquals(2, calls)
    }

    @Test // the answer above belongs to one player only
    fun anotherPlayerIsStillPromisedIt() = runTest {
        val b = bonus(BonusClaim(true, 20), AppError.Offline)
        b.claim()
        player = "p2"
        assertEquals(BonusOutcome.Pending, b.claim())
    }

    @Test // the win screen waits for the answer: a slow server must not hold the player there
    fun aSlowServerBecomesPending() = runTest {
        var slow = true
        val b = WelcomeBonus(store, userId = { player }) { if (slow) delay(60_000); BonusClaim(false, 20) }
        assertEquals(BonusOutcome.Pending, b.claim())
        assertEquals(BONUS_WAIT_MS, testScheduler.currentTime)
        slow = false
        assertEquals(20, b.flush())
    }

    @Test // the player stays on Home and the connection comes back
    fun arrivesWhenTheConnectionReturns() = runTest {
        val b = bonus(AppError.Offline, BonusClaim(true, 20))
        b.claim()
        assertEquals(listOf(20), b.arrivals(flowOf(false, true, false, true)).toList())
        assertEquals(2, calls)
    }

    @Test
    fun pendingBelongsToItsPlayer() = runTest {
        val b = bonus(AppError.Offline)
        b.claim()
        player = "p2"
        assertNull(b.flush())
        player = "p1"
        assertNull(b.flush())
        assertEquals(1, calls)
    }

    @Test
    fun anyFailureKeepsIt() = runTest {
        val b = bonus(AppError.Unknown("HTTP 500"), AppError.Unauthorized, BonusClaim(true, 20))
        assertEquals(BonusOutcome.Pending, b.claim())
        assertNull(b.flush())
        assertEquals(20, b.flush())
    }

    @Test // Home reloads twice when shown again: the points are announced once
    fun twoFlushesTogetherTellOnce() = runTest {
        store.putString(GUIDE_BONUS_PENDING_KEY, "p1")
        val b = WelcomeBonus(store, userId = { player }) { delay(10); BonusClaim(true, 20) }
        assertEquals(listOf(20, null), listOf(async { b.flush() }, async { b.flush() }).awaitAll())
    }

    @Test // no known player (session not restored): nothing to claim for, nothing lost
    fun withoutAPlayerNothingIsSent() = runTest {
        val b = bonus(AppError.Offline)
        b.claim()
        player = null
        assertNull(b.flush())
        assertEquals(1, calls)
        assertEquals("p1", store.strings["guide_bonus_pending"])
    }

    @Test // Back on the win screen before the answer: Home sends it again and tells the player
    fun aCancelledClaimIsStillAnnounced() = runTest {
        var slow = true
        val b = WelcomeBonus(store, userId = { player }) { if (slow) delay(1_000); BonusClaim(false, 20) }
        val claim = launch { b.claim() }
        runCurrent()
        claim.cancel()
        slow = false
        assertEquals(20, b.flush())
    }
}
