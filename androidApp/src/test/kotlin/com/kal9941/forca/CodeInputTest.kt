package com.kal9941.forca

import com.kal9941.forca.ui.components.codeBoxes
import kotlin.test.Test
import kotlin.test.assertEquals

class CodeInputTest {
    @Test
    fun partialCodeFillsTheFirstBoxes() = assertEquals(listOf('4', '8', null, null, null, null), codeBoxes("48"))

    @Test
    fun longerInputKeepsSixBoxes() = assertEquals(listOf('1', '2', '3', '4', '5', '6'), codeBoxes("1234567"))
}
