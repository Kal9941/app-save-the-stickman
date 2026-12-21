package com.kal9941.forca

import com.kal9941.forca.diagnostics.callFailure
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class CallFailureTest {
    @Test
    fun messageNamesTheCallAndItsStatus() {
        val e = callFailure("auth", "requestEmailLink", "contract unexpected_failure")
        assertEquals("auth requestEmailLink -> contract unexpected_failure", e.message)
    }

    // Crashlytics groups issues by the top frames: one issue per call and status, not one for all
    @Test
    fun theStackFrameSplitsIssuesByCallAndStatus() {
        val frame = callFailure("auth", "requestEmailLink", "contract unexpected_failure").stackTrace.single()
        assertEquals("supabase.auth", frame.className)
        assertEquals("requestEmailLink", frame.methodName)
        assertEquals("contract_unexpected_failure", frame.fileName)
        assertNotEquals(frame, callFailure("auth", "requestEmailLink", "contract email_exists").stackTrace.single())
    }
}
