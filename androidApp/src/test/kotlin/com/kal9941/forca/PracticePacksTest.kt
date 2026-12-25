package com.kal9941.forca

import com.kal9941.forca.practice.PracticePacks
import com.kal9941.forca.practice.practiceAsset
import com.kal9941.forca.shared.settings.SettingsStore
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.screens.game.canOpenGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

/** One practice pack per language (R6-09); a language without its pack offers no practice. */
class PracticePacksTest {
    private class Store : SettingsStore {
        val strings = mutableMapOf<String, String>()
        override fun getBoolean(key: String, default: Boolean) = default
        override fun putBoolean(key: String, value: Boolean) = Unit
        override fun getString(key: String, default: String?) = strings[key] ?: default
        override fun putString(key: String, value: String) { strings[key] = value }
    }

    private fun pack(word: String) =
        """{"version":1,"words":[{"category":"Animal","word":"$word","difficulty":"easy","hints":["a","b","c"]}]}"""

    @Test
    fun eachLanguageHasItsFile() {
        assertEquals("practice/words.json", practiceAsset(AppLanguage.Pt))
        assertEquals("practice/words-en.json", practiceAsset(AppLanguage.En))
        assertEquals("practice/words-es.json", practiceAsset(AppLanguage.Es))
    }

    @Test // never the words of another language
    fun noPackNoPractice() {
        val packs = PracticePacks(Store()) { path -> pack("GATO").takeIf { path == "practice/words.json" } }
        assertNotNull(packs.deck(AppLanguage.Pt))
        assertNull(packs.deck(AppLanguage.En))
        assertNull(packs.deck(AppLanguage.Es))
    }

    @Test
    fun brokenPackIsNotHidden() {
        assertFails { PracticePacks(Store()) { "{" }.deck(AppLanguage.En) }
    }

    @Test
    fun dealsAndRemembersByLanguage() {
        val store = Store()
        val packs = PracticePacks(store) { path -> pack(if (path == "practice/words.json") "GATO" else "CAT") }
        assertEquals("CAT", packs.deck(AppLanguage.En)?.next()?.word)
        assertEquals(setOf("practice_played_en"), store.strings.keys)
        assertEquals("GATO", packs.deck(AppLanguage.Pt)?.next()?.word)
        assertSame(packs.deck(AppLanguage.Pt), packs.deck(AppLanguage.Pt))
    }

    @Test // a practice screen restored after a switch to a language without a pack
    fun practiceNeedsAPack() {
        assertEquals(false, canOpenGame(practice = true, hasPack = false))
        assertEquals(true, canOpenGame(practice = true, hasPack = true))
        assertEquals(true, canOpenGame(practice = false, hasPack = false))
        assertEquals(true, canOpenGame(practice = false, hasPack = true))
    }
}
