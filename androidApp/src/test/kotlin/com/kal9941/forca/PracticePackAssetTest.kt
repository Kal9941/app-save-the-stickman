package com.kal9941.forca

import com.kal9941.forca.practice.practiceAsset
import com.kal9941.forca.shared.practice.foldLetter
import com.kal9941.forca.shared.practice.parsePracticePack
import com.kal9941.forca.ui.language.AppLanguage
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The bundled practice pack (R3-01, `F-008`) parses and follows the db's word rules. */
class PracticePackAssetTest {
    private val files = File("src/main/assets/practice").listFiles { f -> f.name.matches(Regex("words.*\\.json")) }!!.toList()

    @Test // a misnamed file would never be read: the app finds a pack only by [practiceAsset]
    fun everyFileIsAPackOfALanguage() {
        val names = files.map { "practice/${it.name}" }
        assertTrue(practiceAsset(AppLanguage.Pt) in names, "the Portuguese pack always ships")
        assertEquals(emptyList(), names - AppLanguage.entries.map(::practiceAsset).toSet())
    }

    @Test
    fun packsAreWellFormed() = files.forEach { file ->
        val pack = parsePracticePack(file.readText())
        assertTrue(pack.version >= 1, file.name)
        assertTrue(pack.words.isNotEmpty(), file.name)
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
