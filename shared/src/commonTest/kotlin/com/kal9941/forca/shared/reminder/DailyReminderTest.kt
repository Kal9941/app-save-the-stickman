package com.kal9941.forca.shared.reminder

import com.kal9941.forca.shared.auth.StoredAccount
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.settings.MemoryStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DailyReminderTest {
    @Test
    fun guestNeverNotified() = assertFalse(shouldNotify(false, Result.success(DailyCardState.Available())))

    @Test
    fun availableNotifies() = assertTrue(shouldNotify(true, Result.success(DailyCardState.Available())))

    @Test
    fun inProgressNotifies() = assertTrue(shouldNotify(true, Result.success(DailyCardState.InProgress(3))))

    @Test
    fun doneSkips() = assertFalse(shouldNotify(true, Result.success(DailyCardState.Done(true, "PORTA", 20, 1))))

    @Test
    fun unavailableSkips() = assertFalse(shouldNotify(true, Result.success(DailyCardState.Unavailable)))

    @Test
    fun statusFailureNotifies() = assertTrue(shouldNotify(true, Result.failure(AppError.Offline)))

    @Test
    fun enabledDefaultsTrueAndPersists() {
        val store = MemoryStore()
        assertTrue(ReminderSettings(store).enabled.value)
        ReminderSettings(store).setEnabled(false)
        assertFalse(ReminderSettings(store).enabled.value)
        assertEquals(false, store.values[DAILY_REMINDER_KEY])
    }

    @Test
    fun askingFromSettingsCountsAsAsked() {
        val store = MemoryStore()
        val settings = ReminderSettings(store)
        assertFalse(settings.permissionAsked())
        settings.markPermissionAsked()
        assertTrue(ReminderSettings(store).permissionAsked())
        settings.markDailyFinished()
        assertFalse(settings.takePermissionAsk(isAccount = true))
    }

    // the reminder is for accounts only (D-41): a guest is never asked, and the ask waits for a login
    @Test
    fun guestIsNotAskedAndTheAskWaits() {
        val settings = ReminderSettings(MemoryStore())
        settings.markDailyFinished()
        assertFalse(settings.takePermissionAsk(isAccount = false))
        assertTrue(settings.takePermissionAsk(isAccount = true))
    }

    @Test
    fun reminderOffIsNotAsked() {
        val settings = ReminderSettings(MemoryStore())
        settings.markDailyFinished()
        settings.setEnabled(false)
        assertFalse(settings.takePermissionAsk(isAccount = true))
    }

    @Test
    fun permissionAskIsOfferedOnce() {
        val store = MemoryStore()
        val settings = ReminderSettings(store)
        assertFalse(settings.takePermissionAsk(isAccount = true))
        settings.markDailyFinished()
        assertTrue(settings.takePermissionAsk(isAccount = true))
        assertFalse(settings.takePermissionAsk(isAccount = true))
        settings.markDailyFinished()
        assertFalse(ReminderSettings(store).takePermissionAsk(isAccount = true))
    }
}

class ReminderScheduleTest {
    @Test
    fun accountWithSettingAndPermissionSchedules() {
        assertEquals(true, reminderSchedule(enabled = true, permitted = true, account = StoredAccount.Account))
    }

    @Test
    fun certainGuestCancels() {
        assertEquals(false, reminderSchedule(enabled = true, permitted = true, account = StoredAccount.Guest))
    }

    // offline with no saved user, or a server error: the schedule is left as it is
    @Test
    fun unknownAccountLeavesTheScheduleAlone() {
        assertNull(reminderSchedule(enabled = true, permitted = true, account = StoredAccount.Unknown))
    }

    @Test
    fun settingOffOrNoPermissionCancelsWhateverTheAccount() {
        assertEquals(false, reminderSchedule(enabled = false, permitted = true, account = StoredAccount.Unknown))
        assertEquals(false, reminderSchedule(enabled = true, permitted = false, account = StoredAccount.Account))
    }
}
