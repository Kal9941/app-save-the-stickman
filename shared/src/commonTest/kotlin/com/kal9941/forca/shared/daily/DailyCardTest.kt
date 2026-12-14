package com.kal9941.forca.shared.daily

import kotlin.test.Test
import kotlin.test.assertEquals

class DailyCardTest {
    @Test
    fun available() = assertEquals(DailyCardState.Available, DailyStatus("available").toCard())

    @Test
    fun unavailable() = assertEquals(DailyCardState.Unavailable, DailyStatus("unavailable").toCard())

    @Test
    fun inProgressCarriesErrorsLeft() =
        assertEquals(DailyCardState.InProgress(3), DailyStatus("in_progress", gameId = 9, errorsLeft = 3).toCard())

    @Test
    fun doneWonWithPosition() = assertEquals(
        DailyCardState.Done(won = true, word = "LIMÃO", points = 52, position = 3),
        DailyStatus("done", 9, 4, true, 52, 3, "LIMÃO").toCard(),
    )

    @Test
    fun doneLostHasNoPosition() = assertEquals(
        DailyCardState.Done(won = false, word = "LIMÃO", points = 0, position = null),
        DailyStatus("done", 9, 0, false, 0, null, "LIMÃO").toCard(),
    )

    @Test
    fun unknownStateIsUnavailable() = assertEquals(DailyCardState.Unavailable, DailyStatus("later").toCard())

    @Test
    fun placeRankedWhenWonWithPosition() =
        assertEquals(DailyPlace.Ranked(3), DailyStatus("done", 9, 4, true, 52, 3, "LIMÃO").place())

    @Test
    fun placeNeedsNicknameWhenWonWithoutPosition() =
        assertEquals(DailyPlace.NeedsNickname, DailyStatus("done", 9, 4, true, 52, null, "LIMÃO").place())

    @Test
    fun placeNotScoredWhenLost() =
        assertEquals(DailyPlace.NotScored, DailyStatus("done", 9, 0, false, 0, null, "LIMÃO").place())

    @Test
    fun placeUnknownWhenNotDone() = assertEquals(null, DailyStatus("in_progress", 9, 3).place())
}
