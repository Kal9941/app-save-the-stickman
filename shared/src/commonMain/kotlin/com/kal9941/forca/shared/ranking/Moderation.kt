package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify

/** `report_nickname`, `hide_player`, `show_player` (db `F-017`) behind a seam (implemented by [RankingRepository]). */
interface ModerationSource {
    /** Hides the player for the caller and reports the [nickname] the caller saw. */
    suspend fun report(ref: String, nickname: String)
    suspend fun hide(ref: String)
    suspend fun show(ref: String)
}

sealed interface ModerationResult {
    data object Reported : ModerationResult
    data object Hidden : ModerationResult
    data object Shown : ModerationResult
    /** `JF022`: the nickname changed or the player is gone since the list was loaded. */
    data object Changed : ModerationResult
    /** `JF024`: the day's reports are used up; nothing was hidden. */
    data object DailyLimit : ModerationResult
    /** `JF027`: the week's reports are used up (Monday to Sunday, BRT); nothing was hidden. */
    data object WeeklyLimit : ModerationResult
    data class Failed(val error: AppError) : ModerationResult
}

/**
 * Report, hide and show a player of the ranking (R6-08, D-60), one action at a time: a call while another runs, or
 * on a row without actions, is ignored (null). [reload] runs whenever the list on screen no longer matches the server.
 */
class Moderator(private val source: ModerationSource, private val reload: suspend () -> Unit) {
    private var busy = false

    suspend fun report(row: RowView): ModerationResult? {
        val nickname = row.nickname ?: return null
        return run(row, ModerationResult.Reported) { source.report(it, nickname) }
    }

    suspend fun hide(row: RowView): ModerationResult? = run(row, ModerationResult.Hidden) { source.hide(it) }

    suspend fun show(row: RowView): ModerationResult? = run(row, ModerationResult.Shown) { source.show(it) }

    private suspend fun run(row: RowView, done: ModerationResult, call: suspend (String) -> Unit): ModerationResult? {
        val ref = row.ref ?: return null
        if (busy) return null
        busy = true
        try {
            val result = try {
                call(ref)
                done
            } catch (t: Throwable) {
                when (val e = classify(t)) { // rethrows cancellation
                    AppError.Contract("JF022") -> ModerationResult.Changed
                    AppError.Contract("JF024") -> ModerationResult.DailyLimit
                    AppError.Contract("JF027") -> ModerationResult.WeeklyLimit
                    else -> ModerationResult.Failed(e)
                }
            }
            log(result)
            when (result) {
                ModerationResult.DailyLimit, ModerationResult.WeeklyLimit, is ModerationResult.Failed -> Unit // nothing changed
                else -> reload()
            }
            return result
        } finally {
            busy = false
        }
    }

    // never the nickname or the ref
    private fun log(result: ModerationResult) = when (result) {
        ModerationResult.Reported -> ForcaLog.event("ranking", "reported")
        ModerationResult.Hidden -> ForcaLog.event("ranking", "hidden")
        ModerationResult.Shown -> ForcaLog.event("ranking", "shown")
        ModerationResult.Changed -> ForcaLog.event("ranking", "moderation_changed")
        ModerationResult.DailyLimit -> ForcaLog.event("ranking", "report_limit")
        ModerationResult.WeeklyLimit -> ForcaLog.event("ranking", "report_limit_week")
        is ModerationResult.Failed -> ForcaLog.event("ranking", "moderation_failed", result.error.message)
    }
}
