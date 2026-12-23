package com.kal9941.forca.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import com.kal9941.forca.ui.screens.nickname.NicknameUi
import com.kal9941.forca.ui.screens.nickname.nicknameErrorRes

/**
 * "Escolha seu apelido" / "Trocar apelido" (R2 artboard 19) / "Seu apelido foi removido" (R6-08, mockup 71). Shown
 * while [ui] is open. Saving accepts the Terms of use, always on screen with their link (D-60).
 */
@Composable
fun NicknameDialog(
    ui: NicknameUi,
    onSave: (String) -> Unit,
    onEdited: () -> Unit,
    onDismiss: () -> Unit,
    onStore: () -> Unit,
    onTerms: () -> Unit,
) {
    if (!ui.open) return
    if (ui.paid) {
        // mockup 43: no price in the app; the Play Store shows it (D-44)
        StandardDialog(
            tagPrefix = "nickname_paid",
            title = stringResource(R.string.nickname_paid_title),
            body = stringResource(R.string.nickname_paid_body),
            confirmText = stringResource(R.string.nickname_paid_store),
            cancelText = stringResource(R.string.nickname_paid_later),
            onConfirm = onStore,
            onDismiss = onDismiss,
        )
        return
    }
    var text by rememberSaveable(ui.initial) { mutableStateOf(ui.initial.orEmpty()) }
    StandardDialog(
        tagPrefix = "nickname",
        title = stringResource(
            when {
                ui.removed -> R.string.nickname_removed_title
                ui.initial == null -> R.string.nickname_title
                else -> R.string.nickname_title_change
            },
        ),
        body = stringResource(if (ui.removed) R.string.nickname_removed_body else R.string.nickname_body),
        confirmText = stringResource(R.string.nickname_save),
        cancelText = stringResource(R.string.nickname_cancel),
        confirmLoading = ui.saving,
        onConfirm = { onSave(text) },
        onDismiss = onDismiss,
        content = {
            TextInput(
                value = text,
                onValueChange = { text = it; if (ui.error != null) onEdited() },
                label = stringResource(R.string.nickname_label),
                tag = "nickname_field_name",
                support = stringResource(R.string.nickname_support),
                error = ui.error?.let(::nicknameErrorRes)?.let { stringResource(it) },
                enabled = !ui.saving,
                onDone = { onSave(text) },
            )
            if (ui.freeChangeNote) {
                Text(
                    stringResource(R.string.nickname_free_change),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.testTag("nickname_text_free_change"),
                )
            }
            Column {
                Text(
                    stringResource(R.string.nickname_terms),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.testTag("nickname_text_terms"),
                )
                TextButtonStd(
                    stringResource(R.string.nickname_terms_link), onTerms, "nickname_button_terms",
                    externalLabel = stringResource(R.string.settings_privacy_external),
                )
            }
        },
    )
}
