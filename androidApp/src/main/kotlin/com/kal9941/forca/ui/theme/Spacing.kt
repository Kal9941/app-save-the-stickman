package com.kal9941.forca.ui.theme

import androidx.compose.ui.unit.dp

/** The only source of margins and paddings ([R-UISTD]). */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screenTop = 56.dp
    val ruledLine = 32.dp
}

/** Button and card dimensions ([R-UISTD] §13). */
object Buttons {
    val height = 54.dp
    val heightHero = 56.dp
    val compact = 48.dp
    val radius = 16.dp
    val cardRadius = 18.dp
    val border = 2.dp
    val shadowOffset = 4.dp
}

/** Home word-of-the-day card dimensions (R2 artboard 15). */
object DailyDims {
    val actionWidth = 132.dp
    val minHeight = 64.dp
    val icon = 28.dp
    val streakIcon = 20.dp
    val dashOn = 6.dp
    val dashOff = 4.dp
}

/** Game screen dimensions (artboard Game): keys ≥ 48 dp touch target. */
object GameDims {
    val keyHeight = 50.dp
    val keyRadius = 12.dp
    val keyGap = 6.dp
    val slotMax = 36.dp
    val slotHeight = 48.dp
    val slotUnderline = 4.dp
    val lifeDot = 12.dp
    val hangman = 150.dp
}

/** Guided first game (R6-10, mockups 82-88). */
object GuideDims {
    val arrow = 48.dp
    val arrowSwing = 10.dp
    val arrowJump = 22.dp
    val balloonMin = 152.dp
    val introFigure = 230.dp
    val smallFigure = 120.dp
}
