package com.kal9941.forca

import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.language.AppLanguage.En
import com.kal9941.forca.ui.language.AppLanguage.Es
import com.kal9941.forca.ui.language.AppLanguage.Pt
import com.kal9941.forca.ui.language.number
import com.kal9941.forca.ui.screens.ranking.periodLabel
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/** R6-09 (D-61): numbers and dates follow the language on screen. */
class AppLanguageTest {
    private val today = LocalDate.of(2026, 12, 24)

    @Test
    fun numbers() {
        assertEquals("1.240", number(1240, Pt))
        assertEquals("1,240", number(1240, En))
        assertEquals("1,240", number(1240, Es))
    }

    @Test
    fun dailyLabels() {
        assertEquals("17/12", periodLabel(RankingKind.Daily, "2026-12-17", today, Pt))
        assertEquals("Dec 17", periodLabel(RankingKind.Daily, "2026-12-17", today, En))
        assertEquals("17/12", periodLabel(RankingKind.Daily, "2026-12-17", today, Es))
    }

    @Test
    fun weeklyLabels() {
        assertEquals("07/12 a 13/12", periodLabel(RankingKind.Weekly, "2026-12-07", today, Pt))
        assertEquals("Dec 7 – Dec 13", periodLabel(RankingKind.Weekly, "2026-12-07", today, En))
        assertEquals("07/12 al 13/12", periodLabel(RankingKind.Weekly, "2026-12-07", today, Es))
    }

    @Test
    fun monthlyLabels() {
        assertEquals("novembro de 2025", periodLabel(RankingKind.Monthly, "2025-11-01", today, Pt))
        assertEquals("November 2025", periodLabel(RankingKind.Monthly, "2025-11-01", today, En))
        assertEquals("noviembre de 2025", periodLabel(RankingKind.Monthly, "2025-11-01", today, Es))
        assertEquals("November", periodLabel(RankingKind.Monthly, "2026-11-01", today, En))
    }

    @Test
    fun unknownTagIsEnglish() {
        assertEquals(En, AppLanguage.of("fr"))
        assertEquals(Pt, AppLanguage.of("pt"))
    }
}
