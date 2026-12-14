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

/**
 * Deals practice words: random across difficulties, no repeat until every word was played, then over again.
 * A word counts as played when dealt (an abandoned word is lost and does not come back first).
 */
class PracticeDeck(private val pack: PracticePack, private val store: SettingsStore, private val random: Random = Random.Default) {
    fun next(): PracticeWord {
        val all = pack.words.indices.toSet()
        val played = readPlayed().intersect(all)
        val left = (all - played).ifEmpty { all }
        val pick = left.random(random)
        val now = if (left.size == all.size && played.isNotEmpty()) setOf(pick) else played + pick
        store.putString(PRACTICE_PLAYED_KEY, "${pack.version}:" + now.joinToString(","))
        return pack.words[pick]
    }

    private fun readPlayed(): Set<Int> {
        val raw = store.getString(PRACTICE_PLAYED_KEY, null) ?: return emptySet()
        val version = raw.substringBefore(':', "").toIntOrNull()
        if (version != pack.version) return emptySet()
        return raw.substringAfter(':').split(',').mapNotNull { it.toIntOrNull() }.toSet()
    }
}
