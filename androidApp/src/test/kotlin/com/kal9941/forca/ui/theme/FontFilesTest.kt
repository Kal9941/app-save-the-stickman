package com.kal9941.forca.ui.theme

import java.io.File
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Fonts ship as static instances, one file per weight. Variable fonts render at their default
 * (thinnest) instance on Android 15+, where Paint.setFontVariationSettings no longer yields a new
 * Typeface, so Compose's variationSettings are silently dropped (seen on the operator's phone).
 */
class FontFilesTest {
    private val fontDir = File("src/main/res/font")

    private val expected = mapOf(
        "fredoka_medium.ttf" to 500, "fredoka_semibold.ttf" to 600, "fredoka_bold.ttf" to 700,
        "nunito_regular.ttf" to 400, "nunito_semibold.ttf" to 600, "nunito_bold.ttf" to 700,
        "nunito_extrabold.ttf" to 800,
    )

    private fun tables(bytes: ByteArray): Map<String, Int> {
        val b = ByteBuffer.wrap(bytes)
        val count = b.getShort(4).toInt()
        return (0 until count).associate { i ->
            val at = 12 + 16 * i
            String(bytes, at, 4, Charsets.US_ASCII) to b.getInt(at + 8)
        }
    }

    @Test
    fun everyWeightIsAStaticFileWithItsWeight() {
        for ((name, weight) in expected) {
            val file = File(fontDir, name)
            assertTrue(file.isFile, "missing $name")
            val bytes = file.readBytes()
            val t = tables(bytes)
            assertFalse("fvar" in t, "$name is still variable")
            val os2 = t.getValue("OS/2")
            assertEquals(weight, ByteBuffer.wrap(bytes).getShort(os2 + 4).toInt(), "$name usWeightClass")
        }
    }

    @Test
    fun noVariableFontLeftInResources() {
        val names = fontDir.listFiles().orEmpty().map { it.name }.toSet()
        assertEquals(expected.keys, names)
    }
}
