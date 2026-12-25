package com.kal9941.forca.ui.screens.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.RuledPaper
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** No connection (P0-02 artboard `Offline`; R3 artboard 25 adds offline practice, D-24). [onPractice] null: no practice in this language yet. */
@Composable
fun OfflineScreen(onRetry: () -> Unit, retrying: Boolean = false, onPractice: (() -> Unit)? = null) {
    RuledPaper {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.screenTop * 2, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(96.dp).testTag("offline_image_icon"),
            )
            Text(
                stringResource(R.string.offline_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("offline_text_title"),
            )
            Text(
                stringResource(R.string.offline_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
            PrimaryButton(stringResource(R.string.offline_retry), onRetry, "offline_button_retry", loading = retrying)
            if (onPractice != null) {
                SecondaryButton(stringResource(R.string.offline_practice), onPractice, "offline_button_practice")
                Text(
                    stringResource(R.string.offline_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForcaThemeExt.colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().testTag("offline_text_footer"),
                )
            }
        }
    }
}
