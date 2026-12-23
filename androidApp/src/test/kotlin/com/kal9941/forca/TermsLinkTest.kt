package com.kal9941.forca

import com.kal9941.forca.ui.components.openTerms
import kotlin.test.Test
import kotlin.test.assertEquals

/** R6-08 (D-60): the Terms of use link in the nickname dialog. */
class TermsLinkTest {
    @Test
    fun opensThePublicTermsWithoutANotice() {
        val opened = mutableListOf<String>()
        var errors = 0
        openTerms(open = { opened += it; true }, onError = { errors++ })
        assertEquals(listOf("https://kal9941.github.io/salve-o-boneco/termos/"), opened)
        assertEquals(0, errors)
    }

    @Test
    fun noBrowserTellsThePlayer() {
        var errors = 0
        openTerms(open = { false }, onError = { errors++ })
        assertEquals(1, errors)
    }
}
