package com.kal9941.forca.shared.points

import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.points.LevelRowState.Current
import com.kal9941.forca.shared.points.LevelRowState.Done
import com.kal9941.forca.shared.points.LevelRowState.Locked
import com.kal9941.forca.shared.profile.Profile
import kotlin.test.Test
import kotlin.test.assertEquals

class PointsRowsTest {
    @Test
    fun levelTwoMarksRows() = assertEquals(
        listOf(Done, Current, Locked, Locked, Locked),
        pointsRows(Profile(164, 2), ConfigFixtures.config).map { it.state },
    )

    @Test
    fun vaguerHintsFromLevelFour() = assertEquals(
        listOf(false, false, false, true, true),
        pointsRows(Profile(0, 1), ConfigFixtures.config).map { it.vaguerHints },
    )

    @Test
    fun rowsAreSortedByThreshold() = assertEquals(
        listOf(1, 2, 3, 4, 5),
        pointsRows(Profile(0, 1), ConfigFixtures.config.copy(levels = ConfigFixtures.levels.reversed())).map { it.level },
    )

    @Test
    fun rowCarriesMix() = assertEquals(
        LevelRow(2, 100, 50, 40, 10, vaguerHints = false, state = Current),
        pointsRows(Profile(164, 2), ConfigFixtures.config)[1],
    )
}
