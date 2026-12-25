package com.kal9941.forca.shared.daily

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.game.GameFixtures
import com.kal9941.forca.shared.game.GameKind
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DailyRepositoryTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private fun repo(language: () -> String = { "pt" }, handler: MockRequestHandler) = DailyRepository(
        createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine(handler)
            install(Postgrest)
        },
        language,
    )

    @Test
    fun startCallsStartDaily() = runTest {
        var path = ""
        var body = ""
        val r = repo { req ->
            path = req.url.encodedPath
            body = (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(GameFixtures.dailyInProgress(), HttpStatusCode.OK, json)
        }
        val game = r.start()
        assertTrue(path.endsWith("/rest/v1/rpc/start_daily"), path)
        assertEquals("""{"p_language":"pt"}""", body)
        assertEquals(GameKind.Daily, game.kind)
    }

    @Test
    fun statusParsesDone() = runTest {
        var path = ""
        val r = repo { req ->
            path = req.url.encodedPath
            respond(
                """{"state":"done","gameId":7,"errorsLeft":4,"won":true,"points":52,"position":3,"word":"LIMÃO"}""",
                HttpStatusCode.OK, json,
            )
        }
        assertEquals(DailyStatus("done", 7, 4, true, 52, 3, "LIMÃO"), r.status())
        assertTrue(path.endsWith("/rest/v1/rpc/daily_status"), path)
    }

    @Test // the player may switch with the app open: start and status read the language again
    fun readsTheLanguageOnEveryCall() = runTest {
        var lang = "es"
        val bodies = mutableListOf<String>()
        val r = repo({ lang }) { req ->
            bodies += (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val status = req.url.encodedPath.endsWith("daily_status")
            respond(if (status) """{"state":"unavailable"}""" else GameFixtures.dailyInProgress(), HttpStatusCode.OK, json)
        }
        r.status()
        lang = "en"
        r.status(); r.start()
        assertEquals(listOf("es", "en", "en").map { """{"p_language":"$it"}""" }, bodies)
    }

    @Test
    fun guestGetsJf015() = runTest {
        val r = repo { respond("""{"code":"JF015","message":"login required","details":null,"hint":null}""", HttpStatusCode.BadRequest, json) }
        assertEquals("JF015", assertFailsWith<AppError.Contract> { r.status() }.code)
    }
}
