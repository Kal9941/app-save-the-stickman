package com.kal9941.forca

import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.language.heldLanguage
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** R6-09: `prod` stays in Portuguese, whatever the phone or the system screen says, until the words exist. */
class LanguageHoldTest {
    private val prodEnabled = Regex("""create\("prod"\).*?"LANGUAGES_ENABLED", "(true|false)"""", RegexOption.DOT_MATCHES_ALL)
        .find(File("build.gradle.kts").readText())!!.groupValues[1].toBoolean()

    @Test
    fun offHoldsPortuguese() = assertEquals(AppLanguage.Pt, heldLanguage(enabled = false))

    @Test
    fun onFollowsThePlayer() = assertNull(heldLanguage(enabled = true))

    @Test // the launcher reads the name in the phone's language, which the app cannot hold
    fun prodNameFollowsTheFlag() {
        val names = listOf("values", "values-pt", "values-es").map {
            Regex(">([^<]+)</string>").find(File("src/prod/res/$it/app_name.xml").readText())!!.groupValues[1]
        }
        val expected = if (prodEnabled) listOf("Save the Stickman", "Salve o Boneco", "Salva al Monigote") else List(3) { "Salve o Boneco" }
        assertEquals(expected, names)
    }

    @Test // the system's per-app language screen (Android 13+) offers only what the app shows
    fun prodSystemScreenFollowsTheFlag() {
        val own = File("src/prod/res/xml/locales_config.xml")
        val file = if (own.exists()) own else File("src/main/res/xml/locales_config.xml")
        val tags = Regex("""android:name="(\w+)"""").findAll(file.readText()).map { it.groupValues[1] }.toSet()
        assertEquals(if (prodEnabled) setOf("en", "pt", "es") else setOf("pt"), tags)
    }
}
