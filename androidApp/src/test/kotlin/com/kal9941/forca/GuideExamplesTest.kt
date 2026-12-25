package com.kal9941.forca

import com.kal9941.forca.shared.ranking.MeView
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.screens.guide.exampleHistory
import com.kal9941.forca.ui.screens.guide.exampleRanking
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GuideExamplesTest {
    private val view = exampleRanking(points = 20, player = { "p$it" }, me = "Me")

    @Test
    fun thePlayerIsLastWithTheBonus() {
        val me = (view.me as MeView.Ranked).row
        assertEquals(RankingKind.Daily, view.kind)
        assertEquals((1..5).toList(), view.rows.map { it.position })
        assertEquals(listOf(90, 75, 60, 45, 30), view.rows.map { it.points })
        assertEquals(6, me.position)
        assertEquals(20, me.points)
        assertEquals("Me", me.nickname)
    }

    @Test // invented rows: nobody to report or hide
    fun nobodyCanBeReported() = assertTrue(view.rows.all { it.ref == null && it.nickname == "p${it.position}" })

    @Test
    fun historyShowsThreeClosedDays() {
        val h = exampleHistory(LocalDate.of(2027, 1, 2))
        assertEquals(listOf("2027-01-01", "2026-12-31", "2026-12-30"), h.rows.map { it.periodStart })
        assertEquals(h.rows.minBy { it.position }, h.best)
    }
}
