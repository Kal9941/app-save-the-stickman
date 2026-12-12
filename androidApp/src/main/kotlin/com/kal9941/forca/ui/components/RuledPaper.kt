package com.kal9941.forca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Notebook background: paper color with a 1 dp ruled line every 32 dp (P0-02). */
@Composable
fun RuledPaper(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val line = ForcaThemeExt.colors.ruled
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                val step = Spacing.ruledLine.toPx()
                val stroke = 1.dp.toPx()
                var y = step - stroke
                while (y < size.height) {
                    drawLine(line, Offset(0f, y), Offset(size.width, y), stroke)
                    y += step
                }
            },
        content = content,
    )
}
