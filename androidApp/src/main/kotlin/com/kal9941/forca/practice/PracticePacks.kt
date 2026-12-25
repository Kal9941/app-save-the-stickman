package com.kal9941.forca.practice

import com.kal9941.forca.shared.practice.PracticeDeck
import com.kal9941.forca.shared.practice.parsePracticePack
import com.kal9941.forca.shared.practice.practicePlayedKey
import com.kal9941.forca.shared.settings.SettingsStore
import com.kal9941.forca.ui.language.AppLanguage

/** The bundled pack of a language (D-24); Portuguese keeps the name it had before the languages. */
fun practiceAsset(lang: AppLanguage): String =
    if (lang == AppLanguage.Pt) "practice/words.json" else "practice/words-${lang.tag}.json"

/** Offline practice by language (R6-09), each with its own played list. [open] returns null when the file does not exist. */
class PracticePacks(private val store: SettingsStore, private val open: (String) -> String?) {
    private val decks = mutableMapOf<AppLanguage, PracticeDeck>()

    /** Null = no pack in this language yet: no practice, never the words of another language. */
    fun deck(lang: AppLanguage): PracticeDeck? = decks[lang] ?: open(practiceAsset(lang))?.let { json ->
        PracticeDeck(parsePracticePack(json), store, playedKey = practicePlayedKey(lang.tag)).also { decks[lang] = it }
    }
}
