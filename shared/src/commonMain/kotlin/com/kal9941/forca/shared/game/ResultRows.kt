package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.shared.home.progressFor
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.shared.profile.Profile

/** What Result and Level up show for a finished game; every number comes from the server's breakdown/profile. */
data class ResultSummary(
    val won: Boolean,
    val word: String,
    val category: String,
    val difficulty: Difficulty,
    val base: Int,
    val errorsLeft: Int,
    val errorBonus: Int,
    val hintsUsed: Int,
    val hintPenalty: Int,
    val total: Int,
    val progress: LevelProgress?,
    val leveledUp: Boolean,
    val newLevel: Int?,
    /** Word of the day: the Result shows the badge, the ×[multiplier] row and today's position. */
    val daily: Boolean = false,
    val multiplier: Int? = null,
    /** Offline practice (R3-01): no points, no level; the Result shows errors and hints used instead. */
    val practice: Boolean = false,
    val maxErrors: Int = 5,
    /** Daily (R4-01): streak after this game and its milestone bonus (already in [total]); from the db's breakdown. */
    val streakDays: Int? = null,
    val streakBonus: Int = 0,
    /** Anti-farm reason (`B-013`): shown instead of "+0". */
    val noScore: String? = null,
) {
    val errors: Int get() = maxErrors - errorsLeft
}

fun resultSummary(game: GameState, levels: List<LevelConfig>, monthly: Boolean = false): ResultSummary {
    val b = game.breakdown
    val p = game.profile
    return ResultSummary(
        won = game.status == GameStatus.Won,
        word = game.word ?: game.masked,
        category = game.category,
        difficulty = game.difficulty,
        base = b?.base ?: 0,
        errorsLeft = game.errorsLeft,
        errorBonus = b?.errorBonus ?: 0,
        hintsUsed = game.hintsShown.size,
        hintPenalty = b?.hintPenalty ?: 0,
        total = b?.total ?: 0,
        progress = p?.let { progressFor(Profile(it.totalPoints, it.level, it.wordsSolved, monthPoints = it.monthPoints), levels, monthly) },
        leveledUp = p?.leveledUp == true,
        newLevel = p?.takeIf { it.leveledUp }?.level,
        daily = game.isDaily,
        multiplier = b?.dailyMultiplier,
        practice = game.isPractice,
        maxErrors = game.maxErrors,
        streakDays = b?.streakDays,
        // a bonus without its day count is not shown: the row would read "Sequência de 0 dia"
        streakBonus = if (b?.streakDays != null) b.streakBonus ?: 0 else 0,
        noScore = b?.noScore,
    )
}
