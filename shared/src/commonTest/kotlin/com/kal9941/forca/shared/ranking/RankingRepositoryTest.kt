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
                """{"rows":[{"position":1,"nickname":"ana_b","totalPoints":64}],"me":{"position":null,"nickname":null,"totalPoints":0}}""",
                HttpStatusCode.OK, json,
            )
        }
        val ranking = r.ranking(RankingKind.Daily)
        assertTrue(path.endsWith("/rest/v1/rpc/get_ranking"), path)
        assertEquals("""{"p_kind":"daily","p_limit":50}""", body)
        assertEquals(Ranking(listOf(RankingEntry(1, "ana_b", totalPoints = 64)), RankingEntry(null, null, totalPoints = 0)), ranking)
    }

    @Test
    fun monthlyParsing() = runTest {
        val r = repo {
            respond("""{"rows":[{"position":1,"nickname":"lia.m","totalPoints":4320}],"me":{"position":87,"nickname":"kal_9","totalPoints":140}}""",
                HttpStatusCode.OK, json)
        }
        val ranking = r.ranking(RankingKind.Monthly)
        assertEquals(RankingEntry(1, "lia.m", totalPoints = 4320), ranking.rows.single())
        assertEquals(RankingEntry(87, "kal_9", totalPoints = 140), ranking.me)
    }

    @Test // B-011: unseen turns, oldest first
    fun unseenTurnsRequestAndParsing() = runTest {
        var path = ""
        val r = repo { req ->
            path = req.url.encodedPath
            respond("""[{"period":"daily","periodStart":"2026-12-17","position":4,"points":64,"players":31},
                       {"period":"monthly","periodStart":"2026-11-01","position":3,"points":1240,"players":120}]""", HttpStatusCode.OK, json)
        }
        val turns = r.unseenTurns()
        assertTrue(path.endsWith("/rest/v1/rpc/ranking_unseen_turns"), path)
        assertEquals(listOf(RankingKind.Daily, RankingKind.Monthly), turns.map { it.kind })
        assertEquals(RankingTurn("monthly", "2026-11-01", 3, 1240, 120), turns[1])
    }

    @Test
    fun markTurnsSeenRequest() = runTest {
        var path = ""
        var body = ""
        val r = repo { req ->
            path = req.url.encodedPath
            body = (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond("", HttpStatusCode.NoContent, json)
        }
        r.markTurnsSeen(RankingKind.Weekly, "2026-12-07")
        assertTrue(path.endsWith("/rest/v1/rpc/mark_turns_seen"), path)
        assertEquals("""{"p_period":"weekly","p_period_start":"2026-12-07"}""", body)
    }

    @Test
    fun historyRequestAndParsing() = runTest {
        var body = ""
        val r = repo { req ->
            body = (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond("""{"rows":[{"periodStart":"2026-11-01","position":3,"points":1240,"players":120}],
                       "best":{"periodStart":"2026-11-01","position":3,"points":1240,"players":120}}""", HttpStatusCode.OK, json)
        }
        val h = r.history(RankingKind.Monthly)
        assertEquals("""{"p_period":"monthly"}""", body)
        assertEquals(HistoryRow("2026-11-01", 3, 1240, 120), h.best)
        assertEquals(1, h.rows.size)
    }

    @Test
    fun historyWithoutBest() = runTest {
        val r = repo { respond("""{"rows":[],"best":null}""", HttpStatusCode.OK, json) }
        assertEquals(RankingHistory(emptyList(), null), r.history(RankingKind.Daily))
    }

    @Test
    fun guestIsLoginRequired() = runTest {
        val r = repo { respond("""{"code":"JF015","message":"login required","details":null,"hint":null}""", HttpStatusCode.BadRequest, json) }
        assertEquals("JF015", assertFailsWith<AppError.Contract> { r.ranking(RankingKind.Daily) }.code)
    }

    @Test // F-017 / B-015
    fun decodesRowStates() = runTest {
        val r = repo {
            respond(
                """{"rows":[{"position":1,"nickname":"ana_b","totalPoints":64,"ref":"3f0c","status":"visible"},
                   {"position":2,"nickname":null,"totalPoints":50,"ref":"9a1d","status":"hidden"}],
                   "me":{"position":null,"nickname":null,"totalPoints":0,"nicknameRemoved":true}}""",
                HttpStatusCode.OK, json,
            )
        }
        val ranking = r.ranking(RankingKind.Daily)
        assertEquals(RankingEntry(1, "ana_b", 64, ref = "3f0c", status = "visible"), ranking.rows[0])
        assertEquals(RankingEntry(2, null, 50, ref = "9a1d", status = "hidden"), ranking.rows[1])
        assertTrue(ranking.me.nicknameRemoved)
    }

    @Test
    fun moderationRequests() = runTest {
        val seen = mutableListOf<Pair<String, String>>()
        val r = repo { req ->
            seen += req.url.encodedPath.substringAfterLast('/') to
                (req.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond("", HttpStatusCode.NoContent, json)
        }
        r.report("3f0c", "ana_b")
        r.hide("3f0c")
        r.show("3f0c")
        assertEquals(
            listOf(
                "report_nickname" to """{"p_ref":"3f0c","p_nickname":"ana_b"}""",
                "hide_player" to """{"p_ref":"3f0c"}""",
                "show_player" to """{"p_ref":"3f0c"}""",
            ),
            seen,
        )
    }
}
