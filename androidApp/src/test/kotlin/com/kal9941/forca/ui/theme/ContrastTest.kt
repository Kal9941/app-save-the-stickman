package com.kal9941.forca.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertTrue

/** [R-UISTD]: text never under 4.5:1 on its background, in both themes (P0-02 palette). */
class ContrastTest {
    private fun assertAA(fg: Color, bg: Color) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(ratio >= 4.5, "contrast $ratio < 4.5 for $fg on $bg")
    }

    @Test
    fun lightTextPairsPassAA() {
        assertAA(Ink, Paper)
        assertAA(Muted, Paper)
        assertAA(Points, Surface)
        assertAA(SecondaryText, Surface) // ranking row without a nickname (R6-08)
        assertAA(Color.White, Primary)
    }

    @Test
    fun darkTextPairsPassAA() {
        assertAA(InkDark, PaperDark)
        assertAA(MutedDark, PaperDark)
        assertAA(MutedDark, SurfaceDark)
        assertAA(PointsTextDark, PointsContainerDark)
        assertAA(PaperDark, PrimaryDark)
        assertAA(PaperDark, ErrorDark)
    }

    @Test
    fun blackOnWhiteIsTwentyOne() {
        assertTrue(contrastRatio(Color.Black, Color.White) in 20.99..21.01)
    }

    @Test // phone check: an empty progress bar must still show its track on the dark card
    fun darkTrackVisibleOnCard() {
        assertTrue(contrastRatio(TrackDark, SurfaceDark) >= 1.5, "track ${contrastRatio(TrackDark, SurfaceDark)}")
        assertTrue(contrastRatio(PrimaryDark, TrackDark) >= 3.0, "fill ${contrastRatio(PrimaryDark, TrackDark)}")
    }

    @Test // R6-10: the arrow stands out by its outline in light and by its fill in dark
    fun guideArrowVisible() {
        assertTrue(contrastRatio(GuideArrowFill, Ink) >= 3.0, "light fill ${contrastRatio(GuideArrowFill, Ink)}")
        for (bg in listOf(Paper, Surface, CurrentTint)) assertTrue(contrastRatio(Ink, bg) >= 3.0, "light outline on $bg")
        for (bg in listOf(PaperDark, SurfaceDark)) assertTrue(contrastRatio(GuideArrowFill, bg) >= 3.0, "dark fill on $bg")
    }

    @Test // plan 2: used keys stay legible; a hit reads as text
    fun keyColorsReadable() {
        assertTrue(contrastRatio(KeyHitText, KeyHitContainer) >= 4.5, "hit light")
        assertTrue(contrastRatio(SuccessTextDark, SuccessContainerDark) >= 4.5, "hit dark")
        assertTrue(contrastRatio(KeyMissText, KeyMissContainer) >= 3.0, "miss light ${contrastRatio(KeyMissText, KeyMissContainer)}")
        assertTrue(contrastRatio(KeyMissTextDark, KeyMissContainerDark) >= 3.0, "miss dark ${contrastRatio(KeyMissTextDark, KeyMissContainerDark)}")
    }
}
