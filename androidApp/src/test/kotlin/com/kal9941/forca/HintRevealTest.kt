package com.kal9941.forca

import com.kal9941.forca.ui.screens.game.revealHintCardEnd
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Q-003: a new hint (and "Sem mais dicas" after the last one) opens below the fold on short screens
class HintRevealTest {
    @Test
    fun aNewHintScrollsToTheCardEnd() = assertTrue(revealHintCardEnd(previous = 2, shown = 3))

    @Test
    fun aGameResumedWithHintsShowsThem() = assertTrue(revealHintCardEnd(previous = null, shown = 2))

    @Test
    fun noHintNoScroll() {
        assertFalse(revealHintCardEnd(previous = null, shown = 0))
        assertFalse(revealHintCardEnd(previous = 2, shown = 2))
    }
}
