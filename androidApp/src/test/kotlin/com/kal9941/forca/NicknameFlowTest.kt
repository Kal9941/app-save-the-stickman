package com.kal9941.forca

import com.kal9941.forca.shared.profile.NicknameEditor
import com.kal9941.forca.shared.profile.NicknameSource
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.ui.screens.nickname.NicknameFlow
import com.kal9941.forca.ui.screens.nickname.NicknameNotice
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
