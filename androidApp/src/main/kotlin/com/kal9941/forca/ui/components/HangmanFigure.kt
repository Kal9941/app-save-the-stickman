package com.kal9941.forca.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.ForcaThemeExt

/**
 * Pencil stickman (D-07): starts whole and loses one part per wrong guess; erased parts stay as a
 * dashed ghost (P0-02). Part order of erasing: right leg, left leg, arms, body, head.
 * The remaining count is exposed in the content description for assertions ([R-SELECTOR]).
 */
@Composable
fun HangmanFigure(partsLeft: Int, size: Dp, tag: String, modifier: Modifier = Modifier) {
    val left = partsLeft.coerceIn(0, 5)
    val ink = MaterialTheme.colorScheme.onBackground
    val ghost = ForcaThemeExt.colors.muted.copy(alpha = 0.55f)
    val description = pluralStringResource(R.plurals.hangman_parts_left, left, left)
    Canvas(
        modifier
            .size(size, size * 1.2f)
            .testTag(tag)
            .semantics { contentDescription = description },
    ) {
        val w = this.size.width
        val h = this.size.height
        val thick = w * 0.035f
        val thin = w * 0.028f
        // Gallows, always drawn.
        val gallows = Stroke(width = thick, cap = StrokeCap.Round)
        drawLine(ink, Offset(w * 0.15f, h * 0.95f), Offset(w * 0.6f, h * 0.95f), gallows.width, StrokeCap.Round)
        drawLine(ink, Offset(w * 0.25f, h * 0.95f), Offset(w * 0.25f, h * 0.06f), gallows.width, StrokeCap.Round)
        drawLine(ink, Offset(w * 0.25f, h * 0.06f), Offset(w * 0.68f, h * 0.06f), gallows.width, StrokeCap.Round)
        drawLine(ink, Offset(w * 0.68f, h * 0.06f), Offset(w * 0.68f, h * 0.18f), gallows.width, StrokeCap.Round)

        val cx = w * 0.68f
        val headR = w * 0.1f
        val headCy = h * 0.18f + headR
        val neck = headCy + headR
        val hip = h * 0.62f
        val shoulder = neck + h * 0.06f
        // index = order of drawing: head, body, arms, left leg, right leg; erased from the end.
        val parts: List<DrawScope.(Boolean) -> Unit> = listOf(
            { erased -> drawCircle(if (erased) ghost else ink, headR, Offset(cx, headCy), style = stroke(thin, erased)) },
            { erased -> part(erased, ink, ghost, thin, Offset(cx, neck), Offset(cx, hip)) },
            { erased ->
                part(erased, ink, ghost, thin, Offset(cx, shoulder), Offset(cx - w * 0.13f, shoulder + h * 0.1f))
                part(erased, ink, ghost, thin, Offset(cx, shoulder), Offset(cx + w * 0.13f, shoulder + h * 0.1f))
            },
            { erased -> part(erased, ink, ghost, thin, Offset(cx, hip), Offset(cx - w * 0.11f, hip + h * 0.17f)) },
            { erased -> part(erased, ink, ghost, thin, Offset(cx, hip), Offset(cx + w * 0.11f, hip + h * 0.17f)) },
        )
        parts.forEachIndexed { index, draw -> draw(index >= left) }
    }
}

private fun stroke(width: Float, erased: Boolean) = Stroke(
    width = width,
    cap = StrokeCap.Round,
    pathEffect = if (erased) PathEffect.dashPathEffect(floatArrayOf(width * 1.6f, width * 1.6f)) else null,
)

private fun DrawScope.part(
    erased: Boolean,
    ink: androidx.compose.ui.graphics.Color,
    ghost: androidx.compose.ui.graphics.Color,
    width: Float,
    from: Offset,
    to: Offset,
) {
    drawLine(
        color = if (erased) ghost else ink,
        start = from,
        end = to,
        strokeWidth = width,
        cap = StrokeCap.Round,
        pathEffect = if (erased) PathEffect.dashPathEffect(floatArrayOf(width * 1.6f, width * 1.6f)) else null,
    )
}
