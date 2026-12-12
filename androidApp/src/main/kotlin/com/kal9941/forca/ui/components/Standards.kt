package com.kal9941.forca.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.window.Dialog
import com.kal9941.forca.R
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** The one main action of a screen: filled, full width ([R-UISTD] §13). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val shadow = ForcaThemeExt.colors.cardShadow
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(Buttons.radius),
        modifier = modifier
            .fillMaxWidth()
            .height(Buttons.heightHero)
            .inkShadow(shadow, Buttons.radius)
            .testTag(tag),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Spacing.xl).testTag("${tag}_loading"),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = Spacing.xs / 2,
            )
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Hard offset shadow drawn behind the element (P0-02 "notebook sticker" look). */
fun Modifier.inkShadow(color: Color, radius: Dp): Modifier = drawBehind {
    val off = Buttons.shadowOffset.toPx()
    drawRoundRect(color, topLeft = Offset(off, off), size = size, cornerRadius = CornerRadius(radius.toPx()))
}

/** Secondary action: outlined, full width. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(Buttons.radius),
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = Spacing.md),
        modifier = modifier.fillMaxWidth().height(Buttons.height).testTag(tag),
    ) {
        // one line: short labels side by side in a dialog must not wrap ("Agora não")
        Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Inline text action. */
@Composable
fun TextButtonStd(text: String, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.height(Buttons.compact).testTag(tag)) {
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}

/** White card with ink border and hard shadow (P0-02). */
@Composable
fun StandardCard(modifier: Modifier = Modifier, tag: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Buttons.cardRadius)
    Column(
        modifier
            .fillMaxWidth()
            .inkShadow(ForcaThemeExt.colors.cardShadow, Buttons.cardRadius)
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(Buttons.border, MaterialTheme.colorScheme.outline, shape)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
            .let { if (tag != null) it.testTag(tag) else it },
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        content = content,
    )
}

/** Header with back arrow (48 dp target) and optional title. */
@Composable
fun ScreenHeader(
    title: String?,
    onBack: () -> Unit,
    backTag: String,
    modifier: Modifier = Modifier,
    titleTag: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().height(Buttons.compact),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(Buttons.compact).testTag(backTag)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back_to_home))
        }
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f).let { if (titleTag != null) it.testTag(titleTag) else it },
            )
        } else {
            Box(Modifier.weight(1f))
        }
        trailing()
    }
}

/**
 * Every yes/no decision and one-button notice. Dialogs render in their own window, so the
 * automation-id switch is applied again on the content root ([R-SELECTOR], AGENTS.md §8).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StandardDialog(
    tagPrefix: String,
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    body: String? = null,
    cancelText: String? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .semantics { testTagsAsResourceId = true }
                .testTag("${tagPrefix}_dialog")
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Buttons.cardRadius))
                .border(Buttons.border, MaterialTheme.colorScheme.outline, RoundedCornerShape(Buttons.cardRadius))
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("${tagPrefix}_text_title"))
            if (body != null) {
                Text(body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("${tagPrefix}_text_body"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                if (cancelText != null) {
                    SecondaryButton(cancelText, onDismiss, "${tagPrefix}_button_cancel", Modifier.weight(1f))
                }
                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(Buttons.radius),
                    modifier = Modifier.weight(1f).height(Buttons.compact).testTag("${tagPrefix}_button_confirm"),
                ) { Text(confirmText, style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
}
