package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.core.AppError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class FakeNicknames(private val error: Throwable? = null) : NicknameSource {
    var calls = 0
    var last: String? = null
    override suspend fun setNickname(name: String): Profile {
        calls++
        last = name
        error?.let { throw it }
        return Profile(140, 2, nickname = name)
    }
}

class NicknameTest {
    @Test
    fun trimsBeforeChecking() {
        assertNull(NicknameRules.check("  ana_b "))
        assertEquals(NicknameProblem.Length, NicknameRules.check(" ab "))
    }

    @Test
    fun lengthAndCharset() {
        assertEquals(NicknameProblem.Length, NicknameRules.check("a".repeat(17)))
        assertEquals(NicknameProblem.Charset, NicknameRules.check("ana b"))
        assertEquals(NicknameProblem.Charset, NicknameRules.check("joão"))
        assertNull(NicknameRules.check("lia.m_22"))
    }

    @Test
    fun invalidNeverCallsServer() = runTest {
        val s = FakeNicknames()
        assertEquals(NicknameResult.Invalid(NicknameProblem.Length), NicknameEditor(s).save("ab"))
        assertEquals(0, s.calls)
    }

    @Test
    fun savesTrimmed() = runTest {
        val s = FakeNicknames()
        assertEquals(NicknameResult.Saved("ana_b"), NicknameEditor(s).save(" ana_b "))
        assertEquals("ana_b", s.last)
    }

    @Test
    fun serverCodesMap() = runTest {
        assertEquals(NicknameResult.Taken, NicknameEditor(FakeNicknames(AppError.Contract("JF013"))).save("ana_b"))
        assertEquals(NicknameResult.NotAllowed, NicknameEditor(FakeNicknames(AppError.Contract("JF014"))).save("ana_b"))
        assertEquals(NicknameResult.Invalid(NicknameProblem.Charset), NicknameEditor(FakeNicknames(AppError.Contract("JF012"))).save("ana_b"))
        assertEquals(NicknameResult.LoginRequired, NicknameEditor(FakeNicknames(AppError.Contract("JF015"))).save("ana_b"))
        assertEquals(NicknameResult.Failed(AppError.Offline), NicknameEditor(FakeNicknames(AppError.Offline)).save("ana_b"))
        assertEquals(NicknameResult.NoChangesLeft, NicknameEditor(FakeNicknames(AppError.Contract("JF019"))).save("ana_b"))
    }

    @Test // F-011: the reply's count travels with the saved name
    fun savedCarriesChangesLeft() = runTest {
        val s = object : NicknameSource {
            override suspend fun setNickname(name: String) = Profile(140, 2, nickname = name, nicknameChangesLeft = 0)
        }
        assertEquals(NicknameResult.Saved("ana_c", changesLeft = 0), NicknameEditor(s).save("ana_c"))
    }

    @Test // D-44: first choice free; a change shows the free-change note while one is left, else the paid dialog
    fun modeFollowsCurrentNameAndChangesLeft() {
        assertEquals(NicknameMode.Choose, nicknameMode(null, 0))
        assertEquals(NicknameMode.FreeChange, nicknameMode("ana_b", 1))
        assertEquals(NicknameMode.Change, nicknameMode("ana_b", 2))
        assertEquals(NicknameMode.Paid, nicknameMode("ana_b", 0))
    }
}
