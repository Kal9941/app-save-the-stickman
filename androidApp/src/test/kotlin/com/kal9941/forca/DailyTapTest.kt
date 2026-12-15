package com.kal9941.forca

import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.ui.screens.home.DailyTap
import com.kal9941.forca.ui.screens.home.dailyTap
import kotlin.test.Test
import kotlin.test.assertEquals

/** Word-of-the-day card tap: login for a guest, the daily game when there is one to open, nothing otherwise. */
class DailyTapTest {
    private val progress = LevelProgress(2, 140, 3, 300, 160, 0.4f)
    private fun signed(card: DailyCardState) = HomeState.Ready(progress, isGuest = false, daily = card)

    @Test
    fun guestGetsLogin() = assertEquals(DailyTap.Login, dailyTap(HomeState.Ready(progress, isGuest = true)))

    @Test
    fun playableStatesOpenTheDailyGame() {
        assertEquals(DailyTap.Play, dailyTap(signed(DailyCardState.Available())))
        assertEquals(DailyTap.Play, dailyTap(signed(DailyCardState.InProgress(3))))
        // done: start_daily returns the finished game, which opens its result (Review Focus 2)
        assertEquals(DailyTap.Play, dailyTap(signed(DailyCardState.Done(true, "LIMÃO", 52, 3))))
    }

    @Test
    fun nothingToOpen() {
        assertEquals(DailyTap.None, dailyTap(signed(DailyCardState.Unavailable)))
        assertEquals(DailyTap.None, dailyTap(signed(DailyCardState.Failed)))
        assertEquals(DailyTap.None, dailyTap(HomeState.Loading))
        assertEquals(DailyTap.None, dailyTap(HomeState.Offline))
    }
}
