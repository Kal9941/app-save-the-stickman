package com.kal9941.forca.ui.screens.points

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.kal9941.forca.ui.components.StandardDialog
import com.kal9941.forca.ui.components.DangerButton
import com.kal9941.forca.ui.components.StandardCard
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.points.LevelRow
import com.kal9941.forca.shared.points.LevelRowState
import com.kal9941.forca.shared.points.PointsState
import com.kal9941.forca.shared.profile.LevelProgress
import com.kal9941.forca.ui.components.LoadingSection
import com.kal9941.forca.ui.components.ScreenHeader
import com.kal9941.forca.ui.components.TextButtonStd
import com.kal9941.forca.ui.screens.home.ProgressCard
import com.kal9941.forca.ui.theme.Buttons
import com.kal9941.forca.ui.theme.ForcaThemeExt
import com.kal9941.forca.ui.theme.Spacing

/** Points and levels (P0-02 artboard `Progress`). */
@Composable
fun PointsScreen(
    state: PointsState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    signingOut: Boolean = false,
    onSignOut: () -> Unit = {},
) {
    var askLogout by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = signingOut) {} // stay until the sign-out finishes (it then leaves to Home)
    if (askLogout) {
        StandardDialog(
            tagPrefix = "logout",
            title = stringResource(R.string.logout_title),
            body = stringResource(R.string.logout_body),
            confirmText = stringResource(R.string.logout_confirm),
            cancelText = stringResource(R.string.logout_cancel),
            confirmDanger = true,
            onConfirm = { askLogout = false; onSignOut() },
            onDismiss = { askLogout = false },
        )
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            ScreenHeader(stringResource(R.string.points_title), { if (!signingOut) onBack() }, "points_button_back", titleTag = "points_text_title")
            when (state) {
                PointsState.Loading -> LoadingSection("points_loading")
                is PointsState.Failed -> TextButtonStd(stringResource(R.string.retry), onRetry, "points_button_retry")
                is PointsState.Ready -> PointsContent(state.progress, state.rows, state.config, state.wordsSolved) {
                    if (!state.isGuest) {
                        item { AccountCard() }
                        item { DangerButton(stringResource(R.string.points_logout), { askLogout = true }, "points_button_logout", loading = signingOut) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointsContent(
    progress: LevelProgress,
    rows: List<LevelRow>,
    config: GameConfig,
    wordsSolved: Int,
    account: LazyListScope.() -> Unit,
) {
    // pt-BR CLDR puts 0 in "one" ("0 palavra"): pick singular only for exactly 1 (B-004, P0-02 card line).
    val solved = stringResource(if (wordsSolved == 1) R.string.words_solved_one else R.string.words_solved_other, wordsSolved)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        item { ProgressCard(progress, "points", extra = solved) }
        items(rows, key = { it.level }) { LevelRowItem(it) }
        item { HowPoints(config) }
        account()
    }
}

/** Signed-in account (R2 artboard 20); nickname and "Trocar apelido" arrive with plan 2. */
@Composable
private fun AccountCard() {
    StandardCard(tag = "points_card_account") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Image(
                painterResource(R.drawable.ic_google_g),
                contentDescription = null,
                modifier = Modifier.size(Spacing.xl).testTag("points_image_account"),
            )
            Column {
                Text(
                    stringResource(R.string.points_account_name),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.testTag("points_text_account_name"),
                )
                Text(
                    stringResource(R.string.points_account_state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("points_text_account_state"),
                )
            }
        }
    }
}

@Composable
private fun LevelRowItem(row: LevelRow) {
    val current = row.state == LevelRowState.Current
    val reached = row.state != LevelRowState.Locked
    val shape = RoundedCornerShape(Buttons.radius - Spacing.xs / 2)
    val border = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bg = if (current) ForcaThemeExt.colors.currentTint else MaterialTheme.colorScheme.surface
    Row(
        Modifier
            .fillMaxWidth()
            .background(bg, shape)
            .border(Buttons.border, border, shape)
            .padding(horizontal = Spacing.md, vertical = Spacing.sm + Spacing.xs / 2)
            .testTag("points_row_level_${row.level}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(if (reached) MaterialTheme.colorScheme.primary else ForcaThemeExt.colors.track, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                row.level.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (reached) MaterialTheme.colorScheme.onPrimary else ForcaThemeExt.colors.muted,
                modifier = Modifier.testTag("points_text_badge_${row.level}"),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.points_row_title, row.level, row.minPoints),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.testTag("points_text_row_title_${row.level}"),
            )
            Text(
                mixText(row),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("points_text_mix_${row.level}"),
            )
        }
        Text(
            stringResource(
                when (row.state) {
                    LevelRowState.Done -> R.string.points_state_done
                    LevelRowState.Current -> R.string.points_state_current
                    LevelRowState.Locked -> R.string.points_state_locked
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("points_text_state_${row.level}"),
        )
    }
}

/** "Fáceis 80% · Médias 20%" — zero parts are left out; "· dicas mais vagas" from level 4. */
@Composable
private fun mixText(row: LevelRow): String {
    val parts = buildList {
        if (row.easyPct > 0) add(stringResource(R.string.points_mix_easy, row.easyPct))
        if (row.mediumPct > 0) add(stringResource(R.string.points_mix_medium, row.mediumPct))
        if (row.hardPct > 0) add(stringResource(R.string.points_mix_hard, row.hardPct))
        if (row.vaguerHints) add(stringResource(R.string.points_mix_vaguer))
    }
    return parts.joinToString(" · ")
}

@Composable
private fun HowPoints(config: GameConfig) {
    fun base(d: String) = config.difficulty.firstOrNull { it.difficulty == d }?.basePoints ?: 0
    Column(Modifier.padding(top = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(stringResource(R.string.points_how_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("points_text_how_title"))
        Text(
            stringResource(
                R.string.points_how_body,
                base("easy"), base("medium"), base("hard"), config.rules.errorBonus, config.rules.hintCost,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("points_text_how"),
        )
    }
}
