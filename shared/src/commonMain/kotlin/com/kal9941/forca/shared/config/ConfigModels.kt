package com.kal9941.forca.shared.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Column names exactly as bd-jogo-forca migration 20261211213140_core_schema.sql (B-001).

/** Row of `level_config` (D-17). */
@Serializable
data class LevelConfig(
    val level: Int,
    @SerialName("min_points") val minPoints: Int,
    @SerialName("easy_pct") val easyPct: Int,
    @SerialName("medium_pct") val mediumPct: Int,
    @SerialName("hard_pct") val hardPct: Int,
    @SerialName("max_hints") val maxHints: Int,
)

/** The single row of `game_rules` (D-07, D-16). */
@Serializable
data class GameRules(
    @SerialName("max_errors") val maxErrors: Int,
    @SerialName("error_bonus") val errorBonus: Int,
    @SerialName("max_error_bonus") val maxErrorBonus: Int,
    @SerialName("hint_cost") val hintCost: Int,
    @SerialName("min_solved_points") val minSolvedPoints: Int,
    @SerialName("daily_multiplier") val dailyMultiplier: Int,
    /** R5-07 (D-52, `B-012`): BRT day from which the level follows the month's points; null on an older db. */
    @SerialName("monthly_level_from") val monthlyLevelFrom: String? = null,
    /** R6-10 (D-69, `B-018`): points for finishing the guided first game; null on a db without `F-020`. */
    @SerialName("welcome_bonus_points") val welcomeBonusPoints: Int? = null,
)

/** `game_rules.min_version_code` (`F-014`): the lowest `versionCode` allowed to play. */
@Serializable
data class MinVersion(@SerialName("min_version_code") val code: Int)

/** Row of `difficulty_points` (D-16). */
@Serializable
data class DifficultyPoints(
    val difficulty: String,
    @SerialName("base_points") val basePoints: Int,
)

/** Row of `streak_milestones` (R4-01, `F-009`): a won-daily streak of [days] adds [bonus]. */
@Serializable
data class StreakMilestone(val days: Int, val bonus: Int)

/** Everything the UI shows about rules; display only — the server computes scores and levels. */
data class GameConfig(
    val levels: List<LevelConfig>,
    val rules: GameRules,
    val difficulty: List<DifficultyPoints>,
    /** In day order; read for the scoring help (R5-04). */
    val milestones: List<StreakMilestone> = emptyList(),
)

/** Lenient decoding: new db columns never break an installed app. */
val ConfigJson = Json { ignoreUnknownKeys = true }
