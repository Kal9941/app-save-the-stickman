package com.kal9941.forca.ui.screens.ranking

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kal9941.forca.R
import com.kal9941.forca.ui.language.currentLanguage
import com.kal9941.forca.ui.language.number
import com.kal9941.forca.shared.ranking.RankingKind
import com.kal9941.forca.shared.ranking.RankingTurn
import com.kal9941.forca.ui.components.SecondaryButton
import com.kal9941.forca.ui.components.StandardDialog
import com.kal9941.forca.ui.theme.Spacing

/** Animator scale 0 ("remove animations"): the card appears without the pop. */
@Composable
private fun reducedMotion(): Boolean {
    val context = LocalContext.current
    return remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

private fun String.capitalized() = replaceFirstChar { it.uppercase() }

/**
 * "Novembro terminou · 3º · Você ficou em 3º lugar" (D-46, mockup 47): one card per closed period the player
 * was ranked in. [onGo] = dismiss + open that tab; [onHistory] = dismiss + that tab's history; outside tap = dismiss.
 */
@Composable
fun RankingTurnCard(turn: RankingTurn, onGo: () -> Unit, onHistory: () -> Unit, onDismiss: () -> Unit, levelReset: Boolean = false) {
    val today = todayInBrasilia()
    val lang = currentLanguage()
    val label = periodLabel(turn.kind, turn.periodStart, today, lang)
    val next = nextPeriodLabel(turn.kind, turn.periodStart, today, lang)
    val position = turn.position.toString()
    val title = when (turn.kind) {
        RankingKind.Daily -> stringResource(R.string.ranking_turn_title_daily, label)
        RankingKind.Weekly -> stringResource(R.string.ranking_turn_title_weekly, label)
        RankingKind.Monthly -> stringResource(R.string.ranking_turn_title_monthly, label.capitalized())
    }
    val body = when (turn.kind) {
        RankingKind.Daily -> stringResource(R.string.ranking_turn_body_daily, label, number(turn.points, lang))
        RankingKind.Weekly -> stringResource(R.string.ranking_turn_body_weekly, label, number(turn.points, lang))
        RankingKind.Monthly -> stringResource(R.string.ranking_turn_body_monthly, label, number(turn.points, lang))
    }
    val fresh = when (turn.kind) {
        RankingKind.Daily -> stringResource(R.string.ranking_turn_fresh_daily)
        RankingKind.Weekly -> stringResource(R.string.ranking_turn_fresh_weekly)
        RankingKind.Monthly -> stringResource(R.string.ranking_turn_fresh_monthly, next.capitalized())
    }
    val go = when (turn.kind) {
        RankingKind.Daily -> stringResource(R.string.ranking_turn_go_daily)
        RankingKind.Weekly -> stringResource(R.string.ranking_turn_go_weekly)
        RankingKind.Monthly -> stringResource(R.string.ranking_turn_go_monthly, next)
    }
    val still = reducedMotion()
    val pop = remember(turn) { Animatable(if (still) 1f else 0.6f) }
    val rise = remember(turn) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(turn) {
        if (!still) {
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    LaunchedEffect(turn) {
        if (!still) rise.animateTo(1f, spring(stiffness = Spring.StiffnessVeryLow))
    }
    StandardDialog(
        tagPrefix = "ranking_turn",
        title = title,
        confirmText = go,
        onConfirm = onGo,
        onDismiss = onDismiss,
        extraSlot = { m -> SecondaryButton(stringResource(R.string.ranking_button_history), onHistory, "ranking_turn_button_history", m) },
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Box(
                Modifier.size(96.dp).scale(pop.value).alpha(pop.value.coerceIn(0f, 1f))
                    .background(MaterialTheme.colorScheme.primary, CircleShape).clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.history_row_position, position),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("ranking_turn_text_position"),
                )
            }
            Column(Modifier.alpha(rise.value), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    stringResource(R.string.ranking_turn_place, position),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("ranking_turn_text_place"),
                )
                Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.testTag("ranking_turn_text_body"))
                Text(
                    fresh,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("ranking_turn_text_fresh"),
                )
                if (levelReset) {
                    Text(
                        stringResource(R.string.ranking_turn_level_reset),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("ranking_turn_text_level"),
                    )
                }
            }
        }
    }
}
