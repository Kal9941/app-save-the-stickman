package com.kal9941.forca

import android.app.Application
import com.kal9941.forca.diagnostics.CrashRecorder
import com.kal9941.forca.diagnostics.CrashlyticsReporter
import com.kal9941.forca.diagnostics.LogBook
import com.kal9941.forca.shared.core.ForcaLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ForcaApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // dev keeps a history file of every log line; both flavors record crashes locally and, with Firebase
        // configured, send the lines as Crashlytics breadcrumbs and failed calls as non-fatals (Q-006)
        val book = if (BuildConfig.LOG_HISTORY) LogBook(filesDir) else null
        val sinks = listOfNotNull<(String) -> Unit>(book?.let { b -> b::append }, CrashlyticsReporter.install(this, BuildConfig.FLAVOR))
        if (sinks.isNotEmpty()) ForcaLog.sink = { line -> sinks.forEach { it(line) } }
        CrashRecorder.install(filesDir, book)
        ForcaLog.event("app", "start", "${BuildConfig.FLAVOR} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        container = AppContainer(this)
        // the 9:00 reminder follows the stored account, the setting and the permission (R5-02)
        appScope.launch {
            try {
                container.syncReminder()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ForcaLog.event("reminder", "sync_failed", e::class.simpleName ?: "error")
            }
        }
    }
}
