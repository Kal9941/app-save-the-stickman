package com.kal9941.forca.shared.reminder

import com.kal9941.forca.shared.auth.StoredAccount
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val DAILY_REMINDER_KEY = "daily_reminder"
private const val ASK_PENDING_KEY = "daily_reminder_ask_pending"
private const val ASKED_KEY = "daily_reminder_asked"

/**
 * The 9:00 word-of-the-day reminder (D-41): logged-in accounts only, skipped when today's daily is
 * done or there is none; an unreadable status (offline) still reminds.
 */
fun shouldNotify(isAccount: Boolean, status: Result<DailyCardState>): Boolean {
    if (!isAccount) return false
    val card = status.getOrElse { return true }
    return card is DailyCardState.Available || card is DailyCardState.InProgress
}

/** "Avisar da palavra do dia" in Settings (on by default, saved on the device) and the one-time permission ask. */
class ReminderSettings(private val store: SettingsStore) {
    private val _enabled = MutableStateFlow(store.getBoolean(DAILY_REMINDER_KEY, true))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun setEnabled(on: Boolean) {
        store.putBoolean(DAILY_REMINDER_KEY, on)
        _enabled.value = on
        ForcaLog.event("settings", "daily_reminder", if (on) "on" else "off")
    }

    /** A daily game finished: the next Home asks for the notification permission, unless it was asked before. */
    fun markDailyFinished() {
        if (!store.getBoolean(ASKED_KEY, false)) store.putBoolean(ASK_PENDING_KEY, true)
    }

    /** Whether the system prompt was ever shown (Android cannot tell "never asked" from "denied for good"). */
    fun permissionAsked(): Boolean = store.getBoolean(ASKED_KEY, false)

    /** Settings showed the system prompt: the after-daily ask must not repeat it. */
    fun markPermissionAsked() {
        store.putBoolean(ASKED_KEY, true)
        store.putBoolean(ASK_PENDING_KEY, false)
    }

    /**
     * True once, when the permission should be asked now; asking is then recorded so it never repeats. Only a
     * logged-in account with the reminder on is asked (D-41); for a guest the ask waits for a login.
     */
    fun takePermissionAsk(isAccount: Boolean): Boolean {
        if (!isAccount || !enabled.value) return false
        if (!store.getBoolean(ASK_PENDING_KEY, false) || store.getBoolean(ASKED_KEY, false)) return false
        store.putBoolean(ASK_PENDING_KEY, false)
        store.putBoolean(ASKED_KEY, true)
        return true
    }
}

/**
 * What to do with the 9:00 schedule: true schedules, false cancels, null leaves it as it is. Only a certain
 * guest cancels for the account; an unknown account (offline with no saved user, a server error) keeps
 * whatever was set while it was known.
 */
fun reminderSchedule(enabled: Boolean, permitted: Boolean, account: StoredAccount): Boolean? = when {
    !enabled || !permitted -> false
    account == StoredAccount.Account -> true
    account == StoredAccount.Guest -> false
    else -> null
}
