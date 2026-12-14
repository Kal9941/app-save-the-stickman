package com.kal9941.forca

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import com.kal9941.forca.auth.credentialLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A misconfigured OAuth client reaches the app as a "cancel": the log line must still say why. */
class CredentialLogTest {
    @Test
    fun cancelLineCarriesKindTypeAndMessage() {
        val line = credentialLog(GetCredentialCancellationException("[16] Account reauth failed."))
        assertTrue(line.startsWith("google credential -> GetCredentialCancellationException ("), line)
        assertTrue(line.contains("TYPE_USER_CANCELED"), line)
        assertTrue(line.endsWith(": [16] Account reauth failed."), line)
    }

    @Test
    fun messageIsOneLineAndCapped() {
        val line = credentialLog(GetCredentialUnknownException("a\nb" + "x".repeat(500)))
        assertTrue('\n' !in line, line)
        assertTrue(line.substringAfter("): ").length <= 200, line)
    }

    @Test
    fun noMessageEndsAtType() {
        val line = credentialLog(GetCredentialCancellationException())
        assertEquals(')', line.last(), line)
    }
}
