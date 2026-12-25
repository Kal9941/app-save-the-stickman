package com.kal9941.forca.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Brand colors Material 3 has no slot for. */
@Immutable
data class ForcaColors(
    val ruled: Color,
    val muted: Color,
    val points: Color,
    val pointsContainer: Color,
    val success: Color,
    val successContainer: Color,
    val track: Color,
    val currentTint: Color,
    val cardShadow: Color,
    val keyBorder: Color,
    val keyHitContainer: Color,
    val keyHitText: Color,
    val keyHitBorder: Color,
    val keyMissContainer: Color,
    val keyMissText: Color,
    val keyMissBorder: Color,
    /** Word-of-the-day card and ×2 badge background; text on it uses [points]. */
    val dailyContainer: Color,
    /** Arrow of the guided first game (R6-10). */
    val guideArrow: Color,
    val guideArrowOutline: Color,
)

private val LightForca = ForcaColors(
    Ruled, Muted, Points, Surface, Success, Surface, Track, CurrentTint, Ink,
    keyBorder = Ink, keyHitContainer = KeyHitContainer, keyHitText = KeyHitText, keyHitBorder = Success,
    keyMissContainer = KeyMissContainer, keyMissText = KeyMissText, keyMissBorder = KeyMissBorder,
    dailyContainer = DailyContainer, guideArrow = GuideArrowFill, guideArrowOutline = Ink,
)
private val DarkForca = ForcaColors(
    RuledDark, MutedDark, PointsTextDark, PointsContainerDark, SuccessTextDark, SuccessContainerDark,
    TrackDark, SurfaceDark, OutlineDark,
    keyBorder = OutlineDark, keyHitContainer = SuccessContainerDark, keyHitText = SuccessTextDark,
    keyHitBorder = SuccessBorderDark, keyMissContainer = KeyMissContainerDark, keyMissText = KeyMissTextDark,
    keyMissBorder = KeyMissBorderDark,
    dailyContainer = PointsContainerDark, guideArrow = GuideArrowFill, guideArrowOutline = PaperDark,
)

val LocalForcaColors = staticCompositionLocalOf { LightForca }

private val LightScheme = lightColorScheme(
    primary = Primary, onPrimary = Surface, background = Paper, onBackground = Ink,
    surface = Surface, onSurface = Ink, onSurfaceVariant = SecondaryText, outline = Ink,
    outlineVariant = BorderLight, error = Error, onError = Surface,
)

private val DarkScheme = darkColorScheme(
    primary = PrimaryDark, onPrimary = PaperDark, background = PaperDark, onBackground = InkDark,
    surface = SurfaceDark, onSurface = InkDark, onSurfaceVariant = MutedDark, outline = MutedDark,
    outlineVariant = OutlineDark, error = ErrorDark, onError = PaperDark,
)

@Composable
fun ForcaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalForcaColors provides if (darkTheme) DarkForca else LightForca) {
        val scheme = if (darkTheme) DarkScheme else LightScheme
        MaterialTheme(colorScheme = scheme, typography = ForcaTypography) {
            // Screens draw on RuledPaper, not a Surface: provide the ink color so a Text without an
            // explicit color is never the platform default black (invisible in dark theme).
            CompositionLocalProvider(LocalContentColor provides scheme.onBackground) { ScaledToScreen(content) }
        }
    }
}

/** Shortcut: `ForcaTheme.colors.points`. */
object ForcaThemeExt {
    val colors: ForcaColors @Composable get() = LocalForcaColors.current
}
