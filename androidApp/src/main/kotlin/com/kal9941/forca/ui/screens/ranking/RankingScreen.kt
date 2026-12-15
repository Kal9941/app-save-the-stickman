package com.kal9941.forca.ui.screens.ranking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.shared.ranking.MeView
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingState
import com.kal9941.forca.shared.ranking.RowView
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/**
 * Ranking (R2 artboards 17 Diário / 18 Geral): up to 50 rows, podium accented, the player's own row
 * pinned below the list. Only players with a nickname are listed (spec §6.4).
 */
@Composable
fun RankingScreen(
    state: RankingState,
    tab: RankingKind,
    onTab: (RankingKind) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onChooseNickname: () -> Unit,
) {
    val words = detailWords()
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            ScreenHeader(stringResource(R.string.ranking_title), onBack, "ranking_button_back", titleTag = "ranking_text_title")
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
                    selected = tab == RankingKind.Overall,
                    onClick = { onTab(RankingKind.Overall) },
                    text = { Text(stringResource(R.string.ranking_tab_overall), style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("ranking_tab_overall"),
                )
            }
            Text(
                stringResource(
                    when (tab) {
                        RankingKind.Daily -> R.string.ranking_caption_daily
                        RankingKind.Weekly -> R.string.ranking_caption_weekly
                        RankingKind.Overall -> R.string.ranking_caption_overall
                    },
                ),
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
                                RankingKind.Overall -> R.string.ranking_empty_overall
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
                        items(ready.rows, key = { it.position.toString() + it.nickname }) { row ->
                            RankRow(row, detail(row, tab, words), "ranking_row_${row.position}", "ranking_text_name_${row.position}", "ranking_text_detail_${row.position}")
                        }
                    }
                    state is RankingState.Failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "ranking_button_retry", Modifier.fillMaxWidth())
                    else -> LoadingSection("ranking_loading")
                }
            }
            if (ready != null) MeRow(ready.me, tab, words, onChooseNickname)
        }
    }
}

private fun detail(row: RowView, tab: RankingKind, words: DetailWords): String? =
    if (tab == RankingKind.Daily) row.errors?.let { e -> dailyDetail(e, row.hints ?: 0, row.time, words) } else null

@Composable
private fun RankRow(row: RowView, detail: String?, tag: String, nameTag: String, detailTag: String, me: Boolean = false) {
    val text = detail ?: stringResource(R.string.points_n, row.points ?: 0)
    val name = if (me) stringResource(R.string.ranking_me_name, row.nickname) else row.nickname
    Surface(
        shape = RoundedCornerShape(Buttons.cardRadius),
        color = if (me) ForcaThemeExt.colors.currentTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(Buttons.border, if (me) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) { contentDescription = "${row.position}º, $name, $text" }
            .testTag(tag),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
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
        }
    }
}

/** The player's own row, always visible below the list. */
@Composable
private fun MeRow(me: MeView, tab: RankingKind, words: DetailWords, onChooseNickname: () -> Unit) {
    when (me) {
        is MeView.Ranked -> RankRow(
            me.row, detail(me.row, tab, words), "ranking_row_me", "ranking_text_me_name", "ranking_text_me_detail", me = true,
        )
        MeView.NotScoredToday -> MeNote(stringResource(R.string.ranking_me_not_scored))
        MeView.NotRanked -> MeNote(stringResource(R.string.ranking_me_not_ranked))
        MeView.NotScoredThisWeek -> MeNote(stringResource(R.string.ranking_me_not_scored_week))
        MeView.NeedsNickname -> MeNote(
            stringResource(if (tab == RankingKind.Daily) R.string.ranking_me_needs_nickname_daily else R.string.ranking_me_needs_nickname_overall),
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

