package com.kal9941.forca.reminder

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.kal9941.forca.shared.core.ForcaLog
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "daily_reminder"

/**
 * Keeps the 9:00 reminder work (D-41) in step with the setting, the account and the permission. One-time
 * work aimed at the next 9:00 that enqueues its successor when it runs ([scheduleNext]): unlike 24 h periodic
 * work, each run is aimed at 9:00 again, so Doze delays never pile up day after day.
 */
class ReminderScheduler(private val context: Context) {
    private val work get() = WorkManager.getInstance(context)

    fun notificationsAllowed(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** [shouldRun] true → a run aimed at the next 9:00 (kept when one is already close to it); false → cancelled. */
    suspend fun sync(shouldRun: Boolean) {
        if (!shouldRun) {
            work.cancelUniqueWork(WORK_NAME)
            ForcaLog.event("reminder", "cancelled", "off, guest or no permission")
            return
        }
        val now = ZonedDateTime.now()
        val delay = delayUntilNext(now)
        val infos = work.getWorkInfosForUniqueWorkFlow(WORK_NAME).first()
        val running = infos.any { it.state == WorkInfo.State.RUNNING }
        val pending = infos.firstOrNull { it.state == WorkInfo.State.ENQUEUED }?.nextScheduleTimeMillis
        if (!needsReschedule(running, pending, now.toInstant().toEpochMilli() + delay.toMillis())) return
        enqueue(delay.toMillis(), ExistingWorkPolicy.REPLACE)
        ForcaLog.event("reminder", "scheduled", "${delay.toMinutes()} min")
    }

    /** Called by the running worker: the next 9:00 run, chained after this one (APPEND keeps the current run). */
    fun scheduleNext() {
        val delay = delayUntilNext(ZonedDateTime.now())
        enqueue(delay.toMillis(), ExistingWorkPolicy.APPEND_OR_REPLACE)
        ForcaLog.event("reminder", "scheduled", "next ${delay.toMinutes()} min")
    }

    private fun enqueue(delayMillis: Long, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()
        work.enqueueUniqueWork(WORK_NAME, policy, request)
    }

    /** `qa_notify=true` (dev): the same check right now, with the same skip rules; it schedules nothing. */
    fun runNow() {
        work.enqueue(OneTimeWorkRequestBuilder<DailyReminderWorker>().setInputData(workDataOf(QA_INPUT to true)).build())
        ForcaLog.event("reminder", "run_now", "qa_notify")
    }
}

internal const val QA_INPUT = "qa"
