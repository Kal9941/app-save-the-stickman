package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.guide.BonusClaim
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ProfileRepositoryTest {
    private fun repo(handler: MockRequestHandler) = ProfileRepository(
        createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine(handler)
            install(Postgrest)
        }
    )

    @Test
    fun readsOwnRow() = runTest {
        var path = ""
        val r = repo { req ->
            path = req.url.encodedPath
            respond(
                """[{"user_id":"00000000-0000-0000-0000-000000000001","total_points":140,"level":2,"created_at":"2026-12-11T00:00:00Z"}]""",
                HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        assertEquals(Profile(140, 2), r.mine())
        assertTrue(path.endsWith("/rest/v1/profiles"), path)
    }

    @Test
    fun claimsTheWelcomeBonus() = runTest {
        var path = ""
        val r = repo { req ->
            path = req.url.encodedPath
            respond(
                """{"granted":true,"amount":20,"totalPoints":20,"level":1,"monthPoints":20}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        assertEquals(BonusClaim(granted = true, amount = 20), r.claimWelcomeBonus())
        assertTrue(path.endsWith("/rest/v1/rpc/claim_welcome_bonus"), path)
    }

    @Test
    fun ioFailureIsOffline() = runTest {
        val r = repo { throw kotlinx.io.IOException("no network") }
        assertFailsWith<AppError.Offline> { r.mine() }
    }

    @Test // review item 2: no profile row for this session = stale user, handled like a rejected session
    fun emptyResultIsUnauthorized() = runTest {
        val r = repo { respond("[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json")) }
        assertFailsWith<AppError.Unauthorized> { r.mine() }
    }

    @Test // B-004: solved-words count read from the own row
    fun readsWordsSolved() = runTest {
        var select = ""
        val r = repo { req ->
            select = req.url.parameters["select"].orEmpty()
            respond("""[{"total_points":140,"level":2,"words_solved":23}]""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertEquals(23, r.mine().wordsSolved)
        assertTrue("words_solved" in select, select)
        assertTrue("has_open_game" in select, select) // B-006 delivered the column (F-004), D-34 rule
    }

    @Test // F-004: open-game flag for the D-34 rule; absent until the db delivers it
    fun readsHasOpenGameWhenPresent() = runTest {
        val with = repo { respond("""[{"total_points":0,"level":1,"has_open_game":true}]""", HttpStatusCode.OK,
            headersOf(HttpHeaders.ContentType, "application/json")) }
        assertTrue(with.mine().hasOpenGame)
        val without = repo { respond("""[{"total_points":0,"level":1}]""", HttpStatusCode.OK,
            headersOf(HttpHeaders.ContentType, "application/json")) }
        assertEquals(false, without.mine().hasOpenGame)
    }

    @Test // B-006 / F-005: own nickname in the profile select
    fun selectsNickname() = runTest {
        var select = ""
        val r = repo { req ->
            select = req.url.parameters["select"].orEmpty()
            respond("""[{"total_points":140,"level":2,"nickname":"ana_b"}]""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertEquals("ana_b", r.mine().nickname)
        assertTrue("nickname" in select, select)
    }

    @Test
    fun setNicknameCallsRpc() = runTest {
        var path = ""
        var body = ""
        val r = repo { req ->
            path = req.url.encodedPath
            body = (req.body as io.ktor.http.content.OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond("""{"totalPoints":140,"level":2,"wordsSolved":3,"nickname":"ana_b"}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertEquals(Profile(140, 2, 3, nickname = "ana_b"), r.setNickname("ana_b"))
        assertTrue(path.endsWith("/rest/v1/rpc/set_nickname"), path)
        assertEquals("""{"p_nickname":"ana_b"}""", body)
    }

    @Test // F-011 / B-011: changes left in the select and in the set_nickname reply
    fun readsNicknameChangesLeft() = runTest {
        var select = ""
        val r = repo { req ->
            select = req.url.parameters["select"].orEmpty()
            respond("""[{"total_points":140,"level":2,"nickname":"ana_b","nickname_changes_left":0}]""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertEquals(0, r.mine().nicknameChangesLeft)
        assertTrue("nickname_changes_left" in select, select)
    }

    @Test
    fun changesLeftDefaultsToOneWhenAbsent() = runTest {
        val r = repo { respond("""[{"total_points":0,"level":1}]""", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json")) }
        assertEquals(1, r.mine().nicknameChangesLeft)
    }

    @Test
    fun setNicknameReturnsChangesLeft() = runTest {
        val r = repo { respond("""{"totalPoints":140,"level":2,"wordsSolved":3,"nickname":"ana_c","nicknameChangesLeft":0}""", HttpStatusCode.OK,
            headersOf(HttpHeaders.ContentType, "application/json")) }
        assertEquals(0, r.setNickname("ana_c").nicknameChangesLeft)
    }

    @Test
    fun setNicknameTakenIsContract() = runTest {
        val r = repo { respond("""{"code":"JF013","message":"taken","details":null,"hint":null}""", HttpStatusCode.BadRequest,
            headersOf(HttpHeaders.ContentType, "application/json")) }
        assertEquals("JF013", assertFailsWith<AppError.Contract> { r.setNickname("ana_b") }.code)
    }
}
