package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.core.AppError
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameRepositoryTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()

    private fun repo(language: () -> String = { "pt" }, handler: MockRequestHandler) = GameRepository(
        createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine { req -> requests += req; handler(req) }
            install(Postgrest)
        },
        language,
    )

    private fun ok(body: String = GameFixtures.inProgress()): MockRequestHandler = { respond(body, HttpStatusCode.OK, json) }

    private fun bodyOf(req: HttpRequestData) =
        Json.parseToJsonElement(((req.body as OutgoingContent.ByteArrayContent).bytes()).decodeToString()).jsonObject

    @Test
    fun guessPostsLetterToRpc() = runTest {
        val g = repo(handler = ok()).guess(7, 'A')
        val req = requests.single()
        assertTrue(req.url.encodedPath.endsWith("/rest/v1/rpc/guess_letter"), req.url.encodedPath)
        assertEquals(HttpMethod.Post, req.method)
        assertEquals(7L, bodyOf(req)["p_game_id"]!!.jsonPrimitive.long)
        assertEquals("A", bodyOf(req)["p_letter"]!!.jsonPrimitive.content)
        assertEquals(7L, g.gameId)
    }

    @Test
    fun startCallsStartOrResume() = runTest {
        repo(handler = ok(GameFixtures.inProgress(resumed = true))).start().also { assertTrue(it.resumed) }
        assertTrue(requests.single().url.encodedPath.endsWith("/rest/v1/rpc/start_or_resume_game"))
    }

    @Test
    fun startSendsTheLanguage() = runTest {
        repo({ "es" }, ok()).start()
        assertEquals("""{"p_language":"es"}""", bodyOf(requests.single()).toString())
    }

    @Test // the player may switch with the app open: the next start already uses the new language
    fun readsTheLanguageOnEveryCall() = runTest {
        var lang = "pt"
        val r = repo({ lang }, ok())
        r.start()
        lang = "en"
        r.start()
        assertEquals(listOf("pt", "en"), requests.map { bodyOf(it)["p_language"]!!.jsonPrimitive.content })
    }

    @Test // an open game keeps its own language: a move never names one
    fun movesDoNotSendTheLanguage() = runTest {
        val r = repo({ "en" }, ok())
        r.guess(7, 'A'); r.hint(7); r.get(7)
        assertTrue(requests.none { "p_language" in bodyOf(it) })
    }

    @Test
    fun hintAndGetUseGameId() = runTest {
        val r = repo(handler = ok())
        r.hint(7); r.get(7)
        assertTrue(requests[0].url.encodedPath.endsWith("/rpc/use_hint"))
        assertTrue(requests[1].url.encodedPath.endsWith("/rpc/get_game"))
        requests.forEach { assertEquals(7L, bodyOf(it)["p_game_id"]!!.jsonPrimitive.long) }
    }

    @Test
    fun postgrestCodeBecomesContract() = runTest {
        val r = repo { respond("""{"code":"JF005","message":"letter already tried","details":null,"hint":null}""", HttpStatusCode.BadRequest, json) }
        val e = assertFailsWith<AppError.Contract> { r.guess(7, 'A') }
        assertEquals("JF005", e.code)
    }

    @Test
    fun gameErrorMapsEveryCode() {
        val expected = GameError.entries
        (1..8).forEach { assertEquals(expected[it - 1], AppError.Contract("JF00$it").gameError()) }
        assertEquals(GameError.UnknownLanguage, AppError.Contract("JF026").gameError())
        assertNull(AppError.Contract("42501").gameError())
        assertNull(AppError.Offline.gameError())
    }
}
