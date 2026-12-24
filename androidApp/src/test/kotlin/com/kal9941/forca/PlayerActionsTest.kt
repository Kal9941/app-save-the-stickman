package com.kal9941.forca

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.ranking.ModerationResult
import com.kal9941.forca.shared.ranking.ModerationSource
import com.kal9941.forca.shared.ranking.Moderator
import com.kal9941.forca.shared.ranking.RowStatus
import com.kal9941.forca.shared.ranking.RowView
import com.kal9941.forca.ui.screens.ranking.PlayerActions
import com.kal9941.forca.ui.screens.ranking.PlayerUi
import com.kal9941.forca.ui.screens.ranking.moderationNoticeRes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** R6-08 (mockups 65–69): the "⋮" sheet, the report dialog and their notices. */
class PlayerActionsTest {
    private val row = RowView(3, "nome_feio", 3, 121, RowStatus.Visible, "r1")

    private class Source(val error: Throwable? = null, val gate: CompletableDeferred<Unit>? = null) : ModerationSource {
        var calls = 0
        private suspend fun call() {
            calls++
            gate?.await()
            error?.let { throw it }
        }
        override suspend fun report(ref: String, nickname: String) = call()
        override suspend fun hide(ref: String) = call()
        override suspend fun show(ref: String) = call()
    }

    @Test
    fun rowWithoutActionsOpensNothing() = runTest(UnconfinedTestDispatcher()) {
        val actions = PlayerActions(this, Moderator(Source()) {})
        actions.open(row.copy(ref = null))
        assertEquals(PlayerUi(), actions.ui.value)
    }

    @Test
    fun reportAsksFirstThenCloses() = runTest(UnconfinedTestDispatcher()) {
        val source = Source()
        val actions = PlayerActions(this, Moderator(source) {})
        actions.open(row)
        actions.askReport()
        assertEquals(PlayerUi(row, asking = true), actions.ui.value)
        assertEquals(0, source.calls)
        actions.report()
        assertEquals(PlayerUi(), actions.ui.value)
        assertEquals(ModerationResult.Reported, actions.events.tryReceive().getOrNull())
    }

    @Test
    fun busyBlocksASecondTap() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        val source = Source(gate = gate)
        val actions = PlayerActions(this, Moderator(source) {})
        actions.open(row)
        actions.hide()
        actions.hide()
        assertEquals(PlayerUi(row, busy = true), actions.ui.value)
        gate.complete(Unit)
        assertEquals(PlayerUi(), actions.ui.value)
        assertEquals(1, source.calls)
        assertEquals(ModerationResult.Hidden, actions.events.tryReceive().getOrNull())
        assertEquals(null, actions.events.tryReceive().getOrNull())
    }

    @Test // review: the sheet closes at once on a slow network; the action goes on and its notice still shows
    fun closingWhileBusyKeepsTheAction() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        val source = Source(gate = gate)
        val actions = PlayerActions(this, Moderator(source) {})
        actions.open(row)
        actions.hide()
        actions.close()
        assertEquals(PlayerUi(busy = true), actions.ui.value)
        actions.open(row) // one action at a time
        assertEquals(PlayerUi(busy = true), actions.ui.value)
        gate.complete(Unit)
        assertEquals(PlayerUi(), actions.ui.value)
        assertEquals(ModerationResult.Hidden, actions.events.tryReceive().getOrNull())
    }

    @Test
    fun failureClosesWithItsNotice() = runTest(UnconfinedTestDispatcher()) {
        val actions = PlayerActions(this, Moderator(Source(AppError.Offline)) {})
        actions.open(row)
        actions.askReport()
        actions.report()
        assertEquals(PlayerUi(), actions.ui.value)
        assertEquals(ModerationResult.Failed(AppError.Offline), actions.events.tryReceive().getOrNull())
    }

    @Test
    fun moderationNotices() {
        assertEquals(R.string.notice_reported, moderationNoticeRes(ModerationResult.Reported))
        assertEquals(R.string.notice_player_hidden, moderationNoticeRes(ModerationResult.Hidden))
        assertEquals(R.string.notice_player_shown, moderationNoticeRes(ModerationResult.Shown))
        assertEquals(R.string.notice_nickname_changed, moderationNoticeRes(ModerationResult.Changed))
        assertEquals(R.string.notice_report_limit, moderationNoticeRes(ModerationResult.DailyLimit))
        assertEquals(R.string.notice_report_limit_week, moderationNoticeRes(ModerationResult.WeeklyLimit))
        assertEquals(R.string.notice_offline, moderationNoticeRes(ModerationResult.Failed(AppError.Offline)))
        assertEquals(R.string.error_moderation, moderationNoticeRes(ModerationResult.Failed(AppError.Unauthorized)))
    }
}
