package com.kal9941.forca.ui.screens.ranking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.currentLanguage
import com.kal9941.forca.ui.language.number
import com.kal9941.forca.shared.ranking.HistoryRow
import com.kal9941.forca.shared.ranking.HistoryState
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** "Meu histórico · <tab>" (D-46, mockup 48): best position, then the finished periods newest first. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun RankingHistorySheet(state: HistoryState, onRetry: (RankingKind) -> Unit, onClose: () -> Unit) {
    val kind = when (state) {
        HistoryState.Closed -> return
        is HistoryState.Loading -> state.kind
        is HistoryState.Ready -> state.kind
        is HistoryState.Failed -> state.kind
    }
    val today = todayInBrasilia()
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        // the sheet is its own window: the automation-id switch is applied again ([R-SELECTOR])
        Column(
            Modifier.semantics { testTagsAsResourceId = true }.testTag("history_sheet")
                .padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            val tabName = stringResource(
                when (kind) {
                    RankingKind.Daily -> R.string.ranking_tab_daily
                    RankingKind.Weekly -> R.string.ranking_tab_weekly
                    RankingKind.Monthly -> R.string.ranking_tab_monthly
                },
            )
            Text(stringResource(R.string.history_title, tabName), style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("history_text_title"))
            when (state) {
                is HistoryState.Loading -> LoadingSection("history_loading")
                is HistoryState.Failed -> TextButtonStd(stringResource(R.string.retry), { onRetry(kind) }, "history_button_retry", Modifier.fillMaxWidth())
                is HistoryState.Ready -> {
                    val h = state.history
                    h.best?.let { BestCard(it, kind, today) }
                    Text(
                        stringResource(
                            when (kind) {
                                RankingKind.Daily -> R.string.history_caption_daily
                                RankingKind.Weekly -> R.string.history_caption_weekly
                                RankingKind.Monthly -> R.string.history_caption_monthly
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForcaThemeExt.colors.muted,
                        modifier = Modifier.testTag("history_text_caption"),
                    )
                    if (h.rows.isEmpty()) {
                        Text(
                            stringResource(R.string.history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("history_text_empty"),
                        )
                    } else {
                        LazyColumn(Modifier.heightIn(max = 420.dp).testTag("history_list"), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            itemsIndexed(h.rows, key = { _, r -> r.periodStart }) { i, r -> HistoryRowItem(r, kind, today, i + 1) }
                        }
                    }
                }
                HistoryState.Closed -> Unit
            }
        }
    }
}

@Composable
internal fun BestCard(best: HistoryRow, kind: RankingKind, today: java.time.LocalDate) {
    val lang = currentLanguage()
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = ForcaThemeExt.colors.currentTint,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().testTag("history_card_best"),
    ) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(
                stringResource(R.string.history_row_position, best.position.toString()),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Column {
                Text(stringResource(R.string.history_best_label), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.history_best_detail, best.position.toString(), periodLabel(kind, best.periodStart, today, lang), number(best.points, lang)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("history_text_best"),
                )
            }
        }
    }
}

@Composable
internal fun HistoryRowItem(row: HistoryRow, kind: RankingKind, today: java.time.LocalDate, index: Int) {
    val lang = currentLanguage()
    val period = periodLabel(kind, row.periodStart, today, lang)
    val pts = stringResource(R.string.history_row_points, number(row.points, lang))
    val pos = stringResource(R.string.history_row_position, row.position.toString())
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics(mergeDescendants = true) { contentDescription = "$period, $pos, $pts" }
            .testTag("history_row_$index"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(period, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(pts, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(pos, style = MaterialTheme.typography.titleSmall)
    }
}
