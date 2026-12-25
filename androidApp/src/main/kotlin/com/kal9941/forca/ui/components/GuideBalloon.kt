package com.kal9941.forca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.GuideDims
import com.kal9941.forca.ui.theme.Spacing

/** The balloon's own button; [modifier] lets the caller measure it for the arrow. */
data class BalloonAction(val text: String, val tag: String, val modifier: Modifier = Modifier, val onClick: () -> Unit)

/**
 * What the stickman says in the guided first game (R6-10). A pane for the screen reader: its text is announced when it
 * opens or changes. [step] shows "Passo N de 7" and [onSkip] "Pular"; both absent outside the game steps.
 */
@Composable
fun GuideBalloon(
    text: String,
    modifier: Modifier = Modifier,
    step: Int? = null,
    steps: Int = 0,
    onSkip: (() -> Unit)? = null,
    action: BalloonAction? = null,
) {
    val shape = RoundedCornerShape(Buttons.cardRadius)
    Column(
        modifier
            .fillMaxWidth()
            .let { if (onSkip != null) it.heightIn(min = GuideDims.balloonMin) else it }
            .inkShadow(ForcaThemeExt.colors.cardShadow, Buttons.cardRadius)
            .background(ForcaThemeExt.colors.currentTint, shape)
            .border(Buttons.border, MaterialTheme.colorScheme.primary, shape)
            .padding(horizontal = Spacing.lg)
            .padding(top = if (onSkip != null) Spacing.xs else Spacing.md, bottom = if (action != null) Spacing.sm else Spacing.md)
            .semantics { paneTitle = text },
        verticalArrangement = Arrangement.spacedBy(if (onSkip != null) 0.dp else Spacing.xs),
    ) {
        if (onSkip != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    step?.let { stringResource(R.string.guide_step, it, steps) }.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("guide_text_step"),
                )
                TextButtonStd(stringResource(R.string.guide_skip), onSkip, "guide_button_skip")
            }
        }
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("guide_text_balloon"))
        if (action != null) {
            Button(
                onClick = action.onClick,
                shape = RoundedCornerShape(Buttons.radius),
                modifier = action.modifier.align(Alignment.End).heightIn(min = Buttons.compact).testTag(action.tag),
            ) { Text(action.text, style = MaterialTheme.typography.labelMedium) }
        }
    }
}
