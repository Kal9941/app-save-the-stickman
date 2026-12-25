package com.kal9941.forca.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

// Brand palette from the approved mockups (P0-02). The only place raw colors live ([R-UISTD]).

// Light
val Paper = Color(0xFFF6F3EA)
val Ruled = Color(0xFFE3E8F3)
val Ink = Color(0xFF1B2A4A)
val Muted = Color(0xFF5B6478)
val SecondaryText = Color(0xFF4A5468)
val Surface = Color(0xFFFFFFFF)
val Track = Color(0xFFE6EAF3)
val Primary = Color(0xFF2F5BD3)
val Points = Color(0xFFA2480A)
/** Word-of-the-day highlight (R2 artboards 15/16): warm tint behind the ×2 card and badge. */
val DailyContainer = Color(0xFFFFF4E8)
val Success = Color(0xFF1E7B4C)
val Error = Color(0xFFB3261E)
val CurrentTint = Color(0xFFEAF0FF)
val BorderLight = Color(0xFFD5DAE5)

// Game keys (artboard Game): hit = green, miss = greyed and struck through
val KeyHitContainer = Color(0xFFDDF1E5)
val KeyHitText = Color(0xFF14593A)
val KeyMissContainer = Color(0xFFECEEF3)
val KeyMissText = Color(0xFF6B7389)
val KeyMissBorder = Color(0xFFC3C9D6)

/** The guided game's arrow (R6-10, mockups 83-87), both themes; outlined in ink on light, in the paper color on dark. */
val GuideArrowFill = Color(0xFFE8731A)

// Dark
val PaperDark = Color(0xFF121726)
val RuledDark = Color(0xFF1B2236)
val InkDark = Color(0xFFE9ECF5)
val MutedDark = Color(0xFFA3AAC0)
val SurfaceDark = Color(0xFF1C2236)
/** Progress track on dark cards (created: RuledDark vanished on SurfaceDark on the phone). */
val TrackDark = Color(0xFF3A4563)
val OutlineDark = Color(0xFF5A6380)
val PointsTextDark = Color(0xFFFFC796)
val PointsContainerDark = Color(0xFF3A2614)
val SuccessTextDark = Color(0xFF8FE0B4)
val SuccessContainerDark = Color(0xFF123A28)
val SuccessBorderDark = Color(0xFF3FA372)
val PrimaryDark = Color(0xFF8EA8F0)
val ErrorDark = Color(0xFFF2B8B5)

// Game keys (artboard GameDark)
val KeyMissContainerDark = Color(0xFF171C2C)
val KeyMissTextDark = Color(0xFF7D869E)
val KeyMissBorderDark = Color(0xFF2C3348)

private fun channel(c: Float): Double =
    if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

private fun luminance(c: Color): Double =
    0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

/** WCAG 2.x contrast ratio between two opaque colors (1.0–21.0). */
fun contrastRatio(fg: Color, bg: Color): Double {
    val a = luminance(fg)
    val b = luminance(bg)
    return (max(a, b) + 0.05) / (min(a, b) + 0.05)
}
