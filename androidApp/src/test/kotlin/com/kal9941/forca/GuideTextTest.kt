package com.kal9941.forca

import com.kal9941.forca.shared.guide.GuideStep
import com.kal9941.forca.shared.ranking.MeView
import com.kal9941.forca.shared.ranking.RowView
import com.kal9941.forca.ui.screens.guide.guideRankingText
import com.kal9941.forca.ui.screens.guide.guideText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GuideTextTest {
    @Test
    fun everyStepHasItsText() {
        val texts = (GuideStep.entries - GuideStep.Won).map { step -> requireNotNull(guideText(step)) { "$step" } }
        assertEquals(texts.size, texts.toSet().size)
        assertNull(guideText(GuideStep.Won))
    }

    @Test // an account that has not scored today replays the guide: there is no row of its own to point at
    fun thisIsYouOnlyOverTheOwnRow() {
        assertEquals(R.string.guide_ranking_me, guideRankingText(MeView.Ranked(RowView(1, "ana", 1, 20))))
        assertEquals(R.string.guide_ranking_nickname, guideRankingText(MeView.NeedsNickname))
        assertEquals(R.string.guide_ranking_plain, guideRankingText(MeView.NotScored))
        assertEquals(R.string.guide_ranking_plain, guideRankingText(null))
    }
}
