package com.kal9941.forca.shared.guide

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TapGateTest {
    private var now = 10_000L
    private val gate = TapGate(quietMs = 400) { now }

    @Test
    fun openUntilSomethingChanges() = assertTrue(gate.open())

    @Test // "Continuar" is replaced by "Agora não" in the same place
    fun aDoubleTapDoesNotReachTheNextControl() {
        gate.changed()
        now += 399
        assertFalse(gate.open())
        now += 1
        assertTrue(gate.open())
    }

    @Test
    fun eachChangeStartsAgain() {
        gate.changed()
        now += 300
        gate.changed()
        now += 300
        assertFalse(gate.open())
    }
}
