package com.kal9941.forca.shared.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ForcaLogTest {
    @AfterTest fun reset() { ForcaLog.sink = null }

    @Test
    fun eventLineIsOneCappedLine() {
        assertEquals("event screen Home", eventLine("screen", "Home", null))
        assertEquals("event notice error Não deu pra carregar", eventLine("notice", "error", "Não deu\n pra   carregar"))
        assertEquals(200, eventLine("a", "b", "x".repeat(500)).substringAfter("event a b ").length)
    }

    @Test
    fun sinkReceivesCallsAndEvents() {
        val lines = mutableListOf<String>()
        ForcaLog.sink = { lines += it }
        ForcaLog.call("rpc", "guess_letter", "200", 115)
        ForcaLog.event("settings", "dark_mode", "on")
        assertEquals(listOf("rpc guess_letter -> 200 (115 ms)", "event settings dark_mode on"), lines)
    }
}
