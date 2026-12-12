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
)

/** Row of `difficulty_points` (D-16). */
@Serializable
data class DifficultyPoints(
    val difficulty: String,
    @SerialName("base_points") val basePoints: Int,
)

/** Everything the UI shows about rules; display only — the server computes scores and levels. */
data class GameConfig(
    val levels: List<LevelConfig>,
    val rules: GameRules,
    val difficulty: List<DifficultyPoints>,
)

/** Lenient decoding: new db columns never break an installed app. */
val ConfigJson = Json { ignoreUnknownKeys = true }
