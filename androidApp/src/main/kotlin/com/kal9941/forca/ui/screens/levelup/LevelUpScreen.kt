package com.kal9941.forca.ui.screens.levelup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.kal9941.forca.R
import com.kal9941.forca.shared.config.LevelConfig
import com.kal9941.forca.ui.components.HangmanFigure
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.StandardCard
import com.kal9941.forca.ui.theme.GameDims
import com.kal9941.forca.ui.theme.Spacing

/** Level up (P0-02 artboard `LevelUp`): shown before the result when a win raises the level (spec §5). */
@Composable
fun LevelUpScreen(level: Int, config: LevelConfig?, onContinue: () -> Unit) {
    BackHandler(onBack = onContinue)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Spacer(Modifier.weight(1f))
            HangmanFigure(partsLeft = 5, size = GameDims.hangman, tag = "levelup_image_hangman")
            Text(stringResource(R.string.levelup_you), style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("levelup_text_you"))
            Text(
                stringResource(R.string.level_n, level),
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.testTag("levelup_text_level"),
            )
            Text(
                stringResource(R.string.levelup_body),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("levelup_text_body"),
            )
            if (config != null) {
                StandardCard(tag = "levelup_card_mix") {
                    Text(stringResource(R.string.levelup_mix_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("levelup_text_mix_title"))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        if (config.easyPct > 0) Mix(stringResource(R.string.points_mix_easy, config.easyPct), "levelup_text_mix_easy")
                        if (config.mediumPct > 0) Mix(stringResource(R.string.points_mix_medium, config.mediumPct), "levelup_text_mix_medium")
                        if (config.hardPct > 0) Mix(stringResource(R.string.points_mix_hard, config.hardPct), "levelup_text_mix_hard")
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            PrimaryButton(stringResource(R.string.levelup_continue), onContinue, "levelup_button_continue")
        }
    }
}

@Composable
private fun Mix(text: String, tag: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.testTag(tag))
}
