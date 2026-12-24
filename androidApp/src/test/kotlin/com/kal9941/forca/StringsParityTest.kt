package com.kal9941.forca

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** R6-09 (D-61, D-66): the three languages hold the same texts, with the same placeholders. */
class StringsParityTest {
    private val folders = mapOf("en" to "values", "pt" to "values-pt", "es" to "values-es")

    /** name → text per quantity ("" for a plain string). */
    private fun texts(path: String): Map<String, Map<String, String>> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path)).documentElement
        val nodes = root.childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.associate { e ->
            e.getAttribute("name") to if (e.tagName == "plurals") {
                val items = e.getElementsByTagName("item")
                (0 until items.length).map { items.item(it) as Element }.associate { it.getAttribute("quantity") to it.textContent }
            } else {
                mapOf("" to e.textContent)
            }
        }
    }

    private fun strings(lang: String) = texts("src/main/res/${folders.getValue(lang)}/strings.xml")

    private fun placeholders(text: String) = Regex("""%(\d+\$)?0?\d*[ds]""").findAll(text).map { it.value }.sorted().toList()

    @Test
    fun sameNames() {
        val en = strings("en").keys
        assertEquals(en, strings("pt").keys)
        assertEquals(en, strings("es").keys)
    }

    @Test
    fun samePlaceholders() {
        val pt = strings("pt")
        for (lang in listOf("en", "es")) strings(lang).forEach { (name, byQuantity) ->
            val expected = pt.getValue(name).let { it[""] ?: it.getValue("other") }
            byQuantity.forEach { (q, text) -> assertEquals(placeholders(expected), placeholders(text), "$lang $name $q") }
        }
    }

    @Test
    fun pluralsHaveEveryQuantity() {
        for (lang in folders.keys) strings(lang).filterValues { "" !in it }.forEach { (name, items) ->
            val expected = if (lang == "en") setOf("one", "other") else setOf("one", "many", "other")
            assertEquals(expected, items.keys, "$lang $name")
            if (lang != "en") assertEquals(items["other"], items["many"], "$lang $name")
        }
    }

    @Test
    fun defaultFolderIsEnglish() {
        for ((lang, name) in listOf("en" to "Save the Stickman", "pt" to "Salve o Boneco", "es" to "Salva al Monigote")) {
            assertEquals(lang, strings(lang).getValue("language_tag")[""])
            assertEquals(name, strings(lang).getValue("app_name_display")[""])
            val folder = folders.getValue(lang)
            assertEquals("$name dev", texts("src/dev/res/$folder/app_name.xml").getValue("app_name")[""])
        }
    }

    @Test
    fun noPortugueseLeft() {
        val portuguese = Regex("[ãõçâêô]|você|não ", RegexOption.IGNORE_CASE)
        for (lang in listOf("en", "es")) strings(lang).forEach { (name, items) ->
            if (name != "language_name_pt") items.values.forEach { assertTrue(!portuguese.containsMatchIn(it), "$lang $name: $it") }
        }
    }

    @Test // the link is found by its text inside the sentence (NicknameDialog)
    fun termsLinkIsInTheSentence() {
        for (lang in folders.keys) strings(lang).let {
            assertTrue(it.getValue("nickname_terms_link").getValue("") in it.getValue("nickname_terms").getValue(""), lang)
        }
    }
}
