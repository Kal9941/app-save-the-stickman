package com.kal9941.forca.shared.config

import kotlin.test.Test
import kotlin.test.assertEquals

class ConfigParsingTest {
    @Test
    fun levelsDecodeFromDbColumns() =
        assertEquals(ConfigFixtures.levels, ConfigJson.decodeFromString<List<LevelConfig>>(ConfigFixtures.LEVELS_JSON))

    @Test
    fun rulesDecodeFromSingleRow() =
        assertEquals(listOf(ConfigFixtures.rules), ConfigJson.decodeFromString<List<GameRules>>(ConfigFixtures.RULES_JSON))

    @Test // R6-10: a db without `F-020` has no such column, and the guide stays hidden
    fun welcomeBonusIsOptional() {
        fun decode(json: String) = ConfigJson.decodeFromString<List<GameRules>>(json).single().welcomeBonusPoints
        assertEquals(null, decode(ConfigFixtures.RULES_JSON))
        assertEquals(20, decode(ConfigFixtures.RULES_JSON.replace("\"max_errors\"", "\"welcome_bonus_points\":20,\"max_errors\"")))
    }

    @Test
    fun difficultyDecodes() =
        assertEquals(ConfigFixtures.difficulty, ConfigJson.decodeFromString<List<DifficultyPoints>>(ConfigFixtures.DIFFICULTY_JSON))
}
