package com.kal9941.forca.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** "Treino · sem pontos" pill (R3 artboards 26–28), on the practice Game and Result; [tag] per screen. */
@Composable
fun PracticeBadge(tag: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = ForcaThemeExt.colors.currentTint,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.primary),
        modifier = modifier,
    ) {
        Text(
            stringResource(R.string.practice_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs).testTag(tag),
        )
    }
}
