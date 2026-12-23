package com.kal9941.forca.ui.screens.ranking

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RowStatus
import com.kal9941.forca.ui.components.StandardDialog
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.Spacing

/** What the "⋮" of a ranking row opens (R6-08): the options sheet (mockups 66/69), then the report dialog (67). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PlayerSheet(
    ui: PlayerUi,
    tab: RankingKind,
    onAskReport: () -> Unit,
    onReport: () -> Unit,
    onHide: () -> Unit,
    onShow: () -> Unit,
    onClose: () -> Unit,
) {
    val row = ui.row ?: return
    val hidden = row.status == RowStatus.Hidden
    if (ui.asking) {
        StandardDialog(
            tagPrefix = "report",
            title = stringResource(R.string.report_title),
            body = stringResource(R.string.report_body, row.nickname.orEmpty()),
            confirmText = stringResource(R.string.report_confirm),
            cancelText = stringResource(R.string.report_cancel),
            confirmDanger = true,
            confirmLoading = ui.busy,
            onConfirm = onReport,
            onDismiss = onClose,
        )
        return
    }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        // the sheet is its own window: the automation-id switch is applied again ([R-SELECTOR])
        Column(
            Modifier.semantics { testTagsAsResourceId = true }.testTag("player_sheet")
                .padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (hidden) stringResource(R.string.ranking_row_hidden) else row.nickname.orEmpty(),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("player_text_title"),
                    )
                    Text(
                        stringResource(
                            when (tab) {
                                RankingKind.Daily -> R.string.player_position_daily
                                RankingKind.Weekly -> R.string.player_position_weekly
                                RankingKind.Monthly -> R.string.player_position_monthly
                            },
                            row.position.toString(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("player_text_position"),
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(Buttons.compact).testTag("player_button_close")) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.player_close))
                }
            }
            if (hidden) {
                PlayerAction(
                    R.drawable.ic_visibility, stringResource(R.string.player_show), stringResource(R.string.player_show_detail),
                    onShow, "player_button_show", loading = ui.busy,
                )
            } else {
                PlayerAction(
                    R.drawable.ic_flag, stringResource(R.string.player_report), stringResource(R.string.player_report_detail),
                    onAskReport, "player_button_report", enabled = !ui.busy, color = MaterialTheme.colorScheme.error,
                )
                PlayerAction(
                    R.drawable.ic_visibility_off, stringResource(R.string.player_hide), stringResource(R.string.player_hide_detail),
                    onHide, "player_button_hide", loading = ui.busy,
                )
            }
        }
    }
}

@Composable
private fun PlayerAction(
    @DrawableRes icon: Int,
    title: String,
    detail: String,
    onClick: () -> Unit,
    tag: String,
    enabled: Boolean = true,
    /** Waiting for the server: a spinner (`<tag>_loading`) in place of the icon, taps ignored. */
    loading: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag(tag),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(Spacing.xl).testTag("${tag}_loading"), strokeWidth = Spacing.xs / 2)
            } else {
                Icon(painterResource(icon), contentDescription = null, tint = color)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = color)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
