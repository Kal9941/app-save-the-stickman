package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.captureLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeModeration(var error: Throwable? = null, val gate: CompletableDeferred<Unit>? = null) : ModerationSource {
    val calls = mutableListOf<String>()
    private suspend fun call(line: String) {
        calls += line
        gate?.await()
        error?.let { throw it }
    }

    override suspend fun report(ref: String, nickname: String) = call("report $ref $nickname")
    override suspend fun hide(ref: String) = call("hide $ref")
    override suspend fun show(ref: String) = call("show $ref")
}

/** R6-08 (D-60): report, hide and show a player of the ranking. */
class ModerationTest {
    private val row = RowView(3, "nome_feio", 3, 121, RowStatus.Visible, "r1")
    private val hidden = RowView(3, null, 3, 121, RowStatus.Hidden, "r1")
    private var reloads = 0

    private fun moderator(source: ModerationSource) = Moderator(source) { reloads++ }

    @Test
    fun reportSendsTheNicknameSeen() = runTest {
        val source = FakeModeration()
        assertEquals(ModerationResult.Reported, moderator(source).report(row))
        assertEquals(listOf("report r1 nome_feio"), source.calls)
        assertEquals(1, reloads)
    }

    @Test
    fun hideAndShowReload() = runTest {
        val source = FakeModeration()
        val m = moderator(source)
        assertEquals(ModerationResult.Hidden, m.hide(row))
        assertEquals(ModerationResult.Shown, m.show(hidden))
        assertEquals(listOf("hide r1", "show r1"), source.calls)
        assertEquals(2, reloads)
    }

    @Test
    fun changedNicknameReloads() = runTest {
        assertEquals(ModerationResult.Changed, moderator(FakeModeration(AppError.Contract("JF022"))).report(row))
        assertEquals(1, reloads)
    }

    @Test
    fun dailyLimitDoesNotReload() = runTest {
        assertEquals(ModerationResult.DailyLimit, moderator(FakeModeration(AppError.Contract("JF024"))).report(row))
        assertEquals(ModerationResult.WeeklyLimit, moderator(FakeModeration(AppError.Contract("JF027"))).report(row))
        assertEquals(0, reloads)
    }

    @Test
    fun offlineKeepsTheList() = runTest {
        assertEquals(ModerationResult.Failed(AppError.Offline), moderator(FakeModeration(AppError.Offline)).report(row))
        assertEquals(0, reloads)
    }

    @Test // a failure must not lock the next try
    fun failureAllowsAnotherTry() = runTest {
        val source = FakeModeration(AppError.Offline)
        val m = moderator(source)
        m.hide(row)
        source.error = null
        assertEquals(ModerationResult.Hidden, m.hide(row))
    }

    @Test
    fun secondActionWhileBusyIsIgnored() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        val source = FakeModeration(gate = gate)
        val m = moderator(source)
        val first = launch { m.report(row) }
        assertNull(m.report(row))
        assertNull(m.hide(row))
        gate.complete(Unit)
        first.join()
        assertEquals(1, source.calls.size)
    }

    @Test
    fun rowWithoutRefIsIgnored() = runTest {
        val source = FakeModeration()
        val m = moderator(source)
        val own = row.copy(ref = null)
        assertNull(m.report(own))
        assertNull(m.hide(own))
        assertNull(m.report(hidden)) // no nickname on screen: nothing to report
        assertEquals(emptyList(), source.calls)
    }

    @Test
    fun logsNeverCarryNicknameOrRef() = runTest {
        val lines = captureLog {
            moderator(FakeModeration()).report(row)
            moderator(FakeModeration(AppError.Contract("JF022"))).hide(row)
        }
        assertTrue(lines.isNotEmpty())
        assertTrue(lines.none { "nome_feio" in it || "r1" in it }, lines.toString())
    }
}
