package com.kal9941.forca.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.kal9941.forca.ui.theme.Buttons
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
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.ui.components.GoogleButton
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
import androidx.compose.ui.unit.sp

/**
 * Home (P0-02 artboard `Main`; R2 artboards 11 guest / 14 signed in). [progress] null = still loading.
 * [isGuest] shows "Entrar com Google" and the guest footer. The gear (top right, R2 artboard 22) opens
 * Settings, the only place that shows the signed-in account.
 */
@Composable
fun HomeScreen(
    progress: LevelProgress?,
    failed: Boolean,
    onRetry: () -> Unit,
    onPlay: () -> Unit,
    onPoints: () -> Unit,
    isGuest: Boolean = true,
    googleBusy: Boolean = false,
    onLogin: () -> Unit = {},
    onSettings: () -> Unit = {},
    nickname: String? = null,
    onNickname: () -> Unit = {},
    onRanking: () -> Unit = {},
    daily: DailyCardState? = null,
    onDaily: () -> Unit = {},
    onDailyRetry: () -> Unit = {},
    onDailyNickname: () -> Unit = {},
) {
    RuledPaper {
        Box(Modifier.fillMaxSize()) {
            // scrolls on short screens or large fonts (the daily card made Home taller); on a tall screen the
            // min height keeps the guest/nickname line at the bottom (SpaceBetween)
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.xxl, bottom = Spacing.xxl),
                // two groups: the free space goes between them only, so no spacedBy gap is spent around an empty
                // spacer (a 3-line daily card made the Home scroll on a 2712 px phone, operator 2026-12-18)
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xl)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    HangmanFigure(partsLeft = 5, size = HeroSize, tag = "home_image_hangman")
                    Text(
                        stringResource(R.string.app_name_display),
                        style = MaterialTheme.typography.displayMedium,
                        // the English and Spanish names are longer: one line in every language
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(28.sp, MaterialTheme.typography.displayMedium.fontSize),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("home_text_title"),
                    )
                    Text(
                        stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForcaThemeExt.colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("home_text_subtitle"),
                    )
                }
                when {
                    progress != null -> ProgressCard(progress, "home")
                    failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "home_button_retry", Modifier.fillMaxWidth())
                    else -> LoadingSection("home_loading")
                }
                if (daily != null && progress != null) {
                    DailyCard(daily, onTap = { if (!googleBusy) onDaily() }, onRetry = onDailyRetry, onNickname = { if (!googleBusy) onDailyNickname() })
                }
                // same Spacing.xl gap as the level and daily cards above (operator, 2026-12-18)
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    // while Google finishes, the session may change: no game or screen starts under the old user
                    PrimaryButton(stringResource(R.string.home_play), onPlay, "home_button_play", enabled = !failed && !googleBusy)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        SecondaryButton(stringResource(R.string.home_ranking), { if (!googleBusy) onRanking() }, "home_button_ranking", Modifier.weight(1f))
                        SecondaryButton(stringResource(R.string.home_points_short), { if (!googleBusy) onPoints() }, "home_button_points", Modifier.weight(1f))
                    }
                    if (isGuest && progress != null) {
                        // one way in for both accounts (Google, email): opens the login dialog; spinner while Google runs
                        GoogleButton(stringResource(R.string.home_login), onLogin, "home_button_login", loading = googleBusy, googleMark = false)
                    }
                }
            }
            // the guest/nickname line stays at the bottom; md is its least gap when the screen scrolls
            Box(Modifier.fillMaxWidth().padding(top = Spacing.md)) {
                when {
                    isGuest -> Text(
                        stringResource(R.string.home_guest),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForcaThemeExt.colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().testTag("home_text_guest"),
                    )
                    progress == null -> Unit
                    nickname != null -> Text(
                        stringResource(R.string.home_nickname, nickname),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForcaThemeExt.colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().testTag("home_text_nickname"),
                    )
                    else -> TextButtonStd(
                        stringResource(R.string.home_choose_nickname),
                        { if (!googleBusy) onNickname() },
                        "home_button_nickname",
                        Modifier.fillMaxWidth(),
                    )
                }
            }
            }
            }
            IconButton(
                onClick = { if (!googleBusy) onSettings() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(Spacing.xs)
                    .size(Buttons.compact)
                    .testTag("home_button_settings"),
            ) {
                Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
            }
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
                if (progress.monthly) {
                    stringResource(R.string.points_month, progress.points.toString())
                } else {
                    stringResource(R.string.points_n, progress.points)
                },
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
