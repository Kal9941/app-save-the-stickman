package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.settings.MemoryStore
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuideSeenTest {
    @Test
    fun isKeptOnTheDevice() {
        val store = MemoryStore()
        assertFalse(GuideSeen(store).seen)
        GuideSeen(store).set(true)
        assertTrue(GuideSeen(store).seen)
        GuideSeen(store).set(false)
        assertFalse(GuideSeen(store).seen)
    }
}
