package com.kal9941.forca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.GameDims

/** Errors left as dots (artboard Game): [max] dots, the first [left] filled with ink. */
@Composable
fun LivesRow(left: Int, max: Int, tag: String, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onBackground
    Row(modifier.testTag(tag), horizontalArrangement = Arrangement.spacedBy(GameDims.keyGap)) {
        repeat(max) { i ->
            Box(
                Modifier
                    .size(GameDims.lifeDot)
                    .background(if (i < left) ink else Color.Transparent, CircleShape)
                    .border(Buttons.border, ink, CircleShape),
            )
        }
    }
}
