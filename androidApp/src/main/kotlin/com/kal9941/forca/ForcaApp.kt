package com.kal9941.forca

import android.app.Application
import com.kal9941.forca.diagnostics.CrashRecorder
import com.kal9941.forca.diagnostics.LogBook
import com.kal9941.forca.shared.core.ForcaLog

class ForcaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // dev keeps a history file of every log line; both flavors record crashes locally (Crashlytics: R5 setup)
        val book = if (BuildConfig.LOG_HISTORY) LogBook(filesDir).also { b -> ForcaLog.sink = b::append } else null
        CrashRecorder.install(filesDir, book)
        ForcaLog.event("app", "start", "${BuildConfig.FLAVOR} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        container = AppContainer(this)
    }
}
