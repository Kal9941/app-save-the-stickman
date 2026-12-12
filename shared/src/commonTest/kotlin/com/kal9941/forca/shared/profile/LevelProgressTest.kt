package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.config.ConfigFixtures.levels
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LevelProgressTest {
    @Test // Home mockup: "Nível 2 · 140 pts · Faltam 160 pts para o nível 3", bar at 20 %
    fun midLevelTwo() = assertEquals(LevelProgress(2, 140, 3, 300, 160, 0.2f), levelProgress(140, levels))

    @Test // Points mockup: 164 pts → "Faltam 136 pts"
    fun levelTwoAt164() = assertEquals(136, levelProgress(164, levels).missing)

    @Test
    fun exactThresholdStartsLevel() = assertEquals(3, levelProgress(300, levels).level)

    @Test
    fun topLevelHasNoNext() {
        val p = levelProgress(2000, levels)
        assertNull(p.nextLevel)
        assertNull(p.nextMinPoints)
        assertEquals(0, p.missing)
        assertEquals(1f, p.fraction)
    }

    @Test
    fun unsortedLevelsAreSorted() = assertEquals(2, levelProgress(140, levels.shuffled(Random(1))).level)

    @Test
    fun emptyLevelsIsLevelOne() = assertEquals(1, levelProgress(50, emptyList()).level)

    @Test
    fun zeroPointsStartsAtLevelOne() = assertEquals(LevelProgress(1, 0, 2, 100, 100, 0f), levelProgress(0, levels))
}
