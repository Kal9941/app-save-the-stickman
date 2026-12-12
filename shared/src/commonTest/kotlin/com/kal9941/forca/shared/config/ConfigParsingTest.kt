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

    @Test
    fun difficultyDecodes() =
        assertEquals(ConfigFixtures.difficulty, ConfigJson.decodeFromString<List<DifficultyPoints>>(ConfigFixtures.DIFFICULTY_JSON))
}
