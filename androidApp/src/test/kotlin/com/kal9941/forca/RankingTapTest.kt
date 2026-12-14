package com.kal9941.forca

import com.kal9941.forca.shared.home.HomeState
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.ui.screens.home.RankingTap
import com.kal9941.forca.ui.screens.home.rankingTap
import kotlin.test.Test
import kotlin.test.assertEquals

/** "Ver ranking": only a known session decides; a failed Home must not offer login to a signed-in player. */
class RankingTapTest {
    private val progress = LevelProgress(2, 140, 3, 300, 160, 0.4f)

    @Test
    fun decidesByKnownSession() {
        assertEquals(RankingTap.Open, rankingTap(HomeState.Ready(progress, isGuest = false)))
        assertEquals(RankingTap.Login, rankingTap(HomeState.Ready(progress, isGuest = true)))
        assertEquals(RankingTap.None, rankingTap(HomeState.Offline))
        assertEquals(RankingTap.None, rankingTap(HomeState.Loading))
    }
}
