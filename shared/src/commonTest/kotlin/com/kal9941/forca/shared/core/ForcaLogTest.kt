package com.kal9941.forca.shared.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ForcaLogTest {
    @AfterTest fun reset() { ForcaLog.sink = null; ForcaLog.callFailed = null }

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

    // Crashlytics non-fatals: every failed call except no network (noise on a phone)
    @Test
    fun failedCallsReachTheFailureHookButNotSuccessOrOffline() {
        val failed = mutableListOf<String>()
        ForcaLog.callFailed = { op, name, status -> failed += "$op|$name|$status" }
        ForcaLog.call("rpc", "guess_letter", "200", 115)
        ForcaLog.call("auth", "requestEmailLink", "contract unexpected_failure", 1947)
        ForcaLog.call("rpc", "start_daily", "offline", 30)
        ForcaLog.call("select", "profiles", "unauthorized", 80)
        assertEquals(listOf("auth|requestEmailLink|contract unexpected_failure", "select|profiles|unauthorized"), failed)
    }

    @Test
    fun aThrowingFailureHookNeverBreaksTheCall() {
        ForcaLog.callFailed = { _, _, _ -> error("boom") }
        ForcaLog.call("rpc", "use_hint", "contract JF010", 10)
    }
}
