package com.kal9941.forca.shared.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class QaCommandTest {
    @Test
    fun qaExtrasIgnoredWhenDisabled() =
        assertNull(parseQaCommand(mapOf("qa_email" to "a@b.c", "qa_password" to "x"), enabled = false))

    @Test
    fun loginNeedsBothExtras() {
        assertEquals(QaCommand.Login("a@b.c", "x"), parseQaCommand(mapOf("qa_email" to "a@b.c", "qa_password" to "x"), true))
        assertNull(parseQaCommand(mapOf("qa_email" to "a@b.c"), true))
    }

    @Test
    fun guestExtraWinsOverLogin() =
        assertEquals(
            QaCommand.Guest,
            parseQaCommand(mapOf("qa_guest" to "true", "qa_email" to "a@b.c", "qa_password" to "x"), true),
        )

    @Test
    fun notifyExtraRunsTheReminderInDev() = assertEquals(true, parseQaNotify(mapOf("qa_notify" to "true"), enabled = true))

    @Test
    fun notifyExtraIgnoredInProd() = assertEquals(false, parseQaNotify(mapOf("qa_notify" to "true"), enabled = false))

    @Test
    fun notifyExtraAbsentDoesNothing() = assertEquals(false, parseQaNotify(mapOf("qa_guest" to "true"), enabled = true))

    @Test
    fun minVersionExtraIsReadInDevOnly() {
        assertEquals(999, parseQaMinVersion(mapOf("qa_min_version" to "999"), enabled = true))
        assertEquals(null, parseQaMinVersion(mapOf("qa_min_version" to "999"), enabled = false))
    }

    @Test
    fun minVersionExtraAbsentOrInvalidIsIgnored() {
        assertEquals(null, parseQaMinVersion(emptyMap(), enabled = true))
        assertEquals(null, parseQaMinVersion(mapOf("qa_min_version" to "abc"), enabled = true))
    }
}
