package com.kal9941.forca

import com.kal9941.forca.auth.sha256Hex
import kotlin.test.Test
import kotlin.test.assertEquals

/** Google wants the SHA-256 (hex) of the nonce Supabase later checks in its raw form. */
class NonceTest {
    @Test
    fun sha256HexOfKnownInput() =
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", sha256Hex("hello"))
}
