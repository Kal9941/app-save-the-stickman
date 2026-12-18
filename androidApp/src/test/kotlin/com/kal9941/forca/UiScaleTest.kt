package com.kal9941.forca

import com.kal9941.forca.ui.theme.BASE_HEIGHT_DP
import com.kal9941.forca.ui.theme.BASE_WIDTH_DP
import com.kal9941.forca.ui.theme.uiDensity
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * D-54 (operator, 2026-12-18): the UI scales like a picture fitted to the screen (base: the operator's Xiaomi,
 * 1220×2712 px at 520 dpi), so every element keeps its size and place and nothing scrolls; system font capped at 130%.
 */
class UiScaleTest {
    private fun eq(expected: Float, actual: Float) = assertEquals(expected, actual, 0.001f)

    @Test
    fun baseScreenKeepsTheSystemDensity() {
        eq(3.25f, uiDensity(1220, 2712, 3.25f, 1f).density)
    }

    @Test
    fun widerPhoneScalesByWidth() {
        // 1080×2600 px: taller than the base, so the width decides
        eq(1080f / BASE_WIDTH_DP, uiDensity(1080, 2600, 2.625f, 1f).density)
    }

    @Test
    fun shorterPhoneScalesByHeight() {
        // 16:9, 1080×1920 px: by width the Home would scroll; the height decides
        eq(1920f / BASE_HEIGHT_DP, uiDensity(1080, 1920, 2.625f, 1f).density)
    }

    @Test
    fun narrowPhoneScalesDown() {
        // 720×1520 px at 320 dpi (19:9): the height decides
        eq(1520f / BASE_HEIGHT_DP, uiDensity(720, 1520, 2f, 1f).density)
    }

    @Test
    fun scaleIsClampedOnTabletsAndTinyScreens() {
        eq(2f * 1.3f, uiDensity(1600, 2560, 2f, 1f).density) // 800 dp tablet: at most 130%
        eq(2f * 0.8f, uiDensity(500, 1100, 2f, 1f).density) // 250 dp: at least 80%
    }

    @Test
    fun systemFontFollowedUpTo130Percent() {
        eq(1.15f, uiDensity(1220, 2712, 3.25f, 1.15f).fontScale)
        eq(1.3f, uiDensity(1220, 2712, 3.25f, 2f).fontScale)
        eq(0.85f, uiDensity(1220, 2712, 3.25f, 0.85f).fontScale)
    }

    @Test // the window size can be 0 before the first layout: keep the system density, no 80% flash
    fun unknownSizeKeepsTheSystemDensity() {
        eq(2.625f, uiDensity(0, 0, 2.625f, 1f).density)
    }
}
