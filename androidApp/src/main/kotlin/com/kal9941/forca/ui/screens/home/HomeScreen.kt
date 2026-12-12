package com.kal9941.forca.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.kal9941.forca.R
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.ui.components.HangmanFigure
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.RuledPaper
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing
import androidx.compose.ui.unit.dp

/** Home (P0-02 artboard `Main`). [progress] null = still loading. */
@Composable
fun HomeScreen(progress: LevelProgress?, failed: Boolean, onRetry: () -> Unit, onPlay: () -> Unit, onPoints: () -> Unit) {
    RuledPaper {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.xxl, bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                HangmanFigure(partsLeft = 5, size = HeroSize, tag = "home_image_hangman")
                Text(
                    stringResource(R.string.app_name_display),
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("home_text_title"),
                )
                Text(
                    stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForcaThemeExt.colors.muted,
                    textAlign = TextAlign.Center,
                )
            }
            when {
                progress != null -> ProgressCard(progress, "home")
                failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "home_button_retry", Modifier.fillMaxWidth())
                else -> LoadingSection("home_loading")
            }
            Spacer(Modifier.weight(1f))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                // The game arrives with plan 2 (F-001); until then the button is shown disabled.
                PrimaryButton(stringResource(R.string.home_play), onPlay, "home_button_play", enabled = false)
                Text(
                    stringResource(R.string.home_play_soon),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForcaThemeExt.colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().testTag("home_text_play_soon"),
                )
                SecondaryButton(stringResource(R.string.home_points), onPoints, "home_button_points")
            }
            Text(
                stringResource(R.string.home_guest),
                style = MaterialTheme.typography.bodySmall,
                color = ForcaThemeExt.colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().testTag("home_text_guest"),
            )
        }
    }
}

private val HeroSize = 150.dp

/** Level, points and bar to the next level; shared by Home and Points (tag prefix differs). */
@Composable
fun ProgressCard(progress: LevelProgress, prefix: String, extra: String? = null) {
    StandardCard(tag = "${prefix}_card_progress") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(
                stringResource(R.string.level_n, progress.level),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag("${prefix}_text_level"),
            )
            Text(
                stringResource(R.string.points_n, progress.points),
                style = MaterialTheme.typography.labelMedium,
                color = ForcaThemeExt.colors.points,
                modifier = Modifier.testTag("${prefix}_text_points"),
            )
        }
        LinearProgressIndicator(
            progress = { progress.fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(Spacing.md)
                .clip(RoundedCornerShape(Spacing.sm))
                .testTag("${prefix}_progress_level"),
            trackColor = ForcaThemeExt.colors.track,
            drawStopIndicator = {},
            gapSize = 0.dp,
        )
        val missing = if (progress.nextLevel == null) {
            stringResource(R.string.level_max)
        } else {
            stringResource(R.string.level_missing, progress.missing, progress.nextLevel!!)
        }
        Text(
            if (extra == null) missing else "$missing · $extra",
            style = MaterialTheme.typography.bodySmall,
            color = ForcaThemeExt.colors.muted,
            modifier = Modifier.testTag("${prefix}_text_missing"),
        )
    }
}
