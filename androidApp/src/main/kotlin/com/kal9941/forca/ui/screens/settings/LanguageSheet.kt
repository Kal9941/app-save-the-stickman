package com.kal9941.forca.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.AppLanguage
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Each language in its own name, the same in every language. */
@StringRes
fun languageName(lang: AppLanguage): Int = when (lang) {
    AppLanguage.Pt -> R.string.language_name_pt
    AppLanguage.En -> R.string.language_name_en
    AppLanguage.Es -> R.string.language_name_es
}

/** Settings › "Idioma" (R6-09, mockup 73). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LanguageSheet(current: AppLanguage, onChoose: (AppLanguage) -> Unit, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        // the sheet is its own window: the automation-id switch is applied again ([R-SELECTOR])
        Column(
            Modifier.semantics { testTagsAsResourceId = true }.testTag("language_sheet")
                .padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("language_text_title"),
                    )
                    Text(
                        stringResource(R.string.language_detail),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(Buttons.compact).testTag("language_button_close")) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.player_close))
                }
            }
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                AppLanguage.entries.forEach { lang -> LanguageOption(lang, lang == current) { if (lang == current) onClose() else onChoose(lang) } }
            }
            Text(
                stringResource(R.string.language_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("language_text_note"),
            )
        }
    }
}

@Composable
private fun LanguageOption(lang: AppLanguage, selected: Boolean, onClick: () -> Unit) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = if (selected) ForcaThemeExt.colors.currentTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).semantics { role = Role.RadioButton }.testTag("language_button_${lang.tag}"),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            RadioButton(selected = selected, onClick = null)
            Text(stringResource(languageName(lang)), style = MaterialTheme.typography.titleMedium)
        }
    }
}
