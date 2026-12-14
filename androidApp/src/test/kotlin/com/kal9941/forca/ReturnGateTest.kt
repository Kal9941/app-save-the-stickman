package com.kal9941.forca

import com.kal9941.forca.ui.screens.home.ReturnGate
import kotlin.test.Test
import kotlin.test.assertEquals

/** Home refreshes when the player comes back to it (nickname saved in Settings), not on its first showing. */
class ReturnGateTest {
    @Test
    fun onlyReturnsCount() {
        val gate = ReturnGate()
        assertEquals(listOf(false, true, true), List(3) { gate.shown() })
    }
}
