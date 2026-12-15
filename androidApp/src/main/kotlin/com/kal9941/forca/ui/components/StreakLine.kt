package com.kal9941.forca.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.DailyDims
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** The streak flame (R4 artboards 29/30), drawn here: the core icon set has none. Tinted by the caller. */
val StreakFlame: ImageVector = ImageVector.Builder("StreakFlame", 24.dp, 24.dp, 24f, 24f).apply {
    addPath(
        pathData = addPathNodes("M12 2c1 3.5 5 5.5 5 10.5A5 5 0 0 1 7 12.5c0-2 1-3.5 2-4.5.2 1.8 1.2 2.8 2.2 3C10.6 8 11 5 12 2z"),
        fill = SolidColor(Color.Black),
    )
}.build()

/** "Sequência de N dias" with the flame (R4-01); [tag] per screen. */
@Composable
fun StreakLine(days: Int, tag: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Icon(StreakFlame, contentDescription = null, tint = ForcaThemeExt.colors.points, modifier = Modifier.size(DailyDims.streakIcon))
        Text(
            pluralStringResource(R.plurals.streak_days, days, days),
            style = MaterialTheme.typography.labelLarge,
            color = ForcaThemeExt.colors.points,
            modifier = Modifier.testTag(tag),
        )
    }
}
