package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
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

class RankingRepositoryTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private fun repo(handler: MockRequestHandler) = RankingRepository(
        createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine(handler)
            install(Postgrest)
        }
    )

    @Test
    fun dailyRequestShapeAndParsing() = runTest {
        var path = ""
        var body = ""
        val r = repo { req ->
            path = req.url.encodedPath
            body = (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                """{"rows":[{"position":1,"nickname":"ana_b","errors":0,"hints":0,"finishedAt":"2026-12-14T10:12:00Z"}],
                   "me":{"position":null,"nickname":null,"errors":null,"hints":null,"finishedAt":null}}""",
                HttpStatusCode.OK, json,
            )
        }
        val ranking = r.ranking(RankingKind.Daily)
        assertTrue(path.endsWith("/rest/v1/rpc/get_ranking"), path)
        assertEquals("""{"p_kind":"daily","p_limit":50}""", body)
        assertEquals(Ranking(listOf(RankingEntry(1, "ana_b", 0, 0, "2026-12-14T10:12:00Z")), RankingEntry(null, null)), ranking)
    }

    @Test
    fun overallParsing() = runTest {
        val r = repo {
            respond("""{"rows":[{"position":1,"nickname":"lia.m","totalPoints":4320}],"me":{"position":87,"nickname":"kal_9","totalPoints":140}}""",
                HttpStatusCode.OK, json)
        }
        val ranking = r.ranking(RankingKind.Overall)
        assertEquals(RankingEntry(1, "lia.m", totalPoints = 4320), ranking.rows.single())
        assertEquals(RankingEntry(87, "kal_9", totalPoints = 140), ranking.me)
    }

    @Test
    fun guestIsLoginRequired() = runTest {
        val r = repo { respond("""{"code":"JF015","message":"login required","details":null,"hint":null}""", HttpStatusCode.BadRequest, json) }
        assertEquals("JF015", assertFailsWith<AppError.Contract> { r.ranking(RankingKind.Daily) }.code)
    }
}
