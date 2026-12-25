package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.game.GameKind
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.game.GameStatus
import com.kal9941.forca.shared.game.GuessedLetter
import kotlinx.serialization.Serializable

/** One word of the bundled practice pack (`F-008`; same shape as the db's word files, D-24: never an online word). */
@Serializable
data class PracticeWord(val category: String, val word: String, val difficulty: Difficulty, val hints: List<String>)

private const val ACCENTED = "ÁÀÂÃÄÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÇÑ"
private const val BASE = "AAAAAEEEEIIIIOOOOOUUUUCN"

/** The db's accent folding (`translate`): a base letter on the A–Z keyboard reveals its accented variants. */
fun foldLetter(ch: Char): Char = ACCENTED.indexOf(ch).let { if (it < 0) ch else BASE[it] }

private fun Char.isShown() = this == ' ' || this == '-'

/**
 * A practice game played on the device (R3-01): the same rules as the db's game RPCs (D-07 errors, D-13 A–Z,
 * accent folding, space and hyphen always shown) with free hints and no score. Immutable: each move returns a new game.
 */
data class PracticeGame(
    val id: Long,
    val word: PracticeWord,
    val guessed: List<GuessedLetter> = emptyList(),
    val hintsShown: Int = 0,
    val maxErrors: Int = 5,
    val language: String = "pt",
) {
    private val letters get() = guessed.map { it.letter.single() }.toSet()
    private val misses get() = guessed.count { !it.hit }

    val status: GameStatus
        get() = when {
            misses >= maxErrors -> GameStatus.Lost
            word.word.all { it.isShown() || foldLetter(it) in letters } -> GameStatus.Won
            else -> GameStatus.InProgress
        }

    /** A tried or non A–Z letter, or a finished game, changes nothing. */
    fun guess(letter: Char): PracticeGame {
        val l = letter.uppercaseChar()
        if (status != GameStatus.InProgress || l !in 'A'..'Z' || l in letters) return this
        val hit = word.word.any { foldLetter(it) == l }
        return copy(guessed = guessed + GuessedLetter(l.toString(), hit))
    }

    /** The next hint, free, up to the pack's hints (3). */
    fun hint(): PracticeGame =
        if (status != GameStatus.InProgress || hintsShown >= word.hints.size) this else copy(hintsShown = hintsShown + 1)

    fun toState(): GameState {
        val finished = status != GameStatus.InProgress
        return GameState(
            gameId = id,
            kind = GameKind.Practice,
            status = status,
            masked = word.word.map { if (finished || it.isShown() || foldLetter(it) in letters) it else '_' }.joinToString(""),
            category = word.category,
            difficulty = word.difficulty,
            errorsLeft = (maxErrors - misses).coerceAtLeast(0),
            maxErrors = maxErrors,
            guessedLetters = guessed,
            hintsShown = word.hints.take(hintsShown),
            hintsAvailable = word.hints.size - hintsShown,
            hintCost = 0,
            word = if (finished) word.word else null,
            language = language,
        )
    }
}
