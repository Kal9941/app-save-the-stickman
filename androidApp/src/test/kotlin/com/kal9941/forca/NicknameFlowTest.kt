package com.kal9941.forca

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.NicknameEditor
import com.kal9941.forca.shared.profile.NicknameSource
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import com.kal9941.forca.ui.screens.nickname.NicknameNotice
import com.kal9941.forca.ui.screens.nickname.NicknameUi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** "Apelido salvo." shows as soon as the save succeeds, not after the screen's reload. */
class NicknameFlowTest {
    private val source = object : NicknameSource {
        override suspend fun setNickname(name: String) = Profile(140, 2, nickname = name)
    }

    @Test
    fun savedNoticeBeforeReload() = runTest(UnconfinedTestDispatcher()) {
        val reload = CompletableDeferred<Unit>()
        val flow = NicknameFlow(this, NicknameEditor(source)) { reload.await() }
        flow.open(null)
        flow.save("kal_9")
        assertEquals(NicknameNotice.Saved, flow.events.tryReceive().getOrNull()) // reload still pending
        reload.complete(Unit)
    }
}

/** R5-05 (D-44, mockups 42/43): free-change note, paid dialog, and "Ver na loja" before the store exists. */
class NicknameLimitFlowTest {
    private fun source(error: Throwable? = null) = object : NicknameSource {
        override suspend fun setNickname(name: String): Profile {
            error?.let { throw it }
            return Profile(140, 2, nickname = name, nicknameChangesLeft = 0)
        }
    }

    @Test
    fun changeWithOneLeftShowsTheNote() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.open("ana_b", changesLeft = 1)
        assertEquals(true, flow.ui.value.open)
        assertEquals(true, flow.ui.value.freeChangeNote)
        assertEquals(false, flow.ui.value.paid)
    }

    @Test
    fun firstChoiceHasNoNote() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.open(null, changesLeft = 1)
        assertEquals(false, flow.ui.value.freeChangeNote)
    }

    @Test
    fun noneLeftOpensThePaidDialog() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.open("ana_b", changesLeft = 0)
        assertEquals(true, flow.ui.value.paid)
    }

    @Test
    fun serverRefusalSwitchesToThePaidDialog() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source(AppError.Contract("JF019")))) {}
        flow.open("ana_b", changesLeft = 1) // stale count on this phone
        flow.save("ana_c")
        assertEquals(true, flow.ui.value.paid)
        assertEquals(false, flow.ui.value.saving)
    }

    @Test
    fun storeBeforeR607ClosesWithANotice() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.open("ana_b", changesLeft = 0)
        flow.openStore()
        assertEquals(false, flow.ui.value.open)
        assertEquals(NicknameNotice.StoreSoon, flow.events.tryReceive().getOrNull())
    }

    @Test
    fun savedReportsTheNewCount() = runTest(UnconfinedTestDispatcher()) {
        var left = -1
        val flow = NicknameFlow(this, NicknameEditor(source()), onCount = { left = it }) {}
        flow.open("ana_b", changesLeft = 1)
        flow.save("ana_c")
        assertEquals(0, left)
    }
}

/** R6-08 (D-60, mockup 71): the operator refused the nickname; choosing another is free. */
class NicknameRemovedFlowTest {
    private fun source(error: Throwable? = null) = object : NicknameSource {
        override suspend fun setNickname(name: String): Profile {
            error?.let { throw it }
            return Profile(140, 2, nickname = name, nicknameChangesLeft = 0)
        }
    }

    @Test
    fun openRemovedStartsEmptyAndFree() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.openRemoved()
        assertEquals(NicknameUi(open = true, removed = true), flow.ui.value)
    }

    @Test
    fun savingARemovedNicknameCloses() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source())) {}
        flow.openRemoved()
        flow.save("ana_c")
        assertEquals(NicknameUi(), flow.ui.value)
        assertEquals(NicknameNotice.Saved, flow.events.tryReceive().getOrNull())
    }

    @Test
    fun failedSaveKeepsTheRemovedText() = runTest(UnconfinedTestDispatcher()) {
        val flow = NicknameFlow(this, NicknameEditor(source(AppError.Offline))) {}
        flow.openRemoved()
        flow.save("ana_c")
        assertEquals(NicknameUi(open = true, removed = true), flow.ui.value)
        assertEquals(NicknameNotice.Offline, flow.events.tryReceive().getOrNull())
    }
}
