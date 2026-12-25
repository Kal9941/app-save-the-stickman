package com.kal9941.forca.ui.screens.ranking

import com.kal9941.forca.ui.screens.guide.ExampleBadge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.currentLanguage
import com.kal9941.forca.ui.language.number
import com.kal9941.forca.ui.language.resetDayText
import com.kal9941.forca.ui.language.resetHourText
import com.kal9941.forca.shared.ranking.MeView
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingState
import com.kal9941.forca.shared.ranking.RowStatus
import com.kal9941.forca.shared.ranking.RowView
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/**
 * Ranking (R5-06 mockups 45/46: Diário · Semanal · Mensal, all by points): up to 50 rows, podium accented,
 * the player's own row pinned below the list with "Meu histórico". Only players with a nickname are listed.
 */
@Composable
fun RankingScreen(
    state: RankingState,
    tab: RankingKind,
    onTab: (RankingKind) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onChooseNickname: () -> Unit,
    onHistory: () -> Unit,
    onPlayer: (RowView) -> Unit,
    /** What the guided first game says over the player's own row (R6-10). */
    guide: (@Composable () -> Unit)? = null,
    /** Invented rows: "Exemplo" in the header, no caption and no history. */
    example: Boolean = false,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            ScreenHeader(stringResource(R.string.ranking_title), onBack, "ranking_button_back", titleTag = "ranking_text_title") {
                if (example) ExampleBadge()
            }
            TabRow(selectedTabIndex = tab.ordinal, containerColor = MaterialTheme.colorScheme.background) {
                Tab(
                    selected = tab == RankingKind.Daily,
                    onClick = { onTab(RankingKind.Daily) },
                    text = { Text(stringResource(R.string.ranking_tab_daily), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("ranking_tab_daily"),
                )
                Tab(
                    selected = tab == RankingKind.Weekly,
                    onClick = { onTab(RankingKind.Weekly) },
                    text = { Text(stringResource(R.string.ranking_tab_weekly), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("ranking_tab_weekly"),
                )
                Tab(
                    selected = tab == RankingKind.Monthly,
                    onClick = { onTab(RankingKind.Monthly) },
                    text = { Text(stringResource(R.string.ranking_tab_monthly), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("ranking_tab_monthly"),
                )
            }
            if (!example) Text(
                when (tab) {
                    RankingKind.Daily -> resetHourText(R.string.ranking_caption_daily, R.string.ranking_caption_daily_local)
                    RankingKind.Weekly -> resetDayText(tab, R.string.ranking_caption_weekly, R.string.ranking_caption_weekly_local)
                    RankingKind.Monthly -> resetDayText(
                        tab, R.string.ranking_caption_monthly, R.string.ranking_caption_monthly_local,
                        monthName(todayInBrasilia().monthValue, currentLanguage()),
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = ForcaThemeExt.colors.muted,
                modifier = Modifier.testTag("ranking_text_caption"),
            )
            // a cached Ready of the other tab may still be showing for a moment: draw only the current tab's data
            val ready = (state as? RankingState.Ready)?.view?.takeIf { it.kind == tab }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    ready != null && ready.rows.isEmpty() -> Text(
                        stringResource(
                            when (tab) {
                                RankingKind.Daily -> R.string.ranking_empty_daily
                                RankingKind.Weekly -> R.string.ranking_empty_weekly
                                RankingKind.Monthly -> R.string.ranking_empty_monthly
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = Spacing.xl).testTag("ranking_text_empty"),
                    )
                    ready != null -> LazyColumn(
                        Modifier.fillMaxSize().testTag("ranking_list"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        // hidden rows have no nickname: the position is the only stable key
                        items(ready.rows, key = { it.position }) { row ->
                            RankRow(
                                row, "ranking_row_${row.position}", "ranking_text_name_${row.position}", "ranking_text_detail_${row.position}",
                                menu = ready.rows.any { it.ref != null }, onPlayer = onPlayer,
                            )
                        }
                    }
                    state is RankingState.Failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "ranking_button_retry", Modifier.fillMaxWidth())
                    else -> LoadingSection("ranking_loading")
                }
            }
            guide?.invoke()
            if (ready != null) MeRow(ready.me, tab, onChooseNickname, onHistory, example)
        }
    }
}

@Composable
private fun RankRow(
    row: RowView,
    tag: String,
    nameTag: String,
    detailTag: String,
    me: Boolean = false,
    /** The example's own row says just "Você". */
    example: Boolean = false,
    /** The list has "⋮" buttons: a row without one keeps its space, so the points stay aligned. */
    menu: Boolean = false,
    onPlayer: (RowView) -> Unit = {},
) {
    val text = stringResource(R.string.history_row_points, number(row.points ?: 0, currentLanguage()))
    val nickname = when (row.status) {
        RowStatus.Visible -> row.nickname.orEmpty()
        RowStatus.Hidden -> stringResource(R.string.ranking_row_hidden)
        RowStatus.Review -> stringResource(R.string.ranking_row_review)
    }
    val name = if (me && !example) stringResource(R.string.ranking_me_name, nickname) else nickname
    val description = stringResource(R.string.ranking_row_description, row.position, name, text)
    val muted = row.status != RowStatus.Visible
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = if (me) ForcaThemeExt.colors.currentTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, if (me) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag(tag),
    ) {
        Row(
            if (menu) Modifier.padding(start = Spacing.md) else Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            val podium = row.medal != null
            Box(
                Modifier.size(36.dp).background(
                    if (podium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    row.position.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (podium) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (me) Modifier.testTag("ranking_text_me_position") else Modifier,
                )
            }
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).testTag(nameTag),
            )
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag(detailTag),
            )
            if (row.ref != null) {
                IconButton(onClick = { onPlayer(row) }, modifier = Modifier.size(Buttons.compact).testTag("ranking_button_more_${row.position}")) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = if (muted) stringResource(R.string.ranking_row_more_hidden) else stringResource(R.string.ranking_row_more, nickname),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (menu) {
                Spacer(Modifier.size(Buttons.compact))
            }
        }
    }
}

/** The player's own row, always visible below the list, with "Meu histórico" (mockups 45/46). */
@Composable
private fun MeRow(me: MeView, tab: RankingKind, onChooseNickname: () -> Unit, onHistory: () -> Unit, example: Boolean) {
    val history: @Composable () -> Unit = {
        TextButtonStd(stringResource(R.string.ranking_button_history), onHistory, "ranking_button_history", Modifier.fillMaxWidth())
    }
    when (me) {
        is MeView.Ranked -> Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            RankRow(me.row, "ranking_row_me", "ranking_text_me_name", "ranking_text_me_detail", me = true, example = example)
            if (!example) history()
        }
        MeView.NotScored -> MeNote(
            stringResource(
                when (tab) {
                    RankingKind.Daily -> R.string.ranking_me_not_scored
                    RankingKind.Weekly -> R.string.ranking_me_not_scored_week
                    RankingKind.Monthly -> R.string.ranking_me_not_scored_month
                },
            ),
            history,
        )
        MeView.NeedsNickname -> MeNote(
            stringResource(if (tab == RankingKind.Daily) R.string.ranking_me_needs_nickname_daily else R.string.ranking_me_needs_nickname),
        ) {
            TextButtonStd(stringResource(R.string.ranking_choose_nickname), onChooseNickname, "ranking_button_me_nickname", Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MeNote(text: String, action: (@Composable () -> Unit)? = null) {
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = ForcaThemeExt.colors.currentTint,
        border = BorderStroke(Buttons.border, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().testTag("ranking_row_me"),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().testTag("ranking_text_me_detail"),
            )
            action?.invoke()
        }
    }
}
