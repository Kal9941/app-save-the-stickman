package com.kal9941.forca

import com.kal9941.forca.ui.screens.home.ReturnGate
import kotlin.test.Test
import kotlin.test.assertEquals

/** Home refreshes only when the player comes back from another screen: not first showing, not a rotation. */
class ReturnGateTest {
    @Test
    fun onlyReturnsCount() {
        val gate = ReturnGate()
        assertEquals(false, gate.shown()) // first showing: init already loads
        assertEquals(false, gate.shown()) // rotation: composition came back without leaving
        gate.left()
        assertEquals(true, gate.shown()) // back from Settings/Points/Ranking
        assertEquals(false, gate.shown())
    }
}
