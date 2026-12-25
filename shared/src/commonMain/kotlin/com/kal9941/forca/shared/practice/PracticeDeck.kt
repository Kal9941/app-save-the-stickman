package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.settings.SettingsStore
import kotlinx.serialization.Serializable
import kotlin.random.Random

/** The bundled practice pack (`F-008`); a new [version] resets the device's played list. */
@Serializable
data class PracticePack(val version: Int, val words: List<PracticeWord>)

fun parsePracticePack(json: String): PracticePack = ConfigJson.decodeFromString(PracticePack.serializer(), json)

/** `"<version>:<index>,<index>,…"` — the words already played from the current pack, on this device. */
const val PRACTICE_PLAYED_KEY = "practice_played"

/** One played list per language; Portuguese keeps the first key, so an update never restarts it. */
fun practicePlayedKey(language: String): String = if (language == "pt") PRACTICE_PLAYED_KEY else "${PRACTICE_PLAYED_KEY}_$language"

/**
 * Deals practice words: random across difficulties, no repeat until every word was played, then over again.
 * A word counts as played when dealt (an abandoned word is lost and does not come back first).
 */
class PracticeDeck(
    private val pack: PracticePack,
    private val store: SettingsStore,
    private val random: Random = Random.Default,
    val language: String = "pt",
) {
    private val playedKey = practicePlayedKey(language)

    fun next(): PracticeWord {
        val all = pack.words.indices.toSet()
        val played = readPlayed().intersect(all)
        // a new cycle never opens with the word that closed the last one (the played list keeps deal order)
        val left = (all - played).ifEmpty { if (all.size > 1) all - readLast() else all }
        val pick = left.random(random)
        val now = if (played.size == all.size) setOf(pick) else played + pick
        store.putString(playedKey, "${pack.version}:" + now.joinToString(","))
        return pack.words[pick]
    }

    private fun readLast(): Set<Int> = setOfNotNull(readOrder().lastOrNull())

    private fun readPlayed(): Set<Int> = readOrder().toSet()

    private fun readOrder(): List<Int> {
        val raw = store.getString(playedKey, null) ?: return emptyList()
        val version = raw.substringBefore(':', "").toIntOrNull()
        if (version != pack.version) return emptyList()
        return raw.substringAfter(':').split(',').mapNotNull { it.toIntOrNull() }.filter { it in pack.words.indices }
    }
}
