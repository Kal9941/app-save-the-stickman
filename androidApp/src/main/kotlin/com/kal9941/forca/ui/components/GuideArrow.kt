package com.kal9941.forca.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.GuideDims
import kotlin.math.roundToInt

/** Where the arrow points: from above a key, from the left of a button, from under a button. */
enum class ArrowPoint(internal val degrees: Float, internal val dx: Int, internal val dy: Int) {
    Down(0f, 0, 1), Up(180f, 0, -1), Right(-90f, 1, 0)
}

/**
 * The guided game's arrow (R6-10): moves back and forth next to [target] (bounds inside the parent), still when the
 * phone's animations are off, and jumps once each time [nudges] grows. It never catches touches and says nothing to
 * the screen reader: the balloon's text does.
 */
@Composable
fun GuideArrow(target: Rect, point: ArrowPoint, nudges: Int, tag: String, modifier: Modifier = Modifier) {
    val fill = ForcaThemeExt.colors.guideArrow
    val outline = ForcaThemeExt.colors.guideArrowOutline
    val swing = if (reducedMotion()) {
        null
    } else {
        rememberInfiniteTransition(label = "guideArrow").animateFloat(
            0f, 1f, infiniteRepeatable(tween(SWING_MS, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "swing",
        )
    }
    val jump = remember { Animatable(0f) }
    val first = remember { nudges }
    val latest by rememberUpdatedState(nudges)
    LaunchedEffect(nudges) {
        if (latest == first) return@LaunchedEffect
        jump.animateTo(1f, tween(JUMP_MS))
        jump.animateTo(0f, tween(JUMP_MS))
    }
    Canvas(
        modifier
            .offset {
                val side = GuideDims.arrow.toPx()
                val away = GuideDims.arrowSwing.toPx() * (swing?.value ?: 0f) + GuideDims.arrowJump.toPx() * jump.value
                val x = if (point == ArrowPoint.Right) target.left - side else target.center.x - side / 2
                val y = when (point) {
                    ArrowPoint.Down -> target.top - side
                    ArrowPoint.Up -> target.bottom
                    ArrowPoint.Right -> target.center.y - side / 2
                }
                IntOffset((x - point.dx * away).roundToInt(), (y - point.dy * away).roundToInt())
            }
            .size(GuideDims.arrow)
            .testTag(tag),
    ) {
        val u = size.width / 48f
        val path = Path().apply {
            moveTo(17 * u, 3 * u)
            lineTo(31 * u, 3 * u); lineTo(31 * u, 23 * u); lineTo(43 * u, 23 * u)
            lineTo(24 * u, 45 * u); lineTo(5 * u, 23 * u); lineTo(17 * u, 23 * u)
            close()
        }
        rotate(point.degrees) {
            drawPath(path, fill)
            drawPath(path, outline, style = Stroke(3 * u, join = StrokeJoin.Round))
        }
    }
}

private const val SWING_MS = 450
private const val JUMP_MS = 140
