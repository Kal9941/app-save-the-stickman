package com.kal9941.forca.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kal9941.forca.BuildConfig
import com.kal9941.forca.ForcaApp
import com.kal9941.forca.MainActivity
import com.kal9941.forca.R
import com.kal9941.forca.shared.auth.StoredAccount
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.daily.toCard
import com.kal9941.forca.shared.reminder.shouldNotify
import com.kal9941.forca.ui.language.inAppLanguage
import kotlinx.coroutines.CancellationException

private const val CHANNEL_ID = "daily_word"
private const val NOTIFICATION_ID = 1001

/**
 * The 9:00 check (D-41): reminds a logged-in account whose word of the day is not played yet. Never
 * creates a session or a game; a guest (signed out meanwhile) cancels the work instead.
 */
class DailyReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as ForcaApp).container
        val scheduler = container.reminderScheduler
        // a qa_notify run is extra: the 9:00 chain keeps its own next run
        val chained = !inputData.getBoolean(QA_INPUT, false)
        when {
            !container.reminder.enabled.value -> {
                skip("disabled")
                return Result.success() // switched off: the chain ends (Settings cancels it too)
            }
            // permission may come back from system settings without opening the app: keep checking daily
            !scheduler.notificationsAllowed() -> skip("no_permission")
            // Unknown (offline, no saved user) goes on: the work exists because the account was known
            container.session.storedAccount() == StoredAccount.Guest -> {
                skip("guest")
                if (chained) scheduler.sync(false)
                return Result.success()
            }
            else -> {
                val status: kotlin.Result<DailyCardState> = try {
                    kotlin.Result.success(container.daily.status().toCard())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    kotlin.Result.failure(e)
                }
                if (shouldNotify(true, status)) show() else skip("played")
            }
        }
        if (chained) scheduler.scheduleNext()
        return Result.success()
    }

    private fun skip(reason: String) = ForcaLog.event("reminder", "skipped", reason)

    private fun show() {
        val ctx = applicationContext
        val texts = ctx.inAppLanguage(BuildConfig.LANGUAGES_ENABLED)
        val manager = ctx.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, texts.getString(R.string.notify_channel_daily), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            ctx,
            0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(texts.getString(R.string.notify_daily_title))
            .setContentText(texts.getString(R.string.notify_daily_text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID, notification)
            ForcaLog.event("reminder", "shown", "daily")
        } catch (e: SecurityException) {
            skip("no_permission") // revoked between the check and the post
        }
    }
}
