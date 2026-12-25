package com.kal9941.forca.shared.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Game models as returned by the db RPCs (bd-jogo-forca PROJECT_CONTEXT §8; B-002, B-004). Display only: the client never scores. */
@Serializable
enum class GameStatus {
    @SerialName("in_progress") InProgress,
    @SerialName("won") Won,
    @SerialName("lost") Lost,
}

@Serializable
enum class Difficulty {
    @SerialName("easy") Easy,
    @SerialName("medium") Medium,
    @SerialName("hard") Hard,
}

/** Normal game or the word of the day (F-006); R1 states carry no `kind` → normal. */
@Serializable
enum class GameKind {
    @SerialName("normal") Normal,
    @SerialName("daily") Daily,

    /** Offline practice (R3-01): played locally, never sent to the server. */
    @SerialName("practice") Practice,
}

@Serializable
data class GuessedLetter(val letter: String, val hit: Boolean)

@Serializable
data class Breakdown(
    val base: Int,
    val errorBonus: Int,
    val hintPenalty: Int,
    val total: Int,
    /** Daily games only (×2 from `game_rules`); [total] already includes it — the client never multiplies. */
    val dailyMultiplier: Int? = null,
    /** Daily only (R4-01, `F-009`): won-daily streak after this game (0 when lost); [streakBonus] at a milestone, inside [total], outside ×2. */
    val streakDays: Int? = null,
    val streakBonus: Int? = null, // nullable: an explicit JSON null must parse (ConfigJson does not coerce)
    /** Anti-farm (db `B-013`): why a won game scored 0 — `too_fast`, `repeat` or `daily_cap`; null when it scored. */
    val noScore: String? = null,
)

/** Profile after the finishing call (and `get_game`); `leveledUp` only from the call that ended the game. */
@Serializable
data class PostGameProfile(
    val totalPoints: Int,
    val level: Int,
    val leveledUp: Boolean = false,
    val wordsSolved: Int = 0,
    /** R5-07 (`B-012`): the month's points after this game; `leveledUp` is relative to the month. */
    val monthPoints: Int = 0,
)

/** The visible game state; `word`, `breakdown` and `profile` exist only when the game is finished. */
@Serializable
data class GameState(
    val gameId: Long,
    val kind: GameKind = GameKind.Normal,
    val status: GameStatus,
    val masked: String,
    val category: String,
    val difficulty: Difficulty,
    val errorsLeft: Int,
    val maxErrors: Int,
    val guessedLetters: List<GuessedLetter> = emptyList(),
    val hintsShown: List<String> = emptyList(),
    val hintsAvailable: Int,
    val hintCost: Int,
    val word: String? = null,
    val breakdown: Breakdown? = null,
    val profile: PostGameProfile? = null,
    val resumed: Boolean = false,
    /** Language of this game's word, hints and category (`B-016`); an open game keeps it after a switch. */
    val language: String = "pt",
) {
    val finished: Boolean get() = status != GameStatus.InProgress
    val isDaily: Boolean get() = kind == GameKind.Daily
    val isPractice: Boolean get() = kind == GameKind.Practice
}
