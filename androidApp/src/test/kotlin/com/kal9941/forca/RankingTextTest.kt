package com.kal9941.forca

import com.kal9941.forca.ui.screens.ranking.DetailWords
import com.kal9941.forca.ui.screens.ranking.dailyDetail
import kotlin.test.Test
import kotlin.test.assertEquals

/** Daily row detail: singular only for exactly 1 (B-004); the time only when it breaks a tie. */
class RankingTextTest {
    private val words = DetailWords("%1\$d erro", "%1\$d erros", "%1\$d dica", "%1\$d dicas")

    @Test
    fun pluralsAndTime() {
        assertEquals("0 erros · 0 dicas · 07:12", dailyDetail(0, 0, "07:12", words))
        assertEquals("1 erro · 1 dica", dailyDetail(1, 1, null, words))
        assertEquals("2 erros · 0 dicas", dailyDetail(2, 0, null, words))
    }
}
