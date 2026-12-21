package com.kal9941.forca.ui.screens.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.kal9941.forca.BuildConfig
import com.kal9941.forca.R
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.ui.components.HangmanFigure
import com.kal9941.forca.ui.components.NoticeState
import com.kal9941.forca.ui.components.PrimaryButton
import com.kal9941.forca.ui.components.RuledPaper
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Forced update (R6-06, artboards 49/50): this version is below the server's minimum; the only way on is the store. */
@Composable
fun UpdateRequiredScreen(notices: NoticeState) {
    val context = LocalContext.current
    val storeError = stringResource(R.string.error_store)
    LaunchedEffect(Unit) { ForcaLog.event("screen", "UpdateRequired") }
    RuledPaper {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.screenTop * 2, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HangmanFigure(partsLeft = 5, size = 150.dp, tag = "update_image_hangman")
            Text(
                stringResource(R.string.update_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("update_text_title"),
            )
            Text(
                stringResource(R.string.update_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("update_text_body"),
            )
            Text(
                stringResource(R.string.update_points),
                style = MaterialTheme.typography.labelMedium,
                color = ForcaThemeExt.colors.success,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("update_text_points"),
            )
            Spacer(Modifier.weight(1f))
            PrimaryButton(
                stringResource(R.string.update_button),
                onClick = { if (!openStore(context)) notices.error(storeError) },
                tag = "update_button_store",
            )
            Text(
                stringResource(R.string.update_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = ForcaThemeExt.colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("update_text_version"),
            )
        }
    }
}

internal data class StoreLink(val url: String, val appPackage: String?)

/** This app's page: the Play app by name (a bare `market://` opens Xiaomi's store chooser), else the web page. */
internal fun storeLinks(appId: String): List<StoreLink> = listOf(
    StoreLink("market://details?id=$appId", "com.android.vending"),
    StoreLink("https://play.google.com/store/apps/details?id=$appId", null),
)

/** False when no installed app can open any of the links. */
private fun openStore(context: Context): Boolean = storeLinks(BuildConfig.APPLICATION_ID).any { link ->
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, link.url.toUri()).setPackage(link.appPackage))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
