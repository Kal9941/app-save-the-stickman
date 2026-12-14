package com.kal9941.forca

import com.kal9941.forca.shared.practice.foldLetter
import com.kal9941.forca.shared.practice.parsePracticePack
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The bundled practice pack (R3-01, `F-008`) parses and follows the db's word rules. */
class PracticePackAssetTest {
    private val pack = parsePracticePack(File("src/main/assets/practice/words.json").readText())

    @Test
    fun packIsWellFormed() {
        assertTrue(pack.version >= 1)
        assertTrue(pack.words.isNotEmpty())
        pack.words.forEach { w ->
            assertEquals(3, w.hints.size, w.word)
            assertTrue(w.hints.all { it.isNotBlank() }, w.word)
            // every letter must fold to the A–Z keyboard (D-13), or the word cannot be won
            assertTrue(w.word.isNotBlank() && w.word.all { it == ' ' || it == '-' || foldLetter(it) in 'A'..'Z' }, w.word)
            assertTrue(w.category.isNotBlank(), w.word)
        }
        assertEquals(pack.words.size, pack.words.map { it.word }.toSet().size, "duplicate words")
    }
}
