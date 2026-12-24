package com.kal9941.forca.ui.screens.ranking

import androidx.annotation.StringRes
import com.kal9941.forca.R
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.ranking.ModerationResult
import com.kal9941.forca.shared.ranking.Moderator
import com.kal9941.forca.shared.ranking.RowView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The player whose "⋮" was tapped (null = nothing open); [asking] = the report dialog instead of the sheet; [busy] = waiting for the server. */
data class PlayerUi(val row: RowView? = null, val asking: Boolean = false, val busy: Boolean = false)

/** Report, hide and show from the ranking (R6-08, mockups 65–69): one action at a time; any outcome closes it with a notice. */
class PlayerActions(private val scope: CoroutineScope, private val moderator: Moderator) {
    private val _ui = MutableStateFlow(PlayerUi())
    val ui: StateFlow<PlayerUi> = _ui.asStateFlow()

    private val _events = Channel<ModerationResult>(Channel.BUFFERED)
    val events: ReceiveChannel<ModerationResult> = _events

    fun open(row: RowView) {
        if (row.ref == null || _ui.value.busy) return
        _ui.value = PlayerUi(row)
    }

    fun askReport() = _ui.update { if (it.row == null || it.busy) it else it.copy(asking = true) }

    /** Closes at once even while an action runs: it goes on, and its notice still shows. */
    fun close() = _ui.update { PlayerUi(busy = it.busy) }

    fun report() = act { moderator.report(it) }

    fun hide() = act { moderator.hide(it) }

    fun show() = act { moderator.show(it) }

    private fun act(action: suspend (RowView) -> ModerationResult?) {
        val row = _ui.value.row ?: return
        if (_ui.value.busy) return
        _ui.update { it.copy(busy = true) }
        scope.launch {
            try {
                action(row)?.let { _events.trySend(it) }
            } finally {
                _ui.value = PlayerUi()
            }
        }
    }
}

@StringRes
fun moderationNoticeRes(result: ModerationResult): Int = when (result) {
    ModerationResult.Reported -> R.string.notice_reported
    ModerationResult.Hidden -> R.string.notice_player_hidden
    ModerationResult.Shown -> R.string.notice_player_shown
    ModerationResult.Changed -> R.string.notice_nickname_changed
    ModerationResult.DailyLimit -> R.string.notice_report_limit
    ModerationResult.WeeklyLimit -> R.string.notice_report_limit_week
    is ModerationResult.Failed -> if (result.error == AppError.Offline) R.string.notice_offline else R.string.error_moderation
}
