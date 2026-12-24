package com.kal9941.forca

import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.language.AppLanguage.Pt
import com.kal9941.forca.ui.screens.ranking.levelResetOnTurn
import com.kal9941.forca.ui.screens.ranking.monthName
import com.kal9941.forca.ui.screens.ranking.nextPeriodLabel
import com.kal9941.forca.ui.screens.ranking.periodLabel
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/** R5-06 (D-45/D-46, mockups 46–48): period labels in pt-BR; the year only when it is not the current one. */
class RankingTextTest {
    private val today = LocalDate.of(2026, 12, 18)

    @Test
    fun monthNames() {
        assertEquals("janeiro", monthName(1, Pt))
        assertEquals("dezembro", monthName(12, Pt))
    }

    @Test
    fun monthlyLabel() {
        assertEquals("novembro", periodLabel(RankingKind.Monthly, "2026-11-01", today, Pt))
        assertEquals("dezembro de 2026", periodLabel(RankingKind.Monthly, "2026-12-01", LocalDate.of(2027, 1, 2), Pt))
    }

    @Test
    fun weeklyLabelIsMondayToSunday() {
        assertEquals("07/12 a 13/12", periodLabel(RankingKind.Weekly, "2026-12-07", today, Pt))
        assertEquals("28/12 a 03/01", periodLabel(RankingKind.Weekly, "2026-12-28", today, Pt))
    }

    @Test
    fun dailyLabel() {
        assertEquals("17/12", periodLabel(RankingKind.Daily, "2026-12-17", today, Pt))
    }

    @Test
    fun nextPeriodNamesTheCurrentOne() {
        assertEquals("dezembro", nextPeriodLabel(RankingKind.Monthly, "2026-11-01", today, Pt))
        assertEquals("janeiro", nextPeriodLabel(RankingKind.Monthly, "2026-12-01", LocalDate.of(2027, 1, 2), Pt))
    }

    @Test // R5-07 (D-52): the monthly card says the level restarted only when the new month is under the rule
    fun levelResetLineOnMonthlyTurns() {
        assertEquals(true, levelResetOnTurn(RankingKind.Monthly, "2026-12-01", "2027-01-01"))
        assertEquals(false, levelResetOnTurn(RankingKind.Monthly, "2026-11-01", "2027-01-01"))
        assertEquals(false, levelResetOnTurn(RankingKind.Weekly, "2027-01-04", "2027-01-01"))
        assertEquals(false, levelResetOnTurn(RankingKind.Monthly, "2027-01-01", null))
    }
}
