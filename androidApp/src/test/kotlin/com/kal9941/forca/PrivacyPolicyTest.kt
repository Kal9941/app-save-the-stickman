package com.kal9941.forca

import com.kal9941.forca.ui.screens.settings.openPrivacyPolicy
import kotlin.test.Test
import kotlin.test.assertEquals

class PrivacyPolicyTest {
    @Test
    fun opensThePublicPageWithoutANotice() {
        val opened = mutableListOf<String>()
        var errors = 0
        openPrivacyPolicy(open = { opened += it; true }, onError = { errors++ })
        assertEquals(listOf("https://kal9941.github.io/salve-o-boneco/privacidade/"), opened)
        assertEquals(0, errors)
    }

    @Test
    fun noBrowserTellsThePlayer() {
        var errors = 0
        openPrivacyPolicy(open = { false }, onError = { errors++ })
        assertEquals(1, errors)
    }
}
