package com.kal9941.forca.shared.daily

import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.game.GameStatus
import kotlinx.serialization.Serializable

/**
 * `daily_status()` as the db returns it (F-006): `state` is `available | unavailable | in_progress | done`;
 * `word`, `won`, `points` and `position` only when `done`; `position` null without a nickname or when lost.
 */
@Serializable
data class DailyStatus(
    val state: String,
    val gameId: Long? = null,
    val errorsLeft: Int? = null,
    val won: Boolean? = null,
    val points: Int? = null,
    val position: Int? = null,
    val word: String? = null,
)

/** What the Home word-of-the-day card shows (spec §5 artboard 15, §14). */
sealed interface DailyCardState {
    /** Guest: tap opens the login dialog; `daily_status` is never called. */
    data object Locked : DailyCardState
    data object Available : DailyCardState

    /** No daily word today and none left in the pool. */
    data object Unavailable : DailyCardState
    data class InProgress(val errorsLeft: Int) : DailyCardState
    data class Done(val won: Boolean, val word: String, val points: Int, val position: Int?) : DailyCardState

    /** `daily_status` failed while the rest of Home loaded: the card offers a retry. */
    data object Failed : DailyCardState

    /** "Tentar de novo" in flight: progress instead of the button (further taps do nothing). */
    data object Loading : DailyCardState
}

/** Unknown states (a future db value) fall back to [DailyCardState.Unavailable]: nothing to tap. */
fun DailyStatus.toCard(): DailyCardState = when (state) {
    "available" -> DailyCardState.Available
    "in_progress" -> DailyCardState.InProgress(errorsLeft ?: 0)
    "done" -> DailyCardState.Done(won == true, word.orEmpty(), points ?: 0, position)
    else -> DailyCardState.Unavailable
}

/** Today's position on the daily Result (artboard 16). */
sealed interface DailyPlace {
    data class Ranked(val position: Int) : DailyPlace

    /** Won, but a player without a nickname is not listed (spec §6.4): offer the nickname dialog. */
    data object NeedsNickname : DailyPlace

    /** Lost: "Você não pontuou hoje". */
    data object NotScored : DailyPlace
}

/** Null while today's game is not finished (nothing to show yet). */
fun DailyStatus.place(): DailyPlace? = when {
    state != "done" -> null
    won != true -> DailyPlace.NotScored
    position != null -> DailyPlace.Ranked(position)
    else -> DailyPlace.NeedsNickname
}

/**
 * The place for the daily Result of [game]. [status] (null when the read failed) speaks for it only while it is
 * about the same game: a Result opened after 00:00 BRT reads the new day. A lost game is never scored anyway;
 * a win whose day already turned has no known place (nothing shown).
 */
fun dailyPlace(status: DailyStatus?, game: GameState): DailyPlace? = when {
    status != null && status.state == "done" && (status.gameId == null || status.gameId == game.gameId) -> status.place()
    game.status == GameStatus.Lost -> DailyPlace.NotScored
    else -> null
}
