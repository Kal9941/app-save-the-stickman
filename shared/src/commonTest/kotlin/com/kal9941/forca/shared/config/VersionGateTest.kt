package com.kal9941.forca.shared.config

import com.kal9941.forca.shared.core.AppError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VersionGateTest {
    @Test
    fun startsOpen() = assertFalse(VersionGate(installed = 1) { 99 }.blocked.value)

    @Test
    fun belowTheMinimumBlocks() = runTest {
        val gate = VersionGate(installed = 23) { 24 }
        gate.check()
        assertTrue(gate.blocked.value)
    }

    @Test
    fun theMinimumItselfAndAboveStayOpen() = runTest {
        for (installed in listOf(24, 25)) {
            val gate = VersionGate(installed) { 24 }
            gate.check()
            assertFalse(gate.blocked.value, "installed $installed")
        }
    }

    @Test
    fun failedReadKeepsTheAppOpen() = runTest {
        for (error in listOf(AppError.Offline, AppError.Contract("42703"), AppError.Unauthorized)) {
            val gate = VersionGate(installed = 1) { throw error }
            gate.check()
            assertFalse(gate.blocked.value, "$error")
        }
    }

    @Test
    fun failedReadDoesNotLiftABlockAlreadyShown() = runTest {
        var offline = false
        val gate = VersionGate(installed = 1) { if (offline) throw AppError.Offline else 2 }
        gate.check()
        offline = true
        gate.check()
        assertTrue(gate.blocked.value)
    }

    @Test
    fun everyCheckReadsAgain() = runTest {
        var minimum = 1
        val gate = VersionGate(installed = 23) { minimum }
        gate.check()
        assertFalse(gate.blocked.value)
        minimum = 24
        gate.check()
        assertTrue(gate.blocked.value)
        minimum = 23
        gate.check()
        assertFalse(gate.blocked.value)
    }

    @Test
    fun qaMinimumReplacesTheServerValue() = runTest {
        val gate = VersionGate(installed = 23) { 1 }
        gate.qaMinimum = 999
        gate.check()
        assertTrue(gate.blocked.value)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        val gate = VersionGate(installed = 1) { throw CancellationException("left") }
        assertFailsWith<CancellationException> { gate.check() }
    }

    @Test
    fun minimumDecodesFromTheDbColumn() =
        assertEquals(listOf(MinVersion(7)), ConfigJson.decodeFromString<List<MinVersion>>("""[{"min_version_code":7}]"""))
}
