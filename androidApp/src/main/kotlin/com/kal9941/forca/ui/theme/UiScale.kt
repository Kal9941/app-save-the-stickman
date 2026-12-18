package com.kal9941.forca.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Screen the layouts were approved on (operator's Xiaomi, 1220×2712 px at 520 dpi): there 1 dp stays 1 dp. */
const val BASE_WIDTH_DP = 1220f / 3.25f // 375.4 dp
const val BASE_HEIGHT_DP = 2712f / 3.25f // 834.5 dp (whole window, edge to edge)
private const val MIN_SCALE = 0.8f
private const val MAX_SCALE = 1.3f
private const val MAX_FONT_SCALE = 1.3f

data class UiDensity(val density: Float, val fontScale: Float)

/**
 * D-54: every phone shows the same layout scaled like a picture fitted to the screen — a dp is the smaller of
 * [widthPx] / [BASE_WIDTH_DP] and [heightPx] / [BASE_HEIGHT_DP] px (a shorter screen shrinks instead of scrolling),
 * kept within 80–130% of the system's own dp (tablets do not blow up, tiny screens stay usable). The system font
 * size is followed up to 130% (accessibility, without breaking the layout; a big font may still scroll).
 */
fun uiDensity(widthPx: Int, heightPx: Int, systemDensity: Float, systemFontScale: Float): UiDensity {
    val fit = minOf(widthPx / BASE_WIDTH_DP, heightPx / BASE_HEIGHT_DP) / systemDensity
    val scale = if (widthPx <= 0 || heightPx <= 0) 1f else fit.coerceIn(MIN_SCALE, MAX_SCALE)
    return UiDensity(systemDensity * scale, systemFontScale.coerceAtMost(MAX_FONT_SCALE))
}

/** Provides the screen-fitted [Density] to everything below (dialogs and sheets inherit it). */
@Composable
fun ScaledToScreen(content: @Composable () -> Unit) {
    val system = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    val ui = uiDensity(size.width, size.height, system.density, system.fontScale)
    CompositionLocalProvider(LocalDensity provides Density(ui.density, ui.fontScale), content = content)
}
