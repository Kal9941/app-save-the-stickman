package com.kal9941.forca.shared.core

import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ErrorClassifierTest {

    /** A real Ktor response with the given status, as supabase-kt's exceptions require one. */
    private suspend fun response(status: Int): HttpResponse =
        HttpClient(MockEngine { respond("", HttpStatusCode.fromValue(status)) }).get("https://test.invalid/rest/v1/x")

    private suspend fun restException(code: String?, status: Int) =
        PostgrestRestException("msg", null, JsonNull, code, response(status))

    @Test
    fun ioErrorIsOffline() = assertEquals(AppError.Offline, classify(kotlinx.io.IOException("x")))

    @Test
    fun httpRequestTimeoutIsOffline() =
        assertEquals(AppError.Offline, classify(HttpRequestTimeoutException("https://test.invalid", 1L)))

    @Test
    fun cancellationIsRethrown() {
        assertFailsWith<CancellationException> { classify(CancellationException("c")) }
    }

    @Test
    fun restErrorWithCodeIsContract() = runTest {
        assertEquals(AppError.Contract("P0001"), classify(restException(code = "P0001", status = 400)))
    }

    @Test
    fun status401IsUnauthorized() = runTest {
        assertEquals(AppError.Unauthorized, classify(restException(code = null, status = 401)))
    }

    @Test
    fun anythingElseIsUnknown() = assertTrue(classify(IllegalStateException("boom")) is AppError.Unknown)

    @Test
    fun unknownKeepsOnlyTheClassName() =
        assertEquals(AppError.Unknown("IllegalStateException"), classify(IllegalStateException("secret word")))

    @Test // final review C1: the auth error code must survive `timed` (D-34 depends on it)
    fun authErrorCodeIsContract() = runTest {
        val e = io.github.jan.supabase.auth.exception.AuthRestException("identity_already_exists", "Identity is already linked", response(422))
        assertEquals(AppError.Contract("identity_already_exists"), classify(e))
    }

    @Test
    fun unknownCarriesCauseClassesNeverMessages() = assertEquals(
        AppError.Unknown("IllegalStateException < IllegalArgumentException"),
        classify(IllegalStateException("secret word", IllegalArgumentException("another secret"))),
    )
}
