package com.kal9941.forca.shared.auth

import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountInfoTest {
    @Test
    fun prefersFullNameThenName() {
        val both = buildJsonObject { put("full_name", JsonPrimitive("Ana Souza")); put("name", JsonPrimitive("Ana")) }
        assertEquals(AccountInfo("Ana Souza", "ana@gmail.com"), accountInfoOf(both, "ana@gmail.com"))
        val nameOnly = buildJsonObject { put("name", JsonPrimitive("Ana")) }
        assertEquals("Ana", accountInfoOf(nameOnly, null).name)
    }

    @Test
    fun blankOrMissingValuesBecomeNull() {
        val blank = buildJsonObject { put("full_name", JsonPrimitive("  ")) }
        assertEquals(AccountInfo(null, null), accountInfoOf(blank, ""))
        assertEquals(AccountInfo(null, null), accountInfoOf(null, null))
    }

    @Test
    fun initialIsFirstLetterOfNameElseEmail() {
        assertEquals("A", AccountInfo("ana souza", "x@y.com").initial)
        assertEquals("X", AccountInfo(null, "xavier@gmail.com").initial)
        assertEquals("?", AccountInfo(null, null).initial)
    }
}

class AccountProviderTest {
    @Test
    fun emailIdentityIsAnEmailAccount() = assertEquals(true, accountInfoOf(null, "a@b.co", listOf("email")).isEmail)

    @Test
    fun googleWinsOverEmail() = assertEquals(false, accountInfoOf(null, "a@b.co", listOf("email", "google")).isEmail)

    @Test
    fun noIdentityIsNotEmail() = assertEquals(false, accountInfoOf(null, "a@b.co").isEmail)
}
