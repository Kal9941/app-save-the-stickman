package com.kal9941.forca.ui.components

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDecoration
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
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.safeDrawingPadding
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

/** Inline text action; [danger] = destructive (error color, underlined); [loading] shows a spinner (tag `<tag>_loading`) and ignores taps. */
@Composable
fun TextButtonStd(
    text: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    danger: Boolean = false,
    /** Spoken after [text] when the button leaves the app; also underlines it and draws the "opens outside" icon. */
    externalLabel: String? = null,
) {
    TextButton(onClick = onClick, enabled = !loading, modifier = modifier.height(Buttons.compact).testTag(tag)) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Spacing.lg).testTag("${tag}_loading"),
                strokeWidth = Spacing.xs / 2,
            )
        } else {
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = if (danger) MaterialTheme.colorScheme.error else Color.Unspecified,
                textDecoration = if (danger || externalLabel != null) TextDecoration.Underline else null,
            )
            if (externalLabel != null) {
                Icon(
                    painterResource(R.drawable.ic_open_in_new),
                    contentDescription = externalLabel,
                    modifier = Modifier.padding(start = Spacing.sm).size(Spacing.lg),
                )
            }
        }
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
    /** Spoken label of the back arrow; default "Voltar ao início" (screens opened from Home). */
    backLabel: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        // grows when a long title wraps (R5-04 "Como funciona a pontuação"); one-line titles keep 48 dp
        modifier.fillMaxWidth().heightIn(min = Buttons.compact),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(Buttons.compact).testTag(backTag)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel ?: stringResource(R.string.back_to_home))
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
 * When it does not fit (keyboard open, large font) the text scrolls and the actions stay visible.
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
    /** Destructive confirm (discard progress, sign out): filled with the theme's error color. */
    confirmDanger: Boolean = false,
    /** Confirm shows a spinner (tag `<prefix>_button_confirm_loading`) and both actions are disabled. */
    confirmLoading: Boolean = false,
    /** Replaces the filled confirm (e.g. the Google button); actions then stack, confirm on top. */
    confirmSlot: (@Composable (Modifier) -> Unit)? = null,
    /** A second action between confirm and cancel (e.g. "Entrar com email"); actions then stack. */
    extraSlot: (@Composable (Modifier) -> Unit)? = null,
    /** Extra content between the body and the actions (e.g. a [TextInput]). Keep it the LAST parameter: a trailing lambda binds here. */
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    // the dialog window gets the keyboard inset only without the default fitting
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(decorFitsSystemWindows = false)) {
        Column(
            Modifier
                .safeDrawingPadding()
                .semantics { testTagsAsResourceId = true }
                .testTag("${tagPrefix}_dialog")
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Buttons.cardRadius))
                .border(Buttons.border, MaterialTheme.colorScheme.outline, RoundedCornerShape(Buttons.cardRadius))
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("${tagPrefix}_text_title"))
                if (body != null) {
                    Text(body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("${tagPrefix}_text_body"))
                }
                content?.invoke(this)
            }
            val colors = if (confirmDanger) {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
            } else {
                ButtonDefaults.buttonColors()
            }
            val confirm: @Composable (Modifier) -> Unit = { m ->
                Button(
                    onClick = onConfirm,
                    enabled = !confirmLoading,
                    // half the dialog is narrow: the default 24 dp sides cut a 12-letter label ("Apagar dados")
                    contentPadding = PaddingValues(horizontal = Spacing.sm),
                    shape = RoundedCornerShape(Buttons.radius),
                    colors = colors,
                    modifier = m.height(Buttons.compact).testTag("${tagPrefix}_button_confirm"),
                ) {
                    if (confirmLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(Spacing.lg).testTag("${tagPrefix}_button_confirm_loading"),
                            strokeWidth = Spacing.xs / 2,
                        )
                    } else {
                        Text(confirmText, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            if (confirmSlot != null || extraSlot != null || stackDialogActions(confirmText, cancelText, LocalDensity.current.fontScale)) {
                // long labels: confirm on top, full width (R2 artboard 13)
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    (confirmSlot ?: confirm)(Modifier.fillMaxWidth())
                    extraSlot?.invoke(Modifier.fillMaxWidth())
                    if (cancelText != null) SecondaryButton(cancelText, { if (!confirmLoading) onDismiss() }, "${tagPrefix}_button_cancel")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    if (cancelText != null) {
                        SecondaryButton(cancelText, { if (!confirmLoading) onDismiss() }, "${tagPrefix}_button_cancel", Modifier.weight(1f))
                    }
                    confirm(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * The standard text field ([R-UISTD] §9): full width, label, one line. Under it the error (tag
 * `<prefix>_text_error`) or else the support text (`<prefix>_text_support`); `<prefix>` = [tag] before
 * its first `_` (`nickname_field_name` → `nickname`).
 */
@Composable
fun TextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    support: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    onDone: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Ascii,
    /** A password: hidden text and an eye button (tag `<tag>_toggle`) that shows it (R5-03). */
    secret: Boolean = false,
    /** Prefix of the error/support tags; several fields on one screen need their own (`email_password`). */
    messagePrefix: String = tag.substringBefore('_'),
) {
    val prefix = messagePrefix
    var shown by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        shape = RoundedCornerShape(Buttons.radius),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = if (secret) KeyboardType.Password else keyboardType,
            imeAction = ImeAction.Done,
        ),
        visualTransformation = if (secret && !shown) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (!secret) null else {
            {
                IconButton(onClick = { shown = !shown }, modifier = Modifier.testTag("${tag}_toggle")) {
                    Icon(
                        painterResource(if (shown) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                        contentDescription = stringResource(if (shown) R.string.password_hide else R.string.password_show),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        supportingText = when {
            error != null -> { { Text(error, modifier = Modifier.testTag("${prefix}_text_error")) } }
            support != null -> { { Text(support, modifier = Modifier.testTag("${prefix}_text_support")) } }
            else -> null
        },
        modifier = modifier.fillMaxWidth().testTag(tag),
    )
}

/** Dialog actions stack (confirm on top) when either label would not fit half the dialog width at this [fontScale]. */
fun stackDialogActions(confirmText: String, cancelText: String?, fontScale: Float = 1f): Boolean =
    cancelText != null && maxOf(confirmText.length, cancelText.length) * fontScale > DIALOG_LABEL_MAX

private const val DIALOG_LABEL_MAX = 12

/** Destructive action outside a dialog ("Sair da conta"): outlined in the theme's error color. */
@Composable
fun DangerButton(text: String, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier, loading: Boolean = false) {
    OutlinedButton(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(Buttons.radius),
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.error,
        ),
        modifier = modifier.fillMaxWidth().height(Buttons.height).testTag(tag),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Spacing.lg).testTag("${tag}_loading"),
                color = MaterialTheme.colorScheme.error,
                strokeWidth = Spacing.xs / 2,
            )
        } else {
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * "Entrar com Google": outlined, Google "G" mark before the label (Google branding); spinner while busy.
 * [googleMark] false = the same button without the mark (Home "Entrar", which opens the login dialog).
 */
@Composable
fun GoogleButton(text: String, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier, loading: Boolean = false, googleMark: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(Buttons.radius),
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.fillMaxWidth().height(Buttons.height).testTag(tag),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Spacing.lg).testTag("${tag}_loading"),
                strokeWidth = Spacing.xs / 2,
            )
        } else {
            if (googleMark) {
                Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(Spacing.lg))
                Spacer(Modifier.width(Spacing.sm))
            }
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}
